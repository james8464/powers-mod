package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Grain from the locks went up the mill stair and over the river to the bonded stores. */
final class TideMarket {
	private static final Block OAK = DARK_OAK_WOOD;
	private static final Block COPPER = CUT_COPPER.waxed().weathered();
	private static final Block BRASS = CUT_COPPER.waxed().exposed();
	private static final Block EAVE = DARK_PRISMARINE;
	private static final Block CREAM = STRIPPED_BIRCH_WOOD;
	private static final int[] SIDES = {-1,1};
	private static final int MILL_X = 59;
	private static final int MILL_Z = 98;

	private TideMarket() {}

	static void paint(RuinCanvas c) {
		if (!c.near(-84,19,95,125)) return;
		if (c.near(36,75,82,120)) mill(c);
		if (c.near(22,98,96,123)) wheel(c);
		if (c.near(-81,50,-29,100)) {
			shed(c,-65,54,94,12,21,BRICKS);
			shed(c,-40,57,91,9,21,CALCITE);
		}
		if (c.near(12,20,46,73)) shed(c,29,24,67,14,13,CUT_SANDSTONE);
		if (c.near(-44,62,48,100)) bridge(c);
	}

	private static void mill(RuinCanvas c) {
		for (int x=c.west;x<=c.east;x++) for (int z=c.north;z<=c.south;z++) {
			int dx=x-MILL_X, dz=z-MILL_Z;
			int a=Math.abs(dx), b=Math.abs(dz);
			int r=Math.max(a,b)+(Math.min(a,b)*2+2)/5;
			if (r>20) continue;
			// Octagonal brick plinth, timber gallery and a curved copper cap.
			for (int h=1;h<=78;h++) {
				if (h==13 && r<=20) {
					c.put(x,h,z,r==20 ? OAK : SPRUCE_PLANKS);
					continue;
				}
				if (h==14 && r==20 && !(dx<0 && dz<=-7 && dz>=-17)) c.put(x,h,z,SPRUCE_SLAB);
				int w=h<=4 ? 17 : h<=12 ? 16 : h<=50 ? 15-(h-12)/7 : h<=56 ? 11 :
						h<=65 ? 12 : h<=68 ? 14 : 14-(h-68)*(h-68)/7;
				if (r>w || r<w-1) continue;
				boolean opening=dx<0 && b<=2 && (h<=6 || h>=14 && h<20);
				if (opening) continue;
				boolean beam=Math.abs(a-b)<2 || Math.min(a,b)==4;
				Block block;
				if (h>=66) block=h==66 ? BRASS : beam ? EAVE : COPPER;
				else if (h>=57) block=beam || h==57 ? OAK : h<61 ? SPRUCE_PLANKS : STAINED_GLASS.yellow();
				else if (h<=13) block=h<=3 ? TUFF_BRICKS : h==12 ? POLISHED_TUFF : BRICKS;
				else if (h%10==0 || beam) block=OAK;
				else if (Math.min(a,b)<2 && h%10>=4 && h%10<=7)
					block=r==w ? STAINED_GLASS.yellow() : OCHRE_FROGLIGHT;
				else block=h<28 ? STRIPPED_OAK_WOOD : h<48 ? BIRCH_PLANKS : CALCITE;
				c.put(x,h,z,block);
			}
			if (r<=14) c.put(x,1,z,SPRUCE_PLANKS);
			if (r<=10) c.put(x,56,z,OAK);
		}
		for (int s:SIDES) {
			for (int t:SIDES) {
				c.line(MILL_X+s*11,4,MILL_Z+t*11,MILL_X+s*14,12,MILL_Z+t*14,OAK);
				c.line(MILL_X+s*15,7,MILL_Z+t*5,MILL_X+s*18,12,MILL_Z+t*5,OAK);
			}
			c.box(MILL_X+s*5,2,MILL_Z-8,MILL_X+s*7,5,MILL_Z-3,HAY_BLOCK);
			c.box(MILL_X+s*5,2,MILL_Z-5,MILL_X+s*7,5,MILL_Z-5,STRIPPED_SPRUCE_WOOD);
		}
		c.box(MILL_X-1,77,MILL_Z-1,MILL_X+1,79,MILL_Z+1,BRASS);
		c.box(MILL_X,80,MILL_Z,MILL_X,85,MILL_Z,DARK_OAK_FENCE);
		c.box(MILL_X+1,82,MILL_Z,MILL_X+8,85,MILL_Z,WOOL.cyan());
		c.box(MILL_X+9,82,MILL_Z,MILL_X+10,85,MILL_Z,WOOL.white());
	}

