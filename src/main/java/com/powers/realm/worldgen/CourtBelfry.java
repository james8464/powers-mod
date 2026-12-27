package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Dress each stair tower from its own landing heights. The outermost eave is three past the wall. */
final class CourtBelfry {
	private static final Block BEAM = HighCourt.BEAM;
	private static final int[] SIDES = CrownLandmarks.SIDES;
	private final HighCourt court;
	private final KingdomCanvas c;
	private final int x, z, r, h;

	CourtBelfry(HighCourt court, int x, int z, int r, int h) {
		this.court = court;
		this.c = court.c;
		this.x = x;
		this.z = z;
		this.r = r;
		this.h = h;
	}

	void finish(Block roof) {
		for (int a : SIDES) for (int b : SIDES) pier(x+r*a,z+r*b,a,b);
		for (int s : SIDES) {
			face(0,s);
			face(s,0);
		}
		if (c.index == 4) lighthouse(roof);
		else if (c.index == 5) watch();
		else loft(roof);
	}

	private void pier(int u, int v, int a, int b) {
		Block stone = c.index==4 ? Blocks.QUARTZ_PILLAR : c.index==5 ? Blocks.TUFF_BRICKS : BEAM;
		c.box(u-1,1,v-1,u+1,h+1,v+1,stone);
		c.box(u-2,1,v-2,u+2,4,v+2,c.base);
		for (int y=5;y<h;y+=20) {
			c.box(u-2,y,v-2,u+2,y+1,v+2,stone);
			c.box(u-2,y+2,v-2,u+2,y+2,v+2,c.trim);
			c.box(u+2*a,y+3,v+b,u+2*a,y+7,v+b,stone);
			c.box(u+a,y+3,v+2*b,u+a,y+7,v+2*b,stone);
			c.put(u+2*a,y+3,v+2*b,c.lamp);
			c.put(u+2*a,y+4,v+2*b,Blocks.STONE_BRICK_SLAB);
		}
	}

	// Lateral offset from the window and projection out from the tower face.
	private void strip(int a,int b,int u,int low,int top,int depth,Block mat) {
		int i=x+a*r+b*u, j=z+b*r+a*u;
		c.box(i,low,j,i+a*depth,top,j+b*depth,mat);
	}

	private void face(int a,int b) {
		int i=x+a*r, j=z+b*r;
		if (!c.near(i-r-3,j-r-3,i+r+3,j+r+3)) return;
		boolean sea=c.index==4, wood=c.index==6;
		Block rib = sea ? Blocks.QUARTZ_BRICKS : wood ? BEAM : Blocks.POLISHED_TUFF;
		Block wall = sea ? Blocks.CUT_SANDSTONE : wood ? Blocks.STRIPPED_OAK_WOOD : Blocks.STONE_BRICKS;
		for (int level=0;level<h;level+=10) {
			for (int side : SIDES) {
				for (int d=3;d<r-1;d++) {
					int module = d-3;
					if (module==0 || d==r-2) {
						strip(a,b,d*side,level+1,level+9,1,rib);
						continue;
					}
					strip(a,b,d*side,level+1,level+9,0,wall);
					if (wood) {
						int offset = side*((level/10)%2==0 ? 1:-1);
						int y=level+5+offset*(module-2)*2;
						strip(a,b,d*side,y-1,y+1,0,BEAM);
					} else if (d==(r+1)/2) {
						strip(a,b,d*side,level+3,level+7,0,sea ? c.glass : Blocks.DEEPSLATE_TILES);
						strip(a,b,d*side,level+2,level+2,1,c.base);
						strip(a,b,d*side,level+8,level+8,1,rib);
					}
				}
			}
			if (level==0 && b==1) continue;
			for (int u=-2;u<=2;u++) {
				int y=level+10-2*Math.abs(u);
				strip(a,b,u,level+1,level+1,1,rib);
				strip(a,b,u,y-1,y,1,rib);
			}
			if (level%20!=10) continue;
			for (int u=-r+2;u<=r-2;u++) {
				int dx=i+3*a+u*b, dz=j+3*b+u*a;
				strip(a,b,u,level,level,3,wood ? Blocks.SPRUCE_PLANKS : c.base);
				if (Math.abs(u)==3 || Math.abs(u)==r-2) {
					strip(a,b,u,level-2,level-1,1,rib);
					strip(a,b,u,level-1,level-1,2,rib);
					c.put(dx,level+1,dz,rib);
					c.put(dx,level+2,dz,Math.abs(u)==3 ? Blocks.LANTERN : c.trim);
				} else c.put(dx,level+1,dz,wood ? Blocks.DARK_OAK_FENCE : Blocks.STONE_BRICK_WALL);
				if (wood && Math.abs(u)>3) {
					c.box(dx,level+2,dz,dx,level+2+Math.floorMod(u,3),dz,Blocks.FLOWERING_AZALEA_LEAVES);
				}
			}
			// Step outside from the landing. Never open the inward face into the neighbouring nave.
			if (a*x>0 || b*z>0) c.box(i-b,level+1,j-a,i+b,level+4,j+a,Blocks.AIR);
		}
	}

