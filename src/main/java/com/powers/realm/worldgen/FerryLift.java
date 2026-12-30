package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Two glass springs carry swimmers from the lanes to the aqueduct. */
final class FerryLift {
	private static final Block PALE=Blocks.POLISHED_DIORITE, GREY=Blocks.SMOOTH_STONE;
	private static final Block STEP=Blocks.POLISHED_DIORITE_STAIRS, SEAL=Blocks.CHISELED_STONE_BRICKS;
	private static final Block GLASS=Blocks.STAINED_GLASS.lightBlue(), JADE=Blocks.STAINED_GLASS.cyan();
	private static final Block BRONZE=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PATINA=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block CURL=Blocks.CUT_COPPER_STAIRS.waxed().weathered();
	private static final Block DOOR=Blocks.COPPER_DOOR.waxed().weathered();

	private FerryLift() {}

	static void paint(KingdomCanvas c) {
		if (c.near(18,-49,22,-45)) spring(c,20,-47,SOUTH);
		if (c.near(-22,45,-18,49)) spring(c,-20,47,NORTH);
	}

	private static void spring(KingdomCanvas c,int x,int z,Direction entrance) {
		boolean dawn=entrance==SOUTH;
		var p=new KingdomLot(c,x,z,dawn?0:2);
		// Leave a level walk round all four sides, including under the overhangs.
		p.box(-2,1,-2,2,3,2,Blocks.AIR);
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			boolean front=turn==0, flank=(turn&1)==1;
			sill(face,front,flank);
			upright(face);
			// The tall windows turn the corners in unbroken strips between collars.
			face.box(0,front?3:1,1,0,31,1,GLASS);
			face.put(0,4,1,Blocks.SEA_LANTERN);
			face.put(0,27,1,flank?JADE:Blocks.SEA_LANTERN);
			if (flank) reed(face,dawn?1:-1);
			else lantern(face,dawn);
			capital(face,flank);
		}

		// A hinged copper leaf stops flow even when open. No sign entity or
		// waterlogged trapdoor occupies the space where the player steps in.
		var open=DOOR.defaultBlockState().setValue(DoorBlock.FACING,entrance)
				.setValue(DoorBlock.HINGE,dawn?DoorHingeSide.LEFT:DoorHingeSide.RIGHT)
				.setValue(DoorBlock.OPEN,true);
		int threshold=z+entrance.getStepZ();
		c.state(x,1,threshold,open.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
		c.state(x,2,threshold,open.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		c.put(x,0,z,Blocks.SOUL_SAND);
		// Direct chunk painting never ticks the soul sand. The trough continues
		// the upward current from 32 to the surface.
		var water=Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN,false);
		for (int y=1;y<=31;y++) c.state(x,y,z,water);
	}

	// Each face owns the right corner. The entrance has a copper footprint
	// and a clear opening beneath the two inward-facing springers.
	private static void sill(KingdomLot p,boolean front,boolean flank) {
		p.put(0,0,1,PALE);
		p.put(1,0,1,Blocks.POLISHED_TUFF);
		p.put(2,0,2,Blocks.ANDESITE);
		p.put(0,0,2,front?BRONZE:flank?Blocks.STONE_BRICKS:SEAL);
		p.put(-1,0,2,front?GREY:Blocks.POLISHED_ANDESITE);
		p.put(1,0,2,front?GREY:Blocks.POLISHED_ANDESITE);
		p.corbel(-1,3,2,STEP,NORTH);
		p.corbel(1,3,2,STEP,NORTH);
		p.put(0,4,2,front?JADE:GLASS);
		for (int side:CrownLandmarks.SIDES) {
			p.put(side,4,2,front?PALE:GREY);
			p.stair(side,5,2,STEP,side<0?EAST:WEST);
		}
		p.put(0,5,2,front?SEAL:Blocks.POLISHED_ANDESITE);
		p.stair(0,6,2,front?CURL:STEP,NORTH);
	}

	private static void upright(KingdomLot p) {
		p.put(1,1,1,Blocks.CHISELED_TUFF_BRICKS);
		p.put(1,2,1,PALE);
		p.put(1,3,1,SEAL);
		p.box(1,4,1,1,5,1,GREY);
		p.put(1,6,1,BRONZE);
		p.put(1,7,1,PALE);
		p.box(1,8,1,1,12,1,Blocks.POLISHED_CALCITE_WALL);
		p.box(1,13,1,1,16,1,PALE);
		p.put(1,17,1,PATINA);
		p.box(1,18,1,1,23,1,Blocks.POLISHED_CALCITE_WALL);
		p.put(1,24,1,PALE);
		p.put(1,25,1,BRONZE);
		p.box(1,26,1,1,30,1,GREY);
		p.put(1,31,1,PALE);
	}

	// A warm five-point bud towards Red, a split blue lily towards Tidehaven.
	private static void lantern(KingdomLot p,boolean dawn) {
		Block petal=dawn?Blocks.STAINED_GLASS.orange():JADE;
		p.corbel(0,12,2,CURL,NORTH);
		p.put(0,13,2,PATINA);
		p.put(0,14,2,petal);
		p.put(0,15,1,Blocks.SEA_LANTERN);
		p.put(0,15,2,dawn?Blocks.STAINED_GLASS.yellow():Blocks.GLASS);
		p.put(0,16,2,dawn?petal:PATINA);
		for (int s:CrownLandmarks.SIDES) {
			p.corbel(s,14,2,CURL,s<0?EAST:WEST);
			p.put(s,15,2,petal);
			if (dawn) p.stair(s,16,2,CURL,s<0?EAST:WEST);
			else {
				p.put(s,16,2,GLASS);
				p.stair(s,17,2,CURL,NORTH);
			}
		}
		if (dawn) p.stair(0,17,2,CURL,NORTH);
	}

	private static void reed(KingdomLot p,int s) {
		p.corbel(-s,13,2,CURL,NORTH);
		p.put(-s,14,2,PATINA);
		p.stair(-s,15,2,CURL,s>0?EAST:WEST);
		p.put(0,15,2,BRONZE);
		p.corbel(s,15,2,CURL,s>0?WEST:EAST);
		p.put(s,16,2,PATINA);
		p.stair(s,17,2,CURL,NORTH);
	}

	private static void capital(KingdomLot p,boolean flank) {
		for (int s:CrownLandmarks.SIDES) {
			p.corbel(s,25,2,STEP,NORTH);
			p.put(s,26,2,GREY);
			p.put(s,27,2,PALE);
			p.put(s,28,2,SEAL);
			p.put(s,29,2,PALE);
			p.put(s,30,2,Blocks.POLISHED_ANDESITE);
			p.put(s,31,2,GREY);
		}
		p.corbel(0,28,2,flank?STEP:CURL,NORTH);
		p.put(0,29,2,flank?PALE:BRONZE);
		p.put(0,30,2,Blocks.POLISHED_ANDESITE);
		p.put(0,31,2,GREY);
		p.corbel(2,29,2,STEP,NORTH);
		p.put(2,30,2,Blocks.POLISHED_ANDESITE);
		p.put(2,31,2,PALE);
	}
}
