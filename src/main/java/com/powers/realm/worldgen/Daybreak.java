package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Two landmarks on the north approaches. The frames use east, up and south in blocks. */
final class Daybreak {
	private Daybreak() {}

	static void paint(RealmLandscape l) {
		if (l.minX > 141 || l.minX + 15 < -125 || l.minZ > -41 || l.minZ + 15 < -210) return;
		if (l.realm == RealmAtlas.LIGHT) {
			new Sunbird(local(l, -110, 2)).build();
		} else if (l.realm == RealmAtlas.BETWEEN) {
			new MoonGarden(local(l, -108, 4)).build();
		}
	}

	private static KingdomCanvas local(RealmLandscape l, int z0, int style) {
		return new KingdomCanvas(style, l.minX-8, l.minZ-z0,
				(x,y,z,state) -> l.state(x+8, RealmLandscape.FLOOR+y, z+z0, state));
	}

	/** Short carved forms. The cross sections are clipped before walking the vertical span. */
	static void oval(KingdomCanvas c, int a, int b, int d, int w, int h, int depth, Block block) {
		if (!c.near(a-w,d-depth,a+w,d+depth)) return;
		for (int x = Math.max(a-w,c.minX); x <= Math.min(a+w,c.minX+15); x++) {
			double f = 1 - (double)(x-a)*(x-a)/(w*w);
			for (int z = Math.max(d-depth,c.minZ); z <= Math.min(d+depth,c.minZ+15); z++) {
				double y2 = f - (double)(z-d)*(z-d)/(depth*depth);
				if (y2 < 0) continue;
				int y = (int)Math.round(h*Math.sqrt(y2));
				c.box(x,b-y,z,x,b+y,z,block);
			}
		}
	}

	static void lantern(KingdomCanvas c,int x,int y,int z,int drop,Block shade) {
		if (!c.near(x-2,z-2,x+2,z+2)) return;
		var band = Blocks.CUT_COPPER.waxed().exposed();
		c.box(x,y+4,z,x,y+drop,z,Blocks.IRON_CHAIN);
		c.box(x-1,y-2,z-1,x+1,y+2,z+1,shade);
		for (int i : new int[]{-1,1}) {
			c.box(x-1,y+3*i,z-1,x+1,y+3*i,z+1,band);
			c.box(x,y-2,z+i,x,y+2,z+i,Blocks.OCHRE_FROGLIGHT);
			c.box(x+i,y-2,z,x+i,y+2,z,Blocks.OCHRE_FROGLIGHT);
		}
		c.put(x,y-4,z,Blocks.GOLD_BLOCK);
		c.put(x,y-5,z,Blocks.LANTERN);
	}
}
