package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A wooded island and its northern bay in the Still Sea. Positions refer to the block underfoot. */
public final class BeaconIsland {
	public static final BlockPos DOCK=new BlockPos(1584,65,-177);
	public static final BlockPos GATE=new BlockPos(1608,86,-45);
	public static final BlockPos HINGE=new BlockPos(1635,86,62);
	private static final int X=1608,Z=8,NORTH=-410,SKY=360,SEA=64;

	private BeaconIsland() {}

	/** North quay to the gate, z = -177..-45. */
	public static BlockPos trail(int z) { return BeaconPaths.trail(z); }

	/** South entrance to the low eastern grove, x = 1635..1748. */
	public static BlockPos patrol(int x) { return BeaconPaths.patrol(x); }

	/** Swim in from the east and climb towards the west, x = 1776..1661. */
	public static BlockPos bough(int x) { return BeaconPaths.bough(x); }

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static double blend(double a,double b,double t) { return a+(b-a)*ease(t); }

	private static double lobe(double x,double z) {
		double k=Math.max(0,1-x*x-z*z);
		return k*k;
	}

	/** The two shores share a single band of clear sky, including the crossing. */
	public static double weight(double x,double z) {
		double dx=x-X-.5,dz=z-Math.clamp(z,NORTH+.5,Z+.5);
		if (Math.abs(dx)>=SKY || Math.abs(dz)>=SKY) return 0;
		return ease((SKY-Math.sqrt(dx*dx+dz*dz))/56);
	}

	static boolean paint(RealmLandscape land) {
		int x0=land.minX,z0=land.minZ;
		if (land.realm!=RealmAtlas.BETWEEN || x0>X+SKY || x0+15<X-SKY || z0>Z+SKY || z0+15<NORTH-SKY)
			return false;
		int dx=Math.clamp(X,x0,x0+15)-X,dz=Math.max(0,Math.max(z0-Z,NORTH-z0-15));
		if (dx*dx+dz*dz>SKY*SKY) return false;
		for (int x=x0;x<x0+16;x++) for (int z=z0;z<z0+16;z++) {
			if (z<=-300 && BeaconCoast.shore(land,x,z)) continue;
			int u=x-X,v=z-Z;
			if (u*u+v*v<=245*245) island(land,x,z,sample(x,z));
			else sea(land,x,z);
		}
		if (z0<=-300) BeaconCoast.paint(land);
		if (x0<=X+230 && x0+15>=X-230 && z0<=222 && z0+15>=-210) {
			BeaconOaks.paint(land);
			BeaconPaths.paint(land);
			BeaconSewer.paint(land);
		}
		return true;
	}

	private static double margin(int x,int z) {
		return 284-Math.hypot(x-X,z-Math.clamp(z,NORTH,Z))+10*noise(x-18,z,54)+4*noise(x,z+107,18);
	}

	static int seabed(int x,int z) { return seabed(x,z,margin(x,z)); }

	private static int seabed(int x,int z,double margin) {
		return (int)Math.round(blend(63,52+2.8*noise(x,z,38)+1.3*noise(x-109,z+76,10),margin/30));
	}

	private static void sea(RealmLandscape land,int x,int z) {
		double edge=margin(x,z);
		if (edge>0) {
			int y=seabed(x,z,edge);
			land.put(x,-32,z,Blocks.BEDROCK);
			land.fill(x,z,-31,y-3,Blocks.STONE);
			land.fill(x,z,y-2,y-1,Blocks.SANDSTONE);
			land.put(x,y,z,Blocks.SAND);
			land.fill(x,z,y+1,SEA,Blocks.WATER);
			return;
		}
		// In the last shallows glass takes the place of water. Bring back each
		// Still Sea object and its reflection as a unit, including both bed halves.
		int a=x&~1,b=z&~1;
		double d=Math.hypot(a-X,b-Math.clamp(b,NORTH,Z));
		if (d>=356 || d>304 && hash(a+44,b-76)<Integer.MAX_VALUE*ease((d-304)/52)) {
			StillSea.column(land,x,z,48);
			return;
		}
		land.put(x,-32,z,Blocks.BEDROCK);
		land.put(x,-31,z,Blocks.CONCRETE.lightBlue());
		if (edge>=-7) land.fill(x,z,56,63,Blocks.STAINED_GLASS.lightBlue());
		land.state(x,SEA,z,StillMirrorBlock.surface());
	}

