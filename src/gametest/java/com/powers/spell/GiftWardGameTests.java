package com.powers.spell;

import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.state.MagicShieldManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;

/** Actual player aim, opt-out, loss of target, foreign damage and caster alignment. */
@SuppressWarnings("removal")
public final class GiftWardGameTests {
	@GameTest
	public void focusedSanctuaryHonoursAimAndConsent(GameTestHelper helper) {
		var caster = helper.makeMockServerPlayerInLevel();
		var ally = helper.makeMockServerPlayerInLevel();
		var origin = helper.absolutePos(new BlockPos(2, 2, 1));
		caster.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
		ally.setPos(caster.position().add(0, 0, 4));
		caster.setYRot(0);
		caster.setXRot(0);
		var spell = SpellRegistry.defaults().forTexture("book_grimoire_wild").spells().get(2);
		var locked = SpellEffects.acquireTarget(caster, spell);
		helper.assertTrue(ally.getUUID().equals(locked.entityId()), "Did not acquire ally");
		caster.setYRot(180);
		ally.setShiftKeyDown(true);
		helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Ignored opt-out");
		ally.setShiftKeyDown(false);
		ally.setPos(caster.position().add(0, 0, 34));
		helper.assertFalse(SpellEffects.execute(caster, spell, locked), "Lost lock became an area cast");
		ally.setPos(caster.position().add(0, 0, 4));
		var wards = MagicShieldManager.global();
		long tick = helper.getLevel().getServer().getTickCount();
		helper.assertTrue(SpellEffects.execute(caster, spell, locked), "Light gift failed");
		var light = wards.snapshot(ally.getUUID(), tick).orElseThrow();
		helper.assertTrue(!light.dark() && light.sourceOwner().equals(caster.getUUID())
				&& light.integrity() == 40, "Light gift lost provenance");
		wards.remove(ally.getUUID());
		caster.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(caster).setDarknessLevel(caster, 10);
		helper.assertTrue(SpellEffects.execute(caster, spell, locked), "Dark gift failed");
		var dark = wards.snapshot(ally.getUUID(), tick).orElseThrow();
		helper.assertTrue(dark.dark() && dark.integrity() == 320 && !dark.reflective(),
				"Gift inherited wrong rank or traits");
		helper.assertFalse(wards.active(caster.getUUID(), tick), "Focused cast warded caster");
		wards.remove(ally.getUUID());
		helper.succeed();
	}

	@GameTest
	public void foreignDamageConsumesTheWardBeforeHealth(GameTestHelper helper) {
		var level = helper.getLevel();
		var mob = helper.spawn(net.minecraft.world.entity.EntityTypes.COW, new BlockPos(2, 2, 2));
		var key = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("othermod:untyped"));
		var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key);
		var wards = MagicShieldManager.global();
		wards.raise(mob.getUUID(), 40, Long.MAX_VALUE);
		float initial = mob.getHealth();
		long tick = level.getServer().getTickCount();
		mob.hurtServer(level, new DamageSource(type), 11);
		helper.assertTrue(wards.snapshot(mob.getUUID(), tick).orElseThrow().integrity() == 29,
				"Unattributed foreign damage did not debit exact integrity");
		var attacker = helper.spawn(net.minecraft.world.entity.EntityTypes.HUSK, new BlockPos(1, 2, 2));
		mob.hurtServer(level, new DamageSource(type, attacker, attacker), 500);
		helper.assertTrue(initial == mob.getHealth() && !wards.active(mob.getUUID(), tick),
				"Foreign mob overkill escaped the breaking hit");
		mob.hurtServer(level, new DamageSource(type), 2);
		helper.assertTrue(initial > mob.getHealth(), "Ward kept blocking after break");
		helper.succeed();
	}
}
