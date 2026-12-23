package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Seeded groves, broken spires and levitating gardens. A feature is replayed only by chunks it can intersect. */
final class RealmWilds {
	private final RealmLandscape land;
	private final RealmPalette p;
	private final boolean dark;

	private RealmWilds(RealmLandscape land) {
		this.land = land;
		this.p = land.p;
		this.dark = land.realm == RealmAtlas.DARK;
	}

	static BlockState persistent(Block block) {
		var state = block.defaultBlockState();
		return block instanceof LeavesBlock ? state.setValue(LeavesBlock.PERSISTENT, true) : state;
	}

	static void plant(RealmLandscape land) {
		RealmWilds garden = new RealmWilds(land);
		garden.scatter(18, 11, false);
		garden.scatter(93, 15, true);
	}

	private void scatter(int step, int reach, boolean high) {
		for (int i = Math.floorDiv(land.minX - reach, step); i <= Math.floorDiv(land.minX + 15 + reach, step); i++) {
			for (int j = Math.floorDiv(land.minZ - reach, step); j <= Math.floorDiv(land.minZ + 15 + reach, step); j++) {
				int seed = RealmLandscape.hash(i, j);
				int x = i * step + step / 4 + seed % (step / 2);
				int z = j * step + step / 4 + (seed >>> 9) % (step / 2);
				if (x < land.minX - reach || x >= land.minX + 16 + reach
						|| z < land.minZ - reach || z >= land.minZ + 16 + reach) continue;
				int space = land.clearance(x, z);
				if (space < (high ? 15 : 4)) continue;
				int y = land.height(x, z);
				if (high) {
					int base = 103 + ((seed >>> 11) % 43);
					island(x, base, z, seed, 8 + (seed >>> 8) % 5);
				} else if (space >= 9 && y > 57 && seed % 6 < (land.realm == RealmAtlas.LIGHT ? 4 : 2)) {
					tree(x, y, z, seed);
				} else if (seed % 5 != 0) {
					bloom(x, y, z, seed);
				}
			}
		}
	}

	private void tree(int x, int y, int z, int seed) {
		int height = 11 + (seed >> 13) % (dark ? 15 : 9);
		int leanX = seed % 3 - 1, leanZ = (seed >> 9) % 3 - 1;
		for (int i = -3; i <= height; i++) {
			int dx = leanX * i / (height / 2);
			int dz = leanZ * i / (height / 2);
			put(x + dx, y + i, z + dz, p.trunk());
			if (i <= height / 2) {
				put(x + dx + 1, y + i, z + dz, p.trunk());
				put(x + dx, y + i, z + dz - 1, p.trunk());
			}
		}
		for (int branch = 0; branch < 6; branch++) {
			double angle = branch * Math.TAU / 6 + seed * .005;
			double u = Math.cos(angle), v = Math.sin(angle);
			int length = 4 + (seed >> (branch + 7)) % 3;
			int sideX = 0, sideZ = 0;
			int h = height - 6 + branch % 4;
			for (int i = 1; i <= length; i++) {
				sideX = (int) Math.round(i * u);
				sideZ = (int) Math.round(i * v);
				int root = y + 2 - i;
				if (i <= 4) {
					put(x + sideX, root, z + sideZ, p.trunk());
					put(x + sideX, root - 1, z + sideZ, p.trunk());
				}
				int branchY = y + h + i / 2;
				put(x + leanX + sideX, branchY, z + leanZ + sideZ, p.trunk());
				put(x + leanX + sideX, branchY - 1, z + leanZ + sideZ, p.trunk());
			}
			int a = x + leanX + sideX, b = z + leanZ + sideZ;
			int tip = y + h + length / 2;
			if (dark) {
				for (int d = 1; d <= 4 + branch % 3; d++) {
					int dx = (int) Math.round(u * (2 - Math.abs(d - 2)));
					int dz = (int) Math.round(v * (2 - Math.abs(d - 2)));
					put(a + dx, tip + d, b + dz, d == 4 ? p.carving() : p.trunk());
					put(a + dx, tip + d - 1, b + dz, p.trim());
				}
				put(a, tip - 2, b, p.lamp());
			} else {
				canopy(a, tip, b, 3, seed + branch);
			}
		}
		if (!dark) canopy(x + 2 * leanX, y + height, z + 2 * leanZ, 4, seed);
		else put(x + 2 * leanX, y + height + 1, z + 2 * leanZ, p.lamp());
	}

