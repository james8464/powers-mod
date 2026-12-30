package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.BIRCH_LOG;
import static net.minecraft.world.level.block.Blocks.BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.BLUE_ICE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LAVA;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF_STAIRS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_STAIRS;
import static net.minecraft.world.level.block.Blocks.WATER;
import static net.minecraft.world.level.block.Blocks.WHITE_TULIP;

/** A fault in the chalk north of the Yellow camp. Positive depth runs north
 * under the ridge. Heights here are world heights, including the lantern. */
public final class BirchHollow {
	private static final int X=-326, Z=-120;
	public static final BlockPos MOUTH=new BlockPos(ColourKingdom.YELLOW.x()+X,81,ColourKingdom.YELLOW.z()+Z);
	public static final BlockPos DOCK=MOUTH.north(45).below(22);
	public static final BlockPos LAMP=DOCK.north(31).above(4), ANCHOR=LAMP.above();
	private static final Block CAP=CHISELED_COPPER.waxed().weathered(), SCREEN=COPPER_GRATE.waxed().weathered();
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block ROCK=SMOOTH_BASALT;
	private static final int[] BOTH={-1,1};

	private BirchHollow() {}

	static boolean reserved(int x,int z) {
		return x>=X-16 && x<=X+18 && z<=Z+15 && z>=Z-6
				|| x>=X-3 && x<=X+14 && z<=Z-21 && z>=Z-39;
	}

	static void paint(KingdomCanvas city) {
		if (!city.near(X-14,Z-83,X+15,Z+15)) return;
		var c=new KingdomCanvas(city.index,city.minX-X,Z-city.minZ-15,
				(x,y,d,s)->city.state(X+x,y-RealmLandscape.FLOOR,Z-d,s));
		for (int d=Math.max(0,c.minZ);d<=Math.min(82,c.minZ+15);d++) {
			int l=edge(d,-1),r=edge(d,1);
			for (int x=Math.max(l-1,c.minX);x<=Math.min(r+1,c.minX+15);x++) {
				int gap=Math.min(x-l,r-x);
				int floor=d<28?tread(d):59;
				int roof=vault(d,gap);
				if (gap<0) {
					wall(c,x,d,floor,roof);
					continue;
				}
				c.box(x,floor+1,d,x,roof-1,d,AIR);
				c.put(x,roof,d,d<5?MOSS_BLOCK:d>47?DEEPSLATE:d<25?ANDESITE:TUFF);
				if (d<28) descent(c,x,d,floor,gap);
				else if (d<=45) basin(c,x,d,gap);
				else channel(c,x,d,gap);
			}
		}
		if (c.near(-14,-15,15,5)) copse(c);
		if (c.near(-11,0,11,45)) {
			ribbons(c);
			roots(c);
			spring(c);
			quay(c);
		}
		if (c.near(-10,46,10,83)) tunnel(c);
	}

	// The walker passes the first birch on the right and comes back under
	// its crown on the lip of the hollow. The lower bank opens to the west.
	private static final int[] PATH={86,86,85,84,83,82,81,80,80,80,81,81,81,81};
	private static final int[] TURN={2,2,2,1,1,0,0,-1,-1,-1,0,0,0,0};

	private static int grass(int x,int d) {
		int rise=d<=-12?0:d>=-3?Math.min(4,Math.max(0,Math.abs(x)-2)):
				x>=3?Math.min(3,x-2):x<=-5?-1:0;
		if (d>=-3 && x<0) rise=Math.min(1,rise);
		return PATH[d+14]+rise;
	}

