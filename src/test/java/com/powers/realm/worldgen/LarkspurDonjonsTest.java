package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** The four flights turn twice and cross a chunk edge on the west side. Check the finished keep. */
class LarkspurDonjonsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Set<Long> chunks=new HashSet<>();
	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private BlockState state(BlockPos p) {
		int x=p.getX()&~15,z=p.getZ()&~15;
		if (chunks.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,b,d,s)->{
				if (a<x || a>=x+16 || d<z || d>=z+16) fail("Tower escaped chunk at "+a+", "+d);
				if (b<98 || b>155 || Math.abs(Math.abs(a-946)-34)>6 || Math.abs(d+3547)>6) return;
				var key=new BlockPos(a,b,d);
				if (s.isAir()) cells.remove(key);
				else cells.put(key,s);
			}),Blocks.SEA_LANTERN).paint();
		}
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	@Test
	void bothStairsConnectTheYardToTheCurtainAndTheLookouts() {
		for (int s:new int[]{-1,1}) {
			var base=new BlockPos(946+34*s,98,-3547);
			for (int i=0;i<=6;i++) {
				walk(base.offset(0,17,i));
				walk(base.offset(-s*i,17,0));
				if (i>=3) walk(base.offset(0,0,i));
			}
			for (int u=-1;u<=1;u++) {
				for (int d=5;d<=6;d++) {
					arch(base.offset(u,0,d));
					arch(base.offset(u,17,d));
					arch(base.offset(-s*d,17,u));
				}
			}
			for (int i=1;i<=3;i++) walk(base.offset(s*i,0,3));
			for (int i=0;i<6;i++) {
				stair(base.offset(3*s,1+i,2-i),Direction.NORTH);
				stair(base.offset(2*s,7+i,-3+i),Direction.SOUTH);
				if (i<5) stair(base.offset(3*s,13+i,2-i),Direction.NORTH);
				stair(base.offset((2-i)*s,18+i,-3),s<0?Direction.EAST:Direction.WEST);
			}
			for (int i=2;i<=3;i++) {
				walk(base.offset(s*i,6,-4));
				walk(base.offset(s*i,12,3));
			}
			walk(base.offset(3*s,17,-3));
			for (int i=-4;i<=3;i++) walk(base.offset(i*s,17,-4));
			for (int i=-3;i<=0;i++) walk(base.offset(-4*s,17,i));
			walk(base.offset(-4*s,23,-3));
			walk(base.offset(-4*s,23,-2));
			if (s>0) {
				assertTrue(state(base.offset(0,25,0)).is(Blocks.BELL));
				for (int y=24;y<=30;y++) assertTrue(state(base.offset(2,y,-1)).is(Blocks.LADDER));
				walk(base.offset(2,30,0));
			} else assertTrue(state(base.offset(1,1,-2)).is(Blocks.DARK_OAK_FENCE_GATE));
		}
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->"Blocked by "+state(p)+" at "+p);
	}

	private void walk(BlockPos p) {
		assertTrue(state(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"Lost landing "+p+" at "+state(p));
		clear(p.above());
		clear(p.above(2));
	}

	private void arch(BlockPos p) {
		walk(p);
		clear(p.above(3));
		clear(p.above(4));
	}

	private void stair(BlockPos p,Direction face) {
		var step=state(p);
		assertTrue(step.is(Blocks.SPRUCE_STAIRS) && step.getValue(StairBlock.HALF)==Half.BOTTOM
				&& step.getValue(StairBlock.FACING)==face,()->"Bad stair "+p+" at "+step);
		clear(p.above());
		clear(p.above(2));
		clear(p.relative(face.getOpposite()).above(2));
	}
}
