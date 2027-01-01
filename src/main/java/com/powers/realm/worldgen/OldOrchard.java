package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The watercourse broke above the cart track. The last grafts grew around the empty cistern. */
final class OldOrchard {
	private static final Block TILE=Blocks.DYED_TERRACOTTA.red();
	private static final Block ASH=Blocks.STONE_BRICKS;
	private static final Block LICHEN=Blocks.MOSSY_STONE_BRICKS;
	private static final Block RUBBLE=Blocks.MOSSY_COBBLESTONE;
	private static final Block CRACK=Blocks.CRACKED_STONE_BRICKS;
	private static final Block CAP=Blocks.STONE_BRICK_SLAB;
	private static final Block CHIPS=Blocks.MOSSY_COBBLESTONE_SLAB;
	private static final Block BARK=Blocks.OAK_WOOD;
	private static final Block LEAF=Blocks.OAK_LEAVES;
	private static final Block SHADE=Blocks.DARK_OAK_LEAVES;
	private static final Block TIP=Blocks.AZALEA_LEAVES;

	private OldOrchard() {}

	static void build(KingdomLot p) {
		if (!p.near(-14,-12,14,12)) return;
		track(p);
		gate(p);
		watercourse(p);
		cistern(p);
		oak(p);
	}

	private static void track(KingdomLot p) {
		// The north rut bends round the exposed root, then rejoins the old causeway.
		for(int z=-12;z<=12;z++) {
			int x=z< -6?0:z< -4?1:z<1?2:z<4?1:0;
			p.box(x-1,1,z,x+1,1,z,Blocks.AIR);
			p.put(x,0,z,z==2 || z==8?Blocks.MOSS_BLOCK:Blocks.DIRT_PATH);
			if(z!=0 && z!=5 && z!=10) p.put(x-1,0,z,Blocks.COARSE_DIRT);
			if(z< -8 || z>=-5 && z<=1 || z>=6 && z<=9) p.put(x+1,0,z,Blocks.COARSE_DIRT);
		}
		p.box(-2,0,-9,2,0,-9,LICHEN);
		p.put(-1,0,-9,CRACK);
		p.put(1,0,-9,ASH);
		p.box(-2,1,-9,2,1,-9,Blocks.AIR);
		p.put(0,1,-5,Blocks.POPPY);
		p.put(1,1,0,Blocks.SHORT_GRASS);
		p.put(-1,1,5,Blocks.FERN);
		p.put(1,1,10,Blocks.POPPY);
		p.box(3,0,-3,6,0,-3,Blocks.COARSE_DIRT);
		p.box(3,1,-3,6,1,-3,Blocks.AIR);
		p.put(4,0,-2,Blocks.DIRT_PATH);
		p.put(4,1,-2,Blocks.AIR);
	}

	private static void gate(KingdomLot p) {
		p.box(-11,1,-9,-3,1,-9,RUBBLE);
		p.box(-10,2,-9,-8,3,-9,TILE);
		p.put(-8,3,-9,CRACK);
		p.put(-7,2,-9,TILE);
		p.put(-6,2,-9,CHIPS);
		p.put(-5,1,-9,CHIPS);
		p.box(-11,1,-8,-11,1,-3,LICHEN);
		p.box(-11,2,-9,-11,3,-7,ASH);
		p.put(-11,4,-9,LICHEN);
		p.box(-11,4,-8,-9,4,-8,LEAF);
		p.box(-10,4,-9,-9,4,-9,TIP);
		p.put(-9,5,-9,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-11,2,-6,-11,2,-5,TILE);
		p.put(-11,1,-2,CHIPS);
		p.box(-12,1,-7,-12,1,-5,LEAF);
		p.box(-12,2,-7,-12,2,-6,TIP);
		p.put(-10,1,-6,Blocks.FERN);
		p.put(-9,1,-7,Blocks.AZALEA);
		p.box(-4,2,-9,-3,2,-9,LICHEN);
		p.put(-3,3,-9,Blocks.CHISELED_STONE_BRICKS);
		p.put(-3,4,-9,CAP);
		p.stair(-3,1,-10,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.SOUTH);
		p.box(3,1,-9,3,2,-9,CRACK);
		p.put(3,3,-9,CHIPS);
		p.put(4,1,-9,LICHEN);
		p.put(5,1,-9,CAP);
		p.box(7,1,-9,11,1,-9,LICHEN);
		p.box(8,2,-9,10,2,-9,TILE);
		p.put(10,3,-9,TILE);
		p.box(11,2,-9,11,3,-9,RUBBLE);
		p.box(11,1,-8,11,1,-7,RUBBLE);
		p.box(11,2,-8,11,2,-7,TIP);
		p.box(10,1,-10,12,1,-10,LEAF);
		p.put(11,2,-10,Blocks.FLOWERING_AZALEA_LEAVES);
		p.vine(10,2,-8);
		p.vine(10,3,-8);
		p.put(6,1,-10,Blocks.POPPY);
	}

