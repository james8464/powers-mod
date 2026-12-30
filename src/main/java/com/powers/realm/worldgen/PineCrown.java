package com.powers.realm.worldgen;

import java.util.ArrayList;

/** Spruce sections. One bit per block above the old forest floor.
 * A column can carry several sprays with daylight between them. */
final class PineCrown {
	record Spray(int x,int z,long wood,long leaf) {}
	final Spray[] sprays;
	final int radius;

	static final PineCrown GRAND=grand(), FORK=fork(), SPIRE=spire(), SKIRT=skirt(),
			LEAN=lean(), FIR=fir(), SNAG=snag();

	private PineCrown(Draft d) {
		int r=0;
		var columns=new ArrayList<Spray>();
		for (int x=-10;x<=10;x++) for (int z=-10;z<=10;z++) {
			int k=Draft.index(x,z);
			long timber=d.log[k],pine=d.pine[k]&~timber;
			if ((pine|timber)==0) continue;
			r=Math.max(r,Math.max(Math.abs(x),Math.abs(z)));
			columns.add(new Spray(x,z,timber,pine));
		}
		radius=r;
		sprays=columns.toArray(Spray[]::new);
	}

	// A hollow below the fork opens on the water side, where two
	// lower limbs have died back. The remaining leader is off axis.
	private static PineCrown grand() {
		var d=new Draft();
		d.shaft(0,1,0,26);
		d.shaft(1,1,0,17);
		d.shaft(1,1,-1,12);
		d.shaft(0,1,-1,22);
		d.spur(0,5,0,"SSWS");
		d.spur(0,4,-1,"WNNW");
		d.spur(1,3,0,"EESE");
		d.spur(1,3,-1,"NNE");
		d.stem(0,7,0,"WWWS");
		d.stem(1,9,0,"ESEE");
		d.bow(1,12,-1,"ENEENEE");
		d.bow(0,13,-1,"NNNWNNWN");
		d.bow(0,14,0,"WWSWWWSW");
		d.bow(1,15,0,"SSESSSES");
		d.bow(0,16,-1,"WWNWNWW");
		d.bow(1,17,-1,"NENNNEN");
		d.bow(1,18,0,"EESESEE");
		d.bow(0,18,0,"SWWSSWS");
		d.bow(0,20,0,"SSSWS");
		d.bow(0,20,0,"WWNWWW");
		d.bow(0,21,-1,"ENENEN");
		d.bow(0,22,-1,"NNWNN");
		d.bow(0,23,0,"EESSEE");
		d.bow(0,24,0,"WSWSS");
		d.bow(0,25,0,"SSSE");
		d.bow(0,26,0,"ENEEE");
		d.shaft(-1,26,0,34);
		d.bow(-1,26,0,"WWNWN");
		d.bow(-1,27,0,"NNEN");
		d.bow(-1,28,0,"SWSW");
		d.bow(-1,29,0,"SESE");
		d.candle(-1,34,0);
		return new PineCrown(d);
	}

	// A wind split, then two very different ages of regrowth.
	private static PineCrown fork() {
		var d=new Draft();
		d.shaft(0,1,0,15);
		d.shaft(-1,1,0,10);
		d.spur(-1,3,0,"WSW");
		d.spur(0,4,0,"SSSE");
		d.spur(0,4,0,"NEN");
		d.stem(0,7,0,"EEN");
		d.shaft(-2,10,0,21);
		d.shaft(-2,21,1,24);
		d.shaft(1,15,0,18);
		d.shaft(2,18,0,29);
		d.bow(-2,11,0,"WWWSWW");
		d.bow(0,12,0,"SSESSS");
		d.bow(0,13,0,"NNNENN");
		d.bow(-2,14,0,"WNWNN");
		d.bow(-2,16,0,"SWSSW");
		d.bow(1,16,0,"EEESE");
		d.bow(-2,17,0,"WWNW");
		d.bow(-2,19,0,"NNN");
		d.bow(2,19,0,"NENNE");
		d.bow(2,20,0,"SSSES");
		d.bow(2,21,0,"EEEN");
		d.bow(2,22,0,"NWNN");
		d.bow(2,23,0,"SWSS");
		d.bow(2,24,0,"SEE");
		d.candle(-2,24,1);
		d.candle(2,29,0);
		return new PineCrown(d);
	}

	private static PineCrown spire() {
		var d=new Draft();
		d.shaft(0,1,0,28);
		d.shaft(0,1,1,6);
		d.spur(0,3,0,"NNW");
		d.spur(0,3,1,"WWS");
		d.spur(0,3,0,"EEE");
		d.stem(0,8,0,"NNE");
		d.stem(0,10,0,"WW");
		d.bow(0,12,0,"WSWWW");
		d.bow(0,12,0,"ESSEE");
		d.bow(0,13,0,"NNENNN");
		d.bow(0,15,0,"EEENN");
		d.bow(0,16,0,"NWWNW");
		d.bow(0,16,0,"SSSSW");
		d.bow(0,17,0,"WSWW");
		d.bow(0,18,0,"NNNE");
		d.bow(0,19,0,"ESES");
		d.bow(0,20,0,"WWSW");
		d.bow(0,21,0,"ENEE");
		d.bow(0,22,0,"SSSE");
		d.bow(0,23,0,"NWN");
		d.candle(0,28,0);
		return new PineCrown(d);
	}