	private static void copse(KingdomCanvas c) {
		for (int d=-14;d<0;d++) {
			int reach=d<=-12?8:d<-4?11:10;
			for (int x=-reach;x<=reach;x++) {
				if (!c.near(x,d,x,d)) continue;
				int y=grass(x,d), across=Math.abs(x-TURN[d+14]);
				c.box(x,73,d,x,y-2,d,STONE);
				c.put(x,y-1,d,DIRT);
				Block top=across==0?d<-8?COARSE_DIRT:GRAVEL:GRASS_BLOCK;
				if (x<-3 && d>=-7 && d<=-3 || x>4 && d>=-5 && d<=-2) top=MOSS_BLOCK;
				c.put(x,y,d,top);
				c.box(x,y+1,d,x,92,d,AIR);
			}
		}
		birch(c,-6,-7,8,-1);
		birch(c,7,-4,10,1);
		birch(c,9,-10,7,-1);
		birch(c,-4,-2,6,1);
		for (int[] tuft:new int[][]{{-8,-5},{-5,-6},{-3,-4},{-4,-10},{5,-9},{6,-4},{9,-7},{4,-3}}) {
			int x=tuft[0], d=tuft[1];
			c.put(x,grass(x,d)+1,d,d==-4?WHITE_TULIP:FERN);
			c.put(x,grass(x,d-1)+1,d-1,SHORT_GRASS);
		}
		c.box(-3,81,-1,-2,83,-1,ANDESITE);
		c.put(-2,84,-1,MOSS_BLOCK);
		c.stair(-1,85,-1,MOSSY_COBBLESTONE_STAIRS,NORTH);
		c.box(2,82,-1,3,84,-1,TUFF);
		c.box(2,85,-1,3,85,-1,MOSS_BLOCK);
		c.put(2,86,-1,FERN);
		c.box(-2,85,0,2,85,0,ROOTED_DIRT);
		c.put(2,84,0,HANGING_ROOTS);
		c.put(-2,84,0,SEA_LANTERN);
	}

	private static void birch(KingdomCanvas c,int x,int d,int height,int lean) {
		int y=grass(x,d), top=y+height;
		c.box(x,y+1,d,x,top,d,BIRCH_LOG);
		c.put(x+lean,top-3,d,BIRCH_WOOD);
		c.box(x+2*lean,top-3,d,x+2*lean,top-2,d,BIRCH_LOG);
		c.put(x,top-1,d-1,BIRCH_WOOD);
		c.put(x,y,d,ROOTED_DIRT);
		c.box(x-lean,top-2,d-2,x-lean,top,d-1,BIRCH_LEAVES);
		for (int i=-3;i<=4;i++) for (int k=-3;k<=3;k++) {
			int r=i*i+k*k, branch=(i-2)*(i-2)+(k-1)*(k-1);
			if (r>8 && branch>4 || i==0 && k==0) continue;
			int a=x+i*lean,b=d+k;
			int lo=branch<=2?top-2:top-1;
			int hi=r<=2?top+1:r<=5?top:top-1;
			if (r>8) hi=top-2;
			if (i==2 && k==0) lo=top-1;
			if (i==0 && k==-1) lo=top;
			c.box(a,lo,b,a,hi,b,BIRCH_LEAVES);
		}
		c.put(x,top+1,d,BIRCH_LEAVES);
		if (height>7) c.box(x+3*lean,top-3,d+1,x+3*lean,top-2,d+1,BIRCH_LEAVES);
	}

	private static int centre(int d) {
		if (d==8 || d==19) return 1;
		return d>=9 && d<=18 ? 2 : 0;
	}

	private static int tread(int d) {
		if (d<=8) return 81-Math.max(0,d-1);
		if (d<=19) return 74-Math.max(0,d-11);
		return 66-Math.max(0,d-21);
	}

	private static final int[] WEST_BANK={6,7,7,7,8,8,9,9,9,8,9,10,10,9,8,8,9,9,8,7,6};
	private static final int[] EAST_BANK={5,6,7,8,8,9,10,10,10,9,9,8,7,8,8,9,9,8,7,7,6};

	private static int edge(int d,int s) {
		if (d<25) {
			int span=d<3?2:d<7?3:d<11?4:d<16?3:d<20?4:5;
			if (s<0 && d>=13 && d<=16 || s>0 && d>=21 && d<=23) span++;
			return centre(d)+s*span;
		}
		if (d<=45) return s*(s<0?WEST_BANK:EAST_BANK)[d-25];
		boolean bay=s<0?d>=55 && d<=62:d>=64 && d<=67;
		return s*(d>=72?d<=79?8:6:bay?8:6);
	}

	private static int vault(int d,int gap) {
		int dome=d<3?85:d<8?84:d<13?82:d<20?80:d<25?82:d<40?85:d<45?79:
				d<49?73:d<54?68:d<71?65:d<80?72:68;
		int foot=d<28?tread(d):59;
		int arch=d>=25 && d<=46?Math.max(0,5-gap)*2:Math.max(0,3-gap);
		return Math.max(foot+4,dome-arch);
	}

