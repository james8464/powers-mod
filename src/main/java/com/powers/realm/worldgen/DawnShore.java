package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Two landscapes on opposite sides of the hour. */
public final class DawnShore {
	public static final BlockPos ARCH=new BlockPos(-10232,84,-3064);
	public static final BlockPos GROVE=ARCH.south(12);
	public static final BlockPos LANDING=GROVE.west(1024);
	public static final BlockPos SEED=LANDING.north(24);
	private static final int EDGE=166;

	private DawnShore() {}

	static boolean inside(int x,int z) {
		return around(ARCH,x,z) || around(LANDING,x,z);
	}

	private static boolean around(BlockPos p,int x,int z) {
		return Math.abs(p.getX()-x)<EDGE+16 && Math.abs(p.getZ()-z)<EDGE+16;
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN || !inside(land.minX,land.minZ)) return false;
		boolean grove=around(ARCH,land.minX,land.minZ);
		var centre=grove?ARCH:LANDING;
		int ox=centre.getX(),oz=centre.getZ(),a=land.minX-ox,b=land.minZ-oz;
		if (Math.hypot(Math.clamp(0,a,a+15),Math.clamp(0,b,b+15))>=EDGE) return false;
		var c=new KingdomCanvas(2,a,b,(x,y,z,s)->land.state(ox+x,84+y,oz+z,s));
		boolean outer=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			double rad=Math.hypot(x,z);
			if (rad>=EDGE) {
				outer|=land.naturalColumn(ox+x,oz+z);
				continue;
			}
			int y=grove?groveHeight(x,z):DawnMeadow.height(x,z);
			if (rad>109) y+=(int)Math.round(ease((rad-109)/(EDGE-109))*(land.height(ox+x,oz+z)-84-y));
			c.put(x,-83,z,Blocks.BEDROCK);
			c.box(x,-82,z,x,y-4,z,Blocks.STONE);
			c.box(x,y-3,z,x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			if (!grove && rad<139) DawnMeadow.bloom(c,x,y+1,z);
		}
		if (outer) RealmWilds.plant(land);
		if (grove) {
			HourCanopy.paint(c);
			HourGrove.paint(c);
		} else {
			DawnMeadow.trees(c);
			c.put(0,0,0,Blocks.LODESTONE);
			c.put(0,0,-24,Blocks.SEA_LANTERN);
		}
		return true;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	static int groveHeight(int x,int z) {
		double r=Math.hypot(x,z);
		double ridge=Math.max(0,43-Math.hypot(x+51,(z+79)*1.38));
		double rise=6*noise(x,z,19)+2*noise(x,z,5)+ridge+6*ease((r-31)/45);
		return (int)Math.round(rise*ease((r-20)/23));
	}
}
