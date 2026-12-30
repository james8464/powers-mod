package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The king kept the watch ledger in public. Below the western pickets he slept
 * by a vein of firestone, with the shape of the missing crown still in the case. */
public final class ExileRest {
	private static final BlockPos FLOOR=new BlockPos(808,71,-3126);
	public static final BlockPos DESK=com.powers.realm.WitnessLesson.DESK;
	public static final BlockPos CRACK=FLOOR.offset(-1,2,-9);
	private static final Block ASH=Blocks.SMOOTH_BASALT, SOOT=Blocks.BLACKSTONE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block CHALK=Blocks.DIORITE, MOSS=Blocks.MOSS_BLOCK;

	private ExileRest() {}

	static void paint(KingdomCanvas camp) {
		if (!camp.near(-32,1,-19,15)) return;
		var c=new KingdomCanvas(camp.index,camp.minX+26,camp.minZ-10,
				(x,y,z,s)->camp.state(x-26,y-14,z+10,s));
		var p=new KingdomLot(c,0,0,0);
		cleft(c);
		hollow(c);
		fault(p);
		casework(p);
		berth(p);
	}

	// The dark turn behind the first hanging root hides the hot seam from the public stair.
	private static void cleft(KingdomCanvas c) {
		c.box(-2,1,-9,0,6,-8,Blocks.TUFF);
		c.box(-3,0,-7,-1,6,-6,Blocks.ANDESITE);
		c.box(-1,3,-9,-1,5,-8,Blocks.AIR);
		c.box(-2,3,-8,-2,5,-7,Blocks.AIR);
		c.box(-2,2,-6,-2,5,-6,Blocks.AIR);
		c.put(-1,2,-9,Blocks.ANDESITE);
		c.put(-1,2,-8,Blocks.MOSSY_COBBLESTONE);
		c.put(-2,2,-8,Blocks.COBBLESTONE);
		c.stair(-2,2,-7,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.NORTH);
		c.stair(-2,1,-6,Blocks.TUFF_STAIRS,Direction.NORTH);
		c.put(-2,2,-9,Blocks.MOSSY_COBBLESTONE);
		c.put(-2,3,-9,MOSS);
		c.put(-2,4,-9,CHALK);
		c.put(-2,5,-9,Blocks.ROOTED_DIRT);
		c.put(-1,6,-9,MOSS);
		vine(c,-1,5,-9,1);
		c.put(0,3,-9,Blocks.CHISELED_STONE_BRICKS);
		c.put(0,4,-9,Blocks.CRACKED_STONE_BRICKS);
		c.put(0,5,-9,MOSS);
		c.put(0,3,-8,Blocks.MOSSY_STONE_BRICKS);
		c.put(0,4,-8,CHALK);
		c.put(-1,3,-7,Blocks.COBBLED_DEEPSLATE);
		c.put(-1,4,-7,ASH);
		c.put(-1,5,-7,CHALK);
		c.put(-2,6,-7,CHALK);
		c.put(-3,4,-7,CHALK);
		c.put(-3,3,-6,CHALK);
		c.put(-3,2,-6,MOSS);
		c.put(-1,2,-6,Blocks.TUFF);
		c.put(-1,3,-6,Blocks.ROOTED_DIRT);
	}

