package com.powers.realm.worldgen;

import net.minecraft.core.Direction;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBWEB;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.NOTE_BLOCK;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The net makers' watch. The loft's hauling jib reaches over the old landing. */
final class TarnWatch {
	private static final int[] FLOORS={0,6,11,17,22};
	private static final int[] SIDES={-1,1};

	private TarnWatch() {}

	static void build(KingdomCanvas c,int x,int y,int z) {
		if(!c.near(x-12,z-12,x+10,z+10)) return;
		var p=new KingdomLot(c,x,z,0);
		p.box(-5,y,-5,5,y,5,STONE_BRICKS);
		for(int h:FLOORS) {
			p.box(-4,y+h,-4,4,y+h,4,h==22?POLISHED_ANDESITE:SPRUCE_PLANKS);
			for(int i=-2;i<=2;i++) {
				p.put(i,y+h,0,STRIPPED_DARK_OAK_WOOD);
				p.put(0,y+h,i,STRIPPED_DARK_OAK_WOOD);
			}
		}
		for(int turn=0;turn<4;turn++) face(p.at(0,0,turn),y);
		porch(p.at(0,0,2),y);
		netLoft(p,y);
		light(p.at(5,4,0),y+22);
		rooms(p,y);
		for(int flight=0;flight<4;flight++)
			flight(p.at(0,0,-flight),y+FLOORS[flight],y+FLOORS[flight+1]);
	}

