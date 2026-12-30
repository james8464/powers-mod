package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class HoneyHillTest {
	private static final int X=ColourKingdom.ORANGE.x()+322,Z=ColourKingdom.ORANGE.z()-62;
	private static final BlockState[] cells=new BlockState[81*81*48];

	private static int index(int x,int y,int z) {
		return ((y+12)*81+z+21)*81+x+40;
	}

	@BeforeAll static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=(X-40)&~15;a<=X+40;a+=16) for (int b=(Z-21)&~15;b<=Z+59;b+=16) {
			int west=a,north=b;
			var l=new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
				if (((x-west|z-north)>>>4)!=0) fail("Chunk overrun at "+new BlockPos(x,y,z));
				if (Math.abs(x-X)<=40 && y>=72 && y<=119 && z>=Z-21 && z<=Z+59)
					cells[index(x-X,y-84,z-Z)]=state;
			},Blocks.SEA_LANTERN);
			assertTrue(KingdomLandscape.paint(l));
		}
	}

	private static BlockState at(int x,int y,int z) {
		var state=cells[index(x,y,z)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private static void expect(int x,int y,int z,Block block) {
		if (!at(x,y,z).is(block))
			fail("Expected "+block+" at "+new BlockPos(x+X,84+y,z+Z)+", saw "+at(x,y,z));
	}

	private static void walk(int x,int y,int z,Direction up) {
		var b=at(x,y,z);
		if (up!=null) {
			if (!(b.getBlock() instanceof StairBlock)) fail("Missing stair at "+new BlockPos(x,y,z));
			assertEquals(up,b.getValue(StairBlock.FACING));
		} else if (!b.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP))
			fail("Missing paving at "+new BlockPos(x,y,z));
		expect(x,y+1,z,Blocks.AIR);
		expect(x,y+2,z,Blocks.AIR);
	}

	@Test void threeCanClimbFromTheEastGateRoadToEveryDoorstep() {
		int h=-8;
		for (int d=5;d<=42;d++) {
			assertTrue(Math.abs(HoneyHill.bend(d)-HoneyHill.bend(d-1))<=1);
			boolean rise=switch (d) {
				case 10,13,19,20,29,31,38,40 -> true;
				default -> false;
			};
			if (rise) h++;
			for (int s=-1;s<=1;s++) walk(HoneyHill.bend(d)+s,h,62-d,rise?Direction.NORTH:null);
		}
		for (int x=-28;x<=29;x++) for (int z=17;z<=21;z++) {
			boolean step=x== -17 || x== -16 || x==15 || x==16;
			int y=x< -17? -2:x== -17? -1:x<15?0:x==15?1:2;
			walk(x,y,z,step?Direction.EAST:null);
		}
		for (int x:new int[]{-22,-8,8,25}) {
			int y=x< -20? -2:x>20?2:0;
			for (int z=8;z<=17;z++) for (int i=-1;i<=1;i++) walk(x+i,y,z,null);
		}
	}

	@Test void bothFlightsReachTheRearWalkAndThreeIndependentLevers() {
		for (int i=0;i<3;i++) {
			int h=i*9;
			assertEquals(new BlockPos(1489,86+h,-4274),HoneyHill.switchAt(i));
			expect(7,h+2,4,Blocks.LEVER);
			expect(6,h+2,4,Blocks.POLISHED_BLACKSTONE);
			var lever=at(7,h+2,4);
			assertEquals(Direction.EAST,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(AttachFace.WALL,lever.getValue(BlockStateProperties.ATTACH_FACE));
			assertFalse(lever.getValue(BlockStateProperties.POWERED));
			for (int z=-8;z<=6;z++) {
				walk(8,h,z,null);
				walk(-7,h,z,null);
			}
			for (int z=-8;z<=-7;z++) for (int x=-10;x<=9;x++) walk(x,h,z,null);
			for (int x=-10;x<=-9;x++) {
				walk(x,h,5,null);
				walk(x,h,-5,null);
				walk(x,h,-6,null);
				if (i<2) for (int step=1;step<=9;step++) walk(x,h+step,5-step,Direction.NORTH);
			}
			for (int s:CrownLandmarks.SIDES) for (int t:CrownLandmarks.SIDES) {
				for (int y=2;y<=7;y++) {
					expect(12*s,h+y,7*t,Blocks.END_ROD);
					expect(12*s,h+y,8*t,Blocks.END_ROD);
					expect(10*s,h+y,10*t,Blocks.END_ROD);
					expect((t<0?9:11)*s,h+y,10*t,Blocks.END_ROD);
				}
			}
		}
	}

	@Test void aSingleOpenCellSpansAllThreeLevels() {
		for (int y=1;y<=25;y++) {
			for (int x=-4;x<=4;x++) expect(x,y,6,Blocks.TINTED_GLASS);
			boolean silhouette=false;
			for (int x=-4;x<=4;x++) for (int z=-2;z<=4;z++) {
				var b=at(x,y,z);
				if (b.is(Blocks.OBSIDIAN) || b.is(Blocks.CONCRETE.black())) silhouette=true;
			}
			assertTrue(silhouette,"Gap in captive at height "+y);
		}
		for (int s:CrownLandmarks.SIDES) expect(s,21,3,Blocks.PEARLESCENT_FROGLIGHT);
	}

	@Test void theHivesAndBothLoftsHaveAccess() {
		expect(-34,-1,14,Blocks.BEEHIVE);
		for (int y=-1;y<=4;y++) expect(-18,y,7,Blocks.LADDER);
		walk(-19,4,7,null);
		for (int z=-6;z<=-5;z++) {
			walk(20,2,z,null);
			for (int i=1;i<=7;i++) walk(20+i,2+i,z,Direction.EAST);
			walk(28,9,z,null);
		}
		expect(25,27,12,Blocks.CHISELED_COPPER.waxed().unaffected());
	}
}
