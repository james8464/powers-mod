package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WatchmakerCottageTest {
	private static final Map<BlockPos,BlockState> WORLD=new HashMap<>();

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int west=-32;west<=0;west+=16) for (int north=-3168;north<=-3152;north+=16)
			new RealmLandscape(RealmAtlas.BETWEEN,west,north,(x,y,z,s)->{
				if (y>=63 && y<=90) WORLD.put(new BlockPos(x,y,z),s);
			},Blocks.SEA_LANTERN).paint();
	}

	private static BlockState at(int x,int y,int z) {
		return WORLD.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void step(int x,int y,int z,boolean rise) {
		var tile=at(x,y,z);
		var p=new BlockPos(x,y,z);
		if (rise) {
			assertTrue(tile.getBlock() instanceof StairBlock,p::toString);
			assertEquals(Direction.EAST,tile.getValue(StairBlock.FACING),p::toString);
		} else assertTrue(tile.isSolidRender(),p::toString);
		for (int h=1;h<=2;h++) assertTrue(at(x,y+h,z).isAir(),p::toString);
	}

	@Test void theThreeStepsLeadOffTheLibraryTrackToBothRooms() {
		for (int x=-17;x<=-7;x++) for (int z=-3156;z<=-3154;z++)
			step(x,64+Math.max(0,(x+14)/2),z,x>=-12 && x%2==0);
		var door=at(-6,68,-3155);
		assertTrue(door.is(Blocks.SPRUCE_DOOR));
		assertEquals(Direction.EAST,door.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(DoubleBlockHalf.UPPER,at(-6,69,-3155).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		for (int x=-5;x<=1;x++) step(x,67,-3155,false);
		step(2,68,-3155,true);
		step(3,68,-3155,false);
		step(4,68,-3155,false);
		assertTrue(at(5,69,-3155).is(Blocks.GRINDSTONE));
		for (int z=-3155;z<=-3151;z++) step(-4,67,z,false);
		for (int z=-3152;z<=-3151;z++) for (int h=1;h<=6;h++) {
			step(h-4,h+67,z,true);
			assertTrue(at(h-4,h+67,z).is(Blocks.DARK_OAK_STAIRS));
		}
		for (int z=-3155;z<=-3151;z++) step(3,73,z,false);
	}

	@Test void theUphillWorkshopIsCutFreeOfTheBank() {
		for (int x=-5;x<=5;x++) for (int z=-3159;z<=-3151;z++) for (int y=68;y<=77;y++) {
			var state=at(x,y,z);
			assertTrue(!state.is(Blocks.DIRT) && !state.is(Blocks.GRASS_BLOCK) && !state.is(Blocks.MOSS_BLOCK)
					&& !state.is(Blocks.SAND) && !state.is(Blocks.ACACIA_LEAVES),new BlockPos(x,y,z)::toString);
		}
	}

	@Test void theDialCanBeWoundFromTheLandingAndBothLampsReachTheBooks() {
		assertEquals(new BlockPos(5,77,-3155),WatchmakerCottage.DIAL);
		assertTrue(at(5,77,-3155).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(5,76,-3155).is(Blocks.IRON_CHAIN));
		assertTrue(at(5,75,-3155).is(Blocks.GOLD_BLOCK));
		for (int x=2;x<=4;x++) for (int y=74;y<=77;y++)
			assertTrue(at(x,y,-3155).isAir(),new BlockPos(x,y,-3155)::toString);
		assertTrue(at(-1,70,-3159).is(Blocks.BIRCH_SHELF));
		assertTrue(at(-1,69,-3159).is(Blocks.LANTERN));
		assertTrue(at(0,69,-3159).is(Blocks.BOOKSHELF));
		assertTrue(at(-2,75,-3159).is(Blocks.LANTERN));
		assertTrue(at(-1,75,-3159).is(Blocks.BOOKSHELF));
		assertTrue(at(0,72,-3164).is(Blocks.CACTUS));
		assertTrue(at(-6,69,-3165).is(Blocks.CACTUS));
	}

	@Test void theClearingDoesNotReachTheOldRoadOrTreesEvenAtDifferentChunkOffsets() {
		assertEquals(cottage(0),cottage(9));
	}

	private static Map<BlockPos,BlockState> cottage(int shift) {
		var house=new HashMap<BlockPos,BlockState>();
		for (int x=-24-shift;x<=0;x+=16) for (int z=-104-shift;z<=-84;z+=16) {
			int west=x,north=z;
			WatchmakerCottage.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				assertTrue(a>=west && a<west+16 && b>=north && b<north+16);
				assertTrue(a>=-22 && a<=0 && b>=-98 && b<=-84);
				assertTrue(a-GreatLibraryBank.path(-b)>2);
				assertTrue(s.getFluidState().isEmpty());
				house.put(new BlockPos(a,y,b),s);
			}).finished());
		}
		return house;
	}
}