	private static void face(KingdomLot p,int y) {
		p.box(-5,y+1,5,5,y+4,5,TUFF_BRICKS);
		p.box(-5,y+5,5,5,y+10,5,STONE_BRICKS);
		p.box(-5,y+11,5,5,y+17,5,CALCITE);
		for(int h:FLOORS)
			p.box(-5,y+h,5,5,y+h,5,h<11?POLISHED_ANDESITE:STRIPPED_DARK_OAK_WOOD);
		for(int i=-5;i<=5;i+=2) {
			p.put(i,y+1,5,POLISHED_TUFF);
			p.corbel(i,y+10,6,STONE_BRICK_STAIRS,Direction.NORTH);
			p.corbel(i,y+21,6,DARK_OAK_STAIRS,Direction.NORTH);
		}
		for(int s:SIDES) {
			int a=s*4;
			p.box(a,y+1,6,a,y+7,6,TUFF_BRICKS);
			p.box(a,y+1,7,a,y+3,7,POLISHED_TUFF);
			p.stair(a,y+4,7,TUFF_BRICK_STAIRS,Direction.NORTH);
			p.put(a,y+5,6,CHISELED_STONE_BRICKS);
			p.stair(a,y+8,6,STONE_BRICK_STAIRS,Direction.NORTH);
			p.box(s*5,y+11,5,s*5,y+21,5,DARK_OAK_LOG);
			p.box(s*2,y+11,5,s*2,y+21,5,STRIPPED_DARK_OAK_WOOD);
			p.box(a,y+12,5,a,y+16,5,STRIPPED_DARK_OAK_WOOD);
			p.box(a,y+18,5,a,y+21,5,STRIPPED_DARK_OAK_WOOD);
			p.corbel(s,y+21,5,DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			for(int h:new int[]{2,7,13}) {
				p.box(s*3,y+h,5,s*3,y+h+2,5,AIR);
				for(int k=0;k<3;k++) p.across(s*3,y+h+k,5,h==2?IRON_BARS:GLASS_PANE);
			}
			p.shutter(s*2,y+14,6,SPRUCE_TRAPDOOR);
			p.shutter(s*2,y+15,6,SPRUCE_TRAPDOOR);
			p.put(s*5,y+23,6,CHISELED_STONE_BRICKS);
			p.put(s*5,y+24,6,LANTERN);
		}
		for(int i=-1;i<=1;i++) {
			for(int h=13;h<=15;h++) p.across(i,y+h,5,GLASS_PANE);
			p.topSlab(i,y+12,6,DARK_OAK_SLAB);
			p.stair(i,y+16,6,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		for(int i=-6;i<=6;i++) {
			p.stair(i,y+11,6,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			p.topSlab(i,y+17,6,DARK_OAK_SLAB);
			p.put(i,y+22,6,RED_NETHER_BRICKS);
			p.stair(i,y+22,7,RED_NETHER_BRICK_STAIRS,Direction.NORTH);
			if(Math.abs(i)<5) {
				p.across(i,y+18,5,DARK_OAK_FENCE);
				p.across(i,y+23,6,DARK_OAK_FENCE);
			}
		}
	}

	// The landing turns around the edge of each floor. Leave the centre free
	// to walk through, including the full five-block signal square above.
	private static void flight(KingdomLot p,int low,int high) {
		for(int i=0;i<high-low;i++) {
			int x=i-3,step=low+i+1;
			p.box(x,step+1,4,x,high+1,4,AIR);
			p.stair(x,step,4,DARK_OAK_STAIRS,Direction.EAST);
			p.corbel(x,step-1,4,SPRUCE_STAIRS,Direction.WEST);
		}
		p.box(3,low+1,4,3,high-1,4,STRIPPED_SPRUCE_WOOD);
		p.put(3,high,4,STRIPPED_DARK_OAK_WOOD);
		p.put(3,high+1,3,LANTERN);
	}

	private static void porch(KingdomLot p,int y) {
		p.box(-1,y+1,5,1,y+4,5,AIR);
		p.box(-2,y,6,2,y,10,ANDESITE);
		p.box(-1,y,5,1,y,10,POLISHED_ANDESITE);
		for(int s:SIDES) {
			p.box(s*2,y+1,6,s*2,y+5,6,DARK_OAK_LOG);
			p.box(s*2,y+1,9,s*2,y+4,9,DARK_OAK_LOG);
			p.put(s*2,y+1,9,STONE_BRICKS);
			p.corbel(s,y+4,9,DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			for(int i=1;i<=3;i++) for(int z=6;z<=10;z++) {
				p.stair(s*i,y+7-i,z,RED_NETHER_BRICK_STAIRS,s>0?Direction.WEST:Direction.EAST);
				if(i<3) p.put(s*i,y+6-i,z,STRIPPED_SPRUCE_WOOD);
			}
		}
		p.box(0,y+7,6,0,y+7,10,RED_NETHER_BRICKS);
		p.box(0,y+6,6,0,y+6,10,DARK_OAK_LOG);
		p.put(0,y+5,9,IRON_CHAIN);
		p.hanging(0,y+4,9);
	}

	private static void netLoft(KingdomLot p,int y) {
		p.box(-11,y,-5,-6,y,7,SPRUCE_PLANKS);
		p.box(-11,y+6,-5,-6,y+6,5,DARK_OAK_PLANKS);
		p.box(-5,y+7,-1,-5,y+10,1,AIR);
		for(int x:new int[]{-11,-7}) for(int z:new int[]{-5,0,5}) {
			p.box(x,y-3,z,x,y+1,z,TUFF_BRICKS);
			p.box(x,y+2,z,x,y+10,z,STRIPPED_DARK_OAK_WOOD);
		}
		for(int z=-6;z<=6;z++) {
			p.put(-9,y+13,z,RED_NETHER_BRICKS);
			p.put(-9,y+12,z,STRIPPED_DARK_OAK_WOOD);
			for(int s:SIDES) for(int i=1;i<=3;i++) {
				p.stair(-9+s*i,y+13-i,z,RED_NETHER_BRICK_STAIRS,s>0?Direction.WEST:Direction.EAST);
				if(i<3) p.put(-9+s*i,y+12-i,z,SPRUCE_PLANKS);
			}
			if(Math.abs(z)<5 && z!=0) p.at(-11,z,1).across(0,y+7,0,DARK_OAK_FENCE);
		}
		for(int s:SIDES) {
			p.box(-11,y+10,s*5,-7,y+10,s*5,DARK_OAK_LOG);
			p.box(-10,y+11,s*5,-8,y+11,s*5,STRIPPED_SPRUCE_WOOD);
			p.box(-10,y+7,s*5,-8,y+7,s*5,SPRUCE_PLANKS);
		}
		p.workstation(-10,y+7,-4,LOOM);
		p.workstation(-9,y+7,-4,CRAFTING_TABLE);
		p.put(-9,y+8,-4,LANTERN);
		p.box(-10,y+10,2,-7,y+10,2,STRIPPED_SPRUCE_WOOD);
		p.box(-10,y+9,2,-7,y+9,2,COBWEB);
		p.box(-10,y+8,2,-9,y+8,2,COBWEB);
		p.put(-10,y+7,3,WOOL.white());
		p.box(-9,y+10,5,-9,y+10,10,DARK_OAK_LOG);
		p.box(-9,y+4,10,-9,y+9,10,IRON_CHAIN);
		p.put(-9,y+3,10,BARREL);
		p.box(-10,y+1,-4,-10,y+2,-2,BARREL);
		p.put(-9,y+1,-4,CAULDRON);
		p.hanging(-9,y+5,2);
	}

	// A hood over the navigation light on the lake side. The crown
	// stands away from the open deck so it cannot mask the inland signal.
	private static void light(KingdomLot p,int y) {
		p.box(-2,y,0,2,y,3,DARK_OAK_PLANKS);
		for(int x=-2;x<=2;x++) {
			p.corbel(x,y-1,3,DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,y+1,3,STRIPPED_SPRUCE_WOOD);
		}
		for(int s:SIDES) {
			p.box(s*2,y+1,-2,s*2,y+5,-2,DARK_OAK_LOG);
			p.box(s*2,y+1,2,s*2,y+5,2,DARK_OAK_LOG);
			p.box(-2,y+5,s*2,2,y+5,s*2,STRIPPED_DARK_OAK_WOOD);
			p.box(s*2,y+5,-1,s*2,y+5,1,STRIPPED_DARK_OAK_WOOD);
			p.corbel(s,y+4,2,DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
		}
		p.box(2,y+1,-1,2,y+1,1,SPRUCE_PLANKS);
		for(int i=3;i>0;i--) {
			int h=y+9-i;
			for(int j=-i;j<=i;j++) for(int s:SIDES) {
				p.stair(j,h,s*i,RED_NETHER_BRICK_STAIRS,s>0?Direction.NORTH:Direction.SOUTH);
				p.stair(s*i,h,j,RED_NETHER_BRICK_STAIRS,s>0?Direction.WEST:Direction.EAST);
			}
			p.box(1-i,h,1-i,i-1,h,i-1,DARK_OAK_PLANKS);
		}
		p.put(0,y+9,0,RED_NETHER_BRICKS);
		p.box(0,y+10,0,0,y+14,0,DARK_OAK_FENCE);
		p.put(0,y+15,0,GOLD_BLOCK);
		p.box(1,y+12,0,2,y+14,0,WOOL.red());
		p.box(3,y+12,1,3,y+14,1,WOOL.white());
		p.box(4,y+11,1,5,y+13,1,WOOL.red());
		p.put(5,y+12,1,AIR);
		p.put(0,y+5,0,IRON_CHAIN);
		p.put(0,y+4,0,CHISELED_STONE_BRICKS);
		p.box(0,y+2,0,0,y+3,0,OCHRE_FROGLIGHT);
		p.put(0,y+1,0,CHISELED_STONE_BRICKS);
	}

	private static void rooms(KingdomLot p,int y) {
		p.workstation(-2,y+1,-2,SMOKER);
		p.put(-1,y+1,-2,CAULDRON);
		p.workstation(0,y+1,-2,CRAFTING_TABLE);
		p.put(0,y+2,-2,LANTERN);
		p.box(2,y+1,-2,2,y+2,-1,BARREL);
		p.put(-2,y+7,2,BARREL);
		p.put(-1,y+7,2,LOOM);
		p.box(-2,y+12,2,0,y+14,2,BOOKSHELF);
		p.workstation(2,y+12,0,CARTOGRAPHY_TABLE);
		p.put(2,y+13,0,LANTERN);
		p.put(-2,y+18,0,NOTE_BLOCK);
		p.box(0,y+20,0,0,y+21,0,IRON_CHAIN);
		p.hanging(0,y+19,0);
	}
}
