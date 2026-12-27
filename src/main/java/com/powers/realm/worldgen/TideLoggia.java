package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A sea chapel above the eastern pool. The arcaded path starts on the second bell landing. */
final class TideLoggia extends CastleStone {
	private static final Block TILE=Blocks.DARK_PRISMARINE;
	private static final Block RIB=Blocks.PRISMARINE_BRICKS;
	private static final Block IVORY=Blocks.QUARTZ_BRICKS;
	private static final Block EAVE=Blocks.CUT_COPPER.waxed().oxidized();

	TideLoggia(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(29,21,62,70)) return;
		for (int z=24;z<=53;z+=12) {
			for (int s : SIDES) {
				int x=46+s*4;
				c.box(x-1,1,z-1,x+1,18,z+1,IVORY);
				c.box(x-2,1,z-2,x+2,4,z+2,TILE);
				c.box(x-2,12,z-2,x+2,13,z+2,RIB);
				c.box(x+s,5,z,x+s,11,z,c.trim);
				if (z<48) {
					arch(x,11,z+6,6,true,IVORY);
					arch(x,25,z+6,6,true,TILE);
				}
				c.box(x,20,z,x,25,z,Blocks.QUARTZ_PILLAR);
				c.box(x-1,25,z-1,x+1,26,z+1,TILE);
			}
			arch(46,7,z,4,false,RIB);
		}
		c.box(41,18,23,51,19,52,TILE);
		c.box(41,20,23,51,20,53,IVORY);
		c.box(44,21,21,48,26,54,Blocks.AIR);
		c.box(45,20,23,47,20,54,RIB);
		for (int s : SIDES) {
			c.box(46+5*s,21,24,46+5*s,21,51,RIB);
			for (int z=25;z<=49;z+=6) {
				c.put(46+5*s,22,z,IVORY);
				c.put(46+5*s,23,z,Blocks.LANTERN);
			}
			for (int i=0;i<=6;i++) {
				c.box(46+s*i,37-i,23,46+s*i,38-i,52,i==6 ? TILE : EAVE);
				c.box(46+s*i,36-i,23,46+s*i,36-i,52,TILE);
				for (int z : new int[]{24,36,48}) {
					c.box(46+s*i,35-i,z,46+s*i,39-i,z,TILE);
					if (i<6) c.put(46+s*i,39-i,z,RIB);
				}
			}
		}
		rotunda();
		spillway();
	}

	private void rotunda() {
		int x=46,z=58;
		for (int a : SIDES) for (int b : SIDES) {
			int u=x+a*6,v=z+b*6;
			c.box(u-1,0,v-1,u+1,18,v+1,IVORY);
			c.box(u-2,1,v-2,u+2,4,v+2,RIB);
			for (int y=6;y<=15;y+=8) c.box(u-2,y,v-2,u+2,y+1,v+2,TILE);
			c.box(u,20,v,u,34,v,Blocks.QUARTZ_PILLAR);
			c.put(u+a,29,v,TILE);
			c.put(u+a,30,v,Blocks.LANTERN);
		}
		for (int s : SIDES) {
			arch(x,10,z+s*6,6,false,RIB);
			arch(x+s*6,10,z,6,true,RIB);
			arch(x,27,z+s*6,6,false,IVORY);
			arch(x+s*6,27,z,6,true,IVORY);
		}
		course(x,18,z,0,9,TILE);
		course(x,19,z,0,10,RIB);
		course(x,20,z,0,10,IVORY);
		course(x,21,z,10,10,RIB);
		c.box(44,21,47,48,26,54,Blocks.AIR);
		bench(x+4,z,Blocks.CARTOGRAPHY_TABLE);
		course(x,34,z,7,10,RIB);
		course(x,35,z,0,11,TILE);
		for (int i=0;i<=10;i++) {
			int r=chord(10,i);
			course(x,36+i,z,Math.max(0,r-2),r,EAVE);
			for (int s : SIDES) {
				c.put(x+r*s,36+i,z,TILE);
				c.put(x,36+i,z+r*s,TILE);
				int d=(int)Math.round(r*.7071);
				c.put(x+d*s,36+i,z+d,TILE);
				c.put(x+d*s,36+i,z-d,TILE);
			}
		}
		finial(x,47,z,7);
		chandelier(x,35,z,7);
	}

	private void spillway() {
		// An open runnel passes under the parapet and over a carved lip, into the western half of the pool.
		var p=new KingdomLot(c,0,0,0);
		for (int x=36;x<=41;x++) {
			c.box(x,17,40,x,17,44,TILE);
			c.box(x,18,40,x,18,44,IVORY);
			c.box(x,19,40,x,19,44,RIB);
			c.box(x,19,41,x,19,43,Blocks.WATER);
			for (int s : SIDES) c.stair(x,20,42+2*s,Blocks.PRISMARINE_BRICK_STAIRS,s>0 ? Direction.SOUTH : Direction.NORTH);
		}
		c.box(35,18,40,35,20,44,TILE);
		c.box(35,18,41,35,20,43,Blocks.AIR);
		c.box(35,0,40,36,0,44,Blocks.WATER);
		for (int z=41;z<=43;z++) {
			for (int y=1;y<=18;y++) p.fallingWater(35,y,z);
			c.put(35,19,z,Blocks.WATER);
		}
	}
}
