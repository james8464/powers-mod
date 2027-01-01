package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Blackcap Bend. Horizontal offsets are measured from the builders' yard,
 * elevations from world zero. The river runs between two wooded oxbows. */
public final class RiverWorks {
	public static final BlockPos YARD=new BlockPos(-6504,86,-3072);
	public static final BlockPos REPORT=YARD.offset(GoneRoad.X,-YARD.getY(),GoneRoad.Z).offset(GoneRoad.REPORT);
	public static final BlockPos EMPTY=YARD.offset(GoneRoad.X,11,GoneRoad.Z+11);
	public static final BlockPos FULL=YARD.offset(GoneRoad.PAST,11,GoneRoad.NORTH+11);
	public static final BlockPos SHOP=YARD.offset(GoneRoad.PAST,-86,GoneRoad.NORTH+22).offset(GoneRoad.CANDLE);
	public static final BlockPos ARCH=YARD.offset(0,6,-84);
	public static final BlockPos LANDING=YARD.offset(8,8,142);
	public static final BlockPos COVER=YARD.offset(-26,12,40);
	public static final BlockPos TRADE=YARD.offset(GreenTrail.X,-YARD.getY(),GreenTrail.Z).offset(GoneRoad.TRADE);
	static final int WATER=78;
	private static final int EDGE=249, WOOD=267, BLEND=200;
	private RiverWorks() {}

	static boolean woodland(int x,int z) {
		int a=x-YARD.getX(),b=z-YARD.getZ();
		return Math.abs(a)<WOOD && Math.abs(b)<WOOD && a*a+b*b<WOOD*WOOD;
	}

	static double ease(double x) {
		x=Math.clamp(x,0.,1.);
		return x*x*(3-2*x);
	}

	static double ledge(double y,int u,int v,int a,int b,int top,int reach) {
		int d=Math.max(Math.abs(u)-a,Math.abs(v)-b);
		return d>=reach?y:top+(y-top)*ease((double)d/reach);
	}

	private static double bank(int x,int z) {
		int t=x+9;
		double drift=84+14*Math.sin(t*.052)+4*Math.sin(t*.119);
		double bend=Math.max(0,Math.abs(x)-140);
		double width=11+4*Math.cos(t*.095)+2.6*noise(x,z,12);
		if (x>81) width+=14*ease((x-81)/38.);
		if (x< -86) width+=11*ease((-86-x)/37.);
		return Math.hypot(z-drift,bend)-width;
	}

	static int lane(int z) {
		return (int)Math.round(-9*ease((z-45)/21.)+17*ease((z-108)/32.));
	}

	static int track(int z) {
		if (z<0) return 86+Math.clamp(Math.floorDiv(-z-34,3),0,6);
		return 86-Math.clamp(Math.floorDiv(z-46,3),0,6)+Math.clamp(Math.floorDiv(z-104,2),0,14);
	}

	private static int rise(int x) {
		return 86+Math.clamp(Math.floorDiv(-x-2,2),0,12);
	}

	private static boolean plaza(int x,int z) {
		return Math.abs(z)<=32 && Math.abs(x)<=60 || Math.abs(z+84)<=27 && Math.abs(x)<=37;
	}

	private static int line(int x,int z) {
		if (z>=33 && z<=145 || z>=-56 && z<=-33) return Math.abs(x-lane(z));
		return 999;
	}

	// The staggered lips throw stone outwards. None of these cuts crosses the
	// trail, the loading stairs or a plot edge.
	private static double bowl(double x,double z,double r,double depth,double shear) {
		double t=(Math.hypot(x+z*.21,z*1.15)+shear)/r;
		if (t>1.36) return 0;
		return 2.5*ease((1.36-t)/.42)-depth*ease((1.04-t)/.75);
	}

