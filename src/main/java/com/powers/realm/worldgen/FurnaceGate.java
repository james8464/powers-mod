package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The twenty successive reveals bring the vault down to the scale of a
 * person. Only the innermost door opens. Brass marks the line of each joint. */
final class FurnaceGate {
	private static final int[] SIDES={-1,1};
	private static final Block RED=RED_NETHER_BRICKS,BRICK=NETHER_BRICKS;
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block RIVET=CHISELED_COPPER.waxed().exposed();

	private FurnaceGate() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-14,-30,14,-10)) vault(c);
		if (c.near(-15,-22,15,-4)) {
			for (int s:SIDES) {
				pylon(p,s);
				splayedFoot(p,s);
			}
			brow(p);
			insignia(p);
		}
		if (c.near(-5,-30,5,-21)) door(p);
	}

	private static void vault(KingdomCanvas c) {
		for (int z=Math.max(-29,c.minZ);z<=Math.min(-10,c.minZ+15);z++) {
			int i=z+29;
			int w=1+(i+1)*8/20;
			int foot=FurnaceCauseway.deck(z);
			boolean hot=i==2 || i==7 || i==12 || i==17;
			Block face=hot ? OCHRE_FROGLIGHT : i%5==3 ? SMOOTH_SANDSTONE : i%5==1 ? RED : BRICK;
			for (int x=-14;x<=14;x++) {
				int a=Math.abs(x),head=87+i-a;
				int top=128-Math.min(15,a*5/4)-Math.max(0,Math.abs(z+21)-8);
				if (z< -20 || a>=5) {
					c.box(x,57,z,x,foot-2,z,BLACKSTONE);
					c.put(x,foot-1,z,RED);
					c.put(x,foot,z,a==w ? POLISHED_BLACKSTONE : a==2 ? RED : BRICK);
				}
				int low=a<=w ? head+1 : foot+1;
				if (a<=w) c.box(x,foot+1,z,x,head,z,AIR);
				c.box(x,low,z,x,top-1,z,BRICK);
				c.put(x,top,z,DEEPSLATE_TILES);
				if (a<=w) c.put(x,low,z,hot && a%4==2 ? CUT_SANDSTONE : face);
				if (a==w+1) {
					c.box(x,low,z,x,head+1,z,face);
					c.put(x,foot+1,z,CHISELED_NETHER_BRICKS);
					c.put(x,foot+2,z,hot ? BRASS : RED);
					c.put(x,head,z,RIVET);
				}
				if (a<=w && i%5==3) c.put(x,head+1,z,a==0 ? CHISELED_QUARTZ_BLOCK : SMOOTH_SANDSTONE);
			}
		}
	}

	private static void brow(KingdomLot p) {
		for (int x=-10;x<=10;x++) {
			int a=Math.abs(x),head=107-a;
			p.box(x,head,-10,x,head+4,-9,RED);
			p.put(x,head,-9,a%4==0 ? CHISELED_SANDSTONE : CUT_SANDSTONE);
			p.put(x,head+1,-9,OCHRE_FROGLIGHT);
			p.put(x,head+1,-8,STAINED_GLASS.yellow());
			p.put(x,head+2,-8,a%4==0 ? BRASS : POLISHED_BLACKSTONE);
			p.put(x,head+3,-8,BRICK);
			p.put(x,head+4,-8,RED);
			if (x!=0) p.stair(x,head+5,-8,RED_NETHER_BRICK_STAIRS,x<0 ? EAST : WEST);
			if (a>6) p.box(x,head+5,-10,x,116,-9,POLISHED_BASALT);
		}
		p.box(-1,107,-8,1,110,-7,RED);
		p.put(0,107,-7,RIVET);
		p.put(0,108,-7,SHROOMLIGHT);
		p.put(0,109,-7,GILDED_BLACKSTONE);
		p.put(0,110,-7,BRASS);
	}

	// The old seal shows a pour from a crucible into a two-piece mould.
	// The raised gold rim casts a shadow over the hot white runnel under amber glass.
	private static final String[] SEAL={
			"       o       ",
			"      rwr      ",
			"   r  rwrr r   ",
			"   orrwwrro    ",
			"    orwwro     ",
			"     owoo      ",
			"      ww       ",
			"       h       ",
			"   b   h   b   ",
			"  bob  w  bob  ",
			"   bor w rob   ",
			"    borhrob    ",
			"     bohob     ",
			"      bob      ",
			"       b       "
	};

	private static void insignia(KingdomLot p) {
		for (int row=0;row<SEAL.length;row++) {
			int y=125-row;
			for (int i=0;i<15;i++) {
				int x=i-7;
				int d=Math.abs(x)+Math.abs(y-118);
				if (d>8) continue;
				p.put(x,y,-10,BLACKSTONE);
				if (d==8) p.put(x,y,-9,CHISELED_POLISHED_BLACKSTONE);
				char k=SEAL[row].charAt(i);
				if (k==' ') continue;
				if (k=='w' || k=='h') {
					p.put(x,y,-9,k=='w'?OCHRE_FROGLIGHT:SHROOMLIGHT);
					p.put(x,y,-8,k=='w'?STAINED_GLASS.yellow():STAINED_GLASS.orange());
				} else {
					Block b=k=='b' ? CHISELED_POLISHED_BLACKSTONE : k=='o' ? BRASS : RED;
					p.box(x,y,-9,x,y,k=='o'?-7:-8,b);
				}
			}
		}
		for (int x=-7;x<=7;x++) {
			int y=128-Math.abs(x);
			p.box(x,y-2,-17,x,y-1,-9,RED);
			p.box(x,y,-17,x,y,-9,POLISHED_BLACKSTONE);
			p.put(x,y-1,-8,x==0 ? RIVET : BRICK);
			if (x!=0) p.stair(x,y+1,-9,POLISHED_BLACKSTONE_STAIRS,x<0 ? EAST : WEST);
		}
		p.box(0,129,-13,0,131,-12,POLISHED_BASALT);
		p.put(0,132,-12,RIVET);
	}

	private static void pylon(KingdomLot p,int s) {
		int x=12*s;
		p.box(10*s,57,-16,14*s,116,-10,BRICK);
		p.box(10*s,70,-10,14*s,104,-8,RED);
		p.box(x,72,-8,13*s,104,-7,POLISHED_BASALT);
		p.box(10*s,82,-9,10*s,97,-8,CUT_SANDSTONE);
		p.box(10*s,84,-8,10*s,95,-8,OCHRE_FROGLIGHT);
		p.box(10*s,84,-7,10*s,95,-7,STAINED_GLASS.yellow());
		p.box(11*s,84,-7,11*s,94,-7,BRICK);
		p.box(x,85,-7,x,98,-7,POLISHED_BLACKSTONE);
		p.box(x,87,-7,x,96,-7,SHROOMLIGHT);
		p.box(x,87,-6,x,96,-6,STAINED_GLASS.red());
		for (int y:new int[]{86,91,97}) p.put(x,y,-6,BRASS);
		p.box(x,98,-6,x,100,-6,CHISELED_NETHER_BRICKS);
		p.box(10*s,102,-9,14*s,103,-7,CHISELED_POLISHED_BLACKSTONE);
		p.box(11*s,104,-10,13*s,110,-8,POLISHED_BASALT);
		p.box(11*s,111,-10,13*s,120,-8,BRICK);
		p.box(x,105,-8,x,117,-8,SHROOMLIGHT);
		p.box(x,105,-7,x,117,-7,STAINED_GLASS.orange());
		p.put(x,118,-7,RIVET);
		p.box(10*s,119,-17,14*s,121,-9,RED);
		p.box(11*s,122,-16,13*s,124,-10,POLISHED_BASALT);
		p.box(x,125,-14,x,130,-12,BRICK);
		p.put(x,131,-13,CHISELED_POLISHED_BLACKSTONE);
		p.put(x,132,-13,BRASS);
		for (int d:SIDES) {
			p.box(x+d*2,105,-11,x+d*2,118,-9,RED);
			p.box(x+d,108,-8,x+d,113,-8,POLISHED_BLACKSTONE);
		}
	}

	private static void splayedFoot(KingdomLot p,int s) {
		for (int x=6;x<=15;x++) {
			int turn=Math.abs(x-11),u=x*s,front=-5-Math.max(0,turn-2);
			p.box(u,57,-13,u,64,front,BLACKSTONE);
			p.box(u,65,-13,u,67,front,RED);
			p.box(u,68,-13,u,79,front-1,POLISHED_BASALT);
			p.box(u,80,-13,u,82,front,BRICK);
			p.put(u,81,front,CHISELED_NETHER_BRICKS);
			if (x==7 || x==14) {
				p.box(u,59,front,u,72,front,BRICK);
				p.put(u,70,front,BRASS);
			}
			if (x>=9 && x<=13) {
				int top=87-turn;
				p.box(u,83,-9,u,top,front-1,RED);
				p.stair(u,top+1,front-1,NETHER_BRICK_STAIRS,NORTH);
				p.put(u,top,front,turn==0 ? RIVET : RED_NETHER_BRICKS);
			}
		}
	}

	private static void door(KingdomLot p) {
		// Three small lamps survive on the far side of the brilliant opening.
		for (int s:SIDES) {
			p.box(s,83,-30,s,85,-30,POLISHED_BASALT);
			p.put(s,83,-30,CHISELED_POLISHED_BLACKSTONE);
			p.box(2*s,83,-29,2*s,86,-29,RED);
			p.put(2*s,84,-28,BRASS);
			p.put(2*s,85,-28,LANTERN);
			p.put(2*s,82,-27,CHISELED_NETHER_BRICKS);
			p.put(s,82,-25,RED);
		}
		p.put(0,85,-30,RIVET);
		p.put(0,86,-30,OCHRE_FROGLIGHT);
		p.put(0,86,-29,STAINED_GLASS.yellow());
		p.put(0,82,-29,CHISELED_POLISHED_BLACKSTONE);
		p.put(0,82,-28,RED);
		WardenHouse.door(p.c,0,83,-30,DARK_OAK_DOOR,NORTH,DoorHingeSide.LEFT);
	}
}
