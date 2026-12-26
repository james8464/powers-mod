package com.powers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.animation.CastingPoseAngles;
import com.powers.client.animation.CastingHumanoidRenderState;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealmFigureTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void eachFigureBakesBoundedGeometryWithFacesInsideOneMaterialTile() throws IOException {
		var image = ImageIO.read(Path.of("src/main/resources/assets/powers/textures/entity/realm_metals.png").toFile());
		assertEquals(256, image.getWidth());
		assertEquals(128, image.getHeight());
		var materials = new HashSet<Integer>();
		for (var role : MantleRenderer.Role.values()) {
			if (role == MantleRenderer.Role.SHADOW) continue;
			var figure = new RealmFigure(role);
			int[] count = {0};
			figure.root().visit(new PoseStack(), (pose, name, index, cube) -> {
				count[0]++;
				int tile = -1;
				for (var face : cube.polygons) {
					for (var vertex : face.vertices()) {
						assertTrue(vertex.u() > 0 && vertex.u() < 1 && vertex.v() > 0 && vertex.v() < 1);
						int slot = (int) (4 * vertex.u()) + 4 * (int) (4 * vertex.v());
						if (tile < 0) tile = slot;
						assertEquals(tile, slot, name);
						materials.add(slot);
					}
				}
			});
			assertTrue(count[0] >= 60 && count[0] <= 110);
			assertTrue(figure.head.hasChild("right_eye"));
			assertTrue(figure.body.hasChild("heart"));
			assertEquals(role == MantleRenderer.Role.VESSEL, figure.body.hasChild("eclipse"));
		}
		assertEquals(16, materials.size());
	}

	@Test
	void animatedArmorNeverLeaksMotionOrDetailBetweenRenderStates() {
		var model = new RealmFigure(MantleRenderer.Role.HOLLOW);
		var state = new CastingHumanoidRenderState();
		state.ageScale = state.scale = 1;
		state.ageInTicks = 17;
		var crest = model.head.getChild("left_crest");
		var engraving = model.leftArm.getChild("left_gauntlet");
		model.setupAnim(state);
		float idle = crest.zRot;
		state.castingAngles = new CastingPoseAngles(0, 0, 0, 0, -1, 0, 0, 0, 0, 0);
		model.setupAnim(state);
		assertNotEquals(idle, crest.zRot);
		float castingArm = model.leftArm.xRot;
		state.reducedMotion = true;
		state.distanceToCameraSq = 1024;
		model.setupAnim(state);
		assertFalse(engraving.visible);
		assertEquals(crest.getInitialPose().zRot(), crest.zRot);
		assertEquals(castingArm, model.leftArm.xRot);
		state.reducedMotion = false;
		state.castingAngles = CastingPoseAngles.ZERO;
		state.distanceToCameraSq = 4;
		model.setupAnim(state);
		assertTrue(engraving.visible);
		assertEquals(idle, crest.zRot);
	}
}
