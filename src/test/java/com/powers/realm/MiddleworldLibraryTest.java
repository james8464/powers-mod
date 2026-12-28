package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

class MiddleworldLibraryTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void threeLibrariesHaveDifferentSkylinesAndClearApproaches() {
		var heights = new HashSet<Integer>();
		for (var outpost : MiddleworldOutpostRules.outposts()) {
			var plan = MiddleworldLibrary.plan(outpost.id());
			assertTrue(plan.size() > 500 && plan.size() < 4096);
			assertTrue(plan.stream().anyMatch(tile -> tile.material() == Blocks.SEA_LANTERN));
			assertTrue(plan.stream().noneMatch(tile -> tile.material() == Blocks.AMETHYST_BLOCK), outpost.id());
			var seen = new HashSet<BlockPos>();
			for (var tile : plan) {
				var p = tile.offset();
				assertTrue(seen.add(p));
				assertTrue(Math.abs(p.getX()) <= 13 && Math.abs(p.getZ()) <= 13);
				if (p.getY() > 0 && p.getY() <= 4) assertTrue(Math.min(Math.abs(p.getX()), Math.abs(p.getZ())) > 1);
				if (p.getX() == 0 && p.getZ() == 0) assertEquals(0, p.getY());
			}
			for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++) assertTrue(seen.contains(new BlockPos(x,0,z)));
			assertTrue(plan.stream().anyMatch(tile -> tile.material() == Blocks.PACKED_ICE));
			assertTrue(plan.stream().anyMatch(tile -> tile.material() == Blocks.BOOKSHELF));
			assertTrue(plan.stream().anyMatch(tile -> tile.material() == Blocks.CARTOGRAPHY_TABLE));
			heights.add(seen.stream().mapToInt(BlockPos::getY).max().orElseThrow());
		}
		assertEquals(3, heights.size());
		var atlas = atlas(0);
		assertEquals(Blocks.RED_NETHER_BRICKS,atlas.get(new BlockPos(-20,81,13)));
		assertEquals(Blocks.GOLD_BLOCK,atlas.get(new BlockPos(17,89,-21)));
		assertEquals(Blocks.PEARLESCENT_FROGLIGHT,atlas.get(new BlockPos(42,83,10)));
	}

	@Test
	void roadsAndLibrariesAreChunkLocalCompleteAndIndependentOfBorderAlignment() {
		var baseline = atlas(0);
		for (int shift=1;shift<16;shift++) assertEquals(baseline,atlas(shift));
		int total=0;
		for (var tile : MiddleworldLibrary.gardens()) {
			var pos=tile.offset();
			assertTrue(Math.min(Math.abs(pos.getX()),Math.abs(pos.getZ()))>5,"Obstructed avenue at "+pos);
			assertTrue(Math.hypot(pos.getX(),pos.getZ())>15,"Blocked arrival");
			assertEquals(tile.material(),baseline.get(pos.offset(8,64,8)));
			total++;
		}
		for (var post : MiddleworldOutpostRules.outposts()) {
			for (var tile : MiddleworldLibrary.plan(post.id())) {
				assertEquals(tile.material(),baseline.get(tile.offset().offset(post.x(),64,post.z())));
				total++;
			}
			for (int i=1;i<24;i++) {
				int x=8+i*Integer.signum(post.x()-8), z=8+i*Integer.signum(post.z()-8);
				assertEquals(Blocks.DARK_PRISMARINE,baseline.get(new BlockPos(x,64,z)));
				total++;
			}
		}
		assertEquals(total,baseline.size());
	}

	private HashMap<BlockPos,Block> atlas(int shift) {
		var result=new HashMap<BlockPos,Block>();
		for (int x=-48-shift;x<=53;x+=16) for (int z=-48-(shift*7%16);z<=48;z+=16) {
			int west=x,north=z;
			MiddleworldLibrary.paint(x,z,(u,h,v,block) -> {
				assertTrue(u>=west && u<west+16 && v>=north && v<north+16);
				assertTrue(!block.defaultBlockState().hasBlockEntity());
				assertNull(result.put(new BlockPos(u,h,v),block));
			});
		}
		return result;
	}
}
