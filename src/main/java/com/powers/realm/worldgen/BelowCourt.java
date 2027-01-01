package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The drowned guardhouse. The clock stopped with one weight down and the other still in its cradle. */
public final class BelowCourt {
	public static final BlockPos LANDING=new BlockPos(0,34,0);
	public static final BlockPos DIAL=new BlockPos(0,39,-42);
	private static final Block ROCK=Blocks.BLACKSTONE, ASH=Blocks.BASALT, SPAR=Blocks.POLISHED_BASALT;
	private static final Block CUT=Blocks.POLISHED_BLACKSTONE, BRICK=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block CHIP=Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, SEAL=Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block STEP=Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, LIP=Blocks.POLISHED_BLACKSTONE_BRICK_SLAB;
	private static final Block GOLD=Blocks.GILDED_BLACKSTONE, FIRE=Blocks.SHROOMLIGHT, RED=Blocks.RED_NETHER_BRICKS;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed(), NAIL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};

	private BelowCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-42,-56,42,13)) return;
		var p=new KingdomLot(c,0,0,0);
		if (p.near(-8,-7,8,8)) landing(p);
		if (p.near(-9,-30,9,-6)) bridge(p);
		if (p.near(-18,-54,18,-28)) court(p);
		if (p.near(-37,-44,-6,-24)) bellHouse(p.at(-26,-32,0));
		if (p.near(16,-43,37,-15)) fallen(p);
	}

	private static void fringe(KingdomLot p,int x,int top,int z,int n) {
		if (!p.near(x,z,x,z)) return;
		if (n>1) p.box(x,top-n+2,z,x,top,z,Blocks.WEEPING_VINES_PLANT);
		p.put(x,top-n+1,z,Blocks.WEEPING_VINES);
	}

	private static void landing(KingdomLot p) {
		for (int z=-7;z<=7;z++) {
			int w=Math.min(7,10-Math.abs(z));
			p.box(1-w,32,z,w-1,33,z,ROCK);
			p.box(-w,34,z,w,34,z,BRICK);
			for (int x=-w;x<=w;x++) {
				int a=Math.abs(x),b=Math.abs(z);
				if (a==w || b==7) p.put(x,34,z,CUT);
				if (a+b==4) p.put(x,34,z,a==b?COPPER:GOLD);
				if (a<=1 && b<=1) p.put(x,34,z,a==b?SEAL:SPAR);
				if ((a==w || b==7) && (z>-7 || a>2)) p.put(x,35,z,LIP);
			}
		}
		p.box(-3,20,-3,3,31,3,ASH);
		for (int s:SIDES) {
			p.box(s*4,21,-2,s*4,31,2,SPAR);
			for (int z:new int[]{-4,4}) {
				int x=5*s;
				p.box(x,23,z,x,35,z,SPAR);
				p.put(x,36,z,SEAL);
				p.put(x,37,z,FIRE);
				p.put(x,38,z,LIP);
				p.put(x,35,z+1,BRICK);
				fringe(p,x,31,z>0?z-1:z+1,z>0?6:4);
			}
		}
		p.put(0,34,0,Blocks.LODESTONE);
	}

	private static void bridge(KingdomLot p) {
		p.box(-2,33,-29,2,34,-6,BRICK);
		for (int z=-29;z<=-6;z++) {
			p.put(0,34,z,z%4==0?SEAL:CUT);
			for (int s:SIDES) {
				p.put(2*s,34,z,z%5==0?CHIP:SPAR);
				if (s<0 && (z==-10 || z==-11) || s>0 && z>=-24 && z<=-21) continue;
				p.put(3*s,34,z,z%3==0?CHIP:BRICK);
				p.corbel(3*s,33,z,STEP,s<0?EAST:WEST);
				p.put(3*s,35,z,z%7==0?SEAL:LIP);
			}
		}
		for (int z:new int[]{-8,-18,-28}) for (int s:SIDES) {
			int x=3*s;
			p.box(x-s,20,z-1,x+s,27,z+1,ROCK);
			p.box(x,24,z,x,35,z,SPAR);
			p.box(x,27,z-1,x,33,z+1,BRICK);
			p.box(x,31,z-2,x,33,z+2,BRICK);
			p.put(x,34,z,GOLD);
			p.put(x,36,z,SEAL);
			p.put(x,37,z,Blocks.LANTERN);
			fringe(p,x,30,z+2,z==-18?6:3);
		}
		// Sheared outer arch. The capstone and lower voussoirs survive on the west.
		for (int s:SIDES) {
			int x=s*5;
			p.box(x-1,20,-19,x+1,s<0?46:40,-17,BRICK);
			p.box(x,21,-16,x,39,-16,SPAR);
			p.box(x,32,-19,x,34,-16,CUT);
			p.put(x,36,-16,NAIL);
			p.box(x-1,39,-19,x+1,39,-16,RED);
			p.put(x,40,-16,SEAL);
			p.put(x,41,-16,LIP);
		}
		p.box(-4,44,-19,-3,47,-17,BRICK);
		p.box(-2,46,-19,-1,47,-17,CHIP);
		p.corbel(-2,45,-17,STEP,WEST);
		p.box(-6,47,-18,-4,48,-18,CHIP);
		p.put(-5,49,-18,LIP);
		p.box(-1,43,-18,-1,45,-18,Blocks.IRON_CHAIN);
		p.hanging(-1,42,-18);
		fringe(p,-3,43,-17,5);
		fringe(p,-2,45,-19,3);
		p.box(5,41,-19,6,42,-18,CHIP);
		p.put(6,43,-19,LIP);
	}

	private static void court(KingdomLot p) {
		for (int z=-51;z<=-28;z++) {
			int w=Math.min(15,Math.min(7+z+51,6-28-z));
			p.box(1-w,31,z,w-1,33,z,ROCK);
			p.box(-w,34,z,w,34,z,BRICK);
			if (z<=-34) {
				int y=Math.min(38,1-z);
				p.box(2-w,35,z,w-2,y,z,BRICK);
				for (int x=2-w;x<=w-2;x++) {
					int r=Math.abs(x)+Math.abs(z+42);
					p.put(x,y,z,r==5?GOLD:r==6 || Math.abs(x)==4?SPAR:r==2?COPPER:CUT);
				}
				if (z>=-37) for (int x=-4;x<=4;x++) p.stair(x,y,z,STEP,NORTH);
			}
			for (int s:SIDES) {
				p.put(w*s,34,z,z%3==0?CHIP:CUT);
				if (z<=-35 && z>=-44) p.put((w-1)*s,35,z,CHIP);
			}
		}
		p.box(-4,20,-48,4,30,-35,ASH);
		for (int s:SIDES) {
			var f=p.at(s*9,-41,0);
			f.box(-2,20,-4,2,30,4,ASH);
			// Enclosed channels lined on all five sides. The inner curb keeps the central walk clear.
			f.box(-2,37,-3,2,38,3,BRICK);
			f.box(-1,38,-2,1,38,2,Blocks.LAVA);
			for (int x:new int[]{-2,2}) {
				f.box(x,39,-3,x,39,3,LIP);
				for (int z:new int[]{-3,3}) {
					f.put(x,39,z,SEAL);
					f.put(x,40,z,GOLD);
				}
			}
			p.box(s*6,35,-36,s*6,39,-34,SPAR);
			p.put(s*6,40,-34,FIRE);
			p.put(s*6,41,-34,LIP);
			tower(p.at(12*s,-45,0),s<0?54:61);
			tower(p.at(12*s,-34,0),s<0?48:43);
		}
		clock(p.at(0,-47,0));
		p.put(DIAL.getX(),DIAL.getY(),DIAL.getZ(),NAIL);
		p.put(0,38,-42,Blocks.LODESTONE);
		for (int s:SIDES) {
			p.stair(s,39,-42,STEP,s<0?EAST:WEST);
			p.put(2*s,39,-42,LIP);
		}
	}

	private static void tower(KingdomLot p,int height) {
		if (!p.near(-3,-3,3,3)) return;
		p.box(-2,20,-2,2,height-2,2,ROCK);
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			face.box(-1,24,2,1,height-2,2,BRICK);
			face.box(-1,27,3,1,34,3,SPAR);
			face.box(0,35,3,0,height-3,3,SPAR);
			face.put(0,36,3,SEAL);
			face.put(0,37,3,RED);
			face.box(-2,height-4,3,2,height-4,3,CUT);
			face.put(0,height-3,3,GOLD);
			face.put(0,height-2,3,LIP);
			face.box(-2,23,2,-2,height-1,2,SPAR);
			face.put(-2,height,2,turn==1?CHIP:LIP);
		}
		p.box(-1,height-1,-1,1,height,1,CHIP);
		if (height>=50) {
			p.box(0,height+1,0,0,height+2,0,SEAL);
			p.put(0,height+3,0,Blocks.IRON_BARS);
			fringe(p,1,height-5,3,7);
			fringe(p,2,height-5,3,4);
		}
	}

	private static void clock(KingdomLot p) {
		p.box(-6,34,-3,6,46,0,BRICK);
		for (int x=-7;x<=7;x++) {
			int half=switch(Math.abs(x)) {case 7->2;case 6->4;case 5->5;case 4,3->6;default->7;};
			p.box(x,49-half,-2,x,49+half,0,RED);
			for (int j=-half;j<=half;j++) {
				int r=x*x+j*j;
				p.put(x,49+j,1,r>=42?CUT:r>=31?COPPER:r>=24?GOLD:Blocks.OBSIDIAN);
				if (r>=42) p.put(x,49+j,2,BRICK);
			}
		}
		for (int s:SIDES) {
			p.box(s*7,29,-2,s*7,55,-1,SPAR);
			p.box(s*8,34,-2,s*8,53,0,CHIP);
			p.box(s*8,51,1,s*8,53,2,SPAR);
			int y=s<0?40:47;
			p.box(s*8,y+1,2,s*8,50,2,Blocks.IRON_CHAIN);
			p.put(s*8,y,2,NAIL);
			p.put(s*8,y-1,2,COPPER);
			p.put(s*8,y-2,2,SEAL);
			p.put(s*5,49,2,FIRE);
			p.put(0,49+5*s,2,FIRE);
			for (int h:SIDES) {
				p.put(4*s,49+3*h,2,NAIL);
				p.put(3*s,49+4*h,2,NAIL);
			}
		}
		p.box(0,49,2,0,53,2,Blocks.GOLD_BLOCK);
		p.put(-1,50,2,COPPER);
		p.put(-2,50,2,COPPER);
		p.put(-3,51,2,COPPER);
		p.put(0,49,3,NAIL);
		p.box(-3,39,1,3,41,1,SPAR);
		p.box(-2,39,2,2,39,2,BRICK);
		p.put(0,40,2,GOLD);
		p.put(0,41,2,FIRE);
		p.put(0,42,3,SEAL);
		fringe(p,-5,43,2,4);
		fringe(p,5,43,2,2);
	}

	private static void bellHouse(KingdomLot p) {
		// A low side span leaves the main stair at its foot.
		var span=p.at(0,2,0);
		span.box(5,33,-1,20,34,1,BRICK);
		for (int z:SIDES) {
			span.box(8,32,z,14,32,z,SPAR);
			span.put(11,35,z,SEAL);
			span.put(11,36,z,Blocks.LANTERN);
		}
		span.box(10,21,-1,12,31,1,ASH);
		p.box(-4,21,-6,4,32,3,ASH);
		p.box(-7,32,-7,6,33,4,ROCK);
		p.box(-7,34,-7,6,34,4,BRICK);
		for (int x=-7;x<=6;x++) p.put(x,35,4,x==-2 || x==3?CHIP:LIP);
		for (int s:SIDES) {
			int x=s*4;
			p.box(x-1,34,-5,x+1,46,-3,BRICK);
			p.box(x,35,-2,x,44,-2,SPAR);
			p.put(x,39,-2,GOLD);
			p.put(x,45,-2,SEAL);
			p.corbel(s*3,43,-3,STEP,s<0?WEST:EAST);
			p.box(x,47,-5,x,48,-3,CHIP);
			p.put(x,49,-4,LIP);
			p.put(x,35,1,SEAL);
			p.put(x,36,1,Blocks.LANTERN);
		}
		p.box(-4,45,-4,4,46,-3,CUT);
		p.box(-2,47,-4,2,47,-3,RED);
		p.box(0,42,-3,0,44,-3,Blocks.IRON_CHAIN);
		p.box(-1,40,-4,1,41,-2,COPPER);
		p.box(-2,39,-4,2,39,-2,SPAR);
		p.box(-1,39,-5,1,39,-1,SPAR);
		p.put(0,38,-3,Blocks.GOLD_BLOCK);
		p.put(0,34,-3,GOLD);
		p.box(-7,35,-6,-7,38,2,CHIP);
		p.box(-7,39,-6,-7,42,-4,ROCK);
		p.box(-6,35,-1,-6,36,0,ROCK);
		fringe(p,-2,44,-3,5);
		fringe(p,2,44,-4,3);
		fringe(p,-5,31,3,6);
	}

	private static void fallen(KingdomLot p) {
		// Only the submerged bases mark the old return span on the east.
		for (int i=0;i<3;i++) {
			int x=19+i*6,y=33-i*3,z=-31+i*2;
			p.box(x-1,20,z-2,x+1,y,z+2,ROCK);
			p.box(x,22,z-2,x,y+1,z+2,SPAR);
			p.box(x-2,y,z-1,x+2,y+1,z+1,CHIP);
			p.put(x+1,y+2,z,LIP);
			p.put(x-1,y+2,z-1,SEAL);
		}
		var pylon=p.at(33,-37,0);
		tower(pylon,45);
		pylon.box(-3,42,3,-1,43,4,CHIP);
		pylon.box(-3,44,4,-3,45,4,RED);
		fringe(pylon,-2,41,4,10);
		fringe(pylon,-1,41,4,6);
		pylon.box(-1,30,-2,1,33,-2,Blocks.MAGMA_BLOCK);
	}
}
