package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The huts behind the portals belong to the eight crews who keep the ferries running. */
final class FerryTrades {
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PATINA=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final int[] SIDES={-1,1};

	private FerryTrades() {}

	static Block bench(int i) {
		return switch (i) {
			case 0 -> Blocks.SMOKER;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.COMPOSTER;
			case 3 -> Blocks.CARTOGRAPHY_TABLE;
			case 4 -> Blocks.BARREL;
			case 5 -> Blocks.FLETCHING_TABLE;
			case 6 -> Blocks.LECTERN;
			default -> Blocks.CRAFTING_TABLE;
		};
	}

	static Block good(int i) {
		return switch (i) {
			case 0 -> Blocks.CAKE;
			case 1 -> Blocks.WOOL.orange();
			case 2 -> Blocks.HONEYCOMB_BLOCK;
			case 3 -> Blocks.POTTED_FERN;
			case 4 -> Blocks.SEA_PICKLE;
			case 5 -> Blocks.TARGET;
			case 6 -> Blocks.POTTED_ALLIUM;
			default -> Blocks.POTTED_WHITE_TULIP;
		};
	}

	static void fit(KingdomLot p,int w,int d,int i) {
		switch (i) {
			case 0 -> bakery(p,d);
			case 1 -> sailLoft(p,d);
			case 2 -> honeyHouse(p,d);
			case 3 -> survey(p,d);
			case 4 -> boatHouse(p,w,d);
			case 5 -> fletcher(p,d);
			case 6 -> scribe(p,d);
			default -> bellHouse(p,d);
		}
	}

