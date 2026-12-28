package com.powers.realm.worldgen;

import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class HallGlassTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void sevenDistinctLightsFitInsideTheWallAndKeepTheirColourAtChunkSeams() {
		var designs=new HashSet<Integer>();
		for (int city=0;city<7;city++) {
			Block[] whole=draw(city,-8,1);
			assertTrue(designs.add(Arrays.hashCode(whole)));
			for (int offset=-3;offset<=3;offset++) assertArrayEquals(whole,draw(city,offset-16,2));
		}
	}

	private static Block[] draw(int city,int start,int chunks) {
		Block[] panes=new Block[9*24];
		for (int k=0;k<chunks;k++) {
			KingdomCanvas c=new KingdomCanvas(city,-8,start+16*k,(x,y,z,state)->{
				assertEquals(0,x,"side glass must stay on the wall plane");
				assertTrue(Math.abs(z)<=4 && y>=0 && y<24);
				panes[9*y+4+z]=state.getBlock();
			});
			switch (city) {
				case 0 -> HallGlass.blade(c,0,0);
				case 1 -> HallGlass.lancet(c,0,4,0,true);
				case 2 -> HallGlass.lancet(c,0,8,0,true);
				case 3 -> HallGlass.bud(c,0,0);
				default -> HallGlass.gallery(c,0,9,0,true,4,city==6 ? 10 : 21);
			}
			if (chunks==1) {
				assertTrue(Arrays.asList(panes).contains(c.glass));
				assertTrue(Arrays.stream(panes).anyMatch(b->b!=null && b.defaultBlockState().getLightEmission()>0));
			}
		}
		return panes;
	}
}
