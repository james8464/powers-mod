package com.powers.companion;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static java.nio.charset.StandardCharsets.UTF_8;

/** One isolated, prewarmed inference process per host. Native failures cannot crash the game JVM. */
final class ShadowInference implements AutoCloseable {
	private static final String PREFIX = "SHADOW_REPLY ";
	private static final System.Logger LOG = System.getLogger("powers.shadow");
	private final Path resources;
	private final Path cache;
	private final Path customWeights;
	private final ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(1,
			Thread.ofPlatform().daemon().name("Shadow timeout").factory());
	private final java.util.concurrent.ExecutorService queue = Executors.newSingleThreadExecutor(
			Thread.ofPlatform().daemon().name("Shadow inference").factory());
	private volatile Process process;
	private volatile boolean closed;
	private BufferedWriter input;
	private BufferedReader output;
	private volatile long retryAt;
	private volatile boolean priming;
	private volatile boolean warm;
	private final ShadowReplyBudget budget = new ShadowReplyBudget();
	private final boolean qwen3;
	private java.util.concurrent.ScheduledFuture<?> idle;
	private List<Path> installed;

	static ShadowInference bundled(Path weights) {
		var loader = FabricLoader.getInstance();
		return loader.getModContainer("powers").flatMap(mod -> mod.findPath("shadow/digests"))
				.map(index -> new ShadowInference(index.getParent(), loader.getGameDir()
						.resolve(".powers/shadow").toAbsolutePath(), weights)).orElse(null);
	}

	ShadowInference(Path resources, Path cache) {
		this(resources, cache, null);
	}

	// The server owner can replace the weights, never the worker or its executable classpath.
	static Path localWeights(Path config) throws IOException {
		Path weights = config.resolve("powers-shadow.gguf").toAbsolutePath();
		if (!Files.isRegularFile(weights, LinkOption.NOFOLLOW_LINKS) || Files.size(weights) < 24)
			throw new IOException("Missing or truncated powers-shadow.gguf");
		try (var in = Files.newInputStream(weights)) {
			if (!"GGUF".equals(new String(in.readNBytes(4), UTF_8))) throw new IOException("Expected GGUF weights");
		}
		return weights;
	}

	private ShadowInference(Path resources, Path cache, Path weights) {
		this.customWeights = weights;
		this.resources = resources;
		this.qwen3 = Files.isRegularFile(resources.resolve("qwen3-4b"));
		this.cache = cache;
		timer.setRemoveOnCancelPolicy(true);
	}

	static String prompt(String body) {
		var messages = JsonParser.parseString(body).getAsJsonObject().getAsJsonArray("messages");
		var text = new StringBuilder();
		for (var entry : messages) {
			var message = entry.getAsJsonObject();
			text.append("<|im_start|>").append(message.get("role").getAsString()).append('\n')
					.append(message.get("content").getAsString().replace("<|", "< |"))
					.append("<|im_end|>\n");
		}
		return text.append("<|im_start|>assistant\n").toString();
	}

	String model() {
		if (customWeights != null) return "local powers-shadow.gguf";
		return qwen3 ? "built-in Qwen3 4B" : "built-in Qwen2.5 1.5B";
	}

	boolean ready() {
		Process active = process;
		return warm && active != null && active.isAlive() && !closed;
	}

	String availability(String last) {
		if (ready()) return last;
		return priming ? "warming up, instant answers active" : "asleep, instant answers active";
	}

	// Prime native kernels once, off the tick thread. A cold compile may take much longer than a turn.
	synchronized void prepare() {
		if (closed || ready() || priming || (retryAt != 0 && System.nanoTime() - retryAt < 0)) return;
		priming = true;
		warm = false;
		queue.execute(() -> {
			try {
				infer(ShadowLocalDialogue.compact(List.of(), "", "", "One word. Ready?", ""), "", true);
			} finally {
				priming = false;
			}
		});
	}

