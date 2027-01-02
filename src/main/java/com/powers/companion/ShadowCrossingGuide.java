package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.CopperWardVisit;
import com.powers.realm.LastCrossing;
import com.powers.realm.worldgen.LastMountain;
import com.powers.realm.worldgen.DawnShore;
import com.powers.realm.FirstHour;
import com.powers.realm.worldgen.StillwaterHollow;

import java.util.List;
import java.util.regex.Pattern;

import static com.powers.companion.ShadowFieldGuide.normalize;
import static com.powers.companion.ShadowJourneyGuide.OUT;

final class ShadowCrossingGuide {
	private static final Pattern CROSSING=Pattern.compile("\\b(?:still ?water(?: hollow)?|last crossing|split oak|black seat|pine catacombs|catacombs|"
			+"copper bench|ferry (?:vault|maze|relay|passenger)|(?:lonely|unpaired|lone|odd|single) (?:red(?:stone)? )?torch|seventh passenger)\\b");
	private static final Pattern SHIP=Pattern.compile("\\b(?:ferry mural|cracked (?:window|pane|brick)|seventh (?:light|window)|(?:fix|repair|mend) (?:the )?(?:ship|mural|ferry|window))\\b");
	private static final Pattern WARD=Pattern.compile("\\b(?:bedside bell|coppercross (?:ward|bell|garden)|seventh miner(?:'s stone)?|empty bed"
			+"|orange infirmary|ward bell|cobblestone (?:at|for) the bell|healing bell)\\b");
	private static final Pattern DETAIL=Pattern.compile("(?:(?:which|what) (?:torch|switch|lever|light|stone|side|shore|way|seat|tree|wall)"
			+"|where(?: is|'s) (?:the )?(?:tree|seat|torch|lever|bench|cell|relay|boat|lodestone)|how do (?:i|we) get back)[?!. ]*");
	private static final Pattern VISIT=Pattern.compile("(?:(?:what|which) (?:hand|stone|bed|bell)|what (?:do|should|can) (?:i|we) "
			+"(?:hold|bring|do with (?:this|the) (?:stone|cobblestone))|how (?:do|can) (?:i|we) (?:share|heal|ring it|heal (?:them|him|her|us|my friend))"
			+"|where(?: is|'s) (?:the )?(?:bell|ward|bench|bed|garden|stone))[?!. ]*");
	private static final Pattern HUNT=Pattern.compile("\\b(?:honey hill|ransom note|copper hunt|orange gallery|art hall|public mine|coppercross mine|stolen paint|the (?:three locks|prison levers))\\b");
	private static final Pattern PINE=Pattern.compile("\\b(?:pine ring|training (?:arena|dome|ring)|lightning (?:practice|drill|lesson)|practi[cs]e (?:with )?lightning)\\b");
	private static final Pattern FURNACE=Pattern.compile("\\b(?:furnace reach|furnace (?:rescue|bridge|lever|lab)|ember rescue|quiet teleport|stolen voice|orange socket)\\b");
	private static final Pattern GUARDIAN=Pattern.compile("\\b(?:ferryman(?:'s)? (?:ward|guard|shield)|(?:wake|summon|activate) (?:the )?(?:ferryman|guardian)|protect (?:our|my) bod(?:y|ies))\\b");

	private ShadowCrossingGuide() {}

	static boolean guides(Topic t) {
		return t==Topic.LAST_MOUNTAIN || t==Topic.HEART_FORGE || t==Topic.QUIET_WARD || t==Topic.PURSUIT || t==Topic.WEST_MILL || t==Topic.FOURTH_SIGNAL || t==Topic.FETTER || t==Topic.GLASS_KEEP || t==Topic.EXCHANGE || t==Topic.RED_SUN || t==Topic.FOUR_WATCHES || t==Topic.RETURN_BENCH || t==Topic.TWINE || t==Topic.FIELD_RELAY || t==Topic.RECOVERY || t==Topic.CROSSING || t==Topic.SHIP || t==Topic.WARD || t==Topic.FURNACE || t==Topic.PRACTICE || t==Topic.HUNT || t==Topic.GUARDIAN;
	}

