package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Beneath the crucible house. The procession walks on the old council table. */
public final class BlackAssize {
	public static final BlockPos SEAL=new BlockPos(FurnaceReach.X,17,FurnaceReach.Z-59);

	private static final Block INK=Blocks.POLISHED_BLACKSTONE, ASH=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block STEP=Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, KEY=Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block RED=Blocks.RED_NETHER_BRICKS, BRICK=Blocks.NETHER_BRICKS, TILE=Blocks.DEEPSLATE_TILES;
	private static final Block VEIN=Blocks.POLISHED_BASALT, WHITE=Blocks.SMOOTH_QUARTZ, RIM=Blocks.POLISHED_ANDESITE;
	private static final Block LIP=Blocks.POLISHED_ANDESITE_STAIRS, BAND=Blocks.GILDED_BLACKSTONE;
	private static final Block BOLT=Blocks.CHISELED_COPPER.waxed().exposed(), ORE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT, EMBER=Blocks.SHROOMLIGHT;
	private static final Block AMBER=Blocks.STAINED_GLASS.orange(), HONEY=Blocks.STAINED_GLASS.yellow();
	private static final Block OAK=Blocks.DARK_OAK_PLANKS, LOG=Blocks.DARK_OAK_WOOD, CUT=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final int[] SIDES={-1,1};
	// Soffit above the nave and the two shorter, returning gallery vaults.
	private static final int[] VAULT={29,28,28,27,26,25,24,23,22,21,19,17,16,18,19,20,21,20,19,18,17};

