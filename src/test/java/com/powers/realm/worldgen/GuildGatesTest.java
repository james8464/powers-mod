package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildGatesTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static int cell(int x,int y,int z) {
		return ((x+24)*19+z+9)*68+y;
	}

	private static Block[] paint(int city,int dx,int dz) {
		Block[] out=new Block[49*19*68];
		Arrays.fill(out,Blocks.AIR);
		for(int x=-40+dx;x<=24;x+=16) for(int z=-25+dz;z<=9;z+=16) {
			var c=new KingdomCanvas(city,x,z,(u,h,v,s)->{
				assertTrue(Math.abs(u)<=24 && Math.abs(v)<=9 && h>=0 && h<=67);
				out[cell(u,h,v)]=s.getBlock();
			});
			HoursGate.build(new KingdomLot(c.finished(),0,0,0));
		}
		return out;
	}

	@Test
	void differentSkylinesKeepBothTollLanesAndTheCentralRoadClear() {
		var profiles=new HashSet<String>();
		int[] offset={15,17,17,17,16,16,17};
		for(int city=0;city<7;city++) {
			var out=paint(city,0,0);
			var shape=new StringBuilder();
			for(int x=-24;x<=24;x++) {
				int peak=0;
				for(int z=-9;z<=9;z++) for(int y=1;y<=67;y++) {
					if(out[cell(x,y,z)]==Blocks.AIR) continue;
					assertTrue(Math.abs(x)>4 || y>8,"Low road arch in "+city);
					assertTrue(Math.abs(x)!=offset[city] || y>3,"Blocked side arcade in "+city);
					peak=Math.max(peak,y);
				}
				shape.append(peak).append(',');
			}
			assertTrue(profiles.add(shape.toString()),"Repeated gate profile "+city);
			for(int shift=1;shift<16;shift++) {
				assertEquals(-1,Arrays.mismatch(out,paint(city,shift,15-shift)),"Split facade "+city);
			}
		}
	}
}
