package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.player.PlayerPowers;
import com.powers.realm.CouncilFavours;
import com.powers.realm.SwordWatch;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.regex.Pattern;

import static com.powers.companion.ShadowFieldGuide.normalize;

/** Questions about the owner's route. A short follow-up needs a nearby landmark in Middleworld. */
final class ShadowJourneyGuide {
	private static final Pattern BARE=Pattern.compile("(?:the )?(?:sword watch|last bell|sun hall|orange council"
			+"|council favou?rs|third pig|pig trail|second colou?r|seven prisms)[?!. ]*");
	private static final Pattern SWORD=Pattern.compile("\\b(?:sword watch|last bell|sun hall|hall of the sun"
			+"|(?:yellow|sunspire)(?:'s)? (?:parliament|south bridge|bridge bell|golden sword|buried hall)"
			+"|(?:bell|fireballs?|golden sword|two gates|both gates) (?:at|on|by|in|of) (?:the )?(?:south bridge|sunspire|yellow)"
			+"|(?:save|defend|seal|close|rescue) (?:both|the two) (?:bridge )?gates"
			+"|(?:freeze|stop|suspend|hold) (?:the |a )?(?:two |both )?(?:incoming )?(?:fireballs|volley) (?:at|on|with) (?:the )?(?:bridge|orange|bell))\\b");
	private static final Pattern FAVOURS=Pattern.compile("\\b(?:(?:orange|coppercross)(?:'s)? (?:council|grove|favou?rs?|brick hall)"
			+"|council (?:house|hall|favou?rs?|attic|ledger|clerk)|grove lodestone|wool carrier|flower seller"
			+"|forked stick|porch neighbou?r|neighbou?r on the porch|attic lectern|supper (?:list|invitation)|invite the clerk"
			+"|white (?:tulip )?or orange tulip|(?:take|show|give) (?:this |the |my |a )?(?:white tulip|stick) (?:to|in|at) (?:the )?(?:orange|coppercross|council))\\b");
	private static final Pattern PIG=Pattern.compile("\\b(?:(?:lost|missing|third|runaway|escaped|hub) pig(?:let)?|pig (?:trail|pen|at the hub)|piglet|carrot at (?:the )?(?:birch )?gate"
			+"|(?:take|bring|return|lead|lure|get) (?:the |that )?pig (?:home|back)|(?:take|bring|use) (?:the|this|my) carrot"
			+"|(?:where(?:'s| is| did)|what happened to) (?:gerald|the runaway)|birch (?:gate|stripe))\\b");
	private static final Pattern PRISMS=Pattern.compile("\\b(?:second colou?r|(?:seven|7|top red|light blue|reflected|still sea) prisms?"
			+"|(?:blue|prism) reflection|first bearer|reverse (?:my |the |a )?gift"
			+"|(?:red(?: crystal)? against (?:his |the vessel's |the )?ice|blue(?: crystal)? against (?:his |the vessel's |the )?fireballs?))\\b");
	private static final Pattern NEXT=Pattern.compile("(?:what(?:'s| is)? (?:next|now)|which way(?: now| next)?"
			+"|(?:what|where) (?:do|should|can) (?:i|we) (?:do|go|touch|click)(?: here| now| next| first)?)[?!. ]*");
	private static final Pattern BRIDGE=Pattern.compile("(?:(?:which|what) (?:gate|side|threshold)(?: now| next| first| (?:is )?left| is missing)?"
			+"|how (?:much time|long) (?:do (?:i|we) have|is left)|(?:are|did) (?:they|the fireballs) (?:freeze|frozen)|which (?:one|gate) (?:do|should) (?:i|we) (?:touch|click|save)(?: first| next)?)[?!. ]*");
	private static final Pattern BELOW=Pattern.compile("(?:(?:which way|how (?:do|can) (?:i|we) get) (?:down|to the (?:floor|gold|bottom))"
			+"|where(?:'s| is| are) (?:the )?(?:stairs|next flight|gold|way down)|which stairs)[?!. ]*");

