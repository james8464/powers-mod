package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
		assertEquals(new BlockPos(8,64,920), StillSea.RETURN_STONE);
		assertEquals(new BlockPos(8,64,966), StillSea.WITNESS_STONE);
		for (int z = 576; z <= 1024; z += 16) {
			var tile = chunk(0, z);
			for (int x = 4; x <= 12; x++) for (int v = z; v < z + 16; v++) {
				assertEquals(Blocks.BEDROCK, tile.get(new BlockPos(x, -32, v)).getBlock());
				var floor = tile.get(new BlockPos(x, 64, v));
				assertNotNull(floor);
				if (x == 8 && (v == 920 || v == 966)) assertTrue(floor.is(Blocks.LODESTONE));
				else if (v == 966 && (x == 6 || x == 10) || v == 967 && (x == 7 || x == 9))
					assertTrue(floor.is(Blocks.GOLD_BLOCK));
				else if (v >= 598) assertTrue(floor.is(Blocks.STAINED_GLASS.lightBlue()));
			}
			for (var pos : tile.keySet()) {
				if (Math.abs(pos.getX() - 8) > 4 || pos.getY() <= 64) continue;
				assertTrue(pos.getY() >= 71 && Math.abs(pos.getZ() - 928) > 8);
				assertTrue(Math.abs(pos.getX() - 8) > 1 || Math.abs(pos.getZ() - 920) > 1);
				assertTrue(Math.abs(pos.getZ() - 966) > 4);
			}
		}
	}

	@Test
	void whiteReachIsClearAboveAndBelowWithWholeMemoriesReturningGradually() {
		assertEquals(new BlockPos(8, 64, 1256), StillSea.WITNESS_RETURN);
		var gold = Set.of(new BlockPos(6,64,1256), new BlockPos(10,64,1256),
				new BlockPos(7,64,1255), new BlockPos(9,64,1255));
		int[] pieces = new int[4], area = new int[4];
		int clear = 0;
		for (int cx = -176; cx <= 176; cx += 16) for (int cz = 1088; cz <= 1440; cz += 16) {
			var tile = chunk(cx, cz);
			for (var pos : tile.keySet()) {
				int x = pos.getX(), y = pos.getY(), z = pos.getZ();
				double radius = Math.hypot(x - 8, z - 1264);
				var state = tile.get(pos);
				if (radius <= 112) {
					if (y == -32) assertTrue(state.is(Blocks.BEDROCK));
					else if (y == -31) assertTrue(state.is(Blocks.CONCRETE.white()));
					else {
						assertEquals(64, y, pos::toString);
						Block expected = pos.equals(StillSea.WITNESS_RETURN) ? Blocks.LODESTONE
								: gold.contains(pos) ? Blocks.GOLD_BLOCK : Blocks.STAINED_GLASS.lightBlue();
						assertTrue(state.is(expected), pos::toString);
						clear++;
					}
				} else if (radius < 176) {
					int band = (int) (radius - 112) / 16;
					if (y == 64) area[band]++;
					if (y <= 64) continue;
					pieces[band]++;
					assertEquals(state, tile.get(new BlockPos(x, 129 - y, z)));
					if (state.is(Blocks.WOOL.red())) {
						assertTrue(java.util.stream.Stream.of(pos.north(), pos.south(), pos.east(), pos.west())
								.anyMatch(p -> Blocks.WOOL.white().defaultBlockState().equals(tile.get(p))));
					}
				}
			}
		}
		assertEquals(39381, clear);
		assertTrue(pieces[0] > 0 && pieces[3] > area[3] / 10);
		for (int band = 1; band < 4; band++)
			assertTrue(pieces[band] * area[band - 1] > pieces[band - 1] * area[band]);
		assertEquals(1, WhiteReach.light(8.5, 1264.5));
		assertEquals(.5, WhiteReach.light(80.5, 1264.5));
		assertEquals(0, WhiteReach.light(8.5, 966.5));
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
		// The vanilla-only harness uses smooth stone for furnaces, andesite for
		// suspended gravel and red and white wool for the halves of each bed.
		var palette = Set.of(Blocks.SMOOTH_STONE, Blocks.ANDESITE, Blocks.BIRCH_PLANKS,
				Blocks.WOOL.red(), Blocks.WOOL.white());
		assertEquals(palette, totals.keySet());
		for (var piece : palette) {
			assertTrue(area.entrySet().stream().anyMatch(e -> e.getValue().is(piece)
					&& e.getKey().getY() >= 66 && e.getKey().getY() < 71), "No low " + piece);
			assertTrue(area.entrySet().stream().anyMatch(e -> e.getValue().is(piece)
					&& e.getKey().getY() > 104), "No high " + piece);
		}
	}

	@Test
	void bothFacesOfTheSevenPrismsHaveAnUnbrokenReflectionAndAClearApproach() {
		var tiles=new HashMap<BlockPos,BlockState>();
		for (int x=16;x<=64;x+=16) for (int z=896;z<=944;z+=16) tiles.putAll(chunk(x,z));
		assertEquals(new BlockPos(63,64,928),StillSea.LESSON_STONE);
		assertTrue(tiles.get(StillSea.LESSON_STONE).is(Blocks.LODESTONE));
		for (var p:tiles.keySet()) {
			int x=p.getX(), y=p.getY(), z=p.getZ();
			if (y<=64 || x<20 || x>76 || Math.abs(z-928)>22) continue;
			assertTrue(x>=70 && x<=74 && y>=67 && y<=111);
			assertEquals(tiles.get(p),tiles.get(new BlockPos(x,129-y,z)));
			assertEquals(tiles.get(p),tiles.get(new BlockPos(144-x,y,z)));
		}
		var stones=new java.util.HashSet<Block>();
		for (int i=0;i<7;i++) {
			int y=107-i*6;
			stones.add(tiles.get(new BlockPos(70,y,939)).getBlock());
			assertTrue(tiles.get(new BlockPos(70,y+1,935)).is(Blocks.SEA_LANTERN));
		}
		assertEquals(7,stones.size());
	}

	@Test
	void roseLandingHasTwoClearFlightsAndOneUnbrokenMirrorAcrossSeams() {
		var area=new HashMap<BlockPos,BlockState>();
		for (int x=-144;x< -80;x+=16) for (int z=864;z<944;z+=16) area.putAll(chunk(x,z));
		for (int x=-127;x< -95;x+=16) for (int z=875;z<923;z+=16) {
			for (var entry:chunk(x,z).entrySet()) assertEquals(entry.getValue(),area.get(entry.getKey()));
		}
		var door=new BlockPos(-112,81,893);
		assertTrue(area.get(door).is(Blocks.DARK_OAK_DOOR));
		assertTrue(area.get(door.above()).is(Blocks.DARK_OAK_DOOR));
		for (int x=-113;x<=-111;x++) {
			int steps=0;
			for (int z=920;z>=894;z--) {
				boolean stair=z>=903 && z!=912 && z!=911;
				if (stair) steps++;
				var surface=new BlockPos(x,64+steps,z);
				assertNotNull(area.get(surface),surface::toString);
				assertNull(area.get(surface.above()));
				assertNull(area.get(surface.above(2)));
				assertEquals(StillMirrorBlock.surface(),area.get(new BlockPos(x,64,z)));
				if (!stair) continue;
				assertTrue(area.get(surface).is(x==-112?Blocks.BIRCH_STAIRS:Blocks.CHERRY_STAIRS));
				assertEquals(net.minecraft.core.Direction.NORTH,area.get(surface).getValue(
						net.minecraft.world.level.block.StairBlock.FACING));
				if (steps>1) assertEquals(net.minecraft.world.level.block.state.properties.Half.TOP,
						area.get(new BlockPos(x,65-steps,z)).getValue(net.minecraft.world.level.block.StairBlock.HALF));
			}
			assertEquals(16,steps);
		}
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
