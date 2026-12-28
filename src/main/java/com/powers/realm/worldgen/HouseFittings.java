package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Small working rooms identified by the tools visible from the pavement. The family
 * still has a kitchen and a public passage between the street door and the stair. */
enum HouseFittings {
	KITCHEN, WORKBENCH, COUNTER, STOCKROOM, STUDIO;

	private static final HouseFittings[][] ROOMS={
			{WORKBENCH,STOCKROOM,KITCHEN,COUNTER,WORKBENCH,STUDIO},
			{STUDIO,WORKBENCH,COUNTER,KITCHEN,STOCKROOM,STUDIO},
			{COUNTER,KITCHEN,STOCKROOM,STUDIO,WORKBENCH,COUNTER},
			{STUDIO,COUNTER,KITCHEN,WORKBENCH,STOCKROOM,KITCHEN},
			{STOCKROOM,STUDIO,WORKBENCH,COUNTER,KITCHEN,STOCKROOM},
			{WORKBENCH,STUDIO,COUNTER,KITCHEN,STUDIO,STOCKROOM},
			{KITCHEN,COUNTER,STUDIO,STOCKROOM,WORKBENCH,STUDIO}
	};

	static HouseFittings at(KingdomLot p,int seed) {
		var rooms=ROOMS[p.c.index];
		return rooms[Math.floorMod(seed,rooms.length)];
	}

	void furnish(KingdomLot p,int w,int d,HouseStyle m,int seed) {
		if (this==KITCHEN) {
			HouseRooms.dining(p,w,d,0,m,seed);
			return;
		}
		int end=d-2;
		int side=w-1;
		int city=p.c.index;
		// A column and a lintel carry the floor across the wide room.
		// On narrow lots this is the timber over the service hatch.
		p.box(side,1,1,side,4,1,m.post());
		p.box(1,5,1,side,5,1,m.post());
		p.corbel(side-1,4,1,m.stair(),Direction.EAST);
		p.box(side,1,2,side,1,d-1,m.timber());
		p.put(side,2,end,HouseFront.pot(city));
		p.put(side,2,d-1,Blocks.LANTERN);
		switch (this) {
			case WORKBENCH -> {
				p.box(1,1,-1,side-1,1,0,m.post());
				p.workstation(2,1,0,tool(city));
				p.put(1,2,-1,Blocks.LANTERN);
				p.stair(2,1,1,m.stair(),Direction.SOUTH);
				p.workstation(side,1,-1,Blocks.BARREL);
				p.workstation(side,2,-1,Blocks.BARREL);
				p.box(side,4,-1,side,4,0,m.slab());
				p.hanging(side,3,0);
			}
			case COUNTER -> {
				p.box(1,1,end,side-1,1,end,m.timber());
				p.box(1,5,end,side,5,end,m.post());
				p.box(1,1,end-1,1,1,end,m.post());
				p.shutter(1,1,end+1,m.screen());
				p.workstation(1,2,end,sample(city));
				p.put(2,4,end,Blocks.IRON_CHAIN);
				p.hanging(2,3,end);
				if(side>4) p.workstation(side-2,2,end,tool(city));
				p.box(side-1,1,-1,side,1,0,m.timber());
				p.workstation(side,2,-1,Blocks.BARREL);
			}
			case STOCKROOM -> {
				p.box(side-1,1,-1,side,1,0,crate(p));
				p.box(side,2,-1,side,2,0,crate(p));
				p.workstation(side-1,2,0,Blocks.BARREL);
				p.box(1,5,end-1,side,5,end-1,m.post());
				p.box(1,3,end-1,1,4,end-1,Blocks.IRON_CHAIN);
				p.workstation(1,2,end-1,Blocks.BARREL);
				p.put(1,1,end-1,m.slab());
				p.workstation(side,1,end,Blocks.BARREL);
			}
			case STUDIO -> {
				p.box(1,1,-1,side-1,1,-1,m.timber());
				p.workstation(1,2,-1,Blocks.LECTERN);
				p.put(2,2,-1,Blocks.FLOWER_POT);
				p.stair(1,1,0,m.stair(),Direction.SOUTH);
				p.box(side,1,-1,side,3,0,Blocks.BOOKSHELF);
				p.box(side,4,-1,side,4,0,m.slab());
				p.workstation(side-1,1,end,tool(city));
			}
		}
		if (w>=8) {
			// A stock rail projects over the counter. Light still reaches both room halves.
			p.box(4,1,-1,4,5,-1,m.post());
			p.box(4,1,end-2,4,5,end-2,m.post());
			p.box(4,5,-1,4,5,end-2,m.post());
			p.box(4,4,0,4,4,end-3,m.slab());
			p.box(side,1,2,side,2,end-1,Blocks.BOOKSHELF);
			p.workstation(side,2,2,Blocks.BARREL);
			p.box(side,3,2,side,3,end-1,m.slab());
		}
	}

