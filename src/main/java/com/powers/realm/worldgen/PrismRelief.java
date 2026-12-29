package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The eight ferry doors set into one pale curtain wall. The raised gardens and carved
 * stems leave an open arcade between neighbouring colours, all the way to the village. */
final class PrismRelief {
	private PrismRelief() {}

	private static final Block[] PETALS={WOOL.red(),WOOL.orange(),WOOL.yellow(),WOOL.lime(),
			WOOL.lightBlue(),WOOL.blue(),WOOL.magenta(),WOOL.white()};

	static void carve(KingdomCanvas c,int x,int z,int offset,int d,int spring,int hue,Block stone,Block glass) {
		int u=Math.abs(offset);
		if (u<9) {
			// Three offset orders. A continuous coloured lining hides the sides of the obsidian frame.
			if(d< -3 || d>7) return;
			int under=spring+Math.max(0,1-d);
			if(d>=0) {
				c.box(x,under,z,x,31,z,STONE_BRICKS);
				c.put(x,under,z,d==0 || d==3 ? POLISHED_ANDESITE : ANDESITE);
				if (d>=4 && d<=6) c.put(x,spring-1,z,stone);
			} else {
				c.box(x,under,z,x,under+2,z,d==-2 ? POLISHED_ANDESITE : SMOOTH_STONE);
				c.put(x,under+3,z,STONE_BRICK_SLAB);
			}
			if (d==4 || d==3) c.put(x,spring-2,z,d==4 ? stone : glass);
			if (u==8 && d>=-2) {
				c.box(x,1,z,x,under,z,d==3 ? glass : d==4 ? stone : d==-1 ? SMOOTH_STONE : STONE_BRICKS);
				c.box(x,1,z,x,3,z,TUFF_BRICKS);
			}
			if (d==-3 && u<=1) {
				c.box(x,26,z,x,29,z,CHISELED_STONE_BRICKS);
				c.put(x,27,z,u==0 ? SEA_LANTERN : stone);
			}
		} else if (u>=17) {
			if(d<0 || d>7) return;
			int arch=16-Math.max(0,20-u)*2;
			c.box(x,arch,z,x,31,z,STONE_BRICKS);
			c.put(x,arch,z,d%3==0 ? POLISHED_ANDESITE : MOSSY_STONE_BRICKS);
			if (d==0 || d==7) for(int y=arch+2;y<=30;y++) {
				c.put(x,y,z,stonework(x,y,z));
			}
		} else {
			int face=u==9 || u==16 ? -3 : u==10 || u==15 ? -2 : 0;
			if (d>=face && d<=7) {
				c.box(x,1,z,x,31,z,STONE_BRICKS);
				c.box(x,1,z,x,3,z,TUFF_BRICKS);
				if (d==face || d==7) for(int y=3;y<=30;y++) {
					c.put(x,y,z,face==-3 ? SMOOTH_STONE : stonework(x,y,z));
				}
				if (d==face && u==9) {
					c.box(x,6,z,x,24,z,POLISHED_ANDESITE);
					c.put(x,25,z,SEA_LANTERN);
				}
				if (d==face && u==16) c.box(x,11,z,x,27,z,POLISHED_ANDESITE);
			}
			if(d<face && d>=face-2 && u<=10) {
				c.box(x,1,z,x,3+face-d,z,POLISHED_TUFF);
				c.put(x,4+face-d,z,STONE_BRICK_SLAB);
			}
		}
		if(d>=-1 && d<=8) {
			c.put(x,30,z,ANDESITE);
			c.put(x,31,z,STONE_BRICKS);
			c.put(x,32,z,d<=0 || d>=7 ? POLISHED_ANDESITE : SMOOTH_STONE);
			if (d==0 || d==7) {
				c.put(x,33,z,STONE_BRICK_SLAB);
				if (u%4<2) {
					c.box(x,33,z,x,34,z,STONE_BRICKS);
					c.put(x,35,z,STONE_BRICK_SLAB);
				}
			}
		}
		if(u>=9 && u<=16 && d>=-8 && d<=0) {
			garden(c,x,z,offset,d,hue,stone,glass);
		}
	}

	private static Block stonework(int x,int y,int z) {
		double moss=RealmLandscape.noise(x+y/3,z-y,5)+.2*RealmLandscape.noise(x,z+y,2);
		if (y<8) return moss>.28?MOSSY_COBBLESTONE:moss<-.26?POLISHED_TUFF:TUFF_BRICKS;
		if (moss>.48) return MOSSY_STONE_BRICKS;
		if (y<14) return moss<-.2?ANDESITE:STONE_BRICKS;
		return moss<-.3?POLISHED_DIORITE:moss<.24?SMOOTH_STONE:STONE_BRICKS;
	}

