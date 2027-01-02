package com.powers.realm.worldgen;

import com.powers.PowersBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Generates one independent district tile. Space above the imported terrain is reserved for its own skyline. */
public final class RealmLandscape {
	static final int FLOOR = 64;

	@FunctionalInterface
	interface Painter {
		void set(int x, int y, int z, BlockState state);
	}

	private final Painter painter;
	final RealmAtlas realm;
	final RealmPalette p;
	final int minX;
	final int minZ;
	private final Block libraryFloor;
	private final boolean[] reserved = new boolean[256];

	static void generate(RealmAtlas realm, ChunkAccess chunk, Painter painter) {
		var pos = chunk.getPos();
		var land = new RealmLandscape(realm, pos.getMinBlockX(), pos.getMinBlockZ(),
				painter, PowersBlocks.PURE_LIGHT);
		if (realm == RealmAtlas.BETWEEN) {
			land.paint();
			com.powers.realm.MiddleworldLibrary.paint(land.minX,land.minZ,land::put);
			HeartwayLaunch.paint(land);
		} else {
			var kind = realm == RealmAtlas.DARK ? com.powers.force.LivingForceKind.DARKNESS
					: com.powers.force.LivingForceKind.PURE_LIGHT;
			var ground = com.powers.force.LivingForceBlock.terrain(kind);
			// Use the inert terrain state. The default living block would spread on random ticks.
			SovereignCourt.paint(land, ground);
		}
	}

	RealmLandscape(RealmAtlas realm, int x, int z, Painter painter, Block libraryFloor) {
		this.realm = realm;
		this.p = RealmPalette.of(realm);
		this.minX = x;
		this.minZ = z;
		this.painter = painter;
		this.libraryFloor = libraryFloor;
	}

	void paint() {
		if (KingdomLandscape.paint(this) || BeyondMeadow.paint(this)) return;
		if (BeaconIsland.paint(this)) {
			BeaconLab.paint(this);
			return;
		}
		if (DawnShore.paint(this) || RiverWorks.paint(this) || CinderBank.paint(this) || BuriedHub.paint(this) || LastMountain.paint(this)) return;
		if (ScarBasin.paint(this)) {
			FallenCourt.paint(this);
			LastEmbers.paint(this);
			TakingHouse.paint(this);
			return;
		}
		if (FetterBasin.paint(this) || Mire.paint(this) || ScarletWood.paint(this) || UnionCity.paint(this) || Meridian.paint(this) || SeaTemple.paint(this) || PinkGlen.paint(this) || FurnaceReach.paint(this)
				|| PineRing.paint(this) || StillwaterHollow.paint(this) || StillSea.paint(this)) return;
		boolean wild = false;
		for (int x = minX; x < minX + 16; x++) {
			for (int z = minZ; z < minZ + 16; z++) wild |= naturalColumn(x, z);
		}
		if (wild) RealmWilds.plant(this);
		if (realm == RealmAtlas.BETWEEN) Coastlines.reach(this);
		if (realm != RealmAtlas.DARK) Daybreak.paint(this);
		if (BellwakeRoad.intersects(minX, minZ)) new RuinCanvas(this, painter).paint(realm);
	}

	boolean naturalColumn(int x, int z) {
		boolean open=column(x,z);
		reserved[index(x,z)]=!open;
		return open;
	}

	private int index(int x, int z) {
		return (x - minX) * 16 + z - minZ;
	}

	void plant(int x, int y, int z, BlockState state) {
		if (x >= minX && x < minX + 16 && z >= minZ && z < minZ + 16 && !reserved[index(x, z)]) {
			painter.set(x, y, z, state);
		}
	}

	void put(int x, int y, int z, Block block) {
		painter.set(x, y, z, block.defaultBlockState());
	}

	void state(int x, int y, int z, BlockState state) {
		painter.set(x, y, z, state);
	}

	void fill(int x, int z, int lo, int hi, Block block) {
		var state = block.defaultBlockState();
		for (int y = lo; y <= hi; y++) painter.set(x, y, z, state);
	}

