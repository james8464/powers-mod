package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A duty room and a waiting room on opposite sides of a speaking slit.
 * Even with a second player at the switch, the inside plate opens the door. */
final class RiverGuard {
	private static final Block BEAM=Blocks.DARK_OAK_LOG, FIR=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIME=Blocks.STAINED_GLASS.lime();
	private RiverGuard() {}

	static void paint(KingdomLot p) {
		p.box(6,10,-5,8,10,-4,Blocks.SPRUCE_PLANKS);
		p.box(6,11,-5,8,14,-4,Blocks.AIR);
		p.box(7,10,-6,7,11,-6,BEAM);
		p.box(7,10,-3,7,11,-3,BEAM);
		p.box(7,10,-10,18,10,3,Blocks.DARK_OAK_PLANKS);
		p.box(9,10,-9,16,10,2,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{8,12,17}) p.box(x,9,-10,x,9,5,BEAM);
		for (int z:new int[]{-9,-5,-1,3}) p.box(7,9,z,18,9,z,FIR);
		for (int x:new int[]{8,17}) {
			p.box(x,11,-10,x,14,3,Blocks.DARK_OAK_PLANKS);
			p.box(x,14,-9,x,14,2,LIME);
			p.box(x,15,-10,x,15,3,FIR);
			for (int z:new int[]{-10,-7,-2,3}) p.box(x,11,z,x,15,z,BEAM);
			var side=p.at(x,-4,x==8?1:3);
			for (int i=0;i<=1;i++) side.across(i,12,0,Blocks.GLASS_PANE);
		}
		for (int z:new int[]{-10,3}) {
			p.box(8,11,z,17,13,z,Blocks.DARK_OAK_PLANKS);
			p.box(8,14,z,17,14,z,LIME);
			p.box(8,15,z,17,15,z,FIR);
			for (int x:new int[]{8,13,17}) p.box(x,11,z,x,15,z,BEAM);
			for (int x=10;x<=12;x++) p.across(x,12,z,Blocks.GLASS_PANE);
		}
		p.box(7,9,-5,8,9,-4,BEAM);
		WardenHouse.door(p.c,8,11,-5,Blocks.SPRUCE_DOOR,EAST,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,15,11,3,Blocks.DARK_OAK_DOOR,NORTH,DoorHingeSide.RIGHT);
		partition(p);
		desk(p);
		berth(p);
		balcony(p);
		cap(p);
	}

	private static void partition(KingdomLot p) {
		p.box(9,11,-2,16,15,-2,Blocks.STONE_BRICKS);
		p.box(12,12,-2,15,12,-2,Blocks.AIR);
		p.box(12,11,-2,15,11,-2,Blocks.POLISHED_ANDESITE);
		p.box(12,13,-2,15,13,-2,Blocks.SMOOTH_STONE);
		p.put(11,12,-2,Blocks.CHISELED_STONE_BRICKS);
		p.put(11,13,-2,Blocks.REDSTONE_LAMP);
		WardenHouse.door(p.c,10,11,-2,Blocks.IRON_DOOR,SOUTH,DoorHingeSide.LEFT);
		// Both switches strongly power the same full block next to the upper half.
		p.c.state(11,12,-3,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH));
		p.c.state(11,12,-1,Blocks.STONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		p.put(10,11,-1,Blocks.STONE_PRESSURE_PLATE);
	}

	private static void desk(KingdomLot p) {
		p.box(14,11,-9,16,13,-9,Blocks.BOOKSHELF);
		p.box(16,11,-8,16,11,-6,Blocks.SPRUCE_PLANKS);
		p.workstation(15,11,-8,Blocks.LECTERN);
		p.put(16,12,-8,Blocks.LANTERN);
		p.put(16,11,-7,Blocks.CARTOGRAPHY_TABLE);
		p.put(16,12,-6,Blocks.FLOWER_POT);
		p.stair(14,11,-7,Blocks.DARK_OAK_STAIRS,WEST);
		p.box(11,10,-7,13,10,-5,Blocks.WOOL.green());
		p.put(12,10,-6,Blocks.WOOL.lime());
		p.put(9,11,-9,Blocks.CRAFTING_TABLE);
		p.workstation(9,11,-8,Blocks.BARREL);
		p.put(9,12,-8,Blocks.POTTED_FERN);
		p.put(9,11,-3,Blocks.WATER_CAULDRON);
		p.box(13,11,-3,15,11,-3,FIR);
		p.put(12,15,-6,Blocks.IRON_CHAIN);
		p.hanging(12,14,-6);
	}

