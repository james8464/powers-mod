package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Four bays on alternate galleries. The inward windows are over the stair void.
 * Only the doors on the landings lead into the rooms. */
final class CinderWatch {
	private CinderWatch() {}

	static void paint(KingdomCanvas c) {
		for (int n=1;n<=4;n++) {
			boolean east=n%2==1;
			if (east ? !c.near(31,65,51,86) : !c.near(-7,76,13,97)) continue;
			int floor=-11*n;
			var room=new KingdomCanvas(c.index,c.minX,c.minZ,(x,h,z,b)-> c.state(x,h+floor,z,b));
			var p=east ? new KingdomLot(room,32,71,1) : new KingdomLot(room,12,91,3);
			shell(p,n>2);
			switch (n) {
				case 1 -> armoury(p);
				case 2 -> inspection(p);
				case 3 -> bunks(p);
				case 4 -> furnace(p);
			}
		}
	}

	private static void shell(KingdomLot p,boolean deep) {
		// Only the two rooms below the old floor need a new outer lining.
		if (deep) {
			p.box(-6,-2,-19,15,-2,0,Blocks.BEDROCK);
			p.box(-6,10,-19,15,10,0,Blocks.BEDROCK);
			p.box(-6,-1,-19,15,9,-19,Blocks.BEDROCK);
			for (int x : new int[]{-6,15}) p.box(x,-1,-18,x,9,0,Blocks.BEDROCK);
		}
		p.box(-5,-1,-18,14,0,0,Blocks.TUFF_BRICKS);
		p.box(-5,9,-18,14,9,0,Blocks.TUFF_BRICKS);
		p.box(-5,1,-18,14,8,-18,Blocks.TUFF_BRICKS);
		p.box(-5,1,-1,14,8,0,Blocks.TUFF_BRICKS);
		for (int x : new int[]{-5,14}) p.box(x,1,-17,x,8,-2,Blocks.TUFF_BRICKS);
		p.box(-4,1,-17,13,8,-2,Blocks.AIR);
		p.box(-4,0,-17,13,0,-2,Blocks.DARK_OAK_PLANKS);
		p.box(-1,0,-16,1,0,0,Blocks.POLISHED_TUFF);
		p.box(-1,1,-2,1,4,1,Blocks.AIR);
		p.box(-2,5,0,2,5,1,Blocks.POLISHED_TUFF);
		p.put(0,5,1,Blocks.CHISELED_COPPER.waxed().exposed());
		for (int s : CrownLandmarks.SIDES) {
			p.box(2*s,1,0,2*s,4,1,Blocks.POLISHED_TUFF);
			p.corbel(s,4,1,Blocks.TUFF_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
		}
		for (int u : new int[]{-4,4,13}) {
			p.box(u,7,-17,u,7,-2,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int v : new int[]{-17,-2}) p.box(u,1,v,u,7,v,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		for (int v : new int[]{-6,-14}) {
			p.box(-4,7,v,13,7,v,Blocks.SPRUCE_WOOD);
			p.box(4,1,v,4,6,v,Blocks.STRIPPED_SPRUCE_LOG);
			for (int u : new int[]{0,9}) {
				p.put(u,6,v,Blocks.IRON_CHAIN);
				p.hanging(u,5,v);
			}
		}
		for (int u : new int[]{7,12}) {
			p.box(u-1,1,-1,u+1,6,0,Blocks.POLISHED_TUFF);
			p.box(u-1,2,-1,u+1,5,1,Blocks.AIR);
			for (int x=u-1;x<=u+1;x++) for (int h=2;h<=5;h++)
				p.across(x,h,0,Blocks.IRON_BARS);
			p.box(u-1,1,1,u+1,1,1,Blocks.STONE_BRICK_SLAB);
		}
	}

	private static void armoury(KingdomLot p) {
		// Empty uniforms on pegs. One is already missing its helmet.
		for (int u : new int[]{-2,1,6,9,12}) {
			p.box(u,1,-16,u,4,-16,Blocks.STRIPPED_DARK_OAK_LOG);
			p.put(u,1,-15,Blocks.POLISHED_BLACKSTONE);
			p.put(u,2,-15,Blocks.WOOL.yellow());
			p.put(u,3,-15,Blocks.CHISELED_COPPER.waxed().unaffected());
			if (u!=6) p.put(u,4,-15,Blocks.GOLD_BLOCK);
			p.shutter(u-1,3,-15,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(u+1,3,-15,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(6,1,-10,10,1,-9,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(6,2,-10,Blocks.LANTERN);
		p.put(9,2,-9,Blocks.GOLD_BLOCK);
		p.put(11,1,-9,Blocks.SMITHING_TABLE);
		p.put(12,1,-9,Blocks.ANVIL);
		p.put(12,1,-10,Blocks.WATER_CAULDRON);
		p.workstation(-3,1,-5,Blocks.LOOM);
		p.put(-3,1,-6,Blocks.WOOL.yellow());
		p.put(-3,2,-6,Blocks.WOOL.white());
	}

	private static void inspection(KingdomLot p) {
		for (int u=-3;u<=12;u++) {
			p.box(u,1,-17,u,5,-17,u%4==0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.BOOKSHELF);
			p.put(u,6,-17,Blocks.SPRUCE_SLAB);
		}
		p.box(-3,1,-11,3,1,-11,Blocks.DARK_OAK_PLANKS);
		p.workstation(0,1,-11,Blocks.LECTERN);
		p.put(-2,2,-11,Blocks.LANTERN);
		p.put(2,2,-11,Blocks.POTTED_WITHER_ROSE);
		p.stair(0,1,-13,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		var cabinet=p.at(-4,-8,3);
		for (int u=-2;u<=2;u++) {
			cabinet.workstation(u,1,0,Blocks.BARREL);
			cabinet.put(u,2,0,Blocks.STRIPPED_SPRUCE_WOOD);
			cabinet.put(u,3,0,Blocks.BOOKSHELF);
			cabinet.put(u,4,0,Blocks.DARK_OAK_SLAB);
		}
		cabinet.put(-1,3,0,Blocks.CHISELED_COPPER.waxed().exposed());
		cabinet.put(-1,4,0,Blocks.LANTERN);
		p.box(6,1,-11,11,1,-9,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(7,2,-10,Blocks.GILDED_BLACKSTONE);
		p.put(9,2,-10,Blocks.OBSIDIAN);
		p.put(10,2,-10,Blocks.SOUL_LANTERN);
		for (int u=6;u<=11;u++) {
			p.across(u,2,-9,Blocks.IRON_BARS);
			p.across(u,3,-9,Blocks.IRON_BARS);
			p.put(u,4,-9,Blocks.DARK_OAK_SLAB);
			if (u%2==0) p.put(u,1,-4,Blocks.BARREL);
		}
	}

	private static void bunks(KingdomLot p) {
		for (int u : new int[]{-3,1,6,10}) {
			p.box(u,1,-13,u,5,-13,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(u,1,-17,u,5,-17,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(u,3,-16,u,3,-14,Blocks.SPRUCE_PLANKS);
			p.box(u,6,-17,u,6,-13,Blocks.DARK_OAK_SLAB);
			p.shutter(u,1,-12,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(u,4,-12,Blocks.SPRUCE_TRAPDOOR);
			var side=p.at(u+1,-13,3);
			for (int h=1;h<=4;h++) side.workstation(0,h,0,Blocks.LADDER);
			for (int h : new int[]{1,4}) {
				p.put(u, h,-16,Blocks.WOOL.white());
				p.box(u,h,-15,u,h,-14,Blocks.WOOL.yellow());
				p.put(u,h+1,-16,Blocks.CARPET.white());
			}
			p.put(u+1,1,-16,Blocks.BARREL);
			p.put(u+1,2,-16,Blocks.LANTERN);
			p.put(u,1,-10,Blocks.CARPET.yellow());
			p.put(u+1,1,-10,Blocks.CARPET.white());
		}
		for (int v=-11;v<=-5;v++) {
			p.put(-4,1,v,Blocks.SPRUCE_PLANKS);
			p.put(-4,2,v,Blocks.WOOL.yellow());
			p.put(-4,4,v,Blocks.SPRUCE_SLAB);
		}
		p.put(-4,3,-8,Blocks.LANTERN);
		p.put(-4,3,-10,Blocks.FLOWER_POT);
		p.box(6,1,-8,10,1,-7,Blocks.OAK_PLANKS);
		for (int u=6;u<=10;u++) {
			p.stair(u,1,-9,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.stair(u,1,-6,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		}
		p.put(8,2,-8,Blocks.FLOWER_POT);
		p.put(12,1,-5,Blocks.SMOKER);
		p.put(12,1,-6,Blocks.CRAFTING_TABLE);
		p.put(12,1,-7,Blocks.BARREL);
	}

	private static void furnace(KingdomLot p) {
		p.box(6,1,-17,12,8,-13,Blocks.DEEPSLATE_BRICKS);
		p.box(7,1,-13,11,4,-13,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(8,2,-14,10,3,-14,Blocks.SHROOMLIGHT);
		for (int u=8;u<=10;u++) {
			p.workstation(u,1,-13,Blocks.BLAST_FURNACE);
			for (int h=2;h<=3;h++) p.across(u,h,-13,Blocks.IRON_BARS);
		}
		p.box(6,0,-12,12,0,-5,Blocks.POLISHED_DEEPSLATE);
		p.box(6,5,-12,12,5,-12,Blocks.DEEPSLATE_TILE_SLAB);
		for (int u : new int[]{6,12}) {
			p.box(u,1,-12,u,4,-12,Blocks.POLISHED_BLACKSTONE);
			p.put(u,4,-12,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.corbel(u,4,-11,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(9,7,-12,9,8,-7,Blocks.DARK_OAK_WOOD);
		p.box(9,4,-9,9,6,-9,Blocks.IRON_CHAIN);
		p.hanging(9,3,-9);
		p.box(13,1,-11,13,1,-5,Blocks.POLISHED_DEEPSLATE);
		p.put(13,2,-10,Blocks.BARREL);
		p.put(13,2,-9,Blocks.BARREL);
		p.put(13,2,-7,Blocks.LANTERN);
		p.put(8,1,-8,Blocks.ANVIL);
		p.put(10,1,-8,Blocks.WATER_CAULDRON);
		p.put(12,1,-11,Blocks.SMITHING_TABLE);
		p.box(-3,1,-16,-1,2,-14,Blocks.COAL_BLOCK);
		p.box(-2,3,-16,-1,3,-15,Blocks.COAL_BLOCK);
		p.put(-3,1,-8,Blocks.BARREL);
		p.put(-3,2,-8,Blocks.LANTERN);
	}
}
