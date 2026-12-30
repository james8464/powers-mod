package com.powers.realm.worldgen;

import static com.powers.realm.worldgen.IrisfallHouse.BARK;
import static com.powers.realm.worldgen.IrisfallHouse.MILK;
import static com.powers.realm.worldgen.IrisfallHouse.OAK;
import static com.powers.realm.worldgen.IrisfallHouse.PEARL;
import static com.powers.realm.worldgen.IrisfallHouse.PINK;
import static com.powers.realm.worldgen.IrisfallHouse.PLUM;
import static com.powers.realm.worldgen.IrisfallHouse.SIDES;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ALLIUM;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.CHERRY_FENCE;
import static net.minecraft.world.level.block.Blocks.CHERRY_SLAB;
import static net.minecraft.world.level.block.Blocks.CHERRY_STAIRS;
import static net.minecraft.world.level.block.Blocks.CHERRY_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DECORATED_POT;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_WALL;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_GRANITE;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.PURPUR_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.WHITE_TULIP;

/** The invitation house sends its letters down the valley from the east eaves. */
final class IrisfallLoft {
	private IrisfallLoft() {}

	static void paint(KingdomLot p) {
		if (p.near(4,-10,13,-2)) loft(p.at(9,-6,3));
		if (p.near(9,1,13,5)) flues(p.at(9,3,3));
		if (p.near(-12,-14,12,-11)) terrace(p.at(0,-10,2));
	}

	private static void loft(KingdomLot p) {
		// The lean-to cuts into the longer slope just above the hanging lamps.
		p.box(-2,10,0,2,13,1,MILK);
		p.box(-2,9,0,2,9,2,BARK);
		p.box(-1,10,0,1,12,0,PEARL);
		p.box(-1,10,1,1,12,1,STAINED_GLASS.pink());
		p.box(0,10,1,0,13,1,PINK);
		p.box(-1,13,1,1,13,1,OAK);
		p.put(0,14,1,PEARL);
		p.shutter(0,14,2,CHERRY_TRAPDOOR);
		p.box(0,15,-4,0,15,3,PLUM);
		p.box(0,16,-3,0,16,3,CHERRY_SLAB);
		for (int s:SIDES) {
			var in=s<0 ? EAST : WEST;
			p.box(2*s,9,-1,2*s,12,1,OAK);
			p.box(2*s,10,-2,2*s,12,0,PLUM);
			p.corbel(2*s,8,2,DARK_OAK_STAIRS,NORTH);
			p.line(s,8,1,2*s,9,1,BARK);
			for (int x=1;x<=3;x++) {
				int peak=15-x;
				p.box(x*s,peak-1,-3,x*s,peak-1,2,x==3 ? BARK : PINK);
				for (int z=-3;z<=3;z++)
					p.stair(x*s,peak,z,z==3 ? CHERRY_STAIRS : PURPUR_STAIRS,in);
			}
			p.put(s,10,2,DARK_OAK_SLAB);
			p.put(s,12,2,DARK_OAK_SLAB);
			p.shutter(2*s,10,2,CHERRY_TRAPDOOR);
			p.shutter(2*s,11,2,CHERRY_TRAPDOOR);
			p.box(3*s,10,0,3*s,10,2,OAK);
			p.put(3*s,11,2,CHERRY_FENCE);
			p.hanging(3*s,9,2);
			p.put(s,11,0,AIR);
			p.put(s,11,1,AIR);
		}
		p.put(-2,9,3,SPRUCE_SLAB);
		p.put(-1,9,3,SPRUCE_SLAB);
		p.put(1,10,3,SPRUCE_SLAB);
	}

	private static void flues(KingdomLot p) {
		// Broken limewash at the hot end. Two clay pots sit at different heights.
		p.box(-1,13,1,1,14,3,BRICKS);
		p.put(1,12,3,BRICKS);
		p.put(0,12,3,GRANITE);
		p.put(-1,13,3,POLISHED_GRANITE);
		p.put(-1,11,2,GRANITE);
		p.box(0,9,3,0,11,3,CRACKED_STONE_BRICKS);
		for (int s:SIDES) {
			p.corbel(s,14,4,STONE_BRICK_STAIRS,NORTH);
			p.corbel(s*2,14,2,STONE_BRICK_STAIRS,s<0 ? EAST : WEST);
			p.box(2*s,15,1,2*s,15,3,TUFF_BRICK_SLAB);
			p.put(s,15,4,TUFF_BRICK_SLAB);
			int y=s<0 ? 20 : 18;
			p.box(s,17,2,s,y-1,2,BRICK_WALL);
			p.put(s,y,2,DECORATED_POT);
			p.corbel(s,8,4,MOSSY_COBBLESTONE_STAIRS,NORTH);
			p.put(s,9,4,MOSSY_COBBLESTONE_WALL);
			p.put(s,10,4,MOSSY_STONE_BRICK_SLAB);
		}
	}

	private static void terrace(KingdomLot p) {
		// Beneath the potting bench, a stone lip follows the exposed soil seam.
		for (int x=-11;x<=11;x++) {
			int v=x<-8 || x==10 ? 3 : 4;
			p.box(x,-4,v,x,-2,v,x<-5 || x==6 ? MOSSY_COBBLESTONE : TUFF_BRICKS);
			if (v==4) p.put(x,-1,v,x<-3 || x>=7 ? MOSSY_STONE_BRICKS : POLISHED_ANDESITE);
		}
		for (int x:new int[]{-8,-3,4,9}) {
			p.box(x,-3,4,x,0,4,STONE_BRICKS);
			p.put(x,1,4,CHISELED_STONE_BRICKS);
			p.put(x,2,4,x==-3 || x==4 ? LANTERN : STONE_BRICK_SLAB);
		}
		p.box(-7,0,4,-4,0,4,MOSS_BLOCK);
		p.put(-7,1,4,ALLIUM);
		p.put(-6,1,4,FLOWERING_AZALEA_LEAVES);
		p.put(-5,1,4,AZALEA_LEAVES);
		p.put(-4,1,4,WHITE_TULIP);
		p.box(5,0,4,8,0,4,SPRUCE_SLAB);
		p.box(7,0,4,8,0,4,SPRUCE_PLANKS);
		p.put(7,1,4,POTTED_FERN);
		p.put(8,1,4,FLOWER_POT);
		p.put(0,-1,3,COARSE_DIRT);
		p.put(0,-1,4,CHISELED_STONE_BRICKS);
		for (int s:SIDES) {
			p.corbel(4*s,6,1,CHERRY_STAIRS,s<0 ? EAST : WEST);
			p.box(s*3,8,2,s*3,9,2,PLUM);
			p.stair(3*s,10,2,PURPUR_STAIRS,s<0 ? EAST : WEST);
			p.put(s*3,7,2,BARK);
			p.hanging(s*3,6,2);
			p.line(5*s,6,1,7*s,4,1,BARK);
			p.line(5*s,5,1,7*s,3,1,BARK);
			p.shutter(s*6,3,1,CHERRY_TRAPDOOR);
		}
	}
}
