package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class HouseLayoutTest {
	private static final int[][] FOOTPRINTS = {{4,5}, {5,6}, {6,6}, {7,7}, {11,10}};

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void doorwaysAndTwoWideStairsStayOpenAcrossHouseStyles() {
		for (int[] size : FOOTPRINTS) {
			int w=size[0], d=size[1];
			Volume lot=new Volume(-w-1,w+1,-d-1,d+2);
			for (int colour=0; colour<7; colour++) {
				for (int levels=1; levels<=3; levels++) {
					for (int seed=0; seed<8; seed++) {
						for (var plan : HousePlan.values()) checkHouse(lot,w,d,colour,levels,seed,plan);
					}
				}
			}
		}
	}

	private static void checkHouse(Volume lot, int w, int d, int colour, int levels, int seed, HousePlan plan) {
		String name="house "+colour+" "+w+"x"+d+" levels "+levels+" style "+seed+" "+plan;
		lot.compare(name,colour,p -> plan.raise(p,w,d,levels,seed));
		boolean terrace=colour==1 && seed%4!=0;
		for (int level=0; level<levels; level++) {
			int y=level*6;
			for (int z=1; z<=d+1; z++) {
				if (z<=d) assertNotNull(lot.block(0,y,z),name);
				lot.clear(0,y,z);
			}
			if (level==levels-1 && !terrace) continue;
			for (int x=-w+1; x<=-w+2; x++) {
				lot.clear(x,y,4);
				for (int step=0; step<6; step++) {
					int h=y+1+step, z=3-step;
					BlockState stair=lot.block(x,h,z);
					assertNotNull(stair,name);
					assertTrue(stair.is(Blocks.SPRUCE_STAIRS),name);
					assertEquals(Direction.NORTH,stair.getValue(StairBlock.FACING),name);
					lot.clear(x,h,z);
				}
				assertNotNull(lot.block(x,y+6,-3),name);
				lot.clear(x,y+6,-3);
			}
		}
	}

	@Test
	void mansardWorkroomsKeepFullHeadroomOnBothStepsAndAtTheLanding() {
		for(int[] size:FOOTPRINTS) {
			int w=size[0],d=size[1];
			Volume lot=new Volume(-w-1,w+1,-d-1,d+2);
			for(int city=0;city<7;city++) for(int seed=0;seed<12;seed++) {
				if (!HouseLoft.fits(city,w,12,seed,false)) continue;
				int key=seed;
				lot.compare("loft "+city+" "+key,city,p->HousePlan.HALL.raise(p,w,d,2,key));
				for(int x=1-w;x<=2-w;x++) {
					for(int step=0;step<6;step++) {
						assertTrue(lot.block(x,7+step,3-step).is(Blocks.SPRUCE_STAIRS));
						lot.clear(x,7+step,3-step);
					}
					lot.clear(x,12,-3);
				}
				for(int x=1-w;x<=0;x++) lot.clear(x,12,-3);
				for(int z=-3;z<=d-2;z++) lot.clear(0,12,z);
			}
		}
	}

	@Test
	void southRoadGardensFrameTheWindowsAndKeepTheEntriesOpen() {
		Volume bank=new Volume(-24,24,85,216);
		checkBank(bank,0,0,-1);
		for (int z:new int[]{194,196}) {
			assertTrue(bank.block(-7,1,z).is(Blocks.ROSE_BUSH));
			assertEquals(DoubleBlockHalf.UPPER,bank.block(-7,2,z).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		}
		assertTrue(bank.block(-6,1,195).is(Blocks.IRON_BARS));
		bank.clear(-7,1,195);
		assertEquals(Direction.Axis.X,bank.block(-7,1,188).getValue(BlockStateProperties.AXIS));
		for(int x=-8;x<=-3;x++) bank.clear(x,0,192);

		checkBank(bank,6,0,1);
		assertTrue(bank.block(7,1,179).is(Blocks.LOOM));
		assertEquals(3,bank.block(7,1,177).getValue(BlockStateProperties.LEVEL_CAULDRON));
		assertTrue(bank.block(5,1,172).is(Blocks.CHERRY_STAIRS));
		for(int x=3;x<=8;x++) bank.clear(x,0,175);
	}

	@Test
	void avenueFrontsLeaveBothTravelLanesAndAllPostApproachesOpen() {
		Volume bank=new Volume(-24,24,85,216);
		for (int colour=0; colour<7; colour++) {
			for (int side=0; side<4; side++) {
				for (int sign : new int[]{-1,1}) checkBank(bank,colour,side,sign);
			}
		}
	}

	private static void checkBank(Volume bank, int colour, int side, int sign) {
		int seed=17*colour+31*side+13*sign+16;
		String name="avenue "+colour+" side "+side+" bank "+sign;
		bank.compare(name,colour,p -> VillageFronts.bank(p,sign,side,seed));
		HouseFurnitureTest.verifySupport(name,bank.blocks,bank.width,bank.area,bank.left,-1,bank.front);
		for (int z=86; z<=216; z++) for (int x=-2; x<=2; x++) bank.clear(x,0,z);
		for (int x=3; x<=6; x++) {
			bank.clear(-x,0,124);
			bank.clear(x,0,135);
			bank.clear(x,0,201);
		}
	}

	// Render twice into reusable buffers. The second grid moves seams inside windows and roofs.
	private static final class Volume {
		private final int left, right, front, back, width, area;
		private final BlockState[] blocks, shifted;
		private String name;

		Volume(int left, int right, int front, int back) {
			this.left=left;
			this.right=right;
			this.front=front;
			this.back=back;
			width=right-left+1;
			area=width*(back-front+1);
			blocks=new BlockState[area*41]; // Includes the bed of the water gardens at y=-1.
			shifted=new BlockState[blocks.length];
		}

		void compare(String name, int colour, Consumer<KingdomLot> build) {
			this.name=name;
			paint(blocks,colour,0,build);
			paint(shifted,colour,7,build);
			assertEquals(-1,Arrays.mismatch(blocks,shifted),name+" shifted chunk seam");
		}

		private void paint(BlockState[] out, int colour, int offset, Consumer<KingdomLot> build) {
			Arrays.fill(out,null);
			int west=((left+offset)&~15)-offset, north=((front+offset)&~15)-offset;
			RealmLandscape.Painter write=(x,y,z,state) -> out[at(x,y,z)]=state;
			for (int x=west; x<=right; x+=16) for (int z=north; z<=back; z+=16)
				build.accept(new KingdomLot(new KingdomCanvas(colour,x,z,write),0,0,0));
		}

		private int at(int x, int y, int z) {
			if (x<left || x>right || z<front || z>back || y< -1 || y>39)
				fail(name+" outside plot at "+x+","+y+","+z);
			return (y+1)*area+(z-front)*width+x-left;
		}

		BlockState block(int x, int y, int z) {
			return blocks[at(x,y,z)];
		}

		void clear(int x, int y, int z) {
			for (int h=y+1; h<=y+2; h++) {
				var b=block(x,h,z);
				if (b!=null && !b.isAir()) fail(name+" blocked at "+x+","+h+","+z+" by "+b);
			}
		}
	}
}