	private static void pier(KingdomLot p,int x) {
		p.box(x,1,6,x,2,8,RUBBLE);
		p.box(x,3,6,x,5,8,ASH);
		p.put(x,3,6,LICHEN);
		p.put(x,4,6,Blocks.CHISELED_STONE_BRICKS);
		p.put(x,4,8,CRACK);
		p.stair(x,1,5,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.SOUTH);
		p.stair(x,1,9,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
	}

	// A simple channel with a fired clay bed and a raised lip on either side.
	private static void span(KingdomLot p,int from,int to) {
		p.box(from,6,6,to,6,8,ASH);
		p.box(from,6,7,to,6,7,TILE);
		p.box(from,7,6,to,7,6,CAP);
		p.box(from,7,8,to,7,8,Blocks.MOSSY_STONE_BRICK_SLAB);
	}

	private static void watercourse(KingdomLot p) {
		pier(p,-11);
		pier(p,-3);
		pier(p,5);
		for(int x:new int[]{-11,-3,5}) {
			for(int side:new int[]{-1,1}) {
				if(x==-11 && side<0 || x==5 && side>0) continue;
				var face=side>0?Direction.WEST:Direction.EAST;
				int a=x+side,b=a+side;
				p.box(a,4,6,a,5,8,x<0?LICHEN:CRACK);
				for(int z=6;z<=8;z++) {
					p.corbel(a,3,z,Blocks.MOSSY_STONE_BRICK_STAIRS,face);
					p.corbel(b,4,z,Blocks.STONE_BRICK_STAIRS,face);
					p.put(b,5,z,x==-11?CRACK:ASH);
				}
			}
		}
		span(p,-11,-1);
		span(p,3,5);
		p.box(-8,5,6,-6,5,8,LICHEN);
		p.put(-7,5,6,Blocks.CHISELED_STONE_BRICKS);
		p.put(-7,6,6,TILE);
		p.put(-6,7,6,Blocks.AIR);
		p.put(-1,7,6,Blocks.AIR);
		p.put(-2,6,6,CRACK);
		p.put(3,6,6,LICHEN);
		p.put(3,7,8,Blocks.AIR);
		p.box(-11,7,7,-9,7,7,LEAF);
		p.box(-12,7,7,-11,8,7,TIP);
		p.box(-11,7,8,-10,7,8,LEAF);
		for(int y=7;y>=3;y--) p.vine(-10,y,9);
		for(int y=5;y>=3;y--) p.vine(-6,y,9);
		p.box(-12,1,5,-12,1,8,TIP);
		p.put(-11,1,4,Blocks.FLOWERING_AZALEA);
		p.box(-4,1,5,-4,1,7,LEAF);
		p.put(-4,2,6,TIP);
		// Opposite fracture faces, with the keystone and a piece of channel below.
		p.put(-2,1,6,CHIPS);
		p.put(-2,1,7,CRACK);
		p.put(-2,1,8,TILE);
		p.put(-1,1,8,CAP);
		p.put(-2,1,9,Blocks.FERN);
		p.put(2,1,7,LICHEN);
		p.put(2,1,6,CHIPS);
		p.put(3,1,7,TILE);
		p.put(3,2,7,Blocks.MOSS_CARPET);
		p.put(3,1,8,CAP);
		p.put(4,1,9,Blocks.FLOWERING_AZALEA);
	}

	private static void cistern(KingdomLot p) {
		// A dry spillway beneath the eastern abutment, breached on the north.
		p.box(6,1,6,7,5,8,LICHEN);
		p.box(6,3,6,6,5,6,TILE);
		span(p,6,7);
		p.box(7,1,5,7,4,5,ASH);
		p.put(7,5,5,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.stair(7,1,4,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
		p.box(8,1,3,12,1,3,LICHEN);
		p.box(8,1,0,8,1,2,ASH);
		p.box(12,1,0,12,1,2,RUBBLE);
		p.put(9,1,0,CHIPS);
		p.put(11,1,0,CAP);
		p.box(9,0,1,11,0,2,Blocks.CLAY);
		p.box(9,1,1,11,1,2,Blocks.AIR);
		p.put(9,0,2,Blocks.PACKED_MUD);
		p.put(11,0,1,Blocks.MOSS_BLOCK);
		p.put(11,1,1,Blocks.FERN);
		p.put(10,1,3,TILE);
		p.box(10,1,4,10,1,6,RUBBLE);
		p.put(10,2,5,CHIPS);
		p.put(9,1,5,TILE);
		p.put(12,2,3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(11,1,4,13,1,4,LEAF);
		p.box(12,2,4,13,2,4,TIP);
		p.box(6,1,-6,6,1,-5,Blocks.MOSS_BLOCK);
		p.put(6,2,-5,Blocks.AZALEA);
		p.box(7,1,-5,11,1,-5,RUBBLE);
		p.box(8,2,-5,9,2,-5,TILE);
		p.put(10,2,-5,CHIPS);
		p.put(7,1,-4,Blocks.POPPY);
		p.put(8,1,-2,Blocks.FLOWERING_AZALEA);
		p.put(11,1,-3,Blocks.AZALEA);
	}

	private static void oak(KingdomLot p) {
		p.box(-8,0,0,-4,0,3,Blocks.ROOTED_DIRT);
		p.box(-8,1,0,-4,1,3,Blocks.AIR);
		p.box(-7,1,1,-5,2,2,BARK);
		p.box(-6,3,1,-5,5,2,Blocks.OAK_LOG);
		p.box(-5,5,0,-4,7,1,BARK);
		p.box(-4,7,0,-3,9,0,BARK);
		p.box(-6,1,-1,-6,1,0,BARK);
		p.box(-8,1,1,-8,1,2,BARK);
		p.stair(-9,1,1,Blocks.OAK_STAIRS,Direction.EAST);
		p.stair(-4,1,2,Blocks.OAK_STAIRS,Direction.WEST);
		p.stair(-6,1,3,Blocks.OAK_STAIRS,Direction.NORTH);
		p.put(-7,1,3,Blocks.AZALEA);
		p.put(-5,1,3,Blocks.MOSS_CARPET);
		p.put(-8,1,0,Blocks.FERN);
		p.put(-5,1,-1,Blocks.POPPY);

		// The oldest limb reaches across the track. The other fork rests on the aqueduct.
		p.box(-3,8,-1,0,8,-1,BARK);
		p.box(0,8,-2,0,9,-1,BARK);
		p.box(0,9,-2,2,9,-2,BARK);
		p.box(2,9,-3,2,10,-2,BARK);
		p.box(-5,6,2,-5,6,4,BARK);
		p.box(-6,6,4,-5,8,4,BARK);
		p.box(-7,8,4,-6,8,6,BARK);
		p.box(-7,5,0,-6,5,0,BARK);
		p.box(-9,5,0,-8,6,0,BARK);
		p.box(-9,6,-2,-9,7,0,BARK);
		p.box(-10,7,-2,-9,7,-2,BARK);
		p.box(-4,9,-3,-4,9,0,BARK);
		p.box(-5,9,-3,-4,11,-3,BARK);
		p.box(-3,10,0,-3,11,0,BARK);

		crown(p,-10,8,-2,SHADE);
		crown(p,-5,12,-3,LEAF);
		crown(p,-3,12,0,LEAF);
		crown(p,2,11,-3,TIP);
		crown(p,-7,9,5,SHADE);
		p.box(-1,9,-1,0,10,0,LEAF);
		p.box(0,10,-2,1,10,-2,LEAF);
		p.box(-9,8,0,-8,9,1,SHADE);
		p.box(-7,8,2,-6,8,3,LEAF);
		p.box(-12,7,-3,-12,7,-2,TIP);
		p.put(-12,6,-2,LEAF);
		p.put(-5,13,-3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(3,12,-3,Blocks.FLOWERING_AZALEA_LEAVES);
		for(int y=8;y>=5;y--) p.vine(-9,y,2);
		for(int y=6;y>=3;y--) p.vine(-12,y,-1);
	}

	private static void crown(KingdomLot p,int x,int y,int z,Block leaf) {
		p.box(x-2,y,z-1,x+2,y,z+1,leaf);
		p.box(x-1,y,z-2,x+1,y,z+2,leaf);
		p.box(x-1,y+1,z-1,x+1,y+1,z,LEAF);
		p.box(x+1,y-1,z,x+2,y-1,z+1,SHADE);
		p.put(x-1,y,z+2,TIP);
		p.put(x+2,y,z-1,TIP);
	}
}
