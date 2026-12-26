package com.powers.gametest;

import com.powers.power.crystals.CreationBlueprintReloadListener;
import com.powers.power.crystals.CreationBlueprintService;
import com.powers.player.CreationBlueprintSelectionStore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.DyeColor;

/** Live-world proof that creation blueprints reject partial placement. */
public final class CreationBlueprintGameTests {
	@GameTest(maxTicks = 40, padding = 100)
	@SuppressWarnings("removal")
	public void everyWorkshopDesignBuildsFromAValidatedKey(GameTestHelper helper) {
		var registry = CreationBlueprintReloadListener.registry();
		var player = helper.makeMockServerPlayerInLevel();
		player.setYRot(0.0F);
		helper.assertFalse(CreationBlueprintSelectionStore.select(player, registry.ids(), "bad:plan"),
				"Unknown plan was persisted");
		int index = 0;
		for (var plan : registry.definitions()) {
			if (plan.isVanillaTemplate()) continue;
			helper.assertTrue(CreationBlueprintSelectionStore.select(player, registry.ids(), plan.id()),
					"Known plan was not selected: " + plan.name());
			BlockPos origin = helper.absolutePos(new BlockPos((index % 3) * 20 + 8, 30, (index / 3) * 25 + 8));
			for (var entry : plan.blocks()) {
				var offset = entry.offset();
				helper.getLevel().getChunkAt(origin.offset(offset.x(), offset.y(), offset.z()));
			}
			boolean dark = (index++ & 1) != 0;
			helper.assertTrue(com.powers.fx.CastPalette.during(dark,
					() -> CreationBlueprintService.place(player, helper.getLevel(), origin, plan)), plan.name());
			for (var entry : plan.blocks()) {
				var offset = entry.offset();
				var pos = origin.offset(offset.x(), offset.y(), offset.z());
				helper.assertFalse(helper.getLevel().getBlockState(pos).isAir(),
						plan.name() + " lost " + entry.block() + " at " + pos);
			}
		}
		helper.assertTrue(index >= 6, "Missing authored Orange plans");
		helper.succeed();
	}

	@GameTest(maxTicks = 20, padding = 64)
	@SuppressWarnings("removal")
	public void creationBlueprintPreflightIsAtomic(GameTestHelper helper) {
		var registry = CreationBlueprintReloadListener.registry();
		var blueprint = registry.findOrFirst("powers:orange_chamber");
		helper.assertTrue(blueprint != null, "Datapack creation blueprint was not published");
		var player = helper.makeMockServerPlayerInLevel();
		helper.assertTrue(CreationBlueprintSelectionStore.selected(player, registry.ids())
				.equals("powers:orange_chamber"), "Legacy/default selection did not reconcile to the chamber");
		String advanced = CreationBlueprintSelectionStore.advance(player, registry.ids());
		helper.assertTrue(CreationBlueprintSelectionStore.selected(player, registry.ids()).equals(advanced),
				"Stable blueprint key was not retained on the player attachment");
		// Leave the test chamber walls clear of the atelier's extended roof and buttresses.
		BlockPos origin = helper.absolutePos(new BlockPos(4, 18, 4));
		for (int x : new int[]{-4, 4}) for (int z : new int[]{-4, 4}) {
			helper.getLevel().getChunkAt(origin.offset(x, 0, z));
		}
		BlockPos blocked = origin.offset(-2, 0, -2);
		BlockPos untouched = origin.offset(2, 0, 2);
		helper.getLevel().setBlock(blocked, Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_ALL);

		helper.assertFalse(CreationBlueprintService.place(player, helper.getLevel(), origin, blueprint),
				"A blocked target did not reject the complete blueprint");
		helper.assertTrue(helper.getLevel().getBlockState(untouched).isAir(),
				"Atomic preflight allowed a partial write");

		helper.getLevel().setBlock(blocked, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		player.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(blocked), 90, 0);
		helper.assertFalse(CreationBlueprintService.place(player, helper.getLevel(), origin, blueprint),
				"Creation tried to build a post inside the caster");
		helper.assertTrue(helper.getLevel().getBlockState(untouched).isAir(), "Blocked body caused a partial write");
		player.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin), 90, 0);
		helper.assertTrue(CreationBlueprintService.place(player, helper.getLevel(), origin, blueprint),
				"A clear validated blueprint was not placed");
		helper.assertTrue(helper.getLevel().getBlockState(blocked).is(Blocks.CONCRETE.pick(DyeColor.ORANGE)),
				"Validated frame material was not placed");
		helper.assertTrue(helper.getLevel().getBlockState(origin.above(2)).is(Blocks.GLOWSTONE),
				"Validated light material was not placed");

		helper.assertTrue(helper.getLevel().getBlockState(origin.west(2)).is(Blocks.CRAFTING_TABLE)
				&& helper.getLevel().getBlockState(origin.east(2)).isAir()
				&& helper.getLevel().getBlockState(origin.above()).isAir(),
				"Workshop did not face caster or obstructed its aisle");

		// The shelters extend beyond the structure's loaded footprint. Preload
		// every chunk intersecting each 16x16 inspection area before counting.
		for (int base : new int[]{16, 36}) {
			for (int x : new int[]{base, base + 15}) {
				for (int z : new int[]{4, 19}) {
					helper.getLevel().getChunkAt(helper.absolutePos(new BlockPos(x, 3, z)));
				}
			}
		}
		int entitiesBefore = entityCount(helper);
		var plains = registry.findOrFirst("powers:plains_shelter");
		var desert = registry.findOrFirst("powers:desert_shelter");
		helper.assertTrue(plains != null && desert != null, "Approved vanilla templates were not published");
		helper.assertTrue(CreationBlueprintService.place(player, helper.getLevel(),
				helper.absolutePos(new BlockPos(16, 3, 4)), plains),
				"Approved plains template failed its live bounded placement path");
		helper.assertTrue(CreationBlueprintService.place(player, helper.getLevel(),
				helper.absolutePos(new BlockPos(36, 3, 4)), desert),
				"Approved desert template failed its live bounded placement path");
		assertLootMetadataStripped(helper, new BlockPos(16, 3, 4));
		assertLootMetadataStripped(helper, new BlockPos(36, 3, 4));
		int entitiesAfter = entityCount(helper);
		helper.assertTrue(entitiesAfter == entitiesBefore,
				"Vanilla template placement copied source entities");
		helper.succeed();
	}

	private static int entityCount(GameTestHelper helper) {
		int count = 0;
		for (var ignored : helper.getLevel().getAllEntities()) count++;
		return count;
	}

	private static void assertLootMetadataStripped(GameTestHelper helper, BlockPos relativeOrigin) {
		BlockPos origin = helper.absolutePos(relativeOrigin);
		for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
			var blockEntity = helper.getLevel().getBlockEntity(origin.offset(x, y, z));
			if (blockEntity == null) continue;
			var tag = blockEntity.saveWithoutMetadata(helper.getLevel().registryAccess());
			helper.assertFalse(tag.keySet().stream()
					.anyMatch(key -> key.toLowerCase(java.util.Locale.ROOT).contains("loot")),
					"Vanilla template copied loot metadata at " + blockEntity.getBlockPos());
		}
	}
}
