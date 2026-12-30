package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SeaCascadeTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final int PLANE=33*71;
	private final BlockState[] cells=capture(-24,56);

	// A one-cell guard on each side keeps adjacency checks inside a row.
	private static int index(int x,int y,int z) {
		return (y+9)*PLANE+(z-59)*33+x+16;
	}

	private static BlockState[] capture(int west,int north) {
		var result=new BlockState[50*PLANE];
		for (int x=west;x<=15;x+=16) for (int z=north;z<=128;z+=16) {
			int a=x,b=z;
			SeaCascade.paint(new KingdomCanvas(3,a,b,(u,y,v,state)->{
				if ((u-a|v-b)>>>4!=0 || Math.abs(u)>15 || v<60 || v>128 || y< -9 || y>40)
					fail("Spilled outside the southern stair at "+u+", "+y+", "+v);
				if (v==60 && (u==0 || Math.abs(u)>4)) fail("Changed the circular threshold");
				if (state.isAir() || state.hasBlockEntity() || state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE))
					fail("Unstable material "+state);
				result[index(u,y,v)]=state;
			}));
		}
		return result;
	}

	private BlockState at(int x,int y,int z) {
		var state=cells[index(x,y,z)];
		return state!=null ? state : (y<=0 ? Blocks.WATER : Blocks.AIR).defaultBlockState();
	}

	private void expect(int x,int y,int z,Block block) {
		if (!at(x,y,z).is(block)) fail("Expected "+block+" at "+x+", "+y+", "+z+" found "+at(x,y,z));
	}

	private void solid(int x,int y,int z,Direction face) {
		var state=at(x,y,z);
		if (!state.getFluidState().isEmpty() || !state.isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z),face))
			fail("Missing "+face+" face at "+x+", "+y+", "+z+" found "+state);
	}

	private void walk(int x,int y,int z,boolean rising) {
		if (rising) {
			var step=at(x,y,z);
			assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==Direction.NORTH
					&& step.getValue(StairBlock.HALF)==Half.BOTTOM && step.getFluidState().isEmpty(),
					()->"Wrong step at "+x+", "+y+", "+z+" found "+step);
			solid(x,y-1,z,Direction.UP);
			expect(x,y+2,z+1,Blocks.AIR);
		} else solid(x,y,z,Direction.UP);
		for (int i=1;i<=3;i++) expect(x,y+i,z,Blocks.AIR);
	}

	@Test
	void walkEitherStairAllTheWayFromTheLakeWithoutJumping() {
		for (int lane=-1;lane<=1;lane++) {
			expect(lane,0,129,Blocks.WATER);
			int height=0;
			for (int z=128;z>=110;z--) {
				boolean rising=z==127 || z<=124 && z>=119;
				if (rising) height++;
				walk(lane,height,z,rising);
			}
			assertEquals(7,height);
			for (int s:new int[]{-1,1}) {
				for (int u=0;u<=10;u++) walk(u*s,height,111+lane,false);
				int y=height;
				for (int z=111;z>=63;z--) {
					boolean rising=z<=108 && z>=103 || z<=97 && z>=92 || z<=85 && z>=79;
					if (rising) y++;
					walk(9*s+lane,y,z,rising);
				}
				assertEquals(26,y);
				for (int u=10;u>=0;u--) walk(u*s,y,64+lane,false);
			}
			for (int z=66;z>=61;z--) walk(lane,26,z,false);
			if (lane!=0) walk(lane,26,60,false);
		}
		// The original centre stone is owned by the tower. Check the actual
		// painter order across the narrow join, with its flanking shoulders.
		BlockState[][] gate=new BlockState[3][4];
		var c=new KingdomCanvas(3,-8,56,(x,y,z,state)->{
			if (z==60 && Math.abs(x)<=1 && y>=26 && y<=29) gate[x+1][y-26]=state;
		});
		SeaVault.paint(c);
		SeaGarden.paint(c);
		SeaCascade.paint(c);
		for (var lane:gate) {
			assertTrue(lane[0]!=null && lane[0].isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP));
			for (int y=1;y<=3;y++) assertTrue(lane[y]==null || lane[y].isAir());
		}
	}

	@Test
	void sevenSourcesHaveClosedLipsAndUnbrokenFallingWaterIntoTheLake() {
		int sources=0,down=0;
		for (int x=-15;x<=15;x++) for (int z=60;z<=128;z++) for (int y=1;y<=40;y++) {
			var state=at(x,y,z);
			if (state.getFluidState().isEmpty()) continue;
			expect(x,y,z,Blocks.WATER);
			if (state.getFluidState().isSource()) {
				sources++;
				assertTrue(z==67 && Math.abs(x)<=2 && y==26 || z==70 && Math.abs(x)==5 && y==24);
				for (var dir:Direction.Plane.HORIZONTAL) {
					int u=x+dir.getStepX(),v=z+dir.getStepZ();
					if (!at(u,y,v).is(Blocks.WATER)) solid(u,y,v,dir.getOpposite());
				}
			} else {
				down++;
				assertTrue(state.getFluidState().isFalling());
				assertEquals(8,state.getValue(BlockStateProperties.LEVEL).intValue());
				expect(x,y+1,z,Blocks.WATER);
			}
			expect(x,y-1,z,Blocks.WATER);
			if (y==1) assertTrue(at(x,0,z).getFluidState().isSource());
			else assertFalse(at(x,y-1,z).getFluidState().isSource());
		}
		assertEquals(7,sources);
		assertEquals(171,down);
	}

	@Test
	void swimmersCanReachTheFallsBreatheBehindTheCurtainAndExitNorth() {
		for (int x=-2;x<=2;x++) {
			for (int z=68;z<=108;z++) for (int y=-4;y<=4;y++) expect(x,y,z,y<=0 ? Blocks.WATER : Blocks.AIR);
			for (int y=1;y<=26;y++) expect(x,y,67,Blocks.WATER);
			for (int y=1;y<=23;y++) expect(x,y,66,Blocks.AIR);
			expect(x,27,67,Blocks.AIR);
			expect(x,28,67,Blocks.AIR);
			walk(x,26,66,false);
		}
	}

	@Test
	void stairIceAndStoneAreRootedWithoutDependingOnWaterOrChunkCuts() {
		var other=capture(-16,48);
		int[] queue=new int[other.length];
		int count=0,end=0;
		for (int i=0;i<other.length;i++) {
			if (other[i]!=cells[i]) fail("Unstable chunk join at "+i);
			if (other[i]==null || other[i].is(Blocks.WATER)) {
				other[i]=null;
				continue;
			}
			count++;
			if (i<PLANE) {
				queue[end++]=i;
				other[i]=null;
			}
		}
		int[] dirs={1,-1,33,-33,PLANE,-PLANE};
		for (int head=0;head<end;head++) for (int offset:dirs) {
			int next=queue[head]+offset;
			if (next<0 || next>=other.length || other[next]==null) continue;
			other[next]=null;
			queue[end++]=next;
		}
		assertEquals(count,end,"Detached section of the approach");
	}
}
