package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Before the road was paved the watch handed the night roll to the bakers through here. */
final class SunrefugeCellar {
	private static final Block PILLAR=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block KEY=Blocks.CHISELED_STONE_BRICKS;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final Block STONE=Blocks.STONE_BRICKS;
	private static final Block STEP=Blocks.STONE_BRICK_STAIRS;
	private SunrefugeCellar() {}

	static void paint(KingdomLot p) {
		p.box(-6,-10,-8,9,-4,3,STONE);
		p.box(-5,-8,-7,8,-5,2,Blocks.AIR);
		p.box(-5,-9,-7,8,-9,2,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-6,-2,1}) p.box(-5,-9,z,8,-9,z,Blocks.STRIPPED_OAK_WOOD);
		for (int x:new int[]{-5,0,4,8}) {
			p.box(x,-5,-7,x,-5,2,PILLAR);
			p.box(x,-8,-7,x,-6,-7,PILLAR);
			p.box(x,-8,2,x,-6,2,PILLAR);
			p.corbel(x,-6,-6,Blocks.DARK_OAK_STAIRS,NORTH);
			p.corbel(x,-6,1,Blocks.DARK_OAK_STAIRS,SOUTH);
			p.put(x,-5,-3,LAMP);
			p.hanging(x,-6,-3);
		}
		p.box(-5,-8,-1,-5,-6,0,Blocks.BOOKSHELF);
		p.box(-1,-8,-7,2,-6,-7,Blocks.BOOKSHELF);
		p.workstation(-1,-8,-5,Blocks.LECTERN);
		p.put(-2,-8,-5,Blocks.CARTOGRAPHY_TABLE);
		p.put(-2,-7,-5,Blocks.LANTERN);
		p.box(2,-8,-5,3,-8,-5,Blocks.DARK_OAK_SLAB);
		p.box(1,-8,2,3,-8,2,Blocks.BARREL);
		p.put(2,-7,2,Blocks.CAKE);
		p.box(5,-8,-7,7,-8,-7,Blocks.HAY_BLOCK);
		p.put(6,-7,-7,Blocks.HAY_BLOCK);
		p.put(6,-8,-6,Blocks.HAY_BLOCK);
		p.stair(5,-8,-6,Blocks.SPRUCE_STAIRS,NORTH);
		// Ten risers including the threshold. Both shafts retain a roof under the traffic.
		for (int i=0;i<9;i++) {
			int z=-14+i;
			p.box(-4,-1-i,z,-3,-1-i,z,STONE);
			p.box(-4,-i,z,-3,3-i,z,Blocks.AIR);
			for (int x=-4;x<=-3;x++) p.stair(x,-i,z,STEP,NORTH);
			if (i>=5) p.box(-4,4-i,z,-3,4-i,z,i==6?PILLAR:STONE);
			int out=4+i;
			if (i<=3) p.box(6,-4+i,out,7,-4+i,out,i==2?PILLAR:STONE);
			p.box(6,-9+i,out,7,-9+i,out,STONE);
			p.box(6,-8+i,out,7,-5+i,out,Blocks.AIR);
			for (int x=6;x<=7;x++) p.stair(x,-8+i,out,STEP,SOUTH);
			for (int j=0;j<4;j++) {
				if (j-i<=0) p.put(-5,j-i,z,j==2 && i==4?LAMP:i==6?PILLAR:STONE);
				if (j-i<0) p.put(-2,j-i,z,j==1 && i==6?LAMP:i==6?PILLAR:STONE);
				if (j+i<8) p.put(5,j+i-8,out,j==1 && i==4?LAMP:i==2?PILLAR:STONE);
				if (j+i<=8) p.put(8,j+i-8,out,i==2?j==2?LAMP:PILLAR:STONE);
			}
		}
		p.box(6,-9,3,7,-9,3,Blocks.SPRUCE_PLANKS);
		p.box(6,-8,3,7,-5,3,Blocks.AIR);
		p.box(6,-8,2,7,-5,2,Blocks.AIR);
		p.box(6,-8,1,7,-6,1,Blocks.AIR);
		p.box(5,1,8,8,1,8,STONE);
		for (int x:new int[]{5,8}) {
			p.box(x,1,9,x,1,13,STONE);
			p.put(x,1,13,KEY);
			p.box(x,2,9,x,4,9,PILLAR);
			p.box(x,2,13,x,4,13,PILLAR);
			p.hanging(x,3,14);
			p.box(x,4,8,x,4,14,PILLAR);
		}
		for (int z=8;z<=14;z++) {
			p.stair(4,4,z,Blocks.SPRUCE_STAIRS,EAST);
			p.stair(9,4,z,Blocks.SPRUCE_STAIRS,WEST);
			p.stair(5,5,z,Blocks.SPRUCE_STAIRS,EAST);
			p.stair(8,5,z,Blocks.SPRUCE_STAIRS,WEST);
			p.box(6,5,z,7,5,z,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(6,6,z,7,6,z,Blocks.DARK_OAK_SLAB);
		}
	}
}
