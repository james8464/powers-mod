package com.powers.companion;

import com.powers.realm.Blackcap;
import com.powers.realm.CinderCountermand;
import com.powers.realm.IndexOfNight;
import com.powers.realm.GlassProof;
import com.powers.realm.StolenFace;
import com.powers.realm.ReturnShot;
import com.powers.realm.VaultIndex;

import java.util.List;
import java.util.regex.Pattern;

/** Sunspire's south moat is an entrance. The water below the throne bridge has its own exits. */
final class ShadowCinderGuide {
	private ShadowCinderGuide() {}

	private static final Pattern MAKERS=Pattern.compile("\\b(?:third maker|glass proof|copper compass|library (?:key|repair|shortcut)"
			+"|second gate|orange (?:makers?|impost[eo]r|applicants?)|two makers)\\b");
	private static final Pattern VAULT=Pattern.compile("\\b(?:(?:library|archive) vault|vault (?:in|under|of) (?:the )?(?:great )?library|glazier's tally|black carving)\\b");
	private static final Pattern INQUIRY=Pattern.compile("(?:who (?:made nothing|is lying)|which (?:one|maker|hand)|how do i (?:accuse|get back)"
			+"|how do i read (?:it|this)|what (?:do i hold|about the torch)|where is the lever)[?!. ]*");
	private static final Pattern COURT=Pattern.compile("\\b(?:court of cinders|cinders? (?:court|stairs?|staircase|bridge|throne|crossing)"
			+"|gold(?:en)? (?:disguise|patrol)|(?:yellow|sunspire)(?:'s)? (?:undercover|(?:secret|hidden) (?:stairs?|staircase|throne|court|entrance)|throne bridge)"
			+"|(?:secret|hidden) (?:stairs?|staircase|throne(?: room)?|court) (?:at|in|under|beneath) (?:the )?(?:yellow|sunspire))\\b");
	private static final Pattern FORGERY=Pattern.compile("\\b(?:(?:fake|false|counterfeit) orange(?: crystal)?"
			+"|(?:stop|disarm|defuse|disable|deal with) (?:the |this )?(?:stolen orange|(?:fake|false) crystal)"
			+"|(?:show|give|prove) (?:the )?(?:assistant|guard) (?:my |the )?(?:real )?orange crystal)\\b");
	private static final Pattern YELLOW=Pattern.compile("\\b(?:sunspire|yellow(?! (?:wool|dye|concrete|armou?r|stone|crystal|tulips?|sword)))\\b");
	private static final Pattern LODGE=Pattern.compile("\\b(?:(?:violet|purple)(?:'s)? (?:lodge|copyist|balcony|scriptorium)"
			+"|copyist(?:'?s)? (?:house|home|workshop|lodge|balcony|lantern|lesson|test)"
			+"|(?:copyist|scriptorium) (?:at|in|near) (?:the )?(?:rainbow )?hub|where(?: is|'s) (?:the )?copyist(?=[?!. ]*$))\\b");
	private static final Pattern FACE=Pattern.compile("\\b(?:stolen face|(?:sunspire|yellow|cinder|false|fake|disguised) (?:impost[eo]r|infiltrator|watchman)"
			+"|(?:impost[eo]r|infiltrator) (?:in|under|at) (?:the )?(?:sunspire|yellow|cells|court of cinders)"
			+"|(?:two|both|identical|twin) watchmen|(?:men|guys|guards|watchmen|figures) behind (?:the )?(?:tinted |yellow )?glass"
			+"|(?:watchman|guard)(?: is| was|'s) (?:(?:a|the) )?(?:real(?: one)?|fake|impost[eo]r|copy|double)"
			+"|which (?:cell|watchman|pane) (?:moved|jumped|hopped|landed|fogged|misted)|cold note block"
			+"|(?:counter|prevent|block|stop|cancel|interrupt|keep) (?:the )?(?:first )?vessel(?:'s| from)? (?:stealing|(?:taking|copying) (?:my|our|a|the) (?:powers?|abilities|magic)|power theft|theft)"
			+"|(?:first )?vessel (?:keeps |is )?(?:steal(?:s|ing)?|tak(?:es?|ing)) (?:my|our) (?:power|powers|abilities|magic)"
			+"|(?:spyglass|glass) (?:to stop|against) (?:the )?(?:first )?vessel)\\b");
	private static final Pattern CELLS=Pattern.compile("(?:(?:which one|who)(?:(?:'s| is| was) (?:the )?(?:fake|real|copy|impost[eo]r))?"
			+"|(?:which one|who) (?:moved|jumped|landed|hopped) (?:first|second|last|late)|which (?:pane|cell|side|window)"
			+"|where (?:do|should|can) (?:i|we) (?:stand|jump|point|aim)|how (?:do|can) (?:i|we) (?:accuse|tell them apart|try again)"
			+"|why (?:didn't|won't) they (?:move|jump)|do i need (?:a |the )?spyglass)[?!. ]*");
	private static final Pattern PORCH=Pattern.compile("(?:(?:which|what) (?:lantern|hand|post|block|balcony)|where(?:'s| is) (?:the )?(?:balcony|stairs|copper|lantern)"
			+"|what (?:do|should) (?:i|we) do with (?:the|this) (?:copper|lantern|post)|what did (?:the copyist|he) mean)[?!. ]*");
	private static final Pattern WATER=Pattern.compile("\\b(?:swim(?:ming)?|moat|river gate|water (?:entrance|route)|breach in the wall"
			+"|(?:sneak|slip) in(?:to)?|(?:broken|breached) (?:wall|buttress)|(?:without|avoid(?:ing)?) (?:crossing |using )?(?:the )?(?:south )?bridge)\\b");
	private static final Pattern FALL=Pattern.compile("\\b(?:fell|fallen|fall(?:ing)?|dropped|pool|swim|water|drowning|flooded)\\b");
	private static final Pattern DROP=Pattern.compile("^(?:i|we)(?:'ve| have)? (?:fell|fallen|dropped) (?:off|from|under|below|into|through) ");
	private static final Pattern EXIT=Pattern.compile("\\b(?:leave|exit|escape|get (?:back )?out|way out|back to (?:the )?(?:street|surface))\\b");

