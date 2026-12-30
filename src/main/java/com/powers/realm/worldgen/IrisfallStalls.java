package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Each counter faces local south. A customer can walk round either
 * side of the counter, through a shop and out onto its side walk. */
final class IrisfallStalls {
	private static final int[] SIDES={-1,1};
	private static final Block POST=Blocks.DARK_OAK_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block ROSE=Blocks.STRIPPED_CHERRY_WOOD;
	private static final Block TINT=Blocks.STAINED_GLASS.pink();
	private static final Block PINK=Blocks.WOOL.pink();
	private static final Block LINEN=Blocks.WOOL.white();
	private static final Block LILAC=Blocks.PURPUR_BLOCK;
	private static final Block TILE=Blocks.PURPUR_STAIRS;
	private static final Block LIP=Blocks.PURPUR_SLAB;
	private static final Block WARM=Blocks.OCHRE_FROGLIGHT;
	private static final Block PEARL=Blocks.PEARLESCENT_FROGLIGHT;

	private IrisfallStalls() {}

	private static void frame(KingdomLot p,Block boards,Block glazing) {
		p.box(-4,0,-3,4,0,3,boards);
		p.box(-4,1,-3,4,5,-3,Blocks.CHERRY_PLANKS);
		p.box(-3,2,-3,3,4,-3,glazing);
		for (int s:SIDES) {
			Direction inward=s<0?Direction.EAST:Direction.WEST;
			p.box(4*s,0,-3,4*s,1,0,BEAM);
			p.box(4*s,2,-2,4*s,4,-1,glazing);
			p.box(4*s,1,0,4*s,5,0,ROSE);
			p.box(4*s,5,-4,4*s,5,4,BEAM);
			p.box(5*s,1,-2,5*s,1,-1,Blocks.CHERRY_SLAB);
			p.box(2*s,1,-3,2*s,5,-3,BEAM);
			p.box(3*s,1,-3,3*s,4,-3,ROSE);
			p.box(5*s,4,-2,5*s,4,-1,Blocks.DARK_OAK_SLAB);
			p.corbel(4*s,4,2,BRACE,Direction.SOUTH);
			p.corbel(4*s,4,1,Blocks.CHERRY_STAIRS,Direction.NORTH);
			for (int z:new int[]{-3,3}) {
				p.box(4*s,0,z,4*s,6,z,POST);
				p.put(4*s,1,z,Blocks.CHISELED_STONE_BRICKS);
				p.corbel(3*s,4,z,BRACE,inward.getOpposite());
				p.corbel(5*s,5,z,BRACE,inward);
			}
			p.box(-4,5,3*s,4,5,3*s,BEAM);
			p.put(4*s,4,4,POST);
			p.corbel(4*s,3,4,BRACE,Direction.NORTH);
			p.put(4*s,5,5,ROSE);
			p.hanging(4*s,4,5);
		}
		p.box(-2,1,3,2,1,3,Blocks.DARK_OAK_PLANKS);
		p.box(-2,1,-4,2,1,-4,Blocks.SPRUCE_SLAB);
		p.box(-2,5,-4,2,5,-4,ROSE);
		p.box(0,2,-3,0,4,-3,POST);
		p.box(-3,5,0,3,5,0,POST);
		p.hanging(0,4,0);
	}

	private static void counter(KingdomLot p,int x) {
		p.put(x,1,3,Blocks.POLISHED_CALCITE);
		p.workstation(x,1,4,Blocks.POLISHED_BLACKSTONE_BUTTON);
	}

