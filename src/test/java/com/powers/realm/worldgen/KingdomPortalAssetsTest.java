package com.powers.realm.worldgen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KingdomPortalAssetsTest {
	private static final Path ASSETS = Path.of("src/main/resources/assets/powers");
	private static final List<String> COLOURS = List.of("red", "orange", "yellow", "green", "blue", "indigo", "violet", "white");

	@Test
	void bothAxesResolveTheRightColourAndBothCurrentsStaySeamless() throws IOException {
		var variants = read("blockstates/kingdom_portal.json").getAsJsonObject("variants");
		assertEquals(16, variants.size());
		for (int hue = 0; hue < COLOURS.size(); hue++) {
			String name = "kingdom_portal_" + COLOURS.get(hue);
			for (var axis : List.of("x", "z")) {
				var choices = variants.getAsJsonArray("axis=" + axis + ",hue=" + hue);
				assertEquals(2, choices.size());
				for (int i = 0; i < 2; i++) {
					var entry = choices.get(i).getAsJsonObject();
					assertEquals("powers:block/" + name + (i == 0 ? "_ebb" : "_flood"), entry.get("model").getAsString());
					assertEquals(axis.equals("x") ? 0 : 90, entry.has("y") ? entry.get("y").getAsInt() : 0);
				}
			}
			var ebb = current(name + "_ebb");
			var flood = current(name + "_flood");
			int differences = 0;
			for (int y = 0; y < ebb.getHeight(); y++) for (int x = 0; x < 16; x++) {
				int a = ebb.getRGB(x, y), b = flood.getRGB(x, y);
				assertTrue((a >>> 24) > 0 && (b >>> 24) > 0, name);
				if (x == 0 || x == 15 || y % 16 == 0 || y % 16 == 15) assertEquals(a, b, name);
				if (a != b) differences++;
			}
			assertTrue(differences > 0, name);
		}
	}

	private static BufferedImage current(String name) throws IOException {
		var model = read("models/block/" + name + ".json");
		assertEquals("powers:block/kingdom_portal", model.get("parent").getAsString());
		assertEquals("powers:block/" + name, model.getAsJsonObject("textures").get("field").getAsString());
		String path = "textures/block/" + name + ".png";
		assertEquals(1, read(path + ".mcmeta").getAsJsonObject("animation").get("frametime").getAsInt());
		var image = ImageIO.read(ASSETS.resolve(path).toFile());
		assertEquals(16, image.getWidth());
		assertEquals(64 * 16, image.getHeight());
		return image;
	}

	private static JsonObject read(String file) throws IOException {
		return JsonParser.parseString(Files.readString(ASSETS.resolve(file))).getAsJsonObject();
	}
}
