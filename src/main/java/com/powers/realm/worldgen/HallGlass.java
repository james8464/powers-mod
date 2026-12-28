package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** Workshop drawings for the side lights, read from the top down. A space
 * preserves the masonry of a stepped arch. All panels occupy one plane. */
final class HallGlass {
	private HallGlass() {}

	// # came, . local glass, + secondary glass, o clear, * light, g gilding.
	private record Panel(Block lead, Block colour, Block gilding, Block light, String... rows) {
		Panel small(String... rows) {
			return new Panel(lead,colour,gilding,light,rows);
		}

		Block pane(KingdomCanvas c, int col, int row) {
			return switch (rows[row].charAt(col)) {
				case '#' -> lead;
				case '.' -> c.glass;
				case '+' -> colour;
				case 'o' -> STAINED_GLASS.white();
				case '*' -> light;
				case 'g' -> gilding;
				default -> null;
			};
		}
	}

	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block AMBER=Blocks.OCHRE_FROGLIGHT;

	// Two registers divided by the guards' walkway. The upper blade points
	// towards the shield in the lower light.
	private static final Panel BLADE=new Panel(Blocks.POLISHED_BLACKSTONE,STAINED_GLASS.orange(),
			Blocks.GOLD_BLOCK,Blocks.SHROOMLIGHT,
			"+.#*#.+",".#ggg#.","+g#o#g+","..#o#..",".+#o#+.","..#o#..",".+.#.+.",
			"#g###g#","..+*+..","..g#g..","#g...g#","#..+..#","#.+*+.#","+#.+.#+",".#...#.","..#g#..","++.#.++");

	private static final Panel SHUTTLE=new Panel(Blocks.DARK_OAK_WOOD,STAINED_GLASS.yellow(),BRASS,AMBER,
			"  g  "," +*+ ","+#.#+","#.o.#",".o#o.","o#*#o",".o#o.","#.o.#","+#.#+",".+g+.");
	private static final Panel FAN=new Panel(Blocks.STRIPPED_ACACIA_WOOD,STAINED_GLASS.yellow(),BRASS,AMBER,
			"gg#####gg"," #.+*+.# ","  #+o+#  ","   #g#   ","    *    ");

	private static final Panel SUN=new Panel(Blocks.DEEPSLATE_BRICKS,STAINED_GLASS.orange(),
			Blocks.GOLD_BLOCK,AMBER,
			".+#o#+.","+.#o#.+",".+g*g+.","+#.o.#+","#.o.o.#",".o.#.o.","o.#g#.o","##g*g##",
			"o.#g#.o",".o.#.o.","#.o.o.#","+#.o.#+",".+g*g+.","+.#+#.+",".+#+#+.","o.#g#.o");

	private static final Panel BUD=new Panel(Blocks.DARK_OAK_WOOD,STAINED_GLASS.lime(),
			Blocks.STRIPPED_OAK_WOOD,Blocks.SHROOMLIGHT,
			"##g##","#.*.#",".+g+.","+g.g+","g.+.g",".+g+.","##g##");
	private static final Panel LEAF=new Panel(Blocks.STRIPPED_SPRUCE_WOOD,STAINED_GLASS.lime(),
			Blocks.STRIPPED_OAK_WOOD,Blocks.VERDANT_FROGLIGHT,
			".g+.",".+g.","+.g+","####",".+g+","++g.","..g.");

	private static final Panel TIDE=new Panel(Blocks.DARK_PRISMARINE,STAINED_GLASS.blue(),
			Blocks.CUT_COPPER.waxed().oxidized(),AMBER,
			"...g...",".o.*.o.",".......","+..oo..",".+o##o.","+o#++#o","o#++o.#","#++o#o.",
			"++o#*#o","+o#+#o.","o#++o.+","#++o.++","++o.++#","+o.+##g");
	private static final Panel MOON=new Panel(Blocks.DEEPSLATE_TILES,STAINED_GLASS.lightBlue(),
			Blocks.GOLD_BLOCK,AMBER,
			"...*...","..+o+..","...+...","..###..",".#oo+#.","#oo###.","#oo#..+","#oo#.+*",
			".#oo#.+","..#oo#.","+..###.","*+...+.","+.g.+..","...#...");
	private static final Panel PETALS=new Panel(Blocks.DARK_OAK_WOOD,STAINED_GLASS.pink(),
			Blocks.STRIPPED_CHERRY_WOOD,Blocks.PEARLESCENT_FROGLIGHT,
			"   g   ","  .+.  ","  +o+  "," +#o#+ "," +o*o+ ","..+g+..",".+#g#+.","+.#g#.+","..g#g..");

	private static final Panel PORT=TIDE.small(" . ","+o+","o*o",".+.",".o.");
	private static final Panel STAR=MOON.small(" * ",".+.","+o+",".+.",".g.");
	private static final Panel PAPER=PETALS.small(" g ","o+o","+*+","o+o","ggg");

	private static void paint(KingdomCanvas c,Panel panel,int x,int y,int z,boolean side) {
		String[] pattern=panel.rows;
		int r=pattern[0].length()/2;
		if (!c.near(x-(side?0:r),z-(side?r:0),x+(side?0:r),z+(side?r:0))) return;
		for (int u=-r;u<=r;u++) {
			int a=x+(side?0:u), b=z+(side?u:0);
			if (!c.near(a,b,a,b)) continue;
			for (int row=0;row<pattern.length;row++) {
				Block block=panel.pane(c,u+r,row);
				if (block!=null) c.put(a,y+pattern.length-1-row,b,block);
			}
		}
	}

	static void blade(KingdomCanvas c,int x,int z) {
		paint(c,BLADE,x,6,z,true);
	}

	static void fan(KingdomCanvas c,int x,int z) {
		paint(c,FAN,x,13,z,true);
	}

	static void bud(KingdomCanvas c,int x,int z) {
		paint(c,BUD,x,8,z,true);
	}

	static void leaf(KingdomCanvas c,int x,int y,int z,int u) {
		int column=Math.floorMod(u,5)-1;
		if (Math.floorMod(u,10)>4) column=3-column;
		for (int row=0;row<LEAF.rows.length;row++) c.put(x,y+10-row,z,LEAF.pane(c,column,row));
	}

	static void lancet(KingdomCanvas c,int x,int y,int z,boolean side) {
		paint(c,c.index==1 ? SHUTTLE : SUN,x,y,z,side);
	}

	static void gallery(KingdomCanvas c,int x,int y,int z,boolean side,int r,int height) {
		Panel panel=c.index==4 ? TIDE : c.index==5 ? MOON : PETALS;
		if (r>=4 && height>=panel.rows.length+1) paint(c,panel,x,y,z,side);
		else if (r==2 && height>=7) {
			Panel inset=c.index==4 ? PORT : c.index==5 ? STAR : PAPER;
			paint(c,inset,x,y+1,z,side);
		}
	}
}
