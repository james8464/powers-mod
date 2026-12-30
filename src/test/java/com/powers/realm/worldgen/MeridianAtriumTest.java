package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class MeridianAtriumTest {
	private static BlockState[] hall;

	@BeforeAll static void strike() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		hall=paint(-40,-40);
	}

	private static BlockState[] paint(int startX,int startZ) {
		var result=new BlockState[77*77*60];
		for (int i=startX;i<=38;i+=16) for (int j=startZ;j<=38;j+=16) {
			int a=i,b=j;
			MeridianAtrium.paint(new KingdomCanvas(1,a,b,(x,y,z,state)->{
				int r=Math.max(Math.abs(x),Math.abs(z));
				if ((x-a|z-b)>>>4!=0 || r<27 || r>38 || y<1 || y>60)
					fail("Clock stone outside the wall or its chunk at "+x+", "+y+", "+z);
				result[index(x,y,z)]=state;
			}));
		}
		return result;
	}

	private static int index(int x,int y,int z) {
		return ((x+38)*77+z+38)*60+y-1;
	}

	@Test void glassAndBackingSurviveSeparateChunkEdges() {
		// Separate z=31/32 and x=34/35 to catch loss of the concealed lamp layer.
		var split=paint(-45,-48);
		for (int x=-38;x<=38;x++) for (int z=-38;z<=38;z++) for (int y=1;y<=60;y++) {
			int i=index(x,y,z);
			if (hall[i]!=split[i]) fail("Chunk seam at "+x+", "+y+", "+z);
		}
	}

	private static BlockState at(int wall,int x,int y,int r) {
		int i=switch (wall) {
			case 0 -> index(x,y,r);
			case 1 -> index(-r,y,x);
			case 2 -> index(-x,y,-r);
			default -> index(r,y,-x);
		};
		return hall[i];
	}

	@Test void fourOpenElevenByTwelveArchesCloseAgainstTheOfficeAndRoof() {
		for (int wall=0;wall<4;wall++) {
			for (int x=-5;x<=5;x++) for (int r=27;r<=38;r++)
				for (int y=1;y<=12;y++) assertNull(at(wall,x,y,r));
			for (int x=-35;x<=35;x++) for (int r=31;r<=35;r++)
				assertNotNull(at(wall,x,60,r));
			for (int r=31;r<=38;r++) for (int y=1;y<=12;y++) {
				assertNotNull(at(wall,-6,y,r));
				assertNotNull(at(wall,6,y,r));
			}
		}
		for (int x=-5;x<=5;x++) assertNotNull(at(2,x,13,38));
	}

	@Test void everyGlassFaceShowsTheSameTimeFromInsideAndOutside() {
		for (int view:new int[]{-1,1}) {
			clock(0,view,-6,4,8,5);
			clock(1,view,7,2,0,-9);
			clock(2,view,-6,-4,-5,8);
			clock(3,view,1,-7,-9,0);
		}
	}

	private static void clock(int wall,int view,int hx,int hy,int mx,int my) {
		int glass=view<0?31:35;
		int dial=glass+view;
		int lit=0,marks=0;
		for (int x=-12;x<=12;x++) for (int y=-12;y<=12;y++) {
			if (x*x+y*y>156) continue;
			var b=at(wall,x,34+y,glass);
			assertTrue(b.is(Blocks.STAINED_GLASS.white()));
			if (at(wall,x,34+y,glass-view).getLightEmission()>0) lit++;
			if (x*x+y*y>=100 && at(wall,x,34+y,dial)!=null) marks++;
		}
		assertTrue(lit>90);
		assertEquals(28,marks);
		hand(wall,view,dial,hx,hy);
		hand(wall,view,dial,mx,my);
		assertTrue(at(wall,0,34,dial+view).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
	}

	private static void hand(int wall,int view,int dial,int dx,int dy) {
		int n=Math.max(Math.abs(dx),Math.abs(dy));
		for (int k=0;k<=n;k++) {
			int x=(int)Math.round(dx*(k/(double)n));
			int y=(int)Math.round(dy*(k/(double)n));
			var state=at(wall,x*view,34+y,dial);
			assertNotNull(state,()->"Hand missing on wall "+wall+" view "+view+" at "+x+", "+y);
			assertTrue(state.is(Blocks.POLISHED_BLACKSTONE));
			if (k>2) assertNull(at(wall,x*view,34+y,dial+view));
		}
	}
}
