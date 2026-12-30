package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** One public pitch for each lodge. The edge at +2 faces the inside of the ring.
 * A porter can reach the back of every counter through the open sides at z=0. */
final class FerryTraders {
	private static final Block POST=Blocks.DARK_OAK_LOG, TIE=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RIB=Blocks.STRIPPED_SPRUCE_WOOD, CAP=Blocks.DARK_OAK_SLAB;
	private static final Block PALE=Blocks.WOOL.white(), CREAM=Blocks.WOOL_SLAB.white();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block NAIL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final int[] SIDES={-1,1};

	private FerryTraders() {}

	static void stall(KingdomLot p,int trade,Block shade) {
		if (!p.near(-2,-2,2,2)) return;
		p.box(-2,1,-2,2,1,2,Blocks.AIR);
		p.box(-2,0,-2,2,0,2,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,-1,1,0,1,trade==0 || trade==7?Blocks.POLISHED_ANDESITE:Blocks.OAK_PLANKS);
		for (int s:SIDES) {
			// Two short lodges clear a foot at the back corner. Carry the
			// overhang on an inset upright instead of hanging a cut-off post.
			if (s==1 && (trade==2 || trade==7)) {
				p.box(2,1,-1,2,3,-1,POST);
				p.corbel(2,3,-2,Blocks.DARK_OAK_STAIRS,SOUTH);
			} else p.box(2*s,1,-2,2*s,3,-2,POST);
			p.put(2*s,1,2,POST);
			p.box(2*s,2,2,2*s,3,2,trade==1 || trade==2?Blocks.BIRCH_FENCE:Blocks.SPRUCE_FENCE);
			p.box(2*s,4,-2,2*s,4,2,TIE);
		}
		FerryLodges.counter(p,trade);
		switch (trade) {
			case 0 -> oven(p,shade);
			case 1 -> sails(p,shade);
			case 2 -> combs(p,shade);
			case 3 -> charts(p,shade);
			case 4 -> catchOfTheDay(p,shade);
			case 5 -> arrows(p,shade);
			case 6 -> folios(p,shade);
			case 7 -> bells(p,shade);
		}
	}

	private static void oven(KingdomLot p,Block red) {
		// A little clay oven behind the smoker. The brick flue pierces the canvas.
		p.box(-2,1,-1,-2,5,-1,Blocks.BRICKS);
		p.put(-2,2,-1,Blocks.SHROOMLIGHT);
		p.at(-1,-1,3).shutter(0,2,0,Blocks.IRON_TRAPDOOR);
		p.workstation(1,1,-2,Blocks.FURNACE);
		p.put(1,2,-2,Blocks.POTTED_POPPY);
		p.put(2,1,1,Blocks.HAY_BLOCK);
		p.put(2,2,1,Blocks.PUMPKIN);
		p.put(-2,1,1,Blocks.CRAFTING_TABLE);
		for (int x=-2;x<=2;x++) {
			Block stripe=x%2==0?red:PALE;
			p.box(x,5,-2,x,5,0,stripe);
			p.box(x,4,1,x,4,2,stripe);
			p.put(x,5,1,x%2==0?Blocks.WOOL_SLAB.red():CREAM);
			if (Math.abs(x)==1) p.corbel(x,3,2,Blocks.SPRUCE_STAIRS,x<0?WEST:EAST);
		}
		p.put(-2,5,-1,Blocks.BRICKS);
		p.put(-2,6,-1,Blocks.BRICK_WALL);
		p.put(-2,7,-1,Blocks.FLOWER_POT);
		p.put(0,3,2,red);
		p.put(0,2,2,Blocks.CARPET.red());
	}

