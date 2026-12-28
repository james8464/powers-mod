package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Street faces and working spaces of the three western guilds. */
final class GuildGables extends CrownWing {
	private static final Block RED=Blocks.RED_NETHER_BRICKS;
	private static final Block STONE=Blocks.POLISHED_TUFF;
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow();

	GuildGables(KingdomCanvas c) { super(c); }

	@Override void build() {
		switch(c.index) {
			case 0 -> armoury();
			case 1 -> mint();
			case 2 -> chapel();
		}
	}

	private void armoury() {
		if(!c.near(22,30,53,65)) return;
		// A covered hoist above the loading doors. The load hangs to one side of the path.
		for(int s:SIDES) {
			int x=42+s*5;
			c.box(x-1,0,56,x+1,2,58,MORTAR);
			c.box(x,3,57,x,11,57,OAK);
			c.box(x,3,56,x,9,56,PINE);
			c.box(x,5,57,x,5,58,BLACK);
			c.put(x,6,58,BRASS);
			brace(x,6,57,x-3*s,9,57,OAK);
			bracket(x-s,6,57,Blocks.DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			for(int z:new int[]{55,58}) {
				c.box(x,9,z,x-5*s,9,z,PINE);
				c.put(x,9,z,BLACK);
				c.put(x-2*s,9,z,BRASS);
			}
			c.box(x,10,54,x,11,59,OAK);
			lamp(x,9,59,5);
		}
		for(int i=-7;i<=7;i++) {
			int x=42+i;
			for(int z=55;z<=59;z++) {
				int h=13-(z-55)/2;
				c.put(x,h,z,Math.abs(i)==7?OAK:RED);
				if(z%2==0) c.stair(x,h+1,z,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				else c.put(x,h+1,z,Blocks.RED_NETHER_BRICK_SLAB);
			}
			c.put(x,11,60,i%3==0?PINE:OAK);
			c.put(x,10,60,i%3==0?BRASS:Blocks.DARK_OAK_SLAB);
		}
		// The two peaks sit at different heights. One has a small bell and the other carries
		// a wooden windlass, its axle passing through to the open storage deck.
		for(int i=-5;i<=5;i++) {
			int d=Math.abs(i);
			c.box(30+i,23,49,30+i,31-d,49,d==4||i==0?OAK:IVORY);
			c.put(30+i,24,50,PINE);
			if(d<3 && i!=0) c.box(30+i,25,49,30+i,29-d,49,Blocks.STAINED_GLASS.orange());
			if(d==4) c.box(30+i,14,48,30+i,25,49,OAK);
		}
		c.box(29,21,46,29,21,56,OAK);
		c.box(28,21,53,30,21,54,BLACK);
		c.box(29,11,55,29,21,55,Blocks.IRON_CHAIN);
		c.box(28,9,54,30,10,56,Blocks.SPRUCE_PLANKS);
		c.box(28,9,55,30,10,55,BLACK);
		c.put(29,9,56,BRASS);
		brace(29,17,48,29,21,53,PINE);
		for(int s:SIDES) {
			for(int j=0;j<=7;j++) {
				int u=29+s*(j*4/7);
				c.box(u,21,54-j,u,21,55-j,PINE);
			}
			c.box(29+4*s,17,47,29+4*s,22,47,OAK);
			c.box(42+3*s,34,56,42+3*s,36,57,RED);
		}
		c.box(41,34,55,43,37,56,AIR);
		c.box(41,37,56,43,37,57,ASH);
		c.put(42,36,57,BRASS);
		oval(GOLD,42,35,57,1,1,1);
		c.put(42,33,57,BLACK);
		for(int x:new int[]{39,45}) {
			int h=x==39?50:45;
			for(int a:SIDES) for(int b:SIDES) c.box(x+a,h+2,35+b,x+a,h+4,35+b,Blocks.BRICK_WALL);
			c.box(x-2,h+5,33,x+2,h+5,37,Blocks.DEEPSLATE_TILE_SLAB);
			c.box(x-1,h+5,34,x+1,h+5,36,BLACK);
			c.put(x,h+5,35,AIR);
		}
		// Racks in the fletchers' loft face the hoist. Each bow is pegged on two brass mounts.
		for(int x=25;x<=33;x+=4) {
			c.box(x,15,42,x,18,42,PINE);
			c.box(x,15,43,x,15,44,Blocks.BARREL);
			c.put(x,16,44,Blocks.RAW_IRON_BLOCK);
			c.put(x,18,43,BRASS);
			c.put(x,19,42,Blocks.LANTERN);
			if(x<33) {
				c.box(x+1,16,42,x+3,16,42,Blocks.SPRUCE_SLAB);
				c.put(x+2,17,42,Blocks.FLETCHING_TABLE);
			}
		}
		c.box(45,12,44,47,12,49,Blocks.SPRUCE_PLANKS);
		c.box(47,13,44,47,14,49,Blocks.BOOKSHELF);
		c.put(46,13,46,Blocks.LECTERN);
		c.put(45,13,48,Blocks.POTTED_POPPY);
		c.box(45,23,48,48,24,48,OAK);
		lamp(45,22,48,6);
	}

	private void mint() {
		if(!c.near(-54,25,-16,64)) return;
		// Three breaks in the eave trace the outer pillars of a deep south loggia.
		for(int i=-11;i<=11;i++) {
			int d=Math.abs(i),x=-35+i, z=62-Math.max(0,d-5)/2;
			int y=20-Math.min(d,6)+Math.max(0,d-9);
			c.box(x,y-1,50,x,y,z, d==0||d==6?BRASS:d<6?SEA:PATINA);
			c.box(x,y-2,z,x,y,z+1,HONEY);
			c.put(x,y-1,z+1,d%3==0?BRASS:IVORY);
			c.put(x,y+1,z+1,Blocks.QUARTZ_SLAB);
			if(d<6) {
				c.box(x,13,z,x,y-2,z,d==0||d==5?IVORY:Blocks.STAINED_GLASS.orange());
				c.box(x,12,54,x,12,z,HONEY);
				c.put(x,13,z+1,BRASS);
				c.put(x,14,z+1,d==3?GOLD:IVORY);
			}
			if(d==5||d==10) {
				c.box(x-1,0,z-2,x+1,2,z,HONEY);
				c.box(x,3,z-1,x,12,z-1,Blocks.QUARTZ_PILLAR);
				c.box(x-1,10,z-2,x+1,11,z,IVORY);
				c.box(x-1,12,z-2,x+1,13,z,BRASS);
				c.put(x,6,z,GOLD);
				c.box(x,7,z,x,9,z,Blocks.SMOOTH_SANDSTONE);
				c.put(x,10,z,c.lamp);
				brace(x,9,z-1,x,13,54,HONEY);
			}
		}
		c.box(-36,15,63,-34,17,63,BRASS);
		c.put(-35,16,64,c.lamp);
		c.put(-35,18,63,GOLD);
		for(int s:SIDES) {
			for(int j=0;j<4;j++) {
				int h=8+j*(6-j)/3;
				c.box(-35+(5-j)*s,h,60,-35+(5-j)*s,12,61,IVORY);
				c.put(-35+(5-j)*s,h,62,HONEY);
			}
			lamp(-35+3*s,11,59,5);
			int u=-35+s*10;
			c.box(u-2,0,53,u+2,0,57,Blocks.CUT_SANDSTONE);
			c.box(u-1,1,54,u+1,1,56,BRASS);
			c.box(u-1,2,54,u+1,2,56,Blocks.RED_SANDSTONE_SLAB);
			c.box(u,2,55,u,6,55,Blocks.ACACIA_LOG);
			oval(Blocks.AZALEA_LEAVES,u,7,55,2,3,2);
			for(int t:SIDES) {
				c.put(u+2*t,6,56,Blocks.SHROOMLIGHT);
				c.put(u+t,5,57,Blocks.PUMPKIN);
				c.put(u+t,6,57,Blocks.AZALEA_LEAVES);
			}
		}
		// The stone assay press has a flywheel and a screw above the die.
		c.box(-46,1,40,-42,1,45,STONE);
		for(int x:new int[]{-46,-42}) {
			c.box(x,2,42,x,6,43,OAK);
			c.put(x,5,44,BRASS);
			c.put(x,2,44,GOLD);
		}
		c.box(-46,6,42,-42,7,43,PINE);
		c.box(-44,3,43,-44,9,43,Blocks.POLISHED_BASALT);
		c.box(-45,3,42,-43,3,44,BLACK);
		c.put(-44,2,44,Blocks.RAW_GOLD_BLOCK);
		c.put(-44,9,43,BRASS);
		c.box(-46,9,43,-42,9,43,BRASS);
		c.box(-44,9,41,-44,9,45,BRASS);
		course(-44,9,43,2,2,OAK);
		c.put(-44,1,45,Blocks.SMITHING_TABLE);
		for(int i=-3;i<=3;i++) {
			c.put(-35+i,0,57,Math.abs(i)==2?GOLD:BRASS);
			c.put(-35+i,0,58,Math.abs(i)==2?BRASS:IVORY);
		}
	}

	private void chapel() {
		if(!c.near(-80,23,-42,73))return;
		// Lantern above the roof crossing. Its four corner spires flank an open bell.
		int x=-61;
		for(int z:new int[]{39,45,51}) {
			int r=z==45?6:4;
			for(int s:SIDES) {
				for(int i=0;i<=9;i++) {
					int y=48-(i*3/2);
					c.box(x+i*s,y,z,x+i*s,y+2,z,BRASS);
					c.put(x+i*s,y+3,z,i%3==0 ? HONEY:Blocks.SANDSTONE_SLAB);
				}
				if(z==45) continue;
				int u=x+s*(r+2);
				c.box(u,40,z,u,56,z,IVORY);
				c.box(u-1,49,z-1,u+1,50,z+1,HONEY);
				c.box(u-1,54,z-1,u+1,55,z+1,BRASS);
				finial(u,56,z,5);
			}
		}
		for(int y=42;y<=61;y++) {
			int r=y<50||y>59?7:6;
			if(y<52||y>58) course(x,y,45,r-2,r,y==51||y==60?IVORY:HONEY);
			else for(int i=0;i<8;i++) {
				int u=(int)Math.round(r*Math.sin(i*Math.PI/4)),v=(int)Math.round(r*Math.cos(i*Math.PI/4));
				c.put(x+u,y,45+v,Blocks.QUARTZ_PILLAR);
			}
		}
		c.box(x,56,45,x,62,45,BRASS);
		oval(OCHRE,x,55,45,2,3,2);
		course(x,53,45,0,3,GOLD);
		c.put(x,52,45,BRASS);
		ridge(x,62,45,8,14,BRASS,OCHRE);
		for(int s:SIDES) {
			// A choir stall overlooking the organ pipes. The lower arcade stays open.
			int u=x+8*s;
			// Leave a continuous aisle between the lecterns and the rail.
			c.box(u-2*s,10,33,u+s,10,57,PINE);
			c.box(u-s,11,33,u-s,13,57,AIR);
			c.box(u-2*s,11,33,u-2*s,11,57,Blocks.SPRUCE_FENCE);
			for(int z:new int[]{33,41,49,57}) {
				c.box(u,1,z,u,10,z,OAK);
				c.box(u,11,z,u,16,z,IVORY);
				c.box(u-2*s,11,z,u-2*s,12,z,BRASS);
				c.put(u-2*s,13,z,Blocks.LANTERN);
				brace(u,8,z,u-2*s,10,z,PINE);
				brace(u,7,z,u,10,z+3,PINE);
				if(z>33)brace(u,7,z,u,10,z-3,PINE);
				if(z<57)c.box(u,16,z,u,16,z+8,HONEY);
			}
			for(int z=36;z<=52;z+=8) {
				c.put(u,11,z,Blocks.LECTERN);
				c.stair(u,11,z+1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				c.put(u+s,11,z+2,Blocks.BOOKSHELF);
			}
			c.box(u,10,58,u+s,10,59,PINE);
			ladder(u,59,0,10,PINE);
			c.box(u,11,58,u,13,58,AIR);
			for(int i=0;i<5;i++) {
				int a=x+(8-i)*s;
				int h=21+i*3;
				c.box(a,h,63,a,h+2,65,BRASS);
				c.put(a,h+1,65,IVORY);
			}
			int a=x+8*s;
			c.box(a-1,0,64,a+1,2,66,STONE);
			c.box(a,3,65,a,28,65,Blocks.QUARTZ_PILLAR);
			for(int y:new int[]{9,17,24}) {
				c.box(a-1,y,64,a+1,y+1,66,HONEY);
				c.put(a,y,66,c.lamp);
				c.put(a,y+2,66,Blocks.SANDSTONE_SLAB);
			}
			finial(a,29,65,7);
		}
		c.box(x-1,39,61,x+1,41,65,HONEY);
		c.put(x,40,66,c.lamp);
	}
}
