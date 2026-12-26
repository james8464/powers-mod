package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.rites.CelestialRite;
import com.powers.power.rites.CombatRites;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RiteCasting;
import com.powers.power.state.MagicShieldManager;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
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
	public void sunRespectsRankAndChargesOnlyOnce(GameTestHelper helper) {
		var p = player(helper, 3);
		var data = PlayerPowers.get(p);
		int energy = data.energy();
		try {
			data.setSkillLevel(p, 1);
			helper.assertFalse(RiteCasting.cast(p, Rite.SUN), "Unlearned sun cast");
			data.setSkillLevel(p, 9);
			helper.assertTrue(RiteCasting.cast(p, Rite.SUN) && CelestialRite.active(p), "Draw failed");
			helper.assertFalse(RiteCasting.cast(p, Rite.MOON), "Wrong body released");
			helper.assertTrue(RiteCasting.cast(p, Rite.SUN), "Cooldown blocked release");
			helper.assertFalse(RiteCasting.cast(p, Rite.SUN), "Duplicate release");
			helper.assertTrue(energy - data.energy() == Rite.SUN.cost, "Incorrect cost");
			RiteCasting.clear(p.getUUID());
			helper.assertFalse(RiteCasting.cast(p, Rite.SUN), "Recovery lost on interrupted throw");
		} finally {
			RiteCasting.clear(p.getUUID());
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void wardInterceptsMoonBeforeItReachesTheGround(GameTestHelper helper) {
		var p = player(helper, 3);
		var target = player(helper, 10);
		var shields = MagicShieldManager.global();
		var server = helper.getLevel().getServer();
		shields.raise(target.getUUID(), 150, Long.MAX_VALUE);
		try {
			TestingOverrides.setUnrestricted(p.getUUID(), true);
			int before = PlayerPowers.get(p).energy();
			helper.assertTrue(RiteCasting.cast(p, Rite.MOON) && RiteCasting.cast(p, Rite.MOON), "Moon cast failed");
			for (int tick = 0; tick < 40; tick++) CelestialRite.tick(server);
			var ward = shields.snapshot(target.getUUID(), server.getTickCount()).orElseThrow();
			helper.assertTrue(ward.integrity() < ward.maximum(), "Orb failed to hit shield");
			helper.assertTrue(target.getHealth() == target.getMaxHealth(), "Moon bypassed ward");
			helper.assertTrue(before == PlayerPowers.get(p).energy(), "Test cast cost energy");
			helper.assertTrue(RiteCasting.cast(p, Rite.MOON), "Testing recovery refused");
		} finally {
			com.powers.power.abilities.ForcefieldAbility.clear(target.getUUID());
			RiteCasting.clear(p.getUUID());
			TestingOverrides.clear(p.getUUID());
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
