package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static com.powers.realm.worldgen.RiverMarket.BAND;
import static com.powers.realm.worldgen.RiverMarket.BEAM;
import static com.powers.realm.worldgen.RiverMarket.FIR;
import static com.powers.realm.worldgen.RiverMarket.GLASS;
import static com.powers.realm.worldgen.RiverMarket.OAK;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A river guard storehouse. Long bundles travel straight from the supply
 * launch to the double doors. Walk-in trade faces the bridge under a catslide. */
final class RiverStores {
	private static final Block TILE=Blocks.DARK_PRISMARINE_STAIRS;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIP=Blocks.CUT_COPPER_STAIRS.waxed().weathered();
	private RiverStores() {}

	static void paint(KingdomLot p) {
		stage(p);
		hall(p);
		issue(p);
		upper(p);
		roof(p);
		winch(p);
	}

	private static void stage(KingdomLot p) {
		p.box(-7,0,-6,7,0,6,Blocks.SPRUCE_PLANKS);
		p.box(-6,0,7,2,0,8,Blocks.OAK_PLANKS);
		p.box(-5,0,9,0,0,10,Blocks.OAK_PLANKS);
		p.box(-2,0,-7,6,0,-7,FIR);
		for (int z:new int[]{-5,0,4,6}) p.box(-7,-1,z,7,-1,z,BEAM);
		for (int x:new int[]{-7,-4,1,6}) {
			p.box(x,-1,-6,x,-1,6,FIR);
			for (int z:new int[]{-5,1,6}) RiverMarket.pile(p,x,z,0);
		}
		p.box(-5,-1,7,-5,-1,10,BEAM);
		p.box(0,-1,7,0,-1,10,BEAM);
		RiverMarket.pile(p,-5,10,1);
		RiverMarket.pile(p,0,10,1);
		p.put(-5,2,10,Blocks.LANTERN);
		p.put(0,2,10,Blocks.BIRCH_SLAB);
		for (int z=-5;z<=5;z++) RiverMarket.lip(p,8,0,z);
		for (int x=-4;x<=-1;x++) RiverMarket.lip(p,x,0,11);
		RiverMarket.bridge(p,-1);
		p.box(-5,1,7,-4,1,8,Blocks.STRIPPED_OAK_WOOD);
		p.put(-5,2,7,Blocks.HAY_BLOCK);
		p.put(-4,2,7,Blocks.COMPOSTER);
		p.workstation(-4,2,8,Blocks.BARREL);
		p.put(1,1,8,Blocks.BEEHIVE);
		p.put(2,1,8,Blocks.DRIED_KELP_BLOCK);
		p.put(2,2,8,Blocks.BARREL);
	}

	private static void hall(KingdomLot p) {
		for (int z:new int[]{-5,4}) {
			p.box(-4,1,z,6,4,z,Blocks.DARK_OAK_PLANKS);
			p.box(-4,1,z,6,1,z,Blocks.MOSSY_COBBLESTONE);
			for (int x:new int[]{-4,-2,1,4,6}) p.box(x,1,z,x,4,z,OAK);
			for (int x=2;x<=3;x++) {
				p.across(x,2,z,Blocks.GLASS_PANE);
				p.across(x,3,z,GLASS);
			}
		}
		for (int x:new int[]{-4,6}) {
			p.box(x,1,-5,x,4,4,Blocks.SPRUCE_PLANKS);
			p.box(x,1,-4,x,1,3,Blocks.COBBLESTONE);
			for (int z:new int[]{-5,-1,1,4}) p.box(x,1,z,x,4,z,OAK);
			var wall=p.at(x,0,x==6?3:1);
			for (int u=-3;u<=3;u++) if (Math.abs(u)>=2) {
				wall.across(u,2,0,Blocks.GLASS_PANE);
				wall.across(u,3,0,GLASS);
			}
		}
		WardenHouse.door(p.c,-4,1,0,Blocks.SPRUCE_DOOR,EAST,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,-1,1,4,Blocks.DARK_OAK_DOOR,NORTH,DoorHingeSide.RIGHT);
		p.box(-3,0,0,2,0,0,Blocks.BAMBOO_MOSAIC);
		p.box(-1,0,1,-1,0,3,Blocks.BAMBOO_MOSAIC);
		p.box(-2,1,-4,0,1,-3,Blocks.BARREL);
		p.workstation(-1,2,-4,Blocks.GRINDSTONE);
		p.put(0,2,-3,Blocks.LANTERN);
		p.put(-2,2,-3,Blocks.POTTED_FERN);
		p.put(1,1,-4,Blocks.FLETCHING_TABLE);
		p.put(2,1,-4,Blocks.CRAFTING_TABLE);
		p.put(2,2,-5,Blocks.TARGET);
		p.box(-3,1,2,-2,1,3,FIR);
		p.put(-3,2,2,Blocks.LANTERN);
		p.put(-2,1,2,Blocks.SMITHING_TABLE);
		p.put(0,1,3,Blocks.ANVIL);
		p.put(1,1,3,Blocks.WATER_CAULDRON);
		p.box(2,1,3,5,1,3,Blocks.DARK_OAK_SLAB);
		p.put(4,1,2,Blocks.BARREL);
		p.put(5,1,2,Blocks.HAY_BLOCK);
		p.put(5,2,2,Blocks.HAY_BLOCK);
		p.put(1,4,0,Blocks.IRON_CHAIN);
		p.hanging(1,3,0);
	}

