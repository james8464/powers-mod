package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Follow the scanner's return lead through the machinery that keeps the ward under pressure. */
final class WardDescent {
	private static final Block RIB=Blocks.POLISHED_BLACKSTONE, LINER=Blocks.DEEPSLATE_TILES;
	private static final Block COLLAR=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block VERDIGRIS=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block MESH=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block RED=Blocks.STAINED_GLASS.red();
	private static final int[] SIDES={-1,1};

	private WardDescent() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(5,-56,42,-33)) return;
		if (c.near(5,-47,12,-39)) vestibule(c);
		if (c.near(19,-56,35,-33)) shaft(c);
		if (c.near(12,-47,42,-41)) flight(c);
	}

	private static void vestibule(KingdomCanvas c) {
		// A single operable panel among the grilles. Leave both scanner contacts in place.
		c.box(5,15,-42,7,16,-42,Blocks.AIR);
		var door=Blocks.COPPER_DOOR.waxed().exposed().defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
		c.state(6,15,-42,door);
		c.state(6,16,-42,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));

		c.box(8,13,-47,11,20,-39,RIB);
		c.box(8,14,-46,11,14,-40,Blocks.IRON_BLOCK);
		c.box(8,15,-46,11,19,-40,Blocks.AIR);
		c.box(8,14,-42,10,14,-42,MESH);
		c.box(10,14,-44,10,14,-43,MESH);
		c.put(10,13,-42,Blocks.SEA_LANTERN);
		c.put(11,14,-44,COLLAR);
		c.box(8,15,-46,8,19,-45,Blocks.QUARTZ_PILLAR);
		c.box(9,15,-46,11,15,-46,RIB);
		c.box(9,16,-46,11,17,-46,RED);
		c.put(10,16,-47,Blocks.OCHRE_FROGLIGHT);
		c.box(9,18,-46,11,18,-46,BRASS);
		c.box(8,19,-43,11,19,-43,MESH);
		c.box(9,20,-43,10,20,-43,Blocks.SEA_LANTERN);

		// Dial below a ceramic bushing, with a glass indicator to its left.
		c.box(8,15,-40,10,15,-40,Blocks.POLISHED_DEEPSLATE);
		c.put(9,16,-40,Blocks.DAYLIGHT_DETECTOR);
		c.put(10,16,-40,RED);
		c.put(10,16,-39,Blocks.SEA_LANTERN);
		c.put(11,15,-40,Blocks.LODESTONE);
		c.box(11,17,-40,11,19,-40,Blocks.QUARTZ_PILLAR);
		c.put(11,17,-40,COLLAR);
		c.box(12,14,-41,12,20,-39,RIB);
		c.box(12,14,-42,12,19,-42,Blocks.POLISHED_DEEPSLATE);
	}

	private static void flight(KingdomCanvas c) {
		for (int x=Math.max(12,c.minX);x<=Math.min(42,c.minX+15);x++) {
			int y=26-x;
			boolean bridge=x>=20 && x<=34;
			boolean hoop=x==12 || x==18 || x==19 || x==35 || x==36 || x==42;
			c.box(x,y-2,-46,x,y-1,-42,RIB);
			c.box(x,y+1,-45,x,y+4,-43,Blocks.AIR);
			if (!bridge) {
				c.box(x,y+5,-46,x,y+6,-42,hoop?RIB:LINER);
				c.put(x,y+5,-44,hoop?Blocks.SEA_LANTERN:MESH);
			}
			for (int side:SIDES) {
				int z=-44+side*2;
				if (bridge) {
					c.box(x,y,z,x,y+1,z,RIB);
					c.put(x,y+2,z,Blocks.GLASS);
					if (x==21 || x==27 || x==33) {
						c.box(x,y+3,z,x,16,z,Blocks.IRON_CHAIN);
						c.put(x,y+2,z,COLLAR);
						c.put(x,y+1,z,Blocks.OCHRE_FROGLIGHT);
					}
				} else {
					c.box(x,y,z,x,y+5,z,hoop?RIB:Blocks.SMOOTH_QUARTZ);
					c.put(x,y+1,z,hoop?COLLAR:BRASS);
					c.put(x,y+3,z,hoop?Blocks.CHISELED_POLISHED_BLACKSTONE:RED);
				}
			}
			if (x==42) c.box(x,y,-45,x,y,-43,Blocks.IRON_BLOCK);
			else for (int z=-45;z<=-43;z++)
				c.stair(x,y,z,z==-44?Blocks.QUARTZ_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS,Direction.WEST);
		}
	}

	private static void shaft(KingdomCanvas c) {
		c.box(19,-21,-56,35,-21,-33,LINER);
		c.box(19,17,-56,35,17,-33,LINER);
		c.box(19,-20,-56,19,16,-33,LINER);
		c.box(35,-20,-56,35,16,-33,LINER);
		c.box(20,-20,-56,34,16,-56,Blocks.DEEPSLATE_BRICKS);
		c.box(20,-20,-33,34,16,-33,Blocks.DEEPSLATE_BRICKS);
		c.box(20,-20,-55,34,16,-34,Blocks.AIR);
		for (int x:new int[]{21,27,33}) {
			c.box(x,15,-55,x,16,-34,RIB);
			c.box(x,-20,-55,x,-20,-34,VERDIGRIS);
			for (int z:new int[]{-55,-34}) {
				c.box(x,-19,z,x,14,z,Blocks.POLISHED_BASALT);
				for (int y:new int[]{-18,-8,2,12}) {
					c.box(x-1,y,z,x+1,y,z,BRASS);
					c.put(x,y,z,Blocks.SEA_LANTERN);
				}
			}
		}
		// North side. Two weights hang at opposite ends of the stroke in their guide rails.
		for (int x:new int[]{24,30}) {
			int bottom=x==24?-5:-14;
			for (int s:SIDES) {
				c.box(x+2*s,-20,-52,x+2*s,14,-52,Blocks.IRON_BLOCK);
				c.box(x+s,bottom+9,-52,x+s,16,-52,Blocks.IRON_CHAIN);
				c.put(x+s,15,-52,COLLAR);
			}
			c.box(x-1,bottom,-53,x+1,bottom+8,-51,RIB);
			for (int y:new int[]{bottom,bottom+4,bottom+8}) {
				c.box(x-1,y,-53,x+1,y,-51,BRASS);
				c.put(x,y,-51,COLLAR);
			}
			c.box(x,bottom+1,-51,x,bottom+3,-51,Blocks.QUARTZ_PILLAR);
			c.put(x,bottom+6,-51,Blocks.OCHRE_FROGLIGHT);
			c.box(x-1,-20,-53,x+1,-20,-51,Blocks.SEA_LANTERN);
			c.box(x-1,-19,-53,x+1,-19,-51,MESH);
		}
		// South side. A common header feeds three unequal columns of red glass.
		c.box(20,11,-38,34,12,-37,BRASS);
		for (int x:new int[]{22,26,31}) {
			c.box(x-1,-20,-39,x+1,10,-37,RED);
			c.box(x,-19,-38,x,10,-38,Blocks.SMOOTH_QUARTZ);
			c.box(x,-19,-38,x,23-x,-38,Blocks.SHROOMLIGHT);
			for (int y:new int[]{-19,-18,23-x,9,10}) {
				c.box(x-1,y,-39,x+1,y,-37,y<0?VERDIGRIS:BRASS);
				c.put(x,y,-39,COLLAR);
			}
		}
	}
}
