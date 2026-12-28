package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The east bank of the principal street. The ground floor works in tandem with
 * the shop across the lane. The family lives above it, behind the public gallery. */
final class HouseTrades {
	private HouseTrades() {}

	// Meet the wagon track three blocks from the street centre. The tree to the
	// north and the next roof to the south leave six blocks either side of it.
	static void paint(KingdomLot p) {
		if (!p.near(-6,-7,6,13)) return;
		int city=p.c.index;
		var m=HouseStyle.of(p);
		p.box(-5,0,-6,5,0,8,m.foot());
		p.box(-4,0,-5,4,0,6,p.c.timber);
		p.box(-1,0,7,1,0,13,m.timber());
		p.box(-1,1,7,1,2,13,Blocks.AIR);
		for (int y=0;y<=6;y+=6) {
			HouseFront.wall(p.at(0,-6,2),5,y,2,city+1,y==0);
			for(int s:CrownLandmarks.SIDES)
				HouseFront.wall(p.at(s*5,0,-s),6,y,2+s,city+2,y==0);
			p.box(-4,y+6,-5,4,y+6,5,p.c.timber);
			p.box(-5,y+6,6,5,y+6,6,m.post());
		}
		HouseWorkrooms.fit(p,m);

		// Two deep shop windows and a public passage. The top floor opens
		// onto a different balcony or enclosed gallery at each address.
		for(int s:CrownLandmarks.SIDES) {
			p.box(2*s,1,6,2*s,5,6,m.post());
			p.box(3*s,1,6,4*s,1,7,m.timber());
			p.box(3*s,5,6,4*s,5,7,m.post());
			p.shutter(3*s,1,8,m.screen());
			p.shutter(4*s,1,8,m.screen());
			p.corbel(s,4,6,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(5*s,1,7,5*s,5,7,m.post());
			p.put(5*s,1,7,m.foot());
			p.box(5*s,6,6,5*s,12,7,m.post());
			p.put(s*2,1,7,m.foot());
			p.stair(s*2,2,7,m.stair(),Direction.NORTH);
			p.box(s*2,5,7,s*2,5,8,m.post());
			p.hanging(s*2,4,8);
			p.corbel(5*s,4,8,m.stair(),Direction.NORTH);
			p.box(5*s,2,8,5*s,3,8,m.timber());
			p.put(5*s,1,8,m.foot());
			for (int x=3;x<=4;x++) p.across(s*x,4,6,m.transom());
		}
		p.box(-2,5,6,2,5,6,m.post());
		p.box(-5,6,7,5,6,7,m.timber());
		p.box(-4,7,6,4,7,6,m.lower());
		p.box(-4,11,6,4,11,6,m.upper());
		for (int x=-4;x<=4;x++) {
			if (Math.abs(x)==2) p.box(x,7,6,x,11,6,m.post());
			else {
				p.across(x,8,6,Blocks.GLASS_PANE);
				p.across(x,9,6,Blocks.GLASS_PANE);
				p.across(x,10,6,m.transom());
			}
		}
		switch (city) {
			case 0 -> foundry(p,m);
			case 1 -> pottery(p,m);
			case 2 -> maltings(p,m);
			case 3 -> apothecary(p,m);
			case 4 -> signalHouse(p,m);
			case 5 -> glassworks(p,m);
			case 6 -> teaRooms(p,m);
		}
		HouseCrowns.build(p,m);
	}

	private static void foundry(KingdomLot p,HouseStyle m) {
		p.workstation(3,2,7,Blocks.BELL);
		p.workstation(-3,2,7,Blocks.GRINDSTONE);
		p.box(-4,6,7,4,6,8,m.post());
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,1,9,4*s,11,9,m.post());
			p.box(4*s,1,9,4*s,2,9,m.foot());
			p.corbel(3*s,4,9,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			for (int k=0;k<=3;k++) {
				p.box(s*(4-k),5+k,9,s*(4-k),6+k,9,m.timber());
				p.box(s*(4-k),7+k,7,s*(4-k),7+k,9,m.post());
				p.stair(s*(4-k),8+k,9,m.tile(),s<0 ? Direction.EAST : Direction.WEST);
			}
			p.box(4*s,10,7,4*s,10,9,m.post());
			p.box(5*s,10,8,5*s,11,8,Blocks.RED_NETHER_BRICKS);
		}
		p.box(0,9,7,0,11,9,m.post());
		p.put(0,8,9,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,7,9,Blocks.IRON_CHAIN);
		p.hanging(0,6,9);
	}

