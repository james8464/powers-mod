package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A refuge lit through one shaft. It shares the ferry masonry, not the village above. */
public final class BuriedHub {
	public static final BlockPos CENTRE=new BlockPos(-8280,FLOOR,-3064);
	public static final BlockPos LANDING=CENTRE.above(3);
	private static final int EDGE=222;

	private BuriedHub() {}

	static boolean woodland(int x,int z) {
		int i=x-CENTRE.getX(),j=z-CENTRE.getZ(),r=EDGE+16;
		return Math.abs(i)<r && Math.abs(j)<r && i*i+j*j<r*r;
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int ox=CENTRE.getX(),oz=CENTRE.getZ(),a=land.minX-ox,b=land.minZ-oz;
		if (a>=EDGE || a+15<=-EDGE || b>=EDGE || b+15<=-EDGE) return false;
		int u=Math.clamp(0,a,a+15),v=Math.clamp(0,b,b+15);
		if (u*u+v*v>=EDGE*EDGE) return false;
		var c=new KingdomCanvas(2,a,b,(x,y,z,s)->land.state(ox+x,FLOOR+y,oz+z,s));
		boolean wild=false;
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			double r=Math.hypot(x,z);
			if (r>=EDGE) {
				wild|=land.naturalColumn(ox+x,oz+z);
				continue;
			}
			int h=0;
			if (r>131) {
				double t=(r-131)/(EDGE-131),grade=t*t*(3-2*t);
				double ridge=12*noise(x,z,31)+6*noise(z,x,11)+2*noise(x,z,5);
				h=(int)Math.round(grade*(land.height(ox+x,oz+z)-FLOOR)+4*t*(1-t)*ridge);
			}
			c.put(x,-63,z,Blocks.BEDROCK);
			c.box(x,-62,z,x,h-4,z,Blocks.STONE);
			c.box(x,h-3,z,x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,Blocks.GRASS_BLOCK);
			RefugeBanks.paint(c,x,z,r);
		}
		if (wild) RealmWilds.plant(land);
		BuriedVault.paint(c);
		BuriedJewels.paint(c);
		PrismCourt.refuge(c.finished());
		RefugeTable.paint(c);
		RefugeRail.paint(c);
		RefugeInfirmary.paint(c);
		RefugeGreen.paint(c);
		if (c.near(-4,-4,4,4)) beacon(c);
		return true;
	}

	private static void beacon(KingdomCanvas c) {
		c.box(-1,11,-1,1,11,1,Blocks.IRON_BLOCK);
		c.put(0,12,0,Blocks.BEACON);
		c.put(0,13,0,Blocks.STAINED_GLASS.yellow());
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			if (Math.max(Math.abs(x),Math.abs(z))!=2) continue;
			c.put(x,10,z,Blocks.QUARTZ_PILLAR);
			c.put(x,11,z,Blocks.QUARTZ_BRICKS);
			if (x*z==0) c.put(x,12,z,Blocks.SEA_LANTERN);
			else if (Math.abs(x*z)==4) {
				c.put(x,12,z,Blocks.CHISELED_QUARTZ_BLOCK);
				c.put(x,13,z,Blocks.QUARTZ_SLAB);
			}
		}
	}
}
