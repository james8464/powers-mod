package com.powers.realm.worldgen;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.FLETCHING_TABLE;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The north-west post. Couriers sort the mail downstairs and release the birds above the trees. */
final class RookWatch {
	private static final int[] SIDES={-1,1};

	private RookWatch() {}

	static void build(KingdomCanvas c,int x,int y,int z) {
		if (!c.near(x-12,z-12,x+12,z+12)) return;
		var p=new KingdomLot(c,x,z,0);
		p.box(-5,y,-5,5,y+1,5,TUFF_BRICKS);
		p.box(-4,y+2,-4,4,y+26,4,AIR);
		for(int turn=0;turn<4;turn++) facade(p.at(0,0,turn),y);
		porch(p,y);
		sortRoom(p,y);
		spire(p.at(-7,-7,0),y);
		for(int floor=0;floor<=5;floor++) {
			int h=y+1+floor*5;
			p.box(-4,h,-4,4,h,4,floor==5?POLISHED_ANDESITE:SPRUCE_PLANKS);
			for(int side:SIDES) {
				p.box(2*side,h,-2,2*side,h,2,DARK_OAK_PLANKS);
				p.box(-2,h,2*side,2,h,2,DARK_OAK_PLANKS);
			}
			if(floor<5) {
				p.put(0,h+5,0,SHROOMLIGHT);
				p.hanging(0,h+4,0);
			}
		}
		// Keep each landing clear where one flight turns into the next.
		for(int floor=0;floor<5;floor++) {
			int h=y+1+floor*5;
			var f=p.at(0,0,2-floor);
			f.box(-1,h+5,3,2,h+5,4,AIR);
			for(int i=0;i<5;i++) {
				for(int v=3;v<=4;v++) {
					if (i>0) f.put(i-2,h+i,v,STRIPPED_DARK_OAK_WOOD);
					f.stair(i-2,h+i+1,v,SPRUCE_STAIRS,EAST);
				}
				f.put(i-2,h+i+1,2,DARK_OAK_PLANKS);
				if(floor<4 || i<4) f.put(i-2,h+i+2,2,DARK_OAK_FENCE);
			}
		}
		furnish(p,y);
	}

	private static void facade(KingdomLot f,int y) {
		f.box(-5,y+1,5,5,y+4,5,TUFF_BRICKS);
		f.box(-5,y+5,5,5,y+9,5,POLISHED_ANDESITE);
		f.box(-5,y+10,5,5,y+15,5,STONE_BRICKS);
		f.box(-5,y+16,5,5,y+25,5,SMOOTH_SANDSTONE);
		for(int i=0;i<3;i++) {
			int h=y+1+i*5;
			f.box(-2,h,5,2,h,5,CHISELED_STONE_BRICKS);
			for(int v=1;v<=3;v++) f.across(0,h+v,5,GLASS_PANE);
			f.put(0,h+4,5,STAINED_GLASS.red());
			f.put(0,h,6,STONE_BRICK_SLAB);
			for(int s:SIDES) {
				f.box(s,h+1,6,s,h+3,6,POLISHED_ANDESITE);
				f.stair(s,h+4,6,STONE_BRICK_STAIRS,NORTH);
			}
		}
		for(int s:SIDES) {
			int a=s*4;
			f.box(a,y,6,a,y+14,6,STONE_BRICKS);
			f.box(a,y,7,a,y+7,7,TUFF_BRICKS);
			f.box(a,y,8,a,y+3,8,POLISHED_TUFF);
			f.stair(a,y+4,8,TUFF_BRICK_STAIRS,NORTH);
			f.stair(a,y+8,7,STONE_BRICK_STAIRS,NORTH);
			f.put(a,y+9,6,CHISELED_STONE_BRICKS);
			f.corbel(a,y+13,7,STONE_BRICK_STAIRS,NORTH);
			f.put(a,y+14,7,CHISELED_STONE_BRICKS);
			f.box(5*s,y+16,5,5*s,y+25,5,STRIPPED_DARK_OAK_WOOD);
			for(int h=y+16;h<=y+21;h+=5) {
				f.box(a,h,6,a,h+4,6,STRIPPED_DARK_OAK_WOOD);
				f.box(2*s,h,5,2*s,h+4,5,DARK_OAK_PLANKS);
				for(int j=1;j<=3;j++) f.across(s,h+j,5,GLASS_PANE);
				f.shutter(s*2,h+2,6,SPRUCE_TRAPDOOR);
				f.shutter(s*2,h+3,6,SPRUCE_TRAPDOOR);
				f.put(s,h+1,6,SPRUCE_SLAB);
				f.corbel(s,h+4,6,DARK_OAK_STAIRS,NORTH);
			}
			f.put(5*s,y+27,5,CHISELED_STONE_BRICKS);
			f.put(5*s,y+28,5,LANTERN);
		}
		// A double course of red tiles throws rain clear of the stone ribs.
		for(int u=-7;u<=7;u++) {
			f.stair(u,y+15,7,RED_NETHER_BRICK_STAIRS,NORTH);
			if(Math.abs(u)>6) continue;
			f.put(u,y+15,6,DARK_OAK_PLANKS);
			f.stair(u,y+16,6,RED_NETHER_BRICK_STAIRS,NORTH);
			f.corbel(u,y+25,6,DARK_OAK_STAIRS,NORTH);
			f.put(u,y+26,6,STONE_BRICK_SLAB);
			if(Math.abs(u)>5) continue;
			f.put(u,y+16,5,STRIPPED_DARK_OAK_WOOD);
			f.put(u,y+21,5,STRIPPED_DARK_OAK_WOOD);
			f.put(u,y+26,5,STONE_BRICKS);
			if(Math.abs(u)<5) f.put(u,y+27,5,Math.abs(u)==3?STONE_BRICKS:STONE_BRICK_SLAB);
		}
		f.box(0,y+16,5,0,y+25,5,STRIPPED_DARK_OAK_WOOD);
	}

