package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** Heraldry on the ceremonial carpets and a different approach to each sovereign's chair. */
final class RoyalDais {
	private record Court(Block cloth, Block edge, Block frame, Block stair, Block slab, String[] seal) {}

	private static final Court[] COURTS = {
			new Court(Blocks.WOOL.red(), Blocks.STRIPPED_OAK_WOOD, Blocks.POLISHED_BLACKSTONE_BRICKS,
					Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB,
					new String[]{"...X...", "X..X..X", "XX.X.XX", ".XXXXX.", ".XXXXX.", ".......", ".XXXXX."}),
			new Court(Blocks.WOOL.orange(), Blocks.SMOOTH_SANDSTONE, Blocks.CUT_COPPER.waxed().exposed(),
					Blocks.RED_SANDSTONE_STAIRS, Blocks.RED_SANDSTONE_SLAB,
					new String[]{".XX.XX.", "X..X..X", "X.X.X.X", ".X...X.", "X.X.X.X", "X..X..X", ".XX.XX."}),
			new Court(Blocks.DYED_TERRACOTTA.yellow(), Blocks.SMOOTH_SANDSTONE, Blocks.STONE_BRICKS,
					Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB,
					new String[]{"...X...", ".X...X.", "..XXX..", "X.XXX.X", "..XXX..", ".X...X.", "...X..."}),
			new Court(Blocks.WOOL.green(), Blocks.STRIPPED_OAK_WOOD, Blocks.DARK_OAK_WOOD,
					Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB,
					new String[]{"...X...", "..XXX..", ".XXXXX.", "XX.X.XX", "...X...", "..XXX..", ".X.X.X."}),
			new Court(Blocks.WOOL.cyan(), Blocks.QUARTZ_BRICKS, Blocks.DARK_PRISMARINE,
					Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_SLAB,
					new String[]{"...X...", "..XXX..", "...X...", "X..X..X", "XX.X.XX", ".XXXXX.", "...X..."}),
			new Court(Blocks.WOOL.blue(), Blocks.SMOOTH_QUARTZ, Blocks.DEEPSLATE_TILES,
					Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB,
					new String[]{"..XXXX.", ".XX....", "XX...X.", "XX..XXX", "XX...X.", ".XX....", "..XXXX."}),
			new Court(Blocks.WOOL.purple(), Blocks.CHERRY_PLANKS, Blocks.DARK_OAK_PLANKS,
					Blocks.CHERRY_STAIRS, Blocks.CHERRY_SLAB,
					new String[]{"..XXX..", "X..X..X", "XXXXXXX", ".X.X.X.", "..XXX..", "...X...", "..X.X.."})
	};
	// Front elevations, read from the top down. Keep the pierced areas open to the
	// larger work behind them. The seat itself stays at player height in every hall.
	private static final String[][] BACKS = {
			{"...o...", ".o.+.o.", ".x+*+x.", ".x/v/x.", ".+v/v+.", ".xvvvx.", ".xxxxx."}, // falcon
			{"..xxx..", ".x+*+x.", "x+v/v+x", "xv/v/vx", ".ov/vo.", ".xvvvx.", ".+xxx+."}, // loom
			{"..o.o..", ".o+x+o.", ".+*+*+.", ".xv/vx.", ".+/o/+.", ".xvvvx.", ".+xxx+."}, // lyre
			{".ox....", "..xx..o", "x..*xxx", "xxxx.x.", ".xv/v+.", ".+//vx.", ".xxxxxx"}, // budding fork
			{"o.....o", "xx.o.xx", ".x+*+x.", ".+/v/+.", ".xv/vx.", ".x/v/x.", ".xx+xx."}, // wave
			{"..xxxo.", ".xx....", "ox..*..", ".x..xx.", ".x/vvo.", ".ovv/x.", ".xxxxx."}, // crescent
			{"...*...", "x.xxx.x", "xx+++xx", ".o...o.", ".xv/vx.", ".+/v/+.", ".xxxxx."}  // bridge
	};
	private static final Block[] THREAD={
			Blocks.DYED_TERRACOTTA.red(), Blocks.WOOL.yellow(), Blocks.WOOL.yellow(),
			Blocks.WOOL.lime(), Blocks.WOOL.lightBlue(), Blocks.WOOL.lightBlue(), Blocks.WOOL.magenta()
	};
	private static final Block[] CARVINGS={
			Blocks.GILDED_BLACKSTONE, Blocks.CHISELED_COPPER.waxed().exposed(),
			Blocks.GOLD_BLOCK, Blocks.FLOWERING_AZALEA_LEAVES,
			Blocks.CHISELED_QUARTZ_BLOCK, Blocks.LAPIS_BLOCK, Blocks.STRIPPED_MANGROVE_WOOD
	};

	// Recession of the front edge, measured from the centre line to each side.
	// The three steps on the processional way always lead to the same floor.
	private static final int[][] TREADS={
			{0,0,0,0,0,1,1,2,2,2,3}, // broad armourers' platform
			{0,0,0,1,1,2,2,1,1,2,3}, // flared textile court
			{0,0,0,0,0,1,1,2,3,4,5}, // half-round choir
			{0,0,0,1,2,2,1,1,2,3,3}, // roots
			{0,0,0,1,2,3,4,4,4,5,5}, // ship's bow
			{0,0,0,0,1,2,3,3,3,4,5}, // octagonal gallery
			{0,0,0,2,2,3,3,3,3,3,4}  // narrow bridge to the screen
	};
	private static final int[] HALF_WIDTH={4,3,5,2,2,3,2};
	private final KingdomCanvas c;
	private final Court k;

