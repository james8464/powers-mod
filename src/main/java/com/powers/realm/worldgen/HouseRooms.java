package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Rooms share a two-wide stair along the west wall. The flue and the plumbing stay on the east. */
final class HouseRooms {
	private HouseRooms() {}

	static void build(KingdomLot p,int w,int d,int y,int seed,boolean last) {
		if (!p.near(1-w,1-d,w-1,d-1)) return;
		var m=HouseStyle.of(p);
		// The central runner ends at a timber threshold. A matching border picks out the stairwell.
		p.box(-1,y,0,1,y,d-1,m.timber());
		int start=seed%2;
		for (int i=start;i<d-1;i++) {
			p.put(0,y,i,i==start || i==d-2 ? m.post() : p.cloth());
			if (seed%3==1 && i>start && i<d-2) {
				p.put(-1,y,i,p.cloth());
				p.put(1,y,i,p.cloth());
			}
		}
		p.box(-w+3,y+5,0,w-1,y+5,0,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(0,y+4,0,Blocks.IRON_CHAIN);
		p.hanging(0,y+3,0);
		// Leave both ends of the flight open. The balusters start past its top riser.
		if (y>0) {
			p.box(-w+3,y,-2,-w+3,y,3,m.post());
			for (int z=-1;z<=2;z++) p.at(-w+3,z,1).across(0,y+1,0,Blocks.SPRUCE_FENCE);
			p.put(-w+3,y+1,-2,m.timber());
			p.put(-w+3,y+1,3,m.timber());
			p.put(-w+3,y+2,3,HouseFront.pot(p.c.index));
			if (last || seed%3==0) bedroom(p,w,d,y,m);
			else study(p,w,d,y,m);
			if (w>=7 && d>=6) parlour(p,w,d,y,m,seed);
		} else {
			hearth(p,w,d,m,seed);
			underStair(p,w,m,seed);
			if (last) berth(p.at(w-2,d-3,2),0,m,false);
			else HouseFittings.at(p,seed).furnish(p,w,d,m,seed);
		}
	}

	static Block floor(KingdomLot p,int seed) {
		// A shop's public aisle takes a harder finish than the rooms upstairs.
		return switch (HouseFittings.at(p,seed)) {
			case WORKBENCH -> p.c.index==3 ? Blocks.STRIPPED_SPRUCE_WOOD : p.c.base;
			case STOCKROOM -> p.c.timber;
			case COUNTER -> p.c.index==6 ? Blocks.BAMBOO_MOSAIC : Blocks.OAK_PLANKS;
			case STUDIO -> p.c.index==1 || p.c.index==2 ? Blocks.BIRCH_PLANKS : Blocks.SPRUCE_PLANKS;
			case KITCHEN -> p.c.index==4 ? Blocks.STRIPPED_OAK_WOOD : p.c.timber;
		};
	}

	// The first four steps have two, three, four and five blocks of cupboard
	// space beneath them. All fronts open into the passage on the right.
	private static void underStair(KingdomLot p,int w,HouseStyle m,int seed) {
		if (!p.near(1-w,-2,2-w,1)) return;
		var bay=p.at(2-w,0,3);
		bay.box(-1,1,-1,2,2,-1,m.post());
		bay.box(0,3,-1,2,3,-1,m.timber());
		bay.box(1,4,-1,2,4,-1,m.post());
		bay.box(-1,1,0,2,1,0,m.timber());
		bay.box(2,1,0,2,4,0,m.post());
		bay.box(0,3,0,1,3,0,m.slab());
		switch(p.c.index) {
			case 0 -> {
				bay.put(-1,2,0,Blocks.COAL_BLOCK);
				bay.workstation(0,1,0,Blocks.SMITHING_TABLE);
				bay.workstation(1,2,0,seed%2==0 ? Blocks.GRINDSTONE : Blocks.BELL);
				bay.put(2,2,0,Blocks.CHISELED_TUFF_BRICKS);
			}
			case 1 -> {
				bay.workstation(-1,1,0,Blocks.LOOM);
				bay.put(0,2,0,Blocks.WOOL.white());
				bay.put(1,2,0,seed%2==0 ? p.cloth() : Blocks.WOOL.yellow());
				bay.put(2,3,0,Blocks.CHISELED_SANDSTONE);
			}
			case 2 -> {
				bay.put(-1,1,0,Blocks.HAY_BLOCK);
				bay.put(0,2,0,seed%2==0 ? Blocks.CAKE : Blocks.PUMPKIN);
				bay.put(1,2,0,Blocks.FLOWER_POT);
				bay.workstation(2,1,0,Blocks.BARREL);
			}
			case 3 -> {
				bay.put(-1,1,0,Blocks.COMPOSTER);
				bay.put(0,2,0,seed%2==0 ? Blocks.POTTED_OAK_SAPLING : Blocks.POTTED_FERN);
				bay.put(1,2,0,Blocks.POTTED_BROWN_MUSHROOM);
				bay.put(1,4,0,Blocks.AZALEA_LEAVES);
				bay.put(2,4,0,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			case 4 -> {
				bay.workstation(-1,1,0,Blocks.BARREL);
				bay.put(0,2,0,Blocks.DRIED_KELP_BLOCK);
				bay.workstation(1,1,0,Blocks.CARTOGRAPHY_TABLE);
				bay.put(1,2,0,seed%2==0 ? Blocks.DEAD_HORN_CORAL_BLOCK : Blocks.DEAD_BRAIN_CORAL_BLOCK);
			}
			case 5 -> {
				bay.workstation(-1,1,0,Blocks.GRINDSTONE);
				bay.put(0,2,0,Blocks.CHISELED_COPPER.waxed().exposed());
				bay.put(1,2,0,Blocks.SOUL_LANTERN);
				bay.put(2,3,0,Blocks.CHISELED_DEEPSLATE);
			}
			case 6 -> {
				bay.put(-1,1,0,Blocks.BOOKSHELF);
				bay.put(0,2,0,Blocks.FLOWER_POT);
				bay.workstation(1,2,0,Blocks.LECTERN);
				bay.box(2,1,0,2,3,0,Blocks.BOOKSHELF);
			}
		}
	}

	private static void hearth(KingdomLot p,int w,int d,HouseStyle m,int seed) {
		p.put(-1,1,-d+1,Blocks.CRAFTING_TABLE);
		Block job=switch(p.c.index) {
			case 0 -> seed%2==0 ? Blocks.SMITHING_TABLE : Blocks.GRINDSTONE;
			case 1 -> Blocks.LOOM;
			case 2 -> seed%2==0 ? Blocks.COMPOSTER : Blocks.HAY_BLOCK;
			case 3 -> Blocks.FLETCHING_TABLE;
			case 4 -> seed%2==0 ? Blocks.BARREL : Blocks.CARTOGRAPHY_TABLE;
			case 5 -> seed%2==0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.LECTERN;
			default -> Blocks.BOOKSHELF;
		};
		p.workstation(0,1,1-d,job);
		p.box(-1,3,1-d,1,3,1-d,m.slab());
		p.put(1,1,1-d,m.timber());
		p.put(1,2,1-d,HouseFront.pot(p.c.index));
		p.box(w-2,1,1-d,w-1,4,2-d,Blocks.BRICKS);
		p.box(w-2,5,1-d,w-1,6,2-d,m.foot());
		p.workstation(w-2,1,2-d,seed%2==1 ? Blocks.SMOKER : Blocks.FURNACE);
		p.put(w-2,2,2-d,Blocks.SHROOMLIGHT);
		p.shutter(w-2,2,3-d,Blocks.IRON_TRAPDOOR);
		p.corbel(w-2,3,3-d,m.stair(),Direction.NORTH);
		if(w>=6) {
			p.box(2,1,1-d,w-3,1,1-d,m.timber());
			p.put(2,1,1-d,Blocks.WATER_CAULDRON);
			p.box(2,3,1-d,w-3,3,1-d,m.slab());
			p.put(3,2,1-d,Blocks.FLOWER_POT);
			p.box(-1,5,3-d,w-3,5,3-d,m.post());
			p.box(-1,1,3-d,-1,4,3-d,m.post());
			p.corbel(0,4,3-d,m.stair(),Direction.WEST);
			p.corbel(w-3,4,3-d,m.stair(),Direction.EAST);
			if (w>=8) {
				p.box(4,4,3-d,4,5,3-d,Blocks.IRON_CHAIN);
				p.hanging(4,3,3-d);
				p.box(4,1,1-d,w-3,1,1-d,m.timber());
				p.workstation(w-3,1,1-d,Blocks.BARREL);
				p.put(4,2,1-d,seed%2==0 ? Blocks.CAKE : HouseFront.pot(p.c.index));
			}
		}
	}

	private static void bedroom(KingdomLot p,int w,int d,int y,HouseStyle m) {
		p.box(-1,y+1,1-d,w-3,y+3,1-d,m.timber());
		p.box(-1,y+4,1-d,w-3,y+4,1-d,m.slab());
		p.box(0,y+1,1-d,1,y+3,1-d,Blocks.BOOKSHELF);
		p.workstation(-1,y+1,1-d,Blocks.BARREL);
		berth(p.at(w-2,2-d,0),y,m,true);
		p.box(w-1,y+1,2,w-1,y+1,d-1,m.timber());
		p.put(w-1,y+2,2,Blocks.FLOWER_POT);
		p.put(w-1,y+2,d-1,HouseFront.pot(p.c.index));
		p.stair(w-2,y+1,d-2,m.stair(),Direction.WEST);
		if (w>=7) {
			berth(p.at(2,2-d,0),y,m,true);
			p.workstation(2,y+1,1,Blocks.LECTERN);
		}
	}

	// A truckle bed under the eaves. Cloth over boards never creates a respawn point.
	static void berth(KingdomLot p,int y,HouseStyle m,boolean canopy) {
		p.box(0,y+1,0,1,y+1,2,m.timber());
		p.box(0,y+2,0,1,y+2,0,Blocks.CARPET.white());
		p.box(0,y+2,1,1,y+2,2,switch(p.c.index) {
			case 0 -> Blocks.CARPET.red();
			case 1 -> Blocks.CARPET.orange();
			case 2 -> Blocks.CARPET.yellow();
			case 3 -> Blocks.CARPET.green();
			case 4 -> Blocks.CARPET.lightBlue();
			case 5 -> Blocks.CARPET.blue();
			default -> Blocks.CARPET.magenta();
		});
		if(canopy) {
			p.box(0,y+5,0,1,y+5,2,m.timber());
			p.box(0,y+5,3,1,y+5,3,m.slab());
			p.box(1,y+1,3,1,y+4,3,m.post());
			p.box(1,y+4,0,1,y+4,2,p.cloth());
			p.put(0,y+4,0,p.cloth());
		}
	}

	private static void study(KingdomLot p,int w,int d,int y,HouseStyle m) {
		p.box(-1,y+1,1-d,w-1,y+3,1-d,Blocks.BOOKSHELF);
		p.box(-1,y+4,1-d,w-1,y+4,1-d,m.slab());
		p.box(w-1,y+1,2-d,w-1,y+3,0,Blocks.BOOKSHELF);
		p.box(w-1,y+4,2-d,w-1,y+4,0,m.slab());
		p.box(1,y+1,0,w-2,y+1,0,m.timber());
		p.put(w-2,y+2,0,Blocks.LANTERN);
		p.stair(1,y+1,-1,m.stair(),Direction.NORTH);
		p.workstation(1,y+1,1,Blocks.LECTERN);
		if (w>=6) p.workstation(w-2,y+1,2,Blocks.CARTOGRAPHY_TABLE);
	}

	// A screened reading nook next to the stair. The landing remains a through path
	// to both beds and the gallery, with a full block clear beside the balusters.
	private static void parlour(KingdomLot p,int w,int d,int y,HouseStyle m,int seed) {
		int left=4-w;
		p.box(left,y+5,-2,-1,y+5,-2,m.post());
		p.box(left,y+1,-2,left,y+4,-2,m.post());
		p.box(left,y+1,-1,left,y+1,2,m.timber());
		p.put(left,y+2,2,HouseFront.pot(p.c.index));
		p.put(left,y+2,-1,Blocks.LANTERN);
		p.stair(left+1,y+1,0,m.stair(),Direction.SOUTH);
		if (w>7) {
			p.box(left+2,y+1,-2,-2,y+3,-2,Blocks.BOOKSHELF);
			p.box(left+2,y+4,-2,-2,y+4,-2,m.slab());
		}
		int far=d-2;
		p.box(left,y+5,far,-1,y+5,far,m.post());
		p.box(left,y+1,far,left,y+4,far,m.post());
		p.box(left+1,y+1,far,-1,y+1,far,m.timber());
		p.workstation(-1,y+2,far,seed%2==0 ? Blocks.LECTERN : HouseFront.pot(p.c.index));
		if (w>=9) {
			p.stair(-2,y+1,far-1,m.stair(),Direction.NORTH);
			p.box(left+1,y+2,far,-4,y+3,far,p.cloth());
		}
	}

	private static void serviceRoom(KingdomLot p,int w,int d,HouseStyle m) {
		// Back-of-house storage and a deep hatch behind the public counter.
		p.box(4,5,1-d,4,5,d-1,m.post());
		for (int z=-1;z<=d-2;z++) {
			if (z==1 || z==2) continue;
			p.put(4,1,z,m.timber());
			if (z<=0 || z==d-2) p.box(4,2,z,4,4,z,m.post());
			else p.at(4,z,1).across(0,4,0,m.transom());
		}
		p.box(5,1,-1,w-2,1,-1,m.timber());
		p.box(5,4,-1,w-2,4,-1,m.slab());
		for (int z=1;z<=d-3;z++) {
			p.put(w-2,1,z,m.timber());
			Block load=switch (p.c.index) {
				case 0 -> z%3==0 ? Blocks.GRINDSTONE : Blocks.COAL_BLOCK;
				case 1 -> z%3==1 ? Blocks.LOOM : z%2==0 ? p.cloth() : Blocks.WOOL.white();
				case 2 -> z%3==1 ? Blocks.HAY_BLOCK : Blocks.HONEYCOMB_BLOCK;
				case 3 -> z%2==0 ? Blocks.POTTED_FERN : Blocks.POTTED_OAK_SAPLING;
				case 4 -> z%2==0 ? Blocks.DRIED_KELP_BLOCK : Blocks.WOOL.white();
				default -> z%3==1 ? Blocks.LECTERN : Blocks.BOOKSHELF;
			};
			p.workstation(w-2,2,z,load);
		}
		p.put(5,2,-1,Blocks.LANTERN);
		p.workstation(w-2,1,-1,p.c.index==4 || p.c.index==5 ? Blocks.CARTOGRAPHY_TABLE : Blocks.CRAFTING_TABLE);
		p.stair(w-3,1,d-2,m.stair(),Direction.SOUTH);
	}

	static void dining(KingdomLot p,int w,int d,int y,HouseStyle m,int seed) {
		p.box(w-1,y+1,1,w-1,y+1,d-1,m.timber());
		p.put(w-1,y+2,d-2,HouseFront.pot(p.c.index));
		p.put(w-1,y+2,1,Blocks.LANTERN);
		if (w<5) return;
		int end=Math.min(5,d-2);
		for (int z=0;z<=end;z++) {
			p.corbel(2,y+1,z,m.stair(),z==0 ? Direction.SOUTH : Direction.NORTH);
			if(z%2==0) {
				p.stair(1,y+1,z,m.stair(),Direction.WEST);
				p.stair(3,y+1,z,m.stair(),Direction.EAST);
			}
		}
		p.put(2,y+2,0,seed%2==0 ? Blocks.CAKE : Blocks.FLOWER_POT);
		if (end>3) p.put(2,y+2,end,Blocks.FLOWER_POT);
		if (w>=8 && d>=6) serviceRoom(p,w,d,m);
	}
}
