package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.abilities.TelekinesisAbility;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.ConsentKind;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Runs catch, steering, resistance and release through the authoritative activation and tick paths. */
public final class TelekinesisGameTests {
	private final TelekinesisAbility ability = new TelekinesisAbility();

	private ServerPlayer pilot(GameTestHelper h, int z) {
		ServerPlayer player = RiteTestPilot.survival(h);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, z))), 0, 0);
		player.setNoGravity(true);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:telekinesis", "powers:flight", "powers:forcefield"));
		data.setConsent(ConsentKind.TELEPORT, true);
		data.forceRestoreEnergy();
		h.runBeforeTestEnd(() -> TelekinesisAbility.clear(player.getUUID()));
		return player;
	}

	private boolean press(ServerPlayer player) {
		return AbilityActivationService.activate(player, ability, ability.id().toString())
				== AbilityActivationService.Result.ACTIVATED;
	}

	@GameTest(padding = 48)
	public void telekinesisSteersOnlyTheChosenMobAndRecastsForFree(GameTestHelper h) {
		var player = pilot(h, 1);
		var stand = h.spawn(EntityTypes.ARMOR_STAND, new BlockPos(3, 3, 4));
		h.assertTrue(ControlResistance.outcome(stand) == ControlResistance.Outcome.IMMUNE,
				"Immobile display ignored control immunity");
		h.assertFalse(press(player), "Grabbed an immobile display");
		stand.discard();
		var target = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 3, 4));
		var bystander = h.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 3, 4));
		target.setNoGravity(true);
		bystander.setNoGravity(true);
		target.setNoAi(true);
		bystander.setNoAi(true);
		h.assertTrue(press(player) && ability.isSelectionAction(player), "Grip failed");
		h.assertTrue(bystander.getDeltaMovement().equals(Vec3.ZERO), "Bystander was pushed");
		player.setXRot(-35);
		h.runAfterDelay(3, () -> {
			h.assertTrue(target.getDeltaMovement().y > 0, "Aiming up did not lift the selected body");
			player.setYRot(-90);
			player.setXRot(0);
			var data = PlayerPowers.get(player);
			int energy = data.energy();
			h.assertTrue(press(player) && !ability.isSelectionAction(player), "Recast during cooldown rejected");
			h.assertTrue(target.getDeltaMovement().x > 1 && data.energy() == energy, "Aim or payment drift on release");
			h.succeed();
		});
	}

	@GameTest(padding = 48)
	public void telekinesisCannotStealAHeldPlayerOrBypassANewWard(GameTestHelper h) {
		var player = pilot(h, 1);
		var other = pilot(h, 2);
		var target = pilot(h, 5);
		other.snapTo(target.position().add(3, 0, 0), 90, 0);
		h.assertTrue(press(player) && ability.isSelectionAction(player), "Player grip failed");
		h.assertFalse(press(other), "Second player stole the grip");
		var shields = MagicShieldManager.global();
		shields.raise(target.getUUID(), 60, Long.MAX_VALUE);
		h.runAfterDelay(3, () -> {
			shields.remove(target.getUUID());
			h.assertFalse(ability.isSelectionAction(player), "Grip persisted through a ward");
			h.assertTrue(target.getDeltaMovement().lengthSqr() < .001, "Ward threw the target");
			h.succeed();
		});
	}

	@GameTest(padding = 48)
	public void telekinesisPausesThenReturnsIncomingArrows(GameTestHelper h) {
		var player = pilot(h, 1);
		var arrow = h.spawn(EntityTypes.ARROW, new BlockPos(3, 4, 5));
		arrow.setDeltaMovement(0, 0, -1.5);
		var pickup = arrow.pickup;
		var pearl = h.spawn(EntityTypes.ENDER_PEARL, new BlockPos(4, 4, 5));
		pearl.setDeltaMovement(0, 0, -.5);
		var diverted = h.spawn(EntityTypes.ARROW, new BlockPos(2, 4, 5));
		diverted.setDeltaMovement(0, 0, -1);
		Vec3 start = arrow.position();
		h.assertTrue(press(player) && TelekinesisAbility.suspended(arrow), "Incoming shot escaped capture");
		h.assertFalse(ProjectileControl.available(arrow), "Another ward could claim an already held arrow");
		h.assertTrue(!ProjectileControl.available(pearl) && !TelekinesisAbility.suspended(pearl)
				&& pearl.isAlive() && pearl.getDeltaMovement().z == -.5, "Utility projectile was disturbed");
		pearl.discard();
		var shooter = h.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 3, 6));
		shooter.setNoAi(true);
		var fireball = new LargeFireball(h.getLevel(), shooter, new Vec3(0, 0, -1), 1);
		fireball.setPos(start.add(1.5, .5, .5));
		fireball.setDeltaMovement(0, 0, -.4);
		h.getLevel().addFreshEntity(fireball);
		h.runAfterDelay(6, () -> {
			h.assertTrue(arrow.isAlive() && arrow.position().distanceToSqr(start) < .0001,
					"Projectile moved before release");
			h.assertTrue(TelekinesisAbility.suspended(fireball) && fireball.getDeltaMovement().equals(Vec3.ZERO),
					"A fireball arriving after activation did not stop");
			h.assertTrue(TelekinesisAbility.suspended(diverted), "Second arrow escaped capture");
			Vec3 redirected = new Vec3(.125, 0, 0);
			diverted.setOwner(shooter);
			diverted.setDeltaMovement(redirected);
			player.setYRot(-45);
			h.assertTrue(press(player) && !TelekinesisAbility.suspended(arrow), "Shot stuck");
			h.assertTrue(arrow.getOwner() == player && arrow.getDeltaMovement().x > 0 && !arrow.isNoGravity(),
					"Return shot retained its shooter, path or suspended gravity");
			h.assertTrue(arrow.pickup == pickup, "Reflection changed arrow pickup permission");
			h.assertTrue(!TelekinesisAbility.suspended(diverted) && diverted.getOwner() == shooter
					&& diverted.getDeltaMovement().equals(redirected), "Recast stole an external deflection");
			h.assertTrue(fireball.getOwner() == player && fireball.getDeltaMovement().x > 0,
					"The fireball did not join the returned volley");
			h.succeed();
		});
	}

	@GameTest(padding = 48)
	public void telekinesisReleasesWhenConsentIsRevoked(GameTestHelper h) {
		var caster = pilot(h, 1);
		var target = pilot(h, 4);
		h.assertTrue(press(caster) && ability.isSelectionAction(caster), "No admitted grip");
		PlayerPowers.get(target).setConsent(ConsentKind.TELEPORT, false);
		h.runAfterDelay(4, () -> {
			h.assertFalse(ability.isSelectionAction(caster), "Lost consent did not release the target");
			h.succeed();
		});
	}
}