	// The ridgelines are measured from the ridge beam out to the gutter.
	// Recessed plaster exposes the outer pairs of rafters.
	private static void gable(KingdomLot p,int[] rise,Block plaster,Block field) {
		for (int x=-5;x<=5;x++) {
			int a=Math.abs(x),h=rise[a];
			Direction in=x<0?Direction.EAST:Direction.WEST;
			if (a<5) {
				p.box(x,5,-3,x,h-1,-3,plaster);
				p.box(x,5,3,x,h-1,3,plaster);
				p.put(x,5,-3,BEAM);
				p.put(x,5,3,BEAM);
			}
			for (int z=-4;z<=4;z++) {
				boolean edge=Math.abs(z)==4;
				Block skin=edge || a==0 || a==5?LILAC:field;
				p.put(x,h-1,z,edge || z==0?POST:skin);
				if (a==0) {
					p.put(x,h,z,POST);
					p.put(x,h+1,z,edge?LILAC:LIP);
				} else {
					int top=rise[a-1]-1;
					if (top>h) p.box(x,h,z,x,top-1,z,skin);
					p.stair(x,top,z,TILE,in);
				}
			}
			if (a==5) for (int z:new int[]{-4,0,4}) p.put(x,h-1,z,BEAM);
		}
		p.box(0,6,-4,0,rise[0]-1,-4,BEAM);
		p.box(-3,6,-4,3,6,-4,POST);
		for (int s:SIDES) {
			for (int i=1;i<=3;i++) {
				p.put(i*s,10-i,-4,ROSE);
				p.corbel(i*s,9-i,-4,BRACE,s<0?Direction.WEST:Direction.EAST);
			}
			p.put(s,7,-4,TINT);
			p.put(s,7,-3,WARM);
		}
	}

