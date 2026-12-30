package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;

/** Surface haulage, the lamp room and the old prospectors' drift. */
final class CopperPithead {
	static final Block POST=Blocks.STRIPPED_SPRUCE_WOOD;
	static final Block OAK=Blocks.STRIPPED_OAK_WOOD;
	static final Block BEAM=Blocks.DARK_OAK_WOOD;
	static final Block STRAP=Blocks.CUT_COPPER.waxed().exposed();
	static final Block MARK=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block ORE=Blocks.COPPER_ORE;

	private CopperPithead() {}

	static void paint(KingdomLot p) {
		if (p.near(6,-12,31,8)) yard(p);
		if (p.near(32,-11,54,12)) {
			frame(p.at(35,-3,1),6,4,7);
			rest(p.at(43,5,2));
			p.box(42,4,-1,44,4,1,Blocks.POLISHED_ANDESITE);
			p.box(42,5,-1,44,8,1,Blocks.AIR);
			// A seam cut open by hand where the trolley track turns.
			p.box(36,5,-8,41,7,-8,Blocks.GRANITE);
			p.line(36,7,-8,40,6,-8,ORE);
			p.put(38,8,-8,ORE);
			p.put(40,5,-7,Blocks.RAW_COPPER_BLOCK);
			p.put(41,5,-7,Blocks.ANDESITE_SLAB);
			p.put(41,6,-8,Blocks.CALCITE);
			p.put(41,8,-8,Blocks.LANTERN);
		}
		if (p.near(39,-26,56,-8)) southCut(p);
		if (p.near(66,-18,97,5)) lastHeading(p);
	}

