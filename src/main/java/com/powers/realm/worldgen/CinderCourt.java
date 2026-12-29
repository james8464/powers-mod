package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Beneath Sunspire the dry court gives way to the old flood cistern.
 * Two staircases ascend to the crossing. Two more lead out of the water. */
final class CinderCourt {
	static final int[] SIDES={-1,1};
	static final Block ASH=Blocks.DEEPSLATE_BRICKS,INK=Blocks.POLISHED_BLACKSTONE_BRICKS;
	static final Block CHAR=Blocks.DEEPSLATE_TILES,STONE=Blocks.POLISHED_DEEPSLATE;
	static final Block PALE=Blocks.POLISHED_ANDESITE,LIGHT=Blocks.OCHRE_FROGLIGHT;
	static final Block LIP=Blocks.SMOOTH_STONE_SLAB,STEP=Blocks.DEEPSLATE_BRICK_STAIRS;
	static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected(),GOLD=Blocks.GOLD_BLOCK;
	static final Block GLASS=Blocks.STAINED_GLASS.orange(),GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private CinderCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-61,-81,61,54)) return;
		for (int x=Math.max(c.minX,-61);x<=Math.min(c.minX+15,61);x++)
			for (int z=Math.max(c.minZ,-81);z<=Math.min(c.minZ+15,49);z++) shell(c,x,z);
		if (c.near(-39,13,39,54)) reception(c);
		if (c.near(-39,-40,39,17)) retainingWalls(c);
		if (c.near(-5,-32,5,12)) span(c);
		for (int s:SIDES) {
			if (c.near(s<0?-25:15,-36,s<0?-15:25,12)) escape(c,s);
			CinderArcade.paint(c,s);
		}
		CinderApse.paint(c);
	}

	// Former sluices. Cut back into the earth instead of projecting into the
	// fall path. The lamps in the lower recesses point out the waterline.
	private static void retainingWalls(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-39);x<=Math.min(c.minX+15,39);x++) {
			int u=Math.abs(x), axis=u<6 ? 0 : u<15 ? 10 : u<26 ? 20 : 32;
			int r=Math.abs(u-axis);
			int deep=-96+Math.max(0,u-25)*2;
			if (c.near(x,-40,x,-33)) {
				int z=u<=14 ? -33 : -37;
				sluice(c,x,z,-1,deep,-41,r);
				if (u==14) c.box(x,deep,-36,x,-41,-34,INK);
			}
			if (c.near(x,13,x,17)) sluice(c,x,13,1,deep,-56,r);
		}
	}

	private static void sluice(KingdomCanvas c,int x,int z,int d,int base,int top,int r) {
		int arch=top-4-r*(r+2)/3;
		c.box(x,base,z,x,top,z,r>=4 ? INK : ASH);
		c.box(x,top-2,z,x,top,z,CHAR);
		c.put(x,top-1,z,STONE);
		if (r>=4) {
			for (int h=base+5;h<top-4;h+=13) {
				c.put(x,h,z,STONE);
				c.put(x,h+1,z,Blocks.CHISELED_DEEPSLATE);
			}
			return;
		}
		int depth=r>=3 ? 1 : r==2 ? 2 : 3;
		c.box(x,base+1,z,x,arch,z+(depth-1)*d,Blocks.AIR);
		c.box(x,base+1,z+depth*d,x,arch,z+depth*d,CHAR);
		c.put(x,arch+1,z,r==0 ? BRASS : PALE);
		c.put(x,arch+2,z,STONE);
		if (r==0) {
			c.box(x,base+3,z+3*d,x,arch-2,z+3*d,INK);
			for (int y=arch-2;y>=base+2;y-=12) {
				c.box(x,y-1,z+3*d,x,y,z+3*d,LIGHT);
				c.box(x,y-1,z+2*d,x,y,z+2*d,GRATE);
			}
		} else if (r==2) c.box(x,base+2,z+2*d,x,arch-1,z+2*d,INK);
		for (int y=arch-7;y>=base+2;y-=12) c.put(x,y,z+depth*d,STONE);
	}

	static int roof(int u) {
		return -6-u*(u+24)/166;
	}

	// The atlas stops at -29. Sink a continuous, two-course bedrock lining
	// beneath the excavation before opening the old datum into the vault.
	private static void shell(KingdomCanvas c,int x,int z) {
		int u=Math.abs(x);
		int slope=Math.max(0,Math.max(u-17,Math.max(z-14,-z-40)));
		int base=-114+slope;
		if (u>=60 || z<=-80 || z>=48) {
			c.box(x,base-1,z,x,-29,z,Blocks.BEDROCK);
			return;
		}
		c.box(x,base-1,z,x,base,z,Blocks.BEDROCK);
		if (u>=57 || z<=-78 || z>=46) {
			c.box(x,base+1,z,x,-5,z,ASH);
			return;
		}
		int ceiling=roof(u);
		if (ceiling>-29) c.box(x,-29,z,x,ceiling-1,z,Blocks.AIR);
		c.box(x,ceiling,z,x,Math.max(-28,ceiling+1),z,CHAR);
		if (u==0 || u==14 || u==33 || u==48) c.put(x,ceiling,z,u==0 ? BRASS : STONE);
		boolean pool=u<=15 && z>=-32 && z<=12;
		int floor;
		if (pool) floor=-104+(int)Math.round(2*noise(x,z,6));
		else if (u>=40 || z<=-37 || z<=-33 && u<=14) floor=z<=-54 ? -28 : -40;
		else if (z>=13) floor=-55;
		else if (u<=25) floor=-96;
		else floor=-96+(u-25)*2+(int)Math.round(5*noise(x,z,9));
		c.box(x,base+1,z,x,floor-1,z,Blocks.DEEPSLATE);
		c.put(x,floor,z,pool ? Blocks.BLACKSTONE : u>25 && floor<-55 ? Blocks.COBBLED_DEEPSLATE : STONE);
		if (pool) c.box(x,floor+1,z,x,-96,z,Blocks.WATER);
	}

	private static void reception(KingdomCanvas c) {
		// Leave a five-wide opening through the south retaining wall.
		c.box(-5,-58,50,5,-43,54,Blocks.BEDROCK);
		c.box(-4,-56,46,4,-45,54,ASH);
		c.box(-4,-56,53,4,-45,54,Blocks.TUFF_BRICKS);
		c.box(-3,-54,46,3,-46,54,Blocks.AIR);
		for (int z=36;z<=54;z++) {
			c.box(-2,-55,z,2,-55,z,z%5==0 ? INK : PALE);
			c.put(0,-55,z,z>=46 ? GOLD : z%5==0 ? BRASS : STONE);
			if (z<=45) {
				for (int s:SIDES) {
					c.box(3*s,-55,z,17*s,-55,z,CHAR);
					c.put(17*s,-55,z,PALE);
					if (z==39 || z==43) c.box(4*s,-55,z,16*s,-55,z,PALE);
					if (z==41) c.box(3*s,-55,z,16*s,-55,z,BRASS);
				}
			} else if (z%3==1) {
				c.put(0,-44,z,LIGHT);
				c.box(-3,-45,z,3,-45,z,BRASS);
				c.put(0,-45,z,GRATE);
			}
		}
		// A split sun breaks across the two wings of the sealed door.
		c.box(-7,-54,19,7,-40,34,ASH);
		for (int i=-7;i<=7;i++) for (int j=-7;j<=7;j++) {
			int r=i*i+j*j;
			boolean spoke=i==0 || j==0 || Math.abs(i)==Math.abs(j);
			Block stone=r>47 ? INK : r>=36 ? BRASS : spoke ? GOLD : r<11 ? GLASS : CHAR;
			c.put(i,j-47,35,stone);
			if (r<11 || r>=36 && r<=47 && spoke) c.put(i,j-47,34,LIGHT);
			if (r<=47 && i==0) c.put(i,j-47,35,j%4==0 ? LIGHT : GRATE);
		}
		for (int s:SIDES) {
			for (int i=0;i<15;i++) {
				int y=-54+i,z=35-i;
				c.box(8*s,-55,z,15*s,y-1,z,ASH);
				for (int u=9;u<=13;u++) c.stair(u*s,y,z,u==11 ? Blocks.POLISHED_ANDESITE_STAIRS : STEP,Direction.NORTH);
				for (int u:new int[]{8,14}) lampRail(c,u*s,y,z,i);
			}
			for (int x=19;x<=37;x+=9) {
				c.box(s*(x-1),-54,37,s*(x+1),roof(x),39,ASH);
				c.box(s*(x-2),-54,36,s*(x+2),-52,40,INK);
				c.box(s*x,-50,40,s*x,-27,40,BRASS);
				c.box(s*x,-51,41,s*x,-49,41,LIGHT);
				c.put(s*x,-48,41,LIP);
			}
		}
		// The transom also joins both public galleries, which end short of the throne.
		c.box(-39,-43,13,39,-41,20,INK);
		c.box(-39,-40,13,39,-40,20,ASH);
		c.box(-39,-40,16,39,-40,17,PALE);
		c.box(-2,-40,13,2,-40,20,STONE);
		for (int s:SIDES) {
			c.box(2*s,-40,13,2*s,-40,20,BRASS);
			c.box(2*s,-40,13,26*s,-40,13,PALE);
			for (int x=3;x<=25;x+=5) c.put(x*s,-39,13,LIP);
		}
		c.box(-15,-54,13,15,-44,20,ASH);
		undercroft(c);
		// Above the entrance, a sunken screen of amber double lancets.
		for (int x=-36;x<=36;x++) {
			if (!c.near(x,43,x,46)) continue;
			int a=Math.abs(x),q=Math.abs(a-12*((a+6)/12));
			int peak=roof(a)-3-q*(q+1)/3;
			int sill=a<7 ? -41 : -49;
			c.box(x,sill,45,x,peak,45,q>=5 ? INK : CHAR);
			c.box(x,peak,44,x,peak+2,44,STONE);
			c.put(x,peak,44,q==0 ? BRASS : PALE);
			if (q==2) {
				c.box(x,sill+2,45,x,peak-3,45,LIGHT);
				c.box(x,sill+2,44,x,peak-3,44,GLASS);
				for (int y=sill+3;y<peak-3;y+=5) c.put(x,y,43,GRATE);
			}
			if (q==5) c.box(x,sill-1,44,x,peak-1,44,STONE);
			if (q==0) {
				c.box(x,sill,44,x,peak-1,44,INK);
				c.put(x,sill+2,44,Blocks.CHISELED_DEEPSLATE);
				c.put(x,sill+3,44,BRASS);
				c.put(x,sill+4,44,Blocks.CHISELED_DEEPSLATE);
			}
			if (q==6) c.box(x,sill-1,43,x,peak+1,45,INK);
			for (int band=sill;band<peak-3;band+=9) c.put(x,band,44,q==6 ? BRASS : STONE);
		}
	}

	private static void undercroft(KingdomCanvas c) {
		if (!c.near(-39,13,39,20)) return;
		for (int s:SIDES) {
			for (int u=0;u<=15;u++) {
				int x=u*s,r=Math.min(u,Math.abs(u-10));
				int arch=-44-r*(r+2)/3;
				c.box(x,-54,13,x,-42,13,r>=4 ? INK : ASH);
				if (r<4) {
					c.box(x,-53,13,x,arch,14,Blocks.AIR);
					c.box(x,-53,15,x,arch,15,r<2 ? INK : CHAR);
					c.put(x,arch+1,13,r==0 ? BRASS : PALE);
					if (r==0) {
						c.box(x,-52,15,x,arch-2,15,LIGHT);
						c.box(x,-52,14,x,arch-2,14,GRATE);
					}
				}
			}
			// The outer galleries rest on three open arches rather than a solid wall.
			for (int a=16;a<=39;a++) {
				int x=s*a,d=Math.abs((a-16)%8-4);
				int top=d==4 ? -54 : -45-d*(d+1)/2;
				c.box(x,top,13,x,-43,19,ASH);
				c.box(x,top,13,x,-43,13,INK);
				c.put(x,top,13,d==0 ? BRASS : PALE);
				if (d==4) {
					c.box(x,-52,13,x,-49,13,LIGHT);
					c.put(x,-48,13,BRASS);
				}
			}
		}
	}

	static void lampRail(KingdomCanvas c,int x,int y,int z,int i) {
		c.box(x,y-1,z,x,y,z,PALE);
		if (i%4!=0) {
			c.put(x,y+1,z,LIP);
			return;
		}
		c.put(x,y+1,z,Blocks.CHISELED_DEEPSLATE);
		c.put(x,y+2,z,LIGHT);
		c.put(x,y+3,z,Blocks.DEEPSLATE_TILE_SLAB);
	}

	private static void span(KingdomCanvas c) {
		// The long edge is deliberately bare. All lighting is below the tread.
		c.box(-1,-41,-32,1,-41,12,CHAR);
		c.box(-1,-40,-32,1,-40,12,PALE);
		c.box(0,-40,-32,0,-40,12,STONE);
		for (int z=-31;z<=11;z+=7) {
			c.box(-1,-43,z,1,-42,z,INK);
			c.box(-2,-42,z,2,-42,z,BRASS);
			c.put(0,-44,z,LIGHT);
			for (int s:SIDES) {
				c.put(2*s,-41,z,LIGHT);
				c.put(s,-43,z,Blocks.CHISELED_DEEPSLATE);
				c.put(s,-40,z,BRASS);
			}
		}
		c.box(-1,-40,-11,1,-40,-9,BRASS);
		c.put(0,-40,-10,Blocks.LODESTONE);
	}

	private static void escape(KingdomCanvas c,int s) {
		// The lit white line is flush with the water, including the first turn.
		c.box(16*s,-96,-32,17*s,-96,12,PALE);
		c.box(17*s,-96,9,21*s,-96,11,PALE);
		for (int z=-28;z<=12;z+=8) c.put(16*s,-96,z,LIGHT);
		c.box(17*s,-56,-36,25*s,-54,-33,ASH);
		c.box(21*s,-42,-18,29*s,-40,-16,ASH);
		for (int i=0;i<42;i++) {
			int z=8-i,y=-95+i;
			c.box(18*s,y-2,z,20*s,y-1,z,ASH);
			for (int a=18;a<=20;a++) c.stair(a*s,y,z,STEP,Direction.NORTH);
			if (i%6==1) c.put(17*s,y,z,LIGHT);
		}
		for (int i=0;i<14;i++) {
			int z=-32+i,y=-53+i;
			c.box(22*s,y-2,z,24*s,y-1,z,ASH);
			for (int a=22;a<=24;a++) c.stair(a*s,y,z,STEP,Direction.SOUTH);
			if (i%5==1) c.put(25*s,y,z,LIGHT);
		}
	}
}
