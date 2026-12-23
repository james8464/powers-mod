package com.powers.companion;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.powers.util.ServerCallbackGate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Bundled inference or an optional loopback provider. Only immutable text crosses the server thread boundary. */
final class ShadowLocalDialogue {
	private static final URI ENDPOINT = URI.create("http://127.0.0.1:11434/v1/chat/completions");
	private static final Gson JSON = new Gson();
	private static final String VOICE = """
			You are Shadow, a sinister spirit inside your master's Minecraft sword. Your master is the user.
			Address your master as 'you'. Their gear belongs to them. You have no hands. Never threaten your master.
			You enjoy outwitting enemies. Speak with cold, dry wit. Stay loyal. Answer in under 25 words.
			Reply directly to the latest question in one brief line of dialogue.
			Stick to known facts. Don't invent actions, gear or threats. No narration or speaker prefix.
			""";
	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	private static HttpClient client;
	private static ShadowInference embedded;
	private static String model = "";
	private static String state = "offline";
	private static int running;

	private static final class Pending {
		String next;
	}

	private ShadowLocalDialogue() {}

	static void start() {
		var file = FabricLoader.getInstance().getConfigDir().resolve("powers-shadow-model.txt");
		if (!Files.isRegularFile(file)) {
			embedded = ShadowInference.bundled();
			if (embedded != null) {
				model = "built-in Qwen2.5 1.5B";
				state = "ready";
			}
			return;
		}
		try {
			if (Files.size(file) > 128) return;
			String value = Files.readString(file).strip();
			if (value.equalsIgnoreCase("off")) return;
			if (!value.matches("[a-zA-Z0-9_.:/-]{1,120}") || value.endsWith(":cloud")) return;
			model = value;
			client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
					.connectTimeout(Duration.ofSeconds(1)).build();
			state = "ready";
		} catch (IOException error) {
			state = "unreadable model file";
		}
	}

	static void stop() {
		PENDING.clear();
		if (embedded != null) embedded.close();
		embedded = null;
		if (client != null) client.shutdownNow();
		client = null;
		model = "";
		state = "offline";
		running = 0;
	}

	static void forget(UUID owner) {
		PENDING.remove(owner);
	}

	static String status() {
		return "Shadow dialogue — " + (model.isEmpty() ? "" : model + " / ") + state;
	}

	static boolean enabled() {
		return client != null || embedded != null;
	}

	static boolean answer(ServerPlayer owner, String question, String fact, String fallback) {
		if (!enabled()) return false;
		UUID id = owner.getUUID();
		Pending previous = PENDING.get(id);
		if (previous != null) {
			previous.next = question;
			return true;
		}
		if (running >= (embedded == null ? 2 : 4)) return false;
		var memory = ShadowCompanionStore.get(owner).memory();
		boolean visible = PrivateCompanionManager.isRevealed(id);
		String scene = visible ? "Shadow is revealed in public." : ShadowScene.capture(owner);
		String body = body(model, visible ? List.of() : memory.turns(), scene, visible ? "" : fact, question);
		long epoch = ServerCallbackGate.capture(owner.level().getServer());

		var connection = owner.connection;
		var level = owner.level();
		var pending = new Pending();
		PENDING.put(id, pending);
		running++;
		HttpClient http = client;
		if (embedded != null && state.equals("ready")) state = "loading";
		CompletableFuture<String> reply = embedded == null
				? CompletableFuture.supplyAsync(() -> send(http, body)).thenCompose(request -> request)
				: embedded.generate(body);
		reply.whenComplete((line, error) -> ServerCallbackGate.execute(epoch, server -> {
			running--;
			if (!PENDING.remove(id, pending)) return;
			var current = server.getPlayerList().getPlayer(id);
			if (current == null || current.connection != connection || current.level() != level
					|| current.isRemoved() || !current.isAlive() || !PrivateCompanionManager.requested(id)
					|| !PrivateCompanionManager.eligible(current)
					|| PrivateCompanionManager.isRevealed(id) != visible) return;
			boolean ok = error == null && !line.isEmpty();
			state = ok ? "responding" : "unavailable, using offline dialogue";
			if (ok) {
				ShadowCompanionStore.update(current, data -> data.withMemory(
						data.memory().remember(question, line).advanceAgenda(question)));
				ShadowCompanionMessaging.reply(current, line);
			} else ShadowCompanionMessaging.replyAndRemember(current, question, fallback);
			if (pending.next != null) ShadowCompanionMessaging.answer(current, pending.next);
		}));
		return true;
	}