	private static final Pattern OUT=Pattern.compile("(?:which way (?:up|out)|where(?:'s| is) (?:the )?(?:exit|way out)"
			+"|how (?:do|can) (?:i|we) (?:leave|get (?:back up|out)|escape))(?: (?:from |of )?(?:here|the sun hall|sun hall))?[?!. ]*");

	private ShadowJourneyGuide() {}

	static Topic topic(String q,boolean asking) {
		if (!asking && !q.startsWith("should i ") && !q.startsWith("should we ") && !BARE.matcher(q).matches()) return Topic.NONE;
		Topic t=SWORD.matcher(q).find() ? Topic.SWORD_WATCH : FAVOURS.matcher(q).find() ? Topic.FAVOURS
				: PIG.matcher(q).find() ? Topic.PIG_TRAIL : PRISMS.matcher(q).find() ? Topic.PRISMS : Topic.NONE;
		if (t==Topic.SWORD_WATCH && ShadowCinderGuide.matches(q)) return Topic.NONE;
		return t!=Topic.NONE && ShadowOrders.steps(q).size()==1 ? t : Topic.NONE;
	}

	private static boolean hall(double x,double y,double z) {
		return Math.abs(x-1160.5)<50 && Math.abs(z+3212.5)<50 && y>=-11 && y<=54;
	}

	static Topic nearby(String question,double x,double y,double z) {
		if (question==null || question.length()>ShadowRequest.MAX_MESSAGE_LENGTH) return Topic.NONE;
		String q=normalize(question);
		boolean next=NEXT.matcher(q).matches();
		if (x>=1139 && x<1182 && z>=-2835 && z< -2799 && y>=64 && y<=70 && (next || BRIDGE.matcher(q).matches()))
			return Topic.SWORD_WATCH;
		if (hall(x,y,z) && (next || BELOW.matcher(q).matches() || OUT.matcher(q).matches())) return Topic.SWORD_WATCH;
		if (!next) return Topic.NONE;
		if (y>=89 && y<=112 && (Math.hypot(x-838,z+4461)<20 || Math.hypot(x-784,z+4440)<15)) return Topic.FAVOURS;
		if (y>=64 && y<=69 && (Math.hypot(x-83,z+3089)<6 || Math.hypot(x-1160,z+4080)<6)) return Topic.PIG_TRAIL;
		if (y>=65 && y<67 && x>=30 && x<54 && z>=929 && z<947) return Topic.PRISMS;
		return Topic.NONE;
	}

	static boolean privateFollowUp(ServerPlayer owner,ShadowRequest request) {
		return (request.kind()==ShadowRequest.Kind.CONVERSE || request.kind()==ShadowRequest.Kind.DIAGNOSE)
				&& RealmAtlas.of(owner.level())==RealmAtlas.BETWEEN
				&& nearby(request.original(),owner.getX(),owner.getY(),owner.getZ())!=Topic.NONE;
	}

	static String scene(ServerPlayer owner,Topic t,String question) {
		boolean middle=RealmAtlas.of(owner.level())==RealmAtlas.BETWEEN;
		double x=owner.getX(), y=owner.getY(), z=owner.getZ();
		if (t==Topic.NONE) {
			if (!middle) return "";
			t=nearby(question,x,y,z);
			if (t==Topic.NONE) return ShadowCinderGuide.nearby(question,x,y,z);
		}
		if (t==Topic.SWORD_WATCH && middle) {
			String live=SwordWatch.liveGuide(owner);
			if (!live.isEmpty()) return live;
			if (hall(x,y,z)) {
				String q=normalize(question);
				if (OUT.matcher(q).matches()) return ascent(x,y);
				if (!q.contains("last bell")) return descent(PlayerPowers.get(owner).realmMemories(),x,y);
			}
		}
		return ShadowFieldGuide.route(t,question,PlayerPowers.get(owner).realmMemories(),middle,x,z);
	}

