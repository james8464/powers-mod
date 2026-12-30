package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static com.powers.realm.worldgen.GreatStacks.BOOKS;
import static com.powers.realm.worldgen.GreatStacks.DARK;
import static com.powers.realm.worldgen.GreatStacks.HONEY;
import static com.powers.realm.worldgen.GreatStacks.WALNUT;

/** A closed reserve hung between the ribs of the north-east bindery ceiling. */
public final class LibraryVault {
	private LibraryVault() {}

	public static final BlockPos LEVER=new BlockPos(12,85,-3337);
	public static final BlockPos MARKER=new BlockPos(23,85,-3334);

	private static final Block STONE=Blocks.POLISHED_DEEPSLATE;
	private static final Block PALE=Blocks.POLISHED_DIORITE;
	private static final Block IVORY=Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block LEAF=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block STEPS=Blocks.DARK_OAK_STAIRS;

	// The existing west aisle and the line of sight to the chest stay open.
	static void mouth(KingdomCanvas c) {
		c.box(1,0,-21,2,0,-19,Blocks.AIR);
		for (int x=1;x<=2;x++) {
			c.stair(x,0,-18,STEPS,Direction.SOUTH);
			c.put(x,0,-22,WALNUT);
			c.put(x,1,-22,Blocks.DARK_OAK_SLAB);
		}
		c.put(1,0,-17,LEAF);
		c.put(3,1,-18,WALNUT);
		c.put(3,2,-18,BRASS);
		c.state(2,3,-18,Blocks.WALL_TORCH.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(0,-34,16,-18)) return;
		if (c.near(0,-31,5,-18)) descent(c);
		if (c.near(5,-34,16,-21)) {
			coffer(c);
			bindings(c);
			index(c);
			lamps(c);
		}
		if (c.near(4,-31,6,-26)) doors(c);
	}

	// The lower flight is clad from beneath, following the rake of the stairs.
	// Its western cheek meets the existing stone rib at the head of the flight.
	private static void descent(KingdomCanvas c) {
		for (int i=0;i<=10;i++) {
			int z=-18-i, y=-i;
			if (i>0) {
				c.box(1,y,z,2,-1,z,Blocks.AIR);
				for (int x=1;x<=2;x++) c.stair(x,y,z,STEPS,Direction.SOUTH);
			}
			c.box(1,y-1,z,2,y-1,z,WALNUT);
			if (i>=6) c.box(1,y+5,z,2,-1,z,DARK);
			if (i>=4) c.box(0,y-1,z,0,-1,z,i%3==0?BEAM:WALNUT);
			c.box(3,y-1,z,3,-1,z,i%3==0?BEAM:WALNUT);
			if (i==4 || i==8) c.put(3,y+2,z,i==4?Blocks.SHROOMLIGHT:LEAF);
		}
		c.box(0,-12,-31,5,-12,-27,BEAM);
		c.box(0,-11,-31,5,-11,-27,STONE);
		c.box(0,-10,-31,0,-1,-27,WALNUT);
		c.box(1,-10,-31,4,-1,-31,DARK);
		c.box(3,-10,-27,4,-1,-27,WALNUT);
		c.box(4,-10,-28,4,-1,-28,WALNUT);
		c.box(1,-10,-30,4,-5,-29,Blocks.AIR);
		c.box(3,-10,-28,4,-5,-28,Blocks.AIR);
		c.box(1,-5,-30,4,-5,-28,BEAM);
		c.box(1,-4,-30,4,-2,-28,WALNUT);
		c.box(1,-10,-31,4,-9,-31,STONE);
		c.box(1,-8,-31,4,-8,-31,BEAM);
		c.put(2,-7,-31,LEAF);
		c.put(3,-11,-29,BRASS);
		c.put(1,-11,-30,HONEY);
		c.put(1,-10,-30,Blocks.CARPET.brown());
		c.put(1,-6,-30,Blocks.IRON_CHAIN);
		new KingdomLot(c,0,0,0).hanging(1,-7,-30);
	}