	static CompletableFuture<String> send(HttpClient http, String body) {
		var request = HttpRequest.newBuilder(ENDPOINT).timeout(Duration.ofSeconds(12))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();
		return http.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
				.thenApplyAsync(JdkDialogueTransport::boundedBody)
				.thenApply(ShadowLocalDialogue::parse).orTimeout(13, TimeUnit.SECONDS);
	}

	static String body(String name, List<ShadowConversationMemory.Turn> history, String scene,
			String fact, String question) {
		var messages = new ArrayList<Map<String, String>>();
		messages.add(Map.of("role", "system", "content", VOICE + "\nCurrent game state\n" + scene));
		for (int i = Math.max(0, history.size() - 4); i < history.size(); i++) {
			var turn = history.get(i);
			if (turn.owner().isBlank() || turn.shadow().isBlank()) continue;
			messages.add(Map.of("role", "user", "content", clean(turn.owner())));
			messages.add(Map.of("role", "assistant", "content", clean(turn.shadow())));
		}
		String context = fact.isBlank() ? "" : "Verified game detail\n" + clean(fact) + "\n";
		messages.add(Map.of("role", "user", "content", context + clean(question) + focus(scene, question, history)));
		return JSON.toJson(Map.of("model", name, "messages", messages, "temperature", 0.32,
				"max_tokens", 96, "reasoning_effort", "none", "stream", false));
	}

	// Put the most relevant observation next to the question for smaller local models.
	static String focus(String scene, String question, List<ShadowConversationMemory.Turn> history) {
		String cue = question.toLowerCase(Locale.ROOT);
		if (cue.contains("hand") || cue.contains("weapon") || cue.contains("swap") || cue.contains("holding")) {
			String main = field(scene, " main hand=");
			String off = field(scene, " off hand=");
			if (!off.isBlank() && (cue.contains("off hand") || cue.contains("offhand") || cue.contains("off-hand"))) {
				return "\n[Current observation overrides earlier items. Address your master directly. Begin with: "
						+ (off.equals("empty") ? "Your off hand is empty" : "Your " + off) + "]";
			}
			if (!main.isBlank()) {
				return "\n[Latest equipment: main hand " + main
						+ (off.isBlank() ? "" : ", off hand " + off) + ".]";
			}
		}
		if (cue.contains("weather") || cue.contains("raining")) {
			String weather = field(scene, " weather=");
			if (!weather.isEmpty()) return "\n[Current weather: " + weather + ". Mention it in your reply.]";
		}
		if (cue.contains("see") || cue.contains("looking at") || cue.contains("watching")) {
			int start = scene.indexOf("You (Shadow)");
			String sight = start < 0 ? "" : field(scene.substring(start), " looking at=");
			if (!sight.isBlank()) {
				return "\n[Answer with your exact observation. You, Shadow, are looking at " + sight + ".]";
			}
		}
		if (!history.isEmpty() && (cue.contains("just") || cue.contains("remember") || cue.contains("name"))) {
			return "\n[These were your master's words, not yours. Address them as you: " + clean(history.getLast().owner()) + "]";
		}
		return "";
	}

	private static String field(String scene, String key) {
		int at = scene.indexOf(key);
		if (at < 0) return "";
		int start = at + key.length();
		int end = start;
		while (end < scene.length() && !Character.isWhitespace(scene.charAt(end))) end++;
		return scene.substring(start, end).replace('_', ' ');
	}

	private static String clean(String text) {
		return DialogueTextSanitizer.sanitize(ShadowConversationMemory.redact(text), 256, "...");
	}

	static String parse(String response) {
		try {
			var choice = JsonParser.parseString(response).getAsJsonObject()
					.getAsJsonArray("choices").get(0).getAsJsonObject();
			if (choice.has("finish_reason") && !"stop".equals(choice.get("finish_reason").getAsString())) return "";
			String text = choice.getAsJsonObject("message").get("content").getAsString().strip();
			return sanitizeReply(text);
		} catch (RuntimeException malformed) {
			return "";
		}
	}

	static String sanitizeReply(String text) {
		if (text.isBlank() || text.contains("<|") || text.contains("<think") || text.length() > 256) return "";
		String line = clean(text.replaceFirst("(?i)^shadow:\\s*", ""));
		return line.startsWith("/") || line.equals("...") ? "" : line;
	}
}
