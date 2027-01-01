package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Four windlasses keep a ring of iron in tension against the broken sky. */
final class FetterSky {
	private FetterSky() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-90,-90,90,90)) return;
		for (int s=-1;s<=1;s+=2) {
			span(c,-30,s*30,1,0,10,0,10);
			span(c,s*30,-30,0,1,10,0,10);
			span(c,s*30,s*30,s,0,8,26,6);
			span(c,s*30,-s*30,0,-s,8,19,7);
			crag(c,s*78,s*30,154,11);
			crag(c,s*30,-s*78,147,9);
			tower(c,s*30,30);
			tower(c,s*30,-30);
		}
		crag(c,-63,49,138,4);
		crag(c,72,-13,168,6);
		crag(c,18,-66,136,3);
		crag(c,-49,65,158,5);
	}

	// Each nine-block hoop overlaps its neighbour by three. Roll alternate
	// hoops a quarter turn so the end pins pass through the open centres.
	private static void span(KingdomCanvas c,int x,int z,int dx,int dz,int links,int rise,int sag) {
		for (int i=0;i<=links;i++) {
			int cx=x+dx*i*6, cz=z+dz*i*6;
			if (!c.near(cx-4,cz-4,cx+4,cz+4)) continue;
			boolean upright=i%2==0;
			for (int j=-4;j<=4;j++) {
				double t=(i+j/6.)/links;
				int y=126+(int)Math.round(rise*t-4*sag*t*(1-t));
				for (int k=-2;k<=2;k++) {
					int edge=Math.abs(j)+Math.abs(k);
					if (edge>5 || Math.abs(k)<2 && Math.abs(j)<4 && edge<4) continue;
					int u=cx+j*dx+(upright?0:k*dz), v=cz+j*dz+(upright?0:k*dx);
					int h=y+(upright?k:0);
					c.put(u,h,v,Math.abs(j)==4 && k==0?Blocks.POLISHED_TUFF:
							k==2?Blocks.DEEPSLATE_BRICKS:Blocks.POLISHED_BLACKSTONE);
				}
			}
		}
	}

	private static void tower(KingdomCanvas c,int x,int z) {
		if (!c.near(x-6,z-6,x+6,z+6)) return;
		for (int a=-6;a<=6;a++) for (int b=-6;b<=6;b++) {
			int r=Math.max(Math.abs(a),Math.abs(b)), w=Math.min(Math.abs(a),Math.abs(b));
			if (a*a+b*b>36) continue;
			int u=x+a,v=z+b;
			if (r+w<=7) c.box(u,81,v,u,82,v,Blocks.POLISHED_BLACKSTONE_BRICKS);
			if (r+w<=6 && r<=5) c.box(u,83,v,u,84,v,Blocks.NETHER_BRICKS);
			if (r<=3 && w<3) {
				c.box(u,85,v,u,120,v,w==2?Blocks.NETHER_BRICKS:Blocks.RED_NETHER_BRICKS);
				if (r==3 && w==0) {
					c.box(u,92,v,u,115,v,Blocks.BLACKSTONE);
					for (int h=93;h<=114;h++)
						c.put(u,h,v,h%7==0?Blocks.SHROOMLIGHT:Blocks.STAINED_GLASS.red());
				}
			}
			if (r==w && r>=3) {
				int peak=r==4?93:120;
				c.box(u,83,v,u,peak,v,Blocks.POLISHED_BASALT);
				c.put(u,peak+1,v,Blocks.CHISELED_NETHER_BRICKS);
				c.put(u,peak+2,v,Blocks.RED_NETHER_BRICK_WALL);
			}
			if (r<=4 && r+w<=6) {
				c.put(u,87,v,Blocks.POLISHED_BLACKSTONE);
				c.put(u,88,v,Blocks.CHISELED_NETHER_BRICKS);
				c.put(u,118,v,Blocks.NETHER_BRICKS);
				c.box(u,120,v,u,121,v,Blocks.POLISHED_BLACKSTONE_BRICKS);
				c.box(u,122,v,u,129,v,w>=2?Blocks.NETHER_BRICKS:Blocks.RED_NETHER_BRICKS);
				c.put(u,130,v,Blocks.POLISHED_BLACKSTONE);
				c.put(u,131,v,Blocks.NETHER_BRICK_SLAB);
			}
			if (r<=2 && w<2) c.box(u,131,v,u,134-r,v,Blocks.RED_NETHER_BRICKS);
		}
		for (Direction d:Direction.Plane.HORIZONTAL) {
			int dx=d.getStepX(), dz=d.getStepZ();
			for (int side=-1;side<=1;side+=2) {
				int u=x+dx*4+dz*side,v=z+dz*4+dx*side;
				c.box(u,89,v,u,91,v,Blocks.RED_NETHER_BRICKS);
				c.stair(u,92,v,Blocks.NETHER_BRICK_STAIRS,d.getOpposite());
				c.box(u,115,v,u,117,v,Blocks.NETHER_BRICKS);
				c.box(u+dx,123,v+dz,u+dx,128,v+dz,Blocks.POLISHED_BLACKSTONE);
				c.put(u+dx,124,v+dz,Blocks.CHISELED_NETHER_BRICKS);
				c.put(u+dx,128,v+dz,Blocks.GILDED_BLACKSTONE);
			}
			c.put(x+5*dx,129,z+5*dz,Blocks.SHROOMLIGHT);
			c.put(x+5*dx,130,z+5*dz,Blocks.NETHER_BRICK_SLAB);
			c.put(x+5*dx,125,z+5*dz,Blocks.POLISHED_TUFF);
		}
		c.box(x,135,z,x,137,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
	}

	private static void crag(KingdomCanvas c,int x,int z,int y,int r) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		for (int u=Math.max(x-r,c.minX);u<=Math.min(x+r,c.minX+15);u++)
			for (int v=Math.max(z-r,c.minZ);v<=Math.min(z+r,c.minZ+15);v++) {
				double depth=r-Math.hypot(u-x,(v-z)*1.15)+2*noise(u,v,4);
				if (depth<0) continue;
				int seed=hash(u,v), top=y+(int)(3*noise(u,v,6));
				int foot=Math.min(top,y-2-(int)(depth*1.5)-seed%4);
				c.box(u,foot,v,u,top-2,v,noise(u+10,v,3)>.12?Blocks.BASALT:Blocks.BLACKSTONE);
				c.box(u,top-1,v,u,top,v,seed%5==0?Blocks.CRACKED_NETHER_BRICKS:Blocks.NETHER_BRICKS);
				if (seed%19==0) c.put(u,foot,v,Blocks.MAGMA_BLOCK);
				if (seed%37==0 && depth>2) c.box(u,foot-4,v,u,foot-1,v,Blocks.IRON_CHAIN);
			}
		if (r<8) return;
		for (int i=-4;i<=4;i++) {
			int h=4+hash(x+i,z)%7;
			c.box(x+i,y-3,z-1,x+i,y+h,z+1,Blocks.RED_NETHER_BRICKS);
			c.put(x+i,y+h+1,z,Blocks.NETHER_BRICK_SLAB);
			if (i%3==0) c.box(x+i,y-2,z-2,x+i,y+h+1,z-2,Blocks.POLISHED_BASALT);
		}
	}
}
