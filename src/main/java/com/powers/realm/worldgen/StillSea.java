package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

/** The walkable sea outside the middle atlas. No liquid updates, moving entities or particle emitters. */
public final class StillSea {
	public static final int PLANE = FLOOR + 1;
	public static final BlockPos RETURN_STONE = new BlockPos(8, FLOOR, 920);
	public static final BlockPos LESSON_STONE = new BlockPos(63, FLOOR, 928);
	public static final BlockPos WITNESS_STONE = new BlockPos(8, FLOOR, 966);
	public static final BlockPos WITNESS_RETURN = new BlockPos(8, FLOOR, 1256);
	private static final Direction[] FACING = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	private static final int DEEP = -32;
	private static final int SOUTH = 576;
	private static final int NORTH = -1232;
	private static final int SIDE = 736; // Keep both offshore monuments and their full shore profiles.
	private static final int SHORE = 48;

	private StillSea() {}

	// Distances use the continuous edges of the four aligned atlas cuts. Sampling
	// at the centre of a column preserves the same strand in previously visited worlds.
	private static double shore(double x, double z) {
		return Math.min(z - NORTH, Math.max(Math.abs(z) - SOUTH, Math.abs(x) - SIDE));
	}

	/** Crossfade on the way out to the sea, leaving the islands and kingdom skies alone. */
	public static double openWater(double x, double z) {
		double t = Math.clamp((shore(x, z) - 16) / SHORE, 0, 1);
		return t * t * (3 - 2 * t) * (1 - FetterBasin.weight(x,z)) * (1 - Mire.weight(x,z)) * (1 - ScarletWood.weight(x,z)) * (1 - UnionCity.weight(x,z)) * (1 - BeyondMeadow.weight(x,z)) * (1 - BeaconIsland.weight(x,z))
				* (1 - SeaTemple.weight(x,z)) * (1 - PinkGlen.weight(x,z))
				* (1 - FurnaceReach.weight(x,z)) * (1 - PineRing.weight(x,z)) * (1 - StillwaterHollow.weight(x,z));
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm != RealmAtlas.BETWEEN || land.minZ < NORTH) return false;
		if (land.minZ < SOUTH && land.minZ + 15 >= -SOUTH
				&& land.minX < SIDE && land.minX + 15 >= -SIDE) return false;
		for (int x = land.minX; x < land.minX + 16; x++) {
			for (int z = land.minZ; z < land.minZ + 16; z++) {
				column(land, x, z, (int) Math.floor(shore(x + .5, z + .5)));
			}
		}
		RoseLanding.paint(land);
		FractureRoad.paint(land);
		ImpactBasin.paint(land);
		return true;
	}

	static void column(RealmLandscape land, int x, int z, int shore) {
		// Continue existing hills into a ragged strand, then leave an uninterrupted horizon.
		// The axial processional paths meet the glass without so much as a step.
		int cross = Math.min(Math.abs(x - 8), Math.abs(z - 8));
		int top = FLOOR;
		if (shore < SHORE && cross > 5) {
			double t = shore / (double) SHORE;
			top += (int) Math.round((land.height(x, z) - FLOOR) * (1 - t * t * (3 - 2 * t)));
		}
		land.put(x, DEEP, z, BEDROCK);
		if (top != FLOOR || shore < 22 && shore < 10 + noise(x, z, 9) * 11) {
			land.fill(x, z, DEEP + 1, top - 4, land.p.cliff());
			land.fill(x, z, top - 3, top - 1, land.p.undergrowth());
			if (cross <= 4) {
				land.put(x, top, z, RealmAvenues.paving(land.p,
						Math.max(Math.abs(x - 8), Math.abs(z - 8)), cross));
			} else land.put(x, top, z, top > FLOOR ? land.p.turf() : land.p.trim());
			return;
		}

		// An uninterrupted reflecting plane at Y=65. A distant, pale backing
		// avoids a second visible grid at the waterline.
		boolean quiet = WhiteReach.quiet(x & ~1, z & ~1);
		land.put(x, DEEP + 1, z, quiet ? CONCRETE.white() : CONCRETE.lightBlue());
		if (x == RETURN_STONE.getX() && z == RETURN_STONE.getZ()
				|| x == LESSON_STONE.getX() && z == LESSON_STONE.getZ()) {
			land.put(x, FLOOR, z, LODESTONE);
			return;
		}
		if (WhiteReach.inlay(land, x, z) || PinkGlen.inlay(land,x,z)) return;
		if (AshenGlass.column(land,x,z) || SeaDesk.column(land,x,z)) return;
		land.state(x, FLOOR, z, StillMirrorBlock.surface());
		if (x >= 70 && x <= 74) SevenPrisms.column(land, x, z);
		if (!quiet && shore >= SHORE) fragment(land, x, z);
	}

	private static void fragment(RealmLandscape land, int x, int z) {
		if (ImpactBasin.clear(x,z) || FractureRoad.clear(x,z) || RoseLanding.clear(x,z)) return;
		// A two-by-two cell owns each bed, including clearance and elevation.
		// The other columns sample independently, so regular rows never form.
		int a = x & ~1, b = z & ~1;
		int dx = Math.abs(a - 8), dz = Math.abs(b - 928);
		if (a >= 20 && a <= 76 && dz <= 22) return;
		if (dx <= 10 && dz <= 10) return;
		if (dx <= 4 && Math.abs(b - WITNESS_STONE.getZ()) <= 4) return;
		int h = hash(a + 105, b - 17);
		boolean east = (h & 1) == 0;
		boolean bed = (h >>> 3) % 27 == 0 && (east ? z - b : x - a) == (h >>> 1 & 1);
		int key = bed ? h : hash(x, z + 715);
		if (!bed && key % 8 != 0) return;
		int depth = (key >>> 6) % 100;
		// Weight the field toward the waterline and thin out into scattered high pieces.
		int y = FLOOR + 2 + (depth < 80 ? depth * (depth + 58) / 291 : 38 + (key >>> 14) % 44);
		if ((dx <= 6 || Math.abs(b - 8) <= 6) && y < FLOOR + 7) return;
		BlockState state;
		if (bed) {
			boolean reverse = (h & 4) != 0;
			Direction direction = east ? Direction.EAST : Direction.SOUTH;
			state = StillMirrorBlock.bed(reverse ? direction.getOpposite() : direction, (east ? x != a : z != b) ^ reverse);
		} else state = object(key >>> 10);
		land.state(x, y, z, state);
		land.state(x, 2 * PLANE - 1 - y, z, StillMirrorBlock.reflection(state));
	}

	private static BlockState object(int key) {
		// Keep the same occupied cells and elevations. Legacy materials remain
		// registered so an older sea can still be visited without losing its echoes.
		return switch (key % 3) {
			case 0 -> StillMirrorBlock.furnace(FACING[key >>> 8 & 3]);
			case 1 -> StillMirrorBlock.fragment(GRAVEL);
			default -> StillMirrorBlock.fragment(BIRCH_PLANKS);
		};
	}
}
