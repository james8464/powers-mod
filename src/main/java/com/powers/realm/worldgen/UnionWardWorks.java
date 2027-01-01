package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionWardTimber.AMBER;
import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOARD;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.BRICK;
import static com.powers.realm.worldgen.UnionWardTimber.CHALK;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.GLASS;
import static com.powers.realm.worldgen.UnionWardTimber.HONEY;
import static com.powers.realm.worldgen.UnionWardTimber.LIME;
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.RED;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static com.powers.realm.worldgen.UnionWardTimber.bed;
import static com.powers.realm.worldgen.UnionWardTimber.chimney;
import static com.powers.realm.worldgen.UnionWardTimber.door;
import static com.powers.realm.worldgen.UnionWardTimber.gable;
import static com.powers.realm.worldgen.UnionWardTimber.roof;
import static com.powers.realm.worldgen.UnionWardTimber.window;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The old bloomery and the wheelwright share a delivery lane. No open fire on either workshop floor. */
final class UnionWardWorks {
	private UnionWardWorks() {}

	static void smith(KingdomLot p) {
		int[] slope={16,15,13,12,10,9,8};
		p.box(-10,0,-9,8,0,6,SILL);
		p.box(-9,0,-8,-1,0,5,Blocks.SPRUCE_PLANKS);
		p.box(1,0,-6,7,0,6,Blocks.POLISHED_ANDESITE);
		p.box(2,0,0,5,0,7,BRICK);
		for (int z:new int[]{-9,6}) {
			p.box(-10,1,z,0,3,z,CUT);
			p.box(-10,4,z,0,6,z,OAK);
			gable(p.at(-5,z,0),7,slope,UnionWardEaves.APRICOT);
			for (int x:new int[]{-10,-6,-4,0}) p.box(x,1,z,x,7,z,POST);
			p.box(-8,11,z,-2,11,z,BEAM);
			p.box(-5,8,z,-5,10,z,BRICK);
			p.box(-6,13,z,-4,13,z,RED);
			for (int s:BOTH) {
				p.box(-5+3*s,8,z,-5+3*s,11,z,POST);
				p.box(-5+s,8,z,-5+s,10,z,Blocks.STAINED_GLASS.orange());
			}
		}
		for (int x:new int[]{-10,0}) {
			p.box(x,1,-8,x,2,5,SILL);
			p.box(x,3,-8,x,6,5,LIME);
			p.box(x,6,-8,x,7,5,BEAM);
			for (int z:new int[]{-6,-2,2}) p.box(x,1,z,x,6,z,POST);
		}
		window(p.at(-10,-5,1),0,2,GLASS);
		window(p.at(-10,1,1),0,2,AMBER);
		window(p.at(-9,6,0),0,3,AMBER);
		window(p.at(-2,-9,2),0,2,GLASS);
		p.box(-9,1,7,-7,1,7,BEAM);
		p.put(-7,2,7,Blocks.FLOWER_POT);
		p.put(-9,2,7,Blocks.LANTERN);
		p.box(0,1,-1,0,4,1,Blocks.AIR);
		door(p,-3,6,Blocks.SPRUCE_DOOR,false);
		p.box(-2,1,6,-2,5,6,BEAM);
		p.box(-4,4,7,-2,4,7,BEAM);
		p.hanging(-3,3,7);
		p.box(-5,7,7,-5,11,7,BEAM);
		p.put(-5,9,8,COPPER);
		p.put(-5,10,8,Blocks.IRON_CHAIN);
		p.put(-5,11,8,BEAM);
		roof(p.at(-5,0,0),slope,-11,8,Blocks.DEEPSLATE_TILE_STAIRS,Blocks.DEEPSLATE_TILES);
		UnionWardEaves.clerestory(p.at(-5,-2,0),16,5,Blocks.STAINED_GLASS.orange(),Blocks.DEEPSLATE_BRICK_STAIRS);
		UnionWardEaves.cross(p.at(-5,-9,2),8,RED);
		for (int z:new int[]{-6,-2,2,5}) UnionWardEaves.brace(p.at(-10,z,1),4);
		for (int z:new int[]{-6,2}) {
			var glass=p.at(-10,z,1);
			glass.box(-2,8,0,2,10,0,BEAM);
			glass.box(-1,9,0,1,9,0,Blocks.STAINED_GLASS.orange());
			glass.box(-1,9,-1,1,9,-1,Blocks.SHROOMLIGHT);
			glass.box(-2,8,1,2,8,1,LIP);
			for (int x=-2;x<=2;x++) glass.stair(x,10,1,Blocks.DEEPSLATE_TILE_STAIRS,NORTH);
		}
		p.box(-9,6,0,-1,6,0,BEAM);
		p.put(-4,5,0,Blocks.IRON_CHAIN);
		p.hanging(-4,4,0);
		p.box(-9,1,-3,-5,4,-3,LIME);
		p.box(-2,1,-3,-1,4,-3,POST);
		p.box(-9,5,-3,-1,5,-3,BEAM);
		bed(p,-8,1,-6,Blocks.BED.orange());
		p.put(-7,1,-7,OAK);
		p.put(-7,2,-7,Blocks.LANTERN);
		p.put(-2,1,-6,Blocks.BARREL);
		p.box(-9,1,-1,-8,1,3,BOARD);
		p.workstation(-8,1,2,Blocks.GRINDSTONE);
		p.put(-8,1,0,Blocks.CRAFTING_TABLE);
		p.box(-6,1,-2,-5,1,1,Blocks.CARPET.red());
		hearth(p);
	}