	private boolean column(int x, int z) {
		int dx = Math.abs(x - 8);
		int dz = Math.abs(z - 8);
		int cross = Math.min(dx, dz);
		int along = Math.max(dx, dz);
		int seed = hash(x, z);
		if (along <= 48) {
			foundation(x, z, FLOOR, FLOOR - 10);
			put(x, FLOOR, z, mosaic(x, z, dx, dz, along, cross));
			return false;
		}
		var district = nearest(x, z);
		int edge = edge(district, x, z);
		if (district.contains(x, z)) {
			int y = basin(district);
			foundation(x, z, y, y - 10);
			put(x, y, z, district.island() ? lake(x, z, seed) : p.cliff());
			return false;
		}
		if (cross > 4 && BellwakeRoad.distance(x,z) <= 0) {
			foundation(x, z, FLOOR, FLOOR - 10);
			BellwakeRoad.paving(this, x, z, seed);
			return false;
		}
		if (realm == RealmAtlas.DARK && BlackCitadel.place(this, x, z)) return false;
		if (CourtStone.place(this, x, z)) return false;
		int top = height(x, z, district, edge, cross, along);
		boolean water = top <= 57;
		boolean escarpment = district.island() && top > basin(district) && top < 57;
		int base = escarpment ? Math.max(basin(district) - 2, top - 24) : top - 10;
		foundation(x, z, top, base);
		put(x, top, z, escarpment ? (seed % 7 == 0 ? p.trim() : p.cliff()) : water ? lake(x, z, seed) : ground(x, z, seed));
		if (cross <= 10 && along <= 1000) {
			RealmAvenues.column(this, x, z, along, cross, top, district, edge);
			return false;
		}
		if (water || edge < 6) return false;
		if (seed % 77 == 0) put(x, top + 1, z, p.carving());
		else if (realm != RealmAtlas.DARK && seed % 13 == 0) {
			put(x, top + 1, z, realm == RealmAtlas.LIGHT ? Blocks.MOSS_CARPET : Blocks.PALE_MOSS_CARPET);
		}
		return true;
	}

	private void foundation(int x, int z, int top, int base) {
		put(x, base, z, Blocks.BEDROCK);
		fill(x, z, base + 1, top - 4, p.cliff());
		fill(x, z, top - 3, top - 1, p.undergrowth());
	}

	private Block mosaic(int x, int z, int dx, int dz, int along, int cross) {
		if (realm == RealmAtlas.BETWEEN) {
			if ((Math.abs(x + 24) <= 8 || Math.abs(x - 40) <= 8) && dz <= 8
					|| Math.abs(z + 24) <= 8 && dx <= 8
					|| z == 8 && dx <= 32 || x == 8 && z >= -24 && z < 8) return libraryFloor;
		}
		int radius = (int) Math.round(Math.hypot(dx, dz));
		if (radius <= 14) {
			if (radius == 14 || radius == 6) return cross % 3 == 0 ? p.lamp() : p.trim();
			if (radius == 13 || radius == 5 || cross == 0) return p.metal();
			if (along + cross == 10 || along == 8 && cross <= 4) return p.seam();
			if (dx == dz) return radius % 4 == 0 ? p.lamp() : p.carving();
			return realm == RealmAtlas.DARK ? p.turf() : p.marble();
		}
		if (cross <= 4) return RealmAvenues.paving(p, along, cross);
		if (along == 47 || along == 46) return cross % 7 == 0 ? p.lamp() : p.trim();
		if (cross == 6 || cross == 40 || along == 41) return p.seam();
		int d = Math.abs((along % 12) - 6) + Math.abs((cross % 12) - 6);
		if (realm == RealmAtlas.DARK && d >= 4) return p.turf();
		if (realm == RealmAtlas.LIGHT && d == 3) return p.lamp();
		return d == 0 ? p.lamp() : d == 1 ? p.carving() : d <= 4 ? p.paving() : p.marble();
	}

	private Block ground(int x, int z, int seed) {
		if (realm == RealmAtlas.DARK) {
			// Branching seams of black glass spread between patches of weathered stone.
			double seam = Math.abs(noise(x, z, 19) + noise(x, z, 5) * .18);
			if (seam < .04) return seed % 18 == 0 ? p.lamp() : Blocks.OBSIDIAN;
			if (seam < .10) return seed % 7 == 0 ? p.carving() : Blocks.POLISHED_BASALT;
			return p.turf();
		}
		if (realm == RealmAtlas.LIGHT) {
			double stream = Math.abs(noise(x, z, 28) - noise(x, z, 8) * .26);
			if (stream < .085) return p.lamp();
			if (stream < .19) return seed % 5 == 0 ? p.metal() : p.cliff();
		}
		if (seed % 17 == 0) return p.cliff();
		return noise(x, z, 9) > .14 ? p.undergrowth() : p.turf();
	}

