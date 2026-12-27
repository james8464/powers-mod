package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.ShapeFxKind;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import com.powers.spell.CelestialRuinRules;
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
				if (sky.local()) {
					assertTrue(frame.extent >= 2 && frame.extent <= sky.span(false) * 1.15, sign.name());
					assertTrue(frame.vertices <= 3600, sign.name());
				} else assertTrue(frame.extent > 42, sign.name());
				assertTrue(draw(sky, true).vertices <= 300);
			}
		}
	}

	@Test
	void nearbyUtilitySpellsStayGroundedAndYieldTheSkyWhenTheirLocalCuesEnd() {
		var reducedShapes = new java.util.HashSet<Long>();
		for (var sign : new AstralSign[] {AstralSign.EYE, AstralSign.SUN, AstralSign.SPROUT,
				AstralSign.HOURGLASS, AstralSign.UNBIND}) {
			var list = new ArrayList<ClientAstralRenderer.Bloom>();
			add(list, sign, 48, false);
			assertFalse(list.getFirst().expired(51));
			assertTrue(list.getFirst().expired(52));
			var sky = RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 18);
			assertNotNull(sky);
			assertTrue(sky.local());
			assertTrue(sky.span(false) <= 14);
			assertEquals(sky.span(false), sky.span(true));
			if (sign == AstralSign.SUN) assertEquals(8, sky.span(false));
			if (sign == AstralSign.SPROUT) assertEquals(7, sky.span(false));
			assertNull(RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 52));
			assertNull(RitualSky.nearest(list, Level.OVERWORLD, new Vec3(-.01, 0, 0), 18));
			var late = RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 49);
			assertNotNull(late);
			assertTrue(late.opacity() < .2);
			assertEquals(sky.span(false), late.span(false));
			var reduced = draw(sky, true);
			assertTrue(reduced.vertices > 0 && reduced.vertices <= 300);
			assertTrue(reducedShapes.add(reduced.fingerprint), sign.name());
			assertEquals(reduced.fingerprint, draw(late, true).fingerprint);
			add(list, AstralSign.COMET, 95, false);
			assertEquals(AstralSign.COMET, RitualSky.nearest(list, Level.OVERWORLD, Vec3.ZERO, 52).sign());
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

	@Test
	void groundWitnessesSeeTheStrikeThroughoutTheEruption() {
		for (double distance : new double[] {213, 503, 5999}) {
			Vec3 p = new Vec3(0, -2, distance);
			for (double time : new double[] {0, 8, 31.5, 52, 144, 215, 315, 420}) {
				var black = draw(RitualSky.impact(p, true, time), false);
				assertFalse(black.chromatic);
				assertTrue(black.vertices <= 14_000 && black.vertices > 0);
				assertTrue(black.horizon > 30, "No plume at the horizon at tick " + time + ", range " + distance);
				assertTrue(draw(RitualSky.impact(p, false, time), false).chromatic);
			}
		}
	}

	@Test
	void pressureAndDebrisHaveDistinctPhasesAndTheSurfaceEdgeMatchesTheServer() {
		int duration = CelestialRuinRules.SURFACE_TICKS;
		int radius = CelestialRuinRules.SURFACE_RADIUS;
		assertEquals(0, HeavenfallMesh.frontRadius(0));
		assertEquals(radius * 0.5, HeavenfallMesh.frontRadius(duration * 0.25));
		assertEquals(radius, HeavenfallMesh.frontRadius(duration + 1));
		var p = new Vec3(0, -1, 213);
		var blast = RitualSky.impact(p, false, 37);
		var clearing = RitualSky.impact(p, false, 385);
		assertTrue(draw(blast, false).vertices > draw(clearing, false).vertices);
		assertEquals(draw(blast, true).fingerprint, draw(clearing, true).fingerprint);
		assertTrue(draw(blast, true).vertices < 400);
		assertEquals(draw(blast, false).fingerprint, draw(blast, false).fingerprint);
		assertTrue(draw(RitualSky.impact(Vec3.ZERO, false, 68), false).vertices <= 14_000);
	}

	@Test
	void majorRitesReachTheHorizonWithDistinctMovingSilhouettes() {
		var silhouettes = new java.util.HashSet<Long>();
		for (var sign : AstralSign.values()) {
			if (!sign.skyVisible()) continue;
			var site = new Vec3(0, -1.62, 35);
			var first = new RitualSky(sign, site, false, 0xF59241, 32.25, 1, RitualSky.Stage.RELEASE);
			var next = new RitualSky(sign, site, false, 0xF59241, 32.5, 1, RitualSky.Stage.RELEASE);
			var frame = draw(first, false);
			assertTrue(frame.horizon > 24, sign.name());
			assertNotEquals(frame.fingerprint, draw(next, false).fingerprint);
			assertEquals(draw(first, true).fingerprint, draw(next, true).fingerprint);
			silhouettes.add(frame.fingerprint);
		}
		assertEquals(java.util.Arrays.stream(AstralSign.values()).filter(AstralSign::skyVisible).count(), silhouettes.size());
	}

	@Test
	void releaseStagesRespectVertexBudgetAtEachDetailLevel() {
		for (var sign : AstralSign.values()) {
			if (!sign.skyVisible()) continue;
			for (double distance : new double[]{8, 87, 127}) {
				for (double t : new double[]{.25, 14.75, 49.5, 83.25}) {
					var site = new Vec3(0, -1.62, distance);
					var sky = new RitualSky(sign, site, true, 0xFF40AB, t, 1, RitualSky.Stage.RELEASE);
					var frame = draw(sky, false);
					assertTrue(frame.vertices > 0 && frame.vertices <= 5400, sign.name());
					assertFalse(frame.chromatic);
				}
			}
		}
	}

	@Test
	void eclipseOccluderIsSolidAndFitsWithinTheWarningBudget() {
		for (double range : new double[]{0, 190, 5999}) {
			var sky = RitualSky.warning(new Vec3(0, -2, range), false, 32, 20);
			var disc = draw(sky, false, true);
			assertTrue(disc.vertices > 0 && disc.vertices <= 288);
			assertFalse(disc.chromatic);
			assertTrue(disc.vertices + draw(sky, false).vertices <= 14_000);
		}
	}

	private static Frame draw(RitualSky sky, boolean reduced) {
		return draw(sky, reduced, false);
	}

	private static Frame draw(RitualSky sky, boolean reduced, boolean disc) {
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
						frame.nearHorizon = (float) args[2] > 0 && Math.abs((float) args[1]) < 0.12 * (float) args[2]
								&& Math.abs((float) args[0]) < 0.65 * (float) args[2];
						frame.vertices++;
					} else if (method.getName().equals("setColor") && args.length == 1) {
						int color = (int) args[0];
						if (disc) assertEquals(255, color >>> 24);
						if (frame.nearHorizon && color >>> 24 > 30) frame.horizon++;
						frame.chromatic |= (color & 0xFFFFFF) != (color & 255) * 0x010101;
					}
					return proxy;
				});
		if (disc) new RitualSkyMesh(out, sky, 1, reduced).occult();
		else sky.draw(out, 1, reduced);
		assertEquals(0, frame.vertices % 4);
		return frame;
	}

	private static final class Frame {
		int vertices, horizon;
		boolean nearHorizon;
		float extent;
		long fingerprint;
		boolean chromatic;
	}
}
