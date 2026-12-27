package com.powers.realm.worldgen;

import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** Sample the actual finished plots, including the road apron, in all four orientations. */
class KingdomWorkshopsTest {
	private static final int WIDTH=65, AREA=WIDTH*WIDTH;
	private static final int[] TURN={0,1,2,3,0,2,1};
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static int at(int x,int y,int z) {
		return (y+5)*AREA+(x+32)*WIDTH+z+32;
	}

	private static void draw(BlockState[] out,int city,int turn,int offset) {
		Arrays.fill(out,null);
		for (int u=-32-offset;u<=32;u+=16) for (int v=-32-offset;v<=32;v+=16) {
			var canvas=new KingdomCanvas(city,u,v,(x,y,z,state) -> {
				if (Math.abs(x)>31 || Math.abs(z)>31 || y< -5 || y>60)
					fail(city+" escaped workshop at "+x+","+y+","+z);
				out[at(x,y,z)]=state;
			});
			KingdomStreets.landmark(new KingdomLot(canvas.finished(),0,0,turn));
		}
	}

	@Test
	void eachWorkshopIsDistinctAndStableAcrossChunkBoundaries() {
		var a=new BlockState[66*AREA];
		var b=new BlockState[a.length];
		var distinct=new HashSet<Integer>();
		for (int city=0;city<7;city++) {
			for (int turn=0;turn<4;turn++) {
				draw(a,city,turn,0);
				for (int shift : new int[]{3,7,12}) {
					draw(b,city,turn,shift);
					assertEquals(-1,Arrays.mismatch(a,b),city+" rotation "+turn+" offset "+shift);
				}
				if (turn==TURN[city]) assertTrue(distinct.add(Arrays.hashCode(a)));
			}
			draw(a,city,0,0);
			for (int z=24;z<=31;z++) for (int x=0;x<=1;x++) {
				assertNotNull(a[at(x,0,z)]);
				clear(a,x,0,z);
			}
			switch (city) {
				case 0 -> { for (int i=0;i<6;i++) clear(a,-19,i+1,-5-i); }
				case 1 -> { for (int i=0;i<7;i++) {
					clear(a,-18,i+1,-8-i);
					clear(a,-15,i+8,-15+i);
				}}
				case 2 -> { for (int i=0;i<5;i++) clear(a,-12,i+1,17-i); }
				case 3 -> {
					assertTrue(a[at(-7,7,11)].is(Blocks.CHISELED_TUFF));
					for (int z=-9;z<=9;z++) assertTrue(a[at(-7,7,z)].is(
							z==-6 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.DARK_OAK_WOOD),"Axle "+z);
				}
				case 4 -> {
					for (int x=-6;x<=-3;x++) for (int z=6;z<=14;z++) {
						int y=Math.min(4,15-z);
						if (z>10) assertTrue(a[at(x,y,z)].is(Blocks.SPRUCE_STAIRS));
						clear(a,x,y,z);
					}
				}
				case 5 -> {
					for (int i=1;i<=10;i++) {
						clear(a,5,3+i,2-i);
						clear(a,2-i,13+i,-11);
					}
				}
				case 6 -> clear(a,0,0,21);
			}
		}
	}

	private static void clear(BlockState[] out,int x,int y,int z) {
		for (int i=1;i<=2;i++) {
			var b=out[at(x,y+i,z)];
			if (b!=null && !b.isAir()) fail("Blocked at "+x+","+(y+i)+","+z+" by "+b);
		}
	}
}
