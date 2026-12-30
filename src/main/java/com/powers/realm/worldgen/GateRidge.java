package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old quarry trail leaves Ember Wood to the west. The south face falls
 * straight to the moat. The back of the ridge rolls down towards the pass. */
final class GateRidge {
	private GateRidge() {}

	static boolean reserved(int x,int z) {
		return x<=-92 && x>=-269 && z>=-362 && z<=-277;
	}

	private static double ease(double distance,double run) {
		double t=Math.clamp(distance/run,0,1);
		return t*t*(3-2*t);
	}

	// Uneven flights with level stretches on either side of the worn elbow.
	private static final int[] RISERS={99,102,106,109,111,115,120,122,126,130,133};

	private static int grade(int u) {
		int h=15;
		for(int stair:RISERS) {
			if(u<=stair) break;
			h++;
		}
		return h;
	}

	private static boolean trail(int u,int v) {
		if(u<94 || u==98 || u==99) return v>=0 && v<=2;
		if(u<98) return v==1 || v==2; // South of the oak at -95.
		if(u<106) return v>=0 && v<=1;
		if(u<117) return v>=-1 && v<=(u<110 || u>114 ? 1 : 0);
		return Math.abs(v)<=1;
	}

	private static double spur(double x,double z) {
		double t=Math.max(0,1-x*x-z*z);
		return t*t;
	}

	private static int peak(int u,int v,double fold,double grit) {
		// The two summits sit on different axes. The lower spur overlooks the water.
		double cross=v+.34*(u-184);
		double high=67+28*spur((u-201)/31.,(cross+8)/22.)
				+21*spur((u-156)/25.,(v-.18*(u-156)-4)/18.)
				+10*spur((u-187)/22.,(v-15)/13.);
		double split=1-ease(Math.abs(noise(u+84,v,9)),.18);
		return (int)Math.round(Math.max(59,high+10*fold+5*grit+5*noise(u,v,7)
				+2*noise(u,v,2)-6*split));
	}

