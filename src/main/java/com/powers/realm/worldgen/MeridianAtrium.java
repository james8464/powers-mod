package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The four clockworks share a wall but each dial reads correctly on both sides. */
final class MeridianAtrium {
	private static final Block FOOT=Blocks.POLISHED_BLACKSTONE_BRICKS, INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block CUT=Blocks.POLISHED_GRANITE, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block POST=Blocks.SPRUCE_WOOD, FILL=Blocks.BRICKS;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(), TEAL=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block SHADE=Blocks.CUT_COPPER.waxed().exposed(), SCREEN=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, HONEY=Blocks.STAINED_GLASS.orange();
	private static final int[] SIDES={-1,1};
	private static final int[] SOFFIT={17,17,16,15,14,13};
	private static final int[] CORNICE={3,2,2,1,1,1,1,2,2,3,3};

	private MeridianAtrium() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-38,-38,38,38)) return;
		for (int wall=0;wall<4;wall++) {
			var side=new KingdomLot(c,0,0,wall);
			if (side.near(31,31,38,38)) corner(side);
			if (!side.near(-30,27,30,38)) continue;
			if (side.near(-30,31,30,35)) masonry(side);
			if (side.near(-30,27,30,32)) front(side.at(0,31,2),wall,true);
			if (side.near(-30,34,30,38)) front(side.at(0,35,0),wall,false);
		}
	}

	private static void masonry(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s*6,1,31,s*30,60,35,FILL);
			p.box(s*6,1,31,s*30,3,35,FOOT);
			p.box(s*6,4,31,s*6,12,35,CUT);
			p.box(s*6,10,32,s*6,11,34,BEAM);
			p.put(s*6,6,33,LAMP);
			for (int z:new int[]{31,35}) p.box(s*6,12,z,s*6,13,z,BRASS);
		}
		for (int x=-5;x<=5;x++) {
			int y=SOFFIT[Math.abs(x)];
			p.box(x,y,31,x,60,35,FILL);
			p.box(x,y,31,x,y,35,BEAM);
			p.put(x,y,33,x==0?LAMP:INK);
		}
	}

	// Each turned plot owns one corner. The diagonal foot is wider than the
	// shaft above it and returns on both elevations beneath the roof.
	private static void corner(KingdomLot p) {
		for (int x=31;x<=38;x++) for (int z=31;z<=38;z++) {
			int d=x+z;
			if (d>74) continue;
			p.box(x,1,z,x,3,z,FOOT);
			p.box(x,4,z,x,5,z,d>=73?CUT:Blocks.GRANITE);
			p.box(x,57,z,x,59,z,d>=73?BEAM:INK);
			p.put(x,60,z,TEAL);
			if (x>37 || z>37 || d>72) continue;
			p.box(x,6,z,x,56,z,d==72?POST:CUT);
			if (x==37 || z==37 || d==72) {
				for (int y:new int[]{7,20,47,55}) p.put(x,y,z,BRASS);
				if (x==36 || z==36) p.box(x,22,z,x,45,z,BEAM);
			}
		}
		for (int y:new int[]{8,21,48,54}) {
			p.box(33,y,38,35,y,38,TEAL);
			p.box(38,y,33,38,y,35,TEAL);
			p.put(36,y,37,STUD);
			p.put(37,y,36,STUD);
		}
		for (int y:new int[]{10,49}) {
			p.box(34,y,37,34,y+3,37,LAMP);
			p.box(37,y,34,37,y+3,34,LAMP);
			p.box(34,y,38,34,y+3,38,SCREEN);
			p.box(38,y,34,38,y+3,34,SCREEN);
		}
	}

	// The local viewer always faces north. z=0 is the brick skin and the
	// machinery advances towards the viewer. At the office only the head drops.
	private static void front(KingdomLot p,int wall,boolean inside) {
		if (p.near(-10,0,10,3)) gate(p,wall==2 && !inside);
		if (p.near(-30,-1,30,3)) lanterns(p);
		for (int s:SIDES) {
			if (p.near(22*s,0,30*s,inside?4:3)) pier(p,s,inside);
			if (p.near(10*s,-1,27*s,3)) works(p,s,wall);
		}
		if (p.near(-15,-1,15,3)) dial(p,wall);
	}

	private static void gate(KingdomLot p,boolean office) {
		for (int x=-5;x<=5;x++) {
			int a=Math.abs(x),y=SOFFIT[a];
			if (office) for (int z=1;z<=3;z++) {
				int low=Math.min(y,16-z);
				p.box(x,low,z,x,y,z,BEAM);
				p.put(x,low,z,z==2 && a==3?LAMP:FOOT);
			}
			p.box(x,y,0,x,y+2,1,CUT);
			p.box(x,y,2,x,y+1,2,BEAM);
			p.put(x,y+1,3,a==0?STUD:BRASS);
			p.put(x,y+2,2,INK);
			if (a>1) p.corbel(x,y,3,Blocks.POLISHED_GRANITE_STAIRS,x<0?WEST:EAST);
		}
		for (int s:SIDES) {
			p.box(6*s,1,1,10*s,2,3,FOOT);
			p.box(6*s,3,1,10*s,3,3,CUT);
			p.box(6*s,4,1,9*s,11,2,Blocks.GRANITE);
			p.box(6*s,4,3,6*s,12,3,CUT);
			p.box(8*s,4,2,8*s,14,3,POST);
			p.box(6*s,10,1,10*s,11,3,BEAM);
			p.box(6*s,12,1,10*s,12,3,BRASS);
			p.put(s*8,11,3,STUD);
			p.box(s*6,13,1,s*8,14,2,CUT);
			if (office) p.box(s*6,13,3,s*7,14,3,BEAM);
			p.box(s*7,14,1,s*7,16,1,BEAM);
			p.corbel(s*9,9,3,Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
			p.box(s*7,5,2,s*7,8,2,LAMP);
			p.box(s*7,5,3,s*7,8,3,SCREEN);
			p.put(s*8,4,3,TEAL);
			p.put(s*8,9,3,TEAL);
			p.box(s*10,5,0,s*10,18,0,BEAM);
			p.box(s*10,6,1,s*10,8,1,HONEY);
			p.box(s*10,6,0,s*10,8,0,LAMP);
			p.line(s*10,13,1,s*6,17,1,POST);
		}
	}

	private static void pier(KingdomLot p,int s,boolean inside) {
		int out=inside?4:3;
		p.box(26*s,1,0,30*s,4,out,FOOT);
		p.box(25*s,4,1,30*s,5,out,CUT);
		p.box(26*s,6,0,30*s,55,1,Blocks.GRANITE);
		p.box(27*s,6,1,29*s,54,2,POST);
		p.box(28*s,6,3,28*s,55,3,BEAM);
		p.box(30*s,6,1,30*s,55,1,CUT);
		for (int y:new int[]{6,18,31,43,54}) {
			p.box(26*s,y,1,30*s,y,3,INK);
			p.box(27*s,y+1,2,29*s,y+1,out,SHADE);
			p.put(28*s,y+1,out,STUD);
			p.corbel(26*s,y-1,2,Blocks.POLISHED_GRANITE_STAIRS,s<0?WEST:EAST);
		}
		for (int y:new int[]{10,22,35,47}) {
			p.box(28*s,y,2,28*s,y+4,2,LAMP);
			p.box(28*s,y,3,28*s,y+4,3,SCREEN);
			p.put(28*s,y-1,3,TEAL);
			p.put(28*s,y+5,3,TEAL);
		}
	}

	private static void lanterns(KingdomLot p) {
		for (int a=0;a<CORNICE.length;a++) {
			int depth=CORNICE[a];
			p.box(-30,50+a,0,30,50+a,depth-1,a<2?BEAM:a<7?FILL:a==7?BRASS:a==10?TEAL:FOOT);
		}
		for (int x=-24;x<=24;x+=6) {
			p.box(x-2,52,0,x+2,56,0,POST);
			for (int u=-1;u<=1;u++) {
				int y=u==0?56:55;
				p.box(x+u,52,-1,x+u,y,-1,LAMP);
				p.box(x+u,52,0,x+u,y,0,u==0?Blocks.STAINED_GLASS.yellow():HONEY);
			}
			p.put(x,51,2,STUD);
			p.box(x-2,51,1,x+2,51,1,CUT);
			p.box(x-2,57,1,x+2,57,1,BEAM);
			p.put(x,57,2,TEAL);
			for (int s:SIDES) {
				p.box(x+s*2,52,1,x+s*2,56,1,BEAM);
				p.corbel(x+s,56,1,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			}
		}
	}

	// South and north counterbalance. The west train winds from below and the
	// east one hangs from the upper spindle. The long pendulums swing out of phase.
	private static void works(KingdomLot p,int s,int wall) {
		boolean high=switch (wall) {case 0 -> s>0; case 1 -> false; case 2 -> s<0; default -> true;};
		int x=20*s, y=high?42:26;
		p.box(11*s,4,0,25*s,4,1,CUT);
		p.box(11*s,5,0,11*s,17,0,POST);
		p.box(24*s,5,0,25*s,17,0,POST);
		p.box(11*s,18,0,25*s,18,1,BEAM);
		p.box(14*s,19,0,25*s,19,0,CUT);
		p.box(14*s,49,0,25*s,49,1,BEAM);
		for (int u:new int[]{12,16,20,24}) {
			p.corbel(u*s,17,1,Blocks.SPRUCE_STAIRS,NORTH);
			p.put(u*s,18,2,STUD);
		}
		// The weight travels in a narrow slit of yellow glass behind the rod.
		p.box(13*s,5,0,22*s,17,0,FOOT);
		p.box(14*s,5,0,21*s,17,0,BEAM);
		for (int u:new int[]{15,20}) {
			p.box(u*s,6,-1,u*s,16,-1,LAMP);
			p.box(u*s,6,0,u*s,16,0,HONEY);
			p.put(u*s,6,1,TEAL);
			p.put(u*s,16,1,TEAL);
		}
		int bob=(wall+s+5)%4;
		int tx=s*(16+bob),ty=high?9:8;
		p.line(18*s,17,1,tx,ty,1,INK);
		p.put(18*s,17,1,STUD);
		for (int v=-2;v<=2;v++) {
			int width=Math.abs(v)==2?1:2;
			p.box(tx-width,ty+v,1,tx+width,ty+v,1,SHADE);
			if (v!=0) p.put(tx,ty+v,2,BRASS);
		}
		p.box(tx-1,ty,2,tx+1,ty,2,BRASS);
		p.put(tx,ty,2,STUD);
		// Openwork wheels and a pair of suspended weights above the wainscot.
		for (int u:new int[]{17,23}) {
			p.box(u*s,20,0,u*s,48,0,POST);
			p.box(u*s,21,1,u*s,47,1,Blocks.IRON_CHAIN);
			int shelf=u==17?high?21:43:high?24:40;
			p.box(u*s,shelf,1,u*s,shelf+3,1,TEAL);
			p.put(u*s,shelf,1,BRASS);
		}
		p.box(11*s,high?19:48,0,16*s,high?19:48,0,Blocks.GRANITE);
		p.line(s*12,high?22:46,0,s*18,high?28:40,0,POST);
		wheel(p,x,y,high);
		pinion(p,s*21,high?31:37,high?BRASS:TEAL);
		pinion(p,s*14,high?20:48,high?SHADE:BRASS);
	}

	private static void wheel(KingdomLot p,int x,int y,boolean high) {
		Block metal=high?TEAL:BRASS;
		// A twelve-tooth rim leaves four deep cut-outs around the spindle.
		for (int a=-7;a<=7;a++) for (int b=-7;b<=7;b++) {
			int l=Math.max(Math.abs(a),Math.abs(b)),m=Math.min(Math.abs(a),Math.abs(b));
			int d=a*a+b*b;
			boolean tooth=l==7 && m<=1 || l==6 && (m==3 || m==4) || l==5 && m==4;
			if (d>39 && !tooth) continue;
			p.put(x+a,y+b,0,INK);
			boolean spoke=high?a==0 || b==0:Math.abs(a)==Math.abs(b);
			if (d>=21 || spoke || d<=4) p.put(x+a,y+b,1,metal);
			if (d>=23 && d<=33) p.put(x+a,y+b,2,high?SHADE:BRASS);
			if (d>=34 && !tooth) p.put(x+a,y+b,1,SHADE);
			if (spoke && d>1 && d<21) p.put(x+a,y+b,2,BEAM);
		}
		for (int s:SIDES) {
			p.put(x+s,y,2,LAMP);
			p.put(x,y+s,2,LAMP);
			p.put(x+s*5,y,2,STUD);
			p.put(x,y+s*5,2,STUD);
		}
		p.put(x,y,2,INK);
		p.put(x,y,3,STUD);
	}

	private static void pinion(KingdomLot p,int x,int y,Block metal) {
		for (int a=-4;a<=4;a++) for (int b=-4;b<=4;b++) {
			int d=a*a+b*b;
			boolean tooth=d==16 || Math.abs(a)==Math.abs(b) && d==18;
			if (d>13 && !tooth) continue;
			p.put(x+a,y+b,0,FOOT);
			if (d<5 || d>=8) p.put(x+a,y+b,1,metal);
			if (d>=8 && d<=10 || tooth) p.put(x+a,y+b,2,metal);
		}
		p.put(x,y,2,STUD);
	}

	// Coordinates on the face run right and up. The shorter hand has a broad
	// shoulder while the minute hand is a continuous narrow black pointer.
	private record Reading(int hourX,int hourY,int minuteX,int minuteY) {}
	private static final Reading[] TIMES={
			new Reading(-6,4,8,5),   // south 10:10
			new Reading(7,2,0,-9),   // west  02:30
			new Reading(-6,-4,-5,8), // north 07:55
			new Reading(1,-7,-9,0)   // east  05:45
	};

	private static void dial(KingdomLot p,int wall) {
		for (int a=-15;a<=15;a++) for (int b=-15;b<=15;b++) {
			int d=a*a+b*b;
			if (d>240) continue;
			int y=34+b;
			if (d<=156) {
				// An opal layer carries light from two concentric rings behind it.
				boolean light=d<5 || d>=30 && d<=42 || d>=111 && d<=130;
				p.put(a,y,-1,light?Blocks.PEARLESCENT_FROGLIGHT:Blocks.SMOOTH_QUARTZ);
				p.put(a,y,0,Blocks.STAINED_GLASS.white());
			} else {
				p.put(a,y,0,INK);
				p.put(a,y,1,d<175?INK:d<212?BRASS:FOOT);
				if (d>=185 && d<209) p.put(a,y,2,SHADE);
			}
		}
		for (int s:SIDES) {
			p.box(s*10,34,1,s*12,34,1,INK);
			p.box(0,34+s*10,1,0,34+s*12,1,INK);
			p.box(s*14,33,2,s*14,35,2,BRASS);
			p.box(-1,34+s*14,2,1,34+s*14,2,BRASS);
			p.put(s*14,34,2,STUD);
			p.put(0,34+s*14,2,STUD);
			for (int t:SIDES) {
				p.put(s*6,34+t*10,1,INK);
				p.put(s*5,34+t*9,1,INK);
				p.put(s*10,34+t*6,1,INK);
				p.put(s*9,34+t*5,1,INK);
				p.put(s*12,34+t*7,2,STUD);
				p.put(s*7,34+t*12,2,STUD);
			}
		}
		var time=TIMES[wall];
		int x=time.hourX,y=time.hourY;
		pointer(p,0,0,x,y);
		if (Math.abs(x)>Math.abs(y)) pointer(p,x/3,1+y/3,x-x/3,1+y-y/3);
		else pointer(p,1+x/3,y/3,1+x-x/3,y-y/3);
		pointer(p,0,0,time.minuteX,time.minuteY);
		p.put(0,34,2,STUD);
	}

	// Round before the lot rotates the dial. A world-space line rounds the
	// halfway pixel of the 55-minute hand differently on opposite faces.
	private static void pointer(KingdomLot p,int left,int low,int right,int high) {
		int dx=right-left,dy=high-low;
		int steps=Math.max(Math.abs(dx),Math.abs(dy));
		for (int i=0;i<=steps;i++) {
			double t=(double)i/steps;
			p.put(left+(int)Math.round(dx*t),34+low+(int)Math.round(dy*t),1,INK);
		}
	}
}
