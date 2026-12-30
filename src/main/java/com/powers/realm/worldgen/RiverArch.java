package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** An unfinished gate. Its two independent test leads end in lamps, far short of the crown. */
public final class RiverArch {
	public static final BlockPos ALTAR=RiverWorks.ARCH.offset(0,13,2);
	public static final BlockPos WEST_KEY=RiverWorks.ARCH.offset(-5,14,7);
	public static final BlockPos EAST_KEY=RiverWorks.ARCH.offset(5,14,7);

	private RiverArch() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-37,-27,37,27)) return;
		var west=new KingdomCanvas(c.index,-c.minX-15,c.minZ,
				(x,y,z,state)->c.state(-x,y,z,state.mirror(Mirror.FRONT_BACK)));
		pier(west,true);
		pier(c,false);
		if (c.near(-3,-11,3,27)) centre(new KingdomLot(c,0,0,0));
	}

	private static void pier(KingdomCanvas c,boolean west) {
		if (!c.near(0,-27,37,27)) return;
		var p=new KingdomLot(c,0,0,0);
		margin(c,p,west);
		if (c.near(0,-14,22,15)) podium(c,p);
		if (c.near(4,12,10,27)) cheek(p);
		if (c.near(1,-17,32,8)) RiftSpires.paint(c,west);
		if (c.near(4,-7,7,7)) testLead(p);
		if (c.near(9,-26,37,20)) ArchRigging.paint(c,west);
	}

	// A cart track curls out from behind the lower lights. Beyond the back
	// of the gate, the rock is beginning to split along the line of the arch.
	private static void margin(KingdomCanvas c,KingdomLot p,boolean west) {
		for (int x=Math.max(0,c.minX);x<=Math.min(37,c.minX+15);x++) {
			int track=x<=12?26-Math.max(0,x-8):22-Math.max(0,x-22)/2;
			for (int z=Math.max(-27,c.minZ);z<=Math.min(27,c.minZ+15);z++) {
				if (z>=-13 && (x<4 || x<17 && z<14)) continue;
				int seed=RealmLandscape.hash(west?-x:x,z);
				int step=Math.min(x<=29?Math.abs(z-track):90,z>=8 && z<=19?Math.abs(x-29):90);
				if (z>=8 && (step==0 || step==1 && seed%5!=0)) {
					c.put(x,0,z,seed%7==2?Blocks.PACKED_MUD:seed%3==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
					continue;
				}
				int d=Math.max(x-21,Math.max(-13-z,z-14));
				if (d<=0 && z<=3) continue;
				double ash=RealmLandscape.noise(west?-x:x,z,5)*3.5+seed%5*.35;
				if (d>7+ash) continue;
				c.put(x,0,z,d<=ash?Blocks.BASALT:d<=2+ash?Blocks.COBBLED_DEEPSLATE:
						d<=4+ash?Blocks.TUFF:seed%4==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
			}
		}
		if (west) {
			p.line(6,0,-14,8,0,-20,Blocks.OBSIDIAN);
			p.line(8,0,-20,14,0,-24,Blocks.BLACKSTONE);
			p.line(14,0,-24,27,0,-23,Blocks.TUFF);
			p.line(10,0,-21,17,0,-16,Blocks.BLACKSTONE);
			p.put(10,0,-21,Blocks.CRYING_OBSIDIAN);
			p.put(8,1,-20,Blocks.BLACKSTONE_SLAB);
			p.box(9,1,-20,10,1,-20,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		} else {
			p.line(14,0,-12,18,0,-18,Blocks.BLACKSTONE);
			p.line(18,0,-18,28,0,-17,Blocks.COBBLED_DEEPSLATE);
			p.line(18,0,-18,24,0,-26,Blocks.BASALT);
			p.put(20,1,-18,Blocks.COBBLED_DEEPSLATE_SLAB);
			p.put(24,1,-17,Blocks.STONE_SLAB);
			p.put(22,0,-23,Blocks.OBSIDIAN);
			p.put(18,0,-18,Blocks.CRYING_OBSIDIAN);
		}
	}

	private static void podium(KingdomCanvas c,KingdomLot p) {
		for (int x=Math.max(0,c.minX);x<=Math.min(21,c.minX+15);x++) {
			int back=-13+Math.max(0,x-15), front=14-Math.max(0,x-8)/2-Math.max(0,x-16);
			for (int z=Math.max(back,c.minZ);z<=Math.min(front,c.minZ+15);z++) {
				int distance=Math.min(21-x,Math.min(z-back,front-z));
				int seam=RealmLandscape.hash(x,z);
				if (distance>=2) {
					c.box(x,0,z,x,11,z,Blocks.DEEPSLATE);
					c.put(x,12,z,deck(x,z,seam));
					continue;
				}
				c.box(x,0,z,x,2,z,Blocks.BLACKSTONE);
				c.box(x,3,z,x,9,z,Blocks.NETHER_BRICKS);
				c.put(x,3,z,Blocks.CHISELED_NETHER_BRICKS);
				c.put(x,8,z,Blocks.CRACKED_NETHER_BRICKS);
				c.put(x,10,z,Blocks.POLISHED_BLACKSTONE);
				c.put(x,11,z,Blocks.RED_NETHER_BRICKS);
				c.put(x,12,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
				if (distance==0 && (x<5 && z>0 || z>=8 && z<=11)) continue;
				if (distance==0 && (x+z)%3==0) {
					c.box(x,4,z,x,7,z,Blocks.POLISHED_BASALT);
					c.put(x,10,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
				}
				if (distance==0 && z<6) c.put(x,13,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			}
		}
		// Feet of the switchback and a pair of blind arches on the back.
		for (int x:new int[]{4,12}) {
			p.box(x-2,2,-13,x+2,9,-13,Blocks.POLISHED_BASALT);
			p.box(x-1,2,-13,x+1,8,-13,Blocks.BLACKSTONE);
			p.box(x-1,3,-13,x+1,5,-13,Blocks.SHROOMLIGHT);
			p.box(x-1,3,-14,x+1,5,-14,Blocks.COPPER_GRATE.waxed().exposed());
			p.box(x-2,0,-14,x-2,9,-14,Blocks.NETHER_BRICKS);
			p.box(x+2,0,-14,x+2,9,-14,Blocks.NETHER_BRICKS);
			p.box(x-1,2,-14,x+1,2,-14,Blocks.POLISHED_BLACKSTONE);
			p.box(x-2,9,-14,x+2,9,-14,Blocks.RED_NETHER_BRICKS);
			p.corbel(x-1,8,-14,Blocks.NETHER_BRICK_STAIRS,WEST);
			p.corbel(x+1,8,-14,Blocks.NETHER_BRICK_STAIRS,EAST);
			p.put(x,9,-14,Blocks.CHISELED_NETHER_BRICKS);
			p.put(x,10,-14,Blocks.NETHER_BRICK_SLAB);
		}
		for (int z:new int[]{-8,-3,2}) {
			p.box(21,0,z,22,1,z,Blocks.BLACKSTONE);
			p.box(21,2,z,22,8,z,Blocks.POLISHED_BASALT);
			p.stair(22,9,z,Blocks.NETHER_BRICK_STAIRS,WEST);
			p.put(22,6,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
		}
	}

	private static Block deck(int x,int z,int seam) {
		int d=x+Math.abs(z-2);
		if (d==7 || x==8 && z<7) return Blocks.RED_NETHER_BRICKS;
		if (d==6) return Blocks.POLISHED_BLACKSTONE;
		if (d==5) return Blocks.IRON_BLOCK;
		if (d<5) return d==3 && (x==0 || z==2)?Blocks.GOLD_BLOCK:Blocks.SMOOTH_QUARTZ;
		if (x==3 && z>=7 || x==1 && z< -5) return Blocks.RED_NETHER_BRICKS;
		return seam%5==0?Blocks.CRACKED_DEEPSLATE_BRICKS:Blocks.DEEPSLATE_BRICKS;
	}

	private static void centre(KingdomLot p) {
		// All seven treads end flush with the altar court. No jump at the lip.
		for (int z=15;z<=27;z++) for (int x=-3;x<=3;x++) {
			int rise=27-z;
			p.box(x,0,z,x,Math.max(0,rise-1),z,Blocks.NETHER_BRICKS);
			if (z==27) continue;
			boolean worn=x==1 && z==17 || x==-1 && (z==22 || z==23) || x==0 && z==19;
			p.stair(x,rise,z,Math.abs(x)==3 || worn?Blocks.NETHER_BRICK_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS,NORTH);
		}
		for (int side:new int[]{-1,1}) {
			p.put(side,13,2,Blocks.IRON_BLOCK);
			p.put(2*side,13,2,Blocks.GOLD_BLOCK);
			p.put(2*side,14,2,Blocks.SMOOTH_QUARTZ_SLAB);
			p.stair(side,13,3,Blocks.QUARTZ_STAIRS,NORTH);
			p.put(side,13,1,Blocks.RED_NETHER_BRICKS);
			p.put(side,14,1,Blocks.SHROOMLIGHT);
			p.put(side,15,1,Blocks.STAINED_GLASS.red());
			p.put(side,16,1,Blocks.RED_NETHER_BRICK_SLAB);
			p.put(3*side,12,2,Blocks.SHROOMLIGHT);
			p.put(3*side,13,2,Blocks.STAINED_GLASS.red());
		}
		p.put(0,13,1,Blocks.GOLD_BLOCK);
		p.put(0,14,1,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(0,13,2,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,12,3,Blocks.IRON_BLOCK);
	}

	// A long downstroke in red brick, kicked back up at the toe like the prow of a ship.
	private static final int[] HORN={16,15,14,13,12,10,9,8,7,6,6,7,8,10};

	private static void cheek(KingdomLot p) {
		for (int z=14;z<=27;z++) {
			int h=HORN[z-14],foot=Math.max(0,25-z);
			int low=z<=24?0:z==25?2:z==26?5:8;
			p.box(4,low,z,5,h-2,z,Blocks.NETHER_BRICKS);
			p.box(4,h-1,z,5,h-1,z,Blocks.RED_NETHER_BRICKS);
			p.put(5,h-2,z,z==24 || z==16?Blocks.CHISELED_NETHER_BRICKS:Blocks.RED_NETHER_BRICKS);
			if (z<25) {
				p.box(4,0,z,4,foot,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
				p.put(5,1,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
				p.put(5,0,z,Blocks.BLACKSTONE);
			}
			if (z==27) {
				p.put(4,h,z,Blocks.RED_NETHER_BRICK_WALL);
				p.put(5,h,z,Blocks.NETHER_BRICK_SLAB);
			} else {
				p.stair(4,h,z,Blocks.RED_NETHER_BRICK_STAIRS,z<24?NORTH:SOUTH);
				p.stair(5,h,z,Blocks.NETHER_BRICK_STAIRS,z<24?NORTH:SOUTH);
			}
		}
		for (int z:new int[]{16,21,24}) {
			int height=HORN[z-14]-3;
			p.box(6,0,z,6,height,z,Blocks.POLISHED_BASALT);
			p.put(6,height,z,Blocks.CHISELED_NETHER_BRICKS);
			p.stair(6,height+1,z,Blocks.NETHER_BRICK_STAIRS,WEST);
			p.put(6,1,z,Blocks.BLACKSTONE);
			p.put(6,0,z,Blocks.CRACKED_DEEPSLATE_BRICKS);
		}
		// The twisted lower return carries the weight of the overhang.
		p.box(4,0,25,5,1,25,Blocks.BLACKSTONE);
		p.box(4,2,26,5,4,26,Blocks.NETHER_BRICKS);
		p.corbel(4,1,26,Blocks.NETHER_BRICK_STAIRS,NORTH);
		p.corbel(5,1,26,Blocks.NETHER_BRICK_STAIRS,NORTH);
		p.box(4,6,27,5,7,27,Blocks.NETHER_BRICKS);
		p.corbel(4,5,27,Blocks.NETHER_BRICK_STAIRS,NORTH);
		p.corbel(5,5,27,Blocks.NETHER_BRICK_STAIRS,NORTH);
		lamp(p,7,12,13);
		lamp(p,8,0,25);
		p.box(7,0,24,9,0,26,Blocks.COBBLED_DEEPSLATE);
		p.put(8,0,25,Blocks.CHISELED_DEEPSLATE);
	}

	private static void lamp(KingdomLot p,int x,int y,int z) {
		p.put(x,y+1,z,Blocks.SMOOTH_BASALT);
		p.put(x,y+2,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(x,y+3,z,x,y+5,z,Blocks.NETHER_BRICK_FENCE);
		p.put(x,y+6,z,Blocks.CHISELED_NETHER_BRICKS);
		p.put(x,y+7,z,Blocks.RED_NETHER_BRICK_SLAB);
		for (int s:new int[]{-1,1}) {
			p.put(x+s,y+6,z,Blocks.NETHER_BRICKS);
			p.put(x+s,y+7,z,Blocks.NETHER_BRICK_SLAB);
			p.c.state(x+s,y+5,z,Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
	}

	private static void testLead(KingdomLot p) {
		p.box(4,13,6,6,14,6,Blocks.IRON_BLOCK);
		p.put(5,13,6,Blocks.RED_NETHER_BRICKS);
		p.put(5,14,6,Blocks.GOLD_BLOCK);
		p.put(6,14,6,Blocks.REDSTONE_LAMP);
		p.put(6,15,6,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(4,15,6,Blocks.SMOOTH_QUARTZ_SLAB);
		p.c.state(5,14,7,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		var dust=Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE);
		for (int i=0;i<=10;i++) {
			int y=14+i,z=5-i;
			p.box(5,13,z,5,y-1,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.put(5,y-1,z,Blocks.GOLD_BLOCK);
			p.c.state(5,y,z,dust.setValue(BlockStateProperties.NORTH_REDSTONE,i==10?RedstoneSide.SIDE:RedstoneSide.UP));
			if (i%3==1) {
				p.box(6,13,z,6,y-1,z,Blocks.IRON_BLOCK);
				p.put(6,y-1,z,Blocks.QUARTZ_PILLAR);
				p.stair(6,y,z,Blocks.QUARTZ_STAIRS,NORTH);
			}
		}
		p.box(5,13,-6,5,23,-6,Blocks.POLISHED_BASALT);
		p.put(5,24,-6,Blocks.REDSTONE_LAMP);
		p.put(5,25,-6,Blocks.SMOOTH_QUARTZ_SLAB);
	}
}
