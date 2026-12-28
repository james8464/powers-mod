package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.RAW_GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** One municipal clock per city. The hour gate carries two projecting dials, a
 * leaded strike chamber, four small corner roofs and a vented bell lantern. */
final class HoursGate {
	private HoursGate() {}

	static void build(KingdomLot p) {
		var c=p.c;
		Block[] stone={AIR,c.base,SMOOTH_SANDSTONE,DEEPSLATE_BRICKS,c.trim,DARK_OAK_WOOD,
				CHISELED_STONE_BRICKS,c.wall,c.lamp,c.roof,GILDED_BLACKSTONE,GOLD_BLOCK};
		for(int u=-17;u<=17;u++) for(int v=-4;v<=4;v++) {
			if(!p.near(u,v,u,v)) continue;
			for(int y=0;y<39;y++) {
				int id=StoneAtlas.clock(u+17,y,v+4);
				if(id!=0) p.put(u,y+1,v,stone[id]);
			}
		}
		for(int n=0;n<4;n++) {
			var f=p.at(0,0,n);
			if(n%2==0) dial(f);
			lantern(f,n);
		}
		p.box(-2,38,-2,2,38,2,STRIPPED_DARK_OAK_WOOD);
		p.box(0,43,0,0,46,0,IRON_CHAIN);
		p.box(-1,41,-1,1,42,1,RAW_GOLD_BLOCK);
		p.box(-1,40,-1,1,40,1,GOLD_BLOCK);
		p.put(0,39,0,POLISHED_BLACKSTONE_WALL);
		cap(p);
		p.box(0,61,0,0,66,0,DARK_OAK_FENCE);
		p.put(0,67,0,GOLD_BLOCK);
		for(int i=1;i<=7;i++) {
			int y=i<4 ? 66 : 65;
			p.box(i,y-2,0,i,y,0,p.cloth());
			p.put(i,y-1,0,i==3 ? GOLD_BLOCK : WOOL.white());
		}
	}

	private static void dial(KingdomLot p) {
		var c=p.c;
		for(int a=-8;a<=8;a++) for(int b=-8;b<=8;b++) {
			int r=a*a+b*b;
			if(r>=46 && r<60) {
				p.put(a,25+b,5,r>=53 ? DARK_OAK_WOOD : CUT_COPPER.waxed().exposed());
				if(a*b==0) p.put(a,25+b,6,CHISELED_STONE_BRICKS);
			}
			if(r==34 || r==36) p.put(a,25+b,4,c.lamp);
			else if(r>=25 && r<43) p.put(a,25+b,4,DARK_OAK_WOOD);
			if(a>=0 && a<=3 && b==-a) {
				p.put(a,25+b,4,DARK_OAK_WOOD);
				p.put(-a,25+b,5,GOLD_BLOCK);
			}
		}
		p.box(0,25,5,0,29,5,GOLD_BLOCK);
		p.put(0,25,6,c.lamp);
		for (int s : new int[]{-1,1}) {
			for(int u=0;u<=8;u++) {
				int top=7+(int)Math.round(Math.sqrt(81-u*u));
				p.box(u*s,top-1,5,u*s,top,5,POLISHED_TUFF);
				p.put(u*s,top+1,5,STONE_BRICK_SLAB);
			}
			for(int u : new int[]{9,15}) {
				int x=u*s,h=u==9 ? 34 : 21;
				p.box(x-1,1,4,x+1,4,6,c.base);
				p.box(x-1,5,4,x+1,5,6,POLISHED_TUFF);
				p.box(x,6,5,x,h,5,STRIPPED_SPRUCE_WOOD);
				p.box(x,6,6,x,h-1,6,c.wall);
				p.box(x,8,6,x,h-3,6,c.accent);
				for(int y:new int[]{6,h-2,h}) {
					p.box(x-1,y,5,x+1,y,6,STRIPPED_DARK_OAK_WOOD);
					p.put(x,y,7,CHISELED_STONE_BRICKS);
				}
				p.put(x,4,7,STONE_BRICK_SLAB);
				p.hanging(x,5,7);
				for(int r=2;r>=0;r--) {
					int y=h+1+2*(2-r);
					p.box(x-r,y,5-r,x+r,y+1,5+r,c.roof);
					for(int a=-r;a<=r;a++) p.stair(x+a,y+1,5+r,p.tiles(),Direction.NORTH);
				}
				p.put(x,h+7,5,GOLD_BLOCK);
				p.put(x,h+8,5,END_ROD);
			}
			for(int a : new int[]{11,13}) {
				p.box(s*a,6,5,s*a,19,5,STRIPPED_DARK_OAK_WOOD);
				for(int y=7;y<=19;y+=4) p.put(s*12,y,5,c.trim);
			}
			p.box(12*s,6,5,12*s,18,5,c.glass);
			p.box(10*s,20,5,14*s,20,5,c.base);
			p.box(10*s,21,5,14*s,21,5,c.roof);
		}
	}

