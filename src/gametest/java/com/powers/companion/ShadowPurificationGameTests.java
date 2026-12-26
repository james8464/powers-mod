package com.powers.companion;

import com.powers.PowersWeapons;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Purification reaches the owner's inner Shadow, independent of the summoned combat body. */
public final class ShadowPurificationGameTests {
	private static ServerPlayer owner(GameTestHelper helper, int rank) {
		ServerPlayer player = RiteTestPilot.survival(helper);
		player.setNoGravity(true);
		player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 3))), 0, 0);
		player.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(player).setDarknessLevel(player, rank);
		return player;
	}

	@GameTest
	public void onlyAwakenedShadowWithSwordDefeatsPurification(GameTestHelper h) {
		var owner = owner(h, 7);
		var before = ShadowCalloutRuntime.diagnostics();
		try {
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			h.assertFalse(ShadowGuard.resistsPurification(owner), "Sword alone blocked purification");
			h.assertTrue(ShadowCalloutRuntime.diagnostics().equals(before), "A locked Shadow spoke");
			for (int rank = 8; rank <= 10; rank++) {
				PlayerPowers.get(owner).setDarknessLevel(owner, rank);
				h.assertTrue(ShadowGuard.resistsPurification(owner), "Rank " + rank + " needed a summoned body");
			}
			h.assertTrue(PrivateCompanionManager.body(owner.getUUID()).isEmpty()
					&& !PrivateCompanionManager.requested(owner.getUUID()), "Defense created a body or summon request");
			owner.removeTag(SkillSystem.DARKNESS_TAG);
			h.assertFalse(ShadowGuard.resistsPurification(owner), "Past rank protected a purified player");
			owner.addTag(SkillSystem.DARKNESS_TAG);
			TestingOverrides.setUnrestricted(owner.getUUID(), true);
			owner.getInventory().clearContent();
			h.assertFalse(ShadowGuard.resistsPurification(owner), "Testing manufactured a missing sword");
		} finally {
			TestingOverrides.clear(owner.getUUID());
			PrivateCompanionManager.forget(owner);
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void losingBladeWarnsPrivatelyAndRecoveringItBreaksTheRite(GameTestHelper h) {
		var owner = owner(h, 8);
		var id = owner.getUUID();
		var before = ShadowCalloutRuntime.diagnostics();
		try {
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			PrivateCompanionManager.summon(owner);
			PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
			var body = PrivateCompanionManager.body(id).orElseThrow();
			int energy = body.energy();
			h.assertTrue(ShadowGuard.resistsPurification(owner) && !body.revealed(), "Hidden Shadow was exposed");
			PrivateCompanionManager.setVisibility(owner, true);
			h.assertTrue(body.revealed() && ShadowGuard.resistsPurification(owner), "Revealed Shadow lost protection");
			h.assertTrue(body.energy() == energy && PlayerPowers.get(owner).cooldownReadyAt("shadow_guard") <= 0,
					"Purification consumed the ordinary combat guard");
			owner.getInventory().clearContent();
			h.assertFalse(ShadowGuard.resistsPurification(owner), "Removed sword still blocked the rite");
			PrivateCompanionManager.reconcileEligibility(owner);
			for (int i = 0; i < 30; i++) {
				PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
				h.assertFalse(ShadowGuard.resistsPurification(owner), "Disarmed Shadow blocked a strike");
			}
			h.assertTrue(PrivateCompanionManager.body(id).isEmpty(), "A warning resummoned Shadow");
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			h.assertTrue(ShadowGuard.resistsPurification(owner), "Recovering the blade did not protect its owner");
			var after = ShadowCalloutRuntime.diagnostics();
			h.assertTrue(after.privateCallouts() == before.privateCallouts() + 2
					&& after.globalCallouts() == before.globalCallouts(), "A blocked or exposed warning leaked or repeated");
		} finally {
			PrivateCompanionManager.forget(owner);
		}
		h.succeed();
	}
}