	private static void wheel(RuinCanvas c) {
		// A 5:12 pitch gives the mill sails their broken diagonal. A corner is missing on the low sail.
		int hub=59, face=MILL_Z+18;
		c.box(MILL_X-2,hub-2,MILL_Z,MILL_X+2,hub+2,face+2,OAK);
		int dx=12, dy=5;
		for (int turn=0;turn<4;turn++) {
			for (int d=3;d<=34;d++) {
				int x=MILL_X+Math.round(d*dx/13f), y=hub+Math.round(d*dy/13f);
				c.box(x-1,y-1,face-1,x+1,y+1,face,OAK);
			}
			int swap=dx;
			dx=-dy;
			dy=swap;
		}
		// Sample the sail plane on the voxel grid to keep the angled cloth continuous.
		for (int x=Math.max(c.west,MILL_X-36); x<=Math.min(c.east,MILL_X+36); x++) {
			for (int y=hub-36;y<=hub+36;y++) {
				int u=(x-MILL_X)*12+(y-hub)*5, v=(y-hub)*12-(x-MILL_X)*5;
				for (int turn=0;turn<=3;turn++) {
					if (u>13*10 && u<=13*33 && v>=0 && v<=13*8) {
						int d=(u-1)/13, b=v/13;
						if (!(turn==3 && d>24+b && b<7)) {
							boolean hem=b==7 || d==10 || d==32;
							Block material=b==0 || b==8 ? OAK : hem ? WOOL.cyan() : WOOL.white();
							c.put(x,y,face+1,material);
							if ((d-10)%6==0) c.put(x,y,face+2,STRIPPED_SPRUCE_WOOD);
						}
					}
					int swap=u;
					u=v;
					v=-swap;
				}
			}
		}
		c.box(MILL_X-3,hub-3,face+2,MILL_X+3,hub+3,face+3,BRASS);
		c.box(MILL_X-2,hub-2,face+4,MILL_X+2,hub+2,face+4,OAK);
		c.put(MILL_X,hub,face+5,SEA_LANTERN);
	}

	private static void shed(RuinCanvas c,int x,int back,int front,int width,int height,Block wall) {
		if (!c.near(x-width-3,back-3,x+width+3,front+6)) return;
		c.box(x-width,0,back,x+width,0,front,SPRUCE_PLANKS);
		for (int i=-width-2;i<=width+2;i++) {
			int a=Math.abs(i), u=x+i;
			int top=height+width+1-a;
			if (a<=width) {
				for (int z : new int[]{back,front}) {
					if (a<=3) {
						c.box(u,8,z,u,top,z,OAK);
						c.box(u,10,z,u,top-2,z,STRIPPED_SPRUCE_WOOD);
						if (a<2) c.box(u,12,z,u,top-4,z,STAINED_GLASS.cyan());
					} else {
						c.box(u,1,z,u,top,z,a%4==0 ? OAK : wall);
						c.put(u,2,z,TUFF_BRICKS);
						if (a%4==2) c.box(u,4,z,u,9,z,STAINED_GLASS.lightBlue());
					}
				}
			}
			for (int z=back-2;z<=front+2;z++) {
				boolean rim=z<=back-1 || z>=front+1 || a>width;
				boolean rib=(z-back)%7==0;
				c.box(u,top-1,z,u,top,z,rim || rib ? EAVE : a<3 ? STAINED_GLASS.cyan() : COPPER);
				if (rib) c.put(u,top-2,z,OAK);
			}
		}
		for (int s:SIDES) {
			int u=x+s*width;
			for (int z=back;z<=front;z++) {
				boolean post=(z-back)%7==0 || z==front;
				c.box(u,1,z,u,height,z,post ? OAK : wall);
				if (post) {
					c.box(u-1,1,z-1,u+1,2,z+1,TUFF_BRICKS);
					c.line(u,height-7,z,x+s*(width-7),height,z,OAK);
				} else if ((z-back)%7>=2 && (z-back)%7<=5) {
					c.box(u,5,z,u,9,z,STAINED_GLASS.lightBlue());
					c.put(u,4,z,SPRUCE_PLANKS);
					c.put(u+s,4,z,DARK_OAK_SLAB);
				}
				if (z>back && z<front-1 && z%11<7) {
					int depth=width-4;
					c.box(x+s*depth,1,z,x+s*(depth+2),2+z%3,z,z%5==0 ? OAK : s<0 ? BOOKSHELF : HAY_BLOCK);
				}
			}
		}
		for (int z=back;z<=front;z+=7) {
			c.box(x-width,height,z,x+width,height,z,OAK);
			c.box(x,height-5,z,x,height,z,IRON_CHAIN);
			c.box(x-1,height-6,z-1,x+1,height-6,z+1,OCHRE_FROGLIGHT);
		}
		c.box(x,height+1,front,x,height+2,front+5,OAK);
		c.box(x,6,front+5,x,height,front+5,IRON_CHAIN);
		c.box(x-1,3,front+4,x+1,5,front+6,STRIPPED_OAK_WOOD);
		c.box(x,3,front+4,x,5,front+6,BRASS);
	}

