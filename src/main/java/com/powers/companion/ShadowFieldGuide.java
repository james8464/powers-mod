package com.powers.companion;

import com.powers.PowersItems;
import com.powers.entity.CombatCombinations;
import com.powers.entity.FirstVessel;
import com.powers.player.PlayerPowers;
import com.powers.realm.ChamberGifts;
import com.powers.realm.ColourKingdom;
import com.powers.realm.DryStorm;
import com.powers.realm.GlassLesson;
import com.powers.realm.HarbourOrders;
import com.powers.realm.Lockup;
import com.powers.realm.OrangeInquiry;
import com.powers.realm.SecondPulse;
import com.powers.realm.SevenFares;
import com.powers.realm.StillSeaTrial;
import com.powers.realm.SunspireDecoy;
import com.powers.realm.TempleRite;
import com.powers.realm.WatchPost;
import com.powers.realm.WhiteWitness;
import com.powers.realm.worldgen.CrystalTreasury;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillSea;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;

/** On-demand advice from the owner's journal and visible mobs. Never submits an order. */
final class ShadowFieldGuide {
	enum Topic { NONE, VESSEL, FARE, THRONE, WATCH, LINKS, HARBOUR, VAULT, TEMPLE, STORM, HUB, INQUIRY, GLASS, DECOY, KEEP, INDIGO, REACH, CHAMBER, TULIPS, INFIRMARY, TREASURY, CAMP, LOCKUP, CINDERS, LIBRARY, HERALD, CREATURE, NEAREST }

