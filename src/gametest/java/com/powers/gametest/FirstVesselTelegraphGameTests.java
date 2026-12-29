package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.entity.CombatCombinations;
import com.powers.entity.RealmHerald;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KingdomAnswers;
import com.powers.realm.RealmHeraldCourtRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.powers.player.PlayerPowers;
import com.powers.power.abilities.LightningStrikeAbility;
import com.powers.power.AbilityActivationService;
import net.minecraft.world.phys.Vec3;
import com.powers.boss.FirstVesselCombat;
import com.powers.boss.FirstVesselPhase;
import com.powers.boss.FirstVesselPowerCatalogue;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowRequestRange;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.companion.combat.ShadowPowerCatalogue;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import com.powers.animation.CastingPoseService;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

/** Live target, counterplay and damage checks for bosses and Shadow. */
public final class FirstVesselTelegraphGameTests {
	@GameTest(padding=32)
	public void sevenThronesCanRecallOnlyTheirOwnGift(GameTestHelper h) {
		var level=h.getLevel();
		var spot=new BlockPos(3,50,7);
		var boss=h.spawn(PowersEntities.FIRST_VESSEL,spot);
		boss.setNoAi(true);
		boss.setNoGravity(true);
		h.runBeforeTestEnd(boss::discard);
		var player=RiteTestPilot.survival(h);
		player.setNoGravity(true);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.north(6))),0,0);
		var data=PlayerPowers.get(player);
		var stones=java.util.List.of(PowersItems.RED_CRYSTAL,PowersItems.ORANGE_CRYSTAL,PowersItems.YELLOW_CRYSTAL,
				PowersItems.GREEN_CRYSTAL,PowersItems.BLUE_CRYSTAL,PowersItems.INDIGO_CRYSTAL,PowersItems.VIOLET_CRYSTAL);
		var keys=new java.util.HashSet<String>();
		for (var k:ColourKingdom.ALL) {
			var main=k.ordinal()%2==0?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
			String power=KingdomAnswers.gift(k);
			h.assertTrue(keys.add(power) && KingdomAnswers.kingdom(power)==k,"Ambiguous power "+power);
			h.assertTrue(FirstVesselPowerCatalogue.actions().stream().anyMatch(a -> a.powerId().equals(power)),power);
			player.setItemInHand(main,stones.get(k.ordinal()).getDefaultInstance());
			player.setShiftKeyDown(true);
			h.assertTrue(!KingdomAnswers.answer(level,boss,player,power),"Unlearned fare "+power);
			data.discoverRealmMemory("bellwake_fare_"+k.id());
			for (var other:ColourKingdom.ALL) if (other!=k)
				h.assertTrue(!KingdomAnswers.answer(level,boss,player,KingdomAnswers.gift(other)),"Wrong colour "+power);
			player.setShiftKeyDown(false);
			h.assertTrue(!KingdomAnswers.answer(level,boss,player,power),"Standing "+power);
			player.setShiftKeyDown(true);
			h.assertTrue(KingdomAnswers.answer(level,boss,player,power),"Correct answer failed "+power);
			h.assertTrue(!KingdomAnswers.answer(level,boss,player,power),"Repeated "+power);
			h.assertTrue(player.getItemInHand(main).is(stones.get(k.ordinal())),"Consumed crystal");
			player.setItemInHand(main,net.minecraft.world.item.ItemStack.EMPTY);
		}
		player.setItemInHand(InteractionHand.MAIN_HAND,PowersItems.RED_CRYSTAL.getDefaultInstance());
		com.powers.testing.TestingOverrides.setCooldownsDisabled(player.getUUID(),true);
		h.runBeforeTestEnd(() -> com.powers.testing.TestingOverrides.clear(player.getUUID()));
		h.assertTrue(!KingdomAnswers.answer(level,boss,player,"world_suture"),"Bypassed storm seals");
		h.assertTrue(!KingdomAnswers.answer(level,boss,player,"last_firmament"),"Bypassed firmament");
		h.assertTrue(KingdomAnswers.answer(level,boss,player,"fireball"),"Testing cooldown override");
		h.setBlock(spot.north(3).above(),Blocks.STONE);
		h.setBlock(spot.north(3).above(2),Blocks.STONE);
		h.assertTrue(!KingdomAnswers.answer(level,boss,player,"fireball"),"Parried through wall");
		h.setBlock(spot.north(3).above(),Blocks.AIR);
		h.setBlock(spot.north(3).above(2),Blocks.AIR);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.north(33))),0,0);
		h.assertTrue(!KingdomAnswers.answer(level,boss,player,"fireball"),"Unlimited range");
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.north(6))),0,0);
		player.setItemInHand(InteractionHand.OFF_HAND,net.minecraft.world.item.Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertTrue(!KingdomAnswers.answer(level,boss,player,"fireball"),"Bypassed amethyst");
		h.succeed();
	}

	@GameTest(maxTicks = 80, padding = 32)
	public void twoAimedBoltsBreakWorldSutureBeforeRelease(GameTestHelper h) throws Exception {
		var level = h.getLevel();
		var spot = new BlockPos(3, 50, 7);
		for (int x = -1; x <= 16; x++) for (int z = -2; z <= 2; z++)
			h.setBlock(spot.offset(x, -1, z), Blocks.STONE);
		var boss = h.spawn(PowersEntities.FIRST_VESSEL, spot);
		boss.setNoAi(true);
		boss.setNoGravity(true);
		var north = RiteTestPilot.survival(h);
		var south = RiteTestPilot.survival(h);
		north.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.north(5))), 0, 0);
		south.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.south(5))), 180, 0);
		for (var player : java.util.List.of(north, south)) {
			player.setNoGravity(true);
			var data = PlayerPowers.get(player);
			data.setSlots(player, java.util.List.of("powers:lightning_strike"));
			data.forceRestoreEnergy();
			h.runBeforeTestEnd(() -> LightningStrikeAbility.clear(level.getServer(), player.getUUID()));
		}
		h.runBeforeTestEnd(() -> {
			CastingPoseService.clear(boss);
			boss.discard();
			for (int x = -1; x <= 16; x++) for (int z = -2; z <= 2; z++)
				h.setBlock(spot.offset(x, -1, z), Blocks.AIR);
		});
		var begin = com.powers.entity.FirstVessel.class.getDeclaredMethod("beginTechniqueTelegraph",
				net.minecraft.server.level.ServerLevel.class, String.class);
		begin.setAccessible(true);
		begin.invoke(boss, level, "world_suture");
		float before = boss.effectiveHealth();
		h.assertTrue(AbilityActivationService.activate(north, new LightningStrikeAbility(), "powers:lightning_strike")
				== AbilityActivationService.Result.ACTIVATED, "North pilot failed to cast");
		h.runAfterDelay(14, () -> {
			h.assertTrue(boss.effectiveHealth() < before, "First bolt failed to land");
			h.assertTrue(CastingPoseService.current(boss.getUUID(), level.getGameTime()).isPresent(),
					"A single strike cancelled both seals");
			h.assertTrue(AbilityActivationService.activate(south, new LightningStrikeAbility(), "powers:lightning_strike")
					== AbilityActivationService.Result.ACTIVATED, "South pilot failed to cast");
		});
		h.runAfterDelay(27, () -> {
			h.assertTrue(CastingPoseService.current(boss.getUUID(), level.getGameTime()).isEmpty(),
					"The two casters did not interrupt the same warning");
			h.assertTrue(!boss.investigatingThunder(), "Direct damage also diverted the Vessel");
			// Re-enable the real selector. One player draws aggro while the other strikes bare stone.
			boss.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot)), 0, 0);
			boss.setDeltaMovement(Vec3.ZERO);
			boss.setNoGravity(false);
			boss.setNoAi(false);
			south.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.north(14))), 0, 0);
			north.snapTo(Vec3.atBottomCenterOf(h.absolutePos(spot.east(14).south(10))).add(0, 8.375, 0), 180, 45);
			boss.setTarget(south);
			PlayerPowers.get(north).forceRestoreEnergy();
			h.assertTrue(AbilityActivationService.activate(north, new LightningStrikeAbility(), "powers:lightning_strike")
					== AbilityActivationService.Result.ACTIVATED, "Ground strike failed to cast");
		});
		h.runAfterDelay(43, () -> {
			h.assertTrue(boss.investigatingThunder() && boss.telegraph() == null,
					"An empty ground strike should open a respite from boss casts");
		});
		h.runAfterDelay(55, () -> {
			h.assertTrue(boss.getX() > h.absolutePos(spot).getX() + 1.25, "Vessel never moved towards the thunder");
			h.assertTrue(boss.hurtServer(level, boss.damageSources().generic(), 100) && !boss.investigatingThunder(),
					"Taking damage must end the investigation");
			h.assertTrue(!boss.investigateThunder(level, boss.position().add(14, 0, 0)),
					"Another caster could chain distractions without a recovery window");
			h.succeed();
		});
	}

	@GameTest
	public void bothHeraldsLockBeamBeforeDamage(GameTestHelper helper) throws Exception {
		var tick = com.powers.entity.RealmHerald.class.getDeclaredMethod("tickBeam",
				net.minecraft.server.level.ServerLevel.class, com.powers.realm.RealmHeraldCourtRules.Profile.class);
		tick.setAccessible(true);
		var profile = com.powers.realm.RealmHeraldCourtRules.profile(
				com.powers.realm.RealmHeraldCourtRules.Phase.VERDICT, 1);
		for (var type : java.util.List.of(PowersEntities.DARK_HERALD, PowersEntities.LIGHT_HERALD)) {
			var herald = helper.spawn(type, new BlockPos(1, 2, 2));
			var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
			if (type == PowersEntities.LIGHT_HERALD) target.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			else target.removeTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			herald.beginCourtEncounter();
			target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(250);
			target.setHealth(250);
			herald.setTarget(target);
			float initial = target.getHealth();
			herald.tickCount = 80;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(!herald.doHurtTarget(helper.getLevel(), target), "Herald hit during the locked windup");
			helper.assertTrue(target.getHealth() == initial, "Beam fired before its warning");
			target.setPos(target.position().add(0, 0, 3));
			herald.tickCount = 100;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Herald tracked a sidestep after lock");
			herald.tickCount = 160;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Second warning dealt damage");
			boolean light = type == PowersEntities.LIGHT_HERALD;
			helper.assertTrue(com.powers.boss.BossReactionManager.onConcordImpact(
					helper.getLevel(), herald, light), "Opposed Concord did not stagger the Herald");
			herald.tickCount = 180;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Stagger failed to cancel a charging Herald beam");
			target.addEffect(com.powers.PowerStatusEffects.hidden(
					light ? MobEffects.GLOWING : MobEffects.DARKNESS, 60, 0, false, true));
			herald.tickCount = 240;
			tick.invoke(herald, helper.getLevel(), profile);
			herald.tickCount = 260;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() < initial, "Standing in the beam failed to deal damage");
			double outward = target.getDeltaMovement().dot(target.position().subtract(herald.position()));
			helper.assertTrue(light ? outward > 0 : outward < 0, "Court beam moved marked target the wrong way");
			target.discard();
			heraldCrystalParry(helper, herald, light, tick, profile);
			CastingPoseService.clear(herald);
			herald.discard();
		}
		helper.succeed();
	}

	@GameTest(padding = 32)
	public void yellowVolunteersCoverTheDarkCourtBeam(GameTestHelper h) throws Exception {
		var boss = h.spawn(PowersEntities.DARK_HERALD, new BlockPos(2, 48, 2));
		boss.beginCourtEncounter();
		h.runBeforeTestEnd(boss::discard);
		var target = courtPilot(h, false);
		var far = courtPilot(h, false);
		var near = courtPilot(h, false);
		var mark = boss.position().add(4, 0, 0);
		target.snapTo(mark, 90, 0);
		target.setHealth(250);
		target.setShiftKeyDown(true);
		target.addEffect(com.powers.PowerStatusEffects.hidden(MobEffects.DARKNESS, 60, 0, false, true));
		near.snapTo(mark.add(0, 0, 2), 0, 0);
		far.snapTo(mark.add(0, 0, 5), 0, 0);
		for (var p : java.util.List.of(far, near)) {
			p.setItemInHand(InteractionHand.OFF_HAND, PowersItems.YELLOW_CRYSTAL.getDefaultInstance());
			p.setShiftKeyDown(true);
		}
		var first = PlayerPowers.get(near);
		var second = PlayerPowers.get(far);
		int start = first.energy();
		int reserve = second.energy();
		var orange = PowersItems.ORANGE_CRYSTAL.getDefaultInstance();
		target.setItemInHand(InteractionHand.MAIN_HAND, orange);
		courtBeam(boss, target);
		h.assertTrue(target.getCooldowns().isOnCooldown(orange), "Rescue stole a personal parry");
		target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		h.assertTrue(ForcefieldAbility.grantWard(target, target, 400, false), "Missing test ward");
		try {
			courtBeam(boss, target);
			h.assertTrue(CombatCombinations.wardIntegrity(h.getLevel(), target) < 400, "Bypassed a ward");
		} finally {
			ForcefieldAbility.clear(target.getUUID());
		}
		h.assertTrue(first.energy() == start && second.energy() == reserve, "Double paid for a protected beam");
		target.setDeltaMovement(Vec3.ZERO);
		courtBeam(boss, target);
		h.assertTrue(first.energy() == start - 40 && second.energy() == reserve
				&& near.getCooldowns().isOnCooldown(near.getOffhandItem())
				&& target.getHealth() == 250 && target.getDeltaMovement().lengthSqr() == 0,
				"Nearest Yellow bearer failed to catch the beam and its pull");
		courtBeam(boss, target);
		h.assertTrue(first.energy() == start - 40 && second.energy() == reserve - 40
				&& far.getCooldowns().isOnCooldown(far.getOffhandItem()), "Five-block reserve did not take over");
		courtBeam(boss, target);
		h.assertTrue(target.getHealth() < 250, "Spent crystals protected the next beam");

		// The next marked player has no vanilla damage window. Both crouch unless on the same team.
		target.setShiftKeyDown(false);
		far.setShiftKeyDown(false);
		far.setHealth(250);
		near.getCooldowns().removeCooldown(near.getCooldowns().getCooldownGroup(near.getOffhandItem()));
		courtBeam(boss, far);
		h.assertTrue(far.getHealth() < 250 && first.energy() == start - 40, "Intervened for a standing stranger");
		var board = h.getLevel().getServer().getScoreboard();
		var team = board.addPlayerTeam("yb" + near.getUUID().toString().substring(0, 10));
		try {
			board.addPlayerToTeam(near.getScoreboardName(), team);
			board.addPlayerToTeam(far.getScoreboardName(), team);
			near.setShiftKeyDown(false);
			courtBeam(boss, far);
			near.setShiftKeyDown(true);
			near.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
			near.setItemInHand(InteractionHand.MAIN_HAND, PowersItems.YELLOW_CRYSTAL.getDefaultInstance());
			courtBeam(boss, far);
			near.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			near.setItemInHand(InteractionHand.OFF_HAND, PowersItems.YELLOW_CRYSTAL.getDefaultInstance());
			near.setPos(far.position().add(0, 0, -5.01));
			courtBeam(boss, far);
			near.setPos(mark.add(0, 0, 2));
			h.assertTrue(first.energy() == start - 40, "Standing, main hand or out-of-range rescue");
			near.setItemInHand(InteractionHand.MAIN_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
			courtBeam(boss, far);
			near.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			var wall = near.blockPosition().south().above();
			h.getLevel().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
			try {
				courtBeam(boss, far);
			} finally {
				h.getLevel().setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
			}
			String claim = "yellow_guard_test";
			h.assertTrue(PowerProtectionAdapters.register(claim, 0, q -> q.action() != ProtectionAction.RITUAL
					|| !q.position().equals(far.blockPosition())), "Claim conflict");
			try {
				courtBeam(boss, far);
			} finally {
				PowerProtectionAdapters.unregister(claim);
			}
			h.assertTrue(first.energy() == start - 40, "Ineligible, obstructed or protected rescue took energy");
			h.assertTrue(first.consumeEnergy(first.energy() - 39), "Could not prime low energy");
			courtBeam(boss, far);
			h.assertTrue(first.energy() == 39 && !near.getCooldowns().isOnCooldown(near.getOffhandItem()),
					"Failed rescue consumed energy or started cooldown");
			first.refundEnergy(1);
			courtBeam(boss, far);
			h.assertTrue(first.energy() == 0 && near.getCooldowns().isOnCooldown(near.getOffhandItem()),
					"A willing teammate could not shield a standing player at the exact cost");
		} finally {
			board.removePlayerTeam(team);
		}
		h.succeed();
	}

	private static void courtBeam(RealmHerald boss, ServerPlayer target) throws Exception {
		var tick = RealmHerald.class.getDeclaredMethod("tickBeam", net.minecraft.server.level.ServerLevel.class,
				RealmHeraldCourtRules.Profile.class);
		tick.setAccessible(true);
		var profile = RealmHeraldCourtRules.profile(RealmHeraldCourtRules.Phase.VERDICT, 3);
		boss.setTarget(target);
		boss.tickCount = (boss.tickCount / profile.beamCadenceTicks() + 1) * profile.beamCadenceTicks();
		tick.invoke(boss, target.level(), profile);
		boss.tickCount += 20;
		tick.invoke(boss, target.level(), profile);
	}

	private static void heraldCrystalParry(GameTestHelper h, com.powers.entity.RealmHerald herald, boolean light,
			java.lang.reflect.Method tick, com.powers.realm.RealmHeraldCourtRules.Profile profile) throws Exception {
		var stone = (light ? PowersItems.DARK_CRYSTAL : PowersItems.ORANGE_CRYSTAL).getDefaultInstance();
		var hand = light ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		var other = light ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		var here = herald.position().add(4, 0, 0);
		float yaw = light ? -90 : 90;
		// Three independent pilots, one damaging beam each. Synthetic boss ticks do not advance
		// the player's vanilla damage window. Keep the success and cooldown checks on the same pilot.
		var first = courtPilot(h, light);
		var second = courtPilot(h, light);
		var third = courtPilot(h, light);
		for (int attempt = 0; attempt < 7; attempt++) {
			var player = attempt < 3 ? first : attempt == 3 ? second : third;
			herald.setTarget(player);
			player.setHealth(250);
			player.snapTo(here, -yaw, 0);
			player.setItemInHand(hand, stone);
			player.setItemInHand(other, net.minecraft.world.item.ItemStack.EMPTY);
			herald.tickCount = 320 + attempt * profile.beamCadenceTicks();
			tick.invoke(herald, h.getLevel(), profile);
			player.setYRot(yaw);
			switch (attempt) {
				case 0 -> player.setPos(here.add(0, 0, 3));
				case 1 -> player.setItemInHand(other, net.minecraft.world.item.Items.AMETHYST_SHARD.getDefaultInstance());
				case 2 -> player.setItemInHand(hand,
						(light ? PowersItems.ORANGE_CRYSTAL : PowersItems.DARK_CRYSTAL).getDefaultInstance());
				case 3 -> player.setYRot(-yaw);
				case 6 -> com.powers.testing.TestingOverrides.setCooldownsDisabled(player.getUUID(), true);
			}
			herald.tickCount += 20;
			tick.invoke(herald, h.getLevel(), profile);
			boolean hit = attempt == 2 || attempt == 3 || attempt == 5;
			h.assertTrue((player.getHealth() < 250) == hit, herald.realmKind() + " beam outcome " + attempt
					+ " health " + player.getHealth() + " look " + player.getLookAngle()
					+ " on cooldown " + player.getCooldowns().isOnCooldown(stone));
			h.assertTrue(player.getCooldowns().isOnCooldown(stone) == (attempt >= 4),
					herald.realmKind() + " crystal cooldown " + attempt);
		}
	}

	private static net.minecraft.server.level.ServerPlayer courtPilot(GameTestHelper h, boolean light) {
		var player = RiteTestPilot.survival(h);
		h.runBeforeTestEnd(() -> com.powers.testing.TestingOverrides.clear(player.getUUID()));
		if (light) player.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		else player.removeTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(250);
		return player;
	}

	@GameTest(maxTicks = 80, padding = 32)
	public void everyVesselMoveHasALiveOutcomeAndRejectsSpectators(GameTestHelper helper) {
		var level = helper.getLevel();
		var watcher = RiteTestPilot.survival(helper);
		watcher.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
		var protectedPlayer = RiteTestPilot.survival(helper);
		protectedPlayer.getInventory().setItem(10,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD));
		// Face the target south and supply a floor five blocks behind it for both blink moves.
		var landing = helper.absolutePos(new BlockPos(4, 16, 4));
		helper.getLevel().setBlockAndUpdate(landing.below(), Blocks.STONE.defaultBlockState());
		var rear = net.minecraft.world.phys.Vec3.atBottomCenterOf(landing);
		int exercised = 0;
		for (var action : FirstVesselPowerCatalogue.actions()) {
			var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(3, 3, 8));
			var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(7, 3, 8));
			vessel.setPos(rear.add(-4, 0, 5));
			target.setPos(rear.add(0, 0, 5));
			target.setYRot(0);
			target.setXRot(0);
			target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(500);
			target.setHealth(500);
			watcher.setPos(target.position().add(0, 0, 1));
			protectedPlayer.setPos(target.position().add(0, 0, 2));
			if (action.powerId().equals("plant_healing_acceleration") || action.powerId().equals("energy_drain")) {
				helper.assertTrue(vessel.hurtServer(level, vessel.damageSources().generic(), 100),
						"Could not injure Vessel before testing recovery");
			}
			float before = vessel.effectiveHealth();
			var start = vessel.position();
			var phase = FirstVesselPhase.values()[action.minimumPhase()];
			helper.assertFalse(FirstVesselCombat.cast(level, vessel, watcher, action, phase),
					"Spectator triggered " + action.powerId());
			helper.assertTrue(FirstVesselCombat.cast(level, vessel, target, action, phase),
					"Exposed target failed " + action.powerId());
			boolean landed = switch (action.powerId()) {
				case "size_shift", "double_health", "forcefield" -> vessel.hasEffect(MobEffects.RESISTANCE)
						&& vessel.hasEffect(MobEffects.ABSORPTION);
				case "invisibility" -> vessel.hasEffect(MobEffects.INVISIBILITY);
				case "plant_healing_acceleration" -> vessel.effectiveHealth() > before;
				case "time_shift", "astral_projection" -> vessel.distanceToSqr(start) > 1
						&& Math.abs(vessel.distanceTo(target) - 5.0) < 0.01;
				case "flight", "super_speed", "speed_burst" -> vessel.getDeltaMovement().x > 0;
				case "time_freeze" -> target.hasEffect(MobEffects.SLOWNESS)
						&& target.hasEffect(MobEffects.MINING_FATIGUE);
				case "energy_drain" -> vessel.effectiveHealth() > before && target.getHealth() < 500;
				case "ice_manipulation" -> target.hasEffect(MobEffects.SLOWNESS) && target.getHealth() < 500;
				case "vessel_possession" -> target.hasEffect(MobEffects.SLOWNESS) && target.getHealth() < 500;
				case "telekinesis", "breezy_bash" -> target.getDeltaMovement().x > 0 && target.getHealth() < 500;
				default -> target.getHealth() < 500;
			};
			helper.assertTrue(landed, "Committed without its advertised effect " + action.powerId());
			helper.assertTrue(!protectedPlayer.hasEffect(MobEffects.SLOWNESS)
					&& !protectedPlayer.hasEffect(MobEffects.MINING_FATIGUE)
					&& protectedPlayer.getHealth() == protectedPlayer.getMaxHealth(),
					"Fresh shard failed against Vessel " + action.powerId());
			CastingPoseService.clear(vessel);
			vessel.discard();
			target.discard();
			exercised++;
		}
		helper.assertTrue(exercised == 22, "Incomplete Vessel deck");
		helper.succeed();
	}

	@GameTest
	public void vesselFireballRespectsCoverAtRelease(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(1, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
		var fireball = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("fireball")).findFirst().orElseThrow();
		float initial = target.getHealth();
		for (int y = 2; y <= 5; y++) helper.setBlock(new BlockPos(3, y, 2), Blocks.STONE);
		helper.assertTrue(!FirstVesselCombat.cast(helper.getLevel(), vessel, target, fireball,
				FirstVesselPhase.AWAKENING) && target.getHealth() == initial,
				"Taking cover did not cancel the warned shot");
		var exposed = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(1, 2, 5));
		var freeze = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("time_freeze")).findFirst().orElseThrow();
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, exposed, freeze,
				FirstVesselPhase.LAST_COVENANT) && exposed.hasEffect(MobEffects.SLOWNESS)
				&& !target.hasEffect(MobEffects.SLOWNESS) && !target.hasEffect(MobEffects.MINING_FATIGUE),
				"Freeze must affect the exposed target and spare the bystander behind cover");
		for (int y = 2; y <= 5; y++) helper.setBlock(new BlockPos(3, y, 2), Blocks.AIR);
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, target, fireball,
				FirstVesselPhase.AWAKENING) && target.getHealth() < initial,
				"Exposed target did not take fireball damage");
		var durable = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
		durable.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(500);
		durable.setHealth(500);
		durable.setNoGravity(true);
		durable.setNoAi(true);
		vessel.setNoGravity(true);
		vessel.setNoAi(true);
		var ice = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("ice_manipulation")).findFirst().orElseThrow();
		var beam = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("energy_beam")).findFirst().orElseThrow();
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, durable, ice,
				FirstVesselPhase.UNBOUND) && durable.getTicksFrozen() > 0, "Ice failed to chill target");
		durable.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		helper.runAfterDelay(20, () -> {
			float beforeBeam = durable.getHealth();
			helper.assertTrue(durable.getTicksFrozen() > 0
					&& FirstVesselCombat.cast(helper.getLevel(), vessel, durable, beam, FirstVesselPhase.UNBOUND)
					&& durable.getHealth() < beforeBeam && durable.getTicksFrozen() == 0
					&& durable.getDeltaMovement().horizontalDistanceSqr() > 1,
					"Beam did not shatter frost and throw the target");
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}

	@GameTest
	@SuppressWarnings("removal")
	public void shadowDropsDistantCombatTarget(GameTestHelper helper) {
		var owner = helper.makeMockServerPlayerInLevel();
		var observer = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(6, 2, 2));
		owner.setKnownMovement(new net.minecraft.world.phys.Vec3(0.25, 0, 0));
		owner.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		helper.assertTrue(com.powers.boss.FirstVesselEncounterSnapshot.capture(
				observer, helper.getLevel(), owner, 1, "none").targetMoving(),
				"Client strafe was lost when the server had no knockback velocity");
		observer.discard();
		owner.setKnownMovement(net.minecraft.world.phys.Vec3.ZERO);
		var shadow = helper.spawn(PowersEntities.SHADOW_COMPANION, new BlockPos(1, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		shadow.configure(owner, com.powers.companion.ShadowCompanionData.defaults());
		owner.setPos(shadow.position());
		var board = helper.getLevel().getServer().getScoreboard();
		var team = board.addPlayerTeam("sh" + shadow.getUUID().toString().substring(0, 12));
		try {
			board.addPlayerToTeam(owner.getScoreboardName(), team);
			board.addPlayerToTeam(target.getScoreboardName(), team);
			int energy = shadow.energy();
			var rejected = ShadowPowerExecutor.execute(helper.getLevel(), shadow, target,
					ShadowPowerCatalogue.find("lightning_strike"), new ShadowPowerExecutor.ExecutionContext(
							owner, false, helper.getLevel().getServer().getTickCount()));
			helper.assertTrue(!ShadowCombatController.canPursue(owner, shadow, target)
					&& !rejected.success() && rejected.reason().equals("friendly_target")
					&& shadow.energy() == energy, "Shadow cast on its owner's scoreboard ally");
		} finally {
			board.removePlayerTeam(team);
		}
		helper.assertTrue(ShadowCombatController.canPursue(owner, shadow, target),
				"Former teammate remained ineligible");
		var wards = com.powers.power.state.MagicShieldManager.global();
		long now = helper.getLevel().getServer().getTickCount();
		wards.raise(target.getUUID(), 500.0F, now + 60);
		try {
			int energy = shadow.energy();
			float health = target.getHealth();
			var lightning = ShadowPowerCatalogue.find("lightning_strike");
			var strike = ShadowPowerExecutor.execute(helper.getLevel(), shadow, target, lightning,
					new ShadowPowerExecutor.ExecutionContext(owner, false, now));
			helper.assertTrue(strike.success() && shadow.energy() == energy - lightning.cost()
					&& target.getHealth() == health && wards.snapshot(target.getUUID(), now).orElseThrow().integrity() < 500,
					"Grounded Shadow lightning must spend energy and ward integrity, not health");
		} finally {
			wards.remove(target.getUUID());
			CastingPoseService.clear(shadow);
		}
		shadow.orderAttack(target);
		helper.assertTrue(shadow.getTarget() == target && shadow.followingAttackOrder(),
				"Shadow fixture failed to engage");
		target.setPos(owner.position().add(0, 36, 0));
		try {
			ShadowCombatController.tick(helper.getLevel(), shadow, owner, 10, 0L,
					ShadowRequestRange.AUTO, "");
			helper.assertTrue(shadow.getTarget() != target && !shadow.followingAttackOrder()
					&& !ShadowCombatController.canPursue(owner, shadow, target),
					"Shadow pursued an enemy outside owner range");
		} finally {
			ShadowCombatController.clearBody(shadow.getUUID());
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void liveMeleeGoalHonorsWarningAndReleases(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoGravity(true);
		vessel.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		var sawMelee = new java.util.concurrent.atomic.AtomicBoolean();
		long startGameTime = helper.getLevel().getGameTime();
		var trace = new java.util.ArrayList<String>();
		for (int tick = 1; tick < 60; tick++) {
			helper.runAtTickTime(tick, () -> {
				var damage = target.getLastDamageSource();
				var pose = CastingPoseService.current(vessel.getUUID(), helper.getLevel().getGameTime());
				if (vessel.tickCount % 5 == 0) {
					trace.add(vessel.tickCount + ":" + target.getHealth() + ":" + pose
							+ ":" + vessel.isWithinMeleeAttackRange(target));
				}
				if (damage != null && damage.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK)) {
					sawMelee.set(true);
				}
			});
		}
		for (int tick = 1; tick < 20; tick++) {
			helper.runAtTickTime(tick, () -> helper.assertTrue(target.getHealth() == health,
					"AI melee bypassed its counter window"));
		}
		helper.runAtTickTime(60, () -> {
			helper.assertTrue(target.getHealth() < health, "AI melee was starved by catalogue planning");
			helper.assertTrue(sawMelee.get(),
					"Catalogue damage cannot stand in for the live melee goal; source="
							+ target.getLastDamageSource() + " health=" + target.getHealth()
							+ " vessel=" + vessel.position() + " target=" + target.position()
							+ " age=" + vessel.tickCount + " selected=" + vessel.getTarget()
							+ " range=" + vessel.isWithinMeleeAttackRange(target)
							+ " sight=" + vessel.hasLineOfSight(target)
							+ " startGameTime=" + startGameTime + " trace=" + trace);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 80)
	public void changedMeleeTargetNeedsItsOwnWarning(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var first = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		var second = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 2, 3));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		first.setNoAi(true);
		first.setNoGravity(true);
		second.setNoAi(true);
		second.setNoGravity(true);
		vessel.setTarget(first);
		vessel.doHurtTarget(helper.getLevel(), first);
		float health = second.getHealth();
		helper.runAtTickTime(30, () -> {
			vessel.setTarget(second);
			helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), second),
					"A different target inherited the old melee warning");
			helper.assertTrue(second.getHealth() == health, "New target was hit without warning");
		});
		helper.runAtTickTime(60, () -> {
			helper.assertTrue(vessel.doHurtTarget(helper.getLevel(), second),
					"New target's completed melee warning never released");
			helper.assertTrue(second.getHealth() < health, "Second target took no warned damage");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 60)
	public void spellWindupCannotBeBypassedByMelee(GameTestHelper helper) throws Exception {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		var begin = com.powers.entity.FirstVessel.class.getDeclaredMethod("beginTechniqueTelegraph",
				net.minecraft.server.level.ServerLevel.class, String.class);
		begin.setAccessible(true);
		begin.invoke(vessel, helper.getLevel(), "world_suture");
		for (int tick = 0; tick < 40; tick++) {
			helper.runAtTickTime(tick, () -> {
				helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), target),
						"Melee bypassed an active technique warning");
				helper.assertTrue(target.getHealth() == health, "Melee damage overlapped spell windup");
			});
		}
		helper.runAtTickTime(40, () -> {
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 80)
	public void meleeCannotDamageBeforeItsWarningWindow(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), target),
				"First Vessel melee bypassed its warning on the first attack");
		helper.assertTrue(target.getHealth() == health, "Melee damaged the target before warning");
		for (int tick = 1; tick < 20; tick++) {
			helper.runAtTickTime(tick, () -> {
				vessel.doHurtTarget(helper.getLevel(), target);
				helper.assertTrue(target.getHealth() == health, "Melee damaged during its counter window");
			});
		}
		helper.runAtTickTime(40, () -> {
			helper.assertTrue(vessel.doHurtTarget(helper.getLevel(), target),
					"Warned melee never released against its original nearby target");
			helper.assertTrue(target.getHealth() < health, "Warned melee did not damage its target");
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}
}
