package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.player.PlayerPowers;
import com.powers.realm.BeaconRescue;
import com.powers.realm.CouncilFavours;
import com.powers.realm.SnowReturn;
import com.powers.realm.SummitTable;
import com.powers.realm.SwordWatch;
import com.powers.realm.worldgen.BeaconCoast;
import com.powers.realm.worldgen.BeaconIsland;
import com.powers.realm.worldgen.BeaconSewer;
import com.powers.realm.worldgen.BeaconShelter;
import com.powers.realm.worldgen.BeyondMeadow;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.regex.Pattern;

import static com.powers.companion.ShadowFieldGuide.normalize;

/** Questions about the owner's route. A short follow-up needs a nearby landmark in Middleworld. */
final class ShadowJourneyGuide {
	private static final Pattern BARE=Pattern.compile("(?:the )?(?:sword watch|last bell|sun hall|orange council"
			+"|council favou?rs|third pig|pig trail|second colou?r|seven prisms|ash meadow|cyan guide|snow steps|second breath|last bearing|snow return"
			+"|pink sheep|pink glen|rose gate|violet market|fusion bench|sea temple|tide keeper|drowned vault|diver(?:s|'s) charm|green river|birch hollow|green court|boat to green|borrowed light|light bench|ferryman lamp|quiet exit|beacon coast|beacon island|island lab(?:oratory)?|lucky fish)[?!. ]*");
	private static final Pattern GLEN=Pattern.compile("\\b(?:pink (?:sheep|glen|dye|arch|gate)|rose gate|irisfall (?:market|promise|lectern|garden)"
			+"|violet(?:'s)? (?:market|oath|promise|garden|meeting house)|(?:get|find|earn|claim|obtain) (?:the )?violet crystal)\\b");
	private static final Pattern FUSION=Pattern.compile("\\b(?:fusion bench|seven (?:chests|sockets)|(?:fuse|combine|merge) (?:all |the |my )*(?:seven |colour )*crystals)\\b");
	private static final Pattern TIDE=Pattern.compile("\\b(?:sea temple|tide keeper|reef landing|drowned (?:vault|court)|diver'?s charm"
			+"|keeper'?s chest|(?:library|green) (?:switch|lever)|coral (?:dive|landing)|green crystal (?:keeper|gift|shrine|temple))\\b");
	private static final Pattern RIVER=Pattern.compile("\\b(?:(?:green|elderbough)(?:'s)? (?:river|boat|jetty|court|library|docks?|watchtower|treetop|landing|crossing)"
			+"|(?:boat|river|crossing|sail|row|paddle|boat ride) (?:from yellow )?(?:to|into|for) (?:the )?(?:green|elderbough)"
			+"|birch (?:hollow|canal)|(?:canopy|river) (?:court|landing|passage)|yellow (?:boat|canal)|treetop library)\\b");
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
	private static final Pattern MEADOW=Pattern.compile("\\b(?:ash meadow|(?:cyan|blue|meadow|lapis) (?:guide|allay)|(?:grey|gray|ashen|colourless|colorless) meadow"
			+"|(?:snow|snowy) (?:steps|stairs|staircase)|(?:lapis|allay|guide) (?:in|at|of) (?:the )?meadow"
			+"|white bench(?:es)?|summit table|last bearing|snow return|second breath|balcony step|ice pool"
			+"|guest (?:at|by) (?:the )?table|(?:white flower|white seats?) (?:at|on|by) (?:the )?table)\\b");
	private static final Pattern FIELD=Pattern.compile("(?:where(?:'s| is) (?:the )?(?:guest|table|allay|lapis|guide|white flower)"
			+"|where did (?:the (?:guide|allay)|she|it) go|what (?:is the lapis for|do i do with (?:the|this) lapis)"
			+"|how do i (?:talk to the guest|ask a question|wake the guide)|which (?:seat|chair))[?!. ]*");
	private static final Pattern HUNT=Pattern.compile("\\b(?:honey hill|ransom note|copper hunt|orange gallery|art hall|public mine|coppercross mine|stolen paint|the (?:three locks|prison levers))\\b");
	private static final Pattern PINE=Pattern.compile("\\b(?:pine ring|training (?:arena|dome|ring)|lightning (?:practice|drill|lesson)|practi[cs]e (?:with )?lightning)\\b");
	private static final Pattern FURNACE=Pattern.compile("\\b(?:furnace reach|furnace (?:rescue|bridge|lever|lab)|ember rescue|quiet teleport|stolen voice|orange socket)\\b");
	private static final Pattern GUARDIAN=Pattern.compile("\\b(?:ferryman(?:'s)? (?:ward|guard|shield)|(?:wake|summon|activate) (?:the )?(?:ferryman|guardian)|protect (?:our|my) bod(?:y|ies))\\b");
	private static final Pattern LAMP=Pattern.compile("\\b(?:borrowed light|bench of light|light bench|ferryman(?:'s)? (?:lamp|lantern)"
			+"|lamp (?:under the ferryman|at noon)|gold (?:floor|pad) at the hub|concord clock|next (?:unread )?light memory)\\b");
	private static final Pattern BEACON=Pattern.compile("\\b(?:quiet exit|beacon (?:coast|island|pier|sewer|lab(?:oratory)?|shelter)"
			+"|(?:island|coastal) (?:rescue|lab(?:oratory)?|sewer|intake|prison|sentries|patrol)"
			+"|(?:lab|laboratory) (?:sentries|patrol|levers?|sewer|alarm)|orange (?:prisoners?|captives?|captain|hostages?)"
			+"|(?:rescue|save|free) (?:the )?two oranges?|lucky fish|fish's copper eye)\\b");
	private static final Pattern COAST=Pattern.compile("(?:(?:where(?:'s| is| are)|which way to|how do (?:i|we) (?:get to|reach)) (?:the )?"
			+"(?:island|pier|lab|laboratory|sewer|drain|intake|carved stone|shelter|fish|beach|north gate|sewer stairs)"
			+"|(?:can|how do) (?:i|we) (?:walk (?:there|to the island)|go on foot|get across|swim across|cross the water))[?!. ]*");
	private static final Pattern LAB=Pattern.compile("(?:(?:which|what) (?:lever|handle|switch|cell|door)(?: (?:now|next|is it|is next|do (?:i|we) (?:pull|open|use)))?"
			+"|where(?:'s| is| are) (?:the )?(?:captain|machine|prisoners?|cell block|other one|second one|second prisoner)"
			+"|how (?:do|can) (?:i|we) (?:hide|lose them|stop the alarm|get past (?:the )?(?:patrol|guards|sentries))"
			+"|can they see me|how long (?:do|should) (?:i|we) hide)[?!. ]*");
	private static final Pattern NEXT=Pattern.compile("(?:what(?:'s| is)? (?:next|now)|which way(?: now| next)?"
			+"|(?:what|where) (?:do|should|can) (?:i|we) (?:do|go|touch|click)(?: here| now| next| first)?)[?!. ]*");
	private static final Pattern BRIDGE=Pattern.compile("(?:(?:which|what) (?:gate|side|threshold)(?: now| next| first| (?:is )?left| is missing)?"
			+"|how (?:much time|long) (?:do (?:i|we) have|is left)|(?:are|did) (?:they|the fireballs) (?:freeze|frozen)|which (?:one|gate) (?:do|should) (?:i|we) (?:touch|click|save)(?: first| next)?)[?!. ]*");
	private static final Pattern BELOW=Pattern.compile("(?:(?:which way|how (?:do|can) (?:i|we) get) (?:down|to the (?:floor|gold|bottom))"
			+"|where(?:'s| is| are) (?:the )?(?:stairs|next flight|gold|way down)|which stairs)[?!. ]*");

