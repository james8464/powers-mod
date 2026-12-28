package com.powers.companion;

import com.powers.knowledge.KnowledgeAnswer;
import com.powers.knowledge.KnowledgeService;
import com.powers.player.PlayerPowers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;
import java.util.function.Supplier;

/** Owns Shadow conversation persistence and private/global message delivery. */
final class ShadowCompanionMessaging {
	private ShadowCompanionMessaging() {
	}

	/** One synchronous conversation turn. A cheap answer need not probe the world at all. */
	static Supplier<String> turnScene(Supplier<String> capture) {
		return new Supplier<>() {
			private String snapshot;

			@Override
			public String get() {
				if (snapshot == null) snapshot = capture.get();
				return snapshot;
			}
		};
	}

	static void explainLock(ServerPlayer owner) {
		owner.sendSystemMessage(Component.literal(
				"Shadow answers at Darkness rank " + PrivateCompanionRules.FIRST_SHADOW_RANK
						+ " or higher while you carry the Shadow Sword.")
				.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
	}

	static void answer(ServerPlayer owner, String question) {
		UUID ownerId = owner.getUUID();
		if (question.strip().equalsIgnoreCase("mind status")) {
			owner.sendSystemMessage(Component.literal(ShadowLocalDialogue.status()));
			return;
		}
		String briefing = ShadowFieldGuide.answer(owner, question);
		if (!briefing.isEmpty()) {
			// Live observations and the owner's journal stay out of shared chat and later model prompts.
			replyPrivate(owner, briefing);
			return;
		}
		var session = PrivateCompanionManager.session(ownerId);
		if (session != null) {
			String advice = session.hunt.answer(question, owner.level().getServer().getTickCount());
			if (advice.isEmpty()) advice = session.battle.answer(owner, session.body, question);
			if (!advice.isEmpty()) {
				privateTurn(owner, question, advice);
				return;
			}
			String reason = session.takeExplanation(question, owner.level().getServer().getTickCount());
			if (reason != null) {
				replyAndRemember(owner, question, reason);
				return;
			}
		}
		var memory = ShadowCompanionStore.get(owner).memory();
		String rule = ShadowBattleMemory.amethystQuestion(question, memory.turns());
		if (!rule.isEmpty()) {
			privateTurn(owner, question, rule);
			return;
		}
		String testimony = BellwakeWitness.answer(question, memory.turns(), () -> PlayerPowers.get(owner).realmMemories());
		if (!testimony.isEmpty()) {
			// Only personal motives invite improvisation, once the player knows the entire account.
			if (BellwakeWitness.opinion(question) && !PrivateCompanionManager.isRevealed(ownerId)
					&& com.powers.realm.Bellwake.complete(PlayerPowers.get(owner).realmMemories())
					&& ShadowLocalDialogue.answer(owner, question, "Your own motive at Bellwake. " + testimony,
							testimony, () -> ShadowScene.capture(owner))) return;
			// Keep progress and the identity of the missing witness private, even for a revealed Shadow.
			ShadowCompanionStore.update(owner, state -> state.withMemory(
					state.memory().remember(question, testimony).advanceAgenda(question)));
			replyPrivate(owner, testimony);
			return;
		}
		if (ShadowDialogueEngine.failureQuestion(question)) {
			var recent = com.powers.knowledge.MagicAttemptJournal.global().latestFailure(
					ownerId, question, owner.level().getGameTime());
			replyAndRemember(owner, question, recent.map(com.powers.knowledge.MagicDiagnosticAnswer::text)
					.orElse("I saw no spell fail. Try it again while I’m watching."));
			return;
		}
		var scene = turnScene(() -> ShadowScene.capture(owner));
		String personal = ShadowLocalDialogue.quickAnswer(owner, question, memory, scene);
		if (!personal.isEmpty()) {
			privateTurn(owner, question, personal);
			return;
		}
		String definition = KnowledgeService.actionDefinition(owner, question);
		if (!definition.isEmpty()) {
			replyAndRemember(owner, question, definition);
			return;
		}
		if (ShadowLocalDialogue.enabled()) {
			KnowledgeAnswer knowledge = KnowledgeService.answer(owner, question);
			String offline = spokenAnswer(knowledge);
			if ("recipe".equals(knowledge.entryId()) || "recent_magic_diagnostic".equals(knowledge.entryId())
					|| !com.powers.knowledge.KnowledgeRemoteRules.mayFallback(question, 0.0)) {
				privateTurn(owner, question, offline);
				return;
			}
			String fact = knowledge.confidence() >= 0.5 && !"registry".equals(knowledge.entryId())
					&& !"context".equals(knowledge.entryId()) ? spokenAnswer(knowledge) : "";
			if (!ShadowLocalDialogue.answer(owner, question, fact, offline, scene)) {
				privateTurn(owner, question, offline);
			}
			return;
		}
		long callbackEpoch = com.powers.util.ServerCallbackGate.capture(owner.level().getServer());
		KnowledgeService.answerAsync(owner, ShadowChatContext.contextualize(owner, question)).thenAccept(answer ->
				com.powers.util.ServerCallbackGate.execute(callbackEpoch, server -> {
					ServerPlayer current = server.getPlayerList().getPlayer(ownerId);
					if (current == null || current.connection == null || current.isRemoved()
							|| !PrivateCompanionManager.requested(ownerId)) return;
					replyAndRemember(current, question, spokenAnswer(answer));
				}));
	}

	static void privateTurn(ServerPlayer owner, String request, String line) {
		ShadowCompanionStore.update(owner, state -> state.withMemory(
				state.memory().remember(request, line).advanceAgenda(request)));
		replyPrivate(owner, line);
	}

	static void rememberFailure(ServerPlayer owner, String reason) {
		ShadowCompanionStore.update(owner, state -> state.withMemory(
				state.memory().rememberFailure(reason)));
	}

	static void replyAndRemember(ServerPlayer owner, String request, String line) {
		var memory = ShadowCompanionStore.get(owner).memory();
		String voiced = ShadowAgendaVoice.forTurn(request, line, memory);
		ShadowCompanionStore.update(owner, state -> state.withMemory(
				state.memory().remember(request, voiced).advanceAgenda(request)));
		reply(owner, voiced);
	}

	static void reply(ServerPlayer owner, String line) {
		deliver(owner, line, null);
	}

	static void replyPrivate(ServerPlayer owner, String line) {
		owner.sendSystemMessage(chatLine(owner.getScoreboardName(), line));
	}

	static void callout(ServerPlayer owner, String spoken, String visual, boolean critical) {
		deliver(owner, spoken, Component.literal(visual).withStyle(critical
				? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
	}

	private static void deliver(ServerPlayer owner, String line, Component overlay) {
		Component message = chatLine(owner.getScoreboardName(), line);
		if (!PrivateCompanionManager.isRevealed(owner.getUUID())) {
			sendReply(owner, message, overlay);
			return;
		}
		for (ServerPlayer recipient : owner.level().getServer().getPlayerList().getPlayers()) {
			sendReply(recipient, message, overlay);
		}
	}

	static void broadcastAddress(ServerPlayer owner, String line) {
		Component message = Component.literal("<" + owner.getScoreboardName() + "> shadow, " + line)
				.withStyle(ChatFormatting.GRAY);
		owner.level().getServer().getPlayerList().broadcastSystemMessage(message, false);
	}

	private static void sendReply(ServerPlayer recipient, Component message, Component overlay) {
		recipient.sendSystemMessage(message);
		if (overlay != null) recipient.sendSystemMessage(overlay, true);
	}

	static Component chatLine(String owner, String line) {
		return Component.literal("Shadow of " + owner + ": ")
				.withStyle(ChatFormatting.BLACK, ChatFormatting.BOLD)
				.append(Component.literal(line).withStyle(style -> style.withColor(ChatFormatting.GRAY).withBold(false)));
	}

	static String spokenAnswer(KnowledgeAnswer answer) {
		String text = answer.answer().strip();
		if (text.isEmpty() || answer.entryId().isEmpty() && answer.confidence() == 0
				&& text.startsWith("I cannot verify")) {
			return "The dark is quiet on that one. Give me a name, a spell or something I can see.";
		}
		if (answer.registryIds().isEmpty()) return text;
		return switch (answer.entryId()) {
			case "registry" -> "I know that name. You’ll find it under " + answer.registryIds().getFirst() + ".";
			case "recipe" -> "I found these recipe names in this world. " + String.join(", ", answer.registryIds()) + ".";
			case "context" -> "I can make out " + String.join(", ", answer.registryIds()).replace('=', ' ') + ".";
			default -> text;
		};
	}
}
