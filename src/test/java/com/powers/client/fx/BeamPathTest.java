package com.powers.client.fx;

import com.powers.fx.BeamFxStyle;
import com.powers.fx.CastPalette;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BeamPathTest {
	@Test
	void onlyElectricLinksAndKnownBeamCoresGetGeometry() {
		assertEquals(BeamPath.Kind.CHAIN, BeamPath.kind(BeamFxStyle.ELECTRIC, 0xFFFFFF));
		assertEquals(BeamPath.Kind.SOLAR, BeamPath.kind(BeamFxStyle.COLORED, 0xFFD166));
		assertEquals(BeamPath.Kind.VOID, BeamPath.kind(BeamFxStyle.COLORED, 0x6D32A8));
		assertEquals(BeamPath.Kind.SHADOW, BeamPath.kind(BeamFxStyle.COLORED, 0x48105F));
		assertEquals(BeamPath.Kind.SHADOW, BeamPath.kind(BeamFxStyle.COLORED, 0xA1222C));
		assertNull(BeamPath.kind(BeamFxStyle.COLORED, 0xFFFFFF));
		for (var style : BeamFxStyle.values()) {
			if (style != BeamFxStyle.COLORED && style != BeamFxStyle.ELECTRIC) {
				assertNull(BeamPath.kind(style, 0xFFD166));
			}
		}
	}

	@Test
	void darkRaysHaveBlackCoresAndSeparateAshEdgesWhileOrdinaryVoidKeepsItsColour() {
		for (var kind : new BeamPath.Kind[]{BeamPath.Kind.SHADOW, BeamPath.Kind.CORRUPTED}) {
			assertTrue(CastPalette.isDark(kind.edge));
			assertTrue(CastPalette.isDark(kind.core));
			assertTrue(kind.edge > kind.core);
		}
		assertFalse(CastPalette.isDark(BeamPath.Kind.VOID.edge));
		assertFalse(CastPalette.isDark(BeamPath.Kind.SOLAR.core));
	}

	@Test
	void horizontalVerticalAndDiagonalRaysKeepBothEndpointsAndNeverOvershoot() {
		var from = new Vec3(123, 65, -456);
		for (var kind : BeamPath.Kind.values()) {
			for (var to : new Vec3[]{from.add(64, 0, 0), from.add(0, -64, 0), from.add(8, 12, -6)}) {
				var path = BeamPath.create(from, to, kind, 12345);
				int steps = path.segments(0, false);
				assertEquals(from, path.strand(0, steps, 4));
				assertEquals(to, path.strand(steps, steps, 4));
				assertEquals(0, path.distanceSquared(from.lerp(to, 0.5)), 1e-12);
				for (int i = 1; i < steps; i++) {
					var p = path.strand(i, steps, 4);
					var expected = from.lerp(to, (double) i / steps);
					assertEquals(0, p.subtract(expected).dot(path.axis()), 1e-10);
					assertTrue(p.distanceTo(expected) <= 0.220001);
					assertEquals(kind == BeamPath.Kind.CHAIN, p.equals(path.strand(i, steps, 4.5)));
				}
			}
		}
	}

	@Test
	void distanceAndComfortReduceGeometryWithoutMovingContacts() {
		var path = BeamPath.create(Vec3.ZERO, new Vec3(90, 0, 0), BeamPath.Kind.CHAIN, 42);
		assertEquals(24, path.segments(0, false));
		assertEquals(14, path.segments(40 * 40, false));
		assertEquals(8, path.segments(80 * 80, false));
		assertEquals(1, path.segments(0, true));
		assertEquals(25, path.distanceSquared(new Vec3(95, 0, 0)), 1e-9);
		assertEquals(9, path.distanceSquared(new Vec3(45, 0, 3)), 1e-9);
		assertNull(BeamPath.create(Vec3.ZERO, Vec3.ZERO, BeamPath.Kind.SOLAR, 0));
		assertNull(BeamPath.create(Vec3.ZERO, new Vec3(300, 0, 0), BeamPath.Kind.CHAIN, 1));
	}
}