	static Topic topic(String q) {
		if (hour(q) || q.contains("white scar") || q.contains("curse echo") || q.contains("first curse") || q.contains("last mountain") || q.contains("last hero") || q.contains("last mantle")) return Topic.LAST_MOUNTAIN;
		if (q.contains("redstone staff") || q.contains("heart staff") || q.contains("heart forge") || q.contains("redstone sword") || q.contains("charged blade") || q.contains("redstone armor") || q.contains("redstone armour") || q.contains("charge my iron")) return Topic.HEART_FORGE;
		if (q.contains("sky vault") || q.contains("distant caller") || q.contains("quiet ward") || q.contains("glass heart") || q.contains("mask my pulse") || q.contains("life mask")) return Topic.QUIET_WARD;
		if (q.contains("tower pursuit") || q.contains("tower pulse") || q.contains("falling shadow") || q.contains("lodge relay")) return Topic.PURSUIT;
		if (q.contains("west mill") || q.contains("clock drive") || q.contains("repair the automaton") || q.contains("copper socket")) return Topic.WEST_MILL;
		if (q.contains("fourth signal") || q.contains("scarlet market") || q.contains("false arrival") || q.contains("stop the shutdown")) return Topic.FOURTH_SIGNAL;
		if (q.contains("fetter basin") || q.contains("frozen apprentice") || q.contains("inside the armour") || q.contains("inside the armor")) return Topic.FETTER;
		if (q.contains("glass keep") || q.contains("twin veil") || q.contains("silent crossing")
				|| q.contains("quiet crossing") || q.contains("orchard stairs")) return Topic.GLASS_KEEP;
		if (q.contains("rose exchange") || q.contains("rose court") || q.contains("retune the watches")
				|| q.contains("defend scarlet wood") || q.contains("relay hall")) return Topic.EXCHANGE;
		if (q.contains("the hush") || q.contains("prison tree") || q.contains("mire visor") || q.contains("red sun") || q.contains("scarlet lift") || q.contains("scarlet core")
				|| q.contains("restart the core") || q.contains("reactor scanner")) return Topic.RED_SUN;
		if (q.contains("first hearth") || q.contains("old red kingdom") || q.contains("chain lab") || q.contains("counterweight") || q.contains("return bench") || q.contains("relay vault") || q.contains("ten crossings")
				|| q.contains("miniportal") && (q.contains("charg") || q.contains("wind"))) return Topic.RETURN_BENCH;
		if (q.contains("twine hollow") || q.contains("ropewalk") || q.contains("string cave")) return Topic.TWINE;
		if (steward(q) || q.contains("four watches") || q.contains("watch towers") || q.contains("rescue compass") || q.contains("scarlet towers")) return Topic.FOUR_WATCHES;
		if (q.contains("signal meadow") || q.contains("field relay")) return Topic.FIELD_RELAY;
		if (q.contains("night register") || q.contains("recovery loft") || q.contains("recovery station") || q.contains("signal school infirmary"))
			return Topic.RECOVERY;
		return SHIP.matcher(q).find() ? Topic.SHIP : CROSSING.matcher(q).find() ? Topic.CROSSING : WARD.matcher(q).find() ? Topic.WARD
				: HUNT.matcher(q).find() ? Topic.HUNT
				: PINE.matcher(q).find() ? Topic.PRACTICE
				: FURNACE.matcher(q).find() ? Topic.FURNACE : GUARDIAN.matcher(q).find() ? Topic.GUARDIAN
				: Topic.NONE;
	}

	private static boolean hour(String q) {
		return q.contains("first hour") || q.contains("hour grove") || q.contains("close the loop")
				|| q.contains("time rift") || q.contains("dawn meadow") || q.contains("giant clock");
	}

	private static boolean near(double x,double z,net.minecraft.core.BlockPos pos) {
		return Math.abs(x-pos.getX())<90 && Math.abs(z-pos.getZ())<90;
	}

