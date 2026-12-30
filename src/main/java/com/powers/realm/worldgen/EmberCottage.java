package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A repaired roof, one made bed and two places still set at the table. */
final class EmberCottage {
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_WOOD, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block BOARD=Blocks.SPRUCE_PLANKS, TRIM=Blocks.DARK_OAK_STAIRS;
	private static final Block STONE=Blocks.TUFF_BRICKS, SOCKLE=Blocks.CHISELED_TUFF_BRICKS;
	private static final Block WINDOW=Blocks.STAINED_GLASS_PANE.yellow(), LIME=Blocks.SMOOTH_SANDSTONE;
	private static final Block SEAM=Blocks.CUT_COPPER.waxed().exposed();
	private static final int[] EAVES={14,13,11,10,8,7,6};

	private EmberCottage() {}

	static void paint(KingdomLot p) {
		LastEmbers.track(p,13,3,5);
		LastEmbers.track(p,12,3,6);
		LastEmbers.track(p,11,2,5);
		LastEmbers.track(p,10,1,4);
		LastEmbers.track(p,9,0,3);
		p.box(-6,0,-5,4,0,5,POST);
		p.box(-5,0,-4,3,0,4,Blocks.OAK_PLANKS);
		p.box(0,0,-4,2,0,4,BOARD);
		for (int end:new int[]{-1,1}) {
			int z=end*5;
			for (int x=-6;x<=4;x++) {
				p.put(x,1,z,STONE);
				p.box(x,2,z,x,EAVES[Math.abs(x+1)]-1,z,LIME);
			}
			p.box(-6,5,z,4,5,z,POST);
			p.box(-6,6,z,4,6,z,BOARD);
			p.box(-4,7,z,2,7,z,POST);
			p.box(-2,10,z,0,10,z,POST);
			p.box(-1,7,z,-1,13,z,POST);
			for (int x:new int[]{-6,-1,4}) {
				p.box(x,2,z,x,5,z,POST);
				p.put(x,1,z,SOCKLE);
				p.put(x,6,z,SEAM);
			}
			for (int s:new int[]{-1,1}) {
				p.box(-1+s*3,7,z,-1+s*3,9,z,POST);
				for (int y=8;y<=9;y++) p.across(-1+s,y,z,WINDOW);
				p.corbel(-1+2*s,7,z+end,TRIM,s<0?WEST:EAST);
				p.put(-1+s,7,z+end,Blocks.SPRUCE_SLAB);
			}
		}
		for (int side:new int[]{-6,4}) {
			p.box(side,1,-4,side,1,4,STONE);
			p.box(side,2,-4,side,4,4,LIME);
			p.box(side,5,-4,side,5,4,POST);
			for (int z:new int[]{-2,3}) p.box(side,2,z,side,5,z,POST);
			var wall=p.at(side,0,side<0?1:3);
			for (int y=2;y<=3;y++) {
				wall.across(0,y,0,WINDOW);
				wall.across(-1,y,0,Blocks.GLASS_PANE);
			}
		}
		roof(p);
		porch(p);
		workbench(p);
		hearth(p);
		supper(p);
		garden(p);
		woodyard(p);
	}

	private static void roof(KingdomLot p) {
		for (int x=-7;x<=5;x++) {
			int d=Math.abs(x+1),y=EAVES[d];
			for (int z=-7;z<=7;z++) {
				boolean barge=Math.abs(z)==7;
				p.put(x,y-1,z,barge || d==6?POST:BOARD);
				if (d==0) {
					p.put(x,y,z,barge?SEAM:Blocks.BRICKS);
					p.put(x,y+1,z,barge?Blocks.BRICK_WALL:Blocks.BRICK_SLAB);
					continue;
				}
				boolean patch=x>=2 && z>=-1 && z<=3 || x==1 && z==1;
				Block tile=barge || d==6?TRIM:patch?Blocks.SPRUCE_STAIRS:Blocks.BRICK_STAIRS;
				if (EAVES[d-1]-y==2) {
					p.put(x,y,z,barge?POST:patch?BOARD:Blocks.BRICKS);
					p.stair(x,y+1,z,tile,x< -1?EAST:WEST);
				} else p.stair(x,y,z,tile,x< -1?EAST:WEST);
			}
		}
		for (int z:new int[]{-5,-2,3,5}) {
			p.box(-6,6,z,4,6,z,POST);
			for (int s:new int[]{-1,1}) {
				p.corbel(-1+4*s,5,z,TRIM,s<0?WEST:EAST);
				p.box(-1+3*s,7,z,-1+3*s,8,z,POST);
				p.corbel(-1+2*s,7,z,TRIM,s<0?WEST:EAST);
				p.put(-1+5*s,6,z,SEAM);
			}
		}
		p.box(-1,7,3,-1,12,3,OAK);
		p.box(-2,9,3,0,9,3,POST);
		p.box(-1,4,3,-1,5,3,Blocks.IRON_CHAIN);
		p.hanging(-1,3,3);
		p.box(-1,7,6,-1,9,6,OAK);
		p.put(-1,10,6,Blocks.CHISELED_COPPER.waxed().weathered());
		p.box(-1,11,6,-1,12,6,POST);
		p.box(-1,11,-6,-1,12,-6,POST);
	}

