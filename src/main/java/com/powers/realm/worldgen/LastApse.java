package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CANDLE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONECUTTER;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** One window glows through the rock. The two sets of side chapels are
 * still in use by the masons and the keepers of the colours. */
final class LastApse {
	private static final Block RIM=CHISELED_COPPER.waxed().exposed();
	private static final Block LEAD=POLISHED_BLACKSTONE;
	private static final Block LIT=OCHRE_FROGLIGHT;
	private static final Block[] GLASS={STAINED_GLASS.red(),STAINED_GLASS.orange(),STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(),STAINED_GLASS.lightBlue(),STAINED_GLASS.blue(),STAINED_GLASS.purple()};
	private static final int[] SIGNS={-1,1};

	private LastApse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-10,-25,10,-15)) return;
		// A black square and a circular light, with the crown at noon.
		c.box(-8,3,-23,8,19,-23,LEAD);
		for (int x=-8;x<=8;x++) for (int j=-8;j<=8;j++) {
			int y=11+j,r=x*x+j*j,d=Math.max(Math.abs(x),Math.abs(j));
			if (d==8) {
				c.put(x,y,-22,Math.abs(x*j)==64?RIM:POLISHED_BLACKSTONE_BRICKS);
			} else if (r<=54) {
				c.put(x,y,-23,PEARLESCENT_FROGLIGHT);
				c.put(x,y,-22,r>43?SMOOTH_QUARTZ:r<4?PEARLESCENT_FROGLIGHT:STAINED_GLASS.white());
			}
		}
		// The pinwheel turns around a single warm heart. Raised glass sits
		// one course in front of the enamel, with a fine bronze edge.
		int[][] wheel={{0,3},{1,2},{2,2},{2,1},{2,0},{1,0}};
		for (int[] mark:wheel) {
			int x=mark[0],y=mark[1];
			for (int turn=0;turn<4;turn++) {
				c.put(x,11+y,-22,turn%2==0?RIM:STAINED_GLASS.cyan());
				int old=x;
				x=-y;
				y=old;
			}
		}
		c.put(0,11,-21,STAINED_GLASS.yellow());
		int[][] stones={{0,6},{5,4},{6,-1},{3,-5},{-3,-5},{-6,-1},{-5,4}};
		for (int i=0;i<stones.length;i++) {
			int x=stones[i][0],y=11+stones[i][1];
			c.put(x,y,-22,SEA_LANTERN);
			c.put(x,y,-21,GLASS[i]);
			c.put(x,y,-20,GLASS[i]);
			for (int s:SIGNS) {
				c.put(x+s,y,-21,GLASS[i]);
				c.put(x,y+s,-21,GLASS[i]);
			}
		}
		c.box(-3,1,-22,3,1,-21,QUARTZ_BRICKS);
		c.box(-2,2,-22,2,2,-22,CHISELED_QUARTZ_BLOCK);
		c.put(0,2,-22,RIM);
		for (int s:SIGNS) {
			candles(c,2*s,2,-21,s<0?3:1);
			brazier(c,s);
			for (int z:new int[]{-19,-16}) {
				for (int x=3;x<=5;x++) c.stair(s*x,1,z,DARK_OAK_STAIRS,Direction.SOUTH);
				c.put(6*s,1,z,STRIPPED_DARK_OAK_WOOD);
				c.put(6*s,2,z,DARK_OAK_SLAB);
			}
		}
	}

	private static void brazier(KingdomCanvas c,int s) {
		int x=9*s;
		c.put(x,6,-19,CHISELED_TUFF_BRICKS);
		c.put(x,7,-19,RIM);
		c.put(x,8,-19,SHROOMLIGHT);
		c.put(x,9,-19,STAINED_GLASS.orange());
		for (Direction dir:new Direction[]{Direction.EAST,Direction.WEST,Direction.SOUTH}) {
			int a=x+dir.getStepX(),b=-19+dir.getStepZ();
			c.state(a,8,b,DARK_OAK_TRAPDOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,dir)
					.setValue(BlockStateProperties.OPEN,true));
		}
	}

	static void gallery(KingdomCanvas c,int s) {
		for (int centre:new int[]{-9,0,9}) {
			int radius=centre==0?3:2;
			for (int i=-radius;i<=radius;i++) {
				int z=centre+i,h=(centre==0?13:10)-Math.abs(i)*2;
				c.box(24*s,1,z,30*s,h,z,AIR);
				c.box(25*s,0,z,30*s,0,z,Math.abs(i)==radius?POLISHED_TUFF:STONE_BRICKS);
				c.box(24*s,h+1,z,30*s,h+3,z,TUFF_BRICKS);
				c.box(24*s,h,z,25*s,h,z,SMOOTH_SANDSTONE);
				c.put(23*s,h,z,i==0?RIM:CUT_SANDSTONE);
				c.box(31*s,1,z,31*s,h,z,DEEPSLATE_BRICKS);
				if (centre==0) {
					c.box(31*s,4,z,31*s,h-1,z,LIT);
					c.box(30*s,4,z,30*s,h-1,z,GLASS[3+s*i]);
					c.put(30*s,3,z,CHISELED_STONE_BRICKS);
					c.box(30*s,1,z,30*s,2,z,STONE_BRICKS);
				}
			}
			for (int edge:SIGNS) {
				int z=centre+edge*(radius+1);
				c.box(25*s,1,z,30*s,7,z,TUFF_BRICKS);
				c.box(24*s,1,z,24*s,6,z,SMOOTH_SANDSTONE);
				c.put(24*s,7,z,CHISELED_SANDSTONE);
			}
		}
		if (s<0) archive(c);
		else repairs(c);
	}

	private static void archive(KingdomCanvas c) {
		c.box(-30,1,-11,-30,4,-7,BOOKSHELF);
		c.box(-30,5,-11,-30,5,-7,DARK_OAK_SLAB);
		c.box(-30,1,-10,-30,5,-10,STRIPPED_DARK_OAK_WOOD);
		c.put(-30,3,-8,LIT);
		c.box(-27,1,-10,-27,1,-8,DARK_OAK_PLANKS);
		candles(c,-27,2,-10,3);
		c.put(-27,2,-8,FLOWER_POT);
		c.stair(-28,1,-9,DARK_OAK_STAIRS,Direction.WEST);
		c.box(-29,1,-2,-29,1,2,SMOOTH_QUARTZ);
		candles(c,-29,2,-2,1);
		candles(c,-29,2,1,4);
		c.put(-29,2,0,POTTED_POPPY);
		c.box(-30,1,7,-30,2,11,DARK_OAK_PLANKS);
		c.box(-30,3,7,-30,3,11,DARK_OAK_SLAB);
		c.put(-30,3,10,LANTERN);
		c.put(-30,3,8,POTTED_FERN);
		c.put(-28,1,8,LOOM);
		c.put(-27,1,8,WOOL.red());
		c.put(-26,1,8,CARPET.red());
		c.put(-26,1,9,CARPET.red());
	}

	private static void repairs(KingdomCanvas c) {
		c.box(29,1,-11,30,1,-7,CRACKED_STONE_BRICKS);
		c.box(30,2,-10,30,3,-9,ANDESITE);
		c.put(29,2,-10,STONE_BRICK_SLAB);
		c.put(29,2,-7,LANTERN);
		c.put(27,1,-11,GRINDSTONE);
		c.put(26,1,-10,STONECUTTER);
		c.box(28,1,1,29,1,2,STONE_BRICKS);
		c.put(28,2,1,STONE_BRICK_SLAB);
		c.put(29,2,2,CHISELED_STONE_BRICKS);
		c.put(29,3,2,LANTERN);
		c.put(26,1,2,STONE_BRICK_SLAB);
		c.box(30,1,7,30,1,11,SPRUCE_PLANKS);
		c.put(30,2,7,LANTERN);
		c.put(30,2,9,FLOWER_POT);
		c.box(30,1,10,30,3,11,BOOKSHELF);
		c.put(28,1,11,CRAFTING_TABLE);
		c.put(28,1,10,CARTOGRAPHY_TABLE);
		c.put(28,1,9,SPRUCE_SLAB);
	}

	private static void candles(KingdomCanvas c,int x,int y,int z,int n) {
		c.state(x,y,z,CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,n)
				.setValue(BlockStateProperties.LIT,true));
	}
}