	static void track(KingdomLot p,int u,int y,int v) {
		p.c.state(-u,y,CoppercrossMine.TURN-v,Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.EAST_WEST));
	}

	private static void yard(KingdomLot p) {
		// A jib lamp on the road, with the same green stamp as the ore bins.
		p.box(8,7,3,8,10,3,Blocks.TUFF_BRICKS);
		p.box(8,11,3,8,15,3,POST);
		p.put(8,12,3,MARK);
		p.box(8,15,1,8,15,4,BEAM);
		p.put(8,16,3,Blocks.DARK_OAK_SLAB);
		p.put(8,14,1,Blocks.IRON_CHAIN);
		p.hanging(8,13,1);
		p.shutter(8,14,4,Blocks.SPRUCE_TRAPDOOR);
		p.box(12,6,-7,28,9,-6,Blocks.ANDESITE);
		p.box(12,10,-7,28,14,-6,Blocks.AIR);
		for (int u=13;u<=27;u++) {
			p.put(u,9,-6,u%3==0?BEAM:Blocks.COARSE_DIRT);
		}
		p.put(12,10,-6,BEAM);
		p.put(28,10,-6,BEAM);
		p.put(12,11,-6,Blocks.LANTERN);
		p.box(16,7,-10,21,9,-8,Blocks.TUFF);
		p.box(16,10,-10,21,12,-8,Blocks.AIR);
		for (int x:new int[]{16,21}) {
			p.box(x,10,-10,x,11,-8,POST);
			p.put(x,11,-8,STRAP);
		}
		p.box(17,10,-9,20,10,-8,Blocks.SPRUCE_PLANKS);
		p.box(17,11,-9,19,11,-9,ORE);
		p.put(18,12,-9,Blocks.RAW_COPPER_BLOCK);
		p.put(19,12,-9,Blocks.GRANITE_SLAB);
		p.put(20,11,-9,Blocks.RAW_COPPER_BLOCK);
		p.box(17,11,-8,20,11,-8,Blocks.SPRUCE_TRAPDOOR);
		// The notched head timber is strapped back into the hill at both shoulders.
		var arch=p.at(27,-3,1);
		frame(arch,9,5,8);
		for (int s:new int[]{-1,1}) {
			arch.box(5*s,8,-3,5*s,9,2,Blocks.TUFF_BRICKS);
			arch.box(5*s,10,-3,5*s,10,2,BEAM);
			arch.line(5*s,10,3,5*s,15,0,POST);
			arch.box(5*s,17,-4,5*s,17,1,BEAM);
			arch.put(5*s,17,1,STRAP);
			arch.box(6*s,11,-1,6*s,16,0,POST);
			arch.box(5*s,18,-1,2*s,18,0,Blocks.SPRUCE_SLAB);
			arch.corbel(2*s,16,1,Blocks.DARK_OAK_STAIRS,s>0?Direction.WEST:Direction.EAST);
		}
		for (int u=13;u<=27;u++) track(p,u,10,-6);
		arch.box(-2,18,-1,2,18,0,OAK);
		arch.box(-1,19,-1,1,19,0,BEAM);
		arch.put(0,18,1,MARK);
		arch.put(0,17,1,Blocks.RAW_COPPER_BLOCK);
		arch.put(0,16,1,Blocks.IRON_CHAIN);
		arch.hanging(0,15,1);
		// Three sorting sacks and a pair of trestles in the dry lee of the jamb.
		p.box(20,7,2,24,9,4,Blocks.TUFF);
		p.box(20,10,2,24,13,4,Blocks.AIR);
		p.put(24,10,3,Blocks.BARREL);
		p.put(24,10,4,Blocks.BARREL);
		p.put(24,11,4,Blocks.BARREL);
		p.put(20,10,3,Blocks.SPRUCE_FENCE);
		p.put(22,10,3,Blocks.SPRUCE_FENCE);
		p.box(20,11,3,22,11,3,Blocks.OAK_SLAB);
	}

	private static void frame(KingdomLot g,int y,int w,int h) {
		g.box(1-w,y+1,0,w-1,y+h,0,Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			int x=w*s;
			g.box(x,y-2,0,x,y+1,0,Blocks.POLISHED_TUFF);
			g.box(x,y+2,0,x,y+h-1,0,POST);
			g.put(x,y+2,0,STRAP);
			g.put(x,y+h-1,0,BEAM);
			g.put(x-s,y+h-1,0,OAK);
			g.corbel(x-s,y+h-2,0,Blocks.SPRUCE_STAIRS,s>0?Direction.EAST:Direction.WEST);
			g.corbel(x-2*s,y+h-1,0,Blocks.SPRUCE_STAIRS,s>0?Direction.EAST:Direction.WEST);
		}
		g.box(-w-1,y+h,0,w+1,y+h,0,BEAM);
	}

	private static void rest(KingdomLot g) {
		g.box(-5,3,-4,5,4,3,POST);
		g.box(-5,5,-4,5,12,3,Blocks.AIR);
		g.box(-4,4,-3,4,4,3,Blocks.SPRUCE_PLANKS);
		g.box(-5,5,-4,5,9,-4,Blocks.STONE);
		g.box(-5,5,-3,5,6,-3,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{-5,0,5}) {
			g.box(x,5,-3,x,11,-3,POST);
			g.box(x,11,-3,x,11,1,OAK);
			g.box(x,10,1,x,10,4,OAK);
		}
		for (int s:new int[]{-1,1}) {
			int x=5*s;
			g.box(x,5,3,x,9,3,POST);
			g.box(x,5,-2,x,5,2,BEAM);
			g.box(x,6,-2,x,6,1,Blocks.SPRUCE_TRAPDOOR);
			g.corbel(x,9,2,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			g.corbel(x-s,9,3,Blocks.SPRUCE_STAIRS,s>0?Direction.EAST:Direction.WEST);
			g.put(x,9,3,STRAP);
			g.put(x,10,4,BEAM);
			g.hanging(x,9,4);
		}
		g.box(-5,10,3,5,10,3,BEAM);
		g.box(-5,12,-3,5,12,-1,Blocks.DARK_OAK_SLAB);
		g.box(-5,11,0,5,11,2,Blocks.SPRUCE_PLANKS);
		g.box(-5,11,3,5,11,4,Blocks.SPRUCE_SLAB);
		g.box(-4,10,4,-1,10,4,Blocks.WOOL.orange());
		g.box(1,10,4,3,10,4,Blocks.WOOL.white());
		g.put(-2,9,4,Blocks.SPRUCE_TRAPDOOR);
		g.put(0,10,4,MARK);
		g.hanging(1,10,0);
		g.workstation(-4,5,-2,Blocks.BLAST_FURNACE);
		g.workstation(-3,5,-2,Blocks.CRAFTING_TABLE);
		g.workstation(-2,5,-2,Blocks.SMITHING_TABLE);
		g.workstation(-1,5,-2,Blocks.BARREL);
		g.workstation(-2,6,-2,Blocks.GRINDSTONE);
		g.put(-1,6,-2,Blocks.LANTERN);
		g.put(-4,5,1,Blocks.CHIPPED_ANVIL);
		g.put(-4,5,2,Blocks.WATER_CAULDRON);
		g.box(2,5,-2,4,5,-2,Blocks.SPRUCE_STAIRS);
		g.stair(4,5,-1,Blocks.SPRUCE_STAIRS,Direction.EAST);
		g.put(2,5,0,Blocks.OAK_FENCE);
		g.put(2,6,0,Blocks.OAK_SLAB);
		g.put(3,6,0,Blocks.OAK_TRAPDOOR);
		g.put(4,5,2,Blocks.BARREL);
		g.put(4,6,2,Blocks.FLOWER_POT);
		g.box(-4,8,-2,-1,8,-2,Blocks.DARK_OAK_SLAB);
		g.box(1,8,-2,4,8,-2,Blocks.DARK_OAK_SLAB);
		g.put(1,7,-3,Blocks.BOOKSHELF);
		g.put(2,7,-3,Blocks.BOOKSHELF);
	}

	private static void southCut(KingdomLot p) {
		// Silver-white gangue, chased through a dogleg by whoever cut the stair.
		p.box(44,2,-16,45,7,-9,Blocks.ANDESITE);
		p.line(45,3,-16,45,7,-9,Blocks.CALCITE);
		p.line(45,2,-14,45,4,-10,ORE);
		p.put(46,4,-9,Blocks.GRANITE);
		p.put(46,3,-11,Blocks.COBBLESTONE_SLAB);
		p.put(46,2,-14,ORE);
		p.box(51,1,-15,51,5,-12,Blocks.TUFF);
		p.box(51,3,-11,51,9,-11,POST);
		p.box(51,9,-11,49,9,-11,BEAM);
		p.box(50,7,-11,50,8,-11,Blocks.IRON_CHAIN);
		p.hanging(50,6,-11);
		p.box(42,0,-23,44,2,-18,Blocks.TUFF);
		p.box(43,3,-22,44,4,-18,Blocks.ANDESITE);
		p.put(44,3,-22,Blocks.IRON_ORE);
		p.put(44,4,-21,Blocks.IRON_ORE);
		p.put(45,1,-21,Blocks.RAW_IRON_BLOCK);
		p.put(45,2,-21,Blocks.LANTERN);
		p.box(50,-2,-26,52,0,-24,Blocks.POLISHED_TUFF);
		p.put(50,1,-24,MARK);
		p.put(50,2,-24,Blocks.LANTERN);
	}

	private static void lastHeading(KingdomLot p) {
		var g=p.at(70,-14,2);
		frame(g,-4,3,6);
		g.box(-3,-4,1,-3,-1,1,POST);
		g.put(-3,-2,1,MARK);
		g.box(-2,2,1,2,2,1,OAK);
		g.hanging(-2,1,1);
		g.hanging(2,1,1);
		p.box(67,-4,-10,67,0,-7,Blocks.TUFF);
		p.box(67,-1,-9,67,-1,-8,ORE);
		p.box(73,-4,-2,73,-1,-1,Blocks.GRANITE);
		p.put(73,0,-2,Blocks.LANTERN);
		p.box(79,-7,-7,79,-2,-7,POST);
		p.box(79,-7,-1,79,-2,-1,POST);
		p.box(79,0,-7,79,0,-1,BEAM);
		p.box(79,-1,-7,79,-1,-1,OAK);
		p.put(79,-2,-6,Blocks.IRON_CHAIN);
		p.hanging(79,-3,-6);
		// The last boring stops at the white vein. Its survey stamp is under the spoil.
		p.box(94,-7,-8,95,0,0,Blocks.ANDESITE);
		p.line(94,-6,-7,94,-2,-1,Blocks.CALCITE);
		p.line(94,-5,-7,94,-1,-1,ORE);
		p.put(94,-5,-4,Blocks.RAW_COPPER_BLOCK);
		p.box(90,-7,-7,93,-6,-7,Blocks.GRANITE);
		p.put(91,-5,-7,Blocks.COPPER_ORE);
		p.put(90,-6,-6,Blocks.GRANITE_SLAB);
		p.box(90,-7,-2,93,-7,-1,Blocks.TUFF);
		p.put(92,-6,-2,MARK);
		p.put(92,-5,-2,Blocks.LANTERN);
		p.box(90,-6,-5,92,-3,-3,Blocks.AIR);
		p.put(91,-8,-4,MARK);
		p.put(91,-7,-4,Blocks.GRAVEL);
	}
}
