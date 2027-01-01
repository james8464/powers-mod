package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The spur off the north bridge. The two building sites share the cut, not the elevations. */
final class NorthPass {
	private NorthPass() {}

	// d is distance north of the kingdom centre. Leave the moat and main road undisturbed.
	static boolean reserved(int city,int x,int z) {
		return city<=1 && x>=6 && x<=101 && z<=-277 && z>=-356;
	}

	private static int rise(int length,int steps,int distance) {
		return Math.floorDiv(Math.clamp(distance,0,length)*steps+length/2,length);
	}

	private static int approach(int city,int x) {
		int start=OuterWards.streetHeight(city,2,city==0 ? 294 : 285);
		int top=city==0 ? 22 : 15;
		return start+rise(city==0 ? 30 : 17,top-start,x-6);
	}

	private static int climb(int d) {
		return 15+rise(21,14,d-289);
	}

	private static int bench(int city,int x,int d) {
		if (city==0) return approach(city,x);
		if (x<23 && d<289) {
			int lower=approach(city,x);
			return lower+rise(2,15-lower,d-287);
		}
		// The hives occupy a lower tongue of the hill. The rising lane
		// beside them gets its own battered retaining wall.
		if (x<=52) return 15+rise(7,14,d-306);
		return climb(d);
	}

	private static int outside(int x,int a,int b) {
		return Math.max(0,Math.max(a-x,x-b));
	}

	private static double margin(int city,int x,int d) {
		if (city==0) return Math.min(
				Math.hypot(outside(x,6,51),outside(d,291,297)),
				Math.hypot(outside(x,37,88),outside(d,293,334)));
		double low=Math.hypot(outside(x,14,51),outside(d,282,307));
		double upper=Math.hypot(outside(x,43,88),outside(d,311,342));
		return Math.min(Math.min(low,upper), Math.min(
				Math.hypot(outside(x,6,60),outside(d,283,287)),
				Math.hypot(outside(x,53,65),outside(d,287,313))));
	}

	static int grade(int city,int x,int z,int wild) {
		if (!reserved(city,x,z)) return wild;
		int d=-z;
		double edge=margin(city,x,d);
		int y=bench(city,x,d);
		if (edge<=0) return y;
		double t=Math.min(1,edge/Math.min(13,d-276.0));
		double shoulder=t*t*(3-2*t);
		return (int)Math.round(y+(wild-y)*shoulder+noise(x,z,6)*8*t*(1-t));
	}

	static void paint(KingdomCanvas c) {
		if (c.index>1 || !c.near(6,-356,101,-277)) return;
		for (int x=Math.max(c.minX,6);x<=c.minX+15;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=-z;
			if (!reserved(c.index,x,z) || margin(c.index,x,d)>0) continue;
			int y=bench(c.index,x,d);
			int across=c.index==0 ? 294 : 285;
			int bend=c.index==0 ? 53 : 60;
			boolean east=x<=bend+2 && Math.abs(d-across)<=2;
			boolean north=d>=across && Math.abs(x-bend)<=2 && d<=(c.index==0?308:318);
			if (east || north) {
				int edge=east ? Math.abs(d-across) : Math.abs(x-bend);
				lane(c,x,y,z,edge,east ? approach(c.index,x+1)>y : c.index==1 && climb(d+1)>y,east);
			} else if (c.index==1) Millstead.verge(c,x,y,z);
			else RedAcademy.verge(c,x,y,z);
		}
		int turn=c.index==0?294:285, lamp=approach(c.index,7);
		c.box(7,lamp,-turn-2,7,lamp+1,-turn-2,Blocks.STONE_BRICKS);
		c.box(7,lamp+2,-turn-2,7,lamp+3,-turn-2,Blocks.CHISELED_STONE_BRICKS);
		c.put(7,lamp+4,-turn-2,c.lamp);
		c.put(7,lamp+5,-turn-2,Blocks.STONE_BRICK_SLAB);
		c.put(7,lamp+2,-turn-1,c.accent);
		if (c.index==0) {
			var school=local(c,53,22,-318);
			RedAcademy.build(school);
			RelayVault.build(school);
			RelayStair.build(school);
			ChainLab.build(school);
			RangeOak.build(school.at(36,24,0));
			if (c.near(60,-340,87,-328)) SignalMeadow.build(local(c,78,22,-331));
		} else {
			Millstead.build(c);
			CoppercrossMill.build(local(c,60,29,-328));
		}
	}

	// Only the canvas translates coordinates. Rotation, pane connections and shutters
	// continue to work exactly as in the street lots.
	static KingdomLot local(KingdomCanvas c,int x,int y,int z) {
		return new KingdomLot(new KingdomCanvas(c.index,c.minX-x,c.minZ-z,
				(a,h,b,s)->c.state(a+x,h+y,b+z,s)),0,0,0);
	}

	private static void lane(KingdomCanvas c,int x,int y,int z,int edge,boolean up,boolean east) {
		boolean red=c.index==0;
		Block trim=red?Blocks.POLISHED_TUFF:Blocks.CUT_SANDSTONE;
		c.put(x,y+1,z,Blocks.AIR);
		c.put(x,y,z,edge==2?trim:noise(x,z,4)>.15 ? Blocks.GRAVEL
				: red ? Blocks.STONE_BRICKS : Blocks.SMOOTH_SANDSTONE);
		if (up) {
			if (edge==2) c.put(x,y+1,z,trim);
			else c.stair(x,y+1,z,red?Blocks.STONE_BRICK_STAIRS:Blocks.SANDSTONE_STAIRS,
					east?Direction.EAST:Direction.NORTH);
		}
	}

	// Octagonal courses are clipped before iteration. The short corners leave
	// generous west and east bays for opening the upper galleries.
	static int radius(int x,int z) {
		return Math.max(Math.max(Math.abs(x),Math.abs(z)),(2*(Math.abs(x)+Math.abs(z))+2)/3);
	}

	static void course(KingdomCanvas c,int y,int inner,int outer,Block stone) {
		for(int x=Math.max(-outer,c.minX);x<=Math.min(outer,c.minX+15);x++)
			for(int z=Math.max(-outer,c.minZ);z<=Math.min(outer,c.minZ+15);z++) {
				int d=radius(x,z);
				if (d>=inner && d<=outer) c.put(x,y,z,stone);
			}
	}

	/** Two abreast with a landing on both sides of the central stringer. Each return rises eight. */
	static void flights(KingdomLot p,int floors,Block wood,Block stair) {
		if (!p.near(0,-5,4,2)) return;
		for (int n=0;n<floors;n++) {
			int base=n*8;
			p.box(0,base+1,-5,4,base+8,0,Blocks.AIR);
			p.box(0,base+4,-5,4,base+4,-4,wood);
			p.box(0,base+8,1,4,base+8,2,wood);
			p.box(2,base+1,-3,2,base+8,0,Blocks.DARK_OAK_FENCE);
			p.box(2,base+1,0,2,base+8,0,wood);
			p.put(2,base+5,0,Blocks.OCHRE_FROGLIGHT);
			for (int k=0;k<4;k++) {
				int y=base+1+k;
				p.box(0,y-1,-k,1,y-1,-k,wood);
				p.box(3,y+3,k-3,4,y+3,k-3,wood);
				for (int w=0;w<2;w++) {
					p.stair(w,y,-k,stair,Direction.NORTH);
					p.stair(3+w,y+4,k-3,stair,Direction.SOUTH);
				}
			}
		}
	}
}
