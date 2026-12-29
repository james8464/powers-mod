package com.powers.realm.worldgen;

import net.minecraft.core.Direction;

import static net.minecraft.world.level.block.Blocks.ACACIA_PLANKS;
import static net.minecraft.world.level.block.Blocks.ACACIA_SLAB;
import static net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BLAST_FURNACE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POTTED_ORANGE_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Two amber bays flank the clock tower. */
final class OrangeClockmaker {
	private OrangeClockmaker() {}

	// Two amber bays frame a raised, squared-off scroll. The upper room looks into the open turret.
	static void paint(KingdomLot p) {
		OrangeNeighbours.shell(p,9,11);
		p.box(-8,6,-10,8,6,-2,SPRUCE_PLANKS);
		for(int z:new int[]{-11,-1}) p.box(-8,6,z,8,6,z,OrangeNeighbours.RIB);
		for(int s:OrangeNeighbours.SIDES) {
			p.box(s*9,6,-10,s*9,6,-2,OrangeNeighbours.RIB);
			var end=p.at(s*9,-6,s>0?3:1);
			for(int y:new int[]{1,7}) {
				OrangeNeighbours.casement(end,y);
				OrangeNeighbours.casement(p.at(s*5,-11,2),y);
			}
			amberBay(p.at(s*5,-1,0));
			for(int z:new int[]{-1,-11}) {
				p.box(s*9,1,z,s*9,11,z,QUARTZ_PILLAR);
				p.put(s*9,6,z,OrangeNeighbours.CAP);
			}
			p.corbel(s*9,10,0,ACACIA_STAIRS,Direction.NORTH);
			p.box(s*3,1,0,s*3,11,0,QUARTZ_PILLAR);
			p.put(s*3,2,0,CHISELED_QUARTZ_BLOCK);
			p.put(s*3,10,0,OrangeNeighbours.CAP);
		}
		OrangeNeighbours.entrance(p,SPRUCE_DOOR);
		p.box(-2,5,-1,2,11,-1,SMOOTH_QUARTZ);
		for(int y:new int[]{5,8,11}) p.box(-1,y,0,1,y,0,OrangeNeighbours.CLAY);
		for(int s:OrangeNeighbours.SIDES) {
			int y=s>0?6:9;
			p.box(s*2,y,0,s*2,y+1,0,OrangeNeighbours.CLAY);
			p.put(-s*2,s>0?6:10,0,CHISELED_RED_SANDSTONE);
		}

		// A hip on either shoulder meets the taller bell roof. Leave the well of light open.
		for(int x=-10;x<=10;x++) for(int z=-12;z<=0;z++) {
			int a=Math.abs(x);
			if(a<=3 && z>=-7 && z<=-2) continue;
			int d=Math.min(10-a,6-Math.abs(z+6));
			if(d==0) p.put(x,12,z,DARK_OAK_SLAB);
			else p.box(x,12,z,x,12+Math.min(2,d-1),z,d<2?OrangeNeighbours.BEAM:BRICKS);
		}
		for(int x=-4;x<=4;x++) for(int z=-9;z<=-1;z++) {
			int d=Math.max(Math.abs(x),Math.abs(z+5));
			if(d==4) {
				p.box(x,12,z,x,14,z,SMOOTH_QUARTZ);
				if(x==0 || z==-5) p.put(x,13,z,STAINED_GLASS.orange());
				if(Math.abs(x)==4 && (z==-1 || z==-9)) p.box(x,12,z,x,14,z,OrangeNeighbours.RIB);
			}
		}
		for(int x=-5;x<=5;x++) for(int z=-10;z<=0;z++) {
			int d=Math.max(Math.abs(x),Math.abs(z+5));
			int y=20-d;
			p.put(x,y-1,z,d>=4?OrangeNeighbours.BEAM:ACACIA_PLANKS);
			if(d==5) p.put(x,y,z,BRICK_SLAB);
			else if(Math.abs(x)==Math.abs(z+5)) p.put(x,y,z,OrangeNeighbours.CAP);
			else {
				Direction in=Math.abs(x)==d?(x<0?Direction.EAST:Direction.WEST):(z<-5?Direction.SOUTH:Direction.NORTH);
				p.stair(x,y,z,d<=2?SMOOTH_RED_SANDSTONE_STAIRS:BRICK_STAIRS,in);
			}
		}
		p.put(0,13,-2,OCHRE_FROGLIGHT);
		for(int s:OrangeNeighbours.SIDES) p.put(s,13,0,CUT_RED_SANDSTONE_SLAB);
		p.put(0,21,-5,DARK_OAK_FENCE);
		p.put(0,22,-5,LANTERN);

		// Walk in, turn left and ascend north. The last tread is flush with the upper floor.
		p.box(-7,6,-8,-6,6,-5,AIR);
		for(int x=-7;x<=-6;x++) for(int step=1;step<=6;step++) {
			int z=-2-step;
			if(step>1) p.box(x,1,z,x,step-1,z,SPRUCE_PLANKS);
			p.stair(x,step,z,SPRUCE_STAIRS,Direction.NORTH);
		}
		for(int z=-8;z<=-5;z++) {
			p.at(-8,z,1).across(0,7,0,DARK_OAK_FENCE);
			p.at(-5,z,1).across(0,7,0,DARK_OAK_FENCE);
			if(z<-6) p.workstation(-6,1,z,BARREL);
		}
		p.box(-7,7,-4,-5,7,-4,BOOKSHELF);
		p.put(-5,8,-4,LANTERN);
		p.box(-1,1,-10,1,4,-10,OrangeNeighbours.BEAM);
		p.box(-2,5,-10,2,5,-10,SPRUCE_PLANKS);
		p.box(-4,1,-10,-2,1,-10,BARREL);
		p.workstation(-4,2,-10,GRINDSTONE);
		p.put(-2,2,-10,LANTERN);
		p.box(-2,1,-7,1,1,-4,CARPET.orange());
		p.box(-1,1,-6,0,1,-5,CARPET.red());
		p.box(8,7,-9,8,7,-4,SPRUCE_PLANKS);
		p.put(8,8,-8,LANTERN);
		p.put(8,8,-4,POTTED_WHITE_TULIP);
		p.box(8,8,-9,8,10,-9,BOOKSHELF);
		p.box(8,10,-8,8,10,-3,OrangeNeighbours.BEAM);
		p.box(8,7,-3,8,9,-3,BOOKSHELF);
		p.put(0,4,-10,CHISELED_RED_SANDSTONE);
		p.box(0,2,-10,0,3,-10,IRON_CHAIN);
		p.put(0,1,-10,OCHRE_FROGLIGHT);
		p.box(3,1,-10,8,1,-10,SPRUCE_PLANKS);
		p.workstation(3,1,-10,SMITHING_TABLE);
		p.workstation(4,1,-10,BLAST_FURNACE);
		p.workstation(5,2,-10,GRINDSTONE);
		p.put(7,2,-10,POTTED_WHITE_TULIP);
		p.workstation(8,1,-10,BARREL);
		p.box(3,1,-6,6,1,-6,DARK_OAK_PLANKS);
		p.put(3,2,-6,LANTERN);
		p.put(5,2,-6,HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.stair(5,1,-7,ACACIA_STAIRS,Direction.NORTH);
		p.box(8,1,-4,8,4,-2,BOOKSHELF);
		for(int s:OrangeNeighbours.SIDES) {
			p.put(s*3,5,-5,IRON_CHAIN);
			p.hanging(s*3,4,-5);
			p.box(s*2,7,-10,s*2,10,-10,BOOKSHELF);
			p.put(s*3,7,-10,SPRUCE_PLANKS);
			p.put(s*3,8,-10,s>0?POTTED_ORANGE_TULIP:LANTERN);
		}
		p.box(0,13,-5,0,18,-5,IRON_CHAIN);
		p.box(-1,12,-5,1,12,-5,OrangeNeighbours.CAP);
		for(int x=-1;x<=1;x++) p.hanging(x,11,-5);
		OrangeNeighbours.daybed(p,6,7,-9,WOOL.red());
		p.box(-2,7,-7,2,7,-4,CARPET.red());
		p.box(-1,7,-6,1,7,-5,CARPET.orange());
		p.box(4,7,-2,6,7,-2,SPRUCE_PLANKS);
		p.workstation(5,7,-2,CARTOGRAPHY_TABLE);
		p.put(6,8,-2,LANTERN);
		p.stair(5,7,-3,OAK_STAIRS,Direction.NORTH);
	}

	private static void amberBay(KingdomLot f) {
		for(int u=-1;u<=1;u++) {
			f.put(u,1,1,CUT_RED_SANDSTONE);
			f.put(u,6,1,OrangeNeighbours.CAP);
			f.put(u,11,1,ACACIA_SLAB);
			for(int y:new int[]{2,7}) {
				for(int h=0;h<4;h++) f.across(u,y+h,0,u==0 && h<3?STAINED_GLASS_PANE.yellow():OrangeNeighbours.AMBER);
				f.corbel(u,y+3,1,ACACIA_STAIRS,Direction.NORTH);
			}
		}
		for(int u:new int[]{-2,2}) {
			f.box(u,1,1,u,10,1,QUARTZ_PILLAR);
			f.put(u,6,1,CHISELED_QUARTZ_BLOCK);
		}
	}
}
