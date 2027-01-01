package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** An assay hall under the seven seats. The north cases hold the banks' samples.
 * Public counters on the opposite wall share one lamp tree with the exhibition. */
public final class UnionTreasury {
	public static final BlockPos WEST_STAIR=UnionCity.CENTRE.offset(-17,0,-48);
	public static final BlockPos EAST_STAIR=UnionCity.CENTRE.offset(17,0,-48);
	public static final BlockPos FLOOR=UnionCity.CENTRE.offset(0,-26,-75);
	public static final BlockPos LEVER=FLOOR.offset(-1,2,-14);
	private static final Block DARK=Blocks.DEEPSLATE_TILES, ROCK=Blocks.DEEPSLATE_BRICKS;
	private static final Block EDGE=Blocks.POLISHED_DEEPSLATE, SEAL=Blocks.CHISELED_DEEPSLATE;
	private static final Block KNEE=Blocks.DEEPSLATE_BRICK_STAIRS, LEDGE=Blocks.DEEPSLATE_BRICK_SLAB;
	private static final Block POST=Blocks.DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block HEART=Blocks.STRIPPED_OAK_LOG, PLANK=Blocks.SPRUCE_PLANKS;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block SKIN=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SCREEN=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, AMBER=Blocks.STAINED_GLASS.yellow();
	private static final Block COIN=Blocks.CONCRETE.yellow(), OCHRE=Blocks.DYED_TERRACOTTA.yellow();
	private static final int[] SIGNS={-1,1};

