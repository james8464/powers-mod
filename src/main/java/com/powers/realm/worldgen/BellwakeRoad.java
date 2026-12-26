package com.powers.realm.worldgen;

/** Shared bearings allow the same street to tell three different versions of the evacuation. */
public final class BellwakeRoad {
	public static final int X = 280;
	public static final int Z = -264;

	private BellwakeRoad() {}

	static net.minecraft.world.level.block.Block plate(RealmAtlas realm) {
		var copper = net.minecraft.world.level.block.Blocks.CHISELED_COPPER.waxed();
		return switch (realm) {
			case LIGHT -> copper.unaffected();
			case DARK -> copper.weathered();
			case BETWEEN -> copper.oxidized();
		};
	}

	/** Previously generated streets retain their metal inlay at these bearings. */
	public static boolean isPlate(RealmAtlas realm, net.minecraft.world.level.block.state.BlockState state) {
		return state.is(plate(realm)) || state.is(RealmAvenues.paving(RealmPalette.of(realm), 68, 0));
	}

	static boolean intersects(int x, int z) {
		return x <= X + 128 && x + 15 >= X - 128 && z <= Z + 128 && z + 15 >= Z - 128;
	}

	static int distance(int x, int z) {
		int dx = Math.abs(x - X);
		int edge = Math.max(dx, Math.abs(z - Z)) - 128;
		if (z > Z + 128 && z <= 8) return Math.min(edge, dx - 7);
		return edge;
	}

	static void paving(RealmLandscape land, int x, int z, int seed) {
		var p = land.p;
		int dx = Math.abs(x - X), dz = Math.abs(z - Z);
		if (dz <= 128) {
			int rim = Math.max(dx,dz);
			var ground = BellwakeGardens.floor(land,x-X,z-Z,seed);
			land.put(x,64,z,rim >= 126 ? (rim == 127 ? p.metal() : p.trim()) : ground);
			return;
		}
		land.put(x,64,z,dx <= 4 ? RealmAvenues.paving(p,dz,dx) : dx == 5 ? p.trim() : p.turf());
		if (dx == 5 && dz % 16 == 0) {
			land.fill(x,z,65,67,p.pillar());
			land.put(x,68,z,p.lamp());
			land.put(x,69,z,p.cap());
		}
	}
}