	private static void pottery(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			for (int x=3;x<=4;x++) {
				p.put(s*x,2,7,x==3 ? Blocks.FLOWER_POT : Blocks.POTTED_ORANGE_TULIP);
				p.put(s*x,8,7,m.timber());
				p.put(s*x,9,7,x==3 ? Blocks.FLOWER_POT : Blocks.POTTED_CACTUS);
			}
			p.box(s*5,1,9,s*5,9,9,Blocks.QUARTZ_PILLAR);
			p.put(s*5,1,9,Blocks.CHISELED_SANDSTONE);
			p.box(s*5,6,7,s*5,6,9,m.post());
			for (int i=1;i<=4;i++) {
				int h=12-i;
				p.box(i*s,h-1,9,i*s,11,9,m.upper());
				p.corbel(i*s,h-2,9,Blocks.RED_SANDSTONE_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			}
			p.put(4*s,10,9,Blocks.CHISELED_RED_SANDSTONE);
		}
		p.box(-6,12,7,6,12,9,m.timber());
		for(int x=-5;x<=5;x++) {
			p.stair(x,12,10,m.tile(),Direction.NORTH);
			if (Math.abs(x)>2) {
				p.put(x,10,10,m.slab());
				if (Math.abs(x)==4) p.put(x,9,10,Blocks.CHISELED_RED_SANDSTONE);
			}
		}
		p.box(-5,11,9,5,11,9,m.post());
		p.box(0,10,7,0,10,9,m.timber());
		p.put(0,9,9,Blocks.IRON_CHAIN);
		p.hanging(0,8,9);
	}

