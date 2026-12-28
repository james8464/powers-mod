package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Livable guild houses, mills and covered walks. Stories are six blocks high. */
final class KingdomBuildings {
	private KingdomBuildings() {}

	// Roofs and doorways face the shared court. The old mill lane, stepped row and
	// workshop close occupy different footprints, leaving room for communal gardens.
	static void row(KingdomLot p, int style) {
		int pattern=(style+p.c.index*3)%4;
		switch (pattern) {
			case 0 -> {
				house(p.at(-13,-9,3),10,7,3,style);
				house(p.at(9,-14,0),10,6,2,style+7);
				house(p.at(14,6,1),8,5,1,style+6);
				KingdomCourts.tree(p,-12,12,style,6);
				VillageFronts.bench(p.at(-6,15,3));
				KingdomCourts.stall(p.at(1,16,2),style);
			}
			case 1 -> {
				house(p.at(-11,-11,0),9,8,2,style+3);
				house(p.at(11,-8,1),11,7,3,style+6);
				GuildCourt.artisans(p.at(-12,12,3),HouseStyle.of(p));
				KingdomCourts.tree(p,11,14,style,6);
				VillageFronts.bench(p.at(11,8,2));
			}
			case 2 -> {
				house(p.at(1,-13,0),11,7,3,style+4);
				house(p.at(-14,7,3),10,6,2,style+1);
				house(p.at(15,11,1),8,5,1,style+5);
				KingdomCourts.fountain(p.at(1,8,0),4);
				KingdomCourts.tree(p,-17,-13,style,3);
				KingdomCourts.tree(p,17,-7,style+1,4);
			}
			default -> {
				house(p.at(-13,-12,3),8,6,2,style+1);
				house(p.at(-14,9,3),10,6,1,style+3);
				house(p.at(13,13,1),7,7,3,style+4);
				house(p.at(12,-6,1),8,6,2,style+5);
				KingdomCourts.tree(p,10,-19,style+2,3);
			}
		}
		for (int z=-23;z<=23;z++) {
			int u=pattern==2 ? 0 : Math.clamp((z+2)/6,-2,2);
			if (!p.near(u-3,z,u+3,z)) continue;
			for (int x=-3;x<=3;x++) {
				if (pattern==2 && (z<=-6 || z>=4 && z<=12)) continue;
				int wear=RealmLandscape.hash(style+x,z);
				p.put(u+x,0,z,Math.abs(x)==3 ? Blocks.COBBLESTONE :
						wear%9<3 ? Blocks.GRAVEL : p.c.index==4 ? Blocks.SPRUCE_PLANKS : Blocks.DIRT_PATH);
			}
		}
	}

	static void house(KingdomLot p, int w, int d, int levels, int seed) {
		if (!p.near(-w-1,-d-1,w+1,d+2)) return;
		var m=HouseStyle.of(p);
		p.box(-w,0,-d,w,0,d,m.foot());
		p.box(-w+1,0,-d+1,w-1,0,d-1,Blocks.SPRUCE_PLANKS);
		for (int level=0; level<levels; level++) {
			int y = level*6;
			for (int turn=0; turn<4; turn++) {
				int span = turn%2==0 ? w : d;
				int reach = turn%2==0 ? d : w;
				KingdomLot face = p.at(0,0,turn).at(0,reach,0);
				if (face.near(-span,0,span,turn==0 ? 2 : 1))
					HouseFront.wall(face,span,y,turn,seed,level+1<levels);
			}
			HouseRooms.build(p,w,d,y,seed+level,level+1==levels);
			if (level + 1 < levels) {
				p.box(-w+1,y+6,-d+1,w-1,y+6,d-1,Blocks.SPRUCE_PLANKS);
				flight(p,w,y);
			}
		}
		HouseRoof.build(p,w,d,levels*6,seed);
		HouseWings.build(p,w,d,levels,seed);
	}