	private static final Pattern OUT=Pattern.compile("(?:which way (?:up|out)|where(?:'s| is) (?:the )?(?:exit|way out)"
			+"|how (?:do|can) (?:i|we) (?:leave|get (?:back up|out)|escape))(?: (?:from |of )?(?:here|the sun hall|sun hall))?[?!. ]*");

	private ShadowJourneyGuide() {}

	private static boolean onRiver(double x,double y,double z) {
		return Math.abs(x-834.5)<10 && z>-3266 && z< -3180 && y>=57 && y<=85
				|| x>=1425 && x<1519 && z>=-1654 && z<=-1480 && y>53 && y<=150
				&& (z<=-1584 || Math.abs(x-1496.5)<17);
	}

	private static boolean inReef(double x,double z) {
		return Math.abs(x-3160.5)<=192 && Math.abs(z-8.5)<=192;
	}

	private static boolean atGlen(double x,double z) {
		return Math.abs(x+1899.5)<105 && Math.abs(z-920.5)<105;
	}

	private static boolean atIrisfall(double x,double z) {
		return x>=-1192 && x<=-1054 && z>=-3973 && z<=-3840;
	}

	static String glen(String question,List<String> log,boolean middle,double x,double z) {
		String q=normalize(question);
		if (middle && atGlen(x,z)) {
			if (q.matches(".*\\b(?:out|home|back|leave|exit|return)\\b.*"))
				return "You want out? Touch the lodestone at -1900, 78, 952 empty-handed.";
			if (log.contains(com.powers.realm.GlenFlock.OFFERING))
				return "She took your bribe. Walk north under the great wool face and through the veil.";
			return "No chasing. Craft pink dye from a tulip. Drop it by the pink sheep, step three blocks back and keep her in sight.";
		}
		if (middle && atIrisfall(x,z)) {
			if (q.contains("market") || q.contains("counter") || q.contains("food"))
				return "West of the south bridge at -1171, 65, -3957. Press the black buttons empty-handed. I’d avoid the pufferfish.";
			return com.powers.realm.IrisfallPromise.guide(log);
		}
		return "In the Still Sea, walk east from the landing. Touch the pink flower in the floor at 43, 64, 928 with an empty hand.";
	}