	private static final Pattern QUESTION = Pattern.compile("^(?:what|where|which|who|how|why|can|could|is|are|"
			+ "tell me|show me|point me|directions|read|check|next|any|status|nearest|closest|nearby|boss|vessel|throne|creature|mob)\\b");
	private static final Pattern FOE = Pattern.compile("\\b(?:vessel|boss|he|him|his|seals?|world suture|last firmament)\\b");
	private static final Pattern MOVE = Pattern.compile("\\b(?:cast(?:ing)?|channel(?:ling|ing)?|charging|winding up|"
			+ "doing|up to|attack|preparing|spell|interrupt|stop|break|counter|beat|survive|seals?|lightning|bolts?|weakness)\\b");
	private static final Pattern BODY = Pattern.compile("\\b(?:mob|creature|enemy|monster|target|beast|looking at|aiming at)\\b");
	private static final Pattern WATCH = Pattern.compile("\\bwatch[ -]?(?:posts?|stations?)\\b|"
			+ "^(?:where|next|nearest|closest|directions|point me|show me)\\b.*\\bwatch(?: here| please)?[?!. ]*$");
	private static final Pattern LINKS = Pattern.compile("\\b(?:bells|watches)\\b");
	private static final Pattern LISTEN = Pattern.compile("\\b(?:linked|connected|unlocked|hear|heard|reached)\\b");
	private static final Pattern HUB_ROUTE = Pattern.compile("\\b(?:where(?:'s| is)|find|reach|takes? (?:me|us) to|"
			+ "(?:get|go|walk|travel|return|way|route|path|gate|launch|beam|directions)(?: back)? (?:to|into)) "
			+ "(?:the )?(?:rainbow )?hub(?: platform)?(?=[?!. ]*$| (?:from|without|in|using|again|please)\\b)");
	private static final Pattern LAUNCH = Pattern.compile("\\b(?:(?:orange|wick house|heartway) (?:beam|launch)"
			+ "|(?:beam|launch) (?:at|behind|near|by) wick house|(?:closest|nearest) launch"
			+ "|(?:get back|return) from wick house)\\b(?! (?:spell|attack|power|damage)\\b)");
	private static final String SHADES = "(?:(?:the |those )?(?:seven(?: (?:figures|shades|shadows))?|shadows|shades))";
	private static final Pattern RELEASE = Pattern.compile("(?:(?:did (?:i|we)|who) let (?:them|"+SHADES+") out"
			+ "|(?:who (?:released|freed)|did (?:i|we) (?:release|free)) (?:them|"+SHADES+")"
			+ "|what (?:escaped|got out|have (?:i|we) released|did (?:i|we) (?:release|let out)))(?: from the temple)?[?!. ]*");
	private static final Pattern STONE = Pattern.compile("(?:why didn'?t (?:the )?(?:stone|walls?|door) (?:stop|hold) (?:them|"+SHADES+")"
			+ "|(?:can|could|did|how did) (?:they|"+SHADES+") (?:walk|pass|go|run) through (?:the )?(?:walls?|stone|door))[?!. ]*");
	private static final Pattern REMAIN = Pattern.compile("(?:are "+SHADES+" still (?:here|in the temple)|where did "+SHADES+" go)[?!. ]*");
	private static final Pattern CROSSING = Pattern.compile("\\b(?:why|how) (?:(?:did|does|would) )?(?:that|the|this) "
			+ "(?:(?:violet|blue|one[- ]way) )?(?:portal|gate|arch) "
			+ "(?:let (?:me|us) (?:in|through)|open for (?:me|us)|allow (?:me|us) (?:in|through))\\b");
	private static final Pattern DELIVERY = Pattern.compile("\\b(?:(?:where|who) (?:do|can|should|could) (?:i|we) "
			+ "(?:take|deliver|bring|give|drop off|hand in)|who (?:needs|wants|takes)) "
			+ "(?:(?:this|that|these|those|the|my|our|some) )?(?:parcels?|cargo|delivery|goods|supplies|"
			+ "cookies?|flowers?|(?:orange )?tulips?|logs?|planks?|timber|(?:honey )?bottles?|honey|fish|(?:white )?wool|(?:raw )?cod)\\b");
	private static final Pattern MISSING = Pattern.compile("\\b(?:(?:lost|missing|stolen|stole|took) (?:a |the |their |his |her )?seal"
			+ "|seal (?:go |went |is |was )?(?:missing|stolen|lost)|warden'?s (?:hall|house|seal|lectern)"
			+ "|orange (?:village|avenue|seal|warden)|(?:who|whom) .*ask on the avenue"
			+ "|(?:where|how) (?:do|can|should) (?:i|we) knock(?! (?:back|out|down))|door knocking"
			+ "|knock(?:ing)? (?:at|on) (?:the |a )?(?:front )?doors?"
			+ "|(?:whose|which|what) (?:front )?door .*knock)\\b");
	private static final Pattern ORANGE = Pattern.compile("\\b(?:coppercross|orange)(?! (?:crystal|beam|tulips?|sword|power))\\b");
	private static final Pattern OUTBREAK = Pattern.compile("\\b(?:infection|infected|outbreak|corruption"
			+ "|what happened (?:in|to|at) (?:the )?(?:orange|coppercross))\\b");
	private static final Pattern ORIGIN = Pattern.compile("\\b(?:from|spread|enter(?:ed)?|arrive[ds]?|start(?:ed)?|begin|began|reach(?:ed)?|get into)\\b");
	private static final Pattern WITNESS = Pattern.compile("(?:who (?:else )?(?:saw|witnessed) (?:it|that)"
			+ "|what (?:was stolen|went missing)|who(?:'s| is) (?:my |the )?next witness|which door next)[?!. ]*");
	private static final Pattern REACH = Pattern.compile("\\b(?:white (?:reach|horizon)|still sea(?:'s)? witness"
			+ "|(?<!aureate )witness (?:on|in|of|at|from|by) (?:the )?still sea"
			+ "|(?:seven|7)(?: (?:rulers|shades|figures|shadows))? (?:(?:take|took) (?:(?:their |the )?crystals back|back (?:their |the )?crystals)"
			+ "|(?:reclaim(?:ed)?|withdraw|withdrew) (?:their |the )?crystals))\\b");
	private static final Pattern EXIT_REACH = Pattern.compile("\\b(?:exit|way out|way back|return (?:stone|path|trip)|"
			+ "(?:i|we|to) (?:leave|escape|return (?:home|to the still sea|from)|(?:go|get|walk|head) (?:out|back|home)))\\b(?! to (?:the )?white)");
	private static final Pattern BASIN = Pattern.compile("\\b(?:glass ?woods?|gold(?:en)? (?:basin|pit|sill)"
			+ "|(?:gold(?: and |-and-))?glass (?:prison|enclosure|pit|quarantine)|(?:quarantine|containment) (?:glass|house|pit|basin)"
			+ "|glass (?:on|above|over) (?:a )?gold|gold (?:under|beneath) (?:the )?glass)\\b");
	private static final Pattern CONTAIN = Pattern.compile("\\b(?:(?:hold back|contain|stop|prevent|block|keep|quarantine) "
			+ "(?:the )?(?:spread of (?:the )?darkness|darkness(?:'s)? (?:from )?(?:spread(?:ing)?|growth|growing))"
			+ "|(?:contain|quarantine|hold back) (?:the )?darkness(?=[?!. ]*$)"
			+ "|protect (?:my |the )?(?:stained |tinted )?glass(?: from (?:the )?darkness)?(?=[?!. ]*$))\\b");
	private static final Pattern RESCUE = Pattern.compile("(?:who was rescued|did (?:they|both neighbou?rs) survive"
			+ "|(?:does|did|can) (?:it|that|this) cure (?:the )?darkness)[?!. ]*");
	private static final Pattern ASK_GLASS = Pattern.compile("^(?:how|where|what|which|who|why|is|do|does|did|"
			+ "will (?:the|gold|glass|a)|(?:can|could) (?:i|we|a|the|gold|glass|you tell me)|directions|tell me|show me)\\b");
	private static final Pattern WINTER = Pattern.compile("\\b(?:(?:snow(?:y|[- ](?:buried|covered)|ed[- ]in)?|winter|frozen|yellow|sunspire) "
			+ "(?:bunker|shelter|hideout)|(?:frozen|icy|ice) (?:pond|lake)|iron cell"
			+ "|(?:bunker|shelter|hideout) (?:buried )?(?:in|under|beneath|by|near|past) (?:the )?(?:snow|ice|sunspire|yellow kingdom))\\b");
	private static final Pattern LURE = Pattern.compile("\\b(?:decoy|ambush(?:ed)?|trap(?:ped)?|bait|lure|end rod|button"
			+ "|(?:follow(?:ed)?|chased?) (?:my|the|our|your) (?:energy|power))\\b");
	private static final Pattern LURE_SITE = Pattern.compile("\\b(?:sunspire|yellow(?! (?:crystal|power|sword))|battery|bunker|pond|on the ice)\\b");
	private static final Pattern TULIP_TRAIL = Pattern.compile("\\b(?:shy trader|trader'?s (?:flowers?|tulips?|note|chest)|"
			+ "(?:orange |three |3 |extra )?tulips?|(?:three|3) (?:orange )?flowers|flower chest|chest .*flowers|quay chest)\\b");
	private static final Pattern PULSE_SITE = Pattern.compile("\\b(?:infirmary|second pulse|watch ?keeper|redstone heart|lapis (?:tile|pad)"
			+ "|gold or obsidian|obsidian or gold|(?:yellow|sunspire)(?:'s)? (?:hospital|sickroom|ward|cistern))\\b");
	private static final Pattern LEDGER = Pattern.compile("\\b(?:treasury|crystal (?:ledger|counter|display|collection|storage)|(?:store|stash|bank|keep) (?:my |our |the )?crystals"
			+ "|(?:glass|seven|7|crystal|colou?red) lens(?:es)?|(?:which|what|how many) crystals "
			+ "(?:am i (?:carrying|missing)|do i (?:have|carry)|have i (?:got|collected)|are missing))\\b");
	private static final Pattern CHAMBER_SITE = Pattern.compile("\\b(?:(?:orange|amber|coppercross) (?:crystal )?(?:cavern|cave|mine|vault|chamber|gift|trial|lava|(?:pressure )?plates?|lamps?)"
			+ "|underwater (?:glass|skylight)|glass under (?:the )?harbou?r|pressure plates? (?:in|under) (?:the )?(?:orange|coppercross)"
			+ "|(?:red|ember) (?:crystal )?(?:crypt|vault|cave|chamber|gift)|red (?:crystal )?(?:comes? |go(?:es)? |be )?(?:the )?last)\\b");
	private static final Pattern ASK_DECOY = Pattern.compile("^(?:how|where|what|when|which|who|why|is|are|was|were|do|does|did|"
			+ "(?:can|could|would) (?:i|we|the|you (?:tell me|explain|show me))|tell me|show me|explain|directions)\\b");
	private ShadowFieldGuide() {}

