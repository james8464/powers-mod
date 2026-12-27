package com.powers.client;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KingdomDefenderRendererTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void successiveWatchesSelectDistinctPackSkinsWithTransparentOverlays() throws IOException {
		var state = new KingdomDefenderRenderer.State();
		var paths = new HashSet<String>();
		for (var kingdom : ColourKingdom.ALL) {
			state.kingdom = kingdom;
			var skin = state.skin();
			assertEquals("powers", skin.getNamespace());
			assertEquals("textures/entity/watch/" + kingdom.id() + ".png", skin.getPath());
			assertTrue(paths.add(skin.getPath()));
			var image = ImageIO.read(Path.of("src/main/resources/assets/powers", skin.getPath()).toFile());
			assertNotNull(image);
			assertEquals(64, image.getWidth());
			assertEquals(64, image.getHeight());
			assertTrue(image.getColorModel().hasAlpha(), kingdom.id());
			assertEquals(255, image.getRGB(12, 12) >>> 24, kingdom.id() + " face");
		}
	}

	@Test
	void wideArmsAndEveryOuterLayerFollowTheWalkingHumanoid() {
		var model = KingdomDefenderRenderer.model(EntityModelSet.vanilla());
		var state = new KingdomDefenderRenderer.State();
		state.ageScale = state.scale = state.speedValue = 1;
		state.walkAnimationSpeed = .8F;
		model.setupAnim(state);
		assertEquals(4, width(model.rightArm));
		assertEquals(4, width(model.leftArm));
		assertEquals(8, width(model.head));
		assertTrue(model.rightArm.xRot * model.leftArm.xRot < 0);
		assertTrue(model.rightLeg.xRot * model.leftLeg.xRot < 0);
		assertTrue(model.leftArm.xRot * model.leftLeg.xRot < 0);
		overlay(model.head, "hat");
		overlay(model.body, "jacket");
		overlay(model.leftArm, "left_sleeve");
		overlay(model.rightArm, "right_sleeve");
		overlay(model.leftLeg, "left_pants");
		overlay(model.rightLeg, "right_pants");
	}

	private static float width(ModelPart part) {
		var cube = part.getRandomCube(RandomSource.create(0));
		return cube.maxX - cube.minX;
	}

	private static void overlay(ModelPart parent, String name) {
		var layer = parent.getChild(name);
		assertTrue(layer.visible, name);
		assertFalse(layer.isEmpty(), name);
	}
}
