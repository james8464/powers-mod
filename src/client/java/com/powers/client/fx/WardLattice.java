package com.powers.client.fx;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The dual of a subdivided icosahedron has twelve pentagonal keystones and thirty hexagons. */
final class WardLattice {
	record Cell(Vec3 normal, List<Vec3> corners, List<Vec3> spokes) {}
	private record Triangle(Vec3 a, Vec3 b, Vec3 c) {}
	static final List<Cell> CELLS = build();

	private WardLattice() {}

	// Translucent seams stay visible in first person, without a filled pane over the reticle.
	static double interiorOpacity(double impact) {
		return 0.22 + 0.22 * Math.clamp(impact, 0, 1);
	}

	private static List<Cell> build() {
		double phi = (1 + Math.sqrt(5)) / 2;
		var seeds = new ArrayList<Vec3>(12);
		for (int i : new int[]{-1, 1}) for (int j : new int[]{-1, 1}) {
			seeds.add(new Vec3(0, i, phi * j).normalize());
			seeds.add(new Vec3(i, phi * j, 0).normalize());
			seeds.add(new Vec3(phi * j, 0, i).normalize());
		}
		var vertices = new ArrayList<>(seeds);
		var triangles = new ArrayList<Triangle>(80);
		for (int i = 0; i < 12; i++) for (int j = i + 1; j < 12; j++) {
			Vec3 a = seeds.get(i), b = seeds.get(j);
			if (a.dot(b) < 0.4) continue;
			Vec3 ab = midpoint(vertices, a, b);
			for (int k = j + 1; k < 12; k++) {
				Vec3 c = seeds.get(k);
				if (a.dot(c) < 0.4 || b.dot(c) < 0.4) continue;
				Vec3 bc = midpoint(vertices, b, c), ac = midpoint(vertices, a, c);
				triangles.add(new Triangle(a, ab, ac));
				triangles.add(new Triangle(b, bc, ab));
				triangles.add(new Triangle(c, ac, bc));
				triangles.add(new Triangle(ab, bc, ac));
			}
		}
		var cells = new ArrayList<Cell>(42);
		for (Vec3 normal : vertices) {
			var corners = new ArrayList<Vec3>(6);
			for (Triangle t : triangles) {
				if (t.a == normal || t.b == normal || t.c == normal)
					corners.add(t.a.add(t.b).add(t.c).normalize());
			}
			Vec3 u = normal.cross(Math.abs(normal.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize();
			Vec3 v = normal.cross(u);
			corners.sort(Comparator.comparingDouble(point -> Math.atan2(point.dot(v), point.dot(u))));
			var spokes = new ArrayList<Vec3>(5);
			for (int i = 0; i < corners.size(); i++)
				spokes.add(corners.get(i).lerp(corners.get((i + 1) % corners.size()), 0.11));
			cells.add(new Cell(normal, List.copyOf(corners), List.copyOf(spokes)));
		}
		return List.copyOf(cells);
	}

	private static Vec3 midpoint(List<Vec3> vertices, Vec3 a, Vec3 b) {
		Vec3 m = a.add(b).normalize();
		int index = vertices.indexOf(m);
		if (index >= 0) return vertices.get(index);
		vertices.add(m);
		return m;
	}

	// A pulse crosses the sphere in twelve ticks. Dot distance avoids acos per cell.
	static double pulse(double dot, double age) {
		if (age < 0 || age >= 12) return 0;
		return pulse(dot, age, Math.cos(age * Math.PI / 12));
	}

	static double pulse(double dot, double age, double front) {
		double gap = Math.abs(dot - front);
		return Math.max(0, 1 - gap * 3.4) * (1 - age / 12);
	}
}
