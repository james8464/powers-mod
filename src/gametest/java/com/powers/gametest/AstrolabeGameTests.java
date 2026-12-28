package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.abilities.EnergyDrainAbility;
import com.powers.power.AbilityActivationService;
import com.powers.spell.SpellFieldKind;
import com.powers.spell.SpellFieldManager;
import com.powers.power.rites.CombatRites;
import com.powers.power.rites.OrbitArts;
import com.powers.power.rites.HorizonSavedData;
import com.powers.power.rites.OrbitMotion;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RiteCasting;
import com.powers.power.state.MagicShieldManager;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Exercise the same transactional entry point as the key and the command. */
public final class AstrolabeGameTests {
	@SuppressWarnings("removal")
	private static ServerPlayer player(GameTestHelper helper, int z) {
		var p = RiteTestPilot.survival(helper);
		var base = helper.absolutePos(BlockPos.ZERO);
		var pos = new BlockPos((base.getX() & ~15) + 7, 110, (base.getZ() & ~15) + z);
		p.setGameMode(GameType.SURVIVAL);
		helper.getLevel().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		p.snapTo(Vec3.atBottomCenterOf(pos), 0, 0);
		PlayerPowers.get(p).forceRestoreEnergy();
		return p;
	}

	private static void cleanupRites(ServerPlayer player) {
		var server = player.level().getServer();
		for (var well : HorizonSavedData.get(server).wells()) {
			if (well.caster().equals(player.getUUID())) OrbitArts.dismiss(server, well.id());
		}
		RiteCasting.clear(player.getUUID());
	}

