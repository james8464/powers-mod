package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The last lit house at the end of the road. A timber jetty shelters the front step. */
public final class LastHouse {
	public static final BlockPos REPORT=GoneRoad.REPORT;
	private static final Block POST=Blocks.DARK_OAK_LOG, TIE=Blocks.DARK_OAK_WOOD, EDGE=Blocks.DARK_OAK_STAIRS;
	private static final Block PLASTER=Blocks.POLISHED_ANDESITE, FOOT=Blocks.STONE_BRICKS, SILL=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BOARD=Blocks.OAK_PLANKS, TILE=Blocks.SPRUCE_STAIRS, CAP=Blocks.SPRUCE_SLAB;
	private static final Block SKY=Blocks.STAINED_GLASS_PANE.lightBlue(), DEEP=Blocks.STAINED_GLASS_PANE.blue();
	private static final int[] SIDES={-1,1};
	private static final int[] ROOF={120,119,117,115,113,112,111,110,110};

	private LastHouse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-17,-24,17,8)) return;
		var p=new KingdomLot(c,0,0,0);
		meadow(p);
		if (p.near(-9,-15,7,4)) {
			hall(p);
			loft(p);
			rooms(p);
		}
		if (p.near(4,-15,15,0)) wing(p);
	}

	private static void hall(KingdomLot p) {
		p.box(-6,97,-12,4,98,0,FOOT);
		p.box(-5,98,-11,3,98,-1,BOARD);
		for (int x:new int[]{-6,4}) {
			p.box(x,99,-12,x,103,0,PLASTER);
			for (int z:new int[]{-12,-8,-4,0}) p.box(x,99,z,x,103,z,POST);
			for (int z:new int[]{-10,-6,-2}) {
				if (x==4 && z!=-2) continue;
				glaze(p.at(x,z,x<0?1:3),100,1,3);
			}
		}
		for (int z:new int[]{-12,0}) {
			var face=p.at(0,z,z==0?0:2);
			p.box(-5,99,z,3,103,z,PLASTER);
			for (int x:new int[]{-1,1}) p.box(x,99,z,x,103,z,POST);
			glaze(face.at(z==0?-4:4,0,0),100,1,3);
			glaze(face.at(z==0?2:-2,0,0),100,0,3);
			p.box(-6,103,z,4,103,z,TIE);
		}
		p.box(-1,97,1,1,98,2,FOOT);
		for (int x=-1;x<=1;x++) {
			p.stair(x,98,3,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.put(x,98,2,Blocks.POLISHED_ANDESITE);
		}
		p.box(-1,101,0,1,101,0,TIE);
		p.put(0,102,0,Blocks.STAINED_GLASS.lightBlue());
		var door=Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,SOUTH);
		p.state(0,99,0,door);
		p.state(0,100,0,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		for (int x:new int[]{-6,-2,1,4}) {
			p.box(x,99,1,x,102,1,POST);
			p.put(x,98,1,FOOT);
			p.put(x,99,1,Blocks.TUFF_BRICKS);
			p.corbel(x,102,2,EDGE,NORTH);
		}
		p.hanging(-2,101,2);
		p.box(-5,98,1,-3,98,1,Blocks.ROOTED_DIRT);
		for (int x=-5;x<=-3;x++) p.put(x,99,1,x==-4?Blocks.FERN:Blocks.AZURE_BLUET);
	}

	private static void glaze(KingdomLot p,int y,int width,int rows) {
		for (int x=-width;x<=width;x++) for (int j=0;j<rows;j++)
			p.across(x,y+j,0,j==rows-1?DEEP:SKY);
		p.box(-width,y-1,1,width,y-1,1,SILL);
	}

	private static void loft(KingdomLot p) {
		p.box(-7,104,-13,5,104,1,BOARD);
		for (int z:new int[]{-13,-9,-4,1}) p.box(-7,103,z,5,103,z,TIE);
		for (int x:new int[]{-7,5}) {
			p.box(x,103,-13,x,104,1,TIE);
			p.box(x,105,-13,x,109,1,PLASTER);
			for (int z:new int[]{-13,-9,-4,1}) p.box(x,105,z,x,109,z,POST);
			if (x<0) for (int z:new int[]{-11,-7,-2}) glaze(p.at(x,z,1),106,1,3);
		}
		gable(p.at(-1,1,0));
		gable(p.at(-1,-13,2));
		// The projecting reading bay is an addition on the west side only.
		p.box(-4,106,1,-2,108,1,Blocks.AIR);
		p.box(-5,105,2,-1,105,2,TIE);
		p.box(-5,109,2,-1,109,2,TIE);
		for (int x:new int[]{-5,-1}) {
			p.box(x,106,2,x,108,2,POST);
			p.corbel(x,104,3,EDGE,NORTH);
			p.put(x,105,3,CAP);
		}
		glaze(p.at(-3,2,0),106,1,3);
		p.put(-4,106,3,Blocks.POTTED_BLUE_ORCHID);
		for (int x=-5;x<=-1;x++) p.stair(x,109,3,EDGE,NORTH);
		for (int z:new int[]{-11,-6,-1}) {
			p.box(-6,109,z,4,109,z,SILL);
			p.box(-1,110,z,-1,118,z,POST);
			for (int s:SIDES) for (int i=1;i<=4;i++) p.put(-1+s*i,114-i,z,SILL);
		}
		for (int x=-8;x<=8;x++) {
			int a=Math.abs(x),y=ROOF[a];
			if (!p.near(x-1,-15,x-1,3)) continue;
			for (int z=-15;z<=3;z++) {
				boolean hem=z==-15 || z==3;
				p.put(x-1,y-1,z,hem?TIE:SILL);
				if (a==0) {
					p.put(-1,y,z,TIE);
					p.put(-1,y+1,z,hem?POST:CAP);
				} else {
					if (ROOF[a-1]-y>1) p.put(x-1,y,z,hem?TIE:Blocks.SPRUCE_PLANKS);
					p.stair(x-1,Math.max(y,ROOF[a-1]-1),z,hem || a==8?EDGE:TILE,x<0?EAST:WEST);
				}
			}
		}
	}

	private static void gable(KingdomLot p) {
		p.box(-6,104,0,6,104,0,TIE);
		p.box(-6,104,1,6,104,1,SILL);
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x),top=ROOF[a]-1;
			p.box(x,105,0,x,top,0,a==0 || a==4 || a==6?POST:PLASTER);
			p.put(x,top,1,TIE);
			if (a>0 && a<4) p.put(x,109+a,1,TIE);
			if (a==0 || a==4 || a==6) p.put(x,104,1,POST);
		}
		for (int s:SIDES) {
			glaze(p.at(s*2,0,0),106,1,3);
			for (int y=106;y<=108;y++) p.shutter(s*4,y,1,Blocks.DARK_OAK_TRAPDOOR);
			p.put(s*3,106,1,s<0?Blocks.POTTED_FERN:Blocks.POTTED_BLUE_ORCHID);
		}
		p.box(-5,109,0,5,109,0,TIE);
		p.box(-5,109,1,5,109,1,Blocks.DARK_OAK_SLAB);
		glaze(p,113,1,2);
		p.put(0,115,1,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void wing(KingdomLot p) {
		p.box(4,97,-13,13,98,-2,FOOT);
		p.box(4,99,-13,4,102,-13,POST);
		p.box(5,98,-12,12,98,-3,BOARD);
		p.box(4,98,-8,4,98,-6,BOARD);
		p.box(4,99,-8,4,102,-6,Blocks.AIR);
		p.box(4,102,-8,4,102,-6,SILL);
		p.box(13,99,-13,13,104,-2,PLASTER);
		for (int z:new int[]{-13,-2}) {
			p.box(5,99,z,12,103,z,PLASTER);
			for (int x:new int[]{5,13}) {
				p.box(x,99,z,x,104,z,POST);
				p.put(x,99,z,FOOT);
			}
			var face=p.at(9,z,z==-2?0:2);
			glaze(face,100,3,2);
			face.box(-4,102,0,4,102,0,TIE);
			for (int x:new int[]{-3,3}) face.corbel(x,102,1,EDGE,NORTH);
			for (int x:new int[]{-2,0,2}) face.put(x,100,1,x==0?Blocks.POTTED_OXEYE_DAISY:Blocks.POTTED_FERN);
		}
		for (int z:new int[]{-11,-4}) glaze(p.at(13,z,3),100,1,2);
		for (int z=-15;z<=0;z++) {
			int step=Math.min(z+15,-z),y=103+Math.max(0,step-1);
			if (step>=2) p.box(13,103,z,13,y-1,z,Math.abs(z+8)<2?POST:PLASTER);
			p.box(5,y-1,z,15,y-1,z,SILL);
			for (int x=5;x<=15;x++) p.stair(x,y,z,x==15 || step==0?EDGE:TILE,z<-7?SOUTH:NORTH);
		}
		p.box(6,103,-8,12,103,-7,SILL);
		p.hanging(9,102,-8);
		p.box(12,99,-9,13,110,-7,FOOT);
		p.box(12,105,-9,13,105,-7,Blocks.TUFF_BRICKS);
		p.box(12,111,-9,13,111,-7,Blocks.STONE_BRICK_SLAB);
		p.box(11,98,-9,12,98,-7,FOOT);
		p.put(12,99,-8,Blocks.CAMPFIRE);
		p.put(12,100,-8,Blocks.AIR);
		p.put(12,111,-8,Blocks.CAMPFIRE);
		p.put(12,112,-8,Blocks.IRON_BARS);
		p.box(6,99,-12,12,99,-12,BOARD);
		p.workstation(7,99,-12,Blocks.FURNACE);
		p.workstation(8,99,-12,Blocks.SMOKER);
		p.put(9,100,-12,Blocks.FLOWER_POT);
		p.put(11,100,-12,Blocks.LANTERN);
		p.put(12,99,-11,Blocks.WATER_CAULDRON);
		p.box(6,99,-3,11,99,-3,Blocks.BIRCH_SLAB);
		p.put(6,99,-3,SILL);
		p.put(6,100,-3,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.box(7,99,-6,10,99,-5,Blocks.CARPET.blue());
	}

	private static void rooms(KingdomLot p) {
		p.workstation(REPORT.getX(),REPORT.getY(),REPORT.getZ(),Blocks.LECTERN);
		p.put(-1,99,-7,SILL);
		p.put(-1,100,-7,Blocks.LANTERN);
		p.box(-1,99,-11,3,101,-11,Blocks.BOOKSHELF);
		p.box(0,100,-11,2,100,-11,Blocks.AIR);
		p.put(0,100,-11,Blocks.FLOWER_POT);
		p.put(2,100,-11,Blocks.LANTERN);

		// Two cups, a half-eaten cake and one chair pushed away from the table.
		p.box(2,99,-5,2,99,-3,Blocks.STRIPPED_OAK_WOOD);
		p.put(2,100,-3,Blocks.FLOWER_POT);
		p.put(2,100,-5,Blocks.FLOWER_POT);
		p.state(2,100,-4,Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES,3));
		p.stair(2,99,-2,TILE,SOUTH);
		p.stair(2,99,-7,TILE,NORTH);
		p.put(2,102,-4,Blocks.IRON_CHAIN);
		p.hanging(2,101,-4);
		p.box(-5,99,-1,-3,99,-1,Blocks.BOOKSHELF);
		p.put(-3,100,-1,Blocks.POTTED_FERN);
		p.put(-5,100,-1,Blocks.LANTERN);
		for (int step=0;step<6;step++) {
			int z=-4-step,y=99+step;
			p.box(-5,99,z,-5,y,z,Blocks.SPRUCE_PLANKS);
			p.stair(-5,y,z,TILE,NORTH);
			p.box(-5,y+1,z,-5,107,z,Blocks.AIR);
			p.at(-4,z,1).across(0,105,0,Blocks.DARK_OAK_FENCE);
			p.at(-6,z,1).across(0,105,0,Blocks.DARK_OAK_FENCE);
		}
		for (int x=-6;x<=-4;x++) p.across(x,105,-3,Blocks.DARK_OAK_FENCE);
		var bed=Blocks.BED.lightBlue().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.state(-2,105,-12,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.state(-2,105,-11,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(-3,105,-12,SILL);
		p.put(-3,106,-12,Blocks.LANTERN);
		p.workstation(-1,105,-12,Blocks.CHEST);
		p.box(3,105,-12,4,107,-11,Blocks.BOOKSHELF);
		p.box(-2,105,-9,1,105,-5,Blocks.CARPET.lightBlue());
		p.box(4,105,-8,4,108,-4,Blocks.BOOKSHELF);
		p.box(-4,105,0,2,105,0,BOARD);
		p.put(-3,106,0,Blocks.POTTED_OXEYE_DAISY);
		p.put(2,106,0,Blocks.LANTERN);
		p.stair(0,105,-1,TILE,NORTH);
		p.put(-1,108,-6,Blocks.IRON_CHAIN);
		p.hanging(-1,107,-6);
	}

	private static void meadow(KingdomLot p) {
		for (int z=4;z<=8;z++) for (int x=-1;x<=1;x++)
			p.put(x,97,z,x==0?Blocks.PACKED_MUD:(x+z)%3==0?Blocks.GRAVEL:Blocks.COARSE_DIRT);
		// Long grass follows the old curved verge. Leave a gap at the missing gate.
		for (int z=-22;z<=7;z++) for (int x=-16;x<=16;x++) {
			if (x>=-8 && x<=14 && z>=-14 && z<=1 || z>1 && Math.abs(x)<3) continue;
			int n=RealmLandscape.hash(x,z);
			if (n%3!=0) continue;
			p.put(x,98,z,n%13==0?Blocks.CORNFLOWER:n%7==0?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
		}
		for (int x:new int[]{-9,-8,-5,-3,3,6,7,11}) lilac(p,x,Math.abs(x)%3+3);
		for (int z:new int[]{-13,-11,-5,-3,-2}) lilac(p,-10,z);
		for (int x:new int[]{-7,-5,1,2,8,9,12}) lilac(p,x,-17);
		for (int x=-14;x<=13;x++) {
			if (x>-4 && x<3 || x==9 || x==-8) continue;
			if (x%4==1 || x%4==-2 || x==-4 || x==3) {
				p.put(x,98,7,POST);
				p.put(x,99,7,CAP);
			} else p.across(x,98,7,Blocks.SPRUCE_FENCE);
		}
		for (int x:new int[]{-13,-12,-11,-10,10,11,12}) {
			p.put(x,98,-21,Blocks.MOSSY_COBBLESTONE);
			if (x%2==0) p.put(x,99,-21,Blocks.MOSS_CARPET);
		}
		for (int z=-20;z<=-17;z++) p.put(-13,98,z,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.box(-15,98,-10,-15,99,-6,Blocks.AZALEA_LEAVES);
		p.box(-14,98,-8,-14,98,-5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-14,98,-9,Blocks.MOSS_BLOCK);
		p.put(-14,99,-9,Blocks.FERN);
		p.put(13,98,1,Blocks.WATER_CAULDRON);
		p.put(14,98,1,Blocks.COMPOSTER);
	}

	private static void lilac(KingdomLot p,int x,int z) {
		var flower=Blocks.LILAC.defaultBlockState();
		p.put(x,97,z,Blocks.GRASS_BLOCK);
		p.state(x,98,z,flower);
		p.state(x,99,z,flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}
}
