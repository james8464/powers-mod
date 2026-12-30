package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.CinderBank.BASE;
import static com.powers.realm.worldgen.CinderBreach.CENTRE;
import static com.powers.realm.worldgen.CinderBreach.CORE;
import static com.powers.realm.worldgen.CinderBreach.EAST;
import static com.powers.realm.worldgen.CinderBreach.WEST;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CinderBreachTest {
	private static final int WIDTH=111,DEPTH=63,HEIGHT=86;
	private static final BlockState[] WORLD=new BlockState[WIDTH*DEPTH*HEIGHT];

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int x=(BASE.getX()-55)&~15;x<=BASE.getX()+55;x+=16)
			for (int z=(BASE.getZ()-47)&~15;z<=BASE.getZ()+15;z+=16) draw(x,z);
	}

	private static int cell(int x,int y,int z) {
		return ((y*DEPTH+z+47)*WIDTH)+x+55;
	}

	private static void draw(int left,int back) {
		new RealmLandscape(RealmAtlas.BETWEEN,left,back,StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,state)->{
			if ((a&~15)!=left || (b&~15)!=back) fail("Wrote into a neighbouring chunk");
			int x=a-BASE.getX(),y=h-BASE.getY(),z=b-BASE.getZ();
			if (Math.abs(x)<=55 && z>=-47 && z<=15 && y>=0 && y<HEIGHT)
				WORLD[cell(x,y,z)]=state;
		}),Blocks.SEA_LANTERN).paint();
	}

	private static BlockState at(BlockPos pos) {
		var state=WORLD[cell(pos.getX(),pos.getY(),pos.getZ())];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private static void walk(int x,int y,int z) {
		var p=new BlockPos(x,y,z);
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
		assertTrue(at(p.above()).isAir() && at(p.above(2)).isAir(),p::toString);
	}

	private static void stair(int x,int y,int z,Direction up) {
		var p=new BlockPos(x,y,z);
		var state=at(p);
		assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==up
				&& state.getValue(StairBlock.HALF)==Half.BOTTOM,p::toString);
		assertTrue(at(p.above()).isAir() && at(p.above(2)).isAir(),p::toString);
	}

	private static void aim(BlockPos floor,BlockPos tip) {
		var eye=Vec3.atBottomCenterOf(floor.above()).add(0,1.62,0);
		var centre=Vec3.atCenterOf(tip);
		assertNotNull(at(tip).getShape(EmptyBlockGetter.INSTANCE,tip).clip(eye,centre,tip));
		for (var pos:BlockPos.betweenClosed(BlockPos.containing(eye),tip)) {
			if (pos.equals(tip)) continue;
			assertNull(at(pos).getShape(EmptyBlockGetter.INSTANCE,pos).clip(eye,centre,pos),
					()->floor+" cannot see "+tip+" past "+pos);
		}
	}

	@Test void allThreeRodsSeeOpenSkyAndCanBeStruckFromTheStairs() {
		assertEquals(new BlockPos(-7384,93,-3082),CENTRE);
		assertEquals(CENTRE.west(14),WEST);
		assertEquals(CENTRE.east(14),EAST);
		for (var target:new BlockPos[]{WEST,CENTRE,EAST}) {
			var p=target.subtract(BASE);
			assertTrue(at(p).is(Blocks.LIGHTNING_ROD.waxed().unaffected()));
			assertEquals(Direction.UP,at(p).getValue(BlockStateProperties.FACING));
			assertTrue(at(p.below()).is(Blocks.GOLD_BLOCK));
			for (int y=10;y<HEIGHT;y++) assertTrue(at(new BlockPos(p.getX(),y,-10)).isAir());
			aim(new BlockPos(0,0,15),p);
			aim(new BlockPos(0,3,6),p);
			aim(new BlockPos(0,5,-1),p);
		}
	}

	@Test void walkAcrossTheEntireGateAndBothUpperGalleries() {
		for (int x=-3;x<=3;x++) {
			for (int z=15;z>=11;z--) walk(x,0,z);
			for (int z=10;z>=8;z--) stair(x,11-z,z,Direction.NORTH);
			for (int z=7;z>=4;z--) walk(x,3,z);
			for (int z=3;z>=2;z--) stair(x,7-z,z,Direction.NORTH);
			for (int z=1;z>=-13;z--) if (Math.abs(x)>1 || Math.abs(z+10)>1) walk(x,5,z);
			for (int z=-14;z>=-17;z--) stair(x,-8-z,z,Direction.NORTH);
			for (int z=-18;z>=-36;z--) walk(x,9,z);
			for (int z=-37;z>=-45;z--) stair(x,46+z,z,Direction.SOUTH);
			for (int z=-46;z>=-47;z--) walk(x,0,z);
		}
		for (int x=-31;x<=31;x++) walk(x,9,-19);
		assertEquals(new BlockPos(-7384,98,-3101),CORE);
		assertTrue(at(CORE.subtract(BASE)).is(Blocks.SEA_LANTERN));
		aim(new BlockPos(0,9,-27),CORE.subtract(BASE));
	}

	@Test void onlyTheSplitChainHangsInTheAperture() {
		for (int x=-26;x<=26;x++) for (int y=9;y<=65;y++) {
			var p=new BlockPos(x,y,-29);
			double dy=.91*(y-37);
			if (x*x+dy*dy>34*34) continue;
			if (x*x+dy*dy>=625) assertTrue(!at(p).isAir(),p::toString);
			else if (x!=0 && y>=29 && y<=43 && Math.abs(x)<=4) {
				int a=Math.abs(x);
				boolean tine=(a<=2 && y==29) || (a==2 && y>=30 && y<=33)
						|| (a>=2 && y==33) || (a==4 && y>=34 && y<=(x<0?43:40));
				assertEquals(tine,!at(p).isAir(),p::toString);
			} else if (x!=0 || y<14 || y==20 || y==21) assertTrue(at(p).isAir(),p::toString);
			else assertTrue(!at(p).isAir(),p::toString);
		}
	}

	@Test void everyArchAndCounterweightSurvivesShiftedChunkBoundaries() {
		assertArrayEquals(plot(0),plot(7));
	}

	private static BlockState[] plot(int shift) {
		var result=new BlockState[WORLD.length];
		for (int a=-64+shift;a<=55;a+=16) for (int b=-64+shift;b<=15;b+=16) {
			int left=a,back=b;
			CinderBreach.paint(new KingdomCanvas(5,a,b,(x,y,z,state)->{
				if ((x-left|z-back)>>>4!=0) fail("Crossed chunk at "+new BlockPos(x,y,z));
				if (Math.abs(x)>55 || z< -47 || z>15 || y<0 || y>=HEIGHT)
					fail("Escaped plot at "+new BlockPos(x,y,z));
				result[cell(x,y,z)]=state;
			}));
		}
		return result;
	}
}