	static int surface(int x,int z) {
		if (plaza(x,z)) return z< -32?92:86;
		if (z>=45 && z<=47 && x>=-27 && x<=-3) return rise(x);
		if (line(x,z)<=3 && (z<65 || z>103)) return track(z);
		double rough=noise(x+21,z,14), chip=noise(x,z-12,5),wash=noise(x,z,34);
		double r=Math.hypot(x,z);
		double y=93+wash*9+rough*5+chip*1.6;
		y+=ease((r+4*rough-108)/32.)*(16+8*wash)-11*ease((r-174)/20.);
		y+=Math.max(0,21-.49*Math.abs(x-119)-.64*Math.abs(z+67))*1.35;
		y+=Math.max(0,19-.57*Math.abs(x+103)-.6*Math.abs(z+12));
		double channel=bank(x,z);
		if (channel<27) {
			double shore=channel<=0?WATER-1-6*ease(-channel/11.):WATER+Math.min(6.,channel*.44);
			y=shore+(Math.max(y,84)-shore)*ease((channel-4)/23.);
		}
		y=ledge(y,x,z,61,33,86,17);
		y=ledge(y,x,z+84,38,28,92,21);
		double lip=rough*1.7+chip;
		y+=bowl(x-75,z+28,10,8,lip)+bowl(x+63,z+54,14,12,lip)
				+bowl(x-36,z+44,7,7,lip)+bowl(x-18,z-43,6,5,lip);
		if (z>=32 && z<=154 || z<=-33 && z>=-56) {
			// The old road stops at either end of the timber span.
			int d=Math.abs(x-lane(z));
			double bridge=ease((66.-z)/3.)+ease((z-102.)/3.);
			double taper=ease((154.-z)/9.);
			double cut=(1-ease((d-3)/10.))*Math.min(1.,bridge)*taper;
			y+=cut*(track(z)-y);
		}
		if (x>=-34 && x< -1 && z>=33 && z<=56) {
			double trail=ease((x+34)/6.)*(1-ease((Math.abs(z-46)-1)/7.));
			y+=trail*(rise(x)-y);
			y=ledge(y,x+26,z-42,2,3,98,4);
		}
		if (x>=4 && x<=126 && z>=-111 && z<=-21) y=GreenTrail.grade(x,z,y);
		if (x<=-94 && x>=-192 && z>=-80 && z<=36) y=ledge(y,x-GoneRoad.PAST,z-GoneRoad.NORTH-10,25,34,97,23);
		if (x>=82 && x<=193 && z>=-64 && z<=39) y=GoneRoad.grade(x,z,y);
		if (x>=115 && x<=196) {
			y=Math.max(y,94-1.2*Math.max(0,Math.max(Math.abs(x-156)-26,Math.abs(z+54)-19)));
			y=ledge(y,x-172,z,3,9,97,9);
		}
		if (r>184) y=Math.max(y,WATER-8+8*ease((r-184)/12.));
		if (channel>0) y=Math.max(WATER,y);
		if (z>=65 && z<=103 && Math.abs(x+9)<=3) y=Math.min(y,79);
		return (int)Math.round(y);
	}