	/** A shallow copper dome shelters the bell, leaving the lantern visible from the canal. */
	private void lighthouse(Block roof) {
		int e=r+2;
		court.course(x,h,z,r,e,c.trim);
		for (int s : SIDES) {
			for (int t : SIDES) {
				int i=x+s*(r-3), j=z+t*(r-3);
				court.post(i,j,h,15,Blocks.QUARTZ_PILLAR);
				court.finial(i+2*s,h+15,j+2*t,7);
			}
			court.arch(x,h+7,z+s*(r-3),r-3,false,Blocks.QUARTZ_BRICKS);
			court.arch(x+s*(r-3),h+7,z,r-3,true,Blocks.QUARTZ_BRICKS);
			c.box(x-r,h+1,z+s*r,x+r,h+1,z+s*r,Blocks.PRISMARINE_WALL);
			c.box(x+s*r,h+1,z-r,x+s*r,h+1,z+r,Blocks.PRISMARINE_WALL);
		}
		c.box(x,h+9,z,x,h+17,z,Blocks.IRON_CHAIN);
		for (int d=0;d<=6;d++) {
			int radius=d==0 ? 4 : d<3 ? 3 : 2;
			court.course(x,h+5+d,z,0,radius,d==0 || d==5 ? Blocks.GOLD_BLOCK : Blocks.HONEYCOMB_BLOCK);
		}
		c.put(x,h+4,z,c.lamp);
		for (int y=0;y<e;y++) {
			int rad=CrownLandmarks.chord(e,y);
			court.course(x,h+16+y,z,0,rad,y==0 || y==e-3 ? c.trim : roof);
			for (int s : SIDES) {
				c.put(x+rad*s,h+16+y,z,c.wall);
				c.put(x,h+16+y,z+rad*s,c.wall);
			}
		}
		court.course(x,h+16+e,z,0,4,c.trim);
		court.finial(x,h+17+e,z,9);
	}

	private void watch() {
		for (int s : SIDES) {
			for (int u=-r-2; u<=r+2; u++) {
				int top=h+(Math.floorMod(u,4)<2 ? 4 : 2);
				int v=s*(r+2);
				c.box(x+u,h-1,z+v,x+u,top,z+v,Blocks.TUFF_BRICKS);
				c.box(x+v,h-1,z+u,x+v,top,z+u,Blocks.TUFF_BRICKS);
				c.put(x+u,top+1,z+v,Blocks.SNOW);
				c.put(x+v,top+1,z+u,Blocks.SNOW);
			}
			for (int t : SIDES) {
				int i=x+s*r, j=z+t*r;
				c.box(i-2,h,j-2,i+2,h+6,j+2,c.base);
				c.box(i-1,h+7,j-1,i+1,h+9,j+1,c.lamp);
				c.box(i-2,h+10,j-2,i+2,h+10,j+2,Blocks.DEEPSLATE_BRICKS);
				court.finial(i,h+11,j,5);
			}
		}
		if (x != 0) return;
		// The ridge beacon has a clear roofline beyond both gate towers.
		for (int i=0;i<30;i++) {
			int radius=10-i/4;
			court.course(x,h+1+i,z,radius-1,radius,i%8==0 ? c.trim : i<18 ? c.base : c.glass);
			if (i>=18) c.box(x-1,h+1+i,z-1,x+1,h+1+i,z+1,c.lamp);
		}
		c.box(x-2,h+1,z+7,x+2,h+5,z+10,Blocks.AIR);
		court.course(x,h+30,z,0,3,c.trim);
		court.finial(x,h+31,z,10);
	}

	private void loft(Block roof) {
		int e=r+3;
		for (int i=-e;i<=e;i++) {
			int y=h+4+e-Math.abs(i);
			for (int s : SIDES) {
				if (Math.abs(i)<=r) c.box(x+i,h+1,z+s*r,x+i,y,z+s*r,i%4==0 ? BEAM : Blocks.CHERRY_PLANKS);
				c.box(x+i,y-1,z+s*e,x+i,y+2,z+s*e,BEAM);
			}
			c.box(x+i,y,z-e+1,x+i,y+1,z+e-1,i%5==0 ? c.roof : roof);
			if (Math.abs(i)==r) c.box(x+i,h+1,z-r,x+i,y,z+r,BEAM);
		}
		c.box(x,h+e+5,z-e,x,h+e+6,z+e,BEAM);
		for (int s : SIDES) {
			court.window(x,z+s*r,h+3,h+13,4,false);
			court.finial(x,h+e+6,z+s*e,7);
		}
	}
}
