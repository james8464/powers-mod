package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The garden side of the arcade. All work stops short of the portal and landing. */
final class FerryArches {
	private FerryArches() {}

	// Follow the real portal instead of putting a second, taller bow ten blocks
	// in front of it. The shoulders roll in, leaving a level six-wide threshold.
	private static final int[] SILL={0,0,0,1,2,3,5,7,10};
	private static final int[] CROWN={23,23,23,22,21,20,18,16,13};

	// Lower edges of the nested arches, moving towards the garden. A full
	// thickness of backing stone closes the diagonal joints over each shoulder.
	private static final int[] BAND={24,24,24,23,22,21,19,17,9,1,1,1};
	private static final int[] REVEAL={25,25,25,24,23,22,20,18,15,1,1,1};
	private static final int[] RIB={26,26,26,25,25,24,22,20,18,15,1,1};
	private static final int[] EDGE={27,27,27,27,26,25,24,23,21,18,15,1};
	private static final int[] RIDGE={27,27,27,27,27,26,25,24,23,21,19,16};
	private static final Block ASH=Blocks.POLISHED_ANDESITE, PEARL=Blocks.POLISHED_DIORITE;
	private static final Block GREY=Blocks.SMOOTH_STONE, SEAL=Blocks.CHISELED_STONE_BRICKS;

	static void masonry(KingdomCanvas c,int x,int z,int offset,int d,int hue,Block tint,Block glass) {
		int u=Math.abs(offset);
		int lo=switch (d) {
			case -2 -> EDGE[u];
			case -1 -> RIB[u];
			case 0 -> REVEAL[u];
			default -> BAND[u];
		};
		int hi=RIDGE[u];
		if (d>=3) hi-=d-2;
		if (lo>hi) return;
		Block course=switch (d) {
			case -2 -> u==0 || u==5 || u==9 ? SEAL : GREY;
			case -1 -> PEARL;
			case 0 -> ASH;
			case 1 -> u==8 ? tint : Blocks.STONE_BRICKS;
			default -> d==4 ? GREY : Blocks.STONE_BRICKS;
		};
		int upper=u>=9 ? Math.max(15,lo) : lo;
		if (upper<=hi) c.box(x,upper,z,x,hi,z,course);
		if (d==1 && u<8) c.box(x,lo,z,x,REVEAL[u],z,tint);
		if (d==1 && u==8) c.box(x,REVEAL[u],z,x,hi,z,Blocks.STONE_BRICKS);
		if (d>=0 && d<=2 && u<9 && lo<hi) c.put(x,hi,z,ASH);
		if (d==-2 && hi<27 && u<10) c.put(x,hi+1,z,Blocks.SMOOTH_STONE_SLAB);
		if (u>=9 && lo==1) pier(c,x,z,u,d,offset<0,hue);
		// The coloured point at the crown and the two lamps in the jambs
		// are set in real stone, so their light reaches the path at night.
		if (u==0) {
			if (d==-2) c.put(x,26,z,glass);
			if (d==-1) c.put(x,26,z,Math.abs(x)==Math.abs(z)?glass:Blocks.SEA_LANTERN);
			if (d==0) c.put(x,26,z,Blocks.SEA_LANTERN);
			if (d==-1) c.put(x,25,z,SEAL);
		}
	}