	private static void lantern(KingdomLot p,int n) {
		var c=p.c;
		// Both eaves project past the recessed timber chamber.
		for(int i=-7;i<=7;i++) {
			p.put(i,35,5,c.base);
			p.put(i,36,5,c.roof);
			if(Math.abs(i)<=5) p.stair(i,37,5,p.tiles(),Direction.NORTH);
		}
		p.box(-4,37,4,4,38,4,c.timber);
		for(int i=-3;i<=3;i++) p.across(i,39,4,DARK_OAK_FENCE);
		p.box(3,37,3,4,46,4,STRIPPED_DARK_OAK_WOOD);
		p.box(3,41,4,3,44,4,c.accent);
		p.box(-5,46,4,5,47,4,c.trim);
		p.corbel(-2,45,4,DARK_OAK_STAIRS,Direction.WEST);
		p.corbel(2,45,4,DARK_OAK_STAIRS,Direction.EAST);
		p.box(-1,45,4,1,45,4,c.timber);
		if(n%2==0) p.hanging(0,44,4);
	}

	// In section from eaves to finial. The ribs follow each change in the pitch.
	private static final int[][] ROOF={
			{6,6,5,5,4,4,3,3,2,2,2,1,1,1}, // steep hip
			{5,6,7,7,7,7,6,6,5,4,3,2,2,1}, // copper onion
			{7,6,5,4,4,4,4,4,4,6,5,4,3,2}, // twin lanterns
			{8,7,5,4,3,3,6,5,4,3,2,2,1,1}, // paired swept eaves
			{6,6,6,6,6,6,6,5,5,4,3,2,2,1}, // round cupola
			{6,5,5,4,4,3,3,3,3,2,2,2,1,1}, // needle
			{7,6,5,5,4,4,4,5,5,4,3,2,2,1}  // fluted crown
	};

	private static void cap(KingdomLot p) {
		var c=p.c;
		int[] profile=ROOF[c.index];
		for(int i=0;i<profile.length;i++) {
			int r=profile[i],y=47+i;
			int next=i==profile.length-1 ? 0 : profile[i+1];
			boolean gold=c.index==2 && (i==3 || i==8) || c.index==1 && i==1;
			int square=c.index==0 || c.index==3 || c.index==5 ? 0 : r>4 ? 2 : 1;
			for(int a=-r;a<=r;a++) for(int b=-r;b<=r;b++) {
				int l=Math.max(Math.abs(a),Math.abs(b)),s=Math.min(Math.abs(a),Math.abs(b));
				if(l+s>2*r-square) continue;
				boolean rib=s==0 || l+s==2*r-square;
				Block roof=rib ? c.index==1 || c.index==2 ? GOLD_BLOCK : c.base : c.roof;
				if(c.index==1 && !rib) roof=CUT_COPPER.waxed().weathered();
				if(c.index==6 && s==l) roof=c.trim;
				if(c.index==2 && i>=4 && i<=7) roof=l<r-1 ? c.lamp : rib ? GOLD_BLOCK : c.glass;
				if(c.index==3 && l==r && (i==0 || i==6) && s>r-3)
					p.put(a,y+1,b,c.trim);
				if(c.index==5 && i<8 && l==r && s==1) roof=c.glass;
				if(c.index==4 && i>0 && i<5 && !rib) roof=l==r ? c.glass : c.lamp;
				if((c.index==0 || c.index==3 || c.index==5) && l>next && !rib && l==r) {
					Direction face=Math.abs(a)>Math.abs(b) ? a>0 ? Direction.WEST : Direction.EAST
							: b>0 ? Direction.NORTH : Direction.SOUTH;
					p.stair(a,y,b,p.tiles(),face);
				} else p.put(a,y,b,gold ? GOLD_BLOCK : roof);
			}
		}
	}
}
