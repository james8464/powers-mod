package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CAMPFIRE;
import static net.minecraft.world.level.block.Blocks.CANDLE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DECORATED_POT;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_WARPED_HYPHAE;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The boatwright's rooms. Keep the window seat low and the way to the stair clear. */
final class WickInterior {
	private static final Block FRAME=STRIPPED_DARK_OAK_WOOD;
	private static final int[] SIDES={-1,1};

	private WickInterior() {}

	static void paint(KingdomCanvas c) {
		var room=new KingdomLot(c,0,0,0);
		if (c.near(-5,-7,1,-6)) bookcase(c,room);
		if (c.near(-5,-3,-2,3)) chartRoom(c,room);
		if (c.near(-9,-3,-9,3)) tapestry(c);
		if (c.near(-7,6,-2,7)) windowSeat(c,room);
		if (c.near(3,-7,7,-6)) hearth(c,room);
		if (c.near(4,-3,8,3)) table(c,room);
	}

	private static void bookcase(KingdomCanvas c,KingdomLot room) {
		c.box(-5,1,-7,1,8,-7,FRAME);
		c.box(-4,2,-7,0,7,-7,BOOKSHELF);
		// Empty pigeonholes interrupt the rows of bound charts. Keep the ladder stile solid.
		room.workstation(-3,3,-7,CHISELED_BOOKSHELF);
		room.workstation(-1,6,-7,CHISELED_BOOKSHELF);
		room.workstation(0,6,-7,CHISELED_BOOKSHELF);
		for (int x:new int[]{-3,0}) room.workstation(x,1,-7,BARREL);
		c.box(-3,4,-7,-1,4,-7,SPRUCE_PLANKS);
		c.put(-3,5,-7,POTTED_FERN);
		c.put(-2,5,-7,GLAZED_TERRACOTTA.white());
		c.put(-1,5,-7,LANTERN);
		for (int y=1;y<=7;y++) room.workstation(-4,y,-6,LADDER);
		c.box(-5,8,-6,1,8,-6,DARK_OAK_SLAB);
		room.corbel(-5,7,-6,DARK_OAK_STAIRS,Direction.NORTH);
		room.corbel(1,7,-6,DARK_OAK_STAIRS,Direction.NORTH);
	}

	private static void chartRoom(KingdomCanvas c,KingdomLot room) {
		// A rubbing needs clear space on the south side of the desk.
		room.corbel(-4,1,-2,DARK_OAK_STAIRS,Direction.WEST);
		c.put(-3,1,-2,CARTOGRAPHY_TABLE);
		room.corbel(-2,1,-2,DARK_OAK_STAIRS,Direction.EAST);
		c.put(-4,2,-2,LANTERN);
		c.put(-2,2,-2,CARPET.white());
		c.stair(-3,1,-3,SPRUCE_STAIRS,Direction.NORTH);

		// A wool runner with ivory ends and a red centre.
		c.box(-5,1,1,-2,1,3,CARPET.brown());
		c.box(-4,1,1,-3,1,3,CARPET.red());
		c.put(-5,1,2,CARPET.white());
		c.put(-2,1,2,CARPET.white());
		c.box(-3,6,2,-3,8,2,IRON_CHAIN);
		room.hanging(-3,5,2);
	}

	// Last boat before dusk. A woven sail comes into view as the stair rises.
	private static final String[] WEAVE={
			"bbbbbbb",
			"cccbcyc",
			"sscWsss",
			"ooWWoWW",
			"oWWWoWo",
			"tdddddT",
			"TTttTTt"
	};

	private static void tapestry(KingdomCanvas c) {
		c.box(-9,8,-3,-9,8,3,FRAME);
		for(int row=0;row<WEAVE.length;row++) for(int i=0;i<7;i++) {
			Block wool=switch(WEAVE[row].charAt(i)) {
				case 'b' -> WOOL.blue();
				case 'c' -> WOOL.cyan();
				case 'y' -> OCHRE_FROGLIGHT;
				case 's' -> WOOL.lightBlue();
				case 'W' -> WOOL.white();
				case 'o' -> WOOL.orange();
				case 'd' -> WOOL.brown();
				case 't' -> STRIPPED_WARPED_HYPHAE;
				default -> DYED_TERRACOTTA.blue();
			};
			c.put(-9,7-row,i-3,wool);
		}
	}