	private static void porch(KingdomLot p) {
		p.box(-1,0,5,3,0,8,BOARD);
		p.box(0,0,8,2,0,8,Blocks.POLISHED_TUFF);
		for (int x:new int[]{-1,3}) {
			p.box(x,1,7,x,4,7,POST);
			p.put(x,1,7,SOCKLE);
			p.put(x,4,6,POST);
			p.corbel(x==3?2:0,3,7,TRIM,x==3?EAST:WEST);
		}
		for (int z=6;z<=8;z++) {
			int y=12-z;
			for (int x=-2;x<=4;x++)
				p.stair(x,y,z,x==-2 || x==4?TRIM:Blocks.SPRUCE_STAIRS,NORTH);
		}
		p.box(-1,4,7,3,4,7,POST);
		p.hanging(3,3,6);
		var door=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.c.state(1,1,5,door);
		p.c.state(1,2,5,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(1,3,5,Blocks.STAINED_GLASS.yellow());
		for (int x:new int[]{0,2}) p.box(x,1,5,x,3,5,OAK);
		p.box(0,4,5,2,4,5,POST);
		for (int y=2;y<=3;y++) for (int x=-4;x<=-3;x++) p.across(x,y,5,WINDOW);
		for (int x:new int[]{-5,-2})
			for (int y=2;y<=3;y++) p.shutter(x,y,6,Blocks.SPRUCE_TRAPDOOR);
		p.box(-5,4,6,-2,4,6,Blocks.DARK_OAK_SLAB);
		p.box(-4,1,6,-3,1,6,Blocks.OAK_PLANKS);
		p.put(-4,2,6,Blocks.POTTED_POPPY);
		p.put(-3,2,6,Blocks.FLOWER_POT);
		p.box(-5,0,7,-2,0,8,Blocks.ROOTED_DIRT);
		p.put(-4,1,7,Blocks.FERN);
		p.put(-2,1,8,Blocks.SHORT_GRASS);
		p.put(-3,1,8,Blocks.POPPY);
		p.put(-4,1,8,Blocks.POPPY);
		p.box(4,0,6,5,0,7,Blocks.COARSE_DIRT);
		p.put(4,1,6,Blocks.BARREL);
		p.put(5,1,6,Blocks.SPRUCE_SLAB);
		p.put(5,1,7,Blocks.DEAD_BUSH);
	}

	private static void workbench(KingdomLot p) {
		p.box(5,0,-3,8,0,3,STONE);
		p.box(5,0,0,9,0,2,Blocks.ANDESITE);
		p.box(4,1,1,4,2,1,Blocks.AIR);
		p.box(4,3,0,4,3,2,POST);
		p.box(4,1,0,4,2,0,OAK);
		p.box(4,1,2,4,2,2,OAK);
		for (int z:new int[]{-3,3}) {
			p.box(8,1,z,8,4,z,POST);
			p.put(8,1,z,SOCKLE);
			p.corbel(7,4,z,TRIM,EAST);
			p.box(5,5,z,7,5,z,POST);
		}
		for (int z=-4;z<=4;z++) {
			p.put(6,5,z,BOARD);
			p.stair(6,6,z,Blocks.SPRUCE_STAIRS,WEST);
			p.stair(7,5,z,Blocks.SPRUCE_STAIRS,WEST);
			p.put(8,4,z,POST);
			p.put(8,5,z,Blocks.SPRUCE_SLAB);
			p.stair(9,4,z,TRIM,WEST);
		}
		p.box(5,1,-2,7,1,-2,BOARD);
		p.workstation(6,1,-2,Blocks.STONECUTTER);
		p.workstation(5,1,-2,Blocks.BARREL);
		p.put(7,2,-2,Blocks.LANTERN);
		p.put(8,1,-2,Blocks.CHIPPED_ANVIL);
		p.put(6,1,3,Blocks.CRAFTING_TABLE);
		p.put(7,1,3,Blocks.GRINDSTONE);
		var log=Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,net.minecraft.core.Direction.Axis.Z);
		for (int x=6;x<=8;x++) for (int z=4;z<=5;z++) {
			p.c.state(x,1,z,log);
			if (x<8) p.c.state(x,2,z,log);
		}
		p.put(6,3,4,Blocks.SPRUCE_SLAB);
		p.put(7,3,4,Blocks.SPRUCE_SLAB);
	}