	// The west headlands are open to the weather. Two more sheltered inlets
	// have a fixed lip for the north quay and the flooded trees on the east.
	private static double shoreline(int u,int z) {
		double d=191-Math.hypot(.966*u,1.07*(z-Z))+15*noise(u-21,z,65)+8*noise(u,z+59,23)+2.8*noise(u+z,z,8);
		d+=24*lobe((u-96)/67.,(z+141)/64.)+26*lobe((u+88)/47.,(z-183)/57.)
				-30*lobe((u+152)/68.,(z+92)/52.)-24*lobe((u-82)/45.,(z-137)/43.)
				-20*lobe((u+52)/45.,(z+135)/56.);
		if (z< -109 && Math.abs(u+24)<53) {
			int a=u+24;
			double k=ease((53-Math.abs(a))/37.)*ease((-109-z)/30.);
			d+=(z+159+.013*a*a+noise(u-37,z,9)*2.4-d)*k;
		}
		if (u>111 && Math.abs(z-98)<55) {
			int a=z-98;
			double k=ease((55-Math.abs(a))/34.)*ease((u-111)/38.);
			d+=(154-u+.011*a*a+noise(u+z,z-7,13)*2.8-d)*k;
		}
		d+=18*lobe((u+178)/54.,(z+27)/41.)-17*lobe((u+182)/43.,(z+1)/32.)
				-32*lobe((u+29)/54.,(z-156)/41.);
		return d+21*lobe((u+66)/37.,(z-186)/26.)-21*lobe((u-132)/34.,(z+94)/53.);
	}

	// Each group of tilted sandstone beds points along a local fault.
	private static double rib(double a,double b,int w,int l,int h) {
		double x=Math.abs(a)/w,z=Math.abs(b)/l,q=Math.max(Math.max(x,z),.74*x+.68*z);
		if (q>=1) return 0;
		return h*ease((1-q)/.62)*(.84+.13*noise((int)Math.floor(a),(int)Math.floor(b),4)+.19*a/w);
	}

	private static double rocks(int u,int z) {
		if (u< -137 && u> -235 && z> -68 && z<69) {
			double b=z+28,a=u+191+.42*b;
			return Math.max(Math.max(rib(a,b,14,30,24),rib(a+21,b-4,7,10,17)),
					Math.max(rib(a+29,b-17,5,7,13),rib(u+177-.25*z,z-31,14,29,17)));
		}
		if (z>139 && z<220 && u< -23 && u> -114) {
			double b=z-177,a=u+71-.33*b;
			return Math.max(rib(a,b,15,29,17),Math.max(rib(a+13,b-12,8,19,10),rib(a-13,b+9,6,13,11)));
		}
		if (z< -106 && z> -205 && u>43 && u<150) {
			double b=u-92,a=z+152-.31*b;
			return Math.max(rib(a,b,11,31,12),Math.max(rib(a+15,b+6,8,19,15),rib(a-7,b-23,5,15,8)));
		}
		if (u> -128 && u< -30 && z> -193 && z< -112) {
			double b=z+144,a=u+78-.46*b;
			return Math.max(rib(a,b,9,20,11),rib(a-7,b+13,5,9,8));
		}
		if (u>139 && u<201 && z> -62 && z< -6) return rib(u-172-.5*(z+33),z+33,9,24,15);
		return 0;
	}

	private record Ground(int y,double rock) {}

	static int surface(int x,int z) { return sample(x,z).y; }

	static boolean yard(int x,int z) { return Math.abs(x-X)<=61 && Math.abs(z-Z)<=53; }

	private static Ground sample(int x,int z) {
		int u=x-X,v=z-Z;
		if (u*u+v*v>245*245) return new Ground(seabed(x,z),0);
		if (yard(x,z)) return new Ground(86,0);
		double coast=shoreline(u,z);
		double shell=noise(u+21,z,32),wind=noise(u-112,z+88,13),dune=noise(u+z,z-31,6);
		double north=14*lobe((u+104+.25*z)/86,(z+86)/58.)+13*lobe((u-61)/83.,(z+113-.22*u)/65);
		double south=13*lobe((u+20+.31*z)/87,(z-118)/53.)+8*lobe((u-123)/63.,(z-51)/102.);
		double west=15*lobe((u+139-.17*z)/61,(z-14)/105.);
		double relief=76+north+south+west+4*shell+1.7*wind+.64*dune;
		double h=coast<0?blend(63.7,seabed(x,z),-coast/24):
				64.1+Math.min(3,coast*.3)+(relief-67.1)*ease((coast-4)/61);
		double apron=Math.hypot(Math.max(0,Math.abs(u)-61),Math.max(0,Math.abs(v)-53));
		h=blend(86,h,apron/(43+10*shell));
		if (z>=-157 && z< -45) {
			var walk=trail(z);
			int dx=Math.abs(walk.getX()-x);
			if (dx<22) h=blend(h,walk.getY(),ease((21-dx)/(17+1.5*wind)));
		}
		if (z>61 && x>=1621 && x<=1756) {
			var walk=patrol(x);
			int dz=Math.abs(walk.getZ()-z);
			if (dz<21) h=blend(h,walk.getY(),ease((21-dz)/17.)*ease((x-1621)/14.)*ease((1756-x)/8.));
		}
		// Cut a short vertical bank above the submerged cistern mouth.
		if (x>1734 && Math.abs(z-32)<33) {
			double k=ease((33-Math.abs(z-32))/26.)*ease((x-1734)/25.)*ease((1827-x)/30.);
			double bank=x<=1784?70+.17*(1784-x)+wind:56.5+wind*.65;
			h+=(bank-h)*k;
		}
		double rock=rocks(u,z);
		return new Ground((int)Math.round(h+rock),rock);
	}

