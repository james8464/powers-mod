package com.powers.realm.worldgen;

import com.powers.AshGrassBlock;
import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The grey pasture beyond the Still Sea. All contours use the same absolute block coordinates. */
public final class BeyondMeadow {
	public static final BlockPos LANDING=new BlockPos(8,74,2000);
	public static final BlockPos WAYSTEP=LANDING.north(8);
	public static final BlockPos LAPIS=LANDING.north(6);
	public static final BlockPos FOOT=new BlockPos(8,94,2097);
	private static final int X=8, Z=2000, WATER=69, EDGE=376;
	// Low shelves of stone break the rise from the northern strand into half steps.
	private static final int[] LEDGES={-236,-219,-206,-184,-151,-139,-133,-105,-87,-62,
			26,30,32,34,36,39,41,44,46,50,61,70,79,81,83,85,88,90,92,95};

	private BeyondMeadow() {}

	private static double ease(double value) {
		double t=Math.clamp(value,0.,1.);
		return t*t*(3-2*t);
	}

	/** Restore the ordinary sky before the first strand of moss reaches the player. */
	public static double weight(double x,double z) {
		double u=x-X-.5,v=z-Z-.5;
		if (Math.abs(u)>=EDGE || Math.abs(v)>=EDGE) return 0;
		double d=u*u+v*v;
		if (d<=312*312) return 1;
		return ease((EDGE-Math.sqrt(d))/64);
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN || land.minX>X+EDGE || land.minX+15<X-EDGE
				|| land.minZ>Z+EDGE || land.minZ+15<Z-EDGE) return false;
		int dx=Math.clamp(X,land.minX,land.minX+15)-X,dz=Math.clamp(Z,land.minZ,land.minZ+15)-Z;
		if (dx*dx+dz*dz>EDGE*EDGE) return false;
		for (int x=land.minX;x<land.minX+16;x++) for (int z=land.minZ;z<land.minZ+16;z++) {
			int u=x-X,v=z-Z;
			double strand=inland(u,v);
			if (strand<=0) offshore(land,x,z);
			else column(land,x,z,u,v,ground(u,v,strand));
		}
		if (dx*dx+dz*dz<=250*250) BeyondGroves.paint(land);
		if (land.minX<=67 && land.minX+15>=-52 && land.minZ<=2255 && land.minZ+15>=2098)
			BeyondSpires.paint(land);
		if (land.minX<=74 && land.minX+15>=-55 && land.minZ<=2279 && land.minZ+15>=2246) firs(land);
		return true;
	}

	private static void offshore(RealmLandscape land,int x,int z) {
		// A bed belongs to one 2x2 cell. Fade both halves and their reflections together.
		int a=x&~1,b=z&~1;
		double shelter=b>Z+235?29*lobe((a-X)/160.,0):0;
		double drift=ease((Math.hypot(a-X,b-Z)-320-shelter)/(52-shelter));
		if (drift>=1 || hash(a-81,b+43)<drift*Integer.MAX_VALUE) {
			StillSea.column(land,x,z,48);
			return;
		}
		land.put(x,-32,z,Blocks.BEDROCK);
		land.put(x,-31,z,Blocks.CONCRETE.lightBlue());
		land.state(x,FLOOR,z,StillMirrorBlock.surface());
	}

	/** Signed depth into the shoreline. The calm fringe extends past every promontory. */
	private static double inland(int u,int v) {
		double radius=Math.hypot(u,v);
		if (radius>312) return -1;
		if (radius<178) return 48;
		double head=279-radius+noise(u+71,v-197,83)*22+noise(u+12,v+33,26)*9+noise(u-7,v,8)*2;
		double cove=lobe((u+130)/66.,(v-225)/52.)*38+lobe((u-195)/50.,(v+160)/58.)*37;
		// Beneath the southern ledge two spits reach round a narrow arm of the sea.
		if (v>215) head+=29*lobe((u+47)/66.,(v-274)/55.)+24*lobe((u-51)/55.,(v-270)/53.)
				-6*lobe(u/27.,(v-257)/34.);
		else if (u< -181) cove+=30*lobe((u+234)/53.,(v+122)/39.);
		else if (v< -141) head+=18*lobe((u-167)/64.,(v+200)/59.)-21*lobe((u-96)/38.,(v+241)/42.);
		else if (u>209) cove+=25*lobe((u-247)/38.,(v-41)/58.);
		return head-cove;
	}

	// Smooth, finite toes keep adjoining ridges from stacking up across the middle pasture.
	private static double lobe(double a,double b) {
		double t=Math.max(0,1-a*a-b*b);
		return t*t;
	}

	private record Ground(int y,double bank,double rock,double crest) {}

	/** Height of the solid surface, including the bed of the stream, before plants or branches. */
	static int surface(int x,int z) {
		int u=x-X,v=z-Z;
		double strand=inland(u,v);
		return strand<=0?FLOOR:ground(u,v,strand).y;
	}

	// The glacial footings query neighbouring ground repeatedly. Cache only the surveyed
	// footprint, lazily. This field is a pure function of coordinates in every world.
	private static final class Footings {
		static final byte[] HEIGHTS=heights();

		private static byte[] heights() {
			byte[] y=new byte[120*158];
			for (int z=2098;z<=2255;z++) for (int x=-52;x<=67;x++)
				y[(z-2098)*120+x+52]=(byte)surface(x,z);
			return y;
		}
	}

	private static boolean glacier(int x,int z) {
		return x>=-52 && x<=67 && z>=2098 && z<=2255;
	}

	static int ground(int x,int z) {
		return glacier(x,z)?Byte.toUnsignedInt(Footings.HEIGHTS[(z-2098)*120+x+52]):surface(x,z);
	}

	static boolean rooted(int x,int z) {
		int u=x-X,v=z-Z;
		double radius=Math.hypot(u,v);
		if (radius<24 || radius>225 || Math.abs(u)<12 || glacier(x,z)) return false;
		var soil=ground(u,v,inland(u,v));
		return soil.crest<.2 && soil.rock<.1 && soil.bank>3 && soil.y>WATER;
	}

	private static int grade(int v) {
		int y=FLOOR;
		for (int ledge:LEDGES) {
			if (v<ledge) break;
			y++;
		}
		return y;
	}

	/** Top of the walkable surface on X 7..9, from the northern sea to the foot of the ice. */
	public static double walkHeight(int z) {
		int y=grade(z-Z);
		return y+(grade(z-Z+1)>y?1.5:1.);
	}

	private static Ground ground(int u,int v,double strand) {
		int r2=u*u+v*v;
		if (r2<=100) return new Ground(74,100,0,0);
		// Pull the contours across the wind. The eastern shoulder overlooks a cut in the
		// far ridge, the low saddle on the west opens onto the tarn.
		double wind=noise(v+77,u+189,42),veil=noise(u-211,v+77,24);
		double a=u+11*wind+3*veil,b=v+8*veil;
		double west=lobe((a+101+.33*b)/79,(b+120)/121)*24
				+lobe((a+164+.22*b)/104,(b-66)/92)*18;
		double south=lobe((a+34)/152,(b-142+.32*a)/82)*30
				+lobe((a-38)/66,(b-77-.25*a)/65)*12;
		double east=lobe((a-61-.14*b)/40,(b+23)/92)*11
				+lobe((a-194+.2*b)/58,(b+21)/149)*27;
		double fold=noise(u+v/3-136,v+117,43)*6+noise(u+71,v-u/3,18)*2.6+noise(u,v+75,7)*.68;
		double rock=bluff(u,v);
		double height=76+west+south+east+fold+rock*14;
		height=FLOOR+(height-FLOOR)*ease(strand/47);

		// Two closed basins. Shift silt across the edges instead of concentric depth rings.
		double bank=bank(u,v);
		if (bank<24) {
			double profile=bank*(.45+.12*noise(u+v,v-15,15))+.72*noise(u-7,v,7);
			double bed=WATER+Math.clamp(profile,-6.,8.);
			height=bed+(height-bed)*ease((bank-4)/20);
		}
		if (r2<42*42) height=74+(height-74)*ease((Math.sqrt(r2)-10)/32);
		// A broad grassy swale follows the northern approach. Only its very centre has a
		// guaranteed grade. At the sides each stone shelf disappears into the slope.
		if (Math.abs(u)<46 && v<154) {
			double spread=v<0?28+8*wind:14+6*wind;
			double foot=grade(v);
			// Keep the glacier stair landing below its intended first tread. The pass
			// rejoins the high spine in the lee of the spires.
			if (v>98) foot=Math.min(height,94+Math.min(5,(v-98)/4)+Math.max(0,(v-119)/2));
			else if (Math.abs(u)>1 && v<98) {
				int dx=Math.abs(u)-1;
				double fade=ease((98-v)/15.);
				double shift=(.56*noise(u+51,v+92,16)+.28*noise(u-v,52,7))*fade;
				spread+=shift*6;
				// Lose each tread into a different fold while the centre remains level.
				foot=grade(v+(int)Math.round(shift*Math.min(9,dx)));
				foot+=ease(dx/6.)*fade*ease(strand/24)*(1.05*noise(u+v,v-23,15)+.65*noise(v+45,u,8));
			}
			height=foot+(height-foot)*ease((Math.abs(u)-1)/spread);
		}
		double crest=outcrop(u,v);
		return new Ground((int)Math.round(height+crest),bank,rock,crest);
	}

	// Three different strikes of pale limestone. Smooth backs and undercut-looking brows
	// face the pasture. A break in the southern wall leaves a walkable saddle.
	private static double bluff(int u,int v) {
		if (u> -190 && u< -70 && v> -203 && v< -63)
			return face(u+129-.36*(v+130),v+130,61,19);
		if (u>140 && u<240 && v> -98 && v<88)
			return .85*face(192-u-.2*(v+7),v+7,72,20);
		if (u> -133 && u<82 && v>53 && v<214) {
			double a=u+31;
			double cross=144-v-.31*a-.0018*a*a;
			return face(cross,a+54,45,19)+.78*face(cross-7,a-52,52,16);
		}
		return 0;
	}

	private static double face(double cross,double along,int length,int width) {
		if (Math.abs(along)>=length || Math.abs(cross)>2*width) return 0;
		int i=(int)Math.floor(cross),j=(int)Math.floor(along);
		double tooth=noise(j,i+91,9)*2.9+noise(i-13,j,4)*1.2;
		double line=cross+tooth;
		double back=ease((line+width)/width),lip=ease((6-line)/4);
		return back*lip*ease((length-Math.abs(along))/(.37*length))*(.86+.14*noise(j,i,21));
	}

	// Signed distance to the closest bank. A folded stream winds from a northern pool
	// to a broad, shallow mouth. The western tarn has a low arm and a separate inlet.
	private static double bank(int u,int v) {
		if (u>=18 && u<=210 && v>=-214 && v<=206) {
			double path=111+24*Math.sin(v/35.)+12*Math.sin((v-7)/14.)+noise(u+93,v,24)*4;
			double width=6.4+noise(v-13,u,40)*2.6;
			double river=Math.hypot(u-path,Math.max(0,Math.abs(v+3)-152))-width;
			double head=Math.hypot((u-142)*.86,(v+149)*1.36)-16;
			double mouth=Math.hypot((u-92)*.78,v-146)-16;
			return Math.min(river,Math.min(head,mouth))-2.8*lobe((u-133)/15.,(v+132)/12.)
					-4*lobe((u-156)/14.,(v+159)/24.)+5*lobe((u-108)/16.,(v-155)/12.)
					+1.9*noise(u-111,v,7)+.84*noise(u,v+12,3);
		}
		if (u< -71 && u> -220 && v> -115 && v<36) {
			double a=u+145,b=v+36+.33*a;
			double left=Math.hypot((a+10)*.94,b+2)-18,right=Math.hypot((a-17)*.9,b-2)-13.8;
			double inlet=Math.hypot((a+12)*.68,(b-12)*1.22)-10;
			return Math.min(left,Math.min(right,inlet))+10*lobe((a+3)/9,(b-10)/19)
					+6*lobe((a-1)/13,(b+15)/17)-6*lobe((a-20)/13,(b+10)/13)
					-7*lobe((a+24)/19,(b+9)/13)+2.7*noise(u,v+4,10)+1.2*noise(u+12,v-5,4);
		}
		return 100;
	}

	// Group the exposed slate into a few tilted fins. Their direction changes with
	// the strike of the surrounding rock. The high end is sheared almost vertical.
	private static double fin(double a,double b,double width,int length,double height) {
		double x=Math.abs(a)/width,z=Math.abs(b)/length;
		double r=Math.max(Math.max(x,z),.73*x+.66*z);
		if (r>=1) return 0;
		double split=noise((int)Math.floor(a),(int)Math.floor(b),3);
		return height*ease((1-r)/.78)*(.87+.1*split-.25*b/length);
	}

	private static double outcrop(int u,int v) {
		if (u< -110 && u> -189 && v<12 && v> -66) {
			// The western tarn. A broken finger of rock runs down between its coves,
			// with a detached pair on the north bank and one tooth out in the water.
			double a=u+145,b=v+36+.33*a;
			double spur=Math.max(fin(a+.23*b+3,b-11,6,17,9),fin(a+.26*b+8,b-4,2.9,7,5));
			double ridge=Math.max(fin(a+.52*b-7,b+10,4,7,7),fin(a+.54*b-8,b+15,3.2,4,6));
			return Math.max(Math.max(spur,ridge),Math.max(fin(a+.47*b-1,b-26,7,9,4),fin(a+.8*b+22,b+6,4.6,7,6)));
		}
		if (u> -70 && u< -6 && v> -234 && v< -177) {
			// Windbreak above the strand, a group of four tilted plates.
			double b=v+202,a=u+29+.62*b;
			return Math.max(Math.max(fin(a,b,7,16,11),fin(a+4,b-12,6,7,6)),
					Math.max(fin(a-8,b+8,4,11,7),fin(a+10,b-5,5,14,4)));
		}
		if (u>6 && u<33 && v> -101 && v< -63) {
			double b=v+81,a=u-16-.52*b;
			return Math.max(fin(a,b,4,11,4),Math.max(fin(a+4,b-5,3,7,2.6),fin(a-6,b+5,4,5,1.8)));
		}
		if (u>142 && u<192 && v>96 && v<136) {
			// A last isolated stack overlooking the mouth of the stream.
			double b=v-114,a=u-165-.23*b;
			return Math.max(Math.max(fin(a,b,9,11,15),fin(a-9,b+5,5,8,9)),
					Math.max(fin(a+11,b-6,5,10,6),fin(a-5,b-11,8,6,4)));
		}
		return 0;
	}

	private static void column(RealmLandscape land,int x,int z,int u,int v,Ground soil) {
		int y=soil.y;
		land.put(x,-32,z,Blocks.BEDROCK);
		land.fill(x,z,-31,28,Blocks.TUFF);
		land.fill(x,z,29,y-7,Blocks.STONE);
		if (soil.crest>=.2) {
			slate(land,x,y,z,soil.crest);
			return;
		}
		if (soil.bank<3) {
			shore(land,x,y,z,u,v);
			return;
		}
		boolean rock=soil.rock>.1;
		Block top=Blocks.PALE_MOSS_BLOCK;
		if (rock) {
			int pale=(int)Math.round(2+noise(u,v,16)*1.4);
			land.fill(x,z,y-6,y-pale-1,Blocks.ANDESITE);
			land.fill(x,z,y-pale,y-1,Blocks.DIORITE);
			if (soil.rock<=.65) top=noise(u-41,v+11,9)>.12?Blocks.CALCITE:Blocks.DIORITE;
		} else {
			land.fill(x,z,y-6,y-3,Blocks.ANDESITE);
			land.fill(x,z,y-2,y-1,Blocks.CLAY);
		}
		if (u*u+v*v<=100) {
			if (u==0) top=v==0?Blocks.SEA_LANTERN:v==-6?Blocks.LAPIS_BLOCK:v==-8?Blocks.CHISELED_STONE_BRICKS:top;
			land.put(x,y,z,top);
			return;
		}
		// Outlying tongues of snow run through the scree, further down on the lee side.
		if (z>2060 && x>=-88 && x<=103) {
			// The firs shelter two tongues of snow. Between them a bare shingle
			// beach opens onto the water visible from the high southern balcony.
			double end=2254-z+21*lobe((u+42)/46.,0)+23*lobe((u-46)/43.,0);
			double lee=Math.min(Math.min(z-2098,end),Math.min(x+52,67-x))
					+8*noise(u,v,16)+3*noise(u-38,v+6,7);
			if (lee>=-7) top=Blocks.SNOW_BLOCK;
			else if (lee>=-14) top=Blocks.CALCITE;
			else if (lee>=-20) top=Blocks.DIORITE;
		}
		if (v<=98 && Math.abs(u)<=6) {
			if (x==FOOT.getX() && z==FOOT.getZ()) top=Blocks.PACKED_ICE;
			int across=Math.abs(u);
			if (grade(v+1)>grade(v) && y==grade(v) && (across<2
					|| across<3.7+2.7*noise(u-2,v+8,6))) {
				boolean pale=v>=75;
				land.put(x,y,z,pale?Blocks.DIORITE:Blocks.ANDESITE);
				if (across<2 || hash(u,v)%3!=0)
					land.put(x,y+1,z,pale?Blocks.DIORITE_SLAB:Blocks.ANDESITE_SLAB);
				return;
			}
			if (across<2) {
				land.put(x,y,z,top);
				return;
			}
		}
		land.put(x,y,z,top);
		if ((glacier(x,z) || z>2255 && z<=2274 && Math.abs(u)<34) && BeyondSpires.skin(land,x,y,z)) return;
		if (top==Blocks.SNOW_BLOCK || top==Blocks.CALCITE && z>2060) {
			if (noise(u*2,v,9)>.07) land.put(x,y+1,z,Blocks.SNOW);
		} else if (!rock && top==Blocks.PALE_MOSS_BLOCK && soil.bank>=3) pasture(land,x,y,z,u,v);
	}

	// The stream cuts through beds of loose silt and compacted ash. A few turf
	// shelves and low boulders interrupt the bare banks at the waterline.
	private static void shore(RealmLandscape land,int x,int y,int z,int u,int v) {
		double silt=noise(u+v/2,v,10)+.48*noise(u-9,v+13,4);
		Block top=silt<-.47?Blocks.TUFF:silt<.14?Blocks.ANDESITE:Blocks.CLAY;
		land.fill(x,z,y-6,y-1,Blocks.ANDESITE);
		if (y>=WATER && silt>.18 && noise(u+17,v-24,7)>-.28) {
			land.put(x,y,z,Blocks.PALE_MOSS_BLOCK);
			pasture(land,x,y,z,u,v);
		} else {
			land.put(x,y,z,top);
			if (y<WATER) land.fill(x,z,y+1,WATER,Blocks.WATER);
			else if (silt<-.63 && hash(u,v)%5<2) land.put(x,y+1,z,Blocks.TUFF_SLAB);
		}
	}


	private static void slate(RealmLandscape land,int x,int y,int z,double crest) {
		// Thin pale seams cross from one side of each split to the other.
		double angle=x*.24+z*.13+noise(x,z,8);
		double cap=noise(x+z/2,z,6);
		int start=y-Math.max(6,(int)Math.ceil(crest)+1);
		for (int j=start;j<=y;j++) {
			int band=Math.floorMod(j+(int)Math.floor(angle),9);
			Block stone=band==0?Blocks.DIORITE:band<4?Blocks.TUFF:Blocks.ANDESITE;
			if (j==y && cap>.26 && y>WATER) stone=Blocks.PALE_MOSS_BLOCK;
			land.put(x,j,z,stone);
		}
		if (y<WATER) land.fill(x,z,y+1,WATER,Blocks.WATER);
		else if (cap>.26 && y>WATER) {
			if (hash(x,z)%3!=0) land.put(x,y+1,z,Blocks.PALE_MOSS_CARPET);
		} else if (cap<-.2 && hash(x,z)%4!=0) land.put(x,y+1,z,Blocks.ANDESITE_SLAB);
	}

	private static void pasture(RealmLandscape land,int x,int y,int z,int u,int v) {
		int seed=hash(x,z);
		double wind=noise(u+72,v+u/3,14),drift=noise(u-v/3,v+19,6);
		double tuft=.26+.25*wind+.19*drift;
		if (Math.abs(u)<14 && v<93) {
			// Trample the shoulders in loose bends. Keep a clear three-block route,
			// but avoid two straight ruled borders of grass either side of it.
			double worn=Math.abs(u-3*noise(v,19,21));
			tuft*=.17+.83*ease((worn-2)/8);
		}
		if (seed%1000>=tuft*1000) return;
		// Most stems within a clump are the same wildflower. The smaller white blooms
		// gather in sheltered folds while the windward faces have longer bare stretches.
		double blossom=noise(u-41,v+5,9)+.32*drift;
		Block sprig=blossom>.59 && seed%7<3?
				(wind<-.2?Blocks.LILY_OF_THE_VALLEY:wind<.18?Blocks.WHITE_TULIP:Blocks.OXEYE_DAISY):
				drift<-.35 || seed%9==0?Blocks.PALE_MOSS_CARPET:AshGrassBlock.tuft();
		land.put(x,y+1,z,sprig);
	}

	// The long window above the inlet looks between two separate stands. Leave
	// the middle entirely open to the sea. Each digit is a tier's branch reach.
	private record Fir(int x,int z,String tiers) {}
	private static final String CROWN="432103420321021210", TALL="420332103210210", FIR="32103220210",
			SLENDER="22120110", SMALL="210110";
	private static final Fir[] HEADLANDS={
			new Fir(-48,2256,SLENDER), new Fir(-42,2258,CROWN), new Fir(-34,2254,FIR),
			new Fir(-28,2260,TALL), new Fir(-19,2267,FIR), new Fir(-12,2264,SMALL),
			new Fir(-35,2265,SLENDER), new Fir(-48,2264,FIR), new Fir(-51,2271,SMALL),
			new Fir(-43,2272,TALL), new Fir(-34,2276,FIR), new Fir(-26,2273,SMALL),
			new Fir(34,2256,TALL), new Fir(41,2253,SLENDER), new Fir(52,2256,CROWN),
			new Fir(60,2250,FIR), new Fir(65,2257,SLENDER), new Fir(70,2266,SMALL),
			new Fir(58,2263,TALL), new Fir(47,2268,CROWN), new Fir(49,2275,FIR),
			new Fir(41,2271,SMALL), new Fir(32,2267,FIR), new Fir(38,2264,SLENDER),
			new Fir(55,2272,SLENDER), new Fir(65,2273,SMALL)
	};

	private static void firs(RealmLandscape land) {
		var needles=RealmWilds.persistent(Blocks.SPRUCE_LEAVES);
		var trunk=Blocks.SPRUCE_LOG.defaultBlockState();
		var snow=Blocks.SNOW.defaultBlockState();
		for (var fir:HEADLANDS) {
			if (fir.x+4<land.minX || fir.x-4>land.minX+15 || fir.z+4<land.minZ || fir.z-4>land.minZ+15) continue;
			int y=surface(fir.x,fir.z);
			String tiers=fir.tiers;
			int peak=y+3+tiers.length();
			for (int h=y+1;h<peak-1;h++) land.plant(fir.x,h,fir.z,trunk);
			land.plant(fir.x,peak-1,fir.z,needles);
			land.plant(fir.x,peak,fir.z,needles);
			land.plant(fir.x,peak+1,fir.z,snow);
			// Abruptly shorter tiers catch shelves of snow. Break up the diagonals
			// only at the tips, keeping every branch attached to the trunk.
			for (int x=Math.max(fir.x-4,land.minX);x<=Math.min(fir.x+4,land.minX+15);x++) {
				for (int z=Math.max(fir.z-4,land.minZ);z<=Math.min(fir.z+4,land.minZ+15);z++) {
					int a=Math.abs(x-fir.x),b=Math.abs(z-fir.z);
					if (a==0 && b==0) continue;
					int reach=Math.max(a,b)+(Math.min(a,b)+(hash(x,z)&1))/2;
					for (int i=0;i<tiers.length()-1;i++) {
						if (tiers.charAt(i)-'0'<reach) continue;
						land.plant(x,y+4+i,z,needles);
						if (tiers.charAt(i+1)-'0'<reach && hash(x-i,z+i)%7!=0) land.plant(x,y+5+i,z,snow);
					}
				}
			}
		}
	}
}
