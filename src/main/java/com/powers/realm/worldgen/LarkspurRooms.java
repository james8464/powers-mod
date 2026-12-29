package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.YellowHouses.BEAM;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BEEHIVE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CANDLE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DANDELION;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.FURNACE;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.JUKEBOX;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_AZALEA;
import static net.minecraft.world.level.block.Blocks.POTTED_CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.POTTED_DANDELION;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;

/** The stair opens at the back so that a visitor can reach the shop counter from the street. */
final class LarkspurRooms {
	private LarkspurRooms() {}

	static void furnish(KingdomLot p,int w,int house) {
		int west=w==6?-4:-3;
		for (int x=west;x<=-3;x++) {
			p.box(x,6,-2,x,6,1,AIR);
			for (int i=0;i<5;i++) {
				if (i>0) p.box(x,2,2-i,x,1+i,2-i,i>2?BOOKSHELF:SPRUCE_PLANKS);
				p.stair(x,2+i,2-i,SPRUCE_STAIRS,NORTH);
			}
		}
		for (int x:new int[]{west-1,-2}) {
			for (int z=-2;z<=1;z++) p.at(x,z,1).across(0,7,0,DARK_OAK_FENCE);
			p.put(x,7,2,BEAM);
		}
		for (int x=west;x<=-3;x++) p.across(x,7,2,DARK_OAK_FENCE);
		p.put(-2,8,2,LANTERN);
		p.put(0,5,0,IRON_CHAIN);
		p.hanging(0,4,0);
		p.box(-1,2,-1,1,2,1,CARPET.yellow());
		p.box(0,2,-1,0,2,1,CARPET.brown());
		loft(p,w,house==3?4:1);
		switch (house) {
			case 0 -> chandlery(p);
			case 1 -> inn(p);
			case 2 -> florist(p);
			case 3 -> miller(p);
		}
	}

	private static void loft(KingdomLot p,int w,int x) {
		p.box(-w,11,-5,w,11,-3,SPRUCE_PLANKS);
		p.box(-w,11,-2,w,11,-2,BEAM);
		p.box(-w,10,2,w,10,2,BEAM);
		for (int i=1-w;i<w;i++) {
			if (i==x || x==4 && Math.abs(i)<3) continue;
			p.across(i,12,-2,DARK_OAK_FENCE);
		}
		p.hanging(0,9,2);
		p.box(x,7,-2,x,10,-2,DARK_OAK_LOG);
		var rung=LADDER.defaultBlockState().setValue(LadderBlock.FACING,SOUTH);
		for (int y=7;y<=11;y++) p.c.state(x,y,-1,rung);
		p.box(-2,7,-5,-2,9,-5,BOOKSHELF);
		p.box(-1,7,-5,0,7,-5,SPRUCE_PLANKS);
		p.put(-1,8,-5,LANTERN);
		p.put(0,8,-5,POTTED_FERN);
		p.stair(0,7,-4,SPRUCE_STAIRS,SOUTH);
		p.box(-1,7,0,1,7,3,CARPET.yellow());
		p.box(0,7,1,0,7,2,CARPET.white());
	}

