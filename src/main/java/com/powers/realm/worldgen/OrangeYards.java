package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The workshops face the cross lanes. The public walks at d277 and d325 stay clear,
 * as does a separate path between each workshop and its house. */
final class OrangeYards {
	private OrangeYards() {}

	private static final Block TIMBER=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block CAP=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STONE=Blocks.POLISHED_ANDESITE;

	static void paint(KingdomCanvas c) {
		if (!c.near(-342,-324,-256,-278)) return;
		if (c.near(-279,-324,-256,-278)) {
			var lower=terrace(c,12);
			dyeLine(lower,278,316);
			fruitPress(lower.at(-278,-284,1));
			rinseBench(lower.at(-266,-323,2));
		}
		if (c.near(-342,-324,-290,-278)) {
			var upper=terrace(c,14);
			bellStand(upper.at(-313,-319,1));
			herbs(upper.at(-313,-283,1));
			sculpture(upper.at(-319,-314,3));
			breadCart(upper.at(-319,-286,3));
			rest(upper.at(-300,-323,2));
			repairs(upper.c);
			colours(upper.at(-332,-323,2));
		}
	}

	private static KingdomLot terrace(KingdomCanvas c,int y) {
		return new KingdomLot(new KingdomCanvas(c.index,c.minX,c.minZ,
				(x,h,z,state)->c.state(x,y+h,z,state)),0,0,0);
	}

	// Narrow strips of beaten earth. Leave the planting at the outer corners.
	private static void tread(KingdomLot p,int left,int right,int z) {
		p.box(left,1,z,right,1,z,Blocks.AIR);
		p.box(left,0,z,right,0,z,Blocks.DIRT_PATH);
		p.put(left,0,z,Blocks.COARSE_DIRT);
		p.put(right,0,z,Blocks.GRAVEL);
	}

