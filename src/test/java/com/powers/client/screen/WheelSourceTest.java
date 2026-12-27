package com.powers.client.screen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactAlignment;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class WheelSourceTest {
	private static final Path RESOURCES = Path.of("src/main/resources");
	private static final String SHORT = "screen.powers.wheel.short.";

	@Test
	void changingWeaponsOrSelectingAnotherAbilityInvalidatesTheOldMenu() {
		for (var alignment : ArtifactAlignment.values()) {
			var weapon = WheelSource.weapon(alignment);
			assertTrue(weapon.matchesBlade(alignment, "innate/lightning_strike"));
			for (var other : ArtifactAlignment.values()) {
				assertEquals(alignment == other, weapon.matchesBlade(other, "innate/lightning_strike"));
			}
			for (var action : ArtifactActionCatalogue.forAlignment(alignment)) {
				String key = action.key();
				assertEquals("crystal/creativity_manifestation".equals(key), WheelSource.CREATION.matchesBlade(alignment, key));
				assertEquals("crystal/size_shift".equals(key), WheelSource.SIZE.matchesBlade(alignment, key));
				assertFalse(WheelSource.RAINBOW.matchesBlade(alignment, key));
			}
		}
		assertTrue(WheelSource.PREVIEW.available(null, 0));
	}

	@Test
	void everyBlueprintHasADistinctCompactLabel() throws IOException {
		var language = language();
		var seen = new HashSet<String>();
		try (var plans = Files.newDirectoryStream(RESOURCES.resolve("data/powers/creation_blueprints"), "*.json")) {
			for (Path plan : plans) {
				String key = SHORT + "blueprint.powers." + plan.getFileName().toString().replace(".json", "");
				assertTrue(language.has(key), key);
				String label = language.get(key).getAsString();
				assertTrue(seen.add(label), key);
				assertCompact(label);
			}
		}
		assertFalse(seen.isEmpty());
	}

	@Test
	void allDefaultActionsFitTheCompactWheel() throws IOException {
		var language = language();
		for (var action : ArtifactActionCatalogue.all()) {
			String alias = SHORT + action.abilityId();
			var rite = ArtifactMenuState.rite(action);
			String nameKey = switch (action.category()) {
				case ROUTED_POWER -> "power.powers.";
				case ROUTED_SPELL -> "spell.powers.";
				default -> "ability.powers.";
			} + action.abilityId();
			String full = rite == null ? language.get(nameKey).getAsString() : rite.title;
			assertCompact(language.has(alias) ? language.get(alias).getAsString() : full);
		}
	}

	private static JsonObject language() throws IOException {
		return JsonParser.parseString(Files.readString(RESOURCES.resolve("assets/powers/lang/en_us.json"))).getAsJsonObject();
	}

	private static void assertCompact(String label) {
		// Conservative upper bound for the default font's ASCII letters and spaces.
		int width = label.chars().map(c -> switch (c) {
			case 'i', 'l' -> 3;
			case ' ' -> 4;
			default -> 6;
		}).sum();
		assertTrue(!label.isBlank() && width <= 58, label);
	}
}
