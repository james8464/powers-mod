package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.AlpineMarket.BEAM;
import static com.powers.realm.worldgen.AlpineMarket.BRACE;
import static com.powers.realm.worldgen.AlpineMarket.CHALK;
import static com.powers.realm.worldgen.AlpineMarket.COIN;
import static com.powers.realm.worldgen.AlpineMarket.DARK;
import static com.powers.realm.worldgen.AlpineMarket.GREY;
import static com.powers.realm.worldgen.AlpineMarket.LIGHT;
import static com.powers.realm.worldgen.AlpineMarket.OAK;
import static com.powers.realm.worldgen.AlpineMarket.SIGNS;
import static com.powers.realm.worldgen.AlpineMarket.SILVER;
import static com.powers.realm.worldgen.AlpineMarket.TIMBER;
import static com.powers.realm.worldgen.AlpineMarket.WHITE;

/** A bronze set of scales hangs over the vaults. The side stairs pass the
 * cashiers' gallery on the way to the deeds and survey offices. */
final class FactorHall {
	private static final Block GLAZE=Blocks.STAINED_GLASS.orange();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block EDGE=Blocks.DEEPSLATE_TILES;

	private FactorHall() {}

	static void paint(KingdomLot p) {
		p.box(-22,0,-8,22,0,8,SILVER);
		for (int y:new int[]{8,16,24}) {
			p.box(-22,y,-8,22,y,8,TIMBER);
			for (int x:new int[]{-11,11}) p.box(x,y-1,-7,x,y-1,7,DARK);
		}
		for (int s:SIGNS) {
			var side=p.at(0,0,s>0?0:2);
			broadside(side,s>0);
			gable(p.at(0,0,s>0?3:1));
		}
		portico(p);
		roof(p);
		stair(p.at(-16,0,0),0);
		stair(p.at(16,0,2),8);
		countingHouse(p);
		files(p);
	}

