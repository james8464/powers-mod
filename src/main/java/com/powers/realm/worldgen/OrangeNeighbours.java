package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.ACACIA_DOOR;
import static net.minecraft.world.level.block.Blocks.ACACIA_PLANKS;
import static net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;
import static net.minecraft.world.level.block.Blocks.ACACIA_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.FURNACE;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_SLAB;
import static net.minecraft.world.level.block.Blocks.POTTED_CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_RED_SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_WARPED_HYPHAE;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Three households on the harbour side of the avenue. Local south is the street. */
final class OrangeNeighbours {
	private OrangeNeighbours() {}

	static final int[] SIDES={-1,1};
	static final Block CLAY=DYED_TERRACOTTA.orange();
	static final Block BEAM=STRIPPED_DARK_OAK_WOOD;
	static final Block RIB=STRIPPED_ACACIA_WOOD;
	static final Block CAP=CUT_COPPER.waxed().unaffected();
	static final Block AMBER=STAINED_GLASS_PANE.orange();

	static void paint(KingdomCanvas c,int address) {
		if(!c.near(-10,-12,10,0)) return;
		var p=new KingdomLot(c,0,0,0);
		switch(address) {
			case 0 -> weaver(p);
			case 1 -> OrangeClockmaker.paint(p);
			case 2 -> artist(p);
		}
	}

	static void shell(KingdomLot p,int east,int height) {
		Block plaster=height==5?Blocks.SMOOTH_SANDSTONE:height==6?DYED_TERRACOTTA.white():CLAY;
		p.box(-9,0,-11,east,0,-1,OAK_PLANKS);
		for (int x:new int[]{-3,2}) p.box(x,0,-10,x,0,-2,SPRUCE_PLANKS);
		p.box(-1,0,-4,1,0,0,POLISHED_ANDESITE);
		p.box(0,0,-4,0,0,0,SMOOTH_STONE);
		for(int z:new int[]{-1,-11}) {
			p.box(-9,1,z,east,1,z,Blocks.POLISHED_TUFF);
			p.box(-9,2,z,east,height,z,plaster);
			p.box(-9,height,z,east,height,z,BEAM);
		}
		for(int x:new int[]{-9,east}) {
			p.box(x,1,-11,x,1,-1,Blocks.POLISHED_TUFF);
			p.box(x,2,-11,x,height,-1,plaster);
			p.box(x,height,-11,x,height,-1,BEAM);
			for(int z:new int[]{-1,-11}) {
				p.box(x,1,z,x,height,z,BEAM);
				p.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
				p.put(x,height,z,RIB);
			}
		}
	}