	private static void hearth(KingdomLot p) {
		p.box(-5,1,-4,-3,4,-4,Blocks.BRICKS);
		p.box(-4,4,-4,-4,14,-4,Blocks.BRICKS);
		p.put(-4,10,-4,Blocks.GRANITE);
		p.put(-4,14,-4,SOCKLE);
		p.put(-4,15,-4,Blocks.BRICK_WALL);
		p.put(-4,16,-4,Blocks.BRICK_SLAB);
		p.box(-5,1,-3,-3,1,-3,Blocks.POLISHED_ANDESITE);
		p.workstation(-5,1,-3,Blocks.SMOKER);
		p.workstation(-4,1,-3,Blocks.FURNACE);
		p.put(-4,2,-4,Blocks.SHROOMLIGHT);
		p.box(-5,2,-3,-3,2,-3,Blocks.POLISHED_ANDESITE);
		p.across(-4,2,-3,Blocks.IRON_BARS);
		p.box(-5,3,-3,-3,3,-3,POST);
		p.put(-5,4,-3,Blocks.FLOWER_POT);
		p.put(-3,4,-3,Blocks.POTTED_POPPY);
		p.put(-2,1,-4,Blocks.CAULDRON);
		p.box(-5,1,2,-5,2,4,Blocks.BOOKSHELF);
		p.put(-5,3,2,Blocks.LANTERN);
		p.put(-5,3,4,Blocks.POTTED_FERN);
	}