	private static void maltings(KingdomLot p,HouseStyle m) {
		p.box(3,2,7,4,2,7,Blocks.HAY_BLOCK);
		p.workstation(-4,2,7,Blocks.COMPOSTER);
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*4,1,9,s*4,6,9,m.post());
			p.box(s*5,1,9,s*5,2,9,Blocks.HAY_BLOCK);
			p.box(s*4,6,7,s*4,6,9,m.post());
			p.corbel(s*3,5,9,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(s*2,7,7,s*5,7,7,m.timber());
		}
		p.box(-5,6,9,5,6,9,m.post());
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,8,7,5*s,10,7,m.timber());
			p.box(5*s,11,6,5*s,11,8,m.post());
			p.corbel(4*s,10,7,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(3*s,8,8,4*s,8,8,m.timber());
			p.put(4*s,9,8,Blocks.POTTED_DANDELION);
			p.box(s*3,11,7,s*4,11,7,m.roof());
		}
		p.box(-5,7,8,5,7,9,m.roof());
		for (int x=-5;x<=5;x++) p.stair(x,7,10,m.tile(),Direction.NORTH);
		p.box(-2,11,6,-2,11,11,m.post());
		p.box(-2,6,11,-2,10,11,Blocks.IRON_CHAIN);
		p.put(-2,5,11,Blocks.HAY_BLOCK);
		p.put(-2,4,11,m.slab());
		p.box(2,7,7,2,10,7,m.post());
		p.hanging(2,5,9);
	}

	private static void apothecary(KingdomLot p,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			p.put(s*3,2,7,Blocks.POTTED_FERN);
			p.put(s*4,2,7,s<0 ? Blocks.POTTED_BROWN_MUSHROOM : Blocks.POTTED_OAK_SAPLING);
			p.box(s*5,0,8,s*5,8,8,Blocks.SPRUCE_LOG);
			p.box(s*4,7,7,s*5,7,9,Blocks.SPRUCE_LOG);
			p.box(s*4,7,7,s*4,11,7,m.post());
			p.box(s*2,6,7,s*4,6,9,m.timber());
			for (int x=1;x<=4;x++) p.across(s*x,7,9,Blocks.SPRUCE_FENCE);
			p.box(s*3,7,8,s*4,7,8,Blocks.MOSS_BLOCK);
			p.put(s*3,8,8,Blocks.FERN);
			p.box(s*5,7,8,s*5,10,9,Blocks.AZALEA_LEAVES);
			p.box(s*5,6,9,s*5,s<0?3:5,9,Blocks.FLOWERING_AZALEA_LEAVES);
			p.hanging(s*4,5,9);
		}
		p.box(-1,6,7,1,6,9,m.timber());
		p.box(-1,7,6,1,9,6,Blocks.AIR);
		p.put(0,7,9,m.post());
		p.put(0,8,9,Blocks.POTTED_OAK_SAPLING);
	}

	private static void signalHouse(KingdomLot p,HouseStyle m) {
		p.workstation(3,2,7,Blocks.BELL);
		p.put(-4,2,7,Blocks.DEAD_HORN_CORAL_BLOCK);
		p.box(-5,6,7,5,6,9,m.timber());
		p.box(-1,7,6,1,9,6,Blocks.AIR);
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*5,1,9,s*5,11,9,m.post());
			p.box(s*5,1,9,s*5,2,9,Blocks.PRISMARINE_BRICKS);
			p.box(s*5,11,6,s*5,11,9,m.post());
			p.corbel(s*4,5,9,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(4*s,7,9,4*s,8,9,m.post());
			p.put(4*s,9,9,Blocks.LANTERN);
			p.box(s*4,7,8,s*4,7,8,Blocks.BARREL);
		}
		for (int x=-3;x<=3;x++) p.across(x,7,9,Blocks.SPRUCE_FENCE);
		p.box(-5,11,9,5,11,9,m.post());
		for (int x=-5;x<=5;x++) {
			int k=x+5;
			Block flag=k%4<2 ? p.cloth() : Blocks.WOOL.white();
			p.box(x,12,7,x,12,9,m.roof());
			p.stair(x,12,10,m.tile(),Direction.NORTH);
			if (k%3!=0) p.put(x,10,9,flag);
		}
	}

	private static void glassworks(KingdomLot p,HouseStyle m) {
		p.workstation(3,2,7,Blocks.GRINDSTONE);
		p.put(-3,2,7,Blocks.STAINED_GLASS.lightBlue());
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*5,0,8,s*5,12,8,m.foot());
			p.box(s*5,2,9,s*5,6,9,Blocks.POLISHED_TUFF_WALL);
			p.put(s*5,1,9,m.foot());
			p.put(s*5,7,9,Blocks.CHISELED_TUFF_BRICKS);
			p.put(s*2,4,7,m.timber());
			p.put(s*2,5,7,m.post());
			for (int i=1;i<=4;i++) {
				int h=10-i;
				p.box(s*i,h,8,s*i,10,8,m.foot());
				p.corbel(s*i,h-1,8,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				if(i!=1) p.put(s*i,h,9,Blocks.POLISHED_TUFF);
			}
		}
		p.box(0,9,8,0,11,8,m.foot());
	}

	private static void teaRooms(KingdomLot p,HouseStyle m) {
		p.put(3,2,7,Blocks.POTTED_BAMBOO);
		p.put(-3,2,7,Blocks.CAKE);
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*5,1,9,s*5,7,9,m.post());
			p.box(s*5,5,7,s*5,5,9,m.post());
			p.box(s*3,4,9,s*3,5,9,Blocks.PEARLESCENT_FROGLIGHT);
			p.put(s*3,3,9,Blocks.CHERRY_SLAB);
			p.box(s*4,7,7,s*4,11,7,m.post());
			p.box(s,8,7,s*3,10,7,Blocks.STAINED_GLASS.white());
		}
		p.box(-5,6,9,5,6,9,m.post());
		for(int x=-6;x<=6;x++) {
			int y=Math.abs(x)>=5?7:6;
			p.box(x,y,7,x,y,9,m.post());
			p.stair(x,y,10,m.tile(),Direction.NORTH);
			p.put(x,y+1,9,m.ridge());
		}
		p.box(0,8,7,0,10,7,m.post());
		p.box(-4,7,8,4,7,8,m.timber());
		for(int s:CrownLandmarks.SIDES) {
			p.box(5*s,7,8,5*s,10,8,m.post());
			p.box(5*s,10,8,5*s,10,9,m.post());
			p.put(s*5,9,9,Blocks.OCHRE_FROGLIGHT);
			p.put(s*5,8,9,Blocks.CHERRY_SLAB);
			p.box(2*s,11,7,5*s,11,8,Blocks.STRIPPED_MANGROVE_WOOD);
		}
	}
}
