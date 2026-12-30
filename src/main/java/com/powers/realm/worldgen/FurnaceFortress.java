package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CRACKED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The old crucible house. A high chimney to the west, a broken flue to the
 * east. The bright laboratory is sealed behind two courses of black stone. */
final class FurnaceFortress {
	private static final int[] SIDES={-1,1};
	private static final Block RED=RED_NETHER_BRICKS,BRICK=NETHER_BRICKS;
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block RIVET=CHISELED_COPPER.waxed().exposed();

	private FurnaceFortress() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-40,-92,40,-3)) return;
		if (c.near(-36,-92,36,-30)) casing(c);
		var p=new KingdomLot(c,0,0,0);
		for (int s:SIDES) {
			if (p.near(23*s,-33,39*s,-13)) chimney(p.at(s*31,-21,0),s);
			if (p.near(12*s,-30,25*s,-13)) gallery(p,s);
		}
		if (c.near(-16,-30,16,-3)) FurnaceGate.paint(c);
	}

	private static void casing(KingdomCanvas c) {
		// These two blocks of lining back every surface in the 61 by 59 room.
		c.box(-32,57,-91,32,81,-30,BLACKSTONE);
		c.box(-32,82,-91,32,82,-30,POLISHED_BLACKSTONE);
		c.box(-32,83,-91,32,106,-90,NETHER_BRICKS);
		c.box(-32,83,-30,32,106,-30,NETHER_BRICKS);
		for (int s:SIDES) {
			c.box(31*s,83,-89,32*s,106,-31,NETHER_BRICKS);
			c.box(33*s,75,-90,33*s,82,-31,BASALT);
			c.box(33*s,81,-90,33*s,81,-31,RED);
			c.box(33*s,103,-90,33*s,105,-31,RED);
			c.box(33*s,104,-90,33*s,104,-31,BRICK);
		}
		c.box(-30,83,-89,30,106,-31,AIR);
		c.box(-32,107,-91,32,107,-30,POLISHED_BLACKSTONE);
		// Hooked feet carry the weight of the gallery roof to the rock on either side.
		for (int x=Math.max(c.minX,-33);x<=Math.min(c.minX+15,33);x++) {
			int u=Math.abs(x);
			int rise=109+(33-u)*2/5+Math.max(0,19-u)/3;
			c.box(x,108,-91,x,rise,-30,DEEPSLATE_TILES);
			c.box(x,rise,-91,x,rise,-30,u==0 ? POLISHED_BLACKSTONE : BRICK);
			for (int z=-38;z>=-86;z-=12) {
				c.box(x,rise,z-1,x,rise+1,z+1,BASALT);
				c.put(x,rise+2,z,RED);
			}
		}
		for (int z=-38;z>=-86;z-=12) for (int s:SIDES) {
			c.box(32*s,63,z-1,34*s,109,z+1,POLISHED_BASALT);
			c.box(35*s,65,z,35*s,88,z,BLACKSTONE);
			c.box(33*s,107,z,34*s,110,z,RED);
			c.box(32*s,91,z,34*s,92,z,CHISELED_NETHER_BRICKS);
			c.box(33*s,77,z-2,34*s,78,z+2,BRICK);
			c.box(32*s,87,z-6,32*s,98,z-5,SHROOMLIGHT);
			c.box(33*s,87,z-6,33*s,98,z-5,STAINED_GLASS.orange());
		}
	}

	private static void gallery(KingdomLot p,int s) {
		// A high screen fills the space between each chimney and the gate.
		p.box(13*s,57,-29,25*s,108,-20,BRICK);
		p.box(13*s,57,-19,25*s,73,-17,BLACKSTONE);
		p.box(13*s,74,-19,25*s,78,-18,POLISHED_BASALT);
		p.box(13*s,79,-19,25*s,80,-17,RED);
		p.box(13*s,81,-19,25*s,81,-16,CHISELED_NETHER_BRICKS);
		p.box(14*s,83,-19,24*s,95,-19,RED);
		p.box(14*s,97,-19,24*s,98,-18,RED);
		p.box(13*s,99,-19,25*s,99,-17,CHISELED_POLISHED_BLACKSTONE);
		p.box(13*s,108,-28,25*s,109,-19,RED);
		p.box(13*s,110,-28,25*s,110,-19,POLISHED_BLACKSTONE);
		for (int i=0;i<3;i++) {
			int x=(15+4*i)*s;
			int top=i==1 ? 96 : 93;
			fanlight(p,x,84,-18,top,i==1);
			p.box(x,102,-20,x,106,-20,SHROOMLIGHT);
			p.box(x,102,-19,x,106,-19,STAINED_GLASS.red());
			p.put(x,101,-19,RIVET);
			p.put(x,107,-19,CHISELED_NETHER_BRICKS);
			p.box(x-1,111,-20,x+1,112,-19,BRICK);
			p.put(x,113,-19,RED_NETHER_BRICK_SLAB);
		}
		for (int i:new int[]{17,21,25}) {
			int x=i*s;
			p.box(x,57,-18,x,98,-16,POLISHED_BASALT);
			p.box(x,64,-15,x,76,-15,BLACKSTONE);
			p.stair(x,77,-15,NETHER_BRICK_STAIRS,NORTH);
			for (int y:new int[]{65,79,92,97}) p.put(x,y,-16,CHISELED_POLISHED_BLACKSTONE);
			p.put(x,80,-16,BRASS);
			p.box(x,99,-19,x,110,-18,POLISHED_BASALT);
			p.put(x,100,-17,BLACKSTONE_SLAB);
		}
	}

	private static void fanlight(KingdomLot p,int x,int y,int front,int top,boolean hot) {
		p.box(x-1,y-1,front-1,x+1,top,front-1,POLISHED_BLACKSTONE);
		p.box(x,y,front-1,x,top-1,front-1,hot ? OCHRE_FROGLIGHT : SHROOMLIGHT);
		p.box(x,y,front,x,top-1,front,STAINED_GLASS.orange());
		p.put(x,top,front,BRASS);
		p.put(x,y-1,front,CHISELED_NETHER_BRICKS);
		for (int s:SIDES) {
			p.box(x+s,y,front,x+s,top-2,front,BRICK);
			p.corbel(x+s,top-1,front,RED_NETHER_BRICK_STAIRS,s<0?EAST:WEST);
		}
		int tie=(top+y)/2;
		for (int s:SIDES) p.put(x+s,tie,front+1,RIVET);
		p.across(x,tie,front+1,IRON_BARS);
	}

	private static void chimney(KingdomLot p,int side) {
		int cap=side<0 ? 126 : 114;
		// One-piece foot, recessed firebox, then a much narrower chimney shaft.
		for (int x=-7;x<=7;x++) {
			int d=Math.abs(x),v=Math.min(7,10-d);
			p.box(x,57,-v,x,69,v,BLACKSTONE);
			p.box(x,70,-v,x,72,v,RED);
			p.box(x,73,1-v,x,81,v-1,POLISHED_BASALT);
			p.box(x,82,-v,x,83,v,POLISHED_BLACKSTONE_BRICKS);
			p.box(x,84,1-v,x,100,v-1,BRICK);
			p.box(x,101,-v,x,102,v,RED);
			if (d<=6) p.box(x,103,1-v,x,cap-2,v-1,BRICK);
			if (d<=5) p.box(x,cap-1,1-v,x,cap,v-1,RED);
		}
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-3,60,7,3,68,7,POLISHED_BASALT);
			f.box(-2,60,7,2,65,7,BRICK);
			f.box(-1,60,7,1,64,7,SHROOMLIGHT);
			f.box(-1,60,8,1,64,8,STAINED_GLASS.red());
			for (int s:SIDES) {
				f.box(3*s,58,7,3*s,70,8,BASALT);
				f.put(3*s,71,8,BRASS);
				f.box(3*s,72,6,3*s,82,7,POLISHED_BASALT);
				f.box(3*s,84,6,3*s,100,7,RED);
				f.box(3*s,103,6,3*s,cap-1,7,POLISHED_BASALT);
				f.put(3*s,101,7,RIVET);
				f.put(3*s,82,7,CHISELED_NETHER_BRICKS);
				f.box(4*s,74,4,5*s,80,5,BRICK);
				f.box(4*s,87,4,5*s,98,5,POLISHED_BASALT);
				f.box(4*s,104,4,5*s,cap-3,5,RED);
				f.put(3*s,cap,7,POLISHED_BLACKSTONE_SLAB);
			}
			fanlight(f,0,86,7,99,false);
			for (int d=-2;d<=2;d+=2) {
				int top=cap-(d==0?2:5);
				f.box(d,105,6,d,top,6,SHROOMLIGHT);
				f.box(d,105,7,d,top,7,STAINED_GLASS.orange());
				f.put(d,104,7,CHISELED_NETHER_BRICKS);
				f.put(d,top+1,7,RED_NETHER_BRICK_SLAB);
			}
			f.box(-3,cap-1,7,3,cap-1,7,POLISHED_BLACKSTONE);
		}
		if (side<0) spire(p,cap);
		else breach(p,cap);
	}

	private static void spire(KingdomLot p,int base) {
		for (int u=-5;u<=5;u++) {
			int d=Math.abs(u),v=Math.min(5,7-d);
			p.box(u,base+1,-v,u,base+2,v,POLISHED_BLACKSTONE_BRICKS);
			p.box(u,base+2,-v,u,base+2,v,DEEPSLATE_TILES);
			if (d>3) continue;
			p.box(u,base+3,-4,u,base+4,4,RED);
			p.box(u,base+5,-3,u,base+6,3,NETHER_BRICKS);
		}
		for (int s:SIDES) {
			p.box(s*4,base+3,0,s*4,base+5,0,POLISHED_BASALT);
			p.put(s*4,base+6,0,CHISELED_POLISHED_BLACKSTONE);
			p.box(0,base+3,s*4,0,base+5,s*4,POLISHED_BASALT);
			p.put(0,base+6,s*4,CHISELED_POLISHED_BLACKSTONE);
		}
		p.box(-2,base+7,-2,2,base+7,2,BRASS);
		p.box(-1,base+8,-1,1,base+11,1,BRICK);
		p.box(0,base+9,1,0,base+10,1,SHROOMLIGHT);
		p.box(0,base+12,0,0,base+15,0,POLISHED_BASALT);
		p.put(0,base+16,0,RIVET);
	}

	private static void breach(KingdomLot p,int base) {
		p.box(-4,base+1,-4,4,base+1,4,BLACKSTONE);
		p.box(-2,base+1,-2,2,base+1,2,SHROOMLIGHT);
		p.box(-2,base+2,-2,2,base+2,2,STAINED_GLASS.orange());
		int[] rim={4,3,2,2,1,1,2,5,6};
		for (int x=-4;x<=4;x++) {
			int height=base+rim[x+4];
			p.box(x,base+1,4,x,height,4,x%3==0 ? RED : BRICK);
			p.put(x,height+1,4,CRACKED_NETHER_BRICKS);
			p.box(x,base+1,-4,x,base+7,-4,BRICK);
			p.put(x,base+8,-4,RED_NETHER_BRICK_SLAB);
		}
		for (int s:SIDES) {
			p.box(s*4,base+1,-3,s*4,base+5,3,BRICK);
			p.box(s*4,base+6,-3,s*4,base+7,0,RED);
			p.box(s*3,base+5,-3,s*3,base+10,-3,POLISHED_BASALT);
			p.put(s*3,base+11,-3,CHISELED_POLISHED_BLACKSTONE);
		}
	}
}
