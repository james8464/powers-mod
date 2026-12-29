package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KeepersEscape;
import com.powers.realm.LarkspurSiege;
import java.util.List;
import java.util.regex.Pattern;

import static com.powers.companion.ShadowFieldGuide.normalize;

/** The sentries’ routes and Yellow’s intervention in the Dark Herald fight. */
final class ShadowWatchGuide {
	private ShadowWatchGuide() {}

	static final Pattern KEEPER = Pattern.compile("\\b(?:bridge[ -]?keeper|the keeper(?!'s tally)|keeper'?s (?:bell|escape|refuge|poppy|charge|brother)"
			+ "|(?:battery|refuge) bell|sally (?:port|gate)|rear gate|gold (?:inlay|floor tile)|steady (?:the |his |this )?(?:shield )?charge"
			+ "|(?:take|bring|deliver|offer|give|use) (?:a |the |this |my |one )?poppy|after (?:winning )?(?:the )?(?:yellow |larkspur )?siege)\\b");
	private static final Pattern CAMP_SITE = Pattern.compile("\\b(?:(?:yellow(?: kingdom)?|sunspire)(?:'s)? "
			+ "(?:(?:border|military|army|field|guard) )?(?:camp|encampment|tents?)|border camp"
			+ "|(?:camp|encampment|tents?) (?:in|near|at|outside|west of|on) (?:the )?(?:sunspire|yellow))\\b");
	private static final Pattern LOCKUP_SITE = Pattern.compile("\\b(?:(?:yellow|sunspire|camp)(?:'s)? (?:lock[- ]?up|prison(?:ers?)?|jail)"
			+ "|lock[- ]?up (?:escape|prisoners?|switch)|escape (?:from )?(?:the )?lock[- ]?up"
			+ "|middle switch(?=(?: do| work| first| next| again)?[?!. ]*$))\\b");
	private static final Pattern REGENT = Pattern.compile("\\b(?:dark(?:ness)? herald|herald of darkness|veiled regent|king of darkness)\\b");
	private static final Pattern RESCUER = Pattern.compile("\\b(?:friends?|all(?:y|ies)|team[ -]?mates?|partner|another player|"
			+ "someone else|for (?:him|her|them)|yellow|intercept|rescue|(?:protect|save|guard|shield) (?!m(?:e|yself)\\b))\\b");

	private static final Pattern LIBRARY = Pattern.compile("\\b(?:great (?:library|register)|(?:hub|rainbow|crystal) library|"
			+ "(?:lectern|classroom|reading room|archive|dome|library)(?: at the hub| in the (?:great )?library)|"
			+ "(?:where|how do (?:i|we) (?:reach|find|get to)) (?:is |can i find )?(?:the )?library)\\b");

	static Topic landmarkAdvice(String q) {
		if (LIBRARY.matcher(q).find()) return ShadowOrders.steps(q).size()==1 ? Topic.LIBRARY : Topic.NONE;
		if (ShadowCinderGuide.matches(q)) return Topic.CINDERS;
		boolean camp=CAMP_SITE.matcher(q).find(),regent=REGENT.matcher(q).find(),lockup=LOCKUP_SITE.matcher(q).find();
		if (!camp && !regent && !lockup && !q.contains("yellow")) return Topic.NONE;
		if (ShadowOrders.steps(q).size()!=1 || q.matches(".*\\b(?:you (?:please )?(?:guard|attack|shield|protect|take|lead|bring|cast|free|flip|pull)"
				+ "|light herald|aureate witness|first vessel|energy beam|laser vision|watch ?post|throne|rainbow hub|recipe"
				+ "|(?:red|green|blue|orange|violet|indigo) border camp)\\b.*")) return Topic.NONE;
		if (lockup || camp && q.matches(".*\\b(?:prisoners?|captives?|cells?|middle switch|escape|jail|lock[- ]?up)\\b.*"))
			return Topic.LOCKUP;
		if (camp && q.matches(".*\\b(?:where|directions|which way|find|reach|path|road|route|turn|entrance|gate|map|"
				+ "get (?:to|into|there)|how far|show me)\\b.*")) return Topic.CAMP;
		boolean beam=q.matches(".*\\b(?:beams?|ray|shot|parry)\\b.*");
		boolean help=q.matches(".*\\b(?:catch|intercept|protect|shield|save|rescue|guard|block)\\b.*");
		if (regent && (beam || help && RESCUER.matcher(q).find())
				|| beam && q.matches(".*\\byellow\\b(?! beam).*") && (help || q.contains("herald")))
			return Topic.HERALD;
		return Topic.NONE;
	}

