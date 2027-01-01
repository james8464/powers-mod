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
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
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

/** The Lamplighter. The deep porch belongs to the taproom downstairs.
 * Upstairs the old cart entrance has been turned into a musicians' gallery. */
final class UnionWardInn {
	private static final int[] LONG={21,20,18,17,15,14,13,12,11};
	private static final int[] CROSS={24,23,21,19,17,15,13};

	private UnionWardInn() {}

	static void paint(KingdomLot p) {
		p.box(-10,0,-10,10,0,4,SILL);
		p.box(-9,0,-9,9,0,3,Blocks.SPRUCE_PLANKS);
		p.box(-5,0,4,3,0,10,CUT);
		p.box(-4,0,3,2,0,9,BOARD);
		p.box(-1,0,-7,0,0,10,Blocks.STRIPPED_DARK_OAK_WOOD);
		for (int z:new int[]{-10,4}) {
			p.box(-10,1,z,10,2,z,SILL);
			p.box(-10,3,z,10,5,z,OAK);
			p.box(-10,7,z,10,11,z,RED);
			p.box(-10,10,z,10,10,z,UnionWardEaves.LACQUER);
			for (int y:new int[]{5,6,11}) p.box(-10,y,z,10,y,z,BEAM);
			for (int x:new int[]{-10,-6,-2,3,6,10}) p.box(x,1,z,x,11,z,POST);
			for (int x:new int[]{-9,-5,0,4,7}) {
				if (z==4 && x>=-5 && x<4) continue;
				var face=p.at(z==4?x:x+1,z,z==4?0:2);
				window(face,0,2,AMBER);
				window(face,6,2,GLASS);
			}
		}
		for (int s:BOTH) {
			int x=10*s;
			p.box(x,1,-9,x,2,3,CUT);
			p.box(x,3,-9,x,10,3,LIME);
			p.box(x,7,-9,x,10,3,RED);
			p.box(x,6,-10,x,6,4,BEAM);
			for (int z:new int[]{-7,-3,1}) p.box(x,1,z,x,11,z,POST);
			var end=p.at(x,-3,s<0?1:3);
			gable(end,11,LONG,RED);
			for (int u:new int[]{-6,-2,2,6}) UnionWardEaves.brace(end.at(u,0,0),8);
			for (int u:BOTH) {
				window(end.at(u<0?-3:1,0,0),0,3,AMBER);
				window(end.at(u<0?-3:1,0,0),6,3,GLASS);
				end.box(4*u,11,0,4*u,14,0,BEAM);
				end.box(2*u,12,0,2*u,16,0,OAK);
				end.box(u,12,0,u,14,0,Blocks.STAINED_GLASS.yellow());
				end.corbel(3*u,14,1,TRIM,u>0?EAST:WEST);
			}
			end.box(-2,15,0,2,15,0,BEAM);
			end.box(-1,17,0,1,17,0,UnionWardEaves.LACQUER);
			end.box(0,11,1,0,18,1,BEAM);
			end.box(-3,15,1,3,15,1,BEAM);
			for (int u:BOTH) {
				end.stair(5*u,12,1,STEP,u>0?WEST:EAST);
				end.stair(4*u,13,1,TRIM,u>0?WEST:EAST);
				end.box(3*u,12,0,3*u,14,0,CHALK);
				end.put(2*u,16,1,BEAM);
				end.put(u,17,1,COPPER);
			}
			end.put(0,17,1,COPPER);
		}
		p.box(-9,6,-9,9,6,3,BOARD);
		roof(p.at(0,-3,1),LONG,-12,12,Blocks.MUD_BRICK_STAIRS,Blocks.MUD_BRICKS);
		UnionWardEaves.dormer(p.at(-9,4,0),12,RED,STEP,false);
		UnionWardEaves.dormer(p.at(8,4,0),12,RED,STEP,false);
		UnionWardEaves.dormer(p.at(-1,-10,2),12,UnionWardEaves.LACQUER,Blocks.MUD_BRICK_STAIRS,true);
		porch(p);
		taproom(p);
		guests(p);
		chimney(p,-8,-8,20);
		chimney(p,5,-8,19);
	}