	static String ascent(double x,double y) {
		boolean east=x>=1160.5;
		if (y<0) return "Walk "+(east?"east":"west")+" along the gold line at Z -3213. Take the steps up through the gap in the rail.";
		if (y<15) return "On the south side, climb the outer flight from X "+(east?1184:1136)+", Z -3188. Turn inwards on the landing.";
		if (y<30) return "Take the inner flight north from X "+(east?1172:1148)+", Z -3174. Turn outwards on the landing.";
		if (y<45) return "Climb south from X "+(east?1184:1136)+", Z -3188. Follow the top gallery to the door at X 1172.";
		return "South gallery. Face south at X 1172, Z -3169. Keep climbing. You’ll come out behind the throne.";
	}

	static String descent(List<String> log,double x,double y) {
		if (!log.contains(SwordWatch.RESCUED) || log.contains(SwordWatch.COMPLETE)) return SwordWatch.guide(log);
		boolean east=x>=1160.5;
		if (y>30) return "Take the outer flight on the south gallery. Face north at X "+(east?1184:1136)+", Z -3174. At the bottom, turn inwards.";
		if (y>15) return "Turn in towards the centre. The next flight runs south from X "+(east?1172:1148)+", Z -3188.";
		if (y>0) return "Back to the outer flight. Go north from X "+(east?1184:1136)+", Z -3174. Stay on it to the bottom.";
		if (y> -10) return "The rail breaks on the east and west sides. Follow it to Z -3213, then walk down towards the sun.";
		return "The gold under your feet. Touch its very centre with an empty hand at 1160, -11, -3213.";
	}

	static String sword(String question,List<String> log) {
		String q=normalize(question);
		if (q.contains("last bell") && log.contains(SwordWatch.COMPLETE)) {
			if (q.matches(".*\\b(?:ally|friend|partner|teammate|someone else|another player)\\b.*"))
				return "Crouch and cast with Orange. Keep your friend in sight within six blocks. Share a team, or both crouch without teams. The bell won’t shelter a recent enemy.";
			if (q.startsWith("why") || q.contains("cooldown"))
				return "Release your grip first. Clear the amethyst. Orange shares ten seconds with its parry. One arrow won’t do. Wait for two incoming shots or one fireball within twelve clear blocks.";
			return "Orange Crystal in your off hand. Crouch and cast Telekinesis at two incoming shots or a fireball. Up to eight hang for a second and a half. Move before they remember you.";
		}
		if (q.contains("sun hall") || q.contains("hall of the sun") || q.contains("parliament"))
			return "Behind Sunspire’s throne, take the east door at 1172, 65, -3122. Descend north. The library hides a second way in at 1103, 65, -3099."
					+(log.contains(SwordWatch.RESCUED) || log.contains(SwordWatch.COMPLETE) ? "" : " Save both gates at the south bridge before you touch the sun.");
		return SwordWatch.guide(log);
	}

	static String favours(String question,List<String> log) {
		String q=normalize(question);
		if (q.contains("flower seller") || q.contains("white or orange") || q.contains("white tulip or orange"))
			return "The seller near 827, 90, -4472 wants an honest answer. Show a white tulip if you need a rest, orange if you’re ready. You keep it.";
		if (q.contains("wool carrier"))
			return "West along the avenue, then south. Crouch and speak with an empty hand under the oak near 777, 90, -4445.";
		if (q.contains("attic") || q.contains("lectern") || q.contains("ledger") || q.contains("supper list"))
			return "In the brick hall, climb the east stairs, cross the gallery, then take the west stairs. Read the empty lectern at 838, 106, -4455 with an empty hand.";
		if (q.contains("clerk") || q.contains("supper invitation"))
			return "Read the supper list in the attic first. Find the clerk holding paper near 792, 90, -4437 and speak empty-handed. Someone left a name out.";
		if (q.startsWith("where") && (q.contains("grove") || q.contains("council")))
			return "Head south from Coppercross’s Warden at 814, 80, -4516. At the top, east takes you to the brick council hall. Turn west, then south at X 784 for the grove.";
		return CouncilFavours.guide(log);
	}
}
