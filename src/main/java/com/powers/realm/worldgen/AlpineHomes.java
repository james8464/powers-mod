package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Three hearths around the orchard at the head of the pass. The wing of the
 * dye house faces the bakehouse. The old hall looks down the processional lane. */
final class AlpineHomes {
	private AlpineHomes() {}

	private static final int[] SIDES={-1,1};
	private static final Block WHITE=Blocks.POLISHED_CALCITE_BRICKS, ASH=Blocks.SMOOTH_QUARTZ;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD, BRICK=Blocks.STONE_BRICKS;
	private static final Block RED=Blocks.DYED_TERRACOTTA.red(), GREY=Blocks.POLISHED_ANDESITE;
	private static final Block CHOCOLATE=Blocks.DARK_OAK_STAIRS, EDGE=Blocks.QUARTZ_STAIRS;

	static void paint(KingdomCanvas raw) {
		if (!raw.near(-266,-425,-212,-355)) return;
		var c=new KingdomCanvas(0,raw.minX+239,raw.minZ+390,
				(x,y,z,state)->raw.state(x-239,y+42,z-390,state));
		OrchardLane.paint(c);
		if (c.near(-22,-33,20,-8)) {
			var hall=new KingdomCanvas(0,c.minX,c.minZ+22,(x,y,z,b)->c.state(x,y,z-22,b));
			manor(new KingdomLot(hall,0,0,0));
		}
		if (c.near(-25,2,-4,30)) dyeHouse(facing(c,-15,14,1));
		if (c.near(4,1,26,30)) bakehouse(facing(c,15,17,-1));
	}

	private static KingdomLot facing(KingdomCanvas c,int x,int z,int f) {
		int u=f>0 ? z-c.minZ-15 : c.minZ-z;
		int v=f>0 ? c.minX-x : x-c.minX-15;
		var turn=f>0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
		return new KingdomLot(new KingdomCanvas(0,u,v,
				(a,y,b,state)->c.state(x+f*b,y,z-f*a,state.rotate(turn))),0,0,0);
	}

