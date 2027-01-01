package com.powers.realm.worldgen;

import net.minecraft.core.Direction;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TINTED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;

/** The surveyors grind their lenses in the east wing and take bearings from the open roof. */
final class SurveyWatch {
	private static final int[] SIDES = {-1,1};

	private SurveyWatch() {}

	static void build(KingdomCanvas c,int x,int y,int z) {
		if (!c.near(x-9,z-9,x+11,z+10)) return;
		var p = new KingdomLot(c,x,z,0);
		for (int u=-7;u<=7;u++) for (int v=-7;v<=7;v++) {
			int d=Math.max(Math.abs(u),Math.abs(v)), sum=Math.abs(u)+Math.abs(v);
			if (sum>11) continue;
			if (d<=6 && sum<=9) {
				p.put(u,y,v,d<5 ? POLISHED_ANDESITE : TUFF_BRICKS);
				if (d==6 || sum==9) {
					p.box(u,y+1,v,u,y+4,v,TUFF_BRICKS);
					p.box(u,y+5,v,u,y+19,v,STONE_BRICKS);
					p.box(u,y+20,v,u,y+28,v,STRIPPED_DARK_OAK_WOOD);
					for (int h=6;h<=26;h+=10)
						p.put(u,y+h,v,sum==9 ? CHISELED_STONE_BRICKS : POLISHED_ANDESITE);
				} else {
					p.box(u,y+1,v,u,y+29,v,AIR);
					p.put(u,y+10,v,SPRUCE_PLANKS);
					p.put(u,y+20,v,DARK_OAK_PLANKS);
				}
			}
			boolean edge=d==7 || sum==11;
			p.put(u,y+29,v,edge ? RED_NETHER_BRICKS : STRIPPED_DARK_OAK_WOOD);
			p.put(u,y+30,v,edge ? POLISHED_ANDESITE : SMOOTH_STONE);
			if (edge) p.put(u,y+31,v,sum==11 ? STONE_BRICKS : STONE_BRICK_SLAB);
			else if (sum==6) p.put(u,y+30,v,CUT_COPPER.waxed().exposed());
			if (sum==11 && d==6) p.put(u,y+32,v,LANTERN);
		}
		for (int i=0;i<4;i++) bay(p.at(0,0,i),y);
		meridian(p,y+14);
		lensShop(p,y);
		porch(p,y);
		for (int i=0;i<6;i++) flight(p.at(0,0,i),y+5*i);
		instruments(p,y);
	}

