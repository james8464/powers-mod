package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CinderYard.ASH;
import static com.powers.realm.worldgen.CinderYard.BOTH;
import static com.powers.realm.worldgen.CinderYard.BREAK;
import static com.powers.realm.worldgen.CinderYard.INK;
import static com.powers.realm.worldgen.CinderYard.LEAD;
import static com.powers.realm.worldgen.CinderYard.PALE;
import static com.powers.realm.worldgen.CinderYard.POST;
import static com.powers.realm.worldgen.CinderYard.RUBY;
import static com.powers.realm.worldgen.CinderYard.RUST;
import static com.powers.realm.worldgen.CinderYard.SHOE;
import static com.powers.realm.worldgen.CinderYard.SLATE;
import static com.powers.realm.worldgen.CinderYard.SPAR;
import static com.powers.realm.worldgen.CinderYard.STUD;
import static com.powers.realm.worldgen.CinderYard.soul;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The loaders camp behind one intact length of the gate's retaining wall. */
final class CinderCamp {
	private static final Block OLD=Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
	private static final Block BLUE=Blocks.WOOL.cyan(), HEM=Blocks.WOOL.gray();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered();

	private CinderCamp() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-51,38,-24,56)) smith(c);
		if (c.near(32,17,52,37)) mill(c);
		if (c.near(13,32,38,40)) wall(c);
		if (c.near(15,38,34,54)) refuge(new KingdomLot(c,25,45,1));
		if (c.near(-9,53,-5,59)) approach(new KingdomLot(c,-7,56,3),false);
		if (c.near(5,47,9,51)) approach(new KingdomLot(c,7,49,1),true);
	}

	// One of the meridian lamps is still upright. Its mate is snapped
	// at the first brass collar and the lantern lies in the gutter.
	private static void approach(KingdomLot p,boolean broken) {
		p.box(-1,0,-1,1,0,1,INK);
		p.put(0,1,0,SHOE);
		p.put(0,2,0,RUST);
		for (int s:BOTH) p.stair(s,1,0,Blocks.POLISHED_BLACKSTONE_STAIRS,s<0?EAST:WEST);
		if (broken) {
			p.put(0,3,0,Blocks.RED_NETHER_BRICK_SLAB);
			p.put(-1,1,1,OLD);
			p.put(-1,2,1,Blocks.SOUL_LANTERN);
			p.put(-2,1,1,Blocks.BLACKSTONE_SLAB);
			p.put(1,1,-1,Blocks.DEEPSLATE_TILE_WALL);
		} else {
			p.box(0,3,0,0,5,0,Blocks.NETHER_BRICK_FENCE);
			p.box(0,6,0,0,6,2,RUBY);
			p.put(0,7,0,STUD);
			p.corbel(0,5,1,Blocks.NETHER_BRICK_STAIRS,NORTH);
			p.put(0,5,2,Blocks.IRON_CHAIN);
			soul(p.c,-5,4,56);
		}
	}

	private static void smith(KingdomCanvas c) {
		var p=new KingdomLot(c,-42,46,0);
		p.box(-7,0,-6,7,0,6,Blocks.STONE_BRICKS);
		p.box(-4,0,-4,5,0,4,Blocks.POLISHED_ANDESITE);
		for (int i=-7;i<=7;i++) {
			int h=i< -4?5:i<0?9:i==0?7:i<4?4:2;
			p.box(i,1,-6,i,h,-6,i%4==0?POST:INK);
			p.put(i,2,-6,RUBY);
			if (h>=5) p.put(i,5,-6,PALE);
			if (h>=7) p.put(i,7,-6,SPAR);
		}
		for (int z=-6;z<=6;z++) {
			p.box(-7,1,z,-7,6,z,z%3==0?POST:RUBY);
			p.put(-7,1,z,ASH);
			if (z%3!=0) {
				p.at(-7,0,1).across(z,3,0,Blocks.IRON_BARS);
				p.at(-7,0,1).across(z,4,0,Blocks.IRON_BARS);
			}
			p.box(-7,7,z,-6,7,z,SPAR);
			for (int i=0;i<5;i++) {
				if (z>4-i || z< -5+i/2) continue;
				int x=-8+i;
				p.put(x,6+i,z,BREAK);
				p.stair(x,7+i,z,z==4-i?Blocks.DARK_OAK_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS,EAST);
			}
		}
		// A roof truss spans the surviving bay. Its other half is on the floor.
		for (int z:new int[]{-5,3}) {
			p.box(-2,1,z,-2,8,z,POST);
			p.box(-7,6,z,-2,6,z,SPAR);
			p.box(-6,7,z,-4,7,z,BREAK);
			p.box(-5,8,z,-3,8,z,BREAK);
			p.corbel(-3,5,z,Blocks.SPRUCE_STAIRS,EAST);
			if (z>0) {
				p.box(-4,4,z,-4,5,z,Blocks.IRON_CHAIN);
				p.hanging(-4,3,z);
			}
		}
		p.box(-6,1,-5,-3,4,-3,Blocks.BRICKS);
		p.box(-6,5,-5,-5,12,-4,Blocks.BRICKS);
		p.box(-6,10,-5,-5,10,-4,ASH);
		p.put(-6,13,-4,Blocks.BRICK_WALL);
		p.workstation(-5,1,-3,Blocks.BLAST_FURNACE);
		p.workstation(-4,1,-3,Blocks.FURNACE);
		p.put(-5,2,-4,Blocks.SHROOMLIGHT);
		p.put(-4,2,-4,Blocks.SHROOMLIGHT);
		p.box(-5,2,-3,-4,2,-3,GRATE);
		p.put(-6,1,0,Blocks.SMITHING_TABLE);
		p.put(-6,1,1,Blocks.CRAFTING_TABLE);
		p.put(-5,1,5,Blocks.WATER_CAULDRON);
		p.put(-4,1,5,Blocks.CHIPPED_ANVIL);
		p.box(1,1,-5,3,1,-5,Blocks.BARREL);
		p.put(2,2,-5,Blocks.LANTERN);
		p.put(1,2,-5,Blocks.CHEST);
		p.box(2,1,-1,7,1,-1,SPAR);
		p.box(5,2,-1,8,2,-1,BREAK);
		p.box(6,1,-3,6,1,4,SLATE);
		p.box(7,1,0,9,1,2,ASH);
		p.box(7,2,0,7,2,2,SLATE);
		p.box(10,1,3,11,1,3,Blocks.DEEPSLATE_TILE_SLAB);
		p.put(12,1,2,Blocks.DARK_OAK_SLAB);
		p.put(7,1,-4,OLD);
		p.put(7,2,-4,Blocks.SOUL_LANTERN);
		p.box(2,1,4,2,2,4,POST);
		p.put(2,3,4,Blocks.SPRUCE_SLAB);
	}

	private static void mill(KingdomCanvas c) {
		var p=new KingdomLot(c,43,26,0);
		// The front arch and a half-collapsed return still enclose one room.
		int[] top={2,2,1,4,6,9,11,10,13,12,10,14,14,16,13,9,7};
		for (int i=-8;i<=8;i++) {
			int h=top[i+8];
			p.box(i,1,-7,i,h,-7,i%4==0?INK:RUBY);
			p.put(i,1,-7,ASH);
			if (h>5) p.put(i,5,-7,PALE);
			if (h>9) p.put(i,9,-7,LEAD);
			if (h>11) p.put(i,10,-7,PALE);
		}
		p.box(-7,0,-7,7,0,7,Blocks.CRACKED_STONE_BRICKS);
		p.box(7,1,-6,7,8,6,INK);
		p.box(7,5,-6,7,5,6,PALE);
		p.box(7,9,-6,7,9,6,SPAR);
		for (int i=-5;i<=5;i+=4) {
			p.box(6,1,i,8,7,i,LEAD);
			p.box(6,6,i,8,6,i,RUST);
			p.at(7,i+1,3).across(0,3,0,Blocks.IRON_BARS);
			p.at(7,i+1,3).across(0,4,0,Blocks.IRON_BARS);
		}
		for (int s:BOTH) {
			p.box(2*s,1,6,4*s,6,7,INK);
			p.box(2*s,5,6,4*s,5,7,PALE);
			p.box(3*s,1,8,3*s,4,8,RUBY);
			p.put(3*s,5,8,STUD);
			p.box(2*s,7,6,3*s,7,7,RUBY);
			p.corbel(2*s,7,8,Blocks.RED_NETHER_BRICK_STAIRS,s<0?WEST:EAST);
			p.corbel(s,6,7,Blocks.QUARTZ_STAIRS,s<0?WEST:EAST);
		}
		p.box(-2,8,6,2,8,7,PALE);
		p.box(-1,7,6,1,7,7,INK);
		p.put(0,7,8,STUD);
		p.box(2,9,6,3,9,7,OLD);
		p.put(2,10,7,Blocks.BLACKSTONE_SLAB);
		p.box(4,6,-6,6,6,5,SPAR);
		p.box(3,6,-3,3,6,2,BREAK);
		p.box(4,7,-4,5,7,-3,Blocks.BARREL);
		for (int i=0;i<6;i++) {
			if (i>0) p.box(i-2,1,1,i-2,i,1,ASH);
			p.stair(i-2,i+1,1,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,EAST);
		}
		p.put(5,1,2,Blocks.GRINDSTONE);
		p.workstation(1,1,-6,Blocks.STONECUTTER);
		p.put(2,1,-6,Blocks.CRAFTING_TABLE);
		p.box(3,1,-6,4,2,-6,Blocks.BARREL);
		p.box(-1,1,-6,-1,5,-6,POST);
		p.box(-3,1,-5,-3,2,-4,OLD);
		p.put(-4,1,-3,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(-6,1,0,Blocks.SOUL_LANTERN);
		p.box(5,5,-1,5,5,2,SPAR);
		p.hanging(5,4,0);
		p.put(4,7,4,Blocks.SOUL_LANTERN);
	}

	// Each span has slipped a different distance down the hill. Two gaps
	// remain, one into the mill and one behind the sleepers.
	private static void wall(KingdomCanvas c) {
		int[] shift={0,0,0,-1,-1,-1,-1,-1,-2,-2,-2,-2,-2,-2,-2,-1,-1,-1,-1,0,0,0,0,0,0,1};
		int[] crest={1,2,2,4,6,6,5,4,5,6,8,7,6,5,3,2,1,0,0,0,3,5,5,5,7,7};
		for (int i=0;i<shift.length;i++) {
			int x=i+13,z=36+shift[i],h=crest[i];
			if (h==0) continue;
			c.box(x,1,z,x,h,z+1,i%5==0?LEAD:INK);
			if (h>=3) c.box(x,3,z,x,3,z+1,RUBY);
			if (h>=5) c.put(x,5,z+1,PALE);
			if (h>=2) c.put(x,h+1,z+1,Blocks.POLISHED_BLACKSTONE_SLAB);
			if (h>=5 && (i%4==0 || i==10)) {
				c.box(x,1,z+2,x,3,z+2,ASH);
				c.put(x,4,z+2,STUD);
				c.put(x,5,z+2,Blocks.SOUL_LANTERN);
			}
		}
		c.box(22,7,36,24,7,36,SPAR);
		c.box(23,6,36,23,4,36,Blocks.IRON_CHAIN);
		c.put(23,3,36,Blocks.IRON_CHAIN);
		c.put(23,2,36,Blocks.COPPER_GRATE.waxed().weathered());
	}

	private static void refuge(KingdomLot p) {
		// Two map chests under a sail stretched between ash poles. One side
		// is pinned to the wall, the street side is open for a quick exit.
		p.box(-5,0,-5,5,0,5,Blocks.SPRUCE_PLANKS);
		for (int i=-4;i<=4;i++) p.box(i,0,-4,i,0,4,(i&1)==0?BREAK:Blocks.SPRUCE_PLANKS);
		for (int s:BOTH) {
			p.box(-4,1,4*s,-4,7,4*s,POST);
			p.put(-4,8,4*s,STUD);
			p.box(3,1,4*s,3,4,4*s,POST);
			p.box(-4,7,4*s,-2,7,4*s,SPAR);
			p.box(-3,6,4*s,1,6,4*s,BREAK);
			p.box(1,5,4*s,3,5,4*s,SPAR);
			p.hanging(-2,5,4*s);
		}
		p.box(-4,7,-4,-4,7,4,SPAR);
		p.box(3,4,-4,3,4,4,SPAR);
		for (int v=-5;v<=5;v++) for (int i=-5;i<=4;i++) {
			if (i==4 && v>=3 || i==3 && v==5) continue;
			int h=i<=-3?8:i<=0?7:i<=2?6:5;
			Block b=Math.abs(v)==5 || i==-5?HEM:i==2?Blocks.WOOL.white():BLUE;
			if (i==1 && v< -2 || i==-2 && v==1) b=Blocks.WOOL.lightGray();
			p.put(i,h,v,b);
			if (i==-3 || i==0 || i==2) p.put(i,h-1,v,b);
		}
		p.box(-5,1,-5,-5,5,5,HEM);
		p.box(-5,6,-5,-5,7,5,BLUE);
		p.box(-5,1,-5,3,3,-5,HEM);
		p.box(-1,1,-4,0,1,-2,Blocks.OAK_PLANKS);
		for (int u:new int[]{-3,1}) {
			p.box(u,1,-3,u,1,-1,BREAK);
			p.put(u,2,-3,Blocks.CARPET.white());
			p.box(u,2,-2,u,2,-1,Blocks.CARPET.gray());
		}
		p.workstation(-3,1,2,Blocks.CARTOGRAPHY_TABLE);
		p.put(-2,1,2,Blocks.CRAFTING_TABLE);
		p.put(-1,1,2,Blocks.BARREL);
		p.put(-3,2,2,Blocks.POTTED_FERN);
		p.workstation(-3,1,3,Blocks.CHEST);
		p.workstation(2,1,2,Blocks.CHEST);
		p.put(2,1,3,Blocks.BARREL);
		p.put(2,2,3,Blocks.LANTERN);
		p.box(0,1,0,1,1,3,Blocks.CARPET.cyan());
		p.put(3,1,1,Blocks.WATER_CAULDRON);
		p.put(3,1,0,Blocks.COMPOSTER);
		p.box(2,1,6,4,1,6,SPAR);
		p.put(2,2,6,Blocks.CAKE);
		p.put(4,2,6,Blocks.LANTERN);
		p.put(-2,1,7,Blocks.BARREL);
		p.put(-2,2,7,Blocks.BARREL);
		p.put(-2,3,7,Blocks.SOUL_LANTERN);
		p.put(-3,1,7,Blocks.CHEST);
	}
}