	static String tide(String question,List<String> log,boolean middle,double x,double y,double z) {
		String q=normalize(question);
		if (!middle || !inReef(x,z))
			return "Green’s library. Behind the west shelves, climb down at 1428, 109, -1642. Sneak and use the lever empty-handed.";
		boolean home=q.matches(".*\\b(?:back|out|exit|home|leave|jetty|return)\\b.*");
		if (y>=142) return "Down the east or west ladder at 3199 or 3121, Y 142, Z 7. The emerald is under the chest below.";
		if (z>=143 && x<3145 && !home) return "West through the black cave. Touch the button at 3092, 68, 173 empty-handed. Swim north before the charm wears off.";
		if ((z>67 || y<89 && y>0) && !home)
			return "Take the south stairs at 3160, 65, 136. Or swim straight up the falls. The air pocket behind them might save you.";
		if (home || log.contains(com.powers.realm.TideKeeper.GIFT))
			return "Back to the jetty? Touch the emerald at 3160, 94, 8 with Green or an empty hand. It won’t take the crystal.";
		if (com.powers.realm.TideKeeper.heard(log)) return "You have your name. Take Green from the chest at 3160, 96, 8 with an empty hand.";
		return "The keeper collects names. Touch the southwest bell at 3132, 92, 37 empty-handed. Then try the central chest.";
	}

	static String river(String question,boolean middle,double x,double y,double z) {
		String q=normalize(question);
		boolean court=q.contains("court") || q.contains("treetop") || q.contains("library");
		if (middle && x>=1425 && x<1519 && z>=-1654 && z<=-1480) {
			if (x<1450 && y>=103 && z< -1624)
				return y<108 ? "Sneak and touch that lever empty-handed for the sea temple. The ladder out is on the north wall."
						: "A respectable library. So naturally they hid a ladder behind the western shelves. Try 1428, 109, -1642.";
			if (z> -1583 && !court) return "North, down the long channel. Aim between the two green roofs. Leave the boat beside the timber jetty.";
			if (z< -1624 && y>=106) return "Cross west. The bridge dips, then climbs to two oak doors. The books hide more than royal gossip.";
			return "Up the stone steps into the watch tree. Take the outside stair, then cross west to the library. The lower path goes through the roots.";
		}
		if (court) return "Green’s library sits over the river. Start at the jetty, 1496, 68, -1584. Up the watch tree and west across the high bridge.";
		if (middle && Math.abs(x-834.5)<10 && z< -3225 && z> -3266)
			return "A plain boat. No chest, no lead. Stop beneath the hanging light. Each rider must touch it with an empty hand, even you.";
		return "Bring a plain boat to 834, 81, -3184 in Middleworld. Down the birch steps, north under the lamp. Each rider taps it empty-handed. Stay seated.";
	}