	private static void hearth(KingdomLot p) {
		p.box(1,1,-9,8,3,-7,SILL);
		p.box(1,4,-9,8,6,-8,BRICK);
		p.box(1,1,-6,5,5,-4,Blocks.STONE_BRICKS);
		p.box(1,6,-6,5,8,-4,BRICK);
		p.box(2,9,-6,4,12,-4,BRICK);
		p.box(2,2,-4,4,3,-4,Blocks.SHROOMLIGHT);
		for (int x=2;x<=4;x++) {
			p.workstation(x,1,-4,x==3?Blocks.BLAST_FURNACE:Blocks.FURNACE);
			if (x!=3) p.shutter(x,2,-3,Blocks.IRON_TRAPDOOR);
		}
		p.box(1,4,-3,5,4,-3,BEAM);
		p.box(1,5,-3,5,5,-3,Blocks.STONE_BRICK_SLAB);
		p.corbel(1,3,-3,Blocks.STONE_BRICK_STAIRS,NORTH);
		p.corbel(5,3,-3,Blocks.STONE_BRICK_STAIRS,NORTH);
		for (int z:new int[]{-7,-1,6}) {
			p.box(8,1,z,8,6,z,POST);
			p.put(8,1,z,CUT);
			p.box(1,6,z,8,6,z,BEAM);
			p.corbel(7,5,z,STEP,EAST);
			p.put(8,5,z,COPPER);
		}
		p.box(1,1,6,1,6,6,POST);
		p.box(1,6,7,8,6,7,BEAM);
		p.put(6,5,7,Blocks.IRON_CHAIN);
		p.hanging(6,4,7);
		p.hanging(6,5,-1);
		for (int x=1;x<=9;x++) {
			int h=9-(x-1)/3;
			for (int z=-10;z<=8;z++) {
				p.put(x,h,z,BEAM);
				if (x%3==1) p.stair(x,h+1,z,z==8?TRIM:Blocks.BRICK_STAIRS,WEST);
				else p.put(x,h+1,z,z==8?LIP:Blocks.BRICK_SLAB);
			}
		}
		chimney(p,3,-5,22);
		p.box(2,12,-5,2,17,-5,SILL);
		p.put(2,18,-5,Blocks.STONE_BRICK_SLAB);
		p.box(3,12,-4,3,14,-4,CUT);
		p.put(3,15,-4,COPPER);
		p.box(1,1,1,1,1,4,BOARD);
		p.put(1,1,2,Blocks.SMITHING_TABLE);
		p.put(1,2,3,Blocks.FLOWER_POT);
		p.put(4,1,3,Blocks.OAK_LOG);
		p.put(4,2,3,Blocks.ANVIL);
		p.put(6,1,0,Blocks.WATER_CAULDRON);
		p.put(6,1,-4,Blocks.BARREL);
		p.put(6,2,-4,Blocks.LANTERN);
		p.box(6,1,8,7,1,9,Blocks.TUFF);
		p.put(7,2,9,Blocks.RAW_IRON_BLOCK);
		p.box(-9,1,-11,-6,2,-10,Blocks.OAK_WOOD);
		p.put(-8,3,-11,Blocks.LANTERN);
	}

