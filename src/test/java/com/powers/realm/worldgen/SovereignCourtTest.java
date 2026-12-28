package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SovereignCourtTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void formerSettlementsAndUnvisitedPlainsContainOnlyTheDormantFloor() {
		for (var realm : new RealmAtlas[]{RealmAtlas.DARK, RealmAtlas.LIGHT}) {
			for (var d : realm.districts()) {
				plain(realm, d.x(), d.z());
				plain(realm, d.gateX(), d.gateZ());
			}
			for (int x : new int[]{-1456,0,704,1440}) {
				for (int z : new int[]{-960,0,528,1024}) plain(realm,x,z);
			}
		}
	}

	@Test
	void bothLightsRemainVisibleBeyondTheEarlierButtresses() {
		for (int centre : new int[]{57,117,-57,-117}) {
			int face=SovereignCourt.Z-229;
			int x=SovereignCourt.X+centre;
			var seen=new java.util.HashMap<net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block>();
			SovereignCourt.paint(new RealmLandscape(RealmAtlas.DARK,x-8,face-10,
					(a,h,b,state) -> {
						if (h==79 && !state.isAir()) seen.put(new net.minecraft.core.BlockPos(a,h,b),state.getBlock());
					},Blocks.SEA_LANTERN),Blocks.COAL_BLOCK.defaultBlockState());
			for(int offset : new int[]{-4,4}) {
				for (int depth=6;depth<=9;depth++) {
					assertTrue(!seen.containsKey(new net.minecraft.core.BlockPos(x+offset,79,face-depth)));
				}
				assertSame(Blocks.STAINED_GLASS.orange(),seen.get(new net.minecraft.core.BlockPos(x+offset,79,face-3)));
			}
		}
	}

	@Test
	void bothSeatsKeepTheStreetUnderTheirFullyWalkableStairs() {
		for (boolean dark:new boolean[]{true,false}) {
			var realm=dark ? RealmAtlas.DARK : RealmAtlas.LIGHT;
			int north=dark ? 106 : -6;
			var walk=new BlockState[21][36][21];
			for (int i=-16;i<=0;i+=16) for(int j=north;j<north+36;j+=16) {
				var scene=new RealmLandscape(realm,SovereignCourt.X+i,SovereignCourt.Z+j,(x,y,z,state)->{
					int u=x-SovereignCourt.X,v=z-SovereignCourt.Z-north;
					if (Math.abs(u)<=10 && v<36 && y>=64 && y<=84)
						walk[10+u][v][y-64]=state;
				},Blocks.SEA_LANTERN);
				SovereignCourt.paint(scene,Blocks.COAL_BLOCK.defaultBlockState());
			}
			for (int z=dark ? 110 : 0;z<=(dark ? 136 : 27);z++)
				for (int x=-2;x<=2;x++) tread(walk[10+x][z-north],0,null);
			for (int s:new int[]{-1,1}) {
				if (dark) {
					for(int z=110;z<=114;z++) tread(walk[10+s*4][z-north],z-109,Direction.SOUTH);
					for(int x=0;x<=4;x++) tread(walk[10+s*x][116-north],5,null);
				} else {
					assertTrue(walk[10+4*s][13-north][2].is(Blocks.STAINED_GLASS.yellow()));
					assertTrue(walk[10+5*s][13-north][2].is(Blocks.SEA_LANTERN));
					for(int z=26;z>=20;z--) tread(walk[10+s*4][z-north],27-z,Direction.NORTH);
					for(int z=19;z>=14;z--) tread(walk[10+s*4][z-north],7,null);
					for(int x=0;x<=4;x++) tread(walk[10+s*x][15-north],7,null);
				}
			}
			if (dark) {
				for(int z=114;z<=128;z++) tread(walk[10][z-north],5,null);
			} else {
				for(int z=13;z>=7;z--) tread(walk[10][z-north],21-z,Direction.NORTH);
				for(int z=6;z>=0;z--) tread(walk[10][z-north],14,null);
			}
		}
	}

	private static void tread(BlockState[] column, int y, Direction direction) {
		assertTrue(column[y]!=null && !column[y].isAir(),"missing floor at "+y);
		if (direction!=null) assertSame(direction,column[y].getValue(StairBlock.FACING));
		for(int k=1;k<=3;k++) assertTrue(column[y+k]==null || column[y+k].isAir(),"blocked at "+(y+k));
	}

	private void plain(RealmAtlas realm,int x,int z) {
		var floor = Blocks.COAL_BLOCK.defaultBlockState();
		var count = new int[256];
		var scene = new RealmLandscape(realm,x,z,(a,h,b,state) -> {
			assertTrue(a>=x && a<x+16 && b>=z && b<z+16);
			assertSame(floor,state);
			int i=(a-x)*16+b-z;
			assertEquals(53+count[i]++,h);
		},Blocks.SEA_LANTERN);
		SovereignCourt.paint(scene,floor);
		for (int height : count) assertEquals(12,height);
	}
}
