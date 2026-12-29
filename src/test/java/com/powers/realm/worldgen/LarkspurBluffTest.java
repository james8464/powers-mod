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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Check the final terrain, including the keep, neighbouring trees and chunk seams. */
class LarkspurBluffTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Set<Long> chunks=new HashSet<>();
	private final BlockState[][][] blocks=new BlockState[21][43][62];

	private BlockState state(BlockPos pos) {
		int cx=pos.getX()&~15,cz=pos.getZ()&~15;
		if (chunks.add(((long)cx<<32) | (cz&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,s)->{
				if (a<cx || a>=cx+16 || b<cz || b>=cz+16) fail("Escaped chunk at "+a+", "+b);
				int x=a-982,z=b+3491,y=h-79;
				if (x>=0 && x<21 && z>=0 && z<43 && y>=0 && y<62) blocks[x][z][y]=s;
			}),Blocks.SEA_LANTERN).paint();
		}
		var s=blocks[pos.getX()-982][pos.getZ()+3491][pos.getY()-79];
		return s==null ? Blocks.AIR.defaultBlockState() : s;
	}

	@Test
	void bothLanesClimbToTheOpenShelfAboveTheKeep() {
		for (int x=985;x<=989;x++) for (int z=-3468;z<=-3456;z++) {
			var summit=new BlockPos(x,127,z);
			floor(summit);
			for (int h=1;h<=12;h++) {
				var p=summit.above(h);
				assertTrue(state(p).isAir(),()->"Shelf obstructed at "+p+" by "+state(p));
			}
		}
		assertTrue(state(new BlockPos(991,126,-3464)).is(Blocks.ROOTED_DIRT));
		assertTrue(state(new BlockPos(991,127,-3464)).is(Blocks.OAK_LOG));
		landing(1000,1001,81,-3491);
		flight(1000,81,-3489,Direction.SOUTH,8,88);
		landing(997,1001,88,-3481);
		flight(997,88,-3479,Direction.SOUTH,11,97);
		landing(997,1001,97,-3468);
		flight(1000,97,-3466,Direction.SOUTH,16,111);
		landing(1000,1001,111,-3450);
		flight(999,111,-3450,Direction.WEST,6,117);
		landing(992,993,117,-3450);
		flight(992,117,-3451,Direction.NORTH,8,125);
		landing(992,993,125,-3460);
		flight(991,125,-3460,Direction.WEST,2,127);
	}

	private void landing(int from,int to,int h,int z) {
		for (int x=from;x<=to;x++) for (int d=z;d<=z+1;d++) floor(new BlockPos(x,h,d));
	}

	private void flight(int x,int y,int z,Direction up,int length,int expected) {
		for (int lane=0;lane<2;lane++) {
			var foot=new BlockPos(x+lane*Math.abs(up.getStepZ()),y,z+lane*Math.abs(up.getStepX()));
			for (int i=0;i<length;i++) {
				var next=state(foot.above());
				if (next.getBlock() instanceof StairBlock) {
					var stair=foot.above();
					assertTrue(next.getValue(StairBlock.HALF)==Half.BOTTOM && next.getValue(StairBlock.FACING)==up,
							()->"Wrong pitch at "+stair+" on "+next);
					clear(stair.relative(up.getOpposite()).above(2));
					clear(stair.above());
					clear(stair.above(2));
					foot=stair;
					assertTrue(state(stair.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,stair.below(),Direction.UP));
				} else floor(foot);
				foot=foot.relative(up);
			}
			assertTrue(foot.getY()==expected,"Lost the next landing at "+foot);
		}
	}

	private void floor(BlockPos p) {
		assertTrue(state(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"Missing footing "+p+" "+state(p));
		clear(p.above());
		clear(p.above(2));
	}

	private void clear(BlockPos p) {
		assertTrue(state(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->"Blocked trail "+p+" "+state(p));
	}
}
