package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Coppercross. White arcades open onto the orange grove. Two stairways lead to the raised loggias. */
final class RoyalFoundry extends CastleStone {
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block TILE = Blocks.DYED_TERRACOTTA.orange();
	private static final Block GOLD = Blocks.GOLD_BLOCK;
	private static final int Z = -22;

	RoyalFoundry(KingdomCanvas c) { super(c); }

	@Override void build() {
		c.box(-31,0,-56,31,0,19,Blocks.QUARTZ_BRICKS);
		// Two lines of piers carry the lower gallery. Between them the council
		// sits in the shade, looking down the entire length of the garden.
		for (int s : SIDES) {
			for (int z=-49; z<=11; z+=12) {
				column(30*s,0,z,20);
				if (z<11) arch(30*s,12,z+6,6,true,IVORY);
				bench(22*s,z,s<0 ? Blocks.CRAFTING_TABLE : Blocks.CARTOGRAPHY_TABLE);
			}
			for (int x=6; x<=30; x+=12) {
				column(x*s,0,17,20);
				if (x<30) arch((x+6)*s,12,17,6,false,IVORY);
			}
			colonnade(s);
			garden(31*s,48,8,11,Blocks.YELLOW_POPLAR_LEAVES);
			garden(47*s,57,6,10,Blocks.OAK_LEAVES);
			garden(54*s,-32,6,11,Blocks.YELLOW_POPLAR_LEAVES);
			garden(79*s,14,5,9,Blocks.FLOWERING_AZALEA_LEAVES);
			tower(65*s,50,29);
			c.box(18*s,0,18,44*s,0,33,STONE);
			for (int z=26;z<=59;z+=11) {
				int x=20*s;
				c.box(x,1,z,x,2,z,Blocks.COBBLESTONE);
				c.box(x,3,z,x,8,z,OAK);
				c.box(x,8,z,x-3*s,8,z,OAK);
				c.box(x-3*s,6,z,x-3*s,7,z,Blocks.IRON_CHAIN);
				c.put(x-3*s,5,z,c.lamp);
			}
			tower(67*s,-55,50);
			c.box(55*s,17,37,60*s,21,41,Blocks.AIR);
			c.box(55*s,16,39,60*s,16,45,IVORY);
			c.box(54*s,14,45,76*s,16,55,Blocks.QUARTZ_BRICKS);
			for (int i=0; i<3; i++) {
				int z=25+i*13;
				c.box(11*s,0,z-4,15*s,0,z+4,IVORY);
				c.box(12*s,0,z-3,14*s,0,z+3,Blocks.WATER);
				c.put(13*s,0,z,c.lamp);
				c.put(13*s,1,z,Blocks.QUARTZ_PILLAR);
				c.put(13*s,2,z,Blocks.LANTERN);
			}
		}
		arch(0,12,17,6,false,IVORY);
		c.box(-31,1,-56,31,20,-54,IVORY);
		for (int x=-25; x<=25; x+=10) lancet(x,5,-55,false,3,13,c.glass,c.trim);
		terrace(0,20,Z,34,41);
		for (int z=-43; z<=8; z+=17) chandelier(0,20,z,8);
		residence();
		belvedere();
	}

	private void column(int x, int floor, int z, int height) {
		if (!c.near(x-2,z-2,x+2,z+2)) return;
		c.box(x-2,floor+1,z-2,x+2,floor+1,z+2,Blocks.QUARTZ_BRICKS);
		c.box(x-1,floor+2,z-1,x+1,floor+height-1,z+1,Blocks.QUARTZ_PILLAR);
		c.box(x-2,floor+height,z-2,x+2,floor+height,z+2,IVORY);
		for (int h : new int[]{floor+3,floor+height-2}) {
			c.box(x-1,h,z-1,x+1,h,z+1,COPPER);
			for (int s : SIDES) {
				c.put(x+s,h,z,c.lamp);
				c.put(x,h,z+s,c.lamp);
			}
		}
	}

	private void terrace(int x, int y, int z, int w, int d) {
		c.box(x-w,y,z-d,x+w,y,z+d,IVORY);
		c.box(x-w,y+1,z-d,x+w,y+1,z+d,COPPER);
		c.box(x-w-1,y+2,z-d-1,x+w+1,y+2,z+d+1,Blocks.QUARTZ_BRICKS);
		for (int s : SIDES) {
			for (int i=-w;i<=w;i+=2) {
				c.put(x+i,y+3,z+d*s, i%6==0 ? c.lamp : Blocks.QUARTZ_PILLAR);
			}
			c.box(x-w,y+4,z+d*s,x+w,y+4,z+d*s,Blocks.QUARTZ_SLAB);
			for (int i=-d;i<=d;i+=2) c.put(x+w*s,y+3,z+i,Blocks.QUARTZ_PILLAR);
			c.box(x+w*s,y+4,z-d,x+w*s,y+4,z+d,Blocks.QUARTZ_SLAB);
		}
	}

