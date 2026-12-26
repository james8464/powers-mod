package com.powers.gametest;

import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.ArtifactSelectionState;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.rites.RiteCasting;
import com.powers.spell.CelestialSearchMode;
import com.powers.spell.SpellCastingManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Exercise the held item at first infection, without creative mode or testing overrides. */
public final class ShadowSwordGameTests {
	private static final ArtifactAlignment DARK = ArtifactAlignment.DARKNESS;

	@GameTest
	public void bladeCanEquipAndRebindEveryEntry(GameTestHelper h) {
		var p = wielder(h);
		var entries = ArtifactWeaponManager.actions(DARK);
		h.assertTrue(entries.size() == 73, "Missing a sword route");
		int index = 0;
		for (var entry : entries) {
			String key = entry.definition().key();
			int slot = index++ % 8;
			h.assertTrue(ArtifactWeaponManager.select(p, DARK, key, -1)
					&& ArtifactWeaponManager.selected(p, DARK) == entry, "Wrong selection " + key);
			h.assertTrue(ArtifactSelectionState.bindFavourite(p, DARK, slot, key)
					&& ArtifactSelectionState.favourites(p, DARK).get(slot).equals(key), "Lost binding " + key);
		}
		var bindings = ArtifactSelectionState.favourites(p, DARK);
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		h.assertFalse(ArtifactWeaponManager.select(p, DARK, "rite/rewind", -1), "Accepted absent blade");
		p.setItemInHand(InteractionHand.OFF_HAND, PowersWeapons.weapon("lycanbane").getDefaultInstance());
		h.assertTrue(bindings.equals(ArtifactSelectionState.favourites(p, DARK)), "Re-equipping reset slots");
		h.assertFalse(ArtifactWeaponManager.select(p, DARK, "rite/fireball", -1), "Unknown route");
		h.assertFalse(ArtifactWeaponManager.select(p, ArtifactAlignment.LIGHT, "spell/augury", -1), "Wrong alignment");
		h.succeed();
	}

	@GameTest
	public void bladeSharesChannelCostCooldownAndRiteFollowup(GameTestHelper h) {
		var p = wielder(h);
		var data = PlayerPowers.get(p);
		int start = data.energy();
		try {
			select(h, p, "spell/augury");
			h.assertTrue(cast(p) && SpellCastingManager.isChanneling(p.getUUID()), "No sword ritual");
			h.assertTrue(data.energy() == start - 16, "Ritual payment was not exactly 16");
			long ready = data.cooldownReadyAt("spell:augury");
			h.assertTrue(ready > p.level().getGameTime(), "Grimoire cooldown missing");
			h.assertTrue(data.consumeEnergy(4), "Intervening cast failed");
			select(h, p, "spell/soul_compass");
			SpellCastingManager.tick(p.level().getServer());
			h.assertFalse(SpellCastingManager.isChanneling(p.getUUID()), "Changed spell kept channel");
			h.assertTrue(data.energy() == start - 12 && data.cooldownReadyAt("spell:augury") == ready,
					"Lost interruption refund or cooldown");
			h.assertTrue(SpellCastingManager.holdsLocator(p, CelestialSearchMode.ENTITY, true)
					&& !SpellCastingManager.holdsLocator(p, CelestialSearchMode.WORLD, true)
					&& !SpellCastingManager.holdsLocator(p, CelestialSearchMode.ENTITY, false), "Locator source leaked");
			select(h, p, "spell/augury");
			h.assertFalse(cast(p), "Re-selecting bypassed ritual cooldown");
			select(h, p, "rite/stillstride");
			h.assertTrue(cast(p), "Could not start Stillstride");
			int paid = data.energy();
			h.assertTrue(paid == start - 48 && cast(p) && data.energy() == paid, "Paid twice for the rite");
			p.removeTag(SkillSystem.DARKNESS_TAG);
			h.assertFalse(cast(p), "Uninfected blade remained usable");
		} finally {
			SpellCastingManager.clear(p);
			RiteCasting.clear(p.getUUID());
		}
		h.succeed();
	}

	private static void select(GameTestHelper h, ServerPlayer p, String key) {
		h.assertTrue(ArtifactWeaponManager.select(p, DARK, key, -1), "Selection refused " + key);
	}

	private static boolean cast(ServerPlayer p) {
		return ArtifactWeaponManager.activateSelected(p, DARK) == AbilityActivationService.Result.ACTIVATED;
	}

	private static ServerPlayer wielder(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		var pos = h.absolutePos(new BlockPos(3, 3, 3));
		h.getLevel().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		p.snapTo(Vec3.atBottomCenterOf(pos), 0, 0);
		p.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(p).forceRestoreEnergy();
		p.setItemInHand(InteractionHand.MAIN_HAND, PowersWeapons.weapon("lycanbane").getDefaultInstance());
		return p;
	}
}