	private static void vine(KingdomCanvas c,int x,int y,int z,int n) {
		for (int i=0;i<n-1;i++) c.put(x,y-i,z,Blocks.CAVE_VINES_PLANT);
		c.state(x,y-n+1,z,Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25,25));
	}

	// North to south. Each row gives the cut and the height of its exposed vault.
	private static final int[][] CUT={
			{-3,-2,4},{-3,0,5},{-4,2,5},{-4,4,6},{-4,5,6},
			{-4,6,6},{-4,6,6},{-4,6,6},{-3,6,5}
	};

	private static void hollow(KingdomCanvas c) {
		for (int row=0;row<CUT.length;row++) {
			int[] cut=CUT[row];
			int z=row-5;
			for (int x=cut[0]-1;x<=cut[1]+1;x++) {
				int edge=Math.min(x-cut[0],cut[1]-x);
				int top=cut[2]-Math.max(0,2-edge);
				if (edge<0) {
					for (int y=0;y<=cut[2]+1;y++) c.put(x,y,z,stone(x,y,z));
					continue;
				}
				c.put(x,0,z,stone(x,0,z));
				c.box(x,1,z,x,top,z,Blocks.AIR);
				c.put(x,top+1,z,stone(x,top+1,z));
			}
		}
		c.box(-2,1,-5,-2,4,-5,Blocks.AIR);
		c.put(-2,5,-5,CHALK);
		c.put(-3,1,-5,MOSS);
		c.put(-3,2,-5,Blocks.MOSS_CARPET);
		c.put(-3,4,-4,MOSS);
		vine(c,-3,3,-4,2);
		c.put(-2,5,-4,Blocks.ROOTED_DIRT);
		c.put(-2,4,-4,Blocks.HANGING_ROOTS);
		c.put(-1,5,-4,CHALK);
		c.put(0,4,-4,MOSS);
		vine(c,0,3,-4,3);
		c.put(1,1,-3,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(2,1,-3,Blocks.COBBLESTONE);
		c.put(2,2,-3,Blocks.TUFF_SLAB);
		c.put(3,3,-3,CHALK);
		c.put(3,2,-3,Blocks.POLISHED_ANDESITE);
		c.put(0,1,-3,Blocks.MOSS_CARPET);
		c.put(-1,0,-3,Blocks.TUFF);
		c.put(-2,0,-4,Blocks.MOSSY_COBBLESTONE);
	}

	// A pale diagonal band becomes granite near the fracture and darkens at its lip.
	private static Block stone(int x,int y,int z) {
		int seam=2*z-x+y/2;
		if (seam<=-8) return seam<=-10 ? Blocks.TUFF : CHALK;
		if (seam<=-5) return Blocks.ANDESITE;
		if (seam<=-2) return Blocks.TUFF;
		if (seam<=0) return Blocks.GRANITE;
		if (seam<=3) return Blocks.DEEPSLATE;
		return seam<=5 ? ASH : SOOT;
	}

	// The narrow fracture runs behind a skin of coloured glass. No lava or heat ticks.
	private static final String[] RIFT={
			"..r...",
			".ro...",
			"..oo..",
			".royor",
			"oryo.."
	};

	private static void fault(KingdomLot p) {
		p.box(-6,0,-3,-6,6,2,SOOT);
		p.box(-5,0,-3,-5,6,2,ASH);
		for (int row=0;row<RIFT.length;row++) {
			for (int i=0;i<6;i++) {
				char light=RIFT[row].charAt(i);
				if (light=='.') continue;
				int y=5-row,z=i-3;
				p.put(-6,y,z,light=='y'?Blocks.OCHRE_FROGLIGHT:light=='o'?Blocks.SHROOMLIGHT:Blocks.GLOWSTONE);
				p.put(-5,y,z,light=='y'?Blocks.STAINED_GLASS.yellow():light=='o'
						?Blocks.STAINED_GLASS.orange():Blocks.STAINED_GLASS.red());
			}
		}
		p.box(-4,1,-3,-4,2,-3,Blocks.COBBLED_DEEPSLATE);
		p.put(-4,3,-3,Blocks.BLACKSTONE_SLAB);
		p.put(-4,1,-2,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(-4,1,0,Blocks.BLACKSTONE_SLAB);
		p.put(-4,1,1,SOOT);
		p.put(-4,2,1,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(-4,1,2,Blocks.RED_NETHER_BRICKS);
		p.stair(-3,1,2,Blocks.RED_NETHER_BRICK_STAIRS,Direction.SOUTH);
		p.put(-3,0,-2,Blocks.GRANITE);
		p.put(-3,0,-1,Blocks.POLISHED_GRANITE);
		p.put(-3,0,0,Blocks.RED_NETHER_BRICKS);
		p.put(-3,0,1,Blocks.BLACKSTONE);
		p.put(-2,0,1,Blocks.POLISHED_BLACKSTONE);
	}

	private static void casework(KingdomLot p) {
		// Three empty cuts in the sandstone. Only the velvet cushion is still in its place.
		p.box(-3,0,5,3,6,5,Blocks.COAL_BLOCK);
		p.box(-3,0,4,3,6,4,Blocks.CUT_RED_SANDSTONE);
		p.box(-2,1,3,2,5,3,Blocks.AIR);
		p.box(-2,2,4,2,3,4,Blocks.AIR);
		p.box(0,4,4,0,5,4,Blocks.AIR);
		p.box(-2,6,3,2,6,3,OAK);
		for (int s:new int[]{-1,1}) {
			int x=3*s;
			p.put(2*s,4,4,Blocks.AIR);
			p.put(2*s,5,4,Blocks.POLISHED_GRANITE);
			p.put(s,4,4,BRASS);
			p.put(s,5,4,Blocks.SMOOTH_SANDSTONE);
			p.box(x,1,4,x,5,4,OAK);
			p.put(x,1,3,Blocks.CHISELED_RED_SANDSTONE);
			p.box(x,2,3,x,5,3,Blocks.STRIPPED_SPRUCE_LOG);
			p.put(x,5,3,BRASS);
			p.corbel(2*s,5,3,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(2*s,1,4,Blocks.CHISELED_RED_SANDSTONE);
			p.put(s,1,4,BRASS);
			p.put(s,1,3,Blocks.DARK_OAK_SLAB);
		}
		p.put(0,1,3,Blocks.CHISELED_RED_SANDSTONE);
		p.put(0,2,3,Blocks.CARPET.red());
		p.put(0,1,4,Blocks.RED_NETHER_BRICKS);
		p.stair(-2,1,3,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(2,1,3,Blocks.SPRUCE_SLAB);
	}

	private static void berth(KingdomLot p) {
		var c=p.c;
		p.box(1,0,-1,6,0,2,Blocks.SPRUCE_PLANKS);
		p.box(4,0,-1,4,0,3,OAK);
		p.box(1,0,2,3,0,2,Blocks.OAK_PLANKS);
		p.box(4,1,0,6,3,2,Blocks.AIR);
		p.box(7,1,0,7,4,2,OAK);
		p.box(4,4,-1,6,5,3,Blocks.DARK_OAK_WOOD);
		var lintel=Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int z=-1;z<=3;z++) c.state(4,4,z,lintel);
		for (int z:new int[]{-1,3}) {
			p.box(4,1,z,4,3,z,OAK);
			p.put(4,1,z,Blocks.POLISHED_TUFF);
			p.put(4,3,z,BRASS);
			p.corbel(4,3,z<0?0:2,Blocks.DARK_OAK_STAIRS,z<0?Direction.NORTH:Direction.SOUTH);
			p.box(5,1,z,6,3,z,Blocks.SPRUCE_PLANKS);
		}
		p.put(7,2,0,Blocks.OCHRE_FROGLIGHT);
		p.put(6,2,0,Blocks.STAINED_GLASS.orange());
		p.put(6,1,0,OAK);
		p.put(5,1,0,Blocks.SPRUCE_SLAB);
		var bed=Blocks.BED.gray().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
		c.state(5,1,1,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		c.state(6,1,1,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.put(5,1,2,Blocks.CHISELED_SANDSTONE);
		p.put(6,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(6,2,2,Blocks.POTTED_ORANGE_TULIP);
		c.state(6,3,2,Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		p.put(3,1,0,Blocks.CARPET.gray());
		p.put(3,1,1,Blocks.CARPET.lightGray());
		p.put(2,1,1,Blocks.CARPET.gray());
	}
}