	private static int terrain(RealmLandscape land,int x,int z) {
		int sq=x*x+z*z;
		if (sq<=BLEND*BLEND) return surface(x,z);
		int wild=land.height(x+YARD.getX(),z+YARD.getZ());
		if (sq>=EDGE*EDGE) return wild;
		return wild+(int)Math.round((surface(x,z)-wild)*ease((EDGE-Math.sqrt(sq))/(EDGE-BLEND)));
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int a=land.minX-YARD.getX(),b=land.minZ-YARD.getZ();
		if (a>=EDGE || a+15<=-EDGE || b>=EDGE || b+15<=-EDGE) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>=EDGE*EDGE) return false;
		var c=new KingdomCanvas(5,a,b,(x,y,z,s)->land.state(x+YARD.getX(),y,z+YARD.getZ(),s));
		int[] h=new int[324];
		for (int i=0;i<h.length;i++) h[i]=terrain(land,a-1+i%18,b-1+i/18);
		boolean wild=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			if (x*x+z*z>=EDGE*EDGE) {
				wild|=land.naturalColumn(x+YARD.getX(),z+YARD.getZ());
				continue;
			}
			int k=19+x-a+18*(z-b);
			int toe=Math.min(Math.min(h[k-18],h[k+18]),Math.min(h[k-1],h[k+1]));
			column(c,x,z,h[k],toe);
		}
		if (wild) RealmWilds.plant(land);
		if (c.near(-134,-183,4,-112)) RiverCrag.paint(c);
		if (c.near(-191,-191,191,191)) RiverWood.paint(c,h);
		if (c.near(-168,-56,-118,12)) GoneRoad.before(c);
		if (c.near(83,-50,183,26)) GoneRoad.paint(c);
		if (c.near(130,-72,181,-4)) BelowGate.paint(c);
		if (c.near(-116,-96,76,96)) BelowReach.paint(c);
		if (c.near(4,-104,116,-23)) GreenTrail.paint(c);
		if (c.near(-36,33,18,151)) RiverFootway.paint(c);
		if (c.near(-60,-32,60,32)) RiverYard.paint(new KingdomCanvas(5,a,b,(x,y,z,s)->c.state(x,y+86,z,s)));
		if (c.near(-37,-111,37,-57)) RiverArch.paint(new KingdomCanvas(5,a,b+84,(x,y,z,s)->c.state(x,y+92,z-84,s)));
		return true;
	}

	private static boolean fault(int x,int z,double chip) {
		if (z< -127 || z>48 || Math.abs(x)>94) return false;
		double crack=chip+.65*noise(x,z,4);
		if (x< -13 && Math.abs(z+51+.23*x+crack*2)<.91) return true;
		if (x>17 && Math.abs(z+38-.31*(x-69)+crack*2.8)<.83) return true;
		if (x>31 && x<75 && Math.abs(x+z*.26-31+crack*2.3)<.76) return true;
		return Math.abs(x-62-.42*z+crack*1.6)<.68 && z<-29 ||
				x< -50 && Math.abs(x+71+.2*z+crack*1.8)<.68 && z>-41;
	}

	private static void column(KingdomCanvas c,int x,int z,int y,int toe) {
		int seed=hash(x,z);
		int base=Math.min(y-9,Math.min(toe-1,y-3));
		c.put(x,1,z,Blocks.BEDROCK);
		c.box(x,2,z,x,base,z,Blocks.STONE);
		c.box(x,base+1,z,x,y-3,z,Blocks.ANDESITE);
		c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		if (plaza(x,z) || GreenTrail.plot(x,z) || GoneRoad.plot(x,z)) {
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			return;
		}
		double chip=noise(x+4,z,8);
		int d=line(x,z);
		boolean span=z>=65 && z<=103;
		boolean west=z>=45 && z<=47 && x>=-27 && x<=-3;
		if (d<=2 && !span || z<=-33 && d==3 || west) {
			c.put(x,y-1,z,Blocks.COBBLESTONE);
			c.put(x,y,z,chip>.38?Blocks.GRAVEL:chip<-.33?Blocks.COARSE_DIRT:seed%7<2?
					Blocks.ANDESITE:Blocks.PACKED_MUD);
			if (west) {
				if (rise(x-1)>rise(x) && x>=-25) c.stair(x,y+1,z,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.WEST);
			} else if (track(z-1)>track(z)) c.stair(x,y+1,z,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			else if (track(z+1)>track(z)) c.stair(x,y+1,z,Blocks.COBBLESTONE_STAIRS,Direction.SOUTH);
			return;
		}
		boolean river=y<WATER && x*x+z*z<=BLEND*BLEND;
		if (river) {
			c.put(x,y,z,chip>.28?Blocks.CLAY:chip<-.34?Blocks.GRAVEL:Blocks.SAND);
			c.box(x,y+1,z,x,WATER,z,Blocks.WATER);
			if (y<WATER-1 && seed%11==0) c.put(x,y+1,z,Blocks.SEAGRASS);
			if (y==WATER-1 && seed%9==0 && d>6) c.put(x,y+2,z,Blocks.LILY_PAD);
			return;
		}
		if (fault(x,z,chip)) {
			c.put(x,y-1,z,Blocks.POLISHED_BASALT);
			c.put(x,y,z,Blocks.OBSIDIAN);
			return;
		}
		if (y-toe>=3) {
			c.box(x,toe,z,x,y,z,chip>.42?Blocks.COBBLESTONE:chip<-.5?Blocks.TUFF:Blocks.ANDESITE);
			return;
		}
		boolean blasted=x>=26 && z<-33 && z>-55 && y<=85 || y<86 && z<-35;
		Block turf=blasted?seed%3==1?Blocks.TUFF:Blocks.STONE:
				Math.abs(y-WATER)<2?chip>.12?Blocks.GRAVEL:Blocks.CLAY:
				chip>.57?Blocks.MOSS_BLOCK:chip<-.5?Blocks.PODZOL:Blocks.GRASS_BLOCK;
		c.put(x,y,z,turf);
		if (d<=4 || x>=-35 && x<=-2 && z>=34 && z<=54 || y>=135 || blasted || y<=79) return;
		if (seed%9==0) c.put(x,y+1,z,chip>.24?Blocks.FERN:seed%61<4?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
	}
}
