package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Outward-blown snags in the blast lanes, high green crowns in the pockets between. */
final class ScarWood {
	private static final int[] DX={1,1,0,-1,-1,-1,0,1}, DZ={0,1,1,1,0,-1,-1,-1};
	// Trees on the skyline, measured from inside the court. Negative heights are splintered.
	private static final int[][] VETERANS={
			{-35,114,27},{-46,119,-13},{21,116,25},{29,119,18},{70,97,29},
			{108,36,-15},{115,-12,33},{103,-51,24},{71,-90,-19},{10,-116,28},
			{-52,-106,21},{-99,-68,-16},{-113,-36,24},{-115,8,17},{-104,50,27},{-82,85,-11}
	};
	private final KingdomCanvas c;
	private final int[] ground;

	private ScarWood(KingdomCanvas c,int[] heights) {
		this.c=c;
		ground=heights;
	}

	private record Pine(int x,int z,int y,int h,int seed,boolean broken,boolean old) {}

	static void paint(KingdomCanvas c,int[] heights) {
		int a=c.minX,b=c.minZ;
		int nx=Math.clamp(0,a,a+15),nz=Math.clamp(0,b,b+15);
		int fx=Math.max(Math.abs(a),Math.abs(a+15)),fz=Math.max(Math.abs(b),Math.abs(b+15));
		if (nx*nx+nz*nz>192*192 || fx*fx+fz*fz<105*105) return;
		var wood=new ScarWood(c,heights);
		var trees=new ArrayList<Pine>();
		for (int[] v:VETERANS) {
			int x=v[0],z=v[1];
			if (c.near(x-8,z-8,x+8,z+8))
				trees.add(new Pine(x,z,ScarBasin.surface(x,z),Math.abs(v[2]),hash(x,z),v[2]<0,true));
		}
		for (int i=Math.floorDiv(a-8,11);i<=Math.floorDiv(a+23,11);i++)
			for (int j=Math.floorDiv(b-8,11);j<=Math.floorDiv(b+23,11);j++) {
				int seed=hash(i+7,j-88);
				int x=i*11+2+seed%7,z=j*11+2+(seed>>7)%7,r2=x*x+z*z;
				if (r2<115*115 || r2>183*183 || !c.near(x-8,z-8,x+8,z+8) || close(x,z)) continue;
				double shelter=noise(x-46,z+32,26);
				if (shelter<-.4 && seed%4!=0) continue;
				int y=ScarBasin.surface(x,z);
				if (y>140 || Math.abs(y-ScarBasin.surface(x+1,z))>2 || Math.abs(y-ScarBasin.surface(x,z-1))>2) continue;
				boolean burnt=ScarBasin.burn(x,z)>.33;
				int h=burnt?5+(seed>>8)%10:13+(int)(4*shelter)+(seed>>8)%11;
				trees.add(new Pine(x,z,y,h,seed,burnt,false));
			}
		// A neighbour's bough must never replace a trunk at a chunk seam.
		for (var tree:trees) if (!tree.broken) wood.crown(tree);
		for (var tree:trees) wood.trunk(tree);
	}

	private static boolean close(int x,int z) {
		for (int[] v:VETERANS) if ((v[0]-x)*(v[0]-x)+(v[1]-z)*(v[1]-z)<64) return true;
		return false;
	}

	private int floor(int x,int z) {
		int dx=x-c.minX,dz=z-c.minZ;
		return (dx|dz)>>>4==0?ground[19+dx+18*dz]:Integer.MAX_VALUE;
	}

	private void spray(int x,int y,int z,int length,int salt) {
		for (int a=-1;a<=1;a++) for (int b=-1;b<=1;b++) {
			if (a*a+b*b>1 && ((salt>>>(4+a+3*b))&1)==0) continue;
			int h=y-(a*a+b*b)/2;
			int first=Math.max(h-length+(hash(x+a,z+b)%2),floor(x+a,z+b));
			if (first>=h) continue;
			for (int i=first+1;i<=h;i++) c.put(x+a,i,z+b,Blocks.SPRUCE_LEAVES);
		}
	}

	private void crown(Pine t) {
		int top=t.y+t.h;
		for (int i=0;i<t.h*2/3;i++) {
			int dir=(t.seed+3*i)&7;
			int h=top-1-i;
			int reach=Math.min(t.old?5:4,1+(i+((t.seed>>>(i&15))&3))/4);
			for (int k=1;k<=reach;k++) {
				int x=t.x+k*DX[dir],z=t.z+k*DZ[dir];
				int y=h-(k>2?1:0);
				if (y>floor(x,z)) c.put(x,y,z,Blocks.SPRUCE_LEAVES);
				if (k==reach || k==2) spray(x,y+1,z,k==reach?3:2,t.seed+i+k);
			}
			if (i>1) spray(t.x,h,t.z,2,t.seed+i);
		}
		c.box(t.x,top-1,t.z,t.x,top+2,t.z,Blocks.SPRUCE_LEAVES);
	}

	private void trunk(Pine t) {
		Block timber=t.broken?Blocks.DARK_OAK_WOOD:Blocks.SPRUCE_LOG;
		int top=t.y+t.h;
		if (t.broken) {
			c.box(t.x,t.y+1,t.z,t.x,top-2,t.z,timber);
			c.box(t.x,top-1,t.z,t.x,top,t.z,Blocks.STRIPPED_SPRUCE_LOG);
			if (t.old) c.put(t.x,top+1,t.z,Blocks.SPRUCE_FENCE);
		} else c.box(t.x,t.y+1,t.z,t.x,top-2,t.z,timber);
		int out=Math.abs(t.x)>Math.abs(t.z)?(t.x>0?0:4):(t.z>0?2:6);
		for (int i=0;i<4;i++) {
			int a=(out+2*i)&7,x=t.x+DX[a],z=t.z+DZ[a];
			int floor=floor(x,z);
			if (floor<t.y-2 || floor>t.y) continue;
			int h=t.y+(t.old?2:1)+(t.seed>>i)%2;
			c.box(x,floor+1,z,x,h,z,t.broken?Blocks.DARK_OAK_WOOD:Blocks.SPRUCE_WOOD);
			if (i==0 && t.broken && t.old) {
				c.put(x,h-1,z,Blocks.SHROOMLIGHT);
				c.put(x,h,z,Blocks.COAL_BLOCK);
			}
		}
		if (t.broken) {
			for (int i=0;i<3;i++) {
				int j=i==0?out:(out+3*i)&7;
				int y=top-2-i*2;
				if (y<=t.y+1) continue;
				for (int n=1;n<=(i==0 && t.old?4:2);n++) {
					int x=t.x+n*DX[j],z=t.z+n*DZ[j];
					if (y>floor(x,z)) c.put(x,y,z,Blocks.DARK_OAK_WOOD);
					if (n==2 && y>floor(x,z)) c.put(x,y+1,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				}
			}
		} else for (int i=5;i<t.h*2/3;i+=3) {
			int dir=(t.seed+3*i)&7,x=t.x+DX[dir],z=t.z+DZ[dir],y=top-1-i;
			if (y>floor(x,z)) c.put(x,y,z,Blocks.SPRUCE_WOOD);
		}
	}
}