	private BlackAssize() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-22,-66,22,-16)) return;
		var p=new KingdomLot(c,0,0,0);
		excavate(c);
		if (c.near(-19,-19,19,-16)) threshold(p);
		for (int z=-20;z>=-60;z-=8) if (c.near(-19,z-1,19,z+1)) rib(p,z);
		for (int s:SIDES) {
			if (!p.near(10*s,-65,22*s,-17)) continue;
			for (int z=-24;z>=-56;z-=8) {
				if (p.near(10*s,z-4,22*s,z+4)) bay(p.at(20*s,z,s<0?3:1));
			}
			gallery(p,s);
		}
		if (c.near(-8,-58,8,-20)) table(p);
		if (c.near(-8,-38,8,-34)) balance(p);
		if (c.near(-11,-66,11,-56)) throne(p);
	}

	private static void excavate(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-19);x<=Math.min(c.minX+15,19);x++) {
			int a=Math.abs(x), h=VAULT[a];
			c.box(x,1,-64,x,h-1,-18,Blocks.AIR);
			c.box(x,h,-64,x,Math.min(29,h+1),-18,a==0||a==16?TILE:a<=11?BRICK:ASH);
			c.box(x,1,-65,x,h,-65,a==6 || a==12?INK:BRICK);
			c.box(x,1,-17,x,h,-17,a==6 || a==12?INK:BRICK);
			for (int z=Math.max(c.minZ,-65);z<=Math.min(c.minZ+15,-17);z++) {
				boolean seam=a==4 || a==9 || a==18;
				boolean cross=Math.floorMod(z+20,8)==0;
				c.put(x,0,z,seam && cross?KEY:seam?VEIN:cross?INK:a<4?ASH:a<9?TILE:ASH);
				if ((a==0 || a==16) && !cross && (z&1)==0) c.put(x,h-1,z,Blocks.NETHER_BRICKS);
			}
		}
		for (int s:SIDES) {
			c.box(20*s,0,-65,21*s,17,-17,BRICK);
			c.box(20*s,0,-65,20*s,2,-17,ASH);
			c.box(20*s,16,-65,20*s,17,-17,INK);
			for (int z:new int[]{-64,-18}) {
				c.box(4*s,1,z,19*s,2,z,ASH);
				c.box(6*s,3,z,6*s,18,z,VEIN);
				c.box(12*s,3,z,12*s,14,z,VEIN);
			}
		}
	}

	private static void threshold(KingdomLot p) {
		p.box(-3,0,-17,3,0,-16,ASH);
		p.box(-3,1,-17,3,9,-16,Blocks.AIR);
		for (int x=-4;x<=4;x++) {
			int h=14-Math.abs(x);
			p.box(x,10,-17,x,h,-17,INK);
			p.put(x,h,-18,x==0?BOLT:RIM);
			p.put(x,h+1,-18,RED);
		}
		for (int s:SIDES) {
			p.box(4*s,1,-18,4*s,9,-18,INK);
			p.box(5*s,2,-18,5*s,11,-18,KEY);
			p.put(4*s,9,-18,RIM);
			for (int x:new int[]{8,14,17}) {
				p.box(x*s,5,-17,x*s,12,-17,RED);
				p.put(x*s,9,-17,EMBER);
				p.put(x*s,9,-18,Blocks.COPPER_GRATE.waxed().exposed());
			}
		}
	}

	private static void rib(KingdomLot p,int z) {
		for (int x=-19;x<=19;x++) {
			int a=Math.abs(x),h=VAULT[a]-2;
			p.box(x,h,z,x,h+1,z,a==0?BAND:INK);
			for (int s:SIDES) {
				p.put(x,h+1,z+s,a==0 || a==16?KEY:a==10?WHITE:ASH);
				if (a==4 || a==8 || a==14) p.put(x,h,z+s,VEIN);
			}
			if (a>0 && a!=12 && a!=16) {
				boolean west=(x<0)^(a>12 && a<16);
				p.corbel(x,h-1,z,STEP,west?WEST:EAST);
			}
		}
		for (int s:SIDES) {
			int x=s*12;
			p.box(x-1,1,z-1,x+1,14,z+1,ASH);
			p.box(x,1,z-1,x,14,z+1,VEIN);
			p.box(x-1,1,z,x+1,14,z,INK);
			p.box(10*s,1,z,10*s,2,z,ASH);
			p.stair(10*s,3,z,STEP,s>0?EAST:WEST);
			p.box(11*s,4,z,11*s,11,z,Blocks.QUARTZ_PILLAR);
			p.put(11*s,6,z,KEY);
			p.put(11*s,10,z,BAND);
			p.box(10*s,12,z,10*s,14,z,RIM);
			p.corbel(s*10,11,z,LIP,s>0?EAST:WEST);
			p.put(10*s,13,z,KEY);
			p.box(11*s,14,z-1,13*s,15,z+1,INK);
			p.put(11*s,14,z,WHITE);
			p.put(19*s,14,z,BAND);
			p.box(19*s,1,z,19*s,13,z,VEIN);
			p.put(19*s,7,z,KEY);
		}
	}

	// A bay is drawn facing the aisle, from behind the slit to the inner pier.
	private static void bay(KingdomLot p) {
		for (int u=-1;u<=1;u++) {
			int h=u==0?15:13;
			p.box(u,3,-2,u,h,-2,BRICK);
			p.box(u,3,-1,u,h,-1,LAMP);
			p.box(u,3,0,u,h,0,u==0?HONEY:AMBER);
			p.put(u,h,0,u==0?HONEY:Blocks.STAINED_GLASS.red());
			p.put(u,h+1,1,RIM);
			if (u!=0) p.put(u,h+2,1,RIM);
		}
		for (int s:SIDES) {
			p.box(s*2,2,1,s*2,13,1,RIM);
			p.box(s*3,4,1,s*3,12,1,INK);
			p.put(s*2,13,1,WHITE);
			p.corbel(s,13,1,LIP,s<0?WEST:EAST);
			p.stair(s*2,14,1,LIP,s<0?EAST:WEST);
			p.box(s*2,1,1,s*2,2,1,ASH);
		}
		p.box(-3,7,0,3,8,1,BRICK);
		p.box(-3,8,1,3,8,1,Blocks.CHISELED_NETHER_BRICKS);
		p.box(-1,2,1,1,2,1,RIM);
		for (int u=-3;u<=3;u++) {
			int h=14-Math.abs(u);
			p.box(u,h,8,u,16,8,ASH);
			p.put(u,h,9,u==0?KEY:INK);
			if (u!=0) p.corbel(u,h-1,9,STEP,u<0?WEST:EAST);
		}
	}

	private static void gallery(KingdomLot p,int s) {
		int inner=14*s,outer=18*s;
		p.box(12*s,7,-55,outer,7,-27,ASH);
		p.box(15*s,7,-55,17*s,7,-27,TILE);
		p.box(inner,7,-55,inner,7,-27,RED);
		for (int z=-55;z<=-27;z++) {
			int d=Math.floorMod(z+20,8);
			if (d<2 || d>6) continue;
			p.put(12*s,7,z,INK);
			if (d==4) {
				p.put(12*s,8,z,KEY);
				p.put(12*s,9,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
				p.put(12*s,6,z,LAMP);
				p.put(11*s,6,z,Blocks.COPPER_GRATE.waxed().exposed());
			} else p.at(12*s,z,1).across(0,8,0,Blocks.NETHER_BRICK_FENCE);
			if (d==2 || d==6) p.corbel(12*s,6,z,STEP,d==2?NORTH:SOUTH);
		}
		for (int h=1;h<=7;h++) for (int end:SIDES) {
			int z=end<0?-63+h:-19-h;
			p.box(inner,1,z,inner,h+1,z,ASH);
			p.box(outer,1,z,outer,h+1,z,ASH);
			p.put(inner,h+1,z,h==1||h==7?KEY:INK);
			if (h>1) p.box(15*s,1,z,17*s,h-1,z,BRICK);
			for (int x=15;x<=17;x++) p.stair(x*s,h,z,STEP,end<0?SOUTH:NORTH);
		}
		for (int z:new int[]{-56,-26}) {
			p.put(inner,9,z,Blocks.LANTERN);
			p.box(12*s,7,z,13*s,8,z,ASH);
		}
	}

	private static void table(KingdomLot p) {
		p.box(-2,1,-54,2,1,-22,OAK);
		for (int s:SIDES) {
			p.box(s*2,1,-54,s*2,1,-22,CUT);
			for (int z=-23;z>=-53;z--) {
				if (Math.floorMod(z+24,7)==0) continue;
				p.corbel(s*3,1,z,Blocks.DARK_OAK_STAIRS,s>0?WEST:EAST);
			}
			for (int z:new int[]{-22,-28,-35,-42,-49,-54}) {
				p.put(s*2,1,z,LOG);
				p.put(s*3,1,z,BOLT);
				p.put(s*4,-1,z,EMBER);
				p.put(s*4,0,z,Blocks.STAINED_GLASS.red());
			}
		}
		// The chairs still belong to particular places. One has been drawn
		// back from the table, another has lost its back and the last is vacant.
		int[] left={0,1,2,0,3},right={2,0,4,1,0};
		for (int i=0;i<5;i++) {
			int z=-24-i*7;
			p.box(-4,1,z,4,1,z,LOG);
			for (int s:SIDES) {
				p.put(s,1,z,BAND);
				p.put(s*4,1,z,CUT);
				if ((i+s)%3==0) p.put(s*4,2,z,Blocks.FLOWER_POT);
				int state=s<0?left[i]:right[i];
				if (state!=4) chair(p.at(s*(state==1?7:6),z,s<0?3:1),state);
			}
		}
		for (int x=-2;x<=2;x++) {
			Block b=x==0?Blocks.RED_NETHER_BRICK_STAIRS:Blocks.DARK_OAK_STAIRS;
			p.stair(x,1,-21,b,NORTH);
			p.stair(x,1,-55,b,SOUTH);
		}
		for (int z=-58;z<=-20;z++) {
			if (z==-21 || z==-55) continue;
			int h=z<=-56 || z==-20?0:1;
			Block red=switch (-z) {
				case 20,22,26,29,34,35,42,50,57 -> Blocks.NETHER_WART_BLOCK;
				case 23,27,32,33,40,46,49,53,56 -> Blocks.DYED_TERRACOTTA.red();
				default -> RED;
			};
			p.put(0,h,z,red);
		}
	}

	private static void chair(KingdomLot p,int wear) {
		p.stair(0,1,0,Blocks.DARK_OAK_STAIRS,NORTH);
		p.put(0,1,-1,LOG);
		if (wear==3) return;
		p.put(0,2,-1,wear==2?RED:CUT);
		p.put(0,3,-1,wear==2?BOLT:Blocks.DARK_OAK_SLAB);
		for (int s:SIDES) if (wear!=1 || s==1) {
			p.put(s,1,0,Blocks.DARK_OAK_SLAB);
			p.put(s,1,-1,Blocks.DARK_OAK_FENCE);
		}
	}

	// The balance hangs from the middle transverse rib. The two pans have
	// settled at different heights, leaving the sightline to the seal open.
	private static void balance(KingdomLot yard) {
		var p=yard.at(0,-36,0);
		p.box(0,20,0,0,26,0,Blocks.IRON_CHAIN);
		p.box(-1,18,0,1,20,0,INK);
		p.put(0,19,1,BOLT);
		p.put(0,19,-1,BOLT);
		for (int s:SIDES) {
			int y=19+s,bottom=y-7;
			p.box(s,19,0,s*3,19,0,ORE);
			p.box(s*3,y,0,s*7,y,0,ORE);
			p.put(s*7,y,0,BOLT);
			for (int a:new int[]{5,7}) p.box(a*s,bottom+1,0,a*s,y-1,0,Blocks.IRON_CHAIN);
			p.box(s*5,bottom,-1,s*7,bottom,1,INK);
			p.box(s*6,bottom,-1,s*6,bottom,1,LAMP);
			p.put(s*6,bottom+1,0,AMBER);
			p.put(6*s,bottom-1,0,BOLT);
		}
	}

	private static void throne(KingdomLot p) {
		for (int i=0;i<=2;i++) {
			int z=-59-i,w=4-i;
			p.box(-w,1,z-1,w,i+1,z,ASH);
			for (int x=-w;x<=w;x++) p.stair(x,i+1,z,STEP,NORTH);
			for (int s:SIDES) {
				p.put(s*w,i+1,z,BAND);
				p.put(s*w,i+1,z-1,INK);
			}
		}
		p.put(0,1,-59,KEY);
		p.box(-2,1,-63,2,3,-62,INK);
		p.stair(0,4,-62,Blocks.POLISHED_BLACKSTONE_STAIRS,NORTH);
		p.box(0,4,-63,0,8,-63,Blocks.NETHER_WART_BLOCK);
		p.put(0,9,-63,BOLT);
		for (int s:SIDES) {
			p.box(s,4,-62,s,4,-61,INK);
			p.put(s,5,-61,KEY);
			p.put(s,5,-62,Blocks.POLISHED_BLACKSTONE_SLAB);
			p.box(s,4,-63,s,8,-63,ASH);
			p.stair(s,9,-63,STEP,s<0?EAST:WEST);
			p.box(s*2,4,-63,s*2,6,-63,KEY);
			p.stair(s*2,7,-63,STEP,s<0?EAST:WEST);
			p.box(s*5,1,-62,s*5,4,-62,VEIN);
			p.put(s*5,5,-62,BAND);
			p.put(s*5,6,-62,EMBER);
			p.put(s*5,7,-62,Blocks.NETHER_BRICK_SLAB);
			p.box(s*6,1,-60,s*6,2,-60,INK);
			p.put(s*6,3,-60,Blocks.LANTERN);
		}
		// A fall of amber behind a single red chair back. Its brightest vein
		// steps from the upper left to the lower right inside the glass.
		for (int y=11;y<=16;y++) for (int x=-1;x<=1;x++) {
			boolean glow=x==1-(y-11)/2;
			p.put(x,y,-66,glow?LAMP:EMBER);
			p.put(x,y,-65,glow?HONEY:AMBER);
		}
		p.box(-2,10,-64,2,10,-64,RIM);
		p.put(0,18,-64,WHITE);
		for (int s:SIDES) {
			p.box(s*2,11,-64,s*2,16,-64,RIM);
			p.box(s*3,9,-64,s*3,15,-64,INK);
			p.box(s*2,17,-64,s,17,-64,RIM);
			p.corbel(s,17,-63,LIP,s<0?WEST:EAST);
			p.put(s*2,16,-63,WHITE);
			p.box(s*4,9,-64,s*4,17,-64,RED);
			p.box(s*5,11,-64,s*5,16,-64,RED);
			p.box(s*5,18,-64,s*5,19,-64,KEY);
			for (int u=0;u<=8;u++) {
				int y=24-u;
				p.box(u*s,y,-64,u*s,y+1,-64,INK);
				p.put(u*s,y,-63,u%4==0?BAND:ASH);
				if (u<6) p.put(u*s,y-1,-64,RED);
			}
			p.box(s*8,3,-64,s*8,15,-64,INK);
			p.box(s*9,4,-64,s*9,13,-64,VEIN);
			p.box(s*8,5,-63,s*8,13,-63,Blocks.QUARTZ_PILLAR);
			p.put(s*8,9,-63,KEY);
			p.box(s*10,4,-65,s*10,10,-65,LAMP);
			p.box(s*10,4,-64,s*10,10,-64,AMBER);
			p.put(s*10,7,-63,BRICK);
		}
	}
}
