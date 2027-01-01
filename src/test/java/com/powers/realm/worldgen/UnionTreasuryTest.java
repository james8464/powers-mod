package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionTreasuryTest {
	private static BlockState[] hall;

	private static int index(int x,int y,int z) {
		return ((x+19)*50+z+21)*28+y+1;
	}

	private static BlockState[] draw(int west,int north) {
		var a=new BlockState[39*50*28];
		for (int u=west;u<=19;u+=16) for (int v=north;v<=-47;v+=16) {
			int i=u,j=v;
			UnionTreasury.paint(new KingdomCanvas(1,i,j,(x,y,z,s)->{
				if ((x-i|z-j)>>>4!=0 || Math.abs(x)>19 || z< -96 || z> -47 || y< -27 || y>0)
					fail("Outside the vault at "+new BlockPos(x,y,z));
				if (y==0 && (Math.abs(x)<16 || z< -52)) fail("Changed the nave at "+new BlockPos(x,y,z));
				a[index(x,y+26,z+75)]=s;
			}));
		}
		return a;
	}

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		hall=draw(-32,-96);
	}

	// Uncarved underground cells retain the UnionCity stone. An absent write
	// cannot make a route through a solid wall pass the walkability checks.
	private static BlockState at(int x,int y,int z) {
		var b=hall[index(x,y,z)];
		return b==null?Blocks.STONE.defaultBlockState():b;
	}

	private static void walk(int x,int z) {
		assertFalse(at(x,0,z).isAir());
		for (int y=1;y<=3;y++) assertTrue(at(x,y,z).isAir(),new BlockPos(x,y,z)::toString);
	}

	@Test void bothFlightsMeetTheSameOpenGalleryWithoutCrossingTheCouncilAisle() {
		assertEquals(new BlockPos(-2304,58,2037),UnionTreasury.FLOOR);
		for (int side:new int[]{-1,1}) {
			assertEquals(UnionTreasury.FLOOR.offset(side*17,26,27),
					side<0?UnionTreasury.WEST_STAIR:UnionTreasury.EAST_STAIR);
			for (int x:new int[]{17*side,18*side}) {
				walk(x,1);
				assertTrue(at(x,0,1).is(Blocks.POLISHED_TUFF));
				for (int h=1;h<=26;h++) {
					int z=h+1;
					var floor=at(x,h,z);
					assertTrue(floor.getBlock() instanceof StairBlock);
					assertEquals(Direction.SOUTH,floor.getValue(StairBlock.FACING));
					assertEquals(Half.BOTTOM,floor.getValue(StairBlock.HALF));
					for (int y=h+1;y<=Math.min(26,h+4);y++)
						assertTrue(at(x,y,z).isAir(),new BlockPos(x,y,z)::toString);
				}
			}
			for (int i=0;i<=18;i++) walk(side*i,0);
			for (int z=-14;z<=14;z++) {
				walk(side*3,z);
				if (Math.abs(z)<13) walk(0,z);
			}
		}
	}

	@Test void theDoorHasAReleaseInsideAndTheExhibitsDoNotMintBullion() {
		assertEquals(new BlockPos(-2305,60,2023),UnionTreasury.LEVER);
		var lever=at(-1,2,-14);
		assertTrue(lever.is(Blocks.LEVER));
		assertEquals(Direction.SOUTH,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(AttachFace.WALL,lever.getValue(BlockStateProperties.ATTACH_FACE));
		assertTrue(at(-1,2,-15).is(Blocks.REDSTONE_LAMP));
		for (int y:new int[]{1,2}) {
			var door=at(0,y,-15);
			assertTrue(door.is(Blocks.IRON_DOOR));
			assertEquals(y==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,
					door.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		}
		assertTrue(at(0,1,-16).is(Blocks.STONE_PRESSURE_PLATE));
		assertTrue(at(0,2,-16).isAir());
		walk(0,-17);
		walk(0,-14);
		int jewels=0;
		for (int x:new int[]{-14,14}) for (int z:new int[]{-11,-4,4,11}) {
			assertTrue(at(x-x/14,3,z).is(Blocks.GLASS));
			for (var gem:UnionKeep.COLOURS) if (at(x,3,z).is(gem)) jewels++;
		}
		assertEquals(7,jewels);
		for (var b:hall) if (b!=null) assertFalse(b.is(Blocks.DIAMOND_BLOCK) || b.is(Blocks.EMERALD_BLOCK)
				|| b.is(Blocks.GOLD_BLOCK) || b.is(Blocks.NETHERITE_BLOCK));
	}

	@Test void theLampTreeHasThreeConnectedTiersAndTheCasesRemainAlignedAcrossChunks() {
		var shifted=draw(-22,-103);
		int lamps=0;
		for (int x=-19;x<=19;x++) for (int z=-21;z<=28;z++) for (int y=-1;y<=26;y++) {
			int i=index(x,y,z);
			if (hall[i]!=shifted[i]) fail("Seam at "+new BlockPos(x,y,z));
			if (!at(x,y,z).is(Blocks.LANTERN)) continue;
			boolean hung=at(x,y,z).getValue(BlockStateProperties.HANGING);
			assertFalse(at(x,hung?y+1:y-1,z).isAir(),new BlockPos(x,y,z)::toString);
			if (Math.abs(x)<=6 && Math.abs(z)<=6 && y<=15) {
				assertTrue(hung);
				lamps++;
			}
		}
		assertEquals(25,lamps);
		for (int z:new int[]{3,4,6}) {
			int y=z==3?7:z==4?11:15;
			assertTrue(at(0,y,z).is(Blocks.LANTERN));
			assertTrue(at(0,y+1,z).is(Blocks.IRON_CHAIN));
		}
	}
}
