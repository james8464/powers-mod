package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Seven insulated returns. The two southern stations leave the central aisle open. */
public final class HeroEngine {
	private static final int[] X={0,6,8,5,-5,-8,-6},Z={-8,-6,0,6,6,0,-6};
	private static final Block[] RIMS={Blocks.CONCRETE.red(),Blocks.CONCRETE.orange(),Blocks.CONCRETE.yellow(),
			Blocks.CONCRETE.lime(),Blocks.CONCRETE.lightBlue(),Blocks.CONCRETE.blue(),Blocks.CONCRETE.purple()};

	private HeroEngine() {}

	public static BlockPos socket(ColourKingdom k) {
		return LastMountain.CENTRE.offset(X[k.ordinal()],1,Z[k.ordinal()]);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(11,-3,22,3)) receiver(c);
		if (!c.near(-10,-10,10,9)) return;
		for (int i=0;i<7;i++) station(c,X[i],Z[i],RIMS[i]);
		for (int side:new int[]{-1,1}) {
			for (int n=2;n<6;n++) {
				c.put(side*n,0,0,Blocks.CHISELED_QUARTZ_BLOCK);
				trace(c,side*n,0,1,0);
				if (n<5) for (int s:new int[]{-1,1}) {
					c.put(side*n,0,s*n,Blocks.QUARTZ_BRICKS);
					trace(c,side*n,s*n,-side,s);
					if (n<4) {
						c.put(side*n,0,s*(n+1),Blocks.QUARTZ_BRICKS);
						trace(c,side*n,s*(n+1),side,-s);
					}
				}
			}
			c.box(side,1,-1,side,2,0,Blocks.QUARTZ_PILLAR);
			c.put(side,3,-1,Blocks.END_ROD);
			c.put(side,1,1,Blocks.SMOOTH_QUARTZ);
			c.put(side,2,1,Blocks.QUARTZ_SLAB);
			c.put(side,1,2,Blocks.QUARTZ_SLAB);
			c.put(side,1,-2,Blocks.QUARTZ_SLAB);
			c.put(side,1,3,Blocks.QUARTZ_SLAB);
		}
		for (int n=3;n<6;n++) {
			c.put(0,0,-n,Blocks.QUARTZ_BRICKS);
			trace(c,0,-n,0,1);
		}
		c.box(0,1,-1,0,1,0,Blocks.SMOOTH_QUARTZ);
		c.put(0,2,0,Blocks.GOLD_BLOCK);
		c.put(0,1,1,Blocks.QUARTZ_BRICKS);
		c.put(0,2,1,Blocks.QUARTZ_SLAB);
		c.stair(0,1,2,Blocks.QUARTZ_STAIRS,Direction.NORTH);
		c.put(0,1,3,Blocks.GOLD_BLOCK);
		c.state(0,2,3,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR));
	}

	private static void trace(KingdomCanvas c,int x,int z,int dx,int dz) {
		var wire=Blocks.REDSTONE_WIRE.defaultBlockState();
		if (dz==0 || dx<0) wire=wire.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE);
		if (dz==0 || dx>0) wire=wire.setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE);
		if (dx==0 || dz<0) wire=wire.setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE);
		if (dx==0 || dz>0) wire=wire.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE);
		c.state(x,1,z,wire);
	}

	private static void receiver(KingdomCanvas c) {
		for (int x=11;x<=19;x++) {
			c.put(x,0,0,Blocks.QUARTZ_BRICKS);
			trace(c,x,0,1,0);
		}
		c.box(20,1,-2,21,4,2,Blocks.SMOOTH_QUARTZ);
		for (int sign:new int[]{-1,1}) {
			c.box(19,1,sign*2,19,3,sign*2,Blocks.QUARTZ_PILLAR);
			c.put(19,4,sign*2,Blocks.CHISELED_QUARTZ_BLOCK);
			c.put(19,5,sign*2,Blocks.QUARTZ_SLAB);
			c.put(20,2,sign,Blocks.OCHRE_FROGLIGHT);
			c.put(19,1,sign,Blocks.QUARTZ_SLAB);
		}
		c.box(20,5,-1,21,5,1,Blocks.QUARTZ_BRICKS);
		c.put(20,6,0,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(20,3,0,Blocks.AIR);
		c.state(20,2,0,Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
	}

	private static void station(KingdomCanvas c,int x,int z,Block rim) {
		c.box(x-1,1,z-1,x+1,1,z+1,Blocks.SMOOTH_QUARTZ);
		c.put(x,1,z,Blocks.SEA_LANTERN);
		c.put(x,2,z,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		for (var d:Direction.Plane.HORIZONTAL) {
			int a=d.getStepX(),b=d.getStepZ();
			c.put(x+a,1,z+b,rim);
			c.put(x+a,2,z+b,Blocks.END_ROD);
			c.put(x+2*a,1,z+2*b,Blocks.QUARTZ_SLAB);
			c.put(x+2*a-b,0,z+2*b+a,Blocks.POLISHED_ANDESITE);
		}
	}
}
