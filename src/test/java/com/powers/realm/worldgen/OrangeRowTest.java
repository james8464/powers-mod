package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class OrangeRowTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> chunks=new HashSet<>();

	/** The street rotates these plots half a turn, including the window and furnace states. */
	private record Shop(int west,int floor) {
		BlockPos at(int x,int y,int z) {
			var orange=ColourKingdom.ORANGE;
			return new BlockPos(orange.x()-west-x,64+floor+y,orange.z()-290-z);
		}
	}

	private BlockState read(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (chunks.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Shop escaped chunk");
				if (y>=76 && y<=97) blocks.put(new BlockPos(a,y,b),state);
			},Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private BlockState expect(BlockPos p,Block block) {
		BlockState found=read(p);
		assertTrue(found.is(block),()->"Expected "+block+" at "+p+" but found "+found);
		return found;
	}

	private void walk(BlockPos floor) {
		BlockState base=read(floor),feet=read(floor.above());
		assertTrue(base.isSolidRender(),()->"Poor footing at "+floor+" "+base);
		assertTrue(feet.isAir() || feet.getBlock() instanceof WoolCarpetBlock,
				()->"Obstructed by "+feet+" above "+floor);
		expect(floor.above(2),Blocks.AIR);
	}

	private void aisle(Shop shop,int end) {
		for (int z=-1;z>=end;z--) walk(shop.at(0,0,z));
	}

	@Test
	void citrusKitchenHasAnOpenRoofLanternAndBothWingsAreInReach() {
		var house=new Shop(266,12);
		aisle(house,-9);
		for (int x=-7;x<=7;x++) walk(house.at(x,0,-6));
		for (int z=-8;z<=-4;z++) walk(house.at(7,0,z));
		for (int x=-3;x<=2;x++) walk(house.at(x,0,-9));
		expect(house.at(6,2,-3),Blocks.POTTED_AZALEA);
		expect(house.at(0,3,-10),Blocks.SPRUCE_SHELF);
		expect(house.at(0,13,-6),Blocks.GLASS);
		for (int h=6;h<13;h++) expect(house.at(0,h,-6),Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			var pane=expect(house.at(s*2,4,-1),Blocks.STAINED_GLASS_PANE.yellow());
			assertTrue(pane.getValue(BlockStateProperties.EAST) && pane.getValue(BlockStateProperties.WEST));
			expect(house.at(s*3,3,-1),Blocks.STRIPPED_DARK_OAK_WOOD);
			walk(house.at(s*7,0,0));
		}
	}

	@Test
	void brewingStandFacesAClearAisleAndReadingPorchHasAnOpenSightline() {
		var house=new Shop(300,14);
		aisle(house,-5);
		for (int x=-8;x<=5;x++) walk(house.at(x,0,-5));
		for (int z=-5;z>=-9;z--) walk(house.at(-2,0,z));
		for (int x=-7;x<=-2;x++) walk(house.at(x,0,-9));
		expect(house.at(-6,2,-6),Blocks.BREWING_STAND);
		for (int x:new int[]{-7,-4}) {
			expect(house.at(x,3,-6),Blocks.HANGING_ROOTS);
			expect(house.at(x,4,-6),Blocks.SPRUCE_PLANKS);
		}
		walk(house.at(4,6,-2));
		walk(house.at(4,6,-1));
		expect(house.at(4,8,0),Blocks.AIR);
		expect(house.at(4,11,-1),Blocks.GLASS);
		expect(house.at(7,8,0),Blocks.POTTED_ALLIUM);
	}

	@Test
	void breadCanBeCarriedThroughBothHatchesAndEveryOvenCanBeReached() {
		var house=new Shop(332,14);
		aisle(house,-9);
		for (int z=-8;z<=-7;z++) for (int x=-8;x<=4;x++) walk(house.at(x,0,z));
		for (int x:new int[]{-8,-6,-5}) {
			walk(house.at(x,0,-9));
			var oven=expect(house.at(x,1,-10),x==-8?Blocks.FURNACE:Blocks.SMOKER);
			assertEquals(Direction.NORTH,oven.getValue(BlockStateProperties.HORIZONTAL_FACING));
		}
		for (int z=-7;z<=-4;z++) walk(house.at(4,0,z));
		for (int x=4;x<=8;x++) walk(house.at(x,0,-4));
		expect(house.at(3,2,-4),Blocks.CAKE);
		expect(house.at(6,2,0),Blocks.ORANGE_TULIP);
		expect(house.at(6,5,0),Blocks.ACACIA_STAIRS);
	}
}
