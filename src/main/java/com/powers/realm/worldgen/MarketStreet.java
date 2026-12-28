package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Working lanes by the palace. The market, guild shops, gardens and loading lane face different gates. */
final class MarketStreet {
	private MarketStreet() {}

	static void paint(KingdomLot p, int side) {
		if (!p.near(-11,88,11,213)) return;
		if (p.c.index==4) canal(p,side);
		switch (side) {
			case 0 -> fair(p);
			case 1 -> guilds(p);
			case 2 -> gardens(p);
			case 3 -> freight(p);
		}
	}

	private static void fair(KingdomLot p) {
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
				dyeRack(p.at(5,102,1));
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

	// One craft per street. Hang the work above the wagonway, where the residents
	// can see it without losing access to the houses or the cross-town shortcuts.
	private static void guilds(KingdomLot p) {
		switch (p.c.index) {
			case 0 -> {
				smithSign(p.at(5,142,0));
				pennant(p,-5,116,1);
				pennant(p,5,185,-1);
			}
			case 1 -> {
				dyeRack(p.at(-5,186,3));
				dyeLine(p,113);
				dyeLine(p,119);
				dyeLine(p,129);
			}
			case 2 -> {
				fabric(p,116,9);
				cart(p.at(-5,110,0),Blocks.HAY_BLOCK,Blocks.MELON);
			}
			case 3 -> {
				arbour(p,103);
				bower(p.at(-5,118,3));
			}
			case 4 -> {
				hoist(p.at(-5,116,0));
				cargo(p.at(-5,185,3));
			}
			case 5 -> {
				books(p.at(-5,116,3));
				beacon(p,5,114,-1);
				star(p,116);
			}
			case 6 -> {
				books(p.at(-5,130,3));
				fabric(p,130,10);
				books(p.at(5,130,1));
			}
		}
	}

	private static void gardens(KingdomLot p) {
		bower(p.at(-5,115,3));
		if (p.c.index!=4) bower(p.at(5,182,1));
		if (p.c.index==3 || p.c.index==6) {
			drapes(p,130);
			arbour(p,168);
		}
		if (p.c.index==5) star(p,182);
	}

	private static void bower(KingdomLot p) {
		var m=HouseStyle.of(p);
		Block leaf=switch(p.c.index) {
			case 0 -> Blocks.OAK_LEAVES;
			case 1, 2 -> Blocks.YELLOW_POPLAR_LEAVES;
			case 4 -> Blocks.BIRCH_LEAVES;
			case 5 -> Blocks.SPRUCE_LEAVES;
			case 6 -> Blocks.CHERRY_LEAVES;
			default -> Blocks.FLOWERING_AZALEA_LEAVES;
		};
		// The bench is recessed between raised beds. One branch descends to meet its trunk.
		p.box(-4,0,-1,4,0,1,m.foot());
		for(int x=-1;x<=1;x++) p.stair(x,1,0,m.stair(),Direction.NORTH);
		for(int sign:CrownLandmarks.SIDES) {
			p.box(sign*2,1,-1,sign*4,1,0,Blocks.MOSS_BLOCK);
			p.put(sign*3,2,0,p.c.index==5?Blocks.FERN:KingdomGardens.flower(p.c.index));
			p.put(sign*4,2,0,Blocks.AZALEA_LEAVES);
			for(int x=2;x<=4;x++) p.shutter(x*sign,1,1,m.screen());
			p.box(sign*3,2,-1,sign*3,5,-1,m.post());
			p.box(sign*3,5,-1,sign*3,5,1,m.post());
			p.corbel(sign*3,4,0,m.stair(),Direction.NORTH);
			p.box(sign*2,6,-1,sign*4,6,1,leaf);
		}
		p.box(-3,5,-1,3,5,-1,m.timber());
		p.box(-3,5,1,3,5,1,m.timber());
		p.box(-2,6,0,3,6,1,leaf);
		p.box(-2,7,-1,0,7,1,leaf);
		p.box(-4,3,-1,-4,5,0,leaf);
		p.box(1,4,2,2,5,2,leaf);
	}

	private static void freight(KingdomLot p) {
		Block bale=switch(p.c.index) {
			case 0 -> Blocks.COAL_BLOCK;
			case 1 -> p.cloth();
			case 2 -> Blocks.HAY_BLOCK;
			case 3 -> Blocks.OAK_LOG;
			case 4 -> Blocks.DRIED_KELP_BLOCK;
			case 5 -> Blocks.BOOKSHELF;
			default -> Blocks.CHERRY_LOG;
		};
		cart(p.at(-5,182,0),bale,Blocks.BARREL);
		hoist(p.at(-5,114,0));
		cargo(p.at(p.c.index==4?-5:5,128,p.c.index==4?3:1));
		if (p.c.index==4) cargo(p.at(-5,196,3));
	}

	private static void cargo(KingdomLot p) {
		p.box(-2,0,-1,2,0,1,Blocks.SPRUCE_PLANKS);
		p.box(-2,1,-1,2,1,0,Blocks.DARK_OAK_SLAB);
		p.workstation(-1,1,0,Blocks.BARREL);
		p.workstation(0,1,0,Blocks.BARREL);
		p.workstation(0,2,0,Blocks.BARREL);
		p.box(1,1,-1,1,2,0,p.c.timber);
		p.shutter(1,1,1,Blocks.SPRUCE_TRAPDOOR);
		p.shutter(1,2,1,Blocks.SPRUCE_TRAPDOOR);
		p.put(-1,2,0,Blocks.LANTERN);
	}

	private static void pennant(KingdomLot p, int x, int z, int s) {
		p.put(x,0,z,Blocks.STONE_BRICKS);
		p.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
		p.box(x,2,z,x,10,z,Blocks.DARK_OAK_FENCE);
		p.box(x-s,9,z,x+3*s,9,z,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.corbel(x+s,8,z,Blocks.DARK_OAK_STAIRS,s>0?Direction.WEST:Direction.EAST);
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
		// The old stepped slabs left daylight through the clothesline at each change in height.
		p.box(-5,11,z,5,11,z,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int x=-4;x<=4;x++) {
			if (Math.abs(x)==2) {
				p.put(x,10,z,Blocks.IRON_CHAIN);
				p.hanging(x,9,z);
				continue;
			}
			Block dye=x< -2 ? Blocks.WOOL.red() : x<2 ? p.cloth() : Blocks.WOOL.yellow();
			int hem=7+(x&1);
			p.box(x,hem,z,x,10,z,dye);
			p.put(x,hem,z,Blocks.WOOL.white());
			p.shutter(x,11,z+1,Blocks.ACACIA_TRAPDOOR);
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
				p.box(s*5,height-1,z+j,s,height-1,z+j,Blocks.STRIPPED_SPRUCE_WOOD);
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
		p.box(-1,1,0,1,1,0,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.box(-1,1,2,1,1,2,Blocks.DARK_OAK_SLAB);
		for (int s : CrownLandmarks.SIDES) {
			p.box(2*s,1,-1,2*s,1,1,Blocks.DARK_OAK_SLAB);
			p.box(2*s,2,-1,2*s,2,1,Blocks.DARK_OAK_PLANKS);
			p.put(2*s,2,0,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(2*s,3,0,Blocks.DARK_OAK_SLAB);
			p.box(s,2,2,s,2,4,Blocks.SPRUCE_SLAB);
			var side=p.at(s,0,s<0 ? 1 : 3);
			for (int z=-2;z<=1;z++) side.shutter(-s*z,3,0,Blocks.SPRUCE_TRAPDOOR);
			p.put(s,2,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(s,1,4,Blocks.DARK_OAK_FENCE);
			p.shutter(s,3,2,Blocks.DARK_OAK_TRAPDOOR);
		}
		p.box(0,3,-2,0,4,0,goods);
		p.workstation(0,3,1,crate);
		p.box(-1,3,-2,1,3,-2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(1,4,-2,Blocks.LANTERN);
	}

	private static void hoist(KingdomLot p) {
		p.box(-1,1,-1,0,1,1,Blocks.COBBLESTONE);
		p.box(0,2,0,0,10,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-1,9,0,3,9,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int i=1; i<=2; i++) p.stair(i,6+i,0,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.box(3,5,0,3,8,0,Blocks.IRON_CHAIN);
		p.workstation(3,4,0,Blocks.BARREL);
		p.box(0,2,-1,0,4,-1,Blocks.DARK_OAK_WOOD);
		p.put(0,3,1,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(3,9,0,Blocks.CUT_COPPER.waxed().weathered());
		p.box(-1,7,0,-1,8,0,Blocks.IRON_CHAIN);
		p.put(-1,6,0,Blocks.POLISHED_TUFF);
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
