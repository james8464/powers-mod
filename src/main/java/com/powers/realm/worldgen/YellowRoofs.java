package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.YellowHouses.AMBER;
import static com.powers.realm.worldgen.YellowHouses.BEAM;
import static com.powers.realm.worldgen.YellowHouses.CLOTH;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;

/** A high wax loft, a long inn facing the lane under its eaves, a glass lean-to and a twin granary. */
final class YellowRoofs {
	private YellowRoofs() {}

	static void paint(KingdomLot p,int w,int house) {
		switch (house) {
			case 0 -> {
				ridge(p,-7,7,-6,5,18);
				dormer(p.at(0,1,3));
				stack(p,3,19);
				p.box(-1,11,6,1,11,6,SPRUCE_PLANKS);
				p.put(0,12,6,HONEYCOMB_BLOCK);
				p.put(0,13,6,IRON_CHAIN);
				p.put(0,14,6,DARK_OAK_LOG);
				p.hanging(0,10,6);
			}
			case 1 -> {
				ridge(p.at(0,0,1),-7,6,-w,w,18);
				dormer(p.at(3,0,0));
				dormer(p.at(-2,0,2));
				stack(p,5,17);
			}
			case 2 -> {
				ridge(p,-6,6,-6,5,17);
				conservatory(p);
			}
			case 3 -> {
				ridge(p.at(-4,0,0),-4,4,-6,5,16);
				ridge(p.at(4,0,0),-4,4,-6,5,15);
				stack(p,5,17);
				// The granary's loading jib hangs over its own open counter.
				p.box(4,13,5,4,13,8,DARK_OAK_LOG);
				p.box(4,9,8,4,12,8,IRON_CHAIN);
				p.put(4,8,8,HAY_BLOCK);
				p.put(4,7,8,SPRUCE_TRAPDOOR);
			}
		}
	}

	private static void ridge(KingdomLot p,int left,int right,int back,int front,int peak) {
		for (int x=left;x<=right;x++) {
			int top=peak-Math.abs(x);
			boolean eave=x==left || x==right;
			if (!eave) {
				p.box(x,11,back,x,top-1,back,SMOOTH_SANDSTONE);
				p.box(x,11,front,x,top-1,front,SMOOTH_SANDSTONE);
			}
			for (int z=back-1;z<=front+1;z++) {
				boolean rim=z==back-1 || z==front+1;
				boolean beam=rim || z==back || z==front || z==-2 || z==2;
				p.put(x,top-1,z,beam || eave ? BEAM : SPRUCE_PLANKS);
				if (x==0) {
					p.put(0,top,z,rim?DARK_OAK_LOG:STONE_BRICKS);
					p.put(0,top+1,z,rim?DARK_OAK_SLAB:STONE_BRICK_SLAB);
				} else {
					boolean worn=z<=back+2 && Math.abs(x)>=3 || z>1 && z<=3 && x<left+3;
					Block tile=rim || eave ? DARK_OAK_STAIRS : worn ? MOSSY_COBBLESTONE_STAIRS :
							Math.abs(x)<=2 ? STONE_BRICK_STAIRS : COBBLESTONE_STAIRS;
					p.stair(x,top,z,tile,x>0?WEST:EAST);
					if (rim && !eave && Math.abs(x)>1) p.corbel(x,top-2,z,SPRUCE_STAIRS,x<0?EAST:WEST);
				}
			}
		}
		light(p.at(0,front,0),peak);
		light(p.at(0,back,2),peak);
	}

	private static void light(KingdomLot p,int peak) {
		int top=peak>=17?14:12;
		for (int x:new int[]{-1,1}) {
			p.box(x,11,0,x,top,0,STRIPPED_OAK_WOOD);
			p.shutter(x,12,1,SPRUCE_TRAPDOOR);
		}
		p.box(0,11,0,0,top,0,STAINED_GLASS.yellow());
		p.box(-1,top+1,0,1,top+1,0,BEAM);
		if (peak<17) return;
		p.box(-4,11,0,4,11,0,BEAM);
		p.box(0,top+1,0,0,peak-2,0,CLOTH);
		for (int s:new int[]{-1,1}) {
			p.box(3*s,12,0,3*s,peak-4,0,DARK_OAK_LOG);
			p.put(2*s,12,0,CLOTH);
			p.corbel(2*s,13,1,SPRUCE_STAIRS,s<0?WEST:EAST);
		}
	}

	// The dormer replaces only the tiles below the intersection with the main slope.
	private static void dormer(KingdomLot p) {
		for (int u=-2;u<=2;u++) {
			int top=16-Math.abs(u);
			for (int d=3;d<=6;d++) {
				if (18-d>top) continue;
				if (Math.abs(u)<=1 && d<=5) p.box(u,12,d,u,top-1,d,Math.abs(u)==1?BEAM:AIR);
				p.put(u,top-1,d,SPRUCE_PLANKS);
				if (u==0) p.put(u,top,d,d==6?DARK_OAK_LOG:STONE_BRICKS);
				else p.stair(u,top,d,d==6?DARK_OAK_STAIRS:COBBLESTONE_STAIRS,u<0?EAST:WEST);
			}
		}
		p.put(0,12,5,STRIPPED_OAK_WOOD);
		p.box(0,13,5,0,14,5,STAINED_GLASS.yellow());
		p.put(0,12,6,SPRUCE_SLAB);
	}

	private static void stack(KingdomLot p,int x,int top) {
		p.box(x,2,-4,x,6,-4,STONE_BRICKS);
		p.box(x,7,-4,x,top-2,-4,BRICKS);
		p.put(x,top-1,-4,STONE_BRICKS);
		p.put(x,top,-4,BRICK_WALL);
		p.put(x,top+1,-4,BRICK_SLAB);
	}

	private static void conservatory(KingdomLot p) {
		// A sunken glazed end bay. Leave two clear blocks through the old wall.
		p.box(4,1,-3,8,1,2,STONE_BRICKS);
		p.box(4,2,-3,8,5,2,AIR);
		p.box(4,2,-3,4,5,2,OAK_PLANKS);
		p.box(4,2,-1,4,4,0,AIR);
		for (int z=-3;z<=2;z++) {
			boolean rib=z==-3 || z==2;
			p.put(8,2,z,MOSSY_COBBLESTONE);
			if (rib) p.box(8,2,z,8,4,z,DARK_OAK_LOG);
			else {
				p.at(8,z,3).across(0,3,0,GLASS_PANE);
				p.at(8,z,3).across(0,4,0,STAINED_GLASS_PANE.yellow());
			}
			for (int x=5;x<=8;x++) {
				int y=x<7?6:5;
				if (rib && x<8) {
					p.put(x,2,z,STRIPPED_OAK_WOOD);
					for (int h=3;h<y;h++) p.across(x,h,z,h==y-1?AMBER:GLASS_PANE);
				}
				p.put(x,y,z,rib || x==5 || x==8?BEAM:GLASS);
			}
			p.stair(9,5,z,SPRUCE_STAIRS,WEST);
		}
	}
}
