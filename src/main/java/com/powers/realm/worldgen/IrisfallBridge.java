package com.powers.realm.worldgen;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_FENCE;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_SLAB;
import static net.minecraft.world.level.block.Blocks.CHERRY_STAIRS;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CRIMSON_HYPHAE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_PALE_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** The promise carried home. Petals in end grain and pink heartwood point
 * through the gate. The darker boards follow cart tracks between the nails. */
final class IrisfallBridge {
	private static final String[] INLAY={
			"...dwd...",
			"..dwgwd..",
			".dwpppwd.",
			"dwprrrpwd",
			"wpprrrppw",
			"wprrprrpw",
			"dwpwxwpwd",
			".dwd.dwd.",
			"..d...d.."
	};

	private IrisfallBridge() {}

	static void paint(KingdomLot p) {
		// Recessed braces leave the top of the parapet and all traffic clear.
		for (int s:new int[]{-1,1}) {
			for (int z=241;z<=276;z++) {
				p.put(s*4,0,z,STRIPPED_DARK_OAK_WOOD);
				p.put(s*3,0,z,STRIPPED_SPRUCE_WOOD);
				if (z%3==0) p.put(s*4,0,z,CHISELED_COPPER.waxed().exposed());
				if (z==244 || z==248 || z==268 || z==272) {
					p.box(0,0,z,s*4,0,z,DARK_OAK_WOOD);
					p.put(s*3,0,z,CHERRY_PLANKS);
					p.put(s*4,0,z,CHISELED_COPPER.waxed().unaffected());
				}
			}
			for (int z:new int[]{244,258,272}) {
				int outer=z==258 ? 10 : 7;
				var arch=p.at(outer*s,z,s>0 ? 3 : 1);
				arch.box(-1,-8,0,1,-3,0,POLISHED_BLACKSTONE_BRICKS);
				arch.box(-1,-2,0,1,-1,0,DEEPSLATE_BRICKS);
				arch.box(-1,0,0,1,0,0,CHISELED_POLISHED_BLACKSTONE);
				arch.box(0,1,0,0,2,0,STRIPPED_DARK_OAK_WOOD);
				arch.put(0,3,0,STRIPPED_CHERRY_WOOD);
				arch.put(0,4,0,DARK_OAK_FENCE);
				arch.put(0,-2,0,CHISELED_COPPER.waxed().exposed());
				arch.put(0,-1,1,FLOWERING_AZALEA_LEAVES);
				arch.put(0,-2,1,AZALEA_LEAVES);
				for (int i:new int[]{-1,1}) {
					arch.stair(i,1,0,POLISHED_BLACKSTONE_BRICK_STAIRS,i<0 ? EAST : WEST);
					arch.corbel(i,-1,1,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
					arch.put(i,2,0,CHERRY_FENCE);
					arch.corbel(i,3,0,CHERRY_STAIRS,i<0 ? EAST : WEST);
				}
				if (z==258) {
					arch.box(-2,-4,-2,-2,-1,-1,DEEPSLATE_TILES);
					arch.box(2,-4,-2,2,-1,-1,DEEPSLATE_TILES);
					arch.box(-1,4,-1,1,4,-1,DARK_OAK_WOOD);
					arch.put(0,4,-2,STRIPPED_CHERRY_WOOD);
					arch.put(0,4,-3,DARK_OAK_WOOD);
					arch.hanging(0,3,-3);
					for (int sign:new int[]{-1,1}) arch.put(sign,5,-1,CHERRY_SLAB);
				}
			}
		}
		for (int z=0;z<INLAY.length;z++) for (int x=-4;x<=4;x++) {
			var block=switch (INLAY[z].charAt(x+4)) {
				case 'p' -> STRIPPED_CHERRY_WOOD;
				case 'r' -> STRIPPED_CRIMSON_HYPHAE;
				case 'w' -> STRIPPED_PALE_OAK_WOOD;
				case 'g' -> PEARLESCENT_FROGLIGHT;
				case 'd' -> DARK_OAK_WOOD;
				case 'x' -> CHISELED_COPPER.waxed().unaffected();
				default -> null;
			};
			if (block!=null) p.put(x,0,z+254,block);
		}
		for (int z:new int[]{245,271}) {
			p.put(0,0,z,CHISELED_COPPER.waxed().unaffected());
			p.put(0,0,z+(z<258?1:-1),CHERRY_PLANKS);
		}
	}
}