	private UnionTreasury() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-19,-96,19,-47)) return;
		var room=new KingdomCanvas(c.index,c.minX,c.minZ+75,(x,y,z,state)->c.state(x,y-26,z-75,state));
		var p=new KingdomLot(room,0,0,0);
		if (room.near(-15,-21,15,21)) {
			interior(room,p);
			for (int s:SIGNS) {
				int x=s*9;
				for (int z:new int[]{-7,7}) if (room.near(x-5,z-5,x+5,z+5)) pillar(p.at(x,z,0));
				if (p.near(10*s,-20,15*s,20)) cases(p.at(15*s,0,s<0?3:1),s<0);
			}
			if (room.near(-7,-7,7,7)) chandelier(p);
			if (room.near(-15,-21,15,-13)) strongroom(p.at(0,-15,0));
			if (room.near(-13,12,13,21)) countingRoom(p.at(0,15,2));
		}
		for (int s:SIGNS) if (p.near(14*s,-2,19*s,28)) descent(p,s);
	}

	// A descending player's hitbox reaches the next riser before the feet drop.
	// Keep four blocks of clearance through the transition into the aisle.
	private static void descent(KingdomLot p,int s) {
		for (int d=0;d<=26;d++) {
			int z=27-d,y=26-d;
			for (int x=17;x<=18;x++) {
				int u=s*x;
				p.put(u,y-1,z,ROCK);
				if (d==26) p.put(u,y,z,Blocks.POLISHED_TUFF);
				else p.stair(u,y,z,d<3?Blocks.POLISHED_CALCITE_STAIRS:d%6==0?Blocks.POLISHED_DEEPSLATE_STAIRS:
						Blocks.STONE_BRICK_STAIRS,SOUTH);
				if (d>0) p.box(u,y+1,z,u,Math.min(y+4,26),z,Blocks.AIR);
				if (d>5) p.put(u,y+5,z,d%6==3?POST:PLANK);
				if (d==0) p.put(u,26,z+1,SKIN);
			}
			for (int x:new int[]{16,19}) {
				int u=s*x;
				p.box(u,Math.min(y,25),z,u,Math.min(y+5,25),z,d%6==3?BEAM:ROCK);
				if (d<=4) p.put(u,26,z,d==0 || d==4?BRASS:Blocks.POLISHED_ANDESITE);
				if (d%6==3) {
					p.put(u,y+1,z,SEAL);
					p.put(u,y+2,z,LIGHT);
					if (d>3) p.put(u,y+3,z,SCREEN);
				}
			}
		}
		p.box(s*16,0,-2,s*19,6,0,ROCK);
		p.box(s*14,1,-1,s*18,4,0,Blocks.AIR);
		p.box(s*14,0,-1,s*18,0,0,Blocks.POLISHED_TUFF);
		p.box(s*14,5,-1,s*18,5,0,BEAM);
		p.put(s*18,2,-2,LIGHT);
		p.put(s*15,5,0,BRASS);
	}

	private static void interior(KingdomCanvas c,KingdomLot p) {
		p.box(-14,1,-20,14,22,20,Blocks.AIR);
		p.box(-15,-1,-21,15,-1,21,ROCK);
		p.box(-15,23,-21,15,23,21,PLANK);
		for (int s:SIGNS) {
			p.box(15*s,0,-21,15*s,22,21,ROCK);
			p.box(-14,0,21*s,14,22,21*s,ROCK);
			for (int h:new int[]{2,10,18,21}) {
				p.box(-14,h,21*s,14,h,21*s,h==10?BEAM:EDGE);
				p.box(15*s,h,-20,15*s,h,20,h==10?BEAM:EDGE);
			}
		}
		for (int z=Math.max(-20,c.minZ);z<=Math.min(20,c.minZ+15);z++) {
			for (int x=Math.max(-14,c.minX);x<=Math.min(14,c.minX+15);x++) {
				int a=Math.abs(x),b=Math.abs(z);
				int r=a*a+b*b;
				Block floor;
				if (r<=52) {
					int d=a+b;
					floor=r>42?DARK:r>35?SKIN:d==5?EDGE:d==4?OCHRE:
							d==0?BRASS:d<=2?Blocks.POLISHED_ANDESITE:Blocks.POLISHED_TUFF;
					if (a==0 || b==0) floor=d==3 || d==6?LIGHT:d<3?BRASS:SEAL;
				} else if (b>=15) floor=a%4==0?BEAM:PLANK;
				else if (a==4 || a==9 || b==12) floor=a==4 && b==12?BRASS:EDGE;
				else if (a<4 || b<3) floor=(x+z)%4==0?Blocks.SMOOTH_STONE:Blocks.POLISHED_ANDESITE;
				else floor=(a+b)%2==0?Blocks.TUFF_BRICKS:Blocks.POLISHED_TUFF;
				p.put(x,0,z,floor);
				if (a==0 || a==9 || a==14 || b%7==0) {
					p.put(x,22,z,POST);
					p.put(x,21,z,BEAM);
				} else if (a%3==0 || b%7==3) p.put(x,22,z,BEAM);
			}
		}
		for (int x:new int[]{-12,-5,5,12}) for (int z:new int[]{-14,14}) {
			p.box(x,15,z,x,20,z,Blocks.IRON_CHAIN);
			p.hanging(x,14,z);
		}
	}

	private static void pillar(KingdomLot p) {
		p.box(-1,1,-1,1,21,1,ROCK);
		for (int y:new int[]{1,10,19,20}) p.box(-2,y,-2,2,y,2,y==10?DARK:EDGE);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(0,2,1,0,18,1,HEART);
			f.box(1,2,1,1,20,1,DARK);
			f.box(-1,2,2,1,2,2,ROCK);
			for (int y:new int[]{3,9,11,18}) {
				f.put(0,y,2,y==3 || y==18?SEAL:BRASS);
				f.put(1,y,1,EDGE);
			}
			f.put(0,10,2,LIGHT);
			f.put(0,10,3,SCREEN);
			f.box(0,16,2,0,18,2,BEAM);
			f.corbel(0,15,2,KNEE,NORTH);
			f.box(0,18,3,0,20,3,POST);
			f.corbel(0,17,3,KNEE,NORTH);
			f.put(0,19,3,BRASS);
			f.box(0,20,4,0,20,5,BEAM);
			f.corbel(0,19,4,Blocks.DARK_OAK_STAIRS,NORTH);
			f.hanging(0,19,5);
			f.put(2,19,2,SEAL);
			f.put(2,20,2,SKIN);
		}
	}

	// The crown above, then a ring of branching arms, then the small reading lights.
	private static void chandelier(KingdomLot p) {
		Block rail=Blocks.DARK_OAK_FENCE;
		p.box(0,7,0,0,22,0,POST);
		for (int y:new int[]{7,10,13,17,21}) p.put(0,y,0,BRASS);
		p.put(0,6,0,Blocks.IRON_CHAIN);
		p.hanging(0,5,0);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			var spoke=f.at(0,0,1);
			for (int y:new int[]{9,13,17}) {
				int r=y==9?3:y==13?4:6;
				f.put(0,y,1,BEAM);
				f.corbel(0,y-1,1,Blocks.DARK_OAK_STAIRS,NORTH);
				for (int a=2;a<r;a++) spoke.across(a,y,0,rail);
				f.put(0,y,r,BRASS);
				f.put(0,y+1,r,Blocks.DARK_OAK_SLAB);
				f.put(0,y-1,r,Blocks.IRON_CHAIN);
				f.hanging(0,y-2,r);
			}
			f.box(0,18,5,0,20,5,Blocks.IRON_CHAIN);
			f.put(0,17,5,BEAM);
			f.put(0,13,3,BEAM);
			for (int x:new int[]{-2,-1,1,2}) {
				f.across(x,17,5,rail);
				f.across(x,13,3,Blocks.OAK_FENCE);
			}
			for (int s:SIGNS) {
				f.put(s*3,17,5,SKIN);
				f.put(s*3,16,5,Blocks.IRON_CHAIN);
				f.hanging(s*3,15,5);
			}
			f.put(3,13,3,BRASS);
			f.hanging(3,12,3);
			f.put(1,17,1,LIGHT);
			f.put(1,16,1,AMBER);
		}
	}

	// One aisle records the seven colours in pairs of jewel cases. The eighth
	// position is an empty die with a stone seal where a coin would have sat.
	private static void cases(KingdomLot p,boolean west) {
		int n=0;
		for (int x:new int[]{-11,-4,4,11}) {
			var bay=p.at(x,0,0);
			for (int s:SIGNS) {
				bay.box(s*2,1,1,s*2,16,1,POST);
				bay.put(s*2,1,1,EDGE);
				bay.put(s*2,6,1,SKIN);
				bay.put(s*2,11,1,SEAL);
				bay.corbel(s*2,6,2,KNEE,NORTH);
				bay.corbel(s,15,2,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
			}
			bay.box(-1,1,1,1,6,1,BEAM);
			bay.box(-2,1,2,2,1,2,EDGE);
			bay.box(-1,1,3,1,1,3,LEDGE);
			bay.box(-1,2,2,1,2,2,HEART);
			bay.box(-1,3,2,1,4,2,Blocks.GLASS);
			bay.box(-1,5,2,1,5,2,BRASS);
			bay.box(-2,6,2,2,6,2,POST);
			bay.hanging(0,5,3);
			bay.put(0,6,3,BRASS);
			bay.box(-1,8,1,1,14,1,HEART);
			bay.box(-2,16,1,2,16,2,BEAM);
			bay.box(0,17,1,0,20,1,POST);
			int colour=west?n:7-n;
			n++;
			Block sample=colour<7?UnionKeep.COLOURS[colour]:SEAL;
			bay.put(0,3,1,sample);
			bay.put(0,4,1,LIGHT);
			bay.box(0,10,2,0,12,2,sample);
			bay.put(-1,11,2,sample);
			bay.put(1,11,2,sample);
			bay.put(0,11,3,BRASS);
		}
		for (int x:new int[]{-7,0,7}) {
			p.box(x,7,1,x,20,1,EDGE);
			p.box(x,9,1,x,11,1,POST);
			p.put(x,10,2,LIGHT);
			p.put(x,10,3,SCREEN);
		}
	}

	private static void strongroom(KingdomLot p) {
		p.box(-14,1,0,14,21,0,DARK);
		for (int y:new int[]{2,6,15,19}) p.box(-14,y,0,14,y,0,EDGE);
		for (int x:new int[]{-13,-8,-4,4,8,13}) {
			p.box(x,1,1,x,20,1,POST);
			for (int y:new int[]{1,7,15,20}) p.put(x,y,1,SEAL);
			p.box(x,2,1,x,5,1,HEART);
			p.put(x,6,1,LIGHT);
			p.put(x,6,2,SCREEN);
		}
		// The face of the vault is a scale. Its fulcrum hangs above the real door.
		p.box(-7,14,1,7,14,1,BEAM);
		p.box(0,7,1,0,17,1,SKIN);
		p.put(0,18,1,BRASS);
		for (int s:SIGNS) {
			p.box(s*6,10,1,s*6,13,1,Blocks.IRON_CHAIN);
			p.box(s*5,9,1,s*7,9,1,COIN);
			p.put(s*6,8,1,OCHRE);
			p.put(s*6,14,1,BRASS);
			p.box(s,14,1,2*s,15,1,BRASS);
			p.box(s*2,1,1,s*2,5,1,EDGE);
			p.corbel(s,4,1,KNEE,s<0?WEST:EAST);
			p.hanging(s*2,3,2);
			p.put(s*2,4,2,BRASS);
			p.box(s*5,1,-5,s*12,1,-5,EDGE);
			for (int x=5;x<=12;x++) {
				p.box(s*x,2,-5,s*x,4,-5,Blocks.BARREL);
				p.box(s*x,5,-5,s*x,5,-5,BEAM);
				if (x%3==0) p.put(s*x,6,-5,Blocks.LANTERN);
			}
			p.box(s*12,1,-4,s*13,1,-2,PLANK);
			p.box(s*12,2,-3,s*13,2,-2,Blocks.HONEYCOMB_BLOCK);
			p.put(s*12,3,-3,COIN);
			p.put(s*13,3,-2,BRASS);
			p.box(s*3,1,-5,s*3,4,-5,HEART);
			p.put(s*3,4,-4,LIGHT);
			p.put(s*3,3,-4,Blocks.IRON_CHAIN);
			p.hanging(s*3,2,-4);
			p.box(s*9,1,-1,s*10,1,-1,Blocks.BARREL);
			p.put(s*9,2,-1,Blocks.LANTERN);
		}
		p.box(-2,5,1,2,5,1,BEAM);
		p.box(-1,3,0,1,3,0,SKIN);
		p.put(0,4,1,BRASS);
		p.box(-2,1,-5,2,1,-4,EDGE);
		p.box(-2,2,-5,2,2,-5,OCHRE);
		p.box(-1,3,-5,1,3,-5,COIN);
		p.put(0,4,-5,Blocks.STAINED_GLASS.cyan());
		p.put(0,4,-6,LIGHT);
		p.put(1,2,-4,Blocks.HONEYCOMB_BLOCK);
		p.put(-2,2,-4,Blocks.CONCRETE.red());
		p.put(-1,2,-4,Blocks.STAINED_GLASS.lime());
		p.put(0,2,-4,Blocks.STAINED_GLASS.blue());
		// A level pressure plate inside the vault lets a visitor leave even
		// when someone has turned the public switch off behind them.
		p.put(-1,2,0,Blocks.REDSTONE_LAMP);
		p.state(-1,2,1,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		var door=Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.state(0,1,0,door);
		p.state(0,2,0,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.put(0,1,-1,Blocks.STONE_PRESSURE_PLATE);
	}

	private static void countingRoom(KingdomLot p) {
		p.box(-8,1,0,8,1,0,POST);
		p.box(-7,1,0,7,1,0,BEAM);
		for (int x:new int[]{-8,-4,0,4,8}) {
			p.box(x,1,0,x,6,0,HEART);
			p.put(x,1,0,EDGE);
			p.put(x,4,0,BRASS);
			p.put(x,5,1,BEAM);
			p.hanging(x,4,1);
		}
		p.box(-8,6,0,8,6,0,POST);
		for (int x=-7;x<=7;x++) if (x%4!=0) {
			p.box(x,4,0,x,5,0,SCREEN);
			if (x%2!=0) p.across(x,3,0,Blocks.IRON_BARS);
		}
		for (int x:new int[]{-7,-2,3,6}) p.put(x,2,0,Blocks.FLOWER_POT);
		p.put(-6,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.put(1,1,0,Blocks.LECTERN);
		for (int s:SIGNS) {
			p.box(s*2,1,-5,s*9,5,-5,Blocks.BOOKSHELF);
			p.box(s*2,6,-5,s*9,6,-5,BEAM);
			p.box(s*5,1,-5,s*5,6,-5,POST);
			p.put(s*2,7,-5,Blocks.LANTERN);
			p.box(s*6,1,-4,s*7,1,-4,PLANK);
			p.put(s*6,2,-4,Blocks.POTTED_FERN);
			p.put(s*7,2,-4,Blocks.LANTERN);
			p.stair(s*2,1,-2,Blocks.SPRUCE_STAIRS,NORTH);
			for (int x:new int[]{5,6,7}) p.stair(s*x,1,3,Blocks.SPRUCE_STAIRS,SOUTH);
			p.put(s*8,1,3,HEART);
			p.put(s*8,2,3,Blocks.LANTERN);
		}
		p.box(-9,8,-5,9,18,-5,BEAM);
		p.box(-8,9,-5,8,17,-5,ROCK);
		for (int x=-3;x<=3;x++) {
			int h=16-Math.abs(x);
			p.box(x*2,10,-5,x*2,h,-5,UnionKeep.GLASS[x+3]);
			p.box(x*2,10,-6,x*2,h,-6,LIGHT);
			p.put(x*2,h+1,-5,BRASS);
		}
	}
}