	private void colonnade(int s) {
		for (int x=45;x<=57;x+=12) {
			for (int z=-51;z<=21;z+=12) {
				column(s*x,0,z,14);
				if (z<21) arch(s*x,6,z+6,6,true,IVORY);
			}
		}
		terrace(51*s,14,-15,9,39);
		c.box(43*s,15,-43,32*s,16,-32,IVORY);
		c.box(42*s,17,-41,42*s,18,-35,Blocks.AIR);
		c.box(34*s,23,-41,34*s,24,-35,Blocks.AIR);
		for (int i=1; i<=6; i++) {
			int x=(42-i)*s;
			if (i>1) c.box(x,17,-41,x,16+i,-35,IVORY);
			for (int z=-41; z<=-35; z++) c.stair(x,16+i,z,Blocks.QUARTZ_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
		}
		// The solid stair cheeks rise with the visitor and stop at the open balustrade.
		for (int i=1;i<=16;i++) {
			int z=40-i;
			if (i>1) c.box(48*s,1,z,54*s,i-1,z,STONE);
			for (int x=48;x<=54;x++) c.stair(x*s,i,z,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			for (int x : new int[]{47,55}) {
				c.box(x*s,1,z,x*s,i+1,z,IVORY);
				if (i%4==0) c.put(x*s,i+2,z,c.lamp);
			}
		}
		c.box(48*s,17,24,54*s,18,24,Blocks.AIR);
		c.box(55*s,16,23,60*s,18,24,Blocks.AIR);
		c.box(55*s,15,22,60*s,16,40,IVORY);
		c.box(54*s,16,25,54*s,17,36,COPPER);
		c.box(61*s,16,25,61*s,17,36,COPPER);
		for (int z : new int[]{25,35}) column(58*s,0,z,15);
		for (int z=-27;z<=9;z+=12) {
			column(56*s,16,z,9);
			column(46*s,16,z,9);
		}
		for (int j=-8;j<=8;j++) {
			int y=25+(8-Math.abs(j))/2;
			c.box((51+j)*s,y,-30,(51+j)*s,y,13,j%4==0 ? COPPER : TILE);
		}
	}

	private void residence() {
		for (int s : SIDES) {
			c.box(22*s,23,-49,24*s,48,5,IVORY);
			c.box(-23,23,Z+26*s,23,48,Z+28*s,IVORY);
			for (int x=-18;x<=18;x+=9) {
				lancet(x,27,Z+27*s,false,3,17,c.glass,Blocks.CUT_SANDSTONE);
				column(x,22,Z+34*s,23);
			}
			for (int z=-42;z<=-2;z+=10) lancet(23*s,27,z,true,3,16,c.glass,Blocks.CUT_SANDSTONE);
			c.box(-22,45,Z+32*s,22,47,Z+35*s,COPPER);
			c.box(-3,23,Z+26*s,3,31,Z+28*s,Blocks.AIR);
			for (int x : SIDES) {
				int u=26*s, v=Z+30*x;
				c.box(u-3,22,v-3,u+3,57,v+3,STONE);
				c.box(u-1,27,v-3,u+1,43,v+3,c.glass);
				battlements(u,57,v,5,IVORY);
				pennon(u,58,v,Blocks.WOOL.orange());
			}
		}
		for (int i=0;i<=14;i++) {
			int w=29-i,d=37-i;
			Block block=i%5==0 ? COPPER : TILE;
			c.box(-w,48+i,Z-d,w,48+i,Z-d+1,block);
			c.box(-w,48+i,Z+d,w,48+i,Z+d-1,block);
			c.box(-w,48+i,Z-d,-w+1,48+i,Z+d,block);
			c.box(w,48+i,Z-d,w-1,48+i,Z+d,block);
		}
		terrace(0,62,Z,16,23);
	}

	private void belvedere() {
		if (!c.near(-19,Z-19,19,Z+19)) return;
		for (int x=-12;x<=12;x+=8) for (int s : SIDES) {
			column(x,64,Z+s*12,16);
			column(12*s,64,Z+x,16);
			if (x<12) {
				arch(x+4,75,Z+12*s,4,false,GOLD);
				arch(12*s,75,Z+x+4,4,true,GOLD);
			}
		}
		c.box(-16,80,Z-16,16,81,Z+16,GOLD);
		for (int i=0;i<=17;i++) {
			int r=17-i;
			Block b=i%5==0 ? GOLD : i>8 ? Blocks.HONEYCOMB_BLOCK : TILE;
			c.box(-r,82+i,Z-r,r,82+i,Z+r,b);
		}
		pennon(0,100,Z,Blocks.WOOL.orange());
	}

	private void tower(int x, int z, int h) {
		if (!c.near(x-15,z-15,x+15,z+15)) return;
		for (int s : SIDES) {
			c.box(x-12,1,z+10*s,x+12,h,z+12*s,STONE);
			c.box(x+10*s,1,z-12,x+12*s,h,z+12,STONE);
			for (int y=4;y<=h-11;y+=12) {
				lancet(x,y,z+11*s,false,3,10,c.glass,IVORY);
				lancet(x+11*s,y,z,true,3,10,c.glass,IVORY);
			}
			for (int t : SIDES) {
				column(x+11*s,0,z+11*t,h);
				c.box(x+11*s,3,z+12*t,x+11*s,h-3,z+13*t,TILE);
				c.box(x+12*s,3,z+11*t,x+13*s,h-3,z+11*t,TILE);
			}
			bench(x+6*s,z,Blocks.CRAFTING_TABLE);
		}
		c.box(x-3,1,z+9,x+3,9,z+13,Blocks.AIR);
		arch(x,8,z+13,4,false,IVORY);
		battlements(x,h,z,14,IVORY);
		pennon(x,h+1,z,Blocks.WOOL.orange());
		chandelier(x,h,z,h/2);
	}
}
