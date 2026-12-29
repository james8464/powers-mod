package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BLUE_ORCHID;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_WALL;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DANDELION;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TORCH;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WALL_BANNER;
import static net.minecraft.world.level.block.Blocks.WATER;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The court stands on the north lip of the cut. Ground is 946, 98, -3513.
 * The sentries follow copper footings so older chunks never spawn a floating watch. */
final class LarkspurKeep {
	private static final int[] SIDES={-1,1};
	private LarkspurKeep() {}

	static void paint(KingdomCanvas raw) {
		if (!raw.near(-254,-489,-174,-409)) return;
		var c=new KingdomCanvas(2,raw.minX+214,raw.minZ+449,
				(x,y,z,state)->raw.state(x-214,y+34,z-449,state));
		ravine(c);
		paving(c);
		for (int s:SIDES) {
			curtain(new KingdomLot(c,34*s,-5,s>0?3:1),-23,23,0);
			curtain(new KingdomLot(c,s*21,18,0),-15,15,-9);
			bastion(c,34*s,17,s);
			c.box(s*25,0,-27,s*35,0,-26,STONE_BRICKS);
			c.box(s*25,1,-27,s*35,5,-26,AIR);
			bridgeTower(c,s);
		}
		curtain(new KingdomLot(c,0,-34,2),-28,28,12);
		c.box(-28,0,-38,28,14,-37,STONE_BRICKS);
		for (int x=-27;x<=27;x+=6) {
			c.box(x,0,-39,x,13,-38,COBBLESTONE);
			c.box(x,0,-40,x,3,-39,TUFF_BRICKS);
			c.put(x,14,-39,CHISELED_STONE_BRICKS);
			c.put(x,15,-39,LANTERN);
		}
		c.box(-28,15,-37,28,16,-35,STONE_BRICKS);
		gate(c);
		LarkspurCourt.paint(c);
		LarkspurYards.paint(c);
		LarkspurCells.paint(c);
		LarkspurBarracks.paint(c);
		LarkspurDonjons.paint(c);
		LarkspurBridge.paint(c);
		LarkspurCannon.paint(c);
		for (int s:SIDES) {
			var socket=Blocks.CUT_COPPER.waxed().exposed();
			c.put(3*s,-1,39,socket);
			c.put(14*s,16,25,socket);
			c.put(4*s,-1,-20,socket);
		}
	}

	private static void ravine(KingdomCanvas c) {
		if (!c.near(-40,20,40,40)) return;
		c.box(-39,-9,21,39,1,36,AIR);
		c.box(-39,-10,21,39,-10,36,GRAVEL);
		c.box(-39,-9,21,39,-9,36,WATER);
		for (int x=Math.max(-39,c.minX);x<=Math.min(39,c.minX+15);x++) {
			int a=Math.abs(x);
			if (a<5) continue;
			int turn=(int)Math.round(1.8*Math.sin(x*.21)+1.2*Math.sin(x*.48));
			for (int z=21;z<=36;z++) {
				int bank=Math.min(z-20,37-z);
				int depth=Math.min(bank+(z<29?-turn:turn),40-a);
				int top=Math.min(-1,-2*depth-1);
				if (top< -9) continue;
				c.box(x,-10,z,x,top,z,depth>2?TUFF:ANDESITE);
				if (top>=-7 && a>6 && (x+z)%3!=0) {
					c.put(x,top,z,MOSS_BLOCK);
					if ((x-z)%7==0) c.put(x,top+1,z,FERN);
				}
			}
		}
		for (int s:SIDES) {
			c.box(40*s,-10,21,40*s,0,36,STONE);
			c.box(11*s,-8,37,39*s,0,37,MOSSY_COBBLESTONE);
			for (int x=11;x<=39;x++) {
				c.put(s*x,1,37,OAK_LEAVES);
				if (x%6==0) {
					c.put(s*x,1,37,COBBLESTONE);
					c.put(s*x,2,37,LANTERN);
				}
				if ((x+s)%4!=0) c.put(s*x,1,38,x%5==0?DANDELION:SHORT_GRASS);
			}
		}
	}

