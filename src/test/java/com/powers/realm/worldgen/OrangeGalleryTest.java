package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrangeGalleryTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos FLOOR=new BlockPos(819,84,-4162);
	private final Map<Long,BlockState[]> tiles=new HashMap<>();

	private static BlockState[] tile(int a,int b) {
		var states=new BlockState[256*48];
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,state)->{
			if (((x-a|z-b)>>>4)!=0) fail("Escaped gallery chunk");
			if (y>=68 && y<116) states[256*(y-68)+16*(z-b)+x-a]=state;
		},Blocks.SEA_LANTERN).paint();
		return states;
	}

	private BlockState at(int x,int y,int z) {
		var p=FLOOR.offset(x,y,z);
		int a=p.getX()&~15,b=p.getZ()&~15;
		var chunk=tiles.computeIfAbsent(((long)a<<32)|(b&0xffff_ffffL),k->tile(a,b));
		var state=chunk[256*(p.getY()-68)+16*(p.getZ()-b)+p.getX()-a];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void expect(int x,int y,int z,Block block) {
		var state=at(x,y,z);
		if (!state.is(block)) fail("Expected "+block+" at "+FLOOR.offset(x,y,z)+" found "+state);
	}

	private void walk(int x,int y,int z,Direction up) {
		var floor=at(x,y,z);
		if (up==null) {
			assertTrue(floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,FLOOR.offset(x,y,z),Direction.UP),
					()->"Lost footing at "+FLOOR.offset(x,y,z)+" found "+floor);
		} else {
			assertTrue(floor.getBlock() instanceof StairBlock,()->"Missing step at "+FLOOR.offset(x,y,z));
			assertEquals(up,floor.getValue(StairBlock.FACING));
		}
		expect(x,y+1,z,Blocks.AIR);
		expect(x,y+2,z,Blocks.AIR);
	}

	@Test
	void broadStairConnectsTheWestRoadToTheOpenDoubleDoor() {
		walk(0,-12,-49,null);
		for (int i=0;i<2;i++) {
			for (int z=-48;z<=-19;z++) {
				int y=OrangeGallery.stair(z);
				walk(i,y,z,y>OrangeGallery.stair(z-1) ? Direction.SOUTH : null);
			}
			for (int y=1;y<=2;y++) {
				expect(i,y,-18,Blocks.ACACIA_DOOR);
				var door=at(i,y,-18);
				assertTrue(door.getValue(DoorBlock.OPEN));
				assertEquals(y==1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER,door.getValue(DoorBlock.HALF));
			}
			for (int z=-17;z<=13;z++) walk(i,0,z,null);
		}
		assertNotEquals(at(0,1,-18).getValue(DoorBlock.HINGE),at(1,1,-18).getValue(DoorBlock.HINGE));
	}

	@Test
	void theRoseAndRecordsAreReachableFromTheFront() {
		assertEquals(FLOOR.offset(-6,1,-25),OrangeGallery.ROSE);
		assertEquals(FLOOR.offset(-5,1,-16),OrangeGallery.LECTERN);
		assertEquals(FLOOR.offset(-6,2,-17),OrangeGallery.BOOKSHELF);
		expect(-6,0,-25,Blocks.GRASS_BLOCK);
		expect(-6,1,-25,Blocks.ROSE_BUSH);
		expect(-6,2,-25,Blocks.ROSE_BUSH);
		assertEquals(DoubleBlockHalf.UPPER,at(-6,2,-25).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		walk(-5,0,-25,null);
		expect(-5,1,-16,Blocks.LECTERN);
		assertEquals(Direction.SOUTH,at(-5,1,-16).getValue(BlockStateProperties.HORIZONTAL_FACING));
		expect(-6,1,-17,Blocks.BARREL);
		expect(-6,2,-17,Blocks.BOOKSHELF);
		for (int x=-6;x<=0;x++) walk(x,0,-15,null);
	}

	@Test
	void bridgeAndCartersLaneBothReachTheWorkshop() {
		for (int x=0;x<=47;x++) walk(x,0,0,null);
		for (int s:new int[]{-1,1}) {
			expect(24,1,3*s,Blocks.ANVIL);
			expect(24,2,3*s,Blocks.CARPET.orange());
			expect(27,5,s,Blocks.LANTERN);
			assertTrue(at(27,5,s).getValue(BlockStateProperties.HANGING));
		}
		walk(29,-14,-49,null);
		for (int z=-48;z<=16;z++) {
			int y=OrangeGallery.lane(z);
			walk(29,y,z,y>OrangeGallery.lane(z-1) ? Direction.SOUTH : null);
		}
		for (int x=30;x<=47;x++) {
			int y=OrangeGallery.yard(x);
			walk(x,y,16,y>OrangeGallery.yard(x-1) ? Direction.EAST : null);
		}
		for (int z=0;z<16;z++) walk(47,0,z,null);
		expect(30,-8,-19,Blocks.AIR);
		expect(32,-8,-19,Blocks.LANTERN);
		expect(26,-8,-12,Blocks.LANTERN);
		expect(51,1,11,Blocks.BARREL);
		for (int x=46;x<=48;x++) for (int z=10;z<=13;z++) walk(x,0,z,null);
		expect(42,1,8,Blocks.LOOM);
		expect(51,1,6,Blocks.WATER_CAULDRON);
	}

	@Test
	void colourHouseKeepsTheWashFloorClearAndTheClothUnderCover() {
		for (int z=-45;z<=-29;z++) for (int x=-3;x<=4;x++) {
			int y=OrangeGallery.stair(z);
			walk(x,y,z,y>OrangeGallery.stair(z-1) ? Direction.SOUTH : null);
		}
		expect(44,4,-6,Blocks.WOOL.white());
		expect(44,2,-6,Blocks.WOOL.orange());
		expect(44,1,-6,Blocks.WOOL.red());
		expect(51,2,7,Blocks.WOOL.orange());
		expect(46,4,4,Blocks.LANTERN);
		expect(46,6,4,OchreHall.STUD);
		for (int z=-5;z<=8;z++) walk(48,0,z,null);
	}

	@Test
	void paintersCanClimbToTheBalconyAndLookDownThroughTheOpenRoof() {
		for (int y=1;y<=27;y++) expect(0,y,0,Blocks.AIR);
		for (int x:new int[]{-9,10}) {
			for (int y=1;y<=16;y++) {
				expect(x,y,4,Blocks.SCAFFOLDING);
				assertEquals(0,at(x,y,4).getValue(ScaffoldingBlock.DISTANCE));
			}
			for (int z=-12;z<=12;z++) {
				expect(x,16,z,Blocks.SCAFFOLDING);
				assertTrue(at(x,16,z).getValue(ScaffoldingBlock.DISTANCE)<=4);
				expect(x,17,z,Blocks.AIR);
				expect(x,18,z,Blocks.AIR);
			}
		}
		for (int x=-10;x>=-12;x--) walk(x,8,4,null);
		for (int x=-12;x>=-15;x--) walk(x,8,6,null);
		expect(2,11,17,Blocks.OCHRE_FROGLIGHT);
		expect(0,14,15,Blocks.CHISELED_STONE_BRICKS);
	}
}
