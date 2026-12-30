package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The refuge was a toll arch before the builders enclosed the two watch rooms. */
final class SunrefugeGate {
	private SunrefugeGate() {}
	private static final Block STONE=Blocks.STONE_BRICKS, ROUND=Blocks.COBBLESTONE, MOSS=Blocks.MOSSY_COBBLESTONE;
	private static final Block CHALK=Blocks.POLISHED_DIORITE, EDGE=Blocks.POLISHED_ANDESITE, GOLD=Blocks.CUT_SANDSTONE;
	private static final Block PAD=Blocks.CHISELED_STONE_BRICKS, BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block TRIM=Blocks.CHISELED_COPPER.waxed().unaffected(), BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block LOG=Blocks.DARK_OAK_WOOD, TILE=Blocks.DEEPSLATE_TILE_STAIRS;
	private static final int[] ARC={9,9,8,7,5}, WINGS={6,6,5,5,4,4};

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,34,0);
		for (int s:new int[]{-1,1}) {
			tower(p,s);
			standard(p,s);
			wall(p,s);
		}
		for (int i=-4;i<=4;i++) {
			int u=Math.abs(i),h=ARC[u];
			p.box(i,h,-1,i,11,1,u==0?GOLD:STONE);
			p.box(i,12,-1,i,12,1,Blocks.SPRUCE_PLANKS);
			for (int t:new int[]{-1,1}) {
				p.put(i,h,t,u==0?TRIM:EDGE);
				p.put(i,h,t*2,u==0?Blocks.CHISELED_SANDSTONE:CHALK);
				if (u>1) p.put(i,h+1,t*2,CHALK);
				if (u>0) p.corbel(i,h-1,t*2,Blocks.POLISHED_DIORITE_STAIRS,i<0?WEST:EAST);
				p.put(i,11,t*2,BEAM);
				p.stair(i,12,t*2,TILE,t>0?NORTH:SOUTH);
				p.stair(i,13,t,TILE,t>0?NORTH:SOUTH);
				if (u==3) p.put(i,11,t*3,LOG);
			}
			p.put(i,13,0,Blocks.DEEPSLATE_TILES);
			p.put(i,14,0,Blocks.DEEPSLATE_TILE_SLAB);
		}
		p.box(0,9,-2,0,9,2,TRIM);
		p.put(0,10,2,Blocks.GOLD_BLOCK);
		p.put(0,10,-2,BRASS);
		p.put(0,8,0,Blocks.IRON_CHAIN);
		p.hanging(0,7,0);
		p.box(-3,0,-1,3,0,-1,EDGE);
		p.box(-3,0,1,3,0,1,EDGE);
		p.put(0,0,0,TRIM);
	}

	private static void tower(KingdomLot p,int s) {
		int x=s*7;
		p.box(x-2,1,-2,x+2,12,2,STONE);
		p.box(x-1,13,-1,x+1,13,1,BEAM);
		for (int t:new int[]{-1,1}) {
			for (int u=-1;u<=1;u++) {
				p.put(x+u,1,3*t,u==s?MOSS:ROUND);
				p.stair(x+u,2,3*t,u==0?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_BRICK_STAIRS,t>0?NORTH:SOUTH);
				p.put(x+u,3,2*t,EDGE);
				p.put(x+u,9,2*t,GOLD);
				p.put(x+u,12,2*t,BEAM);
				p.put(x+u,13,2*t,Blocks.SPRUCE_PLANKS);
				p.box(x+u,14,2*t,x+u,15,2*t,Blocks.STAINED_GLASS.yellow());
				p.put(x+u,16,2*t,BEAM);
			}
			p.box(x-1,14,t,x+1,15,t,BEAM);
			p.put(x,14,t,Blocks.OCHRE_FROGLIGHT);
			p.put(x,5,t*2,PAD);
			p.box(x,6,t*2,x,8,t*2,Blocks.COBBLED_DEEPSLATE);
			for (int a:new int[]{-2,2}) {
				p.box(x+a,1,t*3,x+a,4,t*3,a*s<0?ROUND:MOSS);
				p.box(x+a,5,t*3,x+a,9,t*3,EDGE);
				p.put(x+a,6,t*3,CHALK);
				p.stair(x+a,10,t*3,Blocks.STONE_BRICK_STAIRS,t>0?NORTH:SOUTH);
				p.put(x+a,11,t*2,PAD);
				p.box(x+a,12,t*2,x+a,16,t*2,LOG);
				p.corbel(x+a,12,t*3,Blocks.DARK_OAK_STAIRS,t>0?NORTH:SOUTH);
				p.put(x+a,16,t*3,BEAM);
			}
			p.box(x+2*t,13,-1,x+2*t,16,1,BEAM);
			p.box(x+2*t,14,0,x+2*t,15,0,Blocks.STAINED_GLASS.yellow());
		}
		// The roof hips meet below the brass pinnacle. Each row projects
		// one course past the wall, leaving the oak knee braces visible.
		p.box(x-1,14,0,x+1,16,0,BEAM);
		for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) {
			int d=Math.max(Math.abs(a),Math.abs(b)),h=20-d;
			if (d==0) continue;
			p.put(x+a,h-1,b,d==3?LOG:Blocks.DEEPSLATE_TILES);
			if (Math.abs(a)==Math.abs(b)) p.put(x+a,h,b,Blocks.POLISHED_BLACKSTONE);
			else p.stair(x+a,h,b,TILE,Math.abs(a)==d?(a<0?EAST:WEST):(b<0?SOUTH:NORTH));
		}
		p.box(x,17,0,x,19,0,Blocks.DEEPSLATE_TILES);
		p.put(x,20,0,BRASS);
		p.put(x,21,0,Blocks.DARK_OAK_FENCE);
		p.put(x,22,0,Blocks.GOLD_BLOCK);
	}

	private static void standard(KingdomLot p,int s) {
		int x=7*s;
		p.box(x,11,2,x,11,5,LOG);
		p.box(x-2,11,5,x+2,11,5,BEAM);
		p.put(x,11,5,TRIM);
		p.corbel(x,10,3,Blocks.SPRUCE_STAIRS,NORTH);
		p.put(x,10,4,Blocks.IRON_CHAIN);
		for (int u=-1;u<=1;u++) {
			int bottom=u==0?4:5;
			for (int y=bottom;y<=10;y++) {
				boolean hem=y==10 || Math.abs(u)+Math.abs(y-7)==1 || y==bottom;
				p.put(x+u,y,5,hem?Blocks.WOOL.white():Blocks.WOOL.yellow());
			}
		}
		p.put(x,7,5,Blocks.GOLD_BLOCK);
		p.put(x,3,5,Blocks.IRON_CHAIN);
		p.hanging(x,2,5);
	}

	private static void wall(KingdomLot p,int s) {
		for (int d=0;d<WINGS.length;d++) {
			int x=s*(10+d),h=WINGS[d];
			p.box(x,-1,-1,x,h,1,d==2?ROUND:STONE);
			p.box(x,1,1,x,d==3?3:2,1,d==1?MOSS:ROUND);
			p.put(x,h+1,0,Blocks.STONE_BRICK_SLAB);
			p.stair(x,h,1,Blocks.COBBLESTONE_STAIRS,NORTH);
			p.stair(x,h,-1,Blocks.COBBLESTONE_STAIRS,SOUTH);
			if (d==2 || d==5) {
				p.box(x,-1,2,x,h-2,2,EDGE);
				p.stair(x,h-1,2,Blocks.STONE_BRICK_STAIRS,NORTH);
			}
		}
		for (int x=11;x<=13;x++) {
			p.put(s*x,1,3,Blocks.MOSS_BLOCK);
			p.put(s*x,2,3,x==11?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.OAK_LEAVES);
		}
		p.put(s*12,3,3,Blocks.OAK_LEAVES);
		p.put(s*11,1,4,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.stair(s*4,1,3,Blocks.POLISHED_ANDESITE_STAIRS,NORTH);
		p.box(s*4,1,-2,s*4,2,2,ROUND);
		p.put(s*4,3,0,PAD);
		p.put(s*4,4,0,Blocks.LANTERN);
	}
}
