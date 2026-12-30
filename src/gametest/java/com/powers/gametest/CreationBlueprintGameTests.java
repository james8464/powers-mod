package com.powers.gametest;

import com.powers.power.crystals.CreationBlueprintReloadListener;
import com.powers.power.crystals.CreationBlueprintDefinition;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.resources.Identifier;
import java.util.List;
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
	@GameTest(maxTicks = 40, padding = 128)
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
			// A rotated bridge extends 15 blocks from its casting point. Keep neighbouring plans disjoint.
			BlockPos origin = helper.absolutePos(new BlockPos((index % 3) * 34 + 16, 30, (index / 3) * 34 + 16));
			for (int i = 0; i < 8; i++) {
				boolean dark = i >= 4;
				player.setYRot((i % 4) * 90);
				var rotation = Rotation.values()[i % 4];
				var site = origin.above(i * 20);
				for (var entry : plan.blocks()) {
					var offset = entry.offset();
					var pos = site.offset(new BlockPos(offset.x(), offset.y(), offset.z()).rotate(rotation));
					helper.getLevel().getChunkAt(pos);
				}
				if (plan.id().equals("powers:orange_redoubt")) {
					player.snapTo(Vec3.atBottomCenterOf(site), (i % 4) * 90, 90);
					var blocked = site.offset(new BlockPos(dark ? -3 : 3, 1, -1).rotate(rotation));
					var level = helper.getLevel();
					level.setBlockAndUpdate(blocked, Blocks.STONE.defaultBlockState());
					helper.assertFalse(CreationBlueprintService.place(player, level, site, plan),
							"Allowed a blocked escape lane");
					helper.assertTrue(level.getBlockState(blocked).is(Blocks.STONE)
							&& level.getBlockState(site.above(4)).isAir(), "Partial canopy or damaged terrain");
					level.setBlockAndUpdate(blocked, Blocks.AIR.defaultBlockState());
				}
				helper.assertTrue(com.powers.fx.CastPalette.during(dark,
						() -> CreationBlueprintService.place(player, helper.getLevel(), site, plan)), plan.name() + " " + i);
				if (plan.id().equals("powers:orange_redoubt")) {
					checkRedoubt(helper, player, site, rotation, dark);
				}
				for (var entry : plan.blocks()) {
					var offset = entry.offset();
					var pos = site.offset(new BlockPos(offset.x(), offset.y(), offset.z()).rotate(rotation));
					var state = helper.getLevel().getBlockState(pos);
					helper.assertFalse(state.isAir(), plan.name() + " lost " + entry.block() + " at " + pos);
					if (state.is(Blocks.LADDER) || state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN)) {
						helper.assertTrue(state.canSurvive(helper.getLevel(), pos), plan.name() + " unsupported at " + pos);
					}
					if (state.is(Blocks.LADDER)) {
						var facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
						helper.assertTrue(facing == rotation.rotate(net.minecraft.core.Direction.NORTH), "Ladder facing");
					}
					if (entry.orientation().equals("top")) {
						helper.assertTrue(state.getValue(BlockStateProperties.SLAB_TYPE)
								== net.minecraft.world.level.block.state.properties.SlabType.TOP, "Slab flipped");
					}
					if (entry.block().getPath().equals("orange_concrete")) {
						helper.assertTrue(state.is(Blocks.CONCRETE.pick(dark ? DyeColor.BLACK : DyeColor.ORANGE)),
								"Corruption finish lost");
					}
				}
			}
			index++;
		}
		helper.assertTrue(index >= 9, "Missing authored Orange plans");
		helper.succeed();
	}

	private static void checkRedoubt(GameTestHelper helper, ServerPlayer player, BlockPos site,
			Rotation rotation, boolean dark) {
		var level = helper.getLevel();
		for (int x = -1; x <= 1; x++) {
			var eye = Vec3.atBottomCenterOf(site.offset(new BlockPos(x, 0, 0).rotate(rotation))).add(0, 1.62, 0);
			var from = eye.add(Vec3.atLowerCornerOf(new BlockPos(0, 0, 5).rotate(rotation)));
			var hit = level.clip(new ClipContext(from, eye, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			var pane = site.offset(new BlockPos(x, 1, 2).rotate(rotation));
			helper.assertTrue(hit.getBlockPos().equals(pane) && level.getBlockState(pane)
					.is(Blocks.STAINED_GLASS.pick(dark ? DyeColor.BLACK : DyeColor.ORANGE)),
					"Incoming shot bypassed the observation slit");
			var overhead = level.clip(new ClipContext(eye.add(0, 8, 0), eye,
					ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			helper.assertTrue(overhead.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK,
					"Canopy exposes the centre to plunging fire");
		}
		for (int x = -3; x <= 3; x++) {
			for (int z = -1; z <= (Math.abs(x) > 1 ? -1 : 1); z++) {
				var feet = site.offset(new BlockPos(x, 0, z).rotate(rotation));
				helper.assertTrue(level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),
						"Blocked redoubt exit " + feet);
			}
		}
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
		// Both shipped shelters now have their own plans. Exercise the optional template path explicitly.
		var plains = new CreationBlueprintDefinition("powers:plains", "Plains", List.of(),
				Identifier.parse("minecraft:village/plains/houses/plains_small_house_1"));
		var desert = new CreationBlueprintDefinition("powers:desert", "Desert", List.of(),
				Identifier.parse("minecraft:village/desert/houses/desert_small_house_1"));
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
