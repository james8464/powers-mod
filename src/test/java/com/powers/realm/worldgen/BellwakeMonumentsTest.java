package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BellwakeMonumentsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private record Tile(RealmAtlas realm,int x,int z) {
		BlockState[] draw() {
			BlockState[] data=new BlockState[256*150];
			var grid=new RealmLandscape(realm,x,z,(wx,y,wz,state) -> {
				int h=y-RealmLandscape.FLOOR;
				if (h>=0 && h<150) data[h*256+(wx-x)*16+wz-z]=state;
			},Blocks.SEA_LANTERN);
			grid.paint();
			return data;
		}
	}

	private final Map<Tile,BlockState[]> tiles=new HashMap<>();

	private BlockState state(RealmAtlas realm,int u,int h,int v) {
		int x=BellwakeRoad.X+u,z=BellwakeRoad.Z+v;
		var tile=new Tile(realm,x&~15,z&~15);
		BlockState s=tiles.computeIfAbsent(tile,Tile::draw)[h*256+(x&15)*16+(z&15)];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	private void step(int x,int h,int z) {
		assertFalse(state(RealmAtlas.BETWEEN,x,h,z).isAir());
		for (int y=1;y<=2;y++) {
			assertTrue(state(RealmAtlas.BETWEEN,x,h+y,z).isAir(),"Headroom at "+x+","+h+","+z);
		}
	}

	@Test
	void theTwoBanksJoinAcrossTheMillBridgeAndIntoTheBondedStore() {
		for (int side : new int[]{-1,1}) {
			int x=side<0 ? -24 : 25;
			for (int n=0;n<13;n++) {
				int z=81+side*(17-n);
				step(x,n+1,z);
				assertEquals(side<0 ? Direction.SOUTH : Direction.NORTH,
						state(RealmAtlas.BETWEEN,x,n+1,z).getValue(StairBlock.FACING));
			}
			for (int i=0;i<=4;i++) step(x,13,81+side*i);
		}
		for (int x=-39;x<=46;x++) step(x,13,81);
		for (int z=81;z<=98;z++) step(42,13,z);
		for (int x=42;x<=54;x++) step(x,13,98);
	}

	@Test
	void millSailsFaceAnOpenCanalWalk() {
		assertTrue(state(RealmAtlas.BETWEEN,59,59,121).is(Blocks.SEA_LANTERN));
		for (int z=40;z<=125;z++) {
			for (int h=1;h<=3;h++) assertTrue(state(RealmAtlas.BETWEEN,0,h,z).isAir());
		}
	}
}
