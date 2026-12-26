package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.spell.SpellFieldKind;
import com.powers.spell.SpellFieldManager;
import com.powers.power.rites.CombatRites;
import com.powers.power.rites.OrbitArts;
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
			RiteCasting.clear(p.getUUID());
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Recovery lost after cleanup");
		} finally {
			RiteCasting.clear(p.getUUID());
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

	@GameTest(padding = 48)
	public void growingHorizonConsumesTerrainAndRespectsWards(GameTestHelper helper) {
		var p = player(helper, 3);
		var level = helper.getLevel();
		var ward = MagicShieldManager.global();
		var free = gravityTarget(helper, p, 1);
		var sheltered = gravityTarget(helper, p, -1);
		ward.raise(sheltered.getUUID(), 100, Long.MAX_VALUE);
		var ground = p.position().add(0, 0, 7);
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
			RiteCasting.clear(p.getUUID());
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

	@GameTest(padding = 48)
	public void lightningContributionsPersistAcrossGrowth(GameTestHelper helper) {
		var owner = player(helper, 1);
		var second = player(helper, 2);
		var third = player(helper, 3);
		var fourth = player(helper, 4);
		var team = java.util.List.of(owner, second, third, fourth);
		var level = helper.getLevel();
		Runnable cleanup = () -> {
			for (var p : team) {
				RiteCasting.clear(p.getUUID());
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
			RiteCasting.clear(owner.getUUID());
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
				RiteCasting.clear(p.getUUID());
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
			RiteCasting.clear(p.getUUID());
		}
		helper.succeed();
	}
}
