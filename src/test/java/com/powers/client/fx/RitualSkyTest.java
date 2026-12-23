package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.ShapeFxKind;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class RitualSkyTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void onlyMajorRitualsClaimTheSkyAndTheNearestVisibleOneWins() {
		var list = new ArrayList<ClientAstralRenderer.Bloom>();
		add(list, AstralSign.COMPASS, 1, false);
		assertNull(RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 12));
		add(list, AstralSign.STAR, 128, false);
		assertEquals(AstralSign.STAR, RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 12).sign());
		assertNull(RitualSky.nearest(list, Level.NETHER, Vec3.ZERO, 12));
		assertNull(RitualSky.nearest(list, Level.OVERWORLD, new Vec3(-1, 0, 0), 12));
		add(list, AstralSign.SUN, 8, true);
		var selected = RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 16.5);
		assertTrue(selected.dark());
		assertEquals(AstralSign.SUN, selected.sign());
		assertEquals(16.5, selected.age());
		assertNotNull(RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 60));
		assertNull(RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 90));
	}

	private static void add(ArrayList<ClientAstralRenderer.Bloom> list, AstralSign sign, double x, boolean dark) {
		var cue = new ShapeFxPayload(1, ShapeFxKind.ASTRAL, x, 0, 0, 3, 3.4, 14, 0xFF5634, sign.phase(dark));
		ClientAstralRenderer.add(list, cue, new Vec3(x, 0, 0), Level.OVERWORLD, 0, 0);
	}

	@Test
	void allSignsUseFiniteQuadsAndDarknessNeverPicksUpColouredLight() {
		for (var sign : AstralSign.values()) {
			if (!sign.skyVisible()) continue;
			for (boolean dark : new boolean[] {true, false}) {
				var sky = new RitualSky(sign, Vec3.ZERO, dark, 0xF59241, 32.25, 1, RitualSky.Stage.RELEASE);
				var frame = draw(sky, false);
				assertTrue(frame.vertices > 1000 && frame.vertices <= 5400);
				assertEquals(!dark, frame.chromatic);
				assertTrue(frame.extent > 42);
				assertTrue(draw(sky, true).vertices <= 300);
			}
		}
	}

	@Test
	void heavenfallHasAContinuousClockAndHonoursReducedMotionAtAllDistances() {
		for (Vec3 origin : new Vec3[] {Vec3.ZERO, new Vec3(0, -86, 0), new Vec3(5999, 20, 0)}) {
			var first = RitualSky.warning(origin, true, 1190.0, 20);
			var next = RitualSky.warning(origin, true, 1190.25, 20);
			assertNotEquals(draw(first, false).fingerprint, draw(next, false).fingerprint);
			assertEquals(draw(first, true).fingerprint, draw(next, true).fingerprint);
			assertFalse(draw(RitualSky.impact(origin, true, 30.25), false).chromatic);
			assertEquals(0, draw(RitualSky.impact(origin, true, 600), false).vertices);
		}
	}

	private static Frame draw(RitualSky sky, boolean reduced) {
		var frame = new Frame();
		var out = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
				new Class<?>[] { VertexConsumer.class }, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						for (Object value : args) {
							float coordinate = (float) value;
							assertTrue(Float.isFinite(coordinate));
							frame.extent = Math.max(frame.extent, Math.abs(coordinate));
							frame.fingerprint = frame.fingerprint * 31 + Float.floatToIntBits(coordinate);
						}
						frame.vertices++;
					} else if (method.getName().equals("setColor") && args.length == 1) {
						int color = (int) args[0];
						frame.chromatic |= (color & 0xFFFFFF) != (color & 255) * 0x010101;
					}
					return proxy;
				});
		sky.draw(out, 1, reduced);
		assertEquals(0, frame.vertices % 4);
		return frame;
	}

	private static final class Frame {
		int vertices;
		float extent;
		long fingerprint;
		boolean chromatic;
	}
}
