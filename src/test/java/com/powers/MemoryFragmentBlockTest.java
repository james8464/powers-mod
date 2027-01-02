package com.powers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemoryFragmentBlockTest {
	private static final Path ASSETS = Path.of("src/main/resources/assets/powers");

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void everyFacingHasOneModelAndTheReflectionKeepsItsYaw() throws IOException {
		var models = read("blockstates/memory_fragment").getAsJsonObject("variants");
		for (var piece : MemoryFragmentBlock.Piece.values()) {
			for (var face : List.of("north", "east", "south", "west")) {
				int yaw = -1;
				for (var reflected : List.of(false, true)) {
					String key = "piece=" + piece.getSerializedName() + ",reflected=" + reflected;
					String facing = "facing=" + face + "," + key;
					assertTrue(models.has(key) ^ models.has(facing), facing);
					var model = models.getAsJsonObject(models.has(key) ? key : facing);
					int rotation = model.has("y") ? model.get("y").getAsInt() : 0;
					if (reflected) assertEquals(yaw, rotation);
					yaw = rotation;
					String id = model.get("model").getAsString();
					if (id.startsWith("powers:")) read("models/" + id.substring(7));
				}
			}
		}
	}

	@Test
	void gravelAndBirchKeepTheirMaterialsInBothHalvesOfTheSea() throws IOException {
		var models = read("blockstates/memory_fragment").getAsJsonObject("variants");
		assertEquals(Blocks.ANDESITE, MemoryFragmentBlock.Piece.of(Blocks.GRAVEL).placeholder);
		assertEquals(Blocks.BIRCH_PLANKS, MemoryFragmentBlock.Piece.of(Blocks.BIRCH_PLANKS).placeholder);
		for (var block : List.of(Blocks.GRAVEL, Blocks.BIRCH_PLANKS)) {
			var name = MemoryFragmentBlock.Piece.of(block).getSerializedName();
			var key = "piece=" + name + ",reflected=";
			String material = block == Blocks.GRAVEL ? "minecraft:block/gravel" : "minecraft:block/birch_planks";
			assertEquals(material, models.getAsJsonObject(key + "false").get("model").getAsString());
			String echo = models.getAsJsonObject(key + "true").get("model").getAsString();
			var reflected = read("models/" + echo.substring("powers:".length()));
			assertEquals("powers:block/memory_inverted", reflected.get("parent").getAsString());
			assertEquals(material, reflected.getAsJsonObject("textures").get("side").getAsString());
		}
	}

	@Test
	void customShapesFlipVerticallyWithoutSwappingEastAndWest() throws IOException {
		for (String name : List.of("head", "foot", "chest", "grass")) {
			String file = "models/block/memory_" + name;
			var above = read(file).getAsJsonArray("elements");
			var below = read(file + "_echo").getAsJsonArray("elements");
			assertEquals(above.size(), below.size());
			for (int i = 0; i < above.size(); i++) {
				for (String bound : List.of("from", "to")) {
					var box = above.get(i).getAsJsonObject().getAsJsonArray(bound);
					var echo = below.get(i).getAsJsonObject();
					var vertical = echo.getAsJsonArray(bound.equals("from") ? "to" : "from");
					assertEquals(16, box.get(1).getAsInt() + vertical.get(1).getAsInt());
					for (int axis : new int[]{0,2}) assertEquals(box.get(axis),echo.getAsJsonArray(bound).get(axis));
				}
			}
		}
	}

	@Test
	void theFurnaceFrontKeepsItsHeadingWhileTheFloorInvertsTheTexture() throws IOException {
		var variants = read("blockstates/memory_fragment").getAsJsonObject("variants");
		var yaw = List.of("north", "east", "south", "west");
		for (int i = 0; i < yaw.size(); i++) {
			var key = "facing=" + yaw.get(i) + ",piece=furnace,reflected=";
			var top = variants.getAsJsonObject(key + "false");
			assertEquals("minecraft:block/furnace", top.get("model").getAsString());
			assertEquals(90 * i, top.has("y") ? top.get("y").getAsInt() : 0);
			assertEquals("powers:block/memory_furnace_echo", variants.getAsJsonObject(key + "true").get("model").getAsString());
		}
		var echo = read("models/block/memory_furnace_echo");
		assertEquals("powers:block/memory_inverted", echo.get("parent").getAsString());
		assertEquals("minecraft:block/furnace_front", echo.getAsJsonObject("textures").get("north").getAsString());
		var faces = read("models/block/memory_inverted").getAsJsonArray("elements").get(0).getAsJsonObject()
				.getAsJsonObject("faces");
		assertEquals("#bottom", faces.getAsJsonObject("up").get("texture").getAsString());
		assertEquals("#top", faces.getAsJsonObject("down").get("texture").getAsString());
		for (String face : yaw) {
			assertEquals("#" + face, faces.getAsJsonObject(face).get("texture").getAsString());
			assertEquals(JsonParser.parseString("[0,16,16,0]"), faces.getAsJsonObject(face).get("uv"));
		}
	}

	@Test
	void mirrorIsOneTranslucentFaceWithoutGridLines() throws IOException {
		var model = read("models/block/still_mirror");
		assertFalse(model.get("ambientocclusion").getAsBoolean());
		var faces = model.getAsJsonArray("elements").get(0).getAsJsonObject().getAsJsonObject("faces");
		assertEquals(1, faces.size());
		assertTrue(faces.has("up"));
		var image = ImageIO.read(ASSETS.resolve("textures/block/still_mirror.png").toFile());
		int size = image.getWidth();
		assertEquals(size, image.getHeight());
		for (int x = 0; x < size; x++) {
			assertEquals(image.getRGB(x,0), image.getRGB(x,size-1));
			assertEquals(image.getRGB(0,x), image.getRGB(size-1,x));
			for (int y = 0; y < size; y++) {
				int opacity = image.getRGB(x,y) >>> 24;
				assertTrue(opacity > 0 && opacity < 160);
			}
		}
	}

	private static JsonObject read(String file) throws IOException {
		return JsonParser.parseString(Files.readString(ASSETS.resolve(file + ".json"))).getAsJsonObject();
	}
}