	boolean frontYard(KingdomLot p,int s,int w,int reach,HouseStyle m) {
		int end=w*s;
		switch (this) {
			case WORKBENCH, COUNTER -> { return false; }
			case STOCKROOM -> {
				// The hoist is braced against the house. The unloaded barrels stand
				// behind the sling, with a parcel on its way up to the upper door.
				p.box(end,1,0,end,5,0,m.post());
				p.box(2*s,5,0,end,5,0,m.post());
				p.box(end,5,reach+1,end,5,-1,m.post());
				p.corbel(end-s,4,0,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				p.box(2*s,3,0,2*s,4,0,Blocks.IRON_CHAIN);
				p.workstation(2*s,2,0,Blocks.BARREL);
				p.put(2*s,1,0,m.slab());
				p.workstation(end-s,1,-1,Blocks.BARREL);
				p.put(end-s,2,-1,crate(p));
				p.put(end,6,0,Blocks.LANTERN);
			}
			case KITCHEN -> {
				p.box(2*s,1,-1,end,1,-1,m.timber());
				p.put(2*s,2,-1,Blocks.CAKE);
				p.put(end,2,-1,HouseFront.pot(p.c.index));
				for (int x=3;x<w;x++) p.stair(s*x,1,0,m.stair(),Direction.SOUTH);
				p.box(end,1,0,end,4,0,m.post());
				p.box(end,4,reach+1,end,4,0,m.post());
				p.box(end,4,0,2*s,4,0,m.post());
				p.hanging(end-s,3,0);
			}
			case STUDIO -> {
				p.box(end,1,0,end,5,0,m.post());
				p.box(2*s,5,0,end,5,0,m.post());
				p.box(end,5,reach+1,end,5,-1,m.post());
				p.box(end-s,3,0,end-s,4,0,p.cloth());
				p.put(2*s,4,0,Blocks.IRON_CHAIN);
				p.hanging(2*s,3,0);
				p.workstation(2*s,1,0,Blocks.LECTERN);
				p.box(3*s,1,-1,end,1,-1,Blocks.BOOKSHELF);
				p.put(end,2,-1,Blocks.FLOWER_POT);
			}
		}
		return true;
	}

	private static Block tool(int city) {
		return switch(city) {
			case 0 -> Blocks.SMITHING_TABLE;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.SMOKER;
			case 3 -> Blocks.FLETCHING_TABLE;
			case 4 -> Blocks.CARTOGRAPHY_TABLE;
			case 5 -> Blocks.GRINDSTONE;
			default -> Blocks.BREWING_STAND;
		};
	}

	private static Block sample(int city) {
		return switch(city) {
			case 0 -> Blocks.GRINDSTONE;
			case 1 -> Blocks.WOOL.orange();
			case 2 -> Blocks.CAKE;
			case 3 -> Blocks.POTTED_FERN;
			case 4 -> Blocks.DEAD_BRAIN_CORAL_BLOCK;
			case 5 -> Blocks.POLISHED_TUFF;
			default -> Blocks.POTTED_BAMBOO;
		};
	}

	private static Block crate(KingdomLot p) {
		return switch(p.c.index) {
			case 0 -> Blocks.COAL_BLOCK;
			case 1 -> p.cloth();
			case 2 -> Blocks.HAY_BLOCK;
			case 3 -> Blocks.STRIPPED_OAK_LOG;
			case 4 -> Blocks.DRIED_KELP_BLOCK;
			default -> Blocks.BOOKSHELF;
		};
	}
}
