package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A drowned cirque. The headland carries the only oak on the western lip.
 * Survey coordinates are relative to the lake, heights absolute. */
public final class StillwaterHollow {
	static final int WATER=72;
	public static final BlockPos CENTRE=new BlockPos(-5480,WATER,-800);
	public static final BlockPos LANDING=CENTRE.offset(62,3,143);
	public static final BlockPos SEAT=CENTRE.offset(-104,4,4);
	private static final int LIMIT=365;

	private StillwaterHollow() {}

	private static double ease(double n) {
		double t=Math.clamp(n,0.,1.);
		return t*t*(3-2*t);
	}

	public static double weight(double x,double z) {
		double a=x-CENTRE.getX()-.5,b=z-CENTRE.getZ()-.5;
		if (Math.abs(a)>=LIMIT || Math.abs(b)>=LIMIT) return 0;
		return ease((LIMIT-Math.sqrt(a*a+b*b))/42);
	}

	static boolean reserved(int x,int z) {
		return x>=-106 && x<=-101 && z>=2 && z<=6
				|| Math.abs(x-62)<=2 && z>=141 && z<=145
				|| Math.abs(x-62)<=1 && z>=70 && z<=143;
	}

	static boolean grass(int x,int z,int y) {
		return y>=WATER && y<=102 && x*x+z*z<=280*280;
	}

	static int ground(int x,int z) {
		double r=Math.sqrt(x*x+z*z);
		if (r>334) return 64;
		double shale=noise(x+36,z-15,19),fold=noise(x-192,z,49),chips=noise(x+41,z-68,6);
		double shore=Math.hypot(.93*x,1.08*z)-122+9*fold+5*shale+1.8*chips;
		shore=Math.max(shore,21-Math.hypot(.67*(x+120),z-1)+2*shale+chips);
		shore=Math.min(shore,Math.hypot(x-64,(z+76)*.85)-37+4*shale);
		if (shore<0) {
			double d=-shore;
			return (int)Math.round(72.4-.46*Math.min(d,10)-.18*d-(27+7*shale+3*chips)*ease((d-5)/65));
		}
		double h=72.4+ease(shore/6)+(1.7+shale+fold+.25*chips)*ease(shore/26);
		if (x< -89 && x> -128 && z>=-17 && z<=18) {
			double lip=Math.max(Math.max(-118-x,x+99),Math.max(-8-z,z-9));
			h+=(75-h)*(1-ease(lip/9));
		}
		if (Math.abs(x-62)<14 && Math.abs(z-143)<14)
			h+=(75-h)*(1-ease((Math.hypot(x-62,z-143)-4)/10));
		if (r<120) return (int)Math.round(h);
		double coast=310-r+15*fold+7*shale+2*chips;
		if (coast<=0) return 64;
		h+=ridge(x,z,fold,shale,chips)*ease((shore-8)/30);
		return Math.max(65,(int)Math.round(64+(h-64)*ease(coast/62)));
	}

	// The broad fractures turn at different angles. Erosion opens a low pass on the
	// east and cuts a gap between the two teeth of the western buttress.
	private static double ridge(int x,int z,double fold,double shale,double chips) {
		double w=x+8*shale+2*chips,v=z+11*fold;
		double q=Math.max(Math.abs(w)*.958,Math.abs(v));
		q=Math.max(q,Math.max(Math.abs(.834*w+.544*v),Math.abs(.815*w-.58*v)));
		q=Math.max(q,Math.max(Math.abs(.345*w+.936*v),Math.abs(.433*w-.87*v)));
		double meadow=ease((92-Math.hypot(x-62,(z-149)*1.3))/48);
		q+=6*fold+3*chips-41*meadow;
		double crack=noise(x+81,z+11,11),ledge=q+9*shale+4*crack;
		double hill=(10+4*fold+4*crack)*ease((q-138)/44)+(37+13*fold+11*shale)*ease((q-164)/31)
				+(25+26*Math.abs(crack))*ease((ledge-188)/18)+(13+10*chips)*ease((ledge-213)/15);
		hill*=1-.31*ease((x-125)/88.)*ease((175-z)/175.);
		double a=x+3.5*shale+1.4*chips,b=z+3*crack-4*shale;
		double west=fin(b+31-.28*(a+213),a+213+.32*(b+31),187);
		west=Math.max(west,166-1.7*Math.abs(b+67)-3.2*Math.abs(a+199))-32*ease((11-Math.abs(b+52))/11);
		double north=fin(a-82+.37*(b+219),b+219-.42*(a-82),213);
		north+=17*ease((187-north)/30)*ease((north-122)/27);
		double south=fin(-a-82+.65*(b-212),b-212+.35*(a+82),175);
		south=Math.max(south,147-1.4*Math.abs(a+53)-2.1*Math.abs(b-194));
		return Math.max(hill,Math.max(west,Math.max(north,south))+6*chips+4*crack);
	}

	private static double fin(double u,double v,int height) {
		return height-Math.max(1.9*u,-1.15*u)-2.75*Math.abs(v)-.59*Math.max(0,Math.abs(v)-9);
	}

