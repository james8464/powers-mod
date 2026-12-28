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
			p.put(x,top+1,-4,Blocks.FLOWER_POT);
		}
		p.box(-3,1,1,-1,1,2,Blocks.BARREL);
		p.put(-2,2,2,Blocks.CAKE);
		p.put(-1,2,1,Blocks.POTTED_POPPY);
		p.box(-3,6,-3,-2,6,-2,Blocks.HAY_BLOCK);
		p.box(1,6,-5,3,6,-5,Blocks.BARREL);
		p.put(1,7,-5,Blocks.LANTERN);
		p.box(-2,5,d+1,2,5,d+2,Blocks.SPRUCE_PLANKS);
		for (int x=-2;x<=2;x++) p.across(x,6,d+2,Blocks.DARK_OAK_FENCE);
		p.box(0,6,d,1,8,d,Blocks.AIR);
		p.box(-1,10,d+1,-1,10,d+3,BEAM);
		p.box(-1,8,d+3,-1,9,d+3,Blocks.IRON_CHAIN);
		p.put(-1,7,d+3,Blocks.BARREL);
	}

	private static void sailLoft(KingdomLot p,int d) {
		p.box(-3,1,-5,-3,1,-2,Blocks.WATER_CAULDRON);
		p.box(-3,6,-4,3,6,-4,BEAM);
		p.box(-2,2,-4,-1,5,-4,Blocks.WOOL.orange());
		p.box(1,3,-4,2,5,-4,Blocks.WOOL.white());
		p.box(1,1,0,3,1,2,Blocks.SPRUCE_PLANKS);
		p.box(2,2,0,3,2,2,Blocks.CARPET.orange());
		p.workstation(1,1,1,Blocks.LOOM);
		for (int x=-3;x<=3;x++) {
			Block b=x%3==0?Blocks.WOOL.white():Blocks.WOOL.orange();
			p.put(x,5,d+1,b);
			p.put(x,4,d+2,b);
			p.put(x,4,d+3,b);
			if (x%2==0) p.put(x,3,d+3,b);
		}
		for (int s:SIDES) {
			p.box(3*s,1,d+3,3*s,3,d+3,Blocks.SPRUCE_FENCE);
			p.box(s,11,-5,s,11,3,Blocks.GLASS);
		}
	}

	private static void honeyHouse(KingdomLot p,int d) {
		for (int z=-3;z<=1;z+=2) {
			p.box(-3,1,z,-2,1,z,Blocks.HAY_BLOCK);
			p.workstation(-2,2,z,Blocks.BEEHIVE);
			p.put(-3,2,z,Blocks.HONEYCOMB_BLOCK);
		}
		p.box(-1,1,-2,1,1,-2,Blocks.OAK_PLANKS);
		p.put(1,2,-2,Blocks.CAKE);
		p.box(-2,6,-4,1,6,-4,Blocks.BARREL);
		p.put(-2,7,-4,Blocks.FLOWER_POT);
		p.put(1,7,-4,Blocks.HONEYCOMB_BLOCK);
		for (int x=-3;x<=3;x++) for (int y=-3;y<=3;y++) {
			int r=x*x+y*y;
			if (r>10) continue;
			p.put(x,11+y,d+1,r>5?COPPER:r==0?Blocks.OCHRE_FROGLIGHT:
					x==0 || y==0?Blocks.HONEYCOMB_BLOCK:Blocks.SMOOTH_SANDSTONE);
		}
		p.box(-3,5,d+1,3,5,d+1,Blocks.SMOOTH_SANDSTONE_SLAB);
		for (int x=-3;x<=3;x+=2) p.put(x,6,d+1,Blocks.POTTED_DANDELION);
	}

	private static void survey(KingdomLot p,int d) {
		p.box(-3,1,-4,2,1,-2,Blocks.SPRUCE_PLANKS);
		for (int x=-3;x<=2;x++) {
			p.put(x,2,-4,Blocks.CARPET.green());
			p.put(x,2,-3,x<0?Blocks.CARPET.lime():Blocks.CARPET.lightBlue());
			p.put(x,2,-2,Blocks.CARPET.lightBlue());
		}
		p.put(-2,2,-3,Blocks.MOSS_BLOCK);
		p.put(-2,3,-3,Blocks.OAK_LEAVES);
		p.box(-3,6,-5,1,6,-4,Blocks.MOSS_BLOCK);
		p.box(-3,7,-5,-2,7,-5,Blocks.AZALEA_LEAVES);
		p.put(1,7,-4,Blocks.FLOWERING_AZALEA);
		p.workstation(1,6,2,Blocks.CARTOGRAPHY_TABLE);
		// Splayed trellis under the glazed gable.
		for (int s:SIDES) {
			p.box(4*s,1,d+2,4*s,8,d+2,Blocks.STRIPPED_SPRUCE_LOG);
			p.line(4*s,8,d+2,2*s,10,d+2,BEAM);
			p.box(s*4,7,d+2,s*5,8,d+2,Blocks.AZALEA_LEAVES);
			p.put(s*3,7,d+2,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-3,10,d+2,3,10,d+2,BEAM);
		p.hanging(0,9,d+2);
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
		p.box(3,1,-4,w-1,1,1,Blocks.BARREL);
		p.put(3,2,-4,Blocks.LANTERN);
		for (int s:SIDES) p.box(3*s,1,d+2,3*s,6,d+2,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-3,6,d+2,3,6,d+2,BEAM);
		p.box(1,6,d+1,1,6,d+4,BEAM);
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
		p.box(-3,1,0,-1,1,1,Blocks.BARREL);
		p.put(-2,2,0,Blocks.FLETCHING_TABLE);
		p.box(-3,6,-5,1,6,-4,Blocks.SPRUCE_PLANKS);
		p.put(0,7,-5,Blocks.LODESTONE);
		p.put(-3,7,-4,Blocks.LANTERN);
		p.box(2,5,d+1,4,5,d+2,BEAM);
		for (int x=2;x<=4;x++) {
			p.put(x,6,d+2,Blocks.POLISHED_TUFF);
			p.across(x,7,d+2,Blocks.STAINED_GLASS_PANE.blue());
			p.put(x,8,d+2,Blocks.DEEPSLATE_TILE_SLAB);
		}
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
		p.box(1,1,-4,3,1,-2,Blocks.SMOOTH_STONE);
		p.put(2,2,-3,Blocks.ANVIL);
		p.box(-2,1,0,-1,1,2,Blocks.BARREL);
		p.put(-2,2,2,Blocks.BELL);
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
	}
}
