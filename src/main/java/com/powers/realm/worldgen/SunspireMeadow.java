package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Flood meadows on the far bank. A narrow causeway climbs between two old bends of the river. */
final class SunspireMeadow {
	private SunspireMeadow() {}

	static boolean reserved(int x,int z) {
		return z>=277 && z<380 && Math.abs(x)<171;
	}

	private static double ease(double d) {
		double t=Math.clamp(d,0,1);
		return t*t*(3-2*t);
	}

	private static double pool(double x,double z) {
		return Math.max(0,1-x*x-z*z);
	}

	private static int ground(int x,int z,int wild) {
		int u=Math.abs(x);
		double broad=noise(x+15,z,20),rush=noise(x,z+7,6);
		double a=x+3.4*broad+1.8*rush;
		double b=z+3*noise(x,z,11)+rush;
		double water=Math.max(pool((a+67)/35,(b-310-.35*(a+67))/15),
				pool((a+44)/14,(b-330)/17));
		water=Math.max(water,pool((a-64)/29,(b-322+.45*(a-64))/18));
		water=Math.max(water,pool((a-83)/17,(b-304)/12));
		double field=1.45+2.4*broad+1.1*noise(x,z,10)+.56*rush;
		double low=(field-8.6*water)*ease((z-277)/14.);
		int road=OuterWards.streetHeight(2,0,z);
		double bank=road+(low-road)*ease((u-7)/(22+3*broad));
		double blend=ease((164-u)/54.)*ease((379-z)/15.);
		return (int)Math.round(wild+(bank-wild)*blend);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=Math.abs(x);
		if (u<=5 || u>=164 || z<277 || z>=379) return false;
		int y=ground(x,z,wild);
		KingdomLandscape.hillside(c,2,x,z,y,seed,false);
		if (u<=7) {
			c.put(x,y,z,u==6 && z<=283 ? c.base : Blocks.GRASS_BLOCK);
			return true;
		}
		// The last reeds give way to dry chalk before the lower borough.
		if (y<=-2 && z<360 && u<110) {
			c.put(x,y,z,seed%4==0 ? Blocks.CLAY : Blocks.GRAVEL);
			if (y<-2) c.box(x,y+1,z,x,-2,z,Blocks.WATER);
			if (y==-3 && seed%23==3) c.put(x,-1,z,Blocks.LILY_PAD);
		} else if (y<13 && u>9 && z>278) {
			double patch=noise(x-16,z,7);
			if (y==-1 && z<355 && patch<-.16) c.put(x,y,z,Blocks.MOSS_BLOCK);
			if (patch>.28 && seed%5==0) c.put(x,y+1,z,seed%7==0 ? Blocks.OXEYE_DAISY : Blocks.DANDELION);
			else if (seed%9<2) c.put(x,y+1,z,y<0 && patch<0 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
		return true;
	}

	// The two WorldEdit chalk faces flank the meadow. Retain their outer ends and
	// lower the exposed shoulders into the new banks before they reach the road.
	static void coast(KingdomCanvas c) {
		if (!c.near(-172,239,172,398)) {
			Coastlines.town(c,false);
			return;
		}
		if (c.minX>=-110 && c.minX+15<=110) return;
		int[] lip=new int[256];
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double shoulder=(Math.abs(x)-111)/57.;
			double cut=(8*noise(x,z,14)+3*noise(x,z,5))*Math.sin(Math.PI*shoulder);
			lip[(x&15)*16+(z&15)]=(int)(-24+168*ease(shoulder)+cut);
		}
		Coastlines.town(new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,s)->{
			if (y<=lip[(x&15)*16+(z&15)]) c.state(x,y,z,s);
		}),false);
	}

	static void plant(KingdomCanvas c) {
		if (!c.near(-111,282,111,364)) return;
		tree(c,-39,292,7,1);
		tree(c,-98,337,9,-1);
		tree(c,-89,342,5,1);
		tree(c,37,306,6,1);
		tree(c,70,347,8,-1);
		tree(c,96,286,6,-1);
	}

	private static void tree(KingdomCanvas c,int x,int z,int h,int lean) {
		if (!c.near(x-6,z-5,x+6,z+5)) return;
		int y=ground(x,z,0);
		if (y<0) return;
		Block leaves=h>6 ? Blocks.YELLOW_POPLAR_LEAVES : Blocks.OAK_LEAVES;
		int b=y+h-2;
		c.box(x,y+1,z,x,b,z,Blocks.OAK_LOG);
		c.box(x+lean,b-1,z,x+lean,b+2,z,Blocks.OAK_LOG);
		c.box(x+lean,b+1,z,x+3*lean,b+1,z,Blocks.OAK_LOG);
		c.box(x,b,z,x-lean,b,z+1,Blocks.OAK_LOG);
		for (int i=-5;i<=5;i++) for (int j=-4;j<=4;j++) {
			int a=i*lean;
			double limb=pool((a+1.3)/3,(j-1.5)/2.7);
			double high=pool((a-1)/3.3,(j+.5)/3.2);
			double tip=pool((a-3)/2.4,(j+1)/2.3);
			if (Math.max(limb,Math.max(high,tip))<=0) continue;
			int top=(int)Math.round(b+1+Math.max(limb,Math.max(high*3.8,tip*2)));
			int low=high>.2 ? b+2 : limb>.36 ? b+1 : b+2;
			c.box(x+i,Math.min(low,top),z+j,x+i,top,z+j,leaves);
			if (a==1 && j==0) c.put(x+i,b+2,z+j,Blocks.OAK_LOG);
			if (j<0 && tip>.2 && high==0 && hash(x+i,z+j)%3==0) c.box(x+i,b,z+j,x+i,b+1,z+j,leaves);
		}
	}
}
