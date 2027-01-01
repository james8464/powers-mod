package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Three lifts between two runs of stepping platforms. Keep the water under every gap open. */
final class UnionCampClimb {
	private static final Block LOG=Blocks.DARK_OAK_LOG, TIMBER=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block DECK=Blocks.SPRUCE_PLANKS, TOE=Blocks.POLISHED_TUFF;
	private static final Block SHOE=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PAINT=Blocks.WOOL.yellow(), RAIL=Blocks.SPRUCE_FENCE;

	private UnionCampClimb() {}

	static void paint(KingdomLot p) {
		if (!p.near(-10,-10,10,10)) return;
		pool(p);
		p.box(-2,0,7,2,0,10,DECK);
		p.box(-2,5,5,1,5,6,DECK);
		p.box(-2,4,5,1,4,5,TIMBER);
		p.box(-2,3,6,1,3,6,LOG);
		for (int x:new int[]{-2,1}) {
			post(p,x,6,5);
			p.put(x,5,6,SHOE);
		}
		p.put(-2,5,5,PAINT);
		ladder(p,0,7,1,5,Direction.SOUTH);

		// Run west, then north. A gold cap on the inside edge marks the next takeoff.
		for (int i=0;i<3;i++) {
			int z=5-i*3, h=6+i;
			var w=p.at(-5,z,0);
			platform(w,h);
			w.put(1,h,-1,PAINT);
			w.put(-1,h+2,0,Blocks.LANTERN);
		}
		p.box(-6,8,-2,-4,8,-1,DECK);
		p.put(-5,8,-2,PAINT);
		ladder(p,-5,-3,9,12,Direction.SOUTH);
		p.box(-6,12,-5,-3,12,-4,DECK);
		p.box(-6,11,-5,-3,11,-5,TIMBER);
		post(p,-6,-5,16);
		post(p,-3,-5,13);
		p.box(-6,13,-6,-3,13,-6,LOG);
		p.put(-3,12,-4,PAINT);
		p.put(-3,14,-5,Blocks.LANTERN);
		p.at(-6,-4,1).across(0,13,0,RAIL);

		for (int i=0;i<3;i++) {
			int x=-1+i*3,h=13+i;
			var w=p.at(x,-5,1);
			platform(w,h);
			w.put(1,h,-1,PAINT);
			w.put(-1,h+2,0,Blocks.LANTERN);
		}
		p.box(5,15,-3,6,15,-2,DECK);
		p.box(5,14,-3,6,14,-3,TIMBER);
		post(p,6,-2,15);
		p.put(5,15,-2,PAINT);
		ladder(p,5,-1,16,17,Direction.NORTH);
		belfry(p);
	}

	private static void pool(KingdomLot p) {
		p.box(-10,-2,-10,10,-2,10,Blocks.STONE_BRICKS);
		p.box(-10,-1,-10,10,0,10,TOE);
		p.box(-9,-1,-9,9,0,9,Blocks.WATER);
		for (int turn=0;turn<4;turn++) {
			var w=p.at(0,0,turn);
			w.box(-9,0,10,9,0,10,Blocks.POLISHED_ANDESITE);
			for (int x=-8;x<=8;x+=4) {
				w.put(x,-2,8,Blocks.SEA_LANTERN);
				if (x!=0) w.put(x,0,10,Blocks.CHISELED_STONE_BRICKS);
			}
			w.put(10,1,10,Blocks.POLISHED_TUFF_SLAB);
			w.put(9,1,9,Blocks.LANTERN);
			w.put(9,0,9,TIMBER);
		}
	}

	private static void platform(KingdomLot w,int h) {
		w.box(0,h-1,-1,1,h-1,0,TIMBER);
		w.box(0,h,-1,1,h,0,DECK);
		post(w,-1,0,h+1);
		w.put(-1,h,0,SHOE);
		w.put(0,h,0,Blocks.STRIPPED_OAK_WOOD);
		w.corbel(0,h-2,0,Blocks.DARK_OAK_STAIRS,Direction.WEST);
	}

	private static void post(KingdomLot p,int x,int z,int h) {
		p.box(x,-1,z,x,1,z,TOE);
		p.box(x,2,z,x,h,z,LOG);
		p.put(x,2,z,SHOE);
	}

	private static void ladder(KingdomLot p,int x,int z,int lo,int hi,Direction face) {
		post(p,x,z-face.getStepZ(),hi);
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,face);
		for (int y=lo;y<=hi;y++) p.state(x,y,z,rung);
	}

	private static void belfry(KingdomLot p) {
		for (int x:new int[]{-2,2}) {
			post(p,x,-1,22);
			post(p,x,2,17);
			p.box(x,15,-1,x,16,2,TIMBER);
			p.put(x,16,-1,SHOE);
			p.put(x,21,-1,SHOE);
			p.corbel(x/2,21,-1,Blocks.DARK_OAK_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
			p.box(x,18,2,x,19,2,RAIL);
			p.put(x,20,2,Blocks.LANTERN);
		}
		p.box(-2,17,0,6,17,2,DECK);
		p.box(-2,16,0,6,16,0,LOG);
		p.box(-2,16,2,6,16,2,LOG);
		p.box(-2,17,-1,2,17,-1,DECK);
		for (int x=-1;x<=1;x++) p.across(x,18,-1,RAIL);
		for (int z=0;z<=1;z++) p.at(-2,z,1).across(0,18,0,RAIL);
		p.put(6,18,0,TIMBER);
		p.at(6,1,1).across(0,18,0,RAIL);
		p.put(6,18,2,TIMBER);
		p.box(-2,22,-1,2,22,-1,LOG);
		p.box(-3,23,-1,3,23,-1,Blocks.DARK_OAK_SLAB);
		p.put(0,22,-1,SHOE);
		p.put(0,17,0,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.workstation(0,18,0,Blocks.BELL);
		p.box(-2,23,-1,-2,26,-1,Blocks.DARK_OAK_FENCE);
		p.box(-1,25,-1,1,26,-1,Blocks.WOOL.white());
		p.box(0,25,-1,0,26,-1,PAINT);
		p.put(2,26,-1,PAINT);
		// Blue marks a clear drop from the diving board back into the basin.
		p.box(4,17,2,5,17,2,Blocks.CONCRETE.lightBlue());
		p.put(5,17,0,PAINT);
	}
}
