package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The steward's lodge. An open seat, a reading bay and a fire laid for a late return. */
final class VacantChair {
	private static final Block OAK=Blocks.DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block FOOT=Blocks.TUFF_BRICKS, STONE=Blocks.STONE_BRICKS, PLASTER=Blocks.CALCITE;
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed(), RED=Blocks.DYED_TERRACOTTA.red();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, GLASS=Blocks.STAINED_GLASS.red();
	private static final Block TRIM=Blocks.DARK_OAK_STAIRS;
	private static final int[] SIDES={-1,1};

	private VacantChair() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(31,-26,53,-7)) return;
		var p=new KingdomLot(c,42,-16,0);
		p.box(-9,86,-9,9,88,8,FOOT);
		p.box(-7,88,-8,7,88,7,Blocks.SPRUCE_PLANKS);
		p.box(-8,89,-9,8,96,7,Blocks.AIR);
		for(int x=-2;x<=2;x++) for(int z=-7;z<=9;z++) {
			int d=Math.abs(x);
			p.put(x,88,z,d==2?(z%4==1?SEAL:OAK):d==1?Blocks.RED_NETHER_BRICKS:
					z==-3||z==5?Blocks.GOLD_BLOCK:RED);
		}
		for(int s:SIDES) {
			flank(p.at(s*8,-1,s<0?1:3));
			gable(s<0?p.at(0,-9,2):p.at(0,7,0),s>0);
		}
		p.box(-1,89,7,1,92,7,Blocks.AIR);
		for(int s:SIDES) {
			p.box(s*2,89,7,s*2,93,8,BEAM);
			p.box(s*2,89,8,s*2,90,8,STONE);
			p.corbel(s,92,8,TRIM,s<0?WEST:EAST);
			p.put(s*2,92,9,SEAL);
			p.hanging(s*2,91,9);
			p.box(s*4,89,8,s*7,89,8,Blocks.MOSS_BLOCK);
			p.put(s*5,90,8,Blocks.POPPY);
			p.put(s*6,90,8,Blocks.FERN);
			for(int i=4;i<=7;i++) p.shutter(s*i,89,9,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(-2,93,8,2,93,9,OAK);
		p.put(0,93,9,SEAL);
		roof(p);
		seating(p);
		fireplace(p);
	}

	private static void flank(KingdomLot p) {
		p.box(-8,89,0,8,90,0,STONE);
		p.box(-8,91,0,8,96,0,PLASTER);
		for(int i=-6;i<=6;i+=4) {
			p.box(i-1,91,0,i+1,94,0,GLASS);
			p.box(i,91,0,i,94,0,Blocks.STAINED_GLASS.orange());
			p.put(i,94,0,SEAL);
			for(int j=i-1;j<=i+1;j++) p.topSlab(j,90,1,Blocks.SPRUCE_SLAB);
			p.put(i,91,1,Blocks.POTTED_FERN);
		}
		for(int i=-8;i<=8;i+=4) {
			p.box(i,89,0,i,96,0,OAK);
			p.box(i,89,1,i,90,1,FOOT);
			p.box(i,91,1,i,95,1,BEAM);
			p.put(i,95,1,SEAL);
			p.corbel(i,95,2,TRIM,NORTH);
			for(int s:SIDES) p.corbel(i+s,95,1,TRIM,s<0?EAST:WEST);
		}
		p.box(-8,96,1,8,96,1,OAK);
	}

	private static void gable(KingdomLot p,boolean front) {
		for(int x=-8;x<=8;x++) {
			int a=Math.abs(x), top=105-a;
			p.box(x,89,0,x,90,0,STONE);
			p.box(x,91,0,x,top,0,a==8||a==3?OAK:PLASTER);
			if(a>=4 && a<=6) p.box(x,91,0,x,94,0,GLASS);
			if(a==5) p.box(x,91,0,x,94,0,BEAM);
			p.put(x,95,0,OAK);
			p.put(x,top,0,BEAM);
			if(a<=3) {
				int span=3-a;
				p.box(x,99-span,0,x,99+span,0,RED);
				if(span>0) p.box(x,100-span,0,x,98+span,0,GLASS);
			}
			if(a<=2) p.put(x,99,0,x==0?LIGHT:SEAL);
			if(front && a<=7) {
				p.put(x,95,1,BEAM);
				p.put(x,top-1,1,OAK);
				if(a==3) p.box(x,89,1,x,99,1,OAK);
			}
		}
	}

	private static void roof(KingdomLot p) {
		for(int s:SIDES) for(int i=1;i<=10;i++) {
			int y=106-i;
			p.box(i*s,y-1,-10,i*s,y,9,RED);
			for(int z=-10;z<=9;z++) {
				var edge=z==-10||z==9;
				p.stair(i*s,y,z,edge?TRIM:i>7||z==-4&&i<5?Blocks.RED_NETHER_BRICK_STAIRS:Blocks.BRICK_STAIRS,s<0?EAST:WEST);
				if(edge) p.put(i*s,y-1,z,OAK);
			}
		}
		p.box(0,105,-10,0,106,9,OAK);
		p.box(0,107,-10,0,107,9,Blocks.RED_NETHER_BRICK_SLAB);
		for(int z:new int[]{-5,0,5}) {
			p.box(-8,96,z,8,96,z,BEAM);
			for(int s:SIDES) {
				p.line(7*s,94,z,4*s,97,z,OAK);
				p.line(6*s,96,z,0,102,z,OAK);
				p.put(3*s,96,z,SEAL);
				p.put(3*s,95,z,Blocks.IRON_CHAIN);
				p.hanging(3*s,94,z);
			}
		}
	}

	private static void seating(KingdomLot p) {
		p.workstation(0,89,-3,Blocks.LECTERN);
		p.box(-3,89,-8,3,89,-6,OAK);
		for(int i=-3;i<=3;i++) p.stair(i,89,-5,TRIM,NORTH);
		p.box(-1,90,-8,1,93,-8,Blocks.WOOL.red());
		p.stair(0,90,-7,Blocks.RED_NETHER_BRICK_STAIRS,NORTH);
		p.put(0,94,-8,SEAL);
		for(int s:SIDES) {
			p.box(s,90,-8,s,94,-8,BEAM);
			p.box(s,90,-7,s,90,-6,OAK);
			p.put(s,91,-7,Blocks.DARK_OAK_SLAB);
			p.put(s,91,-6,SEAL);
			p.put(s*3,90,-6,Blocks.LANTERN);
			p.box(s*5,89,-7,s*5,89,-5,Blocks.SPRUCE_PLANKS);
			p.put(s*5,90,-6,Blocks.POTTED_RED_TULIP);
			p.stair(s*5,89,-4,TRIM,SOUTH);
		}
		p.box(-7,89,-3,-7,93,-2,Blocks.BOOKSHELF);
		p.box(-7,89,2,-7,93,3,Blocks.BOOKSHELF);
		p.box(-7,89,-1,-6,89,1,Blocks.SPRUCE_PLANKS);
		p.workstation(-6,89,0,Blocks.CARTOGRAPHY_TABLE);
		p.put(-7,90,1,Blocks.LANTERN);
		p.put(-7,90,-1,Blocks.POTTED_FERN);
		p.stair(-5,89,0,TRIM,EAST);
		p.box(-7,94,-4,-6,94,4,Blocks.DARK_OAK_SLAB);
		for(int z:new int[]{-4,-2,2,4}) {
			p.box(-6,89,z,-6,92,z,Blocks.DARK_OAK_FENCE);
			p.corbel(-6,93,z,TRIM,WEST);
		}
		p.put(-6,94,0,OAK);
		p.put(-6,93,0,Blocks.IRON_CHAIN);
		p.hanging(-6,92,0);
	}

	private static void fireplace(KingdomLot p) {
		p.box(6,89,-3,8,93,1,Blocks.BRICKS);
		p.box(7,94,-2,8,104,0,Blocks.BRICKS);
		p.box(6,89,-2,6,90,0,LIGHT);
		p.box(5,89,-2,5,90,0,Blocks.COPPER_GRATE.waxed().exposed());
		p.box(5,91,-3,5,91,1,Blocks.POLISHED_DEEPSLATE);
		p.put(5,92,-3,Blocks.LANTERN);
		p.put(5,92,1,Blocks.FLOWER_POT);
		p.box(6,101,-3,9,101,1,STONE);
		p.box(6,104,-3,9,104,1,FOOT);
		p.box(7,105,-2,8,105,0,Blocks.BRICK_SLAB);
	}
}