	private static void windowSeat(KingdomCanvas c,KingdomLot room) {
		for(int x=-6;x<=-3;x++) c.stair(x,1,7,DARK_OAK_STAIRS,Direction.SOUTH);
		room.at(-7,7,1).shutter(0,1,0,SPRUCE_TRAPDOOR);
		room.at(-2,7,3).shutter(0,1,0,SPRUCE_TRAPDOOR);
		// Four ceramic panels on the plaster, with daylight between each pair.
		room.at(-7,8,2).workstation(0,3,0,GLAZED_TERRACOTTA.orange());
		room.at(-5,8,2).workstation(0,3,0,GLAZED_TERRACOTTA.cyan());
		room.at(-5,8,2).workstation(0,4,0,GLAZED_TERRACOTTA.lightBlue());
		room.at(-3,8,2).workstation(0,4,0,GLAZED_TERRACOTTA.white());
		c.box(-6,5,7,-3,5,7,DARK_OAK_SLAB);
	}

	private static void hearth(KingdomCanvas c,KingdomLot room) {
		// A screened firebox under a stone throat. The hood meets the flue at x=5.
		c.box(3,1,-7,7,4,-7,POLISHED_BLACKSTONE_BRICKS);
		c.box(4,1,-7,6,2,-7,RED_NETHER_BRICKS);
		c.put(5,1,-7,CAMPFIRE);
		c.put(5,2,-7,AIR);
		room.across(5,1,-6,IRON_BARS);
		c.box(4,5,-7,6,6,-7,POLISHED_BLACKSTONE);
		c.box(5,7,-7,5,8,-7,SMOOTH_BASALT);
		c.put(5,4,-7,CHISELED_POLISHED_BLACKSTONE);
		for(int s:SIDES) {
			c.put(5+s,1,-6,CHISELED_POLISHED_BLACKSTONE);
			c.put(5+s,2,-6,POLISHED_BLACKSTONE_BRICKS);
			c.stair(5+s,7,-7,POLISHED_BLACKSTONE_BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			c.stair(5+2*s,5,-7,POLISHED_BLACKSTONE_BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
		}
		for(int x=3;x<=7;x++) c.state(x,3,-6,POLISHED_BLACKSTONE_SLAB.defaultBlockState()
				.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		c.put(4,4,-6,DECORATED_POT);
		c.put(6,4,-6,FLOWER_POT);
	}

	private static void table(KingdomCanvas c,KingdomLot room) {
		// Undercut the tabletop between the four legs so daylight passes beneath.
		var top=SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for(int x=5;x<=7;x++) for(int z=-2;z<=2;z++) {
			if(x!=6 && Math.abs(z)==2) room.corbel(x,1,z,DARK_OAK_STAIRS,x<6 ? Direction.WEST : Direction.EAST);
			else c.state(x,1,z,top);
		}
		c.put(6,2,-2,POTTED_POPPY);
		c.put(6,2,0,CAKE);
		c.state(6,2,2,CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,3)
				.setValue(BlockStateProperties.LIT,true));
		for (int s:SIDES) {
			for(int z:SIDES) {
				c.stair(6+2*s,1,z,DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
				c.put(6+s,2,z,CARPET.white());
			}
			c.stair(6,1,3*s,DARK_OAK_STAIRS,s<0 ? Direction.NORTH : Direction.SOUTH);
		}
		c.box(6,6,0,6,8,0,IRON_CHAIN);
		c.put(6,5,0,OCHRE_FROGLIGHT);
		for(int turn=0;turn<4;turn++) room.at(6,0,turn).shutter(0,5,1,SPRUCE_TRAPDOOR);
	}
}