	static String route(Topic topic,String question,List<String> log,boolean middle,double x,double z) {
		if (topic == Topic.HUNT) return com.powers.realm.CopperHunt.guide(log);
		if (topic == Topic.PRACTICE) return pine(log,middle,x,z);
		if (topic == Topic.FURNACE) return furnace(question,log,middle,x,z);
		if (topic == Topic.GUARDIAN) return com.powers.realm.FerrymanGuard.guide(log);
		if (topic == Topic.SWORD_WATCH) return sword(question,log);
		if (topic == Topic.FAVOURS) return favours(question,log);
		if (topic == Topic.BORROWED_LIGHT) return com.powers.realm.FerrymanLamp.guide(log);
		if (topic == Topic.GLEN) return glen(question,log,middle,x,z);
		if (topic == Topic.FUSION) return com.powers.realm.PrismFusion.guide(null);
		if (topic == Topic.TIDE) return tide(question,log,middle,x,0,z);
		if (topic == Topic.RIVER) return river(question,middle,x,0,z);
		if (topic == Topic.BEACON) return beacon(question,log,middle,x,z);
		if (topic == Topic.MEADOW) return meadow(question,log,middle,x,z);
		if (topic == Topic.PIG_TRAIL) return com.powers.realm.PigTrail.guide(log);
		if (topic == Topic.PRISMS) return com.powers.realm.SecondColour.guide(log);
		return null;
	}

	static Topic topic(String q,boolean asking) {
		if (!asking && !q.startsWith("should i ") && !q.startsWith("should we ") && !BARE.matcher(q).matches()) return Topic.NONE;
		Topic t=SWORD.matcher(q).find() ? Topic.SWORD_WATCH : FAVOURS.matcher(q).find() ? Topic.FAVOURS
				: PIG.matcher(q).find() ? Topic.PIG_TRAIL : PRISMS.matcher(q).find() ? Topic.PRISMS
				: GLEN.matcher(q).find() ? Topic.GLEN
				: FUSION.matcher(q).find() ? Topic.FUSION
				: TIDE.matcher(q).find() ? Topic.TIDE
				: RIVER.matcher(q).find() ? Topic.RIVER
				: HUNT.matcher(q).find() ? Topic.HUNT
				: PINE.matcher(q).find() ? Topic.PRACTICE
				: FURNACE.matcher(q).find() ? Topic.FURNACE : GUARDIAN.matcher(q).find() ? Topic.GUARDIAN
				: LAMP.matcher(q).find() ? Topic.BORROWED_LIGHT
				: MEADOW.matcher(q).find() ? Topic.MEADOW : BEACON.matcher(q).find() ? Topic.BEACON : Topic.NONE;
		if (t==Topic.SWORD_WATCH && ShadowCinderGuide.matches(q)) return Topic.NONE;
		return t!=Topic.NONE && ShadowOrders.steps(q).size()==1 ? t : Topic.NONE;
	}

	private static boolean hall(double x,double y,double z) {
		return Math.abs(x-1160.5)<50 && Math.abs(z+3212.5)<50 && y>=-11 && y<=54;
	}

	private static String pine(List<String> log,boolean middle,double x,double z) {
		if (!middle || Math.hypot(x+4352,z+614)>150) return "Emberwatch Academy. Touch the middle archery target at 83, 88, -4523 empty-handed. That opens the Pine Ring.";
		return com.powers.realm.PineLesson.guide(log)+" The south dock has a lodestone to get back.";
	}

	private static boolean nearFurnace(double x,double z) {
		return x>=-3240 && x< -3159 && z>=830 && z<1028;
	}

	private static String furnace(String q,List<String> log,boolean middle,double x,double z) {
		return com.powers.realm.EmberRescue.guide(log,middle && nearFurnace(x,z),OUT.matcher(normalize(q)).matches());
	}

