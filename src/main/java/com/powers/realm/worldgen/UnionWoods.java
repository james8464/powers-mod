package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A broken treeline follows the sheltered foot of the escarpment. */
final class UnionWoods {
	private UnionWoods() {}

	static void paint(KingdomCanvas c) {
		if (Math.hypot(Math.abs(c.minX+8)+8,Math.abs(c.minZ+8)+8)<170) return;
		// Enumerate potential crowns on both sides of the chunk boundary.
		for (int i=Math.floorDiv(c.minX-4,10);i<=Math.floorDiv(c.minX+19,10);i++) {
			for (int j=Math.floorDiv(c.minZ-4,10);j<=Math.floorDiv(c.minZ+19,10);j++) {
				int seed=hash(i+73,j-91);
				int x=i*10+1+seed%8, z=j*10+1+(seed>>5)%8;
				if (!c.near(x-4,z-4,x+4,z+4) || Math.abs(x)<156 && z>=171 && z<340) continue;
				double r=Math.hypot(x,z);
				if (r<177 || r>375 || noise(x,z,43)+noise(x-19,z+7,17)*.45 < (seed%7-5)*.08) continue;
				int y=UnionCity.height(x,z,r);
				if (y<0 || y>62 || !ledge(x,y,z)) continue;
				if (y<14 && seed%5<3) UnionRoad.tree(c,x,z,y,8+(seed>>11)%5,seed%3==0);
				else spruce(c,x,y,z,12+(seed>>8)%10);
			}
		}
	}

	private static boolean ledge(int x,int y,int z) {
		for (int i=-2;i<=2;i+=4) for (int j=-2;j<=2;j+=4)
			if (Math.abs(y-UnionCity.height(x+i,z+j,Math.hypot(x+i,z+j)))>3) return false;
		return true;
	}

	private static void spruce(KingdomCanvas c,int x,int y,int z,int h) {
		int top=y+h;
		for (int dy=0;dy<=h-5;dy++) {
			int width=dy==0?0:dy==1?1:Math.min(4,1+dy/4)-(dy%3==0?1:0);
			for (int a=-width;a<=width;a++) for (int b=-width;b<=width;b++) {
				int seed=hash(x+a+dy,z+b);
				int q=Math.abs(a)+Math.abs(b);
				if (q>width+1 || q>width && seed%4>0) continue;
				c.put(x+a,top-dy,z+b,Blocks.SPRUCE_LEAVES);
				if (q==width && dy>4 && seed%3==1)
					c.put(x+a,top-dy-1,z+b,Blocks.SPRUCE_LEAVES);
			}
		}
		c.box(x,y+1,z,x,top-2,z,Blocks.SPRUCE_LOG);
	}
}
