package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The broken east shoulder above Larkspur. u east and d north of the old signal site. */
final class LarkspurBluff {
	private LarkspurBluff() {}

	private static final int X=-173,Z=-395;
	private record Tread(int y,Direction up) {}
	private static final Tread[][] TRAIL=trail();

	// Two-wide rock stairs with rest landings at each bend. Every tread is laid out once.
	private static Tread[][] trail() {
		var t=new Tread[16][43];
		landing(t,13,14,31,17);
		run(t,13,30,17,8,7,Direction.SOUTH);
		landing(t,10,14,21,24);
		run(t,10,20,24,11,9,Direction.SOUTH);
		landing(t,10,14,8,33);
		run(t,13,7,33,16,14,Direction.SOUTH);
		landing(t,13,14,-10,47);
		run(t,12,-10,47,6,6,Direction.WEST);
		landing(t,5,6,-10,53);
		run(t,5,-8,53,8,8,Direction.NORTH);
		landing(t,5,6,0,61);
		run(t,4,0,61,2,2,Direction.WEST);
		return t;
	}

	private static void landing(Tread[][] t,int from,int to,int north,int y) {
		var flat=new Tread(y,null);
		for (int u=from;u<=to;u++) t[u][north+10]=t[u][north+11]=flat;
	}

	private static void run(Tread[][] t,int u,int d,int y,int length,int rise,Direction up) {
		int du=up.getStepX(),dd=-up.getStepZ();
		for (int i=0;i<length;i++) {
			int a=(i*rise+length/2)/length,b=((i+1)*rise+length/2)/length;
			var step=new Tread(y+b,a==b?null:up);
			t[u][d+10]=t[u+Math.abs(dd)][d+10+Math.abs(du)]=step;
			u+=du;
			d+=dd;
		}
	}

	private static Tread step(int u,int d) {
		return u<3 || u>14 || d<-10 || d>32 ? null : TRAIL[u][d+10];
	}

	private static double ease(double a) {
		double t=Math.clamp(a,0.,1.);
		return t*t*(3-2*t);
	}

	// The knoll on the east keeps the path cut into the hillside. Let the outside bank
	// fall more sharply than the inside rather than tracing a wall along the stairs.
	private static int bank(int u,int d,int top) {
		if (u<0 || u>17 || d<-13 || d>35) return top;
		int best=13,level=top;
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int distance=i*i+j*j;
			if (distance>=best) continue;
			var p=step(u+i,d+j);
			if (p!=null) {
				best=distance;
				level=p.y();
			}
		}
		return (int)Math.round(top+(level-top)*ease((12-best)/13.));
	}

	/** ground is the finished height from Larkspur's village blend, before any blocks are placed. */
	static boolean terrain(KingdomCanvas c,int x,int z,int ground,int seed) {
		int u=x-X,d=Z-z;
		if (u<=-9 || u>=19 || d<=-21 || d>=37 || u<=0 && d>=14) return false;
		boolean summit=Math.abs(u)<=2 && d>=-3 && d<=9;
		boolean tree=u==4 && d==5;
		var tread=step(u,d);
		double fold=Quarry.relief(2,x,z);
		double seam=noise(x-9,z+27,6),cut=noise(x,z,3);
		double side=u<0 ? Math.max(0,-u-2)/7. : Math.max(0,u-2)/17.;
		double end=d>9 ? (d-9)/(5.+Math.clamp(u*1.8,0.,13.)) : Math.max(0,-d-3)/18.;
		double radius=Math.hypot(side,end);
		double grain=(fold*.28+seam*.19+cut*.10)*Math.min(1.,radius*3.);
		double margin=Math.min(Math.min(u+9,19-u),Math.min(d+21,37-d));
		if (d>9) margin=Math.min(margin,Math.hypot(Math.max(0,u),Math.max(0,14-d)));
		double rise=ease(1-radius+grain)*ease(margin/4.);
		int top=(int)Math.round(ground+(63-ground)*rise);
		if (summit) top=63;
		else if (tree) top=62;
		else if (tread!=null) top=tread.y();
		else {
			top=Math.min(62,bank(u,d,top));
			if (top==ground) return false;
		}
		int surface=tread!=null && tread.up()!=null ? top-1 : top;
		int foot=Math.min(ground,surface);
		KingdomLandscape.hillside(c,2,x,z,foot,seed,false);
		if (surface>foot) {
			// Deep, curving beds of tuff. The upper stone splits along near-vertical joints.
			int bed=foot+(int)Math.round(7+6*seam+4*fold);
			int lip=46+(int)Math.round(7*fold+3*cut-.32*d);
			c.box(x,foot,z,x,surface,z,seam<-.31 ? Blocks.ANDESITE : Blocks.STONE);
			if (bed>=foot) c.box(x,foot,z,x,Math.min(bed,surface),z,Blocks.TUFF);
			if (lip>foot && lip<surface) {
				c.put(x,lip,z,cut>.18 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
				if (lip+2<=surface) c.box(x,lip+1,z,x,lip+2,z,Blocks.ANDESITE);
			}
		}
		if (tread!=null) {
			boolean moss=seam+.4*cut>.12;
			c.put(x,surface,z,moss ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE);
			if (tread.up()!=null) c.stair(x,top,z,moss?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,tread.up());
		} else if (summit) {
			// Keep the whole 5 by 13 shelf clear, including the two ends of the emplacement.
			c.put(x,63,z,cut<-.24 ? Blocks.ANDESITE : seam>.24 ? Blocks.STONE : Blocks.GRASS_BLOCK);
		} else if (tree) {
			c.put(x,top,z,Blocks.ROOTED_DIRT);
		} else if (rise<.16 || cut+.54*seam>-.18) {
			c.put(x,top-1,z,Blocks.DIRT);
			c.put(x,top,z,Blocks.GRASS_BLOCK);
			if (seed%4==0) c.put(x,top+1,z,seed%11==0 ? Blocks.CORNFLOWER : Blocks.SHORT_GRASS);
		} else {
			c.put(x,top,z,cut<-.52 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
		}
		return true;
	}

	// The old oak leans east, clear of the sight line from the gate.
	static void paint(KingdomCanvas c) {
		if (!c.near(X+3,Z-9,X+12,Z)) return;
		int x=X+4,z=Z-5;
		crown(c,x+2,69,z-1,3);
		crown(c,x+4,70,z+2,3);
		crown(c,x+6,68,z,2);
		c.box(x,63,z,x,65,z,Blocks.OAK_LOG);
		c.box(x+1,65,z,x+1,67,z,Blocks.OAK_WOOD);
		c.box(x+2,67,z,x+2,69,z,Blocks.OAK_WOOD);
		c.box(x+2,67,z,x+5,67,z,Blocks.OAK_WOOD);
		c.box(x+3,68,z,x+3,68,z+2,Blocks.OAK_WOOD);
		c.put(x+3,69,z+2,Blocks.OAK_LOG);
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int radius) {
		for (int u=-radius;u<=radius;u++) for (int v=-radius;v<=radius;v++) {
			int span=radius*radius-u*u-v*v+hash(x+u,z+v)%3-1;
			if (span<0) continue;
			c.box(x+u,y-(span>3?1:0),z+v,x+u,y+(span>6?2:span>2?1:0),z+v,Blocks.OAK_LEAVES);
		}
	}
}
