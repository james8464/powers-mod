package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The white savanna. Each group faces a particular opening in the meadow. */
final class BeyondGroves {
	private enum Form { ANCIENT, FORK, SAIL, SCAR, BOW, SPIRE, YOUNG, SNAG, FALL }
	private record Tree(int x, int z, int turn, Form form) {}

	private static final Tree[] WOOD = {
		// East. Look through the old acacia's fork at the river bend. The open strip
		// between the next two groups also gives a way down to the water.
		new Tree(49,1988,1,Form.ANCIENT), new Tree(61,1981,3,Form.BOW),
		new Tree(42,1975,3,Form.YOUNG), new Tree(65,1988,0,Form.FALL),
		new Tree(79,1980,2,Form.SPIRE), new Tree(75,1968,1,Form.FORK),
		new Tree(51,1958,2,Form.SAIL), new Tree(60,1955,0,Form.SNAG),
		new Tree(45,1944,0,Form.SCAR), new Tree(72,1946,0,Form.YOUNG),
		new Tree(63,1936,1,Form.SPIRE), new Tree(79,1929,0,Form.SAIL),
		new Tree(55,2018,0,Form.FORK), new Tree(43,2013,2,Form.YOUNG),
		new Tree(75,2015,1,Form.SAIL), new Tree(69,2027,2,Form.SCAR),
		new Tree(89,2029,0,Form.SPIRE), new Tree(63,2035,0,Form.FALL),

		// West. A dead trunk on the near lip, then two ages of growth round an
		// oval of clear turf. The taller trees stand behind it as seen on arrival.
		new Tree(-34,2012,3,Form.SCAR), new Tree(-32,1999,2,Form.FALL),
		new Tree(-42,1991,1,Form.FORK), new Tree(-34,1978,1,Form.BOW),
		new Tree(-52,1981,2,Form.SPIRE), new Tree(-70,1993,0,Form.SAIL),
		new Tree(-60,2008,3,Form.ANCIENT), new Tree(-65,2022,3,Form.YOUNG),
		new Tree(-54,2034,1,Form.SNAG), new Tree(-42,2031,0,Form.SAIL),
		new Tree(-30,2039,1,Form.YOUNG), new Tree(-58,2047,1,Form.BOW),
		new Tree(-47,2057,3,Form.FORK), new Tree(-64,2063,0,Form.SPIRE),

		// South. Two shoulders, with a view between them to the high spine.
		new Tree(29,2034,0,Form.BOW), new Tree(35,2045,0,Form.SPIRE),
		new Tree(49,2049,3,Form.SNAG), new Tree(47,2062,2,Form.ANCIENT),
		new Tree(30,2070,3,Form.SAIL), new Tree(59,2068,1,Form.YOUNG),
		new Tree(-15,2072,2,Form.FORK), new Tree(-24,2083,1,Form.SCAR),
		new Tree(-12,2087,3,Form.YOUNG), new Tree(-41,2089,2,Form.SAIL),
		new Tree(30,2088,1,Form.SPIRE), new Tree(64,2082,2,Form.BOW),
		new Tree(46,2086,2,Form.ANCIENT), new Tree(82,2092,3,Form.FORK),
		new Tree(93,2103,0,Form.YOUNG), new Tree(-80,2176,3,Form.SAIL),
		new Tree(-92,2184,2,Form.SCAR), new Tree(104,2182,0,Form.SPIRE),
		new Tree(-74,2123,0,Form.ANCIENT), new Tree(-88,2117,3,Form.SCAR),
		new Tree(-93,2130,1,Form.SPIRE), new Tree(-69,2138,2,Form.YOUNG),
		new Tree(88,2190,1,Form.BOW), new Tree(109,2167,3,Form.FORK),

		// Breaks along the north walk and the far shore. No continuous tree wall.
		new Tree(32,1916,1,Form.FORK), new Tree(42,1903,3,Form.SCAR),
		new Tree(31,1894,2,Form.SAIL), new Tree(64,1872,0,Form.SPIRE),
		new Tree(-22,1924,2,Form.BOW), new Tree(-38,1918,2,Form.ANCIENT),
		new Tree(-49,1929,1,Form.YOUNG), new Tree(-66,1914,3,Form.SCAR),
		new Tree(-56,1897,0,Form.FORK), new Tree(-28,1863,0,Form.SPIRE),
		new Tree(-40,1850,3,Form.SAIL), new Tree(-17,1848,1,Form.BOW),
		new Tree(-94,1965,1,Form.SPIRE), new Tree(-94,1946,1,Form.SCAR),
		new Tree(-116,1937,2,Form.FORK), new Tree(-138,1922,1,Form.SAIL),
		new Tree(-178,1940,3,Form.ANCIENT), new Tree(-182,1958,0,Form.BOW),
		new Tree(-159,1994,1,Form.SPIRE), new Tree(-140,2004,0,Form.SAIL),
		new Tree(-120,1997,1,Form.YOUNG), new Tree(-100,2042,3,Form.SAIL),
		new Tree(-113,2048,0,Form.SCAR), new Tree(-122,2060,1,Form.FORK),
		new Tree(-136,2072,2,Form.SNAG), new Tree(-140,2084,1,Form.ANCIENT),
		new Tree(170,1936,3,Form.SCAR), new Tree(185,1947,1,Form.FORK),
		new Tree(183,1962,2,Form.SAIL), new Tree(193,1975,1,Form.SPIRE),
		new Tree(165,2010,3,Form.ANCIENT), new Tree(174,2024,0,Form.YOUNG),
		new Tree(174,2041,1,Form.SCAR), new Tree(179,2072,2,Form.SAIL),
		new Tree(153,2101,1,Form.FORK), new Tree(169,2096,3,Form.BOW)
	};

