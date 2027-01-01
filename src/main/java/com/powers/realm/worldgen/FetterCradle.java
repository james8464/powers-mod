package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The apprentice hangs between the two hands of a stopped escapement. */
final class FetterCradle {
	private static final Block RIM=Blocks.NETHER_BRICKS;
	private static final Block RED=Blocks.RED_NETHER_BRICKS;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GOLD=Blocks.GOLD_BLOCK;
	private static final Block ICE=Blocks.PACKED_ICE;
	private static final Block LENS=Blocks.STAINED_GLASS.lightBlue();
	private static final int[] SIDES={-1,1};

	private FetterCradle() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-25,-68,25,-26)) return;
		var p=new KingdomLot(c,0,-53,0);
		// Octagonal drum with a recessed luminous seam below the lip.
		for(int x=-14;x<=14;x++) for(int z=-14;z<=14;z++) {
			if(!p.near(x,z,x,z)) continue;
			int a=Math.abs(x),b=Math.abs(z);
			int r=Math.max(Math.max(a,b),(a+b)*5/7);
			if(r>14) continue;
			p.box(x,80,z,x,81,z,RIM);
			if(r==14) {
				p.put(x,82,z,Blocks.NETHER_BRICK_SLAB);
				continue;
			}
			if(r<13) {
				p.box(x,82,z,x,84,z,RED);
				p.put(x,84,z,r==12 && (a+b)%4==0?Blocks.OCHRE_FROGLIGHT:Blocks.CHISELED_NETHER_BRICKS);
			}
			p.put(x,85,z,RIM);
			Block tile=r==13?Blocks.POLISHED_BLACKSTONE:r==12?BRASS:r==9?RIM:RED;
			if(r<=6) tile=r==6?BRASS:r==5?Blocks.BLUE_ICE:r==4?ICE:LENS;
			if(r<=3) p.put(x,85,z,r==2?Blocks.SEA_LANTERN:Blocks.DARK_PRISMARINE);
			if(a+b==7) tile=a*b==0?GOLD:RIM;
			p.put(x,86,z,tile);
		}
		approach(p);
		dial(p);
		for(int s:SIDES) {
			bearing(p.at(s*17,0,s>0?3:1));
			for(int z:new int[]{-9,9}) {
				int x=9*s;
				p.box(x-1,87,z-1,x+1,87,z+1,RIM);
				p.put(x,88,z,BRASS);
				p.put(x,89,z,Blocks.SOUL_LANTERN);
			}
		}
		apprentice(p);
	}

	private static void approach(KingdomLot p) {
		for(int z=27;z>=13;z--) {
			int rise=Math.clamp((26-z)/2,0,6),y=80+rise;
			int width=z>=23?6:z>=19?5:4;
			for(int x=-width;x<=width;x++) {
				int a=Math.abs(x);
				p.box(x,80,z,x,y,z,RIM);
				if(a==width) {
					p.put(x,y+1,z,Blocks.NETHER_BRICK_SLAB);
					if(z==25 || z==19 || z==13) {
						p.put(x,y+1,z,BRASS);
						p.put(x,y+2,z,Blocks.LANTERN);
					}
				} else if(z%2==0 && rise>0) {
					p.stair(x,y,z,a==width-1?Blocks.NETHER_BRICK_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
				} else p.put(x,y,z,a==width-1?BRASS:RED);
			}
		}
	}

	private static void dial(KingdomLot p) {
		if(!p.near(-13,-7,13,-3)) return;
		for(int x=-13;x<=13;x++) for(int h=-10;h<=13;h++) {
			int r=x*x+h*h,y=96+h;
			if(r<81 || r>169) continue;
			boolean tooth=Math.abs(x)<=1 || Math.abs(h)<=1 || Math.abs(Math.abs(x)-Math.abs(h))<=1;
			if(r>139 && !tooth) continue;
			p.box(x,y,-6,x,y,-5,r<98?BRASS:RIM);
			if(r<98 || r>=119) p.put(x,y,-4,r<98?GOLD:RED);
			if(tooth && r>=98) p.put(x,y,-4,BRASS);
			if(tooth && r>=106 && r<=126) p.put(x,y,-3,Blocks.OCHRE_FROGLIGHT);
		}
		// Unequal hands disappear into the pivots behind the shoulders.
		p.line(-7,102,-5,0,96,-5,BRASS);
		p.line(0,96,-5,8,99,-5,GOLD);
		p.box(-1,95,-5,1,97,-4,Blocks.SEA_LANTERN);
		for(int s:SIDES) {
			p.box(s*7,101,-5,s*7,102,0,RIM);
			p.put(s*7,101,0,GOLD);
			p.box(s*7,96,0,s*7,100,0,Blocks.IRON_CHAIN);
			p.box(s*7,95,0,s*4,95,0,BRASS);
			p.put(s*7,95,0,Blocks.CHISELED_NETHER_BRICKS);
		}
	}

	// Split legs straddle a drop weight. Local positive Z points out of the drum.
	private static void bearing(KingdomLot p) {
		if(!p.near(-9,-8,9,8)) return;
		for(int s:SIDES) {
			p.box(s*8,80,-4,s*4,81,5,RIM);
			for(int y=82;y<=99;y++) {
				int u=s*(7-(y-82)/4);
				p.box(u-1,y,-3,u+1,y,3,y==86 || y==96?RIM:RED);
				p.put(u,y,4,y%4==2?BRASS:Blocks.CHISELED_NETHER_BRICKS);
				p.put(u,y,-4,RIM);
				// Flanged races on the outer cheeks. The bronze pins mark each change of slope.
				int face=u+2*s;
				for(int v=-3;v<=3;v++) {
					if(Math.abs(v)==3 || y==86 || y==96)
						p.put(face,y,v,Math.abs(v)==3 && y%5==1?BRASS:Blocks.POLISHED_BLACKSTONE_BRICKS);
					else if(Math.abs(v)==1) p.put(u+s,y,v,RIM);
				}
				p.put(u+s,y,0,y%4==0?Blocks.OCHRE_FROGLIGHT:BRASS);
				if(y==91 || y==92) {
					p.box(face,y,-1,face,y,1,BRASS);
					p.put(face+s,y,0,GOLD);
				}
			}
			for(int i=0;i<5;i++) {
				p.box(5*s,82,4+i,7*s,88-i,4+i,RIM);
				p.put(6*s,89-i,4+i,BRASS);
			}
		}
		p.box(-5,99,-4,5,100,4,RIM);
		p.box(-4,101,-3,4,101,3,RED);
		p.box(-3,102,-2,3,102,2,Blocks.RED_NETHER_BRICK_SLAB);
		p.box(-1,98,4,1,100,5,BRASS);
		p.put(0,99,6,GOLD);
		p.box(0,89,0,0,98,0,Blocks.IRON_CHAIN);
		p.box(-1,85,-1,1,88,1,Blocks.POLISHED_BLACKSTONE);
		p.box(-1,87,-1,1,87,1,BRASS);
		p.put(0,86,2,Blocks.OCHRE_FROGLIGHT);
		p.put(0,84,0,GOLD);
		// The cross shaft runs through the rear leg and into the dial hub.
		p.box(-6,95,-7,1,96,-3,RIM);
		p.box(-6,96,-6,-3,96,-5,BRASS);
		p.put(0,95,-7,GOLD);
	}

	private static void apprentice(KingdomLot p) {
		if(!p.near(-5,-2,5,3)) return;
		for(int s:SIDES) {
			int x=s*2, foot=s>0?1:0;
			p.box(s,89+foot,foot,x,93,foot+1,Blocks.BLUE_ICE);
			p.box(s,89+foot,foot+2,x,89+foot,foot+2,ICE);
			p.box(3*s,94,-1,4*s,97,1,ICE);
			p.box(3*s,95,-1,4*s,95,1,BRASS);
			p.box(3*s,96,2,4*s,97,2,LENS);
			p.put(3*s,97,2,Blocks.SEA_LANTERN);
		}
		p.box(-2,93,-1,2,97,1,ICE);
		p.box(-2,93,2,2,93,2,Blocks.DARK_PRISMARINE);
		p.put(0,93,2,GOLD);
		p.box(-1,95,1,1,96,1,Blocks.SEA_LANTERN);
		p.box(-1,95,2,1,96,2,LENS);
		p.put(0,95,3,Blocks.DARK_PRISMARINE);
		p.box(-2,98,-2,2,102,2,Blocks.BLUE_ICE);
		p.box(-1,98,2,1,101,2,ICE);
		p.box(-2,101,3,2,101,3,LENS);
		p.put(-1,100,2,Blocks.SEA_LANTERN);
		p.put(1,100,2,Blocks.SEA_LANTERN);
		p.put(0,101,3,GOLD);
	}
}