	private void canopy(int x, int y, int z, int radius, int seed) {
		BlockState leaves = persistent(seed % 7 == 0 ? p.blade() : p.crown());
		BlockState petals = persistent(p.flower());
		for (int i = -radius; i <= radius; i++) for (int j = -radius; j <= radius; j++) {
			int hash = RealmLandscape.hash(x + i, z + j);
			int r = radius * radius + hash % 5 - i * i - j * j;
			if (r < 0) continue;
			int h = (int) Math.sqrt(r) / 2;
			for (int k = -h; k <= h; k++) {
				land.plant(x + i, y + k, z + j, hash % 7 == 0 ? petals : leaves);
			}
			if (r < 4 && hash % 5 == 0) {
				int length = 2 + hash % (land.realm == RealmAtlas.LIGHT ? 3 : 7);
				for (int n = 1; n < length; n++) land.plant(x + i, y - h - n, z + j, leaves);
				put(x + i, y - h - length, z + j, p.lamp());
			}
		}
	}

	private void bloom(int x, int y, int z, int seed) {
		int height = 4 + seed % 11;
		if (land.realm == RealmAtlas.BETWEEN) height += 5;
		for (int shard = 0; shard < 5; shard++) {
			int h = shard == 0 ? height : 2 + ((seed >>> shard) % (height - 1));
			int dx = shard == 1 ? 1 : shard == 2 ? -1 : 0;
			int dz = shard == 3 ? 1 : shard == 4 ? -1 : 0;
			for (int i = -3; i <= h; i++) {
				int offset = 1 + Math.max(0, i) * 3 / h;
				int a = x + dx * offset, b = z + dz * offset;
				put(a, y + i, b, i < h / 3 ? p.carving() : i == h - 1 ? p.lamp() : p.lens());
				if (i < h - 1 && shard != 0) put(a - dx, y + i, b - dz, dark ? p.pillar() : p.lens());
			}
		}
	}

	private void island(int x, int y, int z, int seed, int radius) {
		for (int i = -radius; i <= radius; i++) for (int j = -radius; j <= radius; j++) {
			int hash = RealmLandscape.hash(x + i, z + j);
			double d = radius - Math.sqrt(i * i + j * j) - (hash % 10) * .11;
			if (d < 0) continue;
			int depth = (int) (1.35 * d) + 2 + hash % 4;
			put(x + i, y, z + j, d < 1 ? p.carving() : i == 0 || j == 0 ? p.seam() : p.turf());
			for (int k = 1; k <= depth; k++) {
				put(x + i, y - k, z + j, k == 2 ? p.trim() : k == depth && hash % 8 == 0 ? p.lamp() : p.cliff());
			}
			if (d < 1 && hash % 5 == 0) {
				for (int k = 1; k <= hash % 13; k++) put(x + i, y - depth - k, z + j, p.lens());
			}
		}
		if (land.realm == RealmAtlas.LIGHT) tree(x, y, z, seed);
		else bloom(x, y, z, seed);
		// Broken orbit above the floating garden. Alternating orientations preserve a skyline from either approach.
		int r = radius + 2;
		for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) {
			double d = Math.hypot(a, b);
			if (d < r - 1.6 || d > r || dark && Math.abs(a + b) < 3) continue;
			Block material = a == 0 || b == 0 ? p.lamp() : d < r - .6 ? p.metal() : p.pillar();
			put(x + (seed % 2 == 0 ? a : 0), y + r + b, z + (seed % 2 == 0 ? 0 : a), material);
		}
	}

	private void put(int x, int y, int z, Block block) {
		land.plant(x, y, z, block.defaultBlockState());
	}
}