	static boolean privateQuestion(ShadowRequest request) {
		// Both kinds enter ShadowCompanionMessaging.answer. In particular, “why did” is a diagnosis.
		return (request.kind() == ShadowRequest.Kind.CONVERSE || request.kind() == ShadowRequest.Kind.DIAGNOSE)
				&& (topic(request.original()) != Topic.NONE || BellwakeWitness.passenger(normalize(request.original())));
	}

	static String normalize(String line) {
		return line.strip().toLowerCase(Locale.ROOT).replace('’', '\'').replaceAll("\\s+", " ")
				.replaceFirst("^(?:hey[, ]+)?please[, ]+", "");
	}

	private static boolean inquiry(String q) {
		if (q.matches("^(?:can|could) you (?!tell me|show me|explain).*")
				|| q.matches(".*\\b(?:vessel|boss|world suture|last firmament)\\b.*")) return false;
		return MISSING.matcher(q).find() || WITNESS.matcher(q).matches()
				|| ORANGE.matcher(q).find() && (OUTBREAK.matcher(q).find() || q.contains("darkness") && ORIGIN.matcher(q).find());
	}

	private static boolean glassLesson(String q) {
		if (RESCUE.matcher(q).matches()) return true;
		boolean place = BASIN.matcher(q).find();
		if (!place && !CONTAIN.matcher(q).find()) return false;
		if (place && BASIN.matcher(q.replaceFirst("^the ", "").replaceFirst("[?!. ]+$", "")).matches()) return true;
		return ASK_GLASS.matcher(q).find() && !BODY.matcher(q).find() && !(FOE.matcher(q).find() && MOVE.matcher(q).find());
	}

	private static boolean decoy(String q) {
		boolean place=WINTER.matcher(q).find();
		if (!place && !(LURE.matcher(q).find() && LURE_SITE.matcher(q).find())) return false;
		if (BODY.matcher(q).find() || q.matches(".*\\b(?:force[ -]?field|vessel|boss|watch[ -]?post|throne)\\b.*")) return false;
		if (ASK_DECOY.matcher(q).find()) return true;
		String subject=q.replaceFirst("^the ","").replaceFirst("[?!. ]+$","");
		return WINTER.matcher(subject).matches()
				|| subject.matches("(?:(?:yellow |sun )?battery (?:trap|decoy)|(?:frozen )?pond ambush|sunspire decoy)");
	}

