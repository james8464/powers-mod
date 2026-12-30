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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AlpineMarketTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockState[] COURT=paint(-46,-49);

	private static int index(int x,int y,int z) {
		return (y*75+x+37)*67+z+33;
	}

	private static BlockState[] paint(int x0,int z0) {
		var map=new BlockState[75*67*36];
		for (int x=x0;x<=37;x+=16) for (int z=z0;z<=33;z+=16) {
			int west=x-314,north=z-407;
			AlpineMarket.paint(new KingdomCanvas(0,west,north,(a,y,b,state)->{
				if (a<west || a>=west+16 || b<north || b>=north+16) fail("Crossed a chunk seam");
				if (Math.abs(a+314)>37 || Math.abs(b+407)>33 || y<37 || y>72) fail("Outside market "+a+", "+y+", "+b);
				map[index(a+314,y-37,b+407)]=state;
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		var state=COURT[index(x,y,z)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private static void walk(int x,int y,int z) {
		var shape=at(x,y,z).getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("No floor at "+x+", "+y+", "+z);
		for (int h=y+1;h<=y+2;h++) if (!at(x,h,z).isAir()) fail("Blocked at "+x+", "+h+", "+z+" by "+at(x,h,z));
	}

	private static void stair(int x,int y,int z,Direction up) {
		walk(x,y,z);
		var b=at(x,y,z);
		assertTrue(b.getBlock() instanceof StairBlock && b.getValue(StairBlock.HALF)==Half.BOTTOM);
		assertEquals(up,b.getValue(StairBlock.FACING));
		assertTrue(at(x-up.getStepX(),y+2,z-up.getStepZ()).isAir());
	}

	@Test
	void bothApproachesPassThroughTheIslandAndClimbToTheSurveyOffice() {
		assertArrayEquals(COURT,paint(-37,-33));
		for (int x=-2;x<=2;x++) for (int z=33;z>=-25;z--) walk(x,0,z);
		for (int z=10;z<=14;z++) for (int x=37;x>=0;x--) walk(x,0,z);
		assertTrue(at(0,1,-26).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(0,1,-26).getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int x=0;x>=-16;x--) walk(x,0,-17);
		walk(-16,0,-18);
		for (int i=0;i<8;i++) stair(-16,1+i,-19-i,Direction.NORTH);
		walk(-16,8,-27);
		for (int x=-16;x<=16;x++) walk(x,8,-28);
		for (int i=0;i<8;i++) stair(16,9+i,-27+i,Direction.SOUTH);
		walk(16,16,-19);
		for (int x=16;x>=0;x--) walk(x,16,-18);
		assertTrue(at(7,17,-24).is(Blocks.CARTOGRAPHY_TABLE));
	}

	@Test
	void bothTradeShopsHaveWalkableFrontsAndReachableLofts() {
		for (int z=-1;z<=3;z++) for (int s:new int[]{-1,1}) walk(9*s,0,z);
		for (int x=-9;x>=-26;x--) walk(x,0,3);
		for (int x=9;x<=26;x++) walk(x,0,-1);
		for (int z=3;z<=12;z++) walk(-26,0,z);
		for (int z=-1;z>=-7;z--) walk(26,0,z);
		for (int i=0;i<7;i++) {
			stair(-27-i,i+1,12,Direction.WEST);
			stair(27+i,i+1,-7,Direction.EAST);
		}
		walk(-34,7,12);
		walk(34,7,-7);
		assertTrue(at(-34,1,-4).is(Blocks.BLAST_FURNACE));
		assertTrue(at(29,1,3).is(Blocks.LOOM));
	}
}
