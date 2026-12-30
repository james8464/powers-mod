package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static net.minecraft.core.Direction.DOWN;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BLUE_ICE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CANDLE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.DIORITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LIGHTNING_ROD;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POTTED_BROWN_MUSHROOM;
import static net.minecraft.world.level.block.Blocks.POTTED_SPRUCE_SAPLING;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** One pair of hands cut this chamber. The meridian joins the chart, compass rose and south window. */
final class FrostStudio {
	private static final Block POST = STRIPPED_SPRUCE_WOOD;
	private static final Block BEAM = STRIPPED_DARK_OAK_WOOD;
	private static final Block BRASS = CUT_COPPER.waxed().exposed();
	private static final Block DIAL = CHISELED_COPPER.waxed().exposed();
	private static final Block GREEN = CUT_COPPER.waxed().oxidized();

	// Inside edges of each course from north to south. The hanging glacier
	// pinches in at the bed, opens into a vaulted hall, then narrows to glass.
	private static final int[] WEST_EDGE = {-5,-6,-8,-10,-11,-11,-11,-11,-11,-10,-10,-9,-8,-7,-6,-5,-5,-5,-5};
	private static final int[] EAST_EDGE = { 1, 3, 5,  6,  7,  7,  7,  7,  7,  7, 11,11,10, 7, 5, 3, 1, 1, 1};

