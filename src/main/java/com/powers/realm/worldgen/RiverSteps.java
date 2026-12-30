package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DIRT_PATH;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;


/** The western wicket opens off a root path. From the water the eye follows the seam up the stone flight. */
final class RiverSteps {
	private RiverSteps() {}

	static void paint(KingdomCanvas c) {
		if (c.near(320,288,352,332)) {
			quay(c);
			basins(c);
			flight(c);
		}
		if (c.near(289,260,320,290)) {
			lowRoad(c);
			terrace(c);
			RiverArcade.paint(c);
		}
	}

	private static void quay(KingdomCanvas c) {
		// Low timber nose. A boat alongside can disembark on the first full plank.
		for (int z=317;z<=331;z++) {
			for (int x=335;x<=337;x++) {
				boolean inset=x==336 && z>323;
				c.put(x,3,z,inset && (z==325 || z==326 || z==330)?STRIPPED_OAK_WOOD:OAK_PLANKS);
			}
			if (z==318 || z==322 || z==327 || z==331) {
				for (int side:new int[]{-1,1}) {
					int x=336+2*side;
					c.box(x,-7,z,x,3,z,DARK_OAK_LOG);
					if (z==322 || z==331) {
						c.put(x,4,z,STRIPPED_SPRUCE_WOOD);
						c.put(x,5,z,z==322?LANTERN:SPRUCE_SLAB);
					}
				}
			}
		}
		for (int x=335;x<=337;x++) c.stair(x,4,317,OAK_STAIRS,NORTH);
		c.box(334,3,315,338,3,316,STRIPPED_OAK_WOOD);
		c.box(334,4,315,338,4,316,OAK_PLANKS);
		for (int x=330;x<=342;x++) {
			int a=Math.abs(x-336);
			for (int z=312;z<=314;z++) {
				c.put(x,3,z,z==313?STRIPPED_SPRUCE_WOOD:MOSSY_COBBLESTONE);
				Block paving=z==313?COBBLESTONE:ANDESITE;
				if (a==3 && z==314 || x==335 && z==312) paving=DIRT_PATH;
				if (a>=5 && z==313) paving=SMOOTH_STONE;
				c.put(x,4,z,paving);
			}
			if (a==3 || a==6) {
				c.box(x,-5,312,x,3,314,COBBLESTONE);
				c.put(x,3,314,MOSSY_COBBLESTONE);
				c.put(x,3,312,STONE_BRICKS);
			}
			if (a==4) c.put(x,3,313,net.minecraft.world.level.block.Blocks.CUT_COPPER.waxed().exposed());
			if (a==4) c.state(x,3,315,SMOOTH_STONE_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		}
		c.box(334,-5,310,338,3,311,COBBLESTONE);
		c.box(334,4,311,338,4,311,ANDESITE);
		c.put(336,4,311,DIRT_PATH);
	}

	// Two low returns leave a slot for boats to come alongside the timber floats.
	private static void basins(KingdomCanvas c) {
		for (int s:new int[]{-1,1}) {
			for (int a=5;a<=11;a++) for (int z=315;z<=328;z++) {
				if (a>=7 && z<327) continue;
				int x=336+s*a;
				// Chamfer the outside ends. The knees sit on oak piles, with wet
				// masonry beneath the boat-side flags and a timber rubbing strip.
				if (z==328 && (a==11 || a==5)) continue;
				boolean pier=a==5 && (z==317 || z==322 || z==327)
						|| z==328 && (a==6 || a==10) || z==327 && a==11;
				c.put(x,2,z,z==328 || a==5?MOSSY_COBBLESTONE:STONE_BRICKS);
				c.put(x,3,z,z==328?STRIPPED_SPRUCE_WOOD:a==5?COBBLESTONE:ANDESITE);
				if (pier) {
					c.box(x,-7,z,x,3,z,DARK_OAK_LOG);
					c.put(x,2,z,DARK_OAK_WOOD);
				}
				if (z==315) c.stair(x,4,z,SMOOTH_SANDSTONE_STAIRS,NORTH);
				else if (z==327 && a==11) c.put(x,4,z,STONE_BRICK_WALL);
				else if (z==328 && a==6) c.put(x,4,z,OAK_FENCE);
				else if (z==328 && a==10) {
					c.put(x,4,z,STRIPPED_OAK_WOOD);
					c.put(x,5,z,LANTERN);
				}
			}
		}
	}

	private static void flight(KingdomCanvas c) {
		for (int z=288;z<=310;z++) {
			int y=CanopyRiver.stair(z);
			for (int x=335;x<=337;x++) {
				c.box(x,y+1,z,x,y+4,z,AIR);
				c.put(x,y-1,z,MOSSY_COBBLESTONE);
				if (y>CanopyRiver.stair(z+1)) c.stair(x,y,z,tread(x,z),NORTH);
				else c.put(x,y,z,x==336?z==300 || z==289?DIRT_PATH:ANDESITE:x==335?COBBLESTONE:STONE_BRICKS);
			}
			for (int s:new int[]{-1,1}) {
				int x = 336+s*2;
				boolean high=z==310 || z==300 || z==290;
				c.box(x,Math.max(-4,y-7),z,x,y,z,COBBLESTONE);
				c.put(x,y,z,high?OAK_LOG:MOSSY_COBBLESTONE);
				c.put(x,y+1,z,high?STRIPPED_OAK_WOOD:
						s<0 && z>=303 || s>0 && z<=297?MOSSY_STONE_BRICK_SLAB:COBBLESTONE_SLAB);
				if (high) c.put(x,y+2,z,LANTERN);
				if (z==309 || z==308 || z==304 || z==298 || z==292 || z==291) {
					int b=x+s;
					c.box(b,-4,z,b,y-1,z,MOSSY_COBBLESTONE);
					c.put(b,y,z,z<=292?MOSS_BLOCK:OAK_LEAVES);
					if (z<=292) c.put(b,y+1,z,s<0?CORNFLOWER:OXEYE_DAISY);
				}
			}
		}
	}

	// Smooth centre from foot traffic. The two stone repairs overlap for a single tread.
	private static Block tread(int x,int z) {
		if (x==336) return z==299 || z==302 || z==310?COBBLESTONE_STAIRS:ANDESITE_STAIRS;
		if (x==335 && z>=305 || x==337 && z<=295) return MOSSY_COBBLESTONE_STAIRS;
		if (x==335 && z>=298 || x==337 && z<=298) return z==298?MOSSY_STONE_BRICK_STAIRS:STONE_BRICK_STAIRS;
		return COBBLESTONE_STAIRS;
	}

	private static void lowRoad(KingdomCanvas c) {
		for (int x=297;x<=316;x++) {
			int y=16+Math.clamp((x-297)/4,0,4);
			for (int z=272;z<=274;z++) {
				c.box(x,Math.min(y-3,CanopyRiver.surface(x,z,0)),z,x,y-1,z,MOSSY_COBBLESTONE);
				c.box(x,y+1,z,x,y+5,z,AIR);
				if ((x-297)%4==0 && x>297) c.stair(x,y,z,COBBLESTONE_STAIRS,EAST);
				else c.put(x,y,z,z==273?(x==303 || x==309?DIRT_PATH:COBBLESTONE):STRIPPED_SPRUCE_WOOD);
			}
		}
	}

	private static void terrace(KingdomCanvas c) {
		// Both approaches dip to the old oak roof. A bed of turf remains above its eaves.
		for (int x=297;x<=316;x++) {
			int h=x<=302?302-x:x>=311?x-311:0;
			int y=40+Math.min(4,h);
			boolean step=h>=1 && h<=4;
			for (int z=272;z<=274;z++) {
				c.put(x,y-1,z,DARK_OAK_WOOD);
				if (step) c.stair(x,y,z,COBBLESTONE_STAIRS,x<306?WEST:EAST);
				else c.put(x,y,z,h==0?OAK_PLANKS:z==273?COBBLESTONE:SPRUCE_PLANKS);
			}
			for (int z:new int[]{271,275}) {
				c.put(x,y-1,z,DARK_OAK_WOOD);
				c.put(x,y,z,STRIPPED_SPRUCE_WOOD);
				boolean rail=h>0 || z==271;
				if (rail) {
					c.put(x,y+1,z,h==5?DARK_OAK_LOG:COBBLESTONE);
					if (h==5) c.put(x,y+2,z,LANTERN);
				}
			}
		}
		c.box(302,40,271,311,40,280,OAK_PLANKS);
		c.box(302,39,275,311,39,280,SPRUCE_PLANKS);
		for (int x=302;x<=311;x++) {
			c.stair(x,40,281,OAK_STAIRS,NORTH);
			c.box(x,39,282,x,39,283,OAK_PLANKS);
			c.stair(x,39,284,OAK_STAIRS,NORTH);
			var rail = DARK_OAK_FENCE.defaultBlockState()
					.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST,x>302)
					.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST,x<311);
			c.state(x,40,283,rail);
		}
		for (int x=302;x<=311;x+=9) {
			c.box(x,40,275,x,40,282,STRIPPED_OAK_WOOD);
			c.box(x,41,275,x,41,282,OAK_LEAVES);
			for (int z=281;z<=283;z++) c.state(x,41,z,DARK_OAK_FENCE.defaultBlockState()
					.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH,z>281)
					.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH,z<283));
		}
		for (int z:new int[]{269,279,283}) for (int x:new int[]{303,310}) {
			c.box(x,11,z,x,39,z,DARK_OAK_LOG);
			c.box(x,21,z,x,22,z,STRIPPED_SPRUCE_LOG);
			c.box(x,34,z,x,35,z,STRIPPED_SPRUCE_LOG);
			c.box(x,38,z,x,39,z,DARK_OAK_WOOD);
			if (z>280) {
				c.box(x,39,z,x,40,z,STRIPPED_OAK_WOOD);
				c.put(x,41,z,LANTERN);
			}
			c.box(303,38,z,310,38,z,STRIPPED_DARK_OAK_WOOD);
		}
		// Scarfed ties carry the planted strip, with knee braces visible from the lower walk.
		for (int x:new int[]{303,310}) {
			c.box(x,35,267,x,35,272,DARK_OAK_WOOD);
			for (int z:new int[]{269,279,283}) {
				for (int a=1;a<=3;a++) {
					int u=x+(x==303?1:-1)*a;
					c.box(u,32+a,z,u,33+a,z,STRIPPED_DARK_OAK_WOOD);
				}
			}
			for (int a=1;a<=3;a++) {
				c.box(x,31+a,269+a,x,32+a,269+a,DARK_OAK_WOOD);
				c.box(x,33+a,279-a,x,34+a,279-a,DARK_OAK_WOOD);
			}
			c.put(x,36,276,DARK_OAK_WOOD);
			c.state(x,35,276,LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING,true));
		}
		for (int x=302;x<=311;x++) {
			c.box(x,35,268,x,35,270,STRIPPED_DARK_OAK_WOOD);
			c.box(x,36,267,x,39,267,SPRUCE_PLANKS);
			c.box(x,36,268,x,40,270,ROOTED_DIRT);
			c.put(x,36,270,STRIPPED_SPRUCE_WOOD);
			c.put(x,36,268,DARK_OAK_WOOD);
			c.put(x,41,270,GRASS_BLOCK);
			c.box(x,41,268,x,41,269,MOSS_BLOCK);
			if (x==302 || x==311) c.put(x,42,270,CORNFLOWER);
			else if (x==303 || x==307) c.put(x,42,270,OXEYE_DAISY);
			else c.put(x,42,270,OAK_LEAVES);
			c.put(x,40,267,OAK_LEAVES);
		}
	}
}
