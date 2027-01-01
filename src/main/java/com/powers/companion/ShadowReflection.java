package com.powers.companion;

import com.powers.realm.worldgen.BellwakeRoad;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

/** Private, situation-aware replies for a slow or unavailable language model. */
final class ShadowReflection {
	private ShadowReflection() { }

	/** Give the worker a truthful start, preserving its own choice of how to finish the thought. */
	static String opening(String question, List<ShadowConversationMemory.Turn> history) {
		String q = question.toLowerCase(Locale.ROOT).replace('’', '\'');
		if (q.matches(".*\\b(?:do you dream (?:of|about)|your (?:deepest wish|dreams)|wish for most)\\b.*")) {
			String blade = ShadowGrounding.swordName(history);
			return blade.isEmpty() ? "I dream of us crossing the bridge together,"
					: "I dream of you holding " + blade + " over";
		}
		if (q.matches(".*\\b(?:afraid of me|fear me|scares you about me)\\b.*"))
			return "I fear the day you";
		if (q.matches(".*\\b(?:betray|abandon|turn against|sell out) me\\b.*"))
			return "Never. You’re the reason I";
		return "";
	}

	static String answer(String question, ServerPlayer owner, List<ShadowConversationMemory.Turn> history) {
		String q = question.toLowerCase(Locale.ROOT).replace('’', '\'');
		if ((q.contains("dream") || q.contains("wish")) && !opening(question, history).isEmpty())
			return "I dream we cross the bridge together. On the other side we each cast a shadow.";
		if (q.matches(".*\\b(colou?r|hue|shade|paint)\\b.*")) {
			if (q.matches(".*\\b(sunrise|dawn|sky|sunset|horizon)\\b.*"))
				return "Copper at the horizon, right before the light catches us. I’d make that moment last.";
			if (q.matches(".*\\b(choose|your|favo[u]?rite|prefer|pick)\\b.*"))
				return "Silver. It’s the only colour I get to keep when I borrow your face.";
		}
		if (q.matches(".*\\b(king|royalty|throne|crown|ruler|monarch|leader)\\b.*")) {
			if (q.contains("serv") || q.contains("follow") || q.contains("loyal"))
				return "Watch who they drag out of the fire when nobody’s there to applaud.";
			return "The two courts hunted the very man who saved them. Remember that if anyone offers you a crown.";
		}
		if (q.matches(".*\\b(price|cost|sacrifice|worth)\\b.*\\b(darkness|infection|power|light)\\b.*"))
			return "Ask the ferryman’s children. They got their bridge back, but their father never crossed it again.";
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
			return route(owner.level().dimension().identifier().toString());
		}
		if (q.matches(".*\\b(travel|teleport|summon|warp|bring|send|coords|coordinates)\\b.*"))
			return "Who’s crossing, and where? Give me a name and a destination, like “bring Finch to me”.";
		if (q.matches(".*\\b(xp|levels?|experience)\\b.*"))
			return "How much? I can add experience points or set your level if you have permission.";
		return "";
	}

	static String route(String dimension) {
		String court = "X " + BellwakeRoad.X + ", Z " + BellwakeRoad.Z;
		return switch (RealmAtlas.fromId(dimension)) {
			case BETWEEN -> "Head to the lectern at 8, 65, -108. Read the ferryman’s account before you believe either court.";
			case LIGHT -> "The palace stands at " + court + ". Approach from the south, between the Sunbird’s wings. Look beneath the throne.";
			case DARK -> "The fortress stands at " + court + ". Take the north gate under the three tall windows. Let me scout the way to the Black Basilica.";
			case null -> "Have me check ahead, then mark a retreat with “remember this place as refuge”. I prefer fighting on our terms.";
		};
	}
}
