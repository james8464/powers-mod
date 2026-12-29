package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SunspireMillsTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	private void draw(int x,int z) {
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
			if (a<x || b<z || a>=x+16 || b>=z+16) fail("Escaped Sunspire chunk");
			if (y>=65) blocks.put(new BlockPos(a,y,b),state);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return blocks.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos p) {
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),()->"No footing at "+p+" on "+at(p));
		for (int i=1;i<=2;i++) {
			var q=p.above(i);
			assertTrue(at(q).isAir(),()->"Blocked at "+q+" by "+at(q));
		}
	}

	@Test
	void bothMillsCarryGrainAboveTheCartLanes() {
		mill(new BlockPos(1208,65,-2940),1,33,43);
		mill(new BlockPos(1112,65,-2943),-1,35,46);
	}

	private void mill(BlockPos p,int hand,int brake,int hub) {
		for (int x=(p.getX()-15)&~15;x<=p.getX()+15;x+=16)
			for (int z=(p.getZ()-10)&~15;z<=p.getZ()+11;z+=16) draw(x,z);
		for (int x=-15;x<=15;x++) for (int z=-2;z<=2;z++) walk(p.offset(x,0,z));
		int side=2*hand;
		for (int y=1;y<=hub-3;y++) {
			var rung=p.offset(side,y,-4);
			assertTrue(at(rung).is(Blocks.LADDER),rung::toString);
			assertEquals(Direction.SOUTH,at(rung).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(rung.north()).isFaceSturdy(EmptyBlockGetter.INSTANCE,rung.north(),Direction.SOUTH));
		}
		for (int y:new int[]{0,11,19,27,brake,hub-4}) walk(p.offset(side,y,-3));
		for (int x=-3;x<=3;x++) walk(p.offset(x,hub-4,-3));
		for (int z=-2;z<=3;z++) walk(p.offset(3*hand,hub-4,z));
		if (hand<0) for (int z=-4;z>=-6;z--) walk(p.offset(0,hub-4,z));
		for (int z=-3;z<=3;z++) walk(p.offset(side,27,z));
		walk(p.offset(hand,27,3));
		for (int z=3;z<=7;z++) walk(p.offset(0,27,z));
		assertTrue(at(p.offset(4*hand,20,0)).is(Blocks.GRINDSTONE));
		assertTrue(at(p.offset(0,28,2)).is(Blocks.COMPOSTER));
		assertTrue(at(p.offset(0,hub,11)).is(Blocks.OCHRE_FROGLIGHT));
		// Each sheet should extend well beyond the cap in its own quadrant.
		for (int turn=0;turn<4;turn++) {
			int gold=0;
			for (int u=-2;u<=10;u++) for (int v=7;v<=14;v++) {
				int x=u,y=v;
				for (int i=0;i<turn;i++) {
					int t=x;
					x=-y;
					y=t;
				}
				var s=at(p.offset(x,hub+y,9));
				if (s.is(Blocks.WOOL.yellow()) || s.is(Blocks.CONCRETE.yellow())) gold++;
			}
			assertTrue(gold>=16,p::toString);
		}
	}
}
