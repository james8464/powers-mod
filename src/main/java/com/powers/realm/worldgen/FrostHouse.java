package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SNOW;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** Long, low snow roofs, one lantern above the pass and an open prow over the sea. */
final class FrostHouse {
	private static final int[] SIDES={-1,1};
	private static final Block BEAM=STRIPPED_DARK_OAK_WOOD, LOG=SPRUCE_WOOD, POST=STRIPPED_SPRUCE_WOOD;
	private static final Block GLASS=STAINED_GLASS.lightGray(), CREAM=SMOOTH_QUARTZ, SNOWCAP=SMOOTH_QUARTZ_SLAB;
	private static final Block BOARD=DARK_OAK_PLANKS, PINE=SPRUCE_PLANKS, RAIL=PALE_OAK_FENCE;
	private static final Block TILE=DEEPSLATE_TILES, EAVE=DEEPSLATE_TILE_SLAB, FLASH=CUT_COPPER.waxed().weathered();

	private FrostHouse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-24,-24,21,31)) return;
		var p=new KingdomLot(c,0,0,0);
		jetties(c,p);
		if (c.near(-24,-22,21,14)) {
			// The two side roofs do not share a ridge. The high core rises above both.
			roof(c,-12,-6,9,10,6,5);
			roof(c,11,-4,8,9,6,4);
			roof(c,0,-13,7,8,7,5);
			roof(c,0,-1,10,12,9,6);
			screen(c,p.at(-18,-6,1),7);
			screen(c,p.at(16,-4,3),6);
			screen(c,p.at(-12,-13,2),6);
			screen(c,p.at(11,-10,2),5);
			screen(c,p.at(-12,1,0),6);
			screen(c,p.at(11,2,0),5);
			north(c,p);
			south(c,p);
			FrostRooms.paint(c,p);
		}
		if (c.near(-11,7,11,19)) balcony(c,p);
		if (c.near(10,1,17,22)) FrostTarn.ladder(c,p);
	}

	// A chamfered deck. The far ends of each floor are visibly carried by a pair
	// of oak braces which die into the glacier below the window sills.
	private static void jetties(KingdomCanvas c,KingdomLot p) {
		for (int u=Math.max(-19,c.minX);u<=Math.min(17,c.minX+15);u++)
			for (int v=Math.max(-22,c.minZ);v<=Math.min(11,c.minZ+15);v++) {
				int a=Math.abs(u);
				boolean core=a<=9 && v>=-17 && v<=10 && a+v<=16;
				boolean fore=a<=6 && v<-11 && a-v<=27;
				boolean west=u<=-6 && v>=-14 && v<=2;
				boolean east=u>=6 && v>=-11 && v<=3;
				if (!core && !fore && !west && !east) continue;
				if (u>=9 && u<=11 && v>=-6 && v<=1) continue;
				c.put(u,-1,v,BEAM);
				c.put(u,0,v,core && a<7 || v<-17 ? BOARD:PINE);
			}
		for (int x:new int[]{-16,-11,-5,5,11,15}) {
			int end=x< -6?-14:x>6?-11:-22;
			c.box(x,-2,end,x,-1,-8,LOG);
			for (int i=0;i<9;i++) {
				c.box(x,-2-i,end+i,x,-2-i,end+i+1,BEAM);
				p.corbel(x,-3-i,end+i,DARK_OAK_STAIRS,SOUTH);
				if (Math.abs(x)>6) {
					int s=x>0?-1:1;
					c.box(x+s*i,-3-i,end+1,x+s*i,-3-i,end+4,LOG);
				}
			}
		}
		for (int side:SIDES) {
			int edge=side<0?-19:17;
			for (int z:new int[]{-10,-5,1}) {
				c.box(side>0 && z>=-6?12:11*side,-2,z,edge,-1,z,BEAM);
				for (int i=0;i<8;i++) {
					int x=edge-side*i;
					if (side>0 && z>=-6 && x<=12) break;
					c.box(x,-i-2,z,x-side,-i-2,z,LOG);
					p.corbel(x,-i-3,z,DARK_OAK_STAIRS,side>0?WEST:EAST);
				}
			}
			for (int n=0;n<3;n++) c.box(side*(6+n),-4+n,7-n,side*(6+n),-4+n,9-n,LOG);
		}
	}

	private static void roof(KingdomCanvas c,int x,int z,int w,int d,int h,int lift) {
		if (!c.near(x-w-1,z-d-1,x+w+1,z+d+1)) return;
		for (int u=Math.max(x-w-1,c.minX);u<=Math.min(c.minX+15,x+w+1);u++)
			for (int v=Math.max(z-d-1,c.minZ);v<=Math.min(c.minZ+15,z+d+1);v++) {
				int a=Math.abs(u-x), b=Math.abs(v-z);
				int in=Math.min(Math.min(w-a,d-b),(w+d-a-b-2)/2);
				if (in< -1 || a+b>w+d) continue;
				int rise=Math.min(lift,Math.max(0,in));
				int y=h+rise/2;
				if (in== -1) {
					c.put(u,h,v,SNOWCAP);
					continue;
				}
				if (rise>0) c.box(u,h,v,u,y,v,in<2?BEAM:PINE);
				c.put(u,y-1,v,in<2?TILE:CREAM);
				c.put(u,y,v,(rise&1)==0?CREAM:SNOW_BLOCK);
				if ((rise&1)==1 && in<lift || in>=lift && hash(u,v)%11<3)
					c.put(u,y+1,v,(rise&1)==1 && in<lift?SNOWCAP:SNOW);
				if (in==0 && hash(u,v)%7==0) {
					c.put(u,y-1,v,EAVE);
					if (b>=d-1) c.put(u,y-2,v,END_ROD);
				}
			}
	}

	// A long window, with each pane set one block inside its shutters.
	private static void screen(KingdomCanvas c,KingdomLot p,int span) {
		if (!p.near(-span,0,span,1)) return;
		for (int i=-span;i<=span;i++) {
			boolean post=Math.abs(i)==span || Math.abs(i)==span-4;
			p.box(i,1,0,i,5,0,post?LOG:PINE);
			if (post) {
				p.put(i,1,1,BEAM);
				p.shutter(i,2,1,SPRUCE_TRAPDOOR);
				p.shutter(i,3,1,SPRUCE_TRAPDOOR);
				p.corbel(i,4,1,SPRUCE_STAIRS,NORTH);
			} else {
				p.box(i,2,0,i,3,0,GLASS);
				p.stair(i,1,1,DARK_OAK_STAIRS,NORTH);
				p.corbel(i,4,1,DARK_OAK_STAIRS,NORTH);
			}
			p.put(i,5,0,BEAM);
		}
	}

	private static void north(KingdomCanvas c,KingdomLot p) {
		for (int s:SIDES) {
			c.box(s*5,1,-17,s*5,6,-8,POST);
			c.box(s*5,2,-15,s*5,4,-11,GLASS);
			c.box(s*2,1,-17,s*5,6,-17,BOARD);
			c.box(s*3,2,-17,s*4,4,-17,GLASS);
			for (int x:new int[]{2,5}) {
				c.box(s*x,1,-18,s*x,6,-18,LOG);
				c.put(s*x,1,-18,POLISHED_ANDESITE);
				c.put(s*x,5,-18,FLASH);
				p.corbel(s*x,5,-19,DARK_OAK_STAIRS,SOUTH);
			}
			c.box(5*s,1,-22,5*s,2,-22,DEEPSLATE_BRICKS);
			c.put(s*5,3,-22,LANTERN);
			for (int z=-21;z<=-19;z++) p.at(5*s,0,1).across(z,1,0,RAIL);
			for (int z=-16;z<=-8;z+=4) c.box(s*5,1,z,s*5,5,z,LOG);
			c.box(s*6,1,-11,s*6,8,-7,BEAM);
			c.box(s*7,1,-8,s*7,8,8,POST);
			c.box(s*7,2,4,s*7,4,6,GLASS);
			c.box(s*7,5,1,s*7,6,7,GLASS);
			c.box(s*6,1,2,s*8,7,3,BEAM);
			c.box(s*6,1,4,s*8,7,5,BOARD);
			c.box(s*7,2,4,s*7,4,6,GLASS);
			c.box(s*7,1,-7,s*7,4,-5,AIR);
			c.box(s*7,1,-3,s*7,1,1,BEAM);
			c.box(s*7,2,-3,s*7,3,1,GLASS);
			c.box(s*7,7,-7,s*7,8,7,BEAM);
			c.box(s*2,1,-7,s*6,8,-7,BOARD);
			c.box(s*3,2,-7,s*4,5,-7,BOOKSHELF);
		}
		c.box(-2,5,-7,2,8,-7,LOG);
		c.box(-2,5,-17,2,6,-17,BEAM);
		c.box(-4,6,-18,4,6,-18,BEAM);
		c.box(-1,4,-18,1,4,-18,LOG);
		c.put(0,5,-18,CHISELED_QUARTZ_BLOCK);
		c.put(0,5,-19,LOG);
		p.hanging(0,4,-19);
		c.box(-5,6,-16,5,6,-8,PINE);
	}

	private static void south(KingdomCanvas c,KingdomLot p) {
		for (int s:SIDES) {
			c.box(s*4,1,8,s*7,8,8,BOARD);
			c.box(s*4,1,9,s*4,7,9,LOG);
			c.box(s*7,1,7,s*7,7,7,BEAM);
			c.box(s*5,2,8,s*6,5,8,GLASS);
			p.corbel(s*4,6,10,DARK_OAK_STAIRS,NORTH);
			p.corbel(s*3,5,8,DARK_OAK_STAIRS,s>0?EAST:WEST);
			p.corbel(s*3,6,9,DARK_OAK_STAIRS,s>0?EAST:WEST);
		}
		c.box(-7,6,8,7,6,8,LOG);
		c.box(-6,7,8,6,8,8,POST);
		c.box(-3,7,8,3,7,8,GLASS);
		c.box(-6,7,9,6,7,9,BEAM);
	}

	private static void balcony(KingdomCanvas c,KingdomLot p) {
		c.box(-3,-1,9,3,0,19,BOARD);
		for (int s:SIDES) {
			c.box(s*3,-2,9,s*3,-2,19,BEAM);
			for (int z=9;z<=19;z++) {
				if (z==9 || z==15 || z==19) c.put(3*s,1,z,PALE_OAK_WOOD);
				else p.at(3*s,0,1).across(z,1,0,RAIL);
			}
			for (int x=1;x<=2;x++) p.across(x*s,1,19,RAIL);
			for (int j=0;j<=7;j++) c.box(3*s,-j-3,18-j,3*s,-j-3,17-j,BEAM);
		}
		c.stair(0,1,19,DARK_OAK_STAIRS,SOUTH);
		for (int x=-2;x<=2;x++) {
			p.corbel(x,-2,19,DARK_OAK_STAIRS,NORTH);
			c.put(x,0,19,x==0?LOG:BEAM);
		}
	}
}