	static Topic topic(String line) {
		if (line == null || line.length() > ShadowRequest.MAX_MESSAGE_LENGTH) return Topic.NONE;
		String q = normalize(line);
		if (ShadowCinderGuide.fell(q)) return Topic.CINDERS;
		if (RELEASE.matcher(q).matches() || STONE.matcher(q).matches() || REMAIN.matcher(q).matches()) return Topic.TEMPLE;
		if (ASK_DECOY.matcher(q).find() || q.startsWith("should i ") || q.startsWith("should we ")) {
			if (REACH.matcher(q).find()) return ShadowOrders.steps(q).size()==1 ? Topic.REACH : Topic.NONE;
			if (LEDGER.matcher(q).find()) return Topic.TREASURY;
			if (PULSE_SITE.matcher(q).find()) return Topic.INFIRMARY;
			if (TULIP_TRAIL.matcher(q).find() && !DELIVERY.matcher(q).find()) return Topic.TULIPS;
			var advice=ShadowWatchGuide.landmarkAdvice(q);
			if (advice!=Topic.NONE) return advice;
		}
		if (ASK_DECOY.matcher(q).find() && !q.matches(".*\\b(?:(?:re)?charg(?:e|ing|ed)|cooldown|craft|recipe)\\b.*")
				&& (CHAMBER_SITE.matcher(q).find() || q.matches(".*\\b(?:red|orange)(?:'s)? crystal\\b.*")
				&& q.matches(".*\\b(?:where|find|earn|unlock|claim|obtain|get|reach|receive|trust(?:ed)?|qualify|requirements?|need|last)\\b.*")))
			return Topic.CHAMBER;
		if (ASK_DECOY.matcher(q).find() && q.matches(".*\\b(?:still sea|rain stair(?:case)?|(?:nightglass|indigo) (?:spire|tower|shaft|dive|trial)"
				+ "|upper (?:indigo )?(?:tower|gallery)|tower gallery|(?:gold(?:en)?|second|pale) (?:return )?beam(?! (?:spell|power|attack|damage))"
				+ "|mirror (?:sea|floor|trial)|(?:trial|reflection|apparition) (?:of|in|on) (?:the )?middle world)\\b.*"))
			return Topic.INDIGO;
		if ((HUB_ROUTE.matcher(q).find() || LAUNCH.matcher(q).find())
				&& q.matches("^(?:how|where|which|what|is|does|do|will (?:that|this|the)|(?:can|could) (?:i|we|you tell me)|"
						+ "tell me|show me|directions|nearest|closest)\\b.*")) return Topic.HUB;
		if (ASK_DECOY.matcher(q).find() && (ShadowWatchGuide.KEEPER.matcher(q).find() || q.matches(".*\\b(?:larkspur|draw ?bridge|yellow (?:castle|keep|siege|cannons?)"
				+ "|(?:shield|force ?field) (?:batteries|battery|banks|cells|repair)|siege (?:guns?|cannons?|bell)"
				+ "|(?:charge|repair|mend) (?:a |my |the )?(?:shield|force ?field) (?:at|in|with) (?:the )?(?:gold|yellow|keep))\\b.*")))
			return Topic.KEEP;
		if (glassLesson(q)) return Topic.GLASS;
		if (decoy(q)) return Topic.DECOY;
		if (q.matches("^(?:someone|somebody|the warden|i heard|did|has|was)\\b.*") && inquiry(q)
				|| q.matches("(?:the )?(?:orange (?:village|avenue|infection)|warden'?s hall|missing seal|door knocking)[?!. ]*"))
			return Topic.INQUIRY;
		if (!QUESTION.matcher(q).find()) return Topic.NONE;
		if (BellwakeWitness.passenger(q)) return Topic.NONE;
		if (LINKS.matcher(q).find() && LISTEN.matcher(q).find()) return Topic.LINKS;
		if (q.matches(".*\\b(?:dry storm|wick house|mushroom lamp|lamp in (?:the )?ember lodge|orange shipwright|"
				+ "black nail|(?:thunder|thundered) (?:indoors|inside|under the desk)|indoor thunder)\\b.*")) return Topic.STORM;
		if (q.matches(".*\\b(?:harbou?r|coppercross|orange kingdom|dockside|quay)\\b.*")
				&& q.matches(".*\\b(?:jobs?|deliver(?:y|ies)|orders?|chores?|work|errands?|parcels?)\\b.*")) return Topic.HARBOUR;
		if (q.matches(".*\\b(?:blue (?:vault|crypt|tomb|seal)|name vault|ember lodge|tidehaven tomb|buried watch)\\b.*"))
			return Topic.VAULT;
		if (q.matches(".*\\b(?:seven lights|(?:red|sealed|mountain|hillside) temple|temple (?:door|gate|trial|seal)|"
				+ "(?:the|seven|colou?red) pedestals?|seven (?:shades|figures|shadows))\\b.*")) return Topic.TEMPLE;
		if (CROSSING.matcher(q).find()) return Topic.VAULT;
		if (DELIVERY.matcher(q).find()) return Topic.HARBOUR;
		if (WATCH.matcher(q).find()) return Topic.WATCH;
		if (q.matches(".*\\b(?:fares?|ferry receipts?|ferry tickets?)\\b.*")) return Topic.FARE;
		if (q.matches(".*\\bthrones?\\b.*")) return Topic.THRONE;
		if (inquiry(q)) return Topic.INQUIRY;
		if (FOE.matcher(q).find() && MOVE.matcher(q).find()) return Topic.VESSEL;
		if (BODY.matcher(q).find() && q.matches(".*\\b(?:health|hp|hearts?|hurt|wounded|status|condition|"
				+ "burning|frozen|weak|shielded|attacking|doing|looking at|aiming at)\\b.*")) {
			return q.matches(".*\\b(?:nearest|closest|nearby)\\b.*") ? Topic.NEAREST : Topic.CREATURE;
		}
		return Topic.NONE;
	}

