package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExileRestTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final BlockPos ORIGIN=new BlockPos(808,71,-3126);
	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	ExileRestTest() {
		tile(800,-3152);
		tile(800,-3136);
	}

	private void tile(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (((x-cx|z-cz)>>>4)!=0) fail("Escaped camp chunk");
			if (y>=70 && y<=82) blocks.put(new BlockPos(x,y,z),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(int x,int y,int z) {
		return blocks.getOrDefault(ORIGIN.offset(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private void walk(int x,int y,int z) {
		var p=ORIGIN.offset(x,y,z);
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
		assertTrue(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),p::toString);
	}

	@Test
	void theOldBendAndBothStepsReachTheDesk() {
		assertEquals(new BlockPos(807,73,-3135),ExileRest.CRACK);
		for (int x=-3;x<=3;x++) walk(x,2,-11);
		assertTrue(at(-3,4,-9).is(Blocks.TORCH),"The main passage lost its torch");
		for (int z=-10;z<=-8;z++) walk(-1,2,z);
		assertTrue(at(0,3,-9).is(Blocks.CHISELED_STONE_BRICKS));
		assertTrue(at(-1,5,-9).is(Blocks.CAVE_VINES));
		assertEquals(25,at(-1,5,-9).getValue(BlockStateProperties.AGE_25));
		walk(-2,2,-8);
		for (int i=0;i<2;i++) {
			int y=2-i,z=-7+i;
			var stair=at(-2,y,z);
			assertTrue(stair.getBlock() instanceof StairBlock);
			assertEquals(Direction.NORTH,stair.getValue(StairBlock.FACING));
			for (int j=1;j<=3;j++) assertTrue(at(-2,y+j,z).isAir());
		}
		for (int z=-5;z<=0;z++) walk(-2,0,z);
		for (int x=-2;x<=1;x++) walk(x,0,0);
		for (int z=1;z<=2;z++) walk(1,0,z);
		for (int x=2;x<=4;x++) walk(x,0,2);
	}

	@Test
	void theGreyCotAndEmptyCrownRemainVisibleUnderTheirLintels() {
		assertEquals(new BlockPos(813,72,-3124),ExileRest.DESK);
		assertTrue(blocks.get(ExileRest.DESK).is(Blocks.CHISELED_SANDSTONE));
		assertTrue(at(5,2,2).isAir() && at(6,2,2).is(Blocks.POTTED_ORANGE_TULIP));
		for (int x=5;x<=6;x++) {
			var bed=at(x,1,1);
			assertTrue(bed.is(Blocks.BED.gray()));
			assertEquals(x==5?BedPart.FOOT:BedPart.HEAD,bed.getValue(BlockStateProperties.BED_PART));
			assertEquals(Direction.EAST,bed.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(x,2,1).isAir() && at(x,3,1).isAir());
		}
		assertTrue(at(4,4,1).is(Blocks.STRIPPED_DARK_OAK_LOG));
		assertTrue(at(0,2,3).is(Blocks.CARPET.red()) && at(0,3,3).isAir());
		for (int x=-2;x<=2;x++) {
			assertTrue(at(x,3,4).isAir() && at(x,3,5).is(Blocks.COAL_BLOCK));
			assertEquals(x%2==0,at(x,4,4).isAir());
			assertEquals(x==0,at(x,5,4).isAir());
		}
	}

	@Test
	void theGlowingSeamContainsNoOpenLightOrFluid() {
		int lights=0;
		for (int x=-6;x<=7;x++) for (int z=-9;z<=5;z++) for (int y=0;y<=7;y++) {
			var block=at(x,y,z);
			assertTrue(block.getFluidState().isEmpty());
			assertFalse(block.is(Blocks.FIRE) || block.is(Blocks.SOUL_FIRE) || block.is(Blocks.MAGMA_BLOCK));
			if (!block.is(Blocks.SHROOMLIGHT) && !block.is(Blocks.GLOWSTONE) && !block.is(Blocks.OCHRE_FROGLIGHT)) continue;
			var glass=at(x<0?x+1:x-1,y,z);
			assertTrue(glass.is(Blocks.STAINED_GLASS.orange()) || glass.is(Blocks.STAINED_GLASS.red())
					|| glass.is(Blocks.STAINED_GLASS.yellow()),"Unsealed light at "+ORIGIN.offset(x,y,z));
			lights++;
		}
		assertEquals(15,lights);
	}
}
