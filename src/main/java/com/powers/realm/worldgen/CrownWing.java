package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Joinery for the inhabited wings along the southern forecourts. */
abstract class CrownWing extends CrownSculpture {
	static final Block OAK=Blocks.DARK_OAK_WOOD, PINE=Blocks.STRIPPED_SPRUCE_WOOD, ASH=Blocks.STRIPPED_OAK_WOOD;
	static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed(), SEA=Blocks.CUT_COPPER.waxed().oxidized();
	static final Block PATINA=Blocks.CUT_COPPER.waxed().weathered(), DARK=Blocks.DARK_PRISMARINE;
	static final Block GOLD=Blocks.GOLD_BLOCK, IVORY=Blocks.SMOOTH_QUARTZ, HONEY=Blocks.CUT_SANDSTONE;
	static final Block BLACK=Blocks.DEEPSLATE_TILES, MORTAR=Blocks.TUFF_BRICKS, AIR=Blocks.AIR;

	CrownWing(KingdomCanvas c) { super(c); }

	static void fit(KingdomCanvas c) {
		if (!c.near(-83,13,82,76)) return;
		if (c.index<3) {
			new GuildWings(c).build();
			new GuildGables(c).build();
		} else {
			new GardenWings(c).build();
			new GardenGables(c).build();
		}
	}

	void bracket(int x,int y,int z,Block material,Direction direction) {
		c.state(x,y,z,material.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,direction)
				.setValue(BlockStateProperties.HALF,Half.TOP));
	}

	void lamp(int x,int y,int z,int drop) {
		c.box(x,y-drop+1,z,x,y,z,Blocks.IRON_CHAIN);
		c.state(x,y-drop,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	void ladder(int x,int z,int floor,int landing,Block back) {
		c.box(x,floor+1,z-1,x,landing,z-1,back);
		c.box(x,landing+1,z,x,landing+3,z,AIR);
		var rung=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH);
		for (int y=floor+1;y<=landing;y++) c.state(x,y,z,rung);
	}

	void counter(int x,int y,int z,Block bench,Block tool) {
		c.box(x-2,y,z,x+2,y,z,bench);
		c.put(x,y,z,tool);
		c.put(x+2,y+1,z,Blocks.LANTERN);
		c.put(x-2,y+1,z,Blocks.FLOWER_POT);
		c.stair(x,y,z+2,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
	}

	// Overlapping lengths keep diagonal roof edges joined even at two-block changes in pitch.
	void ridge(int x,int y,int z,int radius,int height,Block lower,Block top) {
		int previous=radius;
		for (int i=0;i<=height;i++) {
			int r=1+(radius-1)*(height-i)*(height-i)/(height*height);
			course(x,y+i,z,Math.max(0,r-1),previous,i<height/3?lower:top);
			if (i==0 || i==height/2) course(x,y+i,z,r,r+1,BRASS);
			previous=r;
		}
		c.box(x,y+height,z,x,y+height+4,z,GOLD);
		c.put(x,y+height+5,z,Blocks.END_ROD);
	}
}
