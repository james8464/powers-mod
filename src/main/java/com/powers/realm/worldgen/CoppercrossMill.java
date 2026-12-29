package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.NorthPass.course;
import static com.powers.realm.worldgen.NorthPass.radius;

/** A stage mill with reefed cloth, a stone floor and two open loading doors. */
final class CoppercrossMill {
	private static final Block OAK=Blocks.DARK_OAK_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block TOW=Blocks.WOOL.white();
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.orange();
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block MINT=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block IVORY=Blocks.SMOOTH_SANDSTONE;
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private CoppercrossMill() {}

	static void build(KingdomLot p) {
		if (p.near(-14,-15,14,13)) {
			masonry(p.c);
			for (int turn=0;turn<4;turn++) facade(p.at(0,0,turn),turn);
			loading(p.at(0,0,2));
			cap(p);
			furnish(p);
			NorthPass.flights(p.at(-6,1,0),3,BEAM,Blocks.SPRUCE_STAIRS);
		}
		if (p.near(-24,10,24,16)) sails(p);
	}

	private static void masonry(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-12);x<=Math.min(c.minX+15,12);x++)
			for (int z=Math.max(c.minZ,-12);z<=Math.min(c.minZ+15,12);z++) {
				int d=radius(x,z);
				if (d>12) continue;
				if (d<=10) {
					c.put(x,0,z,d>=8?Blocks.CUT_SANDSTONE:Blocks.SPRUCE_PLANKS);
					c.put(x,1,z,Blocks.AIR);
				}
				if (d<7 || d>10) continue;
				boolean corner=Math.abs(x)>=4 && Math.abs(z)>=4;
				for (int y=1;y<31;y++) {
					int r=y<=7?10:y<=15?9:y<=24?8:7;
					if (d!=r) continue;
					int stain=(int)Math.round(RealmLandscape.noise(x+z,y,4)*1.8);
					Block b=y+stain<3?Blocks.CUT_RED_SANDSTONE:y+stain<7?Blocks.SANDSTONE:
							y+stain<14?Blocks.CUT_SANDSTONE:y+stain<22?IVORY:Blocks.CALCITE;
					if (y>=25) b=corner?BEAM:Blocks.SPRUCE_PLANKS;
					c.put(x,y,z,b);
				}
			}
		for (int n=1;n<=3;n++) {
			int r=11-n;
			course(c,8*n-1,r-1,r,OAK);
			course(c,8*n,0,r,Blocks.SPRUCE_PLANKS);
			course(c,8*n,r,r,BEAM);
		}
		course(c,1,10,10,Blocks.CUT_SANDSTONE);
		course(c,16,9,12,Blocks.SPRUCE_PLANKS);
		course(c,15,12,12,OAK);
		course(c,17,12,12,Blocks.SPRUCE_FENCE);
		for (int x:CrownLandmarks.SIDES) for (int z:CrownLandmarks.SIDES) {
			for (int n=0;n<=4;n++) {
				c.put(x*(6+n),12+n,z*7,BEAM);
				c.put(x*7,12+n,z*(6+n),BEAM);
			}
			c.box(x*9,16,z*9,x*9,18,z*9,OAK);
			c.put(x*9,19,z*9,Blocks.LANTERN);
		}
	}

	private static void facade(KingdomLot f,int turn) {
		if (!f.near(-6,6,6,13)) return;
		for (int s:CrownLandmarks.SIDES) {
			f.box(s*5,1,11,s*5,2,11,Blocks.RED_SANDSTONE);
			f.box(s*5,3,11,s*5,6,11,BEAM);
			f.box(s*4,6,10,s*4,14,10,BEAM);
			f.box(s*4,17,9,s*4,23,9,BEAM);
			f.box(s*4,12,10,s*4,15,10,OAK);
			f.box(s*4,13,11,s*4,15,11,BEAM);
			f.box(s*4,14,12,s*4,15,12,BEAM);
			f.box(s*4,16,12,s*4,18,12,OAK);
			f.put(s*4,19,12,Blocks.SPRUCE_SLAB);
			f.put(s*4,7,10,BRONZE);
			f.put(s*4,23,9,COPPER);
			for (int n=0;n<3;n++) {
				int r=10-n, y=n*8;
				f.box(s*3,y+1,r,s*3,y+6,r,BEAM);
				f.put(s*3,y+5,r+1,n==1?LAMP:OCHRE);
				f.corbel(s*3,y+6,r+1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			}
		}
		for (int n=0;n<3;n++) {
			int y=n*8,r=10-n;
			boolean entry=n==0 && turn==0 || n==2 && (turn==0 || turn==2);
			f.box(-2,y+1,r,2,y+6,r,n==1?IVORY:Blocks.CUT_SANDSTONE);
			f.box(-1,y+2,r,1,y+5,r,entry?Blocks.AIR:Blocks.STAINED_GLASS.orange());
			if (entry) f.box(-1,y+1,r,1,y+1,r,Blocks.AIR);
			else {
				f.box(0,y+2,r,0,y+5,r,BEAM);
				f.box(-1,y+4,r,1,y+4,r,Blocks.STAINED_GLASS.yellow());
				f.box(-2,y+1,r+1,2,y+1,r+1,Blocks.SPRUCE_SLAB);
				for(int s:CrownLandmarks.SIDES) for(int h=2;h<=4;h++)
					f.shutter(2*s,y+h,r+1,Blocks.ACACIA_TRAPDOOR);
			}
			f.box(-2,y+6,r+1,2,y+6,r+1,OAK);
			f.put(0,y+6,r+1,Blocks.HONEYCOMB_BLOCK);
			for(int s:CrownLandmarks.SIDES) f.corbel(s,y+5,r+1,Blocks.SANDSTONE_STAIRS,s<0?Direction.WEST:Direction.EAST);
		}
		if (turn==0) {
			f.box(-2,0,10,2,0,13,Blocks.CUT_SANDSTONE);
			f.box(-2,1,11,2,1,13,Blocks.AIR);
			for(int s:CrownLandmarks.SIDES) {
				f.box(s*2,1,11,s*2,5,11,BEAM);
				f.box(s*2,5,11,s*2,5,13,BEAM);
				f.hanging(s*2,4,12);
			}
			f.box(-3,6,11,3,6,13,COPPER);
			f.box(-2,7,11,2,7,11,BRONZE);
		}
		if (turn==1 || turn==3) {
			f.box(-2,26,7,2,29,7,OAK);
			f.box(-1,27,7,1,28,7,Blocks.STAINED_GLASS.yellow());
			f.box(0,27,7,0,28,7,BEAM);
		}
	}

	private static void loading(KingdomLot p) {
		// North hoist lowers sacks to the back landing. Keep the main balcony clear.
		p.box(-2,17,12,2,17,12,Blocks.AIR);
		p.box(-2,16,12,2,16,14,Blocks.SPRUCE_PLANKS);
		p.box(-2,17,12,-2,17,14,Blocks.SPRUCE_FENCE);
		p.box(2,17,12,2,17,14,Blocks.SPRUCE_FENCE);
		p.box(-2,17,14,2,17,14,Blocks.OAK_FENCE);
		p.box(0,22,9,0,22,15,OAK);
		p.box(0,19,15,0,21,15,Blocks.IRON_CHAIN);
		p.put(0,18,15,Blocks.BARREL);
		p.put(0,23,15,BRONZE);
		for (int n=0;n<4;n++) p.put(0,19+n,9+n,BEAM);
		p.box(-1,1,11,2,1,13,Blocks.HAY_BLOCK);
		p.box(-1,2,12,1,2,13,Blocks.HAY_BLOCK);
	}

	private static void cap(KingdomLot p) {
		int[] widths={8,9,9,8,7,5,4,3,2};
		for(int i=0;i<widths.length;i++) {
			int r=widths[i];
			course(p.c,30+i,r-2,r,i==0?OAK:i<3?BRONZE:i<6?COPPER:MINT);
			if (i>0) for(int s:CrownLandmarks.SIDES) {
				p.put(r*s,30+i,0,BEAM);
				p.put(0,30+i,r*s,BEAM);
			}
		}
		p.box(-1,38,-1,1,39,1,OAK);
		p.put(0,40,0,LAMP);
		p.box(0,41,0,0,44,0,Blocks.DARK_OAK_FENCE);
		p.put(0,45,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
		p.box(1,42,0,4,43,0,Blocks.WOOL.orange());
		p.put(2,42,0,Blocks.WOOL.yellow());
		p.put(5,43,0,TOW);
	}

	private static void furnish(KingdomLot p) {
		p.box(0,2,0,0,31,0,OAK);
		for(int n=0;n<4;n++) {
			int y=n*8;
			for (int s:CrownLandmarks.SIDES) {
				p.box(4*s,y+1,3,4*s,y+6,3,BEAM);
				p.put(4*s,y+4,3,LAMP);
				p.box(4*s,y+6,3,4*s,y+7,4,BEAM);
			}
			p.box(-6,y+7,3,6,y+7,3,BEAM);
		}
		p.box(-2,1,5,2,1,7,Blocks.AIR);
		p.box(-3,0,5,3,0,7,Blocks.OAK_PLANKS);
		p.box(3,1,-4,5,1,-1,Blocks.HAY_BLOCK);
		p.box(4,2,-3,5,2,-2,Blocks.HAY_BLOCK);
		p.workstation(5,1,3,Blocks.GRINDSTONE);
		p.put(5,1,4,Blocks.CRAFTING_TABLE);
		p.box(-4,1,6,-2,1,6,Blocks.BARREL);
		p.put(-4,2,6,Blocks.LANTERN);
		// Millstones, feed chute, gear ring and the driving axle.
		p.box(-1,1,-1,1,1,1,Blocks.POLISHED_ANDESITE);
		p.put(0,2,0,Blocks.CHISELED_STONE_BRICKS);
		p.box(1,4,0,2,7,0,Blocks.SPRUCE_PLANKS);
		// Two stone drums sit on the stone bed, belted to the shaft. The
		// sloping grain chute terminates at a working east-facing grindstone.
		for (int s:CrownLandmarks.SIDES) {
			p.put(0,2,s,Blocks.STONE_BRICK_SLAB);
			p.put(s,1,1,Blocks.CHISELED_STONE_BRICKS);
			p.put(s,1,2,Blocks.POLISHED_ANDESITE_SLAB);
			p.box(-1,6,s,2,6,s,BEAM);
			p.put(-1,6,s,BRONZE);
			p.put(2,6,s,BRONZE);
			p.box(4*s,7,4,4*s,7,7,BEAM);
			p.box(4*s,6,6,4*s,6,7,BEAM);
			p.hanging(4*s,5,6);
		}
		p.put(-1,2,0,Blocks.POLISHED_ANDESITE);
		p.put(1,2,0,Blocks.POLISHED_ANDESITE);
		p.put(0,3,0,BRONZE);
		p.put(0,5,0,Blocks.CUT_COPPER.waxed().unaffected());
		p.stair(1,3,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.put(2,3,0,BEAM);
		p.put(2,1,0,Blocks.BARREL);
		p.at(2,0,3).workstation(0,2,0,Blocks.GRINDSTONE);
		p.box(2,1,2,2,1,3,Blocks.BARREL);
		p.put(2,2,3,Blocks.FLOWER_POT);
		p.box(-3,0,8,3,0,8,OAK);
		p.box(1,9,-1,3,9,1,Blocks.OAK_PLANKS);
		p.put(2,9,0,Blocks.COMPOSTER);
		p.put(2,10,0,Blocks.HAY_BLOCK);
		p.box(4,9,-3,5,10,-2,Blocks.BARREL);
		p.box(3,17,4,4,17,5,Blocks.HAY_BLOCK);
		p.put(4,18,4,Blocks.LANTERN);
		course(p.c,27,1,4,BEAM);
		course(p.c,28,3,4,BRONZE);
		for (int s:CrownLandmarks.SIDES) for (int i=-2;i<=2;i+=2) {
			p.put(i,27,s*5,Blocks.OAK_PLANKS);
			p.put(s*5,27,i,Blocks.OAK_PLANKS);
		}
		p.box(-1,29,0,1,31,10,OAK);
		p.box(-1,29,8,1,31,8,BRONZE);
	}

	private static void sails(KingdomLot p) {
		// Each blade has a three-dimensional spar, a trailing hem, two battens
		// and a second fold of canvas. The lower hem clears the balcony rail.
		for (int i=0;i<4;i++) {
			for(int r=2;r<=22;r++) {
				int lead=(r*2+1)/5;
				int cloth=r<7?0:r<10?3:r<19?5:r<22?4:2;
				for (int k=-1;k<=cloth;k++) {
					int x=lead-k,y=r;
					for (int t=0;t<i;t++) { int temp=x; x=-y; y=temp; }
					if (k<=0) {
						p.box(x,30+y,13,x,30+y,14,r==6||r==20?BRONZE:BEAM);
					} else {
						Block clothBlock=r==18||r==19?Blocks.WOOL.orange():
								k==cloth?Blocks.WOOL.lightGray():TOW;
						p.put(x,30+y,14,clothBlock);
						if (r==8 || r==16 || r==21) p.put(x,30+y,13,Blocks.OAK_PLANKS);
						else if (k==2 && r>10 && r<17) p.put(x,30+y,15,TOW);
					}
				}
			}
		}
		p.box(-1,29,10,1,31,15,OAK);
		for(int a=-2;a<=2;a++) for(int b=-2;b<=2;b++)
			if(a*a+b*b<=5) p.put(a,30+b,15,BRONZE);
		p.put(0,30,16,LAMP);
		for (int s:CrownLandmarks.SIDES) {
			p.put(s,30,16,COPPER);
			p.put(0,30+s,16,COPPER);
		}
	}
}