	private static void cot(KingdomLot p,int x,int z,Block bed) {
		var state=bed.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.c.state(x,7,z,state.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(x,7,z+1,state.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(x-1,7,z,SPRUCE_PLANKS);
		p.put(x-1,8,z,LANTERN);
		p.box(x,7,z-1,x,9,z-1,BEAM);
		p.box(x-1,10,z-1,x,10,z+1,DARK_OAK_SLAB);
	}

	private static void tapers(KingdomLot p,int x,int y,int z,int count) {
		p.c.state(x,y,z,CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,count)
				.setValue(BlockStateProperties.LIT,true));
	}

	private static void chandlery(KingdomLot p) {
		p.box(2,2,-4,4,2,-4,BRICKS);
		p.workstation(3,2,-4,FURNACE);
		p.put(2,3,-4,WATER_CAULDRON);
		p.put(4,3,-4,HONEYCOMB_BLOCK);
		p.put(2,4,-4,BRICK_SLAB);
		p.put(4,4,-4,BRICK_SLAB);
		p.box(2,2,-1,2,2,2,SPRUCE_PLANKS);
		tapers(p,2,3,-1,4);
		tapers(p,2,3,0,2);
		p.put(2,3,2,POTTED_DANDELION);
		p.box(4,2,0,4,2,3,BOOKSHELF);
		p.put(4,3,1,HONEYCOMB_BLOCK);
		tapers(p,4,3,2,3);
		p.workstation(-1,2,-4,CRAFTING_TABLE);
		p.workstation(-2,2,-4,BARREL);
		cot(p,4,2,BED.yellow());
		p.box(4,7,-3,4,9,-3,BOOKSHELF);
		p.workstation(2,7,-4,LECTERN);
		p.workstation(-2,12,-4,BARREL);
		p.put(-1,12,-4,HONEYCOMB_BLOCK);
		tapers(p,-1,13,-4,3);
		p.workstation(2,12,-3,CRAFTING_TABLE);
		// The hive stand looks away from the main door, into a little strip of flowers.
		for (int z:new int[]{-3,-1,1}) {
			p.put(7,1,z,OAK_PLANKS);
			p.at(7,z,3).workstation(0,2,0,BEEHIVE);
			p.put(7,3,z,SPRUCE_SLAB);
			p.put(9,1,z,z==1?CORNFLOWER:DANDELION);
		}
		p.put(8,1,0,OXEYE_DAISY);
	}

	private static void inn(KingdomLot p) {
		p.box(2,2,-4,5,2,-4,STONE_BRICKS);
		p.workstation(5,2,-4,SMOKER);
		p.workstation(4,2,-4,FURNACE);
		p.workstation(2,2,-4,WATER_CAULDRON);
		p.box(3,4,-4,4,4,-4,BRICK_SLAB);
		p.box(-2,2,-4,0,3,-4,BARREL);
		p.box(2,2,0,4,2,0,OAK_PLANKS);
		p.put(2,3,0,CAKE);
		tapers(p,4,3,0,3);
		for (int x=2;x<=4;x++) {
			p.stair(x,2,-1,SPRUCE_STAIRS,NORTH);
			p.stair(x,2,1,SPRUCE_STAIRS,SOUTH);
		}
		p.put(5,2,3,JUKEBOX);
		p.put(5,3,3,POTTED_CORNFLOWER);
		cot(p,5,2,BED.white());
		cot(p,3,2,BED.yellow());
		p.box(3,7,-5,3,9,-5,BOOKSHELF);
		p.workstation(4,7,-5,BARREL);
		p.workstation(-5,12,-3,BARREL);
		p.put(-4,12,-3,LANTERN);
		p.box(3,12,-3,4,12,-3,BOOKSHELF);
		p.put(4,13,-3,POTTED_DANDELION);
		// A bench under the corner of the gallery catches the evening sun.
		for (int x=-4;x<=-3;x++) p.stair(x,1,5,SPRUCE_STAIRS,NORTH);
		p.put(-5,1,5,SPRUCE_PLANKS);
		p.put(-5,2,5,POTTED_FERN);
	}

	private static void florist(KingdomLot p) {
		p.box(-2,2,-4,2,2,-4,SPRUCE_PLANKS);
		p.put(-2,3,-4,POTTED_POPPY);
		p.put(-1,3,-4,POTTED_CORNFLOWER);
		p.put(0,3,-4,FLOWER_POT);
		p.workstation(2,2,-4,CRAFTING_TABLE);
		p.box(2,2,2,3,2,2,BARREL);
		p.put(3,3,2,POTTED_FERN);
		p.put(2,3,2,POTTED_WHITE_TULIP);
		p.box(5,2,-2,7,2,-2,SPRUCE_PLANKS);
		p.put(5,3,-2,POTTED_AZALEA);
		p.put(6,3,-2,POTTED_DANDELION);
		p.put(7,2,-2,WATER_CAULDRON);
		p.put(7,2,1,COMPOSTER);
		p.put(5,2,1,MOSS_BLOCK);
		p.put(5,3,1,FLOWERING_AZALEA);
		p.put(8,1,4,AZALEA);
		p.put(7,1,4,OXEYE_DAISY);
		p.put(6,1,5,CORNFLOWER);
		cot(p,3,2,BED.lime());
		p.box(3,7,-5,3,7,-3,SPRUCE_PLANKS);
		p.put(3,8,-4,POTTED_CORNFLOWER);
		p.put(3,8,-5,POTTED_POPPY);
		p.box(-2,12,-4,-1,12,-4,BARREL);
		p.put(-1,13,-4,LANTERN);
		p.put(2,12,-3,FLOWER_POT);
	}

	private static void miller(KingdomLot p) {
		p.box(3,2,-4,5,2,-4,BRICKS);
		p.workstation(5,2,-4,SMOKER);
		p.workstation(4,2,-4,FURNACE);
		p.workstation(3,2,-4,CRAFTING_TABLE);
		p.workstation(3,3,-4,GRINDSTONE);
		p.box(-2,2,-4,-1,2,-4,HAY_BLOCK);
		p.put(-2,3,-4,HAY_BLOCK);
		p.box(2,2,4,4,2,4,SPRUCE_PLANKS);
		p.box(2,3,4,4,4,4,AIR);
		p.box(2,2,5,4,2,5,SPRUCE_PLANKS);
		p.put(4,3,5,CAKE);
		p.put(2,3,5,POTTED_DANDELION);
		p.hanging(3,4,4);
		p.box(5,2,0,5,2,2,BARREL);
		p.put(5,3,1,CAKE);
		p.box(2,2,0,3,2,0,OAK_PLANKS);
		p.put(3,3,0,CAKE);
		cot(p,3,2,BED.yellow());
		p.box(5,7,-3,5,8,-3,BOOKSHELF);
		p.put(2,7,-3,LOOM);
		p.box(-5,12,-5,-3,12,-4,HAY_BLOCK);
		p.put(-4,13,-5,HAY_BLOCK);
		p.put(5,12,-3,BARREL);
		p.put(3,12,-4,LANTERN);
		p.box(-8,1,-3,-8,1,2,HAY_BLOCK);
		p.box(-8,2,-1,-8,2,0,HAY_BLOCK);
		p.put(-8,1,3,BARREL);
	}
}
