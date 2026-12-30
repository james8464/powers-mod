package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Spoil banks abut the switch yard. In the east a pair of wet hollows has eaten through the limestone. */
final class RefugeBanks {
	private RefugeBanks() {}

	private record Ridge(int x,int z,int length,int width,int h,double angle) {
		double grade(int a,int b) {
			double along=(a-x)*Math.cos(angle)+(b-z)*Math.sin(angle);
			double across=(b-z)*Math.cos(angle)-(a-x)*Math.sin(angle);
			return h*(1-Math.hypot(along/length,across/width));
		}
	}

	private static final Ridge[] RIDGES={
			new Ridge(-85,-41,24,13,14,.87),new Ridge(-71,-57,28,10,9,-.92),
			new Ridge(-39,-80,25,12,12,-.34),new Ridge(-47,-61,14,8,6,.79),
			new Ridge(28,-89,32,15,13,-.22),new Ridge(49,-69,31,14,9,.48),
			new Ridge(88,-41,29,9,17,1.12),new Ridge(91,36,25,14,7,-.60),
			new Ridge(51,77,34,13,13,-.41),new Ridge(41,61,14,7,6,.24),
			new Ridge(-37,88,31,16,11,.08),new Ridge(-60,63,25,10,9,.51),
			new Ridge(-81,44,26,17,14,-.68),new Ridge(-75,34,22,8,5,-.35)
	};

	static void paint(KingdomCanvas c,int x,int z,double r) {
		if (r<61 || r>106) return;
		int a=Math.abs(x),b=Math.abs(z);
		double grit=noise(x+4,z-17,4),fold=noise(x-6,z,10);
		double inside=r-66+fold*2;
		// A continuous walking circuit joins the old shoulder paths behind the portals.
		if (inside<1 && Math.max(a,b)<62 && Math.min(a,b)<32) return;
		double open=Math.min(inside,Math.min(Math.max(a-29,b-87),Math.max(b-29,a-88)));
		int seed=hash(x+110,z-700);
		if (inside>=-3.6 && inside<=.65 && Math.min(a,b)>=30) {
			if (inside>=-2.6 && inside<=-.44 || seed%4==0) {
				c.put(x,0,z,inside>-.5 || inside< -2.5?Blocks.COARSE_DIRT:grit>.2?Blocks.GRAVEL
						:seed%7==0?Blocks.COBBLESTONE:Blocks.PACKED_MUD);
			}
			return;
		}
		if (open<=0) return;
		double slip=(r-86)*.46;
		for (Ridge ridge:RIDGES) slip=Math.max(slip,ridge.grade(x,z));
		int h=Math.max(0,(int)Math.floor(Math.min(open*.93,slip+2.4*fold+grit*1.8+.65)));
		boolean rock=h>=4 || h>=2 && fold<-.34;
		if (!rock && h<=1 && hollow(x,z,grit)) {
			c.put(x,-2,z,Blocks.TUFF);
			c.put(x,-1,z,grit<-.35?Blocks.CLAY:Blocks.GRAVEL);
			c.put(x,0,z,Blocks.WATER);
			if (seed%6==0) c.put(x,1,z,Blocks.LILY_PAD);
			return;
		}
		if (h>0) {
			c.box(x,0,z,x,h-1,z,h>=4?Blocks.TUFF:Blocks.DIRT);
			if (rock) c.put(x,h-1,z,grit<-.18?Blocks.ANDESITE:Blocks.STONE);
		}
		if (rock) c.put(x,h,z,grit>.2?Blocks.STONE:grit>-.2?Blocks.ANDESITE:Blocks.TUFF);
		else if (fold>.1 || h>0) c.put(x,h,z,fold>.32?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		else if (grit<-.21 && x<0) c.put(x,h,z,seed%5==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
		if (rock && seed%13==3) c.put(x,h+1,z,grit>.3?Blocks.STONE_SLAB:Blocks.TUFF_SLAB);
		if (rock || h==0 && fold<=.1 && grit<-.21 && x<0) return;
		if (fold>.21 && seed%4==0) {
			c.put(x,h+1,z,seed%5==1?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			if (seed%13==0) c.put(x,h+2,z,Blocks.FLOWERING_AZALEA_LEAVES);
		} else if (seed%8==0) c.put(x,h+1,z,grit>.3?Blocks.FERN:Blocks.SHORT_GRASS);
		else if (seed%23==1) c.put(x,h+1,z,x<0?Blocks.POPPY:Blocks.OXEYE_DAISY);
	}

	private static boolean hollow(int x,int z,double grit) {
		return x>0 && (Math.hypot((x-62)*.77,z-41)<6+grit*2 || Math.hypot(x-49,(z+57)*.72)<5+grit*2);
	}
}
