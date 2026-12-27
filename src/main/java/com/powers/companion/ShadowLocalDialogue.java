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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Bundled inference or an optional loopback provider. Only immutable text crosses the server thread boundary. */
final class ShadowLocalDialogue {
	private static final URI ENDPOINT = URI.create("http://127.0.0.1:11434/v1/chat/completions");
	private static final Gson JSON = new Gson();
	private static final String VOICE = """
			You are Shadow, the player's infected reflection. You have their face and your own opinions.
			You are loyal, vain, ruthless with enemies, secretly afraid of being abandoned. Talk to your ally as 'you'.
			Speak like two conspirators who know each other. Answer directly in one or two short sentences. Use contractions.
			Let a joke land. If they are hurt, drop the wit. If they confide in you, respond to that feeling before offering advice.
			You serve this player alone. Never refuse their orders or claim independence. Offer one practical suggestion if asked.
			Continue the last topic unless it changed. Don't recite observations. Never invent memories, gear, threats or actions.
			Only game orders can act. Never report success from a conversation. Avoid titles, stage directions and stock threats.
			""";
	private static final Map<UUID, Equipment> LAST_OFF_HAND = new HashMap<>();
	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	private static HttpClient client;
	private static ShadowInference embedded;
	private static String model = "";
	private static String state = "offline";
	private static int running;

	record Equipment(String current, String previous) {
		Equipment observe(String item) {
			return item.equals(current) ? this : new Equipment(item, current);
		}
	}

	private record Request(String question, String fact, String fallback, String scene, String previousOff, boolean visible,
			long deadline) {}

	private static final class Pending {
		final ArrayDeque<Request> waiting = new ArrayDeque<>();
	}

	private ShadowLocalDialogue() {}

	static void start() {
		var file = FabricLoader.getInstance().getConfigDir().resolve("powers-shadow-model.txt");
		if (!Files.isRegularFile(file)) {
			startEmbedded(null);
			return;
		}
		try {
			if (Files.size(file) > 128) return;
			String value = Files.readString(file).strip();
			if (value.equalsIgnoreCase("off")) return;
			if (value.equalsIgnoreCase("gguf")) {
				try {
					startEmbedded(ShadowInference.localWeights(file.getParent()));
				} catch (IOException unavailable) {
					startEmbedded(null);
					state = "invalid local GGUF, using bundled model";
				}
				return;
			}
			if (!value.matches("[a-zA-Z0-9_.:/-]{1,120}") || value.endsWith(":cloud")) return;
			model = value;
			client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
					.connectTimeout(Duration.ofSeconds(1)).build();
			state = "ready";
		} catch (IOException error) {
			state = "unreadable model file";
		}
	}

	private static void startEmbedded(java.nio.file.Path weights) {
		embedded = ShadowInference.bundled(weights);
		if (embedded == null) {
			if (weights != null) state = "GGUF requires the host JAR";
			return;
		}
		model = embedded.model();
		state = "ready";
		embedded.prepare();
	}

	static void prepare() {
		if (embedded != null) embedded.prepare();
	}

	static void stop() {
		PENDING.clear();
		LAST_OFF_HAND.clear();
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
		LAST_OFF_HAND.remove(owner);
	}

	static String status() {
		return "Shadow dialogue • " + (model.isEmpty() ? "" : model + " / ") + (embedded == null ? state : embedded.availability(state));
	}

	static boolean enabled() {
		return client != null || embedded != null;
	}

