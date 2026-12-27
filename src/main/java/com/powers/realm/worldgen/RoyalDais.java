package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** The device woven at each end of the carpet is repeated in the back of the sovereign's chair. */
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
	private final KingdomCanvas c;
	private final Court k;

	private RoyalDais(KingdomCanvas canvas) {
		c = canvas;
		k = COURTS[c.index];
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-10,-43,10,76)) return;
		var room = new RoyalDais(c);
		room.procession();
		if (c.near(-10,-43,10,-26)) room.chair();
		if (c.near(-10,-25,10,8)) room.audience();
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
		for (int i=1; i<=3; i++) {
			int w=11-i, z=-26-i;
			c.box(-w,i,-43,w,i,z,i==2 ? k.edge : k.frame);
			for (int x=-5; x<=5; x++) c.stair(x,i,z,k.stair,Direction.NORTH);
		}
		c.box(-4,3,-40,4,3,-30,k.edge);
		c.box(-3,3,-39,3,3,-30,k.cloth);
		for (int x=-4; x<=4; x++) {
			int a=Math.abs(x);
			c.box(x,4,-39,x,12,-39,k.frame);
			if (a<=3) {
				for (int j=0; j<7; j++) {
					c.put(x,12-j,-38,k.seal[j].charAt(x+3)=='X' ? device() : k.cloth);
				}
			} else c.box(x,4,-38,x,13,-38,k.edge);
			if (a<=1) {
				c.stair(x,4,-36,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				c.box(x,4,-37,x,6-a,-37,k.cloth);
			}
		}
		for (int s : SIDES) {
			c.box(2*s,4,-37,2*s,5,-35,k.frame);
			c.put(2*s,6,-35,k.slab);
			c.put(2*s,6,-37,k.edge);
			c.box(4*s,4,-37,4*s,5,-36,k.frame);
			c.put(4*s,6,-36,Blocks.LANTERN);
			wing(s);
		}
		crown();
	}

	private void crown() {
		for (int i=-5; i<=5; i++) {
			int a=Math.abs(i);
			int extra=switch (c.index) {
				case 0 -> a%2==0 ? 2 : 0;
				case 1 -> a>=4 ? 2 : 0;
				case 2 -> 5-a;
				case 3 -> a<=1 ? 3 : a==5 ? 1 : 2;
				case 4 -> a==4 || a==0 ? 3 : a==2 ? 1 : 2;
				case 5 -> a==5 ? 4 : (5-a)/2;
				default -> a==0 ? 3 : a<=2 ? 2 : 1;
			};
			int h = 13+extra;
			int lip = c.index==1 || c.index==6 ? -34 : -37;
			c.box(i,13,-39,i,h,-38,k.frame);
			c.box(i,h,-39,i,h,lip,k.edge);
			c.box(i,h+1,-39,i,h+1,lip,k.slab);
			if (a==4 && lip==-34) c.box(i,4,lip,i,h-1,lip,k.frame);
			if (a==0) c.put(i,h,lip,c.lamp);
		}
	}

	private void wing(int s) {
		int x=7*s;
		Direction inward=s<0 ? Direction.EAST : Direction.WEST;
		switch (c.index) {
			case 0, 5 -> {
				c.box(x,4,-37,x,16,-37,k.frame);
				c.box(x-2,15,-37,x+2,15,-37,k.edge);
				for (int j=-1; j<=1; j++) {
					c.box(x+j,7+Math.abs(j),-36,x+j,15,-36,k.cloth);
					c.put(x+j,10+Math.abs(j),-36,k.edge);
				}
				c.put(x,17,-37,c.lamp);
			}
			case 3, 6 -> {
				c.box(x-1,4,-39,x+1,8,-39,Blocks.BOOKSHELF);
				c.box(x-1,9,-39,x+1,9,-39,k.slab);
				c.box(x,4,-36,x,11,-36,Blocks.DARK_OAK_LOG);
				for (int d=-2; d<=2; d++) c.box(x+d,10,-37,x+d,13-Math.abs(d),-35,
						c.index==3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.CHERRY_LEAVES);
			}
			default -> {
				for (int d=0; d<3; d++) {
					int u=x+s*(d-1), h=(c.index==2 ? 14-2*d : 8+d*2);
					c.box(u,4,-38+d,u,h,-38+d,c.trim);
					c.put(u,h+1,-38+d,c.lamp);
					c.put(u,h+2,-38+d,Blocks.END_ROD);
				}
			}
		}
		c.stair(x,4,-32,k.stair,inward);
		c.put(x,4,-31,k.frame);
		c.put(x,5,-31,Blocks.LANTERN);
	}

	private void audience() {
		for (int s : SIDES) {
			// Leave cross aisles between the groups of guests. The scribe sits on the east.
			int length=c.index==0 ? 4 : c.index==6 ? 7 : 5;
			for (int z=-23; z<=2; z+=c.index==2 ? 9 : 12) {
				int x=7*s;
				for (int d=0; d<length; d++) {
					c.put(x,1,z+d,k.frame);
					c.put(x,2,z+d,k.slab);
					if (d>0 && d<length-1) c.stair(9*s,1,z+d,Blocks.DARK_OAK_STAIRS,
							s<0 ? Direction.WEST : Direction.EAST);
				}
				c.put(x,2,z,k.edge);
				c.put(x,3,z,Blocks.LANTERN);
				c.put(x,2,z+length-1,k.frame);
				c.put(x,3,z+length-1,s>0 ? Blocks.POTTED_FERN : Blocks.POTTED_POPPY);
				if (s>0 && z==-23) c.put(x,2,z+2,Blocks.LECTERN);
			}
		}
	}
}
