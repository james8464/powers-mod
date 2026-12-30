package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CAMPFIRE;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;

/** The salt works once condensed water for the shelter. Trace the copper back to the western stacks. */
final class BeaconWorks {
	private static final Block SHEET=CUT_COPPER.waxed().weathered(), PIPE=CUT_COPPER.waxed().exposed();
	private static final Block HULL=POLISHED_DEEPSLATE, RIM=POLISHED_ANDESITE, VENT=DEEPSLATE_TILES;
	private static final int[] BOTH={-1,1};

	private BeaconWorks() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		if (c.near(-55,-53,-5,-19)) {
			inlet(p.at(-23,-39,2));
			still(p.at(-44,-37,2),31);
			still(p.at(-39,-31,2),41);
			p.box(-48,16,-37,-44,17,-34,HULL);
			p.box(-41,19,-36,-35,20,-35,PIPE);
			p.box(-36,19,-35,-35,20,-30,PIPE);
		}
		if (c.near(-45,21,20,52)) {
			inlet(p.at(-11,39,0));
			p.box(-37,13,26,-35,17,41,VENT);
			p.box(-36,14,41,-23,15,42,SHEET);
			p.box(-24,13,38,-23,16,41,SHEET);
			for (int z:new int[]{27,32,37}) {
				p.box(-38,17,z,-34,17,z+2,POLISHED_TUFF);
				p.box(-37,18,z,-35,18,z+2,RIM);
				p.box(-36,18,z,-36,18,z+2,BLACKSTONE);
			}
		}
		if (c.near(-42,-36,32,33)) roof(c,p);
		for (int t=0;t<4;t++) side(p.at(0,0,t),t%2==0?30:34);
	}

	// A circular ventilator is visible above the eaves from the pier. Exposed
	// collectors step in from both sides like the mouth of a pair of bellows.
	private static void inlet(KingdomLot p) {
		for (int u=-8;u<=8;u++) {
			int r=Math.abs(u);
			int rise=r<=3?20:r<=6?19:17;
			p.box(u,13,0,u,rise,4,HULL);
			p.box(u,12,5,u,12,9,STONE_BRICKS);
			p.box(u,rise+1,0,u,rise+1,4,SHEET);
			p.stair(u,rise+1,5,CUT_COPPER_STAIRS.waxed().weathered(),NORTH);
			for (int y=3;y<=17;y++) {
				int a=Math.abs(y-10);
				int ring=Math.max(Math.max(r,a),r+a-3);
				if (ring>7) continue;
				if (ring==7) {
					p.box(u,12+y,1,u,12+y,4,RIM);
					p.put(u,12+y,5,SHEET);
				} else if (ring>=5) {
					p.box(u,12+y,1,u,12+y,5,HULL);
					p.put(u,12+y,6,ring==6?PIPE:CHISELED_TUFF_BRICKS);
				} else {
					p.box(u,12+y,1,u,12+y,4,VENT);
					boolean vane=Math.abs(u)<=1 || a<=1 || a==r;
					p.put(u,12+y,5,vane?SHEET:STAINED_GLASS.gray());
					if (r+a<3) p.put(u,12+y,6,r+a==0?OCHRE_FROGLIGHT:PIPE);
					else if (!vane) p.put(u,12+y,4,STAINED_GLASS.black());
				}
			}
			for (int y=13;y<=15;y++) p.put(u,y,5,POLISHED_TUFF);
		}
		for (int s:BOTH) {
			for (int y=1;y<=19;y++) {
				int v=11-Math.max(0,y-9)/2;
				p.box(s*8,y,v-2,s*10,y,v,VENT);
				p.box(s*9,y,v,s*9,y,v+1,y%6==0?HULL:SHEET);
				if (y==9 || y==15) p.put(s*9,y,v+2,CHISELED_TUFF_BRICKS);
			}
			p.box(10*s,14,2,16*s,15,3,PIPE);
			p.box(15*s,14,0,16*s,15,2,PIPE);
		}
	}

	private static void still(KingdomLot p,int top) {
		for (int y=12;y<=top;y++) {
			int radius=y<=16 || y>=top-2?3:2;
			for (int a=-radius;a<=radius;a++) for (int b=-radius;b<=radius;b++) {
				int i=Math.abs(a),j=Math.abs(b);
				if (i+j>radius*2-1) continue;
				Block metal=(y<18 || y>=top-2)?HULL:TUFF_BRICKS;
				if (i==0 || j==0) metal=DEEPSLATE_BRICKS;
				if (y==16 || y==top-4 || y==top-1) metal=SHEET;
				if (y==top && Math.max(i,j)<2) metal=BLACKSTONE;
				p.put(a,y,b,metal);
			}
		}
		p.put(0,top,0,CAMPFIRE);
		for (int x:BOTH) for (int z:BOTH) p.box(2*x,top+1,2*z,2*x,top+2,2*z,IRON_BARS);
		p.box(-2,top+3,-2,2,top+3,2,DEEPSLATE_TILE_SLAB);
	}

	private static void roof(KingdomCanvas c,KingdomLot p) {
		// Bridge from the third landing to the sighting gallery on the main roof.
		c.box(18,35,-37,27,36,-35,RIM);
		c.box(18,35,-35,20,36,-29,RIM);
		c.box(18,37,-30,20,37,-29,AIR);
		for (int x=18;x<=26;x++) p.across(x,37,-37,IRON_BARS);
		for (int x=21;x<=26;x++) p.across(x,37,-35,IRON_BARS);
		for (int v=-36;v<=-30;v++) p.at(17,0,3).across(-v,37,0,IRON_BARS);
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			for (int k=-21;k<=21;k++) {
				int v=22-Math.abs(k);
				face.put(k,37,v,BRICKS);
				face.put(k,37,v+1,k%7==0?PIPE:SHEET);
				face.put(k,38,v,k%7==0?POLISHED_TUFF:DEEPSLATE_TILE_SLAB);
				if (k%7==0) face.put(k,39,v,LANTERN);
			}
		}
		// Pitched glass lights over the central winch.
		for (int i=-15;i<=15;i++) for (int j=-15;j<=15;j++) {
			int a=Math.abs(i),b=Math.abs(j);
			if (a+b>15) continue;
			int y=37+(15-a-b)/3;
			boolean rib=a==0 || b==0 || a==b;
			c.put(i,y,j,rib?HULL:STAINED_GLASS.lightGray());
			if (a+b==0) c.box(i,y+1,j,i,y+3,j,IRON_BARS);
		}
	}

	private static void side(KingdomLot p,int depth) {
		if (!p.near(-30,18,30,depth+9)) return;
		p.box(-26,24,27,26,24,28,POLISHED_DEEPSLATE);
		for (int x=-25;x<=25;x++) if (x%9!=0) {
			p.across(x,25,26,IRON_BARS);
			p.across(x,25,29,IRON_BARS);
		}
		for (int x=-18;x<=18;x+=9) {
			p.box(x,12,27,x,24,28,POLISHED_TUFF);
			p.put(x,25,26,CHISELED_TUFF_BRICKS);
			p.put(x,25,29,CHISELED_TUFF_BRICKS);
			p.box(x,26,depth-1,x,34,depth,SHEET);
			for (int s:BOTH) {
				for (int j=1;j<=4;j++) {
					int y=29+j;
					p.box(x+s*j,y,depth-2,x+s*(j+1),y+1,depth-1,HULL);
					p.corbel(x+s*j,y-1,depth-2,DEEPSLATE_BRICK_STAIRS,s>0?WEST:EAST);
				}
				p.box(x+s*2,27,depth-1,x+s*2,32,depth-1,STAINED_GLASS.gray());
				p.box(x+s*2,28,depth,x+s*2,31,depth,OCHRE_FROGLIGHT);
			}
			p.box(x,33,depth-2,x,34,depth,HULL);
			for (int k=0;k<=5;k++) {
				p.box(x,33-k,depth-2-k,x,34-k,depth-1-k,DEEPSLATE_TILES);
				p.put(x,32-k,depth-2-k,RIM);
			}
		}
	}
}
