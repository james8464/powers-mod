package com.powers.client.fx;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class WardLatticeTest {
	@Test
	void firstPersonSeamsRemainVisibleBeforeAndAfterAnImpact() {
		double idle = WardLattice.interiorOpacity(0);
		assertTrue(idle >= 0.2);
		assertTrue(WardLattice.interiorOpacity(1) > idle);
		assertEquals(idle, WardLattice.interiorOpacity(WardLattice.pulse(-1, 12)));
	}

	@Test
	void cellsMeetExactlyWithoutCracksOrReversedFaces() {
		record Edge(Vec3 a, Vec3 b) {}
		var vertices = new HashMap<Vec3, Integer>();
		var edges = new HashMap<Edge, Integer>();
		int keys = 0;
		assertEquals(42, WardLattice.CELLS.size());
		for (var cell : WardLattice.CELLS) {
			var corners = cell.corners();
			if (corners.size() == 5) {
				keys++;
				assertEquals(5, cell.spokes().size());
			} else assertEquals(6, corners.size());
			for (int i = 0; i < corners.size(); i++) {
				var a = corners.get(i);
				var b = corners.get((i + 1) % corners.size());
				assertEquals(1, a.length(), 1e-8);
				assertTrue(a.cross(b).dot(cell.normal()) > 0);
				vertices.merge(a, 1, Integer::sum);
				edges.merge(new Edge(a, b), 1, Integer::sum);
			}
		}
		assertEquals(12, keys);
		assertEquals(80, vertices.size());
		assertTrue(vertices.values().stream().allMatch(n -> n == 3));
		assertEquals(240, edges.size());
		for (var e : edges.keySet()) assertEquals(1, edges.get(new Edge(e.b(), e.a())));
	}

	@Test
	void impactCrossesEquatorAtSixTicksAndFadesAtTwelve() {
		assertEquals(0, WardLattice.pulse(1, -1));
		assertEquals(1, WardLattice.pulse(1, 0));
		assertEquals(0, WardLattice.pulse(0, 0));
		assertEquals(0.5, WardLattice.pulse(0, 6), 1e-8);
		assertTrue(WardLattice.pulse(-1, 11) > 0);
		assertEquals(0, WardLattice.pulse(-1, 12));
	}
}
