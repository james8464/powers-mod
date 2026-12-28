package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.BONE_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** A raised falcon on the north gate. Each primary has a different elevation, rake and fold. */
final class Sunbird {
	private static final Block WHITE = SMOOTH_QUARTZ, GOLD = GOLD_BLOCK, GLOW = OCHRE_FROGLIGHT;
	private static final Block BRONZE = CUT_COPPER.waxed().exposed();
	private static final Block INK = DARK_PRISMARINE;
	private static final Block BLUE = STAINED_GLASS.lightBlue();
	private static final int[] SIDES = {-1,1};
	private final KingdomCanvas c;

	Sunbird(KingdomCanvas c) { this.c = c; }

	void build() {
		if (!c.near(-130,-45,130,40)) return;
		for (int side : SIDES) {
			perch(side);
			censer(side);
			wing(side);
		}
		if (c.near(-24,-24,24,34)) falcon();
	}

	/** Stepped archivolts spring from the existing fourth pair of columns. */
	private void perch(int s) {
		if (!c.near(-30,-9,30,10)) return;
		for (int a=0;a<=26;a++) {
			int x = a*s;
			int vault = 48 - (int) Math.round(26*(1-Math.sqrt(Math.max(0,1-a*a/441.0))));
			for (int d=0;d<=7;d++) {
				int start = vault + d;
				for (int t : SIDES) {
					int z=t*d;
					c.box(x,start,z,x,64,z, d<4 ? QUARTZ_BRICKS : d<6 ? WHITE : CUT_SANDSTONE);
					c.put(x,start,z,d==3 || d==7 ? GOLD : CHISELED_QUARTZ_BLOCK);
					c.put(x,start+1,z,d==7 ? WHITE : SMOOTH_SANDSTONE);
					c.put(x,62,z,INK);
					c.put(x,64,z,GOLD);
					if (d==7 && a<20) {
						int mid=(start+62)/2;
						for (int y=start+3;y<62;y++) {
							int cell = Math.abs(y-mid)+CourtStone.repeat(a,6);
							c.put(x,y,z,cell==2 ? GOLD : cell<2 ? GLOW : INK);
						}
					}
				}
			}
			for (int t : SIDES) {
				c.box(x,64,8*t,x,65,8*t,WHITE);
				c.stair(x,66,8*t,QUARTZ_STAIRS,t>0 ? Direction.NORTH : Direction.SOUTH);
				if (a%4==0) {
					c.box(x,66,7*t,x,68,7*t,QUARTZ_PILLAR);
					c.put(x,69,7*t,GLOW);
				}
			}
		}
		for (int t : SIDES) {
			int x=19*s,z=7*t;
			c.box(x-1,1,z-1,x+1,33,z+1,QUARTZ_PILLAR);
			for (int y : new int[]{1,2,6,28,32,33}) c.box(x-2,y,z-2,x+2,y,z+2,y==2 || y==32 ? GOLD : CUT_SANDSTONE);
			for (int i=0;i<10;i++) c.box(x-s*i,34+i,z-1,x-s*i,36+i,z+1,WHITE);
			Daybreak.lantern(c,x-5*s,26,z,13,STAINED_GLASS.yellow());
		}
	}

