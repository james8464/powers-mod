package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The lapidary's ground floor, from the backlit master lens to the grinding wheel. */
final class NightglassOptics {
	private NightglassOptics() {}

	static void fit(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.DEEPSLATE_TILES);
		for(int x=-3;x<=3;x++) {
			int arm=3-Math.abs(x);
			p.box(x,0,1-arm,x,0,1+arm,Blocks.POLISHED_TUFF);
			p.put(x,0,1-arm,Blocks.CUT_COPPER.waxed().exposed());
			p.put(x,0,1+arm,Blocks.CUT_COPPER.waxed().exposed());
		}
		p.put(0,0,1,Blocks.SEA_LANTERN);
		p.box(-4,1,-5,4,5,-5,Blocks.DEEPSLATE_BRICKS);
		p.box(-1,2,-5,1,4,-5,Blocks.SEA_LANTERN);
		p.box(-2,2,-4,2,4,-4,p.c.glass);
		p.box(-1,3,-4,1,3,-4,Blocks.STAINED_GLASS.lightBlue());
		p.box(0,2,-4,0,4,-4,Blocks.STAINED_GLASS.lightBlue());
		// The master lens sits between two brass jaws. The copper leadwork
		// leaves a clear centre for the backlight to shine through.
		p.put(0,3,-4,Blocks.GLASS);
		p.box(-2,1,-4,2,1,-4,Blocks.DARK_OAK_PLANKS);
		p.box(-2,5,-4,2,5,-4,m.post());
		for (int s:CrownLandmarks.SIDES) {
			for (int dy:new int[]{-1,1}) p.put(s,3+dy,-4,Blocks.COPPER_GRATE.waxed().exposed());
			p.put(s*2,3,-4,Blocks.CHISELED_COPPER.waxed().exposed());
			p.stair(s*2,2,-4,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			p.corbel(s*2,4,-4,Blocks.POLISHED_BLACKSTONE_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			p.box(s,5,-3,s,5,4,Blocks.DARK_OAK_LOG);
		}
		p.box(-2,1,-3,1,1,-3,Blocks.DARK_OAK_PLANKS);
		p.workstation(-2,1,-3,Blocks.BARREL);
		p.put(-2,2,-3,Blocks.LANTERN);
		p.put(-1,2,-3,Blocks.CARPET.blue());
		p.put(0,2,-3,Blocks.CARPET.lightBlue());
		p.workstation(1,1,-3,Blocks.SMITHING_TABLE);
		p.workstation(3,1,-4,Blocks.BLAST_FURNACE);
		p.put(3,2,-4,Blocks.SHROOMLIGHT);
		p.shutter(3,2,-3,Blocks.IRON_TRAPDOOR);
		p.box(3,3,-4,3,5,-4,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.corbel(3,3,-3,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.NORTH);
		for (int z:new int[]{0,3}) {
			p.box(-2,1,z,-2,5,z,m.foot());
			p.put(-2,2,z,Blocks.CHISELED_TUFF_BRICKS);
			p.put(-2,4,z,Blocks.CHISELED_COPPER.waxed().exposed());
		}
		p.box(-2,5,-1,-2,5,4,m.post());
		p.box(-2,1,1,-2,1,2,m.timber());
		p.at(-2,1,1).across(0,2,0,Blocks.STAINED_GLASS_PANE.blue());
		p.at(-2,2,1).across(0,2,0,Blocks.STAINED_GLASS_PANE.lightBlue());
		p.box(4,1,-1,4,4,3,m.foot());
		p.box(4,2,0,4,3,2,Blocks.SEA_LANTERN);
		p.box(3,2,0,3,3,0,Blocks.STAINED_GLASS.blue());
		p.box(3,2,1,3,3,1,Blocks.STAINED_GLASS.lightBlue());
		p.box(3,2,2,3,3,2,Blocks.STAINED_GLASS.white());
		p.box(2,1,0,3,1,2,Blocks.DARK_OAK_PLANKS);
		p.box(3,4,0,3,4,2,Blocks.CUT_COPPER.waxed().exposed());
		for (int z:new int[]{0,2}) {
			p.put(3,3,z,Blocks.COPPER_GRATE.waxed().exposed());
			p.put(2,2,z,Blocks.CARPET.blue());
		}
		p.workstation(2,2,1,Blocks.GRINDSTONE);
		p.workstation(2,1,4,Blocks.BARREL);
		p.put(3,1,4,Blocks.STONECUTTER);
	}
}
