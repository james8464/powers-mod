package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BuriedVaultTest {
	private static final int WIDTH=267;
	private static final int[] FIRST=new int[WIDTH*WIDTH],TOP=new int[WIDTH*WIDTH];
	private static final ArrayList<int[]> SEAMS=new ArrayList<>();
	private static int stone;

	private static int index(int x,int z) {
		return (x+133)*WIDTH+z+133;
	}

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int dx=-136;dx<132;dx+=16) for (int dz=-136;dz<132;dz+=16) {
			int west=dx,north=dz;
			BuriedVault.paint(new KingdomCanvas(2,dx,dz,(x,y,z,s)->{
				if (x<west || z<north || x>=west+16 || z>=north+16 || x*x+z*z>=132*132
						|| y<1 || !s.isSolidRender() || !s.getFluidState().isEmpty() || s.hasBlockEntity())
					fail("Unsuitable rock at "+x+", "+y+", "+z);
				int i=index(x,z);
				if (FIRST[i]==0) FIRST[i]=y;
				else if (TOP[i]+1!=y) fail("Gap or overlap inside column "+x+", "+z);
				TOP[i]=y;
				if (s.is(Blocks.SHROOMLIGHT)) SEAMS.add(new int[]{i,y});
				stone++;
			}));
		}
	}

	@Test void theThreeWideSkylightIsTheOnlyOpeningAndTheWallEndsInScree() {
		int sky=0,inner=0,arc=0,lo=100,hi=0;
		for (int x=-132;x<=132;x++) for (int z=-132;z<=132;z++) {
			double r=Math.hypot(x,z);
			int i=index(x,z),y=FIRST[i];
			assertEquals(BuriedVault.roof(x,z),y);
			if (Math.abs(x)<=1 && Math.abs(z)<=1) {
				assertEquals(0,TOP[i]);
				sky++;
			} else if (r<=88) {
				assertTrue(y>30 && y<=100 && TOP[i]>=y+4);
				if (r<=61) {
					assertTrue(y>42);
					lo=Math.min(y,lo);
					hi=Math.max(y,hi);
				}
				if (Math.abs(r-76)<.5) { inner+=y; arc++; }
			} else if (r<=119) {
				assertTrue(y>=1);
				if (r>=112) assertEquals(1,y);
			} else if (r>=131) assertTrue(TOP[i]<=1);
		}
		assertEquals(9,sky);
		assertTrue(hi-lo>=22);
		assertTrue(inner>47*arc && inner<55*arc);
		assertTrue(stone<650000);
	}

	@Test void theCeilingOverlapsEvenAtSharpFaultsAndTheWarmSeamsFaceTheHall() {
		int[] sides={-WIDTH,WIDTH,-1,1};
		for (int i=0;i<FIRST.length;i++) if (FIRST[i]>0) {
			for (int side:sides) {
				int other=FIRST[i+side];
				if (other>1 && TOP[i]<=other) fail("Open joint at "+(i/WIDTH-133)+", "+(i%WIDTH-133));
			}
		}
		int exposed=0;
		for (int[] lamp:SEAMS) {
			int i=lamp[0],h=lamp[1];
			boolean clear=FIRST[i]==h;
			for (int side:sides) if (h<FIRST[i+side]) clear=true;
			if (clear) exposed++;
		}
		assertTrue(exposed>=6 && SEAMS.size()<32);
	}
}
