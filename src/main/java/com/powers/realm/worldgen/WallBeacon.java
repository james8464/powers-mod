package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** Tidehaven's tapered shell and glazed lantern, above the south wall. */
final class WallBeacon {
	private static final Block BRASS = CUT_COPPER.waxed().exposed();
	private static final Block PATINA = CUT_COPPER.waxed().weathered();
	private static final int[] SIDES = {-1, 1};

	private WallBeacon() {}

	/** The lamp and signal desk face south. The lower window lights
	 * the tide chart and sits between the two shelves of logs. */
	static void chartDesk(KingdomLot p) {
		for (int side : SIDES) {
			p.box(3*side,21,5,3*side,26,5,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(2*side,23,5,2*side,25,5,Blocks.BOOKSHELF);
			p.box(3*side,26,3,3*side,26,5,Blocks.DARK_OAK_WOOD);
			p.corbel(3*side,25,4,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			p.hanging(3*side,25,3);
			p.box(2*side,20,4,2*side,20,5,BRASS);
			p.put(side,20,4,Blocks.WOOL.blue());
			p.box(side,23,6,side,26,6,Blocks.STRIPPED_SPRUCE_WOOD);
			p.shutter(3*side,22,4,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(-3,26,5,3,26,5,Blocks.DARK_OAK_WOOD);
		p.box(-1,25,5,1,25,5,Blocks.SPRUCE_SLAB);
		p.put(0,20,4,Blocks.WOOL.white());
		p.box(-2,21,5,2,21,5,Blocks.SPRUCE_PLANKS);
		p.workstation(-2,22,5,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(1,22,5,Blocks.LECTERN);
		p.put(-1,22,5,Blocks.CARPET.lightBlue());
		p.put(0,22,5,Blocks.CARPET.white());
		p.put(2,22,5,Blocks.LANTERN);
		p.workstation(-4,21,4,Blocks.BARREL);
		p.workstation(4,21,4,Blocks.BARREL);
		p.put(4,22,4,Blocks.POTTED_CORNFLOWER);
	}

	static void paint(KingdomLot p) {
		for(int h=0;h<34;h++) {
			int radius=8-h/12;
			Block b=h<4 ? DARK_PRISMARINE : h/6%2==1 ? QUARTZ_BRICKS : PATINA;
			// The open core leaves room for a stair around the signal shaft.
			for (int u=-radius;u<=radius;u++) {
				int edge=CrownLandmarks.chord(radius,u);
				if (Math.abs(u)>=radius-1) p.box(u,21+h,-edge,u,21+h,edge,b);
				else {
					int inner=CrownLandmarks.chord(radius-1,u);
					p.box(u,21+h,inner,u,21+h,edge,b);
					p.box(u,21+h,-edge,u,21+h,-inner,b);
				}
			}
		}
		// Cut the lights after the masonry. The first course above each sill
		// sets its radius, since the second row sits exactly at the taper.
		for(int h=3;h<34;h+=8) {
			int radius=8-(h+1)/12;
			for(int turn=0;turn<4;turn++) {
				if (h==3 && turn==1) continue; // The west porch occupies this bay.
				var w=p.at(0,0,turn);
				w.box(-1,22+h,radius,1,25+h,radius,DARK_PRISMARINE);
				w.box(0,22+h,radius-1,0,24+h,radius-1,SEA_LANTERN);
				w.box(0,22+h,radius,0,24+h,radius,STAINED_GLASS.lightBlue());
				w.box(-1,21+h,radius+1,1,21+h,radius+1,QUARTZ_SLAB);
			}
		}
		WallGuilds.disk(p,55,7,BRASS);
		WallGuilds.disk(p,56,8,PRISMARINE_BRICKS);
		for(int s:SIDES) {
			p.box(4*s,57,-4,4*s,66,-4,DARK_PRISMARINE);
			p.box(4*s,57,4,4*s,66,4,DARK_PRISMARINE);
			p.box(-5,57,s*5,5,57,s*5,BRASS);
			for(int x=-4;x<=4;x++) for(int h=58;h<=65;h++) {
				if(Math.abs(x)==4) continue;
				p.put(x,h,4*s,x==0?BRASS:STAINED_GLASS.lightBlue());
				p.put(4*s,h,x,x==0?BRASS:STAINED_GLASS.lightBlue());
			}
		}
		for(int h=57;h<=65;h++) WallGuilds.disk(p,h,h==65 ? 3:2,h==57 || h==65 ? BRASS:OCHRE_FROGLIGHT);
		for(int h=0;h<9;h++) WallGuilds.disk(p,66+h,h==0?7:Math.max(1,CrownLandmarks.chord(6,Math.min(h-1,6))),
				h==0 || h==7 ? BRASS:CUT_COPPER.waxed().oxidized());
		p.box(0,75,0,0,78,0,DARK_OAK_FENCE);
	}
}