	private FrostStudio() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-13,-10,13,11)) return;
		var p = new KingdomLot(c,0,0,0);
		glacier(c);
		stairs(c);
		timbers(p);
		bunk(p);
		pantry(p);
		bench(p);
		bearing(p);
	}

	private static boolean inside(int x, int z) {
		int i = z+8;
		return i >= 0 && i < WEST_EDGE.length && x >= WEST_EDGE[i] && x <= EAST_EDGE[i];
	}

	private static void glacier(KingdomCanvas c) {
		for (int z = Math.max(c.minZ,-9); z <= Math.min(c.minZ+15,11); z++) {
			for (int x = Math.max(c.minX,-12); x <= Math.min(c.minX+15,12); x++) {
				boolean room = inside(x,z);
				boolean lip = inside(x-1,z) && inside(x+1,z) && inside(x,z-1) && inside(x,z+1);
				if (!room && !inside(x-1,z) && !inside(x+1,z) && !inside(x,z-1) && !inside(x,z+1)) continue;

				// Pale rock under the glacier, with a band of deep ice following
				// a tilted seam. Taper the overhang beneath the window to two ribs.
				int drop = z >= 7 ? 2 + Math.max(0,5-Math.abs(Math.abs(x+2)-3)-Math.abs(z-8)) : 3;
				c.box(x,-8-drop,z,x,-10,z, DIORITE);
				c.put(x,-9,z, CALCITE);
				if (!room) {
					int seam = -6 + Math.floorMod(Math.floorDiv(x+z*2+10,5),3);
					c.box(x,-8,z,x,-2,z, PACKED_ICE);
					c.put(x,-8,z, DIORITE);
					c.put(x,seam,z, BLUE_ICE);
					if ((x <= -9 && z < -1) || x >= 8) c.put(x,-7,z, CALCITE);
					c.put(x,-2,z, SNOW_BLOCK);
					continue;
				}
				int vault = !lip || x <= -8 || z >= 7 ? -3 : -2;
				// A pocket of headroom follows the grain of the glacier.
				if (x >= -5 && x <= 3 && z >= -3 && z <= 4 && Math.abs(x+z+1) <= 4
						&& x-z >= -7 && x-z <= 4) vault = -1;
				c.box(x,-7,z,x,vault-1,z, AIR);
				c.box(x,vault,z,x,Math.max(vault,-2),z, PACKED_ICE);
				if (x+z == -5 || x+z == -6 && z < 0) c.put(x,vault,z, BLUE_ICE);
				Block floor = x == -8 || x == 3 || z == 5 ? DARK_OAK_PLANKS : SPRUCE_PLANKS;
				if (x > 3 && z < 1 || z < -5) floor = POLISHED_DIORITE;
				if (!lip && z < 7 && x > -8) floor = ANDESITE;
				c.put(x,-8,z, floor);
			}
		}
		// A few spurs still run down into the room beside the joinery.
		c.box(-8,-7,4,-8,-4,4, PACKED_ICE);
		c.box(-7,-7,5,-7,-6,5, CALCITE);
		c.box(-6,-3,6,-6,-3,7, BLUE_ICE);
		c.stair(-7,-7,4, DIORITE_STAIRS,WEST);
		c.box(6,-3,4,7,-3,4, CALCITE);
		c.put(7,-4,4, PACKED_ICE);
		c.box(2,-3,-6,3,-3,-6, BLUE_ICE);
		c.box(-10,-6,2,-10,-4,2, PACKED_ICE);
		c.put(-10,-7,2, DIORITE);
		c.put(-9,-7,2, CALCITE);
	}

	private static void stairs(KingdomCanvas c) {
		// The landing is three blocks wide all the way to the last tread.
		c.box(8,-11,-7,12,-9,1, DIORITE);
		c.box(8,-8,-7,12,-1,-7, PACKED_ICE);
		for (int z = -6; z <= 1; z++) {
			int y = -7-z;
			for (int x = 9; x <= 11; x++) {
				c.box(x,-8,z,x,y,z, SPRUCE_PLANKS);
				c.stair(x,y,z, SPRUCE_STAIRS, NORTH);
				if (y < -1) c.box(x,y+1,z,x,-1,z, AIR);
			}
			for (int x : new int[]{8,12}) {
				c.box(x,-8,z,x,-1,z, z == -6 || z == 1 ? POST : PACKED_ICE);
				c.put(x,y,z, BEAM);
				if (z != -6 && z != 1) c.put(x,y+1,z, SPRUCE_PLANKS);
			}
		}
		c.put(12,-2,-3, OCHRE_FROGLIGHT);
		c.put(8,-5,0, OCHRE_FROGLIGHT);
	}

	private static void timbers(KingdomLot p) {
		// A pair of trusses hold the tall ice roof. The service passage
		// runs outside the posts, at the foot of the stairs.
		for (int z : new int[]{-4,5}) {
			tie(p.c,-7,3,-3,z);
			for (int x : new int[]{-7,3}) {
				p.box(x,-7,z,x,-4,z, POST);
				p.put(x,-7,z, POLISHED_DIORITE);
				int side = x < 0 ? 1 : -1;
				p.corbel(x+side,-4,z, DARK_OAK_STAIRS, side > 0 ? WEST : EAST);
			}
		}
		// The two hanging lamps flank the sightline to the bearing.
		p.hanging(-5,-4,5);
		p.hanging(1,-4,-4);
		p.put(8,-3,3, BEAM);
		p.hanging(8,-4,3);
		p.put(11,-7,3, SPRUCE_PLANKS);
		p.put(11,-6,3, POTTED_SPRUCE_SAPLING);
		p.stair(10,-7,4, DARK_OAK_STAIRS, SOUTH);
		p.stair(9,-7,4, DARK_OAK_STAIRS, SOUTH);
		// Short lengths of peeled spruce tucked into the cleft.
		var stock = STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int x = 4; x <= 6; x++) p.c.state(x,-7,5,stock);
		p.c.state(5,-6,5,stock);
	}

	private static void tie(KingdomCanvas c, int from, int to, int y, int z) {
		var beam = BEAM.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
		for (int x = from; x <= to; x++) c.state(x,y,z, beam);
	}

	private static void bunk(KingdomLot p) {
		// Deep alcove behind the log screen. One made-up berth, a warm
		// reading light and the same blue wool folded over the rail.
		p.box(-11,-7,-4,-8,-3,-4, SPRUCE_PLANKS);
		p.box(-8,-7,-3,-8,-3,-2, POST);
		p.box(-8,-7,1,-8,-3,2, POST);
		p.box(-8,-4,-1,-8,-3,0, BEAM);
		p.box(-11,-7,1,-9,-4,1, SPRUCE_PLANKS);
		p.box(-10,-6,1,-9,-5,1, BOOKSHELF);
		p.box(-11,-5,-4,-9,-5,-4, WOOL.blue());
		tie(p.c,-11,-8,-4,-4);
		tie(p.c,-11,-9,-3,-2);
		var canopy = SPRUCE_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.HALF,Half.TOP);
		for (int x = -11; x <= -9; x++) p.c.state(x,-4,-2,canopy);
		var bed = BED.blue().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(-10,-7,-3,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(-10,-7,-2,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(-9,-7,-3, DARK_OAK_PLANKS);
		candles(p.c,-9,-6,-3,3);
		p.box(-10,-7,-1,-9,-7,0, CARPET.lightGray());
		p.put(-11,-7,0, SPRUCE_PLANKS);
		p.put(-11,-6,0, LANTERN);
		// Finished charts on the public side of the partition.
		p.box(-8,-7,2,-8,-5,3, BOOKSHELF);
		p.box(-8,-4,2,-8,-4,3, DARK_OAK_SLAB);
		p.corbel(-7,-4,1, DARK_OAK_STAIRS,WEST);
		p.corbel(-7,-4,-2, DARK_OAK_STAIRS,WEST);
		p.put(-8,-7,-3, BOOKSHELF);
		p.put(-8,-6,-3, BOOKSHELF);
	}

	private static void pantry(KingdomLot p) {
		// The cupboard is in the cold wall. A cut cake and one empty cup
		// are the only things left out after the meal upstairs.
		p.box(3,-7,-5,6,-3,-5, SPRUCE_PLANKS);
		p.box(7,-7,-4,7,-3,-3, BEAM);
		p.workstation(4,-7,-4, BARREL);
		p.put(5,-7,-4, POST);
		p.c.state(5,-6,-4, CAKE.defaultBlockState().setValue(BlockStateProperties.BITES,2));
		p.c.state(6,-7,-4, WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,2));
		p.put(4,-6,-4, FLOWER_POT);
		p.box(4,-4,-4,6,-4,-4, SPRUCE_SLAB);
		p.box(7,-6,-2,7,-4,-2, BOOKSHELF);
		p.put(7,-7,-2, DARK_OAK_PLANKS);
		p.put(7,-7,-1, SPRUCE_PLANKS);
		p.put(7,-6,-1, POTTED_BROWN_MUSHROOM);
		p.stair(4,-7,-2, SPRUCE_STAIRS, SOUTH);
	}

	private static void bench(KingdomLot p) {
		// The maker cuts a brass scale in sections. A single point of warm
		// light marks the star off-centre on the dark chart behind the bench.
		p.box(-5,-7,-8,1,-3,-8, WOOL.blue());
		tie(p.c,-5,1,-3,-8);
		for (int x : new int[]{-5,1}) {
			p.box(x,-7,-8,x,-3,-8, BEAM);
			p.box(x,-7,-7,x,-4,-7, BOOKSHELF);
		}
		p.box(-3,-4,-8,-1,-4,-8, BRASS);
		p.put(-4,-5,-8, DIAL);
		p.put(0,-5,-8, DIAL);
		p.put(-2,-5,-8, GREEN);
		p.put(-1,-5,-8, OCHRE_FROGLIGHT);
		p.put(-4,-6,-8, BRASS);
		p.put(0,-6,-8, BRASS);
		p.box(-4,-7,-7,0,-7,-7, POST);
		p.workstation(-2,-7,-7, CARTOGRAPHY_TABLE);
		p.workstation(-3,-7,-7, CRAFTING_TABLE);
		p.workstation(-4,-6,-7, GRINDSTONE);
		p.put(0,-6,-7, LANTERN);
		p.stair(-3,-7,-5, DARK_OAK_STAIRS, SOUTH);
		p.put(-1,-7,-5, CARPET.blue());
		p.put(0,-7,-5, CARPET.blue());
	}

	private static final String[] ROSE = {
		"...q...",
		".s.w.s.",
		"..dqd..",
		"gwdodwg",
		"..dbd..",
		".s.w.s.",
		"...b..."
	};

	private static void bearing(KingdomLot p) {
		// The long inlay can be followed from the desk to the Last Bearing
		// without having to read a sign. The point toward the window is brass.
		for (int z = -6; z <= 9; z++) p.put(-2,-8,z, z < 1 ? STRIPPED_BIRCH_WOOD : BRASS);
		for (int row = 0; row < ROSE.length; row++) for (int i = 0; i < ROSE[row].length(); i++) {
			char mark = ROSE[row].charAt(i);
			if (mark == '.') continue;
			Block tile = switch (mark) {
				case 'q' -> SMOOTH_QUARTZ;
				case 's' -> POST;
				case 'w' -> STRIPPED_BIRCH_WOOD;
				case 'd' -> BEAM;
				case 'b' -> BRASS;
				case 'g' -> GREEN;
				default -> DIAL;
			};
			p.put(i-5,-8,row-2, tile);
		}

		// A projecting observation bay, with a clear middle light. The
		// brass sight and its eyepiece occupy the west side only.
		p.box(-6,-8,11,2,-8,11, BEAM);
		p.box(-5,-7,11,1,-4,11, GLASS);
		p.box(-5,-7,11,1,-7,11, STAINED_GLASS.lightBlue());
		for (int x : new int[]{-5,1}) {
			p.box(x,-6,11,x,-4,11, STAINED_GLASS.lightBlue());
			p.corbel(x,-4,10, DARK_OAK_STAIRS,x == -5 ? WEST : EAST);
		}
		tie(p.c,-6,2,-3,11);
		for (int x : new int[]{-6,2}) {
			p.box(x,-7,11,x,-3,11, BEAM);
			p.box(x,-7,8,x,-3,8, POST);
			p.box(x,-7,9,x,-7,10, DARK_OAK_PLANKS);
			p.box(x,-6,9,x,-4,10, PACKED_ICE);
			p.box(x,-3,9,x,-3,10, BEAM);
			p.corbel(x == -6 ? -5 : 1,-4,8, SPRUCE_STAIRS,x == -6 ? WEST : EAST);
		}
		tie(p.c,-6,2,-3,8);
		p.put(-4,-7,8, DARK_OAK_FENCE);
		p.put(-4,-6,8, DIAL);
		p.put(-4,-6,9, BRASS);
		p.put(-4,-6,10, STAINED_GLASS.cyan());
		p.c.state(-4,-6,7, LIGHTNING_ROD.waxed().exposed().defaultBlockState()
				.setValue(BlockStateProperties.FACING,NORTH));
		p.stair(-4,-7,6, DARK_OAK_STAIRS,NORTH);
		p.stair(1,-7,9, SPRUCE_STAIRS,EAST);
		p.stair(1,-7,10, SPRUCE_STAIRS,EAST);
		p.put(1,-7,8, BEAM);
		candles(p.c,1,-6,8,2);
		// A plummet over the one fixed point. Leave the top of the
		// lodestone clear so a visitor can bind a compass to it.
		p.put(-3,-8,9, GREEN);
		p.put(-1,-8,9, GREEN);
		p.put(-2,-8,9, DIAL);
		p.put(-2,-7,9, LODESTONE);
		p.put(-2,-3,9, DIAL);
		p.put(-2,-4,9, IRON_CHAIN);
		p.c.state(-2,-5,9, LIGHTNING_ROD.waxed().unaffected().defaultBlockState()
				.setValue(BlockStateProperties.FACING,DOWN));
	}

	private static void candles(KingdomCanvas c, int x, int y, int z, int count) {
		c.state(x,y,z, CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,count)
				.setValue(BlockStateProperties.LIT,true));
	}
}
