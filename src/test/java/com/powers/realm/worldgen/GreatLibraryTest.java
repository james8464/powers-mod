package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GreatLibraryTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final int X=8,Y=94,Z=-3307;
	private final BlockState[][][] cells=new BlockState[83][83][86];

	private void draw(int x,int z) {
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(i,j,k,state)->{
			if (i<x || i>=x+16 || k<z || k>=z+16) fail("Escaped library chunk");
			if (Math.abs(i-X)<=41 && Math.abs(k-Z)<=41 && j>=Y && j<=Y+85)
				cells[i-X+41][k-Z+41][j-Y]=state;
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(int x,int y,int z) {
		var state=cells[x+41][z+41][y];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@Test
	void secondGateFacesTheLandingAndLeavesTheCrossAisleOpen() {
		draw(-16,-3280);
		draw(0,-3280);
		assertTrue(at(-2,0,34).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		var cheek=Blocks.CHISELED_COPPER.waxed().oxidized();
		assertTrue(at(-5,3,34).is(cheek));
		for (int x=-7;x<0;x++) for (int z=29;z<=35;z++) for (int y=1;y<=10;y++)
			if (at(x,y,z).is(cheek) && !(x==-5 && y==3 && z==34)) fail("Duplicate gate marker");
		for (int s:new int[]{-1,1}) {
			var iris=at(-6,5,32+s);
			assertTrue(iris.is(Blocks.STRIPPED_BIRCH_LOG)
					&& iris.getValue(BlockStateProperties.AXIS)==Direction.Axis.X);
			assertTrue(at(-6,5,32+2*s).is(Blocks.PEARLESCENT_FROGLIGHT));
			for (int i=1;i<=2;i++) assertTrue(at(-5,5,32+s*i).isAir(),"Covered eye");
		}
		assertTrue(at(-7,5,34).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(-6,8,35).is(Blocks.BOOKSHELF));
		for (int x=-4;x<=4;x++) for (int z=29;z<=35;z++) passage(x,z);
		for (int x=-13;x<=0;x++) passage(x,28);
		for (int z=29;z<=33;z++) passage(-13,z);
		assertTrue(at(-13,1,34).is(Blocks.OAK_STAIRS));
	}

	private void passage(int x,int z) {
		var floor=new BlockPos(x,0,z);
		assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
		for (int h=1;h<=3;h++) if (!at(x,h,z).isAir()) fail("Blocked by the gate at "+floor.above(h));
	}

	@Test
	void greatDoorsFrameAnOpenHallUnderEightLights() {
		for (int x=(X-41)&~15;x<=X+41;x+=16)
			for (int z=(Z-41)&~15;z<=Z+41;z+=16) draw(x,z);
		for (int x=-4;x<=4;x++) for (int z=36;z<=41;z++) {
			var floor=new BlockPos(x,0,z);
			assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
			for (int y=1;y<=8;y++) if (!at(x,y,z).isAir()) fail("Door blocked at "+floor.above(y));
		}
		for (int x=-3;x<=3;x++) for (int z=23;z<=35;z++) for (int y=1;y<4;y++)
			assertTrue(at(x,y,z).isAir(),"A fitting blocked the entrance");
		assertTrue(at(0,5,28).is(Blocks.OCHRE_FROGLIGHT) && at(2,5,28).is(Blocks.LANTERN));
		assertTrue(at(-15,1,30).is(Blocks.WATER_CAULDRON) && at(-15,9,30).is(Blocks.CAVE_VINES));
		assertTrue(at(14,3,25).is(Blocks.STAINED_GLASS_PANE.yellow()) && at(15,2,28).is(Blocks.GRINDSTONE));
		var shades=new Block[]{Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),Blocks.STAINED_GLASS.yellow(),
				Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),Blocks.STAINED_GLASS.blue(),
				Blocks.STAINED_GLASS.purple(),Blocks.STAINED_GLASS.black()};
		for (int i=0;i<7;i++) assertTrue(at(i-3,20,37).is(shades[i]),"Missing upper gate light "+i);
		for (int side=0;side<4;side++) for (int bay=-2;bay<=2;bay++)
			for (int h:new int[]{3,14,26}) if (side!=0 || bay!=0 || h!=3) window(side,bay,h);

		// Trace every vertical line through the whole attic, including across the
		// seams of the eight curved glass panels. No false ceiling over the atrium.
		for (int x=-36;x<=36;x++) for (int z=-36;z<=36;z++) {
			int h=41;
			while (h<=85 && at(x,h,z).isAir()) h++;
			if (h>85) fail("Daylight leak "+x+", "+z);
			if (x*x+z*z<21*21 && h<58) fail("Oculus obstructed "+x+", "+z);
		}
		for (int i=0;i<8;i++) {
			double a=Math.PI*(i+1)/4;
			int x=(int)Math.round(18*Math.sin(a)),z=(int)Math.round(-18*Math.cos(a));
			int h=58;
			while (at(x,h,z).isAir()) h++;
			assertTrue(at(x,h,z).is(shades[i]),"Incorrect dome sector "+i);
		}
		assertTrue(at(0,79,0).is(Blocks.PEARLESCENT_FROGLIGHT));
	}

	private void window(int side,int bay,int h) {
		var warm=Set.of(Blocks.STAINED_GLASS.orange(),Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.pink(),
				Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.white());
		int glazed=0;
		for (int i=-4;i<=4;i++) for (int y=h;y<h+9;y++) {
			int u=bay*14+i;
			int x=switch(side){case 0->u; case 1->-37; case 2->-u; default->37;};
			int z=switch(side){case 0->37; case 1->u; case 2->-37; default->-u;};
			if (warm.contains(at(x,y,z).getBlock())) glazed++;
		}
		assertTrue(glazed>12,()->"Missing glass, side "+side+", bay "+bay+", level "+h);
	}
}