	private static void paving(KingdomCanvas c) {
		for (int x=Math.max(-35,c.minX);x<=Math.min(35,c.minX+15);x++) {
			for (int z=Math.max(-36,c.minZ);z<=Math.min(20,c.minZ+15);z++) {
				int a=Math.abs(x);
				boolean aisle=a<=4 && z>=-3;
				boolean path=z>=7 && z<=11 || z>=-28 && z<=-26
						|| a>=15 && a<=16 && z>=-26 && z<=12 || a>=24 && a<=26 && z>=-27 && z<=11
						|| z>=-35 && z<=-27 && x>=-10 && x<=11 || a>=30 && z>=11;
				if (aisle || path) {
					boolean border=aisle ? a==4 : z==7 || z==11 || a==16;
					int joints=Math.floorMod(3*x+z*7,11);
					c.put(x,0,z,border ? POLISHED_ANDESITE : joints<2?ANDESITE:joints==3?COBBLESTONE:STONE_BRICKS);
				}
			}
		}
		for (int s:SIDES) {
			for (int z:new int[]{0,5,13}) {
				int x=s*5;
				c.box(x,1,z,x,2,z,STONE_BRICKS);
				c.put(x,3,z,CHISELED_STONE_BRICKS);
				c.put(x,4,z,LANTERN);
				c.box(x+s,1,z,x+2*s,1,z,OAK_LEAVES);
			}
			for (int z=1;z<=4;z++) {
				c.put(s*5,1,z,COBBLESTONE_SLAB);
				c.put(s*6,1,z,z==3?BLUE_ORCHID:DANDELION);
				c.put(s*7,1,z,OAK_LEAVES);
			}
			for (int x=8;x<=13;x++) {
				c.box(s*x,1,4,s*x,1,5,OAK_LEAVES);
				if (x%3!=0) c.put(s*x,2,4,OAK_LEAVES);
			}
			c.box(s*10,1,4,s*10,5,4,OAK_LOG);
			for (int y=4;y<=8;y++) {
				int r=y<7?3:8-y+1;
				for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++)
					if (i*i+j*j<=r*r+1 && (y>5 || i!=0 || j!=0)) c.put(s*10+i,y,4+j,OAK_LEAVES);
			}
		}
	}

	/** Recess the arrow galleries a block behind the stone piers. Below the
	 * rear walk a shallower vault leaves headroom for the shield machinery. */
	private static void curtain(KingdomLot p,int from,int to,int foot) {
		if (!p.near(from,-3,to,4)) return;
		p.box(from,foot,-2,to,16,2,STONE_BRICKS);
		p.box(from,17,-2,to,17,2,POLISHED_ANDESITE);
		if (foot<=0) {
			p.box(from,foot,1,to,2,2,TUFF_BRICKS);
			p.box(from,3,2,to,6,2,COBBLESTONE);
			p.box(from,6,-1,to,12,1,AIR);
			p.box(from,5,-1,to,5,1,SPRUCE_PLANKS);
		}
		for (int i=from;i<=to;i++) {
			int bay=Math.floorMod(i,6);
			if (foot<=0) {
				if (bay==0) {
					p.box(i,foot,3,i,5,3,COBBLESTONE);
					p.box(i,6,3,i,12,3,STONE_BRICKS);
					p.put(i,6,3,CHISELED_STONE_BRICKS);
					p.put(i,13,3,CUT_SANDSTONE);
					p.box(i,6,-2,i,12,-2,STRIPPED_DARK_OAK_LOG);
					p.put(i,11,-1,LANTERN);
					p.put(i,12,-1,DARK_OAK_PLANKS);
				} else if (bay==3) {
					p.box(i,8,2,i,10,2,IRON_BARS);
					p.box(i,8,-2,i,10,-2,STAINED_GLASS.yellow());
					p.stair(i,7,3,STONE_BRICK_STAIRS,Direction.NORTH);
					p.corbel(i,11,3,STONE_BRICK_STAIRS,Direction.NORTH);
				} else if (bay==1 || bay==5) {
					p.put(i,4,2,MOSSY_COBBLESTONE);
					p.put(i,13,3,STONE_BRICK_SLAB);
				}
			}
			p.put(i,14,2,CHISELED_STONE_BRICKS);
			if ((i&1)==0) p.corbel(i,15,3,STONE_BRICK_STAIRS,Direction.NORTH);
			p.box(i,16,3,i,18,3,STONE_BRICKS);
			p.put(i,18,-2,STONE_BRICK_SLAB);
			if (bay%3!=0) {
				p.put(i,19,3,STONE_BRICKS);
				p.put(i,20,3,STONE_BRICK_SLAB);
			}
			if (bay==0) p.put(i,19,3,TORCH);
		}
	}

	// Corners of the curtain double as lookouts and connect the two walks.
	private static void bastion(KingdomCanvas c,int x,int z,int s) {
		if (!c.near(x-6,z-6,x+6,z+6)) return;
		c.box(x-5,-9,z-5,x+5,16,z+5,COBBLESTONE);
		c.box(x-5,-8,z-5,x+5,2,z+5,TUFF_BRICKS);
		c.box(x-5,5,z-5,x+5,14,z+5,STONE_BRICKS);
		c.box(x-4,0,z-4,x+4,0,z+4,SPRUCE_PLANKS);
		c.box(x-4,1,z-4,x+4,16,z+4,AIR);
		c.box(x-4,8,z-4,x+4,8,z+4,DARK_OAK_PLANKS);
		c.box(x-5,17,z-5,x+5,17,z+5,STONE_BRICKS);
		c.box(x-4,18,z-4,x+4,21,z+4,AIR);
		c.box(x-1,1,z-6,x+1,4,z-5,AIR);
		for (int i=0;i<4;i++) {
			var p=new KingdomLot(c,x,z,i);
			p.box(-3,16,6,3,17,6,POLISHED_ANDESITE);
			p.box(-4,18,5,4,18,5,STONE_BRICKS);
			for (int a:new int[]{-4,-1,1,4}) {
				p.corbel(a,15,6,STONE_BRICK_STAIRS,Direction.NORTH);
				p.put(a,19,5,CHISELED_STONE_BRICKS);
				p.put(a,20,5,STONE_BRICK_SLAB);
			}
			for (int a:new int[]{-3,3}) {
				p.box(a,3,5,a,5,5,STAINED_GLASS.yellow());
				p.box(a,10,5,a,13,5,IRON_BARS);
				p.stair(a,9,6,STONE_BRICK_STAIRS,Direction.NORTH);
				p.corbel(a,14,6,STONE_BRICK_STAIRS,Direction.NORTH);
			}
			p.box(5,2,5,5,16,5,COBBLESTONE);
			p.box(5,17,5,5,19,5,CHISELED_STONE_BRICKS);
			p.put(5,20,5,LANTERN);
		}
		c.box(x-1,18,z-6,x+1,21,z-3,AIR);
		c.box(x-6*s,18,z,x-3*s,21,z+2,AIR);
		c.box(x-1,17,z-6,x+1,17,z-3,POLISHED_ANDESITE);
		c.box(x-6*s,17,z,x-3*s,17,z+2,POLISHED_ANDESITE);
		c.box(x+2,1,z+2,x+3,1,z+3,HAY_BLOCK);
		c.put(x+3,2,z+3,HAY_BLOCK);
		c.box(x-4,1,z-2,x-4,2,z+1,BOOKSHELF);
		c.put(x-3,1,z-2,s<0?CARTOGRAPHY_TABLE:SMITHING_TABLE);
		c.put(x-3,2,z-2,LANTERN);
		c.box(x-2,9,z-3,x+2,9,z-3,SPRUCE_SLAB);
		c.put(x-3,9,z-3,CRAFTING_TABLE);
		c.put(x-3,10,z-3,LANTERN);
		c.box(x-3,9,z+3,x-3,10,z+3,BOOKSHELF);
		ladder(c,x,z+4,17);
	}

	private static void ladder(KingdomCanvas c,int x,int z,int height) {
		c.box(x,1,z+1,x,height,z+1,STRIPPED_DARK_OAK_LOG);
		for (int y=1;y<=height;y++)
			c.state(x,y,z,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
	}

	private static void bridgeTower(KingdomCanvas c,int s) {
		int x=14*s;
		if (!c.near(x-6,11,x+6,25)) return;
		int h=s<0?27:32;
		c.box(x-5,-9,13,x+5,2,23,TUFF_BRICKS);
		c.box(x-5,3,13,x+5,h,23,STONE_BRICKS);
		c.box(x-4,1,14,x+4,h-1,22,AIR);
		c.box(x-4,0,14,x+4,0,22,SPRUCE_PLANKS);
		c.box(x-4,8,14,x+4,8,22,DARK_OAK_PLANKS);
		c.box(x-5,17,13,x+5,17,23,POLISHED_ANDESITE);
		c.box(x-6,18,17,x+6,21,19,AIR);
		c.box(x-1,1,12,x+1,4,14,AIR);
		for (int i=0;i<4;i++) towerFace(new KingdomLot(c,x,18,i),h,i);
		c.box(x-4,1,16,x-4,2,20,s<0?BOOKSHELF:CHISELED_STONE_BRICKS);
		c.put(x-3,1,16,s<0?CARTOGRAPHY_TABLE:GRINDSTONE);
		c.put(x-4,3,18,LANTERN);
		c.box(x+4,1,17,x+4,1,20,SMOOTH_STONE_SLAB);
		c.put(x+4,1,16,s<0?CRAFTING_TABLE:SMITHING_TABLE);
		c.put(x+4,2,16,LANTERN);
		c.box(x-3,9,15,x+3,9,15,BOOKSHELF);
		c.put(x-2,10,15,LANTERN);
		c.put(x+2,10,15,FLOWER_POT);
		c.box(x-1,9,18,x+1,9,19,SPRUCE_SLAB);
		c.box(x-4,18,14,x+4,18,14,BOOKSHELF);
		c.put(x-3,19,14,LANTERN);
		if (h>28) {
			c.box(x-4,25,14,x+4,25,22,SPRUCE_PLANKS);
			c.box(x-1,26,14,x+1,28,14,HAY_BLOCK);
			c.put(x+4,26,19,LANTERN);
		}
		ladder(c,x-3,22,h);
		// The sentry sees the caller and the hinged face from a projecting watch bay.
		c.box(x-1,18,23,x+1,21,24,AIR);
		c.box(x-3,16,24,x+3,17,25,STONE_BRICKS);
		c.box(x-3,17,26,x+3,17,26,POLISHED_ANDESITE);
		c.put(x,18,26,STONE_BRICK_SLAB);
		c.box(x-1,22,24,x+1,22,24,CHISELED_STONE_BRICKS);
		for (int side:SIDES) {
			int edge=x+side*3;
			c.box(edge,13,24,edge,15,24,STONE_BRICKS);
			c.put(edge,15,25,CHISELED_STONE_BRICKS);
			c.box(edge,18,24,edge,18,26,STONE_BRICKS);
			c.put(edge,19,26,LANTERN);
			c.box(x+side,18,26,x+side*2,19,26,STONE_BRICKS);
			c.put(x+side*2,20,26,STONE_BRICK_SLAB);
			c.box(x+side*2,18,24,x+side*2,22,24,CHISELED_STONE_BRICKS);
		}
		for (int i=-2;i<=2;i++) {
			c.put(x+i,h-5,24,STONE_BRICK_SLAB);
			c.put(x+i,h-6,23,CHISELED_STONE_BRICKS);
			if ((i&1)==0) c.box(x+i,h-9,23,x+i,h-7,23,STAINED_GLASS.yellow());
		}
		c.box(x, h+1,18,x,h+9,18,SPRUCE_FENCE);
		for (int i=1;i<=7;i++) {
			int d=i<=2?0:i<=5?1:2;
			c.box(x-i,h+6-d,18+d,x-i,h+9-d,18+d,WOOL.yellow());
			if (i==3 || i==6) c.box(x-i,h+7-d,17+d,x-i,h+9-d,17+d,WOOL.yellow());
		}
		c.put(x,h+10,18,LANTERN);
	}

	private static void towerFace(KingdomLot p,int h,int face) {
		for (int s:SIDES) {
			p.box(4*s,0,6,4*s,6,6,COBBLESTONE);
			p.box(4*s,7,6,4*s,h-3,6,STONE_BRICKS);
			p.box(5*s,-9,5,5*s,5,5,COBBLESTONE);
			p.box(5*s,6,5,5*s,h,5,POLISHED_ANDESITE);
			for (int y:new int[]{7,16,h-2}) {
				p.put(4*s,y,6,CHISELED_STONE_BRICKS);
				p.put(5*s,y,5,CUT_SANDSTONE);
			}
			for (int y:new int[]{3,11,20}) {
				p.box(2*s,y,5,2*s,y+2,5,STAINED_GLASS.yellow());
				p.stair(2*s,y-1,6,STONE_BRICK_STAIRS,Direction.NORTH);
				p.corbel(2*s,y+3,6,STONE_BRICK_STAIRS,Direction.NORTH);
			}
		}
		for (int x=-5;x<=5;x++) {
			p.put(x,h-2,5,POLISHED_ANDESITE);
			if ((x&1)==0) p.corbel(x,h-1,6,STONE_BRICK_STAIRS,Direction.NORTH);
			p.put(x,h,6,STONE_BRICKS);
			p.put(x,h+1,6,STONE_BRICKS);
			if (Math.floorMod(x,3)!=0) {
				p.put(x,h+2,6,STONE_BRICKS);
				p.put(x,h+3,6,STONE_BRICK_SLAB);
			}
		}
		p.box(6,h,6,6,h+2,6,CHISELED_STONE_BRICKS);
		p.put(6,h+3,6,LANTERN);
		if (face==0) {
			p.box(-2,16,6,2,16,6,STRIPPED_DARK_OAK_WOOD);
			for (int x=-1;x<=1;x++) p.box(x,6-Math.abs(x),6,x,15,6,WOOL.yellow());
			p.put(0,10,6,WOOL.white());
			p.put(0,11,6,WOOL.white());
			p.put(0,12,6,WOOL.white());
			for (int s:SIDES) p.put(s,11,6,WOOL.white());
		}
	}

	private static void gate(KingdomCanvas c) {
		if (!c.near(-11,13,11,40)) return;
		c.box(-8,-9,16,8,0,20,TUFF_BRICKS);
		c.box(-8,0,16,8,0,20,POLISHED_ANDESITE);
		c.box(-8,1,16,8,17,20,STONE_BRICKS);
		c.box(-4,1,15,4,8,21,AIR);
		c.box(-3,9,15,3,9,21,AIR);
		c.box(-2,10,15,2,10,21,AIR);
		c.box(-9,17,16,9,17,20,POLISHED_ANDESITE);
		c.box(-8,18,16,8,22,20,AIR);
		c.box(-9,0,37,9,0,40,STONE_BRICKS);
		var p=new KingdomLot(c,0,0,0);
		for (int x=-8;x<=8;x++) {
			c.put(x,18,21,STONE_BRICKS);
			if (Math.floorMod(x,3)!=0) {
				c.put(x,19,21,STONE_BRICKS);
				c.put(x,20,21,STONE_BRICK_SLAB);
			}
			c.put(x,18,16,STONE_BRICK_SLAB);
			if (Math.abs(x)<=4) {
				int y=10-Math.max(0,Math.abs(x)-2);
				for (int k=6;k<=y;k++) p.across(x,k,18,IRON_BARS);
				if (x%2==0) c.put(x,5,18,IRON_BARS);
				c.put(x,y+1,21,CHISELED_STONE_BRICKS);
				p.corbel(x,y,21,STONE_BRICK_STAIRS,Direction.NORTH);
				c.put(x,8,38,STRIPPED_DARK_OAK_WOOD);
				c.put(x,9,38,SPRUCE_SLAB);
			}
		}
		for (int s:SIDES) {
			c.box(s*5,1,21,s*6,10,21,COBBLESTONE);
			c.box(s*5,11,21,s*6,15,21,POLISHED_ANDESITE);
			c.box(s*5,1,15,s*5,7,15,COBBLESTONE);
			c.put(s*5,8,15,LANTERN);
			c.box(s*3,9,19,s*3,9,19,OCHRE_FROGLIGHT);
			c.box(s*6,5,22,s*6,14,22,WOOL.yellow());
			c.put(s*6,15,22,STRIPPED_DARK_OAK_LOG);
			c.put(s*6,16,22,LANTERN);
			c.box(s*4,1,38,s*4,7,38,STRIPPED_DARK_OAK_LOG);
			c.box(s*5,1,37,s*8,5,39,COBBLESTONE);
			c.box(s*6,1,38,s*7,3,39,AIR);
			c.put(s*7,1,38,CRAFTING_TABLE);
			c.put(s*7,2,38,LANTERN);
			c.box(s*5,5,38,s*5,9,38,CHISELED_STONE_BRICKS);
			c.box(s*5,6,37,s*8,6,39,DARK_OAK_PLANKS);
			c.box(s*5,7,38,s*8,7,38,DARK_OAK_SLAB);
			for (int x=5;x<=8;x++) c.stair(s*x,6,40,DARK_OAK_STAIRS,Direction.NORTH);
			c.box(s*5,10,38,s*5,12,38,SPRUCE_FENCE);
			c.box(s*6,11,38,s*7,12,38,WOOL.yellow());
			c.put(s*8,11,38,WOOL.yellow());
			c.put(s*4,1,39,STONE_BRICKS);

			p.corbel(s*3,7,38,SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			c.put(s*2,7,38,IRON_CHAIN);
			p.hanging(s*2,6,38);
			p.workstation(2*s,15,21,WALL_BANNER.yellow());
			c.box(s*4,2,39,s*4,4,39,CHISELED_STONE_BRICKS);
			p.workstation(s*4,3,40,Blocks.WALL_TORCH);
			c.put(s*3,1,37,COBBLESTONE_WALL);
			c.put(s*3,2,37,TORCH);
		}
		c.box(-1,12,21,1,14,21,CUT_SANDSTONE);
		c.put(0,13,21,OCHRE_FROGLIGHT);
		c.put(0,13,22,CHISELED_STONE_BRICKS);
		c.put(0,15,21,STONE_BRICK_SLAB);
	}
}