	static void flowers(KingdomLot p) {
		frame(p,Blocks.BIRCH_PLANKS,Blocks.GLASS);
		counter(p,0);
		gable(p,new int[]{11,10,9,8,7,6},Blocks.CHERRY_PLANKS,Blocks.CHERRY_PLANKS);
		// Greenhouse glass runs up the two shoulders to a louvred ridge.
		for (int s:SIDES) {
			for (int x=1;x<=4;x++) for (int z:new int[]{-2,-1,1,2}) {
				p.box(s*x,10-x,z,s*x,11-x,z,Blocks.GLASS);
			}
			p.box(3*s,1,-2,3*s,2,-1,Blocks.MOSS_BLOCK);
			p.put(3*s,3,-2,s<0?Blocks.PINK_TULIP:Blocks.ALLIUM);
			p.put(3*s,3,-1,s<0?Blocks.WHITE_TULIP:Blocks.CORNFLOWER);
			p.put(3*s,1,0,Blocks.MOSS_BLOCK);
			p.put(3*s,2,0,Blocks.FLOWERING_AZALEA);
			p.put(4*s,4,0,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(s,2,3,s<0?Blocks.POTTED_WHITE_TULIP:Blocks.POTTED_PINK_TULIP);
			p.shutter(2*s,1,4,Blocks.CHERRY_TRAPDOOR);
			p.put(2*s,2,3,Blocks.POTTED_ALLIUM);
			p.put(4*s,3,-4,Blocks.CHERRY_LEAVES);
			p.box(3*s,4,-4,4*s,4,-4,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-2,1,-2,2,1,-2,Blocks.SPRUCE_PLANKS);
		p.put(-2,2,-2,Blocks.POTTED_FERN);
		p.put(-1,2,-2,Blocks.POTTED_OXEYE_DAISY);
		p.put(1,2,-2,Blocks.FLOWER_POT);
		p.put(2,2,-2,Blocks.POTTED_AZURE_BLUET);
		p.put(0,1,-2,Blocks.WATER_CAULDRON);
		p.box(-2,4,-2,1,4,-2,Blocks.CHERRY_SLAB);
		p.put(2,4,-2,Blocks.CHERRY_LEAVES);
		p.put(2,3,-2,Blocks.FLOWERING_AZALEA_LEAVES);
		// Three scallops of rose linen and the cart-sized tulip.
		for (int x=-3;x<=3;x++) {
			int a=Math.abs(x);
			p.box(x,5,4,x,5,5,a==2?LINEN:PINK);
			if (a==3 || a==0) p.corbel(x,4,5,Blocks.WOOL_STAIRS.pink(),Direction.NORTH);
		}
		p.box(0,6,4,0,6,5,BEAM);
		p.put(0,7,5,POST);
		p=p.at(0,2,0);
		p.box(0,6,4,0,8,4,Blocks.MOSS_BLOCK);
		for (int s:SIDES) {
			p.stair(s,6,4,Blocks.WOOL_STAIRS.lime(),s<0?Direction.WEST:Direction.EAST);
			p.put(s,7,4,Blocks.MOSS_BLOCK);
			p.box(s,9,4,s,10,4,PINK);
		}
		p.put(0,9,4,PEARL);
		p.put(0,8,4,Blocks.CONCRETE.pink());
	}

	static void apothecary(KingdomLot p) {
		frame(p,Blocks.DARK_OAK_PLANKS,Blocks.STAINED_GLASS.magenta());
		counter(p,0);
		gable(p,new int[]{14,12,10,8,7,6},Blocks.DYED_TERRACOTTA.purple(),LILAC);
		// An open-sided ridge lantern, hung between the two peaks.
		p.box(-1,12,-1,1,13,1,POST);
		p.box(-1,14,-1,1,15,1,TINT);
		p.box(0,14,0,0,15,0,PEARL);
		p.box(-1,16,-1,1,16,1,LILAC);
		for (int i=0;i<4;i++) {
			var cap=p.at(0,0,i);
			cap.box(1,14,1,1,15,1,POST);
			cap.stair(0,17,1,TILE,Direction.NORTH);
			cap.put(1,17,1,LIP);
		}
		p.put(0,17,0,Blocks.PURPUR_PILLAR);
		p.put(0,18,0,Blocks.DARK_OAK_FENCE);
		p.put(0,19,0,Blocks.END_ROD);
		// Apothecary shelves, a wash basin and a two-sided reading desk.
		p.box(-3,1,-2,3,1,-2,Blocks.SPRUCE_PLANKS);
		p.box(-3,1,-1,-3,1,0,Blocks.DARK_OAK_PLANKS);
		p.put(3,1,-1,Blocks.DARK_OAK_PLANKS);
		p.box(-3,2,-2,-3,4,-1,Blocks.BOOKSHELF);
		p.box(3,2,-2,3,4,0,Blocks.BOOKSHELF);
		p.put(3,1,0,Blocks.WATER_CAULDRON);
		p.workstation(0,1,-2,Blocks.CHERRY_SHELF);
		p.workstation(-2,1,-2,Blocks.DARK_OAK_SHELF);
		p.put(-2,2,-2,Blocks.BREWING_STAND);
		p.put(-1,2,-2,Blocks.FLOWER_POT);
		p.put(0,2,-2,Blocks.LANTERN);
		p.put(2,2,-2,Blocks.POTTED_CRIMSON_FUNGUS);
		p.box(-2,3,-2,2,3,-2,Blocks.CHERRY_PLANKS);
		p.put(-2,4,-2,Blocks.POTTED_BROWN_MUSHROOM);
		p.put(0,4,-2,Blocks.POTTED_WARPED_FUNGUS);
		p.put(2,4,-2,Blocks.POTTED_RED_MUSHROOM);
		p.workstation(-3,1,0,Blocks.LECTERN);
		p.put(-2,2,3,Blocks.POTTED_WITHER_ROSE);
		p.put(1,2,3,Blocks.BREWING_STAND);
		p.put(2,2,3,Blocks.SOUL_LANTERN);
		for (int x=-3;x<=3;x++) {
			int a=Math.abs(x);
			Block silk=a==3?PINK:a==2?LINEN:Blocks.WOOL.magenta();
			p.box(x,5,4,x,5,5,silk);
			if (a==3) p.corbel(x,4,5,Blocks.WOOL_STAIRS.pink(),Direction.NORTH);
		}
		// A luminous stoppered flask under the spire.
		p.box(-1,6,4,1,6,5,BEAM);
		p=p.at(0,1,0);
		p.box(-1,7,4,1,9,4,Blocks.STAINED_GLASS.cyan());
		p.box(-1,7,3,1,8,3,Blocks.SEA_LANTERN);
		p.box(-1,7,5,1,8,5,Blocks.STAINED_GLASS.lightBlue());
		p.box(0,9,4,0,11,4,Blocks.GLASS);
		p.put(0,6,4,Blocks.WARPED_PLANKS);
		p.put(0,11,4,Blocks.STRIPPED_OAK_WOOD);
		p.put(0,10,4,PEARL);
	}

	static void bakery(KingdomLot p) {
		frame(p,Blocks.SPRUCE_PLANKS,Blocks.STAINED_GLASS.yellow());
		counter(p,0);
		gable(p,new int[]{12,11,10,8,7,6},Blocks.TERRACOTTA,Blocks.BRICKS);
		// The flue passes through the low western pitch. A little hood
		// over the oven door shelters the stone and the wood store.
		p.box(-3,1,-2,-1,3,-1,Blocks.BRICKS);
		p.workstation(-2,1,-1,Blocks.SMOKER);
		p.put(-2,2,-1,Blocks.CHISELED_TUFF_BRICKS);
		p.box(-3,3,0,-1,3,0,Blocks.BRICK_SLAB);
		p.box(-3,4,-2,-2,6,-1,Blocks.BRICKS);
		p.box(-3,7,-2,-3,12,-1,Blocks.BRICKS);
		p.box(-3,11,-2,-3,11,-1,Blocks.MUD_BRICKS);
		p.box(-3,13,-2,-3,13,-1,Blocks.POLISHED_TUFF_SLAB);
		p.box(-5,1,-2,-5,1,-1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-5,2,-2,-5,2,-1,Blocks.SPRUCE_SLAB);
		p.box(0,1,-2,3,1,-2,Blocks.CHERRY_PLANKS);
		p.workstation(0,1,-2,Blocks.OAK_SHELF);
		p.put(0,2,-2,Blocks.FLOWER_POT);
		p.put(1,2,-2,Blocks.CAKE);
		p.put(3,2,-2,Blocks.POTTED_BROWN_MUSHROOM);
		p.box(1,3,-2,3,3,-2,Blocks.SPRUCE_SLAB);
		p.box(3,1,-1,3,1,0,Blocks.HAY_BLOCK);
		p.put(3,2,0,Blocks.HAY_BLOCK);
		p.put(-2,2,3,Blocks.CAKE);
		p.put(1,2,3,Blocks.HONEYCOMB_BLOCK);
		p.put(2,2,3,Blocks.CARPET.brown());
		for (int x=-3;x<=3;x++) {
			int a=Math.abs(x);
			p.put(x,5,4,a%2==0?PINK:LINEN);
			p.stair(x,5,5,a%2==0?Blocks.WOOL_STAIRS.pink():Blocks.WOOL_STAIRS.white(),Direction.NORTH);
			if (a%2==0) p.corbel(x,4,5,Blocks.WOOL_STAIRS.pink(),Direction.NORTH);
		}
		// A biscuit picked out in dark oak chips. The stray crumbs on
		// the cutting board are deliberately on the serving side.
		p.box(-1,6,4,1,6,5,BEAM);
		p=p.at(0,1,0);
		p.box(-1,7,4,1,9,4,Blocks.STRIPPED_OAK_WOOD);
		p.box(-1,8,5,1,8,5,Blocks.OAK_PLANKS);
		p.box(0,7,5,0,9,5,Blocks.OAK_PLANKS);
		p.put(0,8,5,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(-1,7,4,BEAM);
		p.put(1,9,4,BEAM);
		p.put(0,10,4,WARM);
		p.stair(1,9,5,Blocks.OAK_STAIRS,Direction.WEST);
		p.corbel(-1,7,5,Blocks.OAK_STAIRS,Direction.EAST);
	}

	static void fish(KingdomLot p) {
		frame(p,Blocks.DARK_OAK_PLANKS,Blocks.STAINED_GLASS.lightBlue());
		counter(p,-1);
		counter(p,1);
		// The fishmonger turned the ridge along the water and opened
		// a shallow dormer over the scales. The rear pitch shades the ice.
		for (int z=-4;z<=4;z++) {
			int a=Math.abs(z),h=10-a;
			for (int x=-5;x<=5;x++) {
				int b=Math.abs(x);
				if (b==4 && a<=3) p.box(x,5,z,x,h-1,z,ROSE);
				if (b==5 && a<4) p.put(x,h-2,z,POST);
				p.put(x,h-1,z,b==5 || x==0?BEAM:z<0?Blocks.WARPED_PLANKS:LILAC);
				if (a==0) {
					p.put(x,h,z,POST);
					p.put(x,h+1,z,b==5?LILAC:LIP);
				} else p.stair(x,h,z,TILE,z<0?Direction.SOUTH:Direction.NORTH);
			}
		}
		for (int x=-3;x<=3;x++) {
			int h=12-Math.abs(x);
			p.box(x,6,2,x,h-1,3,Blocks.STRIPPED_WARPED_HYPHAE);
			p.box(x,h-1,1,x,h-1,4,POST);
			for (int z=1;z<=4;z++) {
				if (x==0) p.put(x,h,z,LILAC);
				else p.stair(x,h,z,TILE,x<0?Direction.EAST:Direction.WEST);
			}
			p.put(x,5,4,Math.abs(x)==2?LINEN:PINK);
			p.stair(x,5,5,Blocks.WOOL_STAIRS.lightBlue(),Direction.NORTH);
		}
		for (int s:SIDES) {
			p.box(4*s,6,-1,4*s,7,1,TINT);
			p.box(4*s,7,0,4*s,8,0,WARM);
			p.box(3*s,1,-2,3*s,1,0,Blocks.DRIED_KELP_BLOCK);
			p.put(3*s,2,-2,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(3*s,3,-2,Blocks.IRON_CHAIN);
			p.put(3*s,4,-2,Blocks.IRON_CHAIN);
			p.put(3*s,5,-2,POST);
		}
		// A walk-in cold larder, with two bins of ice and a kelp rack.
		p.box(-2,1,-2,2,1,-2,Blocks.PACKED_ICE);
		p.put(0,1,-2,Blocks.WATER_CAULDRON);
		p.workstation(-2,1,-2,Blocks.SPRUCE_SHELF);
		p.put(2,1,-2,Blocks.CRAFTING_TABLE);
		p.box(-2,3,-2,2,3,-2,Blocks.DARK_OAK_PLANKS);
		p.put(-2,4,-2,Blocks.DRIED_KELP_BLOCK);
		p.put(1,4,-2,Blocks.DRIED_KELP_BLOCK);
		p.put(2,4,-2,Blocks.LANTERN);
		p.put(-2,1,3,Blocks.PACKED_ICE);
		p.put(-2,2,3,Blocks.WOOL_SLAB.red());
		p.put(2,1,3,Blocks.PACKED_ICE);
		p.put(2,2,3,Blocks.WOOL_SLAB.yellow());
		p.put(0,2,3,Blocks.OAK_FENCE);
		p.put(0,3,3,Blocks.DARK_OAK_SLAB);
		// Salmon on the left, puffer on the right. Keep the colours
		// directly over the separate ordering buttons below.
		p.box(-3,6,4,3,6,5,BEAM);
		p=p.at(0,1,0);
		p.box(-2,7,4,-1,7,4,Blocks.WOOL.red());
		p.put(-1,8,4,Blocks.WOOL_SLAB.pink());
		p.stair(-3,7,4,Blocks.WOOL_STAIRS.pink(),Direction.WEST);
		p.workstation(-1,7,5,Blocks.DARK_OAK_BUTTON);
		p.box(1,7,4,2,8,4,Blocks.WOOL.yellow());
		p.put(1,7,4,Blocks.HONEYCOMB_BLOCK);
		p.put(2,9,4,Blocks.WOOL_SLAB.orange());
		p.stair(3,7,4,Blocks.WOOL_STAIRS.orange(),Direction.EAST);
		p.workstation(1,8,5,Blocks.DARK_OAK_BUTTON);
		p.put(1,7,5,Blocks.WOOL_SLAB.orange());
	}
}
