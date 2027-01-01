package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The origin is the threshold. Leave the three-wide delivery lane to the ferry clear. */
final class FerryPorches {
	private static final int[] SIDES = {-1,1};

	private FerryPorches() {}

	static void fit(KingdomLot p, int trade) {
		switch (trade) {
			case 0 -> bakery(p);
			case 1 -> dyer(p);
			case 2 -> honey(p);
			case 3 -> survey(p);
			case 4 -> quay(p);
			case 5 -> range(p);
			case 7 -> foundry(p);
		}
	}

	private static void bakery(KingdomLot p) {
		// Extend the serving board below the striped awning.
		p.box(-4,1,1,-3,1,1,Blocks.OAK_PLANKS);
		p.shutter(-4,1,2,Blocks.SPRUCE_TRAPDOOR);
		p.shutter(-3,1,2,Blocks.SPRUCE_TRAPDOOR);
		p.box(3,1,2,4,1,2,Blocks.BRICKS);
		p.put(3,2,2,Blocks.POTTED_POPPY);
		p.put(4,2,2,Blocks.FLOWER_POT);
		p.put(4,1,3,Blocks.HAY_BLOCK);
		p.put(5,1,3,Blocks.BARREL);
		p.put(5,2,3,Blocks.LANTERN);
	}

	private static void dyer(KingdomLot p) {
		// A wet bench where the canal touches the shop.
		p.put(-3,0,3,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(-3,1,2,Blocks.WATER_CAULDRON);
		p.put(3,1,2,Blocks.BARREL);
		p.put(3,2,2,Blocks.POTTED_ORANGE_TULIP);
		p.box(-1,0,2,1,0,4,Blocks.OAK_PLANKS);
		p.put(0,3,3,Blocks.AIR);
		for (int s : SIDES) {
			p.shutter(s,3,3,Blocks.ACACIA_TRAPDOOR);
			p.shutter(2*s,3,3,Blocks.ACACIA_TRAPDOOR);
		}
	}

	private static void honey(KingdomLot p) {
		// Two sandstone piers carry the dial. An open apiary faces the garden.
		for (int s : SIDES) {
			p.put(s*2,1,2,Blocks.CUT_SANDSTONE);
			p.put(s*2,2,2,Blocks.SMOOTH_SANDSTONE);
			p.put(s*2,3,2,Blocks.CHISELED_SANDSTONE);
			p.corbel(s*3,3,2,Blocks.SANDSTONE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.put(s*3,1,2,Blocks.CUT_SANDSTONE);
			p.put(s*3,2,2,Blocks.POTTED_DANDELION);
		}
		p.put(4,1,3,Blocks.STRIPPED_OAK_LOG);
		p.state(4,2,3,Blocks.BEEHIVE.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		p.put(4,3,3,Blocks.OAK_SLAB);
	}

	private static void survey(KingdomLot p) {
		// A high vine on the dry side, trailing down to the rain barrel on the other.
		for (int x : new int[]{-4,4}) {
			p.put(x,1,2,Blocks.MOSSY_STONE_BRICKS);
			p.vine(x,6,3);
			p.vine(x,5,3);
			p.put(x+Integer.signum(x),4,2,Blocks.AZALEA_LEAVES);
			p.put(x,4,1,Blocks.AZALEA_LEAVES);
		}
		p.vine(4,4,3);
		p.vine(4,3,3);
		p.put(4,1,3,Blocks.WATER_CAULDRON);
		p.put(-3,1,2,Blocks.MOSS_BLOCK);
		p.put(-3,2,2,Blocks.FLOWERING_AZALEA);
		p.put(-4,1,3,Blocks.MOSS_BLOCK);
		p.put(-4,2,3,Blocks.FERN);
		p.put(-5,1,3,Blocks.AZALEA_LEAVES);
	}

	private static void quay(KingdomLot p) {
		// A boom and a reefed blue hem beneath the white canvas.
		p.box(-2,7,1,3,7,1,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(0,8,1,2,8,1,Blocks.WOOL.lightBlue());
		p.put(3,8,1,Blocks.LANTERN);
		p.box(-2,0,2,2,0,5,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,2,-1,0,5,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int x : new int[]{-2,2}) {
			p.box(x,-1,5,x,1,5,Blocks.DARK_OAK_LOG);
			p.put(x,2,5,Blocks.DARK_OAK_SLAB);
		}
		p.put(-3,1,3,Blocks.BARREL);
		p.put(-4,1,3,Blocks.BARREL);
		p.put(-4,2,3,Blocks.LANTERN);
		p.put(-3,2,3,Blocks.COBWEB);
		p.put(-2,2,5,Blocks.LANTERN);
	}

	private static void range(KingdomLot p) {
		// An angled brace under the sighting box and a straw-backed practice butt.
		p.box(4,1,2,4,4,2,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(4,1,2,Blocks.POLISHED_TUFF);
		p.corbel(3,4,2,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.box(-4,1,2,-3,1,2,Blocks.HAY_BLOCK);
		p.put(-4,2,2,Blocks.HAY_BLOCK);
		p.put(-3,2,2,Blocks.TARGET);
		p.put(4,1,3,Blocks.BARREL);
		p.put(4,2,3,Blocks.POTTED_BLUE_ORCHID);
	}

	private static void foundry(KingdomLot p) {
		// Flared brick jambs, a casting sample and a quench trough.
		for (int x=-3;x<=3;x++)
			p.stair(x,4,2,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),Direction.NORTH);
		for (int x : new int[]{-2,2}) {
			p.put(x,1,2,Blocks.POLISHED_TUFF);
			p.put(x,2,2,Blocks.BRICKS);
			p.put(x,3,2,Blocks.CHISELED_TUFF_BRICKS);
			p.corbel(x/2,3,2,Blocks.BRICK_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
		}
		p.put(-3,1,2,Blocks.POLISHED_TUFF);
		p.put(-3,2,2,Blocks.BELL);
		p.put(3,1,2,Blocks.WATER_CAULDRON);
		p.put(4,1,2,Blocks.POLISHED_TUFF);
		p.put(4,2,2,Blocks.LANTERN);
	}
}
