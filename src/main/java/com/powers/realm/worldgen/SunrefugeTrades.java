package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static com.powers.realm.worldgen.SunrefugeHomes.AMBER;
import static com.powers.realm.worldgen.SunrefugeHomes.BEAM;
import static com.powers.realm.worldgen.SunrefugeHomes.BOTH;
import static com.powers.realm.worldgen.SunrefugeHomes.INK;
import static com.powers.realm.worldgen.SunrefugeHomes.OAK;
import static com.powers.realm.worldgen.SunrefugeHomes.STUD;
import static com.powers.realm.worldgen.SunrefugeHomes.bed;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

final class SunrefugeTrades {
	private SunrefugeTrades() {}

	// The alley side of the dyer's loft looks down into the washing yard.
	static void dormer(KingdomLot p,int sill) {
		p.box(0,sill,-2,0,sill+2,0,Blocks.AIR);
		p.put(0,sill,0,BEAM);
		p.across(0,sill+1,0,Blocks.GLASS_PANE);
		p.across(0,sill+2,0,AMBER);
		p.put(0,sill,1,STUD);
		for (int s:BOTH) {
			p.box(s,sill,-2,s,sill+2,-1,Blocks.OAK_PLANKS);
			p.box(s,sill,0,s,sill+2,0,OAK);
			p.shutter(s,sill+1,1,Blocks.SPRUCE_TRAPDOOR);
			for (int v=-2;v<=1;v++) {
				p.stair(2*s,sill+2,v,Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
				p.stair(s,sill+3,v,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			}
		}
		p.box(0,sill+3,-2,0,sill+3,1,INK);
		p.box(0,sill+4,-2,0,sill+4,1,Blocks.SPRUCE_SLAB);
	}

	static void dyer(KingdomLot p) {
		dyeShop(p.at(0,6,0));
		WardenHouse.door(p.c,-17,1,-14,Blocks.BIRCH_DOOR,NORTH,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,-12,1,-19,Blocks.SPRUCE_DOOR,WEST,DoorHingeSide.RIGHT);
		SunrefugeHomes.stair(p,-3,3,1,5);
		dormer(p.at(4,-1,3),12);
		SunrefugeHomes.shield(p.at(0,6,0),13);
		p.box(-3,4,-2,4,4,-2,BEAM);
		p.hanging(-1,3,-2);
		p.hanging(3,3,-2);
		p.workstation(-1,1,-4,Blocks.LOOM);
		p.workstation(0,1,-4,Blocks.LOOM);
		p.workstation(1,1,-4,Blocks.CRAFTING_TABLE);
		p.box(2,1,2,4,1,3,Blocks.STRIPPED_BIRCH_WOOD);
		p.put(3,2,3,Blocks.CARPET.yellow());
		p.put(4,2,3,Blocks.CARPET.orange());
		p.put(2,2,2,Blocks.CARPET.white());
		p.box(-4,1,-4,-3,2,-4,Blocks.WOOL.yellow());
		p.box(3,1,-4,4,2,-3,Blocks.WOOL.white());
		p.workstation(2,1,-4,Blocks.BARREL);
		// The sample rack above the dye table repeats the colours of the stall.
		p.box(-1,4,3,1,4,3,BEAM);
		p.put(1,3,3,Blocks.WOOL.orange());
		p.put(1,3,4,Blocks.WOOL.yellow());
		p.put(1,4,4,BEAM);
		p.box(-3,6,-4,0,7,-4,Blocks.BOOKSHELF);
		bed(p.c,-14,6,-21,NORTH);
		p.put(2,6,-3,Blocks.SPRUCE_PLANKS);
		p.put(2,7,-3,Blocks.LANTERN);
		p.box(-1,6,1,1,6,3,Blocks.CARPET.yellow());
		p.put(0,6,2,Blocks.CARPET.white());
		p.box(2,6,3,4,6,3,Blocks.SPRUCE_PLANKS);
		p.put(4,7,3,Blocks.POTTED_DANDELION);
		p.stair(3,6,2,Blocks.OAK_STAIRS,NORTH);
		p.workstation(-1,6,-3,Blocks.LECTERN);
		p.box(-4,10,0,4,10,0,BEAM);
		p.put(0,9,0,Blocks.IRON_CHAIN);
		p.hanging(0,8,0);
		p.box(0,7,5,0,8,5,Blocks.STAINED_GLASS.yellow());
		p.box(-1,6,6,1,6,6,BEAM);
		p.put(0,7,6,Blocks.POTTED_OXEYE_DAISY);

		for (int i=6;i<=12;i++) {
			p.put(i,0,0,i%3==0?Blocks.ANDESITE:Blocks.COBBLESTONE);
			p.put(i,0,1,Blocks.PACKED_MUD);
		}
		p.box(8,1,-3,10,1,-3,Blocks.WATER_CAULDRON);
		p.put(11,1,-3,Blocks.COMPOSTER);
		p.box(7,1,3,7,4,3,OAK);
		p.box(12,1,3,12,4,3,OAK);
		p.box(8,4,3,11,4,3,Blocks.SPRUCE_FENCE);
		for (int x=8;x<=11;x++) {
			p.across(x,4,3,Blocks.SPRUCE_FENCE);
			p.put(x,3,3,x<10?Blocks.WOOL.yellow():Blocks.WOOL.white());
			if (x!=10) p.put(x,2,3,x<10?Blocks.WOOL.yellow():Blocks.WOOL.white());
		}
	}

	static void apiary(KingdomLot p) {
		WardenHouse.door(p.c,-14,1,15,Blocks.OAK_DOOR,SOUTH,DoorHingeSide.LEFT);
		p.box(-4,5,0,4,5,0,BEAM);
		p.box(-2,5,-3,-2,5,3,BEAM);
		p.put(0,4,0,Blocks.IRON_CHAIN);
		p.hanging(0,3,0);
		p.box(-3,1,-3,0,1,-3,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,2,-3,Blocks.HONEYCOMB_BLOCK);
		p.put(-2,2,-3,Blocks.FLOWER_POT);
		p.workstation(0,2,-3,Blocks.OAK_SHELF);
		p.at(-3,-1,3).workstation(0,1,0,Blocks.BARREL);
		p.at(-3,0,3).workstation(0,1,0,Blocks.BARREL);
		p.put(-3,1,1,Blocks.CRAFTING_TABLE);
		p.workstation(2,1,2,Blocks.BEEHIVE);
		p.put(3,1,2,Blocks.HONEYCOMB_BLOCK);
		bed(p.c,-17,1,20,SOUTH);
		p.put(2,1,-2,Blocks.SPRUCE_PLANKS);
		p.put(2,2,-2,Blocks.LANTERN);
		p.put(0,1,0,Blocks.CARPET.yellow());
		for (int s:BOTH) {
			p.box(s*3,1,6,s*3,3,6,Blocks.OAK_FENCE);
			p.box(2*s,1,5,3*s,1,5,Blocks.GRASS_BLOCK);
			p.put(3*s,2,5,Blocks.DANDELION);
			p.put(2*s,2,5,Blocks.OXEYE_DAISY);
			p.shutter(s*2,1,6,Blocks.OAK_TRAPDOOR);
		}
		p.box(-3,4,6,3,4,6,BEAM);
		for (int i=-3;i<=3;i++) {
			p.put(i,5,5,(i&1)==0?Blocks.WOOL.yellow():Blocks.WOOL.white());
			p.stair(i,5,6,Blocks.BAMBOO_STAIRS,NORTH);
		}
		p.hanging(-2,3,6);
		honeyPorch(p.at(0,5,0));
	}

	static void baker(KingdomLot p) {
		ovenArch(p.at(0,5,0));
		WardenHouse.door(p.c,8,1,15,Blocks.SPRUCE_DOOR,SOUTH,DoorHingeSide.RIGHT);
		// The bakehouse has two mouths on one flue. Daylight enters the work
		// surface through a lower window to the right of the bread counter.
		p.box(-4,1,-4,-1,3,-2,Blocks.BRICKS);
		p.workstation(-3,1,-2,Blocks.SMOKER);
		p.workstation(-2,1,-2,Blocks.FURNACE);
		p.corbel(-3,2,-2,Blocks.BRICK_STAIRS,WEST);
		p.corbel(-2,2,-2,Blocks.BRICK_STAIRS,EAST);
		p.box(-4,3,-2,-1,3,-2,Blocks.POLISHED_ANDESITE);
		p.box(-3,4,-4,-2,5,-3,Blocks.BRICKS);
		p.box(-3,6,-3,-3,12,-3,Blocks.BRICKS);
		p.put(-3,10,-3,Blocks.STONE_BRICKS);
		p.put(-3,13,-3,Blocks.BRICK_WALL);
		p.put(-3,14,-3,Blocks.BRICK_SLAB);
		p.box(-4,5,1,4,5,1,BEAM);
		p.hanging(-2,4,1);
		p.hanging(2,4,1);
		p.box(2,1,-3,4,1,-3,Blocks.BIRCH_PLANKS);
		p.put(2,2,-3,Blocks.CAKE);
		p.workstation(3,2,-3,Blocks.BARREL);
		p.put(4,2,-3,Blocks.FLOWER_POT);
		p.box(-4,1,2,-2,1,2,Blocks.STRIPPED_BIRCH_WOOD);
		p.put(-4,2,2,Blocks.CAKE);
		p.put(-2,2,2,Blocks.BAMBOO_SLAB);
		p.put(4,1,0,Blocks.WATER_CAULDRON);
		p.put(4,1,1,Blocks.CRAFTING_TABLE);
		p.box(2,2,4,4,3,4,Blocks.AIR);
		p.box(2,1,5,4,1,5,BEAM);
		p.put(2,2,5,Blocks.POTTED_DANDELION);
		p.put(4,2,5,Blocks.CAKE);
		p.box(2,4,5,4,4,5,BEAM);
		for (int i=1;i<=5;i++) p.stair(i,4,6,Blocks.BRICK_STAIRS,NORTH);
		p.put(5,1,6,Blocks.BARREL);
		// Communal bench across the lane, beyond the oven door.
		p.box(4,1,8,7,1,8,Blocks.OAK_PLANKS);
		p.put(7,2,8,Blocks.LANTERN);
		p.put(5,2,8,Blocks.CAKE);
		for (int i=4;i<=7;i++) p.stair(i,1,9,Blocks.SPRUCE_STAIRS,SOUTH);
		p.box(-7,1,-3,-6,1,0,Blocks.HAY_BLOCK);
		p.put(-6,2,-3,Blocks.HAY_BLOCK);
		p.workstation(-7,1,1,Blocks.BARREL);
	}

	static void wright(KingdomLot p) {
		wheel(p.at(0,5,0));
		WardenHouse.door(p.c,5,1,-15,Blocks.DARK_OAK_DOOR,NORTH,DoorHingeSide.RIGHT);
		WardenHouse.door(p.c,9,1,-19,Blocks.SPRUCE_DOOR,WEST,DoorHingeSide.RIGHT);
		p.box(-4,5,-1,4,5,-1,BEAM);
		p.box(0,5,-4,0,5,4,BEAM);
		p.box(0,6,-1,0,11,-1,Blocks.STRIPPED_OAK_LOG);
		p.put(0,4,-1,Blocks.IRON_CHAIN);
		p.hanging(0,3,-1);
		p.workstation(-2,1,-3,Blocks.GRINDSTONE);
		p.workstation(-1,1,-3,Blocks.SMITHING_TABLE);
		p.put(0,1,-3,Blocks.CRAFTING_TABLE);
		p.workstation(1,1,-3,Blocks.BARREL);
		p.box(-3,1,0,-2,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,2,2,Blocks.LANTERN);
		p.put(-2,2,0,Blocks.SPRUCE_SLAB);
		p.put(3,1,2,Blocks.ANVIL);
		// Wheel jig, two axle blanks and split logs under the lean-to.
		for (int i=5;i<=9;i++) {
			p.box(i,0,-3,i,0,3,Blocks.PACKED_MUD);
			for (int v=-3;v<=3;v++) {
				int h=i<=6?5:4;
				if (i==9) p.stair(i,h,v,Blocks.SPRUCE_STAIRS,WEST);
				else p.put(i,h,v,v%3==0?BEAM:Blocks.OAK_PLANKS);
			}
		}
		for (int s:BOTH) p.box(8,1,s*3,8,3,s*3,OAK);
		p.box(6,1,-3,7,1,-3,Blocks.STRIPPED_OAK_WOOD);
		p.box(6,2,-3,6,2,-2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(6,1,-2,Blocks.STRIPPED_OAK_WOOD);
		p.put(8,1,-1,OAK);
		p.hanging(8,3,2);
		p.box(5,1,3,7,1,3,BEAM);
		p.put(6,2,3,STUD);
		p.shutter(6,2,4,Blocks.SPRUCE_TRAPDOOR);
		p.stair(5,2,3,Blocks.DARK_OAK_STAIRS,EAST);
		p.stair(7,2,3,Blocks.DARK_OAK_STAIRS,WEST);
		p.put(6,3,3,INK);
	}

	// Fronts sit one pace out from the wall, door at (0,1,-1). Each picks
	// out a different part of the job as seen between the canvas roofs.
	private static void wheel(KingdomLot p) {
		p.box(-4,4,0,3,4,0,INK);
		p.box(-4,4,1,-1,4,1,BEAM);
		p.box(-3,1,0,-2,1,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(-2,1,0,-2,3,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(-3,2,0,-1,2,0,Blocks.STRIPPED_OAK_WOOD);
		p.put(-2,2,1,STUD);
		p.put(-2,3,1,INK);
		p.put(-2,1,1,INK);
		for (int s:BOTH) {
			p.put(-2+s,2,1,INK);
			p.stair(-2+s,1,1,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.corbel(-2+s,3,1,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
		}
		p.put(1,1,0,Blocks.COBBLESTONE);
		p.put(1,2,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(1,3,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(1,4,0,1,4,1,BEAM);
		p.hanging(1,3,1);
		p.put(0,3,-1,Blocks.STRIPPED_OAK_LOG);
		p.put(0,3,0,Blocks.SPRUCE_SLAB);
		p.put(2,1,0,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(2,2,0,Blocks.GRINDSTONE);
		p.put(3,1,0,OAK);
	}

	private static void dyeShop(KingdomLot p) {
		p.box(-4,5,0,4,5,0,INK);
		p.box(-3,5,1,3,5,1,BEAM);
		for (int s:BOTH) {
			p.box(s,1,0,s,4,0,Blocks.STRIPPED_BIRCH_WOOD);
			p.put(s,1,0,Blocks.CUT_SANDSTONE);
			p.corbel(s,3,1,Blocks.BIRCH_STAIRS,NORTH);
			p.put(s,4,1,Blocks.BIRCH_PLANKS);
			p.box(3*s,4,0,3*s,4,1,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(3*s,5,0,BEAM);
			p.put(2*s,4,1,Blocks.WOOL.yellow());
			p.put(2*s,3,1,s<0?Blocks.WOOL.orange():Blocks.WOOL.white());
			p.put(2*s,2,1,s<0?Blocks.WOOL.yellow():Blocks.WOOL.orange());
			p.put(3*s,3,1,Blocks.WOOL.white());
			p.put(3*s,2,1,Blocks.WOOL.yellow());
			p.put(3*s,1,1,Blocks.WATER_CAULDRON);
		}
		p.box(-1,4,0,1,4,0,Blocks.BIRCH_PLANKS);
		p.across(0,3,-1,Blocks.STAINED_GLASS_PANE.orange());
		p.hanging(0,3,0);
		p.put(-2,1,1,Blocks.WOOL.white());
		p.put(2,1,1,Blocks.LOOM);
		p.box(-1,0,0,1,0,1,Blocks.STRIPPED_BIRCH_WOOD);
	}

	private static void honeyPorch(KingdomLot p) {
		p.box(-1,3,0,1,3,0,Blocks.STRIPPED_OAK_WOOD);
		p.across(0,3,-1,Blocks.GLASS_PANE);
		p.put(0,3,0,Blocks.HONEYCOMB_BLOCK);
		p.put(0,4,1,STUD);
		for (int s:BOTH) {
			p.put(s,1,0,Blocks.BEEHIVE);
			p.shutter(s,1,1,Blocks.OAK_TRAPDOOR);
			p.put(s,2,0,Blocks.POTTED_DANDELION);
			p.corbel(s,3,1,Blocks.BAMBOO_STAIRS,NORTH);
			p.put(s*2,4,0,Blocks.HONEYCOMB_BLOCK);
			p.box(3*s,4,-1,3*s,4,1,BEAM);
		}
		p.hanging(2,3,1);
		p.box(-1,0,0,1,0,1,Blocks.OAK_PLANKS);
	}

	private static void ovenArch(KingdomLot p) {
		p.box(-4,4,0,2,4,0,Blocks.BRICKS);
		for (int s:BOTH) {
			p.put(s,1,0,Blocks.POLISHED_ANDESITE);
			p.put(s,2,0,Blocks.BRICKS);
			p.put(s,3,0,Blocks.BRICKS);
			p.corbel(s,3,1,Blocks.BRICK_STAIRS,s<0?WEST:EAST);
			p.put(s,4,1,Blocks.BRICK_SLAB);
			p.put(s,2,1,Blocks.STONE_BRICK_WALL);
			p.put(s,1,1,Blocks.CHISELED_STONE_BRICKS);
		}
		p.put(0,3,0,Blocks.SMOOTH_SANDSTONE);
		p.put(0,3,1,Blocks.CHISELED_SANDSTONE);
		p.put(0,4,1,Blocks.BRICKS);
		p.box(-1,0,0,1,0,1,Blocks.BRICKS);
		p.box(-4,1,0,-2,1,0,BEAM);
		p.put(-3,2,0,Blocks.BAMBOO_MOSAIC_SLAB);
		p.put(-2,2,0,Blocks.CAKE);
		p.hanging(-4,3,0);
		p.workstation(-4,1,1,Blocks.BARREL);
		p.put(-3,1,1,Blocks.HAY_BLOCK);
	}
}
