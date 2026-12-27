package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The last block of the market faces the palace. Leave a clear view from the arrival arch. */
final class MarketStreet {
	private MarketStreet() {}

	static void paint(KingdomLot p, int side) {
		if (!p.near(-11,88,11,213)) return;
		// Keep the less public lanes quieter. The canal continues to all four lock gates.
		if (p.c.index==4) canal(p,side);
		if (side!=0) return;
		switch (p.c.index) {
			case 0 -> {
				pennant(p,-5,110,1);
				smithSign(p.at(5,115,0));
				cart(p.at(5,141,0),Blocks.COAL_BLOCK,Blocks.IRON_BLOCK);
			}
			case 1 -> {
				fabric(p,115,11);
				dyeLine(p,127);
				fabric(p,140,12);
				dyeRack(p.at(-5,100,3));
			}
			case 2 -> {
				hoist(p.at(-5,116,0));
				cart(p.at(5,129,0),Blocks.HAY_BLOCK,Blocks.PUMPKIN);
			}
			case 3 -> {
				arbour(p,111);
				drapes(p,137);
			}
			case 4 -> {
				hoist(p.at(-5,116,0));
				cart(p.at(-5,140,0),Blocks.DRIED_KELP_BLOCK,Blocks.BARREL);
			}
			case 5 -> {
				beacon(p,-5,110,1);
				beacon(p,5,117,-1);
				beacon(p,5,141,-1);
				star(p,102);
				star(p,137);
			}
			case 6 -> {
				books(p.at(-5,110,3));
				books(p.at(5,129,1));
				fabric(p,138,10);
			}
		}
	}