	private RoyalDais(KingdomCanvas canvas) {
		c = canvas;
		k = COURTS[c.index];
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-12,-43,12,76)) return;
		var room = new RoyalDais(c);
		room.procession();
		if (c.near(-10,-43,10,-26)) room.chair();
		new ThroneCanopies(c).build();
		new ThroneCraft(c).build();
		// A worn ferry ticket inset flush with the top tread, readable with a brush.
		c.put(0,3,-35,Blocks.CUT_COPPER.waxed().exposed());
		if (c.near(-12,-25,12,11)) new PalaceRooms(c).furnish();
	}

	static boolean seal(int city,int x,int row) {
		return COURTS[city].seal[row].charAt(x)=='X';
	}

	private Block device() {
		return c.index==2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : k.edge;
	}

	// The mason's version of each seal is cut into a small octagon in the street.
	// Stop the dyed carpet at the door. Outside, the surrounding city stone takes over.
	private void procession() {
		Block paving=switch (c.index) {
			case 0 -> Blocks.ANDESITE;
			case 1,2 -> Blocks.SMOOTH_SANDSTONE;
			case 3 -> Blocks.SPRUCE_PLANKS;
			case 4 -> Blocks.QUARTZ_BRICKS;
			case 5 -> Blocks.TUFF_BRICKS;
			default -> Blocks.STONE_BRICKS;
		};
		Block inset=switch (c.index) {
			case 0 -> Blocks.STONE_BRICKS;
			case 1,2 -> Blocks.CUT_SANDSTONE;
			case 3 -> Blocks.STRIPPED_SPRUCE_WOOD;
			case 4 -> Blocks.SMOOTH_QUARTZ;
			case 5 -> Blocks.POLISHED_TUFF;
			default -> Blocks.ANDESITE;
		};
		for (int x=Math.max(-5,c.minX);x<=Math.min(5,c.minX+15);x++) {
			int a=Math.abs(x);
			for (int z=Math.max(-26,c.minZ);z<=Math.min(76,c.minZ+15);z++) {
				int d=Math.abs(z-(z<=18 ? -13 : 61));
				int radius=Math.max(Math.max(a,d),(a+d+2)*2/3);
				Block tile;
				if (d<=3 && a<=3) {
					tile=k.seal[3+z-(z<=18 ? -13 : 61)].charAt(x+3)=='X' ? device() : k.cloth;
				} else if (radius<=6) {
					tile=radius<=4 ? k.cloth : radius==5 ? k.edge : k.frame;
				} else if (z<=18) {
					// A woven chevron along both selvedges, and light in the outer margin.
					int step=Math.abs(Math.floorMod(z+2,8)-4);
					tile=a==5 ? k.frame : a==4 ? step==0 ? c.lamp : k.edge :
							a==3 ? c.roof : a==2 && step==2 || a==1 && step==3 ? k.edge : k.cloth;
				} else {
					int joint=Math.floorMod(z,14);
					tile=a==5 ? k.frame : a==4 ? (joint==0 ? c.lamp : inset) :
							a==3 && joint<3 ? k.frame : joint==1 || a==2 ? inset : paving;
				}
				c.put(x,0,z,tile);
			}
		}
	}

	private void chair() {
		for (int x=-10;x<=10;x++) {
			int wing=Math.abs(x);
			int edge=-27-TREADS[c.index][wing];
			if (c.index==3 && x<=-5) edge+=2;
			for (int y=1;y<=3;y++) {
				int lip=edge-y+1;
				c.box(x,y,-43,x,y,lip,y==2 ? k.edge : k.frame);
				if (wing<=HALF_WIDTH[c.index]) c.stair(x,y,lip,k.stair,Direction.NORTH);
				else if (y<3) c.put(x,y+1,lip,k.slab);
			}
			if (wing<=4) c.box(x,3,-40,x,3,Math.min(-30,edge-3),wing==4 ? k.edge : k.cloth);
		}
		var back=BACKS[c.index];
		for (int row=0;row<back.length;row++) for (int x=-3;x<=3;x++) {
			char part=back[row].charAt(x+3);
			if (part=='.') continue;
			Block face=switch (part) {
				case 'v' -> k.cloth;
				case '/' -> THREAD[c.index];
				case '+' -> k.edge;
				case 'o' -> CARVINGS[c.index];
				case '*' -> c.lamp;
				default -> c.index==3 ? Blocks.STRIPPED_SPRUCE_WOOD : c.index==5 ? Blocks.POLISHED_BASALT : k.frame;
			};
			// Double the stiles on the back. Keep the upholstery in shadow
			// between the projecting posts and turn the carving onto the ends.
			int y=10-row;
			c.put(x,y,-38,k.frame);
			c.put(x,y,-37,face);
			if (Math.abs(x)==2 && part=='o') c.put(x,y,-36,face);
		}
		c.stair(0,4,-36,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		for (int s:SIDES) {
			int x=2*s;
			c.stair(s,4,-36,k.stair,s>0 ? Direction.EAST : Direction.WEST);
			c.box(x,4,-36,x,5,-36,k.frame);
			c.put(x,4,-35,CARVINGS[c.index]);
			c.put(x,5,-35,k.slab);
			c.put(x,6,-36,k.slab);
			c.put(x,3,-30,c.lamp);
			c.put(x,3,-31,k.edge);
			c.put(x,3,-32,k.cloth);
		}
	}
}
