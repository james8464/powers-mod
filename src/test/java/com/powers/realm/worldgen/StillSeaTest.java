package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StillSeaTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void onlyTheOuterMiddleworldIsReplaced() {
		for (var realm : RealmAtlas.values()) {
			for (int x : new int[]{-720, -496, 0, 272, 544, 720}) {
				for (int z : new int[]{-3064, -1408, -1248, -576, -256, 0, 224, 560}) {
					assertFalse(StillSea.paint(new RealmLandscape(realm, x, z,
							(a, h, b, state) -> fail("Wrote into reserved terrain"), Blocks.SEA_LANTERN)));
				}
			}
			if (realm != RealmAtlas.BETWEEN) {
				assertFalse(StillSea.paint(new RealmLandscape(realm, 0, 928,
						(a, h, b, state) -> fail("Wrote into another realm"), Blocks.SEA_LANTERN)));
			}
		}
		for (int[] edge : new int[][]{{0, -1232}, {0, -592}, {-752, 0}, {736, 0}, {0, 576}, {-1408, 32000}}) {
			assertFalse(chunk(edge[0], edge[1]).isEmpty());
		}
	}

	@Test
	void walkableSouthernApproachAndClearLanding() {
		for (int z = 576; z <= 1024; z += 16) {
			var tile = chunk(0, z);
			for (int x = 4; x <= 12; x++) for (int v = z; v < z + 16; v++) {
				assertEquals(Blocks.BEDROCK, tile.get(new BlockPos(x, -32, v)).getBlock());
				var floor = tile.get(new BlockPos(x, 64, v));
				assertNotNull(floor);
				if (v >= 598) assertTrue(floor.is(Blocks.STAINED_GLASS.lightBlue()));
			}
			for (var pos : tile.keySet()) {
				if (Math.abs(pos.getX() - 8) > 4 || pos.getY() <= 64) continue;
				assertTrue(pos.getY() >= 71 && Math.abs(pos.getZ() - 928) > 8);
			}
		}
	}

	@Test
	void driftingObjectsAreStableAcrossChunkEdgesAndDoNotCreateBlockEntities() {
		var area = new HashMap<BlockPos, BlockState>();
		for (int x = -32; x < 32; x += 16) for (int z = 960; z < 1024; z += 16) area.putAll(chunk(x, z));
		for (int x = -29; x < 16; x += 16) for (int z = 965; z < 1008; z += 16) {
			var shifted = chunk(x, z);
			for (var entry : shifted.entrySet()) assertEquals(entry.getValue(), area.get(entry.getKey()));
			for (var pos : area.keySet()) {
				if (pos.getX() >= x && pos.getX() < x + 16 && pos.getZ() >= z && pos.getZ() < z + 16)
					assertTrue(shifted.containsKey(pos));
			}
		}
		var totals = new HashMap<Block, Integer>();
		area.forEach((pos, state) -> {
			if (pos.getY() <= 64) return;
			totals.merge(state.getBlock(), 1, Integer::sum);
			assertTrue(pos.getY() <= 147);
			assertEquals(com.powers.StillMirrorBlock.reflection(state), area.get(
					new BlockPos(pos.getX(), 129 - pos.getY(), pos.getZ())));
			if (state.is(Blocks.WOOL.red())) {
				assertTrue(java.util.stream.Stream.of(pos.north(), pos.south(), pos.east(), pos.west())
						.anyMatch(p -> Blocks.WOOL.white().defaultBlockState().equals(area.get(p))));
			}
		});
		int count = totals.values().stream().mapToInt(Integer::intValue).sum();
		assertTrue(count >= 485 && count < 700, "Density out of range " + count);
		assertEquals(totals.get(Blocks.WOOL.red()), totals.get(Blocks.WOOL.white()));
		for (var material : new Block[]{Blocks.WOOL.red(), Blocks.OAK_PLANKS, Blocks.GRASS_BLOCK,
				Blocks.CRAFTING_TABLE, Blocks.STRIPPED_OAK_WOOD, Blocks.SMOOTH_STONE})
			assertTrue(totals.containsKey(material));
	}

	private Map<BlockPos, BlockState> chunk(int x, int z) {
		var output = new HashMap<BlockPos, BlockState>();
		assertTrue(StillSea.paint(new RealmLandscape(RealmAtlas.BETWEEN, x, z, (a,h,b,state) -> {
			assertTrue(a >= x && a < x + 16 && b >= z && b < z + 16);
			assertFalse(state.hasBlockEntity());
			assertNull(output.put(new BlockPos(a, h, b), state));
		}, Blocks.SEA_LANTERN)));
		return output;
	}
}