	private static void bridge(RuinCanvas c) {
		int z=81,h=13;
		for (int x=-41;x<=46;x++) {
			int span=Math.abs(x);
			int d=Math.min(Math.abs(span-14),Math.abs(span-30));
			int arch=span<13?10-span*span/23:Math.min(9,d+5);
			c.box(x,arch,z-4,x,h-1,z+4,STRIPPED_SPRUCE_WOOD);
			c.box(x,h,z-4,x,h,z+4,SPRUCE_PLANKS);
			for (int side:SIDES) {
				int v=z+side*4;
				if (d<=1) {
					c.box(x,0,v,x,h+1,v,OAK);
					c.put(x,h+2,v,SEA_LANTERN);
				}
				c.put(x,arch,v,EAVE);
				if (span<=12 || d>1) c.put(x,h+1,v,DARK_OAK_SLAB);
			}
		}
		// Cantilever past the octagonal corner. The parapet opens onto the mill balcony.
		c.box(40,12,85,45,13,96,SPRUCE_PLANKS);
		c.box(41,14,85,44,15,86,AIR);
		c.box(40,14,86,40,14,95,DARK_OAK_SLAB);
		c.line(45,6,90,40,12,90,OAK);
		c.box(40,1,89,40,13,89,OAK);
		c.put(40,14,89,OAK);
		c.put(40,15,89,LANTERN);
		// The stairs rise from opposite banks, landing through breaks in the parapet.
		for (int s:SIDES) {
			int first=s<0 ? -25 : 24;
			for (int n=0;n<13;n++) {
				int v=z+s*(17-n);
				if (n>0) c.box(first,1,v,first+3,n,v,STRIPPED_SPRUCE_WOOD);
				for (int u=0;u<=3;u++) c.state(first+u,n+1,v,
						SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
								s<0 ? Direction.SOUTH : Direction.NORTH));
				c.put(first-1,n+1,v,OAK);
				c.put(first+4,n+1,v,OAK);
				if (n%4==0) {
					c.box(first-1,1,v,first-1,n+2,v,OAK);
					c.box(first+4,1,v,first+4,n+2,v,OAK);
					c.put(first-1,n+3,v,LANTERN);
					c.put(first+4,n+3,v,LANTERN);
				}
			}
			c.box(first,14,z+s*4,first+3,14,z+s*4,AIR);
		}
		c.box(-34,14,79,-30,18,83,AIR);
		c.box(-41,14,77,-41,15,85,DARK_OAK_FENCE);
		c.box(-32,19,78,-30,19,84,OAK);
		c.box(-40,14,78,-37,15,79,HAY_BLOCK);
		c.box(-39,14,78,-39,15,79,STRIPPED_SPRUCE_WOOD);
	}
}
