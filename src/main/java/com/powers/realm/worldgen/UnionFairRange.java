package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOARD;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;

/** Any hit lights the first lamp. Only strength 15 reaches the gold frame. */
final class UnionFairRange {
	private UnionFairRange() {}

	static void paint(KingdomLot p) {
		p.box(84,0,30,107,0,38,CUT);
		p.box(84,1,35,107,4,37,BEAM);
		p.box(84,5,31,107,5,38,BOARD);
		p.box(84,5,38,107,5,38,POST);
		for (int x:new int[]{84,94,100,107}) {
			p.box(x,1,31,x,10,31,POST);
			p.box(x,1,38,x,10,38,POST);
			p.box(x,10,31,x,10,38,BEAM);
			p.corbel(x,9,39,TRIM,NORTH);
			p.put(x,10,39,COPPER);
		}
		for (int x=85;x<=106;x++) {
			if (x==94 || x==100) continue;
			p.across(x,6,38,Blocks.SPRUCE_FENCE);
			if (x!=101 && x!=102) p.across(x,6,31,Blocks.SPRUCE_FENCE);
		}
		for (int z=32;z<=37;z++) for (int x:new int[]{84,107})
			p.at(x,z,1).across(0,6,0,Blocks.SPRUCE_FENCE);
		for (int x:new int[]{87,92,97,104}) {
			p.stair(x,6,33,STEP,NORTH);
			p.stair(x+1,6,33,STEP,NORTH);
			p.box(x,9,38,x,10,38,Blocks.IRON_CHAIN);
			p.hanging(x,8,38);
			p.put(x,11,38,BEAM);
		}
		for (int z=29;z<=40;z++) {
			int h=10+Math.min(z-29,40-z);
			p.box(83,h,z,108,h,z,BEAM);
			for (int x=83;x<=108;x++) p.stair(x,h+1,z,
					x==83 || x==108 || x%5==0?TRIM:STEP,z<35?SOUTH:NORTH);
		}
		p.box(85,0,39,93,0,55,Blocks.GRASS_BLOCK);
		for (int x:new int[]{85,93}) {
			for (int z=39;z<=55;z++) {
				if (z%4==0) {
					p.put(x,1,z,POST);
					p.put(x,2,z,SLAB);
				} else p.at(x,z,1).across(0,1,0,Blocks.OAK_FENCE);
			}
		}
		p.box(85,0,56,93,0,59,BOARD);
		p.box(86,0,56,92,0,56,Blocks.SMOOTH_QUARTZ);
		p.put(89,0,56,Blocks.CHISELED_STONE_BRICKS);
		for (int z:new int[]{42,47,52}) {
			p.put(87,0,z,Blocks.DYED_TERRACOTTA.white());
			p.put(91,0,z,Blocks.DYED_TERRACOTTA.white());
		}
		for (int z:new int[]{42,46,50}) {
			for (int x=96;x<=103;x++) p.stair(x,1,z,STEP,SOUTH);
			p.put(95,1,z,BEAM);
			p.put(104,1,z,BEAM);
		}
		p.put(95,1,55,Blocks.FLETCHING_TABLE);
		p.put(96,1,55,Blocks.BARREL);
		p.put(96,2,55,Blocks.LANTERN);
		for (int i=1;i<=5;i++) {
			p.box(96+i,0,30,96+i,i-1,30,SILL);
			p.stair(96+i,i,30,STEP,EAST);
		}
		p.box(102,1,30,103,5,30,BEAM);
		roundel(p);
	}

	private static void roundel(KingdomLot p) {
		for (int x=85;x<=106;x++) {
			p.put(x,1,37,CUT);
			p.put(x,2,37,BOARD);
			p.put(x,3,37,OAK);
			p.put(x,4,37,x%3==0?COPPER:BEAM);
		}
		for (int x=87;x<=91;x++) for (int y=1;y<=5;y++) {
			int d=(x-89)*(x-89)+(y-3)*(y-3);
			p.put(x,y,37,d<2?Blocks.STAINED_GLASS.orange():d<5?Blocks.DYED_TERRACOTTA.white():Blocks.DYED_TERRACOTTA.red());
		}
		p.put(89,3,37,Blocks.TARGET);
		p.put(89,4,37,Blocks.REDSTONE_LAMP);
		var line=Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE);
		for (int x=89;x<=103;x++) {
			p.put(x,2,36,CUT);
			p.state(x,3,36,line.setValue(x==89?BlockStateProperties.SOUTH_REDSTONE:
					BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE));
		}
		p.put(104,3,36,Blocks.REDSTONE_LAMP);
		p.put(104,3,37,Blocks.AIR);
		for (int s:BOTH) {
			p.put(104+s,3,37,Blocks.GOLD_BLOCK);
			p.put(104,3+s,37,Blocks.GOLD_BLOCK);
		}
		// The archer sees the second lamp through the side of its recess.
		p.put(103,3,37,Blocks.STAINED_GLASS.yellow());
		p.put(90,3,37,Blocks.STAINED_GLASS.orange());
		p.put(102,3,37,Blocks.GOLD_BLOCK);
	}
}