	private static void pier(KingdomCanvas c,int x,int z,int u,int d,boolean left,int hue) {
		boolean fluted=u==9 && d==0 || u==10 && d==-1 || u==11 && d==-2;
		int green=2+Math.floorMod(hue+(left?1:0)+d,3);
		c.put(x,1,z,Blocks.POLISHED_TUFF);
		for (int y=2;y<=14;y++) {
			Block rock;
			if (y<=green) rock=y==green ? Blocks.MOSSY_STONE_BRICKS : Blocks.TUFF_BRICKS;
			else if (y==5 || y==13) rock=ASH;
			else if (y==6 || y==12) rock=fluted ? SEAL : GREY;
			else if (y==14) rock=PEARL;
			else rock=fluted ? GREY : Blocks.STONE_BRICKS;
			c.put(x,y,z,rock);
		}
	}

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
				lamp(q.at(8*hand,-49,0),hand,front,glass[front]);
				lamp(hand<0?q.at(28,-40,0):q.at(40,-28,1),hand,corner,glass[corner]);
				jewel(q.at(10*hand,-40,0),hand,false,false,colour[front],glass[front]);
				jewel(hand<0?q.at(18,-37,0):q.at(37,-18,1),hand,true,i==1 && hand>0,colour[corner],glass[corner]);
			}
		}
	}

	// One garden lamp is cut into each fluted upright. Set out on a true
	// square grid to give an unbroken back to the vines, even at 45 degrees.
	private static final int[] FALL={4,2,3,6,4,5,3,2};
	private static void lamp(KingdomLot p,int side,int hue,Block glass) {
		if (!p.near(-1,-1,1,2)) return;
		p.put(0,1,0,Blocks.POLISHED_TUFF);
		p.box(0,2,0,0,4,0,Blocks.MOSSY_STONE_BRICKS);
		p.box(0,5,0,0,14,0,GREY);
		p.put(0,5,0,ASH);
		p.put(0,6,0,SEAL);
		p.put(0,12,0,SEAL);
		p.put(0,13,0,ASH);
		p.put(0,9,-1,Blocks.SEA_LANTERN);
		p.put(0,9,0,glass);
		p.stair(0,8,1,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
		p.corbel(0,10,1,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
		int drop=FALL[(hue+(side<0?0:3))%8];
		p.put(0,11,1,Blocks.AZALEA_LEAVES);
		p.put(side,11,1,drop==6 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
		p.put(side,12,1,Blocks.MOSS_CARPET);
		for (int y=11-drop;y<=10;y++) p.vine(side,y,1);
		if (drop>=4) {
			p.put(0,12,1,Blocks.OAK_LEAVES);
			p.vine(0,12,2);
			p.vine(0,11,2);
		}
	}

	private static void jewel(KingdomLot p,int hand,boolean diagonal,boolean keeper,Block colour,Block glass) {
		if (!keeper && p.near(-10,-7,10,-1)) bough(p,hand,diagonal);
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
			p.put(sign,10,sign,glass);
			p.put(-sign,10,sign,glass);
		}
		// One Green jewel hangs directly from the Ferryman's diorite sash
		// at (18,15,38). Keep the wooden bracket out of the statue's hand.
		if (keeper) p.put(0,11,-1,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(0,12,-1,0,14,-1,Blocks.IRON_CHAIN);
	}

	// The hook sits one block behind the point, leaving daylight around
	// both tips. The corner jewels reach back sideways to the arch.
	private static void bough(KingdomLot p,int hand,boolean diagonal) {
		int inward=-hand;
		Block wood=Blocks.DARK_OAK_WOOD;
		if (diagonal) {
			p.box(0,15,-1,3*inward,15,-1,wood);
			p.box(3*inward,15,-2,6*inward,15,-2,wood);
			p.box(6*inward,15,-3,9*inward,15,-3,wood);
			p.box(8*inward,14,-3,9*inward,14,-3,wood);
			p.put(7*inward,16,-3,Blocks.AZALEA_LEAVES);
			p.put(8*inward,15,-2,Blocks.OAK_LEAVES);
			p.put(8*inward,14,-2,Blocks.OAK_LEAVES);
			p.vine(8*inward,14,-1);
		} else {
			p.box(0,15,-6,0,15,-1,wood);
			p.box(0,15,-7,inward,15,-7,wood);
			p.corbel(0,14,-5,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(hand,15,-5,Blocks.OAK_LEAVES);
			p.put(hand,15,-6,Blocks.AZALEA_LEAVES);
			p.put(0,16,-5,Blocks.AZALEA_LEAVES);
		}
		p.put(0,15,-1,Blocks.CUT_COPPER.waxed().weathered());
	}
}
