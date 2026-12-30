package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static com.powers.realm.worldgen.AlpineMill.BEAM;
import static com.powers.realm.worldgen.AlpineMill.BRACE;
import static com.powers.realm.worldgen.AlpineMill.DARK;
import static com.powers.realm.worldgen.AlpineMill.OAK;
import static com.powers.realm.worldgen.AlpineMill.SIGNS;

/** Grain comes north from the terraces. Weigh it to the right, pay at the
 * left window and collect the stamped order from the clerk under the stair. */
final class MillRegistry {
	private static final Block RED=Blocks.WOOL.red(), LINEN=Blocks.WOOL.white();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private MillRegistry() {}

	static void paint(KingdomLot p) {
		if (p.near(-7,-7,7,7)) {
			paving(p);
			clerk(p);
			scales(p);
			cashier(p);
			accounts(p);
		}
		if (p.near(9,-7,37,8)) exchange(p);
		if (p.near(13,-16,31,-8)) sheaves(p.at(22,-12,0));
		if (p.near(-4,10,4,15)) carts(p);
	}

	private static void paving(KingdomLot p) {
		// Worn sandstone in the two cart lanes, boards under the counters.
		for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
			int u=Math.abs(x),v=Math.abs(z);
			if (u+v>=12 || z<=-4 && x>=-4 && x<=4) continue;
			int edge=z<0 ? v : Math.min(u,v);
			Block stone=edge>2 ? Blocks.SPRUCE_PLANKS : edge==2 ? Blocks.STRIPPED_DARK_OAK_WOOD :
					edge==1 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE;
			if (u+v<4) stone=switch(u+v) {
				case 0 -> Blocks.CHISELED_SANDSTONE;
				case 1 -> Blocks.CUT_RED_SANDSTONE;
				case 2 -> u*v==0 ? BOSS : Blocks.SMOOTH_SANDSTONE;
				default -> Blocks.POLISHED_DIORITE;
			};
			p.put(x,0,z,stone);
		}
		for (int s:SIGNS) {
			p.box(3*s,8,1,3*s,8,7,DARK);
			p.box(3*s,8,3,7*s,8,3,DARK);
			p.box(3*s,3,7,3*s,7,7,RED);
			p.put(3*s,4,7,LINEN);
			p.put(3*s,7,7,BOSS);
			p.put(3*s,2,7,Blocks.DARK_OAK_SLAB);
			p.box(3*s,1,7,4*s,1,7,BEAM);
			p.put(4*s,2,7,Blocks.LANTERN);
			p.corbel(s*3,7,6,BRACE,Direction.SOUTH);
			p.box(7*s,3,3,7*s,6,3,DARK);
			p.box(7*s,1,3,7*s,2,3,BEAM);
			p.put(7*s,5,3,BOSS);
		}
	}

	private static void clerk(KingdomLot p) {
		// Several years of volumes fit under the high end of the flight.
		p.box(-6,1,-5,-6,4,-3,Blocks.BOOKSHELF);
		p.box(-5,1,-6,-4,3,-6,Blocks.BOOKSHELF);
		p.box(-5,1,-3,1,1,-3,BEAM);
		p.workstation(-3,1,-3,Blocks.LECTERN);
		p.workstation(-2,1,-3,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(0,1,-3,Blocks.BARREL);
		p.put(-5,2,-3,Blocks.LANTERN);
		p.put(-1,2,-3,Blocks.FLOWER_POT);
		p.stair(-3,1,-6,BRACE,Direction.NORTH);
		p.box(-4,1,-5,-2,1,-4,Blocks.CARPET.red());
		p.box(-5,5,-3,-1,5,-3,DARK);
		for (int x=-5;x<=-2;x++) p.put(x,4,-3,x==-3 ? LINEN : RED);
		p.box(-6,5,-5,-6,5,-3,BEAM);
		p.box(-1,1,-7,3,1,-7,OAK);
		p.put(0,2,-7,Blocks.LANTERN);
		p.put(2,2,-7,Blocks.POTTED_RED_TULIP);
		p.box(6,1,-4,6,2,-3,Blocks.BARREL);
		p.put(6,3,-4,Blocks.LANTERN);
		p.box(3,1,-3,3,2,-3,OAK);
		p.put(3,3,-3,Blocks.POTTED_FERN);
	}

	private static void scales(KingdomLot p) {
		// Equal-arm balance. The iron pans hang one block above the bench.
		p.box(3,1,3,6,1,3,OAK);
		p.put(4,1,3,Blocks.SMITHING_TABLE);
		p.box(4,6,3,4,7,3,Blocks.IRON_CHAIN);
		p.box(3,5,3,5,5,3,BEAM);
		p.put(4,5,3,BOSS);
		for (int x:new int[]{3,5}) {
			p.put(x,4,3,Blocks.IRON_CHAIN);
			p.c.state(x,3,3,Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.HALF,Half.TOP));
		}
		p.put(6,2,3,Blocks.LANTERN);
		p.workstation(3,1,5,Blocks.BARREL);
		p.put(3,2,5,Blocks.HAY_BLOCK);
		p.box(4,1,5,5,1,6,Blocks.HAY_BLOCK);
		p.put(4,2,6,Blocks.HAY_BLOCK);
		p.stair(6,1,4,BRACE,Direction.EAST);
	}

	private static void cashier(KingdomLot p) {
		p.box(-6,1,3,-3,1,3,BEAM);
		p.box(-3,1,4,-3,1,5,BEAM);
		p.put(-6,2,3,Blocks.POTTED_CORNFLOWER);
		p.put(-5,1,3,Blocks.CRAFTING_TABLE);
		p.put(-3,2,3,Blocks.LANTERN);
		p.at(-3,4,3).workstation(0,1,0,Blocks.BARREL);
		p.put(-3,2,5,Blocks.FLOWER_POT);
		p.box(-6,1,5,-6,3,5,Blocks.BOOKSHELF);
		p.box(-5,1,6,-4,3,6,Blocks.BOOKSHELF);
		p.at(-5,5,3).workstation(0,1,0,Blocks.CHEST);
		p.box(-6,5,3,-3,5,3,DARK);
		for (int x=-6;x<=-3;x++) {
			p.put(x,4,3,x%2==0 ? RED : LINEN);
			p.box(x,5,4,x,5,5,x%2==0 ? LINEN : RED);
			p.shutter(x,5,2,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int x:new int[]{-6,-3}) p.box(x,6,3,x,7,3,Blocks.IRON_CHAIN);
		p.stair(-5,1,4,BRACE,Direction.SOUTH);
	}

	private static void accounts(KingdomLot p) {
		// The map table under the rose window already stands here. Give
		// the clerks individual reading desks beside it, facing the light.
		for (int s:SIGNS) {
			p.box(5*s,10,4,5*s,13,5,Blocks.BOOKSHELF);
			p.box(6*s,10,-2,6*s,10,2,OAK);
			p.put(6*s,11,-2,Blocks.LANTERN);
			p.put(6*s,11,2,s<0 ? Blocks.FLOWER_POT : Blocks.POTTED_FERN);
			p.box(3*s,10,0,3*s,10,2,Blocks.CARPET.red());
			p.box(4*s,15,3,4*s,17,3,Blocks.IRON_CHAIN);
			p.hanging(4*s,14,3);
			p.box(4*s,12,3,4*s,12,5,Blocks.DARK_OAK_SLAB);
		}
		p.box(-2,10,1,2,10,2,Blocks.CARPET.red());
		p.put(0,10,2,Blocks.CARPET.white());
		p.stair(5,10,0,BRACE,Direction.WEST);
		p.at(6,0,1).workstation(0,10,0,Blocks.LECTERN);
		p.at(-6,0,3).workstation(0,10,0,Blocks.LECTERN);
		p.box(-4,10,-7,4,10,-7,BEAM);
		p.put(-3,11,-7,Blocks.LANTERN);
		p.put(3,11,-7,Blocks.POTTED_POPPY);
	}

	private static void exchange(KingdomLot p) {
		// Worn boards from the yard through to the granary. The third plank
		// lines up with the doorway, leaving two clear lanes beside the cart.
		for (int x=19;x<=21;x++) {
			p.box(x,0,-7,x,0,-3,Blocks.SPRUCE_PLANKS);
			p.box(x+1,0,3,x+1,0,8,Blocks.SPRUCE_PLANKS);
			p.put(x,0,-6,OAK);
			p.put(x+1,0,6,OAK);
		}
		p.put(22,1,4,Blocks.AIR); // Stop the pier footing short of the cart boards.
		// South side, awaiting collection. Two bales have already been opened.
		if (p.near(10,2,15,5)) {
			for (int x=11;x<=14;x++) {
				p.put(x,1,3,BEAM);
				p.put(x,4,3,x==11 || x==14 ? RED : LINEN);
				p.box(x,5,3,x,5,4,x==11 || x==14 ? LINEN : RED);
			}
			for (int x:new int[]{11,14}) p.box(x,1,4,x,6,4,DARK);
			p.put(11,2,3,Blocks.LANTERN);
			p.put(13,2,3,Blocks.FLOWER_POT);
			p.box(12,1,5,13,2,5,Blocks.HAY_BLOCK);
			p.put(14,1,5,Blocks.BARREL);
		}
		// North side, a measure, a flour bin and a hatch facing the road.
		if (p.near(24,-5,29,-3)) {
			p.box(25,1,-3,28,1,-3,BEAM);
			p.workstation(25,1,-3,Blocks.BARREL);
			p.put(26,1,-3,Blocks.COMPOSTER);
			p.put(28,2,-3,Blocks.LANTERN);
			p.box(26,1,-5,28,1,-5,LINEN);
			p.put(27,2,-5,LINEN);
			p.box(25,1,-4,25,5,-4,DARK);
			p.box(28,1,-4,28,5,-4,DARK);
			p.box(24,5,-4,29,5,-4,OAK);
			for (int x=25;x<=28;x++) p.stair(x,5,-3,BRACE,Direction.NORTH);
		}
		if (p.near(31,3,36,5)) {
			for (int x=32;x<=35;x++) p.stair(x,1,4,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			for (int x:new int[]{31,36}) {
				p.put(x,1,3,BEAM);
				p.put(x,2,3,x==31 ? Blocks.POTTED_POPPY : Blocks.LANTERN);
			}
			p.box(32,1,5,35,1,5,Blocks.AZALEA_LEAVES);
			p.put(34,2,5,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void sheaves(KingdomLot p) {
		// Keep a cart-wide lane into the granary. An overhead hoist lifts a
		// banded sheaf at the end of the lane, away from the foot traffic.
		p.box(-9,1,-4,-9,3,-4,Blocks.HAY_BLOCK);
		p.box(-9,1,-1,-9,2,1,Blocks.HAY_BLOCK);
		p.box(-8,1,-1,-8,1,0,Blocks.HAY_BLOCK);
		p.box(-9,6,-4,-5,6,-4,DARK);
		p.box(-9,4,-4,-9,5,-4,BEAM);
		p.box(-9,5,-2,-5,5,-2,Blocks.DARK_OAK_SLAB);
		p.box(-7,5,-4,-7,5,-3,BEAM);
		p.box(-5,5,-4,-5,5,-3,BEAM);
		p.box(3,8,-4,5,8,-4,DARK);
		p.box(4,5,-4,4,7,-4,Blocks.IRON_CHAIN);
		p.put(4,4,-4,Blocks.HAY_BLOCK);
		p.put(4,3,-4,OAK);
		p.shutter(4,4,-3,Blocks.SPRUCE_TRAPDOOR);
		p.box(7,1,4,9,3,4,Blocks.BOOKSHELF);
		p.box(9,1,-3,9,1,-1,Blocks.BARREL);
		p.at(6,0,1).workstation(0,1,0,Blocks.LECTERN);
		p.stair(8,1,0,BRACE,Direction.EAST);
		p.put(6,2,-2,Blocks.FLOWER_POT);
		p.box(0,1,4,1,1,4,OAK);
		p.put(0,2,4,Blocks.LANTERN);
		p.put(1,2,4,Blocks.FLOWER_POT);
	}

	private static void carts(KingdomLot p) {
		p.box(-4,1,11,-4,2,13,Blocks.HAY_BLOCK);
		p.put(-3,1,11,Blocks.HAY_BLOCK);
		p.put(-4,3,12,Blocks.HAY_BLOCK);
		p.put(-3,1,13,Blocks.BARREL);
		p.put(-3,2,13,Blocks.LANTERN);
		p.stair(4,1,11,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.stair(4,1,12,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.put(4,1,13,OAK);
		p.put(4,2,13,Blocks.POTTED_FERN);
	}
}