	static boolean fell(String q) {
		return DROP.matcher(q).find() && COURT.matcher(q).find() && ShadowOrders.steps(q).size()==1;
	}

	private static final Pattern INDEX=Pattern.compile("\\b(?:index of night|the west clerk|sixth pane|night index|long sight|indigo (?:chair|pane|lesson)|still sea (?:board|chairs?|lesson))\\b");
private static final String WOOD_NAMES="scarlet (?:wood|lodge|study|seal)|union bunker|ruined study|bunker bell|fifth note";
	private static final Pattern WOOD=Pattern.compile("\\b(?:"+WOOD_NAMES+")\\b");
	static final Pattern UNION=Pattern.compile("\\b(?:"+WOOD_NAMES+"|watch volunteers|union (?:guards?|helmets?|volunteers?|city|watch|gate|camp|palace|council|tower|sewer|sluice|conservatory|archery|treasury|vault)|palace treasury|watch tower drill|guard training tower|rally bell|festival archery|city (?:sewer|sluice))\\b");
	private static final Pattern ASSIZE=Pattern.compile("\\b(?:(?:black |the )?assize|draw (?:their )?fire|furnace (?:crypt|throne|tribunal)|last retreat|gallery rail)\\b");
	private static final Pattern HOURS=Pattern.compile("\\b(?:house of hours|last (?:chime|orchard)|four (?:clock[s]?|bells)|meridian (?:lift|clock|bells?|trial)|clock (?:lift|gallery|chamber|palace|puzzle)|time realm)\\b");
	private static final Pattern SHELTER=Pattern.compile("\\b(?:(?:buried|underground|hidden) (?:rainbow )?hub|last loaf|shelter kitchen|pig (?:pen )?cellar|clockmaker[’']?s? (?:house|workshop|clock|dial)|feed (?:a |my )?(?:hungry )?(?:friend|ally))\\b");
	private static final Pattern HEARTH=Pattern.compile("\\b(?:hearth ?line|ashen glass|three (?:cold |lost )?(?:furnaces|hearths)|fishing rod rescue)\\b");
	private static final Pattern SECONDS=Pattern.compile("\\b(?:borrowed seconds|pig (?:pen )?clock|lapis dial|stop (?:a |the )?fever|stabili[sz]e (?:my |a )?(?:ally|friend))\\b");
	private static final Pattern CINDER=Pattern.compile("\\b(?:cinder bank|cinder gate|burnt ford|cinder bell|three (?:gold |lightning )?rods|pufferfish signal)\\b");
	private static final Pattern BEND=Pattern.compile("\\b(?:world below|red gate|green hollow|missing street|vanished village|last house|black ?cap(?: bend)?|river (?:works|yard)|earth the line|ground (?:an? |the )?energy drain|lookout oak)\\b");
	private static final Pattern SCAR=Pattern.compile("\\b(?:(?:ruined|broken|destroyed|fallen|burnt) (?:rainbow )?hub"
			+"|hub (?:ruins|crater)|fallen court|return shot|taking house|red weights|(?:down|bottom of) (?:the )?crater)\\b");