	// A hanging dial is read from the orchard. Noon is marked in brass.
	private static void meridian(KingdomLot p,int h) {
		for (int u=-3;u<=3;u++) {
			int r=Math.abs(u);
			int reach=r<2 ? 3 : r==2 ? 2 : 1;
			p.box(u,h-reach,7,u,h+reach,7,DARK_OAK_PLANKS);
			for (int i=-reach;i<=reach;i++) {
				boolean edge=Math.abs(i)==reach || r==3;
				p.put(u,h+i,8,edge ? CUT_COPPER.waxed().exposed() : SMOOTH_STONE);
			}
			p.stair(u,h+reach+1,8,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			p.corbel(u,h-reach-1,8,DARK_OAK_STAIRS,Direction.NORTH);
		}
		for (int s:SIDES) {
			p.put(3*s,h,8,SEA_LANTERN);
			p.put(0,h+3*s,8,s>0 ? GOLD_BLOCK : SEA_LANTERN);
			p.box(s*2,h+3,7,s*2,h+5,7,IRON_CHAIN);
			p.put(s*2,h+6,7,STRIPPED_DARK_OAK_WOOD);
		}
		p.put(0,h,9,CHISELED_COPPER.waxed().unaffected());
		p.put(-1,h,9,DARK_OAK_SLAB);
		p.put(1,h,9,STRIPPED_DARK_OAK_WOOD);
		p.put(1,h+1,9,DARK_OAK_SLAB);
	}

	private static void bay(KingdomLot p,int y) {
		for (int s:SIDES) {
			int x=s*3;
			p.box(x,y,7,x,y+6,7,POLISHED_TUFF);
			p.box(x,y+7,7,x,y+18,7,STONE_BRICKS);
			p.box(x,y,8,x,y+3,8,TUFF_BRICKS);
			p.stair(x,y+4,8,TUFF_BRICK_STAIRS,Direction.NORTH);
			p.put(x,y+5,7,CHISELED_TUFF_BRICKS);
			p.put(x,y+12,7,CHISELED_STONE_BRICKS);
			p.stair(x,y+19,7,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			p.box(s*5,y,5,s*5,y+13,5,TUFF_BRICKS);
			p.put(s*5,y+14,5,CHISELED_STONE_BRICKS);
			p.put(s*5,y+15,5,RED_NETHER_BRICK_SLAB);
			p.box(s*4,y+20,5,s*4,y+27,5,DARK_OAK_LOG);
			p.corbel(x,y+27,7,DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,y+28,7,STRIPPED_DARK_OAK_WOOD);
		}
		for (int h=0;h<30;h+=10) {
			int sill=y+h+2;
			for (int u=-1;u<=1;u++) {
				p.put(u,sill-1,7,STONE_BRICK_SLAB);
				for (int k=0;k<=4-Math.abs(u);k++)
					p.across(u,sill+k,6,k==3 ? STAINED_GLASS_PANE.red() : GLASS_PANE);
				p.corbel(u,sill+4-Math.abs(u),7,STONE_BRICK_STAIRS,
						u<0 ? Direction.WEST : u>0 ? Direction.EAST : Direction.NORTH);
				p.stair(u,sill+5-Math.abs(u),7,RED_NETHER_BRICK_STAIRS,
						u<0 ? Direction.EAST : u>0 ? Direction.WEST : Direction.NORTH);
			}
			p.put(0,sill+5,6,CHISELED_COPPER.waxed().exposed());
			for (int s:SIDES) {
				p.box(s*2,sill-1,6,s*2,sill+4,6,h==20 ? DARK_OAK_LOG : POLISHED_ANDESITE);
				p.put(s*2,sill-1,7,STONE_BRICKS);
				p.stair(s*2,sill+3,7,RED_NETHER_BRICK_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			}
		}
		for (int u=-3;u<=3;u++) {
			p.corbel(u,y+19,7,DARK_OAK_STAIRS,Direction.NORTH);
			p.stair(u,y+20,7,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			p.put(u,y+20,6,STRIPPED_DARK_OAK_WOOD);
			p.put(u,y+28,6,STRIPPED_DARK_OAK_WOOD);
			p.stair(u,y+29,8,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			if (u%2==0) p.corbel(u,y+28,7,DARK_OAK_STAIRS,Direction.NORTH);
		}
	}

	// A continuous clockwise stair. The turns have two full blocks of landing.
	private static void flight(KingdomLot p,int y) {
		p.box(-4,y,3,-3,y,4,SPRUCE_PLANKS);
		for (int i=1;i<=5;i++) {
			int z=3-i;
			p.box(-4,y+i-1,z,-3,y+i-1,z,STRIPPED_DARK_OAK_WOOD);
			p.box(-4,y+i+1,z,-3,y+i+3,z,AIR);
			for (int x=-4;x<=-3;x++) p.stair(x,y+i,z,SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(-4,y+5,-4,-3,y+5,-3,SPRUCE_PLANKS);
		p.put(-5,y+4,-3,LANTERN);
		p.put(-5,y+3,-3,STRIPPED_DARK_OAK_WOOD);
	}

	private static void porch(KingdomLot p,int y) {
		p.box(-2,y,5,2,y,10,POLISHED_ANDESITE);
		p.box(-1,y+1,5,1,y+4,10,AIR);
		p.box(-1,y,6,1,y,9,RED_NETHER_BRICKS);
		for (int s:SIDES) {
			p.box(2*s,y+1,9,2*s,y+4,9,DARK_OAK_LOG);
			p.put(2*s,y+1,9,CHISELED_TUFF_BRICKS);
			p.hanging(2*s,y+3,10);
			p.corbel(2*s,y+4,10,DARK_OAK_STAIRS,Direction.NORTH);
		}
		for (int z=7;z<=10;z++) for (int x=-2;x<=2;x++) {
			int h=y+7-Math.abs(x);
			p.put(x,h-1,z,STRIPPED_DARK_OAK_WOOD);
			if (x==0) p.put(x,h,z,RED_NETHER_BRICKS);
			else p.stair(x,h,z,RED_NETHER_BRICK_STAIRS,x<0 ? Direction.EAST : Direction.WEST);
		}
	}

	private static void lensShop(KingdomLot p,int y) {
		p.box(6,y,-4,10,y,4,SPRUCE_PLANKS);
		p.box(6,y+1,-2,9,y+5,2,AIR);
		p.box(10,y+1,-4,10,y+5,4,BRICKS);
		for (int s:SIDES) {
			p.box(6,y+1,s*4,10,y+5,s*4,BRICKS);
			p.box(7,y+2,s*4,9,y+3,s*4,GLASS);
			p.box(10,y+1,s*4,10,y+6,s*4,DARK_OAK_LOG);
			p.box(10,y+2,s*2,10,y+4,s*2,GLASS);
			p.put(10,y+1,s*2,CUT_COPPER.waxed().exposed());
		}
		for (int x=6;x<=11;x++) for (int z=-5;z<=5;z++) {
			int h=y+10-Math.abs(z);
			if (x==10 && h>y+6) p.box(x,y+6,z,x,h-1,z,SPRUCE_PLANKS);
			p.put(x,h-1,z,STRIPPED_DARK_OAK_WOOD);
			if (z==0) p.put(x,h,z,RED_NETHER_BRICKS);
			else p.stair(x,h,z,RED_NETHER_BRICK_STAIRS,z<0 ? Direction.SOUTH : Direction.NORTH);
		}
		p.put(10,y+7,0,SEA_LANTERN);
		p.put(11,y+7,0,COPPER_GRATE.waxed().exposed());
		p.box(7,y+1,-3,9,y+1,-3,DARK_OAK_PLANKS);
		p.workstation(8,y+2,-3,GRINDSTONE);
		p.put(7,y+2,-3,LANTERN);
		p.put(9,y+2,-3,AMETHYST_BLOCK);
		p.put(8,y+1,3,CRAFTING_TABLE);
		p.put(9,y+1,3,SMITHING_TABLE);
	}

	private static void instruments(KingdomLot p,int y) {
		p.box(0,y+1,-4,0,y+3,-4,BOOKSHELF);
		p.workstation(0,y+1,-2,LECTERN);
		p.box(-1,y+11,-1,1,y+11,-1,BOOKSHELF);
		p.put(0,y+11,-1,CARTOGRAPHY_TABLE);
		p.put(1,y+12,-1,LANTERN);
		p.stair(0,y+11,1,DARK_OAK_STAIRS,Direction.SOUTH);
		p.box(0,y+21,-2,0,y+27,-2,IRON_CHAIN);
		p.put(0,y+28,-2,STRIPPED_DARK_OAK_WOOD);
		p.put(0,y+21,-2,GOLD_BLOCK);
		// The polished inset under the plumb line records the meridian.
		for (int z=-2;z<=2;z++) {
			p.put(0,y+20,z,CUT_COPPER.waxed().exposed());
			p.put(-1,y+20,z,SMOOTH_STONE);
			p.put(1,y+20,z,SMOOTH_STONE);
		}
		p.workstation(-2,y+21,-2,LECTERN);
		p.put(2,y+21,-2,CARTOGRAPHY_TABLE);
		p.put(2,y+22,-2,LANTERN);
		for (int h=0;h<=20;h+=10) {
			p.box(0,y+h+7,1,0,y+h+9,1,IRON_CHAIN);
			p.hanging(0,y+h+6,1);
		}
		// The optical tube looks west. Its mount stays clear of the south-west rail.
		p.put(-4,y+31,0,CHISELED_STONE_BRICKS);
		p.put(-4,y+32,0,DARK_OAK_FENCE);
		p.put(-4,y+33,0,CHISELED_COPPER.waxed().exposed());
		p.put(-3,y+33,0,TINTED_GLASS);
		p.box(-6,y+33,0,-5,y+33,0,CUT_COPPER.waxed().exposed());
		p.put(-6,y+34,0,GOLD_BLOCK);
		p.put(-7,y+34,0,CHISELED_COPPER.waxed().exposed());
		p.put(-8,y+34,0,STAINED_GLASS.lightBlue());
	}
}
