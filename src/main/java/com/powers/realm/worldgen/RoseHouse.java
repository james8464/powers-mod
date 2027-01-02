package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_STAIRS;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MANGROVE_PLANKS;
import static net.minecraft.world.level.block.Blocks.MANGROVE_SLAB;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_GRANITE;
import static net.minecraft.world.level.block.Blocks.POTTED_AZURE_BLUET;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_PINK_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_RED_TULIP;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Two chart makers lived here. One desk still has a living plant. The other holds an empty pot. */
final class RoseHouse {
	private static final Block POST=STRIPPED_DARK_OAK_WOOD, ROSE=STRIPPED_CHERRY_WOOD;
	private static final Block DUSK=CUT_COPPER_STAIRS.waxed().weathered();
	private static final int[] SIDES={-1,1};

	private RoseHouse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-8,-6,8,7)) return;
		var p=new KingdomLot(c,0,0,0);
		c.box(-7,0,-5,7,0,5,BIRCH_PLANKS);
		for (int s:SIDES) {
			c.box(-7,0,s*5,7,1,s*5,MANGROVE_PLANKS);
			c.box(-7,2,s*5,7,4,s*5,ROSE);
			c.box(-7,5,s*5,7,5,s*5,POST);
			c.box(s*7,0,-5,s*7,1,5,MANGROVE_PLANKS);
			c.box(s*7,2,-5,s*7,4,5,ROSE);
			c.box(s*7,5,-5,s*7,5,5,POST);
			for (int x:new int[]{-7,-1,1,7}) c.box(x,0,s*5,x,5,s*5,POST);
			for (int z:new int[]{-3,3}) {
				c.box(s*7,1,z-1,s*7,1,z+1,DYED_TERRACOTTA.purple());
				c.box(s*7,2,z-1,s*7,3,z+1,STAINED_GLASS.purple());
				c.box(s*7,2,z,s*7,3,z,STAINED_GLASS.magenta());
				c.put(s*7,4,z,STAINED_GLASS.pink());
				c.box(s*8,1,z-1,s*8,1,z+1,DARK_OAK_SLAB);
				p.corbel(s*8,4,z,DARK_OAK_STAIRS,s<0?EAST:WEST);
			}
			c.box(s*7,1,0,s*7,5,0,POST);
			c.box(-5,2,5*s,-3,4,5*s,GLASS);
			c.box(-4,2,5*s,-4,4,5*s,STAINED_GLASS.magenta());
			c.box(-5,4,5*s,-3,4,5*s,STAINED_GLASS.purple());
			c.put(-4,4,5*s,STAINED_GLASS.pink());
			for (int x:new int[]{-6,-2}) {
				p.corbel(x,6,6*s,SPRUCE_STAIRS,s<0?SOUTH:NORTH);
				p.put(x,7,6*s,ROSE);
			}
			for (int x=-5;x<=-3;x++) p.topSlab(x,6,6*s,Blocks.SPRUCE_SLAB);
		}
		c.box(1,2,-5,3,3,-5,GLASS);
		c.box(-7,6,-5,-7,6,5,CHERRY_PLANKS);
		c.box(-1,6,-5,-1,6,5,CHERRY_PLANKS);
		roofs(p);
		doorstep(p);
		loft(p);
		kitchen(p);
	}

	// A steep cross-gable above the chart room. A gentler pitch carries on over the kitchen.
	private static void roofs(KingdomLot p) {
		for (int s:SIDES) {
			for (int i=0;i<=5;i++) {
				int z=s*i,y=10-i;
				p.box(-1,y,z,7,y,z,DEEPSLATE_TILES);
				if (i<5) p.box(7,5,z,7,y-1,z,CHERRY_PLANKS);
				for (int x=-1;x<=8;x++) {
					if (i==0) p.put(x,y+1,z,DARK_OAK_SLAB);
					else p.stair(x,y+1,z,x==8?DARK_OAK_STAIRS:DUSK,s<0?SOUTH:NORTH);
				}
			}
			for (int x=-1;x<=8;x++) p.stair(x,5,6*s,DARK_OAK_STAIRS,s<0?SOUTH:NORTH);
			p.box(7,5,0,7,9,0,POST);
			p.box(7,6,s,7,7,s,STAINED_GLASS.lightBlue());
			p.put(7,6,s*2,STAINED_GLASS.pink());
		}
		for (int u=-4;u<=4;u++) {
			int x=-4+u,d=Math.abs(u),y=14-2*d;
			for (int s:SIDES) {
				if (d<4) p.box(x,6,5*s,x,y-1,5*s,d==3||d==0?POST:CHERRY_PLANKS);
			}
			for (int z=-6;z<=6;z++) {
				if (u>=3 && y<=10-Math.abs(z)) continue;
				boolean verge=Math.abs(z)==6;
				if (d==0) {
					p.box(x,y-2,z,x,y,z,POST);
					p.put(x,y+1,z,verge?DARK_OAK_PLANKS:DARK_OAK_SLAB);
				} else {
					p.put(x,y,z,verge?POST:DEEPSLATE_TILES);
					p.stair(x,y+1,z,verge?DARK_OAK_STAIRS:DUSK,u<0?EAST:WEST);
					p.corbel(x,y-1,z,verge?DARK_OAK_STAIRS:DEEPSLATE_TILE_STAIRS,u<0?EAST:WEST);
				}
			}
		}
		for (int s:SIDES) {
			// A golden crescent against violet glass, visible from the mirror even at night.
			for (int u=-2;u<=2;u++) for (int v=-2;v<=2;v++) {
				if (u*u+v*v>5) continue;
				int r=(u-1)*(u-1)+v*v;
				p.put(u-4,9+v,s*5,r>4?OCHRE_FROGLIGHT:r==0?PEARLESCENT_FROGLIGHT:STAINED_GLASS.purple());
			}
			p.put(-4,12,s*6,OCHRE_FROGLIGHT);
			p.box(-4,13,s*6,-4,13,s*5,POST);
			p.put(-4,16,s*6,DARK_OAK_FENCE);
		}
	}

	private static void doorstep(KingdomLot p) {
		p.put(0,0,5,BIRCH_PLANKS);
		WardenHouse.door(p.c,0,1,5,DARK_OAK_DOOR,SOUTH,DoorHingeSide.LEFT);
		p.put(0,3,5,OCHRE_FROGLIGHT);
		p.box(-1,4,6,1,4,6,MANGROVE_SLAB);
		for (int s:SIDES) {
			p.corbel(s,3,6,DARK_OAK_STAIRS,NORTH);
			p.box(-4+s*2,2,6,-4+s*2,4,6,CHERRY_PLANKS);
			p.corbel(-4+s*2,1,6,DARK_OAK_STAIRS,NORTH);
			p.box(4+s*2,1,6,4+s*2,4,6,ROSE);
			p.put(4+s*2,1,6,POST);
			p.put(4+s*2,5,6,MANGROVE_PLANKS);
		}
		p.box(-6,5,6,-2,5,6,POST);
		p.box(-5,1,6,-3,1,6,SPRUCE_PLANKS);
		p.put(-5,2,6,POTTED_AZURE_BLUET);
		p.put(-4,2,6,POTTED_FERN);
		p.put(-3,2,6,POTTED_PINK_TULIP);
		// The east window projects over the bench. White centre, then rose, then violet at the edges.
		p.box(3,2,5,5,4,5,AIR);
		p.box(3,1,6,5,1,6,DYED_TERRACOTTA.purple());
		p.box(3,2,6,5,4,6,STAINED_GLASS.purple());
		p.box(4,2,6,4,4,6,STAINED_GLASS.pink());
		p.put(4,3,6,GLASS);
		for (int x:new int[]{3,5}) {
			p.put(x,3,6,STAINED_GLASS.magenta());
			p.corbel(x,4,7,SPRUCE_STAIRS,NORTH);
		}
		p.box(2,5,7,6,5,7,Blocks.SPRUCE_SLAB);
		p.topSlab(4,4,7,MANGROVE_SLAB);
		p.box(3,1,7,5,1,7,SPRUCE_PLANKS);
		p.put(3,2,7,LANTERN);
		p.put(5,2,7,POTTED_RED_TULIP);
	}

	private static void loft(KingdomLot p) {
		p.box(-6,5,-4,-2,5,4,BIRCH_PLANKS);
		p.box(-6,5,-1,-6,5,3,AIR);
		for (int i=1;i<=5;i++) {
			if (i>1) p.box(-6,1,4-i,-6,i-1,4-i,BOOKSHELF);
			p.stair(-6,i,4-i,SPRUCE_STAIRS,NORTH);
		}
		p.box(-5,6,-1,-5,6,3,DARK_OAK_SLAB);
		p.box(-2,6,-4,-2,6,4,DARK_OAK_SLAB);
		p.box(-5,4,-4,-5,4,4,POST);
		p.box(-2,4,-4,-2,4,4,POST);
		p.box(-1,5,-4,-1,5,4,POST);
		for (int z:new int[]{-4,0,4}) p.box(-1,1,z,-1,4,z,POST);
		p.box(-4,1,4,-3,1,4,CHERRY_PLANKS);
		p.put(-4,2,4,LANTERN);
		p.put(-3,2,4,POTTED_OXEYE_DAISY);
		p.box(-4,1,-4,-2,3,-4,BOOKSHELF);
		p.box(-4,1,-3,-3,1,-3,WOOL.pink());
		p.put(-4,2,-3,CARPET.white());
		p.put(-3,2,-3,CARPET.pink());
		p.box(-1,1,-3,-1,4,-2,DYED_TERRACOTTA.purple());
		p.box(-4,1,-1,-2,1,1,CARPET.blue());
		p.put(-3,1,0,CARPET.yellow());
		for (int s:SIDES) {
			p.box(-5,6,4*s,-3,6,4*s,SPRUCE_PLANKS);
			p.stair(-4,6,s*2,CHERRY_STAIRS,s<0?SOUTH:NORTH);
			p.put(-5,7,4*s,s<0?FLOWER_POT:POTTED_FERN);
		}
		p.put(-3,7,4,LANTERN);
		p.put(-4,7,4,CARPET.white());
		p.box(-4,6,-1,-3,6,1,CARPET.lightBlue());
	}

	private static void kitchen(KingdomLot p) {
		p.box(4,1,-5,5,11,-4,BRICKS);
		p.box(4,12,-5,5,12,-4,POLISHED_GRANITE);
		p.box(4,13,-5,5,13,-5,FLOWER_POT);
		p.box(4,1,-4,5,2,-4,POLISHED_BLACKSTONE);
		p.box(4,1,-4,5,1,-4,SHROOMLIGHT);
		p.box(3,3,-3,6,3,-3,DARK_OAK_SLAB);
		p.box(0,1,-4,3,1,-4,SPRUCE_PLANKS);
		p.put(1,2,-4,POTTED_FERN);
		p.put(3,2,-4,LANTERN);
		p.put(6,1,-4,CRAFTING_TABLE);
		p.box(-1,4,0,6,4,0,POST);
		p.box(1,4,-1,1,4,1,POST);
		p.box(3,1,-1,3,1,1,SPRUCE_PLANKS);
		p.put(3,2,0,LANTERN);
		p.stair(2,1,0,DARK_OAK_STAIRS,WEST);
		p.stair(4,1,0,DARK_OAK_STAIRS,EAST);
		for (int x=2;x<=6;x++) p.stair(x,1,4,CHERRY_STAIRS,SOUTH);
		p.box(0,1,2,1,1,4,CARPET.pink());
	}
}
