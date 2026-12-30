package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ReefLandingTest {
	private static final int WIDTH=55,LAYER=WIDTH*49;
	private static BlockState[] cells;

	@BeforeAll static void setup() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		cells=capture(-24,120);
	}

	private static int index(int x,int y,int z) {
		return (y+11)*LAYER+(z-135)*WIDTH+x+19;
	}

	private static BlockState[] capture(int left,int north) {
		var tile=new BlockState[52*LAYER];
		for (int a=left;a<=34;a+=16) for (int b=north;b<=182;b+=16) {
			int x=a,z=b;
			ReefLanding.paint(new KingdomCanvas(3,a,b,(u,y,v,s)->{
				if ((u-x|v-z)>>>4!=0 || u< -17 || u>34 || v<136 || v>182 || y< -10 || y>39)
					fail("Coral beyond its plot at "+u+", "+y+", "+v);
				if (s.hasBlockEntity() || s.getBlock() instanceof FallingBlock || s.is(Blocks.AMETHYST_BLOCK))
					fail("Unsafe coral material "+s);
				if (y<=0 && s.isAir() || y>0 && !s.getFluidState().isEmpty()) fail("Moved the waterline");
				if (s.hasProperty(BlockStateProperties.WATERLOGGED) &&
						s.getFluidState().isSourceOfType(Fluids.WATER)!=(y<=0)) fail("Dry underwater detail "+s);
				tile[index(u,y,v)]=s;
			}));
		}
		return tile;
	}

	private static BlockState at(int x,int y,int z) {
		var block=cells[index(x,y,z)];
		return block!=null?block:(y<=0?Blocks.WATER:Blocks.AIR).defaultBlockState();
	}

	private static void passage(int x,int y,int z,Direction ascent) {
		var block=at(x,y,z);
		var pos=new BlockPos(x,y,z);
		if (ascent!=null) {
			if (!(block.getBlock() instanceof StairBlock) || block.getValue(StairBlock.FACING)!=ascent
					|| block.getValue(StairBlock.HALF)!=Half.BOTTOM) fail("Bad tread at "+pos+" "+block);
			assertTrue(at(x,y-1,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos.below(),Direction.UP));
		} else if (!block.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP)) fail("Missing step at "+pos);
		for (int i=1;i<=4;i++) if (!at(x,y+i,z).isAir()) fail("Blocked at "+pos.above(i));
	}

	@Test void theDiveOpensDirectlyOntoDeepWater() {
		assertEquals(new BlockPos(3160,87,164),ReefLanding.SPAWN);
		assertTrue(at(0,23,156).is(Blocks.PEARLESCENT_FROGLIGHT));
		for (int x=-2;x<=2;x++) {
			for (int z=152;z<=159;z++) passage(x,23,z,null);
			for (int z=136;z<=151;z++) {
				for (int y=-9;y<=0;y++) assertTrue(at(x,y,z).is(Blocks.WATER));
				for (int y=1;y<=39;y++) assertTrue(at(x,y,z).isAir());
			}
		}
	}

	@Test void allThreeLanesDescendToTheCaveAndSwimmersCanRejoin() {
		for (int side=-1;side<=1;side++) {
			for (int z=158;z<=160;z++) passage(-2+side,23,z,null);
			for (int i=0;i<4;i++) passage(-2+side,23-i,161+i,Direction.NORTH);
			for (int z=165;z<=167;z++) passage(-2+side,19,z,null);
			for (int i=0;i<7;i++) passage(-4-i,19-i,166+side,Direction.EAST);
			for (int z=165;z<=167;z++) passage(-12+side,12,z,null);
			for (int i=0;i<7;i++) passage(-12+side,12-i,164-i,Direction.SOUTH);
			for (int z=155;z<=157;z++) passage(-12+side,5,z,null);
			for (int i=0;i<3;i++) passage(-14-i,5-i,156+side,Direction.EAST);
		}
		for (int z=154;z<=158;z++) passage(-17,2,z,null);
		for (int x=-17;x<=-16;x++) {
			for (int y=-2;y<=0;y++) assertTrue(at(x,y,151).is(Blocks.WATER));
			passage(x,1,152,Direction.SOUTH);
			passage(x,2,153,Direction.SOUTH);
			passage(x,2,154,null);
		}
	}

	@Test void allTheForksAreRootedAcrossChunkSeams() {
		var other=capture(-32,128);
		int[] queue=new int[cells.length];
		int n=0,solid=0;
		for (int i=0;i<cells.length;i++) {
			if (cells[i]!=other[i]) fail("A chunk boundary cut the branch at "+i);
			if (other[i]==null || other[i].isAir()) continue;
			solid++;
			if (i<2*LAYER) {
				queue[n++]=i;
				other[i]=null;
			}
		}
		int[] neighbours={1,-1,WIDTH,-WIDTH,LAYER,-LAYER};
		for (int i=0;i<n;i++) for (int d:neighbours) {
			int j=queue[i]+d;
			if (other[j]==null || other[j].isAir()) continue;
			queue[n++]=j;
			other[j]=null;
		}
		assertEquals(solid,n,"Disconnected coral");
	}
}
