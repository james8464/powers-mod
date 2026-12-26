package com.powers.player;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.MindSessionManager;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import static com.powers.player.PlayerPowerAttachments.DARK_EXPOSURE;
import static com.powers.player.PlayerPowerAttachments.DARK_EXPOSURE_TICK;

/** Real dimensions and player attachments with the save counter seeded near each boundary. */
public final class DarkRealmExposureGameTests {
	private static void enter(GameTestHelper h, ServerPlayer guest) {
		ServerLevel dark = h.getLevel().getServer().getLevel(
				ResourceKey.create(Registries.DIMENSION, PowersMod.id("dark_realm")));
		h.assertTrue(dark != null, "Missing Dark Realm");
		guest.setNoGravity(true);
		guest.teleport(new TeleportTransition(dark, new Vec3(8.5, 110, 8.5), Vec3.ZERO,
				0, 0, TeleportTransition.DO_NOTHING));
		h.assertTrue(guest.level() == dark, "Guest did not reach the realm");
	}

	@GameTest
	public void unmarkedCasterCannotTakeAnotherPlayersDarkness(GameTestHelper h) {
		var guest = RiteTestPilot.survival(h);
		var guide = RiteTestPilot.survival(h);
		guide.addTag(SkillSystem.DARKNESS_TAG);
		guide.setPos(guest.position().add(1, 0, 0));
		TestingOverrides.setEnergyDisabled(guest.getUUID(), true);
		TestingOverrides.setCooldownsDisabled(guest.getUUID(), true);
		try {
			h.assertFalse(CrystalPowerRegistry.tryActivate(guest, PowersItems.DARK_CRYSTAL),
					"The passenger opened the realm using someone else's Darkness");
			h.assertTrue(MindSessionManager.activeFor(guest.getUUID()).isEmpty()
					&& MindSessionManager.activeFor(guide.getUUID()).isEmpty(),
					"Rejected travel left a mind session");
		} finally {
			TestingOverrides.clear(guest.getUUID());
		}
		h.succeed();
	}

	@GameTest
	public void onlyLivingWorldTicksCountAndLeavingResetsTheClock(GameTestHelper h) {
		var guest = RiteTestPilot.survival(h);
		Vec3 home = guest.position();
		enter(h, guest);
		var clock = h.getLevel().getServer().tickRateManager();
		boolean frozen = clock.isFrozen();
		try {
			clock.setFrozen(true);
			DarkRealmExposure.tick(guest);
			h.assertFalse(guest.hasAttached(DARK_EXPOSURE), "A frozen world counted toward infection");
		} finally {
			clock.setFrozen(frozen);
		}
		guest.setGameMode(GameType.SPECTATOR);
		DarkRealmExposure.tick(guest);
		h.assertFalse(guest.hasAttached(DARK_EXPOSURE), "A camera picked up exposure");
		guest.setGameMode(GameType.SURVIVAL);
		DarkRealmExposure.tick(guest);
		DarkRealmExposure.tick(guest);
		h.assertTrue(guest.getAttachedOrElse(DARK_EXPOSURE, 0) == 1, "One tick counted twice");
		guest.teleport(new TeleportTransition(h.getLevel(), home, Vec3.ZERO, 0, 0, TeleportTransition.DO_NOTHING));
		DarkRealmExposure.tick(guest);
		h.assertTrue(!guest.hasAttached(DARK_EXPOSURE) && !guest.hasAttached(DARK_EXPOSURE_TICK),
				"Leaving the realm should end a live stay");
		h.succeed();
	}

	@GameTest
	public void savedExposureResumesOnlyInsideTheDarkRealm(GameTestHelper h) {
		var guest = RiteTestPilot.survival(h);
		// A disconnect returns the player's mind home. Only the persisted counter survives.
		guest.setAttached(DARK_EXPOSURE, 47_999);
		DarkRealmExposure.tick(guest);
		h.assertTrue(guest.getAttachedOrElse(DARK_EXPOSURE, 0) == 47_999,
				"A forced recall either erased progress or counted time outside");
		enter(h, guest);
		DarkRealmExposure.tick(guest);
		h.assertTrue(guest.getAttachedOrElse(DARK_EXPOSURE, 0) == 48_000
				&& !SkillSystem.hasDarknessTag(guest), "Day two should warn without infecting");
		DarkRealmExposure.reset(guest);
		h.assertFalse(guest.hasAttached(DARK_EXPOSURE), "Cleansing retained old exposure");
		h.succeed();
	}

	@GameTest
	public void darknessTakesRootOnTheThirdFullDay(GameTestHelper h) {
		var guest = RiteTestPilot.survival(h);
		enter(h, guest);
		guest.setAttached(DARK_EXPOSURE, 71_998);
		DarkRealmExposure.tick(guest);
		h.assertTrue(!SkillSystem.hasDarknessTag(guest) && guest.getAttachedOrElse(DARK_EXPOSURE, 0) == 71_999,
				"Darkness took root early");
		h.runAfterDelay(3, () -> {
			h.assertTrue(SkillSystem.hasDarknessTag(guest) && PlayerPowers.get(guest).darknessLevel() >= 1,
					"The regular player tick failed to infect a guest on day three");
			h.assertTrue(!guest.hasAttached(DARK_EXPOSURE) && !guest.hasAttached(DARK_EXPOSURE_TICK),
					"Conversion left stale exposure");
			h.succeed();
		});
	}
}
