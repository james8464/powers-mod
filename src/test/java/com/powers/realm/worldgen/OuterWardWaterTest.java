package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OuterWardWaterTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final Direction[] RETAINING_FACES = {
			Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
	};

	@Test
	void everyBoroughStreamHasASolidBedAndBanksAcrossChunkEdges() {
		var leaks = new ArrayList<String>();
		for (var city : ColourKingdom.ALL) {
			var centre = new BlockPos(city.x(), 0, city.z());
			for (var outward : Direction.Plane.HORIZONTAL) {
				for (var across : new Direction[]{outward.getClockWise(), outward.getCounterClockWise()}) {
					// Inspect u=30..145, r=432..436. Paint a one-block halo for the retaining faces.
					var start = centre.relative(outward, 431).relative(across, 29);
					var end = centre.relative(outward, 437).relative(across, 146);
					var cells = paint(start, end);
					int water = 0;
					for (var entry : cells.entrySet()) {
						if (!containsWater(entry.getValue())) continue;
						var pos = entry.getKey();
						if (pos.getX() == start.getX() || pos.getX() == end.getX()
								|| pos.getZ() == start.getZ() || pos.getZ() == end.getZ()) continue;
						water++;
						for (var face : RETAINING_FACES) {
							var neighbour = pos.relative(face);
							var state = cells.getOrDefault(neighbour, Blocks.AIR.defaultBlockState());
							if (!containsWater(state)
									&& !state.isFaceSturdy(EmptyBlockGetter.INSTANCE, neighbour, face.getOpposite())) {
								leaks.add(city.id() + " at " + pos + " towards " + face + " into " + state);
							}
						}
					}
					// The east quay of Tidehaven's south pass replaces one stream with the harbour.
					boolean quay = city == ColourKingdom.BLUE && outward == Direction.SOUTH && across == Direction.EAST;
					assertTrue(quay || water > 0, city.id() + " missing stream " + outward + " " + across);
				}
			}
		}
		assertTrue(leaks.isEmpty(), () -> leaks.size() + " unsealed faces: " + leaks.stream().limit(12).toList());
	}

	private static boolean containsWater(BlockState state) {
		return state.getFluidState().getType() == Fluids.WATER;
	}

	/** The last write wins, including air and later overwrites from bridges and street furniture. */
	private static Map<BlockPos, BlockState> paint(BlockPos start, BlockPos end) {
		int x0 = Math.min(start.getX(), end.getX()), x1 = Math.max(start.getX(), end.getX());
		int z0 = Math.min(start.getZ(), end.getZ()), z1 = Math.max(start.getZ(), end.getZ());
		var cells = new HashMap<BlockPos, BlockState>();
		for (int x = x0 & ~15; x <= x1; x += 16) {
			for (int z = z0 & ~15; z <= z1; z += 16) {
				new RealmLandscape(RealmAtlas.BETWEEN, x, z, (a, y, b, state) -> {
					if (a >= x0 && a <= x1 && b >= z0 && b <= z1) cells.put(new BlockPos(a, y, b), state);
				}, Blocks.SEA_LANTERN).paint();
			}
		}
		return cells;
	}
}
