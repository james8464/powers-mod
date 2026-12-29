package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Three connected levels of defence. Posterns open to vaulted firing galleries, the city
 * stairs meet the wall walk, and each tower stair carries on up to the watch room. */
final class KingdomRamparts {
	private KingdomRamparts() {}

	static void build(KingdomLot q, int side) {
		for (int s=-1; s<=1; s+=2) {
			if (!q.near(16*s,217,222*s,238)) continue;
			curtain(q,s);
			tower(q.at(79*s,229,0),7,side+1);
			tower(q.at(157*s,229,0),7,side+2);
		}
		tower(q.at(229,229,0),9,side);
		if (side==0 && q.c.index==2) SunspireGate.paint(q);
		else {
			if (q.near(-28,219,28,239)) {
				Gatehouse.paint(q.at(0,229,0));
				tower(q.at(-18,229,0),8,side);
				tower(q.at(18,229,0),8,side);
			}
			if (q.near(-24,237,24,240)) {
				for (int s : CrownLandmarks.SIDES) lookout(q.at(18*s,229,0),s,side);
			}
		}
		WallGuilds.paint(q,side);
		WallWorks.fit(q,side);
	}

	// The patrol walk passes through the tower at y=12. An inset doorway opens
	// onto a cantilevered platform with a lower soffit and two side braces.
	private static void lookout(KingdomLot p,int bank,int side) {
		HouseStyle m=HouseStyle.of(p);
		p.box(-1,13,8,1,15,9,Blocks.AIR);
		p.box(-4,12,9,4,12,10,m.timber());
		p.box(-3,12,11,3,12,11,m.post());
		p.box(-3,13,11,3,13,11,m.foot());
		for(int x=-2;x<=2;x++) p.across(x,14,11,Blocks.IRON_BARS);
		for(int s : CrownLandmarks.SIDES) {
			p.box(s*3,13,9,s*3,18,10,m.post());
			p.box(s*3,14,11,s*3,17,11,m.timber());
			p.box(s*3,10,9,s*3,11,9,m.post());
			p.corbel(s*3,11,10,m.stair(),Direction.NORTH);
			p.corbel(s*3,18,11,m.stair(),Direction.NORTH);
			p.corbel(s*2,18,10,m.stair(),s<0 ? Direction.WEST:Direction.EAST);
			p.put(s*3,11,11,m.slab());
			p.shutter(s*3,15,11,m.screen());
		}
		p.box(-4,19,9,4,19,10,m.post());
		for(int x=-4;x<=4;x++) {
			p.stair(x,19,11,m.tile(),Direction.NORTH);
			p.put(x,20,10,m.roof());
			p.put(x,20,9,m.ridge());
		}
		boolean green=p.c.index==3 || p.c.index==6;
		if (green) {
			Block leaves=p.c.index==3?Blocks.AZALEA_LEAVES:Blocks.CHERRY_LEAVES;
			p.box(-3,14,11,1,14,11,leaves);
			p.box(-3,13,11,-2,13,11,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(-3,10,11,-3,12,11,leaves);
			p.box(-4,16,9,-4,18,10,leaves);
		} else if (bank==((side&1)==0 ? -1 : 1)) {
			for(int x=-1;x<=1;x++) {
				p.box(x,6+Math.abs(x),11,x,11,11,p.cloth());
				p.put(x,9+Math.abs(x),11,p.c.trim);
			}
		} else {
			p.box(0,9,11,0,11,11,Blocks.IRON_CHAIN);
			p.hanging(0,8,11);
		}
	}

	static Block stone(KingdomLot p) {
		return switch (p.c.index) {
			case 0 -> Blocks.STONE_BRICKS;
			case 1,2 -> Blocks.CUT_SANDSTONE;
			case 3 -> Blocks.TUFF_BRICKS;
			case 4 -> Blocks.PRISMARINE_BRICKS;
			case 5,6 -> Blocks.DEEPSLATE_BRICKS;
			default -> throw new IllegalArgumentException("Unknown ward");
		};
	}

	private static void curtain(KingdomLot p, int s) {
		var c=p.c;
		Block stone=stone(p);
		int start=18*s, end=219*s;
		// The hollow gallery between the two embrasures stays clear for patrols.
		for (int face=0; face<=2; face+=2) {
			int normal=face==0 ? 1 : -1;
			var run=p.at(0,229,face);
			int a=start*normal, b=end*normal;
			run.box(a,1,2,b,2,6,c.base);
			run.box(a,3,2,b,4,5,stone);
			run.box(a,5,2,b,9,3,c.wall);
			run.box(a,9,4,b,9,4,stone);
			run.box(a,10,4,b,10,4,c.base);
			run.box(a,11,4,b,11,5,stone);
			run.box(a,12,4,b,12,5,c.base);
			run.box(a,13,5,b,13,5,stone);
			for (int d=18; d<=219; d++) {
				int x=d*s*normal;
				if (!run.near(x,3,x,6)) continue;
				run.stair(x,3,6,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
				run.put(x,5,5,Blocks.POLISHED_TUFF_SLAB);
				if (d%4<2) {
					run.corbel(x,10,5,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
					run.put(x,14,5,stone);
					run.put(x,15,5,c.base);
					run.put(x,16,5,Blocks.POLISHED_TUFF_SLAB);
				} else {
					// Vertical murder holes behind the solid parapet, protected by flush grates.
					run.put(x,11,4,Blocks.AIR);
					run.put(x,12,4,Blocks.COPPER_GRATE.waxed().weathered());
				}
			}
		}
		p.box(start,8,228,end,9,230,c.base);
		p.box(start,10,226,end,11,232,stone);
		p.box(start,12,226,end,12,232,c.timber);
		for (int d=32; d<=212; d+=12) {
			int x=d*s;
			if (!p.near(x-8,221,x+8,238)) continue;
			KingdomLot section=p.at(x,229,0);
			spur(section);
			section.box(-1,1,-5,1,8,-4,c.base);
			section.box(-1,9,-5,1,9,-5,stone);
			section.box(0,6,-1,0,7,1,c.timber);
			section.hanging(0,5,0);
			slit(section.at(6*s,0,0));
		}
		for (int d=37; d<=181; d+=72) {
			if (p.near(d*s,217,(d+16)*s,225)) steps(p,d,s);
			int door=(d+23)*s;
			if (p.near(door-3,221,door+3,229)) postern(p.at(door,229,2));
		}
	}

	private static void spur(KingdomLot p) {
		var c=p.c;
		Block stone=stone(p);
		p.box(-2,1,6,2,2,8,c.base);
		p.box(-2,3,5,2,4,7,stone);
		p.box(-1,5,4,1,7,6,c.base);
		p.box(-1,8,4,1,10,5,stone);
		for (int x=-2; x<=2; x++) {
			p.stair(x,3,8,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
			p.stair(x,5,7,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
			p.corbel(x,8,4,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
		}
		p.box(-1,8,6,1,8,6,Blocks.POLISHED_TUFF_SLAB);
		p.put(0,6,6,Blocks.CHISELED_TUFF_BRICKS);
		for (int s=-1; s<=1; s+=2) {
			p.corbel(s*3,8,4,Blocks.TUFF_BRICK_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.put(s*2,9,5,stone);
		}
	}

	private static void slit(KingdomLot p) {
		p.box(-1,2,2,1,6,2,Blocks.AIR);
		p.box(0,2,3,0,6,5,Blocks.AIR);
		p.box(-1,5,3,1,5,3,Blocks.AIR);
		for (int s=-1; s<=1; s+=2) {
			p.box(s*2,5,4,s*2,7,4,stone(p));
			p.corbel(s,7,4,Blocks.TUFF_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-1,8,4,1,8,4,stone(p));
		p.put(0,7,4,Blocks.CHISELED_TUFF_BRICKS);
		p.box(-1,2,-3,1,5,-2,Blocks.AIR);
		p.box(-1,3,-4,1,5,-4,Blocks.AIR);
		p.box(-1,3,-5,1,5,-5,Blocks.AIR);
		KingdomLot inside=p.at(0,-3,2);
		for (int i=-1; i<=1; i++) for (int h=3; h<=5; h++)
			inside.across(i,h,0,Blocks.IRON_BARS);
		p.box(-2,6,-4,2,6,-4,stone(p));
	}

	private static void postern(KingdomLot p) {
		p.box(-1,1,1,1,4,7,Blocks.AIR);
		p.box(0,5,2,0,5,5,Blocks.AIR);
		for (int s=-1; s<=1; s+=2) {
			p.box(2*s,1,5,2*s,4,6,stone(p));
			p.box(2*s,5,5,2*s,5,6,p.c.base);
			p.corbel(s,5,6,Blocks.TUFF_BRICK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.box(s,6,5,s,6,6,p.c.base);
		}
		p.put(0,6,6,stone(p));
		p.put(0,5,6,p.c.lamp);
	}

	private static void steps(KingdomLot p, int d, int s) {
		var c=p.c;
		for (int i=0; i<12; i++) {
			int x=(d+i)*s;
			if (i>0) p.box(x,1,218,x,i,222,stone(p));
			for (int z=218; z<=222; z++)
				p.stair(x,1+i,z,Blocks.POLISHED_TUFF_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.box(x,1,217,x,1+i,217,c.base);
			p.put(x,2+i,217,Blocks.POLISHED_TUFF_SLAB);
		}
		p.box((d+12)*s,1,217,(d+16)*s,12,224,c.base);
		p.box((d+12)*s,13,224,(d+16)*s,16,224,Blocks.AIR);
		p.box((d+12)*s,13,217,(d+16)*s,13,217,stone(p));
		p.put((d+16)*s,14,217,Blocks.LANTERN);
		// An open storage vault underneath the upper half of the flight.
		p.box((d+8)*s,1,217,(d+13)*s,4,222,Blocks.AIR);
		p.box((d+9)*s,5,217,(d+12)*s,5,222,Blocks.AIR);
		p.put((d+9)*s,1,221,Blocks.BARREL);
		p.put((d+10)*s,1,221,Blocks.CRAFTING_TABLE);
		p.put((d+10)*s,2,221,Blocks.LANTERN);
	}

	private static void tower(KingdomLot p, int r, int style) {
		int radius=r+2;
		if (!p.near(-radius,-radius,radius,radius)) return;
		var c=p.c;
		int top=30+(style+c.index)%3*3;
		Block stone=stone(p);
		for (int x=-radius; x<=radius; x++) for (int z=-radius; z<=radius; z++) {
			if (!p.near(x,z,x,z)) continue;
			int a=Math.abs(x), b=Math.abs(z);
			int shell=Math.min(r-Math.max(a,b),2*r-4-a-b);
			if (shell< -2) continue;
			if (shell<0) {
				// Two sloping foundation courses and a ring of overhanging hoardings.
				p.box(x,1,z,x,shell==-2 ? 2 : 5,z,shell==-2 ? c.base : stone);
				if (shell==-1) {
					p.box(x,10,z,x,11,z,c.base);
					p.put(x,12,z,stone);
					p.box(x,22,z,x,24,z,c.base);
				}
				continue;
			}
			if (shell==0) {
				boolean pier=Math.min(a,b)>=r-4;
				p.box(x,1,z,x,4,z,c.base);
				p.box(x,5,z,x,top,z,pier ? stone : c.wall);
				for (int h=0; h<=12; h+=12) {
					p.box(x,h+9,z,x,h+10,z,stone);
					if ((h==0 && z<0 && a<=1) || h>0 && (a<=1 || b<=1)) p.box(x,h+1,z,x,h+5,z,Blocks.AIR);
					else if (!pier && Math.min(a,b)==2) p.box(x,h+4,z,x,h+8,z,c.glass);
				}
				if (!pier && Math.min(a,b)<3) p.box(x,26,z,x,top-1,z,Blocks.AIR);
			} else p.box(x,1,z,x,24,z,Blocks.AIR);
			p.put(x,0,z,c.base);
			p.put(x,12,z,stone);
			p.put(x,24,z,c.timber);
		}
		for (int turn=0; turn<4; turn++) towerFace(p.at(0,0,turn),r,turn);
		for (int base=0; base<24; base+=12) {
			for (int side=-1; side<=1; side+=2) {
				int floor=base+(side==-1 ? 0 : 6);
				p.box(side*3,floor+6,side*3,-side*3,floor+6,side*4,c.timber);
				if (side==1) p.box(2,floor+6,-2,3,floor+6,2,Blocks.AIR);
				for (int i=0; i<6; i++) for (int x=2; x<=3; x++)
					p.stair(side*x,floor+i+1,side*(i-3),Blocks.SPRUCE_STAIRS,side==1 ? Direction.SOUTH : Direction.NORTH);
			}
			p.put(0,base+5,-4,c.lamp);
			p.put(0,base+11,4,c.lamp);
		}
		WallWatch.finish(p,r,top,style);
		GuardQuarters.fit(p,r,style);
	}

	private static void towerFace(KingdomLot p, int r, int turn) {
		for (int s=-1; s<=1; s+=2) {
			int pier=s*(r-4);
			p.box(pier,3,r+1,pier,21,r+1,p.c.base);
			for (int y=6; y<=18; y+=12) {
				p.box(2*s,y-2,r+1,2*s,y+1,r+1,stone(p));
				p.corbel(2*s,y+2,r+1,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
				p.put(pier,y+1,r+1,Blocks.CHISELED_TUFF_BRICKS);
			}
			p.corbel(pier,22,r+2,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
			p.box(pier,23,r+2,pier,24,r+2,stone(p));
		}
		if (turn==2 || turn%2==1) {
			p.box(-1,1,r-1,1,5,r+2,Blocks.AIR);
			p.box(-1,6,r+1,1,6,r+1,stone(p));
			p.put(0,6,r+1,Blocks.CHISELED_TUFF_BRICKS);
		} else {
			p.box(0,4,r,0,7,r,Blocks.AIR);
			p.box(0,4,r+1,0,5,r+1,Blocks.AIR);
			p.put(0,5,r,Blocks.IRON_BARS);
		}
		// Only the flanks lead onto a walk. The road-facing lookout needs a guardrail.
		if (turn%2==0) {
			p.box(-1,13,r,1,13,r,stone(p));
			for (int x=-1; x<=1; x++) p.across(x,14,r,Blocks.IRON_BARS);
		}
	}
}
