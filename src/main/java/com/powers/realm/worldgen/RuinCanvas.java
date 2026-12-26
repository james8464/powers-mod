package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** All measurements are relative to the four-way compass rose. Never fetch a neighbour chunk. */
final class RuinCanvas {
	private final int west, east, north, south;
	private final RealmLandscape.Painter sink;
	final RealmPalette p;

	RuinCanvas(RealmLandscape land, RealmLandscape.Painter sink) {
		west = Math.max(-128, land.minX - BellwakeRoad.X);
		north = Math.max(-128, land.minZ - BellwakeRoad.Z);
		east = Math.min(128, land.minX + 15 - BellwakeRoad.X);
		south = Math.min(128, land.minZ + 15 - BellwakeRoad.Z);
		p = land.p;
		this.sink = sink;
	}

	boolean near(int x1, int z1, int x2, int z2) {
		return x1 <= east && x2 >= west && z1 <= south && z2 >= north;
	}

	void state(int x, int y, int z, BlockState state) {
		if (x < west || x > east || z < north || z > south) return;
		if (state.getBlock() instanceof LeavesBlock) state = state.setValue(LeavesBlock.PERSISTENT, true);
		sink.set(x + BellwakeRoad.X, y + RealmLandscape.FLOOR, z + BellwakeRoad.Z, state);
	}

	void put(int x, int y, int z, Block block) {
		state(x, y, z, block.defaultBlockState());
	}

	void box(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		int l = Math.max(west, Math.min(x1, x2)), r = Math.min(east, Math.max(x1, x2));
		int n = Math.max(north, Math.min(z1, z2)), s = Math.min(south, Math.max(z1, z2));
		if (l > r || n > s) return;
		int bottom = Math.min(y1, y2), top = Math.max(y1, y2);
		for (int x = l; x <= r; x++) for (int z = n; z <= s; z++) {
			for (int y = bottom; y <= top; y++) put(x, y, z, block);
		}
	}

	void line(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		if (!near(Math.min(x1,x2), Math.min(z1,z2), Math.max(x1,x2), Math.max(z1,z2))) return;
		int dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
		int steps = Math.max(1, Math.max(Math.abs(dy), Math.max(Math.abs(dx), Math.abs(dz))));
		for (int i = 0; i <= steps; i++) {
			double t = (double) i / steps;
			put(x1 + (int)Math.round(dx*t), y1 + (int)Math.round(dy*t), z1 + (int)Math.round(dz*t), block);
		}
	}

	void paint(RealmAtlas realm) {
		BellwakeGardens.paint(this, realm);
		switch (realm) {
			case LIGHT -> SunkenOrrery.paint(this);
			case DARK -> UnwrittenCourt.paint(this);
			case BETWEEN -> LastFerry.paint(this);
		}
		PrismRelics.paint(this, realm);
		// Preserve an accessible aisle even under fallen masonry.
		for (int x = west; x <= east; x++) for (int z = north; z <= south; z++) {
			int cross = Math.min(Math.abs(x), Math.abs(z)), along = Math.max(Math.abs(x), Math.abs(z));
			if (cross > 3 || along > 73 && z < 74) continue;
			int radius = (int)Math.round(Math.hypot(x,z));
			if (radius <= 11) {
				put(x,0,z, radius == 10 || radius == 6 ? p.trim() : cross == 0 ? p.lamp() : p.marble());
			} else put(x,0,z,RealmAvenues.paving(p,along,cross));
			if (along == 68 && z < 68 && cross == 0) put(x, 0, z, BellwakeRoad.plate(realm));
			if (cross < 2 || radius <= 5) box(x,1,z,x,3,z,Blocks.AIR);
		}
	}
}
