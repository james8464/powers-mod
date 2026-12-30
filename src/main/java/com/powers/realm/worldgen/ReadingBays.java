package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.GreatStacks.BOOKS;
import static com.powers.realm.worldgen.GreatStacks.DARK;
import static com.powers.realm.worldgen.GreatStacks.GOLD;
import static com.powers.realm.worldgen.GreatStacks.HONEY;
import static com.powers.realm.worldgen.GreatStacks.MOULDING;
import static com.powers.realm.worldgen.GreatStacks.OAK;
import static com.powers.realm.worldgen.GreatStacks.PALE;
import static com.powers.realm.worldgen.GreatStacks.SIDES;
import static com.powers.realm.worldgen.GreatStacks.WALNUT;

/** The shelf arches are two-sided. The open arch on the south leaves the
 * whole class under the skylight, the short arch opposite frames the stairs. */
final class ReadingBays {
	private static final Block STRAP=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block CARVED=Blocks.DARK_OAK_STAIRS;
	private static final int[] LEVELS={0,13,25};

	private ReadingBays() {}

	static void paint(KingdomCanvas c) {
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			if (!p.near(-23,17,23,35)) continue;
			for (int s:SIDES) {
				if (turn%2==0) post(p.at(s*21,21,0));
				post(p.at(s*(turn==0?14:7),21,0));
				for (int u:new int[]{7,21}) if (p.near(u*s-1,34,u*s+1,35)) jamb(p.at(u*s,35,0));
			}
			for (int y:LEVELS) {
				if (turn!=0) {
					for (int a:new int[]{-14,0,14}) {
						var bay=p.at(a,21,0);
						if (!bay.near(-6,-3,6,1)) continue;
						if (turn!=2 || a!=0 || y==25) shelves(bay,y,a==0,turn*7+a);
						if (turn!=2 || a!=0 || y>0) arch(bay,y,6);
					}
				} else arch(p.at(0,21,0),y,13);
				frieze(p,y,turn);
			}
		}
		if (c.near(-12,23,12,33)) entrance(c);
		if (c.near(-6,-21,6,-18)) clock(c);
		for (int s:SIDES) for (int t:SIDES) {
			var alcove=new KingdomLot(c,27*s,30*t,t<0?0:2);
			if (alcove.near(-6,-4,6,4)) study(alcove,(s>0?1:0)+(t>0?2:0));
		}
	}

	// The entry gallery carries the widest span in the hall. Tie its three
	// panels back to the arch, with the brighter central rose above the aisle.
	private static void entrance(KingdomCanvas c) {
		var front=new KingdomLot(c,0,28,0);
		for (int y:new int[]{12,24}) {
			for (int x:new int[]{-12,-4,4,12}) {
				c.box(x,y,23,x,y,33,WALNUT);
				for (int s:SIDES) {
					c.box(x,y-1,28+s*4,x,y-1,28+s*5,DARK);
					front.corbel(x,y-2,s*5,CARVED,s>0?Direction.SOUTH:Direction.NORTH);
				}
			}
			for (int centre:new int[]{-8,0,8}) {
				var p=new KingdomLot(c,centre,28,0);
				for (int s:SIDES) {
					p.box(-3,y,5*s,3,y,5*s,WALNUT);
					p.box(-1,y,4*s,1,y,4*s,PALE);
					for (int d:SIDES) {
						p.put(2*d,y,4*s,DARK);
						p.put(3*d,y,4*s,WALNUT);
						p.put(3*d,y,3*s,DARK);
						p.corbel(3*d,y-1,4*s,CARVED,d<0?Direction.WEST:Direction.EAST);
					}
					p.box(3*s,y,-2,3*s,y,2,PALE);
					p.put(s,y,0,centre==0 ? HONEY : DARK);
					p.put(0,y,s,centre==0 ? HONEY : DARK);
				}
				p.put(0,y,0,centre==0 ? STUD : HONEY);
			}
		}
	}

	private static void post(KingdomLot p) {
		if (!p.near(-2,-2,2,2)) return;
		for (int y:LEVELS) {
			int ceiling=y==0 ? 12 : y==13 ? 24 : 40;
			p.box(-1,y+1,-1,1,ceiling,1,PALE);
			for (int i=0;i<4;i++) {
				var side=p.at(0,0,i);
				side.box(-1,y+1,2,1,y+1,2,WALNUT);
				side.box(-1,y+1,1,1,y+3,1,DARK);
				side.put(0,y+2,1,STUD);
				for (int u=-1;u<=1;u++) {
					side.stair(u,y+2,2,CARVED,Direction.NORTH);
					side.corbel(u,ceiling-2,2,CARVED,Direction.NORTH);
				}
				side.box(0,y+4,1,0,ceiling-3,1,Blocks.STRIPPED_BIRCH_WOOD);
				// A pale flute under the carved springing. Recess the light
				// behind the little fan in the cap instead of lighting the shaft.
				side.put(0,ceiling-2,1,HONEY);
				side.shutter(0,ceiling-2,2,Blocks.BIRCH_TRAPDOOR);
				side.put(0,ceiling-3,2,STRAP);
				for (int s:SIDES) {
					side.corbel(s,ceiling-3,2,Blocks.BIRCH_STAIRS,Direction.NORTH);
					side.shutter(s,y+3,2,Blocks.SPRUCE_TRAPDOOR);
				}
			}
			p.box(-1,y+3,-1,1,y+3,1,WALNUT);
			p.box(-2,ceiling-1,-2,2,ceiling,2,WALNUT);
			p.box(-2,ceiling,-2,2,ceiling,2,OAK);
		}
	}

	private static void jamb(KingdomLot p) {
		for (int y:LEVELS) {
			int cap=y==0?11:y==13?23:38;
			p.box(-1,y+1,0,1,cap,0,BOOKS);
			for (int h=y+3;h<cap;h+=4) p.box(-1,h,0,1,h,0,WALNUT);
			p.box(-1,cap,0,1,cap,0,DARK);
			p.put(0,y+5,-1,HONEY);
			p.put(0,y+6,-1,MOULDING);
			p.put(0,y+4,-1,STRAP);
		}
	}

	private static void arch(KingdomLot p,int y,int w) {
		int top=y==0 ? 12 : y==13 ? 24 : 39;
		for (int u=-w;u<=w;u++) {
			int a=Math.abs(u);
			int r=a*a*5/(w*w);
			int low=top-r-1;
			p.box(u,low,-1,u,top,1,WALNUT);
			p.put(u,low,-1,a==0?STRAP:OAK);
			p.put(u,low,1,a==0?STRAP:OAK);
			if (a>0 && r>(a-1)*(a-1)*5/(w*w))
				p.corbel(u,low-1,-1,CARVED,u<0 ? Direction.WEST : Direction.EAST);
			if (a==0) {
				p.put(u,low-1,0,HONEY);
				p.corbel(u,low-2,0,CARVED,Direction.SOUTH);
			}
		}
	}

	private static void shelves(KingdomLot p,int y,boolean portal,int bank) {
		int top=y==0 ? 11 : y==13 ? 23 : 38;
		for (int u=-5;u<=5;u++) {
			if (portal && Math.abs(u)<=2) {
				p.box(u,y+7,0,u,top,0,BOOKS);
				p.put(u,y+6,0,WALNUT);
				continue;
			}
			boolean frame=Math.abs(u)==5 || portal && Math.abs(u)==3;
			p.box(u,y+1,0,u,top,0,frame ? WALNUT : BOOKS);
			if (frame) continue;
			for (int h=y+4;h<top;h+=4) p.put(u,h,0,Blocks.SPRUCE_PLANKS);
			if ((u+bank+y)%5==0) p.at(u,0,2).workstation(0,y+2,0,Blocks.CHISELED_BOOKSHELF);
			p.put(u,y+1,1,MOULDING);
			p.put(u,y+1,-1,MOULDING);
		}
		for (int sign:SIDES) {
			int u=5*sign;
			p.box(u,y+1,-1,u,y+5,-1,PALE);
			p.put(u,y+2,-1,STUD);
			p.put(u,y+5,-1,WALNUT);
			p.box(u,y+1,1,u,y+4,1,PALE);
			p.put(u,y+4,1,STUD);
			if (!portal) {
				// Task lights set in the tall inner bay. The glass is a
				// narrow slot between the continuous rows of books.
				p.put(sign*2,y+6,0,HONEY);
				p.put(sign*2,y+7,0,HONEY);
				p.box(sign*2,y+6,-1,sign*2,y+7,-1,Blocks.STAINED_GLASS.white());
				p.box(sign*3,y+4,-1,sign*4,y+4,-1,Blocks.SPRUCE_SLAB);
				p.box(sign*2,y+5,1,sign*4,y+5,1,Blocks.DARK_OAK_SLAB);
			}
		}
		if (!portal) {
			p.box(-1,y+4,-1,1,y+4,-1,WALNUT);
			p.put(0,y+5,-1,Blocks.LANTERN);
		}
	}

	private static void frieze(KingdomLot p,int y,int side) {
		int level=y==0 ? 13 : y==13 ? 25 : 40;
		for (int u=-18;u<=18;u++) {
			int a=Math.abs(u);
			if (side==2 && level==13 && a<=5) continue;
			p.box(u,level-2,19,u,level-1,19,WALNUT);
			p.put(u,level-1,18,a%7==0 ? STUD : Blocks.SPRUCE_PLANKS);
			if (a%7==0) {
				p.put(u,level-2,18,HONEY);
				p.corbel(u,level-3,18,CARVED,Direction.SOUTH);
			} else p.corbel(u,level-2,18,CARVED,Direction.SOUTH);
			if (level==40) continue;
			if (a%7==0) {
				p.put(u,level+1,19,DARK);
				p.put(u,level+2,19,Blocks.LANTERN);
			} else p.across(u,level+1,19,Blocks.DARK_OAK_FENCE);
		}
	}

	private static void clock(KingdomCanvas c) {
		// The minute hand cuts across the dial. A separate pendulum shows below it.
		for (int x=-5;x<=5;x++) for (int h=-5;h<=5;h++) {
			int r=x*x+h*h;
			if (r>29) continue;
			boolean hand=x==0 && h>=0 && h<=3 || x<0 && x>=-3 && h==-x/2;
			boolean hour=r>10 && (x==0 || h==0 || Math.abs(x)==Math.abs(h));
			c.put(x,33+h,-20,r>=23 ? WALNUT : r>=18 ? STRAP : hour ? GOLD : Blocks.BONE_BLOCK);
			if (hand) c.put(x,33+h,-19,x==0 && h==0 ? STUD : DARK);
		}
		c.box(0,26,-20,0,28,-20,Blocks.IRON_CHAIN);
		c.put(0,26,-20,GOLD);
	}

	private static void study(KingdomLot p,int corner) {
		// Each room has a long view from the gallery and a low seat under the
		// window. Book spines and lights end at the jambs, leaving the glass clear.
		for (int y:LEVELS) {
			int use=(corner+(y==0 ? 0 : y==13 ? 1 : 3))%6;
			for (int d:SIDES) {
				p.box(5*d,y+1,-3,5*d,y+7,2,BOOKS);
				p.box(5*d,y+1,3,5*d,y+9,3,PALE);
				p.box(3*d,y+1,3,4*d,y+5,3,BOOKS);
				p.box(3*d,y+6,3,5*d,y+6,3,WALNUT);
				p.box(5*d,y+6,-3,5*d,y+6,2,DARK);
				p.put(3*d,y+2,-2,Blocks.LANTERN);
				p.put(3*d,y+1,-2,WALNUT);
				if (use!=4) p.stair(d,y+1,-3,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			}
			p.box(-4,y+8,3,4,y+9,3,WALNUT);
			Block rug=switch (use) {
				case 0 -> Blocks.CARPET.cyan();
				case 1 -> Blocks.CARPET.red();
				case 2 -> Blocks.CARPET.green();
				case 4 -> Blocks.CARPET.blue();
				default -> Blocks.CARPET.brown();
			};
			p.box(-2,y+1,-1,2,y+1,1,rug);
			furniture(p,y,use);
		}
	}

	private static void furniture(KingdomLot p,int y,int kind) {
		switch (kind) {
			case 0 -> {
				// The map room, its boundary pegs and the surveyor's chair.
				p.box(-2,y+1,0,2,y+1,0,OAK);
				p.put(0,y+1,0,Blocks.CARTOGRAPHY_TABLE);
				p.put(-2,y+2,0,Blocks.LANTERN);
				p.put(2,y+2,0,Blocks.POTTED_FERN);
				p.put(-1,y+2,0,Blocks.CARPET.lightBlue());
				p.put(1,y+2,0,Blocks.CARPET.white());
				p.workstation(3,y+1,0,Blocks.BARREL);
				p.put(3,y+2,0,Blocks.CANDLE);
				p.stair(0,y+1,1,CARVED,Direction.SOUTH);
			}
			case 1 -> {
				p.box(-3,y+1,0,3,y+1,0,Blocks.SPRUCE_PLANKS);
				p.put(0,y+1,0,Blocks.LOOM);
				p.put(-2,y+1,0,Blocks.CRAFTING_TABLE);
				p.put(3,y+2,0,Blocks.FLOWER_POT);
				p.put(-3,y+2,0,Blocks.POTTED_RED_TULIP);
				p.put(1,y+2,0,Blocks.CARPET.red());
				p.put(2,y+2,0,Blocks.CARPET.orange());
				p.box(-2,y+7,3,2,y+7,3,PALE);
				var swatches=p.at(0,3,2);
				swatches.workstation(-1,y+7,1,Blocks.WALL_BANNER.red());
				swatches.workstation(0,y+7,1,Blocks.WALL_BANNER.orange());
				swatches.workstation(1,y+7,1,Blocks.WALL_BANNER.yellow());
			}
			case 2 -> {
				p.box(-2,y+1,-1,2,y+1,0,BOOKS);
				p.box(-2,y+2,-1,2,y+2,0,MOULDING);
				p.put(-3,y+1,0,Blocks.JUKEBOX);
				p.put(3,y+1,0,Blocks.JUKEBOX);
				p.put(-3,y+1,1,Blocks.NOTE_BLOCK);
				p.put(3,y+1,1,Blocks.NOTE_BLOCK);
				p.stair(0,y+1,2,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			}
			case 3 -> {
				p.box(-3,y+1,0,3,y+1,0,DARK);
				p.put(-2,y+2,0,Blocks.CAKE);
				p.put(-1,y+2,0,Blocks.FLOWER_POT);
				p.put(1,y+2,0,Blocks.CANDLE);
				p.put(2,y+2,0,Blocks.POTTED_CORNFLOWER);
				for (int d:SIDES) p.stair(3*d,y+1,1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			}
			case 4 -> {
				// The book alcove works at full strength. Leave both heights
				// of the one-block ring clear beside the enchanting table.
				p.put(0,y+1,-3,Blocks.ENCHANTING_TABLE);
				for (int d:SIDES) {
					p.box(d*2,y+1,-4,d*2,y+2,-1,BOOKS);
					p.box(d*2,y+3,-4,d*2,y+3,-1,MOULDING);
					p.stair(d*2,y+1,1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				}
			}
			default -> {
				p.put(3,y+1,0,Blocks.ENDER_CHEST);
				p.put(-3,y+1,0,Blocks.BREWING_STAND);
				p.put(-3,y+1,1,Blocks.CAULDRON);
				p.put(-3,y+1,-1,Blocks.BARREL);
				p.put(-3,y+2,-1,Blocks.POTTED_BROWN_MUSHROOM);
				for (int d:SIDES) p.box(d*2,y+1,-2,d*2,y+3,-1,BOOKS);
				p.put(0,y+1,0,Blocks.COPPER_GRATE.waxed().exposed());
			}
		}
	}
}
