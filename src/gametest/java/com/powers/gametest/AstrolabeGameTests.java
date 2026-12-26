package com.powers.gametest;

import com.powers.player.PlayerPowers;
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
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON), "Cooldown blocked release");
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Duplicate release");
			helper.assertTrue(energy - data.energy() == Rite.HORIZON.cost, "Incorrect cost");
			RiteCasting.clear(p.getUUID());
			helper.assertFalse(RiteCasting.cast(p, Rite.HORIZON), "Recovery lost on ejection");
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
	public void horizonPullAndEjectionRespectWards(GameTestHelper helper) {
		var p = player(helper, 3);
		var level = helper.getLevel();
		var ward = MagicShieldManager.global();
		var free = gravityTarget(helper, p, 1);
		var sheltered = gravityTarget(helper, p, -1);
		ward.raise(sheltered.getUUID(), 100, Long.MAX_VALUE);
		try {
			TestingOverrides.setUnrestricted(p.getUUID(), true);
			level.setBlockAndUpdate(p.blockPosition().offset(0, 1, 9), Blocks.STONE.defaultBlockState());
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON), "Gravity well did not form");
			OrbitArts.tick(level.getServer());
			helper.assertTrue(free.getDeltaMovement().z > 0, "Well failed to draw the mob toward the aim point");
			helper.assertTrue(sheltered.getDeltaMovement().lengthSqr() == 0, "Well pierced a ward");
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON), "Early release failed");
			helper.assertTrue(!OrbitArts.active(p, Rite.HORIZON) && free.getDeltaMovement().z < -1,
					"Recast failed to invert the pull");
			helper.assertTrue(sheltered.getDeltaMovement().lengthSqr() == 0, "Release pierced a ward");
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON), "Could not reform well");
			for (int tick = 1; tick < OrbitMotion.WELL_TICKS; tick++) OrbitArts.tick(level.getServer());
			helper.assertTrue(free.getHealth() == free.getMaxHealth(), "Well collapsed too early");
			OrbitArts.tick(level.getServer());
			helper.assertTrue(!OrbitArts.active(p, Rite.HORIZON) && free.getHealth() < free.getMaxHealth(),
					"Well did not collapse at seven seconds");
			helper.assertTrue(sheltered.getHealth() == sheltered.getMaxHealth(), "Collapse penetrated a shield");
		} finally {
			ward.remove(sheltered.getUUID());
			RiteCasting.clear(p.getUUID());
			TestingOverrides.clear(p.getUUID());
			free.discard();
			sheltered.discard();
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void meteorChoirFollowsTheWellEvenAfterTheCasterTurns(GameTestHelper helper) {
		var p = player(helper, 3);
		var level = helper.getLevel();
		var victim = gravityTarget(helper, p, 1);
		try {
			TestingOverrides.setUnrestricted(p.getUUID(), true);
			level.setBlockAndUpdate(p.blockPosition().offset(0, 1, 9), Blocks.STONE.defaultBlockState());
			helper.assertTrue(RiteCasting.cast(p, Rite.HORIZON), "Well failed");
			p.snapTo(p.position(), 180, 0);
			helper.assertTrue(RiteCasting.cast(p, Rite.CHOIR), "Choir failed");
			helper.assertFalse(RiteCasting.cast(p, Rite.CHOIR), "Duplicate volley opened");
			for (int tick = 0; tick < 16; tick++) OrbitArts.tick(level.getServer());
			helper.assertTrue(victim.getHealth() == victim.getMaxHealth(), "Choir struck before descending");
			for (int tick = 16; tick < OrbitMotion.CHOIR_TICKS; tick++) OrbitArts.tick(level.getServer());
			helper.assertTrue(!OrbitArts.active(p, Rite.CHOIR) && OrbitArts.active(p, Rite.HORIZON),
					"The volley and well lost their independent lifetimes");
			helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "Choir ignored the well");
		} finally {
			RiteCasting.clear(p.getUUID());
			TestingOverrides.clear(p.getUUID());
			victim.discard();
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
