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

		for (int s : SIDES) {
			guardRoom(s);
		}
		new NightglassGate(c).build();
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
		for (int i=1;i<=4;i++) {
			c.box(x-2,10,22+i,x+2,9+i,22+i,Blocks.TUFF_BRICKS);
			for (int j=-2;j<=2;j++) c.stair(x+j,10+i,22+i,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
		}
		c.box(x-5,15,32,x+5,15,32,BEAM);
		c.put(x,15,32,Blocks.FLETCHING_TABLE);
		c.put(x+5,16,32,Blocks.LANTERN);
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
