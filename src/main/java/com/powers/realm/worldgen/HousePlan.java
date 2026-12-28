package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Section through a house, looking in from the street. The hearth stays on the right
 * and the stair on the left even when a single bay is two floors higher than its neighbour. */
enum HousePlan {
	HALL, SALTBOX, LOGGIA, TWIN;

	// Each avenue has eleven surveyed addresses, west bank first. S and L refer to the
	// shorter side wing and the recessed porch. The southern flagship has its own design.
	private static final String[][] STREETS={
			{"HLSHTSTTSHL","TTLHSSHHLSH","SHTLLHLSHHT","LSHSTTHSHTS"},
			{"LTLSHHLSHST","HLSTHTSHLLT","TSHLHLLTSHS","SHTTLLTHLHL"},
			{"LSHSLTHLTLH","SLTLTHSHHSL","HHSLTHLTSST","THSHLLSTTHH"},
			{"HLLSHSLTLSH","TLLHTHLSSLT","LLHSHLLTHTS","SSHLTHSHLLT"},
			{"THLTTSTSHSL","HSTLSTTTLSH","LTTSHTTHLLS","TTLLHTSHLST"},
			{"SLHTTSTHLLS","SSHHTTLSLTL","THSLTSHLSTT","LSTTHTHHHSL"},
			{"LLSTLHTTSHL","HTLTLSSTHLL","STLLHHLSLTH","TLHTHTSHSTL"}
	};

	static HousePlan street(int city,int side,int address) {
		return switch(STREETS[city][side].charAt(address)) {
			case 'S' -> SALTBOX;
			case 'L' -> LOGGIA;
			case 'T' -> TWIN;
			case 'H' -> HALL;
			default -> throw new IllegalArgumentException("Unknown street section");
		};
	}

	static HousePlan court(int city,int seed) {
		return switch(RealmLandscape.hash(seed,city)%8) {
			case 0,1 -> HALL;
			case 2,3 -> SALTBOX;
			case 4,5 -> LOGGIA;
			default -> TWIN;
		};
	}

	void raise(KingdomLot p,int w,int d,int levels,int seed) {
		raise(p,w,d,levels,seed,false);
	}

	// First Street fits its own shop from the threshold to the back wall.
	void raise(KingdomLot p,int w,int d,int levels,int seed,boolean shop) {
		if (!p.near(-w-1,-d-1,w+1,d+2)) return;
		var m=HouseStyle.of(p);
		boolean terrace=p.c.index==1 && seed%4!=0;
		boolean sideRoof=this==SALTBOX && w>=5 && levels>1 && !terrace;
		boolean porch=this==LOGGIA || this==SALTBOX && !sideRoof;
		boolean twin=(this==TWIN || this==SALTBOX && levels==1) && !terrace;
		int offset=sideRoof ? Math.min(3,(w-3)/2) : 0;
		p.box(-w,0,-d,w,0,d,m.foot());
		p.box(-w+1,0,-d+1,w-1,0,d-1,HouseRooms.floor(p,seed));
		for (int level=0;level<levels;level++) {
			int y=level*6;
			boolean top=level+1==levels;
			int right=top ? w-2*offset : w;
			for (int turn=0;turn<4;turn++) {
				boolean street=turn==0;
				if (street && top && (porch || sideRoof)) {
					gallery(p.at(0,d,0),w,right,y,seed,m,porch);
					continue;
				}
				int span=turn%2==0 ? (w+right)/2 : d;
				int reach=turn%2==0 ? d : turn==3 ? right : w;
				KingdomLot face=p.at(turn%2==0 ? (right-w)/2 : 0,0,turn).at(0,reach,0);
				if (face.near(-span,0,span,street ? 2 : 1))
					HouseFront.wall(face,span,y,turn,seed,!top);
			}
			if (top && sideRoof) attic(p,w,right,d,y,m,seed);
			else if (!shop || y>0) HouseRooms.build(p,w,d,y,seed+level,top);
			if (!top) {
				p.box(-w+1,y+6,-d+1,w-1,y+6,d-1,Blocks.SPRUCE_PLANKS);
				KingdomBuildings.flight(p,w,y);
			}
		}
		int height=levels*6;
		KingdomLot crown=p.at(-offset,0,0);
		HouseRoof.build(crown,w-offset,d,height,seed,twin);
		if (sideRoof) pentice(p,w,w-2*offset,d,height-6,m);
		HouseRoof.chimney(p,w,d,sideRoof ? height-3 : height,seed);
		if (!twin && !HouseLoft.fits(p.c.index,w-offset,height,seed,false))
			HouseWings.build(crown,w-offset,d,levels,seed,this==HALL);
	}

