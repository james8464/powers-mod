package com.powers.companion;

import com.powers.knowledge.KnowledgeAnswer;
import com.powers.knowledge.KnowledgeService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

/** Owns Shadow conversation persistence and private/global message delivery. */
final class ShadowCompanionMessaging {
	private ShadowCompanionMessaging() {
	}

	static void answer(ServerPlayer owner, String question) {
		UUID ownerId = owner.getUUID();
		var session = PrivateCompanionManager.session(ownerId);
		if (session != null) {
			String reason = session.takeExplanation(question, owner.level().getServer().getTickCount());
			if (reason != null) {
				replyAndRemember(owner, question, reason);
				return;
			}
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
		List<UUID> online = owner.level().getServer().getPlayerList().getPlayers().stream()
				.map(ServerPlayer::getUUID).toList();
		for (UUID id : PrivateCompanionRules.recipients(owner.getUUID(), online,
				PrivateCompanionManager.isRevealed(owner.getUUID()))) {
			ServerPlayer recipient = owner.level().getServer().getPlayerList().getPlayer(id);
			if (recipient != null) sendReply(recipient, owner, line);
		}
	}

	static void replyPrivate(ServerPlayer owner, String line) {
		sendReply(owner, owner, line);
	}

	static void callout(ServerPlayer owner, String spoken, String visual, boolean critical) {
		List<UUID> online = owner.level().getServer().getPlayerList().getPlayers().stream()
				.map(ServerPlayer::getUUID).toList();
		for (UUID id : PrivateCompanionRules.recipients(owner.getUUID(), online,
				PrivateCompanionManager.isRevealed(owner.getUUID()))) {
			ServerPlayer recipient = owner.level().getServer().getPlayerList().getPlayer(id);
			if (recipient == null) continue;
			sendReply(recipient, owner, spoken);
			recipient.sendSystemMessage(Component.literal(visual).withStyle(critical
					? ChatFormatting.RED : ChatFormatting.DARK_PURPLE), true);
		}
	}

	static void broadcastAddress(ServerPlayer owner, String line) {
		Component message = Component.literal("<" + owner.getScoreboardName() + "> shadow, " + line)
				.withStyle(ChatFormatting.GRAY);
		owner.level().getServer().getPlayerList().broadcastSystemMessage(message, false);
	}

	private static void sendReply(ServerPlayer recipient, ServerPlayer owner, String line) {
		Component prefix = Component.literal("Shadow of " + owner.getScoreboardName() + ": ")
				.withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD);
		recipient.sendSystemMessage(prefix.copy().append(
				Component.literal(line).withStyle(ChatFormatting.GRAY)));
	}

	private static String spokenAnswer(KnowledgeAnswer answer) {
		String text = answer.answer().strip();
		return text.isEmpty() ? "That truth has not yet left a trace I can verify." : text;
	}
}
