package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The first premises on the road to the return gate. The workshop opens to the street
 * under the family's upper rooms. Coordinates start at the middle of the shop floor. */
final class FirstStreet {
	private FirstStreet() {}

	static void shop(KingdomLot p) {
		if (!p.near(-7,-8,7,12)) return;
		var m=HouseStyle.of(p);
		int city=p.c.index;
		HousePlan plan=switch(city) {
			case 0,4 -> HousePlan.TWIN;
			case 1,5 -> HousePlan.HALL;
			case 2,3 -> HousePlan.SALTBOX;
			default -> HousePlan.LOGGIA;
		};
		plan.raise(p,5,6,city==0 || city==5 ? 3 : 2, switch(city) {
			case 0 -> 6; case 1 -> 15; case 2 -> 9; case 3 -> 18;
			case 4 -> 12; case 5 -> 21; default -> 3;
		},true);

		// A broad opening cut into the shopfront, with an unobstructed loading aisle.
		p.box(-4,1,6,4,5,8,Blocks.AIR);
		p.box(-2,5,0,4,5,0,m.post());
		p.box(-5,0,6,5,0,8,m.foot());
		p.box(-1,0,6,1,0,12,m.timber());
		p.box(-1,1,6,1,2,12,Blocks.AIR);
		p.box(-4,5,6,4,5,7,m.post());
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*5,1,7,s*5,5,7,m.post());
			p.box(s*2,1,6,s*2,5,6,m.post());
			p.corbel(s,4,6,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(s*3,1,6,s*4,1,7,m.timber());
			p.shutter(s*3,1,8,m.screen());
			p.shutter(s*4,1,8,m.screen());
			p.box(s*2,1,7,s*2,1,7,m.foot());
			p.corbel(s*2,4,7,m.stair(),Direction.NORTH);
		}
		p.put(0,4,0,Blocks.IRON_CHAIN);
		p.hanging(0,3,0);
		p.workstation(-2,1,-5,Blocks.BARREL);
		p.put(-2,2,-5,Blocks.LANTERN);
		switch (city) {
			case 0 -> armourer(p,m);
			case 1 -> tailor(p,m);
			case 2 -> apiary(p,m);
			case 3 -> glasshouse(p,m);
			case 4 -> chandlery(p,m);
			case 5 -> clockmaker(p,m);
			case 6 -> printer(p,m);
		}
		shopfront(p,m,city);
	}

	// The stair hugs the left wall. Fit the stock and counters into the right
	// window recess and keep a clear walk from the display to the workbench.
	private static void shopfront(KingdomLot p,HouseStyle m,int city) {
		for (int sign : CrownLandmarks.SIDES) {
			p.box(2*sign,5,-4,2*sign,5,4,m.post());
			p.corbel(2*sign,4,4,m.stair(),Direction.SOUTH);
			if (sign<0 || city!=2 && city!=3 && city!=0) {
				p.put(2*sign,4,-2,Blocks.IRON_CHAIN);
				p.hanging(2*sign,3,-2);
			}
		}
		p.box(2,1,4,4,1,4,m.timber());
		p.shutter(2,1,5,m.screen());
		p.shutter(4,1,5,m.screen());
		p.put(4,2,4,Blocks.LANTERN);
		switch (city) {
			case 0 -> {
				p.put(2,2,4,Blocks.POLISHED_BLACKSTONE_WALL);
				p.workstation(3,2,4,Blocks.GRINDSTONE);
				p.box(2,0,0,2,0,3,Blocks.POLISHED_ANDESITE);
			}
			case 1 -> {
				p.put(2,2,4,Blocks.WOOL.yellow());
				p.put(3,2,4,Blocks.WOOL.red());
				p.box(2,4,1,4,4,1,Blocks.ACACIA_WOOD);
				p.box(4,2,1,4,3,1,Blocks.WOOL.orange());
				p.put(3,3,1,Blocks.WOOL.yellow());
			}
			case 2 -> {
				p.put(2,2,4,Blocks.CAKE);
				p.put(3,2,4,Blocks.POTTED_DANDELION);
				p.box(4,1,2,4,2,2,Blocks.HAY_BLOCK);
				p.put(3,1,2,Blocks.HONEYCOMB_BLOCK);
			}
			case 3 -> {
				p.put(2,2,4,Blocks.POTTED_RED_TULIP);
				p.put(3,2,4,Blocks.POTTED_OAK_SAPLING);
				p.box(4,4,0,4,4,4,Blocks.AZALEA_LEAVES);
				p.put(4,3,2,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			case 4 -> {
				p.put(2,2,4,Blocks.DEAD_BRAIN_CORAL_BLOCK);
				p.put(3,2,4,Blocks.CARPET.blue());
				p.box(2,1,0,2,1,2,Blocks.DARK_OAK_PLANKS);
				p.put(2,2,1,Blocks.CARPET.white());
				p.put(2,2,2,Blocks.CARPET.blue());
			}
			case 5 -> {
				p.put(2,2,4,Blocks.CHISELED_COPPER.waxed().exposed());
				p.put(3,2,4,Blocks.CHISELED_TUFF_BRICKS);
			}
			case 6 -> {
				p.put(2,2,4,Blocks.BOOKSHELF);
				p.put(3,2,4,Blocks.CARPET.white());
				p.box(4,1,1,4,2,3,Blocks.BOOKSHELF);
			}
		}
	}

	private static void armourer(KingdomLot p, HouseStyle m) {
		// A wide fire mouth, two separate flues and a brick cheek for the quenching trough.
		p.box(-1,1,-5,4,5,-4,Blocks.BRICKS);
		p.box(0,1,-3,3,1,-3,Blocks.POLISHED_BLACKSTONE);
		p.box(0,2,-4,2,3,-4,Blocks.SHROOMLIGHT);
		p.box(0,2,-3,2,3,-3,Blocks.AIR);
		for (int x=0;x<=2;x++) p.across(x,2,-3,Blocks.IRON_BARS);
		for(int x:new int[]{-1,3}) {
			p.box(x,1,-3,x,4,-3,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.put(x,4,-3,Blocks.CHISELED_TUFF_BRICKS);
		}
		p.box(-1,5,-3,3,5,-3,Blocks.POLISHED_BLACKSTONE);
		p.box(0,4,-3,2,4,-3,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.put(1,1,-1,Blocks.ANVIL);
		p.put(3,1,-1,Blocks.WATER_CAULDRON);
		p.workstation(4,1,0,Blocks.SMITHING_TABLE);
		p.box(4,1,1,4,2,2,Blocks.COAL_BLOCK);
		p.workstation(3,2,7,Blocks.GRINDSTONE);
		p.put(-4,2,7,Blocks.ANVIL);
		// The hot shop is marked by brick smoke stacks outside the gable.
		for (int x=2;x<=4;x+=2) {
			int h=x==2?28:25;
			p.box(x,1,-7,x,h,-7,Blocks.BRICKS);
			for (int y=5;y<h;y+=6) p.put(x,y,-7,Blocks.POLISHED_BLACKSTONE);
			p.put(x,h,-7,Blocks.CHISELED_STONE_BRICKS);
			p.put(x,h+1,-7,Blocks.BRICK_WALL);
		}
		for (int x=-5;x<=5;x++) {
			p.stair(x,5,8,m.tile(),Direction.NORTH);
			if (Math.abs(x)>2) p.put(x,4,8,Blocks.RED_NETHER_BRICK_SLAB);
		}
		// Split pennons hang from the guard's loft, leaving the arched opening clear.
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,6,8,5*s,15,8,m.post());
			p.box(4*s,13,9,6*s,13,9,Blocks.DARK_OAK_WOOD);
			for (int i=4;i<=6;i++) {
				p.box(i*s,i==5?8:9,9,i*s,12,9,p.cloth());
				p.put(i*s,i==5?11:10,9,Blocks.WOOL.yellow());
			}
		}
	}

	private static void tailor(KingdomLot p, HouseStyle m) {
		// The two dyed warps share a beam. Leave a yard of cloth on the cutting table.
		p.box(-1,1,-5,4,1,-5,Blocks.ACACIA_PLANKS);
		p.box(-1,5,-5,4,5,-5,Blocks.STRIPPED_ACACIA_WOOD);
		for (int i=0;i<=3;i++) {
			p.box(i,2,-5,i,4,-5,i==0?Blocks.WOOL.yellow():i==3?Blocks.WOOL.red():p.cloth());
			p.put(i,3,-5,i%2==0?Blocks.WOOL.white():Blocks.WOOL.yellow());
		}
		p.workstation(0,1,-4,Blocks.LOOM);
		p.workstation(2,1,-4,Blocks.LOOM);
		p.box(1,1,-1,3,1,1,Blocks.ACACIA_PLANKS);
		p.box(1,2,-1,2,2,1,Blocks.CARPET.orange());
		p.put(3,2,1,Blocks.FLOWER_POT);
		p.put(4,1,-3,Blocks.WATER_CAULDRON);
		p.box(-4,2,7,-3,2,7,p.cloth());
		p.put(4,2,7,Blocks.POTTED_ORANGE_TULIP);
		// A pair of recessed storefronts share one pleated shade and a small rooftop drum.
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,1,9,5*s,9,9,m.post());
			p.put(5*s,1,9,Blocks.CHISELED_SANDSTONE);
			p.box(5*s,6,7,5*s,6,9,m.timber());
			p.hanging(5*s,5,8);
			p.box(5*s,10,8,5*s,10,9,m.timber());
		}
		for (int u=-5;u<=5;u++) {
			Block dye=Math.abs(u)%3==1?Blocks.WOOL.white():p.cloth();
			p.box(u,10,8,u,10,10,dye);
			p.box(u,9,10,u,9,11,dye);
			if ((u&1)==0) p.put(u,8,11,dye);
		}
		for (int x=1;x<=5;x++) for (int z=-6;z<=-2;z++) {
			int d=Math.abs(x-3)+Math.abs(z+4);
			if (d>3) continue;
			p.box(x,12,z,x,15,z,d>1?m.upper():Blocks.AIR);
			p.put(x,16,z,m.post());
			if(d<=2) p.put(x,17,z,m.roof());
			if(d<=1) p.put(x,18,z,m.ridge());
		}
		p.put(3,14,-2,Blocks.OCHRE_FROGLIGHT);
		p.put(3,19,-4,Blocks.GOLD_BLOCK);
	}

	private static void apiary(KingdomLot p, HouseStyle m) {
		// A sheltered comb press, wax shelves and a neighbouring bread oven.
		p.box(-1,1,-5,4,4,-5,Blocks.MUD_BRICKS);
		p.box(-1,3,-5,4,3,-5,Blocks.OAK_PLANKS);
		for (int x=-1;x<=3;x+=2) {
			p.put(x,2,-5,Blocks.HONEYCOMB_BLOCK);
			p.put(x,4,-5,Blocks.POTTED_DANDELION);
		}
		p.workstation(3,1,-4,Blocks.SMOKER);
		p.box(1,1,-2,3,1,-1,Blocks.STRIPPED_OAK_WOOD);
		p.box(1,2,-2,1,4,-2,m.post());
		p.box(3,2,-2,3,4,-2,m.post());
		p.box(1,4,-2,3,4,-2,m.post());
		p.put(2,3,-2,Blocks.OAK_FENCE);
		p.put(2,2,-2,Blocks.HONEYCOMB_BLOCK);
		p.put(2,2,-1,Blocks.CAKE);
		p.put(-4,2,7,Blocks.CAKE);
		p.put(3,2,7,Blocks.HONEYCOMB_BLOCK);
		p.put(4,2,7,Blocks.POTTED_DANDELION);
		for (int x=-5;x<=5;x++) {
			p.box(x,5,8,x,5,9,m.roof());
			p.stair(x,5,10,m.tile(),Direction.NORTH);
			p.put(x,6,8,m.ridge());
			if (Math.abs(x)==5) p.box(x,1,9,x,4,9,m.post());
		}
		for(int s:CrownLandmarks.SIDES) {
			p.box(4*s,6,8,4*s,7,8,Blocks.HAY_BLOCK);
			p.put(3*s,6,8,Blocks.HAY_BLOCK);
			p.put(3*s,4,9,Blocks.IRON_CHAIN);
			p.hanging(3*s,3,9);
		}
	}

	private static void glasshouse(KingdomLot p, HouseStyle m) {
		// A glazed half-apse behind the potting bench. Its sill runs around three sides.
		p.box(-1,1,-6,4,1,-4,m.timber());
		p.box(-1,2,-6,4,4,-6,Blocks.GLASS);
		p.box(2,1,-3,4,1,1,m.timber());
		p.box(0,2,-5,3,2,-5,Blocks.MOSS_BLOCK);
		p.box(1,3,-5,1,4,-5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,3,-5,Blocks.FERN);
		p.put(3,3,-5,Blocks.AZALEA);
		p.put(4,2,-3,Blocks.WATER_CAULDRON);
		p.box(2,2,-2,2,2,0,Blocks.POTTED_FERN);
		p.put(-4,2,7,Blocks.POTTED_OAK_SAPLING);
		p.put(-3,2,7,Blocks.POTTED_FERN);
		p.put(3,2,7,Blocks.POTTED_RED_TULIP);
		// The trellis carries a glass roof; woody runners climb on the south end.
		for (int u=-6;u<=6;u++) {
			int h=7+Math.min(3,6-Math.abs(u));
			p.box(u,h,8,u,h,10,u%3==0?m.post():Blocks.GLASS);
			p.box(u,h,11,u,h+1,11,m.post());
			if(u<-2 || u>4) p.box(u,h-1,10,u,h+2,10,Blocks.AZALEA_LEAVES);
			if(u<-3) p.box(u,h-3,11,u,h-1,11,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		for(int s:CrownLandmarks.SIDES) {
			p.box(6*s,1,11,6*s,7,11,Blocks.SPRUCE_WOOD);
			p.box(6*s,7,6,6*s,7,11,Blocks.SPRUCE_WOOD);
			p.box(5*s,4,11,5*s,6,11,Blocks.OAK_LEAVES);
		}
	}

	private static void chandlery(KingdomLot p, HouseStyle m) {
		// Keel clamps, a model with a raised sail and the long section of a hull.
		p.box(-1,1,-5,4,1,-4,m.timber());
		for(int x=-1;x<=4;x++) {
			p.stair(x,x==-1||x==4?3:2,-4,Blocks.DARK_OAK_STAIRS,x==4?Direction.WEST:Direction.EAST);
			p.put(x,2,-5,Blocks.DARK_OAK_WOOD);
		}
		p.box(1,2,-5,1,5,-5,Blocks.SPRUCE_FENCE);
		p.box(2,3,-5,3,4,-5,Blocks.WOOL.white());
		p.put(3,4,-5,p.cloth());
		p.workstation(4,1,-1,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(3,1,1,Blocks.BARREL);
		p.workstation(4,1,1,Blocks.BARREL);
		p.workstation(4,2,1,Blocks.BARREL);
		p.put(3,2,7,Blocks.DEAD_BRAIN_CORAL_BLOCK);
		p.workstation(-4,2,7,Blocks.BARREL);
		// Counterweighted lift to the upper warehouse.
		p.box(-5,1,9,-5,14,9,m.post());
		p.box(-5,6,6,-5,6,9,m.post());
		p.box(-5,13,6,-5,13,11,m.post());
		p.box(-6,13,11,-2,13,11,m.post());
		p.line(-5,10,11,-2,13,11,Blocks.SPRUCE_FENCE);
		p.box(-5,10,9,-5,10,11,m.post());
		p.box(-2,7,11,-2,12,11,Blocks.IRON_CHAIN);
		p.workstation(-2,6,11,Blocks.BARREL);
		p.put(-2,5,11,Blocks.SPRUCE_SLAB);
		p.put(-5,14,9,Blocks.LANTERN);
		for(int i=1;i<=5;i++) {
			p.box(i,5,8,i,5,9,i<3?p.cloth():Blocks.WOOL.white());
			p.put(i,4,10,i<3?p.cloth():Blocks.WOOL.white());
		}
		p.box(5,1,9,5,4,9,m.post());
	}

	private static void clockmaker(KingdomLot p, HouseStyle m) {
		p.box(-1,1,-5,4,1,-5,m.timber());
		p.box(0,2,-5,4,4,-5,m.post());
		p.box(1,2,-5,3,4,-5,Blocks.CALCITE);
		p.put(2,3,-5,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(2,4,-5,Blocks.POLISHED_BLACKSTONE);
		p.put(3,3,-5,Blocks.POLISHED_BLACKSTONE);
		p.workstation(2,1,-2,Blocks.CARTOGRAPHY_TABLE);
		p.put(3,1,-2,m.timber());
		p.put(3,2,-2,Blocks.SOUL_LANTERN);
		p.put(-4,2,7,Blocks.SOUL_LANTERN);
		p.workstation(4,1,7,Blocks.CARTOGRAPHY_TABLE);
		// A clock case on one side of the stone front; its weights hang below the dial.
		p.box(1,6,7,5,19,8,m.foot());
		p.box(2,7,8,4,12,8,p.c.glass);
		for (int x=2;x<=4;x+=2) {
			p.box(x,8+x/2,9,x,12,9,Blocks.IRON_CHAIN);
			p.put(x,7+x/2,9,Blocks.CUT_COPPER.waxed().exposed());
		}
		for (int x=-3;x<=3;x++) for(int y=-3;y<=3;y++) {
			int r=x*x+y*y;
			if (r<=12) p.put(3+x,16+y,9,r<=6 ? Blocks.CALCITE : Blocks.CUT_COPPER.waxed().exposed());
		}
		p.box(2,16,9,3,16,9,m.post());
		p.box(3,16,9,3,18,9,m.post());
		p.put(3,16,9,Blocks.SEA_LANTERN);
		for(int i=-3;i<=3;i++) p.put(3+i,20-Math.abs(i)/2,9,m.ridge());
	}

	private static void printer(KingdomLot p, HouseStyle m) {
		p.box(-1,1,-5,4,4,-5,Blocks.BOOKSHELF);
		p.box(-1,3,-5,4,3,-5,m.timber());
		p.box(1,1,-2,3,1,-1,Blocks.CHERRY_PLANKS);
		p.box(1,2,-2,1,4,-2,m.post());
		p.box(3,2,-2,3,4,-2,m.post());
		p.box(1,4,-2,3,4,-2,m.post());
		p.put(2,3,-2,Blocks.DARK_OAK_FENCE);
		p.put(2,2,-2,Blocks.DARK_OAK_SLAB);
		p.put(3,2,-1,Blocks.FLOWER_POT);
		p.workstation(-3,1,7,Blocks.LECTERN);
		p.put(-4,2,7,Blocks.POTTED_ALLIUM);
		p.box(3,1,7,4,1,7,Blocks.BOOKSHELF);
		// A swept timber canopy with two paper lanterns and a panel of white paper.
		for (int i=-6;i<=6;i++) {
			int h=6+Math.max(0,Math.abs(i)-4);
			p.box(i,h,8,i,h,10,m.roof());
			p.box(i,h-1,8,i,h-1,10,m.timber());
			p.put(i,h+1,8,m.ridge());
			p.stair(i,h,11,m.tile(),Direction.NORTH);
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,1,9,5*s,6,9,m.post());
			p.box(4*s,5,10,4*s,6,10,Blocks.IRON_CHAIN);
			p.put(4*s,4,10,Blocks.PEARLESCENT_FROGLIGHT);
			p.put(4*s,3,10,Blocks.CHERRY_SLAB);
			p.box(s,3,8,2*s,4,8,s>0 ? p.cloth() : Blocks.WOOL.white());
		}
	}
}
