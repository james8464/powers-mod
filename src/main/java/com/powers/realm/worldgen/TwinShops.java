package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The dyer extended the row east of the candle shop. Both families still share the flue. */
public final class TwinShops {
	public static final BlockPos CANDLE=GoneRoad.CANDLE;
	private static final Block TOE=Blocks.TUFF_BRICKS, STONE=Blocks.STONE_BRICKS, CUT=Blocks.POLISHED_TUFF;
	private static final Block POST=Blocks.DARK_OAK_LOG, BEAM=Blocks.STRIPPED_DARK_OAK_WOOD, WOOD=Blocks.SPRUCE_PLANKS;
	private static final Block STEP=Blocks.SPRUCE_STAIRS, EAVE=Blocks.DARK_OAK_STAIRS, LIP=Blocks.DARK_OAK_SLAB;
	private static final Block LIME=Blocks.DYED_TERRACOTTA.white(), BONE=Blocks.SMOOTH_SANDSTONE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(), TILE=Blocks.CUT_COPPER_STAIRS.waxed().unaffected();
	private static final Block GLASS=Blocks.STAINED_GLASS_PANE.white(), FENCE=Blocks.SPRUCE_FENCE;
	private static final int[] BOTH={-1,1};

	private TwinShops() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-25,-8,25,22)) return;
		var p=new KingdomLot(c,0,0,0);
		court(p);
		shell(p,-14,0,0,LIME);
		shell(p,0,18,2,BONE);
		roof(p.at(-7,0,0),-3,16,-1,14,9,118,Blocks.BRICK_STAIRS);
		roof(p.at(9,8,1),-11,9,-9,9,8,116,TILE);
		// A projecting bay breaks the long slope. The short ridge dies into the copper roof.
		p.box(8,103,0,16,103,1,BEAM);
		p.box(8,104,0,16,108,1,BONE);
		p.box(9,104,1,15,107,1,Blocks.AIR);
		for (int x:new int[]{8,12,16}) p.box(x,104,0,x,108,0,POST);
		roof(p.at(12,0,0),-2,5,0,5,5,113,Blocks.BRICK_STAIRS);
		front(p);
		staircase(p,-12,-10);
		staircase(p,15,14);
		chandler(p);
		dyer(p);
		homes(p);
		flue(p);
	}

	private static void shell(KingdomLot p,int a,int b,int z,Block render) {
		p.box(a,97,z,b,97,14,Blocks.OAK_PLANKS);
		p.box(a,103,z-1,b,103,14,WOOD);
		p.box(a,109,z-1,b,109,14,WOOD);
		for (int i:new int[]{z,14}) {
			int upper=i==14?i:i-1;
			for (int x=a;x<=b;x++) {
				boolean frame=x==a || x==b || (x-a)%4==0;
				p.put(x,97,i,TOE);
				p.box(x,98,i,x,102,i,frame?POST:STONE);
				if (!frame) p.put(x,98,i,hash(x,i)%3==0?Blocks.MOSSY_COBBLESTONE:TOE);
				p.put(x,103,upper,BEAM);
				p.box(x,104,upper,x,108,upper,frame?POST:render);
				p.put(x,109,upper,BEAM);
				if (frame && i==z) p.corbel(x,102,upper,EAVE,SOUTH);
			}
		}
		for (int x:new int[]{a,b}) {
			for (int v=z;v<=14;v++) {
				boolean frame=v==14 || (v-z)%4==0;
				p.box(x,98,v,x,102,v,frame?POST:v%3==0?Blocks.ANDESITE:STONE);
				p.put(x,103,v,BEAM);
				p.box(x,104,v,x,108,v,frame?POST:render);
				p.put(x,109,v,BEAM);
			}
			if (x==0) continue;
			var side=p.at(x,0,x<0?1:3);
			for (int i:new int[]{5,11}) window(side.at(x<0?i:-i,0,0),105,false);
		}
		for (int i:new int[]{a+4,b-4}) {
			var back=p.at(i,14,0);
			window(back,99,false);
			window(back,105,true);
		}
	}

	private static void roof(KingdomLot p,int from,int to,int front,int back,int span,int ridge,Block tiles) {
		for (int x=-span;x<=span;x++) {
			int h=ridge-Math.abs(x);
			for (int z=from;z<=to;z++) {
				if ((z==front || z==back) && h>=111) {
					p.box(x,110,z,x,h-1,z,x%3==0?BEAM:LIME);
					p.put(x,h-1,z,BEAM);
				}
				boolean trim=z==from || z==to || Math.abs(x)==span;
				p.put(x,h-1,z,BEAM);
				if (x==0) {
					p.put(x,h,z,tiles==TILE?BRASS:Blocks.BRICKS);
					p.put(x,h+1,z,trim?BEAM:LIP);
				} else p.stair(x,h,z,trim?EAVE:tiles,x<0?EAST:WEST);
			}
		}
	}

	private static void window(KingdomLot p,int y,boolean flowers) {
		for (int x=-1;x<=1;x++) {
			p.across(x,y,0,GLASS);
			p.across(x,y+1,0,GLASS);
			p.put(x,y-1,1,flowers?Blocks.GRASS_BLOCK:LIP);
			if (flowers) {
				p.shutter(x,y-1,2,Blocks.SPRUCE_TRAPDOOR);
				p.put(x,y,1,x==0?Blocks.RED_TULIP:Blocks.AZURE_BLUET);
			}
		}
		for (int side:BOTH) {
			p.shutter(2*side,y,1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(2*side,y+1,1,Blocks.SPRUCE_TRAPDOOR);
			if (flowers) p.at(2*side,1,-side).shutter(0,y-1,0,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	private static void front(KingdomLot p) {
		for (int x:new int[]{-4,5}) {
			int z=x<0?0:2;
			var door=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,NORTH);
			p.state(x,98,z,door);
			p.state(x,99,z,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
			p.put(x,100,z,BEAM);
			p.put(x,101,z,Blocks.STAINED_GLASS.yellow());
			for (int s:BOTH) {
				p.box(x+s,98,z,x+s,101,z,POST);
				p.put(x+s,98,z-1,CUT);
				p.put(x+s,99,z-1,s<0?Blocks.LANTERN:Blocks.POTTED_FERN);
			}
			p.box(x-1,102,z-2,x+1,102,z-1,BEAM);
			p.hanging(x,101,z-2);
		}
		window(p.at(-10,0,2),99,false);
		window(p.at(-10,-1,2),105,true);
		window(p.at(-4,-1,2),105,false);
		window(p.at(-7,-1,2),111,false);
		window(p.at(4,1,2),105,true);
		window(p.at(10,0,2),105,false);
		window(p.at(14,0,2),105,false);
		window(p.at(12,2,2),99,false);
		for (int x=-13;x<=-7;x++) {
			var stripe=x%2==0?Blocks.WOOL.yellow():Blocks.WOOL.white();
			p.box(x,102,-2,x,102,-1,stripe);
			p.box(x,101,-4,x,101,-3,stripe);
			if (x==-13 || x==-7) p.box(x,98,-4,x,100,-4,FENCE);
		}
		p.box(-12,98,-4,-8,98,-4,WOOD);
		candles(p,-11,99,-4,3);
		candles(p,-10,99,-4,1);
		p.put(-8,99,-4,Blocks.HONEYCOMB_BLOCK);
		p.box(9,102,-3,9,102,1,BEAM);
		p.box(15,102,-3,15,102,1,BEAM);
		p.box(9,102,-3,15,102,-3,BEAM);
		for (int x=10;x<=14;x++) {
			var cloth=x<=11?Blocks.WOOL.cyan():x==12?Blocks.WOOL.lightBlue():Blocks.WOOL.blue();
			p.box(x,101,-3,x,101,-1,cloth);
			p.box(x,x==12?100:99,-3,x,100,-3,cloth);
		}
		for (int x:new int[]{9,15}) p.box(x,98,-3,x,101,-3,FENCE);
	}

	private static void staircase(KingdomLot p,int left,int rail) {
		p.box(left,103,6,left+1,103,11,Blocks.AIR);
		for (int i=0;i<6;i++) {
			int z=6+i;
			for (int x=left;x<=left+1;x++) {
				if (i>0) p.box(x,98,z,x,97+i,z,WOOD);
				p.stair(x,98+i,z,STEP,SOUTH);
			}
			p.box(rail,98,z,rail,98+i,z,i%3==0?POST:WOOD);
			p.put(rail,99+i,z,FENCE);
			p.at(rail,z,1).across(0,104,0,FENCE);
		}
		p.put(rail,105,11,Blocks.LANTERN);
	}

	private static void candles(KingdomLot p,int x,int y,int z,int n) {
		p.state(x,y,z,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,n)
				.setValue(BlockStateProperties.LIT,true));
	}

	private static void chandler(KingdomLot p) {
		p.box(-8,98,6,-3,98,6,BEAM);
		p.box(-8,98,7,-8,98,9,WOOD);
		candles(p,CANDLE.getX(),CANDLE.getY(),CANDLE.getZ(),4);
		candles(p,-6,99,6,2);
		candles(p,-7,99,6,1);
		p.put(-3,99,6,Blocks.FLOWER_POT);
		p.put(-8,99,9,Blocks.HONEYCOMB_BLOCK);
		p.box(-9,98,13,-6,98,13,Blocks.BARREL);
		p.box(-9,99,13,-8,99,13,Blocks.HONEYCOMB_BLOCK);
		p.put(-6,99,13,Blocks.CAULDRON);
		p.box(-1,98,2,-1,98,7,WOOD);
		for (int z=2;z<=6;z+=2) {
			p.put(-1,99,z,Blocks.HONEYCOMB_BLOCK);
			candles(p,-1,100,z,z/2);
		}
		p.box(-7,102,8,-5,102,8,BEAM);
		for (int x=-7;x<=-5;x++) p.hanging(x,101,8);
	}

	private static void dyer(KingdomLot p) {
		p.box(7,98,7,11,98,7,WOOD);
		p.put(11,99,7,Blocks.POTTED_CORNFLOWER);
		p.put(8,99,7,Blocks.WOOL.lightBlue());
		p.put(7,99,7,Blocks.WOOL.cyan());
		p.workstation(3,98,5,Blocks.LOOM);
		p.box(1,98,3,1,98,7,Blocks.BARREL);
		p.box(1,99,3,1,99,4,Blocks.WOOL.white());
		p.box(1,99,5,1,100,6,Blocks.WOOL.lightBlue());
		p.put(1,99,7,Blocks.WOOL.blue());
		p.box(7,98,13,11,98,13,CUT);
		for (int x=7;x<=11;x++) {
			if (x%2==1) p.state(x,99,13,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
			else p.put(x,99,13,x==8?Blocks.POTTED_BLUE_ORCHID:Blocks.POTTED_ALLIUM);
		}
		p.box(5,102,8,11,102,8,BEAM);
		p.hanging(5,101,8);
		p.hanging(11,101,8);
	}

	private static void homes(KingdomLot p) {
		for (int x:new int[]{-8,7}) {
			var bed=(x<0?Blocks.BED.yellow():Blocks.BED.cyan()).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
			p.state(x,104,13,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			p.state(x,104,12,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
			p.put(x+1,104,13,WOOD);
			candles(p,x+1,105,13,2);
			p.box(x-1,104,6,x+2,104,9,x<0?Blocks.CARPET.orange():Blocks.CARPET.cyan());
			p.put(x,108,7,Blocks.IRON_CHAIN);
			p.hanging(x,107,7);
		}
		p.box(-13,104,1,-13,106,3,Blocks.BOOKSHELF);
		p.box(-10,104,1,-7,104,1,WOOD);
		p.put(-7,105,1,Blocks.POTTED_FERN);
		p.stair(-9,104,3,STEP,SOUTH);
		p.workstation(-4,104,13,Blocks.CHEST);
		p.box(-1,104,1,-1,104,5,Blocks.BARREL);
		p.put(-1,105,4,Blocks.CAKE);
		p.box(10,104,2,13,104,2,BEAM);
		p.put(10,105,2,Blocks.POTTED_RED_TULIP);
		p.put(13,105,2,Blocks.LANTERN);
		p.stair(11,104,4,STEP,SOUTH);
		p.stair(12,104,4,STEP,SOUTH);
		p.box(1,104,3,1,106,5,Blocks.BOOKSHELF);
		p.workstation(12,104,13,Blocks.CHEST);
	}

	private static void flue(KingdomLot p) {
		p.box(-1,98,9,1,118,11,Blocks.BRICKS);
		for (int s:BOTH) {
			var face=p.at(s,10,-s);
			for (int y:new int[]{98,104}) {
				face.workstation(0,y,0,Blocks.FURNACE);
				face.put(0,y+1,0,Blocks.CHISELED_STONE_BRICKS);
				face.box(-1,y+2,1,1,y+2,1,Blocks.STONE_BRICK_SLAB);
			}
		}
		p.box(-1,119,9,1,119,11,STONE);
		for (int z:new int[]{9,11}) {
			p.box(0,120,z,0,121,z,Blocks.BRICKS);
			p.put(0,122,z,Blocks.FLOWER_POT);
		}
	}

	private static void court(KingdomLot p) {
		for (int z=-8;z<2;z++) {
			int a=z< -6?-2:-6,b=z< -6?2:7;
			for (int x=a;x<=b;x++) {
				if (z>=0 && x<=0) continue;
				int n=hash(x,z);
				p.put(x,97,z,n%7==0?Blocks.GRAVEL:n%3==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD);
			}
		}
		for (int x:new int[]{-16,-22}) {
			p.box(x,98,2,x,100,2,POST);
			p.put(x,101,2,Blocks.LANTERN);
		}
		for (int x=-21;x<=-17;x++) p.across(x,98,2,FENCE);
		p.box(-21,97,3,-17,97,9,Blocks.MOSS_BLOCK);
		for (int x=-21;x<=-17;x++) for (int z=3;z<=9;z++) {
			int n=hash(x,z);
			if (n%4!=0) p.put(x,98,z,n%3==0?Blocks.DANDELION:n%2==0?Blocks.OXEYE_DAISY:Blocks.SHORT_GRASS);
		}
		p.box(-19,98,10,-19,99,10,POST);
		p.put(-19,100,10,Blocks.BEEHIVE);
		p.put(-19,101,10,LIP);
		for (int x:new int[]{8,17,24}) {
			p.box(x,98,19,x,102,19,POST);
			p.put(x,103,19,LIP);
		}
		for (int x=9;x<=23;x++) {
			if (x==17) continue;
			p.across(x,102,19,FENCE);
			if (x%4==0) continue;
			p.box(x,x<14?99:100,19,x,101,19,x<12?Blocks.WOOL.white():x<17?Blocks.WOOL.cyan():Blocks.WOOL.blue());
		}
		p.box(20,98,11,23,98,11,WOOD);
		p.put(21,99,11,Blocks.CAULDRON);
		p.put(23,99,11,Blocks.WOOL.white());
	}
}