	static void flight(KingdomLot p, int w, int y) {
		p.box(-w+1,y+6,-2,-w+2,y+6,3,Blocks.AIR);
		for (int step=0; step<6; step++) {
			for (int x=-w+1; x<=-w+2; x++)
				p.stair(x,y+1+step,3-step,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
	}

	static void windmill(KingdomLot p, int style) {
		var c = p.c;
		house(p.at(0,-7,0), 6, 6, 3, style);
		if (p.near(-15,0,15,5)) {
			p.box(-1,17,0,1,19,4,c.timber);
			for (int turn = 0; turn < 4; turn++) {
				int u = turn % 2 == 0 ? 1 : 0, v = 1-u;
				int sign = turn < 2 ? 1 : -1;
				for (int i = 2; i <= 15; i++) {
					for (int j = 0; j <= (i < 5 ? 0 : 4); j++) {
						int bend = i / 3 - j;
						int x = sign * (u * i - v * bend), y = 18 + sign * (v * i + u * bend);
						p.put(x,y,3,j == 0 ? c.timber : j == 4 ? p.cloth() : Blocks.WOOL.white());
					}
				}
			}
			p.put(0,18,5,c.lamp);
		}
		var m=HouseStyle.of(p);
		p.box(-2,0,0,2,0,23,Blocks.PACKED_MUD);
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*3,0,4,s*3,0,21,Blocks.COBBLESTONE);
			// The reinforced loading gallery wraps the shoulders of the mill.
			p.box(7*s,6,-13,9*s,6,-2,m.post());
			p.box(7*s,7,-12,9*s,9,-3,Blocks.AIR);
			for (int z=-12;z<=-3;z++) {
				p.at(s*9,z,1).across(0,7,0,Blocks.SPRUCE_FENCE);
				if (z%3==0) {
					p.box(s*7,1,z,s*7,5,z,m.post());
					p.corbel(s*8,5,z,m.stair(),s<0 ? Direction.EAST : Direction.WEST);
				}
			}
			p.box(s*6,7,-9,s*6,9,-8,Blocks.AIR);
			p.box(s*7,7,-9,s*7,9,-8,Blocks.AIR);
			p.box(s*8,7,-13,s*9,7,-13,m.timber());
			p.box(s*8,7,-2,s*9,7,-2,m.timber());
			p.put(s*9,8,-2,Blocks.LANTERN);
			for (int x=5;x<=20;x++) {
				int start=7+Math.abs(x-11)/3+(s<0 ? 2 : 0);
				for (int z=start;z<=20-(x>17 ? 2 : 0);z++) {
					if (!p.near(s*x,z,s*x,z)) continue;
					int grain=RealmLandscape.hash(s*x+style,z);
					boolean canal=x==8 || x==17;
					boolean path=z==14 || x==12;
					p.put(s*x,0,z,path ? Blocks.SPRUCE_PLANKS : canal ? Blocks.WATER : Blocks.ROOTED_DIRT);
					if (canal || path) continue;
					if (x==5 || z==start || x==20) p.put(s*x,1,z,Blocks.AZALEA_LEAVES);
					else if (grain%7<2) p.put(s*x,1,z,Blocks.SHORT_GRASS);
					else if (x%2==0) p.put(s*x,1,z,s<0 ? Blocks.MELON : Blocks.PUMPKIN);
				}
			}
		}
		// The granary leans back against the grain yard. The air gap under the roof keeps the hay dry.
		var shed=p.at(15,-11,1);
		for (int s:CrownLandmarks.SIDES) {
			shed.box(s*7,1,-4,s*7,7,-4,m.post());
			shed.box(s*7,1,3,s*7,7,3,m.post());
			shed.box(s*7,7,-4,s*7,7,3,m.post());
		}
		shed.box(-7,7,3,7,7,3,m.post());
		shed.box(-7,7,-4,7,7,-4,m.post());
		for (int z=-5;z<=4;z++) {
			int h=10-Math.abs(z)/2;
			shed.box(-8,h,z,8,h,z,m.roof());
			shed.box(-8,h+1,z,8,h+1,z,m.ridge());
		}
		shed.box(-6,1,-3,5,2,0,Blocks.HAY_BLOCK);
		shed.box(-5,3,-3,0,4,-1,Blocks.HAY_BLOCK);
		shed.box(3,3,-3,4,3,-2,Blocks.HAY_BLOCK);
		shed.workstation(5,1,2,Blocks.COMPOSTER);
		shed.put(-3,1,2,Blocks.WATER_CAULDRON);
		KingdomCourts.tree(p,-16,-9,style+1,5);
		KingdomCourts.stall(p.at(-14,0,3),style+3);

	}

