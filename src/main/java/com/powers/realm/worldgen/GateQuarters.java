package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Each toll house has a through passage. The rooms are cut across it, so a
 * traveller can reach either side of the road without going back outside. */
final class GateQuarters {
	private GateQuarters() {}

	static void furnish(KingdomLot p) {
		for(int s:new int[]{-1,1}) {
			switch(p.c.index) {
				case 0 -> {
					room(p,15*s,6,s<0 ? Blocks.SMITHING_TABLE : Blocks.GRINDSTONE);
					flank(p,s,21,4,s<0 ? 41 : 25);
				}
				case 1 -> {
					portico(p,17*s,6,s<0 ? Blocks.LOOM : Blocks.GLAZED_TERRACOTTA.white());
					flank(p,s,22,3,21);
				}
				case 2 -> {
					portico(p,17*s,5,s<0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.COMPOSTER);
					flank(p,s,23,3,17);
				}
				case 3 -> {
					portico(p,17*s,4,s<0 ? Blocks.FLETCHING_TABLE : Blocks.BEEHIVE);
					trellis(p,s);
				}
				case 4 -> {
					room(p,s<0 ? -15 : 16,s<0 ? 8 : 6,s<0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.BARREL);
					flank(p,s,22,3,s<0 ? 32 : 22);
				}
				case 5 -> {
					room(p,16*s,5,s<0 ? Blocks.BOOKSHELF : Blocks.CARTOGRAPHY_TABLE);
					flank(p,s,21,3,s<0 ? 25 : 39);
				}
				default -> {
					portico(p,17*s,5,s<0 ? Blocks.LOOM : Blocks.CHISELED_BOOKSHELF);
					trellis(p,s);
				}
			}
		}
	}

	private static void room(KingdomLot p,int x,int d,Block station) {
		HouseStyle m=HouseStyle.of(p);
		p.box(x-4,0,-d,x+4,0,d,m.foot());
		p.box(x-3,1,-d+1,x+3,6,d-1,Blocks.AIR);
		p.box(x-4,7,-d,x+4,7,d,m.timber());
		p.box(x-1,1,-9,x+1,4,9,Blocks.AIR);
		for(int s:new int[]{-1,1}) {
			int z=s*(d-1);
			p.box(x-4,1,z,x-2,6,z,m.post());
			p.box(x+2,1,z,x+4,6,z,m.post());
			p.box(x-4,5,z,x+4,5,z,m.timber());
			p.box(x-1,6,z,x+1,6,z,p.c.trim);
			p.box(x-3,2,z,x-3,4,z,p.c.glass);
			p.box(x+3,2,z,x+3,4,z,p.c.glass);
			p.box(x-3,6,s*2,x+3,6,s*2,m.post());
			p.hanging(x,5,s*2);
		}
		// The outer wall is pierced through to the side lane.
		int side=Integer.signum(x);
		p.box(x+3*side,1,-1,23*side,4,1,Blocks.AIR);
		p.box(x+3*side,0,-1,23*side,0,1,m.foot());
		p.box(x-3*side,1,-2,x-3*side,1,2,m.timber());
		p.workstation(x-3*side,1,0,station);
		p.put(x-3*side,2,2,HouseFront.pot(p.c.index));
		p.put(x-3*side,2,-2,Blocks.LANTERN);
		p.stair(x-2*side,1,1,m.stair(),side<0 ? Direction.WEST : Direction.EAST);
		p.put(x+3*side,1,3,Blocks.BARREL);
		p.put(x+3*side,2,3,Blocks.BARREL);
	}

	private static void portico(KingdomLot p,int x,int d,Block station) {
		var m=HouseStyle.of(p);
		p.box(x-3,0,-d,x+3,0,d,m.foot());
		p.box(x-2,1,-d,x+2,6,d,Blocks.AIR);
		for(int z=-d;z<=d;z++) {
			p.put(x,0,z,m.timber());
			p.put(x-1,0,z,m.lower());
			p.put(x+1,0,z,m.lower());
			if(z==0 || Math.abs(z)==d) {
				p.box(x-3,9,z,x+3,9,z,m.post());
				p.box(x,8,z,x,8,z,Blocks.IRON_CHAIN);
				p.hanging(x,7,z);
				for(int e:new int[]{-1,1}) {
					p.box(x+3*e,1,z,x+3*e,11,z,m.post());
					p.corbel(x+2*e,8,z,m.stair(),e<0 ? Direction.WEST : Direction.EAST);
					p.put(x+3*e,10,z,p.c.trim);
				}
			}
		}
		int inner=x-2*Integer.signum(x);
		p.box(inner,1,-2,inner,1,2,m.timber());
		p.workstation(inner,1,-1,station);
		p.put(inner,2,2,HouseFront.pot(p.c.index));
		p.put(inner,2,-2,Blocks.LANTERN);
	}

	private static void flank(KingdomLot p,int s,int reach,int width,int top) {
		var face=p.at(s*reach,0,s>0 ? 3 : 1);
		var m=HouseStyle.of(face);
		// Windows recessed between paired pilasters. The centre of the base
		// remains clear for the doorway through the lower room.
		for(int d:new int[]{-1,1}) {
			int x=width*d;
			face.box(x,1,-2,x,top,0,m.post());
			face.box(x,1,1,x,3,1,m.foot());
			face.stair(x,4,1,m.tile(),Direction.NORTH);
			face.put(x,top,1,m.ridge());
		}
		for(int h=7;h+6<=top;h+=9) {
			face.box(-width,h,-2,width,h,1,m.timber());
			for(int x=-width;x<=width;x++) {
				if(x%2==0) face.corbel(x,h-1,1,m.stair(),Direction.NORTH);
				if(Math.abs(x)<width) face.box(x,h+1,-2,x,h+6,0,m.upper());
			}
			face.box(-1,h+1,0,1,h+5,0,p.c.glass);
			face.box(0,h+2,-1,0,h+4,-1,p.c.lamp);
			face.box(0,h+1,1,0,h+5,1,m.post());
			for(int d:new int[]{-1,1}) {
				for(int y=h+2;y<=h+4;y++) face.shutter(d*2,y,1,m.screen());
				face.stair(d,h+6,1,m.tile(),d<0 ? Direction.EAST : Direction.WEST);
			}
		}
	}

	private static void trellis(KingdomLot p,int s) {
		var face=p.at(21*s,0,s>0 ? 3 : 1);
		for(int x=-4;x<=4;x++) {
			face.box(x,11,0,x,11,2,p.c.timber);
			face.stair(x,12,2,p.tiles(),Direction.NORTH);
			face.across(x,13,2,Blocks.SPRUCE_FENCE);
			int drop=Math.floorMod(x*x+3*x+s,5);
			if(drop<2) continue;
			face.box(x,11-drop,2,x,10,2,p.c.index==3 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES);
			face.put(x,10-drop,2,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		for(int x:new int[]{-4,4}) {
			face.box(x,1,0,x,10,0,p.c.base);
			face.corbel(x,10,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		}
	}
}