	/** Blend from the existing bank at the edge of the birch stand. */
	private static int wood(int u,int v,int wild) {
		if(u>=124) return wild;
		double edge=Math.max(u-98,Math.abs(v+16)-31);
		double lip=Math.min(Math.min(77+v,27-v),Math.min(22,124-u));
		if(edge>=lip) return wild;
		double weather=noise(-u,v-303,9)+.33*noise(-u,v-303,4);
		double bank=10+EmberWood.bank(70-u,19+v)+Math.min(5,edge)*weather;
		return (int)Math.round(bank+(wild-bank)*ease(edge,lip));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if(c.index!=0 || !reserved(x,z)) return false;
		int u=-x,v=z+303,d=Math.abs(v);
		boolean path=u<140 && trail(u,v);
		if(u<100 && !path) return false;
		double fold=noise(x,z,15),grit=noise(x,z,4);
		int road=grade(u);
		if(path) {
			KingdomLandscape.hillside(c,0,x,z,road,seed,false);
			if(grade(u+1)>road) {
				c.put(x,road,z,Blocks.COBBLESTONE);
				c.stair(x,road+1,z,grit<-.14 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS,Direction.WEST);
			} else c.put(x,road,z,grit<-.28 ? Blocks.COBBLESTONE : seed%8==0 ? Blocks.GRASS_BLOCK
					: fold>.31 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
			if(u>=131) lip(c,x,z,road,peak(u,v,fold,grit),fold,grit);
			return true;
		}

		double rise=ease(u-100,34+5*fold)*ease(268-u,40+6*grit);
		double coast=ease(27-v,7+2*fold+grit);
		double slope=rise*coast*ease(58+v,32+8*fold);
		if(slope==0 && (u>=140 || d>20)) return false;
		int base=wood(u,v,wild);
		int summit=peak(u,v,fold,grit);
		int high=(int)Math.round(base+(summit-base)*slope);
		int y=high;
		// The water face is drawn vertically below. Leave the natural toe of the
		// hill and blend it back into the grass beyond the ends of the crag.
		if(v>=18 && u>=112 && u<=256) {
			double weight=ease(u-112,14)*ease(256-u,16);
			y=(int)Math.round(y*(1-weight)+weight*Math.min(y,2));
			KingdomLandscape.hillside(c,0,x,z,y,seed,false);
			return true;
		}
		if(u<140 && d<=20) {
			// A narrow grass hollow opens into a broad stone apron under the lip.
			double open=ease(u-119,16);
			double shoulder=ease(u-104,5)*(1-ease(u-118,5));
			double bank=Math.max(0,d-2-open*4-shoulder*2);
			double incline=ease(bank,10+3*fold+2*grit);
			double floor=road+bank*(.53+.24*grit);
			y=(int)Math.round(high+Math.min(0,floor-high)*(1-incline));
			if(bank==0) y=road;
			if(u<110 && d>2) y=(int)Math.round(base+(y-base)*ease(u-99,10));
		}
		if (AlpineBowl.terrain(c,x,z,y,seed)) return true;
		KingdomLandscape.hillside(c,0,x,z,y,seed,false);
		int shift=(int)Math.round(8*fold+4*grit);
		boolean face=v>=17 || u<145 && d<20;
		if(y>30) {
			rock(c,x,z,face ? (v>=17 ? 2 : road-1) : y-12,y,shift);
			double wet=grit+.85*fold+.35*noise(x,z,8);
			if(wet<.38-(y-36)*.024 && (u>=140 || d>=16 || y+5<high)) {
				c.put(x,y-1,z,Blocks.DIRT);
				c.put(x,y,z,wet<-.48 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
				if(seed%4==1) c.put(x,y+1,z,wet<-.68 ? Blocks.FERN : Blocks.SHORT_GRASS);
			} else if(wet>.65 && y>45 && grit>.3) {
				c.put(x,y+1,z,grit>.64 ? Blocks.ANDESITE : Blocks.STONE_SLAB);
			}
		} else if(y>=road-2 && u<140 && d<16) {
			boolean apron=u>=134 && d<=6;
			if(y>road) rock(c,x,z,road-1,y-1,shift);
			boolean worn=(grit>.38 || d>=5 && fold<-.15) && !shoulderTree(u,v);
			c.put(x,y,z,worn ? seed%3==0 ? Blocks.ANDESITE : Blocks.GRAVEL
					: fold<-.22 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if(!apron && !worn && d>2 && seed%4==0)
				c.put(x,y+1,z,grit<-.4 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
		if(u>=131 && u<140 && d<=15) lip(c,x,z,y,high,fold,grit);
		return true;
	}

	private static void lip(KingdomCanvas c,int x,int z,int floor,int high,double fold,double grit) {
		int bottom=52+(int)Math.round(grit*2+fold*2)-Math.max(0,Math.abs(z+303)-6);
		int shift=(int)Math.round(8*fold+4*grit);
		for(int y=Math.max(floor+1,bottom);y<=high;y++) {
			double cut=135+2.1*noise(z,y,6)+2.5*noise(z,y/3,5)+Math.max(0,y-60)*.19;
			if(-x<(int)Math.round(cut)) continue;
			c.put(x,y,z,stone(x,y,z,shift));
		}
	}

	private static void rock(KingdomCanvas c,int x,int z,int lo,int hi,int shift) {
		for(int y=lo;y<=hi;y++) c.put(x,y,z,stone(x,y,z,shift));
	}

	// Broad seams run obliquely through the buttresses instead of following
	// the outline of the ground. The same stone continues under the roof.
	private static Block stone(int x,int y,int z,int shift) {
		double vein=noise(x+z,y+shift,9)+.46*noise(x-z,y,4)+.18*noise(x+z,y,2);
		double bed=noise(x+z,y*2+shift,15)+.18*vein;
		if(vein<-.63 || bed<-.73) return vein<-.93 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
		if(vein<-.24 || bed<-.38) return Blocks.TUFF;
		if(vein>.76 && bed>.12) return Blocks.GRANITE;
		if(bed>.42 || vein>.26) return Blocks.ANDESITE;
		return Blocks.STONE;
	}

	private static boolean shoulderTree(int u,int v) {
		return u==111 && v==-4 || u==115 && v==4;
	}

	/** The outer nine blocks can overhang. The inner face at v=17 is solid
	 * behind every ledge, including the two lowest points in the chamber roof. */
	private static void escarpment(KingdomCanvas c) {
		int[] depth=new int[160];
		for(int x=Math.max(-256,c.minX);x<=Math.min(-112,c.minX+15);x++) {
			int u=-x;
			double fold=noise(x,-286,15),grit=noise(x,-286,4);
			double rise=ease(u-100,34+5*fold)*ease(268-u,40+6*grit);
			int top=(int)Math.round(peak(u,17,fold,grit)*rise);
			int dip=(int)Math.round(8*fold+4*grit);
			// Read a vertical section across the fault. Two shelves run partway
			// along the face and end in loose broken spurs above the water.
			depth[top+1]=depth[top+2]=17;
			for(int y=top;y>0;y--) {
				double t=(double)y/top;
				double flute=noise(u+42,y/4,5);
				double seam=1-ease(Math.abs(noise(u,y/3,8)),.14);
				double step=spur((u-155)/22.,(y-29+.29*(u-155))/7.)
						+spur((u-208)/19.,(y-46-.38*(u-208))/9.);
				double teeth=2.6*flute+1.4*noise(u,y,7)+.8*noise(u,y,3)+3*step-3.8*seam;
				// A sloping foot, a fractured bluff and a crown worn through to the back.
				double profile=26-3*t-1.5*ease(t,.21)-5.8*ease(t-.57,.43);
				int front=Math.clamp((int)Math.round(profile+teeth),17,26);
				depth[y]=front;
				for(int v=18;v<=front;v++) {
					Block rock=stone(x,y,v-303,dip);
					if(v==front && seam>.53) rock=seam>.85 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
					c.put(x,y,v-303,rock);
				}
			}
			for(int y=4;y<=top;y++) {
				int end=depth[y];
				if(end<=depth[y+1]) continue;
				double damp=noise(u+13,y,9)+.55*noise(u,y,4);
				for(int v=depth[y+1]+1;v<=end;v++) {
					int z=v-303;
					if(v>depth[y-1] || v<=depth[y+2]) continue;
					if(damp<-.35) {
						if(damp<-.6 && end-v>0) c.put(x,y+1,z,Blocks.MOSSY_COBBLESTONE);
						continue;
					}
					c.put(x,y-1,z,damp>.32 ? Blocks.MOSSY_COBBLESTONE : Blocks.COARSE_DIRT);
					c.put(x,y,z,damp>.13 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
					if(damp>.52) c.put(x,y+1,z,Blocks.OAK_LEAVES);
					else if(hash(x,y+z)%3==1) c.put(x,y+1,z,Blocks.FERN);
				}
				if(damp>.28 && end<26) {
					var vine=Blocks.VINE.defaultBlockState().setValue(BlockStateProperties.NORTH,true);
					int reach=Math.min(y-2,3+(int)(damp*6));
					for(int h=0;h<reach && depth[y-h]==end;h++) c.state(x,y-h,end-302,vine);
				}
			}
		}
	}

	static void paint(KingdomCanvas c) {
		if(c.index!=0) return;
		if(c.near(-256,-285,-112,-277)) escarpment(c);
		if(!c.near(-117,-309,-109,-297)) return;
		// The last pair of birches stand on opposite banks below the final flight.
		for(int u:new int[]{111,115}) {
			int x=-u,z=-303+(shoulderTree(u,-4) ? -4 : 4);
			int y=grade(u),top=y+(u==111 ? 9 : 7);
			for(int i=-2;i<=2;i++) for(int j=-2;j<=2;j++) {
				int d=i*i+j*j;
				if(d>5 || d==5 && hash(x+i,z+j)%3==0) continue;
				c.box(x+i,top-1,z+j,x+i,top+(d<=1 ? 2 : 0),z+j,Blocks.BIRCH_LEAVES);
			}
			c.box(x,y+1,z,x,top,z,Blocks.BIRCH_LOG);
		}
	}
}
