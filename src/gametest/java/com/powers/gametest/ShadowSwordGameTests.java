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
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Exercise the held item at first infection, without creative mode or testing overrides. */
public final class ShadowSwordGameTests {
	private static final ArtifactAlignment DARK = ArtifactAlignment.DARKNESS;

	@GameTest
	public void bladeCanEquipAndRebindEveryEntry(GameTestHelper h) {
		var p = wielder(h);
		var entries = ArtifactWeaponManager.actions(DARK);
		h.assertTrue(entries.size() == 58, "Missing a sword route");
		int index = 0;
		for (var entry : entries) {
			String key = entry.definition().key();
			int slot = index++ % 8;
			if (key.equals("unique/darkness_infusion")) {
				h.assertFalse(ArtifactWeaponManager.select(p, DARK, key, -1), "New infection could convert others");
				h.assertFalse(ArtifactSelectionState.bindFavourite(p, DARK, slot, key), "Bound a locked conversion");
				PlayerPowers.get(p).setDarknessLevel(p, 8);
			}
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
		var light = ArtifactAlignment.LIGHT;
		var other = partisan(h);
		PlayerPowers.get(other).setSkillLevel(other, 10);
		var radiant = ArtifactWeaponManager.actions(light);
		h.assertTrue(radiant.size() == 61, "Missing a Partisan route");
		for (var entry : radiant) {
			String key = entry.definition().key();
			int slot = index++ % 8;
			h.assertTrue(ArtifactWeaponManager.select(other, light, key, -1)
					&& ArtifactWeaponManager.selected(other, light) == entry, "Partisan selection " + key);
			h.assertTrue(ArtifactSelectionState.bindFavourite(other, light, slot, key)
					&& ArtifactSelectionState.favourites(other, light).get(slot).equals(key), "Partisan binding " + key);
		}
		rejectOpposite(h, p, DARK, light);
		rejectOpposite(h, other, light, DARK);
		verifyMelee(h);
		h.succeed();
	}

	private static void rejectOpposite(GameTestHelper h, ServerPlayer player,
			ArtifactAlignment blade, ArtifactAlignment opposite) {
		var original = ArtifactSelectionState.favourites(player, blade);
		TestingOverrides.setUnrestricted(player.getUUID(), true);
		try {
			for (var action : ArtifactWeaponManager.actions(opposite)) {
				String key = action.definition().key();
				if (ArtifactWeaponManager.action(blade, key) != null) continue;
				h.assertFalse(ArtifactWeaponManager.select(player, blade, key, -1)
						|| ArtifactSelectionState.bindFavourite(player, blade, 1, key), "Accepted opposite action " + key);
			}
			h.assertTrue(original.equals(ArtifactSelectionState.favourites(player, blade)), "Rejection overwrote wheel");
		} finally {
			TestingOverrides.clear(player.getUUID());
		}
	}

	private static void verifyMelee(GameTestHelper h) {
		float previous = 0;
		for (int rank : new int[]{0, 1, 5, 10}) {
			var fighter = wielder(h);
			if (rank == 0) fighter.removeTag(SkillSystem.DARKNESS_TAG);
			else PlayerPowers.get(fighter).setDarknessLevel(fighter, rank);
			var target = h.spawn(EntityTypes.IRON_GOLEM, new BlockPos(3, 3, 5));
			float before = target.getHealth();
			fighter.attack(target);
			float damage = before - target.getHealth();
			target.discard();
			h.assertTrue(damage > previous, "Melee damage failed to increase at rank " + rank
					+ " from " + previous + " to " + damage);
			previous = damage;
		}
	}

	@GameTest
	public void conversionRequiresTheMatchingBladeAndRank(GameTestHelper h) {
		for (var alignment : ArtifactAlignment.values()) {
			boolean dark = alignment == DARK;
			var caster = dark ? wielder(h) : RiteTestPilot.survival(h);
			if (!dark) caster.setItemInHand(InteractionHand.MAIN_HAND,
					PowersWeapons.weapon("heavenly_partisan").getDefaultInstance());
			var data = PlayerPowers.get(caster);
			String key = dark ? "unique/darkness_infusion" : "dominion/purification";
			String opposite = dark ? "dominion/purification" : "unique/darkness_infusion";
			for (int rank : new int[]{7, 8, 9, 10}) {
				if (dark) data.setDarknessLevel(caster, rank);
				else data.setSkillLevel(caster, rank);
				h.assertFalse(ArtifactWeaponManager.select(caster, alignment, opposite, -1), "Wrong conversion " + alignment);
				h.assertTrue(ArtifactWeaponManager.select(caster, alignment, key, -1) == (rank >= 8),
						"Wrong selection gate for " + key + " at rank " + rank);
				h.assertTrue(ArtifactSelectionState.bindFavourite(caster, alignment, 3, key) == (rank >= 8),
						"Wrong binding gate for " + key + " at rank " + rank);
			}
			ArtifactWeaponManager.openMenu(caster, alignment);
			var action = ArtifactWeaponManager.selected(caster, alignment);
			h.assertTrue(action == ArtifactWeaponManager.action(alignment, key)
					&& action.ability() instanceof com.powers.power.artifact.ConversionRiteAbility
					&& ArtifactSelectionState.favourites(caster, alignment).get(3).equals(key),
					"Menu refresh changed conversion or wheel slot");
			if (dark) data.setDarknessLevel(caster, 7);
			else data.setSkillLevel(caster, 7);
			h.assertTrue(ArtifactWeaponManager.activateSelected(caster, alignment) == AbilityActivationService.Result.FAILED,
					"Previously equipped rite survived loss of rank");
		}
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
		var light = partisan(h);
		var path = ArtifactAlignment.LIGHT;
		try {
			h.assertTrue(ArtifactWeaponManager.select(light, path, "rite/stillstride", -1)
					&& ArtifactWeaponManager.activateSelected(light, path) == AbilityActivationService.Result.ACTIVATED
					&& ArtifactWeaponManager.activateSelected(light, path) == AbilityActivationService.Result.ACTIVATED,
					"Partisan lost a shared channel");
			h.assertTrue(ArtifactWeaponManager.select(light, path, "spell/augury", -1)
					&& ArtifactWeaponManager.activateSelected(light, path) == AbilityActivationService.Result.ACTIVATED
					&& SpellCastingManager.isChanneling(light.getUUID()), "Partisan could not channel a shared spell");
			light.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			SpellCastingManager.tick(light.level().getServer());
			h.assertFalse(SpellCastingManager.isChanneling(light.getUUID()), "Unequipped Partisan kept channel");
		} finally {
			SpellCastingManager.clear(light);
			RiteCasting.clear(light.getUUID());
		}
		h.succeed();
	}

	private static ServerPlayer partisan(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		PlayerPowers.get(p).setSkillLevel(p, 1);
		PlayerPowers.get(p).forceRestoreEnergy();
		p.setItemInHand(InteractionHand.MAIN_HAND, PowersWeapons.weapon("heavenly_partisan").getDefaultInstance());
		return p;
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