	private static void berth(KingdomLot p) {
		var bed=Blocks.BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.c.state(9,11,1,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.c.state(9,11,2,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.put(10,11,2,Blocks.BARREL);
		p.put(10,12,2,Blocks.LANTERN);
		p.box(16,11,-1,16,11,1,Blocks.DARK_OAK_SLAB);
		p.put(16,11,2,Blocks.SPRUCE_PLANKS);
		p.put(16,12,2,Blocks.POTTED_AZURE_BLUET);
		p.box(12,10,0,13,10,2,Blocks.WOOL.lime());
		p.put(12,10,1,Blocks.WOOL.white());
		p.box(9,15,0,16,15,0,FIR);
		p.hanging(13,14,0);
	}

	private static void balcony(KingdomLot p) {
		p.box(9,10,4,17,10,6,Blocks.SPRUCE_PLANKS);
		p.box(9,10,6,17,10,6,FIR);
		p.box(9,9,5,17,9,5,BEAM);
		for (int x=10;x<=16;x++) p.across(x,11,6,Blocks.DARK_OAK_FENCE);
		for (int x:new int[]{9,17}) {
			p.box(x,10,6,x,15,6,BEAM);
			p.box(x,15,4,x,15,6,FIR);
			var side=p.at(x,4,1);
			for (int u=0;u<=1;u++) side.across(u,11,0,Blocks.DARK_OAK_FENCE);
			p.put(x,10,6,COPPER);
			p.put(x,14,7,Blocks.IRON_CHAIN);
			p.hanging(x,13,7);
			p.corbel(x,9,6,Blocks.SPRUCE_STAIRS,NORTH);
			p.shutter(x,12,4,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(9,15,6,17,15,6,FIR);
		p.box(9,15,7,17,15,7,Blocks.DARK_OAK_SLAB);
		p.box(10,11,4,12,11,4,Blocks.SPRUCE_SLAB);
		p.put(13,11,4,Blocks.BEEHIVE);
		p.put(13,12,4,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.put(9,11,7,Blocks.AZALEA_LEAVES);
		p.put(10,11,7,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(9,10,7,Blocks.OAK_LEAVES);
	}

	private static void cap(KingdomLot p) {
		// A low canopy with a glazed clerestory under the rafters.
		p.box(8,16,-10,17,16,5,Blocks.DARK_OAK_PLANKS);
		p.box(9,17,-9,16,17,3,Blocks.DARK_PRISMARINE);
		for (int x=7;x<=18;x++) {
			p.stair(x,16,-11,Blocks.DARK_OAK_STAIRS,SOUTH);
			p.stair(x,16,6,Blocks.DARK_OAK_STAIRS,NORTH);
			p.stair(x,17,4,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),NORTH);
			p.stair(x,17,-10,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),SOUTH);
		}
		for (int z=-10;z<=5;z++) {
			p.stair(7,16,z,Blocks.DARK_OAK_STAIRS,EAST);
			p.stair(18,16,z,Blocks.DARK_OAK_STAIRS,WEST);
			p.stair(8,17,z,Blocks.DARK_PRISMARINE_STAIRS,EAST);
			p.stair(17,17,z,Blocks.DARK_PRISMARINE_STAIRS,WEST);
		}
		for (int z:new int[]{-8,-6,-4,0}) {
			p.box(11,16,z,14,17,z,LIME);
			p.put(15,17,z,Blocks.MOSS_BLOCK);
		}
		for (int x=9;x<=12;x++) {
			p.box(x,17,5,x,17,6,Blocks.OAK_LEAVES);
			if (x!=10) p.put(x,16,7,Blocks.AZALEA_LEAVES);
		}
		p.box(16,16,4,18,17,6,Blocks.DARK_OAK_LEAVES);
		p.box(17,15,5,18,16,5,Blocks.OAK_LEAVES);
		p.put(18,14,5,Blocks.OAK_LEAVES);
		p.put(18,13,5,Blocks.AZALEA_LEAVES);
	}
}
