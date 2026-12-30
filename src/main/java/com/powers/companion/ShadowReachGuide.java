package com.powers.companion;

import com.powers.realm.StillSeaTrial;
import com.powers.realm.WhiteRescue;
import com.powers.realm.WhiteWitness;
import com.powers.realm.worldgen.StillSea;

import java.util.List;
import java.util.regex.Pattern;

final class ShadowReachGuide {
	private ShadowReachGuide() {}

	private static final Pattern REACH = Pattern.compile("\\b(?:white (?:reach|horizon)|still sea(?:'s)? witness"
			+ "|(?<!aureate )witness (?:on|in|of|at|from|by) (?:the )?still sea"
			+ "|(?:seven|7)(?: (?:rulers|shades|figures|shadows))? (?:(?:take|took) (?:(?:their |the )?crystals back|back (?:their |the )?crystals)"
			+ "|(?:reclaim(?:ed)?|withdraw|withdrew) (?:their |the )?crystals))\\b");
	private static final Pattern EXIT_REACH = Pattern.compile("\\b(?:exit|way out|way back|return (?:stone|path|trip)|"
			+ "(?:i|we|to) (?:leave|escape|return (?:home|to the still sea|from)|(?:go|get|walk|head) (?:out|back|home)))\\b(?! to (?:the )?white)");
	private static final Pattern RESCUE=Pattern.compile("\\b(?:white rescue|(?:rescue|save|escort|help|bring) (?:the )?(?:white |stranded |mirror |forgotten )?(?:sentinel|guard|witness)"
			+" (?:home|from (?:the )?still sea|at (?:the )?white reach)|white reach (?:helper|rescue|runner|guard|tide))\\b");
	private static final Pattern TASK=Pattern.compile("\\b(?:rescue|save|escort|hold back|east gold|west gold|runner|helper|bring (?:the )?(?:guard|sentinel|witness) home)\\b");

	static boolean matches(String q) {
		return REACH.matcher(q).find() || RESCUE.matcher(q).find();
	}

	static String answer(String q,List<String> log) {
		if (EXIT_REACH.matcher(q).find())
			return "Use the lodestone at "+StillSea.WITNESS_RETURN.toShortString()+" with an empty main hand. It takes you back to the Still Sea.";
		if (RESCUE.matcher(q).find() || TASK.matcher(q).find()) return WhiteRescue.guide(log);
		String advice=WhiteWitness.guide(log);
		if (!log.contains(StillSeaTrial.COMPLETE) || (log.contains(WhiteWitness.KEEP) || log.contains(WhiteWitness.LEND))
				&& q.matches(".*\\b(?:where|directions|return to|(?:go|get|walk|head)(?: back)? to|find|enter|visit)\\b.*"))
			return advice+" Brush the gold-marked stone at "+StillSea.WITNESS_STONE.toShortString()+", south of the landing.";
		return advice;
	}
}
