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
import static com.powers.realm.worldgen.UnionWardTimber.LIME;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.RED;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static com.powers.realm.worldgen.UnionWardTimber.bed;
import static com.powers.realm.worldgen.UnionWardTimber.chimney;
import static com.powers.realm.worldgen.UnionWardTimber.door;
import static com.powers.realm.worldgen.UnionWardTimber.flight;
import static com.powers.realm.worldgen.UnionWardTimber.gable;
import static com.powers.realm.worldgen.UnionWardTimber.rack;
import static com.powers.realm.worldgen.UnionWardTimber.roof;
import static com.powers.realm.worldgen.UnionWardTimber.window;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The yeast house, a weaver's narrow freehold and the garden pharmacy. */
final class UnionWardShops {
	private UnionWardShops() {}

	static void bakehouse(KingdomLot p) {
		int[] pitch={22,21,19,18,16,15,13,12,11};
		p.box(-8,0,-8,6,0,8,SILL);
		p.box(-7,0,-7,5,0,7,BOARD);
		p.box(-3,0,-7,-1,0,8,Blocks.SPRUCE_PLANKS);
		p.box(0,0,-7,6,0,-1,BRICK);
		for (int z:new int[]{-8,8}) {
			p.box(-8,1,z,6,1,z,CUT);
			p.box(-8,2,z,6,5,z,OAK);
			p.box(-8,5,z,6,6,z,BEAM);
			for (int x:new int[]{-8,-4,-1,5,6}) p.box(x,1,z,x,5,z,POST);
			for (int x:new int[]{-6,2}) for (int y=2;y<=3;y++) p.across(x,y,z,GLASS);
		}
		for (int x:new int[]{-8,6}) {
			p.box(x,1,-7,x,1,7,CUT);
			p.box(x,2,-7,x,5,7,OAK);
			p.box(x,7,-8,x,11,9,UnionWardEaves.APRICOT);
			p.box(x,11,-8,x,11,9,BEAM);
			for (int z:new int[]{-8,-3,2,8}) p.box(x,1,z,x,11,z,POST);
			var side=p.at(x,0,x<0?1:3);
			for (int z:new int[]{-6,-1,4}) window(side.at(z,0,0),6,2,GLASS);
			p.put(x,6,8,COPPER);
		}
		p.box(-8,6,-8,6,6,9,Blocks.SPRUCE_PLANKS);
		p.box(-7,6,-7,5,6,7,BOARD);
		for (int z:new int[]{-8,9}) {
			p.box(-8,7,z,6,10,z,UnionWardEaves.APRICOT);
			gable(p.at(-1,z,0),11,pitch,CHALK);
			for (int s:BOTH) p.box(-1+5*s,12,z,-1+5*s,13,z,UnionWardEaves.APRICOT);
			for (int x:new int[]{-8,-4,-1,2,6}) p.box(x,7,z,x,11,z,POST);
			for (int s:BOTH) {
				p.box(-1+s*4,11,z,-1+s*4,14,z,POST);
				p.box(-1+s*2,12,z,-1+s*2,16,z,OAK);
				p.corbel(-1+s*3,14,z,STEP,s>0?EAST:WEST);
				p.corbel(-1+s,16,z,STEP,s>0?EAST:WEST);
			}
			p.box(-3,17,z,1,17,z,BEAM);
			p.put(-1,18,z,Blocks.OCHRE_FROGLIGHT);
		}
		roof(p.at(-1,0,0),pitch,-10,11,Blocks.BRICK_STAIRS,BRICK);
		for (int z:new int[]{-4,5}) UnionWardEaves.dormer(p.at(-8,z,1),12,CHALK,STEP,false);
		UnionWardEaves.dormer(p.at(6,3,3),12,UnionWardEaves.APRICOT,Blocks.BRICK_STAIRS,true);
		UnionWardEaves.cross(p.at(-1,-8,2),12,UnionWardEaves.APRICOT);
		for (int z:new int[]{-7,-3,2,7}) UnionWardEaves.brace(p.at(-8,z,1),8);
		for (int z:new int[]{-6,0,5}) window(p.at(-8,z,1),0,2,AMBER);
		for (int x:new int[]{-7,-3,3}) window(p.at(x,9,0),6,2,GLASS);
		window(p.at(-3,-8,2),6,2,GLASS);
		for (int s:BOTH) {
			p.box(-1+s*3,11,10,-1+s*3,13,10,BEAM);
			for (int y=12;y<=14;y++) p.across(-1+s,y,9,AMBER);
			p.put(-1+s,12,10,Blocks.SPRUCE_SLAB);
			p.corbel(-1+s*2,15,10,TRIM,s>0?WEST:EAST);
			p.put(-1+s,16,10,COPPER);
		}
		p.box(-2,15,10,0,15,10,BEAM);
		p.hanging(-1,14,10);
		p.box(-8,6,9,6,6,9,BEAM);
		for (int x:new int[]{-8,-4,-1,5}) p.corbel(x,5,9,TRIM,NORTH);
		door(p,-2,8,Blocks.OAK_DOOR,false);
		p.box(-3,1,8,-3,4,8,BEAM);
		p.box(-1,1,8,-1,4,8,BEAM);
		p.hanging(-2,5,9);
		p.box(-7,1,9,-5,1,9,Blocks.SPRUCE_PLANKS);
		p.put(-7,2,9,Blocks.POTTED_POPPY);
		p.put(-5,2,9,Blocks.LANTERN);
		p.box(0,2,8,4,4,8,Blocks.AIR);
		p.box(0,1,7,4,1,9,BEAM);
		p.put(1,2,9,Blocks.CAKE);
		p.put(3,2,9,Blocks.CAKE);
		p.put(4,2,9,Blocks.FLOWER_POT);
		for (int x=0;x<=5;x++) {
			var cloth=x%2==0?Blocks.WOOL.orange():Blocks.WOOL.white();
			p.box(x,5,10,x,5,11,cloth);
			p.put(x,4,12,cloth);
			p.put(x,5,12,cloth);
		}
		for (int x:new int[]{0,5}) {
			p.box(x,1,11,x,4,11,POST);
			p.put(x,1,11,CUT);
			p.put(x,4,11,COPPER);
			p.corbel(x,4,10,STEP,SOUTH);
			p.box(x,5,9,x,5,12,BEAM);
			p.hanging(x,4,12);
		}
		for (int x=1;x<5;x++) p.put(x,6,10,x%2==0?Blocks.CARPET.orange():Blocks.CARPET.white());
		p.box(-6,1,-3,-4,1,4,Blocks.SPRUCE_PLANKS);
		p.put(-5,1,1,Blocks.CRAFTING_TABLE);
		p.put(-4,2,2,Blocks.FLOWER_POT);
		p.put(-4,2,-2,Blocks.POTTED_BROWN_MUSHROOM);
		p.box(-6,1,-7,-4,2,-6,Blocks.HAY_BLOCK);
		p.put(-5,3,-7,Blocks.LANTERN);
		p.box(0,1,3,3,1,4,OAK);
		p.put(0,2,4,Blocks.CARPET.orange());
		p.put(2,2,3,Blocks.CAKE);
		p.put(4,1,6,Blocks.WATER_CAULDRON);
		p.hanging(-1,5,0);
		flight(p,-7,5);
		bed(p,-5,7,-5,Blocks.BED.orange());
		bed(p,-3,7,-5,Blocks.BED.white());
		p.put(-4,7,-6,OAK);
		p.put(-4,8,-6,Blocks.LANTERN);
		p.box(-6,7,0,-6,7,5,Blocks.SPRUCE_FENCE);
		p.box(-4,7,-2,1,7,3,Blocks.CARPET.white());
		p.box(-3,7,-1,0,7,2,Blocks.CARPET.orange());
		p.box(3,7,6,5,7,6,OAK);
		p.put(5,8,6,Blocks.POTTED_FERN);
		p.put(3,8,6,Blocks.LANTERN);
		p.stair(4,7,5,STEP,NORTH);
		p.box(-7,11,1,5,11,1,BEAM);
		p.put(-1,10,1,Blocks.IRON_CHAIN);
		p.hanging(-1,9,1);
		oven(p);
	}