	private static void bakery(KingdomLot p,int d) {
		// The brick oven narrows above the firebox to two differently capped flues.
		p.box(-5,1,-5,-2,3,-2,Blocks.BRICKS);
		p.box(-4,1,-2,-3,2,-2,Blocks.POLISHED_BLACKSTONE);
		p.workstation(-4,1,-2,Blocks.SMOKER);
		p.workstation(-3,1,-2,Blocks.FURNACE);
		p.box(-5,4,-5,-3,5,-3,Blocks.GRANITE);
		p.box(-5,6,-5,-4,15,-4,Blocks.BRICKS);
		for (int x=-5;x<=-4;x++) {
			int top=x==-5?17:19;
			p.box(x,15,-4,x,top,-4,Blocks.BRICK_WALL);
			p.put(x,top,-4,Blocks.BRICKS);
			p.put(x,top+1,-4,Blocks.FLOWER_POT);
		}
		// A tiled working hearth and a hatch to pass loaves out to the street.
		p.box(-4,0,-1,-1,0,0,Blocks.BRICKS);
		for (int x=-4;x<=-2;x++) p.corbel(x,3,-1,Blocks.BRICK_STAIRS,Direction.NORTH);
		p.put(-2,2,-2,Blocks.SHROOMLIGHT);
		p.put(-2,2,-1,Blocks.IRON_BARS);
		p.box(-3,1,1,-1,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(-3,1,2,Blocks.BARREL);
		p.box(-4,2,d,-3,3,d,Blocks.AIR);
		p.box(-4,1,d-1,-3,1,d,Blocks.OAK_PLANKS);
		p.put(-4,2,d-1,Blocks.CAKE);
		p.put(-3,2,d+1,Blocks.POTTED_POPPY);
		p.box(-4,4,d+1,-3,4,d+2,Blocks.WOOL.red());
		p.put(-4,4,d+2,Blocks.WOOL.white());
		p.put(-2,2,2,Blocks.CAKE);
		p.put(-1,2,1,Blocks.POTTED_POPPY);
		p.box(-3,6,-3,-2,6,-2,Blocks.HAY_BLOCK);
		p.box(1,6,-5,3,6,-5,Blocks.BARREL);
		p.put(1,7,-5,Blocks.LANTERN);
		p.box(-2,5,d+1,2,5,d+2,Blocks.SPRUCE_PLANKS);
		for (int x=-2;x<=2;x++) p.across(x,6,d+2,Blocks.DARK_OAK_FENCE);
		p.box(0,6,d,1,8,d,Blocks.AIR);
		for (int s:SIDES) {
			p.box(s*2,6,d+1,s*2,6,d+2,Blocks.DARK_OAK_LOG);
			p.shutter(2*s,7,d+1,Blocks.OAK_TRAPDOOR);
			p.put(2*s,7,d+2,s<0?Blocks.LANTERN:Blocks.POTTED_POPPY);
		}
		p.box(-1,10,d+1,-1,10,d+3,BEAM);
		p.corbel(-1,9,d+2,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.box(-1,8,d+3,-1,9,d+3,Blocks.IRON_CHAIN);
		p.put(-1,7,d+3,Blocks.BARREL);
	}

	private static void sailLoft(KingdomLot p,int d) {
		p.box(-3,0,-5,-1,0,-2,Blocks.POLISHED_TUFF);
		p.put(-3,1,-5,Blocks.WATER_CAULDRON);
		p.put(-3,1,-4,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(-3,1,-3,Blocks.WATER_CAULDRON);
		p.put(-3,1,-2,Blocks.MUD_BRICKS);
		p.put(-3,2,-2,Blocks.POTTED_ORANGE_TULIP);
		// The running cloth crosses a beam beneath two skylights.
		for (int s:SIDES) {
			p.box(3*s,3,-4,3*s,5,-4,Blocks.SPRUCE_FENCE);
			p.put(3*s,2,-4,COPPER);
		}
		p.put(3,1,-4,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(2,1,-6,3,1,-6,Blocks.WOOL.white());
		p.put(3,2,-6,Blocks.WOOL.orange());
		p.put(3,3,-6,Blocks.LANTERN);
		p.box(-3,6,-4,3,6,-4,BEAM);
		p.box(-2,2,-4,-1,5,-4,Blocks.WOOL.orange());
		p.box(1,3,-4,2,5,-4,Blocks.WOOL.white());
		p.box(1,1,0,3,1,2,Blocks.SPRUCE_PLANKS);
		p.box(2,2,0,3,2,2,Blocks.CARPET.orange());
		p.workstation(1,1,1,Blocks.LOOM);
		p.stair(1,1,3,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.box(2,2,2,3,2,2,Blocks.CARPET.white());
		p.box(-3,1,1,-2,1,3,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,2,1,Blocks.WOOL.orange());
		p.put(-3,2,2,Blocks.WOOL.white());
		p.shutter(-2,2,3,Blocks.OAK_TRAPDOOR);
		for (int x=-3;x<=3;x++) {
			Block b=x%3==0?Blocks.WOOL.white():Blocks.WOOL.orange();
			p.put(x,5,d+1,b);
			p.put(x,4,d+2,b);
			p.put(x,4,d+3,b);
			if (x%2==0) p.put(x,3,d+3,b);
		}
		for (int s:SIDES) {
			p.box(3*s,1,d+3,3*s,3,d+3,Blocks.SPRUCE_FENCE);
			for (int z=-5;z<=3;z++) if (z!=0 && z!=-4)
				p.box(s,9,z,s,10,z,Blocks.GLASS);
		}
	}

	private static void honeyHouse(KingdomLot p,int d) {
		for (int z=-3;z<=1;z+=2) {
			p.box(-3,1,z,-2,1,z,Blocks.HAY_BLOCK);
			p.workstation(-2,2,z,Blocks.BEEHIVE);
			p.put(-3,2,z,Blocks.HONEYCOMB_BLOCK);
		}
		p.box(1,1,-4,2,1,-3,Blocks.OAK_PLANKS);
		p.put(1,2,-3,Blocks.CAKE);
		p.put(2,2,-4,Blocks.POTTED_AZURE_BLUET);
		// A timber screw holds the tray over the wax pot.
		p.put(2,1,-2,Blocks.CAULDRON);
		p.put(2,2,-2,Blocks.OAK_PLANKS);
		p.put(2,3,-2,Blocks.OAK_FENCE);
		p.box(1,4,-2,3,4,-2,BEAM);
		p.box(3,1,-2,3,3,-2,Blocks.STRIPPED_OAK_LOG);
		p.put(1,4,-2,COPPER);
		p.put(1,3,-2,Blocks.IRON_CHAIN);
		p.box(-2,6,-4,1,6,-4,Blocks.BARREL);
		p.put(-2,7,-4,Blocks.FLOWER_POT);
		p.put(1,7,-4,Blocks.HONEYCOMB_BLOCK);
		for (int x=-3;x<=3;x++) for (int y=-3;y<=3;y++) {
			int r=x*x+y*y;
			if (r>10) continue;
			p.put(x,11+y,d+1,r>5?COPPER:r==0?Blocks.OCHRE_FROGLIGHT:
					x==0 || y==0?Blocks.HONEYCOMB_BLOCK:Blocks.SMOOTH_SANDSTONE);
		}
		// Project a sunroom from the honey store, with a deep, solid sill.
		p.box(-3,5,d+1,3,5,d+1,Blocks.CUT_SANDSTONE);
		for (int x=-2;x<=2;x++) {
			p.put(x,6,d,Blocks.STRIPPED_OAK_WOOD);
			p.box(x,7,d,x,8,d,Blocks.AIR);
			p.across(x,7,d+1,Blocks.GLASS_PANE);
			p.put(x,8,d+1,COPPER);
			p.put(x,6,d+1,Blocks.OAK_PLANKS);
		}
		for (int s:SIDES) {
			p.box(3*s,6,d+1,3*s,8,d+1,Blocks.CUT_SANDSTONE);
			p.put(3*s,7,d+1,Blocks.CHISELED_SANDSTONE);
			p.corbel(s,6,d+2,Blocks.OAK_STAIRS,Direction.NORTH);
			p.put(s,7,d+2,Blocks.POTTED_DANDELION);
			p.put(2*s,6,-4,Blocks.STRIPPED_OAK_LOG);
			p.put(2*s,7,-4,s<0?Blocks.POTTED_DANDELION:Blocks.CANDLE);
		}
		p.put(0,7,d-1,Blocks.CANDLE);
	}

	private static void survey(KingdomLot p,int d) {
		// A cutaway valley on the model table, with a matching potted tree
		// in the gallery. Keep the centre aisle open to the chart press.
		p.box(-4,1,-4,-1,1,-2,Blocks.SPRUCE_PLANKS);
		for (int x=-4;x<0;x++) {
			p.put(x,2,-4,Blocks.CARPET.green());
			p.put(x,2,-3,x< -2?Blocks.CARPET.lime():Blocks.CARPET.lightBlue());
			p.put(x,2,-2,x== -1?Blocks.CARPET.yellow():Blocks.CARPET.lightBlue());
		}
		p.put(-3,2,-3,Blocks.MOSS_BLOCK);
		p.put(-3,3,-3,Blocks.POTTED_FERN);
		p.put(-4,2,-4,Blocks.MOSS_BLOCK);
		p.put(-4,3,-4,Blocks.AZALEA_LEAVES);
		p.box(2,1,-5,4,1,-5,Blocks.OAK_PLANKS);
		p.put(2,2,-5,Blocks.POTTED_FERN);
		p.workstation(3,2,-5,Blocks.LECTERN);
		p.put(4,2,-5,Blocks.LANTERN);
		p.stair(3,1,-3,Blocks.OAK_STAIRS,Direction.SOUTH);
		p.box(-3,6,-5,1,6,-4,Blocks.MOSS_BLOCK);
		p.box(-3,7,-5,-2,7,-5,Blocks.AZALEA_LEAVES);
		p.put(1,7,-4,Blocks.FLOWERING_AZALEA);
		p.workstation(1,6,2,Blocks.CARTOGRAPHY_TABLE);
		p.put(1,7,d-1,Blocks.POTTED_FERN);
		p.put(-4,6,-4,Blocks.WATER_CAULDRON);
		p.box(-4,6,-2,-3,6,-2,Blocks.STRIPPED_OAK_WOOD);
		p.put(-4,7,-2,Blocks.POTTED_AZALEA);
		p.put(-3,7,-2,Blocks.POTTED_FERN);
		// Splayed trellis under the glazed gable.
		for (int s:SIDES) {
			p.box(4*s,1,d+2,4*s,8,d+2,Blocks.STRIPPED_SPRUCE_LOG);
			p.line(4*s,8,d+2,2*s,10,d+2,BEAM);
			p.box(s*4,7,d+2,s*5,8,d+2,Blocks.AZALEA_LEAVES);
			p.put(s*3,7,d+2,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-3,10,d+2,3,10,d+2,BEAM);
		p.hanging(0,9,d+2);
		p.box(-4,8,d+2,-2,9,d+2,Blocks.AZALEA_LEAVES);
		p.put(-3,9,d+2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-4,5,d+2,-4,6,d+2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.vine(-4,6,d+3);
		p.vine(-4,5,d+3);
		p.vine(-3,7,d+3);
		p.box(-4,1,d+1,-3,1,d+1,Blocks.MOSS_BLOCK);
		p.put(-4,2,d+1,Blocks.FERN);
		p.put(-3,2,d+1,Blocks.AZALEA);
	}

	private static void boatHouse(KingdomLot p,int w,int d) {
		// A skiff on chocks, offset to leave a gangway beside it.
		p.box(-3,1,-4,-3,1,3,Blocks.DARK_OAK_WOOD);
		for (int x=-4;x<=-2;x+=2) {
			p.box(x,1,-2,x,1,1,Blocks.OAK_LOG);
			for (int z=-3;z<=2;z++)
				p.stair(x,2,z,Blocks.SPRUCE_STAIRS,x==-4?Direction.WEST:Direction.EAST);
		}
		p.put(-3,2,-4,Blocks.SPRUCE_PLANKS);
		p.put(-3,2,3,Blocks.SPRUCE_PLANKS);
		p.put(-3,2,1,Blocks.OAK_SLAB);
		p.put(-3,2,-2,Blocks.OAK_SLAB);
		p.stair(-3,3,-4,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.stair(-3,3,3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		// Two slings under the shipyard trusses. Leave the well of the boat open.
		for (int z:new int[]{-2,1}) {
			p.box(-4,5,z,-1,5,z,BEAM);
			for (int x:new int[]{-4,-2}) p.box(x,3,z,x,4,z,Blocks.IRON_CHAIN);
		}
		p.box(3,1,-4,w-1,1,-1,Blocks.STRIPPED_OAK_WOOD);
		p.box(3,1,0,w-1,1,1,Blocks.SPRUCE_PLANKS);
		p.workstation(3,1,1,Blocks.BARREL);
		p.workstation(4,1,1,Blocks.BARREL);
		p.put(3,2,-4,Blocks.LANTERN);
		p.workstation(3,2,-2,Blocks.STONECUTTER);
		p.workstation(3,2,0,Blocks.GRINDSTONE);
		p.box(4,2,-2,4,2,0,Blocks.SPRUCE_SLAB);
		p.box(2,0,3,3,0,4,Blocks.CUT_COPPER.waxed().weathered());
		for (int s:SIDES) p.box(3*s,1,d+2,3*s,6,d+2,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-3,6,d+2,3,6,d+2,BEAM);
		p.box(1,6,d+1,1,6,d+4,BEAM);
		p.corbel(1,5,d+3,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(1,6,d+4,PATINA);
		for (int s:SIDES) {
			p.put(3*s,1,d+2,Blocks.POLISHED_TUFF);
			p.put(3*s,5,d+2,PATINA);
			p.corbel(2*s,5,d+2,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.hanging(3*s,5,d+1);
			p.put(3*s,6,d+1,BEAM);
		}
		p.box(1,3,d+4,1,5,d+4,Blocks.IRON_CHAIN);
		p.put(1,2,d+4,Blocks.BARREL);
		p.box(-1,7,d+1,-1,13,d+1,BEAM);
		for (int y=8;y<=12;y++) p.box(0,y,d+1,(12-y)/2,y,d+1,Blocks.WOOL.white());
	}

	private static void fletcher(KingdomLot p,int d) {
		for (int x=1;x<=3;x++) {
			p.put(x,1,-5,Blocks.HAY_BLOCK);
			p.put(x,2,-5,x==2?Blocks.TARGET:Blocks.HAY_BLOCK);
		}
		p.box(1,3,-5,3,3,-5,Blocks.HAY_BLOCK);
		p.box(1,0,-4,3,0,-4,Blocks.HAY_BLOCK);
		p.box(2,0,-3,2,0,3,Blocks.STRIPPED_OAK_WOOD);
		p.put(2,0,4,Blocks.CUT_COPPER.waxed().exposed());
		p.box(-3,1,0,-1,1,1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.workstation(-2,1,1,Blocks.BARREL);
		p.put(-2,2,0,Blocks.FLETCHING_TABLE);
		p.put(-3,2,0,Blocks.LANTERN);
		p.workstation(-3,1,-4,Blocks.GRINDSTONE);
		p.box(-4,2,-5,-4,3,-5,Blocks.BOOKSHELF);
		p.box(-4,2,-3,-4,2,-1,Blocks.OAK_SLAB);
		p.put(-2,2,1,Blocks.CARPET.blue());
		p.box(-3,6,-5,1,6,-4,Blocks.SPRUCE_PLANKS);
		p.put(0,7,-5,Blocks.LODESTONE);
		p.put(-3,7,-4,Blocks.LANTERN);
		// The sighting box faces the return arch. Pull back the old wall
		// and carry its roof weight on a pair of dark oak cheeks.
		p.box(2,5,d+1,4,5,d+2,BEAM);
		p.box(3,6,d,4,8,d+1,Blocks.AIR);
		for (int s:SIDES) {
			int x=s<0?2:5;
			p.box(x,6,d+1,x,8,d+1,Blocks.DARK_OAK_LOG);
			p.put(x,5,d+1,PATINA);
			p.box(x,6,d+2,x,8,d+2,Blocks.DARK_OAK_LOG);
			p.put(x,5,d+2,PATINA);
			p.corbel(x,4,d+2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(2,9,d+1,5,9,d+2,BEAM);
		for (int x=3;x<=4;x++) {
			p.put(x,6,d+2,Blocks.POLISHED_TUFF);
			p.across(x,7,d+2,Blocks.GLASS_PANE);
			p.across(x,8,d+2,Blocks.STAINED_GLASS_PANE.blue());
			p.stair(x,10,d+2,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
		}
		p.put(3,6,d+1,Blocks.CARPET.blue());
		p.box(3,9,d,3,13,d+1,Blocks.DEEPSLATE_TILES);
		p.box(3,14,d+1,3,16,d+1,Blocks.IRON_BARS);
		p.put(3,17,d+1,Blocks.END_ROD);
	}

	private static void scribe(KingdomLot p,int d) {
		p.box(-4,1,-4,-4,3,2,Blocks.BOOKSHELF);
		p.box(-3,1,1,-1,1,1,Blocks.CHERRY_PLANKS);
		p.put(-3,2,1,Blocks.LANTERN);
		p.workstation(-1,1,1,Blocks.LECTERN);
		p.box(2,1,-3,4,1,2,Blocks.BARREL);
		p.put(3,2,0,Blocks.POTTED_ALLIUM);
		p.box(-3,5,d+1,3,5,d+2,Blocks.CHERRY_PLANKS);
		for (int s:SIDES) {
			p.box(s*3,1,d+2,s*3,5,d+2,Blocks.STRIPPED_CHERRY_LOG);
			p.line(3*s,6,d+2,0,9,d+2,Blocks.CHERRY_WOOD);
			p.put(3*s,6,d+1,Blocks.CHERRY_LEAVES);
			p.box(4*s,5,d+1,4*s,6,d+2,Blocks.CHERRY_LEAVES);
			p.hanging(s*2,6,d+2);
		}
		p.put(0,7,d+2,Blocks.PEARLESCENT_FROGLIGHT);
		p.box(0,8,d+1,0,8,d+2,Blocks.CHERRY_PLANKS);
	}

	private static void bellHouse(KingdomLot p,int d) {
		p.box(1,1,-4,3,1,-4,Blocks.SMOOTH_STONE);
		p.box(1,0,-3,3,0,-2,Blocks.SMOOTH_STONE);
		p.put(3,1,-2,Blocks.STRIPPED_DARK_OAK_LOG);
		p.put(3,2,-2,Blocks.ANVIL);
		p.box(-2,1,0,-1,1,2,Blocks.SMOOTH_STONE);
		p.workstation(-1,1,2,Blocks.BARREL);
		p.workstation(-2,2,2,Blocks.BELL);
		p.box(1,2,-4,3,4,-4,Blocks.BRICKS);
		p.workstation(2,2,-4,Blocks.BLAST_FURNACE);
		p.put(2,3,-4,Blocks.SHROOMLIGHT);
		for (int x=1;x<=3;x++) p.corbel(x,4,-3,Blocks.BRICK_STAIRS,Direction.NORTH);
		p.put(3,1,-1,Blocks.WATER_CAULDRON);
		p.put(-3,1,-4,Blocks.CHISELED_TUFF_BRICKS);
		p.workstation(-3,2,-4,Blocks.GRINDSTONE);
		p.box(-3,1,-3,-3,1,-2,Blocks.CUT_COPPER.waxed().unaffected());
		p.put(-3,2,-3,COPPER);
		p.box(2,0,0,3,0,1,Blocks.POLISHED_TUFF);
		// Counterweight, guide wheel and the bell rope descending to the bench.
		p.box(-2,3,1,-2,7,1,Blocks.IRON_CHAIN);
		p.box(-2,8,1,0,8,1,BEAM);
		p.put(-2,8,1,PATINA);
		p.put(-2,2,1,Blocks.OAK_FENCE);
		p.box(0,8,0,0,9,0,Blocks.IRON_CHAIN);
		p.box(2,3,1,2,7,1,Blocks.IRON_CHAIN);
		p.box(1,8,1,2,8,1,BEAM);
		p.put(2,8,1,PATINA);
		p.put(2,2,1,COPPER);
		p.box(-1,10,-2,1,11,0,Blocks.TUFF_BRICKS);
		for (int x:SIDES) for (int z:SIDES)
			p.box(x,12,z-1,x,14,z-1,BEAM);
		p.box(-2,15,-3,2,15,1,PATINA);
		p.box(-1,16,-2,1,16,0,COPPER);
		p.put(0,17,-1,Blocks.END_ROD);
		p.box(0,13,-1,0,14,-1,Blocks.IRON_CHAIN);
		p.put(0,12,-1,Blocks.GOLD_BLOCK);
		p.box(-1,6,d+1,1,6,d+1,Blocks.CALCITE);
		p.put(0,7,d+1,Blocks.OCHRE_FROGLIGHT);
		p.put(0,8,d+1,BEAM);
		for (int s:SIDES) {
			p.box(2*s,5,d+1,2*s,8,d+1,BEAM);
			p.put(2*s,5,d+1,PATINA);
			p.corbel(s,8,d+1,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(s,12,-1,COPPER);
			p.hanging(s,14,-1);
		}
	}
}
