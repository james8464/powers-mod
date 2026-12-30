package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LEVER;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** A glass lift between two jaw-shaped vanes. White guides the eye, amber marks the live contact. */
final class BeaconChamber {
	private static final Block BRASS=CUT_COPPER.waxed().exposed(), CASING=POLISHED_ANDESITE;
	private static final Block DARK=DEEPSLATE_TILES, SKY=STAINED_GLASS.lightBlue();
	private static final int[] SIDES={-1,1};

	private BeaconChamber() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		if (!c.near(-15,-18,15,14)) return;
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			for (int r=0;r<=5;r++) {
				int reach=10-r;
				f.box(-2,1+r,reach-2,2,1+r,reach,IRON_BLOCK);
				f.box(-1,1+r,reach-1,1,1+r,reach-1,SEA_LANTERN);
				f.stair(-2,1+r,reach,POLISHED_ANDESITE_STAIRS,NORTH);
				f.stair(2,1+r,reach,POLISHED_ANDESITE_STAIRS,NORTH);
				f.put(0,1+r,reach,r==5?BRASS:DARK);
			}
			for (int a=-2;a<=2;a++) {
				f.box(a,1,2,a,5,2,STAINED_GLASS.orange());
				f.put(a,6,2,BRASS);
				f.put(a,7,3,IRON_BLOCK);
				f.put(a,8,3,GLASS);
				f.put(a,9,3,GLASS);
				f.put(a,10,3,GLASS);
				f.put(a,11,3,IRON_BLOCK);
				f.across(a,12,3,IRON_BARS);
			}
			f.box(-1,1,1,1,5,1,OCHRE_FROGLIGHT);
			f.box(-1,1,3,1,1,4,POLISHED_DEEPSLATE);
			for (int x:SIDES) {
				f.box(3*x,7,3,3*x,12,3,CASING);
				f.put(x*3,8,3,SEA_LANTERN);
				f.box(x*3,13,3,x*3,19,3,IRON_CHAIN);
				f.box(x*3,19,3,x*3,20,3,IRON_BLOCK);
			}
			f.box(-3,20,3,3,20,3,IRON_BLOCK);
			f.box(-2,19,3,2,19,3,SEA_LANTERN);
			f.box(-1,21,3,1,21,3,BRASS);
			f.box(0,22,3,0,31,3,IRON_CHAIN);
			f.box(0,32,3,0,34,3,DARK);
			f.box(-3,34,3,3,34,3,CASING);
		}
		c.box(-2,7,-2,2,7,2,IRON_BLOCK);
		c.box(-1,7,-1,1,7,1,PEARLESCENT_FROGLIGHT);
		c.box(-2,11,-2,2,11,2,SKY);
		c.box(-2,12,-2,2,12,2,DARK);
		c.put(0,12,0,SEA_LANTERN);
		c.box(-2,19,-2,2,20,2,DARK);
		c.box(-1,18,-1,1,19,1,OCHRE_FROGLIGHT);
		for (int y=13;y<=17;y++) c.put(0,y,0,END_ROD);
		for (int sign:SIDES) {
			wing(p.at(0,0,sign<0?1:3));
			for (int i:new int[]{-1,1}) {
				c.state(sign*3,3,i,END_ROD.defaultBlockState()
						.setValue(BlockStateProperties.FACING,sign>0?EAST:WEST));
				c.state(i,3,sign*3,END_ROD.defaultBlockState()
						.setValue(BlockStateProperties.FACING,sign>0?SOUTH:NORTH));
			}
		}
		console(c,p);
	}

	private static void wing(KingdomLot p) {
		for (int z=4;z<=14;z++) {
			int width=z>12?2:z>10?3:z<7?2:4;
			int y=11+Math.max(0,z-7)/2;
			for (int x=-width;x<=width;x++) {
				boolean rim=Math.abs(x)==width;
				p.box(x,y-1,z,x,y,z,rim?CASING:IRON_BLOCK);
				if (rim) {
					p.put(x,y-2,z,DARK);
					p.put(x,y+1,z,SMOOTH_STONE_SLAB);
				} else if (x==0) {
					p.put(x,y,z,SEA_LANTERN);
					p.put(x,y+1,z,SKY);
				}
			}
			if (z%3==1) for (int s:SIDES) {
				p.box(s,8,z,s,y-2,z,END_ROD);
				p.put(s,7,z,OCHRE_FROGLIGHT);
				p.put(s,6,z,BRASS);
			}
		}
		for (int v:new int[]{12,13}) {
			p.box(-1,1,v,1,10,v,CASING);
			p.box(0,2,v,0,9,v,SEA_LANTERN);
			p.box(-2,1,v,2,2,v,DARK);
			p.box(-2,10,v,2,12,v,IRON_BLOCK);
			p.put(0,11,v,BRASS);
		}
		p.box(-2,12,14,2,15,14,DARK);
		p.box(-1,13,14,1,14,14,SEA_LANTERN);
		p.box(0,15,14,0,16,14,BRASS);
	}

	private static void console(KingdomCanvas c,KingdomLot p) {
		c.box(-6,1,-14,6,1,-14,CASING);
		c.box(-3,2,-14,3,3,-14,STAINED_GLASS.gray());
		c.box(-3,4,-14,3,4,-14,IRON_BLOCK);
		for (int s:SIDES) {
			c.box(4*s,1,-14,4*s,4,-14,IRON_BLOCK);
			c.box(4*s,2,-14,4*s,3,-14,SEA_LANTERN);
			c.box(2*s,1,-18,4*s,1,-18,POLISHED_DEEPSLATE);
			c.put(3*s,1,-18,CHISELED_TUFF_BRICKS);
			c.box(s*6,1,-14,s*6,2,-14,DARK);
			p.put(5*s,2,-14,SMOOTH_STONE_SLAB);
		}
		for (int x=-2;x<=2;x++) {
			c.put(x,1,-14,x==0?BRASS:IRON_BLOCK);
			c.state(x,1,-15,LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
					.setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH));
		}
		c.put(0,2,-14,STAINED_GLASS.orange());
		c.box(0,0,-13,0,0,-11,STAINED_GLASS.orange());
		c.box(0,0,-21,0,0,-19,OCHRE_FROGLIGHT);
	}
}
