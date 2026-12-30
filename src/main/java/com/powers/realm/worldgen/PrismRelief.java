package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Eight garden gates with independent stone feet and an open woodland margin. */
final class PrismRelief {
	private PrismRelief() {}

	private static final Block[] PETALS={WOOL.red(),WOOL.orange(),WOOL.yellow(),WOOL.lime(),
			WOOL.lightBlue(),WOOL.blue(),WOOL.magenta(),WOOL.white()};

	static void carve(KingdomCanvas c,int x,int z,int offset,int d,int spring,int hue,Block stone,Block glass) {
		int u=Math.abs(offset);
		// Behind the bow, trace just the obsidian edge. Stop before the two portal slices.
		if (u<=8 && (d==3 || d==4)) {
			int top=spring-2;
			Block trim=stone;
			if (u==8) c.box(x,1,z,x,top,z,trim);
			// Couple successive levels of the stepped vault at the outside of each rise.
			int rise=(u>1 && u%2==1?1:0)+(u>3?1:0)+(u>6?1:0);
			c.box(x,top,z,x,top+rise,z,trim);
		}
		if (u<=11 && d>=-2 && d<=4) FerryArches.masonry(c,x,z,offset,d,hue,PETALS[hue],glass);
		if (u>=7 && u<=11 && d>=-8 && d<=1) shoe(c,x,z,u,d);
		if (u>=4 && u<=8 && d>=-10 && d<=-2) treads(c,x,z,offset,d,hue,stone);
		if (u>=9 && u<=16 && d>=-8 && d<=0) garden(c,x,z,offset,d,hue,stone,glass);
		if (u>=12 && u<=16 && d>=0 && d<=6) meadow(c,x,z);
	}

	// Two low steps reach a seat in the arch foot. A recessed strip of planted
	// earth separates the bench from the road, even on diagonal approaches.
	private static void treads(KingdomCanvas c,int x,int z,int offset,int d,int hue,Block stone) {
		int u=Math.abs(offset);
		int dx=Integer.signum(x),dz=Integer.signum(z);
		boolean alongX=Math.abs(x)>Math.abs(z);
		Direction up=alongX?(dx>0?Direction.EAST:Direction.WEST):(dz>0?Direction.SOUTH:Direction.NORTH);
		int rise=Math.min(d+11,-1-d);
		if (u==4) {
			if (rise==1) return;
			c.put(x,0,z,MOSS_BLOCK);
			int bloom=offset<0?-8+hue%2:-5-hue%3;
			c.put(x,1,z,d==bloom || d==bloom+1 ? Blocks.DANDELION :
					d==-9 && bloom> -7 ? OXEYE_DAISY : rise==4 ? AZALEA_LEAVES : SHORT_GRASS);
			return;
		}
		c.put(x,0,z,POLISHED_TUFF);
		if (rise>=2) c.put(x,1,z,STONE_BRICKS);
		if (rise<=2) c.stair(x,rise,z,Blocks.STONE_BRICK_STAIRS,d< -6?up:up.getOpposite());
		else {
			c.put(x,2,z,u==5 && d== -6?CHISELED_STONE_BRICKS:POLISHED_ANDESITE);
			if (u==6) c.stair(x,3,z,Blocks.SPRUCE_STAIRS,Math.min(Math.abs(x),Math.abs(z))>12 ? up : alongX?
					(z>0?Direction.SOUTH:Direction.NORTH):(x>0?Direction.EAST:Direction.WEST));
			if (u==7) c.put(x,3,z,d== -6?stone:STONE_BRICKS);
		}
	}

	// Two diverging toes meet the bow, then taper into a stone heel behind it.
	private static void shoe(KingdomCanvas c,int x,int z,int u,int d) {
		int distance=Math.abs(d+4);
		int spread=(distance+1)/2;
		int width=Math.abs(u-9);
		if (distance>=3 ? width!=spread : width>1) return;
		int top=Math.min(7-distance, u==8?3:u==9?5:7);
		if (top<1) return;
		for (int y=1;y<=top;y++) c.put(x,y,z,y==top ? POLISHED_ANDESITE :
				y==1 ? TUFF_BRICKS : y==3 && u==9 ? CHISELED_STONE_BRICKS :
				y==4 && u==10 ? Blocks.SMOOTH_STONE : stonework(x,y,z));
		if (distance>1) c.put(x,top+1,z,STONE_BRICK_SLAB);
		else if (u==10 && d==-4) c.put(x,top+1,z,Blocks.MOSS_CARPET);
	}

	private static void meadow(KingdomCanvas c,int x,int z) {
		double swale=RealmLandscape.noise(x+8,z-11,4);
		int seed=RealmLandscape.hash(x,z);
		c.put(x,0,z,swale<-.25?MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (seed%7==0) c.put(x,1,z,OXEYE_DAISY);
		else if (swale>.05 && seed%3!=0) {
			c.put(x,1,z,Blocks.TALL_GRASS);
			c.state(x,2,z,Blocks.TALL_GRASS.defaultBlockState()
					.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		} else if (seed%4!=0) c.put(x,1,z,SHORT_GRASS);
	}

	private static Block stonework(int x,int y,int z) {
		double moss=RealmLandscape.noise(x+y/3,z-y,5)+.2*RealmLandscape.noise(x,z+y,2);
		return moss>.43 ? MOSSY_COBBLESTONE : moss>.12 ? Blocks.MOSSY_STONE_BRICKS :
				y>=4 ? POLISHED_ANDESITE : moss<-.26 ? POLISHED_TUFF : STONE_BRICKS;
	}

	// A different piece of leaded glass above each gate garden. The front layer carries
	// the colour, the lamps sit behind the glass, and the leaves fold back onto a living stalk.
	// Read from the top down. P = petal, W = highlight, o = lens, + = calyx.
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
			if (u<12) return;
			c.put(x,0,z,MOSS_BLOCK);
			int heart=offset<0?12+FORK[hue]%3:14+HEIGHT[hue]%2;
			boolean flower=Math.abs(u-heart)+(d==-8?1:0)<=1;
			if (d==-6 && u<15) {
				c.put(x,1,z,AZALEA_LEAVES);
				if (u==heart || u==13) c.put(x,2,z,seed%3==0 ? FLOWERING_AZALEA_LEAVES : OAK_LEAVES);
			} else if (flower) c.put(x,1,z,Blocks.DANDELION);
			else if (u==12 || d==-7) c.put(x,1,z,Blocks.FERN);
			else c.put(x,1,z,seed%4==0 ? OXEYE_DAISY : SHORT_GRASS);
			return;
		}
		if (d==0 || d== -1) return;
		boolean west = offset < 0;
		int high = HEIGHT[hue] + (west ? 0 : -4);
		int fork = FORK[hue] + (west ? 0 : -2);
		int col = west ? u-10 : 15-u;
		if (col < 0 || col >= 7) return;
		for (int y = 1; y <= high+4; y++) {
			int bend = y < fork-1 ? 2 : y < fork+3 ? 3 : y < high-4 ? 4 : 3;
			int shift = y == fork-1 || y == fork+3 || y == high-4 ? 1 : 0;
			if (d >= -3 && y <= high && Math.abs(col-bend) <= shift)
				c.put(x,y,z,d==-2 ? Blocks.OAK_WOOD : OAK_LEAVES);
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
