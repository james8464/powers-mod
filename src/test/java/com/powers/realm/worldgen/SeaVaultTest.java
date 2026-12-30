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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SeaVaultTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final int PLANE=128*128;
	private final BlockState[] vault=generate(-72);

	// Capture the real chunk cuts about (3160,8), and an offset version to
	// catch decorative overhangs cut off by a premature "near" check.
	private static BlockState[] generate(int first) {
		BlockState[] states=new BlockState[88*PLANE];
		for (int x=first;x<=60;x+=16) for (int z=first;z<=60;z+=16) {
			int a=x,b=z;
			SeaVault.paint(new KingdomCanvas(3,x,z,(u,y,v,state)->{
				if ((u-a|v-b)>>>4!=0 || u*u+v*v>3600 || y< -9 || y>78)
					fail("Escaped the vault at "+u+", "+y+", "+v);
				if (y<=0 && state.isAir() || y>0 && !state.getFluidState().isEmpty())
					fail("Changed the waterline at "+u+", "+y+", "+v+" with "+state);
				states[index(u,y,v)]=state.isAir() ? null : state;
			}));
		}
		return states;
	}

	private static int index(int x,int y,int z) {
		return (y+9)*PLANE+(z+64)*128+x+64;
	}

	private BlockState at(int x,int y,int z) {
		var state=vault[index(x,y,z)];
		if (state!=null) return state;
		return (y<=0 ? Blocks.WATER : Blocks.AIR).defaultBlockState();
	}

	private void expect(int x,int y,int z,Block b) {
		var state=at(x,y,z);
		if (!state.is(b)) fail("Expected "+b+" at "+x+", "+y+", "+z+", found "+state);
	}

	private void floor(int x,int y,int z) {
		if (!at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,z),Direction.UP))
			fail("No floor at "+x+", "+y+", "+z);
	}

	private void stair(int x,int y,int z,Direction uphill) {
		var state=at(x,y,z);
		assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==uphill
				&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Stair at "+x+", "+y+", "+z+" is "+state);
		floor(x,y-1,z);
		expect(x,y+1,z,Blocks.AIR);
		expect(x,y+2,z,Blocks.AIR);
		expect(x-uphill.getStepX(),y+2,z-uphill.getStepZ(),Blocks.AIR);
	}

	@Test
	void everyEntranceReachesTheCrystalAndBothSidesOfItsWindowGallery() {
		for (var out:Direction.Plane.HORIZONTAL) {
			int a=out.getStepX(),b=out.getStepZ();
			for (int u=-1;u<=1;u++) {
				for (int v=1;v<=60;v++) {
					if (v==60 && u!=0) continue;
					int x=a*v-b*u,z=b*v+a*u;
					if (v>=5 && v<=7) {
						stair(x,34-v,z,out.getOpposite());
						continue;
					}
					int y=v<5 ? 29 : 26;
					floor(x,y,z);
					for (int i=1;i<=2;i++) {
						if (v==39 && z==-1) expect(x,y+i,z,Blocks.LADDER);
						else expect(x,y+i,z,Blocks.AIR);
					}
				}
				for (int s:new int[]{-1,1}) {
					int lane=s*15+u;
					for (int v=45;v<=48;v++) stair(a*v-b*lane,v-18,b*v+a*lane,out);
					floor(a*49-b*lane,30,b*49+a*lane);
					for (int y=31;y<=32;y++) expect(a*49-b*lane,y,b*49+a*lane,Blocks.AIR);
				}
			}
			int x=out.getStepX(),z=out.getStepZ();
			expect(x,32,z,Blocks.END_ROD);
			assertEquals(out,at(x,32,z).getValue(BlockStateProperties.FACING));
		}
		expect(0,30,0,Blocks.EMERALD_BLOCK);
		expect(0,31,0,Blocks.END_ROD);
		expect(0,32,0,Blocks.CHEST);
		assertEquals(Direction.UP,at(0,31,0).getValue(BlockStateProperties.FACING));
		assertEquals(Direction.SOUTH,at(0,32,0).getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int y=33;y<39;y++) expect(0,y,0,Blocks.AIR);
		expect(0,41,0,Blocks.SEA_LANTERN);
	}

	@Test
	void guardianCanMoveUnderTheLampAndBothCrownClimbsStayOpen() {
		for (int x=-23;x<=23;x++) for (int z=-23;z<=23;z++) {
			if (x*x+z*z>529 || Math.max(Math.abs(x),Math.abs(z))<=7) continue;
			floor(x,26,z);
			for (int y=27;y<=36;y++) expect(x,y,z,Blocks.AIR);
		}
		for (int x=-55;x<=55;x++) for (int z=-55;z<=55;z++) {
			int r=x*x+z*z;
			if (r>3025 || Math.abs(Math.abs(x)-39)<=1 && Math.abs(z)<=1) continue;
			floor(x,78,z);
			if (r<=320) expect(x,78,z,Blocks.GLASS);
		}
		for (int mid:new int[]{-39,39}) {
			for (int y=27;y<=78;y++) {
				for (int x=mid-1;x<=mid+1;x++) for (int z=-1;z<=1;z++) {
					if (x==mid && z==-1) {
						expect(x,y,z,Blocks.LADDER);
						assertEquals(Direction.SOUTH,at(x,y,z).getValue(BlockStateProperties.HORIZONTAL_FACING));
						assertTrue(at(x,y,-2).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,y,-2),Direction.SOUTH));
					} else expect(x,y,z,Blocks.AIR);
				}
			}
		}
		// One different discovery in each chapel, never another treasure chest.
		expect(31,27,33,Blocks.CARTOGRAPHY_TABLE);
		expect(-28,28,29,Blocks.BELL);
		expect(-29,28,-29,Blocks.WATER_CAULDRON);
		expect(29,30,-34,Blocks.COPPER_LANTERN.waxed().weathered());
	}

	@Test
	void ferryAndDiversCanCrossThroughAllFourBays() {
		for (int x=-60;x<=60;x++) for (int z=-3;z<=3;z++) {
			for (int y=-7;y<=5;y++) {
				var block=y<=0 ? Blocks.WATER : Blocks.AIR;
				expect(x,y,z,block);
				expect(z,y,x,block);
			}
		}
		expect(0,9,0,Blocks.SEA_LANTERN);
		expect(0,10,0,Blocks.DARK_PRISMARINE);
	}

	@Test
	void allStoneworkJoinsThePiersAcrossChunkBoundaries() {
		var shifted=generate(-64);
		int count=0,chests=0;
		for (int i=0;i<shifted.length;i++) {
			if (shifted[i]!=vault[i]) fail("Different chunk edge at "+position(i));
			if (shifted[i]==null) continue;
			count++;
			if (shifted[i].is(Blocks.CHEST)) chests++;
		}
		assertEquals(1,chests);
		int[] queue=new int[count];
		int[] steps={1,-1,128,-128,PLANE,-PLANE};
		queue[0]=index(12,-9,50);
		assertTrue(shifted[queue[0]]!=null);
		shifted[queue[0]]=null;
		int end=1;
		for (int head=0;head<end;head++) for (int step:steps) {
			int i=queue[head]+step;
			if (i<0 || i>=shifted.length || shifted[i]==null) continue;
			shifted[i]=null;
			queue[end++]=i;
		}
		if (count!=end) for (int i=0;i<shifted.length;i++) {
			if (shifted[i]!=null) fail("Unattached "+shifted[i]+" at "+position(i));
		}
	}

	private static BlockPos position(int i) {
		return new BlockPos((i&127)-64,i/PLANE-9,(i>>7&127)-64);
	}
}
