package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_WOOD;

/** Small copses root in the dry bank outside the channel. Leave the side arches open. */
final class HubWood {
	private HubWood() {}

	private record Oak(int x,int z,int fork,int dx,int dz,int width,Block light) {}

	// These occupy only the wooded shoulders of the old arcade. The heights
	// alternate between veteran oaks and younger trees beneath their branches.
	private static final Oak[] WOOD=groves();

	private static Oak[] groves() {
		Oak[] wood=new Oak[32];
		for (int sector=0;sector<8;sector++) for (int i=0;i<4;i++) {
			int hand=i<2?-1:1;
			int j=sector*4+i;
			int seed=RealmLandscape.hash(sector*79+13,i*43-7);
			boolean tall=(i&1)==0;
			double theta=(sector+hand*(tall?.346:.253))*Math.PI/4;
			double r=tall?56.9:56.2;
			int x=(int)Math.round(Math.sin(theta)*r),z=(int)Math.round(-Math.cos(theta)*r);
			int h=tall?16+seed%6:8+seed%5;
			int dx=(int)Math.round(3*Math.cos(theta)*hand);
			int dz=(int)Math.round(3*Math.sin(theta)*hand);
			wood[j]=new Oak(x,z,h,dx,dz,tall?5:3,seed%5==0?BIRCH_LEAVES:seed%3==0?AZALEA_LEAVES:OAK_LEAVES);
		}
		return wood;
	}

	static void paint(KingdomCanvas c,boolean village) {
		if (village) backwoods(c);
		for (Oak t:WOOD) if (near(c,t)) crown(c,t);
		for (Oak t:WOOD) if (near(c,t)) trunk(c,t);
	}

	// Seen through a sleeping ferry. Leave the middle of the old footway and
	// both lodge roofs clear. Each pair of trees forks in a different direction.
	private static void backwoods(KingdomCanvas c) {
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			if (!p.near(-12,65,12,80)) continue;
			branch(p.at(-5,73,0),12+n%3,-1,n==1?BIRCH_LEAVES:OAK_LEAVES);
			branch(p.at(5,74,0),9+(3-n)*2,1,n==0?AZALEA_LEAVES:OAK_LEAVES);
			branch(p.at(n%2==0?-2:2,78,0),16-n,n%2==0?-1:1,OAK_LEAVES);
		}
	}

	private static void branch(KingdomLot p,int h,int side,Block leaf) {
		if (!p.near(-6,-6,6,4)) return;
		for (int i=0;i<3;i++) {
			int u=i==0?0:i==1?-side*3:side*2;
			int v=i==0?0:i==1?-3:1;
			int y=i==0?h+2:i==1?h-2:h;
			int r=i==0?4:3;
			for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
				if (v+b>2 || (a+u)*side>2) continue;
				int d=r*r-a*a-b*b;
				if (d<0) continue;
				int thick=d>8?2:d>=2?1:0;
				int tip=RealmLandscape.hash(a+u+h,b+v)%3==0?1:0;
				p.box(u+a,y-thick-1-tip,v+b,u+a,y+thick,v+b,leaf);
			}
			p.line(0,y-3,0,u,y,v,Blocks.OAK_WOOD);
		}
		p.box(0,1,0,0,h+1,0,Blocks.OAK_LOG);
		p.box(0,1,1,0,2,1,Blocks.OAK_WOOD);
		p.put(-side,1,0,Blocks.AZALEA);
	}

	private static boolean near(KingdomCanvas c,Oak t) {
		return c.near(t.x-12,t.z-12,t.x+12,t.z+12);
	}

	private static void crown(KingdomCanvas c,Oak t) {
		int x=t.x,z=t.z,y=t.fork,w=t.width;
		lobe(c,x+t.dx,y+2,z+t.dz,w,w-1,OAK_LEAVES);
		lobe(c,x-t.dx/2,y,z-t.dz/2,w-1,2,OAK_LEAVES);
		lobe(c,x+t.dz/2,y+1,z-t.dx/2,w,2,AZALEA_LEAVES);
		lobe(c,x-t.dz/2,y+4,z+t.dx/2,w-1,2,OAK_LEAVES);
		lobe(c,x+t.dx/3,y+5,z+t.dz/3,w,Math.max(2,w-2),t.light);
	}

	private static void lobe(KingdomCanvas c,int x,int y,int z,int w,int h,Block leaf) {
		for (int a=Math.max(c.minX,x-w);a<=Math.min(c.minX+15,x+w);a++)
			for (int b=Math.max(c.minZ,z-w);b<=Math.min(c.minZ+15,z+w);b++) {
				int seed=RealmLandscape.hash(a+y,b);
				double edge=w+.38*RealmLandscape.noise(a+y,b,3)+(seed%9-4)*.14;
				double d=1-((a-x)*(a-x)+(b-z)*(b-z))/(edge*edge);
				if (d<=0) continue;
				int dy=(int)Math.round(Math.sqrt(d)*h);
				// Keep the floral faces, portal planes and the outside village intact.
				int radius=a*a+b*b;
				if (radius<55*55 || radius>=59*59) continue;
				double spoke=Math.atan2(a,-b)*4/Math.PI;
				if (Math.abs(spoke-Math.rint(spoke))*41.6<9.5) continue;
				int bottom=Math.max(5,y-dy-(seed%7==0?1:0));
				if (bottom>y+dy) continue;
				c.box(a,bottom,b,a,y+dy,b,leaf);
				if (dy>1 && leaf!=OAK_LEAVES) c.put(a,bottom,b,OAK_LEAVES);
			}
	}

	private static void trunk(KingdomCanvas c,Oak t) {
		int x=t.x,z=t.z,y=t.fork;
		c.put(x,0,z,Blocks.ROOTED_DIRT);
		c.box(x,1,z,x,y+1,z,Blocks.OAK_LOG);
		if (t.width>=5) {
			int root=z+(x*x+z*z>56*56?1:-1)*Integer.signum(z);
			c.put(x,0,root,Blocks.ROOTED_DIRT);
			c.box(x,1,root,x,3,root,OAK_WOOD);
			c.put(x+Integer.signum(x),1,z,OAK_WOOD);
			c.put(x+Integer.signum(x),2,z,OAK_WOOD);
		}
		c.line(x,y,z,x+t.dx,y+2,z+t.dz,OAK_WOOD);
		c.line(x,y,z,x-t.dx/2,y,z-t.dz/2,OAK_WOOD);
		if (Math.hypot(x+t.dz/2,z-t.dx/2)>=55) c.line(x,y,z,x+t.dz/2,y+1,z-t.dx/2,OAK_WOOD);
		if (Math.hypot(x-t.dz/2,z+t.dx/2)>=55) c.line(x,y+1,z,x-t.dz/2,y+4,z+t.dx/2,OAK_WOOD);
		c.line(x,y+1,z,x+t.dx/3,y+5,z+t.dz/3,OAK_WOOD);
	}
}