	private static void porch(KingdomLot p) {
		for (int x:new int[]{-5,3}) {
			p.box(x,1,4,x,2,10,CUT);
			p.box(x,3,4,x,12,10,CHALK);
			p.box(x,7,5,x,11,9,RED);
			p.box(x,1,10,x,12,10,POST);
			p.box(x,6,4,x,6,10,BEAM);
			var flank=p.at(x,7,x<0?1:3);
			window(flank.at(-1,0,0),0,3,AMBER);
			window(flank.at(-1,0,0),6,3,GLASS);
		}
		p.box(-4,1,10,2,5,10,OAK);
		p.box(-4,7,10,2,11,10,RED);
		p.box(-5,6,4,3,6,12,BEAM);
		p.box(-4,6,4,2,6,10,Blocks.SPRUCE_PLANKS);
		p.box(-3,1,4,1,4,4,Blocks.AIR);
		p.box(-3,7,4,1,10,4,Blocks.AIR);
		p.box(-4,5,4,2,5,4,BEAM);
		p.box(-4,11,4,2,11,4,BEAM);
		p.box(-5,12,4,3,12,10,BEAM);
		for (int x:new int[]{-5,-2,1,3}) p.box(x,1,10,x,11,10,POST);
		for (int x:new int[]{-4,2}) window(p.at(x,10,0),0,1,AMBER);
		door(p,-1,10,Blocks.DARK_OAK_DOOR,false);
		door(p,0,10,Blocks.DARK_OAK_DOOR,true);
		p.box(-1,7,10,0,9,10,Blocks.AIR);
		p.box(-4,8,10,-3,9,10,Blocks.STAINED_GLASS.yellow());
		p.box(2,8,10,2,9,10,Blocks.STAINED_GLASS.yellow());
		for (int x:new int[]{-5,3}) {
			p.box(x,1,12,x,5,12,POST);
			p.put(x,1,12,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,5,12,COPPER);
			p.box(x,7,11,x,11,11,BEAM);
			p.box(x,7,12,x,7,12,OAK);
			p.put(x,8,12,Blocks.LANTERN);
		}
		for (int x=-4;x<=2;x++) p.across(x,7,12,Blocks.SPRUCE_FENCE);
		p.box(-5,5,11,3,5,11,BEAM);
		p.box(-3,5,12,1,5,12,Blocks.STRIPPED_OAK_WOOD);
		p.put(-1,4,12,Blocks.IRON_CHAIN);
		p.hanging(-1,3,12);
		for (int s:BOTH) {
			p.corbel(-1+3*s,5,12,TRIM,s>0?EAST:WEST);
			p.box(-1+s*4,11,11,-1+s*4,11,12,BEAM);
			p.corbel(-1+3*s,11,12,STEP,s>0?EAST:WEST);
		}
		gable(p.at(-1,10,0),12,CROSS,UnionWardEaves.LACQUER);
		// The upper sign is a brass lamp with its hood and handle in relief.
		for (int s:BOTH) {
			p.box(-1+3*s,12,10,-1+3*s,17,10,BEAM);
			p.box(-1+2*s,13,10,-1+2*s,17,10,RED);
			p.box(-1+2*s,14,11,-1+2*s,16,11,OAK);
			p.box(-1+s,18,11,-1+s,19,11,BEAM);
		}
		p.box(-2,14,10,0,16,10,Blocks.OCHRE_FROGLIGHT);
		p.box(-2,14,11,0,16,11,Blocks.STAINED_GLASS.yellow());
		p.box(-3,13,11,1,13,11,BEAM);
		p.box(-3,17,11,1,17,11,BEAM);
		p.box(-2,20,11,0,20,11,COPPER);
		p.box(-1,21,11,-1,22,11,BEAM);
		gable(p.at(-1,0,0),16,CROSS,BEAM);
		roof(p.at(-1,0,0),CROSS,-1,12,TRIM,Blocks.DARK_OAK_PLANKS);
		// A copper bell lantern marks the inn from both gates.
		var bell=p.at(-1,2,0);
		bell.box(-1,21,-1,1,24,1,BEAM);
		for (int i=0;i<4;i++) {
			var wall=bell.at(0,0,i);
			wall.box(-1,23,2,1,23,2,COPPER);
			wall.box(-2,24,2,2,24,2,BEAM);
			wall.box(0,25,1,0,27,1,Blocks.STAINED_GLASS.yellow());
			wall.box(1,25,1,1,28,1,POST);
			wall.box(-2,28,2,2,28,2,LIP);
			for (int x=-1;x<=1;x++) wall.stair(x,29,1,UnionWardEaves.GLAZE,NORTH);
		}
		bell.box(0,25,0,0,28,0,Blocks.OCHRE_FROGLIGHT);
		bell.box(-1,28,-1,1,28,1,BEAM);
		bell.put(0,29,0,COPPER);
		bell.put(0,30,0,Blocks.GOLD_BLOCK);
		bell.put(0,31,0,Blocks.IRON_BARS);
	}