	static Topic nearby(String question,double x,double y,double z) {
		if (question==null || question.length()>ShadowRequest.MAX_MESSAGE_LENGTH) return Topic.NONE;
		String q=normalize(question);
		boolean next=NEXT.matcher(q).matches();
		if ((x>800 && x<870 && z>=-4210 && z< -4130 || x>=1055 && x<=1154 && z>-3915 && z< -3852
				|| Math.hypot(x-1482,z+4278)<34) && (next || q.matches("(?:which (?:switch|lever|floor)|what (?:do i brush|order)|where is the (?:gravel|rose))[?!. ]*")))
			return Topic.HUNT;
		if (Math.hypot(x+4352,z+614)<150 && (next || OUT.matcher(q).matches())) return Topic.PRACTICE;
		if (nearFurnace(x,z) && y>=56 && y<=105 && (next || OUT.matcher(q).matches()
				|| q.matches("(?:where (?:is|are) the (?:stairs|glass|switch|lever)|what do i hold|which hand)[?!. ]*")))
			return Topic.FURNACE;
		if (y>=64 && y<=71 && x>=-4 && x<6 && z>=-3043 && z< -3026
				&& (next || q.matches("(?:which (?:chest|colour|one|stone|crystal)|what am i missing|how many left)[?!. ]*"))) return Topic.FUSION;
		if ((atGlen(x,z) || atIrisfall(x,z)) && (next || OUT.matcher(q).matches()
				|| q.matches("(?:what do i (?:drop|give her|feed her)|where (?:is|are) (?:she|the (?:market|garden|sheep|lectern))|how do i get back)[?!. ]*")))
			return Topic.GLEN;
		if (inReef(x,z) && (next || q.matches("(?:which (?:name|bell|lamp|way|chest|stairs)|how do (?:i|we) (?:get (?:out|back|up|home)|leave)"
				+"|where (?:is|are) (?:the )?(?:stairs|cave|bell|button|chest|keeper|emerald|ladder)|why (?:is|won't) (?:the )?chest (?:open|empty))[?!. ]*")))
			return Topic.TIDE;
		if (onRiver(x,y,z) && (next || q.matches("(?:why (?:won't|wont|doesnt|doesn't) (?:it|this|the boat) (?:go|move|work)"
				+"|which (?:way|light|boat|tree)|where (?:is|are) the (?:stairs|ladder|books|shelves|docks?|library|lever))[?!. ]*")))
			return Topic.RIVER;
		if (y>=64 && y<70 && (Math.hypot(x-.5,z+3094.5)<5 || Math.hypot(x-21.5,z+3025.5)<5)
				&& (next || q.matches("(?:which (?:crystal|colour|glass|switch)|what (?:goes|fits) (?:here|there)|what now)[?!. ]*")))
			return Topic.BORROWED_LIGHT;
		if (x>=1139 && x<1182 && z>=-2835 && z< -2799 && y>=64 && y<=70 && (next || BRIDGE.matcher(q).matches()))
			return Topic.SWORD_WATCH;
		if (hall(x,y,z) && (next || BELOW.matcher(q).matches() || OUT.matcher(q).matches())) return Topic.SWORD_WATCH;
		if (onSummit(x,y,z) && (next || FIELD.matcher(q).matches() || OUT.matcher(q).matches())) return Topic.MEADOW;
		if (Math.abs(x-8.5)<9 && z>=1984 && z<2218 && (next || FIELD.matcher(q).matches())) {
			if (z<2098 && Math.abs(y-BeyondMeadow.walkHeight((int)z))<6) return Topic.MEADOW;
			if (z>=2098 && y>=94 && y<=177) return Topic.MEADOW;
		}
		if (onIsland(x,y,z) && (next || COAST.matcher(q).matches()
				|| inLab(x,z) && (LAB.matcher(q).matches() || OUT.matcher(q).matches()))) return Topic.BEACON;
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
		if (t==Topic.HUNT) return com.powers.realm.CopperHunt.guide(PlayerPowers.get(owner).realmMemories());
		if (t==Topic.PRACTICE) return pine(PlayerPowers.get(owner).realmMemories(),middle,x,z);
		if (t==Topic.FURNACE) return furnace(question,PlayerPowers.get(owner).realmMemories(),middle,x,z);
		if (t==Topic.GUARDIAN) return com.powers.realm.FerrymanGuard.guide(PlayerPowers.get(owner).realmMemories());
		if (t==Topic.FUSION) return com.powers.realm.PrismFusion.guide(owner);
		if (t==Topic.GLEN) return glen(question,PlayerPowers.get(owner).realmMemories(),middle,x,z);
		if (t==Topic.TIDE) return tide(question,PlayerPowers.get(owner).realmMemories(),middle,x,y,z);
		if (t==Topic.RIVER) return river(question,middle,x,y,z);
		if (t==Topic.BORROWED_LIGHT) return com.powers.realm.LightBenchRite.liveGuide(owner);
		if (t==Topic.BEACON && middle && inLab(x,z) && y>=85 && y<108) {
			String q=normalize(question);
			if (!COAST.matcher(q).matches() && !travel(q) && !stealth(q) && !q.contains("fish")) {
				String live=BeaconRescue.liveGuide(owner);
				if (!live.equals(BeaconRescue.guide(PlayerPowers.get(owner).realmMemories()))) return live;
			}
		}
		if (t==Topic.MEADOW && middle && stranded(x,y,z)
				&& (NEXT.matcher(normalize(question)).matches() || OUT.matcher(normalize(question)).matches()))
			return rescue();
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

	private static boolean inLab(double x,double z) {
		return x>=1558 && x<1654 && z>=BeaconIsland.GATE.getZ() && z<49;
	}

	private static boolean onIsland(double x,double y,double z) {
		if (y<57 || y>=108 || x<1524 || x>1797 || z< -458 || z>119) return false;
		if (z< -310) return y<86 && x<1628;
		if (z<BeaconIsland.DOCK.getZ()) return y<=73 && Math.abs(x-BeaconIsland.DOCK.getX())<18;
		if (z<BeaconIsland.GATE.getZ()) {
			var step=BeaconIsland.trail((int)Math.floor(z));
			return Math.abs(x-step.getX())<10 && Math.abs(y-step.getY())<7;
		}
		return inLab(x,z) && y>=85 || x>=1645 && z>=24 && z<=47 && y<=90
				|| x>=1630 && z>=49 && y<96;
	}

	private static boolean travel(String q) {
		return q.contains("walk") || q.contains("on foot") || q.contains("pier") || q.contains("sewer")
				|| q.contains("intake") || q.contains("beacon coast") || q.contains("beach") || q.contains("shelter");
	}

	private static boolean stealth(String q) {
		return q.contains("patrol") || q.contains("sentries") || q.contains("guards") || q.contains("alarm")
				|| q.contains("hide") || q.contains("lose them") || q.contains("can they see me");
	}

	static String beacon(String question,List<String> log,boolean middle,double x,double z) {
		String q=normalize(question);
		boolean done=log.contains(BeaconRescue.COMPLETE);
		boolean foot=q.contains("walk") || q.contains("on foot") || q.contains("north gate") || q.contains("without indigo") || q.contains("without a crystal");
		boolean drain=q.contains("sewer") || q.contains("intake") || q.contains("drain");
		if (stealth(q))
			return "They watch the lamplight. A low wall hides you if you crouch. Sprint and they’ll hear you. If the alarm sounds, crouch still out of sight for two seconds.";
		if (done && q.contains("quiet exit") && !foot && !drain) return BeaconRescue.guide(log);
		if (done && (q.contains("fish") || q.contains("shelter") || NEXT.matcher(q).matches())) {
			return "Back on the mainland, the cave opens at "+BeaconCoast.SHELTER.toShortString()
					+". There’s a lucky fish inside. Touch its copper eye at "+BeaconShelter.EYE.toShortString()+".";
		}
		if (middle && inLab(x,z)) {
			if (z< -26) return "Through the north arch. Turn east at Z -26, then south at X 1630. At Z 42 turn east for the sewer stairs.";
			String step="Touch the carved stone at "+BeaconRescue.ENTRY.toShortString()+" empty-handed.";
			if (Math.hypot(x-BeaconRescue.ENTRY.getX(),z-BeaconRescue.ENTRY.getZ())<6) return step;
			return "Follow "+(x<1580?"the cell passage south at X 1572":"the east aisle south at X 1630")+". Turn east at Z 42. "+step;
		}
		if (middle && x>=1654 && x<1783 && z>=24 && z<49) {
			String up="Climb west to the carved stone at "+BeaconSewer.EXIT.toShortString()+".";
			if (x<1679 && z>=40) return up;
			return "Take the north ledge west to X 1678. Turn south to Z 42. "+up;
		}
		if (drain || middle && x>=1783 && x<=1797 && z>=24 && z<49)
			return "On the east shore, dive west at "+BeaconSewer.MOUTH.toShortString()+". Two blocks under stone, then air. Take the north ledge.";
		if (middle && x>=1570 && x<1630 && z>=BeaconIsland.DOCK.getZ() && z<BeaconIsland.GATE.getZ())
			return "Follow the winding road uphill to the north gate at "+BeaconIsland.GATE.toShortString()+". Inside, turn east at Z -26 for the aisle at X 1630.";
		if (foot || q.contains("pier") || middle && x>=1524 && x<1630 && z>=-458 && z<BeaconIsland.DOCK.getZ())
			return "At "+BeaconCoast.BEACH.toShortString()+" on Middleworld’s Beacon Coast, take a boat or swim due south to the pier at "
					+BeaconIsland.DOCK.toShortString()+". Follow the road uphill to the north gate.";
		if (middle && x>=1630 && x<1797 && z>=49 && z<119)
			return "Follow the lower path west to "+BeaconIsland.HINGE.toShortString()+". Go north through the sluice, then east at Z 42.";
		if (q.contains("carved stone") || middle && x>=1545 && x<=1748 && z>=-175 && z<119)
			return BeaconRescue.guide(log);
		return "In Middleworld, crouch-use Indigo until Beacon Coast appears. Look straight up, use it again while crouching and hold still. The pier is due south across the water.";
	}

	private static boolean onSummit(double x,double y,double z) {
		return Math.abs(x-8.5)<20 && z>=2190 && z<2251 && y>=118 && y<178;
	}

	static boolean stranded(double x,double y,double z) {
		return onSummit(x,y,z) && y<159 && (z>=2225 || x>=18 && z>=2210);
	}

	private static String rescue() {
		return "Still breathing? Take the lit tunnel on the east bank. Follow X 20 north to the ladder at Z 2211. Climb and step north into the house.";
	}

	static String meadow(String question,List<String> log,boolean middle,double x,double z) {
		String q=normalize(question);
		boolean here=middle && Math.abs(x-8.5)<32 && z>=1970 && z<2251;
		if (q.contains("ice pool")) return rescue();
		if (q.contains("second breath") && log.contains(SnowReturn.KEY))
			return "Blue in your main hand. Crouch and use it on a teammate below half health, within ten blocks and in sight. If neither of you has a team, they must crouch too.";
		if (q.contains("second breath") || q.contains("snow return") || q.contains("last bearing")
				|| q.contains("balcony step") || q.contains("white bench") || here && z>=2190 && (NEXT.matcher(q).matches() || OUT.matcher(q).matches()))
			return (here?"":"For Second Breath, climb from Ash Meadow to the summit house at 8, 169, 2208. ")
					+SummitTable.guide(log);
		boolean guest=q.contains("guest") || q.contains("table") || q.contains("seat") || q.contains("chair")
				|| q.contains("flower") || q.contains("ask a question");
		if (q.contains("lapis") || q.contains("guide") || q.contains("allay") || here && z<1999 && !guest && !q.contains("snow")) {
			if (q.contains("dismiss") || q.contains("cancel") || q.contains("stop"))
				return "Crouch and touch the lapis at 8, 74, 1994 with an empty hand. She’ll go quiet.";
			return (here?"":"In Middleworld, take Indigo’s Ash Meadow road. ")
					+"Touch the lapis at 8, 74, 1994 with an empty hand. Follow the allay south. She’ll wait for you.";
		}
		if (guest || here && z>=2198)
			return "The table is at 8, 169, 2208, above Ash Meadow’s snow steps. Touch the white flower with an empty hand. Take an empty white chair before you ask.";
		if (here || q.contains("snow"))
			return here && z>=2094 ? "Up the snow steps. Keep south to the table at 8, 169, 2208."
					: "Follow the pale path south along X 8. The packed ice at 8, 94, 2097 marks the foot of the snow steps.";
		return "In Middleworld, crouch and use Indigo until Ash Meadow appears. Look straight up, use it again while crouching and hold still. Touch the lapis two blocks south with an empty hand.";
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
