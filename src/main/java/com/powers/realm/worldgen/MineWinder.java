package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CopperPithead.BEAM;
import static com.powers.realm.worldgen.CopperPithead.MARK;
import static com.powers.realm.worldgen.CopperPithead.OAK;
import static com.powers.realm.worldgen.CopperPithead.POST;
import static com.powers.realm.worldgen.CopperPithead.STRAP;

/** The bottom of the inclined way. The shift cage is parked at the service landing.
 * A second ladder gets a miner who falls into the ore cut back onto the rail bed. */
final class MineWinder {
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().weathered();

	private MineWinder() {}

	static void paint(KingdomLot p) {
		if (!p.near(54,-44,98,-11)) return;
		if (p.near(54,-33,84,-11)) bridge(p);
		if (p.near(70,-39,91,-24)) {
			floor(p);
			headframe(p);
			gear(p.at(80,-26,0));
			cage(p);
		}
		if (p.near(58,-24,81,-24)) for (int u=58;u<=81;u++) CopperPithead.track(p,u,-3,-24);
		if (p.near(84,-42,98,-17)) seam(p);
	}

	private static void bridge(KingdomLot p) {
		p.box(58,-4,-25,68,-4,-19,Blocks.SPRUCE_PLANKS);
		p.box(58,-3,-25,68,2,-19,Blocks.AIR);
		p.box(59,-5,-23,67,-5,-21,Blocks.AIR);
		for (int v=-23;v<=-21;v++) p.stair(58,-3,v,Blocks.COBBLESTONE_STAIRS,Direction.WEST);
		for (int s:new int[]{-1,1}) {
			int edge=-22+s*3;
			p.box(58,-5,edge,68,-4,edge,BEAM);
			p.box(58,-5,edge-s,68,-5,edge-s,POST);
			for (int u=58;u<=68;u++) p.across(u,-3,edge,Blocks.SPRUCE_FENCE);
			for (int u:new int[]{59,63,67}) {
				p.box(u,-14,edge,u,-4,edge,POST);
				p.put(u,-5,edge,STRAP);
				p.put(u,-3,edge,BEAM);
				p.put(u,-2,edge,u==63?Blocks.LANTERN:Blocks.DARK_OAK_SLAB);
			}
			p.line(59,-6,edge,63,-10,edge,OAK);
			p.line(63,-10,edge,67,-6,edge,OAK);
			p.line(59,-10,edge,63,-6,edge,POST);
			p.line(63,-6,edge,67,-10,edge,POST);
			for (int u=59;u<=67;u+=2) p.box(u,-5,-24,u,-5,-20,OAK);
		}
		p.box(69,-5,-25,82,-4,-24,Blocks.ANDESITE);
		p.box(69,-3,-25,82,0,-24,Blocks.AIR);
		for (int u=69;u<=81;u+=3) p.put(u,-4,-24,POST);
		p.put(82,-3,-24,BEAM);
		p.put(82,-2,-24,Blocks.LANTERN);
		// Shelf around the south abutment. The ladder has a backing all the way to the sump.
		p.box(61,-14,-29,63,-14,-26,Blocks.TUFF);
		p.box(61,-13,-29,63,-2,-26,Blocks.AIR);
		p.box(64,-4,-29,69,-4,-26,Blocks.SPRUCE_PLANKS);
		p.box(64,-3,-29,69,-1,-26,Blocks.AIR);
		p.box(64,-14,-28,64,-4,-28,POST);
		p.box(67,-14,-28,67,-4,-28,POST);
		var ladder=p.at(63,-28,1);
		for (int y=-13;y<=-4;y++) ladder.workstation(0,y,0,Blocks.LADDER);
		p.put(64,-10,-27,Blocks.COPPER_ORE);
		p.put(64,-9,-27,Blocks.LANTERN);
		p.put(65,-3,-29,Blocks.LANTERN);
	}

	private static void floor(KingdomLot p) {
		p.box(70,-5,-35,86,-4,-26,Blocks.ANDESITE);
		p.box(70,-3,-35,86,1,-26,Blocks.AIR);
		p.box(72,-4,-31,73,-4,-20,Blocks.POLISHED_TUFF);
		p.box(72,-3,-31,73,0,-20,Blocks.AIR);
		p.box(75,-3,-36,85,14,-26,Blocks.AIR);
		p.box(77,15,-34,83,30,-28,Blocks.AIR);
		// Daylight reaches the winder through a flush, load-bearing surface grille.
		p.box(76,31,-35,84,31,-27,BEAM);
		p.box(77,31,-34,83,31,-28,GRATE);
		p.box(76,32,-35,84,33,-27,Blocks.AIR);
		for (int x:new int[]{76,84}) for (int z:new int[]{-35,-27}) {
			p.put(x,31,z,STRAP);
			p.put(x,32,z,Blocks.LANTERN);
		}
		for (int y:new int[]{17,24,30}) {
			p.box(77,y,-34,83,y,-34,POST);
			p.box(77,y,-28,83,y,-28,POST);
			p.box(77,y,-33,77,y,-29,BEAM);
			p.box(83,y,-33,83,y,-29,BEAM);
		}
	}