	static void door(KingdomLot p,int x,int y,int z,Block wood,Direction face) {
		var state=wood.defaultBlockState().setValue(DoorBlock.FACING,face);
		p.c.state(x,y,z,state);
		p.c.state(x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	static void entrance(KingdomLot p,Block wood) {
		p.box(-1,1,0,1,3,0,BEAM);
		p.box(0,1,-1,0,2,-1,AIR);
		door(p,0,1,0,wood,Direction.SOUTH);
		p.put(0,3,-1,OCHRE_FROGLIGHT);
		p.put(0,3,0,STAINED_GLASS.orange());
		for(int s:SIDES) {
			p.put(s,4,0,SMOOTH_RED_SANDSTONE_SLAB);
			p.put(s,1,-1,CUT_RED_SANDSTONE);
			p.put(s,1,0,Blocks.CHISELED_STONE_BRICKS);
		}
		p.put(0,4,0,CUT_RED_SANDSTONE);
	}

	static void casement(KingdomLot wall,int base) {
		for(int u=-1;u<=1;u++) {
			wall.put(u,base,1,SMOOTH_QUARTZ_SLAB);
			wall.across(u,base+1,0,GLASS_PANE);
			wall.across(u,base+2,0,STAINED_GLASS_PANE.yellow());
			wall.put(u,base+3,1,DARK_OAK_SLAB);
		}
		for(int s:SIDES) for(int y=base+1;y<=base+2;y++)
			wall.shutter(2*s,y,1,ACACIA_TRAPDOOR);
	}

	static void daybed(KingdomLot p,int x,int y,int z,Block quilt) {
		for(int s:SIDES) {
			p.stair(x+2*s,y,z,DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(x+s,y,z,quilt);
			p.put(x+s,y+1,z,CARPET.white());
		}
		p.put(x,y,z,quilt);
	}

	// Bays of different widths. The shop window under the high gable
	// has shutters. The sale counter faces out under a striped pelmet.
	private static void weaver(KingdomLot p) {
		shell(p,9,5);
		entrance(p,DARK_OAK_DOOR);
		OrangeWorkshopRoofs.weave(p);
		for (int s:SIDES) {
			casement(p.at(s*9,-6,s>0?3:1),1);
			casement(p.at(s*5,-11,2),1);
			for (int x:new int[]{3,9}) {
				p.box(s*x,2,0,s*x,5,0,BEAM);
				p.put(s*x,1,0,Blocks.CHISELED_STONE_BRICKS);
				p.put(s*x,5,0,CHISELED_RED_SANDSTONE);
			}
			p.box(s*3,2,-11,s*3,4,-11,BEAM);
			p.box(s*9,2,-3,s*9,4,-3,BEAM);
			p.box(s*9,2,-9,s*9,4,-9,BEAM);
			p.box(s*2,1,-1,s*2,4,-1,POLISHED_ANDESITE);
			p.put(s*2,1,0,POLISHED_ANDESITE_SLAB);
			p.corbel(s*2,4,0,DARK_OAK_STAIRS,s<0?WEST:EAST);
			p.across(s*2,2,-1,GLASS_PANE);
			p.across(s*2,3,-1,AMBER);
			p.box(6*s-2,1,0,6*s+2,1,0,CUT_RED_SANDSTONE);
			p.box(6*s-2,4,-1,6*s+2,4,-1,RIB);
			p.box(6*s-2,5,0,6*s+2,5,0,BEAM);
			for (int x=6*s-1;x<=6*s+1;x++) {
				p.across(x,2,-1,GLASS_PANE);
				p.across(x,3,-1,STAINED_GLASS_PANE.yellow());
			}
		}
		for (int x:new int[]{-8,-4}) {
			p.box(x,2,-1,x,4,-1,BEAM);
			p.shutter(x,2,0,ACACIA_TRAPDOOR);
			p.shutter(x,3,0,ACACIA_TRAPDOOR);
			p.corbel(x,4,0,DARK_OAK_STAIRS,NORTH);
		}
		p.box(-7,4,0,-5,4,0,Blocks.SMOOTH_SANDSTONE_SLAB);
		p.put(-7,2,0,Blocks.POTTED_ORANGE_TULIP);
		p.put(-5,2,0,Blocks.POTTED_WHITE_TULIP);
		for (int x=4;x<=8;x++) {
			p.put(x,4,0,x%2==0?WOOL.orange():WOOL.white());
			p.put(x,5,-1,x%2==0?RIB:STRIPPED_BIRCH_WOOD);
		}
		p.box(-2,5,0,2,5,0,CLAY);
		p.put(0,5,0,CAP);
		p.box(-8,5,-5,8,5,-5,BEAM);
		for (int x:new int[]{-4,0,4}) {
			p.box(x,6,-5,x,9,-5,RIB);
			p.hanging(x,4,-5);
		}

		// The pantry shares a flue with the range. The door to the loom room stays open.
		p.box(-7,1,-10,-7,7,-10,BRICKS);
		p.box(-8,1,-10,-4,1,-10,SPRUCE_PLANKS);
		p.workstation(-8,1,-10,BARREL);
		p.workstation(-7,1,-10,SMOKER);
		p.workstation(-6,1,-10,FURNACE);
		p.put(-5,2,-10,POTTED_FERN);
		p.put(-4,1,-10,WATER_CAULDRON);
		p.box(-2,1,-10,1,1,-10,BARREL);
		for (int x=-2;x<=1;x++) {
			p.put(x,2,-10,x<0?WOOL.yellow():WOOL.orange());
			p.put(x,3,-10,SPRUCE_SLAB);
		}
		p.box(-2,1,-8,1,1,-4,CARPET.yellow());
		p.box(-1,1,-7,0,1,-5,CARPET.orange());
		p.box(-8,1,-3,-8,3,-2,BOOKSHELF);
		p.box(-6,1,-6,-4,1,-6,SPRUCE_PLANKS);
		for(int x:new int[]{-6,-4}) {
			p.stair(x,1,-5,OAK_STAIRS,Direction.SOUTH);
			p.stair(x,1,-7,OAK_STAIRS,Direction.NORTH);
		}
		p.box(3,1,-8,3,4,-8,STRIPPED_BIRCH_WOOD);
		p.box(3,1,-4,3,4,-4,STRIPPED_BIRCH_WOOD);
		p.box(3,5,-10,3,5,-2,BEAM);
		for(int i=0;i<4;i++) {
			Block yarn=switch(i) {case 0 -> WOOL.white(); case 1 -> WOOL.yellow(); case 2 -> WOOL.orange(); default -> WOOL.red();};
			p.put(4+i,2,-10,yarn);
			p.workstation(4+i,1,-10,i==0?BARREL:LOOM);
		}
		p.put(8,1,-10,CRAFTING_TABLE);
		p.put(8,2,-10,LANTERN);
		daybed(p,6,1,-2,WOOL.orange());
		p.box(5,1,-7,7,1,-5,CARPET.yellow());
		p.box(6,1,-7,6,1,-5,CARPET.orange());
		// The warp runs between the two cross rails. Leave the aisle
		// behind the frame clear so the dyer can reach all four yarns.
		for (int x:new int[]{5,8}) {
			p.box(x,1,-8,x,4,-8,BEAM);
			p.put(x,2,-8,CAP);
			p.stair(x,1,-7,SPRUCE_STAIRS,NORTH);
			p.corbel(x,4,-7,SPRUCE_STAIRS,NORTH);
		}
		for (int x=6;x<=7;x++) {
			p.workstation(x,1,-8,LOOM);
			p.put(x,2,-8,x==6?WOOL.yellow():WOOL.orange());
			p.across(x,3,-8,STAINED_GLASS_PANE.white());
			p.c.state(x,4,-8,Blocks.STRIPPED_BIRCH_LOG.defaultBlockState()
					.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
			p.put(x,5,-8,Blocks.SPRUCE_SLAB);
		}
		p.stair(7,1,-6,SPRUCE_STAIRS,SOUTH);
		p.box(3,1,-3,3,3,-2,BOOKSHELF);
		p.put(3,4,-2,LANTERN);
		p.box(-8,4,-10,-4,4,-10,BEAM);
		p.corbel(-8,3,-10,DARK_OAK_STAIRS,WEST);
		p.corbel(-6,3,-10,DARK_OAK_STAIRS,EAST);
		p.box(-2,4,-10,1,4,-10,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(-1,4,-10,CAP);
		p.put(-6,2,-6,CARPET.white());
		p.put(-5,2,-6,CARPET.yellow());
		p.put(-4,2,-6,CARPET.orange());
		p.box(-3,5,-10,-3,5,-2,BEAM);
		p.box(-3,2,-11,-3,4,-11,RIB);
		p.put(1,1,-4,CARPET.orange());
		p.put(-2,1,-8,CARPET.orange());
		p.put(0,1,-5,CARPET.white());
	}

	// A north-light studio. Below the glass, a sunset in fired clay is still on its stretcher.
	private static void artist(KingdomLot p) {
		shell(p,3,6);
		entrance(p,DARK_OAK_DOOR);
		casement(p.at(-9,-6,1),1);
		casement(p.at(0,-11,2),1);
		for(int x=-8;x<=-3;x++) {
			for(int y=2;y<=5;y++)
				if(x==-6) p.put(x,y,-1,RIB);
				else p.across(x,y,-1,y==5?AMBER:GLASS_PANE);
		}
		for(int x:new int[]{-9,-6,-2,2}) {
			p.box(x,1,0,x,5,0,BEAM);
			p.put(x,1,0,POLISHED_ANDESITE);
		}
		OrangeWorkshopRoofs.studio(p);
		p.box(-9,6,0,3,6,0,BEAM);
		p.box(-8,1,0,-3,1,0,Blocks.POLISHED_TUFF);
		p.box(-8,5,0,-3,5,0,Blocks.SMOOTH_SANDSTONE_SLAB);
		for(int x:new int[]{-9,-6,-2,2}) {
			p.put(x,2,0,Blocks.CUT_SANDSTONE);
			p.put(x,5,0,CAP);
			p.corbel(x+1,5,0,DARK_OAK_STAIRS,WEST);
		}
		p.put(-4,2,0,Blocks.POTTED_ORANGE_TULIP);
		p.put(-3,2,0,POTTED_CORNFLOWER);
		p.box(-9,2,-9,-9,5,-9,BEAM);
		p.box(-9,2,-3,-9,5,-3,BEAM);
		p.box(3,2,-9,3,5,-9,BEAM);
		p.box(3,2,-3,3,5,-3,BEAM);
		p.box(-8,6,-4,2,6,-4,BEAM);
		p.box(-8,6,-9,2,6,-9,BEAM);
		for (int x:new int[]{-8,-3,1}) {
			p.box(x,6,-8,x,6,-7,RIB);
			p.put(x,6,-5,RIB);
		}
		p.box(-8,1,-10,-2,6,-10,BEAM);
		p.box(-7,2,-10,-3,5,-10,DYED_TERRACOTTA.pink());
		p.box(-7,2,-10,-3,2,-10,DYED_TERRACOTTA.cyan());
		p.box(-7,3,-10,-3,3,-10,CLAY);
		p.put(-4,4,-10,OCHRE_FROGLIGHT);
		p.put(-7,3,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-7,4,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-6,3,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-4,2,-10,GLAZED_TERRACOTTA.yellow());
		p.box(-7,1,-9,-3,1,-9,SPRUCE_SLAB);
		p.box(-6,1,-6,-4,1,-6,BIRCH_PLANKS);
		p.put(-6,2,-6,FLOWER_POT);
		p.put(-4,2,-6,POTTED_POPPY);
		p.stair(-5,1,-5,SPRUCE_STAIRS,Direction.SOUTH);
		p.workstation(-8,1,-8,LOOM);
		p.put(-8,1,-7,WATER_CAULDRON);
		p.workstation(-8,1,-6,BARREL);
		p.put(-8,2,-6,LANTERN);
		daybed(p,-5,1,-2,WOOL.green());
		p.box(2,1,-10,2,4,-8,BOOKSHELF);
		p.workstation(1,1,-10,CRAFTING_TABLE);
		p.put(1,2,-10,LANTERN);
		p.box(-1,1,-6,1,1,-3,CARPET.green());
		// Pigments at the sink, two stretched canvases, and a gold
		// reflection picked out along the bottom of the painted cove.
		p.box(-8,1,-4,-8,1,-2,SPRUCE_PLANKS);
		p.put(-8,2,-4,Blocks.POTTED_DANDELION);
		p.put(-8,2,-3,Blocks.POTTED_ORANGE_TULIP);
		p.put(-8,2,-2,Blocks.POTTED_CORNFLOWER);
		p.box(-8,4,-4,-8,4,-2,DARK_OAK_SLAB);
		p.box(2,2,-4,2,4,-4,BEAM);
		p.box(2,1,-4,2,1,-2,ACACIA_PLANKS);
		p.box(2,2,-3,2,4,-2,WOOL.white());
		p.box(2,5,-4,2,5,-2,RIB);
		p.put(-4,3,-10,DYED_TERRACOTTA.orange());
		p.put(-3,3,-10,DYED_TERRACOTTA.yellow());
		p.put(-5,4,-10,DYED_TERRACOTTA.red());
		p.put(-3,5,-10,DYED_TERRACOTTA.red());
		p.put(-5,2,-6,CARPET.orange());
		p.put(-1,1,-6,CARPET.lime());
		p.put(1,1,-3,CARPET.lime());
		p.box(-1,1,-5,0,1,-4,Blocks.CARPET.white());
		p.box(3,1,-7,3,3,-5,RIB);
		door(p,3,1,-6,ACACIA_DOOR,Direction.EAST);
		terrace(p);
	}

	private static void terrace(KingdomLot p) {
		p.box(4,0,-11,9,0,-1,SPRUCE_PLANKS);
		for(int z:new int[]{-11,-1}) {
			for(int x=4;x<9;x++) p.across(x,1,z,DARK_OAK_FENCE);
			p.box(9,1,z,9,5,z,BEAM);
			p.put(9,1,z,POLISHED_ANDESITE);
			p.box(4,5,z,9,5,z,RIB);
			p.hanging(8,4,z);
		}
		var rail=p.at(9,-6,3);
		for(int u=-4;u<=4;u++) rail.across(u,1,0,DARK_OAK_FENCE);
		p.box(9,5,-11,9,5,-1,BEAM);
		for(int z=-11;z<=-1;z+=2) {
			p.box(4,6,z,9,6,z,SPRUCE_SLAB);
			p.corbel(9,4,z,DARK_OAK_STAIRS,WEST);
			p.put(10,6,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		}
		for (int x=4;x<=8;x++) {
			p.box(x,6,-10,x,6,-8,x%2==0?WOOL.orange():WOOL.white());
			p.shutter(x,5,-8,ACACIA_TRAPDOOR);
		}
		for (int z:new int[]{-10,-2}) {
			p.put(9,3,z,RIB);
			p.box(9,4,z,9,5,z,BEAM);
		}
		p.stair(6,1,-9,OAK_STAIRS,Direction.NORTH);
		p.stair(6,1,-7,OAK_STAIRS,Direction.SOUTH);
		p.put(6,1,-8,DARK_OAK_PLANKS);
		p.put(6,2,-8,POTTED_CORNFLOWER);
		p.box(4,1,-3,4,1,-2,ACACIA_PLANKS);
		p.put(4,2,-3,POTTED_FERN);
		p.put(4,2,-2,LANTERN);
		p.box(8,1,-4,8,1,-2,MOSS_BLOCK);
		p.put(8,2,-4,AZALEA);
		p.put(8,2,-2,FLOWERING_AZALEA);

		// Keep the middle of the pergola open. Two trails run over the eaves onto the street.
		p.box(8,6,-5,9,6,-1,AZALEA_LEAVES);
		p.box(9,6,-10,9,6,-8,BEAM);
		p.box(6,6,-2,9,6,-1,FLOWERING_AZALEA_LEAVES);
		p.box(8,4,0,8,6,0,AZALEA_LEAVES);
		p.box(10,2,-3,10,6,-3,AZALEA_LEAVES);
		p.put(10,3,-3,FLOWERING_AZALEA_LEAVES);
		p.box(4,6,-11,6,6,-11,AZALEA_LEAVES);
		p.box(5,4,-11,5,6,-11,FLOWERING_AZALEA_LEAVES);
		p.box(-10,6,-2,-10,7,0,AZALEA_LEAVES);
		p.box(-10,2,0,-10,5,0,AZALEA_LEAVES);
		p.box(-9,7,0,-6,7,0,FLOWERING_AZALEA_LEAVES);
		p.box(-8,5,0,-8,6,0,AZALEA_LEAVES);
	}
}