	private static void porch(KingdomLot p,int y) {
		p.box(-2,y+1,5,2,y+1,8,POLISHED_ANDESITE);
		p.box(-1,y+2,5,1,y+4,7,AIR);
		for(int u=-2;u<=2;u++) {
			p.stair(u,y+1,9,STONE_BRICK_STAIRS,NORTH);
			p.put(u,y+5,8,DARK_OAK_PLANKS);
		}
		for(int s:SIDES) {
			p.box(2*s,y+2,8,2*s,y+4,8,STRIPPED_DARK_OAK_WOOD);
			p.corbel(s,y+4,8,DARK_OAK_STAIRS,s<0?WEST:EAST);
			for(int i=1;i<=3;i++) for(int z=6;z<=9;z++)
				p.stair(s*i,y+8-i,z,RED_NETHER_BRICK_STAIRS,s<0?EAST:WEST);
		}
		p.box(-1,y+6,8,1,y+6,8,BRICKS);
		p.put(0,y+7,8,SHROOMLIGHT);
		p.box(0,y+8,6,0,y+8,9,RED_NETHER_BRICKS);
		p.box(0,y+2,2,0,y+2,8,CARPET.red());
	}

	// A lower cross-gable holds the incoming post. The projecting shelves are bird landings.
	private static void sortRoom(KingdomLot p,int y) {
		p.box(5,y,-4,10,y+1,4,TUFF_BRICKS);
		p.box(5,y+2,-3,9,y+7,3,AIR);
		p.box(5,y+2,-3,5,y+6,3,BRICKS);
		p.box(5,y+2,-1,5,y+4,1,AIR);
		p.box(6,y+1,-3,9,y+1,3,DARK_OAK_PLANKS);
		p.box(10,y+2,-4,10,y+5,4,BRICKS);
		for(int s:SIDES) {
			p.box(6,y+2,4*s,9,y+5,4*s,SMOOTH_SANDSTONE);
			for(int u=6;u<=10;u+=4) p.box(u,y+2,4*s,u,y+5,4*s,STRIPPED_DARK_OAK_WOOD);
			for(int u=7;u<=9;u++) {
				for(int j=3;j<=4;j++) p.across(u,y+j,s*4,GLASS_PANE);
				p.put(u,y+2,s*5,SPRUCE_SLAB);
			}
			for(int i=1;i<=5;i++) {
				int h=y+11-i;
				for(int x=6;x<=11;x++) {
					p.stair(x,h,s*i,x==11?DARK_OAK_STAIRS:RED_NETHER_BRICK_STAIRS,s<0?SOUTH:NORTH);
					if(i<5) p.put(x,h-1,s*i,DARK_OAK_PLANKS);
				}
				if(i<=3) p.box(10,y+6,i*s,10,h-2,i*s,SMOOTH_SANDSTONE);
			}
			p.box(10,y+2,s*3,10,y+6,s*3,DARK_OAK_PLANKS);
			p.put(10,y+7,s,STRIPPED_DARK_OAK_WOOD);
		}
		p.box(10,y+6,0,10,y+10,0,STRIPPED_DARK_OAK_WOOD);
		p.box(6,y+11,0,11,y+11,0,RED_NETHER_BRICKS);
		p.box(10,y+5,-4,10,y+5,4,STRIPPED_DARK_OAK_WOOD);
		p.box(6,y+5,0,10,y+5,0,STRIPPED_DARK_OAK_WOOD);
		p.hanging(7,y+4,0);
		for(int z=-2;z<=2;z+=2) {
			p.put(10,y+3,z,DARK_OAK_PLANKS);
			p.put(10,y+4,z,AIR);
			p.put(11,y+3,z,SPRUCE_TRAPDOOR);
			p.put(9,y+2,z,HAY_BLOCK);
		}
		p.workstation(7,y+2,-3,CARTOGRAPHY_TABLE);
		p.workstation(8,y+2,-3,BARREL);
		p.put(8,y+3,-3,POTTED_FERN);
		p.put(6,y+2,3,HAY_BLOCK);
		p.put(7,y+2,3,COMPOSTER);
		p.put(6,y+3,3,HAY_BLOCK);
	}