	static String answer(ServerPlayer owner, String question) {
		Topic topic = topic(question);
		if (topic == Topic.NONE) return RealmAtlas.of(owner.level())==RealmAtlas.BETWEEN
				? ShadowCinderGuide.nearby(question,owner.getX(),owner.getY(),owner.getZ()) : "";
		if (topic == Topic.HERALD) return ShadowWatchGuide.herald(question,owner.getOffhandItem().is(PowersItems.YELLOW_CRYSTAL));
		if (topic == Topic.CHAMBER) return chamber(question,k->ChamberGifts.guide(k,owner));
		if (topic == Topic.HARBOUR) {
			var log = PlayerPowers.get(owner).realmMemories();
			String cargo = HarbourOrders.forCargo(log, owner.getMainHandItem(), question);
			return "Coppercross, beyond the north bridge. " + (cargo.isEmpty() ? HarbourOrders.next(log) : cargo);
		}
		if (topic == Topic.LIBRARY || topic == Topic.CINDERS || topic == Topic.CAMP || topic == Topic.LOCKUP || topic == Topic.TREASURY || topic == Topic.INFIRMARY || topic == Topic.TULIPS
				|| topic == Topic.INDIGO || topic == Topic.REACH || topic == Topic.KEEP || topic == Topic.DECOY || topic == Topic.GLASS || topic == Topic.INQUIRY || topic == Topic.HUB
				|| topic == Topic.STORM || topic == Topic.TEMPLE || topic == Topic.VAULT || topic == Topic.FARE
				|| topic == Topic.THRONE || topic == Topic.WATCH || topic == Topic.LINKS) {
			return route(topic, question, PlayerPowers.get(owner).realmMemories(),
					RealmAtlas.of(owner.level()) == RealmAtlas.BETWEEN, owner.getX(), owner.getZ());
		}
		var shadow = PrivateCompanionManager.body(owner.getUUID()).orElse(null);
		if (!ShadowSenses.bound(owner, shadow)) return "Call me out of the blade. I need a look at them.";
		if (ShadowMagicState.blockedNow(owner, shadow)) return ShadowBattleMemory.suppression(owner);
		if (topic == Topic.CREATURE) {
			var aimed = ShadowSenses.sight(owner).entity();
			return aimed instanceof Mob mob && visible(owner, mob) ? condition(owner, mob)
					: "Put a creature in your sights. I’ll tell you where it hurts.";
		}
		if (topic == Topic.VESSEL) {
			var vessel = nearest(owner, FirstVessel.class);
			return vessel != null ? warning(vessel.telegraph())
					: "I need a clear look at the First Vessel. Keep him within thirty-two blocks.";
		}
		var mob = nearest(owner, Mob.class);
		return mob == null ? "No creature I can read within thirty-two blocks." : condition(owner, mob);
	}

	private static <T extends Mob> T nearest(ServerPlayer owner, Class<T> type) {
		return BoundedEntityCandidates.ofClass(owner.level(), type, owner.getBoundingBox().inflate(32), 32,
				mob -> visible(owner, mob)).stream()
				.min(Comparator.comparingDouble((T mob) -> owner.distanceToSqr(mob))).orElse(null);
	}

	private static boolean visible(ServerPlayer owner, Mob mob) {
		return mob.isAlive() && !(mob instanceof ShadowCompanionEntity) && owner.distanceToSqr(mob) <= 32 * 32
				&& ShadowSenses.observable(owner, mob) && ShadowSenses.loaded(owner.level(), owner.position(), mob.position())
				&& owner.hasLineOfSight(mob);
	}

