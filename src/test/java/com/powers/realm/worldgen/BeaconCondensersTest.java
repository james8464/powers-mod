package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BeaconCondensersTest {
	private static final int WIDTH=81, DEPTH=89;
	private static final BlockState[] cells=new BlockState[WIDTH*DEPTH*40];

	private static int index(int x,int y,int z) {
		return ((z+44)*WIDTH+x+44)*40+y-12;
	}

	private static BlockState at(int x,int y,int z) {
		var s=cells[index(x,y,z)];
		return s==null ? AIR.defaultBlockState() : s;
	}

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=1552;a<=1640;a+=16) for (int b=-48;b<=48;b+=16) {
			int sx=a, sz=b;
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(i,j,k,state)->{
				if ((i&~15)!=sx || (k&~15)!=sz) fail("Laboratory escaped its tile");
				int x=i-1608,y=j-86,z=k-8;
				if (x>=-44 && x<=36 && z>=-44 && z<=44 && y>=12 && y<=51) cells[index(x,y,z)]=state;
			}),SEA_LANTERN).paint();
		}
	}

	private static void clear(int x,int y,int z) {
		assertFalse(at(x,y,z).isAir());
		for (int h=1;h<=3;h++) if (!at(x,y+h,z).isAir()) fail("Low clearance at "+x+", "+(y+h)+", "+z);
	}

	@Test void accessFromTowerToBothSidesOfTheSkylight() {
		for (int x=19;x<=31;x++) clear(x,36,-36);
		for (int z=-36;z<=-21;z++) clear(19,36,z);
		for (int x=-24;x<=24;x++) for (int s:new int[]{-1,1}) {
			clear(x,36,s*(24-Math.abs(x)));
		}
		for (int x=-20;x<=-19;x++) {
			clear(x,36,-6);
			for (int i=0;i<5;i++) {
				int z=-7-i,y=37+i;
				clear(x,y,z);
				assertEquals(Direction.NORTH,at(x,y,z).getValue(StairBlock.FACING));
			}
			for (int z=-22;z<=-12;z++) clear(x,41,z);
			assertTrue(at(x,41,-15).is(COPPER_GRATE.waxed().weathered()));
		}
		assertTrue(at(-21,43,-16).is(STAINED_GLASS.lightBlue()));
	}

	@Test void allGlassCoursesMeetAndTheWinchStillHasItsLight() {
		for (int x=-15;x<=15;x++) for (int z=-15;z<=15;z++) {
			int r=Math.abs(x)+Math.abs(z);
			if (r>15) continue;
			int y=37+(15-r)/3;
			boolean rib=x==0 || z==0 || Math.abs(x)==Math.abs(z);
			var material=rib?POLISHED_DEEPSLATE:STAINED_GLASS.lightGray();
			assertTrue(at(x,y,z).is(material));
			if (r%3==0 && r<=12) assertTrue(at(x,y-1,z).is(material));
			if (x%6!=0 && z%6!=0) assertTrue(at(x,36,z).is(STAINED_GLASS.lightBlue()));
		}
		assertTrue(at(0,45,0).is(IRON_BARS));
	}

	@Test void westFeedReachesBothDrumsAndTheReturnLeavesHeadroom() {
		var pipe=CUT_COPPER.waxed().exposed();
		assertTrue(at(-39,14,-40).is(pipe) && at(-39,14,-38).is(pipe));
		for (int z=-31;z<=-20;z++) assertTrue(at(-36,20,z).is(pipe));
		for (int y=20;y<=42;y++) assertFalse(at(-36,y,-20).isAir());
		for (int x=-36;x<=-30;x++) assertFalse(at(x,41,-20).isAir());
		assertTrue(at(-26,46,-16).is(CUT_COPPER.waxed().weathered()));
		assertTrue(at(-16,44,21).is(CUT_COPPER.waxed().weathered()));
		for (int z=-9;z<=20;z++) assertFalse(at(-28,40,z).isAir());
		for (int z=-5;z<=5;z++) clear(-26,36,z);
		assertTrue(at(-24,36,31).is(pipe));
		assertTrue(at(21,40,13).is(COPPER_GRATE.waxed().weathered()));
		assertTrue(at(18,40,21).is(COPPER_GRATE.waxed().weathered()));
	}
}