	// The corner loft rises behind the deck. Narrow slots beneath the cap let the birds out.
	private static void spire(KingdomLot t,int y) {
		for(int i=0;i<4;i++) {
			var f=t.at(0,0,i);
			f.box(-1,y,2,1,y+9,2,TUFF_BRICKS);
			f.box(-1,y+10,2,1,y+23,2,STONE_BRICKS);
			f.box(-1,y+24,2,1,y+29,2,BRICKS);
			f.box(2,y,2,2,y+23,2,POLISHED_ANDESITE);
			f.box(2,y+24,2,2,y+30,2,STRIPPED_DARK_OAK_WOOD);
			for(int h=5;h<=20;h+=5) {
				f.put(0,y+h,2,CHISELED_STONE_BRICKS);
				f.box(0,y+h+1,2,0,y+h+3,2,STAINED_GLASS.red());
				f.put(0,y+h,3,STONE_BRICK_SLAB);
			}
			f.box(-2,y+24,2,2,y+24,2,DARK_OAK_PLANKS);
			f.box(-2,y+27,2,2,y+27,2,DARK_OAK_PLANKS);
			f.box(-2,y+30,2,2,y+30,2,DARK_OAK_PLANKS);
			for(int h:new int[]{26,29}) for(int s:SIDES) {
				f.put(s,y+h,2,AIR);
				f.put(s,y+h-1,3,SPRUCE_TRAPDOOR);
			}
			for(int r=3;r>=1;r--) {
				int h=y+31+2*(3-r);
				for(int u=-r;u<=r;u++) {
					f.stair(u,h,r,RED_NETHER_BRICK_STAIRS,NORTH);
					if(Math.abs(u)<r) f.put(u,h+1,r-1,RED_NETHER_BRICKS);
				}
			}
		}
		t.box(-1,y,-1,1,y+24,1,STONE_BRICKS);
		t.box(-1,y+25,-1,1,y+30,1,AIR);
		t.put(0,y+25,0,HAY_BLOCK);
		t.put(0,y+30,0,SHROOMLIGHT);
		t.box(0,y+37,0,0,y+40,0,DARK_OAK_FENCE);
		t.put(0,y+41,0,GOLD_BLOCK);
		t.box(1,y+39,0,3,y+40,0,WOOL.red());
		t.box(4,y+38,0,5,y+39,0,WOOL.red());
		t.put(6,y+39,0,WOOL.white());
	}

	private static void furnish(KingdomLot p,int y) {
		p.box(-4,y+2,-1,-4,y+3,1,BOOKSHELF);
		p.put(-3,y+2,0,LECTERN);
		p.put(-4,y+4,0,POTTED_FERN);
		p.box(0,y+7,4,3,y+7,4,SPRUCE_PLANKS);
		p.put(0,y+8,4,LANTERN);
		p.put(3,y+8,4,POTTED_POPPY);
		p.stair(1,y+7,2,DARK_OAK_STAIRS,NORTH);
		p.workstation(4,y+7,-1,FLETCHING_TABLE);
		p.box(-1,y+12,-4,1,y+13,-4,BOOKSHELF);
		p.workstation(0,y+12,-3,CARTOGRAPHY_TABLE);
		p.put(-1,y+14,-4,LANTERN);
		p.workstation(-4,y+17,-1,LOOM);
		p.box(-4,y+17,0,-4,y+17,1,WOOL.red());
		p.put(-4,y+18,1,WOOL.white());
		p.workstation(0,y+22,4,BARREL);
		p.put(1,y+22,4,HAY_BLOCK);
		p.put(0,y+23,4,LANTERN);
	}
}