	// Two great perfume burners stand in the reflecting pools. A serpentine bronze strut carries each wing.
	private void censer(int s) {
		int x=66*s, z=-2;
		if (!c.near(x-23,-26,x+23,24)) return;
		for (int a=Math.max(c.minX,x-22);a<=Math.min(c.minX+15,x+22);a++) {
			for (int b=Math.max(c.minZ,z-22);b<=Math.min(c.minZ+15,z+22);b++) {
				int dx=Math.abs(a-x),dz=Math.abs(b-z);
				int r=CourtStone.radius(dx,dz);
				if (r>22) continue;
				int arc=Math.min(2*Math.min(dx,dz),Math.abs(dx-dz));
				if (r<=8) {
					c.box(a,2,b,a,26,b,r>=7 ? CUT_SANDSTONE : SMOOTH_SANDSTONE);
					c.box(a,27,b,a,67,b,r==8 && arc<=1 ? QUARTZ_PILLAR : WHITE);
					c.box(a,68,b,a,91,b,arc<2?GOLD:CHISELED_QUARTZ_BLOCK);
				}
				if (r<=12 && arc<=1) c.box(a,2,b,a,90+(12-r),b,r==12 ? GOLD : QUARTZ_PILLAR);
				if (r<=16 && r>=8) {
					int base=17-2*(r-8);
					c.box(a,2,b,a,base,b,CHISELED_SANDSTONE);
					c.put(a,base+1,b,arc<2 ? GOLD : CUT_SANDSTONE);
					if (r<=11 && arc>1) {
						c.box(a,base+2,b,a,75-arc*2,b,r==9 ? BLUE : GLASS);
						c.box(a,base+2,b,a,base+3,b,GLOW);
					}
				}
				if (r<=14) for (int y : new int[]{19,21,68,70,71,87}) {
					if (r<13 || y==19 || y==70) c.put(a,y,b,y==19 || y==70 ? GOLD : WHITE);
				}
				if (r<=18) {
					int rise=85+Math.max(0,r-9);
					c.box(a,rise,b,a,rise+3,b,arc<=1 ? GOLD : BRONZE);
					c.put(a,rise+4,b,GLOW);
					if (r>=16) c.box(a,97,b,a,108-arc,b,r==17 ? GOLD : CHISELED_QUARTZ_BLOCK);
				}
				if (r<8) c.box(a,90,b,a,122-2*r,b,r<=4 ? GLOW : STAINED_GLASS.orange());
				if (r==18 && arc==0) c.box(a,109,b,a,117,b,END_ROD);
			}
		}
		for(int t : SIDES) {
			Daybreak.lantern(c,x+17*t,66,z,28,BLUE);
			Daybreak.lantern(c,x,66,z+17*t,28,BLUE);
			for(int h=0;h<=35;h++) {
				int a=x+t*(12-h*h/140), b=z+h/5;
				c.box(a-1,101+h,b-1,a+1,101+h,b+1,h%12==0?GOLD:BRONZE);
			}
		}
	}

	private void wing(int s) {
		// The gilt quills extend a block past each vane. Include the four-block bow as well.
		if (!c.near(s<0?-121:7,-39,s<0?-7:121,25)) return;
		// Tips sweep back as they rise. The secondaries fold downward beneath the wrist.
		feather(s,44,145,-5,121,191,-32,8,0);
		feather(s,43,141,-4,119,171,-27,9,0);
		feather(s,40,137,-3,115,153,-22,9,0);
		feather(s,37,133,-2,110,136,-17,10,0);
		feather(s,33,130,0,103,121,-11,10,0);
		feather(s,25,125,2,91,109,-6,9,0);
		feather(s,19,122,1,78,98,-1,8,0);
		feather(s,13,117,1,62,89,3,7,0);
		feather(s,9,117,0,43,83,5,6,0);
		feather(s,8,117,4,31,78,8,6,0);
		feather(s,7,120,2,58,151,-4,12,1);
		feather(s,22,131,6,92,161,-14,9,1);
		feather(s,20,130,6,89,142,-9,9,1);
		feather(s,15,125,7,82,125,-4,9,1);
		feather(s,12,119,8,70,110,1,9,1);
		feather(s,9,117,9,54,98,6,8,1);
		feather(s,8,116,10,38,92,8,7,1);
		feather(s,9,119,11,47,147,3,8,2);
		feather(s,10,117,13,54,132,5,8,2);
		feather(s,8,116,13,51,115,8,8,2);
		feather(s,8,112,14,35,102,12,6,2);
	}

