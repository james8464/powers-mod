package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The ruined court is a memory west of the kingdoms. Horizontal measurements are
 * relative to the vanished platform, elevations are absolute. */
public final class ScarBasin {
	public static final BlockPos CENTRE=new BlockPos(-5584,92,-3056);
	private static final int EDGE=224, WILD=242;
	private static final int[] RIM={63,59,65,61,56,63,66,62,59,65,61,56,63,66,60,57};
	private ScarBasin() {}

	// Keep native tree and floating-island anchors a full crown width past the blend.
	static boolean woodland(int x,int z) {
		int u=x-CENTRE.getX(),v=z-CENTRE.getZ();
		return Math.abs(u)<WILD && Math.abs(v)<WILD && u*u+v*v<WILD*WILD;
	}

	private static double ease(double u) {
		u=Math.clamp(u,0.,1.);
		return u*u*(3-2*u);
	}

	// A later rockfall on the southwest face makes a second route down the scree.
	private static double slide(int x,int z,double r) {
		if (x>0 || z<0) return 0;
		double cut=.6*x+.8*z+2.6*Math.sin(r*.17);
		return ease((11+noise(x+22,z,13)-Math.abs(cut))/5);
	}

	private static int crater(int x,int z,double r) {
		if (r<=8) return 30;
		double large=noise(x-31,z-8,19),split=noise(x-95,z+57,8),chips=noise(x+26,z-33,3);
		double angle=Math.atan2(z,x)*16/Math.TAU;
		int span=(int)Math.floor(angle);
		double lip=RIM[span&15]+(RIM[(span+1)&15]-RIM[span&15])*(angle-span);
		double d=Math.clamp(lip+2.9*split+1.2*chips,56.,68.)-r;
		double buckle=2.8*split+3.5*large;
		double top=92;
		// Fresh cuts, then two broad shelves, then the broken stone at their feet.
		top-=(14+4*large)*ease(d/2.45);
		top-=(8+2*split)*ease((d-2)/7);
		top-=(17-2*split)*ease((d-10+buckle)/3.2);
		top-=7*ease((d-13+split)/7);
		top-=(11-4*large)*ease((d-21-buckle)/4.5);
		top-=5*ease((d-27)/11);
		double floor=30+ease((r-8)/19)*(2+3.7*large+1.5*split+.6*chips);
		double raw=Math.max(floor,top);
		raw+=(30+Math.max(0,r-8)-raw)*slide(x,z,r);
		return ScarTrail.grade(x,z,(int)Math.round(raw));
	}

	// A high broken comb catches the light to the north. Lower, wider bluffs
	// bracket the cut in the south, where the old approach has washed out.
	private static double crag(double u,double v,double h) {
		return h-Math.max(1.75*u,-1.2*u)-Math.abs(v)*.72-1.35*Math.max(0,Math.abs(v)-24);
	}

	private static int hill(int x,int z,double r) {
		double wind=noise(x-49,z+76,31),crack=noise(x+63,z-35,13),flake=noise(x,z,5);
		double a=x+wind*4+2*flake,b=z+crack*4+flake;
		double crown=crag(-b-147+.24*a,a+36,166);
		crown=Math.max(crown,crag(-b-134-.36*a,a-42,151));
		crown-=21*ease((11-Math.abs(a+19+.15*b))/11);
		double banks=crag(-a-139+.53*(b-87),b-87,139);
		banks=Math.max(banks,crag(b-143+.42*(a-72),a-72,131));
		double east=crag(a-153-.28*b,b+18,144)-13*ease((9-Math.abs(b+7))/9);
		double ledge=r+wind*7+crack*3+flake;
		double swell=92+19*wind+10*crack+3*flake
				+13*ease((ledge-121)/7)-16*ease((ledge-166)/15);
		double bluff=Math.max(east,Math.max(crown,banks))+7*crack+3*flake;
		double valley=ease((39-Math.abs(a+5*crack))/37)*ease((b-104)/42);
		double high=Math.max(swell,bluff)-valley*22;
		return (int)Math.round(92+(high-92)*ease((r-105)/24));
	}

