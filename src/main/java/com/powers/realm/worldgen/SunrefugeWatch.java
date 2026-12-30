package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** There is a line of sight from the gate to the bell. The old shift went down
 * under the fork, so the street could stay open when the market was full. */
public final class SunrefugeWatch {
	public static final BlockPos BELL=Sunrefuge.FORK.offset(0,2,-17);
	public static final BlockPos LEDGER=Sunrefuge.FORK.offset(-1,-8,-5);
	private static final Block SILL=Blocks.STONE_BRICKS, MORTAR=Blocks.CRACKED_STONE_BRICKS;
	private static final Block SPAR=Blocks.STRIPPED_SPRUCE_WOOD, LINTEL=Blocks.DARK_OAK_WOOD;
	private static final Block GOLD=Blocks.CUT_COPPER.waxed().unaffected(), BOLT=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, CLOTH=Blocks.WOOL.yellow();
	private static final Block STEP=Blocks.DARK_OAK_STAIRS;
	private static final int[] SIDES={-1,1};

	private SunrefugeWatch() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-9,-12,9,-1)) court(p);
		if (c.near(-9,-26,9,-8)) watch(p.at(0,-17,0));
		if (c.near(-7,-16,10,15)) SunrefugeCellar.paint(p);
		if (c.near(-4,-8,7,3)) SunrefugeSigns.paint(c);
	}

	private static void court(KingdomLot p) {
		// Two lanes divide around the fingerpost and meet at the tower door.
		for (int z=-11;z<=-3;z++) {
			int width=z<=-9?5:z<=-6?3:4;
			for (int x=-width;x<=width;x++) {
				int d=Math.abs(x);
				Block block=d==width?Blocks.POLISHED_ANDESITE:d==0?Blocks.STONE_BRICKS:
						(z== -8 || z== -3)?Blocks.ANDESITE:Blocks.COBBLESTONE;
				if (z==-7 && d<=2 || z==-8 && x==2 || z==-6 && x==-1) block=Blocks.GRAVEL;
				if (z==-11 && d<2 || d==2 && z== -4) block=GOLD;
				p.put(x,0,z,block);
			}
		}
		for (int s:SIDES) {
			p.box(s*4,0,-8,s*6,0,-6,Blocks.MOSS_BLOCK);
			p.box(s*4,0,-7,s*7,0,-7,Blocks.GRASS_BLOCK);
			p.put(4*s,1,-7,Blocks.DANDELION);
			p.put(6*s,1,-6,Blocks.OXEYE_DAISY);
			p.put(5*s,1,-8,Blocks.SHORT_GRASS);
			p.put(6*s,1,-8,Blocks.MOSSY_COBBLESTONE_SLAB);
			p.put(s*5,1,-7,Blocks.AZALEA);
			p.put(7*s,1,-8,Blocks.SHORT_GRASS);
			p.put(5*s,1,-5,Blocks.STONE_BRICK_WALL);
			p.put(5*s,2,-5,Blocks.LANTERN);
			p.stair(5*s,1,-4,Blocks.STONE_BRICK_STAIRS,NORTH);
		}
		p.box(-8,0,-7,-7,0,-4,Blocks.COARSE_DIRT);
		p.box(-8,1,-7,-8,2,-7,Blocks.HAY_BLOCK);
		p.put(-8,1,-6,Blocks.BARREL);
		p.put(-7,1,-6,Blocks.HAY_BLOCK);
		p.put(-7,1,-5,Blocks.HAY_BLOCK);
		p.put(-8,1,-4,Blocks.COMPOSTER);
		p.box(-8,1,-9,-6,1,-9,Blocks.SPRUCE_SLAB);
		p.box(-8,1,-10,-6,1,-10,Blocks.SPRUCE_PLANKS);
		p.put(-7,2,-10,Blocks.POTTED_DANDELION);
		p.box(7,1,-10,7,1,-8,Blocks.DARK_OAK_SLAB);
		p.box(8,1,-10,8,1,-8,Blocks.SPRUCE_PLANKS);
		p.workstation(8,2,-9,Blocks.GRINDSTONE);
		p.put(8,2,-10,Blocks.LANTERN);
		p.put(7,1,-6,Blocks.SPRUCE_SLAB);
		p.put(7,1,-5,Blocks.BARREL);
		p.put(6,1,-5,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	private static void watch(KingdomLot p) {
		p.box(-5,0,-5,5,0,5,SILL);
		p.box(-4,0,-4,4,0,4,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,-3,1,0,5,Blocks.STRIPPED_OAK_WOOD);
		for (int i=0;i<4;i++) wall(p.at(0,0,i),i);
		bellRoom(p);
		p.box(-4,8,-4,4,8,4,Blocks.SPRUCE_PLANKS);
		p.box(-5,17,-5,5,17,5,Blocks.DARK_OAK_PLANKS);
		for (int i=0;i<4;i++) lantern(p.at(0,0,i),i);
		// A bronze clapper below a flared lip hangs inside the timber gallery.
		p.box(0,23,0,0,26,0,Blocks.IRON_CHAIN);
		p.put(0,22,0,BOLT);
		p.box(-1,20,-1,1,21,1,GOLD);
		for (int s:SIDES) {
			p.box(s,20,0,s,21,0,Blocks.GOLD_BLOCK);
			p.box(0,20,s,0,21,s,Blocks.GOLD_BLOCK);
		}
		p.box(-2,19,-1,2,19,1,Blocks.CUT_COPPER.waxed().exposed());
		p.box(-1,19,-2,1,19,2,GOLD);
		p.put(0,18,0,Blocks.GOLD_BLOCK);
		p.box(-5,26,-5,5,26,5,LINTEL);
		for (int i=0;i<4;i++) roof(p.at(0,0,i));
		p.box(0,27,0,0,36,0,LINTEL);
		p.put(0,37,0,BOLT);
		p.box(0,38,0,0,42,0,Blocks.DARK_OAK_FENCE);
		p.box(1,39,0,1,42,0,CLOTH);
		p.box(2,39,0,2,42,0,Blocks.WOOL.white());
		p.box(3,38,0,3,41,0,CLOTH);
		p.box(3,39,1,5,41,1,CLOTH);
		p.put(5,40,1,Blocks.AIR);
		p.box(4,38,1,5,38,1,Blocks.WOOL.orange());
		p.put(0,43,0,Blocks.GOLD_BLOCK);
		p.box(0,44,0,0,45,0,Blocks.IRON_BARS);
		p.put(0,1,0,Blocks.CHISELED_STONE_BRICKS);
		p.workstation(0,2,0,Blocks.BELL);
		p.box(-2,1,-4,0,1,-4,Blocks.BOOKSHELF);
		p.put(-2,2,-4,Blocks.LANTERN);
		p.put(0,2,-4,Blocks.FLOWER_POT);
		p.box(4,1,-2,4,1,1,Blocks.BARREL);
		p.put(4,2,-1,Blocks.POTTED_DANDELION);
		p.put(4,2,1,Blocks.LANTERN);
		works(p);
		p.put(1,9,-3,Blocks.CARTOGRAPHY_TABLE);
		p.put(0,9,-3,Blocks.BOOKSHELF);
		p.put(0,10,-3,Blocks.LANTERN);
		p.workstation(-2,9,1,Blocks.LECTERN);
		p.stair(-2,9,3,Blocks.SPRUCE_STAIRS,SOUTH);
		for (int h=1;h<=18;h++) {
			p.put(2,h,-5,SPAR);
			p.c.state(2,h,-21,Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		}
	}

	private static void works(KingdomLot p) {
		// A common drive shaft runs below the gallery. The weights hang clear of the ladder.
		p.box(-3,14,0,3,14,0,LINTEL);
		p.box(0,14,-3,0,14,3,LINTEL);
		p.box(0,13,0,0,16,0,GOLD);
		p.put(0,12,0,BOLT);
		for (int i=0;i<4;i++) {
			var dial=p.at(0,0,i);
			dial.put(0,14,3,BOLT);
			dial.box(0,11,3,0,13,3,Blocks.IRON_CHAIN);
			dial.put(0,10,3,GOLD);
			for (int side:SIDES) {
				dial.put(side,12,3,BOLT);
				dial.put(side,13,3,Blocks.DARK_OAK_SLAB);
				dial.corbel(side,11,3,STEP,side<0?EAST:WEST);
				dial.box(3*side,9,3,3*side,16,3,SPAR);
				dial.put(3*side,10,3,BOLT);
				dial.put(3*side,15,3,BOLT);
			}
		}
		p.box(-3,9,-2,-3,9,0,Blocks.BOOKSHELF);
		p.put(-3,10,-2,Blocks.LANTERN);
		p.put(-3,10,0,Blocks.POTTED_FERN);
		p.box(3,9,1,3,9,2,Blocks.BARREL);
		p.workstation(3,10,1,Blocks.GRINDSTONE);
	}

	private static void bellRoom(KingdomLot p) {
		for (int s:SIDES) {
			int x=4*s;
			p.box(x,1,-4,x,7,-4,LINTEL);
			p.box(x,1,4,x,7,4,LINTEL);
			p.box(x,6,-3,x,6,3,SPAR);
			p.box(-3,6,x,3,6,x,SPAR);
			p.box(3*s,7,-4,3*s,7,4,LINTEL);
			p.box(-4,7,3*s,4,7,3*s,LINTEL);
			p.box(x,1,-3,x,1,3,Blocks.SPRUCE_PLANKS);
			p.box(x,2,-3,x,3,-3,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,2,3,x,3,3,Blocks.CHISELED_STONE_BRICKS);
			for (int z:SIDES) {
				p.corbel(x,5,z*3,STEP,z<0?NORTH:SOUTH);
				p.corbel(3*s,5,z*4,STEP,s<0?WEST:EAST);
				p.put(3*s,6,3*z,BOLT);
			}
			p.box(3*s,5,0,3*s,6,0,Blocks.IRON_CHAIN);
			p.hanging(3*s,4,0);
			p.put(s,0,0,BOLT);
			p.put(s,0,-1,Blocks.DARK_OAK_PLANKS);
			p.put(s,0,1,Blocks.DARK_OAK_PLANKS);
		}
		p.box(-3,7,0,3,7,0,LINTEL);
		p.box(0,7,-3,0,7,3,LINTEL);
		p.put(0,6,0,GOLD);
		p.put(-4,2,-2,Blocks.LANTERN);
		p.put(-4,2,2,Blocks.POTTED_FERN);
		for (int z=-1;z<=1;z++) p.stair(-3,1,z,Blocks.SPRUCE_STAIRS,WEST);
	}

	private static void wall(KingdomLot p,int side) {
		// Two deep buttresses hold the carved landing above each dial.
		p.box(-5,1,5,5,8,5,SILL);
		for (int x=-4;x<=4;x++) {
			p.put(x,1,5,Math.abs(x)==2?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
			if (Math.floorMod(side+x,3)==1) p.put(x,2,5,MORTAR);
			p.corbel(x,8,6,Blocks.STONE_BRICK_STAIRS,NORTH);
		}
		for (int s:SIDES) {
			int x=4*s;
			p.box(x,1,6,x,7,6,Blocks.POLISHED_ANDESITE);
			p.box(x,1,7,x,2,7,Blocks.COBBLESTONE);
			p.stair(x,3,7,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.put(x,3,6,SILL);
			p.put(x,6,6,Blocks.CHISELED_STONE_BRICKS);
			p.box(3*s,4,5,3*s,6,5,Blocks.STAINED_GLASS.yellow());
			p.put(3*s,3,5,BOLT);
			p.box(x,9,4,x,16,4,LINTEL);
			p.box(3*s,9,5,3*s,16,5,SPAR);
			p.put(3*s,15,5,BOLT);
			p.put(x,8,6,LINTEL);
			p.box(x,16,5,x,16,6,LINTEL);
			p.corbel(x,15,5,STEP,NORTH);
			p.corbel(x,16,7,STEP,NORTH);
			p.box(x,17,5,x,17,7,Blocks.DARK_OAK_SLAB);
			p.hanging(x,15,6);
		}
		if (side==0) {
			p.box(-1,1,5,1,4,5,Blocks.AIR);
			p.box(-2,5,6,2,5,6,SPAR);
			p.box(-2,6,6,2,6,7,Blocks.DARK_OAK_SLAB);
			p.put(0,5,6,BOLT);
			for (int s:SIDES) {
				p.box(2*s,1,6,2*s,4,6,LINTEL);
				p.corbel(s,4,6,STEP,s>0?EAST:WEST);
				p.hanging(2*s,5,7);
			}
		} else {
			p.box(-1,3,5,1,6,5,SPAR);
			p.box(0,3,5,0,6,5,Blocks.STAINED_GLASS.yellow());
			p.put(0,2,6,Blocks.STONE_BRICK_SLAB);
		}
		p.box(-3,9,4,3,16,4,Blocks.STRIPPED_OAK_WOOD);
		p.box(-2,10,4,2,14,4,Blocks.SMOOTH_SANDSTONE);
		p.box(0,9,4,0,15,4,LIGHT);
		p.box(-1,11,4,1,13,4,LIGHT);
		p.box(-2,12,4,2,12,4,LIGHT);
		for (int j=-3;j<=3;j++) {
			int w=3-Math.abs(j);
			p.put(w,12+j,5,GOLD);
			p.put(-w,12+j,5,GOLD);
		}
		p.put(0,12,5,BOLT);
		p.put(0,13,5,Blocks.BLACKSTONE);
		p.put(side==2 || side==3?1:-1,12,5,Blocks.BLACKSTONE);
		p.box(-5,16,5,5,16,5,LINTEL);
		p.box(-4,17,5,4,17,5,Blocks.DARK_OAK_PLANKS);
	}

	private static void lantern(KingdomLot p,int side) {
		p.box(-5,17,6,5,17,6,Blocks.SPRUCE_PLANKS);
		p.put(-6,17,6,BOLT);
		for (int x=-5;x<=5;x++) p.across(x,18,6,Blocks.DARK_OAK_FENCE);
		p.put(-6,18,6,LINTEL);
		p.put(-6,19,6,Blocks.LANTERN);
		for (int s:SIDES) {
			p.box(4*s,18,4,4*s,25,4,LINTEL);
			p.box(3*s,19,4,3*s,24,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(2*s,18,4,2*s,23,4,Blocks.SPRUCE_FENCE);
			p.put(2*s,23,4,BOLT);
			p.put(2*s,24,4,LIGHT);
			p.box(3*s,18,5,3*s,25,5,SPAR);
			p.put(3*s,19,5,BOLT);
			p.box(s,18,5,s,25,5,Blocks.SPRUCE_FENCE);
			p.corbel(s,25,5,STEP,s>0?EAST:WEST);
			p.corbel(2*s,24,5,STEP,s>0?EAST:WEST);
			p.put(2*s,25,5,SPAR);
			p.box(4*s,18,5,4*s,24,5,Blocks.SPRUCE_FENCE);
			p.corbel(4*s,25,6,STEP,NORTH);
		}
		p.box(-5,25,5,5,25,5,LINTEL);
		if (side!=0) return;
		for (int s:SIDES) {
			p.box(5*s,21,5,5*s,21,7,LINTEL);
			p.box(5*s,13,7,5*s,20,7,CLOTH);
			p.put(5*s,17,7,Blocks.WOOL.white());
			p.put(5*s,12,7,Blocks.WOOL.orange());
			p.put(5*s,11,7,GOLD);
			p.put(5*s,10,7,Blocks.IRON_CHAIN);
		}
	}

	private static void roof(KingdomLot p) {
		int[] heights={36,34,32,30,29,28,27,26,25};
		for (int z=1;z<=8;z++) {
			int y=heights[z];
			p.box(-z,y,z,z,y,z,LINTEL);
			p.box(-z,y+1,z,z,y+1,z,Blocks.SPRUCE_PLANKS);
			for (int x=1-z;x<z;x++)
				p.stair(x,y+1,z,Math.abs(x)==z-1?STEP:Blocks.SPRUCE_STAIRS,NORTH);
			p.put(-z,y+1,z,z==8?BOLT:Blocks.DARK_OAK_PLANKS);
			p.put(z,y+1,z,z==8?BOLT:Blocks.DARK_OAK_PLANKS);
			if (z>=4 && z<=7) p.put(0,y+1,z,z==6?LIGHT:GOLD);
		}
		p.box(0,28,5,0,30,5,GOLD);
		p.put(0,29,5,LIGHT);
		p.stair(0,31,5,STEP,NORTH);
		p.stair(-1,30,5,STEP,EAST);
		p.stair(1,30,5,STEP,WEST);
		for (int s:SIDES) {
			p.box(6*s,26,6,6*s,27,6,LINTEL);
			p.stair(6*s,28,6,STEP,NORTH);
		}
	}
}
