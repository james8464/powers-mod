package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The west cut is the line of fire. The receiving room hides behind its east abutment. */
public final class TakingHouse {
	public static final BlockPos CENTRE=ScarBasin.CENTRE.offset(83,0,35);
	public static final BlockPos TARGET=CENTRE.west(2);
	public static final BlockPos HANDLE=CENTRE.offset(4,1,-2);
	public static final BlockPos RETURN_LAMP=CENTRE.offset(9,1,-2);
	public static final BlockPos TABLE=CENTRE.east(7);
	private static final Block PIN=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block IRON=Blocks.IRON_BLOCK;

	private TakingHouse() {}

	static void paint(RealmLandscape land) {
		int x=CENTRE.getX(),z=CENTRE.getZ();
		if (land.minX>x+10 || land.minX+15<x-12 || land.minZ>z+9 || land.minZ+15<z-11) return;
		var c=new KingdomCanvas(1,land.minX-x,land.minZ-z,(u,h,v,s)->land.state(x+u,92+h,z+v,s));
		var p=new KingdomLot(c,0,0,0);
		// Heights run across the broken faces, from the mouth to the blind end.
		seam(p,-11,-9,1,2,4,6,6,7,7,8,10,12,13,11,10,9,8,8,6,4,2);
		seam(p,-10,-10,2,3,6,7,8,9,9,8,12,13,15,14,11,10,11,10,8,7,4,3);
		seam(p,-9,-11,2,4,6,9,11,10,9,9,11,13,15,16,14,13,11,11,10,8,7,6,4);
		seam(p,-8,-10,5,6,8,10,10,8,7,9,11,14,15,14,12,10,10,9,10,8,6,6);
		seam(p,-7,-8,3,6,8,7,6,6,9,11,11,12,10,10,9,8,9,9,9,7);
		seam(p,-6,-7,1,3,5,4,4,5,8,8,9,10,9,9,8,8,10,9,7,4);
		seam(p,-5,-4,1,3,3,2,3,6,8,9,9,8,8,10,9,8,5);
		seam(p,-4,0,1,3,7,8,8,8,9,10,11,9,7);
		for (int z1=-3;z1<=3;z1++) seam(p,z1,3,6,7,7,8,9,9,8,6);
		seam(p,4,-3,1,2,2,2,4,6,7,6,7,7,8,8,8,6);
		seam(p,5,-8,1,2,3,4,5,5,4,6,7,8,9,8,7,7,8,7,6,4);
		seam(p,6,-9,1,2,4,5,7,7,6,6,7,9,9,10,9,9,8,8,6,5,4);
		seam(p,7,-10,1,2,3,5,7,8,9,7,6,6,8,9,10,10,8,7,6,5,4,2);
		seam(p,8,-7,3,5,6,7,6,5,5,6,7,8,8,7,6,5,4,2);
		seam(p,9,-5,2,3,3,4,3,3,4,4,5,5,3,2,1);
		quarry(p);
		receiver(p);
	}

	private static void seam(KingdomLot p,int z,int start,int... heights) {
		int x=start;
		for (int h:heights) {
			int y=3+Math.floorDiv(x-z,4);
			p.box(x,1,z,x,h,z,h>6?Blocks.STONE:Blocks.ANDESITE);
			if (y>1 && y<h) p.put(x,y-1,z,Blocks.GRANITE);
			if (y>=1 && y<h) p.put(x,y,z,Blocks.TUFF);
			if (y+1<h && y>=0) p.put(x,y+1,z,Blocks.ANDESITE);
			if (h>10) p.put(x,h-2,z,Blocks.DIORITE);
			if (h>1) p.put(x,h-1,z,Blocks.DIRT);
			p.put(x++,h,z,Blocks.GRASS_BLOCK);
		}
	}

