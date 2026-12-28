package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The seven workshops on First Street share a nine by eleven interior. The
 * door faces south. Each stair opens into its own furnishing plan upstairs. */
final class HouseWorkrooms {
	private HouseWorkrooms() {}

	static void fit(KingdomLot p, HouseStyle m) {
		if (!p.near(-4,-5,4,5)) return;
		switch(p.c.index) {
			case 0 -> bellFoundry(p,m);
			case 1 -> potter(p,m);
			case 2 -> maltHouse(p,m);
			case 3 -> apothecary(p,m);
			case 4 -> signalHouse(p,m);
			case 5 -> glassCutter(p,m);
			case 6 -> teaHouse(p,m);
		}
	}

	// The tread at level six replaces the floor. Only two risers below it
	// need a hole in the ceiling. This leaves room for a bench over the foot.
	private static void flight(KingdomLot p,int start,int count,Block stair) {
		for(int step=0;step<count;step++) {
			int y=start+1+step;
			for(int x=0;x<=1;x++) {
				if(y==4 || y==5) p.put(x,6,-step,Blocks.AIR);
				p.stair(x,y,-step,stair,Direction.NORTH);
			}
		}
	}

	// The hoist over the mould leads the eye back to the furnace. A masonry
	// stair wraps around the charging room and returns over the cooling aisle.
	private static void bellFoundry(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.POLISHED_ANDESITE);
		p.box(-1,0,2,1,0,5,Blocks.STONE_BRICKS);
		for (int s:CrownLandmarks.SIDES) p.box(s*2,0,1,s*2,0,5,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(-4,1,-2,-3,3,-1,Blocks.BRICKS);
		p.box(-4,1,0,-3,2,0,m.foot());
		p.box(-4,1,1,-3,1,1,m.foot());
		flight(p.at(-4,2,0),0,3,Blocks.POLISHED_ANDESITE_STAIRS);
		flight(p.at(-2,-2,1),3,3,Blocks.POLISHED_ANDESITE_STAIRS);
		p.box(-2,1,0,-2,5,0,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.put(-2,3,0,Blocks.OCHRE_FROGLIGHT);
		p.shutter(-2,3,1,Blocks.IRON_TRAPDOOR);
		p.box(-4,1,-5,-2,2,-4,Blocks.COAL_BLOCK);
		p.workstation(-1,1,-5,Blocks.BARREL);
		p.put(-1,2,-5,Blocks.LANTERN);
		p.box(0,1,-5,4,5,-4,Blocks.BRICKS);
		p.box(1,1,-4,3,3,-4,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.workstation(2,1,-4,Blocks.BLAST_FURNACE);
		p.put(2,2,-4,Blocks.SHROOMLIGHT);
		p.shutter(2,2,-3,Blocks.IRON_TRAPDOOR);
		for(int x=1;x<=3;x++) p.stair(x,4,-3,Blocks.BRICK_STAIRS,Direction.NORTH);
		p.box(1,1,-2,3,1,0,Blocks.PACKED_MUD);
		p.workstation(2,2,-1,Blocks.BELL);
		p.box(2,5,-3,2,5,4,m.post());
		p.box(2,3,-1,2,4,-1,Blocks.IRON_CHAIN);
		p.box(-4,5,3,4,5,3,m.post());
		p.box(4,1,3,4,4,3,Blocks.BRICKS);
		p.put(4,1,1,Blocks.WATER_CAULDRON);
		p.put(2,1,3,Blocks.POLISHED_BLACKSTONE);
		p.put(2,2,3,Blocks.ANVIL);
		p.workstation(3,1,3,Blocks.SMITHING_TABLE);
		p.box(-4,1,5,-2,1,5,m.post());
		p.workstation(-3,2,5,Blocks.GRINDSTONE);
		p.hanging(-2,4,3);
		// A chain rail opens towards the living quarters on the east side.
		for(int x=-3;x<=-1;x++) {
			p.across(x,7,0,Blocks.IRON_BARS);
			p.across(x,7,-3,Blocks.IRON_BARS);
		}
		p.box(-3,7,-2,-3,7,-1,m.post());
		p.box(-4,7,3,-2,8,4,Blocks.BOOKSHELF);
		p.workstation(-2,9,4,Blocks.BELL);
		p.put(-4,9,4,Blocks.LANTERN);
		p.box(2,6,0,2,6,4,Blocks.RED_NETHER_BRICKS);
		HouseRooms.berth(p.at(3,1,0),6,m,true);
		p.box(2,7,-5,4,7,-5,m.post());
		p.workstation(3,8,-5,Blocks.LECTERN);
		p.put(4,8,-5,Blocks.LANTERN);
	}

	// A long sandstone stair climbs across the back. The kiln tucks under
	// the high end. Wet clay, throwing wheel and finished ware face one another.
	private static void potter(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,m.timber());
		for(int z=-2;z<=4;z++) {
			int w=Math.min(3,4-Math.abs(z-1));
			p.box(-w,0,z,w,0,z,m.post());
			p.box(1-w,0,z,w-1,0,z,Blocks.SMOOTH_QUARTZ);
		}
		p.put(0,0,1,Blocks.OCHRE_FROGLIGHT);
		p.box(-4,1,-5,-1,3,-4,Blocks.BRICKS);
		p.box(-4,1,-3,-2,1,-3,Blocks.BRICKS);
		p.workstation(-3,1,-3,Blocks.FURNACE);
		p.workstation(-2,1,-3,Blocks.FURNACE);
		p.box(-3,2,-4,-2,2,-4,Blocks.SHROOMLIGHT);
		p.shutter(-2,2,-3,Blocks.IRON_TRAPDOOR);
		p.shutter(-3,2,-3,Blocks.IRON_TRAPDOOR);
		flight(p.at(3,-4,3),0,6,Blocks.SMOOTH_SANDSTONE_STAIRS);
		p.box(0,1,-4,2,1,-4,Blocks.CLAY);
		p.put(1,1,-3,Blocks.WATER_CAULDRON);
		p.box(-3,1,0,-1,1,1,Blocks.TERRACOTTA);
		p.put(-2,2,0,Blocks.FLOWER_POT);
		p.put(-1,2,1,Blocks.FLOWER_POT);
		p.box(-4,1,3,-2,1,4,m.post());
		p.put(-3,2,3,Blocks.POTTED_CACTUS);
		p.put(-2,2,4,Blocks.FLOWER_POT);
		for(int z:new int[]{-1,2,5}) p.box(4,1,z,4,5,z,m.post());
		for(int h:new int[]{1,3,5}) p.box(4,h,0,4,h,4,m.timber());
		for(int h:new int[]{2,4}) {
			p.put(4,h,0,Blocks.FLOWER_POT);
			p.put(4,h,1,h==2 ? Blocks.POTTED_CACTUS : Blocks.FLOWER_POT);
			p.put(4,h,3,h==4 ? Blocks.POTTED_ORANGE_TULIP : Blocks.LANTERN);
			p.put(4,h,4,Blocks.FLOWER_POT);
		}
		// White ribs spring from the pottery shelves and meet in a recessed lantern.
		for(int z:new int[]{-1,2}) {
			p.box(-4,5,z,4,5,z,Blocks.QUARTZ_PILLAR);
			for(int s:CrownLandmarks.SIDES) p.corbel(3*s,4,z,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-1,5,0,1,5,1,Blocks.OCHRE_FROGLIGHT);
		for(int x=-2;x<=1;x++) p.across(x,7,-3,Blocks.OAK_FENCE);
		p.box(-4,7,1,-4,7,5,m.post());
		p.put(-4,8,1,Blocks.LANTERN);
		p.put(-4,8,3,Blocks.POTTED_ORANGE_TULIP);
		p.put(-4,8,4,Blocks.FLOWER_POT);
		p.workstation(-4,7,5,Blocks.BARREL);
		p.box(-1,6,0,1,6,3,Blocks.SMOOTH_QUARTZ);
		HouseRooms.berth(p.at(2,-1,0),6,m,false);
		p.box(2,7,4,4,7,4,m.timber());
		p.put(3,8,4,Blocks.CAKE);
		p.put(4,8,4,Blocks.LANTERN);
	}

	// The bag lift hangs from a transverse timber at the front. The stair
	// starts behind the grain bins and brings the malt forward to the loft.
	private static void maltHouse(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.BIRCH_PLANKS);
		for(int z:new int[]{-4,-1,3,5}) p.box(-4,0,z,4,0,z,m.post());
		// The brick drying kiln and copper hood rise behind the wet bench.
		// Keep the cross aisle in front of the smokers clear for loading.
		p.box(-4,1,-5,-1,5,-4,Blocks.BRICKS);
		p.box(-4,1,-3,-1,3,-3,Blocks.MUD_BRICKS);
		p.workstation(-2,1,-3,Blocks.SMOKER);
		p.workstation(-3,1,-3,Blocks.SMOKER);
		for(int x=-3;x<=-2;x++) {
			p.put(x,2,-4,Blocks.SHROOMLIGHT);
			p.shutter(x,2,-3,Blocks.IRON_TRAPDOOR);
			p.stair(x,4,-3,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),Direction.NORTH);
		}
		p.box(-4,3,-2,-1,3,-2,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		p.box(-4,5,-3,2,5,-3,m.post());
		p.box(-1,1,-5,1,1,-5,Blocks.SPRUCE_PLANKS);
		p.workstation(0,2,-5,Blocks.LECTERN);
		p.box(1,1,-5,1,4,-5,m.post());
		p.put(-1,4,-4,Blocks.SPRUCE_SLAB);
		p.put(1,4,-4,Blocks.SPRUCE_SLAB);
		p.put(0,5,-4,m.post());
		p.hanging(0,4,-4);

		// The lifted sack feeds a quern. Beside it, wet malt drains into
		// the copper-lined trough. The finish shelf faces the shop door.
		p.box(-4,1,0,-1,1,2,Blocks.SPRUCE_PLANKS);
		p.box(-4,1,-1,-4,4,-1,m.post());
		p.box(-4,3,0,-4,3,2,Blocks.SPRUCE_SLAB);
		p.put(-4,2,0,Blocks.FLOWER_POT);
		p.workstation(-4,2,1,Blocks.BARREL);
		p.workstation(-4,2,2,Blocks.BARREL);
		p.put(-3,1,0,Blocks.WATER_CAULDRON);
		p.put(-2,1,0,Blocks.CUT_COPPER.waxed().exposed());
		p.box(-3,2,1,-2,2,1,Blocks.CARPET.yellow());
		p.workstation(-3,2,2,Blocks.GRINDSTONE);
		p.workstation(-2,1,2,Blocks.BARREL);
		p.workstation(-1,1,2,Blocks.CRAFTING_TABLE);
		p.put(-1,2,2,Blocks.FLOWER_POT);
		p.box(-4,5,1,2,5,1,m.post());
		p.corbel(-4,4,1,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.put(-2,4,1,Blocks.IRON_CHAIN);
		p.hanging(-2,3,1);
		p.box(-4,5,4,4,5,4,m.post());
		p.box(-3,3,4,-3,4,4,Blocks.IRON_CHAIN);
		p.put(-3,2,4,Blocks.HAY_BLOCK);
		p.put(-3,1,4,Blocks.OAK_SLAB);
		p.put(-2,1,4,Blocks.COMPOSTER);
		p.box(2,1,-2,2,1,0,m.post());
		p.workstation(2,1,-2,Blocks.BARREL);
		p.put(2,2,-2,Blocks.HAY_BLOCK);
		p.put(2,2,-1,Blocks.HAY_BLOCK);
		p.put(2,2,0,Blocks.LANTERN);
		p.box(2,1,1,2,5,1,Blocks.SPRUCE_LOG);
		p.box(2,5,2,2,5,4,m.post());
		p.corbel(2,4,2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.box(2,1,3,4,1,3,Blocks.SPRUCE_PLANKS);
		p.shutter(2,1,4,m.screen());
		p.shutter(4,1,4,m.screen());
		p.put(2,2,3,Blocks.CAKE);
		p.put(4,2,3,Blocks.LANTERN);
		flight(p.at(4,-3,2),0,6,Blocks.OAK_STAIRS);
		for(int z=-1;z<=2;z++) p.at(2,z,1).across(0,7,0,Blocks.OAK_FENCE);
		p.box(3,7,-1,4,7,-1,m.post());
		p.workstation(4,8,-1,Blocks.BARREL);
		p.box(-4,7,3,-2,7,4,m.post());
		p.put(-3,8,4,Blocks.CAKE);
		p.put(-4,8,4,Blocks.LANTERN);
		HouseRooms.berth(p.at(-4,-4,0),6,m,true);
		p.box(1,7,-5,4,7,-4,Blocks.HAY_BLOCK);
		p.box(1,8,-5,3,8,-5,Blocks.HAY_BLOCK);
		p.put(4,8,-5,Blocks.LANTERN);
	}

	// A planted stair bank crosses the back of the greenhouse. Leave the
	// wet side by the cauldron and walk up beside the hanging fern baskets.
	private static void apothecary(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.MOSS_BLOCK);
		for(int z=-5;z<=5;z++) {
			int turn=z<-1 ? -1 : z>2 ? 1 : 0;
			p.box(turn-1,0,z,turn+1,0,z,Blocks.STRIPPED_OAK_WOOD);
		}
		p.box(-4,0,-5,-2,0,-3,m.timber());
		p.box(1,1,-5,4,2,-4,Blocks.MOSS_BLOCK);
		p.box(2,3,-5,4,3,-4,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(0,1,-3,3,1,-3,Blocks.MOSS_BLOCK);
		p.put(1,2,-3,Blocks.FERN);
		p.put(2,2,-3,Blocks.AZALEA);
		p.put(3,1,-3,Blocks.WATER_CAULDRON);
		flight(p.at(-3,-5,1),0,6,Blocks.MOSSY_STONE_BRICK_STAIRS);
		p.box(-4,1,-1,-3,1,2,m.timber());
		p.put(-3,2,0,Blocks.BREWING_STAND);
		p.put(-4,2,1,Blocks.POTTED_RED_MUSHROOM);
		p.put(-3,2,2,Blocks.POTTED_BROWN_MUSHROOM);
		p.workstation(-4,1,2,Blocks.BARREL);
		p.box(-4,1,4,-3,1,5,Blocks.MOSS_BLOCK);
		p.put(-4,2,4,Blocks.FLOWERING_AZALEA);
		p.put(-3,2,5,Blocks.FERN);
		p.box(3,1,-1,4,1,3,Blocks.MOSS_BLOCK);
		p.box(4,2,-1,4,2,2,Blocks.AZALEA_LEAVES);
		p.put(3,2,0,Blocks.FERN);
		p.put(3,2,2,Blocks.AZALEA);
		p.put(3,2,3,Blocks.FLOWERING_AZALEA);
		p.box(3,1,4,3,5,4,m.post());
		p.box(3,5,-2,3,5,4,m.post());
		p.box(-4,5,1,3,5,1,m.post());
		for(int z:new int[]{-1,2}) {
			p.put(3,4,z,Blocks.IRON_CHAIN);
			p.put(3,3,z,Blocks.VERDANT_FROGLIGHT);
			p.put(2,3,z,Blocks.AZALEA_LEAVES);
			p.put(2,4,z,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-3,4,1,-1,4,1,Blocks.AZALEA_LEAVES);
		p.put(-2,3,1,Blocks.VERDANT_FROGLIGHT);
		// The landing rail doubles as an indoor window box.
		p.box(-1,7,-3,2,7,-3,m.post());
		p.put(0,8,-3,Blocks.POTTED_FERN);
		p.put(2,8,-3,Blocks.POTTED_OAK_SAPLING);
		p.box(3,7,1,4,7,4,Blocks.MOSS_BLOCK);
		p.put(4,8,4,Blocks.FLOWERING_AZALEA);
		p.put(3,8,2,Blocks.FERN);
		p.put(3,8,1,Blocks.LANTERN);
		HouseRooms.berth(p.at(-3,0,0),6,m,false);
		p.box(-4,7,4,-2,7,4,m.timber());
		p.put(-3,8,4,Blocks.POTTED_FERN);
		p.put(-4,8,4,Blocks.LANTERN);
	}

	// The desk faces the tide dial. The captain can bind a compass to
	// the lodestone before carrying it up to the signal gallery.
	private static void signalHouse(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.STRIPPED_SPRUCE_WOOD);
		for(int x:new int[]{-3,-1,1,3}) p.box(x,0,-5,x,0,5,Blocks.SPRUCE_PLANKS);
		for(int z:new int[]{-3,0,4}) {
			p.box(-4,0,z,4,0,z,Blocks.DARK_OAK_PLANKS);
			p.put(0,0,z,Blocks.CUT_COPPER.waxed().weathered());
		}

		// A recessed blue dial with a brass rim. The light shines through
		// the grilles at its four bearings. Store the charts to port.
		p.box(-4,1,-5,4,5,-5,Blocks.DARK_OAK_PLANKS);
		p.box(-1,2,-5,1,4,-5,Blocks.SEA_LANTERN);
		p.box(-1,2,-4,1,4,-4,Blocks.STAINED_GLASS.blue());
		p.put(0,3,-4,Blocks.LODESTONE);
		for(int s:CrownLandmarks.SIDES) {
			p.put(s,3,-4,Blocks.COPPER_GRATE.waxed().exposed());
			p.put(0,3+s,-4,Blocks.COPPER_GRATE.waxed().exposed());
			p.box(s*2,2,-4,s*2,4,-4,Blocks.CUT_COPPER.waxed().weathered());
			p.stair(s*2,5,-4,Blocks.DARK_PRISMARINE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.box(s*3,1,-4,s*3,5,-4,m.post());
		}
		p.box(-1,5,-4,1,5,-4,Blocks.CUT_COPPER.waxed().weathered());
		p.box(-3,1,-4,3,1,-4,Blocks.DARK_PRISMARINE);
		p.box(-4,1,-4,-4,3,-3,Blocks.BOOKSHELF);
		p.workstation(-4,1,-3,Blocks.BARREL);
		p.box(-4,4,-4,-4,4,-3,Blocks.SPRUCE_SLAB);
		p.workstation(4,1,-4,Blocks.BARREL);
		p.put(4,2,-4,Blocks.SOUL_LANTERN);

		// The signal mast passes through the deck. Its crossbar supports the
		// chart lamp. Two pennants hang to the side, keeping the dial visible.
		p.box(-3,1,-1,-3,5,-1,Blocks.DARK_OAK_LOG);
		p.put(-3,1,-1,Blocks.DARK_PRISMARINE);
		p.put(-3,4,-1,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(-4,5,-1,1,5,-1,m.post());
		p.box(-4,3,-1,-4,4,-1,Blocks.WOOL.white());
		p.box(-2,3,-1,-2,4,-1,p.cloth());
		p.put(-2,2,-1,Blocks.WOOL.white());
		p.box(-3,5,-1,-3,5,4,m.post());
		p.corbel(-3,4,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.box(-4,1,1,-2,1,3,m.timber());
		p.workstation(-2,1,2,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-2,1,3,Blocks.BARREL);
		p.put(-3,2,1,Blocks.CARPET.blue());
		p.put(-3,2,2,Blocks.CARPET.lightBlue());
		p.workstation(-4,2,2,Blocks.LECTERN);
		p.put(-3,2,3,Blocks.CARPET.white());
		p.put(-2,2,1,Blocks.FLOWER_POT);
		p.put(-3,4,3,Blocks.IRON_CHAIN);
		p.hanging(-3,3,3);
		p.workstation(-4,1,5,Blocks.BARREL);
		p.workstation(-3,1,5,Blocks.BARREL);
		p.put(-4,2,5,Blocks.DEAD_HORN_CORAL_BLOCK);

		p.box(3,1,-3,4,3,-2,m.post());
		p.box(2,1,0,2,5,0,Blocks.DARK_OAK_LOG);
		p.put(2,1,0,Blocks.DARK_PRISMARINE);
		p.put(2,4,0,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(2,5,1,2,5,5,m.post());
		p.corbel(2,4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.workstation(2,1,1,Blocks.BARREL);
		p.box(2,1,4,4,1,5,Blocks.DARK_PRISMARINE);
		p.put(2,1,4,Blocks.CUT_COPPER.waxed().weathered());
		p.workstation(3,2,4,Blocks.BELL);
		p.put(4,2,4,Blocks.SOUL_LANTERN);
		flight(p.at(3,1,0),0,3,Blocks.WARPED_STAIRS);
		flight(p.at(2,-2,3),3,3,Blocks.WARPED_STAIRS);
		for(int x=1;x<=3;x++) {
			p.across(x,7,-4,Blocks.SPRUCE_FENCE);
			p.across(x,7,-1,Blocks.SPRUCE_FENCE);
		}
		p.box(3,7,-3,3,7,-2,m.post());
		p.put(3,8,-2,Blocks.SOUL_LANTERN);
		HouseRooms.berth(p.at(-4,-4,0),6,m,false);
		p.box(-4,7,2,-4,7,5,m.post());
		p.workstation(-4,7,3,Blocks.BARREL);
		p.box(2,7,3,4,7,4,m.timber());
		p.workstation(2,7,3,Blocks.CARTOGRAPHY_TABLE);
		p.put(4,8,4,Blocks.SOUL_LANTERN);
	}

	// Cut glass is sorted by colour in the light wall. The dark steps sit
	// behind the stone mullions so that the window can be read from the street.
	private static void glassCutter(KingdomLot p,HouseStyle m) {
		NightglassOptics.fit(p,m);
		flight(p.at(-4,4,0),0,6,Blocks.POLISHED_BLACKSTONE_STAIRS);
		for(int z=-1;z<=2;z++) p.at(-2,z,1).across(0,7,0,Blocks.IRON_BARS);
		p.box(-4,7,2,-3,7,2,m.post());
		p.put(-4,8,2,Blocks.SEA_LANTERN);
		HouseRooms.berth(p.at(3,-2,0),6,m,true);
		p.box(-4,7,-5,2,7,-5,m.post());
		p.box(-2,8,-5,1,9,-5,Blocks.BOOKSHELF);
		p.workstation(2,8,-5,Blocks.LECTERN);
		p.put(-3,8,-5,Blocks.SEA_LANTERN);
	}

	// Tatami and low tables line the left window. The pink stair rises
	// behind sliding paper screens. A reading lamp marks each booth.
	private static void teaHouse(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.BAMBOO_MOSAIC);
		for (int x:new int[]{-4,-1,2}) p.box(x,0,-5,x,0,5,m.post());
		p.box(-4,1,-5,-2,3,-5,Blocks.BOOKSHELF);
		p.box(-1,1,-5,4,1,-4,m.timber());
		p.put(0,1,-4,Blocks.WATER_CAULDRON);
		p.put(1,2,-4,Blocks.POTTED_BAMBOO);
		p.put(3,2,-4,Blocks.FLOWER_POT);
		p.box(-1,2,-5,2,4,-5,Blocks.STAINED_GLASS.white());
		p.box(0,2,-5,0,4,-5,m.post());
		p.box(-1,5,-5,3,5,-5,m.post());
		p.box(-4,1,0,-1,4,0,m.post());
		p.box(-3,2,0,-2,3,0,Blocks.STAINED_GLASS.white());
		// The front booth faces the street. The quieter table has a tea tray and blossoms.
		p.box(-3,4,0,-2,4,0,Blocks.CHERRY_PLANKS);
		p.box(-3,5,0,-2,5,0,Blocks.CHERRY_SLAB);
		// Keep the full turn from the entrance to the first step at (3,3) open.
		p.workstation(-1,1,-4,Blocks.BARREL);
		p.put(-1,2,-4,Blocks.POTTED_PINK_TULIP);
		for(int z:new int[]{-2,3}) {
			p.box(-4,0,z-1,-1,0,z+1,Blocks.CHERRY_PLANKS);
			p.box(-4,1,z,-2,1,z,m.timber());
			p.box(-4,1,z-1,-2,1,z-1,Blocks.CARPET.pink());
			p.box(-4,1,z+1,-2,1,z+1,Blocks.CARPET.pink());
			p.put(-4,2,z,z<0 ? Blocks.POTTED_PINK_TULIP : Blocks.FLOWER_POT);
			p.put(-3,2,z,z<0 ? Blocks.CARPET.red() : Blocks.CAKE);
			p.put(-2,2,z,Blocks.FLOWER_POT);
			p.box(-4,5,z,2,5,z,m.post());
			p.put(-3,4,z,Blocks.PEARLESCENT_FROGLIGHT);
			p.put(-3,3,z,Blocks.CHERRY_SLAB);
			p.put(1,4,z,Blocks.IRON_CHAIN);
			p.hanging(1,3,z);
		}
		p.box(2,1,-2,2,4,3,m.post());
		for (int z:new int[]{-1,0,2}) p.box(2,2,z,2,3,z,Blocks.STAINED_GLASS.white());
		p.box(2,5,-2,2,5,3,m.post());
		flight(p.at(3,3,0),0,6,Blocks.CHERRY_STAIRS);
		for(int z=-2;z<=1;z++) p.at(2,z,1).across(0,7,0,Blocks.DARK_OAK_FENCE);
		p.box(3,7,1,4,7,1,m.post());
		p.put(4,8,1,Blocks.POTTED_BAMBOO);
		HouseRooms.berth(p.at(-4,0,0),6,m,false);
		p.box(-4,7,-5,-1,8,-5,Blocks.BOOKSHELF);
		p.box(2,7,3,4,7,3,m.timber());
		p.put(3,8,3,Blocks.FLOWER_POT);
		p.box(-3,10,4,-3,11,4,Blocks.PEARLESCENT_FROGLIGHT);
		p.put(-3,9,4,Blocks.CHERRY_SLAB);
		p.box(3,10,-3,3,11,-3,Blocks.PEARLESCENT_FROGLIGHT);
		p.put(3,9,-3,Blocks.CHERRY_SLAB);
	}
}
