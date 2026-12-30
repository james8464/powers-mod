package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.ColourKingdom;
import com.powers.realm.ExileRecord;
import com.powers.realm.RefugeBell;
import com.powers.realm.KeepersEscape;
import com.powers.realm.LarkspurSiege;
import com.powers.realm.StarSight;
import com.powers.realm.worldgen.CrystalTreasury;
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

	private static final Pattern LIBRARY = Pattern.compile("\\b(?:great (?:library|register)|library (?:door|riddle|window|gate)|(?:oak|talking) gate|(?:hub|rainbow|crystal) library|"
			+ "(?:lectern|classroom|reading room|archive|dome|library)(?: at the hub| in the (?:great )?library)|"
			+ "(?:where|how do (?:i|we) (?:reach|find|get to)) (?:is |can i find )?(?:the )?library)\\b");

	private static final Pattern LENS=Pattern.compile("\\b(?:(?:hidden |secret |underground )?(?:lens|hub) vault|vault (?:under(?:neath)?|below|beneath) (?:the )?(?:rainbow )?hub"
			+"|(?:counterfeit|fake|false|forged|imitation) crystals?|(?:my|a|the|this|that) crystal(?:s)? (?:is |are )?(?:a )?(?:fake|real|genuine|counterfeit|forged)"
			+"|(?:test|verify|authenticate|check) (?:the |my |this |a )?crystals? (?:for (?:fakes|authenticity)|(?:to see )?if .*real))\\b");
	private static final Pattern EXILE=Pattern.compile("\\b(?:(?:exiled|banished|deposed|lost) (?:yellow )?king|king in exile|(?:yellow|sunspire)(?:'s)? exile"
			+"|exile(?:'s)? (?:throne|roll|seat|lectern)|west watch (?:boots|roll|ledger))\\b");
	private static final Pattern GOLD=Pattern.compile("\\bgold(?:en)? (?:armou?r|suit|boots|chestplate|helmet|leggings)\\b");
	private static final Pattern ALPINE=Pattern.compile("\\b(?:(?:red(?: kingdom)?|emberwatch|alpine)(?:'s)? (?:mountain |hilltop |alpine )?"
			+"(?:observatory|telescope|(?:flour |wind)?mill|market(?:place)?|manor|village|valley|pass)"
			+"|(?:mill|market|manor|telescope|observatory) (?:of|at|in|above|beyond) (?:the )?(?:red|emberwatch)"
			+"|star[ -]?sight|(?:brass |red )?observatory|(?:brass|great) telescope)\\b");

	static boolean bareLandmark(String q) {
		return ALPINE.matcher(q.replaceFirst("^the ","").replaceFirst("[?!. ]+$","")).matches();
	}

	private static final Pattern REFUGE=Pattern.compile("\\b(?:sun ?refuge|(?:use|ring|unlock|learn) (?:the )?refuge bell|shelter bell|yellow (?:refuge|market|outpost|clock tower)|night roll)\\b");

	static Topic landmarkAdvice(String q) {
		if (REFUGE.matcher(q).find() && ShadowOrders.steps(q).size()==1) return Topic.EXILE;
		if (ShadowCinderGuide.matches(q)) return Topic.CINDERS;
		if (LIBRARY.matcher(q).find()) return ShadowOrders.steps(q).size()==1 ? Topic.LIBRARY : Topic.NONE;
		boolean gold=GOLD.matcher(q).find() && q.matches(".*\\b(?:lightning|bolts?)\\b.*");
		boolean lens=LENS.matcher(q).find(), exile=EXILE.matcher(q).find(), alpine=ALPINE.matcher(q).find();
		if (gold || lens || exile || alpine) {
			if (ShadowOrders.steps(q).size()!=1 || q.matches(".*\\b(?:craft|recipe|charge|recharge|cooldown|larkspur|lock[- ]?up|"
					+"watch ?post|(?:blue|red|orange) (?:crystal )?vault|you (?:please )?(?:attack|lead|bring|take|use|cast|guard|strike|follow))\\b.*")) return Topic.NONE;
			return lens ? Topic.LENS : gold || exile ? Topic.EXILE : Topic.ALPINE;
		}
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

	static String exile(String q,List<String> log) {
		if (REFUGE.matcher(q).find()) return RefugeBell.guide(log,q.contains("where") || q.contains("reach"));
		if (GOLD.matcher(q).find()) {
			if (log.contains(ExileRecord.COMPLETE)) return ExileRecord.guide(log);
			if (!log.contains(ExileRecord.READ))
				return "Earn the west watch’s trust first. Full gold armour then adds 10% to your direct Lightning Strike damage. "+ExileRecord.guide(log);
		}
		if (q.matches(".*\\b(?:where|find|reach|directions|route|get to)\\b.*")) return ExileRecord.guide(List.of());
		return ExileRecord.guide(log);
	}

	static String alpine(String q,List<String> log) {
		String fork="From Ember Lodge go west. Turn north at -116, 88, -4521. Follow the pines to the fork at -231, 101, -4549. ";
		if (q.contains("mill")) return fork+"Go south to the rose fountain. Follow the white road west and take the south branch to the mill at -305, 97, -4489.";
		if (q.contains("market")) return fork+"Go north into the orchard. Turn west at -231, 107, -4611. The stalls begin beyond -269, 102, -4611.";
		if (q.matches(".*\\b(?:manor|village|valley|pass)\\b.*") && !q.contains("observatory"))
			return fork+"Stay north through the red orchard to the manor door at -231, 108, -4619.";
		if (log.contains(StarSight.COMPLETE) && q.matches(".*\\bstar[ -]?sight\\b.*") && !q.contains("observatory"))
			return "Raise a plain spyglass. Put away the Light or Dark crystal. I’ll mark the nearest invisible monster in clear sight within 24 blocks. Walls hide it. Players stay hidden.";
		return fork+"Go south to the roses, then west over the high bridge. Stand at -397, 132, -4565. Aim a plain spyglass west and up through the blue eyepiece at the far window.";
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

	static String treasury(boolean middle,double x,double z) {
		if (middle && Math.hypot(x-19,z+3092)<12)
			return "Touch the coloured wool here with an empty hand. Only you see your stones. To stash one, take it to the Ender chest between Indigo and Violet.";
		String desk=CrystalTreasury.DESK.toShortString();
		if (middle && Math.hypot(x-CrystalTreasury.DESK.getX(),z-CrystalTreasury.DESK.getZ())<6)
			return "Use the desk or any glass lens empty-handed. ◆ means carried, ◇ a gift claimed, + a throne rubbing alone. Only you see the tally. The Ender chest opposite keeps your stones safe.";
		return "Between Indigo and Violet in the Rainbow Hub. Use the copper desk at "+desk
				+" or any of the seven glass lenses with an empty hand. They count what you carry. Stash the rest in the Ender chest opposite at "+CrystalTreasury.CHEST.toShortString()+".";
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
