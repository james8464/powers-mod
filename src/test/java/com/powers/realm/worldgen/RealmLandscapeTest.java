package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealmLandscapeTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void everyGateHasAContinuousNineBlockWalkFromTheHub() {
		for (var realm : RealmAtlas.values()) for (var site : realm.districts()) {
			int u = Integer.signum(site.gateX() - 8);
			int v = Integer.signum(site.gateZ() - 8);
			int distance = Math.abs(site.gateX() - 8) + Math.abs(site.gateZ() - 8);
			for (int start = 0; start <= distance + 32; start += 8) {
				int x = 8 + start * u, z = 8 + start * v;
				if (site.contains(x, z)) break;
				new RealmLandscape(realm, x - 8, z - 8, (a, y, b, state) -> {
					if (site.contains(a, b)) return;
					int along = (a - 8) * u + (b - 8) * v;
					int width = Math.abs((a - 8) * v + (b - 8) * u);
					if (width <= 4 && along >= 0 && y > 64) {
						assertTrue(y > 69 && Math.abs(along - distance) > 3, site.id());
					}
				}, Blocks.SEA_LANTERN).paint();
			}
			for (int t = 0; t <= distance + 32; t += 16) {
				int x = 8 + t * u - 8, z = 8 + t * v - 8;
				int[] tops = tops(realm, x, z);
				for (int i = 0; i < 256; i++) {
					int a = x + (i >> 4), b = z + (i & 15);
					if (site.contains(a, b)) continue;
					if (Math.abs((a - 8) * v + (b - 8) * u) <= 4) assertTrue(tops[i] >= 64, site.id());
				}
			}
		}
	}

	@Test
	void terrainNeverRisesIntoAuthoredDistrictsOrArrivalPads() {
		for (var realm : RealmAtlas.values()) {
			for (int x = -40; x < 56; x += 16) for (int z = -40; z < 56; z += 16) {
				for (int height : tops(realm, x, z)) assertEquals(64, height);
			}
			for (var site : realm.districts()) {
				int base = !site.island() ? 56 : site.id().equals("dragons_hearth") ? -38 : 22;
				for (int dx : new int[]{-site.radiusX(), 0, site.radiusX()}) {
					for (int dz : new int[]{-site.radiusZ(), 0, site.radiusZ()}) {
						int x = site.x() + dx - 8, z = site.z() + dz - 8;
						int[] top = tops(realm, x, z);
						for (int i = 0; i < 256; i++) {
							if (site.contains(x + (i >> 4), z + (i & 15))) assertEquals(base, top[i], site.id());
						}
					}
				}
			}
		}
	}

	@Test
	void shiftingChunkBordersKeepsGrovesAndAerialGardensIntact() {
		var signatures = new HashSet<Integer>();
		for (var realm : RealmAtlas.values()) {
			int signature = 0, max = 0;
			for (int x = 96; x <= 256; x += 16) for (int z = -272; z <= -112; z += 16) {
				var a = tops(realm, x, z);
				var b = tops(realm, x + 5, z + 3);
				signature = signature * 31 + Arrays.hashCode(a);
				for (int u = 5; u < 16; u++) for (int v = 3; v < 16; v++) {
					int height = a[u * 16 + v];
					assertEquals(height, b[(u - 5) * 16 + v - 3]);
					max = Math.max(max, height);
				}
			}
			assertTrue(max > 100);
			assertTrue(signatures.add(signature));
		}
	}

	@Test
	void darkBedrockCoursesAndWildernessSurfaceArePredominantlyRealmStone() {
		// Replace the registered block with a marker in the bootstrap-only fixture.
		var stone = Blocks.COAL_BLOCK.defaultBlockState();
		int[] totals = new int[2];
		int darkSurface = 0;
		for (int x = -1248; x < -1168; x += 16) {
			for (int z = -1120; z < -1040; z += 16) {
				int[] ground = new int[256];
				boolean[] surface = new boolean[256];
				new RealmLandscape(RealmAtlas.DARK, x, z, (a, y, b, state) -> {
					int i = (a & 15) * 16 + (b & 15);
					if (state.is(Blocks.BEDROCK)) { ground[i] = y + 10; return; }
					if (y > ground[i]) return;
					boolean dark = RealmMaterials.terrain(RealmAtlas.DARK, state, stone, y) == stone;
					totals[0]++;
					if (dark) totals[1]++;
					if (y == ground[i]) surface[i] = dark;
				}, Blocks.SEA_LANTERN).paint();
				for (boolean dark : surface) if (dark) darkSurface++;
			}
		}
		assertTrue(totals[1] > totals[0] * .60);
		assertTrue(darkSurface > 80 * 80 * .68);
	}

	@Test
	void pathLampsAreDimAndTheRadiantRealmRetainsItsBrightness() {
		var lamp = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
		assertEquals(4, RealmMaterials.lamp(lamp, 64).getLightEmission());
		assertEquals(8, RealmMaterials.lamp(lamp, 80).getLightEmission());
		var sun = Blocks.SEA_LANTERN.defaultBlockState();
		var marker = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
		assertEquals(marker, RealmMaterials.terrain(RealmAtlas.LIGHT, sun, marker, 64));
		assertEquals(sun, RealmMaterials.terrain(RealmAtlas.BETWEEN, sun, marker, 64));
	}

	private static int[] tops(RealmAtlas realm, int x, int z) {
		int[] result = new int[256];
		Arrays.fill(result, -64);
		new RealmLandscape(realm, x, z, (a, y, b, state) -> {
			if (a < x || a >= x + 16 || b < z || b >= z + 16 || y < -64 || y >= 320) {
				throw new AssertionError("Landscape wrote outside the owning chunk");
			}
			if (state.getBlock() instanceof LeavesBlock) assertTrue(state.getValue(LeavesBlock.PERSISTENT));
			int index = (a - x) * 16 + b - z;
			result[index] = Math.max(result[index], y);
		}, Blocks.SEA_LANTERN).paint();
		return result;
	}
}