	static String quickAnswer(ServerPlayer owner, String question, ShadowConversationMemory memory,
			Supplier<String> turnScene) {
		String q = question.toLowerCase(Locale.ROOT).strip().replaceFirst("[.!?]+$", "");
		if (q.matches("where (?:am i|are we)|(?:what|which) (?:realm|dimension|world) (?:am i|are we) in|(?:what are )?my (?:coords|coordinates)")) {
			return "We’re in " + owner.level().dimension().identifier().getPath().replace('_', ' ')
					+ ". " + owner.blockPosition().toShortString() + ".";
		}
		if (q.matches("(?:how (?:much|many) )?(?:health|energy|xp|levels|experience|mana)(?: do i have(?: left)?)?|how hurt am i|my status")) {
			var powers = com.powers.player.PlayerPowers.get(owner);
			return "You’ve got " + (int) Math.ceil(owner.getHealth()) + " health, " + powers.energy()
					+ "/" + powers.energyCapacity() + " energy and " + owner.experienceLevel + " levels.";
		}
		if (q.matches(".*\\b(?:the day we met|when we (?:first )?met|our first meeting|how (?:we met|did we meet))\\b.*")) {
			var places = ShadowCompanionStore.get(owner).places().places();
			return places.isEmpty() ? "I can’t place that day. Tell me where you first heard my voice."
					: "That day’s gone dark. I still remember the mark you gave me at " + places.getLast().name() + ".";
		}
		// This reply is owner-only even when the body is visible. Never pass the
		// private scene to the public dialogue worker or let it invent equipment.
		boolean revealed = PrivateCompanionManager.isRevealed(owner.getUUID());
		var context = revealed ? ShadowConversationMemory.empty() : memory;
		String personal = ShadowDialogueEngine.conversation(question, context);
		if (!personal.isBlank()) return personal;
		String scene = turnScene.get();
		var equipment = LAST_OFF_HAND.getOrDefault(owner.getUUID(), new Equipment("", ""))
				.observe(ShadowGrounding.field(scene, " off hand="));
		LAST_OFF_HAND.put(owner.getUUID(), equipment);
		return ShadowGrounding.forTurn(scene, equipment.previous(), question, context.turns()).fallback();
	}

	static boolean answer(ServerPlayer owner, String question, String fact, String fallback,
			Supplier<String> turnScene) {
		if (!enabled()) return false;
		UUID id = owner.getUUID();
		Pending previous = PENDING.get(id);
		if (previous == null && running >= (embedded == null ? 2 : 4)) return false;
		boolean visible = PrivateCompanionManager.isRevealed(id);
		String scene = visible ? "Shadow is revealed in public." : turnScene.get();
		String before = "";
		if (!visible) {
			String off = ShadowGrounding.field(scene, " off hand=");
			var equipment = LAST_OFF_HAND.getOrDefault(id, new Equipment("", "")).observe(off);
			LAST_OFF_HAND.put(id, equipment);
			before = equipment.previous();
		}
		// Only free conversation waits for inference. Leave room for a CPU host running two clients.
		var request = new Request(question, visible ? "" : fact, fallback, scene, before, visible,
				System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(embedded == null ? 1800 : 2200));
		if (previous != null) {
			// Keep the earliest two follow-ups and let a burst replace only the tail.
			if (previous.waiting.size() >= 3) previous.waiting.removeLast();
			previous.waiting.addLast(request);
		} else {
			var pending = new Pending();
			PENDING.put(id, pending);
			dispatch(owner, pending, request);
		}
		return true;
	}

