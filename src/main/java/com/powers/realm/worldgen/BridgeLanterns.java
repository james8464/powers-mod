package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** Across the water these read as beacons. From the road their backs
 * show how each city hangs and tends its lights. Positive Z is outboard. */
final class BridgeLanterns {
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block VERDIGRIS=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block IRON=Blocks.POLISHED_BLACKSTONE;
	private static final Block TILE=Blocks.DEEPSLATE_TILES;
	private static final Block STRUT=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block DARK=Blocks.DARK_OAK_WOOD;
	private static final Block GOLD=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block LEAF=Blocks.AZALEA_LEAVES;
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ;

	private BridgeLanterns() {}

	private static Direction inward(int s) {
		return s<0?Direction.EAST:Direction.WEST;
	}

	private static void frame(KingdomLot p,HouseStyle m,int h) {
		p.put(0,1,0,m.foot());
		p.put(0,2,0,m.post());
		p.box(0,3,0,0,h-2,0,m.post());
		p.put(0,h-1,0,m.roof());
		p.put(0,h,0,p.c.lamp);
		for (int i=0;i<4;i++) p.at(0,0,i).shutter(0,h,1,m.screen());
		p.put(0,h+1,0,m.ridge());
	}

	/** Four lower lamps mark the fixed ends of each of the two spans. */
	static void bank(KingdomLot p,HouseStyle m) {
		if (!p.near(-2,-2,2,1)) return;
		frame(p,m,6);
		switch (p.c.index) {
			case 0 -> {
				p.put(0,2,0,IRON);
				p.put(0,3,0,Blocks.CHISELED_POLISHED_BLACKSTONE);
				p.put(0,5,0,SEAL);
				for (int s:SIDES) {
					p.corbel(s,4,0,Blocks.POLISHED_BLACKSTONE_STAIRS,inward(s));
					p.stair(s,5,0,m.tile(),inward(s).getOpposite());
				}
			}
			case 1 -> {
				p.put(0,2,0,SEAL);
				p.put(0,3,0,Blocks.CHISELED_SANDSTONE);
				for (int s:SIDES) {
					p.stair(s,2,0,m.stair(),inward(s));
					p.corbel(s,5,0,m.tile(),inward(s));
					p.put(s,7,0,m.ridge());
				}
				p.put(0,7,0,m.roof());
			}
			case 2 -> {
				p.box(0,3,0,0,4,0,Blocks.CHISELED_SANDSTONE);
				p.put(0,5,0,BRASS);
				p.put(0,7,0,Blocks.SMOOTH_SANDSTONE_SLAB);
				p.corbel(0,4,-1,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.SOUTH);
				p.put(0,5,-1,GOLD);
			}
			case 3 -> {
				p.put(0,2,0,STRUT);
				p.stair(0,1,-1,m.stair(),Direction.SOUTH);
				p.corbel(-1,4,0,m.stair(),Direction.EAST);
				p.put(-1,5,0,STRUT);
				p.put(-2,5,0,LEAF);
				p.put(-1,5,-1,Blocks.FLOWERING_AZALEA_LEAVES);
				p.put(1,7,0,LEAF);
				p.put(1,6,1,LEAF);
				p.put(1,7,1,Blocks.OAK_LEAVES);
				p.put(0,7,0,m.roof());
			}
			case 4 -> {
				p.put(0,2,0,VERDIGRIS);
				p.box(0,3,0,0,4,0,Blocks.DARK_PRISMARINE);
				for (int s:SIDES) {
					p.corbel(s,4,0,Blocks.QUARTZ_STAIRS,inward(s));
					p.put(s,5,0,m.ridge());
				}
				p.put(0,5,0,WHITE);
			}
			case 5 -> {
				p.box(0,3,0,0,4,0,Blocks.DEEPSLATE_TILE_WALL);
				p.put(0,5,0,SEAL);
				p.put(0,6,-1,p.c.glass);
				p.put(0,6,1,p.c.glass);
				p.put(0,7,0,TILE);
				p.put(0,8,0,Blocks.END_ROD);
			}
		}
	}

	static void pier(KingdomLot p,HouseStyle m,boolean sword) {
		if (!p.near(-4,-4,4,1)) return;
		frame(p,m,8);
		switch (p.c.index) {
			case 0 -> hearth(p,m);
			case 1 -> awning(p,m);
			case 2 -> pipes(p,sword);
			case 3 -> bough(p,m);
			case 4 -> davit(p,m);
			case 5 -> orrery(p,m);
		}
	}

