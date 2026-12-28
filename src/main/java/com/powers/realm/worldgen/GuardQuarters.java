package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The southern side of each tower faces the moat. The other three doors, the
 * crosswalk and both switchback landings stay clear of fixed furniture. */
final class GuardQuarters {
	private GuardQuarters() {}

	static void fit(KingdomLot p,int radius,int style) {
		var m=HouseStyle.of(p);
		// A shallow rack between the flared embrasures, with a clear sightline through the centre.
		int back=radius-1;
		for (int s:CrownLandmarks.SIDES) {
			p.box(3*s,1,back,3*s,6,back,m.post());
			p.box(2*s,1,back,2*s,2,back,m.timber());
			p.shutter(2*s,2,back-1,m.screen());
			p.box(2*s,4,back,2*s,5,back,m.slab());
		}
		p.box(-2,6,back,2,6,back,m.post());
		p.workstation(-1,1,back,Blocks.FLETCHING_TABLE);
		p.workstation(1,1,back,Blocks.BARREL);
		p.put(0,1,back,m.timber());
		p.put(0,2,back,Blocks.LANTERN);

		// Distribute different watches along one stretch of wall.
		switch(Math.floorMod(style+p.c.index,3)) {
			case 0 -> {
				p.box(-2,13,back,2,13,back,m.timber());
				p.workstation(-2,13,back,Blocks.CARTOGRAPHY_TABLE);
				p.workstation(1,14,back,Blocks.LECTERN);
				p.put(2,14,back,Blocks.LANTERN);
				p.stair(-1,13,back-1,m.stair(),Direction.NORTH);
			}
			case 1 -> {
				for (int s:CrownLandmarks.SIDES) {
					p.box(s,13,back-1,2*s,13,back,m.timber());
					p.box(s,14,back,2*s,14,back,Blocks.CARPET.white());
					p.box(s,14,back-1,2*s,14,back-1,Blocks.CARPET.brown());
				}
				p.workstation(0,13,back,Blocks.BARREL);
				p.put(0,14,back,Blocks.LANTERN);
			}
			default -> {
				p.box(-2,13,back,2,13,back,m.foot());
				p.workstation(-2,13,back,Blocks.GRINDSTONE);
				p.workstation(0,13,back,Blocks.SMITHING_TABLE);
				p.put(1,13,back,Blocks.ANVIL);
				p.put(2,13,back,Blocks.WATER_CAULDRON);
			}
		}
		// The room below the roof receives folded signal flags and a sighting rail.
		p.box(-2,25,back,2,25,back,m.timber());
		p.put(-2,26,back,p.cloth());
		p.put(-1,26,back,Blocks.WOOL.white());
		p.put(2,26,back,p.c.index==5 ? Blocks.SOUL_LANTERN : Blocks.LANTERN);
		p.workstation(0,25,back,Blocks.CARTOGRAPHY_TABLE);
		for(int side=0;side<4;side++) {
			var q=p.at(0,0,side);
			// Cut through the masonry that used to cover the arrow slits.
			for (int s:CrownLandmarks.SIDES) {
				for (int h=4;h<=16;h+=12) {
					q.box(2*s,h,radius+1,2*s,h+3,radius+1,Blocks.AIR);
					q.box(2*s,h,radius,2*s,h+3,radius,p.c.glass);
					q.corbel(2*s,h-1,radius+1,m.stair(),Direction.NORTH);
					q.stair(2*s,h+4,radius+1,m.tile(),Direction.NORTH);
				}
				q.box(3*s,24,radius+2,3*s,25,radius+2,m.post());
				q.corbel(3*s,23,radius+2,m.stair(),Direction.NORTH);
			}
			// Paired shutters on the inner side, rain hood over the outward windows.
			if (side==2) {
				for (int x=-3;x<=3;x++) {
					q.stair(x,7,radius+2,m.tile(),Direction.NORTH);
					q.put(x,8,radius+1,m.roof());
				}
				for(int s:CrownLandmarks.SIDES) q.box(2*s,1,radius+2,2*s,6,radius+2,m.post());
			} else if(side==0) {
				for(int x=-3;x<=3;x++) {
					q.stair(x,26,radius+2,m.tile(),Direction.NORTH);
					q.put(x,27,radius+1,m.ridge());
				}
			}
		}
	}

	// A projecting defensive bay keeps each pair of wall sections distinct from a distance.
	static void hoarding(KingdomLot p,int bays) {
		var m=HouseStyle.of(p);
		int width=bays==4?4:3;
		p.box(-1,13,5,1,17,5,Blocks.AIR);
		for (int x=-width;x<=width;x++) {
			int peak=26-Math.abs(x);
			p.box(x,12,5,x,12,9,m.post());
			p.box(x,13,8,x,14,8,m.timber());
			p.box(x,19,7,x,peak-1,8,m.upper());
			p.box(x,peak,5,x,peak,9,m.roof());
			if (x==0) p.box(0,peak+1,5,0,peak+1,9,m.ridge());
			else for(int z=5;z<=9;z++) p.stair(x,peak+1,z,m.tile(),x<0?Direction.EAST:Direction.WEST);
			p.put(x,peak,9,m.post());
			if (Math.abs(x)==width || x==0) {
				p.box(x,13,8,x,peak-1,8,m.post());
				p.box(x,9,6,x,11,6,m.foot());
				p.corbel(x,10,7,m.stair(),Direction.NORTH);
				p.corbel(x,11,8,m.stair(),Direction.NORTH);
				p.put(x,12,9,m.foot());
			} else {
				p.across(x,15,8,Blocks.IRON_BARS);
				p.corbel(x,18,8,m.stair(),x>0?Direction.EAST:Direction.WEST);
				p.put(x,20,8,p.cloth());
			}
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(s*width,13,5,s*width,14,7,m.timber());
			p.box(s*width,19,5,s*width,20,8,m.post());
			p.box(s*width,15,5,s*width,18,5,m.post());
			p.box(s,21,8,s,22,8,p.c.glass);
			p.shutter(s,21,9,m.screen());
		}
		p.box(-width,19,9,width,19,9,m.post());
		p.put(0,18,9,Blocks.IRON_CHAIN);
		p.hanging(0,17,9);
		if (bays==4) {
			p.box(-1,25,6,1,29,8,m.timber());
			p.box(-1,27,8,1,28,8,p.c.glass);
			p.box(-2,30,5,2,30,9,m.roof());
			p.box(-1,31,6,1,31,8,m.roof());
			p.put(0,32,7,m.ridge());
		}
	}
}