	private static String condition(ServerPlayer owner, Mob mob) {
		double health = mob instanceof FirstVessel v ? v.effectiveHealth() : mob.getHealth();
		double max = mob instanceof FirstVessel v ? v.effectiveMaximumHealth() : mob.getMaxHealth();
		float ward = CombatCombinations.wardIntegrity(owner.level(), mob);
		return ShadowSenses.name(mob) + " has " + (int) Math.ceil(health) + "/" + (int) Math.ceil(max) + " HP."
				+ (ward > 0 ? " Ward at " + (int) Math.ceil(ward) + "." : "")
				+ (mob.getTarget() == owner ? " It wants you." : "")
				+ (mob.isOnFire() ? " It’s burning." : "")
				+ (CombatCombinations.chilled(mob) ? " Chilled. Shatter it." : "");
	}

	static String warning(FirstVessel.Telegraph cast) {
		if (cast == null) return "His hands are quiet. When the seals appear, hit him with Lightning Strike. One bolt per seal.";
		if (cast.seals() > 0) {
			String move = cast.power().equals("world_suture") ? "World Suture" : "Last Firmament";
			return move + ". " + (cast.seals() == 1 ? "One seal left." : cast.seals() + " seals left.")
					+ " Land one direct Lightning Strike per seal. If you’re late, get behind stone.";
		}
		if (cast.power().equals("reconstitution")) return "Reconstitution. He wants a quarter of his life back. "
				+ "Cost him 8% of his maximum health during the ritual or catch him in a Light field.";
		String name = cast.power().replace('_', ' ');
		var k=com.powers.realm.KingdomAnswers.kingdom(cast.power());
		String counter=k==null ? "" : " Got the "+k.capital()+" rubbing? Crouch with the "+k.colourName()
				+" Crystal in sight of him, within thirty-two blocks.";
		return "He’s casting " + name + ". " + (cast.requiresSight()
				? "Break his line of sight before he finishes." : "No storm seals. Save your lightning.") + counter;
	}

	private static String hubRoute(String question, boolean middle, double x, double z) {
		if (middle && Math.hypot(x-ColourKingdom.HUB_X,z-ColourKingdom.HUB_Z) <= 96)
			return "You’re already in the Rainbow Hub. The gold beam marks the central platform. The white arch leads to Heartway.";
		double ridge = Math.hypot(x-ColourKingdom.WICK_X,z-ColourKingdom.WICK_Z);
		double garden = Math.hypot(x-ColourKingdom.LAUNCH_X,z-ColourKingdom.LAUNCH_Z);
		if (middle && !LAUNCH.matcher(normalize(question)).find()) {
			for (var city : ColourKingdom.ALL) {
				int gateZ = city.z()+ColourKingdom.RETURN_Z;
				if (Math.hypot(x-city.x(),z-city.z()) > 536 || Math.hypot(x-city.x(),z-gateZ) >= Math.min(ridge,garden)) continue;
				return "Use the " + city.id() + " arch at " + city.x() + ", 65, " + gateZ
						+ ". If you just landed, walk seven blocks away first. Run back to the stone. The lightning takes you to the Rainbow Hub.";
			}
		}
		String beam = middle && ridge < garden
				? "On Red’s north ridge, climb the steps to the orange beam at " + ColourKingdom.WICK_X
						+ ", " + (ColourKingdom.WICK_FLOOR_Y+1) + ", " + ColourKingdom.WICK_Z
				: (middle ? "" : "Take an Indigo Crystal into Middleworld first. ")
						+ "Follow Heartway’s south road to the orange beam on the east side at " + ColourKingdom.LAUNCH_X
						+ ", " + (ColourKingdom.LAUNCH_FLOOR_Y+1) + ", " + ColourKingdom.LAUNCH_Z;
		return beam + ". Stand on foot in the centre of the lodestone until the lightning takes you to the Rainbow Hub.";
	}

	private static String chamber(String question,Function<ColourKingdom,String> progress) {
		String q=normalize(question);
		boolean red=q.matches(".*\\b(?:red|ember (?:crystal )?(?:crypt|vault|cave|chamber|gift))\\b.*");
		var k=red ? ColourKingdom.RED : ColourKingdom.ORANGE;
		if (red && q.contains("last"))
			return "The smith kept the road lit until the wounded were clear. He left last. "+progress.apply(k);
		if (!red) {
			if (q.matches(".*\\b(?:plates?|lamps?)\\b.*"))
				return "Step on either plate. It lights the lamps at your feet. Keep going east under the harbour to "+ChamberGifts.ORANGE.toShortString()+".";
			if (q.contains("glass") || q.contains("skylight"))
				return "See the copper patch? Two layers hold back the harbour. Leave the roof intact. The gift lies east at "+ChamberGifts.ORANGE.toShortString()+".";
			if (q.matches(".*\\b(?:lava|jumps?|jumping|cross|dry)\\b.*"))
				return "Three obsidian islands cross the lava. Prefer dry boots? Take the north passage, turn east at 881, 43, -4593, then south at the copper pipes.";
		}
		if (q.matches(".*\\b(?:where|find|reach|directions|enter|entrance|way|path|route|get (?:in|into|to))\\b.*"))
			return ChamberGifts.directions(k);
		return progress.apply(k);
	}