	// A shield turned out over the water. The brick horns on the sides
	// carry the glow of the forge without an open flame over the road.
	private static void hearth(KingdomLot p,HouseStyle m) {
		p.box(-1,1,0,1,3,0,IRON);
		p.box(0,2,0,0,6,0,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(0,3,1,0,5,1,m.roof());
		p.put(0,4,1,SEAL);
		p.put(0,1,-1,IRON);
		p.put(0,2,-1,SEAL);
		p.stair(0,3,-1,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.SOUTH);
		p.put(0,7,0,p.c.lamp);
		p.put(0,7,-1,p.c.glass);
		for (int s:SIDES) {
			p.stair(s,4,0,Blocks.POLISHED_BLACKSTONE_STAIRS,inward(s));
			p.corbel(s,5,0,Blocks.POLISHED_BLACKSTONE_STAIRS,inward(s));
			p.put(s,6,0,SEAL);
			p.put(s,7,0,IRON);
			p.put(s,4,1,m.roof());
			p.put(s,5,1,Blocks.RED_NETHER_BRICK_SLAB);
			p.put(2*s,6,0,m.roof());
			p.put(2*s,7,0,m.roof());
			p.stair(2*s,8,0,m.tile(),inward(s).getOpposite());
			p.put(3*s,7,0,m.ridge());
			p.hanging(2*s,5,0);
		}
	}

	// A short, scalloped awning over the cloth inspectors' ledge.
	private static void awning(KingdomLot p,HouseStyle m) {
		p.box(0,1,-1,0,2,-1,Blocks.CUT_SANDSTONE);
		p.put(0,3,-1,Blocks.CHISELED_SANDSTONE);
		p.put(0,4,0,SEAL);
		p.put(0,6,0,m.roof());
		p.box(0,6,-3,0,6,-1,COPPER);
		p.corbel(0,5,-1,m.stair(),Direction.SOUTH);
		p.put(0,7,-1,m.ridge());
		for (int s:SIDES) {
			p.box(s,1,0,s,4,0,m.lower());
			p.put(s,4,0,BRASS);
			p.put(s,5,0,m.roof());
			p.box(s,6,-1,s,6,0,m.roof());
			p.box(s,6,-3,s,6,-2,s<0?Blocks.DYED_TERRACOTTA.orange():Blocks.SMOOTH_SANDSTONE);
			p.put(s,5,-3,s<0?m.post():m.lower());
			p.put(s,5,-1,m.post());
			p.corbel(2*s,5,0,m.tile(),inward(s));
			p.put(2*s,6,0,VERDIGRIS);
			p.box(2*s,6,-3,2*s,6,-1,m.ridge());
			p.put(2*s,4,0,Blocks.IRON_CHAIN);
			p.hanging(2*s,3,0);
			p.stair(s,1,-2,m.stair(),Direction.SOUTH);
		}
		p.hanging(0,5,-3);
	}

	// Three ranks of pipes echo the organ at the keep. At the Sword
	// Gate the outer rank gives way to the two covered galleries.
	private static void pipes(KingdomLot p,boolean sword) {
		p.box(0,3,0,0,6,0,Blocks.SMOOTH_SANDSTONE);
		p.put(0,4,-1,SEAL);
		p.put(0,7,0,BRASS);
		p.put(0,9,0,Blocks.SMOOTH_SANDSTONE_SLAB);
		for (int s:SIDES) {
			int top=s<0?5:6;
			p.box(s,1,0,s,top,0,Blocks.CUT_SANDSTONE);
			p.put(s,3,0,GOLD);
			p.put(s,top,0,BRASS);
			p.put(s,top+1,0,Blocks.SMOOTH_SANDSTONE_SLAB);
			p.put(s,top-1,-1,p.c.lamp);
			p.corbel(s,top-2,-1,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.SOUTH);
			if (sword) continue;
			p.box(2*s,2,0,2*s,top-2,0,Blocks.SMOOTH_SANDSTONE);
			p.put(2*s,top-1,0,COPPER);
			p.stair(2*s,top,0,Blocks.SANDSTONE_STAIRS,inward(s));
			p.stair(s,1,-1,Blocks.SANDSTONE_STAIRS,Direction.SOUTH);
			p.corbel(s,3,1,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
			p.put(s,4,1,Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		if (!sword) {
			p.put(0,1,-1,GOLD);
			p.put(0,2,-1,Blocks.CHISELED_SANDSTONE);
			p.put(0,3,-1,Blocks.OCHRE_FROGLIGHT);
		}
	}

	// The old graft survived a split. The rail on the left still
	// supports the crook where the orchard keeper trained a new limb.
	private static void bough(KingdomLot p,HouseStyle m) {
		p.box(0,1,-1,0,3,-1,m.post());
		p.stair(0,1,-2,m.stair(),Direction.SOUTH);
		p.box(-1,1,0,-1,4,0,STRUT);
		p.put(-1,5,0,m.post());
		p.put(-1,4,-1,m.post());
		p.box(-3,5,-1,-1,5,-1,m.post());
		p.corbel(-2,4,-1,m.stair(),Direction.EAST);
		p.put(-3,4,-1,Blocks.IRON_CHAIN);
		p.hanging(-3,3,-1);
		p.box(1,5,0,1,6,0,m.post());
		p.box(1,6,-1,2,6,-1,STRUT);
		p.box(2,6,-2,3,6,-2,STRUT);
		p.put(2,5,-2,Blocks.IRON_CHAIN);
		p.hanging(2,4,-2);
		p.box(0,7,-3,0,7,0,m.post());
		p.corbel(0,6,-1,m.stair(),Direction.SOUTH);
		p.put(0,7,-3,m.roof());
		p.hanging(0,6,-3);
		// Individual puts mark leaves persistent on a bare chunk canvas.
		for (int x=-4;x<=-1;x++) {
			p.put(x,6,-1,LEAF);
			p.put(x,6,0,x==-4?Blocks.OAK_LEAVES:LEAF);
			if (x< -1) p.put(x,6,-2,x==-3?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
		}
		p.put(-4,5,-1,LEAF);
		p.put(-2,7,-1,Blocks.OAK_LEAVES);
		p.put(-1,7,-1,LEAF);
		p.put(-2,7,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-1,6,1,LEAF);
		for (int x=1;x<=3;x++) {
			p.put(x,7,-1,LEAF);
			p.put(x,7,-2,x==1?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
			p.put(x,7,-3,Blocks.OAK_LEAVES);
		}
		p.put(2,8,-1,Blocks.OAK_LEAVES);
		p.put(3,6,-1,LEAF);
		p.put(3,5,-1,LEAF);
		p.put(4,6,-1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,6,0,LEAF);
		p.put(0,7,-4,LEAF);
	}

	// A weathered boat crane, its two lines now carrying fog lights.
	private static void davit(KingdomLot p,HouseStyle m) {
		p.box(-1,1,0,1,2,0,Blocks.DARK_PRISMARINE);
		p.put(0,2,-1,VERDIGRIS);
		p.put(0,1,-1,Blocks.PRISMARINE_BRICKS);
		p.put(0,3,-1,Blocks.DARK_PRISMARINE_SLAB);
		p.put(0,4,0,VERDIGRIS);
		p.box(-3,6,0,3,6,0,DARK);
		p.put(0,6,0,VERDIGRIS);
		p.put(0,7,0,WHITE);
		for (int s:SIDES) {
			p.stair(s,3,0,Blocks.QUARTZ_STAIRS,inward(s));
			p.corbel(s,5,0,m.stair(),inward(s));
			p.put(s,7,0,m.roof());
			p.stair(2*s,7,0,m.tile(),inward(s));
			p.put(3*s,7,0,m.ridge());
			p.put(3*s,6,0,VERDIGRIS);
			p.box(3*s,s<0?4:5,0,3*s,5,0,Blocks.IRON_CHAIN);
			p.hanging(3*s,s<0?3:4,0);
			p.put(s,2,-1,m.slab());
			p.put(s,1,-1,STRUT);
		}
		p.put(0,8,-1,p.c.glass);
		p.put(0,8,1,p.c.glass);
		p.box(0,6,-2,0,6,-1,DARK);
		p.corbel(0,5,-1,m.stair(),Direction.SOUTH);
		p.put(0,7,-2,m.ridge());
		p.put(0,7,-1,m.roof());
		p.hanging(0,5,-2);
	}

	// A freestanding meridian ring. The star stays in view through
	// the pivot, both from the carriageway and from the moat.
	private static void orrery(KingdomLot p,HouseStyle m) {
		p.box(-1,1,0,1,2,0,TILE);
		p.box(-1,3,0,1,3,0,COPPER);
		p.put(0,4,0,Blocks.IRON_CHAIN);
		p.put(0,5,0,p.c.lamp);
		p.put(0,5,1,p.c.glass);
		p.put(0,5,-1,p.c.glass);
		p.put(0,6,0,Blocks.IRON_CHAIN);
		p.put(0,7,0,SEAL);
		p.put(0,8,-1,p.c.glass);
		p.put(0,8,1,p.c.glass);
		p.put(0,2,-1,SEAL);
		p.put(0,1,-1,TILE);
		p.put(0,3,-1,m.ridge());
		for (int s:SIDES) {
			p.stair(s,4,0,m.tile(),inward(s).getOpposite());
			p.put(s,7,0,COPPER);
			p.corbel(s,6,0,m.tile(),inward(s).getOpposite());
			p.box(2*s,4,0,2*s,6,0,TILE);
			p.put(2*s,5,0,SEAL);
			p.stair(2*s,7,0,m.tile(),inward(s));
			p.corbel(2*s,3,0,m.tile(),inward(s));
			p.put(3*s,5,0,Blocks.CALCITE);
			p.put(3*s,6,0,Blocks.END_ROD);
			p.put(s,2,-1,m.slab());
			p.put(s,1,-1,m.foot());
		}
	}
}