	private static void supper(KingdomLot p) {
		var bed=Blocks.BED.orange().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(2,1,-4,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(2,1,-3,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(3,1,-4,Blocks.BARREL);
		p.put(3,2,-4,Blocks.LANTERN);
		p.box(0,1,-4,0,3,-4,Blocks.BOOKSHELF);
		p.box(1,4,-4,3,4,-4,Blocks.SPRUCE_SLAB);
		p.box(1,1,-2,1,1,3,Blocks.CARPET.yellow());
		p.box(0,1,-1,2,1,0,Blocks.CARPET.orange());
		p.put(0,1,0,Blocks.CARPET.white());
		p.box(-4,1,0,-2,1,0,BOARD);
		p.put(-4,2,0,Blocks.FLOWER_POT);
		p.put(-2,2,0,Blocks.FLOWER_POT);
		p.put(-3,2,0,Blocks.CARPET.white());
		p.stair(-3,1,-1,Blocks.OAK_STAIRS,NORTH);
		p.stair(-3,1,1,Blocks.SPRUCE_STAIRS,SOUTH);
	}

	// The dry stone wall turns the slope into two narrow beds. A gap
	// in the roses leads back to the potting bench by the shutters.
	private static void garden(KingdomLot p) {
		p.box(-11,0,-4,-7,0,5,Blocks.PODZOL);
		p.box(-10,0,5,-6,0,8,Blocks.ROOTED_DIRT);
		p.box(-8,0,8,-3,0,10,Blocks.ROOTED_DIRT);
		p.box(-5,0,10,-2,0,11,Blocks.PODZOL);
		p.box(-7,0,6,-6,0,9,Blocks.COARSE_DIRT);
		p.put(-6,0,8,Blocks.ANDESITE);
		p.put(-6,0,10,Blocks.MOSSY_COBBLESTONE);
		p.put(-5,0,9,Blocks.COARSE_DIRT);
		p.put(-2,0,9,Blocks.ANDESITE);
		p.put(-1,0,9,Blocks.COARSE_DIRT);
		p.put(0,0,10,Blocks.MOSSY_COBBLESTONE);
		p.put(1,0,11,Blocks.ROOTED_DIRT);
		p.put(2,0,12,Blocks.COARSE_DIRT);
		p.put(3,0,11,Blocks.POLISHED_TUFF);
		p.put(5,0,12,Blocks.COBBLESTONE);

		p.box(-11,1,-2,-10,1,4,Blocks.MOSS_BLOCK);
		p.box(-10,1,5,-9,1,7,Blocks.ROOTED_DIRT);
		p.box(-9,1,6,-8,1,8,Blocks.ROOTED_DIRT);
		p.box(-8,1,7,-8,1,9,Blocks.MOSS_BLOCK);
		p.box(-12,1,0,-12,1,4,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.box(-11,1,5,-11,1,6,Blocks.MOSSY_COBBLESTONE);
		p.put(-11,1,7,Blocks.TUFF_SLAB);
		p.stair(-10,1,8,Blocks.COBBLESTONE_STAIRS,NORTH);
		p.put(-9,1,9,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-8,1,10,Blocks.TUFF_SLAB);
		for (int z:new int[]{-1,3}) {
			p.box(-10,2,z,-10,4,z,Blocks.SPRUCE_FENCE);
			p.put(-10,5,z,Blocks.SPRUCE_SLAB);
		}
		p.at(-10,1,1).box(-1,4,0,1,4,0,POST);
		p.box(-11,3,2,-11,4,3,Blocks.AZALEA_LEAVES);
		p.box(-11,5,1,-10,5,2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-11,2,3,Blocks.AZALEA_LEAVES);
		p.hanging(-10,3,0);
		p.put(-11,2,-1,Blocks.FERN);
		p.put(-11,2,1,Blocks.AZALEA);
		p.put(-10,2,4,Blocks.RED_TULIP);
		p.put(-10,2,5,Blocks.WHITE_TULIP);
		p.put(-10,2,6,Blocks.RED_TULIP);
		p.put(-9,2,6,Blocks.POPPY);
		p.put(-9,2,7,Blocks.RED_TULIP);
		p.put(-8,2,7,Blocks.WHITE_TULIP);
		p.put(-8,2,8,Blocks.POPPY);
		p.put(-8,2,9,Blocks.FERN);
		p.put(-7,1,9,Blocks.SPRUCE_SLAB);
		p.put(-7,1,10,Blocks.FERN);
		p.put(-5,1,10,Blocks.SHORT_GRASS);
		p.put(-4,1,10,Blocks.AZURE_BLUET);
		p.put(-3,1,11,Blocks.FERN);
		p.put(-2,1,10,Blocks.POPPY);
		p.put(-1,0,11,Blocks.ROOTED_DIRT);
		p.put(-1,1,11,Blocks.SHORT_GRASS);
		p.put(-7,1,4,Blocks.BARREL);
		p.put(-7,1,3,BOARD);
		p.put(-7,1,2,Blocks.COMPOSTER);
		p.put(-7,2,4,Blocks.POTTED_RED_TULIP);
		p.put(-7,2,3,Blocks.FLOWER_POT);
		p.put(-10,1,-3,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-9,1,-4,Blocks.FERN);
		p.put(-8,1,-4,Blocks.AZALEA);
	}

	private static void woodyard(KingdomLot p) {
		p.box(6,0,6,10,0,9,Blocks.COARSE_DIRT);
		p.box(9,0,2,11,0,6,Blocks.PODZOL);
		p.box(10,0,-2,11,0,2,Blocks.COARSE_DIRT);
		p.put(10,0,1,Blocks.ANDESITE);
		p.put(11,0,2,Blocks.COBBLESTONE);
		p.put(9,1,4,Blocks.SPRUCE_SLAB);
		p.put(10,1,5,Blocks.SPRUCE_LOG);
		p.put(11,1,5,Blocks.FERN);
		p.put(11,1,3,Blocks.SHORT_GRASS);
		p.put(11,0,7,Blocks.COARSE_DIRT);
		p.put(11,1,7,Blocks.DEAD_BUSH);
		p.put(7,0,10,Blocks.PODZOL);
		p.put(7,1,10,Blocks.FERN);
		p.put(8,0,10,Blocks.COARSE_DIRT);
		p.put(8,1,10,Blocks.SHORT_GRASS);
		p.put(6,0,11,Blocks.COARSE_DIRT);
		p.put(6,1,11,Blocks.SHORT_GRASS);

		// A parked barrow of short cuttings. Two low runners rest on the ground.
		p.box(7,1,8,9,1,8,BOARD);
		for (int z:new int[]{7,9}) {
			p.at(8,z,z==7?2:0).workstation(0,1,0,Blocks.GRINDSTONE);
			p.box(5,1,z,7,1,z,Blocks.DARK_OAK_SLAB);
			p.stair(9,1,z,Blocks.SPRUCE_STAIRS,EAST);
			p.at(8,z,z==7?2:0).shutter(0,2,0,Blocks.SPRUCE_TRAPDOOR);
		}
		var log=Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,net.minecraft.core.Direction.Axis.X);
		p.c.state(8,2,8,log);
		p.c.state(9,2,8,log);
		p.put(7,2,8,Blocks.OAK_SLAB);
		p.put(10,1,8,POST);
		p.put(10,2,8,Blocks.LANTERN);
	}
}
