package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BELL;
import static net.minecraft.world.level.block.Blocks.BLAST_FURNACE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAMPFIRE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE_GATE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_STAIRS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** A warder's lodge under the west battlements and the tall east signal lantern. */
final class LarkspurDonjons {
	private static final Block TIMBER=STRIPPED_DARK_OAK_WOOD, CLOTH=WOOL.yellow();
	private static final int[] SIDES={-1,1};

	private LarkspurDonjons() {}

	static void paint(KingdomCanvas keep) {
		for (int s:SIDES) {
			int centre=34*s;
			if (!keep.near(centre-6,-40,centre+6,-28)) continue;
			var c=new KingdomCanvas(keep.index,keep.minX-centre,keep.minZ+34,
					(x,y,z,state)->keep.state(x+centre,y,z-34,state));
			var p=new KingdomLot(c,0,0,0);
			shaft(p,s);
			if (s<0) ward(p);
			else signals(p);
			flights(p,s);
		}
	}

	private static void shaft(KingdomLot p,int s) {
		for (int floor:new int[]{0,6,12,17,23}) {
			p.box(-5,floor,-5,5,floor,5,STONE_BRICKS);
			p.box(-4,floor,-4,4,floor,4,floor==0 || floor==17 ? POLISHED_ANDESITE : SPRUCE_PLANKS);
			p.box(0,floor,-4,0,floor,4,floor==0 ? TUFF_BRICKS : TIMBER);
		}
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			boolean walk=turn==0 || turn==(s>0?1:3);
			wall.box(-4,1,5,4,3,5,COBBLESTONE);
			wall.box(-4,4,5,4,22,5,STONE_BRICKS);
			wall.box(-4,1,6,4,1,6,TUFF_BRICKS);
			wall.box(-4,6,5,4,6,5,TUFF_BRICKS);
			wall.box(-4,12,5,4,12,5,s>0 ? TIMBER : CHISELED_TUFF_BRICKS);
			wall.box(-4,16,6,4,17,6,STONE_BRICKS);
			wall.box(-4,23,6,4,23,6,s>0?TIMBER:STONE_BRICKS);
			for (int u=-4;u<=4;u++) {
				wall.stair(u,2,6,u<-1 ? MOSSY_COBBLESTONE_STAIRS : COBBLESTONE_STAIRS,NORTH);
				wall.corbel(u,15,6,STONE_BRICK_STAIRS,NORTH);
				if (u%2==0) wall.corbel(u,22,6,s>0 ? DARK_OAK_STAIRS : STONE_BRICK_STAIRS,NORTH);
				if (u==2 || u==3) wall.put(u,3,5,MOSSY_COBBLESTONE);
				if (u==-3 || u==1) wall.put(u,7,5,CRACKED_STONE_BRICKS);
			}
			for (int post:new int[]{-4,4}) {
				wall.box(post,2,6,post,7,6,STONE_BRICKS);
				wall.put(post,3,6,MOSSY_STONE_BRICKS);
				wall.stair(post,8,6,STONE_BRICK_STAIRS,NORTH);
				wall.box(post,8,5,post,15,5,POLISHED_ANDESITE);
				wall.put(post,12,5,CHISELED_STONE_BRICKS);
				wall.box(post,18,5,post,22,5,s>0 ? DARK_OAK_LOG : TUFF_BRICKS);
			}
			if (turn!=0) light(wall,2,s);
			light(wall,8,s);
			light(wall,13,s);
			if (!walk) light(wall,19,s);
			if (turn==0) arch(wall,0);
			if (walk) arch(wall,17);
			if (s>0) {
				wall.box(-2,9,6,-2,12,6,CLOTH);
				wall.put(-2,13,6,STRIPPED_OAK_LOG);
				wall.put(2,10,6,CHISELED_STONE_BRICKS);
				wall.put(2,11,6,LANTERN);
			} else {
				wall.box(2,8,5,2,10,5,COBBLESTONE);
				wall.put(3,8,5,ANDESITE);
				wall.box(-2,9,6,-2,12,6,IRON_CHAIN);
				wall.put(-2,13,6,TIMBER);
				wall.hanging(-2,8,6);
			}
			// The corner piers are turned separately so no stair landing is narrowed.
			wall.box(5,1,5,5,22,5,s>0 ? TUFF_BRICKS : POLISHED_ANDESITE);
			wall.put(5,6,5,CHISELED_STONE_BRICKS);
			wall.put(5,17,5,CHISELED_STONE_BRICKS);
		}
		p.hanging(0,22,0);
		for (int y:new int[]{6,12,17}) {
			p.put(0,y-1,0,IRON_CHAIN);
			p.hanging(0,y-2,0);
		}
	}

	private static void light(KingdomLot wall,int y,int s) {
		if (s<0) {
			for (int i=0;i<=2;i++) wall.across(0,y+i,5,IRON_BARS);
			wall.put(0,y-1,6,STONE_BRICK_SLAB);
		} else {
			for (int x=-1;x<=1;x++) {
				for (int i=0;i<=2;i++) wall.across(x,y+i,5,x==0 && i==1 ? GLASS_PANE : STAINED_GLASS_PANE.yellow());
				wall.put(x,y-1,6,SPRUCE_SLAB);
			}
		}
	}

	private static void arch(KingdomLot wall,int y) {
		wall.box(-1,y,5,1,y,6,POLISHED_ANDESITE);
		wall.box(-1,y+1,5,1,y+4,6,AIR);
		wall.box(-2,y+5,6,2,y+5,6,STONE_BRICKS);
		wall.put(0,y+5,6,CHISELED_STONE_BRICKS);
		for (int u:new int[]{-2,2}) {
			wall.box(u,y+1,6,u,y+4,6,TUFF_BRICKS);
			wall.put(u,y+3,6,CHISELED_STONE_BRICKS);
			if (y==0) wall.put(u,6,6,LANTERN);
		}
	}

	// A return stair in the outer half of each tower. The last run turns along the
	// rear wall, leaving the whole junction between the two walks clear.
	private static void flights(KingdomLot p,int s) {
		int a=3*s,b=2*s;
		p.box(a,6,-2,a,6,0,AIR);
		p.box(b,12,-1,b,12,1,AIR);
		p.box(a,17,-1,a,17,1,AIR);
		p.box(0,23,-3,-2*s,23,-3,AIR);
		for (int i=0;i<6;i++) {
			if (i>0) {
				p.box(a,1,2-i,a,i,2-i,STONE_BRICKS);
				p.box(b,7,-3+i,b,6+i,-3+i,TIMBER);
				p.box((2-i)*s,18,-3,(2-i)*s,17+i,-3,STONE_BRICKS);
			}
			p.stair(a,i+1,2-i,SPRUCE_STAIRS,NORTH);
			p.stair(b,i+7,-3+i,SPRUCE_STAIRS,SOUTH);
			p.stair((2-i)*s,18+i,-3,SPRUCE_STAIRS,s>0 ? WEST : EAST);
			if (i<5) {
				if (i>0) p.box(a,13,2-i,a,12+i,2-i,TIMBER);
				p.stair(a,i+13,2-i,SPRUCE_STAIRS,NORTH);
			}
		}
		for (int z=0;z<=2;z++) {
			p.at(4*s,z-2,1).across(0,7,0,DARK_OAK_FENCE);
			p.at(s,z-1,1).across(0,13,0,DARK_OAK_FENCE);
			p.at(b,z-1,1).across(0,18,0,DARK_OAK_FENCE);
			p.at(4*s,z-1,1).across(0,18,0,DARK_OAK_FENCE);
			p.across(-z*s,24,-2,DARK_OAK_FENCE);
			p.across(-z*s,24,-4,DARK_OAK_FENCE);
		}
		p.put(a,7,1,TIMBER);
		p.put(b,13,-2,TIMBER);
		p.put(a,18,2,TIMBER);
		p.put(s,24,-3,TIMBER);
	}

	private static void ward(KingdomLot p) {
		// A latch opens from either side. The ironwork is a screen, never a teleport trap.
		for (int y=1;y<=5;y++) {
			for (int z=-4;z<=0;z++) p.at(1,z,1).across(0,y,0,IRON_BARS);
			for (int x=2;x<=4;x++) p.across(x,y,0,IRON_BARS);
			p.put(1,y,0,TIMBER);
		}
		p.at(1,-2,1).workstation(0,1,0,DARK_OAK_FENCE_GATE);
		p.put(1,2,-2,AIR);
		p.box(4,1,-4,4,1,-3,WOOL.lightGray());
		p.put(4,2,-4,CARPET.white());
		p.put(2,1,-4,WATER_CAULDRON);
		p.put(4,1,2,BARREL);
		p.workstation(3,1,2,LECTERN);
		p.put(4,2,2,LANTERN);
		p.box(0,7,-4,3,7,-4,SPRUCE_PLANKS);
		p.workstation(1,7,-4,SMITHING_TABLE);
		p.workstation(3,7,-4,BLAST_FURNACE);
		p.workstation(2,8,-4,GRINDSTONE);
		p.box(3,7,2,4,8,3,BARREL);
		p.put(3,9,3,LANTERN);
		p.box(2,13,-4,4,15,-4,BOOKSHELF);
		p.box(2,13,0,4,13,0,TIMBER);
		p.workstation(3,13,0,CARTOGRAPHY_TABLE);
		p.put(4,14,0,LANTERN);
		p.stair(3,13,1,SPRUCE_STAIRS,SOUTH);
		p.put(-4,18,3,BARREL);
		p.put(-4,19,3,LANTERN);
		lookout(p);
	}

	private static void lookout(KingdomLot p) {
		for (int i=0;i<4;i++) {
			var edge=p.at(0,0,i);
			edge.box(-4,24,6,4,24,6,TUFF_BRICKS);
			for (int u=-4;u<=4;u++) {
				edge.put(u,25,6,u%3==0 ? STONE_BRICK_SLAB : STONE_BRICKS);
				if (u%3!=0) edge.put(u,26,6,STONE_BRICK_SLAB);
			}
			edge.box(5,24,5,5,26,5,CHISELED_TUFF_BRICKS);
			edge.put(5,27,5,LANTERN);
		}
		// A weather shelter tucked against the prevailing wind leaves the east side open.
		for (int x:new int[]{-4,0}) for (int z:new int[]{-1,4}) {
			p.box(x,24,z,x,28,z,DARK_OAK_LOG);
			p.put(x,24,z,CHISELED_STONE_BRICKS);
		}
		p.box(-4,24,0,-4,26,3,SPRUCE_PLANKS);
		p.box(-4,26,1,-4,26,2,AIR);
		for (int z=0;z<=3;z++) p.stair(-3,24,z,SPRUCE_STAIRS,WEST);
		p.box(-4,28,-1,0,28,-1,TIMBER);
		p.box(-4,28,4,0,28,4,TIMBER);
		p.hanging(-2,27,-1);
		for (int u=-3;u<=3;u++) {
			int y=32-Math.abs(u);
			p.box(u-2,y-1,-2,u-2,y-1,5,DARK_OAK_PLANKS);
			for (int z=-2;z<=5;z++) {
				if (u==0) p.put(-2,y,z,DEEPSLATE_BRICKS);
				else p.stair(u-2,y,z,z==-2 || z==5?STONE_BRICK_STAIRS:DEEPSLATE_TILE_STAIRS,u<0?EAST:WEST);
			}
			if (Math.abs(u)<2) for (int z:new int[]{-1,4}) p.box(u-2,29,z,u-2,y-2,z,u==0?CLOTH:TIMBER);
		}
		p.box(2,24,2,3,24,3,STONE_BRICKS);
		p.put(2,25,2,CAMPFIRE);
		p.put(3,25,3,CAMPFIRE);
		p.workstation(4,24,-1,BARREL);
	}

	private static void signals(KingdomLot p) {
		p.box(-4,1,-4,-3,3,-4,BOOKSHELF);
		p.box(-4,1,2,-2,1,2,SPRUCE_PLANKS);
		p.workstation(-3,1,2,LECTERN);
		p.put(-2,2,2,LANTERN);
		p.box(-4,1,-1,-4,2,0,BARREL);
		p.box(-4,7,0,-2,7,0,OAK_PLANKS);
		p.workstation(-2,7,0,CARTOGRAPHY_TABLE);
		p.put(-4,8,0,LANTERN);
		p.stair(-3,7,1,SPRUCE_STAIRS,SOUTH);
		p.box(-4,7,-4,-1,7,-4,BOOKSHELF);
		p.workstation(-3,8,-4,LECTERN);
		for (int z:new int[]{-3,2}) {
			p.box(-4,13,z,-4,13,z+1,CLOTH);
			p.put(-4,14,z,CARPET.white());
			p.put(-3,13,z,BARREL);
			p.put(-3,14,z,LANTERN);
		}
		p.workstation(4,18,3,CRAFTING_TABLE);
		p.put(4,19,3,LANTERN);
		belfry(p);
	}

	private static void belfry(KingdomLot p) {
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			for (int u=-4;u<=4;u++) {
				wall.across(u,24,5,DARK_OAK_FENCE);
				wall.stair(u,30,5,DEEPSLATE_BRICK_STAIRS,NORTH);
			}
			wall.box(-4,29,4,4,29,4,TIMBER);
			wall.box(4,24,4,4,29,4,DARK_OAK_LOG);
			wall.put(4,24,4,CHISELED_STONE_BRICKS);
			for (int u:new int[]{-2,2}) {
				wall.put(u,28,4,TIMBER);
				wall.hanging(u,27,4);
			}
			wall.box(-3,31,3,3,36,3,STONE_BRICKS);
			for (int u:new int[]{-3,3}) {
				wall.box(u,31,3,u,36,3,DARK_OAK_LOG);
				wall.box(u,35,4,u,36,4,TIMBER);
				wall.corbel(u,34,4,DARK_OAK_STAIRS,NORTH);
			}
			wall.box(-1,31,3,1,31,3,GOLD_BLOCK);
			for (int u=-1;u<=1;u++) for (int y=32;y<=35;y++)
				wall.across(u,y,3,y==33?GLASS_PANE:STAINED_GLASS_PANE.yellow());
		}
		p.box(-4,30,-4,4,30,4,SPRUCE_PLANKS);
		p.box(2,24,-2,2,29,-2,TIMBER);
		var rung=LADDER.defaultBlockState().setValue(LadderBlock.FACING,SOUTH);
		for (int y=24;y<=30;y++) p.c.state(2,y,-1,rung);
		p.put(0,24,0,CHISELED_STONE_BRICKS);
		p.workstation(0,25,0,BELL);
		p.box(0,27,0,0,29,0,IRON_CHAIN);
		p.box(0,31,0,0,35,0,OCHRE_FROGLIGHT);
		p.put(0,36,0,GOLD_BLOCK);
		for (int y=37;y<=46;y++) {
			int r=5-(y-37)/2;
			for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
				int edge=Math.max(Math.abs(x),Math.abs(z));
				if (edge<r && y!=37) continue;
				boolean seam=Math.abs(x)==Math.abs(z);
				p.put(x,y,z,seam ? DEEPSLATE_BRICKS : y==37 ? DARK_OAK_PLANKS : DEEPSLATE_TILES);
			}
		}
		p.put(0,46,0,DARK_OAK_LOG);
		p.box(0,48,0,0,56,0,DARK_OAK_FENCE);
		p.put(0,47,0,GOLD_BLOCK);
		p.put(0,57,0,GOLD_BLOCK);
		// A notch separates the two tails, rolled forward near the tip.
		for (int u=1;u<=6;u++) {
			int z=u>=4?1:0;
			int drop=u==2 || u==3?1:0;
			if (u==4) p.box(u,51,0,u,55,0,CLOTH);
			p.box(u,51-drop,z,u,55-drop,z,CLOTH);
			if (u>=5) p.put(u,53,z,AIR);
			if (u==6) {
				p.put(u,52,z,AIR);
				p.put(u,54,z,AIR);
			}
		}
	}
}
