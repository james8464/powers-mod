package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** North gallery pressure doors. A pair of copper lines runs under the keel. */
final class VaultPassage {
	private VaultPassage() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(59,-75,69,-59)) return;
		var p=new KingdomLot(c,64,-59,0);
		var brass=Blocks.CHISELED_COPPER.waxed().exposed();
		var pipe=Blocks.CUT_COPPER.waxed().weathered();
		for (int z=-16;z<=0;z++) {
			boolean arch=z==-16 || z==-11 || z==-5 || z==-1;
			p.box(-2,-9,z,2,-9,z,Blocks.SMOOTH_QUARTZ);
			p.box(-2,-8,z,2,-3,z,Blocks.AIR);
			if (z==0) continue;
			p.put(0,-9,z,arch?brass:Blocks.POLISHED_BLACKSTONE);
			p.box(-3,-2,z,3,-2,z,Blocks.DEEPSLATE_TILES);
			p.put(0,-2,z,arch?Blocks.SEA_LANTERN:pipe);
			for (int side=-1;side<=1;side+=2) {
				int x=3*side;
				p.box(x,-9,z,x,-3,z,Blocks.POLISHED_ANDESITE);
				p.box(x,-7,z,x,-5,z,arch?Blocks.QUARTZ_PILLAR:Blocks.STAINED_GLASS.red());
				p.box(x+side,-7,z,x+side,-5,z,z%3==0?Blocks.SHROOMLIGHT:Blocks.RED_NETHER_BRICKS);
				p.put(side*2,-9,z,Blocks.COPPER_GRATE.waxed().exposed());
				p.put(side*2,-10,z,arch?Blocks.OCHRE_FROGLIGHT:pipe);
				if (!arch) continue;
				p.box(side*2,-8,z,side*2,-4,z,Blocks.DEEPSLATE_BRICKS);
				p.put(side*2,-6,z,brass);
				p.corbel(side,-4,z,Blocks.POLISHED_BLACKSTONE_STAIRS,side<0?Direction.WEST:Direction.EAST);
				p.put(side,-3,z,Blocks.POLISHED_BLACKSTONE);
			}
		}
	}
}
