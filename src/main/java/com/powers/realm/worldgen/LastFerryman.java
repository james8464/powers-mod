package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER_SLAB;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER_STAIRS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POTTED_AZURE_BLUET;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;

/** The keeper of the south arcade. The light is offered towards the landing.
 * The village track bends under his feet between Green and Heartway. */
final class LastFerryman {
	private static final Block PALE=SMOOTH_QUARTZ, CREASE=POLISHED_DIORITE, EDGE=QUARTZ_STAIRS;
	private static final Block SHADOW=CONCRETE.white(), HOLLOW=POLISHED_BLACKSTONE;
	private static final Block BRONZE=CUT_COPPER.waxed().exposed(), SEA=CUT_COPPER.waxed().weathered();
	private static final Block RIVET=CHISELED_COPPER.waxed().exposed();
	private static final Block LIP=CUT_COPPER_SLAB.waxed().exposed();

	private LastFerryman() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(7,33,23,43)) return;
		var p=new KingdomLot(c,0,0,0);
		bridge(p);
		mantle(p);
		sleeves(p);
		cowl(p);
		oar(p);
		light(p);
	}

	private static void bridge(KingdomLot p) {
		// The hearth ends at z=35. The centre of the passage shifts two blocks
		// on the way to the arch in the curtain wall. Keep a three-wide clear floor.
		int[] west={11,11,12,12,13,14,14}, east={19,21,21,20,20,20,20};
		for (int z=36;z<=42;z++) {
			int i=z-36, mid=15+Math.min(2,i/2), l=west[i], r=east[i];
			p.box(l,0,z,r,0,z,POLISHED_TUFF);
			p.box(l,1,z,r,3,z,TUFF_BRICKS);
			p.box(l,4,z,r,4,z,STONE_BRICKS);
			p.box(l,5,z,r,5,z,POLISHED_ANDESITE);
			p.box(mid-1,0,z,mid+1,0,z,ANDESITE);
			p.box(mid-1,1,z,mid+1,4,z,AIR);
			for (int s : new int[]{-1,1}) {
				int end=s<0 ? l : r;
				p.stair(end,1,z,MOSSY_STONE_BRICK_STAIRS,s<0 ? EAST : WEST);
				p.box(end,2,z,end,3,z,AIR);
				p.corbel(end,4,z,STONE_BRICK_STAIRS,s<0 ? EAST : WEST);
				p.corbel(mid+s,4,z,TUFF_BRICK_STAIRS,s<0 ? WEST : EAST);
				if (z==36 || z==42) {
					p.box(mid+2*s,1,z,mid+2*s,3,z,STONE_BRICKS);
					p.put(mid+2*s,1,z,MOSSY_STONE_BRICKS);
					p.put(mid+2*s,3,z,CHISELED_TUFF_BRICKS);
				}
			}
			p.put(mid,5,z,z==39 ? OCHRE_FROGLIGHT : z==36 || z==42 ? RIVET : CHISELED_STONE_BRICKS);
		}
		// A recessed votive light on the west side of the passage.
		p.box(12,1,38,12,3,39,MOSSY_STONE_BRICKS);
		p.box(13,2,38,14,3,39,AIR);
		p.box(14,1,38,14,1,39,AIR);
		p.put(12,2,38,RIVET);
		p.put(13,1,38,SEA);
		p.put(13,2,38,LANTERN);
		p.put(13,1,39,CHISELED_STONE_BRICKS);
		p.put(13,2,39,POTTED_AZURE_BLUET);
		p.stair(12,1,36,MOSSY_STONE_BRICK_STAIRS,SOUTH);
		p.stair(18,1,36,STONE_BRICK_STAIRS,SOUTH);
		p.put(11,2,37,AZALEA_LEAVES);
		p.put(20,2,41,MOSSY_COBBLESTONE);
		p.put(20,3,41,MOSS_CARPET);
	}

	// Front edge of each course from hem to waist. The right pleat falls behind
	// the floating Green jewel at (18,10,37), the left turns over the leading foot.
	private static final int[][] FOLDS={
			{40,38,38,37,39,39,40,39,40},
			{40,39,37,38,39,39,40,39,40},
			{40,39,38,38,39,39,40,39, 0},
			{ 0,39,38,39,38,39,40,39, 0},
			{ 0,40,38,39,38,39,40,39, 0},
			{ 0,40,39,38,38,39,40,39, 0},
			{ 0, 0,39,38,39,39,39,40, 0},
			{ 0, 0,39,38,39,38,39, 0, 0},
			{ 0, 0,39,39,38,38,39, 0, 0}
	};

	private static void mantle(KingdomLot p) {
		for (int row=0;row<FOLDS.length;row++) {
			for (int i=0;i<FOLDS[row].length;i++) {
				int z=FOLDS[row][i], x=12+i, y=6+row;
				if (z==0) continue;
				int back=x<=13 || x==20 || row>=6 ? 41 : 42;
				p.box(x,y,z,x,y,back,SHADOW);
				if (x==15 || x==18 || x==13) p.put(x,y,back,CALCITE);
				else if (x==17 && row<6) p.put(x,y,back,QUARTZ_PILLAR);
				if (row>0 && z<FOLDS[row-1][i]) p.corbel(x,y,z,EDGE,SOUTH);
				else if (row+1<FOLDS.length && z<FOLDS[row+1][i]) p.stair(x,y,z,EDGE,SOUTH);
				else p.put(x,y,z,z<39 || x==19 ? PALE : x==13 || x==18 ? CREASE : CALCITE);
			}
		}
		p.box(13,6,36,14,6,37,SMOOTH_QUARTZ_SLAB);
		p.stair(15,6,36,EDGE,SOUTH);
		p.box(14,15,38,18,15,41,CREASE);
		p.box(13,16,39,19,20,41,SHADOW);
		p.box(14,16,38,18,20,39,PALE);
		p.box(13,19,38,19,20,40,CALCITE);
		p.box(15,17,37,16,20,38,SMOOTH_QUARTZ);
		// Clasp, folded sash, and the two unequal lengths of cord at the hip.
		p.put(16,20,36,RIVET);
		p.put(16,19,36,SEA);
		for (int i=0;i<4;i++) {
			p.stair(13+i,18-i,37,EDGE,WEST);
			p.stair(18-i,19-i,37,SMOOTH_QUARTZ_STAIRS,EAST);
		}
		p.put(14,15,37,BRONZE);
		p.box(14,12,37,14,14,37,IRON_CHAIN);
		p.put(14,11,37,SEA);
		p.box(15,14,37,15,15,37,BRONZE);
		p.box(14,18,42,18,21,42,PALE);
		p.box(15,15,42,16,17,42,CALCITE);
		p.stair(16,18,43,EDGE,NORTH);
	}

	private static void sleeves(KingdomLot p) {
		// Deep bell sleeves. One elbow drops below the raised, open palm.
		p.box(12,17,38,14,21,40,PALE);
		p.box(11,15,38,13,18,40,CALCITE);
		p.box(11,14,38,12,15,39,CREASE);
		p.box(11,16,36,12,18,38,SHADOW);
		p.box(10,17,36,11,18,38,PALE);
		p.corbel(12,14,37,EDGE,SOUTH);
		p.corbel(11,15,37,EDGE,SOUTH);
		p.stair(11,19,38,EDGE,EAST);
		p.stair(12,22,39,EDGE,EAST);
		p.box(10,17,36,11,17,36,BRONZE);
		p.box(9,18,35,11,18,36,PALE);
		p.stair(9,18,34,EDGE,SOUTH);
		p.corbel(10,17,35,EDGE,SOUTH);
		// Closed hand, thumb and cuff around the upright shaft.
		p.box(18,17,39,20,21,40,PALE);
		p.box(19,15,38,20,19,39,CALCITE);
		p.box(20,16,37,21,18,38,CREASE);
		p.corbel(19,14,38,EDGE,WEST);
		p.stair(20,21,39,EDGE,WEST);
		p.stair(19,22,40,EDGE,WEST);
		p.box(20,17,37,21,17,38,BRONZE);
		p.box(20,18,36,21,19,37,PALE);
		p.stair(20,19,36,EDGE,EAST);
		p.put(22,18,37,QUARTZ_SLAB);
	}

	private static void cowl(KingdomLot p) {
		// A forward-leaning hood with a deep reveal. Only the eyes catch the lamplight.
		p.box(14,21,37,18,26,41,CALCITE);
		p.box(13,22,37,17,27,40,PALE);
		p.box(13,23,37,17,26,37,HOLLOW);
		p.box(14,23,36,16,25,36,AIR);
		for (int eye : new int[]{14,16}) {
			p.put(eye,24,37,OCHRE_FROGLIGHT);
			p.put(eye,24,36,STAINED_GLASS.orange());
		}
		p.box(14,22,36,16,22,36,CREASE);
		p.stair(15,22,35,EDGE,SOUTH);
		for (int s : new int[]{-1,1}) {
			int edge=15+2*s;
			p.box(edge,22,36,edge,26,36,PALE);
			p.stair(edge,23,35,EDGE,SOUTH);
			p.corbel(edge,25,35,EDGE,SOUTH);
			p.box(15+3*s,21,37,15+3*s,25,39,CALCITE);
			p.stair(15+3*s,26,38,EDGE,s<0 ? EAST : WEST);
			p.corbel(15+3*s,21,36,EDGE,SOUTH);
		}
		p.box(14,26,35,16,26,36,PALE);
		p.box(14,27,36,16,27,40,PALE);
		p.box(14,28,37,17,28,40,CALCITE);
		p.box(15,29,38,16,29,40,PALE);
		p.box(15,30,39,16,30,40,SMOOTH_QUARTZ_SLAB);
		p.box(15,26,41,17,27,42,SHADOW);
		p.box(16,28,41,17,28,41,CREASE);
		p.put(17,27,42,CHISELED_QUARTZ_BLOCK);
		p.box(17,23,42,17,26,42,QUARTZ_PILLAR);
		p.put(17,22,42,RIVET);
	}

	private static void oar(KingdomLot p) {
		p.put(21,6,37,SEA);
		p.box(21,7,37,21,17,37,BRONZE);
		p.box(21,20,37,21,23,37,BRONZE);
		p.put(21,21,37,RIVET);
		// The rubbed central rib stays bright. Verdigris gathers along the blade.
		p.box(20,24,37,22,27,37,SEA);
		p.box(21,23,36,21,27,36,BRONZE);
		p.box(22,25,37,23,27,37,CUT_COPPER.waxed().oxidized());
		p.stair(20,28,37,CUT_COPPER_STAIRS.waxed().weathered(),EAST);
		p.box(21,28,37,23,28,37,CUT_COPPER_SLAB.waxed().weathered());
		p.corbel(22,23,37,CUT_COPPER_STAIRS.waxed().weathered(),WEST);
	}

	private static final Block[] GLASS_LIGHTS={STAINED_GLASS.red(),STAINED_GLASS.orange(),STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(),STAINED_GLASS.lightBlue(),STAINED_GLASS.blue(),STAINED_GLASS.purple()};

	private static void light(KingdomLot p) {
		// Seven panes surround one white wick. Carry the coloured light round the sides.
		p.box(7,19,33,11,19,37,BRONZE);
		p.box(8,19,34,10,19,36,OCHRE_FROGLIGHT);
		p.box(8,20,34,10,22,36,PEARLESCENT_FROGLIGHT);
		int[][] panes={{6,5,4},{6,-1,3},{0,1,2}};
		for (int i=0;i<3;i++) for (int j=0;j<3;j++) {
			int hue=panes[i][j];
			Block glass=hue<0 ? SEA_LANTERN : GLASS_LIGHTS[hue];
			p.put(8+j,20+i,33,glass);
			p.put(10-j,20+i,37,glass);
			p.put(7,20+i,36-j,glass);
			p.put(11,20+i,34+j,glass);
		}
		for (int x : new int[]{7,11}) for (int z : new int[]{33,37}) p.box(x,20,z,x,22,z,IRON_CHAIN);
		p.box(7,23,33,11,23,37,LIP);
		p.box(8,23,34,10,23,36,SEA);
		p.put(9,24,35,RIVET);
		p.put(9,25,35,LIP);
	}
}
