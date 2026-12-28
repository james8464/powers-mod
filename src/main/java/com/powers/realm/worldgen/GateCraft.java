package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Details on the side of a gate facing a traveller. Hand keeps the two facades
 * aligned with the same off-centre tower when crossing from the other side. */
final class GateCraft {
	private GateCraft() {}

	private static void light(KingdomLot p,int x,int y,int z,int length) {
		p.box(x,y,z-2,x,y,z,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(x,y-length+1,z,x,y-1,z,Blocks.IRON_CHAIN);
		p.hanging(x,y-length,z);
	}

	private static void lancet(KingdomLot p,int x,int y,int z,int h,Block frame) {
		p.box(x-1,y,z-2,x+1,y+h,z,p.c.glass);
		p.box(x,y+1,z-2,x,y+h,z-2,p.c.lamp);
		for(int d:new int[]{-1,1}) {
			p.box(x+2*d,y-1,z,x+2*d,y+h,z+1,frame);
			p.corbel(x+d,y+h,z+1,Blocks.DARK_OAK_STAIRS,d<0 ? Direction.WEST : Direction.EAST);
			p.put(x+d,y+h+1,z,p.c.trim);
			p.stair(x+2*d,y+h+1,z+1,p.tiles(),d<0 ? Direction.EAST : Direction.WEST);
		}
		p.box(x-2,y-1,z,x+2,y-1,z+1,frame);
		p.box(x,y,z+1,x,y+h-2,z+1,Blocks.DARK_OAK_FENCE);
		p.box(x-1,y+h+1,z,x+1,y+h+1,z+1,p.c.roof);
		p.put(x,y+h+2,z+1,p.c.accent);
	}

	static void watch(KingdomLot p,int hand) {
		for(int s:new int[]{-1,1}) {
			int x=15*s, crown=35-8*s*hand;
			for(int y=10;y<crown-6;y+=10) {
				lancet(p,x,y,6,5,Blocks.POLISHED_ANDESITE);
				for(int d:new int[]{-1,1}) {
					int pier=x+4*d;
					p.box(pier,y-3,7,pier,y+5,7,Blocks.STONE_BRICKS);
					p.stair(pier,y+6,7,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
					p.corbel(pier,y-4,7,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
				}
			}
			p.box(x-6,crown-2,6,x+6,crown-1,7,p.c.timber);
			for(int d=-5;d<=5;d+=2) {
				p.corbel(x+d,crown-3,7,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				p.put(x+d,crown,7,Blocks.POLISHED_ANDESITE);
			}
			p.box(x-3,crown-8,6,x+3,crown-3,6,Blocks.DARK_OAK_PLANKS);
			for(int d=-2;d<=2;d+=2) p.box(x+d,crown-7,6,x+d,crown-5,6,Blocks.IRON_BARS);
			light(p,x,9,8,3);
			p.box(x-2,8,6,x+2,8,7,p.c.roof);
			p.box(10*s,8,5,10*s,31,6,p.c.timber);
			p.box(10*s,14,7,10*s,23,7,p.cloth());
			p.put(10*s,20,7,Blocks.GOLD_BLOCK);
		}
	}

	static void silk(KingdomLot p,int hand) {
		for(int s:new int[]{-1,1}) {
			int x=17*s,y=29+s*hand*4;
			lancet(p,x,y-5,5,4,Blocks.SMOOTH_SANDSTONE);
			p.box(x-5,y+1,5,x+5,y+1,7,Blocks.CUT_SANDSTONE);
			for(int i=-5;i<=5;i++) {
				p.stair(x+i,y+2,7,p.tiles(),Direction.NORTH);
				if(i%2!=0) p.corbel(x+i,y,7,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
			}
			for(int i=-4;i<=4;i++) {
				int drop=14+(i*i)/9;
				Block dye=i%3==0 ? Blocks.WOOL.yellow() : p.cloth();
				p.box(x+i,drop,6,x+i,18,6,dye);
				p.box(x+i,drop-1,7,x+i,drop,7,dye);
				p.put(x+i,drop-2,7,Blocks.WOOL.white());
			}
			light(p,x,15,9,4);
			p.box(11*s,1,5,11*s,21,6,p.c.base);
			p.box(11*s,6,7,11*s,18,7,Blocks.STRIPPED_ACACIA_WOOD);
			p.box(10*s,21,6,12*s,21,7,p.c.roof);
		}
	}

	static void sun(KingdomLot p) {
		for(int s:new int[]{-1,1}) {
			for(int u:new int[]{10,12,22}) {
				int x=u*s,h=u==10 ? 33 : 19;
				p.box(x-1,1,5,x+1,3,7,p.c.base);
				p.box(x,4,5,x,h-2,6,Blocks.QUARTZ_PILLAR);
				p.box(x-1,h-2,5,x+1,h-1,7,p.c.trim);
				p.put(x,h-2,8,p.c.accent);
			}
			for(int a=12;a<=23;a++) {
				int rise=21-Math.abs(a-17)/2;
				p.box(s*a,17,5,s*a,rise,6,Blocks.CUT_SANDSTONE);
				p.put(s*a,rise+1,6,p.c.roof);
				if(a%2==0) p.put(s*a,16,5,Blocks.CHISELED_SANDSTONE);
			}
			light(p,17*s,17,6,5);
			p.line(5*s,37,5,0,41,5,p.c.accent);
			p.box(6*s,36,6,6*s,44,6,Blocks.QUARTZ_PILLAR);
		}
		p.box(-3,42,0,3,42,1,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-2,38,0,2,40,1,Blocks.RAW_GOLD_BLOCK);
		p.box(0,37,0,0,42,0,Blocks.GOLD_BLOCK);
	}

	static void bough(KingdomLot p) {
		for(int s:new int[]{-1,1}) {
			p.box(s*12,6,4,s*12,34,5,Blocks.DARK_OAK_LOG);
			for(int i=0;i<10;i++) {
				int x=s*(11+i);
				int y=20+(i*i)/17;
				p.box(x,y,5,x,y+1,6,Blocks.DARK_PRISMARINE);
				p.line(x,18,5,x,y-1,5,Blocks.SPRUCE_FENCE);
				if(i%3==0) {
					p.box(x,15-i%4,6,x,18,6,Blocks.OAK_LEAVES);
					p.put(x,14-i%4,6,Blocks.FLOWERING_AZALEA_LEAVES);
				}
			}
			light(p,16*s,17,7,5);
			for(int j=0;j<4;j++) {
				int x=(13+j*2)*s;
				p.line(x,17,3,12*s,13-j,3,Blocks.STRIPPED_SPRUCE_WOOD);
				p.box(12*s,6+j*6,5,12*s,7+j*6,6,p.c.accent);
			}
			lancet(p,10*s,24,4,5,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.line(s*13,35,6,s*17,37,6,Blocks.SPRUCE_LOG);
			p.box(16*s,36,6,17*s,38,6,Blocks.OAK_LEAVES);
			p.put(17*s,39,6,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	static void harbour(KingdomLot p,int hand) {
		int x=-15*hand;
		for(int y=10;y<=43;y+=11) {
			int z=8-y/13;
			lancet(p,x,y,z,4,Blocks.DARK_PRISMARINE);
			for(int u=-4;u<=4;u++) {
				p.put(x+u,y-2,z,Blocks.CUT_COPPER.waxed().exposed());
				p.across(x+u,y-1,z+1,Blocks.IRON_BARS);
				p.put(x+u,y-2,z+1,p.c.base);
			}
		}
		for(int d=-5;d<=5;d++) {
			p.put(x+d,49,5,p.c.base);
			p.across(x+d,50,5,Blocks.IRON_BARS);
			if(d%3==0) p.box(x+d,50,4,x+d,56,4,Blocks.STRIPPED_DARK_OAK_WOOD);
		}
		int yard=16*hand;
		lancet(p,yard,14,6,7,Blocks.PRISMARINE_BRICKS);
		for(int s:new int[]{-1,1}) {
			p.box(yard+5*s,1,6,yard+5*s,25,7,p.c.timber);
			p.box(yard+4*s,8,6,yard+4*s,24,6,p.c.trim);
			p.line(yard+5*s,26,7,yard,31,7,p.c.roof);
			for(int i=0;i<5;i++) p.box(yard+i*s,26,6,yard+i*s,30-i,7,p.c.timber);
		}
		p.box(yard-5,11,6,yard+5,12,7,p.c.timber);
		light(p,yard,12,8,4);
	}

	static void eclipse(KingdomLot p,int hand) {
		for(int s:new int[]{-1,1}) {
			int x=s*16,top=36+s*hand*8;
			for(int y=12;y<top-6;y+=10)
				lancet(p,x,y,5,6,Blocks.POLISHED_BLACKSTONE_BRICKS);
			for(int d:new int[]{-1,1}) {
				p.box(x+d*4,1,5,x+d*4,top,6,p.c.base);
				p.box(x+d*4,9,7,x+d*4,top-4,7,p.c.trim);
				p.box(x+d*4,top-2,6,x+d*4,top+3,6,Blocks.DEEPSLATE_TILE_WALL);
				p.put(x+d*4,top+4,6,Blocks.END_ROD);
			}
			light(p,x,12,7,4);
			p.line(x,top-6,6,8*s,22,6,p.c.accent);
			p.line(x,top-5,6,8*s,23,6,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.box(8*s,40,1,8*s,50,1,Blocks.IRON_CHAIN);
			p.put(8*s,39,1,p.c.lamp);
		}
	}

	static void cranes(KingdomLot p) {
		for(int s:new int[]{-1,1}) {
			int x=s*17;
			for(int d:new int[]{-1,1}) {
				p.box(x+4*d,1,4,x+4*d,18,5,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.box(s*10+d,8,5,s*10+d,32,5,p.c.timber);
				p.line(x+4*d,16,5,x+d,13,5,Blocks.CHERRY_WOOD);
			}
			for(int i=-5;i<=5;i++) {
				p.put(x+i,18+i*i/14,6,Blocks.STRIPPED_CHERRY_WOOD);
				p.box(x+i,13,4,x+i,15,5,p.c.timber);
				if(i%2==0) p.put(x+i,15,6,p.c.accent);
			}
			light(p,x,14,7,3);
			lancet(p,s*10,22,5,6,Blocks.CHERRY_WOOD);
			p.box(s*13,24,6,s*13,32,6,Blocks.IRON_CHAIN);
			p.hanging(s*13,23,6);
		}
	}
}
