package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The open courts along the avenues. Every district has one of each shared
 * service. The street beside the palace also has a workshop specific to the city. */
final class HouseYards {
	private HouseYards() {}

	static void paint(KingdomLot p,int side,boolean east) {
		if (!p.near(-5,-5,5,5)) return;
		var m=HouseStyle.of(p);
		p.box(-4,0,-4,4,0,4,m.foot());
		p.box(-3,0,-3,3,0,3,m.timber());
		p.box(-1,0,3,1,0,5,m.timber());
		switch(side) {
			case 0 -> {
				if (east) workshop(p,m);
				else weighHouse(p,m);
			}
			case 1 -> {
				if (east) washHouse(p,m);
				else signWriter(p,m);
			}
			case 2 -> {
				if (east) spring(p,m);
				else pergola(p,m);
			}
			case 3 -> {
				if (east) capstan(p,m);
				else loadingBay(p,m);
			}
		}
	}

	private static void workshop(KingdomLot p,HouseStyle m) {
		switch(p.c.index) {
			case 0 -> chainForge(p,m);
			case 1 -> glazeKiln(p,m);
			case 2 -> granary(p,m);
			case 3 -> glasshouse(p,m);
			case 4 -> sailLoft(p,m);
			case 5 -> lensGrinder(p,m);
			case 6 -> teaPavilion(p,m);
		}
	}

	// The striking floor is open to the road. The chimney steps in behind the hood.
	private static void chainForge(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-4,4,0,3,Blocks.POLISHED_ANDESITE);
		p.box(-4,1,-4,1,5,-2,Blocks.BRICKS);
		p.box(-3,5,-4,0,7,-2,Blocks.BRICKS);
		p.box(-2,8,-4,-1,12,-3,Blocks.GRANITE);
		p.box(-2,11,-4,-1,11,-3,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(-2,13,-4,-1,13,-3,Blocks.BRICK_SLAB);
		p.box(-3,1,-2,0,4,-2,m.foot());
		for(int x=-2;x<=-1;x++) {
			p.workstation(x,1,-2,Blocks.BLAST_FURNACE);
			p.put(x,2,-2,Blocks.SHROOMLIGHT);
			p.shutter(x,2,-1,Blocks.IRON_TRAPDOOR);
		}
		for(int x=-4;x<=1;x++) {
			p.put(x,5,-1,Blocks.POLISHED_BLACKSTONE);
			p.stair(x,6,-1,Blocks.BRICK_STAIRS,Direction.NORTH);
		}
		p.box(4,1,2,4,7,2,m.post());
		p.box(-3,1,2,-3,7,2,m.post());
		p.box(-4,7,2,5,7,2,m.post());
		p.box(-3,6,1,-3,6,-1,m.post());
		p.box(-2,3,2,-2,6,2,Blocks.IRON_CHAIN);
		p.box(3,4,2,3,6,2,Blocks.IRON_CHAIN);
		p.hanging(3,3,2);
		p.put(-2,2,2,Blocks.ANVIL);
		p.put(-2,1,2,Blocks.POLISHED_BLACKSTONE);
		p.put(-3,1,3,Blocks.WATER_CAULDRON);
		p.workstation(2,1,2,Blocks.SMITHING_TABLE);
		p.box(2,1,-4,4,1,-2,Blocks.COAL_BLOCK);
		p.box(3,2,-4,4,2,-3,Blocks.COAL_BLOCK);
	}