	private static PineCrown skirt() {
		var d=new Draft();
		d.shaft(0,1,0,22);
		d.spur(0,2,0,"WS");
		d.spur(0,2,0,"EEN");
		d.bow(0,6,0,"SSSWSS");
		d.bow(0,7,0,"EEENEE");
		d.bow(0,8,0,"WNNNWW");
		d.bow(0,9,0,"WWWSW");
		d.bow(0,9,0,"NNNENE");
		d.bow(0,10,0,"ESEES");
		d.bow(0,11,0,"SSWW");
		d.bow(0,12,0,"WNNWN");
		d.bow(0,13,0,"ENEEN");
		d.bow(0,14,0,"WWWS");
		d.bow(0,15,0,"SSES");
		d.bow(0,16,0,"NNNW");
		d.bow(0,17,0,"EENE");
		d.candle(0,22,0);
		return new PineCrown(d);
	}

	private static PineCrown lean() {
		var d=new Draft();
		d.shaft(0,1,0,6);
		d.spur(0,3,0,"WWN");
		d.spur(0,2,0,"SE");
		d.shaft(1,6,0,10);
		d.shaft(2,10,0,14);
		d.shaft(3,14,0,19);
		d.bow(1,7,0,"ENENN");
		d.bow(1,8,0,"SESES");
		d.stem(1,9,0,"WWW");
		d.bow(2,10,0,"ESEEE");
		d.bow(2,11,0,"NNENN");
		d.bow(2,12,0,"SSSEE");
		d.bow(2,13,0,"WNW");
		d.bow(3,14,0,"ENEE");
		d.candle(3,19,0);
		return new PineCrown(d);
	}

	private static PineCrown fir() {
		var d=new Draft();
		d.shaft(0,1,0,12);
		d.bow(0,4,0,"NWWW");
		d.bow(0,5,0,"SSES");
		d.bow(0,5,0,"ENE");
		d.bow(0,6,0,"WNW");
		d.bow(0,7,0,"ESE");
		d.candle(0,12,0);
		return new PineCrown(d);
	}

	private static PineCrown snag() {
		var d=new Draft();
		d.shaft(0,1,0,11);
		d.shaft(1,10,0,14);
		d.spur(0,2,0,"EE");
		d.spur(0,3,0,"NNW");
		d.stem(0,6,0,"SW");
		d.stem(0,8,0,"EENE");
		d.bow(0,9,0,"NWN");
		d.stem(1,12,0,"EE");
		return new PineCrown(d);
	}

	private static final class Draft {
		private final long[] log=new long[21*21],pine=new long[21*21];

		static int index(int x,int z) {
			return (x+10)*21+z+10;
		}

		void shaft(int x,int first,int z,int top) {
			for (int y=first;y<=top;y++) log[index(x,z)]|=1L<<y;
		}

		private void needle(int x,int y,int z) {
			pine[index(x,z)]|=1L<<y;
		}

		void candle(int x,int top,int z) {
			bow(x,top-4,z,"WWN");
			bow(x,top-3,z,"SSE");
			bow(x,top-2,z,"NE");
			bow(x,top-1,z,"WN");
			needle(x+1,top,z);
			needle(x,top,z+1);
			needle(x,top+1,z);
			needle(x,top+2,z);
		}

		private static int dx(char step) {
			return step=='E'?1:step=='W'?-1:0;
		}

		private static int dz(char step) {
			return step=='S'?1:step=='N'?-1:0;
		}

		void spur(int x,int y,int z,String steps) {
			for (int i=0;i<steps.length();i++) {
				x+=dx(steps.charAt(i));
				z+=dz(steps.charAt(i));
				shaft(x,1,z,Math.max(1,y-i));
			}
		}

		void stem(int x,int y,int z,String steps) {
			for (int i=0;i<steps.length();i++) {
				x+=dx(steps.charAt(i));
				z+=dz(steps.charAt(i));
				shaft(x,y,z,y);
			}
		}

		// Only the heavier limbs sag at the elbow. Drooping outer twigs
		// curtain one side of a bough, leaving a slit on the other side.
		void bow(int x,int y,int z,String steps) {
			int len=steps.length();
			for (int i=0;i<len;i++) {
				int u=dx(steps.charAt(i)),v=dz(steps.charAt(i));
				x+=u;
				z+=v;
				if (len>4 && i==len/2) {
					shaft(x,y,z,y);
					y--;
				}
				if (i<len-2) shaft(x,y,z,y);
				else needle(x,y,z);
				boolean right=((x+y-z)&1)==0;
				if (i==len-1) {
					if (len>=4) needle(x,y-1,z);
					continue;
				}
				if (i>0 || len<5) needle(x,y+1,z);
				if (i==0 && len>5) continue;
				for (int s=-1;s<=1;s+=2) {
					int a=x+s*v,b=z-s*u;
					needle(a,y,b);
					if (len<4 || i<1) continue;
					needle(a,y-1,b);
					if (right==(s>0) && i+2<len) {
						needle(a+s*v,y,b-s*u);
						needle(a+s*v,y-1,b-s*u);
						if (len>5) needle(a+s*v,y-2,b-s*u);
					}
				}
			}
		}
	}
}
