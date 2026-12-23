package com.powers.gametest;

import com.powers.realm.RealmLandmarkTemplates;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/** Checks the packaged NBT through Minecraft's own template reader. */
public final class RealmTemplateGameTests {
	@GameTest
	public void everyRealmLandmarkPieceHasVolume(GameTestHelper helper) {
		var templates = helper.getLevel().getStructureTemplateManager();
		var settings = new StructurePlaceSettings();
		int count = 0;
		for (String alignment : java.util.List.of("light", "dark")) {
			for (int index = 1; index <= 6; index++) {
				var pieces = RealmLandmarkTemplates.pieces(alignment + "_memory_" + index);
				helper.assertFalse(pieces.isEmpty(), "Missing landmark " + alignment + index);
				int chests = 0;
				for (var piece : pieces) {
					var template = templates.get(piece.template()).orElseThrow();
					var size = template.getSize();
					helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, Blocks.AIR).isEmpty(),
							"Landmark palette resolved to air in " + piece.template());
					chests += template.filterBlocks(BlockPos.ZERO, settings, Blocks.CHEST).size();
					helper.assertTrue(size.getX() > 0 && size.getY() > 0 && size.getZ() > 0
							&& size.getX() * size.getY() * size.getZ() >= piece.blocks(),
							"Invalid template volume for " + piece.template());
					count++;
				}
				helper.assertTrue(chests == 1, "Missing or duplicate chest in " + alignment + index);
			}
		}
		helper.assertTrue(count == 116, "Expected all 116 landmark pieces");
		helper.succeed();
	}
}