	private static void manor(KingdomLot p) {
		frame(p,-12,-8,11,5,13,WHITE);
		frame(p,-20,-5,-10,7,11,RED);
		frame(p,7,-4,17,9,13,WHITE);
		frame(p,-4,4,4,9,14,WHITE);
		// Both thicknesses of wall meet here. Every
		// wing has a lower stair hall and a second threshold at gallery level.
		for (int y : new int[]{2,8}) {
			p.box(-12,y,-2,-10,y+2,1,Blocks.AIR);
			p.box(7,y,-2,11,y+2,1,Blocks.AIR);
			p.box(-3,y,4,3,y+3,5,Blocks.AIR);
		}
		p.box(-11,2,-4,-11,5,-3,Blocks.AIR);
		for (int u : new int[]{-8,-3,3,8}) {
			var rear=p.at(u,-8,2);
			window(rear,3,false);
			window(rear,9,false);
		}
		for (int y : new int[]{3,9}) {
			window(p.at(-15,7,0),y,false);
			window(p.at(12,9,0),y,true);
			window(p.at(17,2,3),y,false);
			window(p.at(-20,1,1),y,false);
		}
		window(p.at(0,9,0),9,true);
		window(p.at(-7,5,0),3,false);
		window(p.at(-7,5,0),9,false);
		roof(p.at(0,-1,1),7,-11,12,14,CHOCOLATE,WHITE);
		roof(p.at(-15,0,0),5,-5,7,11,CHOCOLATE,RED);
		roof(p.at(12,0,0),5,-4,9,13,Blocks.BRICK_STAIRS,WHITE);
		roof(p,4,0,9,15,CHOCOLATE,WHITE);
		// Bay of the musicians' loft facing the orchard.
		p.box(-3,7,10,3,7,11,BEAM);
		for (int x=-3;x<=3;x++) p.across(x,8,11,Blocks.DARK_OAK_FENCE);
		for (int s : SIDES) {
			p.box(3*s,8,10,3*s,8,11,BEAM);
			p.put(3*s,9,11,Blocks.LANTERN);
			p.box(2*s,1,11,2*s,6,11,Blocks.QUARTZ_PILLAR);
			p.corbel(s,6,11,EDGE,s<0 ? Direction.WEST : Direction.EAST);
			p.box(2*s,1,11,2*s,2,11,BRICK);
		}
		door(p,0,9,Blocks.DARK_OAK_DOOR);
		p.box(-1,1,10,1,1,10,GREY);
		for (int x=-1;x<=1;x++) p.stair(x,1,11,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		p.put(0,5,10,Blocks.IRON_CHAIN);
		p.put(0,6,10,BEAM);
		p.hanging(0,4,10);
		for (int s : SIDES) {
			p.box(s,2,10,s,3,10,Blocks.CHISELED_QUARTZ_BLOCK);
			p.corbel(s,4,10,EDGE,s<0 ? Direction.WEST : Direction.EAST);
			p.box(3*s,1,11,4*s,1,11,BRICK);
			p.put(3*s,2,11,Blocks.POTTED_RED_TULIP);
			p.put(4*s,2,11,Blocks.AZALEA_LEAVES);
			p.put(4*s,1,12,Blocks.MOSSY_STONE_BRICKS);
			p.put(4*s,2,12,Blocks.LANTERN);
		}
		roseWalk(p,5,10,1);
		roseWalk(p,-5,9,-1);
		p.box(10,1,10,14,1,10,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(15,1,10,Blocks.AZALEA_LEAVES);
		p.box(8,1,10,8,3,10,Blocks.AZALEA_LEAVES);
		p.put(8,4,10,Blocks.FLOWERING_AZALEA_LEAVES);
		HearthRooms.manor(p);
		stack(p,0,-7,25);
		stack(p,-18,-3,19);
	}

	private static void dyeHouse(KingdomLot p) {
		frame(p,-7,-6,8,6,11,RED);
		frame(p,-13,-4,-6,4,6,WHITE);
		p.box(-7,2,-2,-6,5,1,Blocks.AIR);
		roof(p.at(0,0,1),6,-8,7,11,CHOCOLATE,RED);
		roof(p.at(-10,0,0),3,-4,4,6,Blocks.SPRUCE_STAIRS,RED);
		// Two deep front gables, one over the door and one over the drying racks.
		roof(p.at(4,0,0),3,3,6,12,CHOCOLATE,RED);
		roof(p.at(-4,0,0),3,3,6,12,CHOCOLATE,RED);
		for (int y : new int[]{3,9}) {
			window(p.at(-4,6,0),y,false);
			window(p.at(8,-1,3),y,false);
		}
		window(p.at(4,6,0),9,false);
		window(p.at(-10,4,0),3,false);
		porch(p,1,Blocks.SPRUCE_DOOR);
		roseWalk(p,5,7,1);
		p.box(-6,1,7,-3,1,7,Blocks.AZALEA_LEAVES);
		p.put(-6,1,8,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(4,1,7,Blocks.WATER_CAULDRON);
		p.box(6,1,7,6,2,7,Blocks.BARREL);
		p.put(6,3,7,Blocks.POTTED_POPPY);
		HearthRooms.dyers(p);
		stack(p,0,-6,20);
	}

	private static void bakehouse(KingdomLot p) {
		frame(p,-6,-7,6,6,12,WHITE);
		frame(p,-13,-4,-5,5,8,RED);
		p.box(-6,2,-2,-5,5,1,Blocks.AIR);
		roof(p,6,-7,6,12,CHOCOLATE,RED);
		roof(p.at(-9,0,0),4,-4,5,8,Blocks.BRICK_STAIRS,WHITE);
		window(p.at(-9,5,0),3,false);
		window(p.at(3,6,0),3,false);
		window(p.at(0,6,0),9,true);
		window(p.at(6,2,3),9,false);
		window(p.at(-2,-7,2),9,false);
		porch(p,-1,Blocks.DARK_OAK_DOOR);
		roseWalk(p,-4,7,-1);
		p.box(3,1,7,5,1,7,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(2,1,7,Blocks.BARREL);
		p.put(2,2,7,Blocks.POTTED_FERN);
		p.box(5,1,8,6,1,8,Blocks.AZALEA_LEAVES);
		p.put(6,2,8,Blocks.FLOWERING_AZALEA_LEAVES);
		// A low return roof shelters the outdoor bread counter.
		p.box(7,0,-4,10,0,5,GREY);
		for (int z : new int[]{-4,5}) p.box(10,1,z,10,5,z,BEAM);
		for (int x=7;x<=11;x++) for (int z=-5;z<=6;z++) {
			int y=10-x/2;
			if (x%2==0) p.put(x,y,z,Blocks.DARK_OAK_PLANKS);
			else p.stair(x,y,z,CHOCOLATE,Direction.WEST);
		}
		p.box(9,1,-3,9,1,3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(9,2,-2,Blocks.LANTERN);
		p.put(9,2,0,Blocks.CAKE);
		p.put(9,2,2,Blocks.POTTED_CORNFLOWER);
		HearthRooms.bakers(p);
		stack(p,2,-7,21);
		stack(p,-10,-2,15);
	}

	private static void frame(KingdomLot p,int a,int b,int d,int e,int top,Block plaster) {
		p.box(a,0,b,d,1,e,BRICK);
		p.box(a+1,1,b+1,d-1,1,e-1,Blocks.OAK_PLANKS);
		if (top>6) p.box(a+1,7,b+1,d-1,7,e-1,Blocks.SPRUCE_PLANKS);
		for (int z : new int[]{b,e}) for (int x=a;x<=d;x++)
			panel(p,x,z,top,plaster,x==a || x==d || (x-a)%6==0);
		for (int x : new int[]{a,d}) for (int z=b+1;z<e;z++)
			panel(p,x,z,top,plaster,(z-b)%5==0);
	}

	private static void panel(KingdomLot p,int x,int z,int top,Block plaster,boolean post) {
		if (post) {
			p.box(x,2,z,x,top,z,BEAM);
			p.put(x,2,z,Blocks.POLISHED_TUFF);
			return;
		}
		p.put(x,2,z,Math.floorMod(x*7+z*19,5)==0 ? Blocks.COBBLESTONE : GREY);
		p.box(x,3,z,x,top,z,WHITE);
		if (top>7) {
			p.put(x,7,z,BEAM);
			p.box(x,8,z,x,top,z,plaster);
		}
		p.put(x,top,z,BEAM);
	}

	private static void window(KingdomLot p,int y,boolean gold) {
		int h=gold ? 4 : 3;
		for (int x=-1;x<=1;x++) for (int i=0;i<h;i++)
			p.put(x,y+i,0,!gold || x!=0 ? Blocks.GLASS :
					i==2 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_OAK_WOOD);
		for (int s : SIDES) {
			for (int i=0;i<h;i++) p.shutter(s*2,y+i,1,Blocks.ACACIA_TRAPDOOR);
			if (gold) p.shutter(s,y+2,1,Blocks.OAK_TRAPDOOR);
			if (y>3) p.corbel(s,y-2,1,CHOCOLATE,Direction.NORTH);
		}
		p.box(-1,y-1,1,1,y-1,1,Blocks.DARK_OAK_PLANKS);
		p.put(0,y-1,1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,y,1,Blocks.POTTED_POPPY);
		if (y==3) p.vine(-2,y-1,1);
	}

	private static void roof(KingdomLot p,int span,int back,int front,int base,Block tile,Block plaster) {
		for (int u=-span-1;u<=span+1;u++) {
			int h=base+span+1-Math.abs(u);
			Direction side=u<0 ? Direction.EAST : Direction.WEST;
			if (Math.abs(u)<=span) for (int z : new int[]{back,front}) {
				p.box(u,base,z,u,h-1,z,plaster);
				if (u==0 || Math.abs(u)==span) p.box(u,base,z,u,h-1,z,BEAM);
				if (Math.abs(u)>1) p.put(u,h-1,z,BEAM);
			}
			for (int z=back-1;z<=front+1;z++) {
				boolean edge=z==back-1 || z==front+1;
				if (u==0) p.put(u,h,z,edge ? ASH : Blocks.DARK_OAK_PLANKS);
				else p.stair(u,h,z,edge ? EDGE : tile,side);
				if (u!=0) p.corbel(u,h-1,z,edge ? EDGE : CHOCOLATE,side);
			}
			if (u==0) p.box(0,h+1,back-1,0,h+1,front+1,Blocks.DARK_OAK_SLAB);
		}
		for (int s : SIDES) {
			p.put(2*s,base+1,front,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(s,base+2,front,Blocks.GLASS);
		}
		p.put(0,base+1,front+1,BEAM);
		p.put(0,base+2,front+1,Blocks.LANTERN);
	}

	private static void roseWalk(KingdomLot p,int x,int z,int side) {
		p.box(x,1,z,x,4,z,Blocks.SPRUCE_FENCE);
		p.put(x,5,z,Blocks.AZALEA_LEAVES);
		p.put(x+side,5,z,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(x,3,z+1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(x,4,z+1,Blocks.AZALEA_LEAVES);
		p.put(x,0,z+1,Blocks.GRASS_BLOCK);
		p.put(x,1,z+1,Blocks.ROSE_BUSH);
		p.c.state(x,2,z+1,Blocks.ROSE_BUSH.defaultBlockState()
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(x+side,1,z+1,Blocks.AZALEA_LEAVES);
		p.put(x+side,1,z+2,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void porch(KingdomLot p,int x,Block wood) {
		door(p,x,6,wood);
		p.box(x-1,1,7,x+1,1,8,Blocks.SPRUCE_PLANKS);
		for (int i=-1;i<=1;i++) p.stair(x+i,1,9,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		for (int s : SIDES) {
			p.box(x+2*s,1,8,x+2*s,5,8,BEAM);
			p.put(x+2*s,1,8,GREY);
			p.put(x+2*s,4,9,Blocks.IRON_CHAIN);
			p.hanging(x+2*s,3,9);
			p.put(x+2*s,1,9,Blocks.CHISELED_STONE_BRICKS);
			p.put(x+2*s,2,9,Blocks.STONE_BRICK_WALL);
			p.corbel(x+s,5,8,CHOCOLATE,s<0 ? Direction.WEST : Direction.EAST);
		}
		for (int z=7;z<=9;z++) for (int i=-2;i<=2;i++)
			p.stair(x+i,14-z,z,CHOCOLATE,Direction.NORTH);
		p.box(x,4,6,x,5,6,BEAM);
		p.hanging(x,5,8);
	}

	private static void door(KingdomLot p,int x,int z,Block wood) {
		var state=wood.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		p.c.state(x,2,z,state);
		p.c.state(x,3,z,state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void stack(KingdomLot p,int x,int z,int top) {
		p.box(x,6,z,x,top-1,z,WHITE);
		for (int y=9;y<top-2;y+=5) p.put(x,y,z,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(x,top-1,z,BRICK);
		p.put(x,top,z,Blocks.CAMPFIRE);
		for (int turn=0;turn<4;turn++) p.at(x,z,turn).shutter(0,top,1,Blocks.IRON_TRAPDOOR);
	}
}
