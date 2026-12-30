package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Three lots outside the old circuit. The lodge and the cottage both worked the same copper seam. */
final class LastEmbers {
	private LastEmbers() {}

	static void paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return;
		var centre=ScarBasin.CENTRE;
		int x=land.minX-centre.getX(), z=land.minZ-centre.getZ();
		if (z<=-69 && z+15>=-97) {
			if (x<=49 && x+15>=21) CinderMason.paint(lot(land,centre.offset(35,0,-83),false));
			if (x<=-20 && x+15>=-48) guild(lot(land,centre.offset(-34,0,-83),false));
		}
		if (x<=-69 && x+15>=-97 && z<=48 && z+15>=20)
			EmberCottage.paint(lot(land,centre.offset(-83,0,34),true));
	}

	private static KingdomLot lot(RealmLandscape land,BlockPos foot,boolean east) {
		int x=foot.getX(),y=foot.getY(),z=foot.getZ();
		var canvas=east ? new KingdomCanvas(1,z-land.minZ-15,land.minX-x,
				(u,h,v,s)->land.state(x+v,y+h,z-u,s.rotate(Rotation.COUNTERCLOCKWISE_90)))
				: new KingdomCanvas(1,land.minX-x,land.minZ-z,(u,h,v,s)->land.state(x+u,y+h,z+v,s));
		return new KingdomLot(canvas,0,0,0);
	}

	static void track(KingdomLot p,int z,int left,int right) {
		p.box(left,0,z,right,0,z,Blocks.COARSE_DIRT);
		if (right-left>=2) p.box(left+1,0,z,right-1,0,z,Blocks.ANDESITE);
	}

	private static final Block TIE=Blocks.STRIPPED_DARK_OAK_WOOD, CHAR=Blocks.POLISHED_BASALT;
	private static final Block STONE=Blocks.TUFF_BRICKS, WORN=Blocks.CRACKED_STONE_BRICKS;
	private static final Block EDGE=Blocks.POLISHED_ANDESITE, CAP=Blocks.CHISELED_TUFF_BRICKS;
	private static final Block TRIM=Blocks.CUT_COPPER.waxed().exposed(), WOOD=Blocks.SPRUCE_PLANKS;
	private static final Block ASH=Blocks.COBBLED_DEEPSLATE, SOOT=Blocks.BLACKSTONE;
	private static final Block RAFTER=Blocks.DARK_OAK_STAIRS;

	private static void guild(KingdomLot p) {
		track(p,13,3,5);
		track(p,12,2,5);
		track(p,11,2,4);
		track(p,10,0,4);
		track(p,9,-1,3);
		track(p,8,-1,2);
		p.box(-2,0,7,2,0,7,EDGE);
		p.box(-8,0,-7,8,0,6,STONE);
		p.box(-7,0,-6,7,0,5,WOOD);
		p.box(-2,0,-6,2,0,6,EDGE);
		for (int z:new int[]{-6,-2,2,6}) p.box(-7,0,z,7,0,z,TIE);
		for (int x:new int[]{-2,2}) p.box(x,0,-6,x,0,6,STONE);
		p.box(-1,0,-5,1,0,6,Blocks.ANDESITE);
		p.put(0,0,0,TRIM);
		p.put(0,0,1,Blocks.CHISELED_COPPER.waxed().weathered());
		p.put(0,0,2,TRIM);
		greatWindow(p);
		trusses(p);
		ruin(p);
		workshop(p);
		sawpit(p);
		shoring(p);
	}

	// Only the west half of the groined entry survived. The bronze socket
	// carried a carpenter's square, a second one lies with the fallen timbers.
	private static void greatWindow(KingdomLot p) {
		for (int x:new int[]{-8,-3}) {
			p.box(x,1,6,x,8,6,STONE);
			p.box(x,1,7,x,2,7,EDGE);
			p.box(x,3,7,x,6,7,Blocks.ANDESITE_WALL);
			p.put(x,7,7,CAP);
			p.corbel(x,8,7,Blocks.TUFF_BRICK_STAIRS,NORTH);
		}
		p.box(-7,1,6,-4,2,6,STONE);
		p.box(-7,2,7,-4,2,7,Blocks.POLISHED_ANDESITE_SLAB);
		p.box(-6,3,6,-6,6,6,Blocks.TUFF_BRICK_WALL);
		p.box(-8,7,6,-3,8,6,TIE);
		p.corbel(-7,6,6,Blocks.STONE_BRICK_STAIRS,WEST);
		p.corbel(-4,6,6,Blocks.STONE_BRICK_STAIRS,EAST);
		p.put(-5,7,7,TRIM);
		p.put(-5,8,7,Blocks.CHISELED_COPPER.waxed().weathered());
		p.box(-7,9,6,-4,10,6,Blocks.DYED_TERRACOTTA.yellow());
		p.box(-5,9,6,-5,12,6,TIE);
		p.put(-4,10,6,CHAR);
		p.put(-4,9,6,Blocks.AIR);
		p.box(-2,1,6,-2,5,6,EDGE);
		p.box(2,1,6,2,3,6,STONE);
		p.put(2,4,6,WORN);
		p.put(3,1,6,CAP);
		p.put(-2,5,6,CAP);
		p.put(2,1,7,WORN);
		p.put(3,1,8,Blocks.POLISHED_TUFF_SLAB);
		p.put(4,0,9,Blocks.PODZOL);
		p.put(4,1,9,Blocks.FERN);
		p.put(5,0,8,Blocks.COARSE_DIRT);
		p.put(6,0,8,Blocks.COARSE_DIRT);
		p.put(6,1,8,Blocks.DEAD_BUSH);
		p.corbel(-1,5,6,Blocks.POLISHED_ANDESITE_STAIRS,WEST);
		p.box(-2,6,6,-1,6,6,STONE);
		p.put(-1,7,6,WORN);
		p.put(0,6,6,Blocks.STONE_BRICK_SLAB);
		p.box(-3,1,8,-3,1,9,Blocks.COBBLESTONE_SLAB);
	}

	private static void trusses(KingdomLot p) {
		p.box(-8,1,-7,-8,2,5,STONE);
		for (int z:new int[]{-7,-2,2}) {
			p.box(-8,2,z,-8,6,z,TIE);
			p.put(-8,2,z,CAP);
			p.box(-7,6,z,-4,6,z,TIE);
			p.corbel(-7,5,z,RAFTER,WEST);
			p.put(-4,6,z,CHAR);
			p.box(-8,1,z,-9,1,z,EDGE);
			p.stair(-9,2,z,Blocks.TUFF_BRICK_STAIRS,EAST);
		}
		p.box(-8,6,-7,-8,7,6,TIE);
		for (int z:new int[]{-6,-3,1,3,5})
			p.box(-8,3,z,-8,5,z,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(-8,5,-1,Blocks.COBWEB);
		// Torn tile ends stop at different rafters. The last two carry bare purlins.
		int[] cut={-1,-4,-6,-5,0,3,6};
		for (int i=0;i<cut.length;i++) {
			int x=i-10,y=7+Math.min(i,10-i);
			p.box(x,y-1,cut[i],x,y-1,7,TIE);
			for (int z=cut[i];z<=7;z++) {
				if (z==7) p.stair(x,y,z,RAFTER,i<5?EAST:WEST);
				else if (z<=cut[i]+1) p.put(x,y-1,z,SOOT);
				else if (i==5) p.put(x,y,z,Blocks.BRICK_SLAB);
				else p.stair(x,y,z,i==0?RAFTER:Blocks.BRICK_STAIRS,i<5?EAST:WEST);
			}
		}
		p.box(-8,7,-7,-8,8,-4,CHAR);
		p.box(-7,8,-7,-6,8,-7,SOOT);
		p.put(-6,9,-7,Blocks.BLACKSTONE_SLAB);
		p.put(-8,9,-6,Blocks.BLACKSTONE_SLAB);
		p.box(-5,7,2,-5,11,2,TIE);
		p.box(-7,6,-2,-7,8,-2,TIE);
		p.put(-5,9,1,TRIM);
		p.box(-5,4,-2,-5,5,-2,Blocks.IRON_CHAIN);
		p.hanging(-5,3,-2);
	}

	private static void ruin(KingdomLot p) {
		int[] skyline={6,6,5,7,8,5,4,2,3,2,1,1,0,2,4,3};
		for (int i=0;i<skyline.length;i++) {
			int x=i-7,h=skyline[i];
			if (h==0) continue;
			p.box(x,1,-7,x,h,-7,STONE);
			p.put(x,h,-7,h>=5?SOOT:WORN);
			if (h>=5) p.put(x,h-1,-7,ASH);
		}
		p.box(-7,3,-7,-6,4,-7,Blocks.AIR);
		p.box(-5,2,-7,-5,6,-7,TIE);
		p.box(-3,1,-7,-3,6,-7,CHAR);
		p.box(-4,1,-8,-2,1,-8,Blocks.TUFF_SLAB);
		p.box(8,1,-6,8,1,4,WORN);
		p.box(8,2,-6,8,2,-4,STONE);
		p.box(8,2,-3,8,4,-3,CHAR);
		p.box(8,2,2,8,6,2,CHAR);
		p.box(7,6,2,8,6,2,SOOT);
		p.put(8,7,2,ASH);
		p.put(8,4,3,Blocks.COBWEB);
		p.put(8,2,4,Blocks.COBBLESTONE_SLAB);
		p.box(5,0,-2,8,0,4,ASH);
		p.box(6,0,2,9,0,3,SOOT);
		p.box(3,0,1,5,0,2,WORN);
		p.box(3,1,5,5,1,5,TIE);
		p.box(5,1,4,7,1,4,CHAR);
		p.box(6,1,3,9,1,3,SOOT);
		p.put(6,1,4,TRIM);
		p.put(6,2,4,Blocks.CHISELED_COPPER.waxed().weathered());
		p.put(5,2,4,Blocks.DARK_OAK_SLAB);
		p.put(4,1,4,Blocks.MUD_BRICK_SLAB);
		p.box(10,0,2,11,0,3,Blocks.COARSE_DIRT);
		p.put(10,1,3,Blocks.DEAD_BUSH);
		p.put(6,1,7,WORN);
		p.put(7,1,7,Blocks.TUFF_SLAB);
		p.put(8,1,8,Blocks.MOSS_CARPET);
		p.box(-10,0,4,-9,0,6,Blocks.PODZOL);
		p.put(-10,1,5,Blocks.FERN);
		p.put(-9,1,5,Blocks.DARK_OAK_SLAB);
		p.put(-8,1,8,Blocks.MOSSY_COBBLESTONE);
		p.put(-7,1,8,Blocks.STONE_BRICK_SLAB);
		p.put(-7,1,9,Blocks.MOSS_CARPET);
	}

	private static void workshop(KingdomLot p) {
		p.workstation(-7,1,-6,Blocks.BARREL);
		p.workstation(-6,1,-6,Blocks.STONECUTTER);
		p.workstation(-5,1,-6,Blocks.GRINDSTONE);
		p.box(-5,1,-5,-4,1,-5,Blocks.TUFF_SLAB);
		p.box(-4,1,-6,-3,1,-6,ASH);
		p.workstation(-4,1,-6,Blocks.BLAST_FURNACE);
		p.box(-4,2,-6,-3,3,-6,CHAR);
		p.put(-4,4,-6,Blocks.CHISELED_DEEPSLATE);
		p.box(-7,1,0,-4,1,0,WOOD);
		p.put(-6,1,0,Blocks.CRAFTING_TABLE);
		p.put(-7,2,0,Blocks.FLOWER_POT);
		p.put(-4,2,0,Blocks.CHIPPED_ANVIL);
		p.stair(-5,1,1,Blocks.SPRUCE_STAIRS,SOUTH);
		p.put(-6,1,3,Blocks.BARREL);
		p.put(-6,2,3,Blocks.POTTED_DEAD_BUSH);
		p.box(3,1,-5,5,1,-5,Blocks.CHISELED_STONE_BRICKS);
		p.box(4,2,-5,5,2,-5,Blocks.MOSS_CARPET);
		p.put(3,2,-5,Blocks.CHISELED_TUFF);
		p.put(6,1,-5,Blocks.TUFF_BRICK_SLAB);
	}

	// The outer saw shed has torn away from the eastern post. A slate
	// eave still hangs over the rear rack; its front half fell on the trestle.
	private static void sawpit(KingdomLot p) {
		p.box(9,0,-5,11,0,5,Blocks.COARSE_DIRT);
		p.box(10,0,-4,12,0,-1,Blocks.PODZOL);
		p.box(9,0,-3,11,0,1,TIE);
		p.box(9,0,-1,10,0,0,WOOD);
		p.box(12,0,1,12,0,6,Blocks.ROOTED_DIRT);
		p.box(8,0,5,11,0,7,Blocks.COARSE_DIRT);
		p.box(8,0,8,9,0,9,Blocks.PODZOL);
		p.box(8,5,-3,9,5,-3,CHAR);
		p.box(8,6,-3,8,7,-3,SOOT);
		p.box(12,1,-3,12,4,-3,TIE);
		p.put(12,1,-3,CAP);
		p.box(9,4,-3,11,4,-3,TIE);
		p.corbel(11,3,-3,RAFTER,EAST);
		p.box(9,6,-4,9,6,0,TIE);
		p.box(10,5,-4,10,5,-1,TIE);
		p.box(11,4,-4,11,4,-2,TIE);
		p.box(12,4,-4,12,4,-2,SOOT);
		for (int z=-4;z<=0;z++) {
			p.stair(9,7,z,z==0?RAFTER:Blocks.DEEPSLATE_TILE_STAIRS,WEST);
			if (z<=-2) p.stair(10,6,z,Blocks.DEEPSLATE_TILE_STAIRS,WEST);
			if (z<=-3) p.stair(11,5,z,Blocks.DEEPSLATE_TILE_STAIRS,WEST);
		}
		p.put(9,5,0,Blocks.COBWEB);
		p.box(9,1,-3,10,1,-3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(10,2,-3,Blocks.BARREL);
		p.put(11,1,-3,Blocks.DEEPSLATE_TILE_SLAB);
		p.box(10,1,2,12,1,2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.workstation(11,2,2,Blocks.STONECUTTER);
		p.put(12,2,2,Blocks.DEEPSLATE_TILE_SLAB);
		p.put(10,2,2,Blocks.SPRUCE_SLAB);
		p.box(11,1,4,12,1,4,CHAR);
		p.box(10,1,5,11,1,5,Blocks.DEEPSLATE_TILE_SLAB);
		p.put(11,2,4,Blocks.CRACKED_DEEPSLATE_TILES);
		p.put(12,2,4,SOOT);
		p.put(12,3,4,ASH);
		p.put(11,1,6,Blocks.DEEPSLATE_BRICK_SLAB);
		p.put(10,1,7,Blocks.DEAD_BUSH);
		p.put(9,1,8,Blocks.SHORT_GRASS);
		p.put(8,1,9,Blocks.FERN);
		p.box(13,0,-1,13,0,2,Blocks.MOSS_BLOCK);
		p.put(13,1,0,Blocks.FERN);
		p.put(13,1,1,Blocks.DEEPSLATE_TILE_SLAB);
		p.put(13,1,2,Blocks.AZALEA);
		p.box(8,0,-8,10,0,-6,Blocks.ROOTED_DIRT);
		p.put(9,1,-7,Blocks.MOSSY_COBBLESTONE);
		p.put(10,1,-7,Blocks.FERN);
		p.put(9,1,-6,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	private static void shoring(KingdomLot p) {
		p.box(-11,0,-3,-9,0,4,Blocks.PODZOL);
		p.box(-11,0,4,-9,0,7,Blocks.ROOTED_DIRT);
		p.box(-10,0,6,-8,0,8,Blocks.PODZOL);
		p.box(-7,0,8,-4,0,10,Blocks.ROOTED_DIRT);
		p.box(-12,1,0,-11,1,3,Blocks.MOSS_BLOCK);
		p.box(-11,1,3,-10,1,4,Blocks.MOSS_BLOCK);
		p.put(-12,2,1,Blocks.FERN);
		p.put(-11,2,2,Blocks.AZALEA);
		p.put(-11,2,4,Blocks.FERN);
		p.put(-11,1,5,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-12,1,4,Blocks.COBBLESTONE_SLAB);
		p.put(-10,1,7,STONE);
		p.put(-10,2,7,TIE);
		p.put(-10,1,6,WORN);
		p.box(-10,2,6,-9,2,6,TIE);
		p.box(-9,3,6,-9,4,6,TIE);
		p.corbel(-9,5,6,RAFTER,EAST);
		p.stair(-10,3,6,RAFTER,EAST);
		p.put(-9,1,7,Blocks.MOSSY_COBBLESTONE);
		p.put(-10,1,8,Blocks.AZALEA);
		p.put(-9,1,8,Blocks.SHORT_GRASS);
		p.put(-7,1,10,Blocks.FERN);
		p.put(-6,1,9,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(-5,1,9,Blocks.SHORT_GRASS);
		p.put(-4,1,10,Blocks.SHORT_GRASS);
		p.put(-3,0,10,Blocks.COARSE_DIRT);
		p.put(-1,0,10,Blocks.COBBLESTONE);
		p.put(1,0,11,Blocks.ROOTED_DIRT);
		p.put(2,0,12,Blocks.MOSSY_COBBLESTONE);
		p.put(3,0,12,Blocks.CRACKED_STONE_BRICKS);
		p.put(5,0,11,Blocks.COARSE_DIRT);
		p.put(6,0,10,Blocks.ROOTED_DIRT);
		p.put(6,1,10,Blocks.FERN);
	}
}