	private static void oven(KingdomLot p) {
		// The second flue sits outside the old foundation. A pair of covered
		// trolleys can pass under the narrow shed between the ovens and the lane.
		p.box(6,0,-6,11,0,5,SILL);
		p.box(6,1,-6,11,5,-6,BRICK);
		p.box(11,1,-6,11,3,5,SILL);
		p.box(11,4,-6,11,5,5,OAK);
		p.box(6,1,5,11,5,5,OAK);
		p.box(6,1,0,6,3,3,Blocks.AIR);
		window(p.at(8,5,0),0,2,GLASS);
		for (int x=7;x<=12;x++) {
			int y=7-(x-7)/2;
			p.box(x,y,-7,x,y,6,BEAM);
			for (int z=-7;z<=6;z++) p.stair(x,y+1,z,Blocks.BRICK_STAIRS,WEST);
		}
		for (int x:new int[]{3,9}) {
			p.box(x-1,1,-6,x+1,4,-4,BRICK);
			p.box(x-1,4,-3,x+1,4,-3,Blocks.SMOOTH_STONE_SLAB);
			p.workstation(x,1,-4,Blocks.SMOKER);
			p.workstation(x,2,-4,Blocks.FURNACE);
			p.put(x,3,-4,Blocks.OCHRE_FROGLIGHT);
			chimney(p,x,-5,x==3?22:14);
		}
		rack(p,8,4,Blocks.LANTERN);
		p.box(9,1,7,10,1,9,Blocks.HAY_BLOCK);
		p.put(10,2,8,Blocks.HAY_BLOCK);
	}

