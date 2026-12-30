package com.powers.companion;

import com.powers.realm.CinderCountermand;
import java.util.List;
import java.util.regex.Pattern;

/** Sunspire's south moat is an entrance. The water below the throne bridge has its own exits. */
final class ShadowCinderGuide {
	private ShadowCinderGuide() {}

	private static final Pattern COURT=Pattern.compile("\\b(?:court of cinders|cinders? (?:court|stairs?|staircase|bridge|throne|crossing)"
			+"|gold(?:en)? (?:disguise|patrol)|(?:yellow|sunspire)(?:'s)? (?:undercover|(?:secret|hidden) (?:stairs?|staircase|throne|court|entrance)|throne bridge)"
			+"|(?:secret|hidden) (?:stairs?|staircase|throne(?: room)?|court) (?:at|in|under|beneath) (?:the )?(?:yellow|sunspire))\\b");
	private static final Pattern FORGERY=Pattern.compile("\\b(?:(?:fake|false|counterfeit) orange(?: crystal)?"
			+"|(?:stop|disarm|defuse|disable|deal with) (?:the |this )?(?:stolen orange|(?:fake|false) crystal)"
			+"|(?:show|give|prove) (?:the )?(?:assistant|guard) (?:my |the )?(?:real )?orange crystal)\\b");
	private static final Pattern YELLOW=Pattern.compile("\\b(?:sunspire|yellow(?! (?:wool|dye|concrete|armou?r|stone|crystal|tulips?|sword)))\\b");
	private static final Pattern FACE=Pattern.compile("\\b(?:stolen face|(?:sunspire|yellow|cinder|false|fake|disguised) (?:impost[eo]r|infiltrator|watchman)"
			+"|(?:impost[eo]r|infiltrator) (?:in|under|at) (?:the )?(?:sunspire|yellow|cells|court of cinders)"
			+"|(?:counter|prevent|block|stop|cancel|interrupt) (?:the )?(?:first )?vessel(?:'s| from)? (?:stealing|power theft|theft)"
			+"|(?:spyglass|glass) (?:to stop|against) (?:the )?(?:first )?vessel)\\b");
	private static final Pattern WATER=Pattern.compile("\\b(?:swim(?:ming)?|moat|river gate|water (?:entrance|route)|breach in the wall"
			+"|(?:sneak|slip) in(?:to)?|(?:broken|breached) (?:wall|buttress)|(?:without|avoid(?:ing)?) (?:crossing |using )?(?:the )?(?:south )?bridge)\\b");
	private static final Pattern FALL=Pattern.compile("\\b(?:fell|fallen|fall(?:ing)?|dropped|pool|swim|water|drowning|flooded)\\b");
	private static final Pattern DROP=Pattern.compile("^(?:i|we)(?:'ve| have)? (?:fell|fallen|dropped) (?:off|from|under|below|into|through) ");
	private static final Pattern EXIT=Pattern.compile("\\b(?:leave|exit|escape|get (?:back )?out|way out|back to (?:the )?(?:street|surface))\\b");

	static boolean fell(String q) {
		return DROP.matcher(q).find() && COURT.matcher(q).find() && ShadowOrders.steps(q).size()==1;
	}

	static boolean matches(String q) {
		if (!FACE.matcher(q).find() && !COURT.matcher(q).find() && !FORGERY.matcher(q).find()
				&& !(YELLOW.matcher(q).find() && WATER.matcher(q).find())) return false;
		return ShadowOrders.steps(q).size()==1 && !q.matches(".*\\b(?:larkspur|draw ?bridge|water breathing|swim speed|"
				+"swim faster|recipe|craft|(?:yellow|sunspire) (?:camp|keep|crystal|force ?field)|(?:fake|false) orange (?:tulips?|wool|dye))\\b.*");
	}

	// Resolve a short plea only inside the actual submerged basin. A request to
	// pull the owner out, or any other command, stays with the normal order parser.
	static String nearby(String question,double x,double y,double z) {
		if (question==null || question.length()>ShadowRequest.MAX_MESSAGE_LENGTH || x<1145 || x>=1210) return "";
		if (x<1176 && y>=-43 && y<=-28 && z>=-3096 && z< -3051
				&& ShadowFieldGuide.normalize(question).matches("(?:(?:i fell|i'm stuck|i'm drowning)[, ]+)?(?:how (?:do|can) (?:i|we) (?:get out|get back up|escape)"
				+"|where(?:'s| is) (?:the )?(?:exit|way out)|which way (?:out|up))(?: of (?:here|the water|this pool))?[?!. ]*"))
			return rescue(x);
		if (y>=59 && y<=72 && z>=-2844 && z<=-2784
				&& ShadowFieldGuide.normalize(question).matches("(?:where(?:'s| is) (?:the )?(?:swim[- ]in (?:route|entrance)|breach)"
				+"|(?:how|where) (?:do|can) (?:i|we) swim (?:in|through))(?: (?:by|near|under) (?:the )?(?:south )?bridge)?[?!. ]*"))
			return moat(x,z);
		return "";
	}

	private static String rescue(double x) {
		boolean east=x>=1160.5;
		return "Surface. Swim "+(east?"east to X 1176":"west to X 1144")+". Follow the lit ledge to Z -3054. "
				+"Climb north at X "+(east?1179:1141)+", turn back up the next flight and take the gallery south to the bridge.";
	}

	private static String moat(double x,double z) {
		String start=x>=1189 && x<1207 && z>=-2842 && z<=-2809 ? ""
				: "Go east of Yellow’s south bridge. Enter the moat at 1202, 62, -2810. ";
		return start+"Swim north. Follow the bend left beneath the planks. Climb out at 1192, 63, -2842. "
				+"For the wall walk, turn east at Z -2844.";
	}

	static String route(String q,List<String> log,boolean middle,double x,double z) {
		if (FACE.matcher(q).find()) return com.powers.realm.StolenFace.guide(log);
		boolean court=COURT.matcher(q).find();
		if (court && FALL.matcher(q).find()) return rescue(middle?x:1161);
		if (!court && WATER.matcher(q).find()) return moat(middle?x:0,z);
		if (EXIT.matcher(q).find()) return "Cross the bridge south. Take either stair down beside the split sun. "
				+"Follow the gold line south to 1160, 10, -2993. Turn east and follow the copper up to the street.";
		if (FORGERY.matcher(q).find() || q.matches(".*\\b(?:gold|golden|armou?r|fuse|brush|assistant|trial|disguise|bomb|reward|happened)\\b.*"))
			return CinderCountermand.guide(log);
		return "From Sunspire’s south street, turn east at 1170, 65, -2993. Look for the gold post. "
				+"Follow copper down past the hanging lamps, then gold north. Climb beside the split sun. "
				+"Full gold armour. Empty main hand on the lodestone at "+CinderCountermand.ENTRY.toShortString()+".";
	}
}
