package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The garden side of the arcade. All work stops short of the portal and landing. */
final class FerryArches {
	private FerryArches() {}

	// Follow the real portal instead of putting a second, taller bow ten blocks
	// in front of it. The shoulders roll in, leaving a level six-wide threshold.
	private static final int[] SILL={0,0,0,1,2,3,5,7,10};
	private static final int[] CROWN={23,23,23,22,21,20,18,16,13};

	static void face(KingdomCanvas c,int x,int z,int u,int d,int top,Block enamel) {
		if (d<1 || d>4 || u>8) return;
		if (u>=3) {
			int foot=SILL[u],lip=SILL[u-1]+1;
			if (u==8) lip=1;
			if (d>=2) c.box(x,lip,z,x,foot,z,enamel);
			if (u>=5 && d<=2) {
				int height=foot-(d==1 ? 2:1);
				if (height>0) {
					c.box(x,1,z,x,height,z,Blocks.STONE_BRICKS);
					c.put(x,1,z,Blocks.POLISHED_TUFF);
					c.put(x,height,z,d==1 ? Blocks.STONE_BRICK_SLAB : Blocks.POLISHED_ANDESITE);
				}
			}
		}
		if (d==1) return;
		// At 45 degrees a one-block radial slice can miss a whole upright.
		if (u>=7) c.box(x,u==8?8:7,z,x,top,z,enamel);
		int apex=CROWN[Math.max(0,u-1)];
		if (d<=3) c.box(x,d==3 ? top-1 : Math.min(CROWN[u],top),z,x,apex,z,enamel);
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