	private static void glazeKiln(KingdomLot p,HouseStyle m) {
		p.box(-3,1,-4,3,2,0,Blocks.BRICKS);
		p.box(-3,1,-3,3,3,-1,Blocks.BRICKS);
		p.box(-2,2,-4,2,4,0,m.post());
		p.box(-1,3,-3,1,6,-1,Blocks.TERRACOTTA);
		p.box(-1,6,-3,1,6,-1,m.roof());
		p.box(0,7,-2,0,9,-2,Blocks.BRICKS);
		p.put(0,10,-2,Blocks.BRICK_SLAB);
		for (int x=-1;x<=1;x++) {
			p.workstation(x,1,0,Blocks.FURNACE);
			p.corbel(x,2,1,m.stair(),Direction.NORTH);
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*4,1,0,s*4,5,4,m.timber());
			for(int h=1;h<=5;h+=2) p.box(s*3,h,0,s*3,h,4,m.post());
			for(int h=2;h<=4;h+=2) {
				p.put(s*3,h,1,Blocks.FLOWER_POT);
				p.put(s*3,h,2,h==4 ? Blocks.POTTED_CACTUS : Blocks.POTTED_ORANGE_TULIP);
				p.put(s*3,h,3,Blocks.FLOWER_POT);
			}
			p.stair(s*3,6,4,m.tile(),Direction.NORTH);
			p.put(4*s,1,5,m.foot());
			p.put(4*s,2,5,Blocks.LANTERN);
		}
		p.put(2,1,1,Blocks.WATER_CAULDRON);
		p.put(-2,1,1,Blocks.CLAY);
	}

	// Raised bin with two chutes flanking the central passage. Sacks can be
	// moved all the way from the unloading floor to the grain store.
	private static void granary(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			for (int z:new int[]{-3,1}) {
				p.box(3*s,1,z,3*s,7,z,m.post());
				p.put(3*s,1,z,m.foot());
				p.corbel(2*s,3,z,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			}
			p.box(2*s,1,1,2*s,3,1,Blocks.HAY_BLOCK);
			p.put(2*s,1,2,Blocks.COMPOSTER);
			p.box(2*s,5,-3,2*s,8,1,Blocks.HAY_BLOCK);
			p.box(3*s,5,-2,3*s,6,0,Blocks.OAK_PLANKS);
			for(int x=1;x<=3;x++) p.shutter(s*x,5,2,m.screen());
		}
		p.box(-3,4,-3,3,4,1,m.post());
		p.box(-1,5,-3,1,8,1,m.timber());
		p.box(0,5,1,0,9,1,m.post());
		p.box(0,8,2,0,8,4,m.post());
		p.box(0,5,4,0,7,4,Blocks.IRON_CHAIN);
		p.hanging(0,4,4);
		for(int x=-4;x<=4;x++) {
			int top=11-Math.abs(x);
			p.box(x,top-1,-4,x,top-1,2,m.post());
			for(int z=-4;z<=2;z++) {
				if (x==0) p.put(0,top,z,m.roof());
				else p.stair(x,top,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
		}
	}

	private static void glasshouse(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,-4,4*s,5,3,Blocks.GLASS);
			p.box(4*s,1,-4,4*s,1,3,m.foot());
			p.box(2*s,1,-3,3*s,1,2,Blocks.MOSS_BLOCK);
			p.put(2*s,2,2,Blocks.FLOWERING_AZALEA);
			p.put(2*s,2,1,Blocks.FERN);
			p.put(3*s,2,0,Blocks.AZALEA);
			p.put(3*s,2,-2,Blocks.POTTED_OAK_SAPLING);
			p.put(2*s,2,-2,Blocks.POPPY);
			p.put(3*s,1,4,Blocks.COMPOSTER);
			p.box(4*s,4,4,4*s,5,4,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(3*s,5,4,4*s,6,4,Blocks.AZALEA_LEAVES);
		}
		p.box(-4,1,-4,4,5,-4,Blocks.GLASS);
		p.box(-2,1,-3,2,1,-3,m.timber());
		p.put(0,1,-3,Blocks.WATER_CAULDRON);
		p.put(-1,2,-3,Blocks.BREWING_STAND);
		p.put(1,2,-3,Blocks.LANTERN);
		for (int z=-4;z<=3;z++) {
			boolean arch=z==-4 || z==0 || z==3;
			if (arch) for(int s:CrownLandmarks.SIDES) p.box(s*4,1,z,s*4,5,z,m.post());
			for (int x=-4;x<=4;x++) {
				int top=8-Math.abs(x)*2/3;
				p.put(x,top,z,arch || x==0 ? m.post() : Blocks.GLASS);
				if (x%3!=0 && Math.abs(x)!=4) p.put(x,top-1,z,arch ? m.post() : Blocks.GLASS);
			}
		}
		p.box(-4,5,3,4,5,3,m.post());
		p.hanging(0,4,3);
	}

	private static void sailLoft(KingdomLot p,HouseStyle m) {
		p.box(-5,0,-4,5,0,4,m.timber());
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*4,1,-1,s*4,10,-1,m.post());
			p.box(s*4,1,-2,s*4,2,0,Blocks.DARK_OAK_LOG);
			p.put(s*4,11,-1,Blocks.LANTERN);
			p.box(s*3,4,-1,s*3,8,-1,p.cloth());
			p.box(s*3,3,-1,s*3,4,-1,Blocks.WOOL.white());
		}
		p.box(-5,9,-1,5,9,-1,m.post());
		p.box(-2,5,-1,2,8,-1,Blocks.WOOL.white());
		p.box(-2,3,0,2,5,0,Blocks.WOOL.white());
		p.box(-2,2,0,2,2,0,p.cloth());
		p.box(-1,1,0,1,1,0,Blocks.WOOL.white());
		p.box(-3,1,2,-2,1,3,m.post());
		p.workstation(-2,1,3,Blocks.LOOM);
		p.workstation(2,1,3,Blocks.BARREL);
		p.workstation(3,1,3,Blocks.BARREL);
		p.put(3,2,3,Blocks.WOOL.white());
	}

	private static void lensGrinder(KingdomLot p,HouseStyle m) {
		// The copper ring cradles a sample of each colour in the night lens.
		p.box(-4,1,-3,4,1,-1,m.post());
		p.box(-3,2,-2,3,2,-2,m.foot());
		for(int x=-4;x<=4;x++) {
			int a=Math.abs(x), low=switch(a) { case 4->5; case 3->3; case 2->2; default->1; };
			p.box(x,low,-2,x,12-low,-2,Blocks.CUT_COPPER.waxed().exposed());
			if(a==4) continue;
			p.box(x,low+1,-2,x,11-low,-2,a==3 ? Blocks.STAINED_GLASS.blue() :
					a==2 ? Blocks.STAINED_GLASS.lightBlue() : Blocks.GLASS);
			p.put(x,6,-2,m.post());
		}
		p.box(0,2,-2,0,10,-2,m.post());
		p.put(0,6,-1,Blocks.SEA_LANTERN);
		p.box(-4,1,-1,-4,6,-1,m.foot());
		p.box(4,1,-1,4,6,-1,m.foot());
		p.box(-3,1,2,-1,1,2,m.timber());
		p.workstation(-2,2,2,Blocks.GRINDSTONE);
		p.workstation(2,1,2,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(3,1,2,Blocks.BARREL);
		p.put(3,2,2,Blocks.LANTERN);
	}

	private static void teaPavilion(KingdomLot p,HouseStyle m) {
		for(int s:CrownLandmarks.SIDES) {
			for(int z:new int[]{-3,3}) {
				p.box(3*s,1,z,3*s,6,z,m.post());
				p.put(3*s,1,z,m.foot());
				p.corbel(2*s,5,z,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				p.box(3*s,4,z+1,3*s,5,z+1,Blocks.PEARLESCENT_FROGLIGHT);
				p.put(3*s,3,z+1,Blocks.CHERRY_SLAB);
			}
			p.box(3*s,6,-3,3*s,6,3,m.post());
			for(int z=-1;z<=1;z++) p.stair(s*2,1,z,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(s*3,1,-2,s*3,1,2,m.timber());
		}
		p.box(-3,6,-3,3,6,-3,m.post());
		p.box(-3,6,3,3,6,3,m.post());
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
			int a=Math.abs(x),b=Math.abs(z), r=Math.max(a,b);
			int y=r==5 ? 7 : 11-r;
			if (Math.min(a,b)>=4) y++;
			p.put(x,y,z,r==4 ? m.timber() : m.roof());
			if (a==b || r==5) p.put(x,y+1,z,m.ridge());
		}
		p.box(0,1,-1,0,1,1,m.timber());
		p.put(0,2,1,Blocks.FLOWER_POT);
		p.put(0,2,0,Blocks.CAKE);
		p.put(0,2,-1,Blocks.FLOWER_POT);
		p.put(0,12,0,m.post());
		p.put(0,13,0,Blocks.LANTERN);
	}

	private static void weighHouse(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,-3,4*s,6,-3,m.post());
			p.box(4*s,1,2,4*s,6,2,m.post());
			p.box(4*s,6,-3,4*s,6,2,m.post());
			p.box(4*s,1,-4,4*s,2,-2,m.foot());
			p.box(4*s,1,1,4*s,2,3,m.foot());
			p.put(4*s,3,3,Blocks.LANTERN);
			p.box(2*s,3,1,2*s,4,1,Blocks.IRON_CHAIN);
			p.box(2*s-1,1,1,2*s+1,1,1,m.slab());
			p.workstation(2*s,2,1,s<0 ? Blocks.BARREL : Blocks.ANVIL);
		}
		p.box(-4,6,-3,4,6,-3,m.post());
		p.box(-4,6,2,4,6,2,m.post());
		p.box(-3,5,1,3,5,1,m.timber());
		p.box(0,5,-3,0,6,2,m.post());
		p.put(0,5,2,p.c.lamp);
		for(int z=-4;z<=3;z++) {
			int h=10-Math.min(Math.abs(z),Math.abs(z+1));
			p.box(-5,h-1,z,5,h-1,z,m.post());
			for (int x=-5;x<=5;x++) {
				if(z==0 || z==-1) p.put(x,h,z,m.roof());
				else p.stair(x,h,z,m.tile(),z>0 ? Direction.NORTH : Direction.SOUTH);
			}
		}
		p.box(-3,1,-3,3,1,-3,m.timber());
		p.workstation(0,2,-3,Blocks.LECTERN);
		p.workstation(3,2,-3,Blocks.BARREL);
		p.put(-3,2,-3,HouseFront.pot(p.c.index));
	}

	private static void signWriter(KingdomLot p,HouseStyle m) {
		// Samples hang from one side of a two-storey guild standard.
		p.box(-4,1,-3,-1,2,-2,Blocks.BOOKSHELF);
		p.box(-4,3,-3,-1,3,-2,m.slab());
		p.box(-3,1,-1,-3,13,-1,m.post());
		p.box(-4,1,-1,-2,2,-1,m.foot());
		p.put(-3,14,-1,Blocks.LANTERN);
		p.box(-4,12,-1,4,12,-1,m.post());
		p.box(-2,8,-1,-2,11,-1,m.timber());
		p.box(-1,10,-1,-1,11,-1,m.timber());
		p.box(0,6,-1,3,11,-1,p.cloth());
		p.box(0,5,-1,0,7,-1,Blocks.WOOL.white());
		p.box(3,5,-1,3,7,-1,Blocks.WOOL.white());
		p.box(1,9,-1,2,10,-1,Blocks.WOOL.white());
		p.box(-3,1,2,0,1,2,m.post());
		p.workstation(-1,2,2,Blocks.LECTERN);
		p.workstation(2,1,2,Blocks.LOOM);
		p.workstation(3,1,2,Blocks.BARREL);
		p.put(-3,2,2,Blocks.FLOWER_POT);
		p.put(-2,2,2,Blocks.LANTERN);
	}

	private static void washHouse(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-4,4,1,1,m.foot());
		p.box(-3,1,-3,3,1,0,Blocks.WATER);
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,0,4*s,7,0,m.post());
			p.put(4*s,8,0,Blocks.LANTERN);
			p.put(3*s,1,2,Blocks.WATER_CAULDRON);
			p.put(2*s,1,2,Blocks.BARREL);
			p.put(2*s,2,2,HouseFront.pot(p.c.index));
			p.box(s*2,4,0,s*3,6,0,s<0 ? p.cloth() : Blocks.WOOL.white());
		}
		p.box(-5,7,0,5,7,0,m.post());
		for(int x=-4;x<=4;x++) if (Math.abs(x)>=2) p.stair(x,1,4,m.stair(),Direction.SOUTH);
	}

	private static void spring(KingdomLot p,HouseStyle m) {
		// Water emerges at the lion's mouth above a stepped, closed basin.
		p.box(-3,-1,-3,3,1,2,m.foot());
		p.box(-2,0,-2,2,1,1,Blocks.WATER);
		p.box(-3,1,-4,3,4,-3,m.foot());
		p.box(-2,5,-4,2,6,-3,m.timber());
		p.box(-1,7,-4,1,7,-3,m.post());
		p.put(0,6,-3,p.c.lamp);
		p.box(-1,2,-3,1,4,-3,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,4,-2,m.post());
		p.put(0,3,-2,Blocks.WATER);
		p.fallingWater(0,2,-2);
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,-4,4*s,2,-1,Blocks.MOSS_BLOCK);
			p.put(4*s,3,-1,Blocks.FLOWERING_AZALEA);
			p.put(3*s,5,-3,Blocks.LANTERN);
			p.box(3*s,1,2,3*s,2,2,m.post());
			p.put(3*s,3,2,HouseFront.pot(p.c.index));
			p.box(s*3,1,4,s*4,1,4,m.slab());
		}
	}

	private static void pergola(KingdomLot p,HouseStyle m) {
		Block canopy=p.c.index==6 ? Blocks.CHERRY_LEAVES : Blocks.FLOWERING_AZALEA_LEAVES;
		for (int x=-4;x<=4;x+=4) {
			for(int z:new int[]{-3,2}) {
				if (x==0 && z==2) continue;
				p.box(x,1,z,x,6,z,m.post());
				p.put(x,1,z,m.foot());
			}
			p.box(x,6,-4,x,6,3,m.post());
			p.box(x,7,-4,x,7,3,canopy);
		}
		for (int z=-3;z<=3;z+=2) {
			p.box(-5,6,z,5,6,z,m.timber());
			p.box(-5,7,z,5,7,z,Blocks.AZALEA_LEAVES);
		}
		p.box(-5,5,2,-5,7,3,canopy);
		p.box(4,3,3,4,6,3,canopy);
		p.hanging(-2,5,3);
		p.hanging(2,5,3);
		for(int x=-3;x<=3;x++) p.stair(x,1,-2,m.stair(),Direction.NORTH);
		p.box(-2,1,0,2,1,0,m.timber());
		p.put(0,2,0,HouseFront.pot(p.c.index));
		p.put(2,2,0,Blocks.CAKE);
	}

	private static void capstan(KingdomLot p,HouseStyle m) {
		p.box(-5,0,-3,4,0,3,m.timber());
		p.box(-4,1,-3,-2,2,-1,m.foot());
		p.box(-3,1,-2,-3,11,-2,m.post());
		p.box(-4,9,-2,4,9,-2,m.post());
		p.put(-3,12,-2,Blocks.LANTERN);
		p.box(-2,5,-2,-2,8,-2,m.timber());
		p.box(-1,6,-2,-1,8,-2,m.timber());
		p.box(0,7,-2,0,8,-2,m.timber());
		p.put(1,8,-2,m.timber());
		p.box(3,4,-2,3,8,-2,Blocks.IRON_CHAIN);
		p.box(2,1,-3,4,1,-1,m.slab());
		p.box(2,2,-3,4,2,-1,m.post());
		p.workstation(3,3,-2,Blocks.BARREL);
		p.workstation(-3,1,1,Blocks.GRINDSTONE);
		p.box(-4,1,2,-2,1,3,Blocks.BARREL);
		p.put(-4,2,2,Blocks.LANTERN);
	}

	private static void loadingBay(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,-4,4*s,7,-4,m.post());
			p.box(4*s,1,1,4*s,5,1,m.post());
			p.box(s*4,1,2,s*4,1,4,m.post());
			p.put(4*s,2,4,Blocks.LANTERN);
			p.box(4*s,5,-4,4*s,5,1,m.timber());
			p.box(4*s,1,0,4*s,2,-3,m.foot());
		}
		for(int z=-5;z<=2;z++) {
			int h=6+(2-z)/3;
			p.box(-5,h,z,5,h,z,m.roof());
			p.box(-5,h+1,z,5,h+1,z,m.ridge());
		}
		p.box(-4,5,1,4,5,1,m.post());
		p.hanging(0,4,1);
		p.box(-3,1,-4,3,1,-3,m.post());
		Block load=switch(p.c.index) {
			case 0 -> Blocks.COAL_BLOCK;
			case 1 -> p.cloth();
			case 2 -> Blocks.HAY_BLOCK;
			case 3 -> Blocks.SPRUCE_LOG;
			case 4 -> Blocks.DRIED_KELP_BLOCK;
			case 5 -> Blocks.POLISHED_TUFF;
			default -> Blocks.BOOKSHELF;
		};
		p.box(-3,2,-4,-1,3,-3,load);
		p.workstation(3,2,-3,Blocks.BARREL);
		p.workstation(2,2,-3,Blocks.BARREL);
		p.box(2,1,1,3,1,3,Blocks.BARREL);
		p.put(2,2,2,Blocks.BARREL);
	}
}
