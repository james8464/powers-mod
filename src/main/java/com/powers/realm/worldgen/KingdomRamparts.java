package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Gatehouses, double-height stair towers and a continuous wall walk. */
final class KingdomRamparts {
	private KingdomRamparts() {}

	static void build(KingdomLot q, int side) {
		for (int s = -1; s <= 1; s += 2) {
			if (!q.near(16*s,213,226*s,237)) continue;
			curtain(q,s);
			tower(q.at(79*s,229,0),7,side+1);
			tower(q.at(157*s,229,0),7,side+2);
		}
		tower(q.at(229,229,0),9,side);
		if (q.near(-27,218,27,240)) {
			gate(q);
			tower(q.at(-18,229,0),8,side);
			tower(q.at(18,229,0),8,side);
		}
	}

	private static void curtain(KingdomLot p, int s) {
		var c = p.c;
		p.box(18*s,1,225,224*s,3,233,c.base);
		p.box(18*s,4,226,224*s,11,232,c.wall);
		p.box(18*s,12,225,224*s,12,233,c.trim);
		for (int z = 225; z <= 233; z += 8) {
			p.box(18*s,13,z,224*s,13,z,c.base);
			for (int d = 21; d <= 221; d += 4) {
				if (!p.near(d*s,z,(d+2)*s,z)) continue;
				p.box(d*s,14,z,(d+1)*s,14,z,c.wall);
				p.box(d*s,15,z,(d+1)*s,15,z,Blocks.POLISHED_TUFF_SLAB);
			}
		}
		for (int d = 32; d <= 218; d += 12) {
			int x = d*s;
			if (!p.near(x-4,224,x+4,236)) continue;
			p.box(x-1,1,232,x+1,8,235,c.base);
			p.box(x-1,9,232,x+1,11,234,c.trim);
			p.box(x,4,235,x,7,235,c.accent);
			p.put(x,8,235,c.lamp);
			p.box(x,3,225,x,11,225,c.base);
			p.put(x,8,224,c.lamp);
			p.box(x-3,9,233,x+3,9,233,c.trim);
			p.box(x-2,10,233,x+2,10,233,c.trim);
		}
		// Walk up from ground level outside the houses, then turn onto the battlements.
		for (int d = 37; d <= 181; d += 72) {
			if (!p.near(d*s,217,(d+16)*s,225)) continue;
			for (int i = 0; i < 12; i++) {
				int x = (d+i)*s;
				if (i > 0) p.box(x,1,218,x,i,222,c.base);
				for (int z = 218; z <= 222; z++) {
					p.stair(x,1+i,z,Blocks.POLISHED_TUFF_STAIRS,s > 0 ? Direction.EAST : Direction.WEST);
				}
				p.put(x,1+i,217,c.trim);
			}
			p.box((d+12)*s,1,218,(d+16)*s,12,224,c.base);
			p.box((d+12)*s,13,225,(d+16)*s,16,225,Blocks.AIR);
		}
	}

	private static void gate(KingdomLot p) {
		var c = p.c;
		for (int x = -11; x <= 11; x++) {
			int spring = 10 - Math.max(0,Math.abs(x)-5);
			p.box(x,spring,224,x,11,234,c.wall);
			p.box(x,12,224,x,12,234,c.trim);
			for (int z = 223; z <= 235; z += 12) {
				p.box(x,spring,z,x,spring+1,z,c.trim);
				p.put(x,12,z,c.accent);
				p.put(x,13,z,c.base);
				if (Math.floorMod(x,4) < 2) p.put(x,14,z,c.wall);
			}
		}
		for (int s = -1; s <= 1; s += 2) {
			p.box(9*s,1,224,11*s,9,234,c.base);
			p.box(9*s,1,223,10*s,6,235,c.trim);
			p.put(9*s,7,223,c.lamp);
			p.put(9*s,7,235,c.lamp);
			p.box(6*s,13,224,6*s,21,224,c.timber);
			p.box(6*s,13,234,6*s,21,234,c.timber);
		}
		for (int i = 0; i <= 5; i++) {
			p.box(-10,20+i,223+i,10,20+i,235-i,i == 5 ? c.trim : c.roof);
		}
		// A pierced central diamond above each arch frames the road from both sides.
		for (int z = 222; z <= 236; z += 14) {
			for (int x = -4; x <= 4; x++) {
				int r = 4 - Math.abs(x);
				p.box(x,18-r,z,x,18+r,z,p.cloth());
				p.put(x,18-r,z,c.trim);
				p.put(x,18+r,z,c.trim);
			}
			p.put(0,18,z,c.lamp);
		}
	}

	private static void tower(KingdomLot p, int r, int style) {
		if (!p.near(-r-1,-r-1,r+1,r+1)) return;
		var c = p.c;
		int top = 30 + (style + c.index) % 3 * 3;
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
			if (!p.near(x,z,x,z)) continue;
			int a = Math.abs(x), b = Math.abs(z);
			int shell = Math.min(r-Math.max(a,b), 2*r-4-a-b);
			if (shell < 0) continue;
			if (shell == 0) {
				boolean pillar = Math.min(a,b) >= r-4;
				p.box(x,1,z,x,top,z,pillar ? c.base : c.wall);
				for (int h = 0; h < 24; h += 12) {
					if (z < 0 && a <= 1 || h > 0 && (a <= 1 || b <= 1)) {
						p.box(x,h+1,z,x,h+5,z,Blocks.AIR);
					} else if (!pillar && Math.min(a,b) == 2) {
						p.box(x,h+4,z,x,h+8,z,c.glass);
					}
					p.put(x,h+10,z,pillar ? c.lamp : c.accent);
				}
				if (!pillar && Math.min(a,b) < 3) p.box(x,26,z,x,top-1,z,Blocks.AIR);
			} else {
				// Neighbouring walls may intersect the walkway.
				p.box(x,1,z,x,r == 8 ? 25 : 15,z,Blocks.AIR);
			}
			p.put(x,0,z,c.base);
			p.put(x,12,z,c.trim);
			p.put(x,24,z,c.trim);
		}
		for (int base = 0; base < 24; base += 12) {
			for (int side = -1; side <= 1; side += 2) {
				int floor = base + (side == -1 ? 0 : 6);
				p.box(side*3,floor+6,side*3,-side*3,floor+6,side*4,c.timber);
				if (side == 1) p.box(2,floor+6,-2,3,floor+6,2,Blocks.AIR);
				for (int i = 0; i < 6; i++) {
					int z = side * (i-3);
					for (int w = 2; w <= 3; w++) {
						p.stair(side*w,floor+i+1,z,Blocks.SPRUCE_STAIRS,side == 1 ? Direction.SOUTH : Direction.NORTH);
					}
				}
			}
			p.put(0,base+5,-4,c.lamp);
			p.put(0,base+11,4,c.lamp);
		}
		for (int h = 0; h <= r+1; h++) {
			int reach = r+1-h, y = top+h;
			for (int x = -reach; x <= reach; x++) {
				int half = reach-Math.max(0, Math.abs(x)-(reach+1)/2);
				Block roof = h == 0 || h == r ? c.trim : c.roof;
				p.box(x,y,-half,x,y,half,roof);
				p.put(x,y,-half,c.trim);
				p.put(x,y,half,c.trim);
			}
		}
		p.box(0,top+r+2,0,0,top+r+9,0,c.timber);
		p.box(1,top+r+6,0,4,top+r+9,0,p.cloth());
		p.put(5,top+r+7,0,p.cloth());
		p.put(0,top+r+10,0,c.lamp);
	}
}