	private void feather(int s,int x0,int y0,int z0,int x1,int y1,int z1,int width,int tier) {
		if (!c.near(Math.min(s*x0,s*x1),Math.min(z0,z1)-7,Math.max(s*x0,s*x1),Math.max(z0,z1)+11)) return;
		for (int x=Math.max(x0,s>0 ? c.minX : -c.minX-15);x<=Math.min(x1,s>0 ? c.minX+15 : -c.minX);x++) {
			double t=(x-x0)/(double)(x1-x0), lift=4*t*(1-t);
			int y=(int)Math.round(y0+t*(y1-y0)+lift*(tier==0 ? 1 : 5));
			int z=(int)Math.round(z0+t*(z1-z0)+lift*4);
			int h=(int)Math.round(width*Math.sqrt(1-t*t*t));
			for (int j=-h;j<=h;j++) {
				boolean edge=Math.abs(j)==h;
				int thick=2+(h-Math.abs(j))/3;
				Block veneer = edge || Math.abs(j)<1 ? GOLD : t>.92 ? GLOW
						: tier==2 ? (j<0 ? INK : PRISMARINE_BRICKS)
						: tier==1 ? (j<0 ? SMOOTH_SANDSTONE : WHITE)
						: j<-h/2 ? CUT_SANDSTONE : j<0 ? BONE_BLOCK : WHITE;
				c.box(s*x,y+j,z-thick,s*x,y+j,z+thick,veneer);
				if (j==0 || j==1) {
					c.put(s*x,y+j,z+thick+1,j==0 ? GOLD : GLOW);
					c.put(s*x,y+j,z-thick-1,GOLD);
				}
			}
		}
	}

	private void falcon() {
		// Long tail, clasp and breast.
		for(int i=-2;i<=2;i++) {
			for(int j=0;j<48;j++) {
				int x=i*(4+j/16),z=-6-j/3;
				int r=4-j/14;
				c.box(x-r,111-j,z-1,x+r,111-j,z+1,Math.abs(i)==1 ? WHITE : INK);
				c.put(x,111-j,z-2,GOLD);
			}
		}
		oval(0,103,0,17,28,16,INK);
		oval(0,107,5,16,24,14,WHITE);
		for(int s : SIDES) {
			oval(13*s,110,0,9,14,13,CUT_SANDSTONE);
			oval(10*s,88,4,7,12,8,QUARTZ_BRICKS);
			for(int a=-1;a<=1;a++) {
				int x=s*(10+a*4);
				c.box(x-1,69,4,x+1,85,6,BRONZE);
				c.box(x-1,67,5,x+1,73,10-Math.abs(a),GOLD);
				c.box(x-1,65,10-Math.abs(a),x+1,68,10-Math.abs(a),BRONZE);
			}
			for(int j=0;j<14;j++) {
				int front=20-j*j/29;
				int y=99+j;
				c.box(s*j,y-2,front-3,s*j,y+1,front,GOLD);
				c.box(s*j,y+2,front-2,s*j,y+5,front,INK);
				c.put(s*j,y+4,front+1,GLOW);
			}
		}
		oval(0,99,20,6,9,3,GOLD);
		oval(0,99,22,4,6,3,INK);
		oval(0,99,25,2,4,1,SEA_LANTERN);

		// Head turned toward the east. Overhanging brow, black eye stripe, hooked bill and swept crest.
		oval(0,125,5,14,21,13,QUARTZ_BRICKS);
		oval(3,137,8,15,14,14,WHITE);
		oval(5,132,14,12,10,8,CUT_SANDSTONE);
		oval(8,134,18,9,6,7,GOLD);
		oval(12,130,22,5,6,4,BRONZE);
		oval(12,126,23,3,4,3,INK);
		oval(10,135,25,2,1,1,INK);
		oval(-4,138,18,7,5,3,INK);
		oval(-2,138,21,3,3,2,GLOW);
		oval(-1,138,23,1,2,1,OBSIDIAN);
		oval(14,138,14,4,5,6,INK);
		oval(17,138,16,2,3,3,GLOW);
		c.box(18,137,17,19,139,18,OBSIDIAN);
		for(int i=0;i<15;i++) {
			int y=140+i/3;
			c.box(4-i,y,18-i*i/45,4-i,y+2,22-i*i/45,WHITE);
			c.box(12+i/2,y,19-i,16+i/3,y+2,21-i,WHITE);
		}
		for (int i=-1;i<=1;i++) {
			int height=i==0?21:15;
			for(int j=0;j<=height;j++) {
				int x=2+i*(6+j/4)-j/4,z=6-j*j/19,r=4-j/5;
				c.box(x-r,145+j,z-r,x+r,145+j,z+r,j==height ? GLOW : j<6 ? CUT_SANDSTONE : GOLD);
			}
		}
	}

	private void oval(int x,int y,int z,int w,int h,int d,Block b) {
		Daybreak.oval(c,x,y,z,w,h,d,b);
	}
}
