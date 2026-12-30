package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import static net.minecraft.world.level.block.Blocks.REPEATER;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.DOWN;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DAYLIGHT_DETECTOR;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LEVER;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.REDSTONE_LAMP;
import static net.minecraft.world.level.block.Blocks.REDSTONE_TORCH;
import static net.minecraft.world.level.block.Blocks.REDSTONE_WIRE;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

final class FurnaceCircuit {
	private static final Block RED=RED_NETHER_BRICKS, WHITE=SMOOTH_QUARTZ;
	private static final Block BRASS=CUT_COPPER.waxed().unaffected();
	private static final Block VENT=COPPER_GRATE.waxed().exposed();
	private static final Block BLACK=POLISHED_BLACKSTONE_BRICKS;
	private static final int[] SIDES={-1,1};
	private FurnaceCircuit() {}

	static void paint(KingdomCanvas c, KingdomLot p) {
		if (p.near(-8,-19,8,-5)) lantern(c,p);
		if (p.near(-24,-17,-5,-4)) relay(p.at(-19,-10,3),true);
		if (p.near(5,-22,23,-4)) relay(p.at(19,-16,1),false);
		for (int s:SIDES) {
			if (p.near(s,-16,16*s,-4)) leads(p,s);
			if (p.near(4*s,3,22*s,20)) recorder(p.at(13*s,12,s<0?3:1),s<0);
		}
	}