	// Keep the ribs and the shelves below separate. The pendant boss is at
	// -13. The tallest lamp on the old shelving reaches -17.
	private static void coffer(KingdomCanvas c) {
		c.box(5,-12,-33,16,-12,-21,WALNUT);
		for (int x:new int[]{5,10,16}) c.box(x,-13,-33,x,-13,-21,PALE);
		for (int z:new int[]{-33,-27,-21}) {
			c.box(5,-13,z,16,-13,z,PALE);
			c.box(5,-12,z,16,-12,z,BRASS);
			for (int x:new int[]{5,10,16}) c.put(x,-13,z,x==10?HONEY:LEAF);
		}
		c.box(5,-11,-33,16,-11,-21,STONE);
		c.box(6,-10,-32,15,-2,-22,Blocks.AIR);
		c.box(5,-10,-33,5,-2,-21,DARK);
		c.box(16,-10,-33,16,-2,-21,DARK);
		for (int z:new int[]{-33,-21}) {
			c.box(5,-10,z,16,-2,z,WALNUT);
			c.box(5,-10,z,16,-9,z,PALE);
			c.box(5,-3,z,16,-3,z,BEAM);
			for (int x:new int[]{5,9,12,16}) c.box(x,-10,z,x,-2,z,IVORY);
		}
		for (int z:new int[]{-33,-30,-24,-21}) c.box(16,-10,z,16,-2,z,PALE);
		c.box(5,-2,-32,15,-2,-22,DARK);
		for (int x:new int[]{7,10,13}) c.box(x,-3,-32,x,-3,-22,WALNUT);
		for (int z:new int[]{-31,-27,-23}) c.box(6,-3,z,15,-3,z,WALNUT);
		for (int z:new int[]{-31,-23}) c.box(7,-11,z,14,-11,z,WALNUT);
		for (int x:new int[]{7,13}) {
			c.box(x,-11,-30,x,-11,-24,WALNUT);
			for (int z:new int[]{-30,-25}) c.put(x,-11,z,LEAF);
		}
		for (int z:new int[]{-29,-28}) c.box(6,-11,z,14,-11,z,Blocks.DEEPSLATE_TILES);
	}

