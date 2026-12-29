package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_WOOD;

/** Two narrow hanging woods on the lips of the ferry wall. The watch walk passes between them. */
final class HubWood {
	private HubWood() {}

	// Roots, height of the main fork, reach of the longest limb, crown width and sunlit foliage.
	private record Oak(int x,int z,int fork,int dx,int dz,int width,Block light) {}

	private static final Oak[] WOOD={
			// Keep the notch under the ferry's dipping north fin. The stems lean away from it.
			new Oak(14,-45,37, 3, 2,3,OAK_LEAVES),
			new Oak(23,-41,40, 5, 2,5,AZALEA_LEAVES),
			new Oak(34,-46,43, 2, 5,4,OAK_LEAVES),
			// A high back row between the bell flower and sun wheel.
			new Oak(41,-23,39,-3,-4,4,BIRCH_LEAVES),
			new Oak(52,-24,44,-4, 5,5,OAK_LEAVES),
			new Oak(45,-13,38,-1, 5,4,AZALEA_LEAVES),
			// A spreading pair with a break where the sun reaches the meadow.
			new Oak(46,  7,38,-4, 3,3,OAK_LEAVES),
			new Oak(55, 16,41, 2,-5,4,AZALEA_LEAVES),
			new Oak(42, 21,43,-5, 4,6,OAK_LEAVES),
			// A leaning veteran shelters the lower coppice over the homeward path.
			new Oak(26, 39,43,-6, 1,5,OAK_LEAVES),
			new Oak(17, 44,38,-3,-3,4,AZALEA_LEAVES),
			new Oak(17, 55,40,-5,-4,5,BIRCH_LEAVES),
			new Oak( 8, 46,37,-2, 3,3,OAK_LEAVES),
			new Oak(-7, 46,40,-5,-1,4,AZALEA_LEAVES),
			new Oak(-22,53,44, 5, 3,5,OAK_LEAVES),
			new Oak(-24,41,38,-3,-4,4,OAK_LEAVES),
			// Dense shaded boughs above the western arcade, thinning towards the crescent.
			new Oak(-41,23,38, 3, 3,4,AZALEA_LEAVES),
			new Oak(-44,17,41, 1,-6,5,OAK_LEAVES),
			new Oak(-55,17,44,-4, 3,4,OAK_LEAVES),
			new Oak(-46, 8,37,-3,-1,3,BIRCH_LEAVES),
			new Oak(-46,-9,39, 3,-4,4,OAK_LEAVES),
			new Oak(-54,-20,42, 4,-6,6,AZALEA_LEAVES),
			new Oak(-41,-24,40, 3, 3,4,OAK_LEAVES),
			// A low gap over the fire lily, framed by two light crowns.
			new Oak(-26,-39,39,-5, 2,4,BIRCH_LEAVES),
			new Oak(-27,-51,44, 5,-1,5,OAK_LEAVES),
			new Oak(-19,-43,42, 5, 3,5,AZALEA_LEAVES),
			new Oak( -9,-46,38, 3, 1,3,OAK_LEAVES)
	};

