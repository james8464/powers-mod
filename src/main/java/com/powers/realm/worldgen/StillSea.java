package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.SAND;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.STONE;

/** The walkable sea outside the middle atlas. No liquid updates, moving entities or particle emitters. */
final class StillSea {
	private static final Direction[] FACING = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	private static final int DEEP = -32;
	private static final int SOUTH = 576;
	private static final int NORTH = -1232;
	private static final int SIDE = 736; // Keep both offshore monuments and their full shore profiles.
	private static final int SHORE = 48;

	private StillSea() {}

	static boolean paint(RealmLandscape land) {
		if (land.realm != RealmAtlas.BETWEEN || land.minZ < NORTH) return false;
		if (land.minZ < SOUTH && land.minZ + 15 >= -SOUTH
				&& land.minX < SIDE && land.minX + 15 >= -SIDE) return false;
		for (int x = land.minX; x < land.minX + 16; x++) {
			for (int z = land.minZ; z < land.minZ + 16; z++) {
				int shore = Math.min(z - NORTH, Math.max(Math.max(z - SOUTH, -SOUTH - 1 - z),
						Math.max(x - SIDE, -SIDE - 1 - x)));
				column(land, x, z, shore);
			}
		}
		return true;
	}

	private static void column(RealmLandscape land, int x, int z, int shore) {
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
		land.put(x, DEEP + 1, z, CONCRETE.lightBlue());
		land.state(x, FLOOR, z, StillMirrorBlock.surface());
		if (shore >= SHORE) fragment(land, x, z);
	}

	private static void fragment(RealmLandscape land, int x, int z) {
		// A two-by-two cell owns each bed, including clearance and elevation.
		// The other columns sample independently, so regular rows never form.
		int a = x & ~1, b = z & ~1;
		int dx = Math.abs(a - 8), dz = Math.abs(b - 928);
		if (dx <= 10 && dz <= 10) return;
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
		land.state(x, 2 * FLOOR + 1 - y, z, StillMirrorBlock.reflection(state));
	}

	private static BlockState object(int key) {
		Direction facing = FACING[key >>> 8 & 3];
		return switch (key % 22) {
			case 0, 1, 2 -> StillMirrorBlock.chest(facing);
			case 3, 4 -> StillMirrorBlock.furnace(facing);
			default -> StillMirrorBlock.fragment(switch (key % 22) {
				case 5, 6, 7 -> GRASS_BLOCK;
				case 8, 9 -> DIRT;
				case 10, 11 -> OAK_PLANKS;
				case 12, 13 -> COBBLESTONE;
				case 14, 15 -> OAK_LOG;
				case 16 -> SPRUCE_PLANKS;
				case 17 -> STONE;
				case 18 -> BOOKSHELF;
				case 19 -> GRAVEL;
				case 20 -> SAND;
				default -> CRAFTING_TABLE;
			});
		};
	}
}