	private static void lantern(KingdomCanvas c,KingdomLot p) {
		for (int k=-5;k<=5;k++) {
			int w=5-Math.max(0,Math.abs(k)-2);
			int z=-12+k;
			p.box(-w,10,z,w,10,z,BLACK);
			p.box(-w,11,z,w,11,z,BRASS);
			p.box(-w,17,z,w,17,z,IRON_BLOCK);
			p.box(-w,18,z,w,18,z,BLACK);
			for (int x=-w;x<=w;x++) {
				if (Math.abs(x)==w || Math.abs(k)==5) {
					p.put(x,11,z,IRON_BLOCK);
					p.box(x,12,z,x,16,z,Math.abs(x)==2 && Math.abs(k)==5 ? SMOOTH_QUARTZ : GLASS);
					p.put(x,18,z,RED);
				}
			}
		}
		p.box(-2,17,-14,2,17,-10,SHROOMLIGHT);
		p.box(-1,19,-13,1,22,-11,POLISHED_BASALT);
		p.box(-2,20,-14,2,20,-10,BRASS);
		p.box(-1,11,-13,1,11,-11,BLACK);
		p.put(0,12,-12,LODESTONE);
		p.box(-1,12,-14,1,15,-14,BLACK);
		p.put(0,14,-12,STAINED_GLASS.orange());
		p.put(0,13,-12,STAINED_GLASS.orange());
		c.state(0,16,-12,END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,DOWN));
		for (int s:SIDES) {
			p.box(4*s,10,-8,4*s,21,-8,POLISHED_BASALT);
			p.box(4*s,10,-16,4*s,21,-16,POLISHED_BASALT);
			p.box(4*s,20,-16,4*s,20,-8,BRASS);
			for (int z:new int[]{-16,-8}) {
				p.put(4*s,11,z,BRASS);
				p.put(4*s,17,z,IRON_BLOCK);
				p.put(4*s,19,z,SHROOMLIGHT);
			}
			p.box(2*s,13,-12,3*s,13,-12,BLACK);
			c.state(s,13,-12,END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,s>0?WEST:EAST));
			p.stair(s,10,-5,POLISHED_BLACKSTONE_STAIRS,NORTH);
			p.put(s,10,-6,WHITE);
			p.put(s,11,-5,REDSTONE_LAMP);
		}
		p.box(0,10,-6,0,10,-5,WHITE);
		p.put(0,11,-6,IRON_BLOCK);
		c.state(0,11,-5,LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
	}

	private static void relay(KingdomLot p, boolean west) {
		Block glass=west ? STAINED_GLASS.orange() : STAINED_GLASS.red();
		p.box(-5,10,-3,5,10,2,BLACK);
		p.box(-4,11,-2,4,11,1,WHITE);
		p.box(-3,12,-2,3,17,-2,RED);
		p.box(-2,13,-1,2,16,-1,NETHER_BRICKS);
		p.box(-1,13,-1,1,15,-1,CHISELED_POLISHED_BLACKSTONE);
		p.put(0,14,-1,SHROOMLIGHT);
		p.put(0,12,1,QUARTZ_SLAB);
		p.box(-1,17,-1,1,18,0,WHITE);
		p.put(0,12,0,CHISELED_QUARTZ_BLOCK);
		p.put(0,13,0,glass);
		p.put(0,14,0,END_ROD);
		p.put(0,15,0,END_ROD);
		p.put(0,16,0,WHITE);
		p.box(-1,11,1,1,11,1,RED);
		for (int i=-2;i<=2;i++) {
			p.stair(i,10,3,QUARTZ_STAIRS,NORTH);
			p.stair(i,11,2,QUARTZ_STAIRS,NORTH);
		}
		for (int s:SIDES) {
			p.box(4*s,10,-1,4*s,18,-1,WHITE);
			p.box(4*s,12,0,4*s,16,0,BRASS);
			p.box(4*s,13,1,4*s,15,1,VENT);
			p.box(2*s,12,0,2*s,14,0,WHITE);
			p.box(s,12,0,s,13,0,RED);
			p.put(3*s,12,0,REDSTONE_TORCH);
			p.corbel(3*s,16,0,QUARTZ_STAIRS,s<0?WEST:EAST);
			p.box(3*s,17,-1,s,17,0,WHITE);
			p.box(4*s,19,-1,4*s,22,-1,IRON_CHAIN);
		}
	}

	private static void leads(KingdomLot p,int s) {
		int z=s>0 ? -16 : -10;
		var wire=REDSTONE_WIRE.defaultBlockState();
		var ns=wire.setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE);
		var outside=s>0 ? BlockStateProperties.EAST_REDSTONE : BlockStateProperties.WEST_REDSTONE;
		var inside=s<0 ? BlockStateProperties.EAST_REDSTONE : BlockStateProperties.WEST_REDSTONE;
		var ew=wire.setValue(outside,RedstoneSide.SIDE).setValue(inside,RedstoneSide.SIDE);
		var boost=REPEATER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,s<0 ? EAST : WEST);
		p.c.state(s,11,-6,ew);
		for (int i=2;i<15;i++) {
			int depth=i<=5?-6:z;
			p.put(i*s,9,depth,i%4==2 ? BRASS : RED);
			if (i==5 || i==8) p.c.state(i*s,10,depth,boost);
			else p.c.state(i*s,10,depth,i==2 ? ew.setValue(inside,RedstoneSide.UP) : ew);
		}
		p.put(15*s,10,z,REDSTONE_LAMP);
		p.box(6*s,9,z+1,6*s,9,-6,RED);
		for (int k=z+1;k< -6;k++) p.c.state(6*s,10,k,ns);
		p.c.state(6*s,10,z,wire.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE).setValue(outside,RedstoneSide.SIDE));
		p.c.state(6*s,10,-6,wire.setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE).setValue(inside,RedstoneSide.SIDE));
	}

	private static void recorder(KingdomLot p, boolean west) {
		p.box(-6,10,-4,6,10,-1,BLACK);
		p.box(-5,11,-3,5,11,-1,BRASS);
		for (int x=-4;x<=4;x++) {
			p.stair(x,11,0,POLISHED_BLACKSTONE_STAIRS,NORTH);
			int height=west ? 2+(x*x+1)%5 : 3+Math.abs(x);
			p.box(x,12,-3,x,18,-3,DEEPSLATE_TILES);
			p.box(x,12,-2,x,11+height,-2,x==0 ? SHROOMLIGHT : west ? STAINED_GLASS.orange() : STAINED_GLASS.red());
			p.put(x,12+height,-2,POLISHED_BLACKSTONE_SLAB);
			p.put(x,12,-1,x==0 ? DAYLIGHT_DETECTOR : POLISHED_BLACKSTONE_PRESSURE_PLATE);
		}
		for (int s:SIDES) {
			p.box(5*s,12,-3,5*s,19,-2,IRON_BLOCK);
			p.put(5*s,12,-1,LANTERN);
			p.box(5*s,14,-1,5*s,17,-1,VENT);
			p.stair(3*s,10,2,DARK_OAK_STAIRS,SOUTH);
		}
		p.box(-4,19,-3,4,19,-2,BLACK);
		p.put(-1,10,2,west ? CARTOGRAPHY_TABLE : SMITHING_TABLE);
		p.put(-1,11,2,west ? LANTERN : FLOWER_POT);
	}
}