	private static void dyeLine(KingdomLot lower,int u,int d) {
		var p=lower.at(-u,-d,1);
		if (!p.near(-7,-1,5,1)) return;
		tread(p,-7,5,1);
		p.box(-6,0,0,5,0,0,Blocks.COARSE_DIRT);
		p.box(-3,1,0,3,1,0,Blocks.AIR);
		for (int x:new int[]{-4,4}) {
			p.put(x,1,0,STONE);
			p.box(x,2,0,x,3,0,Blocks.SPRUCE_FENCE);
			p.put(x,4,0,TIMBER);
			p.put(x,5,0,Blocks.SPRUCE_SLAB);
		}
		// The drying line runs north to south, a mix of long skeins and folded linen.
		var chain=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int x:new int[]{-1,1,3}) lower.c.state(-u,4,x-d,chain);
		p.box(-3,2,0,-2,4,0,Blocks.WOOL.white());
		p.box(0,3,0,0,4,0,Blocks.WOOL.yellow());
		p.box(2,2,0,2,4,0,Blocks.WOOL.orange());
		p.put(-5,1,0,Blocks.WATER_CAULDRON);
		p.workstation(-6,1,0,Blocks.BARREL);
		p.put(-6,2,0,Blocks.CARPET.white());
		p.workstation(5,1,0,Blocks.LOOM);
		p.put(5,2,0,Blocks.LANTERN);
	}

	private static void rinseBench(KingdomLot p) {
		if (!p.near(-9,0,10,1)) return;
		tread(p,3,9,1);
		p.box(5,1,0,8,1,0,Blocks.SPRUCE_PLANKS);
		p.put(6,1,0,Blocks.WATER_CAULDRON);
		p.put(7,2,0,Blocks.CARPET.yellow());
		p.put(8,2,0,Blocks.FLOWER_POT);
		p.box(-9,1,0,-7,1,0,Blocks.AZALEA_LEAVES);
		p.put(-9,2,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-6,1,0,Blocks.CUT_RED_SANDSTONE_SLAB);
		p.box(-2,0,0,-1,0,0,Blocks.MOSS_BLOCK);
		p.put(-2,1,0,Blocks.POPPY);
		p.put(-1,1,0,Blocks.DANDELION);
	}

	private static void fruitPress(KingdomLot p) {
		if (!p.near(-5,0,5,1)) return;
		tread(p,-5,5,1);
		p.box(-5,0,0,5,0,0,Blocks.SPRUCE_PLANKS);
		p.box(-5,1,0,5,1,0,Blocks.AIR);
		for (int x=-5;x<=-3;x++) p.workstation(x,1,0,Blocks.BARREL);
		p.workstation(-5,2,0,Blocks.BARREL);
		p.workstation(-4,2,0,Blocks.BARREL);
		p.put(-5,3,0,Blocks.CARPET.orange());
		p.put(-3,2,0,Blocks.POTTED_ORANGE_TULIP);
		// A wooden screw over the tub, with a second tub waiting beside it.
		for (int x:new int[]{0,2}) p.box(x,1,0,x,3,0,TIMBER);
		p.put(1,1,0,Blocks.COMPOSTER);
		p.put(1,2,0,Blocks.OAK_FENCE);
		p.put(1,3,0,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(1,4,0,Blocks.SPRUCE_SLAB);
		p.put(3,1,0,Blocks.CAULDRON);
		p.put(5,1,0,Blocks.COMPOSTER);
		p.put(5,2,0,Blocks.AZALEA_LEAVES);
	}

	private static void bellStand(KingdomLot p) {
		if (!p.near(-4,-1,4,2)) return;
		tread(p,-4,4,1);
		p.box(-3,0,-1,3,0,0,Blocks.STONE_BRICKS);
		p.box(-3,1,-1,3,1,0,Blocks.AIR);
		p.box(-3,1,0,1,1,0,Blocks.DARK_OAK_PLANKS);
		p.workstation(-3,1,0,Blocks.SMITHING_TABLE);
		p.workstation(-2,2,0,Blocks.GRINDSTONE);
		p.put(0,1,0,CAP);
		p.workstation(0,2,0,Blocks.BELL);
		for (int x:new int[]{-1,1}) {
			p.box(x,2,0,x,3,0,Blocks.DARK_OAK_FENCE);
			p.put(x,1,0,STONE);
		}
		p.box(-1,4,0,1,4,0,TIMBER);
		p.put(0,4,0,CAP);
		p.put(-1,5,0,Blocks.LANTERN);
		p.put(2,1,-1,Blocks.CHIPPED_ANVIL);
		p.workstation(3,1,-1,Blocks.BARREL);
		p.put(3,2,-1,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(-3,1,-1,Blocks.WATER_CAULDRON);
	}

	// The clockmaker is replacing a strip of tiles. Both towers lead up to the eaves.
	private static void repairs(KingdomCanvas c) {
		if (!c.near(-310,-324,-303,-321)) return;
		for (int x=-309;x<=-304;x++) {
			int gap=Math.min(x+309,-304-x);
			var bamboo=Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE,gap)
					.setValue(ScaffoldingBlock.BOTTOM,gap>0);
			for (int y=1;y<=12;y++)
				if (gap==0 || y%6==0) c.state(x,y,-323,bamboo);
			c.put(x,12,-324,Blocks.BAMBOO_MOSAIC);
			c.put(x,6,-324,Blocks.BAMBOO_MOSAIC);
		}
		for (int x:new int[]{-309,-304}) {
			c.box(x,1,-324,x,5,-324,TIMBER);
			c.box(x,7,-324,x,11,-324,Blocks.BAMBOO_BLOCK);
			c.put(x,13,-324,Blocks.OAK_FENCE);
			c.put(x,14,-324,Blocks.LANTERN);
		}
		c.put(-308,7,-324,Blocks.BARREL);
		c.put(-307,7,-324,Blocks.BRICK_SLAB);
		c.put(-306,13,-324,Blocks.STONECUTTER);
		c.put(-305,13,-324,Blocks.BRICKS);
		c.put(-305,14,-324,Blocks.BRICK_SLAB);
		c.put(-307,12,-322,Blocks.ACACIA_SLAB);
		c.put(-307,12,-321,Blocks.STRIPPED_ACACIA_WOOD);
	}

	private static void rest(KingdomLot p) {
		if (!p.near(-9,0,10,1)) return;
		tread(p,-3,3,1);
		for (int x=-1;x<=1;x++) p.stair(x,1,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(-2,1,0,TIMBER);
		p.put(-2,2,0,Blocks.LANTERN);
		p.put(2,1,0,Blocks.SPRUCE_SLAB);
		p.put(10,1,0,Blocks.AZALEA_LEAVES);
		p.put(-8,1,0,Blocks.POLISHED_ANDESITE);
		p.put(-8,2,0,Blocks.POTTED_FERN);
		p.put(-9,1,0,Blocks.AZALEA_LEAVES);
	}

	private static void herbs(KingdomLot p) {
		if (!p.near(-5,-1,5,2)) return;
		tread(p,-4,5,0);
		tread(p,-1,4,1);
		p.box(-4,0,-1,4,0,-1,Blocks.MOSS_BLOCK);
		p.box(-4,1,-1,4,1,-1,Blocks.AIR);
		p.put(-4,1,-1,Blocks.FERN);
		p.put(-3,1,-1,Blocks.FLOWERING_AZALEA);
		p.put(-2,1,-1,Blocks.AZALEA);
		p.put(-1,1,-1,Blocks.LILY_OF_THE_VALLEY);
		p.put(0,1,-1,Blocks.WATER_CAULDRON);
		p.box(1,1,-1,4,1,-1,Blocks.SPRUCE_PLANKS);
		p.put(1,2,-1,Blocks.POTTED_RED_MUSHROOM);
		p.put(2,2,-1,Blocks.BREWING_STAND);
		p.put(4,2,-1,Blocks.POTTED_BROWN_MUSHROOM);
		p.box(-4,0,1,-2,0,1,Blocks.MOSS_BLOCK);
		p.put(-4,1,1,Blocks.COMPOSTER);
		p.put(-3,1,1,Blocks.ALLIUM);
		p.put(-2,1,1,Blocks.AZURE_BLUET);
		for (int x=-4;x<=-2;x++) p.shutter(x,1,2,Blocks.SPRUCE_TRAPDOOR);
		p.put(5,1,-1,Blocks.MOSSY_COBBLESTONE);
		p.put(5,2,-1,Blocks.LANTERN);
	}

	private static void sculpture(KingdomLot p) {
		if (!p.near(-4,-1,4,1)) return;
		tread(p,-3,4,1);
		p.box(-3,0,-1,3,0,0,Blocks.GRAVEL);
		p.box(-3,1,-1,3,1,0,Blocks.AIR);
		// A folded wing emerging from white stone. Its unfinished twin lies on the trestle.
		p.box(-3,1,0,-1,1,0,STONE);
		p.stair(-3,2,0,Blocks.QUARTZ_STAIRS,Direction.EAST);
		p.put(-2,2,0,Blocks.QUARTZ_PILLAR);
		p.corbel(-1,2,0,Blocks.QUARTZ_STAIRS,Direction.WEST);
		p.stair(-2,3,0,Blocks.QUARTZ_STAIRS,Direction.EAST);
		p.put(-1,3,0,Blocks.SMOOTH_QUARTZ);
		p.put(-1,4,0,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(1,1,-1,Blocks.STONECUTTER);
		p.box(2,1,-1,3,1,-1,TIMBER);
		p.put(3,2,-1,Blocks.CALCITE);
		p.put(2,2,-1,Blocks.QUARTZ_SLAB);
		p.put(3,1,0,Blocks.POLISHED_DIORITE_SLAB);
	}

	private static void colours(KingdomLot p) {
		if (!p.near(-9,0,10,1)) return;
		tread(p,-8,-2,1);
		p.box(-7,1,0,-4,1,0,Blocks.CUT_RED_SANDSTONE);
		p.put(-7,2,0,Blocks.POTTED_CORNFLOWER);
		p.put(-6,2,0,Blocks.POTTED_RED_TULIP);
		p.put(-4,2,0,Blocks.POTTED_DANDELION);
		p.put(-3,1,0,Blocks.WATER_CAULDRON);
		p.put(4,1,0,Blocks.SPRUCE_SLAB);
		p.box(5,1,0,7,1,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(7,2,0,Blocks.AZALEA_LEAVES);
	}

	private static void breadCart(KingdomLot p) {
		if (!p.near(-5,-1,4,2)) return;
		tread(p,-5,4,1);
		p.box(-4,0,-1,3,0,0,Blocks.COARSE_DIRT);
		p.box(-4,1,-1,3,1,0,Blocks.AIR);
		// The bakehouse sets a cloth over the trays while they cool.
		p.box(-2,1,0,2,1,0,Blocks.BIRCH_PLANKS);
		for (int x:new int[]{-2,2}) {
			p.box(x,1,0,x,3,0,Blocks.SPRUCE_FENCE);
			p.shutter(x,1,1,Blocks.DARK_OAK_TRAPDOOR);
		}
		for (int x=-2;x<=2;x++) {
			p.put(x,4,0,x%2==0?Blocks.WOOL.orange():Blocks.WOOL.white());
			p.put(x,4,1,Blocks.ACACIA_SLAB);
		}
		p.put(-1,2,0,Blocks.CAKE);
		p.put(0,2,0,Blocks.OAK_PRESSURE_PLATE);
		p.put(1,2,0,Blocks.LANTERN);
		p.workstation(-4,1,-1,Blocks.BARREL);
		p.put(-4,2,-1,Blocks.CARPET.white());
		p.box(2,1,-1,3,1,-1,Blocks.HAY_BLOCK);
		p.put(3,2,-1,Blocks.HAY_BLOCK);
		p.put(4,1,0,Blocks.COMPOSTER);
	}
}
