package com.powers.shadow;

import de.kherud.llama.InferenceParameters;
import de.kherud.llama.LlamaModel;
import de.kherud.llama.ModelParameters;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Host-side inference process. The caller supplies a complete, independent ChatML prompt per line. */
public final class ShadowWorker {
	private static final int CONTEXT = 2048;
	private static final int REPLY_TOKENS = 48;

	private ShadowWorker() {}

	public static void main(String[] args) {
		try {
			serve(args);
		} catch (IOException | RuntimeException | LinkageError failure) {
			System.err.println("Shadow worker unavailable (" + failure.getClass().getSimpleName() + ")");
			System.exit(1);
		}
		// The native binding leaves a non-daemon thread attached even after LlamaModel.close().
		System.exit(0);
	}

	private static void serve(String[] args) throws IOException {
		if (args.length != 1 || !Files.isRegularFile(Path.of(args[0]))) {
			throw new IllegalArgumentException("Expected a local GGUF model file");
		}
		var output = System.out;
		System.setOut(System.err); // Keep the native loader's diagnostics off the protocol pipe.
		int threads = Math.clamp(Runtime.getRuntime().availableProcessors(), 2, 6);
		boolean metal = System.getProperty("os.name").startsWith("Mac")
				&& "aarch64".equals(System.getProperty("os.arch")) && Boolean.getBoolean("powers.shadow.accelerate");
		var parameters = new ModelParameters().setModel(args[0])
				.setCtxSize(CONTEXT).setParallel(1).setGpuLayers(metal ? 99 : 0)
				.setThreads(threads).setThreadsBatch(threads).disableLog();
		try (var input = new BufferedReader(new InputStreamReader(System.in, UTF_8));
				var model = new LlamaModel(parameters)) {
			for (String request; (request = input.readLine()) != null;) {
				String reply;
				try {
					reply = answer(model, request);
				} catch (RuntimeException invalidRequest) {
					// Never echo private prompts in diagnostics. Preserve one response per input.
					reply = "";
				}
				output.println("SHADOW_REPLY " + Base64.getEncoder().encodeToString(reply.getBytes(UTF_8)));
				if (output.checkError()) break; // Flush and exit if the server closed its pipe.
			}
		}
	}

	private static String answer(LlamaModel model, String request) {
		if (request.isEmpty() || request.length() > 32_768) return "";
		String prompt = new String(Base64.getDecoder().decode(request), UTF_8);
		if (prompt.isBlank() || model.encode(prompt).length + REPLY_TOKENS >= CONTEXT) return "";
		String reply = complete(model, prompt);
		return usable(prompt, reply) ? reply : "";
	}

	static boolean usable(String prompt, String reply) {
		if (reply.isBlank() || reply.length() > 256 || reply.startsWith("[") || reply.startsWith("*")
				|| reply.startsWith("/") || reply.contains("<|")) return false;
		String lower = reply.toLowerCase(java.util.Locale.ROOT);
		if (lower.startsWith("observation:") || lower.startsWith("system:") || lower.startsWith("user:")) return false;
		String history = prompt.toLowerCase(java.util.Locale.ROOT);
		return !history.contains("<|im_start|>user\n" + lower + "<|im_end|>")
				&& !history.contains("<|im_start|>assistant\n" + lower + "<|im_end|>")
				&& !(reply.length() >= 12 && history.contains(lower) && reply.endsWith("?"));
	}

	private static String complete(LlamaModel model, String prompt) {
		var inference = new InferenceParameters(prompt)
				.setUseChatTemplate(false).setCachePrompt(true)
				.setNPredict(REPLY_TOKENS).setTemperature(0.55f).setTopP(0.9f)
				.setStopStrings("<|im_end|>", "<|im_start|>", "<|endoftext|>", "\n");
		// Stop as soon as we have a useful spoken sentence. Do not race another owner's queued turn.
		var tokens = model.generate(inference).iterator();
		StringBuilder reply = new StringBuilder();
		try {
			while (tokens.hasNext()) {
				reply.append(tokens.next().text);
				int end = reply.length() - 1;
				if (end >= 18 && ".!?".indexOf(reply.charAt(end)) >= 0) break;
			}
		} finally {
			if (tokens.hasNext()) tokens.cancel();
		}
		return reply.toString().strip();
	}
}