	private static void doors(KingdomCanvas c) {
		c.box(5,-10,-30,5,-5,-27,PALE);
		for (int z:new int[]{-30,-27}) {
			c.put(5,-10,z,Blocks.QUARTZ_BRICKS);
			c.put(5,-9,z,Blocks.CHISELED_QUARTZ_BLOCK);
			c.put(5,-6,z,BRASS);
		}
		for (int z:new int[]{-29,-28}) {
			WardenHouse.door(c,5,-10,z,Blocks.IRON_DOOR,Direction.WEST,z==-29?DoorHingeSide.RIGHT:DoorHingeSide.LEFT);
			c.put(5,-11,z,PALE);
			c.put(6,-10,z,Blocks.STONE_PRESSURE_PLATE);
			c.put(4,-7,z,Blocks.SMOOTH_SANDSTONE);
			c.put(6,-7,z,Blocks.SMOOTH_SANDSTONE);
		}

		// Strong power through the northern jamb opens the near leaf directly.
		// The lead climbs onto the lintel to feed the far leaf. From the inside,
		// either plate releases its own door without needing the other circuit.
		c.state(4,-9,-30,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
		c.put(5,-7,-30,Blocks.AIR);
		var wire=Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE);
		c.state(5,-8,-30,wire.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.UP));
		for (int z=-29;z<=-28;z++) c.state(5,-7,z,wire.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE));
		c.put(4,-8,-30,PALE);
		c.put(6,-8,-30,PALE);
		c.put(4,-7,-30,BRASS);
		c.put(6,-7,-30,BRASS);
	}

	// The lowest two courses wrap round the open book. Two posts and a
	// missing volume break up the eighteen possible shelf faces, leaving 15.
	private static void bindings(KingdomCanvas c) {
		c.box(6,-10,-22,15,-4,-22,BOOKS);
		for (int x:new int[]{7,13,15}) {
			c.box(x,-10,-22,x,-4,-22,WALNUT);
			c.put(x,-5,-22,BRASS);
		}
		for (int x:new int[]{8,12}) {
			c.box(x,-10,-24,x,-9,-23,BOOKS);
			c.box(x,-8,-24,x,-8,-23,Blocks.SPRUCE_SLAB);
			c.put(x,-10,-22,BEAM);
			c.put(x,-8,-22,BRASS);
		}
		c.put(10,-9,-22,BEAM);
		c.put(10,-7,-22,Blocks.CHISELED_BOOKSHELF);
		c.box(9,-5,-22,11,-5,-22,BEAM);
		c.put(10,-5,-22,LEAF);
		c.put(10,-11,-24,Blocks.GILDED_BLACKSTONE);
		c.put(10,-10,-24,Blocks.ENCHANTING_TABLE);
		c.put(6,-10,-26,Blocks.CARTOGRAPHY_TABLE);
		c.put(6,-10,-25,Blocks.CRAFTING_TABLE);
		new KingdomLot(c,6,-24,3).workstation(0,-10,0,Blocks.LECTERN);
		c.put(6,-10,-23,BEAM);
		c.put(6,-9,-23,Blocks.POTTED_FERN);

		c.box(6,-10,-32,15,-4,-32,BOOKS);
		for (int x:new int[]{7,11,15}) {
			c.box(x,-10,-32,x,-4,-32,WALNUT);
			c.put(x,-5,-32,Blocks.SMOOTH_SANDSTONE);
		}
		c.box(12,-6,-32,13,-6,-32,DARK);
		c.put(13,-10,-32,Blocks.CHISELED_BOOKSHELF);
		for (int y=-10;y<=-5;y++) c.state(14,y,-31,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		window(c);
	}

	private static void window(KingdomCanvas c) {
		// A shallow light well projects into the bindery ceiling. Its five colours
		// repeat along a diagonal, with the darkest backing furthest from the sill.
		c.box(7,-10,-34,11,-4,-34,WALNUT);
		c.box(8,-9,-33,10,-6,-33,Blocks.AIR);
		c.box(8,-5,-33,10,-5,-33,Blocks.PEARLESCENT_FROGLIGHT);
		c.box(8,-8,-34,10,-7,-34,Blocks.PEARLESCENT_FROGLIGHT);
		c.box(8,-10,-32,10,-10,-32,BEAM);
		c.box(8,-5,-32,10,-5,-32,BEAM);
		var glass=Blocks.STAINED_GLASS;
		var colours=new Block[]{glass.lime(),glass.pink(),glass.cyan(),glass.purple(),glass.yellow()};
		for (int x=8;x<=10;x++) for (int y=-9;y<=-6;y++)
			c.put(x,y,-32,x==9 && y==-7?Blocks.GLASS:colours[(x+y+6)%5]);
		for (int[] spot:new int[][]{{8,-31,0},{9,-31,1},{10,-31,2},{9,-30,3},{10,-30,4},{11,-30,0},
				{10,-29,2},{11,-29,1},{12,-28,3}}) {
			int x=spot[0],z=spot[1];
			c.put(x,-12,z,z==-31?PALE:z==-30?Blocks.ANDESITE:STONE);
			c.put(x,-11,z,colours[spot[2]]);
		}
	}

	private static void index(KingdomCanvas c) {
		c.box(15,-10,-31,15,-4,-23,BOOKS);
		c.box(15,-10,-28,15,-5,-26,WALNUT);
		for (int z:new int[]{-28,-26}) {
			c.box(14,-10,z,14,-9,z,IVORY);
			c.box(14,-8,z,14,-6,z,Blocks.QUARTZ_PILLAR);
			c.put(14,-5,z,Blocks.SMOOTH_SANDSTONE);
			c.put(14,-4,z,BEAM);
		}
		c.put(14,-10,-27,Blocks.POLISHED_DIORITE_SLAB);
		c.put(15,-10,-27,BRASS);
		c.put(15,-9,-27,Blocks.CHISELED_DEEPSLATE);
		c.put(15,-8,-27,LEAF);
		c.put(14,-5,-27,BEAM);
		c.state(14,-7,-27,Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
		c.put(14,-11,-27,HONEY);
		c.put(15,-6,-30,DARK);
		c.put(15,-7,-24,BEAM);
	}

	private static void lamps(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		for (int x:new int[]{8,12}) {
			int z=x==8?-26:-30;
			int bottom=x==8?-6:-7;
			c.put(x,-3,z,WALNUT);
			c.box(x,bottom+2,z,x,-4,z,Blocks.IRON_CHAIN);
			c.put(x,bottom+1,z,LEAF);
			p.hanging(x,bottom,z);
		}
		c.put(7,-11,-26,Blocks.PEARLESCENT_FROGLIGHT);
		c.put(7,-10,-26,Blocks.CARPET.gray());
	}
}
