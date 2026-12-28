package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The house beyond each south gate workshop keeps one service running on the ferry route.
 * A visitor can follow the open aisle to the work table, then take the stair up to the family. */
final class HouseKeepers {
	private HouseKeepers() {}

	static void paint(KingdomLot p) {
		if (!p.near(-6,-7,6,13)) return;
		int city=p.c.index;
		HouseStyle m=HouseStyle.of(p);
		p.box(-5,0,-6,5,0,9,m.foot());
		p.box(-4,0,-5,4,0,5,p.c.timber);
		p.box(-1,0,6,1,0,13,m.timber());
		p.box(-1,1,6,1,2,13,Blocks.AIR);
		for (int y=0;y<=6;y+=6) {
			HouseFront.wall(p.at(0,-6,2),5,y,2,city+4,y==0);
			for (int s:CrownLandmarks.SIDES)
				HouseFront.wall(p.at(5*s,0,-s),6,y,2+s,city+3,y==0);
			p.box(-4,y+6,-5,4,y+6,5,p.c.timber);
			p.box(-5,y+6,6,5,y+6,6,m.post());
		}
		KingdomBuildings.flight(p,5,0);
		// A single brace over the walkway carries the gallery. The right shutter
		// opens behind the service bench, leaving the left door to the stair clear.
		for (int s:CrownLandmarks.SIDES) {
			p.box(2*s,1,6,2*s,5,6,m.post());
			p.box(3*s,1,6,4*s,1,7,m.timber());
			p.box(3*s,5,6,4*s,5,7,m.post());
			p.box(5*s,1,7,5*s,6,7,m.post());
			p.put(5*s,1,7,m.foot());
			p.corbel(s,4,6,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			for (int x=3;x<=4;x++) {
				p.across(x*s,4,6,m.transom());
				p.shutter(x*s,1,8,m.screen());
			}
			p.box(5*s,7,6,5*s,11,7,m.post());
			p.box(2*s,7,6,2*s,11,6,m.post());
			p.box(3*s,7,6,4*s,7,6,m.timber());
			for (int x=3;x<=4;x++) {
				p.across(x*s,8,6,Blocks.GLASS_PANE);
				p.across(x*s,9,6,Blocks.GLASS_PANE);
				p.across(x*s,10,6,m.transom());
			}
			p.box(3*s,11,6,4*s,11,6,m.upper());
		}
		p.box(-2,5,6,2,5,6,m.post());
		p.box(-5,6,7,5,6,8,m.post());
		p.box(-1,6,6,1,6,7,m.timber());
		p.box(-1,11,6,1,11,6,m.timber());
		for (int x=-1;x<=1;x++) {
			p.across(x,10,6,m.transom());
			p.across(x,7,8,city==5 ? Blocks.IRON_BARS : Blocks.SPRUCE_FENCE);
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(2*s,7,8,5*s,7,8,m.timber());
			p.corbel(2*s,5,8,m.stair(),Direction.NORTH);
			p.box(2*s,4,6,2*s,5,7,m.post());
		}
		p.put(0,5,7,Blocks.IRON_CHAIN);
		p.hanging(0,4,7);
		rooms(p,m,city);
		switch (city) {
			case 0 -> watch(p,m);
			case 1 -> sailDyer(p,m);
			case 2 -> wax(p,m);
			case 3 -> rootCellar(p,m);
			case 4 -> slip(p,m);
			case 5 -> clock(p,m);
			case 6 -> letters(p,m);
		}
		HouseKeeperRoofs.paint(p,m);
	}

	private static void rooms(KingdomLot p,HouseStyle m,int city) {
		for (int z=-1;z<=2;z++) p.at(-2,z,1).across(0,7,0,Blocks.SPRUCE_FENCE);
		p.put(-2,7,-2,m.post());
		p.put(-2,7,3,m.post());
		p.put(-2,8,3,HouseFront.pot(city));
		p.box(-4,1,-5,-3,2,-4,m.timber());
		p.workstation(-3,2,-4,Blocks.BARREL);
		p.box(-4,3,-5,-3,3,-4,m.slab());
		p.box(-3,1,-2,-3,3,0,m.post());
		p.box(-3,1,1,-3,2,1,m.timber());
		p.put(-3,1,2,m.timber());
		p.box(-2,1,-2,-2,4,-2,m.post());
		p.box(-2,4,-2,-2,5,-1,m.post());
		p.box(-2,1,0,-2,1,1,m.timber());
		p.box(-2,5,-4,-2,5,-2,m.timber());
		p.box(1,4,-5,4,4,-5,m.timber());
		p.box(2,4,-4,4,4,-4,m.slab());
		p.corbel(-1,4,-2,m.stair(),Direction.WEST);
		p.box(-2,1,-5,4,1,-5,m.timber());
		p.workstation(-2,1,-5,Blocks.CRAFTING_TABLE);
		p.box(1,1,-5,2,4,-5,m.foot());
		p.workstation(1,1,-5,Blocks.SMOKER);
		p.put(2,1,-5,Blocks.WATER_CAULDRON);
		p.put(-1,2,-5,HouseFront.pot(city));
		p.box(-2,3,-4,0,3,-4,m.slab());
		p.workstation(3,1,-5,Blocks.BARREL);
		p.put(3,2,-5,Blocks.FLOWER_POT);
		p.put(4,2,-5,Blocks.LANTERN);
		p.box(-2,3,-5,0,3,-5,m.slab());
		p.box(-1,5,-4,-1,5,5,m.post());
		p.box(-1,5,-1,2,5,-1,m.timber());
		p.box(-1,5,2,2,5,2,m.timber());
		p.box(-2,1,5,-2,5,5,m.post());
		p.corbel(-1,4,5,m.stair(),Direction.WEST);
		p.box(2,5,-4,2,5,5,m.post());
		p.box(-1,5,-3,4,5,-3,m.post());
		p.box(-1,5,3,4,5,3,m.post());
		p.hanging(-1,4,-3);
		p.hanging(2,4,3);
		p.box(-4,7,-5,1,7,-5,m.timber());
		p.box(-4,8,-5,-3,9,-5,Blocks.BOOKSHELF);
		p.workstation(-2,8,-5,Blocks.LECTERN);
		p.put(1,8,-5,Blocks.LANTERN);
		p.box(3,7,-5,4,10,-5,m.post());
		HouseRooms.berth(p.at(3,-4,0),6,m,true);
		p.box(1,11,-5,1,11,5,m.post());
		p.box(-4,11,4,4,11,4,m.post());
		p.hanging(-1,10,4);
		p.hanging(1,10,-2);
		p.box(4,7,1,4,7,5,m.timber());
		p.put(4,8,4,HouseFront.pot(city));
		p.put(4,8,1,Blocks.LANTERN);
		p.stair(3,7,3,m.stair(),Direction.WEST);
		p.box(-1,6,-2,1,6,4,m.timber());
		p.box(0,6,-1,0,6,3,p.cloth());
	}

	// The keeper takes a hot coal up to the watch basket. The rain hood above
	// the door joins the long rake of the little roof over the oil store.
	private static void watch(KingdomLot p,HouseStyle m) {
		p.box(-1,0,-4,4,0,5,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(0,0,-3,1,0,5,Blocks.POLISHED_ANDESITE);
		p.box(-1,0,4,1,0,4,Blocks.CHISELED_STONE_BRICKS);
		p.box(-1,0,-3,1,0,-3,m.foot());
		p.box(-2,1,-1,-2,2,0,Blocks.COAL_BLOCK);
		p.workstation(-2,2,1,Blocks.BARREL);
		p.box(-2,3,-1,-2,3,1,m.slab());
		p.put(1,2,-5,Blocks.SHROOMLIGHT);
		p.shutter(1,2,-4,Blocks.IRON_TRAPDOOR);
		p.box(1,3,-5,2,3,-4,Blocks.BRICKS);
		p.box(1,4,-5,2,4,-4,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(2,1,0,2,3,0,m.foot());
		p.box(2,4,0,4,4,0,m.post());
		p.box(3,3,1,3,4,1,Blocks.IRON_CHAIN);
		p.put(3,5,1,m.post());
		p.put(2,2,0,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(3,1,-3,4,4,-1,Blocks.BRICKS);
		p.at(3,-2,1).workstation(0,1,0,Blocks.BLAST_FURNACE);
		p.put(3,2,-2,Blocks.SHROOMLIGHT);
		p.at(2,-2,1).shutter(0,2,0,Blocks.IRON_TRAPDOOR);
		p.box(2,4,-3,2,4,-1,m.foot());
		p.box(3,1,1,4,1,4,Blocks.STRIPPED_OAK_WOOD);
		p.put(3,2,1,Blocks.COAL_BLOCK);
		p.put(3,2,3,Blocks.ANVIL);
		p.workstation(4,2,4,Blocks.GRINDSTONE);
		p.put(-4,2,7,Blocks.LANTERN);
		p.put(-3,2,7,Blocks.COAL_BLOCK);
		p.workstation(3,2,7,Blocks.BELL);
		p.put(4,2,7,Blocks.WATER_CAULDRON);
		for (int x=-5;x<=-2;x++) {
			p.box(x,5,8,x,5,9,m.roof());
			p.stair(x,5,10,m.tile(),Direction.NORTH);
		}
		p.box(-5,1,9,-5,4,9,m.post());
		p.box(-5,1,9,-5,2,9,m.foot());
		p.corbel(-4,4,9,m.stair(),Direction.WEST);
		p.workstation(4,8,3,Blocks.BELL);
	}

	// Colour tests are taken at the vat, dried over the upper landing and
	// carried to the broad loom beneath the south light.
	private static void sailDyer(KingdomLot p,HouseStyle m) {
		p.box(-1,0,-4,4,0,5,Blocks.CUT_RED_SANDSTONE);
		p.box(-1,0,-3,1,0,4,Blocks.SMOOTH_SANDSTONE);
		for (int z=-3;z<=4;z++) {
			p.put(0,0,z,z%3==0 ? Blocks.CHISELED_RED_SANDSTONE : Blocks.CUT_SANDSTONE);
		}
		p.box(-2,1,-1,-2,1,0,Blocks.WOOL.white());
		p.box(-2,2,-1,-2,2,0,p.cloth());
		p.put(-2,3,-1,Blocks.WOOL.yellow());
		p.box(-2,4,0,1,4,0,m.post());
		p.box(-1,3,0,0,3,0,Blocks.WOOL.white());
		p.box(-1,2,0,-1,2,0,p.cloth());
		p.box(1,2,-5,2,3,-5,Blocks.ACACIA_PLANKS);
		p.box(0,4,-4,1,4,-4,Blocks.WOOL.yellow());
		p.put(1,3,-4,p.cloth());
		p.box(4,1,1,4,1,4,m.timber());
		p.put(4,2,2,Blocks.POTTED_ORANGE_TULIP);
		p.put(4,2,4,Blocks.WOOL.yellow());
		p.box(3,0,-3,3,0,4,Blocks.CHISELED_SANDSTONE);
		p.box(2,1,-2,4,1,0,m.timber());
		p.box(2,1,-1,3,1,-1,Blocks.WATER_CAULDRON);
		p.box(2,2,-2,2,4,-2,Blocks.ACACIA_FENCE);
		p.box(4,2,-2,4,4,-2,Blocks.ACACIA_FENCE);
		p.box(2,4,-2,4,4,-2,m.post());
		p.box(3,2,-2,3,3,-2,p.cloth());
		p.workstation(3,1,3,Blocks.LOOM);
		p.stair(3,1,2,Blocks.ACACIA_STAIRS,Direction.NORTH);
		p.box(-4,2,7,-3,2,7,Blocks.WOOL.white());
		p.put(-4,3,7,Blocks.WOOL.yellow());
		p.put(3,2,7,Blocks.POTTED_ORANGE_TULIP);
		p.put(4,2,7,Blocks.LANTERN);
		for (int x=-5;x<=4;x++) {
			int h=x< -2 ? 5 : x<1 ? 4 : 5;
			Block roll=x< -2 || x>1 ? p.cloth() : x==0 ? Blocks.WOOL.yellow() : Blocks.WOOL.white();
			p.box(x,h,8,x,5,9,roll);
			p.put(x,h,10,roll);
		}
		p.box(3,9,3,4,10,3,p.cloth());
		p.box(3,10,2,4,10,2,Blocks.WOOL.yellow());
		p.workstation(4,8,3,Blocks.LOOM);
	}

	private static void wax(KingdomLot p,HouseStyle m) {
		p.box(-2,0,-4,4,0,5,Blocks.PACKED_MUD);
		p.box(-1,0,-3,1,0,5,Blocks.OAK_PLANKS);
		p.box(-2,1,-1,-2,1,1,m.post());
		p.workstation(-2,2,0,Blocks.BEEHIVE);
		p.workstation(-2,2,-1,Blocks.BEEHIVE);
		p.put(-2,2,1,Blocks.HONEYCOMB_BLOCK);
		p.box(-2,3,-1,-2,3,1,Blocks.HAY_BLOCK);
		p.box(-2,4,-1,-2,4,1,m.slab());
		p.box(2,1,-2,4,1,1,m.post());
		p.box(4,2,-2,4,4,-2,m.post());
		p.box(4,2,1,4,4,1,m.post());
		p.box(2,4,-2,4,4,-2,m.post());
		p.put(3,3,-2,Blocks.IRON_CHAIN);
		p.hanging(3,2,-2);
		p.box(2,1,2,3,1,2,m.timber());
		p.put(2,2,2,Blocks.CANDLE);
		p.put(3,2,2,Blocks.CANDLE);
		p.box(1,2,-5,2,3,-5,Blocks.HONEYCOMB_BLOCK);
		p.shutter(2,2,-4,Blocks.OAK_TRAPDOOR);
		p.shutter(1,2,-4,Blocks.OAK_TRAPDOOR);
		p.box(3,1,-1,3,1,0,Blocks.HONEYCOMB_BLOCK);
		p.put(2,2,-1,Blocks.CAULDRON);
		p.box(3,4,-1,4,4,1,Blocks.OAK_SLAB);
		p.box(4,1,3,4,2,4,Blocks.HAY_BLOCK);
		p.workstation(3,1,3,Blocks.COMPOSTER);
		p.put(3,2,7,Blocks.HONEYCOMB_BLOCK);
		p.put(4,2,7,Blocks.POTTED_DANDELION);
		p.put(-3,2,7,Blocks.CAKE);
		p.put(-4,2,7,Blocks.LANTERN);
		p.box(-5,1,9,-2,1,9,Blocks.MOSS_BLOCK);
		p.put(-4,2,9,Blocks.DANDELION);
		p.put(-3,2,9,Blocks.AZURE_BLUET);
		p.box(2,1,9,5,1,9,m.timber());
		p.workstation(3,2,9,Blocks.BEEHIVE);
		p.workstation(4,2,9,Blocks.BEEHIVE);
		p.box(2,3,9,5,3,9,m.slab());
		p.box(2,1,9,2,4,9,m.post());
		p.box(5,1,9,5,4,9,m.post());
		for(int x=1;x<=6;x++) {
			p.box(x,5,8,x,5,9,m.roof());
			p.stair(x,5,10,m.tile(),Direction.NORTH);
		}
		p.put(4,8,2,Blocks.CAKE);
	}

	private static void rootCellar(KingdomLot p,HouseStyle m) {
		p.box(-2,0,-4,4,0,4,Blocks.MOSS_BLOCK);
		p.box(-1,0,-2,0,0,5,m.timber());
		p.box(-2,1,-1,-2,1,1,Blocks.ROOTED_DIRT);
		p.put(-2,2,1,Blocks.AZALEA);
		p.box(-2,2,-1,-2,4,0,Blocks.OAK_WOOD);
		p.box(-2,4,-1,-1,4,1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-2,3,0,-1,3,0,Blocks.AZALEA_LEAVES);
		p.box(1,3,-5,2,4,-5,Blocks.AZALEA_LEAVES);
		p.box(2,4,-4,4,4,-4,Blocks.OAK_LEAVES);
		p.put(2,3,-4,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(1,4,1,4,4,1,Blocks.SPRUCE_WOOD);
		p.box(3,3,1,4,3,1,Blocks.AZALEA_LEAVES);
		p.box(4,1,-3,4,3,-1,Blocks.AZALEA_LEAVES);
		p.put(4,3,-2,Blocks.VERDANT_FROGLIGHT);
		p.box(1,0,-3,1,0,3,Blocks.ROOTED_DIRT);
		p.box(2,1,-3,4,1,-1,Blocks.MOSSY_STONE_BRICKS);
		p.put(3,1,-2,Blocks.WATER_CAULDRON);
		p.put(2,2,-2,Blocks.POTTED_FERN);
		p.box(4,1,0,4,4,5,m.post());
		for (int z=1;z<=4;z++) {
			p.put(3,1,z,m.timber());
			p.put(3,2,z,z==1 ? Blocks.POTTED_OAK_SAPLING : z==2 ? Blocks.POTTED_FERN : Blocks.POTTED_BAMBOO);
			p.put(3,4,z,z==3 ? Blocks.VERDANT_FROGLIGHT : Blocks.OAK_LEAVES);
		}
		p.box(-5,1,9,-2,1,9,Blocks.ROOTED_DIRT);
		p.box(-5,2,9,-4,2,9,Blocks.OAK_LEAVES);
		p.put(-3,2,9,Blocks.FERN);
		p.put(-2,2,9,Blocks.AZALEA);
		p.put(3,2,7,Blocks.POTTED_BROWN_MUSHROOM);
		p.put(4,2,7,Blocks.POTTED_FERN);
		p.workstation(4,8,3,Blocks.COMPOSTER);
	}

	// The narrow hull stands on cradles. The hoist runs through the gap between
	// the beams, so the prow can come all the way out over the canal.
	private static void slip(KingdomLot p,HouseStyle m) {
		p.box(-1,0,-3,4,0,9,Blocks.SPRUCE_PLANKS);
		p.box(0,0,-3,1,0,9,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(2,0,0,2,0,9,Blocks.DARK_OAK_WOOD);
		p.box(4,0,0,4,0,9,Blocks.DARK_OAK_WOOD);
		p.workstation(-2,2,0,Blocks.BARREL);
		p.workstation(-2,2,1,Blocks.BARREL);
		p.put(-2,3,1,Blocks.LANTERN);
		p.box(-2,1,-1,-2,2,-1,Blocks.DRIED_KELP_BLOCK);
		p.box(-1,1,-4,2,1,-4,Blocks.DARK_OAK_WOOD);
		p.workstation(0,2,-4,Blocks.CARTOGRAPHY_TABLE);
		p.box(1,2,-5,2,2,-5,Blocks.STAINED_GLASS.lightBlue());
		p.box(1,3,-5,2,3,-5,Blocks.DARK_PRISMARINE);
		p.box(2,1,6,4,5,8,Blocks.AIR);
		p.box(2,1,-1,4,1,-1,m.post());
		p.box(2,1,6,4,1,6,m.post());
		p.box(3,1,-2,3,1,7,Blocks.DARK_OAK_WOOD);
		p.box(3,2,-2,3,2,-1,m.timber());
		p.box(3,2,7,3,3,8,m.timber());
		p.stair(3,3,9,m.stair(),Direction.NORTH);
		p.stair(3,2,9,m.stair(),Direction.NORTH);
		for (int x=2;x<=4;x+=2) {
			p.box(x,2,-1,x,2,7,Blocks.STRIPPED_OAK_WOOD);
			p.box(x,3,-1,x,3,0,Blocks.DARK_OAK_SLAB);
			p.box(x,3,6,x,3,7,Blocks.DARK_OAK_SLAB);
			for(int z=1;z<=5;z++) {
				if (z%2==1) p.put(x,2,z,Blocks.DARK_OAK_WOOD);
				else p.at(x,z,x==2 ? 1 : 3).shutter(0,3,0,Blocks.SPRUCE_TRAPDOOR);
			}
			p.box(x,4,6,x,5,6,Blocks.IRON_CHAIN);
			p.box(x,4,0,x,5,0,Blocks.IRON_CHAIN);
		}
		for(int z=1;z<=5;z+=2) p.put(3,2,z,Blocks.OAK_SLAB);
		p.box(1,5,0,5,5,0,m.post());
		p.box(1,5,6,5,5,6,m.post());
		p.box(3,5,7,3,5,10,m.post());
		p.box(3,3,10,3,4,10,Blocks.IRON_CHAIN);
		p.box(3,3,3,3,4,3,Blocks.SPRUCE_FENCE);
		p.box(3,4,2,3,4,4,Blocks.WOOL.white());
		p.put(3,3,2,p.cloth());
		p.put(3,4,4,p.cloth());
		p.put(3,1,8,Blocks.DARK_OAK_SLAB);
		p.box(2,3,7,2,4,7,Blocks.SPRUCE_WOOD);
		p.put(2,5,7,Blocks.LANTERN);
		p.box(1,7,7,1,10,7,Blocks.OAK_FENCE);
		p.put(-4,2,7,Blocks.DEAD_BRAIN_CORAL_BLOCK);
		p.workstation(-3,2,7,Blocks.BARREL);
		p.workstation(4,8,3,Blocks.CARTOGRAPHY_TABLE);
	}

	private static void clock(KingdomLot p,HouseStyle m) {
		p.box(-1,0,-4,4,0,5,Blocks.POLISHED_DEEPSLATE);
		p.box(0,0,-4,0,0,5,Blocks.DEEPSLATE_TILES);
		p.box(-1,0,1,1,0,1,Blocks.POLISHED_TUFF);
		p.put(0,0,1,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(-2,1,-1,-2,3,1,Blocks.BOOKSHELF);
		p.workstation(-2,2,1,Blocks.LECTERN);
		p.box(-2,4,-1,-2,4,1,m.slab());
		p.box(1,2,-5,2,4,-5,Blocks.STAINED_GLASS.blue());
		p.box(1,2,-6,2,3,-6,Blocks.SEA_LANTERN);
		p.put(2,2,-4,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(2,3,-4,2,4,-4,Blocks.IRON_CHAIN);
		p.box(1,1,-4,2,1,-4,m.timber());
		p.put(1,2,-4,Blocks.CANDLE);
		p.box(4,4,2,4,4,5,m.slab());
		p.put(3,5,4,m.post());
		p.put(3,4,4,Blocks.IRON_CHAIN);
		p.hanging(3,3,4);
		p.box(2,0,-1,4,0,1,Blocks.CUT_COPPER.waxed().exposed());
		p.box(2,1,-1,4,1,1,m.timber());
		p.put(3,1,0,Blocks.LODESTONE);
		p.workstation(3,2,-1,Blocks.GRINDSTONE);
		p.box(3,3,0,3,4,0,Blocks.IRON_CHAIN);
		p.put(3,5,0,m.post());
		p.put(3,2,0,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(4,1,3,4,3,5,Blocks.BOOKSHELF);
		p.put(3,2,7,Blocks.SOUL_LANTERN);
		p.workstation(4,2,7,Blocks.GRINDSTONE);
		p.put(-4,2,7,Blocks.LODESTONE);
		p.put(-3,2,7,Blocks.CHISELED_COPPER.waxed().exposed());
		p.workstation(4,8,3,Blocks.LECTERN);
	}

	private static void letters(KingdomLot p,HouseStyle m) {
		p.box(-1,0,-4,4,0,5,Blocks.BAMBOO_MOSAIC);
		p.box(-1,0,-4,-1,0,4,Blocks.STRIPPED_MANGROVE_WOOD);
		p.box(1,0,-4,1,0,4,Blocks.STRIPPED_MANGROVE_WOOD);
		p.box(-2,1,-1,-2,3,0,Blocks.BOOKSHELF);
		p.box(-2,3,-1,-2,3,0,Blocks.CHERRY_SLAB);
		p.put(-2,2,1,Blocks.POTTED_PINK_TULIP);
		p.box(1,2,-5,2,3,-5,Blocks.BOOKSHELF);
		p.box(1,3,-4,2,3,-4,Blocks.CHERRY_SLAB);
		p.box(0,3,-4,0,4,-4,Blocks.PEARLESCENT_FROGLIGHT);
		p.put(0,2,-4,Blocks.CHERRY_SLAB);
		p.box(-2,4,5,2,4,5,Blocks.STRIPPED_MANGROVE_WOOD);
		p.put(1,3,5,Blocks.PEARLESCENT_FROGLIGHT);
		p.box(2,1,4,4,1,4,m.timber());
		p.put(3,2,4,Blocks.POTTED_BAMBOO);
		p.workstation(4,2,4,Blocks.BARREL);
		p.box(4,1,-3,4,4,2,Blocks.BOOKSHELF);
		p.box(2,1,-2,3,1,2,m.timber());
		p.workstation(2,2,-1,Blocks.LECTERN);
		p.put(3,2,1,Blocks.LANTERN);
		p.put(3,2,2,Blocks.FLOWER_POT);
		p.stair(1,1,0,m.stair(),Direction.WEST);
		p.box(2,4,1,4,4,1,Blocks.CHERRY_SLAB);
		p.put(-4,2,7,Blocks.POTTED_ALLIUM);
		p.workstation(-3,2,7,Blocks.LECTERN);
		p.box(3,2,7,4,2,7,Blocks.BOOKSHELF);
		p.workstation(4,8,3,Blocks.LECTERN);
	}
}