	synchronized CompletableFuture<String> generate(String body, String lead) {
		if (!ready()) {
			prepare();
			return CompletableFuture.completedFuture("");
		}
		if (!budget.reserve()) return CompletableFuture.completedFuture("");
		var result = new CompletableFuture<String>();
		queue.execute(() -> {
			long start = System.nanoTime();
			boolean run = !result.isDone() && ready();
			try {
				result.complete(run ? infer(body, lead, false) : "");
			} finally {
				budget.release(run ? TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) : 0);
			}
		});
		return result;
	}

	private String infer(String body, String lead, boolean startup) {
		if (closed || (retryAt != 0 && System.nanoTime() - retryAt < 0)) return "";
		try {
			if (idle != null) idle.cancel(false);
			Process active = process;
			if (startup) active = launch();
			else if (active == null || !active.isAlive()) return "";
			var timeout = timer.schedule(active::destroyForcibly, startup ? 180 : 10, TimeUnit.SECONDS);
			try {
				// Complete a verified clause when the answer depends on a corrected name or swapped item.
				// Leads contain only host-authored words, registry labels and validated single names.
				input.write(Base64.getEncoder().encodeToString((prompt(body) + lead).getBytes(UTF_8)));
				input.newLine();
				input.flush();
				for (String line; (line = output.readLine()) != null;) {
					if (line.startsWith(PREFIX)) {
						var bytes = Base64.getDecoder().decode(line.substring(PREFIX.length()));
						warm = true;
						String continuation = ShadowLocalDialogue.sanitizeReply(new String(bytes, UTF_8));
						if (continuation.isBlank() || lead.isBlank()) return continuation;
						String separator = ",.!?’'".indexOf(continuation.charAt(0)) >= 0 ? "" : " ";
						return ShadowLocalDialogue.sanitizeReply(lead + separator + continuation);
					}
				}
				throw new IOException("Inference process terminated");
			} finally {
				timeout.cancel(false);
				idle = timer.schedule(active::destroyForcibly, 20, TimeUnit.MINUTES);
			}
		} catch (IOException | RuntimeException failure) {
			if (process != null) process.destroyForcibly();
			warm = false;
			retryAt = System.nanoTime() + TimeUnit.MINUTES.toNanos(1);
			if (!closed) LOG.log(System.Logger.Level.WARNING,
					"Shadow inference unavailable. Falling back for one minute. " + failure.getClass().getSimpleName());
			return "";
		}
	}

	private Process launch() throws IOException {
		if (installed == null) {
			List<String> hashes = Files.readAllLines(resources.resolve("digests"), UTF_8);
			installed = List.of(install("worker.jar", hashes.get(0)), install("llama.jar", hashes.get(1)),
					customWeights == null ? install("shadow.gguf", hashes.get(2)) : customWeights);
		}
		if (closed) throw new IOException("Server stopped");
		String java = Path.of(System.getProperty("java.home"), "bin",
				File.separatorChar == '\\' ? "java.exe" : "java").toString();
		var builder = new ProcessBuilder(java, "-Xmx128m", "-Dpowers.shadow.accelerate=" + qwen3,
				"-Djava.io.tmpdir=" + cache, "-XX:ActiveProcessorCount=" + Math.clamp(Runtime.getRuntime().availableProcessors() - 2, 2, 4),
				"--enable-native-access=ALL-UNNAMED", "-cp", installed.get(0) + File.pathSeparator + installed.get(1),
				"com.powers.shadow.ShadowWorker", installed.get(2).toString());
		builder.directory(cache.toFile()).redirectError(ProcessBuilder.Redirect.DISCARD);
		// Do not inherit launcher agents or debugging ports from Minecraft.
		builder.environment().keySet().removeAll(List.of("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS"));
		Process active = builder.start();
		process = active;
		if (closed) active.destroyForcibly();
		input = active.outputWriter(UTF_8);
		output = active.inputReader(UTF_8);
		return active;
	}

	// Verify existing files once per server lifetime and never run a partially unpacked helper.
	Path install(String name, String hash) throws IOException {
		if (!hash.matches("[0-9a-f]{64}")) throw new IOException("Invalid Shadow manifest");
		Files.createDirectories(cache);
		Path target = cache.resolve(hash + "-" + name);
		if (Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) && matches(target, hash)) return target;
		Path temporary = Files.createTempFile(cache, "loading-", ".tmp");
		try {
			var digest = MessageDigest.getInstance("SHA-256");
			try (var in = new DigestInputStream(Files.newInputStream(resources.resolve(name)), digest)) {
				Files.copy(in, temporary, StandardCopyOption.REPLACE_EXISTING);
			}
			if (!hash.equals(HexFormat.of().formatHex(digest.digest()))) throw new IOException("Incorrect Shadow checksum");
			return Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
		} catch (NoSuchAlgorithmException unavailable) {
			throw new IOException(unavailable);
		} finally {
			Files.deleteIfExists(temporary);
		}
	}

	private static boolean matches(Path target, String hash) throws IOException {
		try {
			var digest = MessageDigest.getInstance("SHA-256");
			try (var in = new DigestInputStream(Files.newInputStream(target), digest)) {
				in.transferTo(java.io.OutputStream.nullOutputStream());
			}
			return hash.equals(HexFormat.of().formatHex(digest.digest()));
		} catch (NoSuchAlgorithmException unavailable) {
			throw new IOException(unavailable);
		}
	}

	@Override
	public synchronized void close() {
		closed = true;
		queue.shutdownNow();
		timer.shutdownNow();
		Process active = process;
		if (active != null) active.destroyForcibly();
	}
}