	private static void sails(KingdomLot p,Block orange) {
		// The high port corner is still lashed to the mast. Two spare rolls
		// lie beside the wash tub, clear of the loom.
		p.box(-2,2,-2,-2,7,-2,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(-2,8,-2,NAIL);
		p.put(-1,7,-2,orange);
		p.put(0,7,-2,Blocks.WOOL_SLAB.orange());
		p.put(-2,1,-1,Blocks.WATER_CAULDRON);
		p.box(2,1,-1,2,2,-1,orange);
		p.put(2,3,-1,PALE);
		p.put(1,2,-2,Blocks.POTTED_ORANGE_TULIP);
		p.put(-1,2,-2,Blocks.WOOL.yellow());
		for (int x=-2;x<=2;x++) {
			int lift=x<0?1:0;
			p.box(x,5+lift,-2,x,5+lift,-1,x==1?PALE:orange);
			p.box(x,5,-1,x,5,0,x==1?PALE:orange);
			p.box(x,4+lift,1,x,4+lift,2,x==-1 || x==1?PALE:orange);
			p.put(x,5,1,x<0?orange:CREAM);
		}
		p.put(-2,5,2,BRASS);
		p.put(-1,4,2,Blocks.WOOL.orange());
		p.put(0,3,2,Blocks.WOOL.orange());
		p.put(1,3,2,PALE);
	}

	private static void combs(KingdomLot p,Block yellow) {
		// Shallow hip, bright vent and a dry stack of comb frames.
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			int d=Math.max(Math.abs(x),Math.abs(z));
			if (d==2) p.put(x,4,z,x*z==0?Blocks.HONEYCOMB_BLOCK:yellow);
			else p.put(x,5,z,d==0?Blocks.OCHRE_FROGLIGHT:Blocks.WOOL.yellow());
		}
		for (int s:SIDES) {
			p.put(s,5,2,CREAM);
			p.put(s,5,-2,CREAM);
			p.put(s*2,5,0,Blocks.WOOL_SLAB.yellow());
			p.put(s*2,1,1,Blocks.MOSS_BLOCK);
			p.put(s*2,2,1,s<0?Blocks.AZALEA:Blocks.FLOWERING_AZALEA);
		}
		p.put(0,6,0,Blocks.WOOL_SLAB.yellow());
		p.box(-2,1,-1,-2,2,-1,Blocks.HONEYCOMB_BLOCK);
		p.put(-2,3,-1,Blocks.OAK_SLAB);
		p.put(1,2,-2,Blocks.POTTED_DANDELION);
		p.put(0,2,2,Blocks.CARPET.yellow());
	}

	private static void charts(KingdomLot p,Block lime) {
		// A glazed drafting ridge lets light fall on the map table. The
		// green and ivory shelf is a cutaway of the forest bank in miniature.
		for (int z=-2;z<=2;z++) {
			for (int s:SIDES) {
				p.stair(2*s,5,z,Blocks.DARK_PRISMARINE_STAIRS,s<0?EAST:WEST);
				p.put(s,5,z,lime);
				p.put(s,6,z,Blocks.MOSS_CARPET);
			}
			p.put(0,5,z,Math.abs(z)==2?RIB:Blocks.GLASS);
		}
		p.box(-1,4,2,1,4,2,Blocks.STRIPPED_OAK_WOOD);
		p.hanging(0,3,2);
		p.put(-2,1,1,Blocks.MOSS_BLOCK);
		p.put(-2,2,1,Blocks.FLOWERING_AZALEA);
		p.put(-1,2,-2,Blocks.POTTED_BIRCH_SAPLING);
		p.box(1,2,-2,1,3,-2,Blocks.BOOKSHELF);
		p.put(2,1,1,Blocks.COMPOSTER);
		p.put(2,1,-1,Blocks.ROOTED_DIRT);
		p.put(2,2,-1,Blocks.AZALEA);
		p.put(0,2,2,Blocks.CARPET.lime());
	}

	private static void catchOfTheDay(KingdomLot p,Block blue) {
		// Slung net above the brining vat, kelp hung against the aft rail.
		for (int x=-2;x<=2;x++) {
			p.box(x,4,-2,x,4,2,x%2==0?blue:Blocks.WOOL.lightBlue());
			p.put(x,5,-2,x==0?BRASS:Blocks.DARK_PRISMARINE_SLAB);
			p.put(x,5,2,x==0?GREEN:Blocks.DARK_PRISMARINE_SLAB);
		}
		p.box(-2,5,0,2,5,0,RIB);
		p.stair(-2,6,0,Blocks.SPRUCE_STAIRS,EAST);
		p.stair(2,6,0,Blocks.SPRUCE_STAIRS,WEST);
		p.box(-1,6,0,1,6,0,Blocks.WOOL_SLAB.lightBlue());
		p.put(-2,1,1,Blocks.WATER_CAULDRON);
		p.put(-2,3,1,Blocks.COBWEB);
		p.put(1,2,-2,Blocks.DRIED_KELP_BLOCK);
		p.put(2,1,-1,Blocks.DRIED_KELP_BLOCK);
		p.put(2,2,-1,Blocks.DRIED_KELP_BLOCK);
		p.put(2,3,-1,Blocks.IRON_CHAIN);
		p.put(0,2,2,Blocks.CARPET.lightBlue());
		// The west pitch faces east. A default sea pickle carries a water source.
		p.c.state(-61,2,5,Blocks.SEA_PICKLE.defaultBlockState()
				.setValue(BlockStateProperties.WATERLOGGED,false).setValue(BlockStateProperties.PICKLES,3));
	}