	static void draper(KingdomLot p) {
		int[] pitch={23,22,20,18,16,14,13};
		p.box(-5,0,-8,5,0,8,CUT);
		p.box(-4,0,-7,4,0,7,BOARD);
		for (int x:BOTH) {
			p.box(5*x,1,-8,5*x,12,8,LIME);
			p.box(5*x,1,-8,5*x,1,8,CUT);
			p.box(5*x,7,-8,5*x,10,8,RED);
			p.box(5*x,4,-8,5*x,4,8,UnionWardEaves.LACQUER);
			for (int z:new int[]{-8,-4,0,4,8}) p.box(5*x,1,z,5*x,12,z,POST);
			var side=p.at(5*x,0,x<0?1:3);
			for (int y:new int[]{0,6}) for (int z:new int[]{-7,-3,1,5}) window(side.at(z,0,0),y,2,GLASS);
			p.box(5*x,6,-8,5*x,6,8,BEAM);
			p.box(5*x,11,-8,5*x,11,8,BEAM);
		}
		p.box(-5,6,-8,5,6,8,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-8,8}) {
			p.box(-4,1,z,4,5,z,OAK);
			p.box(-5,6,z,5,6,z,BEAM);
			p.box(-4,7,z,4,11,z,UnionWardEaves.LACQUER);
			for (int x:new int[]{-4,-2,2,4}) p.box(x,1,z,x,11,z,POST);
			p.box(-5,12,z,5,12,z,BEAM);
			gable(p.at(0,z,0),12,pitch,CHALK);
			p.box(-3,16,z,3,16,z,BEAM);
			p.box(-1,19,z,1,19,z,BEAM);
		}
		roof(p,pitch,-10,10,TRIM,Blocks.DARK_OAK_PLANKS);
		UnionWardEaves.dormer(p.at(5,1,3),14,UnionWardEaves.LACQUER,Blocks.BRICK_STAIRS,true);
		for (int z:new int[]{-5,5}) UnionWardEaves.dormer(p.at(-5,z,1),14,CHALK,TRIM,false);
		for (int s:BOTH) {
			var side=p.at(s*5,0,s<0?1:3);
			side.box(-8,5,1,8,5,1,BEAM);
			for (int d:new int[]{-8,-4,0,4,8}) {
				side.put(d,5,1,COPPER);
				side.corbel(d,4,1,TRIM,NORTH);
				UnionWardEaves.brace(side.at(d,0,0),9);
			}
			side.box(-8,12,1,8,12,1,BEAM);
			for (int d:new int[]{-6,2,6}) {
				side.box(d-1,1,1,d,1,1,Blocks.SPRUCE_PLANKS);
				side.put(d-1,2,1,Blocks.POTTED_POPPY);
				side.shutter(d,1,2,Blocks.SPRUCE_TRAPDOOR);
				side.shutter(d-1,1,2,Blocks.SPRUCE_TRAPDOOR);
			}
		}
		for (int s:BOTH) {
			p.box(s*3,12,8,s*3,17,8,BEAM);
			p.box(s*4,7,9,s*4,12,9,BEAM);
			p.corbel(3*s,11,9,TRIM,s>0?EAST:WEST);
			p.put(3*s,12,9,COPPER);
			p.box(s*2,13,8,s*2,15,8,RED);
			p.put(s,14,8,Blocks.OCHRE_FROGLIGHT);
			p.put(s,17,8,Blocks.STAINED_GLASS.red());
			p.corbel(s,18,9,TRIM,s>0?WEST:EAST);
		}
		p.box(0,12,9,0,16,9,OAK);
		for (int s:BOTH) {
			p.box(3*s,8,8,3*s,10,8,Blocks.STAINED_GLASS.red());
			p.shutter(2*s,8,9,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(2*s,9,9,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(-4,11,9,4,11,9,BEAM);
		p.box(0,17,9,0,20,9,BEAM);
		p.put(0,19,9,COPPER);
		p.box(-2,13,9,-2,14,9,UnionWardEaves.LACQUER);
		p.box(2,13,9,2,14,9,UnionWardEaves.LACQUER);
		p.box(-1,15,9,1,15,9,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(0,14,9,Blocks.CHISELED_COPPER.waxed().unaffected());
		p.box(-3,6,9,3,6,10,Blocks.SPRUCE_PLANKS);
		p.box(-1,7,8,0,9,8,Blocks.AIR);
		for (int x=-3;x<=3;x++) p.across(x,7,10,Blocks.SPRUCE_FENCE);
		p.put(-3,7,9,BEAM);
		p.put(3,7,9,BEAM);
		p.put(2,8,10,Blocks.LANTERN);
		p.box(-1,13,-8,1,15,-8,Blocks.STAINED_GLASS.red());
		window(p.at(1,-8,2),6,3,GLASS);
		door(p,-3,8,Blocks.SPRUCE_DOOR,true);
		p.box(-1,2,8,3,4,8,Blocks.AIR);
		p.box(-1,1,8,3,1,8,BEAM);
		for (int x=-1;x<=4;x++) {
			var colour=x%2==0?Blocks.WOOL.red():Blocks.WOOL.yellow();
			p.box(x,5,9,x,5,10,colour);
			p.box(x,4,11,x,5,11,colour);
		}
		for (int x:new int[]{-1,4}) p.box(x,1,10,x,4,10,Blocks.DARK_OAK_FENCE);
		p.box(0,1,10,3,1,10,Blocks.STRIPPED_OAK_WOOD);
		p.put(0,2,10,Blocks.CARPET.orange());
		p.put(1,2,10,Blocks.CARPET.red());
		p.put(2,2,10,Blocks.CARPET.yellow());
		p.put(3,2,10,Blocks.LANTERN);
		p.box(-4,5,9,-2,5,9,BEAM);
		p.hanging(-3,4,9);
		for (int z:new int[]{-6,-4,-2}) {
			p.put(-4,1,z,Blocks.LOOM);
			p.stair(-3,1,z,STEP,EAST);
		}
		p.box(-1,1,2,1,1,4,BEAM);
		p.box(-1,2,2,1,2,2,Blocks.CARPET.red());
		p.put(1,2,4,Blocks.FLOWER_POT);
		p.box(0,1,-7,2,1,-6,Blocks.WOOL.red());
		p.box(1,2,-7,2,2,-6,Blocks.WOOL.orange());
		p.put(2,3,-7,Blocks.WOOL.yellow());
		flight(p,4,4);
		p.hanging(0,5,0);
		p.box(3,7,-1,3,7,4,Blocks.SPRUCE_FENCE);
		p.box(2,7,4,2,8,5,Blocks.BOOKSHELF);
		bed(p,-3,7,-5,Blocks.BED.red());
		p.put(-2,7,-6,BEAM);
		p.put(-2,8,-6,Blocks.LANTERN);
		p.put(-3,7,4,Blocks.CARTOGRAPHY_TABLE);
		p.put(-3,8,4,Blocks.POTTED_POPPY);
		p.box(-2,7,-1,1,7,3,Blocks.CARPET.red());
		p.box(-1,7,0,0,7,2,Blocks.CARPET.yellow());
		p.box(-4,11,-2,4,11,-2,BEAM);
		p.box(-4,11,3,4,11,3,BEAM);
		p.put(0,10,3,Blocks.IRON_CHAIN);
		p.hanging(0,9,3);
		p.box(-4,1,0,-4,3,1,BRICK);
		p.workstation(-4,1,1,Blocks.FURNACE);
		chimney(p,-4,0,19);
	}

	static void herbalist(KingdomLot p) {
		// A hothouse leans against the long eave. Leave the strip of green
		// glass unbroken all the way down to the orange pots in the front.
		int[] pitch={15,14,12,10,9,8};
		p.box(-7,0,-8,6,0,7,CUT);
		p.box(-6,0,-7,5,0,6,BOARD);
		p.box(-7,1,-8,-3,1,5,BRICK);
		for (int z:new int[]{-8,7}) {
			p.box(-2,1,z,6,1,z,SILL);
			p.box(-2,2,z,6,7,z,OAK);
			gable(p.at(2,z,0),7,pitch,Blocks.DYED_TERRACOTTA.lime());
			for (int x:new int[]{-2,0,4,6}) p.box(x,1,z,x,7,z,POST);
			for (int s:BOTH) {
				p.box(2+2*s,8,z,2+2*s,10,z,BEAM);
				p.across(2+s,9,z,GLASS);
				p.across(2+s,10,z,AMBER);
			}
			p.box(0,11,z,4,11,z,BEAM);
		}
		for (int x:new int[]{-2,6}) {
			p.box(x,1,-7,x,1,6,SILL);
			p.box(x,2,-7,x,6,6,CHALK);
			for (int z:new int[]{-6,0,5}) p.box(x,1,z,x,7,z,POST);
			p.box(x,6,-7,x,6,6,BEAM);
		}
		window(p.at(6,-2,3),0,3,GLASS);
		window(p.at(6,4,3),0,2,GLASS);
		roof(p.at(2,0,0),pitch,-10,9,UnionWardEaves.GLAZE,Blocks.CUT_COPPER.waxed().weathered());
		UnionWardEaves.clerestory(p.at(2,1,0),15,3,Blocks.STAINED_GLASS.lime(),UnionWardEaves.GLAZE);
		for (int s:BOTH) {
			p.box(2+3*s,8,8,2+3*s,10,8,BEAM);
			p.corbel(2+2*s,10,8,STEP,s<0?WEST:EAST);
			p.put(2+s,11,8,COPPER);
			p.box(2+s,12,8,2+s,13,8,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(2,8,8,2,12,8,BEAM);
		p.put(2,10,8,COPPER);
		p.put(2,9,9,Blocks.IRON_CHAIN);
		p.put(2,10,9,BEAM);
		p.hanging(2,8,9);
		p.box(-6,1,-7,-3,1,4,Blocks.AIR);
		p.box(-7,2,-8,-7,4,5,Blocks.GLASS);
		p.box(-6,2,-8,-3,4,-8,Blocks.GLASS);
		p.box(-6,2,5,-3,4,5,Blocks.GLASS);
		for (int x=-7;x<=-3;x++) {
			int h=5+(x+7)/2;
			for (int z=-8;z<=5;z++)
				p.put(x,h,z,z%4==0 || z==5?BEAM:x%2==0?Blocks.GLASS:Blocks.STAINED_GLASS.lime());
			if (x==-5 || x==-3) p.box(x,h-1,-8,x,h-1,5,Blocks.GLASS);
			if (h>5) {
				p.box(x,5,-8,x,h-1,-8,Blocks.GLASS);
				p.box(x,5,5,x,h-1,5,Blocks.GLASS);
			}
		}
		for (int z:new int[]{-8,-4,0,5}) {
			p.box(-7,1,z,-7,5,z,POST);
			p.box(-7,6,z,-5,6,z,Blocks.AZALEA_LEAVES);
			p.put(-7,7,z,Blocks.FLOWERING_AZALEA_LEAVES);
			p.at(-7,z,1).vine(0,5,1);
		}
		p.box(-2,1,1,-2,3,3,Blocks.AIR);
		p.box(-6,1,-7,-6,1,4,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-6,-3,-2,0,2,3}) p.put(-6,2,z,z%2==0?Blocks.POTTED_FERN:Blocks.POTTED_AZURE_BLUET);
		p.put(-5,1,-7,Blocks.WATER_CAULDRON);
		p.put(-4,1,-7,OAK);
		p.put(-4,2,-7,Blocks.LANTERN);
		p.box(-6,1,6,-3,1,6,Blocks.SPRUCE_PLANKS);
		p.put(-6,2,6,Blocks.POTTED_POPPY);
		p.put(-4,2,6,Blocks.POTTED_RED_MUSHROOM);
		door(p,2,7,Blocks.OAK_DOOR,false);
		p.box(1,4,8,3,4,8,BEAM);
		p.hanging(2,3,8);
		p.corbel(1,3,8,STEP,WEST);
		p.corbel(3,3,8,STEP,EAST);
		window(p.at(-1,7,0),0,1,AMBER);
		window(p.at(5,7,0),0,1,AMBER);
		p.box(4,1,0,5,1,4,OAK);
		p.put(4,2,3,Blocks.BREWING_STAND);
		p.put(4,2,1,Blocks.FLOWER_POT);
		p.put(5,2,0,Blocks.LANTERN);
		p.box(-1,1,-1,0,1,0,BEAM);
		p.put(0,2,0,Blocks.POTTED_ALLIUM);
		p.box(-1,1,-3,1,4,-3,LIME);
		p.box(4,1,-3,5,4,-3,Blocks.BOOKSHELF);
		p.box(0,5,-3,5,5,-3,BEAM);
		bed(p,0,1,-5,Blocks.BED.yellow());
		p.put(1,1,-6,BEAM);
		p.put(1,2,-6,Blocks.LANTERN);
		p.put(3,1,-7,Blocks.CRAFTING_TABLE);
		p.box(4,1,-7,5,4,-6,BRICK);
		p.workstation(4,1,-6,Blocks.SMOKER);
		chimney(p,4,-7,16);
		p.box(-1,6,0,5,6,0,BEAM);
		p.put(2,5,0,Blocks.IRON_CHAIN);
		p.hanging(2,4,0);
	}
}
