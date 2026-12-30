package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The stores run between the old ore siding and the grain platform. Bring a cart or build one here. */
public final class RefugeRail {
	private static final int LINE=-78, NORTH_Z=-20, SOUTH_Z=22;
	public static final BlockPos NORTH_STOP=BuriedHub.CENTRE.offset(LINE,1,NORTH_Z);
	public static final BlockPos SOUTH_STOP=BuriedHub.CENTRE.offset(LINE,1,SOUTH_Z);
	private static final int[] SIDES={-1,1};

	private RefugeRail() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-87,-24,-62,26)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-80,-22,-74,24)) track(c);
		if (c.near(-82,-24,-72,-15)) stop(c,NORTH_Z,-1);
		if (c.near(-82,17,-72,26)) stop(c,SOUTH_Z,1);
		if (c.near(-76,-10,-62,10)) {
			p.box(-76,0,-2,-62,0,2,Blocks.ANDESITE);
			p.box(-74,0,-1,-62,0,1,Blocks.STONE_BRICKS);
			hall(p.at(-70,0,3));
		}
		if (c.near(-87,-19,-80,21)) freight(p);
	}

	private static void track(KingdomCanvas c) {
		var rail=Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE,RailShape.NORTH_SOUTH);
		var power=Blocks.POWERED_RAIL.defaultBlockState()
				.setValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT,RailShape.NORTH_SOUTH);
		c.box(-80,0,-22,-74,0,24,Blocks.GRAVEL);
		c.box(-77,0,-21,-76,0,23,Blocks.ANDESITE);
		c.box(-75,0,-22,-75,0,24,Blocks.STONE_BRICKS);
		for (int z=Math.max(NORTH_Z,c.minZ);z<=Math.min(SOUTH_Z,c.minZ+15);z++) {
			// One ordinary rail isolates each launch rail from the first powered pair.
			// At rest a cart can only restart on the tile next to the solid stop.
			int d=Math.min(z-NORTH_Z,SOUTH_Z-z);
			boolean boost=d==2 || d==3 || d==9 || d==10 || d==16 || d==17;
			if ((z&1)==0) c.box(-79,0,z,-77,0,z,Blocks.STRIPPED_SPRUCE_WOOD);
			c.put(LINE,0,z,boost?Blocks.REDSTONE_BLOCK:Blocks.STONE_BRICKS);
			c.state(LINE,1,z,d==0 || boost?power.setValue(BlockStateProperties.POWERED,boost):rail);
			if (d==4 || d==12 || d==19) {
				c.put(-77,0,z,Blocks.OCHRE_FROGLIGHT);
				c.put(-79,0,z,Blocks.CUT_COPPER.waxed().weathered());
			}
		}
	}

	private static void stop(KingdomCanvas c,int z,int s) {
		// The lever strongly powers the copper below it. Both the brake and
		// the signal beside the buffer read this same block, with no dust.
		var p=new KingdomLot(c,LINE,z,0);
		p.box(-3,0,s*3,-1,0,-3*s,Blocks.POLISHED_TUFF);
		p.box(1,0,s*3,5,0,-3*s,Blocks.POLISHED_TUFF);
		p.box(0,0,s,0,0,3*s,Blocks.POLISHED_TUFF);
		p.put(0,1,s,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,2,s,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(-1,1,s,Blocks.STONE_BRICKS);
		p.put(-1,2,s,Blocks.LANTERN);
		p.put(1,1,s,Blocks.REDSTONE_LAMP);
		p.put(1,1,0,Blocks.CUT_COPPER.waxed().exposed());
		c.state(LINE+1,2,z,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,WEST).setValue(BlockStateProperties.POWERED,false));
		for (int x:new int[]{-3,4}) {
			for (int a:new int[]{2*s,-3*s}) {
				p.box(x,1,a,x,5,a,Blocks.STRIPPED_SPRUCE_LOG);
				p.put(x,1,a,Blocks.STONE_BRICKS);
				p.put(x,5,a,Blocks.CHISELED_COPPER.waxed().exposed());
				p.corbel(x==-3?-2:3,4,a,Blocks.SPRUCE_STAIRS,x==-3?WEST:EAST);
			}
			p.box(x,5,-3,x,5,3,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		for (int a=-4;a<=4;a++) {
			p.box(-3,6,a,4,6,a,Blocks.SPRUCE_PLANKS);
			p.stair(-4,6,a,Blocks.DARK_OAK_STAIRS,EAST);
			p.stair(5,6,a,Blocks.DARK_OAK_STAIRS,WEST);
			p.box(-2,7,a,3,7,a,Blocks.SPRUCE_SLAB);
		}
		p.box(-2,5,2*s,3,5,2*s,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-2,5,-3*s,3,5,-3*s,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(0,5,-3*s,s<0?Blocks.CONCRETE.red():Blocks.CONCRETE.yellow());
		p.put(1,5,-3*s,Blocks.OCHRE_FROGLIGHT);
		p.hanging(2,4,2*s);
		p.box(-3,1,0,-3,1,s,Blocks.BARREL);
		p.put(-3,2,0,s<0?Blocks.RAW_COPPER_BLOCK:Blocks.HAY_BLOCK);
		p.box(-2,1,2*s,1,1,2*s,Blocks.STONE_BRICKS);
		p.put(4,1,s,Blocks.BARREL);
		p.put(4,2,s,Blocks.LANTERN);
	}

	private static void hall(KingdomLot p) {
		// Two stores share a broad, open cart passage and a high glazed lantern.
		p.box(-7,0,-5,7,0,5,Blocks.TUFF_BRICKS);
		p.box(-6,0,-4,6,0,4,Blocks.SPRUCE_PLANKS);
		p.box(-2,0,-5,2,0,5,Blocks.POLISHED_ANDESITE);
		p.box(-1,0,-5,1,0,5,Blocks.STONE_BRICKS);
		for (int s:SIDES) {
			p.box(7*s,1,-5,7*s,2,5,Blocks.STONE_BRICKS);
			p.box(7*s,3,-5,7*s,5,5,Blocks.TUFF_BRICKS);
			p.box(7*s,6,-5,7*s,6,5,Blocks.STRIPPED_SPRUCE_WOOD);
			var side=p.at(7*s,0,s<0?1:3);
			for (int x:new int[]{-3,-2,2,3}) for (int y=3;y<=4;y++)
				side.across(x,y,0,Blocks.STAINED_GLASS_PANE.yellow());
			for (int z:new int[]{-5,0,5}) {
				p.box(7*s,1,z,7*s,6,z,Blocks.STONE_BRICKS);
				p.box(8*s,1,z,8*s,3,z,Blocks.MOSSY_STONE_BRICKS);
				p.stair(8*s,4,z,Blocks.STONE_BRICK_STAIRS,s<0?EAST:WEST);
				p.corbel(6*s,5,z,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
				p.box(3*s,1,z,3*s,6,z,Blocks.POLISHED_TUFF);
				p.put(3*s,1,z,Blocks.CHISELED_TUFF_BRICKS);
				p.corbel(2*s,5,z,Blocks.POLISHED_TUFF_STAIRS,s<0?WEST:EAST);
			}
			for (int z:new int[]{-5,5}) {
				p.box(4*s,1,z,6*s,2,z,Blocks.TUFF_BRICKS);
				for (int x=4;x<=6;x++) {
					p.across(x*s,3,z,Blocks.IRON_BARS);
					p.across(x*s,4,z,Blocks.IRON_BARS);
					p.put(x*s,5,z,Blocks.STONE_BRICKS);
				}
			}
			p.box(3*s,1,6,3*s,3,6,Blocks.STONE_BRICKS);
			p.stair(3*s,4,6,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.put(3*s,5,6,Blocks.OCHRE_FROGLIGHT);
			p.box(4*s,1,6,6*s,1,6,Blocks.ANDESITE);
			p.put(5*s,2,6,s<0?Blocks.POTTED_FERN:Blocks.POTTED_POPPY);
			p.put(6*s,2,6,Blocks.LANTERN);
			p.box(4*s,6,6,6*s,6,6,Blocks.STONE_BRICK_SLAB);
			p.box(2*s,9,-5,2*s,11,5,Blocks.STRIPPED_SPRUCE_WOOD);
			var loft=p.at(2*s,0,s<0?1:3);
			for (int z=-4;z<=4;z++) if (z!=0) loft.across(z,10,0,Blocks.STAINED_GLASS_PANE.orange());
		}
		for (int z:new int[]{-5,0,5}) {
			p.box(-7,6,z,7,6,z,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.box(-2,7,z,2,9,z,Blocks.TUFF_BRICKS);
			p.box(-1,10,z,1,11,z,Blocks.STAINED_GLASS.orange());
			p.put(0,9,z,Blocks.CHISELED_COPPER.waxed().weathered());
			p.put(0,5,z,Blocks.IRON_CHAIN);
			p.hanging(0,4,z);
			p.put(0,8,z,Blocks.OCHRE_FROGLIGHT);
		}
		for (int z=-6;z<=6;z++) {
			for (int x=-8;x<=8;x++) {
				int d=Math.abs(x), y=d<=2?12:9-(d-3)/2;
				boolean trim=Math.abs(z)==6;
				p.put(x,y-1,z,trim?Blocks.POLISHED_TUFF:Blocks.STRIPPED_SPRUCE_WOOD);
				if (d==0) p.put(x,y,z,Blocks.STONE_BRICK_SLAB);
				else if (d==1 || d==2 || d%2==1)
					p.stair(x,y,z,trim?Blocks.STONE_BRICK_STAIRS:Blocks.DEEPSLATE_TILE_STAIRS,x<0?EAST:WEST);
				else p.put(x,y,z,trim?Blocks.STONE_BRICK_SLAB:Blocks.DEEPSLATE_TILE_SLAB);
			}
		}
		p.box(-1,6,6,1,6,6,Blocks.STONE_BRICKS);
		p.put(0,7,6,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,8,6,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(-5,1,-3,-4,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(-5,1,2,Blocks.CRAFTING_TABLE);
		p.put(-4,1,1,Blocks.SMITHING_TABLE);
		p.put(-5,2,-3,Blocks.LANTERN);
		p.put(-4,2,-2,Blocks.FLOWER_POT);
		p.put(-5,2,0,Blocks.ANVIL);
		p.box(6,1,-4,6,1,3,Blocks.BARREL);
		p.box(5,1,2,5,1,3,Blocks.HAY_BLOCK);
		p.box(5,2,3,6,2,3,Blocks.HAY_BLOCK);
		p.put(6,2,-3,Blocks.LANTERN);
		p.put(5,1,-3,Blocks.COMPOSTER);
	}

	private static void freight(KingdomLot p) {
		p.box(-85,0,-14,-80,0,15,Blocks.COARSE_DIRT);
		p.box(-84,0,-11,-83,0,13,Blocks.ANDESITE);
		for (int z:new int[]{-13,-5,5,13}) {
			p.box(-85,1,z,-85,3,z,Blocks.STONE_BRICKS);
			p.box(-84,3,z,-83,3,z,Blocks.STRIPPED_SPRUCE_WOOD);
			p.hanging(-83,2,z);
			p.put(-86,1,z,Blocks.MOSSY_COBBLESTONE);
		}
		p.box(-86,1,-12,-85,2,-7,Blocks.COBBLESTONE);
		p.box(-84,1,-11,-84,2,-10,Blocks.TUFF);
		p.put(-84,1,-8,Blocks.RAW_COPPER_BLOCK);
		p.put(-84,1,-7,Blocks.RAW_IRON_BLOCK);
		p.box(-86,1,6,-85,1,11,Blocks.HAY_BLOCK);
		p.box(-86,2,8,-86,2,10,Blocks.HAY_BLOCK);
		p.box(-84,1,10,-84,1,11,Blocks.BARREL);
		p.put(-83,1,10,Blocks.HAY_BLOCK);
		p.box(-86,1,-1,-85,1,2,Blocks.AZALEA_LEAVES);
		p.put(-85,2,1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-87,1,-2,Blocks.FERN);
		p.put(-84,0,3,Blocks.MOSS_BLOCK);
		p.put(-84,1,3,Blocks.SHORT_GRASS);
	}
}
