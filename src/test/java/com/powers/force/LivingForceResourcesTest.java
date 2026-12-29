package com.powers.force;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards the containment materials that spreading realm matter must preserve. */
class LivingForceResourcesTest {
	@Test
	void quarantineWindowSupportsVanillaAndOptionalConventionGlass() throws IOException {
		Path path = Path.of(System.getProperty("user.dir"), "src/main/resources/data/powers/tags/block",
				"quarantine_glass.json");
		var tag = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
		assertTrue(!tag.get("replace").getAsBoolean());
		Set<String> glass = new HashSet<>();
		boolean optional = false;
		for (var value : tag.getAsJsonArray("values")) {
			if (value.isJsonPrimitive()) glass.add(value.getAsString());
			else if ("#c:glass_blocks".equals(value.getAsJsonObject().get("id").getAsString()))
				optional = !value.getAsJsonObject().get("required").getAsBoolean();
		}
		assertTrue(optional, "Modded glass tag should be optional");
		assertTrue(glass.contains("minecraft:glass") && glass.contains("minecraft:tinted_glass"));
		for (String dye : "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split(" ")) {
			assertTrue(glass.contains("minecraft:" + dye + "_stained_glass"), "Missing " + dye + " glazing");
		}
	}

	@Test
	void immunityTagContainsAmethystAndMindscapeLandmarks() throws IOException {
		Path path = Path.of(System.getProperty("user.dir"), "src/main/resources/data/powers/tags/block",
				"living_force_immune.json");
		JsonArray values = JsonParser.parseString(Files.readString(path))
				.getAsJsonObject().getAsJsonArray("values");
		Set<String> identifiers = new HashSet<>();
		values.forEach(value -> identifiers.add(value.getAsString()));

		for (String required : Set.of("#powers:amethyst", "minecraft:gold_block",
				"minecraft:chiseled_polished_blackstone", "minecraft:crying_obsidian", "minecraft:end_rod",
				"minecraft:soul_lantern", "minecraft:sea_lantern")) {
			assertTrue(identifiers.contains(required), () -> "Missing force immunity: " + required);
		}
	}
}
