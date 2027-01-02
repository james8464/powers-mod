package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A single length of iron carried by two mountain clevises. Every other
 * link lies on its side, so each nose passes through the next opening. */
final class LastChain {
	private static final int Z=104;
	private static final Block IRON=Blocks.CONCRETE.black();
	private static final Block EDGE=Blocks.POLISHED_BLACKSTONE;
	private static final Block MASONRY=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed();

	// Cross section from the centre out. Two closed hoops overlap four
	// columns, with the inner bevels left clear of the crossing bar.
	private static final String[] LINK={
			"XX         XX",
			"XX         XX",
			" XX       XX ",
			"  XX     XX  ",
			"   XXXXXXX   ",
			"    XXXXX    "
	};

	private LastChain() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-54,Z-7,54,Z+7)) return;
		for (int s:new int[]{-1,1}) if (c.near(s<0?-54:40,Z-7,s<0?-40:54,Z+7))
			anchor(c,s);
		for (int i=-5;i<=5;i++) {
			int centre=i*9;
			if (!c.near(centre-6,Z-5,centre+6,Z+5)) continue;
			for (int u=-6;u<=6;u++) {
				int x=centre+u;
				// Sweep across the step too, keeping bevels face-connected on steep links.
				int y=height(x),low=height(Math.abs(x)-1);
				for (int v=-5;v<=5;v++) {
					if (LINK[Math.abs(v)].charAt(u+6)==' ') continue;
					var ore=Math.abs(v)==5 || Math.abs(u)==6?EDGE:IRON;
					if ((i&1)==0) c.box(x,low+v,Z-1,x,y+v,Z,ore);
					else c.box(x,Math.min(y-1,low),Z+v,x,y,Z+v,ore);
				}
			}
		}
	}

	private static int height(int x) {
		return (int)Math.round(32+45*(Math.cosh(x/45.)-1));
	}

	private static void anchor(KingdomCanvas c,int s) {
		// A stepped socket cut into the ridge, wide enough to see through
		// the terminal link from below. The bronze bolt is vertical.
		c.box(s*43,46,Z-5,s*53,51,Z+5,MASONRY);
		c.box(s*44,51,Z-5,s*53,51,Z+5,EDGE);
		c.box(s*42,52,Z-5,s*51,65,Z+5,Blocks.AIR);
		c.box(s*52,50,Z-6,s*53,66,Z+6,MASONRY);
		c.box(s*44,52,Z-1,s*46,62,Z+1,BRONZE);
		c.box(s*43,52,Z-2,s*47,52,Z+2,EDGE);
		c.box(s*43,61,Z-2,s*47,62,Z+2,EDGE);
		c.box(s*43,63,Z-2,s*47,63,Z+2,BRONZE);
		c.box(s*44,64,Z-1,s*46,64,Z+1,SEAL);
		for (int side:new int[]{-1,1}) {
			int z=Z+side*6;
			c.box(s*42,42,z,s*53,54,z,MASONRY);
			c.box(s*43,53,z,s*53,54,z,EDGE);
			c.box(s*48,48,z,s*53,65,z,EDGE);
			c.box(s*49,53,z,s*51,64,z,BRONZE);
			c.box(s*47,59,z,s*53,61,z,BRONZE);
			c.box(s*47,59,z+side,s*49,61,z+side,EDGE);
			c.put(s*48,60,z+side,SEAL);
			c.box(s*42,48,z,s*44,53,z,BRONZE);
			c.put(s*42,51,z,SEAL);
			c.box(s*42,41,z,s*45,42,z,EDGE);
		}
	}
}
