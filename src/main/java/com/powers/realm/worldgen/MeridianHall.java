package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** A high keep braced against the ridge. The stairs above the court reach the two beacon towers. */
final class MeridianHall extends HighCourt {
	MeridianHall(KingdomCanvas c) {
		super(c);
	}

	@Override void build() {
		ridge();
		hall(40,Blocks.DEEPSLATE_TILES);
		tower(0,-63,12,90,c.roof);
		c.box(-2,1,-51,2,5,-50,Blocks.AIR);
		for (int s : SIDES) {
			battlement(s);
			tower(56*s,24,10,50,Blocks.DEEPSLATE_TILES);
			c.box(46*s,11,22,46*s,15,26,Blocks.AIR);
			for (int z=-32; z<20; z+=12) {
				c.box(27*s,0,z,29*s,0,z+8,Blocks.WOOL.blue());
				c.box(29*s,0,z-1,36*s,0,z-1,Blocks.WOOL.blue());
			}
			bench(32*s,-16,Blocks.CARTOGRAPHY_TABLE);
			bench(32*s,-31,Blocks.FLETCHING_TABLE);
		}
		gatehouse();
	}

	// A stepped gate keep above the existing stair, with a walk between the two towers.
	private void gatehouse() {
		if (!c.near(-44,22,44,42)) return;
		for (int x=-44;x<=44;x++) {
			int d=Math.abs(x);
			int h=d<9 ? 72 : d<17 ? 59 : d<26 ? 46 : d<35 ? 32 : 25;
			int z=d<9 ? 40 : d<17 ? 38 : d<26 ? 34 : 30;
			int foot=d<=7 ? 21-d : 14;
			if (!c.near(x-1,22,x+1,42)) continue;
			c.box(x,foot,28,x,h,z,Blocks.STONE_BRICKS);
			c.box(x,foot+1,z,x,h-2,z,d%8==0 ? Blocks.POLISHED_TUFF : Blocks.STONE_BRICKS);
			c.box(x,foot,28,x,foot,z,Blocks.DEEPSLATE_BRICKS);
			c.box(x,h-2,27,x,h-2,z+1,c.trim);
			c.box(x,h,27,x,h,z+1,Blocks.TUFF_BRICKS);
			if (d%4<2) c.box(x,h+1,z,x,h+2,z+1,STONE);
			if (d<=25) {
				c.box(x,h-12,z,x,h-5,z,d%4==0 ? c.trim : c.glass);
				if (d%4==2) c.put(x,h-8,z-1,c.lamp);
			}
			if (d<=7 || d>27) continue;
			if (d==8 || d==16 || d==25) {
				c.box(x-1,1,z-2,x+1,h+3,z+1,Blocks.TUFF_BRICKS);
				c.box(x-1,1,z-2,x+1,4,z+2,c.base);
				c.box(x,6,z+2,x,h-2,z+2,Blocks.STONE_BRICKS);
				c.put(x,h+4,z,c.lamp);
			}
		}
		for (int s : SIDES) {
			for (int x : new int[]{12,21}) {
				int z=x==12 ? 39 : 35;
				c.box(x*s-2,23,z,x*s+2,39,z,Blocks.WOOL.blue());
				for (int i=-2;i<=2;i++) {
					c.box(x*s+i,20+Math.abs(i),z,x*s+i,23,z,Blocks.WOOL.blue());
					c.put(x*s+i,33-Math.abs(i),z,Blocks.WOOL.lightBlue());
					c.put(x*s+i,29+Math.abs(i),z,Blocks.WOOL.lightBlue());
				}
				c.box(x*s-3,40,z,x*s+3,40,z,BEAM);
				lantern(x*s,20,z,4);
			}
		}
		window(0,40,27,53,5,false);
		c.box(-4,32,28,4,49,39,Blocks.AIR);
		c.box(-4,32,28,4,49,28,c.lamp);
		c.box(-12,10,20,12,10,28,STONE);
		c.box(-12,11,20,12,13,28,Blocks.AIR);
		arch(0,13,40,8,false,Blocks.TUFF_BRICKS);
	}

	private void battlement(int s) {
		for (int i=12;i<=46;i++) {
			int x=s*i;
			c.box(x,10,20,x,10,28,STONE);
			for (int z : new int[]{20,28}) {
				c.put(x,11,z,Blocks.POLISHED_TUFF);
				if (i%4<2) c.put(x,12,z,STONE);
			}
			if (i%10==3) post(x,24,0,9,Blocks.COBBLESTONE);
		}
		for (int i=18;i<=38;i+=10) arch(i*s,4,24,5,false,Blocks.TUFF_BRICKS);
		c.box(29*s,10,28,41*s,10,32,STONE);
		c.box(30*s,11,28,40*s,13,28,Blocks.AIR);
		for (int i=1;i<=10;i++) {
			int z=43-i;
			c.box(29*s,0,z,41*s,i-1,z,Blocks.COBBLESTONE);
			for (int j=30;j<=40;j++) c.stair(s*j,i,z,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			for (int j : new int[]{29,41}) {
				c.box(j*s,i,z,j*s,i+1,z,STONE);
				if (i%4==1) c.put(j*s,i+2,z,Blocks.LANTERN);
			}
		}
	}

	private void ridge() {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.abs(x);
			if (a<44 || a>84 || z< -77 || z>14) continue;
			double bank = Math.min(Math.min(a-44,84-a),Math.min(z+77,14-z));
			double shoulder = Math.max(0,1-Math.abs(z+42)/63.0);
			double crag = RealmLandscape.noise(x,z,8)+RealmLandscape.noise(x,z,3)*.32;
			int h=(int)(bank*(.8+2.3*shoulder+crag));
			if (h<1) continue;
			int seed=RealmLandscape.hash(x,z);
			c.box(x,0,z,x,h,z,seed%6==0 ? Blocks.ANDESITE : Blocks.STONE);
			int band=h*2/3;
			c.box(x,band,z,x,band+1,z,crag>0 ? Blocks.TUFF : Blocks.COBBLESTONE);
			c.put(x,h+1,z,h>38+seed%8 ? Blocks.SNOW_BLOCK : h<15 ? Blocks.GRASS_BLOCK : Blocks.ANDESITE);
		}
	}
}
