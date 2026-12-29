package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A lantern dome suspended over an amber cell. The two copper combs outside feed the roof ribs. */
final class SunBattery {
	private SunBattery() {}
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block ROD=Blocks.LIGHTNING_ROD.waxed().unaffected();
	private static final Block SUN=Blocks.STAINED_GLASS.yellow();
	private static final Block MIEL=Blocks.STAINED_GLASS.orange();
	private static final int[] CROWN={27,27,26,26,25,25,24,23,22,20,18,16,15};

	static void paint(KingdomCanvas raw) {
		if(!raw.near(-25,-20,25,21)) return;
		var c=raw.finished();
		for(int x=c.minX;x<=c.minX+15;x++) for(int z=c.minZ;z<=c.minZ+15;z++) {
			int a=Math.abs(x), b=Math.abs(z), hi=Math.max(a,b), lo=Math.min(a,b);
			int r=Math.max(hi,(5*(a+b)+3)/7);
			if(r>17) continue;
			boolean rib=lo==0 || a==b;
			boolean gate=z>=9 && a<=3;
			Block tile= r==16 || r==11 || r==5 ? COPPER : r==15 || r==3 ? Blocks.CUT_SANDSTONE :
					r==4 && rib ? Blocks.GOLD_BLOCK : r<5 ? Blocks.IRON_BLOCK : Blocks.SMOOTH_SANDSTONE;
			c.put(x,0,z,tile);
			if(r==13 && !gate) {
				c.box(x,1,z,x,2,z,Blocks.CHISELED_SANDSTONE);
				c.put(x,3,z,COPPER);
			}
			if(r>12) continue;
			boolean pier=lo==4 || lo==6;
			int y=CROWN[r];
			if(r==12) {
				int rail=gate ? 12-a : 1;
				for(int h=rail;h<=15;h++) {
					boolean frame=pier || h==rail || h==2 || h>=13 || h==4 || h+Math.abs(lo-2)>12;
					Block wall=frame ? Blocks.SMOOTH_SANDSTONE : lo%3==2 ? MIEL : SUN;
					if(h==14 || h==3 || h==rail && gate) wall=COPPER;
					if(h==5 && !pier) wall=GRILLE;
					c.put(x,h,z,wall);
				}
			}
			if((r==11 || r==10) && pier) {
				c.box(x,1,z,x,15,z,Blocks.CUT_SANDSTONE);
				for(int ring:new int[]{2,12,15}) c.put(x,ring,z,Blocks.CHISELED_SANDSTONE);
			}
			if(r==11 && !pier && !gate) c.put(x,4,z,Blocks.OCHRE_FROGLIGHT);
			// Copper seams rise over a warm inner shell. Eight long lights break the curve.
			boolean seam=rib || r==3 || r==11;
			Block skin=seam ? COPPER : r<4 ? Blocks.GOLD_BLOCK : lo%3==1 ? SUN : GREEN;
			c.box(x,y-1,z,x,y,z,skin);
			if(seam) c.put(x,y+1,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			if(r==4 || r==9) c.put(x,y-2,z,Blocks.CHISELED_SANDSTONE);
			if(r==12) c.put(x,y+1,z,Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		for(int s:new int[]{-1,1}) {
			forecourt(c,s);
			for(int t:new int[]{-1,1}) {
				int x=10*s,z=8*t;
				c.box(x-1,1,z-1,x+1,16,z+1,Blocks.SMOOTH_SANDSTONE);
				c.box(x,3,z,x,16,z,COPPER);
				c.line(x,15,z,14*s,4,11*t,Blocks.CUT_SANDSTONE);
				c.line(x,16,z,14*s,5,11*t,Blocks.CHISELED_SANDSTONE);
				for(int n=0;n<5;n++) {
					int u=(10+n)*s,v=(8+n*3/4)*t;
					c.box(u,1,v,u,15-3*n,v,Blocks.SMOOTH_SANDSTONE);
				}
				pylon(c,14*s,11*t,14);
			}
			pylon(c,5*s,14,18);
			gate(c,s);
			pylon(c,21*s,-1,22);
			c.line(12*s,12,0,21*s,9,-1,COPPER);
			c.line(12*s,13,0,21*s,10,-1,GRILLE);
			c.line(12*s,16,0,21*s,20,-1,Blocks.GOLD_BLOCK);
			for(int x=16;x<=24;x+=2) {
				int h=12-Math.abs(x-20);
				c.box(s*x,1,4,s*x,h,4,COPPER);
				c.box(s*x,2,5,s*x,h-1,5,GRILLE);
				c.put(s*x,h+1,4,ROD);
			}
			// The consoles sit against the two piers. The centre aisle stays open.
			for(int z:new int[]{-6,6}) {
				c.box(6*s,1,z-1,8*s,1,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS);
				c.put(7*s,2,z,Blocks.COMPARATOR);
				c.put(7*s,2,z-1,Blocks.DAYLIGHT_DETECTOR);
				c.put(7*s,2,z+1,Blocks.REDSTONE_LAMP);
			}
		}
		cell(c);
		// Cut a small sun wheel into the arch, just above the south door.
		for(int x=-4;x<=4;x++) for(int y=-4;y<=4;y++) {
			int r=x*x+y*y;
			if(r>16 || r>=9 && x*y!=0 && Math.abs(x)!=Math.abs(y)) continue;
			c.put(x,15+y,13,r<=2 ? Blocks.OCHRE_FROGLIGHT : r<=6 ? Blocks.GOLD_BLOCK : COPPER);
		}
	}

	/** Beneath the conductors, the old cooling beds have been given over to cane and lilies. */
	private static void forecourt(KingdomCanvas c,int s) {
		if(!c.near(s<0?-25:3,6,s<0?-3:25,21)) return;
		for(int x=4;x<=24;x++) for(int z=7;z<=19;z++) {
			int r=Math.max(Math.max(8-x,x-20),Math.max(13-z,z-16));
			int corner=Math.max(0,x-17)+Math.max(0,14-z);
			if(x+z<22 || x<8 || x+z>36 || r>2 || corner>5) continue;
			if(r>=1 || x+z==22 || x+z==36 || corner==5) {
				c.put(x*s,0,z,r==2 ? Blocks.CUT_SANDSTONE:COPPER);
				if((x+z)%5==1) c.put(x*s,1,z,Blocks.SMOOTH_SANDSTONE_SLAB);
				continue;
			}
			c.put(x*s,-1,z,Blocks.PRISMARINE_BRICKS);
			if(z==16 && x>=10 && x<=12) {
				c.put(x*s,0,z,Blocks.SAND);
				c.box(x*s,1,z,x*s,x==11?3:2,z,Blocks.SUGAR_CANE);
			} else {
				c.put(x*s,0,z,Blocks.WATER);
				if(x==9 && z==15 || x==16 && z==14) c.put(x*s,1,z,Blocks.LILY_PAD);
			}
		}
	}

	private static void gate(KingdomCanvas c,int s) {
		for(int y=4;y<=14;y++) {
			c.put(5*s,y,15,y==8 || y==12 ? Blocks.OCHRE_FROGLIGHT : y>8?GRILLE:Blocks.CHISELED_SANDSTONE);
			for(int u:new int[]{4,6}) c.put(u*s,y,16,y==6 || y==13 ? COPPER:Blocks.CUT_SANDSTONE);
		}
		for(int x=3;x<=7;x++) c.stair(x*s,3,16,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.NORTH);
		c.put(s*5,7,16,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		for(int z=17;z<=21;z++) c.put(s*3,0,z,z==19?Blocks.OCHRE_FROGLIGHT:COPPER);
	}

	private static void pylon(KingdomCanvas c,int x,int z,int h) {
		if(!c.near(x-2,z-2,x+2,z+2)) return;
		for(int y=0;y<=h;y++) {
			int r=y<=2 || y==h-3 ? 2 : y>=h-1 ? 0 : 1;
			Block block=y<2 ? Blocks.SANDSTONE : y==2 || y==h-3 || y==h-1 ? COPPER :
					y==h-2 ? Blocks.OCHRE_FROGLIGHT : Blocks.SMOOTH_SANDSTONE;
			c.box(x-r,y,z-r,x+r,y,z+r,block);
		}
		c.box(x,4,z+1,x,h-5,z+1,Blocks.CUT_SANDSTONE);
		c.put(x,h+1,z,ROD);
	}

	private static void cell(KingdomCanvas c) {
		for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
			int r=x*x+z*z;
			if(r>12) continue;
			if(r<=2) c.box(x,1,z,x,24,z,Blocks.OCHRE_FROGLIGHT);
			else if(r<=5) c.box(x,1,z,x,24,z,(x*z==0) ? MIEL : SUN);
			for(int y:new int[]{1,3,10,17,23,24}) {
				c.put(x,y,z,r>6 ? GRILLE : Blocks.GOLD_BLOCK);
			}
			if(r==8) c.box(x,1,z,x,25,z,COPPER);
		}
		c.box(-1,28,-1,1,30,1,Blocks.OCHRE_FROGLIGHT);
		c.box(-2,31,-2,2,31,2,COPPER);
		c.box(-1,32,-1,1,33,1,Blocks.GOLD_BLOCK);
		c.box(0,34,0,0,36,0,COPPER);
		c.put(0,37,0,ROD);
	}
}
