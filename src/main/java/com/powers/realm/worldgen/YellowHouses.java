package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.AZURE_BLUET;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_WALL;
import static net.minecraft.world.level.block.Blocks.CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.DANDELION;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.POTTED_DANDELION;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.VINE;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Larkspur's four timber shops. Local south faces the rising lane. */
final class YellowHouses {
	private YellowHouses() {}

	private static final int[] SIDES={-1,1};
	static final Block BEAM=STRIPPED_DARK_OAK_WOOD, CLOTH=WOOL.yellow(), AMBER=STAINED_GLASS_PANE.yellow();

	static void paint(KingdomCanvas c,int house) {
		if (!c.near(-9,-8,9,8)) return;
		var p=new KingdomLot(c,0,0,0);
		int w=switch (house) { case 0 -> 5; case 2 -> 4; default -> 6; };
		frame(p,w,house);
		porch(p,house);
		YellowRoofs.paint(p,w+1,house);
		garden(p,w,house);
		LarkspurRooms.furnish(p,w,house);
	}

	// A low fieldstone plinth with exposed feet below each cantilevered post.
	private static void frame(KingdomLot p,int w,int house) {
		p.box(-w,0,-5,w,1,4,COBBLESTONE);
		p.box(-w+1,1,-4,w-1,1,3,OAK_PLANKS);
		p.box(-w-1,6,-6,w+1,6,5,BEAM);
		p.box(-w,6,-5,w,6,4,OAK_PLANKS);
		for (int s:SIDES) {
			int z=s>0?4:-5;
			var end=p.at(0,z,s>0?0:2);
			var side=p.at(s*w,0,s>0?3:1);
			wall(end,-w,w);
			wall(side,s>0?-4:-5,s>0?5:4);
			for (int x:new int[]{-w,w}) {
				p.box(x,1,z,x,5,z,DARK_OAK_LOG);
				p.stair(x,1,z+s,MOSSY_COBBLESTONE_STAIRS,s>0?NORTH:SOUTH);
				p.stair(x+Integer.signum(x),1,z,COBBLESTONE_STAIRS,x<0?EAST:WEST);
			}
			post(side,0);
			window(side.at(-2,0,0),3,false,false);
			window(side.at(2,0,0),3,false,false);
			var high=side.at(0,1,0);
			window(high.at(-2,0,0),8,true,house==1 && s<0);
			window(high.at(2,0,0),8,true,house==3 && s>0);
			high.box(0,7,0,0,9,0,CLOTH);
			int mid=w==4 ? 2 : 3;
			for (int u:new int[]{-mid,mid}) {
				boolean broad=w>4;
				if (!(s>0 && house==3 && u>0)) window(end.at(u,0,0),3,broad,false);
				window(end.at(u,1,0),8,broad,s>0 && house!=1 && (u<0 || house==2));
			}
			if (w==6) {
				end.box(-6,7,1,-6,9,1,CLOTH);
				end.box(6,7,1,6,9,1,CLOTH);
			}
			if (s<0) post(end,0);
			end.box(0,7,1,0,10,1,house==3 ? DARK_OAK_LOG : CLOTH);
		}
	}

	private static void wall(KingdomLot p,int left,int right) {
		p.box(left,2,0,right,2,0,COBBLESTONE);
		p.box(left,3,0,right,4,0,OAK_PLANKS);
		p.box(left,5,0,right,5,0,BEAM);
		p.box(left-1,7,1,right+1,10,1,SMOOTH_SANDSTONE);
		p.box(left-1,10,1,right+1,10,1,BEAM);
		for (int x:new int[]{left,right}) {
			int u=x+Integer.signum(x);
			p.put(x,1,0,MOSSY_COBBLESTONE);
			p.put(x-Integer.signum(x),1,0,MOSSY_COBBLESTONE);
			p.box(u,6,1,u,10,1,DARK_OAK_LOG);
			p.corbel(x,5,1,DARK_OAK_STAIRS,NORTH);
			p.put(u,5,1,DARK_OAK_SLAB);
		}
	}

	private static void post(KingdomLot wall,int x) {
		wall.box(x,2,0,x,5,0,DARK_OAK_LOG);
		wall.corbel(x,5,1,DARK_OAK_STAIRS,NORTH);
		wall.put(x,1,1,MOSSY_COBBLESTONE);
		wall.stair(x,2,1,COBBLESTONE_STAIRS,NORTH);
	}