	private Block lake(int x, int z, int seed) {
		double glint = noise(x, z, 9) + noise(x, z, 27);
		if (realm == RealmAtlas.DARK) return glint > .62 ? p.pool() : p.turf();
		if (seed % 43 == 0) return p.lamp();
		if (glint > .38) return p.lens();
		return glint < -.67 ? p.trim() : p.pool();
	}

	int height(int x, int z) {
		var site = nearest(x, z);
		int dx = Math.abs(x - 8);
		int dz = Math.abs(z - 8);
		return height(x, z, site, edge(site, x, z), Math.min(dx, dz), Math.max(dx, dz));
	}

	private int height(int x, int z, RealmAtlas.District site, int edge, int cross, int along) {
		int distance = BellwakeRoad.distance(x,z);
		if (along <= 48 || distance <= 0) return FLOOR;
		double rise = Math.clamp(Math.min(cross - 10, along - 48) / 30.0, 0.0, 1.0);
		double terraces = noise(x, z, 63) * 17 + noise(x, z, 22) * 6 + noise(x, z, 7) * 1.9;
		rise *= Math.min(1, distance / 21.0);
		int y = Math.max(57, FLOOR + (int) Math.round(terraces * rise));
		if (site.island()) {
			if (edge < 44) {
				// Erode the rectangular map boundary into stepped, irregular shorelines.
				double shore = edge - 8 + noise(x, z, 18) * 6 + noise(x, z, 6) * 2;
				if (shore <= 0) return basin(site);
				double f = Math.min(1, shore / 28);
				return basin(site) + (int) Math.round((y - basin(site)) * f * f * (3 - 2 * f));
			}
		} else if (edge <= 14 && cross > 10) {
			return 56 + (int) Math.round((y - 56) * Math.max(0, edge) / 14.0);
		}
		return y;
	}

	private static int basin(RealmAtlas.District site) {
		return !site.island() ? 56 : site.id().equals("dragons_hearth") ? -38 : 22;
	}

	int clearance(int x, int z) {
		if (realm==RealmAtlas.BETWEEN && (DawnShore.inside(x,z) || ScarBasin.woodland(x,z) || RiverWorks.woodland(x,z) || CinderBank.woodland(x,z) || BuriedHub.woodland(x,z) || LastMountain.woodland(x,z))) return -1;
		int dx = Math.abs(x - 8);
		int dz = Math.abs(z - 8);
		return Math.min(Math.min(Math.min(dx, dz) - 10, BellwakeRoad.distance(x,z)), Math.min(Math.max(dx, dz) - 48, edge(nearest(x, z), x, z) - 20));
	}

	private static int edge(RealmAtlas.District d, int x, int z) {
		return Math.max(Math.abs(x - d.x()) - d.radiusX(), Math.abs(z - d.z()) - d.radiusZ());
	}

	private RealmAtlas.District nearest(int x, int z) {
		var districts = realm.districts();
		var best = districts.getFirst();
		int distance = edge(best, x, z);
		for (int i = 1; i < districts.size(); i++) {
			var candidate = districts.get(i);
			int next = edge(candidate, x, z);
			if (next < distance) {
				best = candidate;
				distance = next;
			}
		}
		return best;
	}

	static int hash(int x, int z) {
		int h = x * 0x2c1b3c6d ^ z * 0x297a2d39;
		h = (h ^ (h >>> 16)) * 0x7feb352d;
		h = (h ^ (h >>> 15)) * 0x846ca68b;
		return (h ^ (h >>> 16)) & Integer.MAX_VALUE;
	}

	static double noise(int x, int z, int period) {
		int i = Math.floorDiv(x, period);
		int j = Math.floorDiv(z, period);
		double a = (x - i * period) / (double) period;
		double b = (z - j * period) / (double) period;
		a = a * a * (3 - 2 * a);
		b = b * b * (3 - 2 * b);
		double u = hash(i, j) * (1 - a) + hash(i + 1, j) * a;
		double v = hash(i, j + 1) * (1 - a) + hash(i + 1, j + 1) * a;
		return (u * (1 - b) + v * b) / 1073741824.0 - 1;
	}
}