	// A full-height opening cut back from the eaves, with a service hatch on one
	// side and a sheltered walk on the other. The centre stays clear through to the room.
	private static void gallery(KingdomLot p,int w,int right,int y,int seed,HouseStyle m,boolean porch) {
		boolean garden=p.c.index==3 || p.c.index==6;
		int left=porch && seed%2==0 ? 3-w : -2;
		left=Math.max(3-w,left);
		int end=left< -2 ? 2 : right-1;
		p.box(-w,y,0,right,y,1,m.post());
		p.box(-w,y+6,0,right,y+6,1,m.post());
		p.box(left,y+5,-1,end,y+5,-1,m.timber());
		for (int x=-w;x<=right;x++) {
			if (x==-w || x==right || x==left || x==end) {
				p.box(x,y+1,0,x,y+5,0,m.post());
				p.put(x,y+1,1,m.foot());
				p.corbel(x,y+5,1,m.stair(),Direction.NORTH);
				if (x==left || x==end) p.box(x,y+1,-1,x,y+5,-1,m.post());
				continue;
			}
			if (x<left || x>end) {
				p.put(x,y+1,0,m.timber());
				p.put(x,y+5,0,m.upper());
				p.across(x,y+2,0,Blocks.GLASS_PANE);
				p.across(x,y+3,0,Blocks.GLASS_PANE);
				p.across(x,y+4,0,m.transom());
				p.corbel(x,y+1,1,m.stair(),Direction.NORTH);
				continue;
			}
			p.across(x,y+4,-1,m.transom());
			if (Math.abs(x)>1) {
				p.put(x,y+1,-1,m.timber());
				p.across(x,y+2,-1,Blocks.GLASS_PANE);
				p.across(x,y+3,-1,Blocks.GLASS_PANE);
			}
		}
		for (int x=left;x<=end;x++) {
			p.put(x,y,2,m.post());
			if (y>0) p.corbel(x,y-1,2,m.stair(),Direction.NORTH);
			if (x!=left && x!=end) {
				if (y>0 || Math.abs(x)>1)
					p.across(x,y+1,2,p.c.index==5 ? Blocks.IRON_BARS : Blocks.SPRUCE_FENCE);
			} else {
				p.box(x,y+1,2,x,y+4,2,m.post());
				p.box(x,y+5,0,x,y+5,2,m.post());
			}
			p.stair(x,y+6,2,m.tile(),Direction.NORTH);
		}
		p.put(left+1,y+5,2,m.timber());
		p.hanging(left+1,y+4,2);
		if (garden) {
			p.put(end,y+5,2,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(end,y+3,1,end,y+5,1,Blocks.AZALEA_LEAVES);
			p.put(end,y+2,1,Blocks.FLOWERING_AZALEA_LEAVES);
		} else {
			p.corbel(end-1,y+5,2,m.stair(),Direction.EAST);
			p.put(end,y+2,1,HouseFront.pot(p.c.index));
		}
	}

	private static void attic(KingdomLot p,int w,int right,int d,int y,HouseStyle m,int seed) {
		for (int k=-1;k<=2;k++) p.at(3-w,k,1).across(0,y+1,0,Blocks.SPRUCE_FENCE);
		p.put(3-w,y+1,-2,m.post());
		p.put(3-w,y+1,3,m.post());
		p.put(3-w,y+2,-2,Blocks.LANTERN);
		p.box(-w+3,y+5,0,right-1,y+5,0,m.post());
		p.put(0,y+4,0,Blocks.IRON_CHAIN);
		p.hanging(0,y+3,0);
		p.box(4-w,y+1,1-d,right-1,y+2,1-d,Blocks.BOOKSHELF);
		p.box(4-w,y+3,1-d,right-1,y+3,1-d,m.slab());
		p.workstation(4-w,y+1,1-d,Blocks.BARREL);
		HouseRooms.berth(p.at(right-2,2-d,0),y,m,false);
		p.box(right-1,y+1,1,right-1,y+1,d-2,m.timber());
		p.put(right-1,y+2,1,HouseFront.pot(p.c.index));
		p.workstation(right-1,y+2,d-2,seed%2==0 ? Blocks.LECTERN : Blocks.LANTERN);
		p.stair(right-2,y+1,2,m.stair(),Direction.WEST);
	}

	private static void pentice(KingdomLot p,int w,int right,int d,int y,HouseStyle m) {
		for(int x=right+1;x<=w+1;x++) {
			int h=y+1+(w+1-x)*2/3;
			for(int z=-d-1;z<=d+1;z++) {
				if(Math.abs(z)==d) p.box(x,y,z,x,h,z,m.upper());
				p.put(x,h,z,Math.abs(z)==d+1 || x==w+1 ? m.post() : m.roof());
				if((w+1-x)%3==0) p.put(x,h+1,z,m.ridge());
				else p.stair(x,h+1,z,m.tile(),Direction.WEST);
			}
			p.corbel(x,h-1,d+1,m.stair(),Direction.WEST);
		}
	}
}
