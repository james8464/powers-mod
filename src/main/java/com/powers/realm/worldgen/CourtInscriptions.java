package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The copper plates stay flush with the nave. Each witness leaves a working object beside it. */
final class CourtInscriptions {
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE = Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block GOLD = Blocks.GOLD_BLOCK;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block SUN = Blocks.OCHRE_FROGLIGHT;
	private static final Block IRON = Blocks.POLISHED_BLACKSTONE;
	private static final Block ASH = Blocks.CHISELED_DEEPSLATE;
	private static final Block EMBER = Blocks.SHROOMLIGHT;
	private static final Block WOOD = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block CHAIN = Blocks.IRON_CHAIN;

	private CourtInscriptions() {}

	static void paint(RealmLandscape land, int dx, int dz) {
		if (land.realm==RealmAtlas.BETWEEN) return;
		int u=Math.abs(dx), v=Math.abs(dz);
		boolean dark=land.realm==RealmAtlas.DARK;
		if (u<=6 && v<=6) {
			rose(new CourtStone(land,BellwakeRoad.X+dx,BellwakeRoad.Z+dz),dx,dz,dark);
			return;
		}
		boolean north=u<=6 && Math.abs(dz+68)<=6;
		if (!north && (v>6 || Math.abs(u-68)>6)) return;
		var c=new CourtStone(land,BellwakeRoad.X+dx,BellwakeRoad.Z+dz);
		int x=north ? dx : dx-Integer.signum(dx)*68;
		int z=north ? dz+68 : dz;
		int r=CourtStone.radius(x,z);
		if (r==2 || r==4) c.set(0,x*z==0 ? dark ? EMBER : SUN : dark ? Blocks.GILDED_BLACKSTONE : BRASS);
		if (r==1) c.set(0,dark ? ASH : Blocks.DARK_PRISMARINE);
		if (north) {
			if (dark) bell(c,x,z);
			else clock(c,x,z);
		} else if (dx<0) {
			if (dark) ledger(c,x,z);
			else loom(c,x,z);
		} else if (dark) scales(c,x,z);
		else telescope(c,x,z);
	}

	private static void rose(CourtStone c,int x,int z,boolean dark) {
		int u=Math.abs(x), v=Math.abs(z), a=Math.max(u,v), b=Math.min(u,v);
		int r=CourtStone.radius(x,z);
		if (r>6) return;
		Block light=dark ? EMBER : SUN, metal=dark ? Blocks.GILDED_BLACKSTONE : GOLD;
		Block shadow=dark ? IRON : Blocks.DARK_PRISMARINE;
		boolean eastFace=u>=v ? x*z>0 : x*z<0;
		Block tile=dark ? Blocks.DEEPSLATE_TILES : IVORY;
		if (r==5) tile=metal;
		if (u==v && a<=4) tile=a==4 ? light : shadow;
		if (a+3*b<=6) tile=b==0 ? metal : eastFace ? light : shadow;
		if (x==0 && z<-3) tile=dark ? Blocks.RED_NETHER_BRICKS : JADE;
		if (r<2) tile=r==0 ? light : shadow;
		c.set(0,tile);
	}

	// A paper kite hangs on the warp. A spool of each bank's colour sits on the shuttle.
	private static void loom(CourtStone c,int x,int z) {
		int a=Math.abs(x);
		if (z==-5 && a<=5) {
			if (a==5) {
				c.shaft(1,11,WOOD);
				c.set(1,BRASS);
				c.set(10,GOLD);
				c.set(12,SUN);
			} else {
				c.shaft(3,9,a%2==0 ? Blocks.STAINED_GLASS.lightBlue() : CHAIN);
				c.set(2,WOOD);
				c.set(10,WOOD);
			}
		}
		if (z==-4 && a<=4) {
			c.set(2,Blocks.SPRUCE_SLAB);
			for (int y=3;y<=10;y++) {
				int edge=y<7 ? 4*a+3*(7-y) : 4*(a+y-7);
				if (edge>12) continue;
				c.set(y,a==0 || y==7 ? GOLD : edge>=9 ? JADE : x<0 ? IVORY : Blocks.WOOL.lightBlue());
			}
			if (a==4) c.set(3,x<0 ? Blocks.WOOL.blue() : Blocks.WOOL.cyan());
		}
		if (z==-3 && a==5) {
			c.set(1,WOOD);
			c.set(2,Blocks.LOOM);
		}
	}

	// The objective is high over the plate. The fault in the blue glass forks at its centre.
	private static void telescope(CourtStone c,int x,int z) {
		int r=CourtStone.radius(x,z);
		int u=Math.abs(x), v=Math.abs(z);
		if (u==4 && v==3) {
			c.shaft(1,6,WOOD);
			c.set(1,BRASS);
			c.set(6,GOLD);
		}
		if (v==3 && u<=4) c.set(7,BRASS);
		if (u==1 && v<3) c.set(7,JADE);
		if (r==1) c.set(8,GOLD);
		for (int y=9;y<=17;y++) {
			int radius=y<=10 ? 1 : y<=13 ? 2 : 3;
			if (r==radius) c.set(y,y==10 || y==13 || y==17 ? GOLD : y==16 ? JADE : BRASS);
			if (y==16 && r<3) c.set(y,x==z || x==0 && z<0 ? Blocks.STAINED_GLASS.blue() : Blocks.STAINED_GLASS.lightBlue());
		}
		if (r==3 && (x==0 || z==0)) c.set(18,SUN);
	}

