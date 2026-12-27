package com.powers.entity;

import com.powers.PowersEffects;
import com.powers.power.PowerDamage;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.PowerStatusEffects;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KingdomPostChecks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public final class KingdomDefenderGameTests {
	@GameTest(maxTicks = 40, padding = 24)
	@SuppressWarnings("removal")
	public void kingdomWatchesKeepTheirColoursAndProtectBystanders(GameTestHelper h) {
		KingdomPostChecks.verify(h);
		var level = h.getLevel();
		var visitor = h.makeMockServerPlayerInLevel();
		var trader = h.spawn(EntityTypes.VILLAGER, new BlockPos(4, 2, 3));
		float life = trader.getHealth();
		for (var colour : ColourKingdom.ALL) {
			var guard = h.spawn(PowersEntities.KINGDOM_DEFENDER, new BlockPos(1, 2, 3));
			guard.setKingdom(colour);
			guard.setHomeTo(guard.blockPosition(), 22);
			var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
			guard.saveWithoutId(out);
			var copy = PowersEntities.KINGDOM_DEFENDER.create(level, EntitySpawnReason.LOAD);
			copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
			h.assertTrue(copy.kingdom() == colour && copy.getHomePosition().equals(guard.blockPosition()),
					colour + " lost its watch on reload");
			h.assertFalse(guard.canAttack(visitor) || guard.canAttack(trader) || guard.canAttack(copy),
					colour + " selected a bystander");

			var enemy = h.spawn(EntityTypes.PILLAGER, new BlockPos(7, 2, 3));
			// Naturally rolled leather equipment makes some targets immune to freezing.
			for (var slot : new EquipmentSlot[]{EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD})
				enemy.setItemSlot(slot, ItemStack.EMPTY);
			if (colour == ColourKingdom.BLUE) {
				enemy.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
				CombatCombinations.chill(enemy);
				h.assertFalse(CombatCombinations.chilled(enemy), "Frost passed through leather");
				enemy.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
				h.assertTrue(enemy.canFreeze(), "Unarmoured test target immune to cold");
				var undead = h.spawn(EntityTypes.HUSK, new BlockPos(6, 2, 5));
				CombatCombinations.chill(undead);
				h.assertFalse(CombatCombinations.chilled(undead), "Frost ignored undead immunity");
				undead.discard();
			}
			float initial = enemy.getHealth();
			h.assertTrue(guard.canAttack(enemy), colour + " failed to identify a pillager");
			guard.setTarget(enemy);
			guard.setHealth(22);
			enemy.addEffect(PowerStatusEffects.hidden(PowersEffects.AMETHYST_POISONING, 35, 0, false, true));
			guard.customServerAiStep(level);
			h.assertTrue(guard.shouldCloseIn() && enemy.getHealth() == initial, colour + " shot through amethyst");
			enemy.removeEffect(PowersEffects.AMETHYST_POISONING);
			guard.tickCount += 21;
			guard.customServerAiStep(level);
			h.assertTrue(enemy.getHealth() < initial, colour + " failed to land a hit");
			boolean effect = switch (colour) {
				case RED -> enemy.isOnFire();
				case ORANGE -> enemy.getDeltaMovement().x > .5;
				case YELLOW -> !level.getEntitiesOfClass(LightningBolt.class, enemy.getBoundingBox().inflate(1)).isEmpty();
				case GREEN -> enemy.hasEffect(MobEffects.SLOWNESS) && guard.getHealth() > 22;
				case BLUE -> CombatCombinations.chilled(enemy);
				case INDIGO -> enemy.hasEffect(PowersEffects.AMETHYST_POISONING) && enemy.hasEffect(MobEffects.WEAKNESS);
				case VIOLET -> enemy.hasEffect(MobEffects.LEVITATION);
			};
			h.assertTrue(effect, colour + " lost its signature effect");
			h.assertTrue(life == trader.getHealth() && !trader.isOnFire(), colour + " hit the trader");
			enemy.discard();
			guard.discard();
		}

		var middle = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var guard = PowersEntities.KINGDOM_DEFENDER.create(middle, EntitySpawnReason.EVENT);
		var enemy = EntityTypes.HUSK.create(middle, EntitySpawnReason.EVENT);
		var vendor = EntityTypes.VILLAGER.create(middle, EntitySpawnReason.EVENT);
		var strike = middle.damageSources().mobAttack(guard);
		h.assertFalse(vendor.hurtServer(middle, strike, 8), "The watch broke the truce with residents");
		h.assertFalse(guard.hurtServer(middle, middle.damageSources().playerAttack(visitor), 8),
				"The watch broke the player truce");
		h.assertTrue(enemy.hurtServer(middle, PowerDamage.source(guard), 8),
				"The realm suppressed the guard's magic");
		h.assertFalse(vendor.hurtServer(middle, PowerDamage.source(guard), 8),
				"The watch could use magic against residents");
		h.assertTrue(guard.hurtServer(middle, middle.damageSources().mobAttack(enemy), 8),
				"The watch was invulnerable to a monster");
		h.succeed();
	}
}