	private static void wall(KingdomCanvas c,int x,int d,int floor,int roof) {
		int seam=65+(int)Math.round(3*RealmLandscape.noise(x+57,d,8)+1.2*RealmLandscape.noise(d,x+9,3));
		for (int y=floor-1;y<=roof+1;y++) {
			Block stone=d>48?y<=60?POLISHED_DEEPSLATE:y==seam?TUFF:DEEPSLATE:
					y<=58?OBSIDIAN:y<=seam?ROCK:y<=seam+2?ANDESITE:y<=73?TUFF:y<=78?DIORITE:CALCITE;
			if (d<=3 && y>83) stone=MOSS_BLOCK;
			c.put(x,y,d,stone);
		}
	}

	private static void descent(KingdomCanvas c,int x,int d,int y,int gap) {
		int w=Math.abs(x-centre(d));
		c.put(x,y-1,d,TUFF);
		boolean flight=d>=1 && d<=7 || d>=11 && d<=18 || d>=21;
		if (w<=1 && flight) c.stair(x,y,d,d<=7?MOSSY_COBBLESTONE_STAIRS:d<=18?ANDESITE_STAIRS:TUFF_STAIRS,SOUTH);
		else c.put(x,y,d,w<=1?ANDESITE:w==2?MOSS_BLOCK:TUFF);
		if (gap==0 && d>2) {
			c.put(x,y+1,d,d<=10?MOSS_BLOCK:ANDESITE);
			if (d==5 || d==14 || d==21 || d==24) c.put(x,y+2,d,SEA_LANTERN);
		}
	}

	// Separate molten pockets wind around the landing stones. Recessed clear
	// blocks over just these pockets complete a continuous lower recovery floor.
	// No dry wood or foliage shares the hot space beneath it.
	private static final String[] BASIN={
			"..~~..~....",
			".~~~.~~~...",
			"~~oo~~.~...",
			".~ooo~~~...",
			".~~.~~~....",
			"....~~.~~~.",
			"~~~..oo~~..",
			".~~~.ooo.~~",
			"..~~.~~~.~~",
			"~~~...~~~~.",
			".~~~~.~oo~~",
			"...~~~.ooo.",
			".~~..~~~.~.",
			"..~~~~..~~."
	};

	private static void basin(KingdomCanvas c,int x,int d,int gap) {
		if (d==28 || d>=43 || Math.abs(x)>5) {
			c.put(x,59,d,gap==0?ROCK:MOSSY_COBBLESTONE);
			if (gap==0 && Math.abs(x)>6) c.box(x,60,d,x,61,d,TUFF);
			return;
		}
		char tile=BASIN[d-29].charAt(x+5);
		c.put(x,54,d,OBSIDIAN);
		if (tile=='~') {
			c.put(x,55,d,LAVA);
			c.box(x,56,d,x,57,d,AIR);
			c.put(x,58,d,GLASS);
			c.put(x,59,d,AIR);
		} else {
			c.box(x,55,d,x,57,d,ROCK);
			c.put(x,58,d,tile=='o'?TUFF:x<0?OBSIDIAN:BLACKSTONE);
			c.put(x,59,d,tile=='o'?MOSS_BLOCK:AIR);
		}
	}

	private static void spring(KingdomCanvas c) {
		// The slice of daylight over the spring opens to the sky. Every
		// vertical line through the opening ends in three blocks of source water.
		for (int d=28;d<=32;d++) for (int x=4;x<=6;x++) {
			c.put(x,55,d,PRISMARINE);
			c.box(x,56,d,x,58,d,WATER);
			c.box(x,59,d,x,66,d,AIR);
			boolean cut=x==5 || x==6 && d>=29 && d<=31;
			if (cut) c.box(x,67,d,x,114,d,AIR);
		}
		c.box(7,66,28,7,79,30,PACKED_ICE);
		c.box(7,73,30,7,82,31,CALCITE);
		c.box(4,76,30,4,83,32,CALCITE);
		c.box(4,80,28,4,86,30,PACKED_ICE);
		c.put(4,75,31,BLUE_ICE);
		c.box(7,70,31,7,76,31,BLUE_ICE);
		c.box(6,73,32,7,82,32,PACKED_ICE);
		c.put(6,72,32,SEA_LANTERN);
		c.box(4,71,27,6,72,27,CALCITE);
		c.put(5,70,27,PACKED_ICE);
	}

