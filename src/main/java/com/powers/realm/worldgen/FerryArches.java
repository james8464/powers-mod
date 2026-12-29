package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The garden side of the arcade. All work stops short of the portal and landing. */
final class FerryArches {
	private FerryArches() {}

	// A freestanding enamel bow. A second course closes pinholes at oblique gates
	// without a backing wall. The crown and the two tethered lights share a colour.
	static void face(KingdomCanvas c,int x,int z,double offset,int d,int hue,Block enamel) {
		if (d< -5 || d> -4 || Math.abs(offset)>11) return;
		double a=Math.abs(offset);
		for (int y=3;y<=26;y++) {
			double u=a/(10-.27*Math.max(0,9-y));
			double v=Math.max(0,y-14)/11.;
			double r=u*u+v*v;
			if (r>.856 && r<1.15) c.put(x,y,z,enamel);
		}
	}

	// Sit just beyond the traders' roofs. These are separate octahedra so that
	// even the diagonal gates have two complete gems at the same viewing angle.
	static void jewels(KingdomCanvas c,Block[] colour,Block[] glass) {
		for (int i=0;i<4;i++) {
			var q=new KingdomLot(c,0,0,i);
			int front=HearthVillage.hue(i*2),corner=HearthVillage.hue(i*2+1);
			for(int hand:CrownLandmarks.SIDES) {
				jewel(q.at(10*hand,-40,0),colour[front],glass[front]);
				jewel(q.at(hand<0?18:37,hand<0?-37:-18,0),colour[corner],glass[corner]);
			}
		}
	}

	private static void jewel(KingdomLot p,Block colour,Block glass) {
		if (!p.near(-2,-2,2,2)) return;
		p.box(0,9,0,0,11,0,Blocks.SEA_LANTERN);
		for (int sign:CrownLandmarks.SIDES) {
			p.put(0,10+3*sign,0,colour);
			p.put(0,10+2*sign,0,colour);
			for(int h=9;h<=11;h++) {
				p.put(sign,h,0,glass);
				p.put(0,h,sign,glass);
			}
			p.put(sign*2,10,0,glass);
			p.put(0,10,sign*2,glass);
			p.put(sign,10,sign,colour);
			p.put(-sign,10,sign,colour);
		}
	}
}