	static void wheelwright(KingdomLot p) {
		int[] rise={17,16,14,12,10,9};
		p.box(-8,0,-9,7,0,7,Blocks.COARSE_DIRT);
		p.box(-3,0,-8,7,0,7,BOARD);
		p.box(-2,0,-6,-1,0,7,BEAM);
		for (int z:new int[]{-8,7}) {
			p.box(-2,1,z,6,1,z,SILL);
			p.box(-2,2,z,6,7,z,OAK);
			gable(p.at(2,z,0),8,rise,HONEY);
			for (int s:BOTH) {
				p.box(2+s*3,9,z,2+s*3,11,z,BEAM);
				p.box(2+s,13,z,2+s,13,z,UnionWardEaves.GOLD);
			}
			p.box(-2,1,z,-2,8,z,POST);
			p.box(6,1,z,6,8,z,POST);
			p.box(0,12,z,4,12,z,BEAM);
			p.box(1,14,z,3,14,z,HONEY);
			p.put(2,14,z,Blocks.OCHRE_FROGLIGHT);
		}
		for (int x:new int[]{-2,6}) {
			p.box(x,1,-7,x,1,6,CUT);
			p.box(x,2,-7,x,7,6,LIME);
			for (int z:new int[]{-5,0,5}) p.box(x,1,z,x,7,z,POST);
			p.box(x,7,-7,x,8,6,BEAM);
		}
		window(p.at(6,4,3),0,3,GLASS);
		window(p.at(6,-2,3),0,2,AMBER);
		window(p.at(4,-8,2),0,3,GLASS);
		window(p.at(1,7,0),7,3,GLASS);
		p.box(-2,1,1,-2,4,4,Blocks.AIR);
		p.box(-1,1,7,0,4,7,Blocks.AIR);
		p.box(-1,5,7,1,5,7,BEAM);
		p.box(1,1,7,1,5,7,POST);
		p.box(-1,5,8,1,5,8,BEAM);
		p.hanging(-1,4,8);
		roof(p.at(2,0,0),rise,-10,9,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),Blocks.CUT_COPPER.waxed().exposed());
		UnionWardEaves.dormer(p.at(6,-1,3),9,HONEY,STEP,true);
		UnionWardEaves.dormer(p.at(-2,3,1),10,CHALK,STEP,false);
		// The long horn can raise a complete wheel into the loft.
		var hoist=p.at(2,-8,2);
		hoist.box(-1,9,0,1,11,0,Blocks.SPRUCE_PLANKS);
		hoist.box(0,12,1,0,12,5,POST);
		hoist.box(-2,8,1,2,8,2,BEAM);
		hoist.box(0,8,5,0,11,5,Blocks.IRON_CHAIN);
		hoist.put(0,12,5,COPPER);
		hoist.hanging(0,7,5);
		for (int s:BOTH) {
			hoist.box(2*s,8,1,2*s,11,1,POST);
			hoist.corbel(2*s,7,1,STEP,NORTH);
			hoist.shutter(s,10,1,Blocks.SPRUCE_TRAPDOOR);
		}
		// The master wheel hangs from four pins in the front of the hayloft.
		for (int dx=-2;dx<=2;dx++) for (int dy=-2;dy<=2;dy++) {
			int r=dx*dx+dy*dy;
			if (r==4 || r==5) p.put(4+dx,4+dy,8,BEAM);
			else if (r<4 && dy==0) p.across(4+dx,4,8,Blocks.OAK_FENCE);
			else if (r<4 && dx==0) p.put(4,4+dy,8,Blocks.OAK_FENCE);
		}
		p.put(4,4,8,COPPER);
		p.shutter(4,4,9,Blocks.SPRUCE_TRAPDOOR);
		p.box(-1,1,-3,1,4,-3,BOARD);
		p.box(4,1,-3,5,4,-3,Blocks.BOOKSHELF);
		p.box(-1,5,-3,5,5,-3,BEAM);
		bed(p,0,1,-5,Blocks.BED.yellow());
		p.put(1,1,-6,BOARD);
		p.put(1,2,-6,Blocks.LANTERN);
		p.put(4,1,-6,Blocks.BARREL);
		p.put(4,1,0,Blocks.STONECUTTER);
		p.box(2,1,2,3,1,4,OAK);
		p.put(2,2,3,Blocks.FLOWER_POT);
		p.put(3,1,4,Blocks.CRAFTING_TABLE);
		p.box(-1,7,1,5,7,1,POST);
		p.box(1,5,1,1,6,1,Blocks.IRON_CHAIN);
		p.hanging(1,4,1);
		for (int z:new int[]{-8,-2,6}) {
			p.box(-8,1,z,-8,5,z,POST);
			p.put(-8,1,z,CUT);
			p.box(-8,5,z,-3,5,z,BEAM);
			p.corbel(-7,4,z,STEP,WEST);
			p.hanging(-5,4,z);
		}
		for (int x=-9;x<=-3;x++) for (int z=-9;z<=7;z++) {
			int y=6+(x+9)/3;
			p.put(x,y,z,BEAM);
			if (x%3==0) p.stair(x,y+1,z,TRIM,EAST);
			else p.put(x,y+1,z,SLAB);
		}
		p.box(-7,1,-8,-4,1,-5,Blocks.OAK_WOOD);
		p.box(-7,2,-8,-6,2,-5,Blocks.OAK_LOG);
		p.put(-6,3,-8,Blocks.LANTERN);
		p.box(-6,1,0,-5,1,4,BEAM);
		p.put(-5,1,3,Blocks.CRAFTING_TABLE);
		p.workstation(-6,2,1,Blocks.GRINDSTONE);
		p.put(-5,2,4,Blocks.LANTERN);
		p.put(-4,1,7,Blocks.OAK_LOG);
		p.box(-1,1,-12,3,1,-10,Blocks.SPRUCE_WOOD);
		p.box(0,2,-12,2,2,-11,Blocks.OAK_WOOD);
		p.put(4,1,-10,Blocks.BARREL);
		p.put(4,2,-10,Blocks.LANTERN);
	}
}
