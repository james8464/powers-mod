package com.powers.gametest;

import com.powers.ImportedPackItems;
import com.powers.PowersWeapons;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.power.abilities.GravityDisplacementAbility;
import com.powers.power.abilities.GravityDisplacementRules;
import com.powers.power.artifact.ArtifactChainManager;
import com.powers.protection.ConsentKind;
import com.powers.protection.ConsentOverrideRules;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Recurring pulls must respect consent without turning a one-off Jewel override into a per-tick charge. */
public final class SustainedMovementGameTests {
	private static ServerPlayer player(GameTestHelper h, int z) {
		var player = RiteTestPilot.survival(h);
		player.setNoGravity(true);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 2, z))), 0, 0);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:gravity_displacement", "powers:lightning_strike", "powers:fireball"));
		data.setConsent(ConsentKind.TELEPORT, false);
		data.forceRestoreEnergy();
		return player;
	}

	private static ServerPlayer caster(GameTestHelper h) {
		var caster = player(h, 1);
		caster.getInventory().setItem(0, PowersWeapons.weapon("heavenly_partisan").getDefaultInstance());
		caster.getInventory().setItem(7, ImportedPackItems.item("imported_artifact_emperyeanjewel").getDefaultInstance());
		return caster;
	}

	@GameTest(padding = 32)
	public void chainPaysOnceAndReleasesWhenTheJewelIsLost(GameTestHelper h) {
		var caster = caster(h);
		var target = player(h, 5);
		var data = PlayerPowers.get(caster);
		var server = h.getLevel().getServer();
		int expected = data.energy() - ConsentOverrideRules.OVERRIDE_ENERGY_SURCHARGE;
		h.assertTrue(ArtifactChainManager.bind(caster, target, ArtifactAlignment.LIGHT)
				&& data.energy() == expected, "Missing initial chain admission fee");
		h.runAfterDelay(4, () -> {
			try {
				target.setDeltaMovement(Vec3.ZERO);
				ArtifactChainManager.tick(server);
				h.assertTrue(data.energy() >= expected && target.getDeltaMovement().z < 0,
						"Chain charged again or dropped its paid target");
				caster.getInventory().setItem(7, ItemStack.EMPTY);
				target.setDeltaMovement(Vec3.ZERO);
				ArtifactChainManager.tick(server);
				h.assertTrue(target.getDeltaMovement().equals(Vec3.ZERO), "Chain continued without its Jewel");
			} finally {
				ArtifactChainManager.forget(caster.getUUID());
			}
			h.succeed();
		});
	}

	@GameTest(padding = 32)
	public void gravityPaysOnceAndHonoursWithdrawnConsent(GameTestHelper h) {
		var caster = caster(h);
		var target = player(h, 4);
		var willing = player(h, 6);
		PlayerPowers.get(willing).setConsent(ConsentKind.TELEPORT, true);
		var data = PlayerPowers.get(caster);
		int expected = data.energy() - ConsentOverrideRules.OVERRIDE_ENERGY_SURCHARGE;
		h.assertTrue(new GravityDisplacementAbility().activate(caster, data) && data.energy() == expected,
				"Initial field should charge only for the unwilling target");
		PlayerPowers.get(willing).setConsent(ConsentKind.TELEPORT, false);
		h.runAfterDelay(5, () -> {
			var field = GravityDisplacementAbility.snapshots().stream().filter(f -> f.owner().equals(caster.getUUID()))
					.findFirst().orElseThrow();
			h.assertTrue(data.energy() >= expected && !field.stableResistance().containsKey(target.getUUID())
					&& field.stableResistance().get(willing.getUUID()) == GravityDisplacementRules.CaptureDecision.PROTECTED,
					"Gravity repurchased consent or ignored revocation");
			caster.getInventory().setItem(7, ItemStack.EMPTY);
		});
		h.runAfterDelay(9, () -> {
			try {
				h.assertTrue(GravityDisplacementAbility.snapshots().stream().anyMatch(f -> f.owner().equals(caster.getUUID())
						&& f.stableResistance().get(target.getUUID()) == GravityDisplacementRules.CaptureDecision.PROTECTED),
						"Gravity retained permission without the Jewel");
			} finally {
				GravityDisplacementAbility.clear(h.getLevel().getServer(), caster.getUUID());
			}
			h.succeed();
		});
	}
}
