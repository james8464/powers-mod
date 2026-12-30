package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_PINK_TULIP;
import static net.minecraft.world.level.block.Blocks.CHERRY_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.ALLIUM;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHERRY_FENCE;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_SLAB;
import static net.minecraft.world.level.block.Blocks.CHERRY_STAIRS;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CRIMSON_STAIRS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PINK_TULIP;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POTTED_ALLIUM;
import static net.minecraft.world.level.block.Blocks.PURPUR_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CRIMSON_HYPHAE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_PALE_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The rear of the carriage vault holds the works of the flower clock.
 * A service ladder on the hill leads to the narrow cherry gallery. */
final class IrisfallClock {
	private IrisfallClock() {}

	private static final String[] DIAL={
			"  cgggc  ",
			" cwwgwwc ",
			"cwwoowwwc",
			"gwwwowwwg",
			"ggwwXoogg",
			"gwwwwwwwg",
			"cwwwwwwwc",
			" cwwgwwc ",
			"  cgggc  "
	};

	static void paint(KingdomLot p) {
		if (!p.near(-8,-6,8,7)) return;
		p.box(-5,8,-2,5,16,2,TUFF_BRICKS);
		p.box(-4,9,-1,4,15,1,AIR);
		p.box(-4,8,-1,4,8,4,SPRUCE_PLANKS);
		p.box(-6,8,3,6,8,4,DARK_OAK_PLANKS);
		p.box(-4,9,2,4,13,2,STAINED_GLASS.pink());
		p.box(-1,9,2,1,12,2,AIR);
		p.box(-1,13,2,1,14,2,STRIPPED_CHERRY_WOOD);
		for (int s:new int[]{-1,1}) {
			p.box(5*s,8,-2,5*s,16,-2,DARK_OAK_WOOD);
			p.box(5*s,8,2,5*s,16,2,DARK_OAK_WOOD);
			p.box(5*s,10,-1,5*s,14,1,STAINED_GLASS.pink());
			p.box(5*s,13,-1,5*s,13,1,STRIPPED_CHERRY_WOOD);
			p.box(6*s,9,-2,6*s,12,-2,POLISHED_TUFF);
			p.stair(6*s,13,-2,TUFF_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			p.box(2*s,9,2,2*s,15,2,STRIPPED_DARK_OAK_WOOD);
			p.box(5*s,11,3,5*s,12,3,DARK_OAK_FENCE);
			p.corbel(5*s,11,3,DARK_OAK_STAIRS,Direction.NORTH);
			p.box(4*s,8,3,5*s,8,4,DARK_OAK_WOOD);
			p.hanging(4*s,12,3);
			p.box(s,11,-1,s,15,-1,IRON_CHAIN);
			p.put(s,s<0?11:10,-1,CUT_COPPER.waxed().exposed());
			p.put(s,s<0?10:9,-1,CHISELED_COPPER.waxed().unaffected());
			p.put(s*4,9,-1,s<0 ? CARTOGRAPHY_TABLE : BOOKSHELF);
			p.put(4*s,9,0,CHERRY_PLANKS);
			p.put(4*s,10,0,s<0 ? POTTED_ALLIUM : LANTERN);
			for (int i=1;i<=5;i++) {
				p.across(i*s,9,4,CHERRY_FENCE);
				p.put(i*s,13,3,STRIPPED_DARK_OAK_WOOD);
				p.stair(i*s,13,4,PURPUR_STAIRS,Direction.NORTH);
			}
			p.box(5*s,14,-3,5*s,15,-3,CHERRY_FENCE);
			p.box(5*s,8,-3,5*s,10,-3,AZALEA_LEAVES);
			p.put(5*s,9,-4,FLOWERING_AZALEA_LEAVES);
			p.put(5*s,8,-4,AZALEA_LEAVES);
			p.box(6*s,8,-2,7*s,8,1,MOSS_BLOCK);
			p.put(6*s,9,-1,ALLIUM);
			p.put(7*s,9,0,PINK_TULIP);
			p.put(6*s,9,1,FLOWERING_AZALEA);
			p.put(7*s,9,1,FLOWERING_AZALEA_LEAVES);
		}
		p.put(0,13,3,DARK_OAK_WOOD);
		p.stair(0,13,4,PURPUR_STAIRS,Direction.NORTH);
		p.across(0,9,4,CHERRY_FENCE);
		p.box(6,0,4,6,8,4,STRIPPED_DARK_OAK_WOOD);
		p.box(6,9,4,6,12,4,AIR);
		p.box(6,1,5,7,11,6,AIR);
		p.box(6,1,5,7,3,7,AIR);
		p.box(6,-1,5,7,0,6,TUFF_BRICKS);
		p.box(6,0,7,7,0,7,MOSS_BLOCK);
		p.box(5,0,5,5,2,6,AZALEA_LEAVES);
		p.put(5,3,5,FLOWERING_AZALEA_LEAVES);
		for (int y=1;y<=8;y++)
			p.c.state(14,y,24,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		p.box(6,9,3,6,10,3,AIR);
		p.box(-4,10,-2,4,10,-2,STRIPPED_DARK_OAK_WOOD);
		p.put(0,12,-2,CHISELED_COPPER.waxed().exposed());
		p.put(0,12,-1,CHISELED_TUFF_BRICKS);
		p.box(-3,9,1,-2,9,1,DARK_OAK_PLANKS);
		p.put(-3,10,1,POTTED_FERN);
		p.put(-2,10,1,LANTERN);
		p.box(3,9,1,4,9,1,BOOKSHELF);
		p.put(3,10,1,POTTED_PINK_TULIP);
		p.put(0,14,0,IRON_CHAIN);
		p.put(0,15,0,IRON_CHAIN);
		p.hanging(0,13,0);
		roof(p);
		dial(p);
	}

	private static void dial(KingdomLot p) {
		for (int row=0;row<DIAL.length;row++) for (int x=-4;x<=4;x++) {
			var tile=switch (DIAL[row].charAt(x+4)) {
				case 'c' -> CUT_COPPER.waxed().exposed();
				case 'w' -> STRIPPED_PALE_OAK_WOOD;
				case 'o' -> DARK_OAK_WOOD;
				case 'g' -> CHISELED_COPPER.waxed().unaffected();
				case 'X' -> PEARLESCENT_FROGLIGHT;
				default -> null;
			};
			if (tile!=null) p.put(x,16-row,-3,tile);
		}
	}

	private static void roof(KingdomLot p) {
		for (int x=-6;x<=6;x++) {
			int high=18+Math.min(3,(6-Math.abs(x))/2);
			p.box(x,16,-3,x,high-1,3,Math.abs(x)==6?DARK_OAK_WOOD:STRIPPED_CHERRY_WOOD);
			for (int z=-3;z<=3;z++) {
				if (x==0) p.put(0,high,z,STRIPPED_CRIMSON_HYPHAE);
				else p.stair(x,high,z,Math.abs(z)==3?CRIMSON_STAIRS:PURPUR_STAIRS,x<0?Direction.EAST:Direction.WEST);
			}
			p.stair(x,17,-4,CHERRY_STAIRS,Direction.SOUTH);
			p.stair(x,17,4,CHERRY_STAIRS,Direction.NORTH);
		}
		for (int s:new int[]{-1,1}) {
			var face=p.at(0,0,s<0?2:0);
			face.box(-6,17,3,6,17,3,STRIPPED_DARK_OAK_WOOD);
			face.box(-2,18,3,2,18,3,STRIPPED_CRIMSON_HYPHAE);
			face.put(0,18,3,PEARLESCENT_FROGLIGHT);
			face.shutter(0,18,4,CHERRY_TRAPDOOR);
			face.put(0,19,3,DARK_OAK_WOOD);
			face.put(0,20,3,CHISELED_COPPER.waxed().unaffected());
			for (int x:new int[]{-1,1}) {
				face.put(3*x,17,4,STRIPPED_CRIMSON_HYPHAE);
				face.put(5*x,16,4,DARK_OAK_WOOD);
				face.put(5*x,17,4,CHISELED_COPPER.waxed().exposed());
				face.corbel(6*x,16,4,DARK_OAK_STAIRS,x<0?Direction.EAST:Direction.WEST);
				face.hanging(5*x,15,4);
				face.stair(2*x,18,4,CRIMSON_STAIRS,x<0?Direction.EAST:Direction.WEST);
				face.stair(x,19,4,CRIMSON_STAIRS,x<0?Direction.EAST:Direction.WEST);
			}
		}
		p.box(-4,15,3,4,15,3,STRIPPED_DARK_OAK_WOOD);
		p.box(-1,14,3,1,14,3,STAINED_GLASS.pink());
		p.put(0,14,2,PEARLESCENT_FROGLIGHT);
		for (int i:new int[]{-1,1}) {
			p.put(4*i,14,3,STRIPPED_DARK_OAK_WOOD);
			p.put(4*i,14,2,STRIPPED_CHERRY_WOOD);
			p.box(3*i,14,2,3*i,14,3,STRIPPED_CHERRY_WOOD);
			p.put(2*i,11,4,CHERRY_FENCE);
			p.corbel(2*i,12,4,DARK_OAK_STAIRS,Direction.NORTH);
			p.put(2*i,10,4,FLOWERING_AZALEA_LEAVES);
			p.put(3*i,10,4,AZALEA_LEAVES);
			p.put(4*i,9,4,STRIPPED_CHERRY_WOOD);
			p.put(4*i,10,4,POTTED_PINK_TULIP);
		}
		p.box(0,22,0,0,24,0,DARK_OAK_FENCE);
		p.put(0,23,0,PEARLESCENT_FROGLIGHT);
		p.put(0,25,0,CHERRY_SLAB);
		p.put(1,24,0,WOOL.pink());
		p.put(2,24,0,WOOL.magenta());
		p.put(2,23,0,WOOL.pink());
	}
}