	static String keep(String question, List<String> log, boolean inside) {
		String q=normalize(question);
		boolean won=log.contains(LarkspurSiege.COMPLETE);
		if (KEEPER.matcher(q).find() || won && q.matches(".*\\b(?:battery|batteries|banks|cells|next|what now)\\b.*")
				&& !q.matches(".*\\b(?:repair|mend|gold ingot|charge|restore)\\b.*")) {
			String first=won && !KeepersEscape.started(log)
					? "Behind the throne’s left guard, turn west. The bell is on your right inside the battery. " : "";
			return first+KeepersEscape.guide(log);
		}
		if (q.matches(".*\\b(?:shield|force ?field|battery|batteries|levers?|repair|gold|mend)\\b.*"))
			return "Pass the left guard at the throne. Behind him, turn west. Light all three banks with the levers. "
					+ "Touch the lodestone at 922, 100, -3547 with a gold ingot. It mends twelve points. It buys you no time.";
		if (q.matches(".*\\b(?:siege|cannons?|guns?|vessel|ridge|defend)\\b.*")) {
			if (won && q.matches(".*\\b(?:won|win|happened|again|reward)\\b.*"))
				return "You broke both seals. They heard the warning below. Fight the memory again if you like. They pay only once.";
			return "Take the ladder inside the east gate tower. Ring the bell at 973, 117, -3493. Each gunner must join. "
					+ "When its hand catches fire, press both stone buttons within twelve seconds. Keep the three shield banks lit for six more.";
		}
		String road=inside ? "" : "From Yellow’s north bridge, turn west at Z -3355. Follow the lamps uphill. ";
		return road+"Empty your main hand. Ring the bell at 949, 100, -3478. Keep the gap clear. "
				+ "If the winch stops, either bell will start it again. The inner bell is at 943, 100, -3491.";
	}

	static String herald(String question,boolean equipped) {
		String q=normalize(question);
		if (!RESCUER.matcher(q).find())
			return "If the Veiled Regent marks you, move more than two blocks or face him with Orange. Yellow catches the beam for someone else.";
		if (q.startsWith("why ") && q.matches(".*\\b(?:didn't|couldn't|wouldn't|fail(?:ed)?|did not|miss(?:ed)?)\\b.*"))
			return "A dodge, parry or ward spares your energy. Check your offhand, the ten-second cooldown and your 40 energy. You can’t save someone you’ve just fought.";
		return "In the Dark Herald’s court, "+(equipped?"keep Yellow in your offhand":"put the Yellow Crystal in your offhand")
				+". Crouch within five blocks of your marked friend. Keep both in sight until he fires. Share a team, or both crouch without teams. A catch costs 40 energy.";
	}

	static String camp(boolean middle,double x,double z) {
		if (middle && Math.hypot(x-836.5,z+3135.5)<4)
			return "You’re beside the map table. Use an empty hand to check the sentry’s roll.";
		if (middle && Math.abs(x-834)<=22 && z>=-3163 && z<=-3104)
			return "You’ve reached Yellow’s camp. Look east of the water cauldron. Use the map table at 836, 86, -3136 with an empty hand.";
		if (middle && Math.abs(x-834)<=6 && z>-3104 && z<=-3058)
			return "Follow the yellow banners north up the steps. The gate is at 834, -3104. Keep going to the map at 836, 86, -3136.";
		var yellow=ColourKingdom.YELLOW;
		String start=middle && Math.hypot(x-yellow.x(),z-yellow.z())<512 ? "" : "Take Yellow’s gate in the Rainbow Hub. ";
		return start+"Follow Sunspire’s west road to 834, 78, -3064. Turn north to the camp gate at 834, -3104. The map table is at 836, 86, -3136.";
	}
}