	static void paint(KingdomCanvas c) {
		for (Oak t:WOOD) if (near(c,t)) bank(c,t);
		hangingGardens(c);
		backwoods(c);
		for (Oak t:WOOD) if (near(c,t)) crown(c,t);
		// Set the wood last so neighbouring leaves never cut a branch in half at a chunk edge.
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
				if (v+b>2) continue;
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

	private static void bank(KingdomCanvas c,Oak t) {
		int w=t.width+2;
		for (int x=Math.max(c.minX,t.x-w);x<=Math.min(c.minX+15,t.x+w);x++)
			for (int z=Math.max(c.minZ,t.z-w);z<=Math.min(c.minZ+15,t.z+w);z++) {
				double r=Math.hypot(x,z);
				if (r>=49 && r<57) continue;
				int seed=RealmLandscape.hash(x,z);
				double slope=Math.hypot(x-t.x,z-t.z)/w+.18*RealmLandscape.noise(x,z,3);
				if (slope>1 || r<44+2*slope || r>61-2*slope) continue;
				// Rooted into the cornice. The eaves curl down between the high glazed flowers.
				int top=slope<.45?35:slope<.74?34:33;
				double spoke=Math.atan2(x,-z)*4/Math.PI;
				double u=Math.abs(spoke-Math.rint(spoke))*41.6;
				// At the open arcades the cornice ends a block earlier on both sides.
				if (r<48 || r>=58 || u>=16.5 || r>=57 && u<8.5) {
					c.put(x,31,z,Blocks.MOSSY_COBBLESTONE);
					c.put(x,32,z,r<46?Blocks.MOSS_BLOCK:Blocks.ROOTED_DIRT);
				}
				if (r>=58) drape(c,x,z,seed,u);
				if (top>33) c.box(x,33,z,x,top-1,z,r<46?Blocks.MOSS_BLOCK:Blocks.ROOTED_DIRT);
				c.put(x,top,z,Blocks.MOSS_BLOCK);
				if (slope>.66 && seed%4!=0) {
					c.put(x,top+1,z,seed%5==0?AZALEA_LEAVES:OAK_LEAVES);
					if (seed%3==0) c.put(x,top+2,z,OAK_LEAVES);
				} else if (seed%3==0) c.put(x,top+1,z,seed%9==0?Blocks.POPPY:Blocks.FERN);
			}
	}

	private static void drape(KingdomCanvas c,int x,int z,int seed,double u) {
		int drop=u>16.6?3+seed%8:u>4?1+seed%2:1;
		c.box(x,31-drop,z,x,30,z,OAK_LEAVES);
		if (drop>4) c.put(x,31-drop,z,seed%6==0?Blocks.FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
	}

	// Hem of each garden, clockwise from the red doorway. Negative stations run over the
	// low bud, positive ones above the larger leaded flower. Leave sky over each keystone.
	private static final int[] STATIONS={-18,-13,-9,-6,-3,-1, 1, 3, 5, 9,14,18};
	private static final int[][] HEMS={
			{35, 28, 26, 23, 12, 18, 20, 16, 29, 29, 32, 37},
			{38, 34, 29, 26, 20, 17, 11, 15, 26, 31, 28, 36},
			{36, 29, 29, 24, 15, 11, 16, 24, 29, 32, 34, 38},
			{35, 28, 24, 26, 21, 20, 16, 12, 25, 29, 31, 36},
			{36, 34, 27, 23, 10, 16, 22, 15, 27, 31, 28, 35},
			{37, 31, 25, 25, 16, 19, 15, 10, 27, 29, 34, 38},
			{36, 28, 27, 23, 13, 12, 19, 23, 26, 30, 29, 36},
			{38, 33, 29, 26, 19, 14, 11, 19, 28, 31, 32, 36}
	};

	private static double hem(int bay,double station) {
		int[] line=HEMS[bay];
		if (station<=STATIONS[0]) return line[0];
		for (int i=1;i<STATIONS.length;i++) if (station<=STATIONS[i]) {
			double t=(station-STATIONS[i-1])/(STATIONS[i]-STATIONS[i-1]);
			return line[i-1]+t*(line[i]-line[i-1]);
		}
		return line[line.length-1];
	}

	private static void hangingGardens(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r2=x*x+z*z;
			if (r2<40*40 || r2>=49*49) continue;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int bay=(int)Math.floor(spoke);
			double s=(spoke-bay-.5)*41.6;
			if (Math.abs(s)>=15 || r2>=48*48 && Math.abs(s)>4) continue;
			double r=Math.sqrt(r2);
			double fold=RealmLandscape.noise(x+17,z,4);
			double fringe=RealmLandscape.noise(x,z+37,2);
			int seed=RealmLandscape.hash(x,z);
			// The longest tendrils hang clear of the masonry. Round the ends back into
			// the wall and let small banks of leaves break over the exposed soil above.
			double reach=r-44.3-1.65*fold;
			double line=hem(Math.floorMod(bay,8),s+.7*fold);
			int low=(int)Math.round(line+.48*reach*reach+2*fringe+(seed%5-2)*.5);
			int high=(int)Math.round(35+1.8*fold+fringe-.36*reach*reach);
			// Protect the two flower heights, arch linings, keystone and white figure.
			int clear=Math.abs(s)>12?30:s>4?29:s< -4?24:10;
			if (x>=10 && x<=23 && z>=35 && z<=43) clear=31;
			low=Math.max(low,clear);
			if (r>=46 && low<29 && Math.abs(s)>4) low=29;
			if (r>=46) high=Math.min(high,30);
			if (low>high) continue;
			c.box(x,low,z,x,high,z,OAK_LEAVES);
			int tip=Math.min(high,low+1+seed%3);
			if (fold>-.32) c.box(x,low,z,x,tip,z,AZALEA_LEAVES);
			if (fringe<-.4 && seed%3==0) c.put(x,low,z,Blocks.FLOWERING_AZALEA_LEAVES);
			if (high>33 && fold>.1) c.put(x,high,z,AZALEA_LEAVES);
		}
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
				int r=a*a+b*b;
				int bottom=Math.max(r>=49*49 && r<57*57?38:33,y-dy-(seed%7==0?1:0));
				if (bottom>y+dy) continue;
				c.box(a,bottom,b,a,y+dy,b,leaf);
				if (dy>1 && leaf!=OAK_LEAVES) c.put(a,bottom,b,OAK_LEAVES);
			}
	}

	private static void trunk(KingdomCanvas c,Oak t) {
		int x=t.x,z=t.z,y=t.fork;
		c.box(x,35,z,x,y+1,z,Blocks.OAK_LOG);
		if (t.width>=5) {
			int root=z+(x*x+z*z>56*56?1:-1)*Integer.signum(z);
			c.box(x,35,root,x,y-1,root,OAK_WOOD);
		}
		c.line(x,y,z,x+t.dx,y+2,z+t.dz,OAK_WOOD);
		c.line(x,y,z,x-t.dx/2,y,z-t.dz/2,OAK_WOOD);
		c.line(x,y,z,x+t.dz/2,y+1,z-t.dx/2,OAK_WOOD);
		c.line(x,y+1,z,x-t.dz/2,y+4,z+t.dx/2,OAK_WOOD);
		c.line(x,y+1,z,x+t.dx/3,y+5,z+t.dz/3,OAK_WOOD);
	}
}