	private static boolean atMountain(double x,double z) {
		return Math.abs(x-LastMountain.CENTRE.getX())<115 && Math.abs(z-LastMountain.CENTRE.getZ())<150;
	}

	static Topic nearby(String q,double x,double y,double z,boolean next) {
		if ((atMountain(x,z) || near(x,z,DawnShore.ARCH) || near(x,z,DawnShore.LANDING)) && (next || OUT.matcher(q).matches() || q.matches("(?:which hand|which lever|which plate|how do (?:i|we) (?:get back|fuse them|use the plates))[?!. ]*")))
			return Topic.LAST_MOUNTAIN;
		if (next && x>=2295 && x<=2313 && z>=2094 && z<=2113 && y>=93 && y<=98) return Topic.PURSUIT;
		if (next && x>=858 && x<=918 && z>=2032 && z<=2080 && y>=64 && y<105) return Topic.WEST_MILL;
		if (next && x>=2108 && x<=2168 && z>=2078 && z<=2122 && y>=93 && y<=122) return Topic.FOURTH_SIGNAL;
		if ((next || OUT.matcher(q).matches()) && Math.hypot(x-4016,z-2112)<210) return Topic.FETTER;
		if (next && Math.abs(x-2328)<52 && z>=1929 && z<=2065 && y>=83) return Topic.GLASS_KEEP;
		if (Math.abs(x-2196)<28 && z>2054 && z<2116 && y>=92 && y<168
				&& (next || q.contains("dial") || q.contains("how do i use"))) return Topic.EXCHANGE;
		if ((next || q.matches("(which button|which one|left or right|where is the scanner|how do (i|we) get out)[?!. ]*"))
				&& Math.abs(x-2304)<15 && z>=2014 && z<=2087 && y>=13 && (y<=22 || z>=2074 && y<89)) return Topic.RED_SUN;
		if ((inVault(x,y,z) || inLab(x,y,z) || atHearth(x,y,z)) && (next || q.matches("(?:which lever|how do (?:i|we) (?:get out|open (?:this|the door))|what does (?:it|this) cost)[?!. ]*")))
			return Topic.RETURN_BENCH;
		if (inTwine(x,y,z) && (next || q.matches("(?:how do (?:i|we) (?:get out|regroup|find (?:you|each other))|where is the (?:exit|loom|lodestone)|what is (?:that|this) glow)[?!. ]*")))
			return Topic.TWINE;
		if (atRelay(x,y,z) && (next || q.matches("(?:which lever|what does (?:this|it|the lever) do|why is it silent|how do i reset it)[?!. ]*")))
			return Topic.FIELD_RELAY;
		if (inLoft(x,y,z) && (next || VISIT.matcher(q).matches() || q.matches(
				"(?:why (?:is it dark|isn't it working)|what does it cost|where is the (?:plate|copper|console|register|lectern))[?!. ]*")))
			return Topic.RECOVERY;
		if (aboard(x,y,z) && q.matches("(?:what do (?:i|we) do with (?:this|the) (?:stone|cobblestone)|which (?:window|brick|pane))[?!. ]*")) return Topic.SHIP;
		if ((StillwaterHollow.weight(x,z)>.01 || x>=-4361 && x< -4299 && z>=-586 && z< -487 && y>=46 && y<76)
				&& (next || OUT.matcher(q).matches() || DETAIL.matcher(q).matches())) return Topic.CROSSING;
		if (x>=793 && x<836 && z>=-4422 && z< -4340 && y>=83 && y<112
				&& (next || VISIT.matcher(q).matches())) return Topic.WARD;
		if ((x>800 && x<870 && z>=-4210 && z< -4130 || x>=1055 && x<=1154 && z>-3915 && z< -3852
				|| Math.hypot(x-1482,z+4278)<34) && (next || q.matches("(?:which (?:switch|lever|floor)|what (?:do i brush|order)|where is the (?:gravel|rose))[?!. ]*")))
			return Topic.HUNT;
		if (Math.hypot(x+4352,z+614)<150 && (next || OUT.matcher(q).matches())) return Topic.PRACTICE;
		if (nearFurnace(x,z) && y>=56 && y<=105 && (next || OUT.matcher(q).matches()
				|| q.matches("(?:where (?:is|are) the (?:stairs|glass|switch|lever)|what do i hold|which hand)[?!. ]*")))
			return Topic.FURNACE;
		return Topic.NONE;
	}