	// The minute hand stopped as the right side of the dial slipped a whole tooth.
	private static void clock(CourtStone c,int x,int z) {
		int a=Math.abs(x);
		if (z==-3 && a==5) {
			c.shaft(1,15,Blocks.QUARTZ_PILLAR);
			c.set(1,JADE);
			c.set(6,GOLD);
			c.set(16,SUN);
		}
		if (z==-3 && a<=4) {
			c.set(13,BRASS);
			if (x==0) c.shaft(8,12,CHAIN);
			if (a<=1) c.set(8,a==0 ? SUN : BRASS);
			if (a==0) c.set(7,GOLD);
		}
		if (z!=-2 && z!=-1) return;
		for (int dy=-5;dy<=5;dy++) {
			int r=CourtStone.radius(x,dy), y=15+dy-(x>0 ? 1 : 0);
			if (r>5) continue;
			if (z==-2) c.set(y,r==5 ? BRASS : r==4 && (x==0 || dy==0 || a==Math.abs(dy)) ? SUN : r==4 ? JADE : IVORY);
			else if (x==0 && dy>=0 && dy<=3 || x<=0 && x==dy && a<=2)
				c.set(y,x==0 && dy==0 ? GOLD : Blocks.DARK_PRISMARINE);
		}
	}

	// Split stone pages. The right leaf burns away to a black edge beside the wax seal.
	private static void ledger(CourtStone c,int x,int z) {
		int a=Math.abs(x);
		if (z>=-2 || a>5) return;
		if (a==5) {
			if (z==-5) {
				c.shaft(1,4,ASH);
				c.set(5,EMBER);
				c.set(6,Blocks.POLISHED_BLACKSTONE_SLAB);
			}
			return;
		}
		boolean burnt=x>1 && x-z>7;
		int h=z==-6 ? 4 : z==-5 ? 3 : 2;
		c.shaft(1,h-1,a==0 || a==4 ? ASH : IRON);
		c.set(h,a==0 ? BRASS : burnt ? Blocks.COAL_BLOCK : a==4 ? Blocks.TUFF_BRICKS : Blocks.CALCITE);
		if (a>0 && a<4 && !burnt && z!=-3 && (z!=-5 || a!=3)) c.set(h+1,Blocks.CARPET.gray());
		if (x==2 && z==-3) c.set(h+1,Blocks.CARPET.red());
		if (x==-3 && z==-6) c.set(h+1,Blocks.SOUL_LANTERN);
	}

	private static void scales(CourtStone c,int x,int z) {
		int a=Math.abs(x);
		if (z==-5 && a<=1) {
			c.shaft(1,2,ASH);
			if (a==0) {
				c.shaft(3,11,IRON);
				c.set(10,GOLD);
				c.set(12,EMBER);
			}
		}
		if (z!=-4 || a>6) return;
		int lift=x<0 ? -1 : x>0 ? 1 : 0;
		int pan=5+lift;
		c.set(10+lift,a==0 ? EMBER : a==6 ? GOLD : BRASS);
		if (a==1) c.set(10,GOLD);
		if (a==2 || a==6) c.shaft(pan+1,9+lift,CHAIN);
		if (a>=2) c.set(pan,a==2 || a==6 ? GOLD : IRON);
		if (a==4) c.set(pan+1,x>0 ? Blocks.CALCITE : Blocks.BLACKSTONE);
	}

	private static void bell(CourtStone c,int x,int z) {
		int a=Math.abs(x), d=Math.abs(z+2), r=CourtStone.radius(x,z+2);
		if (a==5 && d<=1) {
			c.shaft(1,17,d==1 ? IRON : WOOD);
			c.set(1,ASH);
			c.set(6,BRASS);
			c.set(18,EMBER);
		}
		if (d==0 && a<=5) c.shaft(16,17,WOOD);
		if (d==0 && a==0) {
			c.shaft(9,15,CHAIN);
			c.set(8,EMBER);
			c.set(7,Blocks.CALCITE);
		}
		for (int y=9;y<=15;y++) {
			int radius=y==9 ? 4 : y<=11 ? 3 : y<=14 ? 2 : 1;
			if (r!=radius || z>=-2 && x==(y-9)/2-1 && y<14) continue;
			c.set(y,y==9 || y==14 ? Blocks.GILDED_BLACKSTONE : y==11 ? BRASS : Blocks.CUT_COPPER.waxed().weathered());
		}
		if (x==3 && z==3) c.set(1,Blocks.POLISHED_BLACKSTONE_SLAB);
	}
}
