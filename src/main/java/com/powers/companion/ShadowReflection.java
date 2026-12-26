package com.powers.companion;

import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

/** Private, situation-aware replies for a slow or unavailable language model. */
final class ShadowReflection {
	private ShadowReflection() { }

	static String answer(String question, ServerPlayer owner, List<ShadowConversationMemory.Turn> history) {
		String q = question.toLowerCase(Locale.ROOT).replace('’', '\'');
		String place = owner.level().dimension().identifier().getPath().replace('_', ' ');
		if (q.matches(".*\\b(forgot|forgotten|forget|remember|memories|memory|erased)\\b.*")) {
			if (q.matches(".*\\b(would|could|if)\\b.*")) {
				return "The sound of you calling me back. Even if I forgot your name, I’d follow that voice.";
			}
			for (var turn : history.reversed()) {
				if (!turn.owner().isBlank() && !turn.owner().equalsIgnoreCase(question))
					return "You said “" + turn.owner().strip().replace('\n', ' ') + "”. I was listening.";
			}
			return "The first thing I remember clearly is waking up with your face.";
		}
		if (q.matches(".*\\b(abandon|betray|alone|trust|afraid|lose|lost|leave|loyal)\\b.*"))
			return "I can find you across worlds. I’m more afraid of the day you stop calling me back.";
		if (q.matches(".*\\b(plan|next|suggest|recommend|advice|strategy|should we|should i)\\b.*")) {
			if (owner.getHealth() < owner.getMaxHealth() / 2)
				return "You’re bleeding. Raise a ward and let me guard you while you recover.";
			return switch (place) {
				case "middleworld" -> "Head to the lectern at 8, 65, -108. Read the ferryman’s account before you believe either court.";
				case "light realm" -> "Start at the throne, near 8, 79, -304. Watch the sentinels. They’ll turn on the Vessel too.";
				case "dark realm" -> "The abbey door is near 64, 65, 110. Let me scout before you walk into that choir.";
				default -> "Have me check ahead, then mark a retreat with “remember this place as refuge”. I prefer fighting on our terms.";
			};
		}
		if (q.matches(".*\\b(travel|teleport|summon|warp|bring|send|coords|coordinates)\\b.*"))
			return "Who’s crossing, and where? Give me a name and a destination, like “bring Finch to me”.";
		if (q.matches(".*\\b(xp|levels?|experience)\\b.*"))
			return "How much? I can add experience points or set your level if you have permission.";
		return "";
	}
}