	private static void arrows(KingdomLot p,Block indigo) {
		// The painted point over the target is visible from the outer lane.
		for (int z=-2;z<=2;z++) {
			for (int s:SIDES) {
				p.stair(2*s,5,z,Blocks.DEEPSLATE_TILE_STAIRS,s<0?EAST:WEST);
				p.put(s,5,z,indigo);
				p.stair(s,6,z,Blocks.DEEPSLATE_TILE_STAIRS,s<0?EAST:WEST);
			}
			p.put(0,6,z,Math.abs(z)==2?PALE:Blocks.WOOL.blue());
			p.put(0,7,z,CAP);
		}
		p.box(-1,4,2,1,4,2,RIB);
		p.put(0,5,2,NAIL);
		p.put(0,5,-2,TIE);
		p.corbel(-1,3,2,Blocks.SPRUCE_STAIRS,WEST);
		p.corbel(1,3,2,Blocks.SPRUCE_STAIRS,EAST);
		p.box(-2,1,-1,-2,2,-1,Blocks.HAY_BLOCK);
		p.workstation(2,1,1,Blocks.GRINDSTONE);
		p.put(1,2,-2,Blocks.BIRCH_LOG);
		p.put(1,3,-2,Blocks.BIRCH_SLAB);
		p.put(-1,2,-2,Blocks.CARPET.blue());
	}

	private static void folios(KingdomLot p,Block violet) {
		// A shallow swept lip leaves the reader's sightline to the lectern open.
		for (int x=-2;x<=2;x++) {
			p.box(x,5,-2,x,5,0,x==0?Blocks.CHERRY_PLANKS:violet);
			p.stair(x,5,1,Blocks.CHERRY_STAIRS,NORTH);
			p.put(x,4,1,RIB);
			p.put(x,4,2,x%2==0?violet:Blocks.WOOL.purple());
			p.put(x,5,2,x%2==0?Blocks.WOOL_SLAB.purple():Blocks.CHERRY_SLAB);
		}
		p.put(-2,4,2,NAIL);
		p.put(2,4,2,NAIL);
		p.box(-2,1,-1,-2,3,-1,Blocks.BOOKSHELF);
		p.box(1,2,-2,1,3,-2,Blocks.BOOKSHELF);
		p.put(2,1,-1,Blocks.CARTOGRAPHY_TABLE);
		p.put(2,2,-1,Blocks.CARPET.white());
		p.put(2,1,1,Blocks.CHERRY_PLANKS);
		p.put(2,2,1,Blocks.POTTED_AZALEA);
		p.put(0,2,2,Blocks.CARPET.purple());
		p.put(-1,2,-2,Blocks.POTTED_ALLIUM);
		p.hanging(0,3,1);
	}

	private static void bells(KingdomLot p,Block white) {
		// A small oxidised cupola and a working bell on the counter.
		for (int z=-2;z<=2;z++) {
			p.box(-2,4,z,2,4,z,white);
			for (int s:SIDES) p.stair(2*s,5,z,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),s<0?EAST:WEST);
		}
		p.box(-1,5,-1,1,5,1,BRASS);
		p.put(0,4,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,5,2,Blocks.CHISELED_QUARTZ_BLOCK);
		for (int x:SIDES) for (int z:SIDES) p.put(x,6,z,Blocks.OAK_FENCE);
		p.box(-1,7,-1,1,7,1,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		p.put(0,7,0,GREEN);
		p.put(0,8,0,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		p.put(0,6,0,Blocks.LANTERN);
		p.put(0,1,2,BRASS);
		p.workstation(0,2,2,Blocks.BELL);
		p.workstation(-2,1,-1,Blocks.STONECUTTER);
		p.put(2,1,1,GREEN);
		p.put(2,2,1,Blocks.FLOWER_POT);
		p.put(1,2,-2,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.put(-1,2,-2,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
	}
}