	/** Primary terrain height up to the forest edge. Trails return the height of the tread. */
	static int surface(int x,int z) {
		double r=Math.sqrt(x*x+z*z);
		if (r<70) return crater(x,z,r);
		return r<=105?92:hill(x,z,r);
	}

	private static int height(RealmLandscape land,int x,int z) {
		int r2=x*x+z*z;
		if (r2<=184*184) return surface(x,z);
		int original=land.height(x+CENTRE.getX(),z+CENTRE.getZ());
		if (r2>=EDGE*EDGE) return original;
		double r=Math.sqrt(r2);
		return original+(int)Math.round((hill(x,z,r)-original)*ease((EDGE-r)/40));
	}

	static boolean paint(RealmLandscape land) {
		int a=land.minX-CENTRE.getX(),b=land.minZ-CENTRE.getZ();
		if (land.realm!=RealmAtlas.BETWEEN || a>=EDGE || a+15<=-EDGE || b>=EDGE || b+15<=-EDGE) return false;
		int x0=Math.clamp(0,a,a+15),z0=Math.clamp(0,b,b+15);
		if (x0*x0+z0*z0>=EDGE*EDGE) return false;
		var c=new KingdomCanvas(1,a,b,(x,y,z,state)->land.state(x+CENTRE.getX(),y,z+CENTRE.getZ(),state));
		// Sample the next column across each chunk boundary before dressing any exposed rock.
		int[] apron=new int[18*18];
		for (int i=0;i<apron.length;i++) apron[i]=height(land,a-1+i%18,b-1+i/18);
		boolean wild=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			int r2=x*x+z*z;
			if (r2>=EDGE*EDGE) {
				wild|=land.naturalColumn(x+CENTRE.getX(),z+CENTRE.getZ());
				continue;
			}
			int k=19+x-a+18*(z-b);
			int toe=Math.min(Math.min(apron[k-1],apron[k+1]),Math.min(apron[k-18],apron[k+18]));
			column(c,x,z,Math.sqrt(r2),apron[k],toe);
		}
		if (wild) RealmWilds.plant(land);
		if (c.near(-60,-61,38,55)) tornLedges(c);
		ScarTrail.markers(c);
		ScarWood.paint(c,apron);
		return true;
	}

	private static void column(KingdomCanvas c,int x,int z,double r,int y,int toe) {
		int seed=hash(x,z);
		int base=(int)Math.round(6+(Math.min(toe,y)-16)*ease((r-122)/94));
		c.put(x,base,z,Blocks.BEDROCK);
		int from=Math.min(y-5,toe-1);
		c.box(x,base+1,z,x,from-1,z,y<56?Blocks.DEEPSLATE:Blocks.STONE);
		double cut=noise(x-88,z+23,11),dust=noise(x+5,z-24,5);
		double dip=3*cut+1.7*dust+.13*x-.09*z;
		for (int h=from;h<y;h++) c.put(x,h,z,rock(x,z,h,dip,cut,dust));

		if (r<70 && ScarTrail.paint(c,x,z,y,seed)) return;
		if (r<70) {
			breach(c,x,z,y,toe,r,seed,dip,cut,dust);
			if (y>=37 && r<68 && !(x>=10 && z>=-30 && z<=5) && slide(x,z,r)==0) {
				for (int h=Math.max(37,Math.min(y,toe+1));h<=Math.min(87,y);h++) {
					var seam=fracture(x,h,z,y);
					if (seam!=null) c.put(x,h,z,seam);
				}
			}
			return;
		}
		if (r<=105) {
			c.box(x,y-3,z,x,y-1,z,Blocks.DIRT);
			Block top=cut+.38*dust>.26?Blocks.MOSS_BLOCK:cut<-.39?Blocks.PODZOL:Blocks.GRASS_BLOCK;
			if (r<81+5*dust) top=dust<-.28?Blocks.ANDESITE:cut<0?Blocks.COARSE_DIRT:Blocks.ROOTED_DIRT;
			c.put(x,y,z,top);
			return;
		}
		if (r>196 && seed%100<100*ease((r-196)/26)) {
			c.box(x,y-3,z,x,y-1,z,Blocks.MOSS_BLOCK);
			c.put(x,y,z,y==57?Blocks.PRISMARINE:noise(x+CENTRE.getX(),z+CENTRE.getZ(),9)>.14?Blocks.MOSS_BLOCK:Blocks.PALE_MOSS_BLOCK);
			return;
		}
		upland(c,x,z,y,toe,seed,cut,dust);
	}

	// Inclined strata cut by two pale dikes. The fault on the east exposes
	// the same iron-bearing bed as the upper flight of the mine trail.
	private static Block rock(int x,int z,int y,double dip,double cut,double dust) {
		double dike=Math.min(Math.abs(z+.31*x+.19*y-18+2*cut),Math.abs(x-.52*z-.36*y+47+1.6*dust));
		if (dike<1.4) return dike<.86?Blocks.DIORITE:Blocks.CALCITE;
		double bed=y+dip;
		if (bed<40) return bed<36?Blocks.DEEPSLATE:Blocks.SMOOTH_BASALT;
		if (bed<51 || bed>75 && bed<78) return cut+dust<-.58?Blocks.TUFF:Blocks.ANDESITE;
		if (bed<55) return Math.abs(x-27)<10 && dust>.17?Blocks.IRON_ORE:Blocks.TUFF;
		if (bed<63 || bed>79 && bed<83) return cut<-.44?Blocks.STONE:Blocks.GRANITE;
		if (bed<66 && cut>.3) return Blocks.COAL_ORE;
		if (y>100 && (bed<119 || bed>130 && bed<140)) return dust<-.4?Blocks.SMOOTH_SANDSTONE:Blocks.SANDSTONE;
		return cut+.36*dust<-.18?Blocks.ANDESITE:Blocks.STONE;
	}

	private static void breach(KingdomCanvas c,int x,int z,int y,int toe,double r,int seed,double dip,double cut,double dust) {
		if (slide(x,z,r)>.93) {
			c.put(x,y,z,dust<-.26?Blocks.TUFF:cut>.12?Blocks.ANDESITE:Blocks.PACKED_MUD);
		} else if (y<37) {
			double crack=Math.min(Math.abs(z+.32*x+1.5*dust),Math.abs(x-.64*z-4.9*cut));
			Block top=cut+.45*dust<-.27?Blocks.TUFF:Blocks.SMOOTH_BASALT;
			if (crack<1.4) top=crack<.56 && seed%6==0?Blocks.SHROOMLIGHT:Blocks.OBSIDIAN;
			c.put(x,y,z,top);
			if (r>9 && crack<2.4 && seed%17==0 && toe>=y) vent(c,x,y,z);
		} else if (y>86 && y-toe<=1) {
			c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,dust<-.2?Blocks.GRANITE:cut>.32?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
		} else c.put(x,y,z,rock(x,z,y,dip,cut,dust));
	}

	// The north fault forks at the granite bed. Shorter fissures on the other
	// faces die out before the lip. Project the same cut across shelf and riser.
	private static Block fracture(int x,int h,int z,int top) {
		int k=h-60;
		double run=1.75*noise(x-z,h,8)+.62*noise(x+z,h,3);
		double d=100;
		if (z< -23) {
			d=Math.abs(x-14-.36*k+run+1.7*Math.sin(h*.27));
			if (h<61) d=Math.min(d,Math.abs(x-14+.56*k+run)-.075*k);
			d=Math.min(d,Math.abs(x+26+.17*k+run)+.065*Math.abs(k-10));
		} else if (x< -24 && z<0) d=Math.abs(z+11-.32*k+run)+.055*Math.abs(k+9);
		else if (z>20) d=Math.abs(x-8+.22*k+run-.12*(z-42))+.052*Math.abs(k);
		else if (x>24 && z>5) d=Math.abs(z-14-.12*k+run)+.078*Math.abs(k-7);
		d+=.45*noise(z+42,h,6)+Math.max(0,Math.max((h-81)*.37,(41-h)*.38));
		int grain=hash(x+h,z-h);
		// Hazardous magma only occurs on vertical faces under a full block.
		if (d<.86) return h<top && grain%3!=1?Blocks.MAGMA_BLOCK:Blocks.SHROOMLIGHT;
		if (d<1.36) return Blocks.DYED_TERRACOTTA.orange();
		if (d<1.78) return Blocks.DYED_TERRACOTTA.red();
		if (d<2.34) return grain%3==0?Blocks.OBSIDIAN:Blocks.BLACKSTONE;
		if (d<3.17) return Blocks.SMOOTH_BASALT;
		if (x<0 && z< -10 && h<77 && Math.abs(x+z*.52+.18*h+24+run)<1.5)
			return grain%4==0?Blocks.IRON_ORE:grain%3==0?Blocks.CALCITE:Blocks.TUFF;
		if ((x>27 && z>10 || x< -14 && z>8) && Math.abs(h+.42*z-.24*x-52+run)<1.28)
			return grain%3==0?Blocks.COPPER_ORE:Blocks.GRANITE;
		return null;
	}

	// Ragged strips of the forest floor hanging off the surviving shoulders.
	private static void tornLedges(KingdomCanvas c) {
		roots(c,-38,-44,1,0,88,87,87,86);
		roots(c,-60,-19,0,1,89,87,87,88,89);
		roots(c,-58,13,0,1,87,86,87,89,87,86);
		roots(c,11,-61,1,0,85,86,87,89);
		roots(c,23,55,1,0,86,87,87,88,87);
		roots(c,-33,55,1,0,87,86,86,87,88,88);

		var trunk=Blocks.DARK_OAK_LOG.defaultBlockState();
		var across=trunk.setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		var along=trunk.setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int x=-26;x<=-21;x++) c.state(x,73,-43,across);
		c.state(-25,73,-42,along);
		c.put(-24,74,-43,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.put(-21,73,-42,Blocks.ROOTED_DIRT);
		for (int z=4;z<=9;z++) c.state(-40,48,z,along);
		c.state(-39,48,6,across);
		c.put(-40,49,8,Blocks.DARK_OAK_WOOD);
		for (int x=-12;x<=-7;x++) c.state(x,50,42,across);
		c.put(-10,51,42,Blocks.DARK_OAK_WOOD);
		c.state(-9,50,43,along);
		for (int z=20;z<=23;z++) c.state(38,49,z,along);
		c.state(37,49,21,across);
	}

	private static void roots(KingdomCanvas c,int x,int z,int dx,int dz,int... heights) {
		for (int h:heights) {
			c.put(x,h,z,Blocks.ROOTED_DIRT);
			c.put(x,h+1,z,(x+z)%3==0?Blocks.COARSE_DIRT:Blocks.PODZOL);
			c.put(x,h-1,z,Blocks.HANGING_ROOTS);
			x+=dx;
			z+=dz;
		}
	}

	private static void upland(KingdomCanvas c,int x,int z,int y,int toe,int seed,double cut,double dust) {
		if (y-toe>2 || y>137+7*cut || y-toe>=1 && cut<-.4) {
			c.put(x,y,z,rock(x,z,y,2*dust+.13*x-.09*z,cut,dust));
			return;
		}
		c.box(x,y-3,z,x,y-1,z,Blocks.DIRT);
		double burn=burn(x,z);
		if (burn>.38) {
			c.put(x,y,z,burn>.72?Blocks.BLACKSTONE:dust<0?Blocks.TUFF:Blocks.COARSE_DIRT);
			if (seed%127==0 && toe>=y) vent(c,x,y,z);
			return;
		}
		Block top=cut+.45*dust<-.32?Blocks.PODZOL:dust>.38?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
		c.put(x,y,z,top);
		if (seed%17==0) c.put(x,y+1,z,cut>.24?Blocks.FERN:Blocks.SHORT_GRASS);
		else if (seed%61==0) c.put(x,y+1,z,Blocks.MOSS_CARPET);
	}

	static double burn(int x,int z) {
		double seam=Math.min(Math.abs(x+.65*z+11),Math.min(Math.abs(x-.48*z-21),Math.abs(z-.27*x+12)));
		return ease((22-seam+8*noise(x-11,z,17))/22)*ease((174-Math.hypot(x,z))/38);
	}

	// Smoke vents through a full collision block. No exposed fire or moving fluids.
	private static void vent(KingdomCanvas c,int x,int y,int z) {
		c.put(x,y-1,z,Blocks.CAMPFIRE);
		c.put(x,y,z,Blocks.COPPER_GRATE.waxed().exposed());
	}
}
