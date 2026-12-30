package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AlpineObservatoryTest {
	// Chunk boundaries follow the actual placement on the Red summit.
	private static final int X=-410,Y=127,Z=-4565;
	private static final BlockState[][][] CELLS=new BlockState[65][65][64];

	@BeforeAll
	static void build() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=(X-32)&~15;x<=X+32;x+=16)
			for (int z=(Z-32)&~15;z<=Z+32;z+=16) draw(x,z);
	}

	private static void draw(int cx,int cz) {
		var red=new KingdomCanvas(0,cx-8,cz+4216,(u,h,v,state)->{
			int x=u+8-X,y=h+64-Y,z=v-4216-Z;
			if (((x+X)&~15)!=cx || ((z+Z)&~15)!=cz) fail("Escaped observatory chunk");
			if (x*x+z*z>1024 && !(x==32 && Math.abs(z)<=2) || y<0 || y>63)
				fail("Outside the summit bench "+new BlockPos(x,y,z));
			CELLS[x+32][z+32][y]=state;
		});
		AlpineObservatory.paint(red.finished());
	}

	private static BlockState at(int x,int y,int z) {
		var state=CELLS[x+32][z+32][y];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void walk(int x,int y,int z,boolean rising) {
		var floor=at(x,y,z);
		var pos=new BlockPos(x,y,z);
		if (rising) {
			assertTrue(floor.getBlock() instanceof StairBlock,pos::toString);
			assertEquals(Direction.WEST,floor.getValue(StairBlock.FACING),pos::toString);
		} else assertTrue(floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
		for (int i=1;i<=2;i++) if (!at(x,y+i,z).isAir()) fail("Obstruction "+pos.above(i));
	}

	@Test
	void fiveWideApproachHasAnOpenSightlineFromTheStandingMark() {
		for (int z=-2;z<=2;z++) {
			for (int x=32;x>=21;x--) walk(x,0,z,false);
			for (int x=20;x>=17;x--) walk(x,21-x,z,true);
			for (int x=16;x>=11;x--) walk(x,4,z,false);
		}
		assertTrue(at(13,4,0).is(Blocks.LODESTONE));
		assertTrue(at(9,8,0).is(Blocks.STAINED_GLASS.lightBlue()));
		assertTrue(at(-15,19,0).is(Blocks.GLASS));
		assertTrue(at(-27,25,0).is(Blocks.GLASS));
		// Standing eyes (-396.5,133.62,-4564.5) through the centre of the ocular.
		for (int i=0;i<=45*128;i++) {
			double travel=i/128.;
			int x=(int)Math.floor(-396.5-travel)-X;
			int y=(int)Math.floor(133.62+travel*1.88/4)-Y;
			var state=at(x,y,0);
			if (x==9 && y==8 || state.isAir() || state.is(Blocks.GLASS)) continue;
			fail("Sightline blocked at "+new BlockPos(x,y,0)+" by "+state);
		}
	}

	@Test
	void bothStairsLeadOntoTheUnbrokenObservationWalk() {
		for (int s:new int[]{-1,1}) {
			for (int z=0;z<=5;z++) walk(21,0,z*s,false);
			for (int x=20;x>=12;x--) walk(x,0,5*s,false);
			for (int z=6;z<=15;z++) walk(12,0,z*s,false);
			walk(11,0,15*s,false);
			for (int x=10;x>=0;x--) walk(x,11-x,15*s,true);
			walk(-1,11,15*s,false);
			for (int z=15;z<=21;z++) walk(-2,11,z*s,false);
		}
		for (int d=0;d<360;d++) {
			double a=Math.toRadians(d);
			walk((int)Math.round(21*Math.cos(a)),11,(int)Math.round(21*Math.sin(a)),false);
		}
	}

	@Test
	void vaultIsUnbrokenAcrossTheChunkSeams() {
		for (int x=-26;x<=26;x++) for (int z=-26;z<=26;z++) {
			if (x*x+z*z>26*26) continue;
			int y=63;
			while (y>=27 && at(x,y,z).isAir()) y--;
			if (y<27) fail("Daylight leak above "+x+", "+z);
		}
		assertTrue(at(0,61,0).is(Blocks.GOLD_BLOCK));
	}
}
