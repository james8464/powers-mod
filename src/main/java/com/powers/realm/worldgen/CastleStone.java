package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Stonework shared by the three stone castles. */
abstract class CastleStone extends CrownLandmarks {
	static final Block STONE = Blocks.STONE_BRICKS;
	static final Block OAK = Blocks.DARK_OAK_WOOD;
	static final Block PALE = Blocks.CALCITE;

	CastleStone(KingdomCanvas c) { super(c); }

	void pennon(int x, int y, int z, Block cloth) {
		c.box(x,y,z,x,y+11,z,OAK);
		c.put(x,y+12,z,c.lamp);
		for (int u=1; u<=10; u++) {
			int wave = u<3 ? 0 : u<7 ? 1 : 2;
			int h = y+10 - (u>=4 && u<=6 ? 1 : 0);
			c.box(x+u,h-5+u/3,z+wave,x+u,h,z+wave,cloth);
			if (u==3 || u==7) c.box(x+u,h-4,z+wave-1,x+u,h,z+wave-1,cloth);
			if (u==2) c.put(x+u,h-2,z+wave,c.trim);
		}
	}

	void spire(int x, int y, int z, int radius, int rise, Block colour) {
		if (!c.near(x-radius,z-radius,x+radius,z+radius)) return;
		for (int h=0; h<=rise; h++) {
			int r = Math.max(1,(int)Math.round(radius*Math.pow(1-h/(double)rise,1.28)));
			course(x,y+h,z,Math.max(0,r-2),r,h==0 || h==rise ? OAK : colour);
			for (int s : SIDES) {
				c.put(x+s*r,y+h,z,OAK);
				c.put(x,y+h,z+s*r,OAK);
			}
		}
	}

	void battlements(int x, int y, int z, int r, Block stone) {
		if (!c.near(x-r-1,z-r-1,x+r+1,z+r+1)) return;
		c.box(x-r,y,z-r,x+r,y,z+r,stone);
		for (int s : SIDES) {
			c.box(x-r,y+1,z+s*r,x+r,y+1,z+s*r,STONE);
			c.box(x+s*r,y+1,z-r,x+s*r,y+1,z+r,STONE);
			for (int u=-r+1; u<r; u+=4) {
				c.box(x+u-1,y+2,z+s*r,x+u,y+3,z+s*r,stone);
				c.box(x+s*r,y+2,z+u-1,x+s*r,y+3,z+u,stone);
				c.box(x+u,y-2,z+s*r,x+u,y-1,z+s*r,stone);
				c.box(x+s*r,y-2,z+u,x+s*r,y-1,z+u,stone);
				if ((u+r)%8==1) c.put(x+u,y+4,z+s*r,Blocks.LANTERN);
			}
		}
	}

	/** Recessed leaded lights under a pointed arch. The opening cuts a three-block wall. */
	void lancet(int x, int y, int z, boolean side, int r, int height, Block glass, Block frame) {
		if (!c.near(x-r-2,z-r-2,x+r+2,z+r+2)) return;
		int a = side ? 0 : 1, b = 1-a;
		boolean stained=c.index==1 && r==3 && height>=13 || c.index==2 && r==4 && height>=22;
		for (int i=-r; i<=r; i++) {
			int u=x+i*a, v=z+i*b;
			int top=y+height-2*Math.abs(i);
			Block fill = Math.abs(i)==r ? frame : i==0 && r>2 && !stained ? STONE : glass;
			// The glass sits one block back on each side, under the stone hood.
			if (fill==glass) {
				c.box(u-b,y,v-a,u+b,top,v+a,Blocks.AIR);
				c.box(u,y,v,u,top,v,glass);
			} else c.box(u-b,y,v-a,u+b,top,v+a,fill);
			c.box(u-2*b,top,v-2*a,u+2*b,top+2,v+2*a,frame);
			c.box(u-2*b,y-1,v-2*a,u+2*b,y-1,v+2*a,frame);
			if (Math.abs(i)==r) continue;
			if (Math.abs(i)==1) {
				c.put(u,y+1,v,c.lamp);
				c.put(u,top-2,v,c.lamp);
			}
			if (!stained) c.box(u-b,y+height/3,v-a,u+b,y+height/3,v+a,frame);
			else {
				c.put(u-b,y-1,v-a,Blocks.CHISELED_SANDSTONE);
				c.put(u+b,y-1,v+a,Blocks.CHISELED_SANDSTONE);
			}
		}
		if (stained) HallGlass.lancet(c,x,y,z,side);
	}

	void garden(int x, int z, int r, int h, Block leaf) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		for (int i=-r; i<=r; i++) for (int j=-r; j<=r; j++) {
			int u=x+i, v=z+j;
			if (!c.near(u,v,u,v)) continue;
			int grain = RealmLandscape.hash(u,v), d=r*r-i*i-j*j;
			if (d<0) continue;
			int ground = Math.min(3,d/(r*2));
			c.box(u,0,v,u,ground,v,grain%3==0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if ((grain&3)==0) c.put(u,ground+1,v,grain%7<2 ? Blocks.POPPY : Blocks.SHORT_GRASS);
			if (d<grain%9) continue;
			int rise = (int)Math.sqrt(d);
			c.box(u,h-rise/3-grain%3,v,u,h+rise-1,v,leaf);

		}
		c.box(x,1,z,x,h,z,Blocks.OAK_LOG);
		for (int s : SIDES) c.line(x,h-5,z,x+s*(r-2),h,z+s,Blocks.OAK_WOOD);
	}
}
