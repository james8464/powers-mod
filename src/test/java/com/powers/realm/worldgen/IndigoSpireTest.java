package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow the complete ascent and drop on the finished terrain, independently of the tower painter. */
class IndigoSpireTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos CENTRE=new BlockPos(-1262,80,-3373);
	private final Set<Long> chunks=new HashSet<>();
	private final BlockState[][][] cells=new BlockState[35][35][164];

	private BlockState state(BlockPos p) {
		int cx=p.getX()&~15,cz=p.getZ()&~15;
		if (chunks.add(((long)cx<<32) | (cz&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,s)->{
				if (a<cx || a>=cx+16 || b<cz || b>=cz+16) fail("Spire escaped its chunk at "+a+", "+b);
				int x=a-CENTRE.getX()+17,z=b-CENTRE.getZ()+17,y=h-CENTRE.getY();
				if (x>=0 && x<35 && z>=0 && z<35 && y>=0 && y<164) cells[x][z][y]=s;
			}),Blocks.SEA_LANTERN).paint();
		}
		var s=cells[p.getX()-CENTRE.getX()+17][p.getZ()-CENTRE.getZ()+17][p.getY()-CENTRE.getY()];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	@Test
	void climbAllSixteenFlightsDropIntoWaterAndLeaveByTheSouthPassage() {
		assertAll(this::ascent,this::shaft,this::exit);
	}

	private void ascent() {
		var p=CENTRE.offset(10,0,6);
		walk(p);
		var up=Direction.NORTH;
		for (int flight=0;flight<16;flight++) {
			for (int i=0;i<10;i++) {
				clear(p.above(3)); // A player's head crosses the old tread as their feet rise.
				p=p.relative(up).above();
				stair(p,up);
			}
			if (flight==15) break;
			// Follow the inside of each chamfer, one cardinal step at a time.
			var left=up.getCounterClockWise();
			p=cross(p,up,3);
			p=cross(p,left,1);
			p=cross(p,up,2);
			p=cross(p,left,1);
			p=cross(p,up,1);
			p=cross(p,left,2);
			up=left;
		}
		p=cross(p,Direction.EAST,1);
		p=cross(p,Direction.NORTH,6);
		assertEquals(CENTRE.offset(5,160,4),p);
	}

	private void shaft() {
		assertTrue(state(CENTRE).is(Blocks.LODESTONE),"Missing stone under the pool");
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			var landing=CENTRE.offset(x,1,z);
			assertTrue(state(landing).is(Blocks.WATER),()->"Dry landing at "+landing);
			for (int y=82;y<=240;y++) {
				var p=landing.atY(y);
				var block=state(p);
				assertTrue(block.isAir() || block.is(Blocks.VINE) && block.getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),
						()->"Drop interrupted at "+p+" by "+block);
			}
		}
	}

	private void exit() {
		for (int z=5;z<=10;z++) walk(CENTRE.offset(0,1,z));
		var ground=CENTRE.south(11);
		clear(ground.above(3));
		walk(ground);
		var back=CENTRE.east(15);
		assertTrue(state(back).is(Blocks.LODESTONE),()->"Missing return stone at "+back);
		walk(back);
	}

	private BlockPos cross(BlockPos from,Direction direction,int length) {
		for (int i=1;i<=length;i++) walk(from.relative(direction,i));
		return from.relative(direction,length);
	}

	private void stair(BlockPos p,Direction up) {
		var s=state(p);
		assertTrue(s.is(Blocks.SPRUCE_STAIRS) && s.getValue(StairBlock.HALF)==Half.BOTTOM
				&& s.getValue(StairBlock.FACING)==up,()->"Expected a "+up+" stair at "+p+", found "+s);
		clear(p.above());
		clear(p.above(2));
	}

	private void walk(BlockPos p) {
		assertTrue(state(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"Lost footing at "+p+" on "+state(p));
		clear(p.above());
		clear(p.above(2));
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->"Blocked at "+p+" by "+state(p));
	}
}