	// Mineral seams split and rejoin through the root mats. Each tuple is
	// side, depth, lower end, length and lean of one exposed lantern seam.
	private static final int[][] SEAMS={
		{-1,4,80,3,1},{1,7,77,4,-1},{-1,10,76,5,-1},{1,14,72,5,1},
		{-1,17,70,7,1},{1,20,68,6,-1},{-1,23,64,9,-1},{1,25,63,10,1},
		{-1,28,62,11,1},{1,34,62,12,1},{-1,36,61,13,-1},{1,39,62,10,-1},
		{-1,42,64,9,1},{1,43,63,8,-1}
	};

	private static void ribbons(KingdomCanvas c) {
		for (int[] seam:SEAMS) for (int h=0;h<seam[3];h++) {
			int s=seam[0],d=seam[1]+seam[4]*(h/4),y=seam[2]+h,x=edge(d,s);
			if (y>=vault(d,0)) continue;
			c.put(x+s,y,d,MOSS_BLOCK);
			c.put(x,y,d,h==2 || h==7?FLOWERING_AZALEA_LEAVES:SEA_LANTERN);
			if (h==1 || h==3 || h==7) {
				int side=d-seam[4],a=edge(side,s);
				c.put(a,y,side,AZALEA_LEAVES);
				if (h==3) c.put(a-s,y,side,AZALEA_LEAVES);
			}
		}
		c.box(-5,67,24,-4,69,24,AZALEA_LEAVES);
		c.box(-5,69,25,-5,71,26,AZALEA_LEAVES);
		c.box(-7,65,33,-7,67,35,FLOWERING_AZALEA_LEAVES);
		c.box(-8,67,33,-8,71,33,AZALEA_LEAVES);
		c.box(-8,71,33,-6,71,33,AZALEA_LEAVES);
		c.box(7,65,39,8,66,40,AZALEA_LEAVES);
		c.put(7,64,39,FLOWERING_AZALEA_LEAVES);
	}

	// The old tree above the fault has followed the damp shelf downhill.
	// Pale splinters of chalk project through the mat as it breaks apart.
	private static void roots(KingdomCanvas c) {
		c.box(-2,79,15,0,81,17,ROOTED_DIRT);
		c.box(-2,77,16,-1,79,16,BIRCH_WOOD);
		c.box(-1,77,16,1,77,16,BIRCH_WOOD);
		c.box(1,76,16,2,77,16,AZALEA_LEAVES);
		c.box(1,77,16,2,77,16,BIRCH_WOOD);
		c.put(2,76,16,BIRCH_WOOD);
		c.put(2,75,16,HANGING_ROOTS);
		c.box(-3,76,17,-1,78,18,AZALEA_LEAVES);
		c.box(-4,76,18,-2,77,19,FLOWERING_AZALEA_LEAVES);
		c.box(-4,73,18,-4,75,18,AZALEA_LEAVES);
		c.box(-6,73,26,-5,77,28,MOSS_BLOCK);
		c.box(-5,75,27,-3,81,27,ROOTED_DIRT);
		c.box(-6,72,27,-3,74,27,BIRCH_WOOD);
		c.box(-3,72,27,-3,72,30,BIRCH_WOOD);
		c.box(-4,71,29,-3,73,30,AZALEA_LEAVES);
		c.box(-5,70,29,-5,72,31,AZALEA_LEAVES);
		c.box(-5,67,30,-5,69,30,FLOWERING_AZALEA_LEAVES);
		c.put(-3,71,29,ROOTED_DIRT);
		c.put(-3,70,29,HANGING_ROOTS);
		c.box(-2,80,37,2,85,39,CALCITE);
		c.box(-3,79,37,1,81,38,DIORITE);
		c.box(-1,75,37,0,80,37,CALCITE);
		c.put(-1,74,37,SEA_LANTERN);
		c.box(2,78,38,2,81,40,AZALEA_LEAVES);
		c.box(1,78,40,4,79,41,AZALEA_LEAVES);
		c.box(3,75,40,3,77,40,FLOWERING_AZALEA_LEAVES);
	}

