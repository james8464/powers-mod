package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The first landing is inside the south intake. The lab sits just above bedrock. */
final class StaffDescent {
	private StaffDescent() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(73,-34,123,32)) return;
		if (c.near(73,-10,123,32)) StaffGallery.paint(new KingdomCanvas(0,c.minX-98,c.minZ-11,
				(x,y,z,state)->c.state(x+98,y+14,z+11,state)));
		if (!c.near(95,-34,101,-9)) return;
		for (int z=-34;z<=-9;z++) {
			int y=-16-Math.clamp(z+25,0,10);
			boolean step=z>=-25 && z<=-16;
			for (int x=95;x<=101;x++) {
				int s=Math.abs(x-98);
				if (s==3) {
					if (z<=-30) continue;
					c.box(x,y-1,z,x,y+6,z,Blocks.STONE_BRICKS);
					c.put(x,y+1,z,Blocks.POLISHED_BLACKSTONE);
					if (z%4==0) {
						c.box(x,y+2,z,x,y+4,z,Blocks.OCHRE_FROGLIGHT);
						c.put(x,y+5,z,Blocks.REDSTONE_BLOCK);
					} else c.put(x,y+4,z,Blocks.CONCRETE.red());
					continue;
				}
				c.box(x,y-1,z,x,y,z,Blocks.POLISHED_ANDESITE);
				if (step) c.stair(x,y,z,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				else c.put(x,y,z,s==2?Blocks.POLISHED_BLACKSTONE:s==0?Blocks.CUT_COPPER.waxed().unaffected():Blocks.SMOOTH_QUARTZ);
				c.box(x,y+1,z,x,y+5,z,Blocks.AIR);
				if (z>=-29) c.put(x,y+6,z,s==0?Blocks.OCHRE_FROGLIGHT:Blocks.DEEPSLATE_TILES);
			}
		}
	}
}
