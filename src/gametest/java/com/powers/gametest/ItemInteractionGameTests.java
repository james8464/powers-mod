package com.powers.gametest;

import com.powers.ImportedItemRules;
import com.powers.PowersMod;
import com.powers.PowersWeapons;
import com.powers.item.RuneItem;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

/** A real Survival hand, a fresh target per strike and explicit outcome checks for consumables. */
public final class ItemInteractionGameTests {
	private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

	@GameTest(maxTicks = 900)
	@SuppressWarnings("removal")
	public void everyItemEntersItsLiveInteractionPath(GameTestHelper helper) {
		var tester = survivalPlayer(helper);
		var ids = BuiltInRegistries.ITEM.keySet().stream()
				.filter(id -> id.getNamespace().equals("powers")).sorted()
				// Portals also move nearby bystanders. Run crystal casts after arena checks.
				.sorted(java.util.Comparator.comparing(id -> id.getPath().endsWith("_crystal"))).toList();
		helper.assertTrue(ids.size() == 260, "Unexpected item inventory: " + ids.size());
		var failures = new ArrayList<String>();
		for (int index = 0; index < ids.size(); index++) {
			Identifier id = ids.get(index);
			helper.runAfterDelay(1 + index * 2, () -> {
				var stack = BuiltInRegistries.ITEM.getValue(id).getDefaultInstance();
				// Realm travel and mind/body separation can complete asynchronously. Never
				// reuse one of these casters for another interaction in the Overworld.
				var player = id.getPath().endsWith("_crystal") ? survivalPlayer(helper) : tester;
				helper.assertTrue(player.level() == helper.getLevel(), "Wrong dimension for " + id);
				player.setItemInHand(HAND, stack);
				helper.assertTrue(!stack.isEmpty() && player.getMainHandItem().is(stack.getItem()),
						"Could not equip " + id);
				String result = exercise(helper, player, stack, id.getPath());
				PowersMod.LOGGER.info("ITEM_PROBE {} {}", id, result);
				if (result.startsWith("failed")) failures.add(id + " " + result);
				player.stopUsingItem();
				player.setShiftKeyDown(false);
				player.setItemInHand(HAND, ItemStack.EMPTY);
			});
		}
		helper.runAfterDelay(ids.size() * 2 + 1, () -> {
			helper.assertTrue(failures.isEmpty(), "Item outcomes: " + failures);
			helper.succeed();
		});
	}

	@SuppressWarnings("removal")
	private static ServerPlayer survivalPlayer(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setNoGravity(true);
		player.snapTo(Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 3, 2))));
		return player;
	}

	private static String exercise(GameTestHelper helper, ServerPlayer player, ItemStack stack, String path) {
		var level = helper.getLevel();
		var item = stack.getItem();
		if (PowersWeapons.allWeaponIds().contains(path)) {
			var target = helper.spawn(EntityTypes.COW, new BlockPos(2, 3, 4));
			float health = target.getHealth();
			player.attack(target);
			boolean hit = target.getHealth() < health;
			target.discard();
			return hit ? "hit" : "failed hit";
		}
		if (stack.has(DataComponents.CONSUMABLE)) {
			player.setHealth(player.getMaxHealth());
			player.getFoodData().setFoodLevel(5);
			player.addTag(SkillSystem.DARKNESS_TAG);
			if (path.endsWith("_woodheart")) player.removeTag(SkillSystem.DARKNESS_TAG);
			boolean food = stack.has(DataComponents.FOOD);
			boolean started = stack.use(level, player, HAND).consumesAction();
			if (started) stack.finishUsingItem(level, player);
			player.removeTag(SkillSystem.DARKNESS_TAG);
			player.removeAllEffects();
			if (!started || !stack.isEmpty()) return "failed consumption";
			if (food && player.getFoodData().getFoodLevel() <= 5) {
				return "failed nutrition";
			}
			return "consumed";
		}
		if (item instanceof RuneItem rune) {
			var data = PlayerPowers.get(player);
			data.transferEnergyBalance(1);
			int expected = Math.min(data.energyCapacity(), 1 + rune.energy());
			stack.use(level, player, HAND);
			return stack.isEmpty() && data.energy() == expected ? "recharged" : "failed recharge";
		}
		if (item instanceof BlockItem || item instanceof SpawnEggItem) {
			// Earlier consumables and casts can move the player out of interaction range.
			var floor = helper.absolutePos(new BlockPos(4, 2, 4));
			player.snapTo(Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 3, 2))));
			player.setDeltaMovement(Vec3.ZERO);
			level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
			var hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
			boolean used = stack.useOn(new UseOnContext(player, HAND, hit)).consumesAction();
			if (item instanceof BlockItem block) {
				boolean placed = level.getBlockState(floor.above()).is(block.getBlock());
				level.setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
				return used && placed ? "placed" : "failed placement " + used + " " + placed + " " + player.isAlive();
			}
			var spawned = level.getEntities(player, new net.minecraft.world.phys.AABB(floor.above()).inflate(2),
					entity -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath()
							.equals(path.replace("_spawn_egg", "")));
			spawned.forEach(net.minecraft.world.entity.Entity::discard);
			return used && spawned.size() == 1 ? "spawned" : "failed spawn " + used + " " + spawned.size() + " " + player.isAlive();
		}
		player.setShiftKeyDown(true);
		var result = stack.use(level, player, HAND);
		if (path.equals("imported_artifact_blackpearl")) {
			return ImportedItemRules.isHiddenCompatibilityItem(path)
					&& result == net.minecraft.world.InteractionResult.PASS && stack.getCount() == 1
					? "retired, preserved" : "failed retired item contract";
		}
		if (result.consumesAction()) return "use accepted";
		boolean legacy = path.equals("infected_rainbow_crystal")
				|| path.equals("imported_device_miniportal_active")
				|| path.equals("imported_artifact_trilobitefossil")
				|| path.equals("imported_artifact_runestone_back")
				|| path.matches("imported_artifact_runestone_overlay_([0-9]|10)");
		return legacy && result == net.minecraft.world.InteractionResult.PASS ? "pass-through" : "failed use";
	}
}