	private static void quay(KingdomCanvas c) {
		c.box(-4,59,43,4,59,45,POLISHED_TUFF);
		c.box(-2,59,43,2,59,44,MOSSY_STONE_BRICKS);
		c.box(-4,59,45,4,59,45,STRIPPED_BIRCH_WOOD);
		c.put(0,59,45,CHISELED_TUFF_BRICKS);
		for (int s:BOTH) {
			c.put(3*s,59,44,BRASS);
			c.put(4*s,60,45,STRIPPED_BIRCH_WOOD);
			c.put(4*s,61,45,LANTERN);
		}
	}

	private static void channel(KingdomCanvas c,int x,int d,int gap) {
		int a=Math.abs(x);
		if (a<=3 && d<=80) {
			c.put(x,55,d,d==46 || d==76?PRISMARINE:BLACKSTONE);
			c.box(x,56,d,x,58,d,WATER);
			c.put(x,59,d,AIR);
		} else {
			c.put(x,59,d,a==4?POLISHED_DEEPSLATE:TUFF);
			if (a==4 && (d==51 || d==65 || d==78)) c.stair(x,59,d,POLISHED_TUFF_STAIRS,x>0?EAST:WEST);
			if (gap==0 && a>6) c.box(x,60,d,x,61,d,ROCK);
		}
	}

	private static void tunnel(KingdomCanvas c) {
		// The first band hangs low over the bow. A second ring is visible
		// in the dark from the same mooring, just above both passengers.
		for (int d:new int[]{49,72}) {
			for (int x=-6;x<=6;x++) {
				int a=Math.abs(x),y=a>=5?63:a>=3?64:65;
				c.box(x,y,d,x,69,d,PRISMARINE);
				c.put(x,y,d,a==1 || a==4?SEA_LANTERN:CAP);
				c.put(x,y+1,d,SEA_LANTERN);
			}
			for (int s:BOTH) {
				c.box(6*s,59,d,6*s,64,d,DARK_PRISMARINE);
				c.box(6*s,60,d,6*s,62,d,SEA_LANTERN);
				c.box(6*s,65,d-1,6*s,66,d,AZALEA_LEAVES);
				c.put(5*s,65,d-1,FLOWERING_AZALEA_LEAVES);
			}
		}
		// This face catches the first light from the hollow. The far arch
		// is bare stone, where the growth no longer reaches.
		c.box(-5,65,48,-3,67,48,AZALEA_LEAVES);
		c.box(-3,67,48,2,68,48,FLOWERING_AZALEA_LEAVES);
		c.box(-1,66,48,1,66,48,AZALEA_LEAVES);
		c.box(2,66,48,4,67,48,AZALEA_LEAVES);
		c.box(4,64,48,5,65,48,BIRCH_LEAVES);
		c.put(-4,65,48,SEA_LANTERN);
		c.put(2,67,48,SEA_LANTERN);
		c.put(4,65,48,SEA_LANTERN);
		for (int d:new int[]{55,62,67}) {
			int s=d==62?1:-1;
			c.box(6*s,60,d,6*s,63,d,POLISHED_BASALT);
			c.put(6*s,61,d,SCREEN);
			c.put(6*s,62,d,IRON_BARS);
			c.put(6*s,63,d,BRASS);
		}
		c.box(-3,58,81,3,59,81,DARK_PRISMARINE);
		c.box(-7,68,76,7,68,76,POLISHED_DEEPSLATE);
		for (int s:BOTH) {
			c.box(7*s,59,76,7*s,70,76,DARK_PRISMARINE);
			c.box(7*s,62,76,7*s,65,76,PRISMARINE_BRICKS);
			c.put(7*s,64,76,SEA_LANTERN);
			c.box(5*s,67,76,6*s,67,76,CAP);
			c.put(6*s,66,76,PRISMARINE);
			c.put(5*s,69,76,BRASS);
		}
		c.box(0,65,76,0,67,76,IRON_CHAIN);
		c.put(0,64,76,CAP);
		c.put(0,63,76,SEA_LANTERN);
		c.box(-3,60,83,3,65,83,DEEPSLATE_TILES);
		c.put(0,62,83,CAP);
	}
}