	private static void window(KingdomLot p,int bottom,boolean broad,boolean flowers) {
		int r=broad?1:0;
		for (int u=-r;u<=r;u++) {
			p.across(u,bottom,0,AMBER);
			p.across(u,bottom+1,0,broad && u==0?GLASS_PANE:AMBER);
			p.put(u,bottom-1,0,STRIPPED_OAK_WOOD);
			p.put(u,bottom-1,1,flowers ? SPRUCE_PLANKS : SPRUCE_SLAB);
			if (flowers) {
				p.shutter(u,bottom-1,2,SPRUCE_TRAPDOOR);
				p.put(u,bottom,1,u==0?POTTED_CORNFLOWER:u<0?POTTED_FERN:POTTED_DANDELION);
			}
		}
		for (int s:SIDES) {
			int x=s*(r+1);
			for (int y=bottom;y<=bottom+1;y++) p.shutter(x,y,1,DARK_OAK_TRAPDOOR);
			if (bottom==8) p.box(x,7,0,x,9,0,STRIPPED_OAK_WOOD);
		}
	}

	static void door(KingdomLot p,int y,int z,Block wood) {
		var state=wood.defaultBlockState().setValue(DoorBlock.FACING,NORTH);
		p.c.state(0,y,z,state);
		p.c.state(0,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	private static void porch(KingdomLot p,int house) {
		p.box(-1,1,4,1,1,5,STONE_BRICKS);
		for (int x=-1;x<=1;x++) p.stair(x,1,6,x==1 ? COBBLESTONE_STAIRS : STONE_BRICK_STAIRS,NORTH);
		for (int s:SIDES) {
			p.box(s,2,4,s,5,4,DARK_OAK_LOG);
			p.box(s,3,5,s,4,5,AIR); // Leave the two inner shutters off beside the door.
			p.put(2*s,1,5,MOSSY_COBBLESTONE);
			p.corbel(s,5,5,SPRUCE_STAIRS,NORTH);
			p.put(s,0,7,ANDESITE);
			p.put(s,0,8,GRAVEL);
		}
		door(p,2,4,house==1?DARK_OAK_DOOR:SPRUCE_DOOR);
		p.put(0,4,4,STAINED_GLASS.yellow());
		p.put(0,5,4,OCHRE_FROGLIGHT);
		p.put(0,0,7,STONE_BRICKS);
		p.put(0,0,8,ANDESITE);
		if (house==1) {
			// The guests can step through the upper door onto the covered porch.
			p.box(-5,6,6,5,6,7,SPRUCE_PLANKS);
			for (int s:SIDES) {
				p.put(5*s,1,7,COBBLESTONE);
				p.box(5*s,2,7,5*s,7,7,DARK_OAK_LOG);
				p.at(s*5,6,1).across(0,7,0,DARK_OAK_FENCE);
				p.hanging(s*3,5,7);
				p.put(s*5,8,7,LANTERN);
			}
			for (int i=-4;i<=4;i++) p.across(i,7,7,DARK_OAK_FENCE);
			door(p,7,5,SPRUCE_DOOR);
			p.put(0,9,5,STAINED_GLASS.yellow());
		} else {
			int side=house==0?-1:1;
			p.put(2*side,1,6,COBBLESTONE_WALL);
			p.box(2*side,2,6,2*side,4,6,DARK_OAK_FENCE);
			p.box(-2,5,6,2,5,6,BEAM);
			p.box(-2,5,7,2,5,7,DARK_OAK_SLAB);
			p.hanging(-side,4,6);
			p.put(0,5,6,STRIPPED_OAK_LOG);
			p.corbel(-2*side,4,6,DARK_OAK_STAIRS,NORTH);
			if (house==2) {
				p.box(-2,5,6,2,5,6,CLOTH);
				p.put(-1,5,6,WOOL.white());
				p.put(1,5,6,WOOL.white());
			}
		}
	}

	private static void garden(KingdomLot p,int w,int house) {
		int s=(house==0 || house==2)?-1:1;
		int x=(w+1)*s;
		// Ivy takes the shaded corner and turns onto the fascia above the shutter.
		var vine=VINE.defaultBlockState().setValue(BlockStateProperties.NORTH,true);
		for (int y=6;y<=10;y++) p.c.state(x,y,6,vine);
		for (int y=6;y<=9;y++) p.c.state(x-s,y,6,vine);
		for (int y=2;y<=4;y++) p.c.state(x-s,y,5,vine);
		p.box(8*s,1,0,8*s,1,6,OAK_LEAVES);
		p.box(8*s,2,3,8*s,2,5,AZALEA_LEAVES);
		p.box(6*s,1,7,8*s,1,7,OAK_LEAVES);
		p.put(8*s,2,6,FLOWERING_AZALEA_LEAVES);
		p.put(7*s,1,5,CORNFLOWER);
		p.put(7*s,1,6,OXEYE_DAISY);
		if (house!=1) p.put(5*s,1,7,DANDELION);
		p.put(4*s,1,7,CORNFLOWER);
		p.put(-3*s,1,6,CORNFLOWER);
		p.put(-4*s,1,6,AZURE_BLUET);
		p.box(-w+1,1,-8,-w+4,1,-8,AZALEA_LEAVES);
		p.put(-w+2,2,-8,FLOWERING_AZALEA_LEAVES);
		p.put(-w+5,1,-8,CORNFLOWER);
	}
}