	static void cloister(KingdomLot p, int style) {
		var c = p.c;
		for (int turn = 0; turn < 4; turn++) {
			KingdomLot wing = p.at(0,0,turn);
			if (!wing.near(-21,12,21,21)) continue;
			wing.box(-20,0,13,20,0,20,Blocks.POLISHED_ANDESITE);
			wing.box(-20,1,20,20,7,20,c.wall);
			for (int x = -18; x <= 18; x += 6) {
				wing.box(x-1,1,13,x+1,1,15,c.base);
				wing.box(x,2,14,x,6,14,c.trim);
				wing.box(x-1,6,14,x+1,7,14,c.trim);
				wing.put(x,6,13,c.lamp);
				if (Math.abs(x) == 18 || x == 0) continue;
				wing.box(x-1,2,20,x+1,6,20,c.glass);
				wing.box(x,1,19,x,3,19,Blocks.BOOKSHELF);
			}
			wing.box(-2,1,19,2,5,20,Blocks.AIR);
			wing.box(-1,1,13,1,5,15,Blocks.AIR);
			wing.put(0,6,14,c.lamp);
			for (int i = 0; i < 5; i++) {
				wing.box(-21+i,8+i,12+i,21-i,8+i,21-i,i == 4 ? c.trim : c.roof);
			}
		}
		var gallery=p.at(0,0,1+style%3);
		var m=HouseStyle.of(p);
		gallery.box(-10,8,12,10,12,20,Blocks.AIR);
		for (int z=12;z<=20;z+=8) {
			gallery.box(-10,8,z,10,8,z,m.post());
			gallery.box(-10,9,z,10,13,z,m.upper());
			for (int x=-10;x<=10;x++) {
				if (x%5==0) {
					gallery.box(x,8,z,x,14,z,m.post());
					gallery.box(x,13,12,x,14,20,m.post());
					continue;
				}
				gallery.across(x,9,z,m.transom());
				gallery.across(x,10,z,Blocks.GLASS_PANE);
				gallery.across(x,11,z,Blocks.GLASS_PANE);
				gallery.across(x,12,z,m.transom());
			}
		}
		for (int side:CrownLandmarks.SIDES) {
			gallery.box(10*side,8,13,10*side,13,19,m.upper());
			gallery.box(10*side,10,14,10*side,12,18,p.c.glass);
			gallery.box(3*side,1,19,9*side,6,19,Blocks.BOOKSHELF);
			gallery.box(4*side,1,15,8*side,1,15,m.timber());
			gallery.workstation(5*side,2,15,Blocks.LECTERN);
			gallery.put(7*side,2,15,Blocks.LANTERN);
			gallery.stair(5*side,1,16,m.stair(),Direction.SOUTH);
			gallery.box(5*side,10,16,5*side,12,16,Blocks.IRON_CHAIN);
			gallery.hanging(5*side,9,16);
		}
		for (int z=10;z<=22;z++) {
			int h=15+Math.max(0,4-Math.abs(z-16));
			gallery.box(-11,h-1,z,11,h-1,z,m.roof());
			for (int x=-11;x<=11;x++) {
				if (z==16 || z<=11 || z>=21) gallery.put(x,h,z,m.ridge());
				else gallery.stair(x,h,z,m.tile(),z<16 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		KingdomCourts.fountain(p,5);
		for (int i = 0; i < 4; i++) KingdomCourts.tree(p.at(0,0,i), 8, 8, style+i, 3);
	}
}
