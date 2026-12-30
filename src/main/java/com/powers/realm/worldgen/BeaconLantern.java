package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.LIGHTNING_ROD;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_SLAB;

/** The stair tower doubles as the tide signal. Each flight returns to a view of the shore. */
final class BeaconLantern {
	private static final Block PATINA=CUT_COPPER.waxed().weathered(), SHELL=DEEPSLATE_BRICKS;
	private static final int[] BOTH={-1,1};

	private BeaconLantern() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,36,-29,0);
		p.box(-9,1,-9,9,36,9,AIR);
		for (int i=0;i<4;i++) facade(p.at(0,0,i));
		for (int h=0;h<60;h+=12) {
			boolean north=h%24==0;
			var flight=p.at(0,0,north?0:2);
			flight.box(-8,h,7,8,h,8,STONE_BRICKS);
			flight.box(-8,h,6,h==0?8:4,h,6,STONE_BRICKS);
			for (int s=-8;s<=8;s++) flight.put(s,h,7,s%5==0?OCHRE_FROGLIGHT:POLISHED_ANDESITE);
			for (int j=1;j<=12;j++) {
				int y=h+j,z=6-j;
				flight.box(-8,y-1,z,-5,y-1,z,POLISHED_DEEPSLATE);
				for (int x=-8;x<=-5;x++) flight.stair(x,y,z,POLISHED_ANDESITE_STAIRS,NORTH);
				flight.box(-4,y-1,z,-4,y+1,z,TUFF_BRICKS);
				flight.put(-4,y+2,z,j==4 || j==11?OCHRE_FROGLIGHT:TUFF_BRICK_SLAB);
			}
			flight.box(-3,h,5,3,h+1,5,TUFF_BRICKS);
			for (int x=-3;x<=3;x++) flight.across(x,h+2,5,IRON_BARS);
		}
		// Four doors open onto the stair landings. The southern thresholds clear
		// both the tuff plinth and the old wall behind it.
		p.box(-7,1,9,-5,5,12,AIR);
		p.box(-7,0,9,-5,0,12,SMOOTH_STONE);
		p.box(-1,13,-12,1,16,-9,AIR);
		p.box(-1,12,-11,1,12,-9,STONE_BRICKS);
		for (int h:new int[]{24,36}) {
			int z=h==24?7:-7;
			p.box(-11,h,z-1,-8,h,z+1,POLISHED_ANDESITE);
			p.box(-12,h+1,z-1,-8,h+4,z+1,AIR);
		}
		for (int s:BOTH) {
			p.box(s*3,0,-3,s*3,63,3,DEEPSLATE_TILES);
			p.box(-2,0,s*3,2,63,s*3,STAINED_GLASS.orange());
			for (int h=4;h<60;h+=6) p.box(-2,h,s*3,2,h,s*3,PATINA);
		}
		p.box(0,0,0,0,63,0,OCHRE_FROGLIGHT);
		p.box(-8,60,-8,8,60,-7,IRON_BLOCK);
		p.box(-4,60,-6,-4,60,0,IRON_BLOCK);
		for (int v=-5;v<=1;v++) p.at(-4,0,0).put(0,61,v,DEEPSLATE_BRICKS);
		p.box(-3,60,-6,8,60,8,IRON_BLOCK);
		p.box(-8,60,1,-3,60,8,IRON_BLOCK);
		for (int h=0;h<3;h++) p.box(-10+h,65+h,-10+h,10-h,65+h,10-h,h==1?PATINA:DEEPSLATE_TILES);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-4,68,4,4,69,4,PATINA);
			f.box(-3,69,3,3,72,3,STAINED_GLASS.orange());
			f.box(-3,72,3,3,72,3,IRON_BLOCK);
			for (int s:BOTH) f.box(s*3,68,3,s*3,71,3,POLISHED_BLACKSTONE);
		}
		p.box(-2,68,-2,2,71,2,OCHRE_FROGLIGHT);
		p.box(-4,73,-4,4,73,4,DEEPSLATE_TILE_SLAB);
		p.box(-2,73,-2,2,74,2,PATINA);
		p.box(0,75,0,0,78,0,IRON_BARS);
		p.put(0,79,0,LIGHTNING_ROD.waxed().unaffected());
	}

	private static void facade(KingdomLot p) {
		p.box(-9,1,9,9,60,9,STONE_BRICKS);
		for (int y=0;y<60;y+=12) {
			p.box(-9,y+1,9,9,y+2,10,SHELL);
			p.box(-9,y+11,9,9,y+11,10,POLISHED_TUFF);
			p.box(-9,y+12,9,9,y+12,10,SMOOTH_STONE);
			for (int x=-6;x<=6;x+=6) {
				p.box(x-1,y+4,9,x+1,y+9,9,STAINED_GLASS.lightBlue());
				p.put(x,y+4,9,OCHRE_FROGLIGHT);
				for (int s:BOTH) {
					p.box(x+2*s,y+3,10,x+2*s,y+10,10,POLISHED_TUFF);
					p.stair(x+s,y+3,10,STONE_BRICK_STAIRS,NORTH);
					p.corbel(x+s,y+10,10,STONE_BRICK_STAIRS,NORTH);
				}
			}
		}
		for (int s:BOTH) {
			p.box(9*s,1,9,9*s,64,10,SHELL);
			p.box(s*8,38,10,s*8,59,10,PATINA);
			p.box(s*9,59,9,s*9,64,9,IRON_BLOCK);
		}
		p.box(-10,58,10,10,58,10,PATINA);
		p.box(-11,59,10,11,60,11,SHELL);
		for (int n=-8;n<=8;n++) {
			p.across(n,61,9,IRON_BARS);
			if (n%4==0) {
				p.box(n,61,9,n,64,9,POLISHED_TUFF);
				p.put(n,63,9,SEA_LANTERN);
			}
		}
	}
}