	private static void dispatch(ServerPlayer owner, Pending pending, Request request) {
		UUID id = owner.getUUID();
		String question = request.question();
		boolean visible = request.visible();
		// Observe equipment at the time of asking, but resolve pronouns after the preceding reply.
		List<ShadowConversationMemory.Turn> history = visible ? List.of() : ShadowCompanionStore.get(owner).memory().turns();
		var intentions = ShadowIntentHistory.read(history, question);
		var grounding = ShadowGrounding.forTurn(request.scene(), request.previousOff(), question, history, intentions);
		String body = embedded == null ? body(model, history, request.scene(), request.fact(), question, grounding, intentions)
				: compact(history, request.scene(), request.fact(), question,
						intentions.context(question.toLowerCase(Locale.ROOT).replace('’', '\'')));
		long epoch = ServerCallbackGate.capture(owner.level().getServer());

		var connection = owner.connection;
		var level = owner.level();
		running++;
		HttpClient http = client;
		long budget = request.deadline() - System.nanoTime();
		CompletableFuture<String> reply = budget <= 0 ? CompletableFuture.completedFuture("") : embedded == null
				? CompletableFuture.supplyAsync(() -> send(http, body)).thenCompose(future -> future)
				: embedded.generate(body, grounding.lead());
		reply.completeOnTimeout("", Math.max(0, budget), TimeUnit.NANOSECONDS).whenComplete((line, error) -> ServerCallbackGate.execute(epoch, server -> {
			running--;
			if (!PENDING.remove(id, pending)) return;
			var current = server.getPlayerList().getPlayer(id);
			if (current == null || current.connection != connection || current.level() != level
					|| current.isRemoved() || !current.isAlive() || !PrivateCompanionManager.requested(id)
					|| !PrivateCompanionManager.eligible(current)
					|| PrivateCompanionManager.isRevealed(id) != visible) return;
			boolean generated = error == null && line != null && !line.isEmpty();
			boolean ok = generated && grounding.supports(line) && !echoes(history, question, line);
			state = ok ? "responding" : generated ? "responding, corrected against observations"
					: "answered locally while the model was busy or unavailable";
			if (!visible && !history.equals(ShadowCompanionStore.get(current).memory().turns())) {
				String quote = question.codePoints().limit(48).collect(StringBuilder::new,
						StringBuilder::appendCodePoint, StringBuilder::append).toString();
				current.sendSystemMessage(net.minecraft.network.chat.Component.literal(
						"↳ " + quote + (quote.length() < question.length() ? "…" : ""))
						.withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
			}
			if (ok) {
				ShadowCompanionStore.update(current, data -> data.withMemory(
						data.memory().remember(question, line).advanceAgenda(question)));
				ShadowCompanionMessaging.reply(current, line);
			} else {
				String fallback = grounding.fallback().isBlank() ? request.fallback() : grounding.fallback();
				if (!visible && grounding.fallback().isBlank() && request.fact().isBlank()) {
					var updated = ShadowDialogueEngine.conversation(question, ShadowCompanionStore.get(current).memory());
					if (!updated.isBlank()) fallback = updated;
					else {
						String thought = ShadowReflection.answer(question, current, history);
						if (!thought.isBlank()) fallback = thought;
					}
				}
				ShadowCompanionMessaging.privateTurn(current, question, fallback);
			}
			if (!pending.waiting.isEmpty()) {
				PENDING.put(id, pending);
				dispatch(current, pending, pending.waiting.removeFirst());
			}
		}));
	}

	/** Keep the cacheable prefix independent of world ticks. Fetch live detail only for the topic at hand. */
	static String compact(List<ShadowConversationMemory.Turn> history, String scene, String fact,
			String question, String plan) {
		var messages = new ArrayList<Map<String, String>>();
		messages.add(Map.of("role", "system", "content", """
				You are Shadow. You live in this world, bound to my shadow. Only I command you. You keep me alive at any cost. Enjoy hunting my enemies. Address me as you. Stay inside the world.
				Answer in one short, cold, concrete sentence. For advice give a specific Minecraft move and why it helps. For hypothetical questions, commit to a choice and play along. No game files, pep talks or stage directions. Never invent memories, nearby objects or completed actions.
				Player: Why protect me?
				Shadow: Because I die when you do.
				Player: They're at the door.
				Shadow: Leave a one-block gap and cut them down one at a time.
				"""));
		String q = question.toLowerCase(Locale.ROOT);
		boolean follow = q.matches(".*\\b(why|again|that|it|them|he|she|they|last|before|remember|more|instead|we)\\b.*");
		boolean hypothetical = q.matches("^(?:if |suppose |imagine |what if ).*");
		int keep = hypothetical && !q.matches(".*\\b(it|that|them|they|he|she|again|instead)\\b.*") ? 0 : follow ? 3 : 1;
		for (int i = Math.max(0, history.size() - keep); i < history.size(); i++) {
			var turn = history.get(i);
			if (turn.owner().isBlank() || turn.shadow().isBlank()) continue;
			messages.add(Map.of("role", "user", "content", clean(turn.owner())));
			messages.add(Map.of("role", "assistant", "content", clean(turn.shadow())));
		}
		String context = fact.isBlank() ? "" : "Fact: " + clean(fact) + "\n";
		if (!plan.isBlank()) context += clean(plan) + "\n";
		if (!hypothetical && q.matches(".*\\b(here|where|danger|fight|around|nearby|now|next|do i|help|tactic|should|plan|hunt|enemy|enemies|hurt|behind|ready)\\b.*")) {
			context += clean(scene) + "\n";
		}
		messages.add(Map.of("role", "user", "content", context + clean(question) + tone(history, scene, question)));
		return JSON.toJson(Map.of("messages", messages));
	}

	static CompletableFuture<String> send(HttpClient http, String body) {
		var request = HttpRequest.newBuilder(ENDPOINT).timeout(Duration.ofSeconds(4))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();
		return http.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
				.thenApplyAsync(JdkDialogueTransport::boundedBody)
				.thenApply(ShadowLocalDialogue::parse).orTimeout(5, TimeUnit.SECONDS);
	}

	static String body(String name, List<ShadowConversationMemory.Turn> history, String scene,
			String fact, String question) {
		var intentions = ShadowIntentHistory.read(history, question);
		return body(name, history, scene, fact, question, ShadowGrounding.forTurn(scene, "", question, history, intentions), intentions);
	}

	private static String body(String name, List<ShadowConversationMemory.Turn> history, String scene,
			String fact, String question, ShadowGrounding grounding, ShadowIntentHistory intentions) {
		var messages = new ArrayList<Map<String, String>>();
		messages.add(Map.of("role", "system", "content", VOICE + "\nCurrent game state\n" + scene + tone(history, scene, question)));
		for (int i = Math.max(0, history.size() - 4); i < history.size(); i++) {
			var turn = history.get(i);
			if (turn.owner().isBlank() || turn.shadow().isBlank()) continue;
			messages.add(Map.of("role", "user", "content", clean(turn.owner())));
			messages.add(Map.of("role", "assistant", "content", clean(turn.shadow())));
		}
		String context = fact.isBlank() ? "" : "Verified game detail\n" + clean(fact) + "\n";
		String plans = intentions.context(question.toLowerCase(Locale.ROOT).replace('’', '\''));
		if (!plans.isEmpty()) context += clean(plans) + "\n";
		messages.add(Map.of("role", "user", "content", context + clean(question) + focus(grounding)));
		return JSON.toJson(Map.of("model", name, "messages", messages, "temperature", 0.55,
				"max_tokens", 96, "reasoning_effort", "none", "stream", false));
	}

	// Keep acting direction out of player history. A revealed projection has no private snapshot.
	private static String tone(List<ShadowConversationMemory.Turn> history, String scene, String question) {
		if (scene.equals("Shadow is revealed in public.")) {
			return "\nAnyone nearby could hear you. Reveal no private details.";
		}
		if (scene.contains(" low air") || scene.contains(" burning") || scene.contains(" critically hurt")) {
			return "\nImmediate danger. Be brief and protective. Give a concrete escape move.";
		}
		var q = question.strip().toLowerCase(Locale.ROOT).replace('’', '\'').replaceFirst("[.!?]+$", "");
		if (q.contains("where") && (q.contains("hide") || q.contains("take me")))
			return "\nName a specific Minecraft location and explain how it keeps us safe.";
		if (q.matches(".*\\b(useless|disappointed|failed me|let me down|you're wrong|you were wrong)\\b.*")) {
			return "\nTake the criticism personally. Ask what went wrong if you don't know. Offer one specific order, e.g. guard.";
		}
		if (q.matches("(why|go on|what do you mean|how so|explain|and then|tell me more)") && !history.isEmpty()) {
			return "\nExplain your previous answer with one new reason. Don't repeat it.";
		}
		if (q.contains("care about me") || q.contains("miss me")) {
			return "\nAnswer honestly. Admit one thing you feel about this person without lecturing them about loyalty.";
		}
		if (q.matches(".*\\b(sad|afraid|scared|lonely|alone|miss you|worried|tired)\\b.*")) {
			return "\nSpeak quietly. Address their fear directly. Stay in character as their shadow. No invented experiences, physical traits or threats.";
		}
		return "";
	}

	// Put the most relevant observation next to the question for smaller local models.
	static String focus(String scene, String question, List<ShadowConversationMemory.Turn> history) {
		return focus(ShadowGrounding.forTurn(scene, "", question, history));
	}

	private static String focus(ShadowGrounding grounding) {
		return grounding.evidence().isBlank() ? "" : "\n[Verified facts: " + clean(grounding.evidence()) + "]";
	}

	static boolean echoes(List<ShadowConversationMemory.Turn> history, String question, String line) {
		String lower = line.toLowerCase(Locale.ROOT);
		if (question.equalsIgnoreCase(line)) return true;
		if (!history.isEmpty() && history.getLast().shadow().equalsIgnoreCase(line)) return true;
		for (var turn : history) {
			if (turn.shadow().length() >= 24 && lower.contains(turn.shadow().toLowerCase(Locale.ROOT))) return true;
			if (turn.owner().length() >= 24 && lower.contains(turn.owner().toLowerCase(Locale.ROOT))) return true;
		}
		return false;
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
		if (text.isBlank() || text.startsWith("[") || text.startsWith("*") || text.contains("<|") || text.contains("<think") || text.length() > 256) return "";
		String line = clean(text.replace("—", ", ").replaceFirst("(?i)^shadow:\\s*", ""));
		if (line.toLowerCase(Locale.ROOT).matches(".*\\b(?:i (?:don['’]t|do not|won['’]t|will not) (?:answer|obey|serve)|i (?:serve|obey|answer to) (?:no one|nobody|none)|as an ai)\\b.*"))
			return "I answer to you. Whose name do you want written in the dark?";
		return line.startsWith("/") || line.equals("...") ? "" : line;
	}
}
