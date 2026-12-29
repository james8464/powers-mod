package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The garden side of the arcade. All work stops short of the portal and landing. */
final class FerryArches {
	private FerryArches() {}

	// Runs of trailing leaves, read from the coloured edge out towards the
	// neighbouring arch. A gap opens over the existing high flower window.
	private static final int[][] IVY={
			{0,0,2,5,9,14,8,3},
			{3,6,4,2,0,3,6,8},
			{2,1,0,4,8,6,2,0},
			{0,0,1,2,5,10,13,9}
	};

	static void face(KingdomCanvas c,int x,int z,double offset,int d,int hue,Block enamel) {
		int column=(int)Math.round(Math.abs(offset));
		if (d>=-5 && d<=-3 && column<=11) {
			// Use the continuous angle rather than rounded pillar offsets. The two
			// front courses overlap at diagonals so the coloured line never skips
			// a section where a 45-degree arch crosses a chunk edge.
			double a=Math.abs(offset);
			for (int y=3;y<=26;y++) {
				double u=a/(10-.27*Math.max(0,9-y));
				double v=Math.max(0,y-14)/11.;
				double r=u*u+v*v;
				if (d==-3) {
					if (column>1 && column<=9 && r>.76 && r<1.39)
						c.put(x,y,z,r<.9?Blocks.POLISHED_TUFF:Blocks.POLISHED_DIORITE);
				} else if (r>.866 && r<1.142) c.put(x,y,z,enamel);
			}
			if (column>=8 && column<=10) {
				// A pair of splayed shoes grips the lower ends of the enamel.
				int top=column==8?2:column==9?3:5;
				c.box(x,1,z,x,top,z,d==-3?Blocks.TUFF_BRICKS:Blocks.POLISHED_TUFF);
				c.put(x,top+1,z,d==-5?Blocks.POLISHED_ANDESITE_SLAB:Blocks.POLISHED_ANDESITE);
				if (column==9 && d==-5) c.put(x,2,z,Blocks.CHISELED_STONE_BRICKS);
			}
		}
		if (column<13 || column>20 || d< -4 || d>0) return;
		int[] pattern=IVY[(hue+(offset<0?0:1))%IVY.length];
		int fall=pattern[column-13];
		if (fall==0) return;
		int depth=column==16?-4:column==15?-3:-1;
		if (d<depth) return;
		int bottom=Math.max(column<=16 ? 29 : 17,32-fall);
		for(int y=bottom;y<=32;y++) {
			// Keep the walk along the top and the relief below the eaves clear.
			if (d==0) {
				if (y<=30) c.put(x,y,z,Blocks.MOSSY_STONE_BRICKS);
			} else if (d==depth && y==bottom && fall>=6) c.put(x,y,z,Blocks.FLOWERING_AZALEA_LEAVES);
			else c.put(x,y,z,y<bottom+3?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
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
