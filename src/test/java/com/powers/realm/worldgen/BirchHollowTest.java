package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.BirchHollow.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BirchHollowTest {
	private static final BlockState[] cells=new BlockState[32*100*64];

	private static int index(int x,int y,int d) {
		return ((d+16)*32+x+16)*64+y-52;
	}

	private static BlockState at(int x,int y,int d) {
		var s=cells[index(x,y,d)];
		return s==null ? AIR.defaultBlockState() : s;
	}

	private static BlockState at(BlockPos p) {
		return at(p.getX()-834,p.getY(),-3184-p.getZ());
	}

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=816;a<=848;a+=16) for (int b=-3280;b<=-3168;b+=16) {
			int sx=a,sz=b;
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(u,y,v,s)->{
				if ((u&~15)!=sx || (v&~15)!=sz) fail("Hollow left its chunk");
				int x=u-834,d=-3184-v;
				if (x>=-16 && x<16 && d>=-16 && d<84 && y>=52 && y<116) cells[index(x,y,d)]=s;
			}),SEA_LANTERN).paint();
		}
	}

	private static void walk(int x,int y,int d) {
		var floor=at(x,y,d);
		assertTrue(floor.isSolidRender() || floor.getBlock() instanceof StairBlock,"No tread "+x+", "+y+", "+d);
		for (int h=1;h<=3;h++) if (!at(x,y+h,d).isAir()) fail("Low clearance at "+x+", "+(y+h)+", "+d);
	}

	@Test void clearingStairLedgesAndMooringCanBeWalkedBackwards() {
		assertEquals(new BlockPos(834,81,-3184),MOUTH);
		assertTrue(at(MOUTH).is(ANDESITE));
		assertTrue(at(-6,82,-7).is(BIRCH_LOG));
		int stairs=0;
		for (int d=0;d<=27;d++) {
			int x=d==8 || d==19 ? 1 : d>=9 && d<=18 ? 2 : 0;
			boolean step=d>=1 && d<=7 || d>=11 && d<=18 || d>=21;
			for (int i=-1;i<=1;i++) {
				int y=81-stairs;
				walk(x+i,y,d);
				if (step) assertEquals(Direction.SOUTH,at(x+i,y,d).getValue(StairBlock.FACING));
			}
			if (step) stairs++;
		}
		assertEquals(22,stairs);
		for (int x=-6;x<=1;x++) walk(x,59,28);
		for (int d=28;d<=45;d++) walk(-6,59,d);
		for (int x=-6;x<=5;x++) walk(x,59,44);
		for (int d=45;d<=81;d++) {
			walk(-5,59,d);
			walk(5,59,d);
		}
		assertTrue(at(DOCK).is(CHISELED_TUFF_BRICKS));
	}

	@Test void raisedStonesHaveShortGapsAndEachMissHasASafeFloor() {
		int[][] jumps={{-1,28},{-2,31},{-1,32},{0,35},{1,36},{2,39},{2,40},{1,43}};
		int[] from=jumps[0];
		for (var to:jumps) {
			assertTrue(Math.abs(to[0]-from[0])<=1 && to[1]-from[1]<=3);
			if (to[1]>28 && to[1]<43) assertTrue(at(to[0],59,to[1]).is(MOSS_BLOCK));
			walk(to[0],59,to[1]);
			from=to;
		}
		int pools=0;
		for (int d=29;d<=42;d++) for (int x=-5;x<=5;x++) {
			var catchment=at(x,58,d);
			assertTrue(catchment.isSolidRender() || catchment.is(GLASS) || catchment.is(WATER));
			if (!at(x,55,d).is(LAVA)) continue;
			pools++;
			assertTrue(at(x,54,d).is(OBSIDIAN) && catchment.is(GLASS));
			for (var side:Direction.Plane.HORIZONTAL) {
				var bank=at(x+side.getStepX(),55,d-side.getStepZ());
				assertTrue(bank.isSolidRender() || bank.is(LAVA));
			}
			for (int u=x-3;u<=x+3;u++) for (int v=d-3;v<=d+3;v++) for (int y=55;y<=58;y++)
				assertFalse(at(u,y,v).ignitedByLava());
		}
		assertTrue(pools>40 && pools<100);
		for (int d=28;d<=32;d++) {
			for (int y=59;y<=112;y++) assertTrue(at(5,y,d).isAir(),"Covered shaft");
			for (int y=56;y<=58;y++) assertTrue(at(5,y,d).getFluidState().isSourceOfType(Fluids.WATER));
		}
	}

	@Test void aTwoSeatBoatReachesTheSuspendedLampWithoutAnyCurrent() {
		assertEquals(new BlockPos(834,59,-3229),DOCK);
		assertEquals(new BlockPos(834,63,-3260),LAMP);
		assertTrue(at(LAMP).is(SEA_LANTERN));
		assertTrue(at(ANCHOR).is(CHISELED_COPPER.waxed().weathered()));
		assertTrue(at(ANCHOR.above()).is(IRON_CHAIN));
		for (int d=46;d<=80;d++) for (int x=-3;x<=3;x++) {
			assertTrue(at(x,55,d).isSolidRender());
			for (int y=56;y<=58;y++) {
				assertTrue(at(x,y,d).getFluidState().isSourceOfType(Fluids.WATER));
				if (Math.abs(x)==3) assertTrue(at(x+Integer.signum(x),y,d).isSolidRender());
				if (d==46 || d==80) assertTrue(at(x,y,d==46?45:81).isSolidRender());
			}
			for (int y=59;y<=62;y++) assertTrue(at(x,y,d).isAir());
		}
	}
}