	static boolean matches(String q) {
		if (!UNION.matcher(q).find() && !ASSIZE.matcher(q).find() && !HOURS.matcher(q).find() && !SHELTER.matcher(q).find() && !HEARTH.matcher(q).find() && !SECONDS.matcher(q).find() && !CINDER.matcher(q).find() && !INDEX.matcher(q).find() && !BEND.matcher(q).find() && !SCAR.matcher(q).find() && !MAKERS.matcher(q).find() && !VAULT.matcher(q).find()
				&& !LODGE.matcher(q).find() && !FACE.matcher(q).find() && !COURT.matcher(q).find() && !FORGERY.matcher(q).find()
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

	private static boolean lodge(double x,double z) {
		return x>=-12 && x<0 && z>=-3140 && z< -3124;
	}

	private static boolean cells(double x,double z) {
		return Math.hypot(x-CinderCountermand.DECOY.getX()-.5,z-CinderCountermand.DECOY.getZ()-.5)<=12;
	}

	// Short questions like "which one?" are private only at the encounter.
	private static boolean street(double x,double z) {
		return Math.hypot(x-848.5,z+4515.5)<7;
	}

	private static boolean door(double x,double z) {
		return Math.hypot(x-3.5,z+3272.5)<6;
	}

	private static boolean vault(double x,double z) {
		return x>=8 && x<24 && z>=-3341 && z< -3328;
	}

	static boolean followUp(String q,double x,double y,double z,boolean next) {
		if (next && inScar(x,z)) return true;
		if ((next || INQUIRY.matcher(q).matches()) && (y>=78 && y<83 && street(x,z)
				|| y>=94 && y<100 && door(x,z) || y>=83 && y<89 && vault(x,z))) return true;
		return y>=65 && y<74 && lodge(x,z) && (next || PORCH.matcher(q).matches())
				|| y>=35 && y<41 && cells(x,z) && (next || CELLS.matcher(q).matches());
	}

	private static String copyist(String q,boolean here) {
		if (here && q.contains("mean"))
			return "I could wear a man’s face tomorrow. To borrow his next step, I’d have to wait for him to take it. Remember that under Sunspire.";
		return (here?"":"In the Rainbow Hub, follow the path between Violet and Red. Go under the balcony at -6, 65, -3130. ")
				+"Take the east stairs in Violet Lodge. Step onto the south balcony. Touch the copper under the lantern at -4, 70, -3126 with an empty main hand.";
	}

	private static String watchmen(String q,List<String> log,boolean here) {
		if (!here || !log.contains(CinderCountermand.COMPLETE) || log.contains(StolenFace.COMPLETE))
			return StolenFace.guide(log);
		if (q.contains("spyglass") || q.contains("pane") || q.contains("fog") || q.contains("mist"))
			return "A plain spyglass works. Put away any Light or Dark crystal in your other hand. Check both panes for breath. "
					+"Keep the suspect in your sights and hold crouch.";
		if (q.contains("accuse") || q.contains("aim") || q.contains("point"))
			return "After both men land, empty your main hand. Aim at the suspect’s window and hold crouch for a second.";
		if (q.contains("vessel") || q.contains("note block") || q.startsWith("what") && !q.contains("behind"))
			return StolenFace.guide(log);
		return "Even a perfect thief needs a moment to watch. From the gold tile seven blocks south of the note block, face both windows. "
				+"Jump empty-handed. Missed it? Wait four seconds and jump again. Aim at your suspect and hold crouch.";
	}

	private static boolean inScar(double x,double z) {
		return Math.hypot(x+5583.5,z+3055.5)<130;
	}

	private static String scar(String q,List<String> log,boolean here,double x,double z) {
		if (here && (EXIT.matcher(q).find() || q.contains("back to the library")))
			return "South, beneath the white arch. Touch the lodestone at -5584, 92, -2978 empty-handed. Leave the torch in your pack.";
		if (q.contains("crater") && (here || q.contains("down") || q.contains("bottom")))
			return "Take the east cut at -5514, 93, -3056. Follow the stairs past the iron. Keep the drop on your left at the first turn.";
		if (q.contains("return shot") && log.contains(ReturnShot.KEY)) return ReturnShot.LESSON;
		if (!here) return "Bring a bow and arrows to the Great Library. "+VaultIndex.guide(List.of(),false)
				+" Read the mark, then crouch and touch it again without moving the torch.";
		if (Math.hypot(x+5500.5,z+3020.5)<16)
			return "Light the lamp with the lever beside the opening. "+ReturnShot.DRAW;
		return "Go round the east rim to -5503, 92, -3021. Three red weights. Duck under them. "
				+"Touch the lodestone inside with an empty hand.";
	}

	static String route(String q,List<String> log,boolean middle,double x,double z) {
		return route(q,log,middle,x,17,z);
	}

	static String route(String q,List<String> log,boolean middle,double x,double y,double z) {
		if (WOOD.matcher(q).find()) return com.powers.realm.UnionWatch.trail(log,middle && Math.hypot(x-2304,z-2112)<348,
				middle && Math.hypot(x+2304,z-2112)<338,EXIT.matcher(q).find());
		if (UNION.matcher(q).find() && (q.contains("volunteer") || q.contains("helmet") || q.contains("union guard")))
			return com.powers.realm.UnionVolunteers.guide(log);
		if (UNION.matcher(q).find()) return com.powers.realm.UnionWatch.guide(log,middle && Math.hypot(x+2304,z-2112)<338,EXIT.matcher(q).find(),q);
		if (ASSIZE.matcher(q).find()) return com.powers.realm.LastRetreat.guide(log,middle && y>=14 && y<53 && Math.abs(x+3200)<51 && z>=838 && z<983,
				EXIT.matcher(q).find(),q.contains("fire"));
		if (HOURS.matcher(q).find()) return com.powers.realm.MeridianTrial.guide(log,middle && Math.hypot(x-992,z-2056)<135,
				EXIT.matcher(q).find(),q.contains("lift") || q.contains("gallery"),q.contains("last chime"));
		if (SHELTER.matcher(q).find()) return com.powers.realm.HiddenSupper.guide(log,middle && Math.hypot(x+8280,z+3064)<114,
				EXIT.matcher(q).find(),q.contains("loaf") || q.contains("feed") || q.contains("kitchen"));
		if (HEARTH.matcher(q).find()) return com.powers.realm.HearthLine.guide(log,EXIT.matcher(q).find());
		if (SECONDS.matcher(q).find()) return com.powers.realm.BorrowedSeconds.guide(log);
		if (CINDER.matcher(q).find()) return com.powers.realm.CinderSignal.guide(middle && Math.hypot(x+7384,z+3072)<242,EXIT.matcher(q).find());
		if (INDEX.matcher(q).find()) return IndexOfNight.guide(log,q.contains("chair") || q.contains("lesson") || q.contains("board"),q.contains("long sight"));
		if (q.contains("world below") || q.contains("red gate") || q.contains("green hollow") || q.contains("missing street") || q.contains("vanished village") || q.contains("last house"))
			return com.powers.realm.Vanished.guide(log,middle && Math.hypot(x+6504,z+3072)<252,
					middle && Math.abs(x+6647)<=27 && Math.abs(z+3094)<=37,
					middle && y>=22 && y<68 && Math.hypot(x+6524,z+3072)<82,EXIT.matcher(q).find());
		if (BEND.matcher(q).find()) return Blackcap.guide(log,middle && Math.hypot(x+6504,z+3072)<252,EXIT.matcher(q).find());
		boolean here=middle && inScar(x,z);
		if (SCAR.matcher(q).find() || here && !matches(q)) return scar(q,log,here,x,z);
		boolean workshop=middle && street(x,z), gate=middle && door(x,z), below=middle && vault(x,z);
		if (VAULT.matcher(q).find() || below && !matches(q)) {
			if (below && q.contains("lever")) return "West end. Left of the iron doors at 12, 85, -3337. From inside, walk on the plates.";
			return VaultIndex.guide(log,below);
		}
		if (MAKERS.matcher(q).find() || (workshop || gate) && !matches(q)) {
			if (gate && !q.contains("back") && !MAKERS.matcher(q).find()) return VaultIndex.guide(log,false);
			return (workshop && q.startsWith("who")?"A thief can borrow a face. Make him earn his wages. ":"")
					+GlassProof.guide(log,workshop);
		}
		boolean porch=middle && lodge(x,z), courtCells=middle && cells(x,z);
		if (LODGE.matcher(q).find() || porch && !matches(q)) return copyist(q,porch);
		if (FACE.matcher(q).find() || courtCells && !matches(q)) return watchmen(q,log,courtCells);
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