	static String route(Topic topic, String question, List<String> log, boolean middle, double x, double z) {
		if (topic == Topic.CINDERS) return ShadowCinderGuide.route(normalize(question),log,middle,x,z);
		if (topic == Topic.LIBRARY) return com.powers.realm.GreatRegister.guide(log);
		if (topic == Topic.LOCKUP) return Lockup.guide(log);
		if (topic == Topic.CAMP) return ShadowWatchGuide.camp(middle,x,z);
		if (topic == Topic.TULIPS) return (log.contains(HarbourOrders.Job.FLOWERS.key()) ? "" : "The trader prefers discretion. So do I. ")
				+HarbourOrders.tulipTrail(log);
		if (topic == Topic.INFIRMARY) return (SecondPulse.started(log) ? "" : "Take Yellow’s gate. Listen for the beat below. ")
				+SecondPulse.guide(log);
		if (topic == Topic.TREASURY) {
			if (middle && Math.hypot(x-19,z+3092)<12)
				return "Touch the coloured wool here with an empty hand. Only you see your stones. To stash one, take it to the Ender chest between Indigo and Violet.";
			String desk=CrystalTreasury.DESK.toShortString();
			if (middle && Math.hypot(x-CrystalTreasury.DESK.getX(),z-CrystalTreasury.DESK.getZ())<6)
				return "Use the desk or any glass lens empty-handed. ◆ means carried, ◇ a gift claimed, + a throne rubbing alone. Only you see the tally. The Ender chest opposite keeps your stones safe.";
			return "Between Indigo and Violet in the Rainbow Hub. Use the copper desk at "+desk
					+" or any of the seven glass lenses with an empty hand. They count what you carry. Stash the rest in the Ender chest opposite at "+CrystalTreasury.CHEST.toShortString()+".";
		}
		if (topic == Topic.CHAMBER) return chamber(question,k->ChamberGifts.guide(k,log));
		if (topic == Topic.REACH) {
			String q=normalize(question);
			if (EXIT_REACH.matcher(q).find())
				return "Use the lodestone at "+StillSea.WITNESS_RETURN.toShortString()+" with an empty main hand. It takes you back to the Still Sea.";
			String advice=WhiteWitness.guide(log);
			if (!log.contains(StillSeaTrial.COMPLETE) || (log.contains(WhiteWitness.KEEP) || log.contains(WhiteWitness.LEND))
					&& q.matches(".*\\b(?:where|directions|return to|(?:go|get|walk|head)(?: back)? to|find|enter|visit)\\b.*"))
				return advice+" Brush the gold-marked stone at "+StillSea.WITNESS_STONE.toShortString()+", south of the landing.";
			return advice;
		}
		if (topic == Topic.INDIGO) {
			String q=normalize(question);
			if (q.matches(".*\\b(?:back|return|out|exit|leave|escape|home|upper|gallery|beam)\\b.*"))
				return "From the Still Sea landing, walk east into the gold beam at "+StillSea.LESSON_STONE.toShortString()
						+" for the upper gallery. The pale beam north at "+StillSea.RETURN_STONE.toShortString()
						+" leads to the foot of the Rain Stair. If you're still in the pool, swim south.";
			if (q.matches(".*\\b(?:failed|failure|stuck|pool|didn't|did not|won't|wrong)\\b.*"))
				return "Walk out south. Lose the amethyst, fold your wings and drop through the purple motes from the white rim. Stay in the water.";
			if (q.matches(".*\\b(?:reflection|trial|shade|shadow|apparition|beat|fight|test|won|reward)\\b.*")
					|| middle && Math.abs(x-8)<12 && Math.abs(z-928)<12)
				return log.contains(StillSeaTrial.COMPLETE)
						? "You let it come close. It had nothing of its own to strike with. The sea won't pay you twice."
						: "That thing is borrowing your nerve. Empty your sword hand and stand still for three seconds. Let it come.";
			if (middle && Math.abs(x+1262)<24 && Math.abs(z+3373)<24)
				return "Up the east face. The white rim is your mark. Step off into the purple light and keep your wings shut.";
			return "Go north from Nightglass. Turn west at Z -3363. The stairs climb the outside of the tower at -1262, -3373.";
		}
		if (topic == Topic.KEEP) return ShadowWatchGuide.keep(question,log,middle && Math.abs(x-946)<42 && Math.abs(z+3513)<43);
		if (topic == Topic.DECOY) return SunspireDecoy.guide(log);
		if (topic == Topic.GLASS) {
			if (RESCUE.matcher(normalize(question)).matches() && !GlassLesson.started(log)) return "";
			return GlassLesson.guide(log);
		}
		if (topic == Topic.INQUIRY) {
			if (WITNESS.matcher(normalize(question)).matches() && !OrangeInquiry.started(log)) return "";
			return OrangeInquiry.guide(log);
		}
		if (topic == Topic.HUB) return hubRoute(question,middle,x,z);
		if (topic == Topic.STORM) return DryStorm.guide(log);
		if (topic == Topic.TEMPLE) {
			String guide = TempleRite.guide(log);
			if (!log.contains(TempleRite.COMPLETE) || !log.contains(com.powers.power.crystals.RealmWaystep.EMBER_ARRIVAL))
				return guide;
			String q = normalize(question);
			if (STONE.matcher(q).matches())
				return "They fade before they reach the door. Go on, try to wall up a memory.";
			if (REMAIN.matcher(q).matches())
				return "The seven were echoes. Save your blade for the First Vessel. "
						+ (SevenFares.next(log).isEmpty() ? "You know all seven counters. Let him think he has a chance."
						: "Brush the copper at each throne to learn his counters.");
			if (RELEASE.matcher(q).matches())
				return "Your step woke the seven shadows. You make a splendid key. " + guide;
			return guide;
		}
		if (topic == Topic.VAULT) {
			String q = normalize(question);
			if (log.contains(com.powers.power.crystals.RealmWaystep.EMBER_ARRIVAL)) {
				if (CROSSING.matcher(q).find() || q.contains("prophecy"))
					return "The watchman gave up his name. That left one blank line in the book. "
							+ "They expected a saviour. They got both of us.";
				if (!q.contains("blue") && middle && Math.abs(x+61.5) <= 17 && Math.abs(z+4537.5) <= 17)
					return "You’re in Ember Lodge. The arch is cold. Go south to Z −4510, then east to Red’s bridge.";
				if (q.contains("ember lodge"))
					return "We came through there. In Red, follow the north road to Z −4510, turn west to X −62, "
							+ "then look north for smoke among the birches.";
			}
			if (log.contains(com.powers.realm.VaultWake.KEY))
				return "Walk behind the coffin. Follow the white stones to the violet gate at −1214, 75, −2281. "
						+ "It only opens one way. Leave the lodge by the south door.";
			return "Tidehaven. Turn west at Z −2206. There’s a skull among the birches. "
					+ "Brush the blue stone on the coffin at −1214, 77, −2252. Leave your amethyst behind.";
		}
		if (topic == Topic.LINKS) {
			var linked = ColourKingdom.ALL.stream().filter(k -> log.contains(WatchPost.at(k.ordinal()).key()))
					.map(ColourKingdom::colourName).toList();
			return linked.isEmpty() ? "No bells linked. Brush a watch post’s copper plate and I’ll hear its calls across Middleworld."
					: "I can hear " + linked.size() + "/7 bells across Middleworld. " + String.join(", ", linked) + ".";
		}
		String words = " " + question.toLowerCase(Locale.ROOT).replaceAll("[^a-z]+", " ") + " ";
		ColourKingdom goal = null;
		boolean nearby = topic == Topic.THRONE || topic == Topic.WATCH && !words.contains(" next ");
		for (var city : ColourKingdom.ALL) {
			String name = city.capital().toLowerCase(Locale.ROOT);
			if (words.contains(" " + city.id() + " ") || words.contains(" " + name + " ")) {
				goal = city;
				break;
			}
			if (nearby && middle && Math.hypot(x - city.x(), z - city.z()) <= 512) goal = city;
		}
		if (topic == Topic.WATCH && goal == null) {
			goal = ColourKingdom.ALL.stream().filter(k -> !log.contains(WatchPost.at(k.ordinal()).key()))
					.findFirst().orElse(null);
			if (goal == null) return "All seven bells are linked. Ask me who needs help.";
		}
		if (goal == null && topic == Topic.THRONE) return "Seven thrones. Give me a colour.";
		if (goal == null) goal = SevenFares.next(log).orElse(null);
		if (goal == null) return "You have all seven fares. Iven counted eight passengers. Read his last page.";
		boolean local = middle && Math.hypot(x - goal.x(), z - goal.z()) <= 512;
		String approach = local ? "" : "Take the " + goal.id() + " gate in Middleworld’s Rainbow Hub at "
				+ (ColourKingdom.HUB_X + goal.gateX()) + ", 65, " + (ColourKingdom.HUB_Z + goal.gateZ()) + ". ";
		if (topic == Topic.WATCH) return approach + goal.title() + ". " + WatchPost.at(goal.ordinal()).directions();
		return approach + goal.title() + ". " + (topic == Topic.FARE ? "Brush the copper" : "Look for the copper")
				+ " at " + SevenFares.copper(goal) + ", at the foot of the throne.";
	}
}
