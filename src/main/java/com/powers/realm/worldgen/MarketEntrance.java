package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Read the trade from across the square. Keep the centre five blocks clear
 * for carts and put any inspection desks on the pedestrian side of each pier. */
final class MarketEntrance {
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block OAK=Blocks.DARK_OAK_WOOD;

	private MarketEntrance() {}

	static void build(KingdomLot p,HouseStyle m,int style) {
		if (!p.near(-8,-4,8,4)) return;
		int bank=(style&1)==0 ? -1 : 1;
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*6,0,-1,s*6,1,2,m.foot());
			p.box(s*6,2,0,s*6,10,0,m.post());
			p.box(s*6,2,1,s*6,4,1,m.lower());
			p.stair(s*6,5,1,m.stair(),Direction.NORTH);
			p.box(s*6,10,0,s*6,10,3,m.post());
			p.corbel(s*6,9,1,m.stair(),Direction.NORTH);
			p.put(s*6,9,3,Blocks.IRON_CHAIN);
			p.hanging(s*6,8,3);
			p.box(s*6,11,0,s*6,11,3,m.slab());
		}
		switch (p.c.index) {
			case 0 -> shears(p,bank);
			case 1 -> tent(p,bank);
			case 2 -> scales(p,bank);
			case 3 -> rootHouse(p,bank);
			case 4 -> sails(p,bank);
			case 5 -> star(p,bank);
			case 6 -> fan(p,bank);
		}
	}

	// Chain winches flank an illuminated pair of open forge shears.
	private static void shears(KingdomLot p,int s) {
		for (int d:CrownLandmarks.SIDES) {
			int top=d==s ? 19 : 16;
			p.box(d*6,6,0,d*6,top,1,Blocks.BRICKS);
			p.box(d*6,5,0,d*6,7,1,Blocks.TUFF_BRICKS);
			p.box(d*6,top-2,0,d*6,top,1,Blocks.NETHER_BRICKS);
			p.box(d*5,top-1,0,d*7,top-1,1,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			p.box(d*6,top+1,0,d*6,top+1,1,Blocks.POLISHED_BLACKSTONE);
			p.box(d*5,8,1,d*5,14,1,Blocks.IRON_CHAIN);
			p.put(d*5,7,1,Blocks.POLISHED_DEEPSLATE);
			p.box(d*5,6,0,d*5,7,0,OAK);
			p.put(d*5,7,2,BOSS);
			p.box(d*5,15,0,d*6,15,1,OAK);
			p.line(d*4,16,2,0,12,2,Blocks.POLISHED_ANDESITE);
			p.line(d*4,17,2,0,13,2,Blocks.SMOOTH_STONE);
			p.line(0,12,2,d*3,9,2,Blocks.POLISHED_BLACKSTONE);
			p.box(d*2,8,2,d*4,8,2,Blocks.POLISHED_BLACKSTONE);
			p.box(d*2,7,2,d*4,7,2,Blocks.POLISHED_BLACKSTONE_SLAB);
			p.put(d*3,8,3,BRASS);
			p.box(d*4,16,1,d*4,16,2,OAK);
			p.put(d*4,17,1,Blocks.LANTERN);
		}
		p.box(0,11,1,0,13,2,BRASS);
		p.put(0,12,3,BOSS);
		p.put(4*s,1,1,Blocks.SMITHING_TABLE);
		p.put(4*s,1,0,Blocks.ANVIL);
		p.put(5*s,1,1,Blocks.WATER_CAULDRON);
	}

	// A tall off-centre mast draws the two valances to different heights.
	private static void tent(KingdomLot p,int s) {
		for (int d:CrownLandmarks.SIDES) {
			p.box(6*d,11,-1,6*d,16,0,Blocks.CUT_RED_SANDSTONE);
			p.box(6*d,14,0,6*d,14,3,Blocks.STRIPPED_ACACIA_WOOD);
			p.box(6*d,17,0,6*d,17,0,BRASS);
			p.put(6*d,18,0,Blocks.OCHRE_FROGLIGHT);
			p.put(6*d,19,0,Blocks.SMOOTH_SANDSTONE_SLAB);
			for (int i=1;i<=3;i++) p.box(6*d,14-i,3,6*d,14-i,3,i==3 ? BOSS : Blocks.IRON_CHAIN);
		}
		p.box(-6,14,1,6,14,1,Blocks.STRIPPED_ACACIA_WOOD);
		p.box(-6,14,3,6,14,3,Blocks.STRIPPED_ACACIA_WOOD);
		for(int i=-7;i<=7;i++) {
			int dx=Math.abs(i-2*s);
			int high=15+Math.max(0,7-dx*2);
			for (int z=-3;z<=3;z++) {
				int h=Math.max(15,high-Math.abs(z)*2);
				int previous=Math.max(15,h-1);
				Block cloth=dx==1 || dx==4 || dx==8 ? Blocks.WOOL.white() : dx<4 ? Blocks.WOOL.red() : p.cloth();
				p.box(i,previous,z,i,h,z,cloth);
			}
			int hem=11+(6-Math.min(Math.abs(i),6))/2;
			p.box(i,hem,3,i,14,3,i%4==0 ? Blocks.WOOL.white() : p.cloth());
			p.put(i,hem-1,3,i%4==0 ? Blocks.WOOL.yellow() : Blocks.WOOL.red());
		}
		p.box(s*2,14,0,s*2,23,0,Blocks.STRIPPED_ACACIA_WOOD);
		p.box(s*2,23,0,s*5,23,0,p.cloth());
		p.put(s*5,22,0,Blocks.WOOL.red());
		p.put(s*2,24,0,BRASS);
		p.put(s*5,1,0,Blocks.LOOM);
		p.box(s*4,1,0,s*4,1,2,Blocks.SMOOTH_SANDSTONE);
		p.put(s*4,2,1,Blocks.POTTED_ORANGE_TULIP);
		p.put(s*4,2,2,Blocks.CARPET.orange());
	}

	// One laden tray hangs two blocks below its counterweight.
	private static void scales(KingdomLot p,int s) {
		p.box(-6,13,-1,6,13,1,Blocks.STRIPPED_OAK_WOOD);
		p.box(0,11,0,0,18,1,Blocks.STRIPPED_DARK_OAK_WOOD);
		for(int x=-6;x<=6;x++) {
			int h=15-Math.abs(x)/2;
			p.box(x,h,0,x,h,2,Blocks.CUT_SANDSTONE);
			p.put(x,h+1,2,Blocks.BRICK_SLAB);
			p.put(x,12-s*x/3,3,OAK);
			p.put(x,11-s*x/3,3,Blocks.STRIPPED_OAK_WOOD);
		}
		p.box(0,12,0,0,12,3,BRASS);
		p.put(0,12,4,BOSS);
		p.put(0,19,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,20,0,Blocks.CUT_SANDSTONE_SLAB);
		for (int d:CrownLandmarks.SIDES) {
			int y=d==s ? 6 : 8;
			int x=4*d;
			for (int u:CrownLandmarks.SIDES) p.box(x+u,y+1,3,x+u,10-s*d,3,Blocks.IRON_CHAIN);
			p.box(x-1,y,2,x+1,y,4,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			p.put(x,y,3,BRASS);
			p.put(x,y+1,3,d==s ? Blocks.HAY_BLOCK : Blocks.POLISHED_BLACKSTONE);
			if (d==s) p.put(x,y+2,3,Blocks.HAY_BLOCK);
		}
		p.put(s*5,1,1,Blocks.HAY_BLOCK);
		p.put(s*4,1,1,Blocks.COMPOSTER);
		p.workstation(s*4,1,0,Blocks.BARREL);
	}

	private static void rootHouse(KingdomLot p,int s) {
		for(int d:CrownLandmarks.SIDES) {
			for (int i=0;i<=7;i++) {
				int x=d*(6-i/2),y=4+i;
				p.box(x,y,1,x+d,y,2,Blocks.SPRUCE_WOOD);
				p.box(x+d,y,2,x+d,y,3,Blocks.OAK_WOOD);
			}
			p.line(d*3,11,2,0,13,2,Blocks.OAK_WOOD);
			p.box(d*6,1,1,d*7,4,3,Blocks.SPRUCE_WOOD);
			p.box(d*7,1,3,d*7,2,4,Blocks.MOSS_BLOCK);
			p.put(d*7,3,4,Blocks.FERN);
			p.box(d*4,10,1,d*4,11,2,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(d*3,8,1,d*3,10,1,Blocks.IRON_CHAIN);
			p.hanging(d*3,7,1);
		}
		for (int i=-5;i<=6;i++) {
			int crown=14+Math.max(0,3-Math.abs(i-2));
			int tail=i==4 ? 8 : i==-2 ? 11 : 13;
			p.box(s*i,13,1,s*i,crown,3,Blocks.AZALEA_LEAVES);
			p.box(s*i,tail,4,s*i,crown-1,4,i%3==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
		}
		p.box(s*2,12,3,s*2,13,3,Blocks.IRON_CHAIN);
		p.box(-1,9,3,1,10,3,Blocks.MOSS_BLOCK);
		p.box(-1,11,3,1,11,3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(0,11,3,0,13,3,Blocks.IRON_CHAIN);
		p.put(0,9,3,Blocks.VERDANT_FROGLIGHT);
		p.hanging(s*2,11,3);
		p.box(-5*s,1,1,-4*s,1,2,Blocks.MOSS_BLOCK);
		p.put(-5*s,2,1,Blocks.FLOWERING_AZALEA);
		p.put(-4*s,2,2,Blocks.POTTED_FERN);
	}

	// Spar and two sails. The fuller outer sail bellies forward under the yardarm.
	private static void sails(KingdomLot p,int s) {
		p.box(0,9,2,0,24,2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-6,11,1,6,11,2,OAK);
		p.box(-3,18,1,3,18,2,OAK);
		p.box(0,24,2,s*3,24,2,p.cloth());
		p.put(s*3,23,2,Blocks.WOOL.lightBlue());
		for(int i=1;i<=6;i++) {
			int x=s*i;
			int z=i==1 || i==6 ? 2 : i==2 || i==5 ? 3 : 4;
			p.box(x,12,z,x,Math.max(12,22-i*2),z,i==5 ? Blocks.WOOL.lightBlue() : Blocks.WOOL.white());
			p.box(x,11,2,x,11,z,OAK);
			p.box(-x,12,2,-x,18-i,2,i==2 ? Blocks.WOOL.white() : p.cloth());
		}
		for(int i=-5;i<=5;i++) {
			int y=8+Math.abs(i)/3;
			p.box(i,y,2,i,10,2,Blocks.STRIPPED_SPRUCE_WOOD);
			if (Math.abs(i)==3) p.put(i,y,3,Blocks.SEA_LANTERN);
			else p.stair(i,y,3,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
		p.put(0,10,3,BOSS);
		p.workstation(-s*4,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-s*5,1,1,Blocks.BARREL);
		p.put(-s*5,2,1,Blocks.POTTED_BAMBOO);
	}

	// The copper meridian stands off the glass on four bridges. Its bright
	// traveller is mounted on the western or eastern side of the dial.
	private static void star(KingdomLot p,int s) {
		for (int i=-5;i<=5;i++) for(int j=-5;j<=5;j++) {
			int r=i*i+j*j;
			if (r>=17 && r<=26) {
				p.put(i,14+j,2,i*j==0 ? BOSS : BRASS);
				if(i*j==0) p.box(i,14+j,0,i,14+j,1,Blocks.POLISHED_BLACKSTONE);
			} else if(r<17 && (i*j==0 || Math.abs(i)==Math.abs(j))) {
				p.put(i,14+j,2,i*j==0 ? Blocks.SEA_LANTERN : GREEN);
			}
		}
		p.put(0,14,3,BOSS);
		p.line(0,14,3,s*5,17,3,BRASS);
		p.put(s*5,17,3,Blocks.SEA_LANTERN);
		for(int side:CrownLandmarks.SIDES) {
			p.box(side*6,10,1,side*6,17,1,Blocks.POLISHED_DEEPSLATE);
			p.put(side*6,18,1,Blocks.SOUL_LANTERN);
			p.put(side*6,16,1,BOSS);
		}
		p.workstation(-4*s,1,0,Blocks.LECTERN);
		p.put(-5*s,1,1,Blocks.BOOKSHELF);
		p.put(-5*s,2,1,Blocks.SOUL_LANTERN);
	}

	private static void fan(KingdomLot p,int s) {
		for (int tier=0;tier<=1;tier++) {
			int w=8-tier*3, high=13+tier*4;
			for (int x=-w;x<=w;x++) {
				int rise=Math.max(0,Math.abs(x)-w+2);
				for(int z=0;z<=4;z++) {
					int edge=high-z/2+rise;
					p.put(x,edge,z,z==4 ? OAK : Blocks.DEEPSLATE_TILES);
					if(z%2==1) p.put(x,edge+1,z,Blocks.DEEPSLATE_TILE_SLAB);
					if(z==4) p.put(x,edge+1,z,Blocks.CHERRY_SLAB);
				}
				if (Math.abs(x)<w-1) p.box(x,high-2,1,x,high-1,1,Blocks.STRIPPED_CHERRY_WOOD);
			}
			for(int d:CrownLandmarks.SIDES) {
				p.box(d*(w-2),high-3,1,d*(w-2),high-3,4,OAK);
				p.corbel(d*(w-2),high-4,2,Blocks.CHERRY_STAIRS,Direction.NORTH);
				p.box(d*(w-1),high-5,4,d*(w-1),high-2,4,Blocks.IRON_CHAIN);
				p.put(d*(w-1),high-6,4,Blocks.PEARLESCENT_FROGLIGHT);
				p.put(d*(w-1),high-7,4,Blocks.CHERRY_SLAB);
			}
		}
		p.box(-3,8,3,3,10,3,Blocks.WOOL.white());
		p.box(-3,11,3,3,11,3,OAK);
		p.box(-3,7,3,3,7,3,OAK);
		p.line(-2*s,8,4,2*s,10,4,p.cloth());
		p.put(2*s,9,4,Blocks.WOOL.pink());
		p.workstation(-s*4,1,0,Blocks.LECTERN);
		p.put(-s*5,1,1,Blocks.BOOKSHELF);
		p.put(-s*5,2,1,Blocks.POTTED_ALLIUM);
	}
}