	private static void broadside(KingdomLot p,boolean south) {
		if (!p.near(-23,7,23,10)) return;
		for (int y:new int[]{0,8,16}) {
			p.box(-22,y+1,8,22,y+7,8,y==0?CHALK:WHITE);
			p.box(-22,y+1,8,22,y+1,8,y==0?GREY:SILVER);
			p.box(-22,y+7,8,22,y+7,8,y==0?GREY:BEAM);
			p.box(-22,y+8,9,22,y+8,9,y==0 ? SILVER:WHITE);
			for (int s:SIGNS) {
				for (int u:new int[]{4,10,16,22}) {
					int x=u*s;
					p.box(x,y+1,9,x,y+6,9,Blocks.QUARTZ_PILLAR);
					p.box(x,y+1,9,x,y+2,9,y==0?Blocks.TUFF_BRICKS:SILVER);
					p.put(x,y+7,9,COIN);
					p.corbel(x,y+6,10,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				}
				for (int u:new int[]{7,13,19}) {
					if (!p.near(u*s-2,8,u*s+2,9)) continue;
					lancet(p.at(u*s,0,0),y,8);
				}
			}
			if (south && y<16) {
				p.box(-2,y+1,8,2,y+5,8,Blocks.AIR);
				p.box(-1,y+6,8,1,y+6,8,Blocks.AIR);
			} else if (!south) lancet(p,y,8);
		}
	}

	private static void lancet(KingdomLot p,int y,int z) {
		p.box(-1,y+2,z,1,y+5,z,y==0?GLAZE:Blocks.STAINED_GLASS.yellow());
		p.box(0,y+2,z,0,y+5,z,OAK);
		p.put(0,y+6,z,GLAZE);
		p.box(-1,y+1,z+1,1,y+1,z+1,SILVER);
		p.box(-1,y+6,z+1,1,y+6,z+1,BEAM);
		for (int s:SIGNS) {
			p.corbel(s,y+5,z+1,BRACE,s>0?Direction.EAST:Direction.WEST);
			if (y==0) p.box(2*s,y+1,z+1,2*s,y+5,z+1,BEAM);
			else for (int k=2;k<=5;k++) p.shutter(s*2,y+k,z+1,Blocks.SPRUCE_TRAPDOOR);
		}
		if (y==8) {
			p.put(1,y+2,z+1,Blocks.POTTED_FERN);
			p.put(0,y+2,z+1,Blocks.POTTED_RED_TULIP);
		}
	}

	private static void gable(KingdomLot p) {
		if (!p.near(-9,22,9,24)) return;
		for (int y:new int[]{0,8,16}) {
			p.box(-8,y+1,22,8,y+7,22,y==0?CHALK:WHITE);
			p.box(-8,y+1,22,8,y+1,22,y==0?GREY:SILVER);
			p.box(-8,y+7,22,8,y+7,22,BEAM);
			for (int s:SIGNS) {
				lancet(p.at(4*s,0,0),y,22);
				p.box(7*s,y+1,23,7*s,y+7,23,Blocks.QUARTZ_PILLAR);
			}
			p.box(0,y+1,23,0,y+7,23,DARK);
			p.put(0,y+5,23,LIGHT);
		}
		for (int i=0;i<=8;i++) {
			p.box(i-8,24+i,22,8-i,24+i,22,CHALK);
			p.box(i-8,24+i,23,i-8,24+i,23,BEAM);
			p.box(8-i,24+i,23,8-i,24+i,23,BEAM);
		}
		p.box(-2,26,22,2,28,22,GLAZE);
		p.box(0,25,22,0,30,22,DARK);
		p.box(-2,27,22,2,27,22,DARK);
	}

	private static void portico(KingdomLot p) {
		if (!p.near(-6,8,6,12)) return;
		p.box(-5,0,9,5,0,12,Blocks.SMOOTH_STONE);
		p.box(-3,0,9,3,0,12,SILVER);
		p.box(-5,8,9,5,8,12,WHITE);
		p.box(-5,7,10,5,7,11,DARK);
		for (int s:SIGNS) {
			p.box(4*s,1,11,4*s,7,11,Blocks.QUARTZ_PILLAR);
			p.box(4*s,1,11,4*s,2,11,GREY);
			p.box(4*s,6,11,4*s,7,11,SILVER);
			p.box(4*s,9,11,4*s,10,11,BEAM);
			p.put(4*s,11,11,Blocks.LANTERN);
			p.put(3*s,6,11,DARK);
			p.hanging(3*s,5,11);
			p.box(3*s,9,8,3*s,15,8,BEAM);
			p.box(4*s,9,9,4*s,16,9,Blocks.QUARTZ_PILLAR);
		}
		for (int x=-5;x<=5;x++) p.across(x,9,12,Blocks.DARK_OAK_FENCE);
		for (int s:SIGNS) p.at(s*5,10,1).box(-1,9,0,1,9,0,BEAM);
		p.put(0,7,11,COIN);
		// Gold pans suspended from an unequal beam. The fulcrum is visible
		// between the two lamps, just below the centre dormer.
		p.box(-4,17,9,4,23,9,CHALK);
		p.box(0,17,10,0,23,10,BEAM);
		p.box(-3,22,10,0,22,10,DARK);
		p.box(0,23,10,3,23,10,DARK);
		for (int s:SIGNS) {
			int b=s<0?19:20;
			p.box(3*s,b,10,3*s,b+2,10,Blocks.IRON_CHAIN);
			p.box(2*s,b,10,4*s,b,10,Blocks.GOLD_BLOCK);
			p.put(3*s,b-1,10,LIGHT);
		}
		p.put(0,22,11,COIN);
	}

	private static void roof(KingdomLot p) {
		// One continuous tiled roof. A warmer run of replacement tiles lies
		// over the clerks' chimney, with a line of older copper along the eaves.
		for (int s:SIGNS) for (int i=0;i<=10;i++) {
			int v=s*(10-i),y=24+i;
			p.box(-23,y-1,v,23,y-1,v,i==0?DARK:Blocks.DYED_TERRACOTTA.orange());
			for (int x=-22;x<=22;x++) {
				if (i==10) p.put(x,y,v,EDGE);
				else {
					Block tile=i==0 || i==1 && x<-7 ? Blocks.CUT_COPPER_STAIRS.waxed().exposed()
							: x>6 && x<14 && i<5 ? Blocks.BRICK_STAIRS : Blocks.ACACIA_STAIRS;
					p.stair(x,y,v,tile,s>0?Direction.NORTH:Direction.SOUTH);
				}
			}
			for (int d:SIGNS) p.box(23*d,y,v,23*d,y+1,v,EDGE);
		}
		p.box(-24,35,0,24,35,0,Blocks.DEEPSLATE_TILE_SLAB);
		for (int s:SIGNS) {
			dormer(p.at(13*s,0,0),3);
			dormer(p.at(9*s,0,2),3);
		}
		dormer(p,5);
	}

	private static void dormer(KingdomLot p,int w) {
		if (!p.near(-w-1,3,w+1,10)) return;
		for (int u=-w;u<=w;u++) {
			int h=27+w-Math.abs(u);
			p.box(u,24,9,u,h,9,WHITE);
			p.box(u,h,4,u,h,10,COPPER);
			p.box(u,h+1,4,u,h+1,10,EDGE);
			if (Math.abs(u)==w) p.box(u,24,4,u,h-1,9,BEAM);
		}
		p.box(-w+2,25,9,w-2,27,9,GLAZE);
		p.box(0,25,9,0,28,9,DARK);
		p.box(-w+1,24,10,w-1,24,10,BEAM);
		p.put(0,29,9,LIGHT);
		for (int s:SIGNS) p.box(s*(w-1),24,10,s*(w-1),27,10,OAK);
	}

	private static void stair(KingdomLot p,int y) {
		p.box(-1,y+8,-3,1,y+8,4,Blocks.AIR);
		for (int i=0;i<8;i++) {
			p.box(-1,y+i,4-i,1,y+i,4-i,DARK);
			for (int u=-1;u<=1;u++) p.stair(u,y+i+1,4-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			for (int s:SIGNS) {
				p.put(2*s,y+i+1,4-i,BEAM);
				p.stair(2*s,y+i+2,4-i,BRACE,Direction.NORTH);
			}
		}
		for (int s:SIGNS) {
			var rail=p.at(2*s,0,1);
			for (int v=-3;v<=5;v++) rail.across(v,y+9,0,Blocks.DARK_OAK_FENCE);
			p.put(s*2,y+9,-3,DARK);
			p.put(s*2,y+10,-3,Blocks.LANTERN);
		}
		for (int x=-1;x<=1;x++) p.across(x,y+9,5,Blocks.DARK_OAK_FENCE);
	}

	private static void countingHouse(KingdomLot p) {
		p.box(-9,1,-3,9,1,-3,BEAM);
		p.workstation(0,1,-3,Blocks.LECTERN);
		for (int s:SIGNS) {
			p.put(7*s,1,-3,Blocks.CARTOGRAPHY_TABLE);
			p.put(2*s,2,-3,Blocks.LANTERN);
			p.put(8*s,2,-3,Blocks.POTTED_FERN);
			p.box(4*s,1,-7,9*s,5,-7,Blocks.BOOKSHELF);
			p.box(4*s,3,-7,9*s,3,-7,DARK);
			p.box(10*s,1,-3,10*s,6,-3,BEAM);
			p.box(10*s,1,3,10*s,6,3,BEAM);
			p.box(9*s,6,-3,10*s,7,3,DARK);
			p.box(6*s,1,4,8*s,1,4,TIMBER);
			p.stair(7*s,1,5,BRACE,Direction.SOUTH);
			p.put(8*s,2,4,Blocks.LANTERN);
			p.box(19*s,1,-6,20*s,2,-4,s<0?Blocks.BARREL:Blocks.HAY_BLOCK);
			p.put(19*s,1,3,Blocks.CHEST);
		}
		p.box(-9,8,-2,9,8,2,Blocks.AIR);
		for (int u=-10;u<=10;u++) for (int s:SIGNS) p.across(u,9,3*s,Blocks.DARK_OAK_FENCE);
		for (int s:SIGNS) for (int v=-2;v<=2;v++) p.at(10*s,0,1).across(v,9,0,Blocks.DARK_OAK_FENCE);
		for (int u=-7;u<=7;u+=7) {
			p.box(u,13,0,u,15,0,Blocks.IRON_CHAIN);
			p.box(u-1,12,0,u+1,12,0,DARK);
			p.box(u,12,-1,u,12,1,DARK);
			for (int s:SIGNS) {
				p.hanging(u+s,11,0);
				p.hanging(u,11,s);
			}
		}
	}

	private static void files(KingdomLot p) {
		for (int s:SIGNS) {
			p.box(s*5,9,-7,s*12,11,-7,Blocks.BOOKSHELF);
			p.box(s*5,9,6,s*10,9,6,OAK);
			p.put(7*s,10,6,Blocks.POTTED_RED_TULIP);
			p.put(10*s,10,6,Blocks.LANTERN);
			p.box(8*s,17,-7,13*s,21,-7,Blocks.BOOKSHELF);
			p.box(8*s,19,-7,13*s,19,-7,DARK);
			p.box(7*s,17,-2,7*s,17,3,BEAM);
			p.put(7*s,17,-1,Blocks.CARTOGRAPHY_TABLE);
			p.put(7*s,18,3,Blocks.LANTERN);
			p.put(s*7,18,-2,Blocks.FLOWER_POT);
			p.box(19*s,17,-5,20*s,18,0,Blocks.BARREL);
			p.put(19*s,17,3,Blocks.CHEST);
			p.box(4*s,17,6,10*s,19,6,Blocks.BOOKSHELF);
			p.box(s*7,22,-6,s*7,22,6,BEAM);
			p.hanging(7*s,21,0);
		}
		p.box(-2,17,-5,2,17,-4,BEAM);
		p.put(-1,17,-4,Blocks.LOOM);
		p.put(2,18,-5,Blocks.POTTED_FERN);
		p.put(-2,18,-5,Blocks.LANTERN);
		p.box(-2,17,-1,2,17,2,Blocks.CARPET.red());
		p.box(-4,17,4,-4,21,5,Blocks.BOOKSHELF);
		p.put(4,17,4,Blocks.JUKEBOX);
	}
}