	// A different piece of leaded glass above each gate garden. The front layer carries
	// the colour, the lamps sit behind the glass, and the leaves return into the stone.
	// Read from the parapet down. P = petal, W = highlight, o = lens, + = calyx.
	private static final String[][] WINDOWS = {
			// Emberwatch, fire lily
			{"...P...", "...W.P.", ".P.W.P.", ".WPPPWP", "PWPooWP", ".PPoPP.", "..WPP..", "..++..."},
			// Coppercross, bell flower
			{"..++...", "..P+PP.", ".PWPPW.", ".WPooP.", ".WPoPP.", "PPPPWPP", "...o...", "...W..."},
			// Sunspire, sun wheel
			{"...W...", ".P.P.P.", "..WWW..", "WPWoWPW", "..WWW..", ".P.P.P.", "...W...", "...+..."},
			// Elderbough, oak leaf
			{"...PP..", "..PWW..", ".PWoWP.", "..PoPP.", "PPWoWPP", ".PP+PP.", "..++...", "..+...."},
			// Tidehaven, breaking wave
			{".......", "...WWP.", "..WPPPW", ".WPo..W", ".WP....", "WPPW..P", "WPoWWPP", "PPPPPP."},
			// Nightglass, crescent
			{"...PPP.", "..PW...", ".PW....", ".Po..o.", ".Po....", ".PWP...", "..PPPP.", "...WP.."},
			// Irisfall, three-petalled iris
			{"...W...", "..PWP..", "P.PoP.P", "WWPoPWW", ".WPPPWP", "...+...", "..W+W..", ".P.+.P."},
			// Heartway, crossed oars
			{"WW...WW", "WP...PW", ".PP.PP.", "..PoP..", "...o...", "..P.P..", ".P...P.", "W.....W"}
	};

	private static final String[] BUD = {"..P.P..", "..WPW..", "..PoP..", "...+..."};
	private static final String[] SHOOT = {"...+..+", "++.+.++", ".+++.++", "..+++..", "...+..."};
	private static final int[] HEIGHT = {21, 23, 20, 22, 24, 21, 23, 20};
	private static final int[] FORK = {11, 10, 9, 11, 13, 8, 12, 9};

	private static void garden(KingdomCanvas c,int x,int z,int offset,int d,int hue,Block stone,Block glass) {
		int u=Math.abs(offset), seed=RealmLandscape.hash(x,z);
		if(d < -5) {
			c.put(x,0,z,MOSS_BLOCK);
			c.put(x,1,z,d==-6 ? AZALEA_LEAVES : seed%4==0 ? OXEYE_DAISY : SHORT_GRASS);
			if(d==-6 && u!=16) c.put(x,2,z,seed%6==0 ? FLOWERING_AZALEA_LEAVES : OAK_LEAVES);
			return;
		}
		if (d==0) return;
		boolean west = offset < 0;
		int high = HEIGHT[hue] + (west ? 0 : -4);
		int fork = FORK[hue] + (west ? 0 : -2);
		int col = west ? u-10 : 15-u;
		if (col < 0 || col >= 7) return;
		for (int y = 1; y <= high+4; y++) {
			int bend = y < fork-1 ? 2 : y < fork+3 ? 3 : y < high-4 ? 4 : 3;
			int shift = y == fork-1 || y == fork+3 || y == high-4 ? 1 : 0;
			if (d >= -3 && y <= high && Math.abs(col-bend) <= shift)
				c.put(x,y,z,d==-1 ? MOSS_BLOCK : OAK_LEAVES);
			// New leaves curl towards the opening. Only one high window per destination.
			char cut = cell(SHOOT, fork+1-y, col);
			if (cut=='.') cut=cell(SHOOT, high-2-y, 6-col);
			if (cut=='+' && d>=-4) c.put(x,y,z,d==-4 ? AZALEA_LEAVES : MOSS_BLOCK);
			char petal = cell(west ? WINDOWS[hue] : BUD, high+(west ? 4 : 2)-y, col);
			if (petal=='.' && west) petal=cell(BUD,fork+4-y,col+1);
			if (petal=='.' || d==-5 && petal!='o') continue;
			Block face = switch (petal) {
				case 'o' -> d==-5 ? glass : SEA_LANTERN;
				case '+' -> MOSS_BLOCK;
				case 'W' -> d==-4 ? PETALS[hue] : stone;
				default -> stone;
			};
			c.put(x,y,z,face);
		}
	}

	private static char cell(String[] pattern, int row, int col) {
		return row < 0 || row >= pattern.length || col < 0 || col >= 7 ? '.' : pattern[row].charAt(col);
	}
}
