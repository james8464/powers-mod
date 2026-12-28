package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BLUE_ICE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;

/** The walkable sea outside the middle atlas. No liquid updates, moving entities or particle emitters. */
final class StillSea {
	private static final Block SURFACE = STAINED_GLASS.lightBlue();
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
		land.put(x, top - 10, z, BEDROCK);
		land.fill(x, z, top - 9, top - 4, land.p.cliff());
		if (top != FLOOR || shore < 22 && shore < 10 + noise(x, z, 9) * 11) {
			land.fill(x, z, top - 3, top - 1, land.p.undergrowth());
			if (cross <= 4) {
				land.put(x, top, z, RealmAvenues.paving(land.p,
						Math.max(Math.abs(x - 8), Math.abs(z - 8)), cross));
			} else land.put(x, top, z, top > FLOOR ? land.p.turf() : land.p.trim());
			return;
		}

		// Hold the horizon flat. Shadows travel in long bands beneath a single layer of glass.
		double drift = noise(x + 3 * z, z, 16) + .29 * noise(x + 2 * z, z, 5);
		int depth = 1;
		land.fill(x, z, FLOOR - 3, FLOOR - depth, drift < 0 ? BLUE_ICE : PACKED_ICE);
		land.fill(x, z, FLOOR - depth + 1, FLOOR, SURFACE);
		if (shore >= SHORE) fragment(land, x, z);
	}

	private static void fragment(RealmLandscape land, int x, int z) {
		// One displaced memory per four-block square. A square can be evaluated on
		// either side of a chunk border without placing pieces in a neighbour's chunk.
		int seed = hash(x >> 2, z >> 2);
		int point = (x & 3) | ((z & 3) << 2);
		int anchor = seed & 15;
		boolean rest = (seed >> 10) % 17 == 0;
		// Flip the low bit of one coordinate to find the neighbouring board in the same square.
		int pillow = anchor ^ ((seed & 16) == 0 ? 1 : 4);
		if (point != anchor && !(rest && point == pillow)) return;
		// A gap in the drift at the southern landing and an open walk back to the city.
		int dx = Math.abs((x & ~3) + 2 - 8), dz = Math.abs((z & ~3) + 2 - 928);
		if (Math.max(dx, dz) <= 10) return;
		// Wind lanes leave gaps between the suspended memories.
		if (noise(x & ~3,z & ~3,23)<-.20 || seed%7==0) return;
		int height = 2 + (seed >> 5) % 31;
		if (Math.min(dx, Math.abs((z & ~3) + 2 - 8)) <= 6) height = Math.max(7, height);
		int y = FLOOR + height;
		if (rest) {
			// A red blanket and pillow on two boards. No bed block entities or respawn points.
			land.state(x, y, z, OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
			land.put(x, y + 1, z, point == anchor ? CARPET.red() : CARPET.white());
			return;
		}
		Block material = switch ((seed >> 15) & 15) {
			case 0,1,2,3 -> GRASS_BLOCK;
			case 4,5 -> DIRT;
			case 6,7,8 -> OAK_PLANKS;
			case 9,10 -> COBBLESTONE;
			case 11 -> BOOKSHELF;
			case 12 -> CRAFTING_TABLE;
			case 13 -> SPRUCE_PLANKS;
			case 14 -> OAK_LOG;
			default -> STONE;
		};
		land.put(x, y, z, material);
	}
}