	private static void issue(KingdomLot p) {
		var face=p.at(-4,0,1);
		face.box(-4,2,0,-2,3,0,Blocks.AIR);
		face.box(-4,1,1,-2,1,1,FIR);
		face.workstation(-4,1,1,Blocks.BARREL);
		face.put(-4,2,1,Blocks.LANTERN);
		face.put(-2,2,1,Blocks.FLOWER_POT);
		face.box(-4,3,0,-2,3,0,Blocks.DARK_OAK_SLAB);
		face.box(-5,5,0,4,5,0,BEAM);
		for (int z:new int[]{-5,3}) {
			face.box(z,1,3,z,4,3,OAK);
			face.put(z,3,3,BAND);
			face.corbel(z,4,2,Blocks.SPRUCE_STAIRS,SOUTH);
		}
		face.hanging(1,3,2);
		face.box(-1,4,2,1,4,2,FIR);
		face.put(0,4,2,BAND);
		face.box(-1,3,1,1,3,1,FIR);
		face.shutter(-1,2,1,Blocks.SPRUCE_TRAPDOOR);
		face.shutter(1,2,1,Blocks.SPRUCE_TRAPDOOR);
		face.corbel(0,4,1,Blocks.DARK_OAK_STAIRS,NORTH);
		face.put(2,1,1,Blocks.BIRCH_PLANKS);
		face.put(2,2,1,Blocks.POTTED_FERN);
		RiverMarket.vine(face,-5,5,1,1);
		face.workstation(4,3,1,Blocks.WALL_BANNER.green());
	}

