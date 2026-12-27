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
			tower(56*s,24,10,s<0 ? 50 : 60,Blocks.DEEPSLATE_TILES);
			c.box(46*s,11,22,46*s,15,26,Blocks.AIR);
			for (int z=-32; z<20; z+=12) {
				c.box(27*s,0,z,29*s,0,z+8,Blocks.WOOL.blue());
				c.box(29*s,0,z-1,36*s,0,z-1,Blocks.WOOL.blue());
			}
			bench(32*s,-16,Blocks.CARTOGRAPHY_TABLE);
			bench(32*s,-31,Blocks.FLETCHING_TABLE);
		}
		gatehouse();
		portcullis();
		for (int s : SIDES) {
			guardRoom(s);
			buttresses(s);
		}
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

	/** Iron tips remain above the open processional way. The winding drum sits behind the stone hood. */
	private void portcullis() {
		if (!c.near(-12,30,12,47)) return;
		for (int x=-7;x<=7;x++) {
			int y=21-Math.abs(x);
			if ((x&1)==0) {
				c.box(x,10,36,x,y,36,BEAM);
				c.put(x,9,36,Blocks.IRON_BARS);
			}
			for (int h : new int[]{11,14}) c.put(x,h,36,BEAM);
			c.box(x,24,38,x,25,45,Blocks.TUFF_BRICKS);
			c.put(x,26,45,Blocks.SNOW);
			if ((x&1)==1) {
				c.box(x,21,41,x,23,42,Blocks.POLISHED_TUFF);
				c.box(x,22,43,x,23,43,Blocks.POLISHED_TUFF);
				c.put(x,23,44,c.base);
			}
		}
		for (int s : SIDES) {
			c.box(9*s,1,39,11*s,25,44,Blocks.TUFF_BRICKS);
			c.box(8*s,1,41,12*s,5,45,c.base);
			c.box(10*s,6,45,10*s,22,45,Blocks.POLISHED_BASALT);
			c.box(8*s,20,43,11*s,22,44,Blocks.DEEPSLATE_BRICKS);
			c.box(9*s,23,42,11*s,24,45,c.trim);
			c.line(8*s,12,42,8*s,18,45,BEAM);
			c.box(8*s,18,41,8*s,18,47,BEAM);
			c.box(8*s,14,47,8*s,17,47,Blocks.IRON_CHAIN);
			c.box(8*s,11,47,8*s,13,47,c.lamp);
			c.box(8*s-1,10,46,8*s+1,10,47,c.base);
			c.box(8*s-1,14,46,8*s+1,14,47,c.base);
		}
		for (int x=-7;x<=7;x++) {
			int y=54-2*Math.abs(x);
			c.box(x,y,40,x,y+2,42,Blocks.TUFF_BRICKS);
			c.box(x,y+1,43,x,y+2,43,c.trim);
			c.put(x,y+3,43,Blocks.SNOW);
		}
		finial(0,56,42,8);
	}

	private void guardRoom(int s) {
		int x=36*s;
		if (!c.near(x-9,23,x+9,37)) return;
		// Cut the paired watch rooms from the gate mass above the stairs.
		c.box(x-6,14,28,x+6,14,33,Blocks.SPRUCE_PLANKS);
		c.box(x-6,15,28,x+6,23,33,Blocks.AIR);
		c.box(x-7,14,28,x-7,23,33,STONE);
		c.box(x+7,14,28,x+7,23,33,STONE);
		c.box(x-7,14,34,x+7,24,34,Blocks.TUFF_BRICKS);
		c.box(x-8,24,27,x+8,25,35,c.base);
		c.box(x-8,26,27,x+8,26,35,Blocks.SNOW);
		for (int i=-6;i<=6;i+=3) {
			c.box(x+i,15,35,x+i,24,35,Blocks.POLISHED_TUFF);
			c.box(x+i,22,35,x+i,24,36,STONE);
			c.put(x+i,25,36,Blocks.SNOW);
			if (i==6) continue;
			c.box(x+i+1,17,34,x+i+2,21,34,c.glass);
			c.box(x+i+1,16,35,x+i+2,16,35,c.trim);
			c.put(x+i+1,20,33,c.lamp);
		}
		c.box(x-6,15,27,x+6,23,27,STONE);
		c.box(x-2,15,27,x+2,19,27,Blocks.AIR);
		c.box(x-2,11,23,x+2,18,26,Blocks.AIR);
		c.box(x-2,14,27,x+2,14,27,STONE);
		for (int i=1;i<=4;i++)
			for (int j=-2;j<=2;j++) c.stair(x+j,10+i,22+i,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
		c.box(x-5,15,32,x+5,15,32,BEAM);
		c.put(x,15,32,Blocks.FLETCHING_TABLE);
		c.put(x+5,16,32,Blocks.LANTERN);
	}

	private void buttresses(int s) {
		for (int x : new int[]{15,23,48,64}) {
			int u=x*s, h=x<30 ? 8:12;
			c.box(u-2,1,34,u+2,h-2,38,Blocks.STONE_BRICKS);
			for (int i=1;i<=h;i++) {
				int v=38+h-i;
				c.box(u-1,1,v,u+1,i,v,Blocks.ANDESITE);
				c.put(u,i,v,Blocks.TUFF_BRICKS);
				if (i>5) c.put(u,i+1,v,Blocks.SNOW);
			}
		}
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
