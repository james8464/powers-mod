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
		} else {
			hearth(p,w,d,m,seed);
			if (last && w>=5) berth(p.at(w-2,d-3,2),0,m,false);
			else dining(p,w,d,y,m,seed);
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
	private static void berth(KingdomLot p,int y,HouseStyle m,boolean canopy) {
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

	private static void dining(KingdomLot p,int w,int d,int y,HouseStyle m,int seed) {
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
		if (w>=8) {
			p.box(5,y+1,2-d,w-3,y+3,1-d,Blocks.BOOKSHELF);
			p.box(6,y+1,-1,6,y+1,end,m.timber());
			for (int z=0;z<=end;z+=2) {
				p.stair(5,y+1,z,m.stair(),Direction.WEST);
				p.stair(7,y+1,z,m.stair(),Direction.EAST);
			}
			p.put(6,y+2,1,Blocks.LANTERN);
		}
	}
}
