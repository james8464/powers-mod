package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A tarn beneath a folded ridge. The court occupies its northern headland. */
public final class PineRing {
	public static final BlockPos CENTRE=new BlockPos(-4352,87,-614);
	public static final BlockPos BUTTON=CENTRE.offset(0,1,17);
	public static final BlockPos LANDING=CENTRE.offset(0,-10,97);
	static final int WATER=75;
	private static final int LIMIT=186;
	private static final BlockPos[] STATIONS={
			CENTRE.offset(-9,0,6),CENTRE.offset(9,0,6),CENTRE.north(11),
			CENTRE.offset(-8,0,-7),CENTRE.offset(8,0,-7)
	};

	private PineRing() {}

	public static BlockPos station(int i) {
		return STATIONS[i];
	}

	public static double weight(double x,double z) {
		double a=x-CENTRE.getX()-.5,b=z-CENTRE.getZ()-.5;
		if (Math.abs(a)>=LIMIT || Math.abs(b)>=LIMIT) return 0;
		return ease((LIMIT-Math.sqrt(a*a+b*b))/28);
	}

	static boolean reserved(int x,int z) {
		return x*x+z*z<=28*28 || Math.abs(x)<=12 && z>=18 && z<=104;
	}

	static boolean paint(RealmLandscape l) {
		int x0=CENTRE.getX(),z0=CENTRE.getZ();
		int a=l.minX-x0,b=l.minZ-z0;
		if (l.realm!=RealmAtlas.BETWEEN || a>LIMIT || a+15< -LIMIT || b>LIMIT || b+15< -LIMIT) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>LIMIT*LIMIT) return false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) column(l,x,z);
		if (u*u+v*v>138*138) return true;
		var c=new KingdomCanvas(3,a,b,(x,y,z,state)->l.state(x0+x,y,z0+z,state));
		PineCopse.paint(c);
		if (c.near(-29,-29,29,29)) PineCourt.paint(c);
		if (c.near(-12,20,12,104)) PineWalk.paint(c);
		PineCatacombs.paint(c);
		return true;
	}

	private static double ease(double n) {
		double t=Math.clamp(n,0,1);
		return t*t*(3-2*t);
	}

	private static double hill(double x,double z) {
		double n=Math.max(0,1-x*x-z*z);
		return n*n;
	}

	// Both arms of the lake wrap around the point. The cut to the west
	// turns north again, leaving a long spit on the downhill side.
	private static double lake(int x,int z,double stone) {
		double pool=Math.hypot((x-10)*.62,z-50+.1*x)-38;
		double arm=Math.hypot(x+37,(z-15)*.53)-20;
		double inlet=Math.hypot(x-45,(z-36)*.77)-23;
		double depth=Math.min(pool,Math.min(arm,inlet));
		depth=Math.max(depth,Math.hypot(x+20,(z-35)*.65)*-1+10);
		return depth+3*stone+1.6*noise(x+35,z-69,4);
	}

	/** Local coordinates, absolute top of solid ground, including the lake bed. */
	static int ground(int x,int z) {
		double r=Math.sqrt(x*x+z*z);
		if (r<=20) return 84;
		if (r>168) return 64;
		double stone=noise(x+30,z-10,11),fold=noise(x-141,z+59,26);
		double coast=156-r+8*fold+4*stone;
		if (coast<=0) return 64;
		double bank=lake(x,z,stone);
		double foot=76.2+Math.clamp(bank*.37,-9,12);
		double rim=r+11*fold+4*stone;
		double ridge=22*ease((rim-75)/48)+9*ease((rim-89)/6)+13*ease((rim-108)/7);
		double summit=53*hill((x+32)/61.,(z+82)/53.)+36*hill((x-84)/39.,(z+17)/79.)
				+27*hill((x+105)/46.,(z-23)/73.)+12*hill((x-64)/52.,(z-83)/40.);
		double wild=5*fold+2.4*stone+.88*noise(x-12,z+21,4);
		double h=foot+(ridge+summit+wild)*ease((bank+3)/21.);
		// A sharp heel of bedrock, connecting the court to the high bank.
		h+=(84-h)*ease((29-r+stone*2)/9.);
		if (z>=20 && z<109 && Math.abs(x)<20) {
			double axis=ease((20-Math.abs(x))/10.);
			double bed=68+2*stone+7*ease((38-z)/12.);
			h+=(Math.min(h,bed)-h)*axis*ease((z-22)/7.)*ease((88-z)/10.);
			h+=(77-h)*axis*ease((z-80)/9.)*ease((109-z)/7.);
		}
		double apron=ease(coast/35);
		return Math.max(65,(int)Math.round(64+(h-64)*apron));
	}

	private static void column(RealmLandscape l,int a,int b) {
		int x=CENTRE.getX()+a,z=CENTRE.getZ()+b,y=ground(a,b);
		if (y==64) {
			// Quiet water beside the island, then whole two-block fragments.
			int u=a&~1,v=b&~1;
			double r=Math.sqrt(u*u+v*v);
			if (r>=LIMIT || r>=170 && hash(u+10,v)<Integer.MAX_VALUE*(r-170)/16) {
				StillSea.column(l,x,z,48);
				return;
			}
			l.put(x,-32,z,Blocks.BEDROCK);
			l.put(x,-31,z,Blocks.CONCRETE.lightBlue());
			l.state(x,64,z,StillMirrorBlock.surface());
			return;
		}
		l.put(x,-32,z,Blocks.BEDROCK);
		l.fill(x,z,-31,y-5,Blocks.STONE);
		double bank=noise(a-31,b,7)+noise(a+9,b,3)*.34;
		boolean wet=y<WATER && a*a+b*b<120*120;
		Block soil=Blocks.DIRT,top;
		if (wet || y<=WATER+1) {
			soil=Blocks.STONE;
			top=bank<-.47 ? Blocks.CLAY : bank<.28 ? Blocks.GRAVEL : Blocks.TUFF;
		} else if (y>108+bank*13) {
			soil=Blocks.ANDESITE;
			top=bank<-.31 ? Blocks.TUFF : bank<.44 ? Blocks.STONE : Blocks.ANDESITE;
			int band=(int)Math.round(noise(a+20,b+17,14)*3+.1*a);
			for (int h=98+band;h<y-6;h+=19) l.fill(x,z,h,h+1,Blocks.TUFF);
		} else top=bank<-.45 ? Blocks.PODZOL : Blocks.GRASS_BLOCK;
		l.fill(x,z,y-4,y-1,soil);
		l.put(x,y,z,top);
		if (wet) l.fill(x,z,y+1,WATER,Blocks.WATER);
	}
}
