package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.BrittleArmorManager;
import com.powers.power.abilities.EnergyBeamAbility;
import com.powers.power.abilities.IceManipulationAbility;
import com.powers.power.state.MagicShieldManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Ice, laser thawing and blocked casts use the same server path as normal player inputs. */
public final class FrostGameTests {
	private static ServerPlayer pilot(GameTestHelper h) {
		var player = RiteTestPilot.survival(h);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, 1))), 0, 0);
		player.setNoGravity(true);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:ice_manipulation", "powers:energy_beam", "powers:thunderclap"));
		data.forceRestoreEnergy();
		h.runBeforeTestEnd(() -> EnergyBeamAbility.clear(player.getUUID()));
		return player;
	}

	private static boolean cast(ServerPlayer player, Ability ability) {
		return AbilityActivationService.activate(player, ability, ability.id().toString())
				== AbilityActivationService.Result.ACTIVATED;
	}

	@GameTest(padding = 48)
	public void iceCoatsAnExposedFaceWithoutReplacingHiddenBlocksOrChests(GameTestHelper h) {
		var player = pilot(h);
		var center = new BlockPos(3, 4, 5);
		h.setBlock(center, Blocks.STONE);
		h.setBlock(center.west(), Blocks.CHEST);
		h.setBlock(center.east(), Blocks.DIRT);
		h.setBlock(center.above(), Blocks.PODZOL);
		h.setBlock(center.south(), Blocks.STONE);
		h.assertTrue(cast(player, new IceManipulationAbility()), "Terrain cast refused");
		h.assertTrue(h.getBlockState(center.above()).is(Blocks.ICE), "Ice skipped podzol on the exposed face");
		h.assertTrue(h.getBlockState(center).is(Blocks.ICE) && h.getBlockState(center.east()).is(Blocks.ICE),
				"Ice did not spread across the exposed wall");
		h.assertTrue(h.getBlockState(center.west()).is(Blocks.CHEST) && h.getBlockState(center.south()).is(Blocks.STONE),
				"Terrain freeze replaced an inventory or tunneled through a wall");
		h.succeed();
	}

	@GameTest(padding = 48)
	public void aWardCatchesFrostWithoutFreezingTheWearer(GameTestHelper h) {
		var player = pilot(h);
		var target = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 3, 5));
		float health = target.getHealth();
		var shields = MagicShieldManager.global();
		shields.raise(target.getUUID(), 60, Long.MAX_VALUE);
		h.runBeforeTestEnd(() -> shields.remove(target.getUUID()));
		h.assertTrue(cast(player, new IceManipulationAbility()), "Ward could not catch the hit");
		h.assertTrue(target.getHealth() == health && target.getTicksFrozen() == 0
				&& !target.hasEffect(MobEffects.SLOWNESS) && !BrittleArmorManager.active(target.getUUID()),
				"Blocked frost leaked to wearer");
		h.succeed();
	}

	@GameTest(padding = 48)
	public void iceFreezesAndTheLaserThawsAndIgnites(GameTestHelper h) {
		var player = pilot(h);
		var target = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 3, 5));
		target.setNoAi(true);
		target.setNoGravity(true);
		h.runBeforeTestEnd(() -> BrittleArmorManager.clear(target));
		var floor = new BlockPos(3, 2, 5);
		h.setBlock(floor, Blocks.GRASS_BLOCK);
		h.setBlock(floor.east(), Blocks.MYCELIUM);
		h.assertTrue(cast(player, new IceManipulationAbility()), "Frost cast refused");
		h.assertTrue(h.getBlockState(floor).is(Blocks.ICE) && h.getBlockState(floor.east()).is(Blocks.ICE),
				"Hit failed to freeze grass or the adjacent mycelium");
		h.assertTrue(target.isFullyFrozen() && target.hasEffect(MobEffects.SLOWNESS)
				&& BrittleArmorManager.active(target.getUUID()), "Hit did not fully freeze and embrittle");
		target.setInvulnerableTime(0);
		target.damageCooldownTime = 0;
		target.setDeltaMovement(Vec3.ZERO);
		h.assertTrue(cast(player, new EnergyBeamAbility()), "Beam cast refused");
		h.runAfterDelay(13, () -> {
			h.assertTrue(target.getTicksFrozen() == 0 && target.isOnFire()
					&& !BrittleArmorManager.active(target.getUUID()), "Beam left frost or failed to ignite");
			h.succeed();
		});
	}

	@GameTest(padding = 48)
	public void laserIgnitesTheExposedSideOfAFlammableSurface(GameTestHelper h) {
		var player = pilot(h);
		var face = new BlockPos(3, 4, 5);
		h.setBlock(face, Blocks.OAK_PLANKS);
		h.setBlock(face.below(), Blocks.STONE);
		h.setBlock(face.north().below(), Blocks.STONE);
		h.assertTrue(cast(player, new EnergyBeamAbility()), "Beam cast refused");
		h.runAfterDelay(13, () -> {
			h.assertTrue(h.getBlockState(face.north()).is(Blocks.FIRE) || h.getBlockState(face).is(Blocks.FIRE),
					"Focused heat left no real flame at contact");
			h.succeed();
		});
	}
}