	private static final BlockState BARK = Blocks.ACACIA_WOOD.defaultBlockState();
	private static final BlockState LEAF = RealmWilds.persistent(Blocks.PALE_OAK_LEAVES);
	private static final BlockState BEARD = Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, false);
	private static final BlockState TIP = BEARD.setValue(HangingMossBlock.TIP, true);

	// Plans of individual sprays. Digits are leaf thickness above the bough.
	// The letters mark a thin lip trailing one, two or three strands of moss.
	private static final String[] PLATE = {
		"...11....",
		".112211..",
		"a12222211",
		".12223221",
		"11222221b",
		".122211..",
		"..1.1a..."
	};
	private static final String[] FIN = {
		"....11.",
		"..1122b",
		"1122221",
		"a12221.",
		".11..1."
	};
	private static final String[] TIPPER = {
		".11..",
		"1221b",
		"11221",
		".a11."
	};
	private static final String[] VEIL = {
		"..11..",
		".1221a",
		"112221",
		"c12221",
		".12b1.",
		"..1..."
	};

	private final RealmLandscape land;
	private final Tree tree;
	private final int base, east, south;

	private BeyondGroves(RealmLandscape land, Tree tree) {
		this.land = land;
		this.tree = tree;
		base = BeyondMeadow.surface(tree.x, tree.z);
		east = tree.turn == 0 ? 1 : tree.turn == 2 ? -1 : 0;
		south = tree.turn == 1 ? 1 : tree.turn == 3 ? -1 : 0;
	}

	static void paint(RealmLandscape land) {
		for (var tree : WOOD) {
			if (near(land, tree, 12) && BeyondMeadow.rooted(tree.x, tree.z)) new BeyondGroves(land, tree).grow();
		}
	}

	private static boolean near(RealmLandscape land, Tree tree, int range) {
		return tree.x >= land.minX - range && tree.x <= land.minX + 15 + range
				&& tree.z >= land.minZ - range && tree.z <= land.minZ + 15 + range;
	}

	// Branches start at an existing joint. U rises one block, N/E/S/W move
	// in the tree's rotated frame. Every step shares a face with the last.
	private void grow() {
		cell(0,0,0, BARK);
		switch (tree.form) {
			case ANCIENT -> {
				// Crooked main leader, thick elbow underneath and two lower fans
				// to the sides. Keep the space through the middle fork open.
				root(4, "WWSWW");
				root(3, "NEEN");
				root(3, "SSW");
				root(2, "ESEE");
				bough(0,0,0, "UUUUNUUWUUWUNUU", PLATE);
				bough(0,0,-1, "UUUUUWU", null);
				bough(-1,6,-1, "WWUWWUSWU", FIN);
				bough(-2,9,-2, "NNENU", TIPPER);
				bough(0,4,0, "EUUEEUEEEUEU", PLATE);
				bough(3,6,0, "SSUSEU", VEIL);
				bough(1,5,0, "NNUN", null);
				bough(-1,7,-1, "SSUSWSU", TIPPER);
			}
			case FORK -> {
				root(3, "ENN");
				root(2, "SWSW");
				root(2, "WWN");
				bough(0,0,0, "UUUEUUEUUEU", PLATE);
				bough(2,6,0, "NNUNW", TIPPER);
				bough(0,3,0, "WUWUUWSWU", VEIL);
				bough(-2,5,0, "NNWNWNU", FIN);
				bough(1,4,0, "SU", null);
			}
			case SAIL -> {
				root(3, "WSWW");
				root(2, "NNE");
				bough(0,0,0, "UUUEEUUENUEUEEU", PLATE);
				bough(4,6,-1, "EEEENEU", TIPPER);
				bough(2,5,0, "SUSEU", FIN);
				bough(0,3,0, "WUNWU", TIPPER);
			}
			case SCAR -> {
				root(3, "NWN");
				root(2, "ESE");
				root(2, "SS");
				bough(0,0,0, "UUUNUUUEUUU", null);
				bough(1,7,-1, "EUN", null);
				bough(0,5,-1, "WWUWWU", FIN);
				bough(0,3,0, "ESUEESUE", TIPPER);
				bough(-2,6,-1, "SUS", null);
				cell(1,10,-1, Blocks.PALE_OAK_LOG.defaultBlockState());
				cell(1,9,-1, Blocks.STRIPPED_PALE_OAK_WOOD.defaultBlockState());
			}
			case BOW -> {
				root(2, "ESSE");
				root(2, "NW");
				bough(0,0,0, "UUWWUUWUU", FIN);
				bough(-2,4,0, "SSWWUSU", TIPPER);
				bough(0,2,0, "EUEEUUNEU", VEIL);
			}
			case SPIRE -> {
				root(3, "SSE");
				root(2, "NWNN");
				root(2, "EE");
				bough(0,0,0, "UUNUUUWUUWUUUNU", FIN);
				bough(-2,9,-1, "WWUSWU", VEIL);
				bough(-1,6,-1, "NEENUEEU", TIPPER);
				bough(0,4,-1, "EUS", null);
			}
			case YOUNG -> {
				root(1, "EN");
				bough(0,0,0, "UUEUUU", TIPPER);
				bough(1,4,0, "SSU", null);
			}
			case SNAG -> {
				root(2, "SSW");
				root(2, "EEN");
				bough(0,0,0, "UUUUNWUU", null);
				bough(0,3,0, "EEUE", null);
				cell(-1,7,-1, Blocks.PALE_OAK_LOG.defaultBlockState());
			}
			case FALL -> {
				root(2, "WN");
				root(1, "EESEEE");
				bough(0,0,0, "UU", null);
				cell(0,3,0, Blocks.PALE_OAK_LOG.defaultBlockState());
			}
		}
	}

	private void bough(int u, int y, int v, String path, String[] spray) {
		for (int i = 0; i < path.length(); i++) {
			char step = path.charAt(i);
			int a = across(step), b = along(step);
			u += a;
			v += b;
			if (step == 'U') y++;
			cell(u,y,v, step == 'U' ? BARK : limb(a,b));
		}
		if (spray == null) return;
		for (int row = 0; row < spray.length; row++) {
			var line = spray[row];
			for (int col = 0; col < line.length(); col++) {
				char mark = line.charAt(col);
				if (mark == '.') continue;
				int a = u + col - line.length()/2, b = v + row - spray.length/2;
				int layers = mark >= 'a' ? 1 : mark - '0';
				for (int i = 1; i <= layers; i++) cell(a,y+i,b, LEAF);
				for (int i = 0; i <= mark-'a'; i++) cell(a,y-i,b, i == mark-'a' ? TIP : BEARD);
			}
		}
	}

	// The buttress follows the slope. Stop before a ledge or pool rather
	// than leave a level cantilever over the bank.
	private void root(int rise, String path) {
		if (!near(land, tree, path.length())) return;
		int x = tree.x, z = tree.z, last = base;
		for (int i = 0; i < path.length(); i++) {
			char step = path.charAt(i);
			int a = across(step), b = along(step);
			x += east*a - south*b;
			z += south*a + east*b;
			int y = BeyondMeadow.surface(x,z);
			if (Math.abs(y-last) > 1 || !BeyondMeadow.rooted(x,z)) break;
			if (x >= land.minX && x < land.minX+16 && z >= land.minZ && z < land.minZ+16) {
				int top = y + Math.max(1, rise-i);
				for (int h = y; h <= top; h++) {
					land.state(x,h,z, h == top ? limb(a,b) : BARK);
				}
				if (i == path.length()-1) land.put(x,top+1,z, Blocks.PALE_MOSS_CARPET);
			}
			last = y;
		}
	}

	private static int across(char step) {
		return step == 'E' ? 1 : step == 'W' ? -1 : 0;
	}

	private static int along(char step) {
		return step == 'S' ? 1 : step == 'N' ? -1 : 0;
	}

	private BlockState limb(int a, int b) {
		return BARK.setValue(BlockStateProperties.AXIS, east*a - south*b == 0 ? Direction.Axis.Z : Direction.Axis.X);
	}

	private void cell(int u, int y, int v, BlockState state) {
		land.plant(tree.x + east*u - south*v, base+y, tree.z + south*u + east*v, state);
	}
}