	private static void taproom(KingdomLot p) {
		p.box(-9,1,-9,-7,4,-7,BRICK);
		p.workstation(-8,1,-7,Blocks.SMOKER);
		p.workstation(-7,1,-7,Blocks.FURNACE);
		p.put(-8,3,-7,Blocks.SHROOMLIGHT);
		p.box(-5,1,-9,-3,1,-9,OAK);
		p.put(-5,1,-9,Blocks.WATER_CAULDRON);
		p.put(-4,2,-9,Blocks.FLOWER_POT);
		rack(p,0,-9,Blocks.LANTERN);
		p.box(4,1,-9,6,3,-8,SILL);
		p.workstation(5,1,-8,Blocks.FURNACE);
		p.box(-8,1,-4,-3,1,-4,BEAM);
		p.box(-3,1,-5,-3,1,-4,BEAM);
		p.put(-7,2,-4,Blocks.CAKE);
		p.put(-6,2,-4,Blocks.FLOWER_POT);
		p.put(-3,2,-4,Blocks.LANTERN);
		for (int x:new int[]{-7,4}) {
			p.box(x-1,1,0,x+1,1,0,OAK);
			for (int s:BOTH) {
				p.stair(x-1,1,s,STEP,s<0?NORTH:SOUTH);
				p.stair(x+1,1,s,STEP,s<0?NORTH:SOUTH);
			}
			p.put(x-1,2,0,Blocks.FLOWER_POT);
			p.put(x,2,0,Blocks.CARPET.red());
			p.put(x+1,2,0,Blocks.FLOWER_POT);
			p.hanging(x,5,0);
		}
		p.box(-4,1,6,-4,1,8,Blocks.SPRUCE_PLANKS);
		p.put(-4,2,8,Blocks.POTTED_POPPY);
		p.hanging(0,5,6);
		p.hanging(-5,5,-6);
		flight(p,8,2);
		// Two scrubbed tables under the eaves, away from the inn doors.
		for (int x:new int[]{-9,7}) {
			p.box(x-1,0,7,x+1,0,12,Blocks.COARSE_DIRT);
			p.box(x,1,8,x,1,10,BOARD);
			p.put(x,2,9,Blocks.LANTERN);
			for (int s:BOTH) for (int z:new int[]{8,10}) p.stair(x+s,1,z,STEP,s<0?WEST:EAST);
		}
	}

	private static void guests(KingdomLot p) {
		p.box(-9,7,-4,6,10,-4,LIME);
		p.box(-9,11,-4,6,11,-4,BEAM);
		p.box(-1,7,-9,-1,11,-4,BEAM);
		for (int x:new int[]{-6,2}) {
			p.box(x,7,-4,x+1,9,-4,Blocks.AIR);
			p.box(x-1,7,-4,x-1,10,-4,POST);
			p.box(x+2,7,-4,x+2,10,-4,POST);
			bed(p,x,7,-7,Blocks.BED.red());
			bed(p,x+2,7,-7,Blocks.BED.white());
			p.put(x+1,7,-8,BEAM);
			p.put(x+1,8,-8,Blocks.LANTERN);
			p.box(x,7,-6,x+2,7,-5,Blocks.CARPET.red());
		}
		p.box(7,7,-3,7,7,2,Blocks.SPRUCE_FENCE);
		p.box(-7,7,2,-4,8,2,Blocks.BOOKSHELF);
		p.put(-7,9,2,Blocks.LANTERN);
		p.box(-4,7,6,-4,7,8,OAK);
		p.put(-4,8,7,Blocks.NOTE_BLOCK);
		p.put(-4,8,6,Blocks.FLOWER_POT);
		p.stair(-3,7,7,STEP,EAST);
		p.box(-4,11,8,2,11,8,BEAM);
		p.hanging(-1,10,8);
	}
}
