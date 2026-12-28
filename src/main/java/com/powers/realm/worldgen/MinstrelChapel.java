package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Sunspire's musicians sit above the chimes under a tall, open-backed ridge. */
final class MinstrelChapel extends CrownWing {
	private static final Block PARCHMENT=Blocks.SMOOTH_SANDSTONE;
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow();

	MinstrelChapel(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-81,19,-41,72)) return;
		int x=-61;
		// The open eastern arcade joins the library. West bays have tall coloured lancets.
		c.box(x-10,0,29,x+10,0,61,PARCHMENT);
		c.box(x-9,1,30,x+9,26,60,AIR);
		for (int s:SIDES) {
			int u=x+10*s;
			for (int z=29;z<=61;z++) {
				int bay=(z-29)%8, d=Math.abs(4-bay);
				int h=25-d*d/2;
				if (bay==0) {
					c.box(u-1,1,z-1,u+1,27,z+1,HONEY);
					c.box(u+s,1,z,u+4*s,5,z,MORTAR);
					c.box(u+s,6,z,u+2*s,23,z,PARCHMENT);
					c.box(u+s,20,z,u+3*s,21,z,IVORY);
					c.put(u+3*s,22,z,c.lamp);
					c.box(u+s,25,z,u+s*4,26,z,OCHRE);
					finial(u+3*s,27,z,6);
				} else {
					c.box(u,h,z,u,27,z,IVORY);
					if (s<0) {
						c.box(u,1,z,u,4,z,MORTAR);
						c.box(u,5,z,u,h-1,z,bay==4?HONEY:bay%2==0?Blocks.STAINED_GLASS.orange():c.glass);
						c.put(u,10,z,HONEY);
					}
				}
			}
			for(int z=34;z<=55;z+=5) {
				for(int i=4;i<=7;i++) c.stair(x+i*s,1,z,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				c.put(x+8*s,1,z,OAK);
				c.put(x+8*s,2,z,Blocks.LANTERN);
			}
		}
		for (int i=-13;i<=13;i++) {
			int d=Math.abs(i),u=x+i, h=48-d*3/2;
			c.box(u,h-2,24,u,h,64,d==13 || d==0?BRASS:d>8?OCHRE:HONEY);
			c.box(u,h-3,62,u,h+1,64,IVORY);
			if (d<=10) {
				c.box(u,24,60,u,h-3,61,PARCHMENT);
				c.box(u,1,60,u,25,61,d<4?AIR:HONEY);
				c.box(u,19-d,62,u,21-d,63,IVORY);
				if (d>=8) c.box(u,1,62,u,24,63,IVORY);
				if (d<4) c.box(u,20-d,60,u,25,61,PARCHMENT);
			}
			for (int z=24;z<=62;z++) {
				if (i==0)c.put(u,h+1,z,Blocks.SANDSTONE_SLAB);
				else c.stair(u,h+1,z,Blocks.SANDSTONE_STAIRS,i<0?Direction.EAST:Direction.WEST);
			}
		}
		for (int i=-8;i<=8;i++) for (int j=-8;j<=8;j++) {
			int r=i*i+j*j;
			if (r<=64) {
				Block b=r>48?BRASS:r<6?c.lamp:i==0 || Math.abs(i)==Math.abs(j)?IVORY:j<0?Blocks.STAINED_GLASS.orange():c.glass;
				c.box(x+i,29+j,60,x+i,29+j,62,b);
				if (r>48)c.put(x+i,29+j,63,HONEY);
			}
		}
		// The chimes hang in order of pitch over a row of playable keys.
		for (int i=-6;i<=6;i++) {
			int u=x+i;
			c.box(u,22,32,u,24,32,OAK);
			c.box(u,16,32,u,21,32,Blocks.IRON_CHAIN);
			int foot=6+(i+6)/2;
			c.box(u,foot,32,u,15,32,i%2==0?GOLD:BRASS);
			c.put(u,foot,32,Blocks.CHISELED_SANDSTONE);
			c.put(u,15,32,HONEY);
			c.put(u,1,32,Blocks.NOTE_BLOCK);
		}
		for (int s:SIDES) c.box(x+7*s,1,32,x+7*s,24,32,OAK);
		// The musicians' screen closes the open gable behind the chimes. Recessed
		// honey glass, a low dark plinth and slender brass ribs frame the instruments.
		for (int i=-10;i<=10;i++) {
			int d=Math.abs(i),u=x+i;
			c.box(u,1,28,u,3,29,Blocks.POLISHED_TUFF);
			c.box(u,4,28,u,46-d*3/2,29,d%4==0?IVORY:PARCHMENT);
			if(d<=6) {
				int h=26-d*d/3;
				c.box(u,4,30,u,h,30,d==0 || d==4?BRASS:Blocks.STAINED_GLASS.orange());
				c.box(u,h+1,30,u,h+2,30,IVORY);
				c.put(u,5,29,c.lamp);
				c.put(u,13,29,c.lamp);
			}
			c.box(u,28,29,u,29,31,HONEY);
		}
		for(int z : new int[]{34,45,56}) {
			for(int s:SIDES) {
				c.box(x+9*s,19,z,x+9*s,33,z,PINE);
				brace(x+s*9,19,z,x,28,z,PINE);
				brace(x+s*9,20,z,x,29,z,OAK);
				brace(x+s*9,31,z,x,45,z,OAK);
				c.box(x+s*7,24,z,x+s*7,36,z,PINE);
				c.box(x+s*4,29,z,x+s*4,39,z,PINE);
				c.box(x+s*6,22,z-1,x+s*6,23,z+1,BRASS);
				lamp(x+s*6,21,z+1,z==45?9:6);
			}
			c.box(x-9,28,z,x+9,29,z,OAK);
			c.box(x,30,z,x,46,z,PINE);
		}
		c.box(x-3,1,62,x+3,8,71,AIR);
		c.box(x-3,0,62,x+3,0,71,IVORY);
		for (int z=33;z<=66;z++) {
			int d=Math.abs((z-33)%8-4);
			for (int s:SIDES) {
				c.put(x+s*3,0,z,PINE);
				c.put(x+s*2,0,z,d==0?c.lamp:OCHRE);
				c.put(x+s,0,z,d==1?BRASS:IVORY);
			}
			c.put(x,0,z,d==0?GOLD:d==2?BRASS:IVORY);
		}
		for (int s:SIDES) {
			int u=x+4*s;
			for (int z : new int[]{34,39,44,49,54}) {
				c.put(u,1,z,PINE);
				c.put(u,2,z,Blocks.SPRUCE_SLAB);
				c.box(u+s,1,z+1,u+3*s,1,z+1,Blocks.DARK_OAK_SLAB);
			}
			c.box(u,1,58,u+s,2,59,IVORY);
			c.put(u,3,59,Blocks.POTTED_DANDELION);
			c.put(u+s,3,59,Blocks.LANTERN);
		}
	}
}