	private static void quarry(KingdomLot p) {
		for (int z:new int[]{-4,4}) {
			p.box(-2,1,z,-2,8,z,BEAM);
			p.box(-2,1,z,-2,2,z,Blocks.POLISHED_TUFF);
			p.put(-2,6,z,PIN);
			p.put(-2,9,z,Blocks.DARK_OAK_SLAB);
			int near=z*3/4;
			p.corbel(-2,7,near,Blocks.DARK_OAK_STAIRS,z<0?NORTH:SOUTH);
			p.put(-2,1,near,Blocks.TUFF_BRICK_WALL);
			p.put(-2,2,near,Blocks.IRON_BARS);
			p.put(-2,0,near/3,IRON);
			p.put(-2,0,near*2/3,GRILLE);
			p.put(-1,0,near/3,COPPER);
			p.put(-3,0,near/3,Blocks.POLISHED_ANDESITE);
		}
		p.box(-2,8,-5,-2,8,5,BEAM);
		p.box(-2,9,-3,-2,9,3,Blocks.DARK_OAK_SLAB);
		for (int z:new int[]{-2,0,2}) {
			int end=z==0?6:5;
			p.put(-2,8,z,PIN);
			p.box(-2,end+1,z,-2,7,z,Blocks.IRON_CHAIN);
			p.put(-2,end,z,Blocks.REDSTONE_BLOCK);
			p.put(-2,end-1,z,GRILLE);
		}
		p.put(-2,0,0,Blocks.TARGET);
		p.put(-3,0,0,IRON);
		p.put(-1,0,0,IRON);
		for (int x=-11;x<=-4;x++) {
			int z=x< -8?-2:x< -6?-1:0;
			p.put(x,0,z,x==-7?Blocks.GRAVEL:Blocks.COARSE_DIRT);
			if (x%3!=0) p.put(x,0,z+1,Blocks.ROOTED_DIRT);
		}
		p.box(-7,4,-7,-4,4,-7,Blocks.IRON_ORE);
		p.put(-6,3,-7,Blocks.IRON_ORE);
		p.box(-7,5,-6,-7,7,-6,BEAM);
		p.box(-7,7,-6,-7,7,-4,BEAM);
		p.hanging(-7,6,-4);
		p.put(-6,1,4,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-3,4,5,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-8,1,-6,Blocks.MOSS_BLOCK);
		p.box(0,6,-3,3,6,-3,BEAM);
		p.box(0,7,-3,0,9,-3,Blocks.IRON_CHAIN);
		p.put(0,10,-3,COPPER);
		p.box(0,10,-6,0,10,-4,BEAM);
		p.hanging(0,5,-3);
	}

	private static void receiver(KingdomLot p) {
		p.box(3,0,-3,9,5,3,Blocks.POLISHED_ANDESITE);
		p.box(4,1,-2,8,4,2,Blocks.AIR);
		p.box(3,0,-2,8,0,2,IRON);
		p.box(3,1,-1,3,3,1,Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			p.box(2,1,s*2,2,4,s*2,Blocks.TUFF_BRICKS);
			p.put(2,1,s*2,PIN);
			p.stair(1,1,s*2,Blocks.POLISHED_TUFF_STAIRS,EAST);
			p.corbel(2,3,s,Blocks.POLISHED_ANDESITE_STAIRS,s<0?NORTH:SOUTH);
			p.box(4,5,s,8,5,s,Blocks.QUARTZ_BRICKS);
			for (int x:new int[]{4,6,8}) {
				p.put(x,4,2*s,COPPER);
				p.corbel(x,4,s,Blocks.QUARTZ_STAIRS,s<0?NORTH:SOUTH);
				p.put(x,0,s,GRILLE);
			}
			p.box(5,2,3*s,7,2,3*s,Blocks.QUARTZ_BRICKS);
			p.put(6,2,3*s,PIN);
		}
		p.box(2,4,-2,2,4,2,BEAM);
		p.box(2,5,-2,2,5,2,Blocks.DARK_OAK_SLAB);
		p.put(2,4,0,Blocks.OCHRE_FROGLIGHT);
		p.put(3,4,0,PIN);
		p.put(3,1,-3,Blocks.REDSTONE_LAMP);
		p.c.state(4,1,-2,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,EAST));
		var wire=Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE);
		for (int x=5;x<=8;x++) p.c.state(x,1,-2,wire);
		p.put(9,1,-2,Blocks.REDSTONE_LAMP);
		p.put(7,0,0,Blocks.LODESTONE);
		p.box(9,1,-1,9,4,1,Blocks.CHISELED_QUARTZ_BLOCK);
		p.box(9,1,0,9,4,0,Blocks.STAINED_GLASS.red());
		p.box(10,1,0,10,4,0,Blocks.OCHRE_FROGLIGHT);
		p.box(6,5,0,7,5,0,Blocks.SEA_LANTERN);
		p.box(5,1,2,7,1,2,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(4,1,2,Blocks.CRAFTING_TABLE);
		p.put(8,1,2,Blocks.SMITHING_TABLE);
		p.put(8,2,2,Blocks.LANTERN);
		p.box(6,6,0,6,11,0,Blocks.TUFF_BRICKS);
		p.put(6,10,0,COPPER);
		p.put(6,12,0,Blocks.POLISHED_TUFF_SLAB);
		p.stair(5,10,0,Blocks.TUFF_BRICK_STAIRS,EAST);
		p.stair(7,10,0,Blocks.TUFF_BRICK_STAIRS,WEST);
	}
}
