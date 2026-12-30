package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CrownOfGlassTest {
	private static final BlockPos ORIGIN=new BlockPos(3160,64,8);
	private static BlockState[] blocks;

	private static int index(int x,int y,int z) {
		return ((y-78)<<14)+((z+64)<<7)+x+64;
	}

	private static BlockState at(int x,int y,int z) {
		var s=blocks[index(x,y,z)];
		return s==null?Blocks.AIR.defaultBlockState():s;
	}

	@BeforeAll static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		blocks=new BlockState[99<<14];
		for (int x=-72;x<=56;x+=16) for (int z=-72;z<=56;z+=16) {
			int start=x,north=z;
			var c=new KingdomCanvas(3,x,z,(a,y,b,state)->{
				if ((a-start|b-north)>>>4!=0) fail("Crown escaped its chunk");
				if (y<79 || y>175 || a*a+b*b>(y<130?55*55:60*60))
					fail("Crown escaped its plot at "+a+", "+y+", "+b);
				if (state.getBlock() instanceof FallingBlock) fail("Loose masonry at "+a+", "+y+", "+b);
				blocks[index(a,y,b)]=state;
			});
			CrownOfGlass.paint(c);
		}
	}

	@AfterAll static void release() {
		blocks=null;
	}

	private static void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Blocked at "+ORIGIN.offset(x,y,z)+" by "+at(x,y,z));
	}

	private static void walk(int x,int y,int z) {
		var state=at(x,y,z);
		if (y>78 && !(state.getBlock() instanceof StairBlock)
				&& !state.isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(x,y,z),Direction.UP))
			fail("Missing step at "+ORIGIN.offset(x,y,z));
		for (int h=1;h<=3;h++) clear(x,y+h,z);
	}

	@Test void vaultLaddersAndSkylightSurviveTheFinalWorldPass() {
		for (int center:new int[]{-39,0,39}) {
			int x=(ORIGIN.getX()+center)&~15,z=ORIGIN.getZ()&~15;
			var tile=new BlockState[256*5];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(u,y,v,s)->{
				if (y>=142 && y<=146) tile[((y-142)<<8)+(v-z)*16+u-x]=s;
			}),Blocks.SEA_LANTERN).paint();
			int i=(ORIGIN.getZ()-z)*16+ORIGIN.getX()+center-x;
			if (center==0) {
				assertTrue(tile[i]!=null && tile[i].is(Blocks.GLASS));
				continue;
			}
			var rung=tile[i-16];
			assertTrue(rung!=null && rung.is(Blocks.LADDER));
			assertEquals(Direction.SOUTH,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(tile[i-32].isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(center,78,-2),Direction.UP));
			for (int y=1;y<=3;y++) for (int d=-4;d<=-1;d++) {
				var s=tile[i+16*d+256*y];
				assertTrue(s==null || s.isAir());
			}
		}
	}

	@Test void twoProtectedLandingsLeadToBothObservationWalks() {
		assertEquals(ORIGIN.offset(9,79,40),CrownOfGlass.SOUTH_STAIR);
		assertEquals(ORIGIN.offset(14,125,43),CrownOfGlass.HIGH_WALK);
		for (int sign:new int[]{-1,1}) {
			for (int z=-1;z<=1;z++) for (int x=38;x<=40;x++) walk(x*sign,78,z);
			for (int x=39;x>=9;x--) walk(x*sign,78,-4);
			for (int z=-4;z<=40;z++) walk(9*sign,78,z*sign);
			for (int x=9;x<=14;x++) for (int z=40;z<=41;z++) walk(x*sign,78,z*sign);
			int y=78;
			var face=sign==1?Direction.NORTH:Direction.SOUTH;
			for (int flight=0;flight<12;flight++) {
				int fx=face.getStepX(),fz=face.getStepZ();
				for (int step=flight==0?1:-1;step<=2;step++) {
					y++;
					for (int lane=3;lane<=4;lane++) {
						int x=17*sign+step*fx+lane*fz,z=40*sign+step*fz-lane*fx;
						walk(x,y,z);
						assertEquals(face,at(x,y,z).getValue(StairBlock.FACING));
					}
				}
				for (int lane=2;lane<=4;lane++) for (int n=3;n<=4;n++)
					walk(17*sign+n*fx+lane*fz,y,40*sign+n*fz-lane*fx);
				face=face.getClockWise();
			}
			assertEquals(124,y);
			for (int z=43;z>=34;z--) walk(13*sign,124,z*sign);
		}
		for (int x=-55;x<=55;x++) for (int z=-55;z<=55;z++) {
			int rr=x*x+z*z;
			if (rr>=35*35 && rr<=38*38) walk(x,124,z);
			if (rr>=24*24 && rr<=30*30) walk(x,78,z);
		}
	}

	@Test void suspendedLightIsVisibleFromAllFourMainAvenues() {
		assertTrue(at(0,90,0).is(Blocks.SEA_LANTERN));
		assertTrue(at(14,130,0).is(Blocks.IRON_CHAIN));
		assertTrue(at(0,175,0).is(Blocks.SEA_LANTERN));
		for (int s:new int[]{-1,1}) for (int d=7;d<55;d++) {
			clear(0,99,s*d);
			clear(s*d,99,0);
		}
		for (int x=-20;x<=20;x++) for (int z=-20;z<=20;z++)
			if (x*x+z*z<=400) for (int y=79;y<90;y++) clear(x,y,z);
	}

	@Test void allStoneworkAndDropsConnectBackToTheDeck() {
		// A six-neighbour walk catches loose decorations including those
		// on the seams between separately generated chunks.
		var seen=new boolean[blocks.length];
		int count=0;
		for (var s:blocks) if (s!=null && !s.isAir()) count++;
		var queue=new int[count];
		int n=0;
		for (int z=-55;z<=55;z++) for (int x=-55;x<=55;x++) {
			if (at(x,79,z).isAir()) continue;
			int i=index(x,79,z);
			seen[i]=true;
			queue[n++]=i;
		}
		int[] neighbours={1,-1,128,-128,16384,-16384};
		for (int i=0;i<n;i++) for (int d:neighbours) {
			int k=queue[i]+d;
			if (seen[k] || blocks[k]==null || blocks[k].isAir()) continue;
			seen[k]=true;
			queue[n++]=k;
		}
		assertEquals(count,n,"Detached stone or suspended light");
	}
}
