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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow the real dressed bank across chunk boundaries, including both turns and all seventeen treads. */
class EmberCryptTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos LODGE=new BlockPos(-62,74,-4538);
	private static final BlockPos PLEDGE=new BlockPos(-81,58,-4560);
	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	private void visit(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Crypt crossed its chunk");
			if (x<-90 || x>-62 || z<-4564 || z>-4529 || y<55 || y>84) return;
			var pos=new BlockPos(x,y,z);
			if (s.isAir()) blocks.remove(pos);
			else blocks.put(pos,s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return blocks.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos p) {
		assertTrue(at(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),()->p+" blocked by "+at(p));
	}

	private void solid(BlockPos p) {
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->p+" missing support on "+at(p));
	}

	private void walk(BlockPos p) {
		solid(p);
		clear(p.above());
		clear(p.above(2));
	}

	private void stair(BlockPos p,Direction up) {
		var s=at(p);
		assertTrue(s.getBlock() instanceof StairBlock && s.getValue(StairBlock.FACING)==up
				&& s.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Bad tread at "+p+" on "+s);
		solid(p.below());
		for (int dy=1;dy<=3;dy++) clear(p.above(dy));
	}

	@Test
	void theWindowFacesTheHollowAndTheWetGalleryHasADryWayBack() {
		for (int x=-96;x<=-64;x+=16) for (int z=-4576;z<=-4544;z+=16) visit(x,z);
		assertTrue(at(LODGE).is(Blocks.LODESTONE));
		for (int x=-4;x>=-14;x--) walk(LODGE.offset(x,0,9));
		for (int z=8;z>=0;z--) walk(LODGE.offset(-14,0,z));
		assertTrue(at(LODGE.offset(-12,2,0)).is(Blocks.GLASS_PANE));
		for (int x=-13;x>=-16;x--) clear(LODGE.offset(x,2,0));
		for (int z=-1;z<=1;z++) {
			stair(LODGE.offset(-15,0,z),Direction.EAST);
			stair(LODGE.offset(-16,-1,z),Direction.EAST);
			for (int x=-17;x>=-19;x--) {
				walk(LODGE.offset(x,-2,z));
				clear(LODGE.offset(x,1,z));
				solid(LODGE.offset(x,2,z));
			}
		}
		for (int i:new int[]{2,7}) for (int x=-26;x<=-25;x++)
			assertTrue(at(LODGE.offset(x,-5-i,-2-i)).is(Blocks.REDSTONE_WALL_TORCH));
		for (int side:new int[]{-1,1}) {
			assertTrue(at(PLEDGE.offset(side,-1,3)).is(Blocks.GLASS));
			assertTrue(at(PLEDGE.offset(side,2,0)).is(Blocks.END_ROD));
		}
		assertTrue(at(PLEDGE.above(3)).is(Blocks.END_ROD));

		for (int lane=0;lane<=1;lane++) {
			for (int i=0;i<5;i++) stair(LODGE.offset(-20-i,-2-i,lane),Direction.EAST);
			for (int z=-1;z<=1;z++) walk(LODGE.offset(-25-lane,-7,z));
			for (int i=0;i<10;i++) stair(LODGE.offset(-25-lane,-7-i,-2-i),Direction.SOUTH);
			for (int z=10;z>=5;z--) walk(PLEDGE.offset(-6-lane,-1,z));
			for (int x=-6;x<=0;x++) walk(PLEDGE.offset(x,-1,5+lane));
		}
		for (int x=-1;x<=1;x++) for (int z=1;z<=5;z++) walk(PLEDGE.offset(x,-1,z));
		for (var face:Direction.Plane.HORIZONTAL) walk(PLEDGE.relative(face).below());
		assertTrue(at(PLEDGE).is(Blocks.LODESTONE) && at(PLEDGE.above()).is(Blocks.STAINED_GLASS.red()));
		assertEquals(1,blocks.entrySet().stream().filter(e->e.getKey().getY()<74 && e.getValue().is(Blocks.LODESTONE)).count());
		for (int x=-9;x<=7;x++) for (int z=-4;z<=10;z++) {
			var floor=PLEDGE.offset(x,-1,z);
			solid(floor.above(10));
			if (!at(floor).is(Blocks.WATER)) continue;
			solid(floor.below());
			for (var side:Direction.Plane.HORIZONTAL) {
				var edge=floor.relative(side);
				if (!at(edge).is(Blocks.WATER)) solid(edge);
			}
		}
		assertTrue(at(PLEDGE.offset(-3,-1,2)).is(Blocks.WATER));
		assertTrue(at(PLEDGE.offset(3,-1,2)).is(Blocks.WATER));
	}
}
