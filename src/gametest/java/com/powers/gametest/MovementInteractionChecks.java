package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.abilities.SpeedBurstAbility;
import com.powers.power.abilities.SuperSpeedAbility;
import com.powers.power.state.EntityFreezeController;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Verify endpoint damage and projectile deflection with live Survival pilots. */
final class MovementInteractionChecks {
	// Keep the four approach lanes above the GameTest structure's enclosing barriers.
	private static final int ARENA_Y = 64;

	private MovementInteractionChecks() { }

	private static ServerPlayer runner(GameTestHelper h) {
		var player = RiteTestPilot.survival(h);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(5, ARENA_Y, 5))), 0, 0);
		player.setNoGravity(true);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:flight", "powers:super_speed", "powers:speed_burst"));
		data.setSkillLevel(player, 10);
		data.forceRestoreEnergy();
		TestingOverrides.setEnergyDisabled(player.getUUID(), true);
		h.runBeforeTestEnd(() -> {
			TestingOverrides.clear(player.getUUID());
			SuperSpeedAbility.clear(h.getLevel().getServer(), player.getUUID());
			SpeedBurstAbility.clear(player.getUUID());
		});
		return player;
	}

	static void protectedContact(GameTestHelper h) {
		var player = runner(h);
		var server = h.getLevel().getServer();
		var board = server.getScoreboard();
		var team = board.addPlayerTeam("dash" + player.getUUID().toString().substring(0, 9));
		var friend = RiteTestPilot.survival(h);
		friend.snapTo(player.position().add(1.5, 0, 0), 0, 0);
		friend.setNoGravity(true);
		PlayerPowers.get(friend).setConsent(com.powers.protection.ConsentKind.TELEPORT, true);
		var foe = h.spawn(EntityTypes.RAVAGER, new BlockPos(3, ARENA_Y, 5));
		foe.setNoAi(true);
		foe.setNoGravity(true);
		foe.setPos(player.position().add(-2, 0, 0));
		try {
			board.addPlayerToTeam(player.getScoreboardName(), team);
			board.addPlayerToTeam(friend.getScoreboardName(), team);
			float health = friend.getHealth();
			var data = PlayerPowers.get(player);
			h.assertTrue(new SuperSpeedAbility().activate(player, data), "Overdrive unavailable");
			player.horizontalCollision = true;
			SuperSpeedAbility.tickAll(server);
			h.assertTrue(foe.getDeltaMovement().lengthSqr() > .01, "No pressure wave reached the exposed target");
			h.assertTrue(friend.getDeltaMovement().lengthSqr() == 0, "Pressure pushed an ally");
			player.horizontalCollision = false;
			SuperSpeedAbility.clear(server, player.getUUID());
			float before = foe.getHealth();
			h.assertTrue(new SpeedBurstAbility().activate(player, data), "Speed Burst unavailable");
			player.horizontalCollision = true;
			SpeedBurstAbility.tickAll(server);
			h.assertTrue(foe.getHealth() < before, "Burst did not reach the exposed target");
			h.assertTrue(friend.getDeltaMovement().lengthSqr() == 0 && friend.getHealth() == health,
					"Burst pushed or hurt an ally");
		} finally {
			player.horizontalCollision = false;
			board.removePlayerTeam(team);
			foe.discard();
		}
		h.succeed();
	}

	static void teleport(GameTestHelper h) {
		var player = runner(h);
		var burst = new SpeedBurstAbility();
		var data = PlayerPowers.get(player);
		h.assertTrue(burst.activate(player, data), "Dash failed to start");
		player.snapTo(player.position().add(16, 0, 0), 0, 0);
		player.setDeltaMovement(Vec3.ZERO);
		var bystander = h.spawn(EntityTypes.COW, new BlockPos(22, ARENA_Y, 5));
		bystander.setPos(player.position().add(1.25, 0, 0));
		bystander.setNoAi(true);
		bystander.setNoGravity(true);
		h.runBeforeTestEnd(bystander::discard);
		float health = bystander.getHealth();
		h.runAfterDelay(12, () -> {
			h.assertTrue(bystander.getHealth() == health, "A dash detonated on the far side of a teleport");
			h.assertTrue(!burst.mayReactivateDuringCooldown(player, data, 80), "Follow-up survived teleport");
			h.succeed();
		});
	}

	private static Arrow arrow(GameTestHelper h, ServerPlayer player, Vec3 offset) {
		var arrow = new Arrow(EntityTypes.ARROW, h.getLevel());
		arrow.setPos(player.position().add(0, .8, 0).add(offset));
		arrow.setDeltaMovement(offset.scale(-.5));
		h.getLevel().addFreshEntity(arrow);
		h.runBeforeTestEnd(arrow::discard);
		return arrow;
	}

	static void deflection(GameTestHelper h) {
		var player = runner(h);
		Arrow incoming = arrow(h, player, new Vec3(0, 0, 4));
		Arrow frozen = arrow(h, player, new Vec3(0, 0, -4));
		Arrow friendly = arrow(h, player, new Vec3(4, 0, 0));
		Arrow screened = arrow(h, player, new Vec3(-4, 0, 0));
		friendly.setOwner(player);
		EntityFreezeController.claim(frozen, player.getUUID());
		var wall = player.blockPosition().west(2);
		for (int y = 0; y < 3; y++) h.getLevel().setBlockAndUpdate(wall.above(y), Blocks.STONE.defaultBlockState());
		try {
			h.assertTrue(player.hasLineOfSight(incoming) && player.hasLineOfSight(friendly)
					&& player.hasLineOfSight(frozen) && !player.hasLineOfSight(screened),
					"Only the stone-screened lane should be occluded before Overdrive");
			h.assertTrue(new SuperSpeedAbility().activate(player, PlayerPowers.get(player)), "Overdrive failed");
			SuperSpeedAbility.tickAll(h.getLevel().getServer());
			h.assertTrue(Math.abs(incoming.getDeltaMovement().x) > .2 && incoming.getDeltaMovement().z < 0,
					"Head-on shot failed to veer clear. Velocity " + incoming.getDeltaMovement());
			h.assertTrue(frozen.getDeltaMovement().z == 2 && friendly.getDeltaMovement().x == -2
					&& screened.getDeltaMovement().x == 2, "Overdrive stole a frozen, owned or occluded arrow");
		} finally {
			EntityFreezeController.release(player.getUUID(), List.of(frozen.getUUID()));
			for (int y = 0; y < 3; y++) h.getLevel().setBlockAndUpdate(wall.above(y), Blocks.AIR.defaultBlockState());
		}
		h.succeed();
	}
}