	private static void island(RealmLandscape land,int x,int z,Ground ground) {
		int y=ground.y;
		land.put(x,-32,z,Blocks.BEDROCK);
		land.fill(x,z,-31,18,Blocks.DEEPSLATE);
		land.fill(x,z,19,y-7,Blocks.STONE);
		boolean cliff=ground.rock>.3;
		if (cliff) strata(land,x,y,z,ground.rock);
		else if (y<SEA) {
			double shell=noise(x+z,z-19,11);
			boolean sand=y<57 || shell>-.17;
			land.fill(x,z,y-6,y-3,Blocks.STONE);
			land.fill(x,z,y-2,y-1,sand?Blocks.SANDSTONE:Blocks.ANDESITE);
			land.put(x,y,z,sand?Blocks.SAND:Blocks.CLAY);
		} else {
			land.fill(x,z,y-6,y-4,Blocks.STONE);
			boolean beach=y<=65 && noise(x,z+97,15)<.42 && !BeaconPaths.clear(x,z);
			land.fill(x,z,y-3,y-1,beach?Blocks.SANDSTONE:Blocks.DIRT);
			if (beach) land.put(x,y,z,Blocks.SAND);
			else turf(land,x,y,z);
		}
		if (y>=SEA) return;
		land.fill(x,z,y+1,SEA,Blocks.WATER);
		boolean inlet=x>=1785 && x<=1798 && Math.abs(z-32)<=7;
		if (y<63 && (inlet || y>=57 && noise(x,z,9)>.24) && hash(x,z)%5<(inlet?4:2))
			land.put(x,y+1,z,Blocks.SEAGRASS);
	}

	private static void strata(RealmLandscape land,int x,int y,int z,double rock) {
		double tilt=.29*x+.15*z+noise(x,z,11);
		for (int j=y-Math.max(6,(int)Math.ceil(rock));j<=y;j++) {
			int stripe=Math.floorMod((int)Math.floor(tilt)+j,11);
			Block stone=j<63?Blocks.TUFF:stripe<2?Blocks.ANDESITE:stripe<7?Blocks.STONE:
					stripe<10?Blocks.SANDSTONE:Blocks.SMOOTH_SANDSTONE;
			if (j==y && y>=65 && noise(x-13,z,7)>.05) stone=Blocks.MOSS_BLOCK;
			land.put(x,j,z,stone);
		}
	}

	private static void turf(RealmLandscape land,int x,int y,int z) {
		if (yard(x,z)) {
			land.put(x,y,z,Blocks.GRASS_BLOCK);
			return;
		}
		double shade=noise(x+19,z,17),wet=noise(x,z-x/4,7);
		Block soil=shade+.46*wet>.42?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
		land.put(x,y,z,soil);
		if (BeaconPaths.clear(x,z)) return;
		int seed=hash(x,z);
		if (seed%1000>290+180*wet+96*shade) return;
		double cluster=noise(x-51,z-137,9);
		if (cluster>.53 && seed%11<4) {
			land.put(x,y+1,z,wet<-.13?Blocks.ALLIUM:wet<.42?Blocks.OXEYE_DAISY:Blocks.AZURE_BLUET);
		} else if (shade>.44 && wet>.13 && seed%13==0) {
			land.put(x,y+1,z,seed%7==0?Blocks.FLOWERING_AZALEA:Blocks.AZALEA);
		} else land.put(x,y+1,z,shade>.35?Blocks.FERN:seed%7==0?Blocks.MOSS_CARPET:Blocks.SHORT_GRASS);
	}
}
