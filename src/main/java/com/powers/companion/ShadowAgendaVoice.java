package com.powers.companion;

/** Adds phase-specific persuasion after, and never inside, a verified factual answer. */
public final class ShadowAgendaVoice {
	private ShadowAgendaVoice() {
	}

	/** Reserve persuasion for an occasional question. Mark the first guard pledge of each phase. */
	static String forTurn(String request, String line, ShadowConversationMemory memory) {
		if (request == null || line.length() > 100) return line;
		int influence = memory.influence();
		boolean newPhase = memory.turns().isEmpty()
				|| ShadowAgendaPhase.fromInfluence(influence - 4) != memory.agendaPhase();
		if (newPhase && request.toLowerCase(java.util.Locale.ROOT).startsWith("guard ")) {
			return compose(line, memory);
		}
		if (!request.stripTrailing().endsWith("?")) return line;
		return influence == 16 || influence == 48 || influence == 80 ? compose(line, memory) : line;
	}

	public static String compose(String verifiedText, ShadowConversationMemory memory) {
		String fact = verifiedText == null ? "" : verifiedText.strip();
		if (fact.isEmpty()) return "The dark is keeping that secret.";
		ShadowAgendaPhase phase = memory == null
				? ShadowAgendaPhase.WHISPER : memory.agendaPhase();
		String persuasion = switch (phase) {
			case WHISPER -> "Remember who came when you called.";
			case INVITATION -> "Test my word. I’ll enjoy watching you admit I was right.";
			case COVENANT -> "Keep yourself alive. We have a throne to steal.";
		};
		return fact + " " + persuasion;
	}
}