	@GameTest(maxTicks = 60, padding = 48)
	public void reversedSoulTetherRequiresOngoingConsent(GameTestHelper helper) {
		var donor = player(helper, 1);
		var receiver = player(helper, 5);
		donor.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		var source = PlayerPowers.get(donor);
		var target = PlayerPowers.get(receiver);
		source.setSlots(donor, java.util.List.of("powers:energy_drain", "powers:flight", "powers:void_beam"));
		source.forceRestoreEnergy();
		target.emptyEnergy();
		var ability = new EnergyDrainAbility();
		var payment = source.energy();
		donor.setShiftKeyDown(true);
		receiver.setShiftKeyDown(true);
		helper.assertTrue(AbilityActivationService.activate(donor, ability, "powers:energy_drain")
				== AbilityActivationService.Result.FAILED, "Crouch alone was treated as consent");
		helper.assertTrue(source.energy() == payment && target.energy() == 0
				&& !EnergyDrainAbility.isChanneling(donor.getUUID()), "Refusal cost energy or started an attack");
		receiver.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE));
		helper.assertTrue(ability.activate(donor, source), "Energy gift failed");
		receiver.setShiftKeyDown(false);
		EnergyDrainAbility.tickAll(donor.level().getServer());
		helper.assertTrue(target.energy() == 0 && !EnergyDrainAbility.isChanneling(donor.getUUID()),
				"Withdrawn consent did not cancel");
		receiver.setShiftKeyDown(true);
		helper.assertTrue(AbilityActivationService.activate(donor, ability, "powers:energy_drain")
				== AbilityActivationService.Result.ACTIVATED, "Voluntary transfer rejected");
		int paid = source.energy();
		helper.assertTrue(paid < payment, "Gift skipped ordinary costs");
		helper.runAfterDelay(13, () -> {
			helper.assertFalse(EnergyDrainAbility.isChanneling(donor.getUUID()), "Tether leaked");
			helper.assertTrue(target.energy() >= 40 && source.energy() < paid, "Balances did not move");
			// The ordinary per-second regeneration can occur during these thirteen ticks.
			helper.assertTrue(source.energy() + target.energy() >= paid && source.energy() + target.energy() <= paid + 8,
					"Gift created or destroyed energy");
			helper.assertFalse(receiver.hasEffect(com.powers.PowersEffects.EXHAUSTION), "Gift applied exhaustion");
			EnergyDrainAbility.clear(donor.getUUID());
			helper.succeed();
		});
	}

	@GameTest(padding = 48)
	public void copperRodCollectsOneNaturalStormCharge(GameTestHelper helper) {
		var caster = player(helper, 1);
		var level = caster.level();
		var data = PlayerPowers.get(caster);
		float rain = level.getRainLevel(1);
		float thunder = level.getThunderLevel(1);
		var rod = caster.blockPosition().offset(0, 1, 6);
		var wall = rod.offset(0, 0, -2);
		try {
			data.setSkillLevel(caster, 7);
			data.setSlots(caster, java.util.List.of("powers:fireball", "powers:lightning_strike", "powers:flight"));
			data.emptyEnergy();
			caster.setShiftKeyDown(true);
			caster.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
					new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COPPER_INGOT));
			level.setBlockAndUpdate(rod.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(rod, Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState());
			level.setRainLevel(1);
			level.setThunderLevel(1);
			bolt(caster, rod, false, false);
			helper.assertTrue(data.energy() == 0, "Rank seven harvested storm energy");
			data.setSkillLevel(caster, 8);
			bolt(caster, rod, true, false);
			bolt(caster, rod, false, true);
			helper.assertTrue(data.energy() == 0, "Visual or player bolt produced energy");
			level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
			bolt(caster, rod, false, false);
			helper.assertTrue(data.energy() == 0, "Charge passed through a wall");
			level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
			bolt(caster, rod, false, false);
			helper.assertTrue(data.energy() == 16, "Natural strike missed an eligible conductor: " + data.energy());
			bolt(caster, rod, false, false);
			helper.assertTrue(data.energy() == 16, "Second strike bypassed recovery");
			helper.assertTrue(level.getBlockState(rod).getValue(net.minecraft.world.level.block.LightningRodBlock.POWERED),
					"Harvest disabled redstone");
		} finally {
			level.setRainLevel(rain);
			level.setThunderLevel(thunder);
			caster.setShiftKeyDown(false);
			level.setBlockAndUpdate(rod, Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
		}
		helper.succeed();
	}

	private static void bolt(ServerPlayer caster, BlockPos rod, boolean visual, boolean owned) {
		var bolt = new net.minecraft.world.entity.LightningBolt(EntityTypes.LIGHTNING_BOLT, caster.level());
		bolt.setPos(Vec3.atBottomCenterOf(rod.above()));
		bolt.setVisualOnly(visual);
		if (owned) bolt.setCause(caster);
		bolt.tick();
		bolt.discard();
	}

	@GameTest(padding = 48)
	public void hostileAmmunitionBendsWithoutFeedingLightning(GameTestHelper helper) {
		var caster = player(helper, 2);
		var level = caster.level();
		var enemy = gravityTarget(helper, caster, 3);
		var focus = caster.position().add(0, 0, 8);
		var core = focus.add(0, 3.75, 0);
		var velocity = new Vec3(.3, 0, 0);
		var ball = new net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball(level, enemy, velocity, 1);
		var own = new net.minecraft.world.entity.projectile.arrow.Arrow(EntityTypes.ARROW, level);
		var hostile = new net.minecraft.world.entity.projectile.arrow.Arrow(EntityTypes.ARROW, level);
		try {
			TestingOverrides.setUnrestricted(caster.getUUID(), true);
			helper.assertTrue(OrbitArts.castAt(caster, focus, false), "Singularity failed");
			own.setOwner(caster);
			hostile.setOwner(enemy);
			for (var shot : java.util.List.<net.minecraft.world.entity.projectile.Projectile>of(own, hostile, ball)) {
				shot.setPos(core.add(0, 0, 3));
				shot.setDeltaMovement(velocity);
				level.addFreshEntity(shot);
			}
			for (int i = 0; i < 2; i++) OrbitArts.tick(level.getServer());
			helper.assertTrue(own.getDeltaMovement().equals(velocity), "Caster's arrow was redirected");
			helper.assertTrue(ball.getDeltaMovement().z < 0 && hostile.getDeltaMovement().z < 0,
					"Hostile shots did not turn towards the core");
			ball.setPos(core);
			hostile.setPos(core);
			for (int i = 0; i < 2; i++) OrbitArts.tick(level.getServer());
			helper.assertTrue(ball.isRemoved() && hostile.isRemoved(), "Core failed to swallow hostile ammunition");
			helper.assertTrue(HorizonSavedData.get(level.getServer()).wells().stream()
					.anyMatch(w -> w.caster().equals(caster.getUUID()) && w.disruption() == 0),
					"A projectile counted as a Lightning Strike");
		} finally {
			cleanupRites(caster);
			TestingOverrides.clear(caster.getUUID());
			enemy.discard();
			ball.discard();
			hostile.discard();
			own.discard();
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void dormantHorizonResumesWithDebtAndRejectsDuplicateCasts(GameTestHelper helper) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		var caster = player(helper, 1);
		var ally = player(helper, 2);
		var server = helper.getLevel().getServer();
		var ledger = HorizonSavedData.get(server);
		try {
			TestingOverrides.setUnrestricted(caster.getUUID(), true);
			TestingOverrides.setUnrestricted(ally.getUUID(), true);
			var focus = caster.position().add(0, 0, 9);
			helper.assertTrue(OrbitArts.castAt(caster, focus, true), "Horizon failed");
			var core = focus.add(0, 3.75, 0);
			helper.assertTrue(strike(ally, core), "Ally could not contribute");
			for (int i = 0; i < 199; i++) OrbitArts.tick(server);
			var before = ledger.wells().stream().filter(w -> w.caster().equals(caster.getUUID())).findFirst().orElseThrow();
			helper.assertTrue(before.age() == 199 && before.disruption() == 40, "Growth or ledger incorrect");
			RiteCasting.clear(caster.getUUID());
			helper.assertFalse(OrbitArts.castAt(caster, focus, false), "Released owner overwrote dormant core");
			caster.setGameMode(GameType.SPECTATOR);
			OrbitArts.tick(server);
			helper.assertFalse(OrbitArts.active(caster, Rite.HORIZON), "Spectator advanced the core");
			helper.assertTrue(ledger.wells().contains(before), "Paused core mutated");
			caster.setGameMode(GameType.SURVIVAL);
			TestingOverrides.clear(caster.getUUID());
			OrbitArts.tick(server);
			var after = ledger.wells().stream().filter(w -> w.id().equals(before.id())).findFirst().orElseThrow();
			helper.assertTrue(OrbitArts.active(caster, Rite.HORIZON) && after.age() == 200
					&& after.remaining() == 920 && after.dark(), "Resume lost rank, spell identity or ally's damage");
			RiteCasting.clear(caster.getUUID());
			var command = "powers horizon clear " + after.id();
			try {
				FixtureCommands.parse(command, caster.createCommandSourceStack());
				helper.fail("Non-operator could run the recovery command");
			} catch (com.mojang.brigadier.exceptions.CommandSyntaxException expected) {
				// Player permissions must be rejected before execution.
			}
			helper.assertTrue(FixtureCommands.execute("powers horizon list", server.createCommandSourceStack()) == 1,
					"Admin could not inspect a dormant well");
			helper.assertTrue(FixtureCommands.execute(command, server.createCommandSourceStack()) == 1,
					"Operator could not close a dormant well");
			helper.assertTrue(OrbitArts.castAt(caster, focus, false), "Owner slot stayed reserved");
			helper.assertFalse(OrbitArts.dismiss(server, after.id()), "Stale ID closed the next cast");
			helper.assertTrue(OrbitArts.active(caster, Rite.HORIZON), "Next cast vanished");
		} finally {
			cleanupRites(caster);
			cleanupRites(ally);
			TestingOverrides.clear(caster.getUUID());
			TestingOverrides.clear(ally.getUUID());
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void wellRespectsRankAndChargesOnlyOnce(GameTestHelper helper) {
		var p = player(helper, 3);
		var data = PlayerPowers.get(p);
		int energy = data.energy();
		try {
			data.setSkillLevel(p, 1);
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Unlearned well cast");
			data.setSkillLevel(p, 9);
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON) && OrbitArts.active(p, Rite.HORIZON), "Well failed");
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Recast bypassed recovery");
			helper.assertTrue(OrbitArts.active(p, Rite.HORIZON), "Recast extinguished a singularity");
			helper.assertTrue(energy - data.energy() == Rite.HORIZON.cost, "Incorrect cost");
			cleanupRites(p);
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Recovery lost after cleanup");
			HorizonGravityChecks.verify(helper, p, player(helper, 1));
		} finally {
			cleanupRites(p);
		}
		helper.succeed();
	}

	private static Mob gravityTarget(GameTestHelper helper, ServerPlayer caster, int offset) {
		var mob = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 3, 3));
		mob.setNoAi(true);
		mob.snapTo(caster.position().add(offset, 0, 5), 180, 0);
		mob.setDeltaMovement(Vec3.ZERO);
		return mob;
	}

	// The server shares a terrain ray budget per real tick. Other fast-forwarded wells would exhaust it.
	@GameTest(environment = "powers:horizon_terrain_isolated", padding = 48)
	public void growingHorizonConsumesTerrainAndRespectsWards(GameTestHelper helper) {
		var p = player(helper, 3);
		var level = helper.getLevel();
		var ward = MagicShieldManager.global();
		var free = gravityTarget(helper, p, 1);
		var sheltered = gravityTarget(helper, p, -1);
		ward.raise(sheltered.getUUID(), 100, Long.MAX_VALUE);
		var ground = p.position().add(0, 0, 11); // Keep the caster outside the mature damage radius.
		var floor = BlockPos.containing(ground).below();
		level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(floor.below(), Blocks.BEDROCK.defaultBlockState());
		try {
			TestingOverrides.setUnrestricted(p.getUUID(), true);
			helper.assertTrue(OrbitArts.castAt(p, ground, false), "Gravity well did not form");
			helper.assertFalse(OrbitArts.cast(p, Rite.HORIZON, false), "Testing recast stopped the well");
			OrbitArts.tick(level.getServer());
			helper.assertTrue(free.getDeltaMovement().z > 0, "Well failed to draw the mob toward the aim point");
			helper.assertTrue(sheltered.getDeltaMovement().lengthSqr() == 0, "Well pierced a ward");
			for (int tick = 1; tick < 200; tick++) OrbitArts.tick(level.getServer());
			helper.assertTrue(level.getBlockState(floor).isAir(), "Exposed stone did not feed the singularity");
			helper.assertTrue(free.getHealth() == free.getMaxHealth(), "Core damaged a distant target too early");
			for (int tick = 200; tick < OrbitMotion.MAX_AGE + 20; tick++) OrbitArts.tick(level.getServer());
			helper.assertTrue(OrbitArts.active(p, Rite.HORIZON), "Growth cap incorrectly ended the spell");
			helper.assertTrue(free.getHealth() < free.getMaxHealth(), "Expanding core never damaged its victim");
			helper.assertTrue(sheltered.getHealth() == sheltered.getMaxHealth()
					&& sheltered.getDeltaMovement().lengthSqr() == 0, "Mature well penetrated a ward");
			helper.assertTrue(level.getBlockState(floor.below()).is(Blocks.BEDROCK), "Bedrock was consumed");
		} finally {
			ward.remove(sheltered.getUUID());
			cleanupRites(p);
			TestingOverrides.clear(p.getUUID());
			free.discard();
			sheltered.discard();
		}
		helper.succeed();
	}

	private static boolean strike(ServerPlayer source, Vec3 focus) {
		Vec3 eye = source.getEyePosition();
		return OrbitArts.strike(source, eye, focus.subtract(eye), 32);
	}

	// The 96-strike scenario fast-forwards every loaded well. This one must remain at stage two.
	@GameTest(environment = "powers:horizon_contributions_isolated", padding = 48)
	public void lightningContributionsPersistAcrossGrowth(GameTestHelper helper) {
		var owner = player(helper, 1);
		var second = player(helper, 2);
		var third = player(helper, 3);
		var fourth = player(helper, 4);
		var team = java.util.List.of(owner, second, third, fourth);
		var level = helper.getLevel();
		Runnable cleanup = () -> {
			for (var p : team) {
				cleanupRites(p);
				TestingOverrides.clear(p.getUUID());
			}
		};
		helper.runBeforeTestEnd(cleanup);
		var ground = owner.position().add(0, 0, 9);
		Vec3 core = ground.add(0, 3.75, 0);
		for (var p : team) TestingOverrides.setUnrestricted(p.getUUID(), true);
		helper.assertTrue(OrbitArts.castAt(owner, ground, true), "Dark well failed");
		helper.assertFalse(strike(owner, core.add(6, 0, 0)), "Off-axis lightning counted");
		var obstruction = BlockPos.containing(owner.getEyePosition().lerp(core, .5));
		level.setBlockAndUpdate(obstruction, Blocks.STONE.defaultBlockState());
		helper.assertFalse(strike(owner, core), "Lightning crossed a wall");
		level.setBlockAndUpdate(obstruction, Blocks.AIR.defaultBlockState());
		helper.assertTrue(strike(owner, core), "First player missed");
		strike(owner, core);
		helper.assertTrue(strike(second, core), "Second player missed");
		helper.assertTrue(OrbitArts.active(owner, Rite.HORIZON), "Same-tick duplicate contributed damage");
		for (int tick = 0; tick < 200; tick++) OrbitArts.tick(level.getServer());
		helper.assertTrue(strike(third, core) && OrbitArts.active(owner, Rite.HORIZON),
				"Third strike ignored the higher resistance at stage two");
		helper.assertTrue(strike(fourth, core) && OrbitArts.active(owner, Rite.HORIZON), "Four strikes closed the well");
		var ability = new com.powers.power.abilities.LightningStrikeAbility();
		for (int wave = 1; wave <= 5; wave++) {
			int round = wave;
			helper.runAfterDelay(wave * 2, () -> {
				for (var p : team) {
					helper.assertTrue(OrbitArts.active(owner, Rite.HORIZON), "Well closed before 24 distinct hits");
					Vec3 aim = core.subtract(p.getEyePosition());
					p.setYRot((float) -Math.toDegrees(Math.atan2(aim.x, aim.z)));
					p.setXRot((float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance())));
					helper.assertTrue(ability.activate(p, PlayerPowers.get(p)), "Ordinary Lightning Strike failed");
				}
				if (round == 5) {
					helper.assertFalse(OrbitArts.active(owner, Rite.HORIZON), "Stage change lost prior hits");
					helper.assertFalse(strike(owner, core), "Imploded well still accepted strikes");
					cleanup.run();
					helper.succeed();
				}
			});
		}
	}

	@GameTest(maxTicks = 140, padding = 48)
	public void matureWellNeedsNinetySixOrdinaryLightningStrikes(GameTestHelper helper) {
		var owner = player(helper, 1);
		var ground = owner.position().add(0, 0, 13);
		Runnable cleanup = () -> {
			cleanupRites(owner);
			TestingOverrides.clear(owner.getUUID());
		};
		helper.runBeforeTestEnd(cleanup);
		TestingOverrides.setUnrestricted(owner.getUUID(), true);
		owner.level().setBlockAndUpdate(owner.blockPosition().below(), Blocks.BEDROCK.defaultBlockState());
		helper.assertTrue(OrbitArts.castAt(owner, ground, false), "Light well failed");
		for (int tick = 0; tick < OrbitMotion.MAX_AGE; tick++) OrbitArts.tick(owner.level().getServer());
		owner.setXRot(-9);
		helper.assertTrue(RiteCasting.cast(owner, Rite.STORMHEART), "Stormheart failed");
		var lightning = new com.powers.power.abilities.LightningStrikeAbility();
		for (int i = 1; i <= 96; i++) {
			int hit = i;
			helper.runAfterDelay(18 + hit, () -> {
				helper.assertTrue(OrbitArts.active(owner, Rite.HORIZON), "Passive storm or duplicate hit counted");
				helper.assertTrue(lightning.activate(owner, PlayerPowers.get(owner)), "Lightning Strike failed");
				if (hit == 96) {
					helper.assertFalse(OrbitArts.active(owner, Rite.HORIZON), "Mature well survived 96 hits");
					cleanup.run();
					helper.succeed();
				}
			});
		}
	}

	@GameTest(padding = 48)
	public void lightningBreaksHostileFieldsButNotSanctuary(GameTestHelper helper) {
		var owner = player(helper, 1);
		var second = player(helper, 2);
		var fourth = player(helper, 4);
		var team = java.util.List.of(owner, second, fourth);
		var level = helper.getLevel();
		var pvp = net.minecraft.world.level.gamerules.GameRules.PVP;
		boolean initialPvp = level.getGameRules().get(pvp);
		level.getGameRules().set(pvp, true, level.getServer());
		try {
			for (var p : team) TestingOverrides.setUnrestricted(p.getUUID(), true);
			for (var kind : new SpellFieldKind[]{SpellFieldKind.KINETIC_WARD, SpellFieldKind.INFERNAL_SEAL, SpellFieldKind.ANTI_PORTAL}) {
				SpellFieldManager.add(kind, fourth, 200, 1.5, 1);
				var barrier = BlockPos.containing(owner.getEyePosition().add(0, 0, 1));
				level.setBlockAndUpdate(barrier, Blocks.STONE.defaultBlockState());
				helper.assertFalse(SpellFieldManager.counterWithLightning(owner, 9), "Lightning crossed a wall into " + kind);
				level.setBlockAndUpdate(barrier, Blocks.AIR.defaultBlockState());
				helper.assertTrue(SpellFieldManager.counterWithLightning(owner, 9), "Lightning failed to hit " + kind);
				helper.assertTrue(SpellFieldManager.hasField(fourth.getUUID(), kind), "Single hit broke " + kind);
				helper.assertTrue(SpellFieldManager.counterWithLightning(second, 9)
						&& !SpellFieldManager.hasField(fourth.getUUID(), kind), "Allies failed to break " + kind);
			}
			SpellFieldManager.add(SpellFieldKind.SANCTUARY, fourth, 200, 1.5, 1);
			helper.assertFalse(SpellFieldManager.counterWithLightning(owner, 9), "Sanctuary accepted damage");
		} finally {
			level.getGameRules().set(pvp, initialPvp, level.getServer());
			SpellFieldManager.clearAll();
			for (var p : team) {
				cleanupRites(p);
				TestingOverrides.clear(p.getUUID());
			}
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void missedGripRefundsAndRecastStopsTheBeam(GameTestHelper helper) {
		var p = player(helper, 3);
		try {
			var data = PlayerPowers.get(p);
			data.setSkillLevel(p, 4);
			int before = data.energy();
			helper.assertFalse(RiteCasting.cast(p, Rite.GRIP), "Grabbed an empty sky");
			helper.assertTrue(data.energy() == before && data.cooldownReadyAt("powers:rite/grip") == 0,
					"Failed targeting charged the player");
			helper.assertTrue(RiteCasting.cast(p, Rite.GAZE) && CombatRites.active(p, "gaze"), "No gaze");
			helper.assertTrue(RiteCasting.cast(p, Rite.GAZE) && !CombatRites.active(p, "gaze"), "Gaze did not stop");
			helper.assertTrue(before - data.energy() == Rite.GAZE.cost, "Paid twice");
		} finally {
			cleanupRites(p);
		}
		helper.succeed();
	}
}
