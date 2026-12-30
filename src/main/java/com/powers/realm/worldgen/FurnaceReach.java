package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DRIPSTONE_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.LAVA;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.TUFF;

/** A split volcanic island on the west horizon of the Still Sea. Its upper
 * slopes and its cavern share the same tilted beds of dark rock. */
public final class FurnaceReach {
	static final int X=-3200,Z=920,POOL=57;
	private static final int RIM=240;
	public static final BlockPos LANDING=new BlockPos(X,65,Z+98);
	public static final BlockPos SURVEY=new BlockPos(X-3,66,Z+48);
	public static final BlockPos DOOR=new BlockPos(X,83,Z-30);
	public static final BlockPos CRYPT=new BlockPos(X,16,Z+39);
	public static final BlockPos BALCONY=new BlockPos(X+6,27,Z+17);
	public static final BlockPos LAB=new BlockPos(X,82,Z-60);

	private FurnaceReach() {}

	public static double weight(double x,double z) {
		double u=x-X-.5,v=z-Z-.5;
		if (Math.abs(u)>=RIM || Math.abs(v)>=RIM) return 0;
		return ease((RIM-Math.sqrt(u*u+v*v))/48);
	}

	static boolean paint(RealmLandscape l) {
		int a=l.minX-X,b=l.minZ-Z;
		if (l.realm!=RealmAtlas.BETWEEN || a>RIM || a+15< -RIM || b>RIM || b+15< -RIM) return false;
		int i=Math.clamp(0,a,a+15),j=Math.clamp(0,b,b+15);
		if (i*i+j*j>RIM*RIM) return false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) column(l,x,z);
		if (i*i+j*j>128*128) return true;
		// Keep absolute heights in the cave. Only the inner building uses a local floor.
		var c=new KingdomCanvas(0,a,b,(x,y,z,state)->l.state(X+x,y,Z+z,state));
		if (c.near(-34,-66,34,48)) {
			var crypt=new KingdomCanvas(0,a,b,(x,y,z,state)->c.state(x,y+16,z,state));
			BlackAssize.paint(crypt);
			BlackPassage.paint(crypt);
		}
		FurnaceFalls.paint(c);
		FurnaceCauseway.paint(c);
		FurnaceFortress.paint(c);
		if (c.near(-30,-89,30,-31)) FurnaceLibrary.paint(new KingdomCanvas(0,a,b+60,
				(x,y,z,state)->c.state(x,82+y,z-60,state)));
		return true;
	}

	static double ease(double v) {
		double t=Math.clamp(v,0,1);
		return t*t*(3-2*t);
	}

	static double hump(double x,double z) {
		double t=Math.max(0,1-x*x-z*z);
		return t*t;
	}

	// Let fragments fade in whole pairs, preserving both halves of every floating bed.
	private static void sea(RealmLandscape l,int a,int b) {
		int u=a&~1,v=b&~1,x=X+a,z=Z+b;
		double distance=Math.sqrt(u*u+v*v);
		if (distance>=RIM || distance>193 && hash(u-33,v+94)<(distance-193)/47*Integer.MAX_VALUE) {
			StillSea.column(l,x,z,48);
			return;
		}
		l.put(x,-32,z,BEDROCK);
		l.put(x,-31,z,CONCRETE.lightBlue());
		l.state(x,64,z,StillMirrorBlock.surface());
	}

	private static void column(RealmLandscape l,int a,int b) {
		double r=Math.sqrt(a*a+b*b);
		if (r>=193) {
			sea(l,a,b);
			return;
		}
		double fold=noise(a+18,b,26),grit=noise(a-14,b+2,6);
		double shore=166-r+12*fold+4*grit+10*noise(a+40,b,49);
		if (shore<=0) {
			sea(l,a,b);
			return;
		}
		int x=X+a,z=Z+b;
		l.put(x,-32,z,BEDROCK);
		l.fill(x,z,-31,POOL-1,DEEPSLATE);
		int top=summit(a,b,shore,fold,grit);
		int fault=(int)Math.round(.097*a+.043*b+4*fold+2*grit);
		if (r>115) {
			scree(l,x,z,top,shore,fold,grit);
			return;
		}
		double width=span(a,b)+4*fold+1.6*grit;
		int ceiling=ceiling(a,b,width,grit);
		if (ceiling==0) {
			// Solid rock at the shoulders also backs the cuttings in the tunnel.
			if (r<=96 || b>44 && Math.abs(a)<20) {
				strata(l,x,z,POOL,Math.min(top,141),fault);
				cap(l,x,z,142,top,fold,grit);
			} else scree(l,x,z,top,shore,fold,grit);
			return;
		}
		// A dark overburden separates the two skylines, even on a deep fault.
		int floor=shoreline(a,b,width,grit);
		top=Math.max(top,ceiling+9);
		if (floor<POOL) {
			l.put(x,POOL-1,z,grit<-.19 ? MAGMA_BLOCK : BLACKSTONE);
			l.put(x,POOL,z,LAVA);
		} else {
			strata(l,x,z,POOL,floor,fault);
			l.put(x,floor,z,slag(a,b,floor,fold,grit));
		}
		strata(l,x,z,ceiling,ceiling+7,fault);
		l.put(x,ceiling,z,soffit(a,b,width,fold,grit));
		cap(l,x,z,ceiling+8,top,fold,grit);
	}

	// One flank is a long ramp of ash. The opposite flank ends in two summits
	// separated by an eroded saddle and several dark, near-vertical dykes.
	private static int summit(int x,int z,double shore,double fold,double grit) {
		double crest=39*hump((x+43-z*.25)/57.,(z+29)/88.)
				+31*hump((x-54)/56.,(z+9+x*.27)/77.)+22*hump((x+5)/68.,(z+75)/46.);
		double wind=noise(x+z/2,z-81,33),spine=Math.abs(noise(x-220,z+x/4,24));
		double shoulder=86*ease(shore/99)+16*ease((shore-43)/5)+9*ease((shore-26)/4);
		double ravine=1-ease(spine*6);
		return 64+(int)Math.round(shoulder+crest+(wind*11+grit*2.4+fold*7-14*ravine)*ease(shore/47));
	}

	private static void scree(RealmLandscape l,int x,int z,int y,double shore,double fold,double grit) {
		if (shore<11) {
			l.fill(x,z,POOL,y-1,BASALT);
			l.put(x,y,z,grit<-.28 ? OBSIDIAN : grit<.16 ? BLACKSTONE : SMOOTH_BASALT);
		} else cap(l,x,z,POOL,y,fold,grit);
	}

	private static void cap(RealmLandscape l,int x,int z,int lo,int y,double fold,double grit) {
		if (lo>y) return;
		l.fill(x,z,lo,y-6,DEEPSLATE);
		l.fill(x,z,Math.max(lo,y-5),y-1,fold<-.1 ? BASALT : SMOOTH_BASALT);
		double ash=grit*.45+fold+.13*noise(x+37,z,3);
		l.put(x,y,z,y>178 && ash<.38 ? TUFF : ash>.56 ? BLACKSTONE : ash<-.45 ? COBBLED_DEEPSLATE : SMOOTH_BASALT);
	}

	// Cross-beds continue around the cave and emerge partway up the talus.
	// Mineral stripes split, fade and meet again along a single bedding plane.
	private static void strata(RealmLandscape l,int x,int z,int low,int high,int offset) {
		if (high<low) return;
		l.fill(x,z,low,high,BLACKSTONE);
		int dip=offset+Math.floorDiv(x-z,29);
		dip=Math.floorMod(dip+13,29)-13;
		for (int y=50-dip;y<=high;y+=29) {
			if (y+18<low) continue;
			l.fill(x,z,Math.max(low,y),Math.min(high,y+5),BASALT);
			l.fill(x,z,Math.max(low,y+6),Math.min(high,y+8),SMOOTH_BASALT);
			l.fill(x,z,Math.max(low,y+13),Math.min(high,y+18),DEEPSLATE);
			if (y+10>=low && y+10<=high) {
				double seam=noise(x+y,z,10);
				if (seam>-.35) l.put(x,y+10,z,seam>.36 ? DRIPSTONE_BLOCK : GRANITE);
			}
		}
	}

	private static double span(int x,int z) {
		// A large joined nave, a lower east recess and a sweeping western shore.
		double u=x+.12*z;
		double hall=61-Math.hypot(u*.81,z+5);
		double east=30-Math.hypot(x-49,(z-7)*.82);
		double bay=34-Math.hypot((x+49)*1.15,z+12);
		double vault=35-Math.hypot(Math.max(0,Math.abs(x)-16),Math.max(0,Math.abs(z+52)-13));
		return Math.max(Math.max(hall,vault),Math.max(east,bay));
	}

	private static int ceiling(int x,int z,double width,double grit) {
		if (width<=0) return 0;
		double shoulder=47*ease(width/32)+9*ease(width/9);
		double arch=94+shoulder+7*noise(x+272,z,19)+grit*2.5;
		// A second, much lower crown gathers around the exit from the mines.
		arch-=42*ease((z-20)/39.);
		double rib=Math.abs(x*.27+z-25+noise(x,z+53,15)*5);
		arch-=19*(1-ease(rib/6))*(1-ease(Math.abs(x)/72.));
		arch-=17*hump((x+27)/13.,(z-6)/10.)+11*hump((x-17)/6.,(z-10)/8.);
		double court=ease((51-Math.abs(x))/13.)*ease((3-z)/14.)*ease((z+104)/16.);
		double lining=147+6*noise(x-76,z,14);
		return Math.max(88,(int)Math.round(Math.max(arch,88+(lining-88)*court)));
	}

	// Three conjoined molten pools. Narrow black seams fan away from the
	// tongue of stone at the south end, breaking up the reflection under the bridge.
	private static int shoreline(int x,int z,double width,double grit) {
		double cut=noise(x+71,z-33,12)*3.4+grit*1.3;
		double apron=Math.hypot((x+1)*.86,(z-2)*1.09)-40;
		double west=Math.hypot((x+44)*1.03,z+5)-26;
		double east=Math.hypot(x-43,(z+3)*.87)-27;
		double hot=Math.min(apron,Math.min(west,east))+cut;
		double tongue=Math.hypot(x*.78,z-46)-8+cut*.46;
		hot=Math.max(hot,-tongue);
		double crack=Math.abs(x+.45*z-26+cut*.94);
		double split=Math.abs(z+x*.6+20+cut*.6);
		if (x>7 && z>5) hot=Math.max(hot,2.1-crack);
		if (x< -8 && z<13) hot=Math.max(hot,1.68-split);
		if (Math.abs(x)<=5 && z>=-17 && z<=36) hot=-4;
		if (width>=5 && hot<=0) return POOL-1;
		double outcrop=10*hump((x+21)/17.,(z-33)/13.)+8*hump((x-31)/11.,(z-31)/15.);
		double shelf=12*ease((12-width)/12.)+17*ease((5-width)/4.);
		double rise=8*ease(hot/13)+7*ease((hot-12)/12);
		return POOL+(int)Math.max(0,Math.round(Math.max(rise+outcrop,shelf)+1.7*grit));
	}

	private static Block slag(int x,int z,int y,double fold,double grit) {
		if (y<=POOL+1) return grit<-.28 ? MAGMA_BLOCK : grit<.2 ? OBSIDIAN : BLACKSTONE;
		if (y<=POOL+3) return grit<-.44 ? MAGMA_BLOCK : SMOOTH_BASALT;
		if (y>=70 && fold>.12) return grit>.4 ? TUFF : DEEPSLATE;
		return fold+.56*grit<-.08 ? BASALT : BLACKSTONE;
	}

	private static Block soffit(int x,int z,double width,double fold,double grit) {
		if (width<9) return fold<0 ? BASALT : BLACKSTONE;
		double fissure=Math.abs(4*grit+1.2*noise(x-19,z,4)+.72);
		if (fold>.58 && fissure<.6) return fissure<.27 ? SHROOMLIGHT : MAGMA_BLOCK;
		return fold<-.3 ? BLACKSTONE : grit>.1 ? BASALT : SMOOTH_BASALT;
	}
}