	private static boolean inTwine(double x,double y,double z) {
		return x>=796 && x<809 && z>=-4594 && z< -4564 && y>=80 && y<(z< -4573?86:90);
	}

	private static boolean atRelay(double x,double y,double z) {
		return x>=76 && x<90 && y>=86 && y<91 && z>=-4551 && z< -4544;
	}

	private static boolean atHearth(double x,double y,double z) {
		return x>=2365 && x<=2420 && y>=83 && y<=102 && z>=2076 && z<=2148;
	}

	private static boolean inLab(double x,double y,double z) {
		return y>=67 && y<83 && z>=-4539 && z< -4524
				&& (x>=94 && x<108 || x>=90 && x<94 && y<74 && z>=-4536 && z< -4534);
	}

	private static boolean inVault(double x,double y,double z) {
		return x>=73 && x<94 && y>=74 && y<83 && z>=-4539 && z< -4523;
	}

	private static boolean inLoft(double x,double y,double z) {
		return x>=73 && x<85 && y>=118 && y<125 && z>=-4539 && z< -4528;
	}

	private static boolean aboard(double x,double y,double z) {
		return x>=-4335 && x< -4314 && z>=-583 && z< -561 && y>=48 && y<61;
	}

	static String answer(Topic topic,String question,List<String> log,boolean middle,double x,double y,double z) {
		if (topic==Topic.LAST_MOUNTAIN) {
			var q=normalize(question);
			boolean here=middle && atMountain(x,z);
			boolean grove=middle && near(x,z,DawnShore.ARCH);
			boolean dawn=middle && near(x,z,DawnShore.LANDING);
			if ((grove || dawn) && (OUT.matcher(q).matches() || q.contains("leave") || q.contains("return") || q.contains("get back")))
				return "Touch the lodestone at "+(grove?DawnShore.GROVE:DawnShore.LANDING).toShortString()+" with an empty hand. I’ll follow.";
			if (dawn) return log.contains(FirstHour.CLOSED)
					?"You lit the very spark that led us here. Lend Borrowed Seconds to someone else and the spring resets in thirty seconds."
					:"Follow the cornflowers north. Touch the sea lantern with a Nether Star or the Rainbow Crystal. Even the sun needed a hand once.";
			if (grove) return "Wind the lodestone with a clock. Put it away. Walk through the dial and touch the chiseled floor with both hands empty. Twenty seconds.";
			if (hour(q) && FirstHour.victorious(log)) return "Empty hand, clock offhand. Touch the scar at -9201, 79, -2992 on Last Mountain. Keep your Rainbow Crystal.";
			if (hour(q)) return "Kill the echo at the white scar first. I’ll show you the way through time once it’s dead.";
			if (here && (OUT.matcher(q).matches() || q.contains("leave") || q.contains("return") || q.contains("get back")))
				return "South, down the valley. Touch the lodestone at "+LastMountain.LANDING.toShortString()+" empty-handed. Even if you lost the crystal, the way back is open.";
			if (q.contains("white scar") || q.contains("curse echo") || q.contains("first curse")) {
				if (FirstHour.victorious(log))
					return "You killed the echo. Look at the hillside. Still white. Touch the scar empty-handed with a clock offhand. The east chest still takes redstone for the staff.";
				if (!here) return "The echo haunts Last Mountain. Empty hand on the Hub press’s gold, Rainbow Crystal offhand. Bring a charged Redstone Staff.";
				return "Raise the Last Mantle. Staff on the calcite at -9201, 79, -2992, Rainbow Crystal offhand. Run south beneath the chain. Crouch, hold its head in your sights, then hit it before it rises.";
			}
			if (q.contains("last mantle") && (q.contains("share") || q.contains("work") || q.contains("how long") || q.contains("what does") || q.contains("what is")))
				return "Hold the Rainbow Crystal and crouch when the Vessel strikes. Stay within eight blocks of your teammate with a clear line of sight. If neither of you has a team, both crouch. One fuse buys seven deflections for five minutes.";
			if (!here) return "Take a charged Redstone Staff to the Hub press. Hold the Rainbow Crystal offhand, or a Nether Star with all seven crystals in your pack. Touch the gold at 0, 64, -3037 empty-handed. Stand still.";
			if (q.contains("plate") || q.contains("fuse") || q.contains("star") || q.contains("seven"))
				return "Touch each plate with its matching crystal. Stand on the central gold and pull the lever with a Nether Star. The Rainbow Crystal comes straight to you.";
			if (z>LastMountain.CENTRE.getZ()+48) return "North through the valley. Look for the lights beneath the overhang. Match each crystal to its plate. Pull the lever with a Nether Star from the gold pedestal. Already fused? Take it to the east chest.";
			return "Touch the east chest with the Rainbow Crystal in your main hand. Move it offhand, take the charged Redstone Staff and pull the lever from the gold pedestal. Keep the crystal in hand. Crouch when the Vessel strikes to cover a nearby ally.";
		}
		if (topic==Topic.HEART_FORGE) {
			if (!log.contains("scarlet_quiet_ward")) return "The forge lies behind the pulse display. Ask me about the Quiet Ward first.";
			if (ShadowFieldGuide.normalize(question).contains("staff")) return "Take the south stair at 2402, -16, 2080. One blaze rod in your fist, a redstone block in the other. Touch the stone at 2402, -25, 2135. Save a fuse for the Vessel’s freeze. You’re no use to me paralysed.";
			return "Raise the lever at 2395, -14, 2066. Stand on either booth stone with a redstone block offhand. Touch it with an iron sword, or empty-handed in full iron. Crouch and strike with the charged blade and a Rainbow Crystal offhand to break Reconstitution.";
		}
		if (topic==Topic.QUIET_WARD) {
			String q=ShadowFieldGuide.normalize(question);
			if (q.contains("sky vault") || q.contains("distant caller")) {
				if (log.contains("scarlet_sky_vault"))
					return "Compass in your fist, clock offhand. Crouch and use it. The weakest caller crouching with dust offhand gets your borrowed seconds.";
				return "Learn Borrowed Seconds and mask your pulse. Walk through the north gallery of the Quiet Ward. Touch the stone at 2368, -8, 2009 with a clock.";
			}
			if (!log.contains("scarlet_clock_rescue")) return "Get the mill running first. The heart below the scanner needs a pulse.";
			if (log.contains("scarlet_quiet_ward")) return "Redstone dust offhand fools one shadow each pursuit. Use the glass heart at 2362, -15, 2068 with dust offhand to purge poison and decay.";
			return "East door by the scanner at 2310, 15, 2070. Empty hand, dust offhand. Touch the coil at 2315, 15, 2072. Thirty seconds to reach the stone below at 2362, -15, 2068.";
		}
		if (topic==Topic.PURSUIT) {
			if (!log.contains("scarlet_clock_rescue")) return "Fix the clock drive at West Mill first.";
			if (log.contains("scarlet_towers_online")) return "Clock offhand on the upstairs map table at 2309, 93, 2094. One pulse per minute.";
			return "Empty hand, clock offhand. Touch the scanner at 2307, 16, 2065. Ride up and step into open sky. Dodge the shadows for thirty seconds. Ring the relay in the lodge loft.";
		}
		if (topic==Topic.WEST_MILL) {
			if (!log.contains("scarlet_fourth_signal")) return "Stop the shutdown in Scarlet Wood first. Ask me about the fourth signal.";
			if (middle && Math.abs(x-888)<=30 && Math.abs(z-2056)<=24)
				return log.contains("scarlet_clock_rescue")?"Use the landing at 900, 64, 2056 empty-handed to return to the core."
						:"Crouch with redstone dust in hand at the copper socket at 880, 65, 2053. One pinch will do.";
			if (log.contains("scarlet_clock_rescue")) return "Tune the Rose Exchange. Down in the core, a monster’s blow costs the same charge as an arrow.";
			return "Clock offhand, main hand empty. Touch the Red Sun bench at 2314, 16, 2024. Bring redstone dust.";
		}
		if (topic==Topic.FOURTH_SIGNAL) {
			if (log.contains("scarlet_fourth_signal")) return "Tune the Rose Exchange with redstone dust. Its twelve charges cover you at the market and in the core too.";
			if (!log.contains("fetter_apprentice")) return "Free the frozen apprentice inside the armour first.";
			if (middle && y<47 && Math.abs(x-2304)<24 && z>=1994 && z<=2084) return "Compass offhand. South breaker at 2294, 16, 2026. You need a false arrival and a lift ride first.";
			return "Five minutes. Compass offhand, main hand empty. Crouch at the rose dial, touch the market scales at 2132, 93, 2100, then ride the lift east. Use the southern breaker.";
		}
		if (topic==Topic.FETTER) {
			if (middle && Math.hypot(x-4016,z-2112)<210) {
				if (OUT.matcher(ShadowFieldGuide.normalize(question)).matches()) return "South gate, 4016, 80, 2174. Empty hand on the stone.";
				if (log.contains("fetter_apprentice")) return "Compass offhand on the clock for Glass Keep. South gate for the Hush.";
				return "North to 4016, 86, 2066. Crouch with an empty hand on the dial. One echo shard from your other hand takes the apprentice’s place.";
			}
			return "Learn Twin Veil first. Empty hand on the visor at 3200, 83, 2106 with an echo shard offhand. Bring a compass too.";
		}
		if (topic==Topic.GLASS_KEEP) {
			if (log.contains("scarlet_quiet_return") && !ShadowFieldGuide.normalize(question).contains("where"))
				return "Crouch and use an echo shard with a spyglass offhand. One ally can crouch within four blocks with a spyglass offhand. Twelve seconds. Hide your armour.";
			if (!log.contains("scarlet_exchange")) return "Tune the Rose Exchange first. The dial is west of the lodge at 2196, 93, 2100.";
			if (middle && Math.abs(x-3200)<75 && z>=2080 && z<2290)
				return "Walk through the lower arch. No sprinting, flight or hits. Within two minutes touch the visor at 3200, 83, 2106 with a spyglass offhand.";
			return "Take the orchard stairs northeast of the lift. Spyglass offhand, empty hand on the eye at 2328, 132, 1963.";
		}
		if (topic==Topic.EXCHANGE) {
			if (!log.contains("scarlet_four_watches")) return "The Rose Exchange needs four signatures. Wake the four rooftop watches in Scarlet Wood.";
			if (!log.contains("scarlet_sun_online")) return "Go behind the lodge. Restart the Red Sun below the lift before you touch that dial.";
			if (!log.contains("mire_voices")) return "The watches would shoot the prisoners. Take a compass offhand to the charging bench and read the visor in the Hush first.";
			if (log.contains("scarlet_exchange") && question.contains("shot")) return "Twelve hostile shots shared between everyone. Two minutes at most. The dial tells you what’s left.";
			return "West of the lodge, beneath the great dish. Empty hand on the rose at 2196, 93, 2100. Redstone dust offhand. Save it for a volley.";
		}
		if (topic==Topic.RED_SUN) {
			if (middle && Math.abs(x-3200)<256 && Math.abs(z-2112)<256)
				return ShadowFieldGuide.normalize(question).matches(".*(leave|return|get out).*")
						? "Walk south. Empty hand on the landing at 3200, 71, 2266."
						: "The helmet is hollow. Climb the red steps. Compass offhand, empty hand on the stone at 3200, 83, 2106.";
			if (!middle || Math.abs(x-2304)>20 || z>2088 || z<2014 || y>22)
				return "Behind the Scarlet Wood lodge, look for a white doorway in the grass. Empty hand on the floor stone at 2304, 83, 2080.";
			String words=ShadowFieldGuide.normalize(question);
			if (words.contains("get out") || words.contains("return"))
				return "South over the bridge. Touch the stone at 2304, 14, 2080 empty-handed. If it refuses, climb the ladder four blocks west.";
			if (log.contains("scarlet_sun_online"))
				return "The bench opposite the switches. Touch the lodestone at 2314, 16, 2024 with an empty Miniportal. Or keep your hand empty and hold a compass offhand to enter the Hush.";
			if (!log.contains("scarlet_four_watches")) return "The scanner wants all four rooftop signals. Ask me about the four watches.";
			if (z>=2063 || words.contains("scanner"))
				return "Black button to your right facing north at 2307, 16, 2065. Scan empty-handed. Five minutes to reach the west console.";
			return "The left circuit ends in cracked stone. I’d pick the copper on the right. If the lamps stay dark, scan again near the lift.";
		}
		if (topic==Topic.FOUR_WATCHES) {
			if(steward(ShadowFieldGuide.normalize(question))) {
				if(log.contains("scarlet_steward"))
					return "Torch for the weakest, dust for the nearest. Redstone in your offhand, compass in your fist. Crouch and use it. Click a crouching caller holding dust offhand with the torch setup. One Heart Forge fuse draws out Wither.";
				return "The steward abandoned his chair. Finish the tower pursuit, then take paper to his lectern at 2346, 89, 2093 in Scarlet Wood.";
			}
			if(log.contains("scarlet_four_watches"))
				return "Crouch with dust offhand and use a compass in your main hand. I can hear wounded allies and anyone else crouching with dust offhand and no team if you’re unteamed too.";
			return "Scarlet Wood. Rookery northwest, survey clock northeast, fishing loft southeast, mill southwest. Empty hand on each roof lever. Dust offhand buys you ten minutes instead of three seconds.";
		}
		if (topic==Topic.RETURN_BENCH) {
			String q=ShadowFieldGuide.normalize(question);
			if (middle && atHearth(x,y,z))
				return "The potters left a way home. Stand on the copper at 2392, 87, 2112. Dust in your off hand, Miniportal in your main hand. Use it in the air. Or take the west track to the lodge.";
			if (q.contains("first hearth") || q.contains("old red kingdom"))
				return "A road older than the throne. Stand on the copper seal in the chain lab at 102, 67, -4530. Hold redstone dust in your off hand and use a charged Miniportal in the air.";
			if (middle && inLab(x,y,z)) {
				if (x>=101 && x<104 && z>=-4531 && z< -4528 && y<69 && !q.contains("lever") && !q.contains("get out"))
					return "The copper seal remembers First Hearth. Redstone dust in your off hand, Miniportal in your main. Keep one charge for the return.";
				if (q.contains("lever") || q.contains("get out") || q.contains("door"))
					return "West wall. Pull the lever beside the red glass at 94, 68, -4535. Climb the ladder and open the hatch. If someone locks you in, use the lever inside.";
				if (q.contains("charg") || q.contains("wind"))
					return "The winding bench is upstairs. Take the oak stair back to the blue windows and touch the lodestone with your Miniportal and a redstone block.";
				return "Count the chains. Four sockets, three still holding. Someone thought they could loosen just one. Look where the loose end points.";
			}
			if (q.contains("chain lab") || q.contains("counterweight"))
				return "Below the Emberwatch range. Descend at 94, 86, -4512. Past the iron door, look east of the cartographer’s desk for the oak stair.";
			if (!middle || !inVault(x,y,z))
				return "A shard restores two trips to a spent Miniportal. For ten, bring a redstone block to Emberwatch. Descend beside the archery range at 94, 86, -4512.";
			if (x<83 || q.contains("lever") || q.contains("door") || q.contains("get out"))
				return "The iron door has a lever on either side of its south post. Follow the red stripe back past the wrecked wheel to reach the stairs.";
			return "Miniportal in your sword hand, one redstone block in the other. Touch the lodestone at 87, 75, -4534 with two charges or fewer. Bind your own Lodestone before you travel.";
		}
		if (topic==Topic.TWINE) {
			if (middle && inTwine(x,y,z)) {
				String q=normalize(question);
				if (q.contains("glow")) return "Something hot behind the glass. Watch the floor. I smell scorched soles.";
				if (q.contains("loom")) return "East side of the workroom, under the hanging chain. 805, 80, -4580.";
				if (z< -4573) return "Back through the timber braces. Pass the cold fire and climb south at 799, 80, -4574. Meet at the lodestone above.";
				return "Each of you, touch a plain compass to the lodestone at 801, 87, -4566. It will point back here while you’re in Middleworld.";
			}
			return "Twine Hollow. Follow the Glass Wood trail north from Coppercross. At 799, 87, -4565, take the steps down beside the lantern. Bring a compass.";
		}
		if (topic==Topic.FIELD_RELAY) {
			if (middle && atRelay(x,y,z))
				return "Throw the lever by the path. Three lights, three knocks. If you miss one, check the space above the note blocks. Switch it off before you try again.";
			return "Behind Emberwatch’s Signal School. Go around the east window and follow the poppies to the lever at 86, 87, -4547.";
		}
		if (topic==Topic.RECOVERY) {
			String q=normalize(question);
			if (q.contains("register") || q.contains("lectern")) {
				if (!middle || !inLoft(x,y,z)) return "Emberwatch. Take the red stripe east across the Signal School roof. The night register is behind the machine in the recovery loft.";
				return "Behind the red glass, at 82, 119, -4536. Touch the empty lectern with both hands empty. Read the morning shift’s entry. That’s how I know she came back.";
			}
			if (!middle || !inLoft(x,y,z)) return "Emberwatch. Climb the Signal School to the roof and follow the red line east. Bring redstone dust. Leave the amethyst behind.";
			return "One patient on the plate. Crouch for an ally’s help, or do it yourself. Use one redstone dust on the copper beside the brewing stand. Four hearts at most. Keep the ward below quiet.";
		}
		if (topic==Topic.CROSSING) {
			String q=normalize(question);
			boolean leave=OUT.matcher(q).matches() || q.contains("get back") || q.contains("escape") || q.contains("get out") || q.startsWith("how do i leave");
			return LastCrossing.guide(log,middle?x:0,y,middle?z:0,leave);
		}
		if (topic==Topic.SHIP) return com.powers.realm.FerryMending.guide(log,middle && aboard(x,y,z));
		if (topic==Topic.WARD) return CopperWardVisit.guide(log);
		if (topic == Topic.HUNT) return com.powers.realm.CopperHunt.guide(log);
		if (topic == Topic.PRACTICE) return pine(log,middle,x,z);
		if (topic == Topic.FURNACE) return furnace(question,log,middle,x,z);
		if (topic == Topic.GUARDIAN) return com.powers.realm.FerrymanGuard.guide(log);
		return "";
	}

	private static String pine(List<String> log,boolean middle,double x,double z) {
		if (!middle || Math.hypot(x+4352,z+614)>150) return "Emberwatch Academy. Touch the middle archery target at 83, 88, -4523 empty-handed. That opens the Pine Ring.";
		return com.powers.realm.PineLesson.guide(log)+" The south dock takes you home. East bank for Stillwater.";
	}

	private static boolean nearFurnace(double x,double z) {
		return x>=-3240 && x< -3159 && z>=830 && z<1028;
	}

	private static String furnace(String q,List<String> log,boolean middle,double x,double z) {
		return com.powers.realm.EmberRescue.guide(log,middle && nearFurnace(x,z),OUT.matcher(normalize(q)).matches());
	}
	private static boolean steward(String q) {
		return q.contains("vacant chair") || q.contains("empty chair") || q.contains("steward")
				|| q.contains("weakest call") || q.contains("triage compass");
	}
}
