package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GreatStacksTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// The Hub floor origin is 8, 94, -3307. Repaint with shifted chunk
	// boundaries too, so a missed bay at a clipping edge is visible.
	private static final BlockState[] FLOOR=build(-40,-37);

	private static BlockState[] build(int west,int north) {
		var states=new BlockState[71*71*41];
		for (int a=west;a<=35;a+=16) for (int b=north;b<=35;b+=16) {
			int left=a,back=b;
			GreatStacks.paint(new KingdomCanvas(2,a,b,(x,y,z,s)->{
				if (x<left || x>=left+16 || z<back || z>=back+16) fail("Crossed a chunk boundary");
				if (Math.abs(x)>35 || Math.abs(z)>35 || y<0 || y>40) fail("Outside library at "+x+", "+y+", "+z);
				states[index(x,y,z)]=s;
			}));
		}
		return states;
	}

	private static int index(int x,int y,int z) {
		return (y*71+x+35)*71+z+35;
	}

	private static BlockState at(int x,int y,int z) {
		var s=FLOOR[index(x,y,z)];
		return s==null?Blocks.AIR.defaultBlockState():s;
	}

	private static void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Blocked at "+x+", "+y+", "+z+" by "+at(x,y,z));
	}

	private static void walk(int x,int y,int z) {
		var shape=at(x,y,z).getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("No floor at "+x+", "+y+", "+z);
		clear(x,y+1,z);
		clear(x,y+2,z);
	}

	private static void stair(int x,int y,int z,Direction up) {
		var s=at(x,y,z);
		if (!(s.getBlock() instanceof StairBlock) || s.getValue(StairBlock.FACING)!=up
				|| s.getValue(StairBlock.HALF)!=Half.BOTTOM) fail("Bad stair at "+x+", "+y+", "+z+" "+s);
		walk(x,y,z);
		clear(x,y+2,z-up.getStepZ());
	}

	@Test
	void theMainAisleLeadsPastTheReadingDeskIntoTheUnderstairArchive() {
		for (int x=-1;x<=1;x++) {
			for (int z=35;z>=3;z--) walk(x,0,z);
			stair(x,1,2,Direction.NORTH);
			for (int z=1;z>=-1;z--) walk(x,1,z);
		}
		assertTrue(at(0,2,-2).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(0,2,-2).getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int y=2;y<=40;y++) clear(0,y,0);
		for (int s:GreatStacks.SIDES) {
			for (int z=0;z>=-5;z--) walk(2*s,1,z);
			for (int z=7;z<=27;z+=5) for (int seat:new int[]{5,7,9}) {
				assertTrue(at(s*seat,1,z).is(Blocks.DARK_OAK_STAIRS));
				assertTrue(at(s*seat,2,z).is(Blocks.SPRUCE_TRAPDOOR));
			}
			for (int z:new int[]{-17,-25,-30}) for (int y=1;y<=3;y++) {
				var state=at(s*2,y,z);
				assertTrue(state.is(Blocks.BARREL));
				assertEquals(s<0?Direction.EAST:Direction.WEST,state.getValue(BlockStateProperties.FACING));
			}
		}
		for (int z=-6;z>=-30;z--) if (z!=-12) walk(0,0,z);
		assertTrue(at(0,1,-12).is(Blocks.DARK_OAK_DOOR));
		assertEquals(DoubleBlockHalf.LOWER,at(0,1,-12).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		assertEquals(DoubleBlockHalf.UPPER,at(0,2,-12).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		assertTrue(at(0,1,-31).is(Blocks.CHEST));
		clear(0,2,-31);
	}

	@Test
	void bothStairsMeetAndBothWingsReachCompleteGalleryCircuits() {
		for (int s:GreatStacks.SIDES) {
			for (int x=0;x<=9;x++) walk(s*x,0,-6);
			for (int x=5;x<=9;x++) for (int i=0;i<6;i++) stair(s*x,i+1,-7-i,Direction.NORTH);
			for (int z=-13;z>=-15;z--) walk(s*7,6,z);
			for (int x=0;x<=7;x++) walk(s*x,6,-15);
			for (int x=25;x<=31;x++) walk(s*x,13,-25);
			for (int z=-25;z<=-18;z++) walk(s*30,13,z);
			for (int x=29;x<=31;x++) for (int i=0;i<12;i++) stair(s*x,14+i,-17+i,Direction.SOUTH);
			for (int x=25;x<=31;x++) walk(s*x,25,-5);
			for (int z=-18;z<=-7;z++) {
				assertTrue(at(s*27,26,z).is(Blocks.DARK_OAK_FENCE));
				assertTrue(at(s*33,26,z).is(Blocks.DARK_OAK_FENCE));
			}
			for (int y:new int[]{13,25}) for (int i=-25;i<=25;i++) {
				walk(s*25,y,i);
				walk(i,y,s*25);
			}
		}
		walk(0,6,-16);
		for (int x=-4;x<=4;x++) for (int i=0;i<7;i++) stair(x,7+i,-17-i,Direction.NORTH);
		walk(0,13,-24);
	}

	@Test
	void twoDifferentDesksLeadToTheNorthCabinet() {
		assertEquals(new BlockPos(2,96,-3310),LibraryCatalogue.DESK);
		assertEquals(new BlockPos(8,109,-3339),LibraryCatalogue.CABINET);
		for (int x=-6;x<=-2;x++) walk(x,1,-1);
		walk(-6,1,-2);
		assertTrue(at(-6,2,-3).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(-6,2,-3).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(-6,1,-3).is(Blocks.CUT_COPPER.waxed().oxidized()));
		assertTrue(at(-7,2,-3).is(Blocks.POTTED_WHITE_TULIP));
		for (int z=-24;z>=-31;z--) walk(0,13,z);
		assertTrue(at(0,15,-32).is(Blocks.CHISELED_BOOKSHELF));
		assertEquals(Direction.SOUTH,at(0,15,-32).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(0,14,-32).is(Blocks.STRIPPED_BIRCH_WOOD));
		assertTrue(at(0,17,-32).is(Blocks.GOLD_BLOCK));
	}

	@Test
	void theThresholdColoursMatchTheFramedPanelAndRetainFullFooting() {
		var palette=new net.minecraft.world.level.block.Block[]{Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
				Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
				Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple()};
		for (int n=0;n<7;n++) {
			walk(n-3,6,-16);
			assertTrue(at(n-3,6,-16).is(palette[n]));
			assertTrue(at(-7,22-n,-33).is(palette[n]));
			assertTrue(at(7,22-n,-33).is(n%2==0?Blocks.STAINED_GLASS.black():Blocks.STAINED_GLASS.white()));
		}
		for (int x:new int[]{-5,5}) for (int i=0;i<6;i++)
			assertTrue(at(x,8+i,-17-i).is(Blocks.BIRCH_STAIRS));
	}

	@Test
	void bothEnchantmentBaysHaveSixteenShelvesAndNoChairBetweenBookAndTable() {
		for (int side:GreatStacks.SIDES) {
			int y=side<0?26:14,z=33*side;
			assertTrue(at(27,y,z).is(Blocks.ENCHANTING_TABLE));
			for (int dx:new int[]{-1,1}) for (int h=y;h<=y+1;h++) {
				for (int i=-1;i<=1;i++) clear(27+dx,h,z+i);
				for (int i=-1;i<=2;i++) assertTrue(at(27+dx*2,h,z-side*i).is(Blocks.BOOKSHELF));
			}
			walk(27,y-1,z-side);
		}
	}

	@Test
	void theStacksAndStudyRoomsSurviveDifferentChunkCuts() {
		assertArrayEquals(FLOOR,build(-35,-35));
		for (int y:new int[]{5,18,30}) assertTrue(at(21,y,14).is(Blocks.BOOKSHELF));
		assertTrue(at(-27,1,-30).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(27,1,-30).is(Blocks.LOOM));
		assertTrue(at(0,26,-20).is(Blocks.GOLD_BLOCK));
	}
}