	static boolean paint(RealmLandscape l) {
		int a=l.minX-CENTRE.getX(),b=l.minZ-CENTRE.getZ();
		if (l.realm!=RealmAtlas.BETWEEN || a>LIMIT || b>LIMIT || a+15< -LIMIT || b+15< -LIMIT) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>LIMIT*LIMIT) return false;
		// Include the next column on each edge so exposed faces follow the same
		// bedding even when adjoining chunks generate in a different order.
		int[] heights=new int[18*18];
		for (int i=0;i<heights.length;i++) heights[i]=ground(a-1+i%18,b-1+i/18);
		for (int x=0;x<16;x++) for (int z=0;z<16;z++) {
			int i=19+18*z+x;
			int toe=Math.min(Math.min(heights[i-1],heights[i+1]),Math.min(heights[i-18],heights[i+18]));
			column(l,a+x,b+z,heights[i],toe);
		}
		if (u*u+v*v>260*260) return true;
		var c=new KingdomCanvas(3,a,b,(x,y,z,state)->l.state(CENTRE.getX()+x,y,CENTRE.getZ()+z,state));
		StillwaterWood.paint(c,heights);
		c.put(62,75,143,Blocks.LODESTONE);
		if (c.near(-106,2,-101,6)) seat(c);
		return true;
	}

	private static void column(RealmLandscape l,int a,int b,int y,int toe) {
		int x=CENTRE.getX()+a,z=CENTRE.getZ()+b;
		int r2=a*a+b*b;
		if (y==64 && r2>260*260) {
			// Keep the complete pair of bed halves on the far side of the apron.
			int u=a&~1,v=b&~1;
			double t=ease((Math.sqrt(u*u+v*v)-336)/27);
			if (t>=1 || hash(u+7,v)<t*Integer.MAX_VALUE) {
				StillSea.column(l,x,z,48);
				return;
			}
			l.put(x,-32,z,Blocks.BEDROCK);
			l.put(x,-31,z,Blocks.CONCRETE.lightBlue());
			l.state(x,64,z,StillMirrorBlock.surface());
			return;
		}
		l.put(x,-32,z,Blocks.BEDROCK);
		double grain=noise(a,b+17,8)+.36*noise(a-6,b,3);
		if (grass(a,b,y)) {
			int depth=y-toe>2 ? 1 : 3;
			l.fill(x,z,-31,y-depth-1,y>88 && grain<.18 ? Blocks.TUFF : Blocks.STONE);
			l.fill(x,z,y-depth,y-1,Blocks.DIRT);
			l.put(x,y,z,Blocks.GRASS_BLOCK);
		} else if (y<=WATER) {
			l.fill(x,z,-31,y-3,Blocks.STONE);
			Block bed=y<40+grain*9 ? Blocks.DEEPSLATE : y<56+grain*6 ? Blocks.TUFF
					: grain<-.38 ? Blocks.CLAY : grain>.51 ? Blocks.ANDESITE : Blocks.GRAVEL;
			l.fill(x,z,y-2,y,bed);
			if (r2<260*260) l.fill(x,z,y+1,WATER,Blocks.WATER);
		} else {
			rock(l,x,z,y,toe,grain);
		}
	}

	private static void rock(RealmLandscape l,int x,int z,int y,int toe,double grain) {
		double bedding=noise(x-37,z,26);
		int slip=(int)Math.round(11*bedding+4*grain);
		int foot=Math.min(toe-1,y-3);
		l.fill(x,z,-31,foot,Blocks.DEEPSLATE);
		Block lower=y<117+slip ? Blocks.TUFF : grain<-.3 ? Blocks.SMOOTH_BASALT : Blocks.DEEPSLATE;
		Block upper=y<111+slip ? grain>.3 ? Blocks.ANDESITE : Blocks.TUFF
				: bedding+grain*.4<-.37 ? Blocks.BLACKSTONE : grain>.52 ? Blocks.DEEPSLATE : Blocks.SMOOTH_BASALT;
		int seam=Math.clamp(128+slip+(int)Math.round(34*noise(x,z-72,54)),foot+1,y);
		l.fill(x,z,foot+1,seam-1,lower);
		l.fill(x,z,seam,y,upper);
		if (y-toe>=5 && grain>.22) {
			int h=toe+2+(int)Math.round(1.7*bedding);
			l.fill(x,z,h,Math.min(y-1,h+1),Blocks.TUFF);
		}
	}

	private static void seat(KingdomCanvas c) {
		var p=new KingdomLot(c,-104,4,0);
		p.box(-1,75,-1,0,75,1,Blocks.BLACKSTONE);
		p.stair(0,76,0,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.WEST);
		p.put(0,76,-1,Blocks.BLACKSTONE_SLAB);
		p.put(0,76,1,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.box(-1,76,-1,-1,76,1,Blocks.BLACKSTONE);
		p.put(-1,77,0,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.put(-1,77,1,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.put(-2,76,1,Blocks.MOSSY_COBBLESTONE_SLAB);
	}
}
