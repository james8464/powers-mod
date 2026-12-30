package com.powers.power.crystals;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreationChamberBlueprintTest {
	@Test
	void chamberIsASmallUniqueAllowlistedServerTemplate() throws java.io.IOException {
		var json = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(
				java.nio.file.Path.of("src/main/resources/data/powers/creation_blueprints/orange_chamber.json")))
				.getAsJsonObject();
		var placements = CreationBlueprintParser.parse("powers:orange_chamber", json).blocks();
		assertTrue(placements.size() <= CreationBlueprintParser.MAX_BLOCKS);
		assertEquals(placements.size(), new HashSet<>(placements.stream()
				.map(CreationBlueprintDefinition.BlockEntry::offset).toList()).size());
		assertTrue(placements.stream().allMatch(placement ->
				CreationBlueprintParser.approvedMaterial(placement.block())));
		var layout = placements.stream().collect(java.util.stream.Collectors.toMap(
				CreationBlueprintDefinition.BlockEntry::offset, entry -> entry.block().toString()));
		assertEquals("minecraft:crafting_table", layout.get(new CreationBlueprintDefinition.Offset(0, 0, 2)));
		assertEquals("minecraft:glowstone", layout.get(new CreationBlueprintDefinition.Offset(0, 2, 0)));
		// Stand in the centre, walk to the workbench or leave through a three-wide doorway.
		for (int x = -1; x <= 1; x++) for (int z = -2; z <= 1; z++) for (int y = 0; y < 2; y++) {
			org.junit.jupiter.api.Assertions.assertFalse(layout.containsKey(new CreationBlueprintDefinition.Offset(x, y, z)));
		}
	}

	@Test
	void redoubtKeepsBothFlanksOpenAtGroundLevel() throws java.io.IOException {
		var path = java.nio.file.Path.of("src/main/resources/data/powers/creation_blueprints/orange_redoubt.json");
		var json = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(path)).getAsJsonObject();
		var blocks = CreationBlueprintParser.parse("powers:orange_redoubt", json).blocks();
		var layout = blocks.stream().collect(java.util.stream.Collectors.toMap(
				CreationBlueprintDefinition.BlockEntry::offset, e -> e.block().getPath()));
		for (var pos : layout.keySet()) {
			assertTrue(Math.abs(pos.x()) <= 3 && pos.z() >= -1 && pos.z() <= 3 && pos.y() >= 0 && pos.y() <= 5);
			if (pos.y() < 2) assertTrue(pos.z() > -1 && (pos.z() >= 2 || Math.abs(pos.x()) == 3));
		}
		for (int x = -1; x <= 1; x++) {
			assertEquals("orange_stained_glass", layout.get(new CreationBlueprintDefinition.Offset(x, 1, 2)));
			assertEquals(x == 0 ? "stone_bricks" : "polished_deepslate",
					layout.get(new CreationBlueprintDefinition.Offset(x, 0, 2)));
		}
	}
}
