package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The library under the old crucible house. The landing seam in the
 * eastern cases continues through the last shelf to the upper stair. */
final class FurnaceStacks {
	private static final int[] SIDES={-1,1};
	private static final Block BRICK=Blocks.NETHER_BRICKS;
	private static final Block RED=Blocks.RED_NETHER_BRICKS;
	private static final Block MOULD=Blocks.NETHER_BRICK_STAIRS;
	private static final Block TRIM=Blocks.RED_NETHER_BRICK_STAIRS;
	private static final Block DARK=Blocks.POLISHED_BLACKSTONE;
	private static final Block SEAL=Blocks.CHISELED_NETHER_BRICKS;
	private static final Block SILL=Blocks.POLISHED_BASALT;
	private static final Block POST=Blocks.DARK_OAK_WOOD;
	private static final Block RAIL=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block KEY=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block AMBER=Blocks.STAINED_GLASS.orange();

	private FurnaceStacks() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-30,-29,30,29)) return;
		var p=new KingdomLot(c,0,0,0);
		envelope(c);
		if (p.near(-12,-12,12,12)) crucible(p);
		for (int i=0;i<4;i++) {
			var wall=p.at(0,0,i);
			if (wall.near(-29,-30,29,-26)) wall(wall,i);
			if (wall.near(-24,-25,24,-9)) rows(wall,i);
		}
		if (p.near(-14,10,14,29)) vestibule(p);
		if (p.near(-28,-24,-12,24)) west(p);
		if (p.near(-11,-29,11,-11)) index(p);
		if (p.near(12,-24,30,24)) east(p);
	}

	private static void envelope(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-30);x<=Math.min(c.minX+15,30);x++) {
			for (int z=Math.max(c.minZ,-29);z<=Math.min(c.minZ+15,29);z++) {
				int a=Math.abs(x),b=Math.abs(z);
				boolean cross=a<=2 || b<=2;
				boolean aisle=b>=7 && b<=9 && a<=28 || a>=8 && a<=10 && b<=9;
				int burn=Math.max(Math.max(a,b+1)*3,(a+b)*2);
				Block deck=Blocks.DARK_OAK_PLANKS;
				if (a==29 || b==28 || a==3 || b==10 || a==22) deck=POST;
				if (cross || aisle) deck=RAIL;
				if (burn<=37) deck=Blocks.CRIMSON_PLANKS;
				if (burn<=32) deck=Blocks.BASALT;
				if (burn<=29) deck=DARK;
				if (burn<=25) deck=Blocks.OBSIDIAN;
				if (a==2 && b>=8 || b==10 && a<23 || b==6 && a>=8) deck=BRICK;
				if (a==2 && (b==8 || b==15 || b==22 || b==28)) deck=KEY;
				if (a==2 && (b==11 || b==18 || b==25)) deck=LIGHT;
				c.put(x,0,z,deck);

				// The upper chamber closes the central eye. Nothing is
				// suspended from the glass, even at the perimeter.
				if (a<=5 && b<=4 || x>=24 && x<=26 && z>=-5 && z<=1) continue;
				boolean spine=a==5 || a==11 || a==21 || b==10 || b==18 || b==26;
				boolean joint=(a==5 || a==11 || a==21) && (b==10 || b==18 || b==26);
				c.put(x,8,z,joint?KEY:spine?BRICK:RED);
				if (spine && (x<=21 || b>10)) c.put(x,7,z,joint?SEAL:BRICK);
			}
		}
	}

	// Gilding on black lava stone, then the last bars of the old
	// charging platform. The hearth is a single source layer on stone.
	private static void crucible(KingdomLot p) {
		for (int z=-5;z<=5;z++) {
			int w=Math.min(6,8-Math.abs(z));
			p.box(-w,0,z,w,0,z,Blocks.LAVA);
		}
		for (int s:SIDES) {
			for (int x=-2;x<=2;x++) p.across(x,1,6*s,Blocks.IRON_BARS);
			var side=p.at(7*s,0,1);
			for (int z=-1;z<=1;z++) side.across(z,1,0,Blocks.IRON_BARS);
			for (int t:SIDES) {
				for (int i=0;i<=4;i++) {
					int x=(3+i)*s,z=(6-i)*t;
					p.put(x,0,z,i==2?Blocks.GILDED_BLACKSTONE:SILL);
					p.put(x,1,z,i==0 || i==4?BRASS:DARK);
					if (i<4) p.put(x+s,1,z,Blocks.POLISHED_BLACKSTONE_SLAB);
				}
				p.put(s*5,2,t*4,Blocks.LANTERN);
				p.put(s*6,0,t*6,KEY);
				p.put(s*6,0,t*7,BRICK);
				p.put(s*6,0,t*8,RED);
				// The cracked mould has been winched up for inspection.
				p.box(6*s,6,5*t,6*s,8,5*t,Blocks.IRON_CHAIN);
				p.put(6*s,8,5*t,SEAL);
				p.box(5*s,5,4*t,6*s,5,5*t,BRASS);
				p.put(5*s,5,4*t,KEY);
				p.box(4*s,5,4*t,4*s,6,4*t,BRICK);
				p.box(5*s,5,3*t,5*s,6,3*t,BRICK);
				p.put(5*s,4,4*t,Blocks.SHROOMLIGHT);
				p.corbel(4*s,4,4*t,MOULD,s<0?Direction.WEST:Direction.EAST);
				p.corbel(5*s,4,3*t,MOULD,t<0?Direction.NORTH:Direction.SOUTH);
			}
			p.box(-3,5,4*s,3,5,4*s,BRICK);
			p.box(5*s,5,-2,5*s,5,2,BRICK);
			p.box(-2,6,4*s,2,6,4*s,Blocks.RED_NETHER_BRICK_SLAB);
			p.box(5*s,6,-2,5*s,6,2,Blocks.RED_NETHER_BRICK_SLAB);
			p.box(-1,5,4*s,1,5,4*s,BRASS);
			p.box(5*s,5,-1,5*s,5,1,BRASS);
			p.put(0,5,4*s,KEY);
			p.put(5*s,5,0,KEY);
			p.put(0,4,4*s,LIGHT);
			p.put(5*s,4,0,LIGHT);
			p.put(0,4,5*s,AMBER);
			p.put(6*s,4,0,AMBER);
		}
	}

	// Each bookcase holds two banks of books with a ledger rail
	// between them. The ends turn into the aisle and carry the lights.
	private static void casework(KingdomLot p,int w,int height,boolean ladder) {
		if (!p.near(-w,-1,w,1)) return;
		p.box(-w,1,0,w,height,0,Blocks.BOOKSHELF);
		p.box(-w,0,0,w,1,0,RAIL);
		p.box(-w,height,0,w,height,0,POST);
		for (int x=-w;x<=w;x++) {
			if (x==0 || Math.abs(x)==w) {
				p.box(x,1,0,x,height,0,POST);
				p.put(x,1,0,BRASS);
				p.put(x,height,0,KEY);
			} else if (height>=6) p.put(x,4,0,Blocks.SPRUCE_PLANKS);
		}
		for (int s:SIDES) {
			p.box(-w+1,height,s,w-1,height,s,Blocks.DARK_OAK_SLAB);
			p.corbel(-w,height,s,BRACE,s<0?Direction.SOUTH:Direction.NORTH);
			p.corbel(w,height,s,BRACE,s<0?Direction.SOUTH:Direction.NORTH);
			p.put(0,height,s,RAIL);
			p.hanging(0,height-1,s);
			if (height==7) {
				p.put(-w,6,s,Blocks.DARK_OAK_FENCE);
				p.put(w,6,s,Blocks.DARK_OAK_FENCE);
			}
		}
		if (ladder) for (int y=1;y<height;y++) p.workstation(1-w,y,1,Blocks.LADDER);
	}

	private static void wall(KingdomLot p,int turn) {
		int back=(turn&1)==0?-29:-30;
		for (int x=-28;x<=28;x+=7) {
			if (turn==2 && x==0 || turn==1 && Math.abs(x)<=7) continue;
			p.box(x-1,1,back,x+1,7,back,RED);
			p.box(x,2,back,x,6,back,Blocks.SHROOMLIGHT);
			p.box(x,2,back+1,x,6,back+1,AMBER);
			p.box(x-1,1,back+1,x+1,1,back+1,DARK);
			p.box(x-1,7,back+1,x+1,7,back+1,BRICK);
			p.put(x,1,back+1,KEY);
			p.put(x,7,back+1,SEAL);
			for (int s:SIDES) {
				p.box(x+s,2,back+1,x+s,6,back+1,SILL);
				p.corbel(x+s,6,back+2,MOULD,Direction.NORTH);
				p.stair(x+s,2,back+2,TRIM,Direction.NORTH);
			}
			if (Math.abs(x)>=28) continue;
			p.box(x+2,1,back,x+5,6,back,Blocks.BOOKSHELF);
			p.box(x+2,1,back,x+5,1,back,RAIL);
			p.box(x+2,7,back,x+5,7,back,POST);
			p.box(x+2,7,back+1,x+5,7,back+1,Blocks.DARK_OAK_SLAB);
		}
		if (turn==2) {
			p.box(-4,1,back,-2,7,back,BRICK);
			p.box(2,1,back,4,7,back,BRICK);
			p.box(-1,4,back,1,7,back,BRICK);
			for (int s:SIDES) {
				p.box(2*s,1,back+1,2*s,6,back+1,SILL);
				p.put(2*s,3,back+1,KEY);
				p.put(2*s,4,back+1,LIGHT);
			}
		}
	}

	private static void rows(KingdomLot p,int turn) {
		if (turn==0 || turn==2) {
			for (int s:SIDES) {
				casework(p.at(11*s,-18,s>0?1:3),5,7,true);
				if (turn==2) casework(p.at(6*s,-17,s<0?1:3),5,6,s>0);
			}
		} else {
			for (int s:SIDES) casework(p.at(17*s,-24,0),5,s>0?7:6,s<0);
			if (turn==1) casework(p.at(0,-17,0),4,6,true);
			else {
				casework(p.at(-9,-17,1),4,6,false);
				casework(p.at(10,-17,1),4,6,true);
			}
		}
	}

	/** The archivist's desk is on the left as one enters. Brass studs
	 * at its feet point to the consulting tables beyond the overhang. */
	private static void vestibule(KingdomLot p) {
		arch(p.at(0,24,0),4);
		arch(p.at(0,11,0),5);
		p.box(-10,1,25,-5,1,25,Blocks.DARK_OAK_PLANKS);
		p.box(-10,1,23,-10,1,24,RAIL);
		p.workstation(-8,1,25,Blocks.SPRUCE_SHELF);
		p.workstation(-7,1,25,Blocks.LECTERN);
		p.put(-5,2,25,Blocks.LANTERN);
		p.put(-9,2,25,Blocks.FLOWER_POT);
		p.stair(-7,1,23,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(-10,2,24,Blocks.DECORATED_POT);
		// Clip the outer edge of the counter off with a brass foot.
		p.put(-5,1,25,BRASS);
		p.box(6,1,25,10,1,25,Blocks.RED_NETHER_BRICKS);
		p.box(7,2,25,9,2,25,Blocks.CHISELED_NETHER_BRICKS);
		p.put(6,2,25,Blocks.LANTERN);
		p.put(8,3,25,Blocks.POTTED_CRIMSON_ROOTS);
		p.put(10,2,25,Blocks.CAULDRON);
		p.box(7,0,23,9,0,24,Blocks.MANGROVE_PLANKS);
	}

	private static void arch(KingdomLot p,int width) {
		for (int s:SIDES) {
			int x=s*width;
			Direction out=s<0?Direction.WEST:Direction.EAST;
			p.box(x,1,0,x,7,0,SILL);
			p.box(x,1,-1,x,1,1,BRICK);
			p.box(x,6,-1,x,7,1,BRICK);
			p.put(x,2,0,KEY);
			p.put(x,5,0,SEAL);
			p.box(x-s,5,0,x-s,7,0,BRICK);
			p.corbel(x-s,4,0,MOULD,out);
			p.box(x-s*2,6,0,x-s*2,7,0,RED);
			p.corbel(x-s*2,5,0,TRIM,out);
			p.corbel(x-s*3,6,0,MOULD,out);
			p.hanging(x,5,1);
			p.hanging(x,5,-1);
		}
		p.box(3-width,7,0,width-3,7,0,BRICK);
		p.put(0,7,0,KEY);
		p.put(0,6,0,LIGHT);
	}

	// A brass recitation stand backed by the two folded leaves of
	// the old index. One black bar marks the page taken from the room.
	private static void index(KingdomLot p) {
		arch(p.at(0,-12,0),6);
		p.box(-5,1,-27,5,7,-27,DARK);
		for (int s:SIDES) {
			Direction out=s<0?Direction.WEST:Direction.EAST;
			p.put(3*s,2,-27,LIGHT);
			p.box(5*s,1,-26,5*s,7,-26,SILL);
			p.box(5*s,3,-26,5*s,5,-26,BRASS);
			p.box(4*s,2,-26,4*s,6,-26,RED);
			p.box(s,2,-26,3*s,5,-26,Blocks.BONE_BLOCK);
			p.box(2*s,6,-26,3*s,6,-26,LIGHT);
			p.box(s,1,-26,4*s,1,-26,BRASS);
			p.stair(s,6,-26,Blocks.SMOOTH_SANDSTONE_STAIRS,out);
			p.corbel(2*s,1,-25,TRIM,out);
			p.put(4*s,7,-26,KEY);
			p.box(7*s,1,-25,7*s,1,-21,RAIL);
			p.put(7*s,2,-24,Blocks.LANTERN);
			p.stair(6*s,1,-22,BRACE,out.getOpposite());
		}
		p.box(0,1,-26,0,5,-26,RAIL);
		p.put(0,6,-26,KEY);
		p.box(-3,4,-26,-2,4,-26,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.box(2,3,-25,2,5,-25,Blocks.IRON_CHAIN);
		p.put(2,6,-25,KEY);
		p.box(-4,1,-18,4,1,-18,POST);
		p.box(-2,1,-19,2,1,-19,Blocks.DARK_OAK_PLANKS);
		p.workstation(0,1,-17,Blocks.LECTERN);
		p.put(2,2,-18,Blocks.LANTERN);
		p.put(-3,2,-18,Blocks.POTTED_WITHER_ROSE);
		p.put(-4,1,-18,BRASS);
		p.put(4,1,-18,BRASS);
		p.box(-3,0,-17,3,0,-15,Blocks.MANGROVE_PLANKS);
		p.box(-1,0,-17,1,0,-15,RAIL);
	}

	private static void desk(KingdomLot p) {
		p.box(-3,1,0,3,1,0,Blocks.SPRUCE_PLANKS);
		p.box(-3,1,-1,3,1,-1,RAIL);
		for (int s:SIDES) {
			p.put(3*s,1,0,POST);
			p.put(3*s,1,-1,POST);
			p.stair(2*s,1,1,BRACE,Direction.SOUTH);
			p.stair(s,1,-2,BRACE,Direction.NORTH);
			p.put(3*s,2,s<0?-1:0,Blocks.LANTERN);
		}
		p.put(0,1,-1,Blocks.CARTOGRAPHY_TABLE);
		p.put(-1,2,0,Blocks.CARPET.white());
		p.put(0,2,0,Blocks.FLOWER_POT);
		p.put(1,2,-1,Blocks.CARPET.white());
	}

	private static void west(KingdomLot p) {
		desk(p.at(-17,18,1));
		casework(p.at(-17,-19,1),4,6,true);
		casework(p.at(-15,-13,0),3,5,false);
		desk(p.at(-17,0,0));
		p.box(-21,0,-4,-13,0,4,Blocks.MANGROVE_PLANKS);
		p.box(-20,0,-3,-14,0,3,Blocks.DARK_OAK_PLANKS);
		p.put(-20,0,0,KEY);
		p.put(-14,0,0,KEY);
		p.box(-25,1,-5,-25,1,4,POST);
		p.box(-25,2,1,-25,3,4,Blocks.BOOKSHELF);
		p.box(-25,4,1,-25,4,4,Blocks.DARK_OAK_SLAB);
		p.put(-25,2,-2,Blocks.WATER_CAULDRON);
		p.put(-25,2,-4,Blocks.LANTERN);
		p.put(-25,2,-1,Blocks.POTTED_WARPED_ROOTS);
		p.at(-25,-5,3).workstation(0,1,0,Blocks.DARK_OAK_SHELF);
		p.box(-25,1,-8,-25,7,-8,SILL);
		p.box(-25,1,8,-25,7,8,SILL);
		p.box(-25,7,-7,-25,7,7,BRICK);
		p.box(-25,5,-6,-25,6,-6,Blocks.IRON_CHAIN);
		p.hanging(-25,4,-6);
	}

	private static void east(KingdomLot p) {
		// Dry reagents and three nested basins on the narrow workbench.
		p.box(16,1,-23,17,1,-15,RAIL);
		p.box(18,1,-23,18,1,-20,BRICK);
		p.box(18,2,-23,18,4,-23,POST);
		p.box(18,2,-20,18,4,-20,POST);
		p.box(18,4,-22,18,4,-21,Blocks.DARK_OAK_PLANKS);
		p.hanging(18,3,-21);
		p.put(16,2,-23,Blocks.POTTED_CRIMSON_FUNGUS);
		p.put(17,2,-22,Blocks.POTTED_WARPED_FUNGUS);
		p.put(16,2,-20,Blocks.BREWING_STAND);
		p.put(17,2,-19,Blocks.FLOWER_POT);
		p.put(17,1,-18,Blocks.WATER_CAULDRON);
		p.put(17,1,-17,Blocks.CAULDRON);
		p.put(17,1,-16,Blocks.WATER_CAULDRON);
		p.put(16,2,-16,Blocks.LANTERN);
		p.box(15,1,-12,20,1,-12,POST);
		p.box(16,2,-12,19,3,-12,Blocks.BOOKSHELF);
		p.put(20,2,-12,Blocks.LANTERN);

		// One frame has burned through. A split upright still props
		// up the surviving shelves over the pile of dark rubble.
		casework(p.at(16,19,1),4,7,false);
		p.box(16,1,14,16,5,18,Blocks.AIR);
		p.box(16,0,13,18,0,18,Blocks.BASALT);
		p.box(15,0,12,16,0,16,Blocks.BLACKSTONE);
		p.box(16,1,15,16,2,15,SILL);
		p.box(16,5,15,16,6,17,Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
		p.box(16,4,17,16,4,18,RAIL);
		p.box(16,1,17,17,2,17,Blocks.BLACKSTONE);
		p.put(16,3,17,DARK);
		p.stair(17,2,16,Blocks.BLACKSTONE_STAIRS,Direction.SOUTH);
		p.put(17,1,16,Blocks.BLACKSTONE);
		p.put(17,1,15,Blocks.BLACKSTONE_SLAB);
		p.put(18,1,17,Blocks.BLACKSTONE_SLAB);
		p.put(16,1,18,Blocks.CRACKED_NETHER_BRICKS);
		p.put(17,1,18,Blocks.SOUL_LANTERN);
		p.put(15,1,14,Blocks.BLACKSTONE_SLAB);
		p.put(15,0,13,LIGHT);
		if (p.near(12,-10,30,10)) stair(p);
	}

	private static void stair(KingdomLot p) {
		// Turn behind the last case, where the row of brass keys ends.
		// The final upper tread is part of the room at y=9.
		casework(p.at(23,-2,1),7,7,false);
		p.box(23,1,-8,27,8,-6,BRICK);
		p.box(27,1,-8,30,7,5,BRICK);
		p.box(24,1,-5,26,7,3,Blocks.AIR);
		p.box(24,8,-5,26,8,1,Blocks.AIR);
		p.box(24,1,-5,26,8,-5,RED);
		for (int i=0;i<8;i++) {
			int z=3-i;
			if (i>0) p.box(24,1,z,26,i,z,BRICK);
			for (int x=24;x<=26;x++) p.stair(x,i+1,z,TRIM,Direction.NORTH);
			p.put(27,i+1,z,BRASS);
			if (i==1 || i==5) {
				p.put(27,i+2,z,LIGHT);
				p.put(27,i+3,z,SEAL);
			}
		}
		p.box(27,1,4,27,6,4,SILL);
		p.box(27,1,5,27,6,5,RED);
		p.box(23,6,4,27,7,4,BRICK);
		p.put(25,6,4,KEY);
		p.hanging(25,5,4);
		p.put(23,2,5,KEY);
		p.put(23,3,5,LIGHT);
		p.put(27,3,5,LIGHT);
		p.put(27,2,5,KEY);
		for (int x:new int[]{12,17,22,25}) p.put(x,0,8,KEY);
		p.put(25,0,7,BRASS);
		p.put(25,0,6,LIGHT);
		p.put(25,0,5,KEY);

		// The far window repeats the amber spine lights from the other
		// walls. Its asymmetric hood turns towards the stair opening.
		p.box(30,1,6,30,7,10,RED);
		p.box(30,2,8,30,5,8,Blocks.SHROOMLIGHT);
		p.box(29,1,6,29,1,10,DARK);
		p.box(29,2,8,29,5,8,AMBER);
		p.box(29,6,7,29,7,9,BRICK);
		p.put(29,6,8,KEY);
		for (int s:SIDES) {
			p.box(29,2,8+s,29,5,8+s,SILL);
			p.corbel(28,5,8+s,MOULD,Direction.EAST);
			p.stair(28,1,8+s,TRIM,Direction.EAST);
		}
		p.box(28,6,6,28,6,8,BRICK);
		p.put(28,6,7,BRASS);
		p.hanging(28,5,6);
	}
}
