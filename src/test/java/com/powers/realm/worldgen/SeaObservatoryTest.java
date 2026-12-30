package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SeaObservatoryTest {
	private static final int SIDE=112;
	private static final BlockState[] cells=new BlockState[SIDE*SIDE*16];

	private static int index(int x,int y,int z) {
		return ((y-124)*SIDE+z+56)*SIDE+x+56;
	}

	private static BlockState at(int x,int y,int z) {
		var state=cells[index(x,y,z)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int x=-56;x<=40;x+=16) for (int z=-56;z<=40;z+=16) {
			int left=x,north=z;
			SeaObservatory.paint(new KingdomCanvas(3,x,z,(a,y,b,s)->{
				if (y<124 || y>138 || a*a+b*b>=50*50 || s.hasBlockEntity())
					fail("Station out of bounds at "+a+", "+y+", "+b+" "+s);
			}));
			CrownOfGlass.paint(new KingdomCanvas(3,x,z,(a,y,b,s)->{
				if ((a-left|b-north)>>>4!=0) fail("Instrument escaped its chunk");
				if (y>=124 && y<=139) cells[index(a,y,b)]=s;
			}));
		}
	}

	private static void walk(int x,int z) {
		var pos=new BlockPos(x,124,z);
		assertTrue(at(x,124,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP));
		for (int h=1;h<=3;h++) if (!at(x,124+h,z).isAir()) fail("Obstruction at "+pos.above(h));
	}

	@Test void everyBayHasTwoOpenApproachesAndAClosedRoof() {
		for (int s:new int[]{-1,1}) {
			for (int u:new int[]{-7,-6,6,7}) {
				for (int v=35;v<=46;v++) {
					walk(s*v,u);
					walk(u,s*v);
				}
				for (int y=129;y<134;y++) {
					assertTrue(at(44*s,y,u).isAir());
					assertTrue(at(u,y,44*s).isAir());
				}
			}
			for (int v=39;v<=49;v++) for (int u=-8;u<=8;u++) {
				assertTrue(at(v*s,139,u).isSolidRender());
				assertTrue(at(u,139,v*s).isSolidRender());
			}
		}
		for (int v=34;v<=43;v++) {
			walk(13,v);
			walk(-13,-v);
		}
	}

	@Test void waterGaugesAreSealedAndShowDifferentMarks() {
		int count=0;
		for (var cell:cells) if (cell!=null && !cell.getFluidState().isEmpty()) count++;
		assertEquals(9,count);
		for (int z:new int[]{-3,3}) {
			assertTrue(at(44,125,z).is(Blocks.SEA_LANTERN));
			assertTrue(at(44,132,z).is(Blocks.SEA_LANTERN));
			for (int y=126;y<=131;y++) {
				if (z==3 && y>128) assertTrue(at(44,y,z).isAir());
				else assertTrue(at(44,y,z).getFluidState().isSourceOfType(Fluids.WATER));
				for (int i:new int[]{-1,1}) {
					assertTrue(at(44+i,y,z).is(Blocks.GLASS));
					assertTrue(at(44,y,z+i).is(Blocks.GLASS));
				}
			}
		}
	}

	@Test void scopeLooksOverTheOuterRailAndTheMeridianFramesTheLamp() {
		assertTrue(at(-41,125,3).is(Blocks.LODESTONE));
		assertEquals(Direction.WEST,at(-40,125,0).getValue(StairBlock.FACING));
		assertTrue(at(-49,127,0).is(Blocks.STAINED_GLASS.lightBlue()));
		for (int x=-50;x>=-55;x--) assertTrue(at(x,127,0).isAir());
		assertTrue(at(0,132,44).is(Blocks.SEA_LANTERN));
		for (int s:new int[]{-1,1}) {
			assertTrue(at(0,132,44+4*s).is(Blocks.CHISELED_COPPER.waxed().exposed()));
			assertTrue(at(0,132,44+2*s).isAir());
		}
	}

	@Test void chartTracksTheFourReefsAndTheLandingToTheSouth() {
		assertTrue(at(-3,126,-42).is(Blocks.CONCRETE_SLAB.magenta()));
		assertTrue(at(3,126,-42).is(Blocks.CONCRETE_SLAB.pink()));
		assertTrue(at(-3,126,-46).is(Blocks.CONCRETE_SLAB.lightBlue()));
		assertTrue(at(3,126,-46).is(Blocks.CONCRETE_SLAB.yellow()));
		assertTrue(at(0,126,-41).is(Blocks.CONCRETE_SLAB.pink()));
		for (int side:new int[]{-1,1}) {
			assertTrue(at(side*5,125,-44).is(Blocks.CARTOGRAPHY_TABLE));
			walk(side*6,-44);
		}
	}
}
