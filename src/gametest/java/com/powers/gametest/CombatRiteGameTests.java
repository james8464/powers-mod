package com.powers.gametest;

import com.powers.power.rites.CombatCue;
import com.powers.power.rites.CombatRites;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.state.EntityFreezeController;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Exercise the live aim, damage events, shield and temporary movement grants with real Survival players. */
public final class CombatRiteGameTests {
	private static ServerPlayer player(GameTestHelper helper) {
		for (int z = 2; z <= 10; z++) {
			helper.setBlock(new BlockPos(4, 2, z), Blocks.STONE);
			for (int y = 3; y <= 6; y++) helper.setBlock(new BlockPos(4, y, z), Blocks.AIR);
		}
		var player = RiteTestPilot.survival(helper);
		helper.runBeforeTestEnd(() -> CombatRites.clear(player.getUUID()));
		player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 3, 2))), 0f, 0f);
		return player;
	}

	private static LivingEntity subject(GameTestHelper helper) {
		var target = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(4, 3, 8));
		target.setNoAi(true);
		target.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 3, 8))), 180f, 0f);
		return target;
	}

	@GameTest
	public void shieldStopsGripAndTakesTheSeveringHit(GameTestHelper helper) {
		var player = player(helper);
		var target = subject(helper);
		var ward = MagicShieldManager.global();
		ward.raise(target.getUUID(), 60f, Long.MAX_VALUE);
		try {
			helper.assertFalse(CombatRites.cast(player, "grip", false), "Grip crossed the ward");
			float before = target.getHealth();
			helper.assertTrue(CombatRites.cast(player, "effigy", true), "Ward impact was not resolved");
			helper.assertTrue(target.getHealth() == before && !target.isInvisible(), "A protected target was erased");
			helper.assertTrue(ward.snapshot(target.getUUID(), helper.getLevel().getServer().getTickCount())
					.orElseThrow().integrity() < 60, "No shield integrity was spent");
		} finally {
			ward.remove(target.getUUID());
		}
		assertImprintGeometry(helper, player, target);
		target.discard();
		for (String rite : new String[]{"sunder", "effigy"}) {
			var mob = subject(helper);
			helper.assertTrue(CombatRites.cast(player, rite, true) && !mob.isAlive() && mob.isInvisible(),
					rite + " did not leave the mob's death to the normal damage pipeline");
			mob.discard();
		}
		for (boolean built : new boolean[]{true, false}) {
			var golem = helper.spawn(EntityTypes.IRON_GOLEM, new BlockPos(4, 3, 8));
			golem.setNoAi(true);
			golem.setPlayerCreated(built);
			golem.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 3, 8))), 180f, 0f);
			helper.assertTrue(CombatRites.cast(player, "effigy", false), "Void missed the golem");
			helper.assertTrue(golem.isAlive() == built && golem.isInvisible() != built,
					"Void failed to distinguish natural and player-built golems");
			golem.discard();
		}
		helper.succeed();
	}

	private static void assertImprintGeometry(GameTestHelper helper, ServerPlayer player, LivingEntity target) {
		Vec3 down = target.position().add(0, .05, 0).subtract(player.getEyePosition()).normalize();
		var floor = CombatCue.imprint(player, target, down, true);
		helper.assertTrue(floor.from().distanceTo(target.position().add(0, .012, 0)) < .001
				&& floor.to().equals(new Vec3(0, 1, 0)), "Floor shadow was not anchored at the feet");
		var support = new BlockPos(4, 4, 10);
		helper.setBlock(support, Blocks.SMOOTH_SANDSTONE);
		var wall = CombatCue.imprint(player, target, player.getLookAngle(), false);
		var aimed = player.getEyePosition().add(0, 0, 7.5 - .012);
		helper.assertTrue(wall.from().distanceTo(aimed) < .001 && wall.to().equals(new Vec3(0, 0, -1)),
				"Wall shadow did not follow the crosshair or face the caster");
		helper.assertTrue(wall.target() == target.getId() && wall.height() == target.getBbHeight()
				&& wall.direction().distanceToSqr(player.getLookAngle()) < .00001,
				"Projection lost the target ID, dimensions or view vector");
		helper.assertBlockPresent(Blocks.SMOOTH_SANDSTONE, support);
	}

	@GameTest
	public void combatChannelsFollowAimAndRestoreFlight(GameTestHelper helper) {
		var player = player(helper);
		var server = helper.getLevel().getServer();
		var target = subject(helper);
		helper.assertTrue(CombatRites.cast(player, "grip", false), "Grip failed");
		CombatRites.tick(server);
		helper.assertTrue(target.getDeltaMovement().z < 0, "Grip did not reel the target closer");
		helper.assertTrue(CombatRites.cast(player, "grip", false) && target.getDeltaMovement().z > 1,
				"Throw did not follow aim");
		helper.assertTrue(CombatRites.cast(player, "gaze", false), "Heat vision failed");
		CombatRites.tick(server);
		helper.assertTrue(target.getHealth() < target.getMaxHealth() && target.getRemainingFireTicks() > 0,
				"The first heat beam missed or failed to ignite");
		helper.assertTrue(CombatRites.cast(player, "stormheart", false) && !CombatRites.active(player, "gaze"),
				"Storm failed to replace the eye channel");
		var flags = player.getAbilities();
		helper.assertTrue(flags.mayfly && flags.flying && !flags.invulnerable, "Storm flight grant is incorrect");
		helper.assertTrue(CombatRites.cast(player, "stormheart", false) && player.getDeltaMovement().y < -1,
				"Storm dive did not descend");
		player.setOnGround(true);
		CombatRites.tick(server);
		helper.assertFalse(flags.mayfly || CombatRites.active(player, "stormheart"), "Landing leaked flight");
		CombatRites.cast(player, "stormheart", true);
		var stasis = java.util.UUID.randomUUID();
		EntityFreezeController.claim(player, stasis);
		try {
			CombatRites.tick(server);
			helper.assertFalse(flags.mayfly || CombatRites.active(player, "stormheart")
					|| CombatRites.cast(player, "gaze", true), "Stasis left a combat channel usable");
		} finally {
			EntityFreezeController.release(stasis, java.util.List.of(player.getUUID()));
		}
		flags.mayfly = true;
		CombatRites.cast(player, "stormheart", true);
		CombatRites.clear(player.getUUID());
		helper.assertTrue(flags.mayfly, "Storm revoked a pre-existing flight grant");
		helper.succeed();
	}

	@GameTest
	public void emberEyesCatchAnAirborneWitherMidSweepWithoutMultiplyingHits(GameTestHelper helper) {
		var player = player(helper);
		var server = helper.getLevel().getServer();
		var start = helper.absolutePos(new BlockPos(4, 64, 2));
		player.snapTo(Vec3.atBottomCenterOf(start), 0, 0);
		player.setNoGravity(true);
		var boss = helper.spawn(EntityTypes.WITHER, new BlockPos(4, 69, 8));
		boss.setNoGravity(true);
		boss.setNoAi(true);
		var other = helper.spawn(EntityTypes.COW, new BlockPos(4, 64, 6));
		other.setNoAi(true);
		other.setNoGravity(true);
		helper.runBeforeTestEnd(() -> {
			boss.discard();
			other.discard();
		});
		player.setXRot(-85);
		float initial = boss.getHealth();
		helper.assertTrue(CombatRites.cast(player, "gaze", true), "Ember Eyes did not start");
		CombatRites.tick(server);
		helper.assertTrue(boss.getHealth() == initial, "Empty sky counted as contact");
		Vec3 delta = boss.getBoundingBox().getCenter().subtract(player.getEyePosition());
		player.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
		CombatRites.tick(server);
		helper.assertTrue(boss.getHealth() < initial, "Swinging onto the Wither did not hit immediately");
		delta = other.getBoundingBox().getCenter().subtract(player.getEyePosition());
		player.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
		CombatRites.tick(server);
		helper.assertTrue(other.getHealth() == other.getMaxHealth() && !other.isOnFire(),
				"Aim change allowed another hit before the next beat");
		helper.assertTrue(CombatRites.cast(player, "gaze", true) && !CombatRites.active(player, "gaze"),
				"Release left Ember Eyes active");
		helper.succeed();
	}

	@GameTest
	public void rendingAndTimberSeamsRespectLimits(GameTestHelper helper) {
		var player = player(helper);
		var target = subject(helper);
		helper.assertTrue(CombatRites.cast(player, "grip", true), "Grip did not find a target");
		helper.assertFalse(CombatRites.adjustGrip(player, 50), "Accepted an arbitrary reach packet");
		for (int i = 0; i < 15; i++) CombatRites.adjustGrip(player, 1);
		CombatRites.tick(helper.getLevel().getServer());
		helper.assertTrue(target.getDeltaMovement().z > 0, "Wheel did not move the mob out");
		for (int i = 0; i < 15; i++) CombatRites.adjustGrip(player, -1);
		CombatRites.tick(helper.getLevel().getServer());
		helper.assertTrue(target.getDeltaMovement().z < 0, "Wheel did not move the mob in");
		player.setSprinting(true);
		helper.assertTrue(CombatRites.cast(player, "grip", true) && !target.isAlive() && target.isInvisible(),
				"Sprinting recast did not rend an ordinary mob");
		helper.assertFalse(CombatRites.active(player, "grip"), "Grip remained active after rending");
		target.discard();
		player.setSprinting(false);

		var stem = new BlockPos(4, 4, 8);
		helper.setBlock(stem.below(), Blocks.OAK_LOG);
		helper.setBlock(stem, Blocks.OAK_LOG);
		helper.setBlock(stem.above(), Blocks.STONE);
		helper.setBlock(stem.above(2), Blocks.OAK_LOG);
		helper.assertTrue(CombatRites.cast(player, "gaze", false), "Gaze did not open");
		CombatRites.tick(helper.getLevel().getServer());
		helper.assertBlockPresent(Blocks.AIR, stem);
		helper.assertBlockPresent(Blocks.AIR, stem.below());
		helper.assertBlockPresent(Blocks.STONE, stem.above());
		helper.assertBlockPresent(Blocks.OAK_LOG, stem.above(2));
		CombatRites.clear(player.getUUID());
		helper.assertFalse(CombatRites.finishGrip(player, true), "A stale input caused damage");
		for (boolean rend : new boolean[]{true, false}) {
			var held = subject(helper);
			helper.assertTrue(CombatRites.cast(player, "grip", false) && CombatRites.finishGrip(player, rend)
					&& !held.isAlive(), "Grip finisher did not reach the paid target");
			held.discard();
		}
		player.setShiftKeyDown(true);
		for (String rite : new String[]{"sunder", "effigy"}) {
			var exposed = subject(helper);
			var protectedMob = subject(helper);
			var ward = MagicShieldManager.global();
			ward.raise(protectedMob.getUUID(), 60f, Long.MAX_VALUE);
			try {
				helper.assertTrue(CombatRites.cast(player, rite, false) && !exposed.isAlive()
						&& protectedMob.getHealth() == protectedMob.getMaxHealth(), "Area cast ignored a ward or failed");
			} finally {
				ward.remove(protectedMob.getUUID());
				protectedMob.discard();
				exposed.discard();
			}
		}
		helper.succeed();
	}
}