	private static void pennant(KingdomLot p, int x, int z, int s) {
		p.put(x,0,z,Blocks.STONE_BRICKS);
		p.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
		p.box(x,2,z,x,10,z,Blocks.DARK_OAK_FENCE);
		p.box(x-s,9,z,x+3*s,9,z,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.corbel(x+s,8,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
		p.put(x,11,z,Blocks.LANTERN);
		p.put(x+3*s,8,z,Blocks.IRON_CHAIN);
		p.hanging(x+3*s,7,z);
		// Swallowtail split with a single narrow wheat-coloured stripe.
		for (int i=0;i<3;i++) {
			p.box(x+i*s,4+i%2,z,x+i*s,7,z,i==0 ? Blocks.DYED_TERRACOTTA.red() : p.cloth());
			p.put(x+i*s,6+i%2,z,Blocks.DYED_TERRACOTTA.yellow());
		}
	}

	private static void smithSign(KingdomLot p) {
		p.put(0,1,0,Blocks.CHISELED_STONE_BRICKS);
		p.box(0,2,0,0,10,0,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-4,10,0,1,10,0,Blocks.STRIPPED_SPRUCE_WOOD);
		p.corbel(-1,9,0,Blocks.DARK_OAK_STAIRS,Direction.EAST);
		p.put(0,11,0,Blocks.DARK_OAK_SLAB);
		p.hanging(1,9,0);
		p.box(-3,8,0,-3,9,0,Blocks.IRON_CHAIN);
		p.box(-4,7,0,-2,7,0,Blocks.POLISHED_BLACKSTONE);
		p.put(-5,7,0,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.put(-3,6,0,Blocks.POLISHED_BLACKSTONE);
		p.box(-4,5,0,-2,5,0,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.put(-1,1,0,Blocks.SMITHING_TABLE);
		p.workstation(0,1,1,Blocks.GRINDSTONE);
	}

	private static void dyeLine(KingdomLot p,int z) {
		for (int s:CrownLandmarks.SIDES) {
			p.put(s*5,1,z,p.c.base);
			p.box(s*5,2,z,s*5,12,z,Blocks.SPRUCE_FENCE);
			p.put(s*5,13,z,Blocks.LANTERN);
		}
		for (int x=-4;x<=4;x++) {
			int y=10+Math.abs(x)/2;
			p.put(x,y,z,Blocks.SPRUCE_SLAB);
			if (x==-2 || x==2) continue;
			Block dye=x<-2 ? Blocks.DYED_TERRACOTTA.red() : x<2 ? p.cloth() : Blocks.WOOL.white();
			p.box(x,y-3+(x&1),z,x,y-1,z,dye);
		}
	}

	private static void drapes(KingdomLot p,int z) {
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*5,1,z,s*5,8,z,Blocks.OAK_LOG);
			p.line(s*5,6,z,s*3,9,z,Blocks.OAK_WOOD);
		}
		for (int i=-5;i<=5;i++) {
			int y=9+(i+16)%3;
			p.box(i,8,z,i,y,z,Blocks.OAK_LEAVES);
			p.box(i,8,z+1,i,y-1,z+1,Blocks.AZALEA_LEAVES);
			if (i%3==0) {
				p.box(i,6,z,i,7,z,Blocks.IRON_CHAIN);
				p.hanging(i,5,z);
			} else p.box(i,7-Math.abs(i)/2,z+1,i,7,z+1,Blocks.OAK_LEAVES);
		}
	}

	// Cloth is stretched over stalls, with a narrow split between the two awnings.
	private static void fabric(KingdomLot p, int z, int height) {
		for (int s : CrownLandmarks.SIDES) {
			for (int j=-2; j<=2; j+=4) {
				p.put(s*5,1,z+j,p.c.base);
				p.box(s*5,2,z+j,s*5,height,z+j,Blocks.SPRUCE_FENCE);
				p.box(s*5,height-1,z+j,s,height-1,z+j,Blocks.SPRUCE_SLAB);
				p.put(s*5,height+1,z+j,Blocks.LANTERN);
			}
			for (int i=1; i<=5; i++) {
				int h=height+Math.min(1,i/4);
				p.box(s*i,h-1,z-1,s*i,h-1,z+1,p.cloth());
				p.put(s*i,h-1,z,i%2==0 ? Blocks.WOOL.white() : p.c.accent);
			}
			p.box(s, height-2,z,s,height-3,z,Blocks.IRON_CHAIN);
			p.hanging(s,height-4,z);
		}
	}

	private static void dyeRack(KingdomLot p) {
		p.box(-4,1,0,4,1,0,p.c.timber);
		p.put(-4,2,0,Blocks.LOOM);
		for (int i=-2; i<=4; i++) {
			Block cloth=i<0 ? Blocks.WOOL.yellow() : i<3 ? p.cloth() : Blocks.WOOL.red();
			p.box(i,2,0,i,i%3==0 ? 3 : 2,0,cloth);
		}
	}

	private static void cart(KingdomLot p, Block goods, Block crate) {
		p.box(-1,2,-2,1,2,2,Blocks.SPRUCE_PLANKS);
		p.box(-1,1,-2,1,1,1,Blocks.DARK_OAK_LOG);
		for (int s : CrownLandmarks.SIDES) {
			p.box(2*s,1,-1,2*s,1,1,Blocks.DARK_OAK_SLAB);
			p.box(2*s,2,-1,2*s,2,1,Blocks.DARK_OAK_PLANKS);
			p.put(2*s,2,0,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(2*s,3,0,Blocks.DARK_OAK_SLAB);
			p.box(s,2,2,s,2,4,Blocks.SPRUCE_SLAB);
			p.box(s,3,-2,s,3,1,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(0,3,-2,0,4,0,goods);
		p.put(0,3,1,crate);
	}

	private static void hoist(KingdomLot p) {
		p.box(-1,1,-1,0,1,1,Blocks.COBBLESTONE);
		p.box(0,2,0,0,10,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-1,9,0,3,9,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int i=1; i<=2; i++) p.stair(i,6+i,0,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.box(3,5,0,3,8,0,Blocks.IRON_CHAIN);
		p.workstation(3,4,0,Blocks.BARREL);
		p.put(0,11,0,Blocks.LANTERN);
	}

	private static void arbour(KingdomLot p, int z) {
		for (int s : CrownLandmarks.SIDES) {
			p.box(s*5,1,z,s*5,8,z,Blocks.OAK_WOOD);
			for (int i=0; i<5; i++) {
				int y=10-i*i/7;
				p.box(s*(i+1),y-1,z,s*i,y,z,Blocks.OAK_WOOD);
				p.box(s*i,y+1,z-1,s*i,y+2,z+1,i%3==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
				if (i>=3) p.box(s*i,y-2-i%2,z-1,s*i,y,z-1,Blocks.OAK_LEAVES);
			}
			p.box(s*3,6,z,s*3,8,z,Blocks.IRON_CHAIN);
			p.hanging(s*3,5,z);
		}
	}

	private static void beacon(KingdomLot p, int x, int z, int s) {
		p.box(x,1,z,x,2,z,Blocks.CHISELED_DEEPSLATE);
		p.box(x,3,z,x,10,z,Blocks.POLISHED_BASALT);
		p.box(x,9,z,x+s*2,9,z,Blocks.DEEPSLATE_BRICK_SLAB);
		p.put(x,11,z,Blocks.SOUL_LANTERN);
		p.box(x+s*2,7,z,x+s*2,8,z,Blocks.IRON_CHAIN);
		p.put(x+s*2,6,z,p.c.lamp);
		p.put(x+s*2,5,z,p.c.glass);
	}

	private static void star(KingdomLot p,int z) {
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int r=i*i+j*j;
			if (r<=9) p.put(i,0,z+j,r==0 ? p.c.lamp : i*j==0 || r==2 ? p.c.trim : p.c.base);
		}
	}

	private static void books(KingdomLot p) {
		p.box(-3,1,0,3,3,0,Blocks.BOOKSHELF);
		p.box(-3,4,0,3,4,0,Blocks.CHERRY_SLAB);
		p.box(-3,1,1,3,1,1,Blocks.SPRUCE_PLANKS);
		p.workstation(0,2,1,Blocks.LECTERN);
		p.put(2,2,1,Blocks.POTTED_ALLIUM);
		p.put(-3,2,1,Blocks.LANTERN);
	}

	private static void canal(KingdomLot p,int side) {
		if (!p.near(3,92,6,213)) return;
		for (int z=92; z<=213; z++) {
			if (!p.near(3,z,6,z) || Math.abs(z-156)<10) continue;
			boolean crossing=z==92 || z==213 || Math.abs(z-135)<=2 || Math.abs(z-201)<=5
					|| Math.abs(z-108)<=2 || Math.abs(z-122)<=2 || Math.abs(z-175)<=2 || Math.abs(z-189)<=1;
			boolean pile=(z+side)%8==0;
			p.box(3,-1,z,6,-1,z,p.c.base);
			p.box(3,0,z,6,1,z,Blocks.AIR);
			p.box(3,0,z,6,0,z,crossing ? Blocks.SPRUCE_PLANKS : Blocks.WATER);
			for (int i=3; i<=6; i+=3) {
				p.put(i,0,z,pile ? Blocks.SPRUCE_LOG : p.c.trim);
				if (pile && !crossing) {
					p.put(i,1,z,Blocks.SPRUCE_LOG);
					if (i==6) p.put(i,2,z,Blocks.LANTERN);
				}
			}
		}
	}
}
