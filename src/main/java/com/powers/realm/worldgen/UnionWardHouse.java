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
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static com.powers.realm.worldgen.UnionWardTimber.bed;
import static com.powers.realm.worldgen.UnionWardTimber.chimney;
import static com.powers.realm.worldgen.UnionWardTimber.door;
import static com.powers.realm.worldgen.UnionWardTimber.flight;
import static com.powers.realm.worldgen.UnionWardTimber.gable;
import static com.powers.realm.worldgen.UnionWardTimber.roof;
import static com.powers.realm.worldgen.UnionWardTimber.window;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The orchard house was raised one floor when the cider yard took in two more households.
 * The low wing still opens onto the press and the back gate under the old eave. */
final class UnionWardHouse {
	private static final int[] RISE={23,22,20,18,16,14,13,12};

	private UnionWardHouse() {}

	static void paint(KingdomLot p) {
		p.box(-9,0,-8,3,0,7,CUT);
		p.box(-8,0,-7,2,0,6,BOARD);
		p.box(-7,0,-10,-3,0,-8,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-8,7}) {
			p.box(-9,1,z,3,1,z,SILL);
			p.box(-9,2,z,3,5,z,LIME);
			p.box(-9,6,z,3,6,z,BEAM);
			for (int x:new int[]{-9,-5,-1,3}) p.box(x,1,z,x,6,z,POST);
			p.box(-9,7,z,3,11,z,HONEY);
			gable(p.at(-3,z,0),12,RISE,CHALK);
			p.box(-8,13,z,-8,14,z,BEAM);
			p.box(2,13,z,2,14,z,BEAM);
			p.box(-6,16,z,0,16,z,BEAM);
			p.box(-5,18,z,-1,18,z,BEAM);
			p.put(-3,19,z,Blocks.OCHRE_FROGLIGHT);
			p.box(-8,7,z,2,7,z,UnionWardEaves.GOLD);
			for (int x:new int[]{-9,-6,-3,0,3}) p.box(x,7,z,x,11,z,POST);
			for (int x:new int[]{-7,-5,-1,1}) p.box(x,13,z,x,15,z,BEAM);
		}
		for (int x:new int[]{-9,3}) {
			p.box(x,1,-7,x,1,6,CUT);
			p.box(x,2,-7,x,5,6,LIME);
			p.box(x,6,-7,x,6,6,BEAM);
			p.box(x,7,-7,x,11,6,HONEY);
			p.box(x,10,-7,x,10,6,CHALK);
			p.box(x,12,-8,x,12,7,BEAM);
			for (int z:new int[]{-4,1,5}) p.box(x,1,z,x,12,z,POST);
			var side=p.at(x,0,x<0?1:3);
			for (int z:new int[]{-6,-2,3}) window(side.at(z,0,0),6,2,GLASS);
		}
		p.box(-8,6,-7,2,6,6,Blocks.SPRUCE_PLANKS);
		roof(p.at(-3,0,0),RISE,-10,9,STEP,Blocks.SPRUCE_PLANKS);
		window(p.at(-9,2,1),0,2,GLASS);
		window(p.at(-9,-6,1),0,2,AMBER);
		window(p.at(-8,7,0),0,3,GLASS);
		window(p.at(-4,7,0),0,3,AMBER);
		window(p.at(2,-8,2),6,3,GLASS);
		p.box(-5,1,-8,-4,3,-8,Blocks.AIR);
		p.box(-6,4,-9,-3,4,-9,BEAM);
		p.hanging(-6,3,-9);
		for (int x:new int[]{-6,-3}) p.box(x,1,-10,x,4,-10,POST);
		p.box(-7,5,-11,-2,5,-9,Blocks.DARK_OAK_SLAB);
		// The loading door at the rear has a louvred apple loft above it.
		var back=p.at(-3,-8,2);
		UnionWardEaves.cross(back,13,HONEY);
		for (int s:BOTH) {
			back.box(4*s,12,1,4*s,15,1,BEAM);
			back.box(2*s,18,1,s,18,1,OAK);
			back.put(s,19,1,UnionWardEaves.GOLD);
			back.corbel(2*s,17,1,TRIM,s<0?WEST:EAST);
		}
		back.put(0,19,1,Blocks.STAINED_GLASS.yellow());
		back.box(0,20,1,0,21,1,BEAM);
		back.box(0,17,1,0,17,4,POST);
		back.put(0,17,4,COPPER);
		back.box(0,13,4,0,16,4,Blocks.IRON_CHAIN);
		back.hanging(0,12,4);
		window(back.at(2,0,0),6,3,AMBER);
		p.box(-8,2,-8,-7,3,-8,Blocks.STAINED_GLASS.yellow());
		window(p.at(1,-8,2),0,3,GLASS);
		for (int z:new int[]{-4,1,5}) UnionWardEaves.brace(p.at(-9,z,1),9);
		window(p.at(-9,-3,1),0,2,GLASS);
		p.box(-10,5,-8,-10,5,7,BEAM);
		p.box(-10,4,-7,-10,4,-6,Blocks.FLOWERING_AZALEA_LEAVES);
		for (int s:BOTH) {
			p.box(-10,1,5*s,-10,4,5*s,POST);
			p.put(-10,1,5*s,CUT);
			p.put(-10,4,5*s,COPPER);
			p.box(-10,2,5*s,-10,3,5*s,OAK);
		}
		front(p);
		press(p);
		UnionWardEaves.dormer(p.at(-9,1,1),13,HONEY,Blocks.MUD_BRICK_STAIRS,true);
		for (int z:new int[]{-5,3}) UnionWardEaves.dormer(p.at(3,z,3),14,CHALK,STEP,false);
		household(p);
	}

	private static void front(KingdomLot p) {
		door(p,1,7,Blocks.SPRUCE_DOOR,false);
		p.box(0,1,7,0,4,7,BEAM);
		p.box(2,1,7,2,4,7,BEAM);
		p.box(-9,0,8,3,0,10,Blocks.SPRUCE_PLANKS);
		p.box(-8,6,8,3,6,10,BEAM);
		p.box(-7,6,8,2,6,9,BOARD);
		p.box(-2,7,7,-1,9,7,Blocks.AIR);
		for (int x:new int[]{-8,-4,0,3}) {
			p.box(x,1,10,x,7,10,POST);
			p.put(x,1,10,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,6,10,COPPER);
			p.put(x,8,10,Blocks.LANTERN);
			if (x<3) p.corbel(x+1,5,10,STEP,WEST);
			if (x>-8) p.corbel(x-1,5,10,STEP,EAST);
		}
		for (int x=-7;x<=2;x++) if (x!=-4 && x!=0) p.across(x,7,10,Blocks.DARK_OAK_FENCE);
		for (int x:new int[]{-8,3}) {
			p.box(x,7,8,x,7,9,Blocks.STRIPPED_OAK_WOOD);
			p.box(x,2,8,x,4,8,BEAM);
			p.put(x,1,8,CUT);
		}
		for (int x:new int[]{-8,-5,1}) window(p.at(x,7,0),6,2,GLASS);
		p.box(-8,11,8,2,11,8,BEAM);
		p.box(-6,12,8,0,12,8,OAK);
		for (int s:BOTH) {
			p.box(-3+3*s,13,7,-3+3*s,15,7,UnionWardEaves.GOLD);
			p.box(-3+2*s,17,7,-3+s,17,7,HONEY);
		}
		p.box(-3,13,8,-3,18,8,BEAM);
		p.put(-3,19,8,COPPER);
		p.put(-3,20,8,BEAM);
		p.put(-3,21,8,Blocks.SPRUCE_SLAB);
		for (int s:BOTH) {
			int x=-3+s;
			p.box(x,13,7,x,15,7,Blocks.STAINED_GLASS.yellow());
			p.box(x+s,13,8,x+s,15,8,HONEY);
			p.corbel(x+2*s,15,8,TRIM,s>0?EAST:WEST);
			p.corbel(x,17,8,TRIM,s>0?WEST:EAST);
			p.put(x,13,8,LIP);
		}
		p.box(-7,1,9,-5,1,9,Blocks.OAK_STAIRS);
		p.put(-3,1,9,Blocks.BARREL);
		p.put(-3,2,9,Blocks.POTTED_DANDELION);
		p.hanging(1,5,8);
		p.hanging(-6,5,8);
		p.put(2,1,9,Blocks.FLOWER_POT);
	}

	private static void press(KingdomLot p) {
		// The lower half-hip turns into a broad loading shelter at the open east end.
		int[] fall={13,12,11,10,8,7,6};
		p.box(3,0,-6,12,0,4,SILL);
		p.box(3,0,-5,11,0,3,BOARD);
		for (int z:new int[]{-6,4}) {
			p.box(4,1,z,11,1,z,CUT);
			p.box(4,2,z,11,5,z,LIME);
			p.box(4,5,z,11,5,z,BEAM);
			for (int x:new int[]{4,8,11}) p.box(x,1,z,x,5,z,POST);
		}
		window(p.at(5,4,0),0,2,AMBER);
		window(p.at(10,-6,2),0,2,GLASS);
		p.box(3,1,-2,3,4,0,Blocks.AIR);
		p.box(11,1,-5,11,4,-4,OAK);
		p.box(11,1,2,11,4,3,OAK);
		p.box(11,5,-6,11,6,4,BEAM);
		var face=p.at(11,-1,3);
		gable(face,6,fall,HONEY);
		face.box(-3,7,0,-3,9,0,POST);
		face.box(3,7,0,3,9,0,POST);
		face.box(-2,9,0,2,9,0,BEAM);
		face.put(-1,8,0,Blocks.OCHRE_FROGLIGHT);
		face.put(1,8,0,Blocks.OCHRE_FROGLIGHT);
		face.hanging(-2,5,1);
		face.box(-3,6,1,3,6,1,BEAM);
		roof(p.at(0,-1,3),fall,4,13,Blocks.MUD_BRICK_STAIRS,Blocks.MUD_BRICKS);
		p.box(5,1,-5,8,1,-4,BEAM);
		p.box(5,2,-5,5,4,-4,POST);
		p.box(8,2,-5,8,4,-4,POST);
		p.box(5,5,-5,8,5,-4,BEAM);
		p.box(6,4,-4,7,4,-4,Blocks.IRON_CHAIN);
		p.workstation(6,3,-4,Blocks.PISTON);
		p.workstation(7,3,-4,Blocks.PISTON);
		p.box(6,2,-4,7,2,-4,SLAB);
		p.box(5,1,2,7,1,3,Blocks.BARREL);
		p.put(7,2,2,Blocks.LANTERN);
		p.put(5,2,3,Blocks.FLOWER_POT);
		p.put(8,1,2,Blocks.COMPOSTER);
		p.put(10,1,-5,Blocks.WATER_CAULDRON);
		p.box(12,0,-3,14,0,2,Blocks.COARSE_DIRT);
		p.box(13,1,-4,14,1,-3,Blocks.HAY_BLOCK);
		p.put(14,2,-4,Blocks.LANTERN);
	}

	private static void household(KingdomLot p) {
		p.box(-8,1,-7,-6,4,-6,BRICK);
		p.workstation(-7,1,-6,Blocks.SMOKER);
		p.workstation(-6,1,-6,Blocks.FURNACE);
		p.put(-7,3,-6,Blocks.SHROOMLIGHT);
		chimney(p,-7,-7,20);
		p.box(-2,1,-7,2,1,-6,OAK);
		p.put(0,1,-6,Blocks.CRAFTING_TABLE);
		p.put(-2,2,-6,Blocks.FLOWER_POT);
		p.put(2,1,-6,Blocks.WATER_CAULDRON);
		p.box(-5,1,0,-3,1,1,OAK);
		p.put(-4,2,1,Blocks.CAKE);
		p.put(-5,2,0,Blocks.FLOWER_POT);
		for (int x:new int[]{-5,-3}) {
			p.stair(x,1,2,STEP,SOUTH);
			p.stair(x,1,-1,STEP,NORTH);
		}
		p.hanging(-6,5,-3);
		p.hanging(-2,5,3);
		flight(p,-8,5);
		p.box(-7,7,0,-7,7,5,Blocks.SPRUCE_FENCE);
		p.box(-7,7,-3,-4,10,-3,Blocks.BOOKSHELF);
		p.box(-1,7,-3,2,10,-3,LIME);
		p.box(-7,11,-3,2,11,-3,BEAM);
		bed(p,-5,7,-5,Blocks.BED.yellow());
		bed(p,-3,7,-5,Blocks.BED.orange());
		bed(p,0,7,-5,Blocks.BED.white());
		p.put(-4,7,-6,BEAM);
		p.put(-4,8,-6,Blocks.LANTERN);
		p.box(-5,7,-1,0,7,4,Blocks.CARPET.white());
		p.box(-4,7,0,-1,7,3,Blocks.CARPET.yellow());
		p.put(1,7,4,Blocks.LOOM);
		p.box(-8,11,2,2,11,2,BEAM);
		p.put(-2,10,2,Blocks.IRON_CHAIN);
		p.hanging(-2,9,2);
	}
}