	private static void headframe(KingdomLot p) {
		for (int u:new int[]{76,84}) {
			for (int v:new int[]{-35,-27}) {
				p.box(u,-4,v,u,-2,v,Blocks.POLISHED_TUFF);
				p.box(u,-1,v,u,13,v,POST);
				p.put(u,-1,v,STRAP);
				p.put(u,8,v,BEAM);
				p.put(u,13,v,STRAP);
				p.line(u,5,v,80,1,v,BEAM);
			}
			p.box(u,13,-34,u,13,-28,BEAM);
			p.line(u,5,-35,u,9,-31,OAK);
			p.line(u,9,-31,u,5,-27,OAK);
			p.put(u,1,-27,MARK);
		}
		for (int v:new int[]{-35,-33,-29,-27}) p.box(76,12,v,84,12,v,BEAM);
		p.box(80,10,-36,80,10,-26,OAK);
		p.box(84,-4,-34,86,-3,-29,Blocks.DEEPSLATE_BRICKS);
		p.box(85,-2,-33,85,1,-30,Blocks.POLISHED_TUFF);
		p.box(85,2,-32,85,11,-32,Blocks.IRON_CHAIN);
		p.box(85,12,-33,85,12,-29,POST);
		p.put(85,1,-32,MARK);
		p.put(86,-2,-30,Blocks.LANTERN);
	}

	private static void gear(KingdomLot wheel) {
		// Recessed dark spokes, oak rim and eight copper teeth in front of the axle.
		for (int s:new int[]{-1,1}) {
			wheel.box(-1,10+3*s,0,1,10+3*s,0,OAK);
			wheel.box(3*s,9,0,3*s,11,0,OAK);
			for (int t:new int[]{-1,1}) {
				wheel.put(2*s,10+2*t,0,STRAP);
				wheel.put(s,10+t,-1,BEAM);
				wheel.stair(2*s,10+3*t,0,Blocks.SPRUCE_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
			wheel.put(4*s,10,0,STRAP);
			wheel.put(0,10+4*s,0,STRAP);
		}
		wheel.box(-2,10,-1,2,10,-1,BEAM);
		wheel.box(0,8,-1,0,12,-1,BEAM);
		wheel.put(0,10,0,MARK);
		wheel.shutter(0,10,1,Blocks.SPRUCE_TRAPDOOR);
		wheel.box(-1,6,-1,1,6,-1,BEAM);
		wheel.hanging(0,5,-1);
	}

	private static void cage(KingdomLot p) {
		p.box(78,2,-33,82,2,-29,BEAM);
		p.box(79,2,-32,81,2,-30,Blocks.SPRUCE_PLANKS);
		p.box(78,7,-33,82,7,-29,POST);
		p.box(79,7,-32,81,7,-30,GRATE);
		for (int v:new int[]{-33,-29}) {
			for (int u:new int[]{78,82}) {
				p.box(u,3,v,u,6,v,OAK);
				p.put(u,7,v,STRAP);
				p.box(u,8,v,u,11,v,Blocks.IRON_CHAIN);
			}
			for (int u=79;u<=81;u++) p.across(u,3,v,Blocks.DARK_OAK_FENCE);
		}
		p.box(82,3,-32,82,3,-30,Blocks.DARK_OAK_PLANKS);
		p.hanging(81,6,-29);
		p.hanging(81,6,-33);
		p.box(74,2,-33,77,2,-29,Blocks.SPRUCE_PLANKS);
		p.box(74,3,-32,78,6,-30,Blocks.AIR);
		for (int v:new int[]{-33,-29}) {
			p.box(74,-4,v,74,3,v,POST);
			p.put(74,4,v,Blocks.LANTERN);
			for (int u=75;u<=77;u++) p.across(u,3,v,Blocks.SPRUCE_FENCE);
		}
		p.box(74,-4,-31,74,2,-31,BEAM);
		var ladder=p.at(73,-31,1);
		for (int y=-3;y<=2;y++) ladder.workstation(0,y,0,Blocks.LADDER);
		p.box(73,3,-31,73,5,-31,Blocks.AIR);
	}

	private static void seam(KingdomLot p) {
		// A widened but unfinished stope. The ore narrows to a finger above the last tool cut.
		p.box(88,-4,-38,95,-2,-35,Blocks.TUFF);
		p.box(90,-1,-38,95,0,-36,Blocks.STONE);
		p.box(92,1,-38,95,2,-37,Blocks.ANDESITE);
		p.line(89,-2,-35,93,-2,-35,Blocks.COPPER_ORE);
		p.line(91,0,-36,95,2,-37,Blocks.COPPER_ORE);
		p.put(95,3,-37,Blocks.RAW_COPPER_BLOCK);
		p.put(90,-1,-35,Blocks.LANTERN);
		p.box(86,-5,-24,90,-4,-19,Blocks.ANDESITE);
		p.box(87,-3,-23,89,-3,-21,Blocks.SPRUCE_PLANKS);
		p.put(88,-2,-22,Blocks.RAW_COPPER_BLOCK);
		p.put(89,-2,-21,Blocks.LANTERN);
		p.put(88,-2,-21,Blocks.COPPER_ORE);
		p.put(89,-2,-22,Blocks.GRANITE_SLAB);
	}
}
