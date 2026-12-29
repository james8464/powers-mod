package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow the dressed world across the sally port seam, down six risers and into the refuge. */
class LarkspurRefugeTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos LODGE=new BlockPos(928,92,-3572);
	private final Set<Long> chunks=new HashSet<>();
	private final BlockState[][][] cells=new BlockState[48][32][28];

	private BlockState state(BlockPos p) {
		int cx=p.getX()&~15,cz=p.getZ()&~15;
		if (chunks.add(((long)cx<<32) | (cz&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,s)->{
				if (a<cx || a>=cx+16 || b<cz || b>=cz+16) fail("Escaped chunk at "+a+", "+b);
				int x=a-917,z=b+3579;
				if (x>=0 && x<48 && z>=0 && z<32 && y>=91 && y<119) cells[x][z][y-91]=s;
			}),Blocks.SEA_LANTERN).paint();
		}
		var s=cells[p.getX()-917][p.getZ()+3579][p.getY()-91];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	@Test
	void theKeeperCanWalkOutOfTheBarracksAndReachTheBellAndHorse() {
		assertAll(this::escape,this::stable,this::signal);
	}

	private void escape() {
		var gate=LODGE.offset(33,7,21);
		assertTrue(state(gate.south().below()).is(Blocks.GOLD_BLOCK));
		assertTrue(state(new BlockPos(936,100,-3549)).is(Blocks.BELL));
		assertTrue(state(gate).is(Blocks.DARK_OAK_FENCE_GATE));
		clear(gate.above());
		clear(gate.south());
		clear(gate.south().above());
		for (int z=20;z>=12;z--) walk(LODGE.offset(33,6,z));
		int y=6,z=12;
		for (int x=33;x>=7;x--) {
			int bend=LarkspurRefuge.path(x);
			assertTrue(bend<=z && z-bend<=1);
			int drop=descend(LODGE.offset(x,y,z));
			for (int v=bend-1;v<=z+1;v++) assertEquals(drop,descend(LODGE.offset(x,y,v)));
			y-=drop;
			z=bend;
		}
		assertEquals(0,y);
		assertEquals(4,z);
		for (int v=5;v<=10;v++) walk(LODGE.offset(26,4,v));
		assertTrue(state(LODGE.offset(26,5,2)).is(Blocks.CHISELED_STONE_BRICKS));
	}

	private int descend(BlockPos p) {
		var surface=state(p);
		if (!(surface.getBlock() instanceof StairBlock)) {
			walk(p);
			return 0;
		}
		assertTrue(surface.getValue(StairBlock.HALF)==Half.BOTTOM && surface.getValue(StairBlock.FACING)==Direction.EAST,
				()->"Wrong direction at "+p);
		clear(p.above());
		clear(p.above(2));
		clear(p.west().above(2));
		return 1;
	}

	private void stable() {
		for (int x=-6;x<=7;x++) walk(LODGE.offset(x,0,5));
		for (int x=-6;x<=-4;x++) for (int z=0;z<=6;z++) {
			var p=LODGE.offset(x,0,z);
			walk(p);
			clear(p.above(3));
			clear(p.above(4));
		}
		assertTrue(state(LODGE.offset(-8,1,0)).is(Blocks.WATER_CAULDRON));
		assertTrue(state(LODGE.offset(1,1,1)).is(Blocks.SPRUCE_DOOR));
		for (int z=2;z<=5;z++) walk(LODGE.offset(1,0,z));
	}

	private void signal() {
		var bell=new BlockPos(934,93,-3568);
		var s=state(bell);
		assertTrue(s.is(Blocks.BELL) && s.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.WEST);
		assertTrue(state(bell.below()).is(Blocks.GOLD_BLOCK));
		for (int x=3;x<=5;x++) walk(LODGE.offset(x,0,4));
		for (int z=2;z<=5;z++) walk(LODGE.offset(7,0,z));
		assertTrue(state(LODGE.offset(5,10,2)).is(Blocks.LANTERN));
	}

	private void walk(BlockPos floor) {
		assertTrue(state(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),
				()->"No support at "+floor+" on "+state(floor));
		clear(floor.above());
		clear(floor.above(2));
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->"Blocked by "+state(p)+" at "+p);
	}
}