	private static void upper(KingdomLot p) {
		p.box(-3,5,-5,6,5,4,Blocks.OAK_PLANKS);
		p.box(4,5,-3,5,5,1,Blocks.AIR);
		for (int i=0;i<5;i++) for (int x=4;x<=5;x++) {
			p.box(x,0,i-3,x,i,i-3,Blocks.DARK_OAK_PLANKS);
			p.stair(x,i+1,i-3,Blocks.OAK_STAIRS,SOUTH);
		}
		var rail=p.at(3,0,1);
		for (int z=-3;z<=1;z++) rail.across(z,6,0,Blocks.DARK_OAK_FENCE);
		for (int x:new int[]{-3,6}) {
			p.box(x,6,-4,x,9,4,Blocks.BIRCH_PLANKS);
			p.box(x,9,-4,x,9,4,BEAM);
			var wall=p.at(x,0,x<0?1:3);
			for (int z=-4;z<=4;z++) {
				if (z%4==0) wall.box(z,6,0,z,9,0,OAK);
				else {
					wall.across(z,7,0,z%2==0?GLASS:Blocks.GLASS_PANE);
					wall.across(z,8,0,GLASS);
				}
			}
		}
		for (int z:new int[]{-4,4}) {
			for (int x=-3;x<=6;x++) {
				int h=8+Math.min(x+4,7-x);
				p.box(x,6,z,x,h,z,Blocks.SPRUCE_PLANKS);
				p.put(x,9,z,FIR);
				if (x==-3 || x==0 || x==3 || x==6) p.box(x,6,z,x,h,z,OAK);
				if (x==-2 || x==-1 || x==4 || x==5) {
					p.across(x,7,z,Blocks.GLASS_PANE);
					p.across(x,8,z,GLASS);
				}
			}
			p.across(1,11,z,GLASS);
			p.across(2,11,z,GLASS);
			p.box(0,10,z,3,10,z,BEAM);
			p.box(1,12,z,2,12,z,BAND);
		}
		WardenHouse.door(p.c,1,6,4,Blocks.OAK_DOOR,NORTH,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,2,6,4,Blocks.OAK_DOOR,NORTH,DoorHingeSide.RIGHT);
		p.box(-2,6,-3,0,7,-3,Blocks.BOOKSHELF);
		p.put(-1,8,-3,Blocks.LANTERN);
		p.box(-2,6,-2,-2,6,1,Blocks.BARREL);
		p.put(-2,7,-2,Blocks.POTTED_BAMBOO);
		p.box(-2,6,3,-1,6,3,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(0,6,3,Blocks.LECTERN);
		p.stair(-1,6,2,Blocks.SPRUCE_STAIRS,NORTH);
		p.put(1,6,-3,Blocks.LOOM);
		p.workstation(2,6,-3,Blocks.BARREL);
		p.box(0,5,-2,1,5,1,Blocks.WOOL.green());
		p.put(1,5,-1,Blocks.WOOL.lime());
		p.box(1,10,-4,1,10,4,BEAM);
		p.put(1,9,0,Blocks.IRON_CHAIN);
		p.hanging(1,8,0);
	}

	private static void roof(KingdomLot p) {
		for (int x=-4;x<=7;x++) {
			int y=9+Math.min(x+4,7-x);
			for (int z=-5;z<=5;z++) {
				boolean border=Math.abs(z)==5;
				Block tile=border?Blocks.DARK_OAK_STAIRS:x==0 || x==3?LIP:TILE;
				p.stair(x,y,z,tile,x<2?EAST:WEST);
				if (border) p.corbel(x,y-1,z,Blocks.SPRUCE_STAIRS,x<2?WEST:EAST);
			}
			if (x==1 || x==2) p.box(x,15,-5,x,15,5,COPPER);
		}
		for (int z=-6;z<=5;z++) {
			for (int x=-8;x<=-4;x++)
				p.stair(x,x+12,z,z==-6 || z==5?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,EAST);
			if (z%3!=0) p.put(-8,4,z,Blocks.AZALEA_LEAVES);
		}
		p.box(-7,4,-5,-7,4,4,FIR);
		p.box(-5,5,-5,-4,5,5,BEAM);
		p.box(-7,4,-6,-5,5,-6,Blocks.OAK_LEAVES);
		p.box(-8,5,-5,-7,5,-4,Blocks.OAK_LEAVES);
		p.box(-6,5,4,-5,6,5,Blocks.OAK_LEAVES);
		p.put(-7,5,5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-3,5,5,6,5,5,BEAM);
		for (int x:new int[]{-3,0,3,6}) {
			p.corbel(x,4,5,Blocks.DARK_OAK_STAIRS,NORTH);
			p.shutter(x,8,5,Blocks.SPRUCE_TRAPDOOR);
		}
		RiverMarket.vine(p,6,9,5,2);
		p.box(5,9,5,6,9,6,Blocks.AZALEA_LEAVES);
		p.box(6,10,5,7,10,5,Blocks.OAK_LEAVES);
		p.put(-3,9,5,Blocks.DARK_OAK_LEAVES);
		p.box(1,16,-4,1,18,-4,Blocks.DARK_OAK_FENCE);
		p.put(1,19,-4,BAND);
		p.put(1,20,-4,Blocks.LANTERN);
		p.box(2,17,-4,3,18,-4,Blocks.WOOL.green());
		p.put(3,17,-4,Blocks.WOOL.white());
		p.put(4,18,-4,Blocks.WOOL.lime());
	}

	private static void winch(KingdomLot p) {
		// A broad hatch opens onto the sling deck. The load hangs clear
		// of the lower pier so a pilot can moor without circling the crane.
		p.box(-2,5,5,5,5,7,Blocks.SPRUCE_PLANKS);
		p.box(-2,5,7,5,5,7,BEAM);
		for (int x:new int[]{-2,4}) {
			RiverMarket.pile(p,x,6,6);
			p.put(x,4,6,BAND);
			p.corbel(x,4,7,Blocks.DARK_OAK_STAIRS,NORTH);
		}
		for (int x=-1;x<=3;x++) p.across(x,6,7,Blocks.DARK_OAK_FENCE);
		p.box(-2,6,7,-2,7,7,OAK);
		p.put(-2,8,7,Blocks.LANTERN);
		p.workstation(-1,6,5,Blocks.BARREL);
		p.box(4,6,6,4,12,6,BEAM);
		p.box(4,12,3,4,12,10,BEAM);
		p.box(4,9,7,4,11,7,FIR);
		p.corbel(4,10,8,Blocks.DARK_OAK_STAIRS,NORTH);
		p.corbel(4,11,9,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(4,4,10,4,11,10,Blocks.IRON_CHAIN);
		p.put(4,12,10,BAND);
		p.box(3,3,9,5,3,10,FIR);
		p.box(3,4,9,5,4,9,Blocks.HAY_BLOCK);
		p.workstation(3,4,10,Blocks.BARREL);
		p.workstation(5,4,10,Blocks.BARREL);
		p.put(4,6,7,BAND);
		p.workstation(4,7,7,Blocks.GRINDSTONE);
		p.box(5,6,5,5,6,7,Blocks.SPRUCE_PLANKS);
		p.put(5,7,5,Blocks.LANTERN);
	}
}
