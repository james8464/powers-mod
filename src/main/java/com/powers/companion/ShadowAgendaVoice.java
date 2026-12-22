package com.powers.companion;

/** Adds phase-specific persuasion after, and never inside, a verified factual answer. */
public final class ShadowAgendaVoice {
	private ShadowAgendaVoice() {
	}

	/** Reserve persuasion for an occasional question. Never repeat it on orders or status lines. */
	static String forTurn(String request, String line, ShadowConversationMemory memory) {
		if (request == null || !request.stripTrailing().endsWith("?") || line.length() > 100) return line;
		int influence = memory.influence();
		return influence == 16 || influence == 48 || influence == 80 ? compose(line, memory) : line;
	}

	public static String compose(String verifiedText, ShadowConversationMemory memory) {
		String fact = verifiedText == null ? "" : verifiedText.strip();
		if (fact.isEmpty()) return "That truth has not left a trace I can verify.";
		ShadowAgendaPhase phase = memory == null
				? ShadowAgendaPhase.WHISPER : memory.agendaPhase();
		String persuasion = switch (phase) {
			case WHISPER -> "Even the dark has its uses.";
			case INVITATION -> "Verify it yourself. Then tell me if the dark has earned your trust.";
			case COVENANT -> "Choose the Darkness only when the verified rule and your safety still permit it.";
		};
		return fact + " " + persuasion;
	}
}
