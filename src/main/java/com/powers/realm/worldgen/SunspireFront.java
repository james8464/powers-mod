package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The sun hall has two different timekeepers. An open belfry faces the morning,
 * a recessed dial faces the processional road. The rose is set behind three planes of stone. */
final class SunspireFront extends CastleStone {
	private static final Block HONEY=Blocks.SMOOTH_SANDSTONE, ASHLAR=Blocks.CUT_SANDSTONE;
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, INK=Blocks.DEEPSLATE_BRICKS;
	private static final Block COPING=Blocks.SANDSTONE_SLAB, COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow(), GILT=Blocks.GOLD_BLOCK;
	private static final Block SHADE=Blocks.STRIPPED_SPRUCE_WOOD, BED=Blocks.TUFF_BRICKS;

	SunspireFront(KingdomCanvas c) { super(c); }

	@Override void build() {
		for (int s : SIDES) {
			tower(36*s,25,s<0 ? 53 : 61,true);
			tower(62*s,-62,33,false);
			gallery(s);
		}
		rose();
		porch();
	}

	private void rose() {
		if (!c.near(-23,16,23,34)) return;
		for (int i=-17;i<=17;i++) {
			if (!c.near(i,16,i,29)) continue;
			for (int j=-17;j<=17;j++) {
				int d=i*i+j*j;
				if (d>300) continue;
				int y=53+j;
				double angle=Math.atan2(i,j);
				// Twelve amber petals separated by pale limestone spokes. The bronze ring sits forward.
				double ray=Math.cos(angle*12);
				boolean spoke=d>26 && d<=160 && ray>.71;
				Block pane=d>260?ASHLAR:d>222?PALE:d>183?SHADE:d>155?HONEY:d<9?LIGHT:
						d<26?GILT:spoke?PALE:ray<-.4?c.glass:Blocks.STAINED_GLASS.orange();
				c.box(i,y,17,i,y,20,pane);
				if (d>=155) {
					int depth=d>=260 ? 24 : d>=222 ? 27 : d>=183 ? 23 : 25;
					c.box(i,y,21,i,y,depth,pane);
					if (d>=185 && d<=210) c.put(i,y,24,ray>.65?LIGHT:COPPER);
				} else if (spoke || d<26) c.box(i,y,21,i,y,22,pane);
				else if (d>88 && d<114 && ray<-.47) c.put(i,y,17,LIGHT);
			}
		}
		for (int x=-20;x<=20;x++) {
			int d=Math.abs(x), y=80-(d*3)/2;
			c.box(x,y-1,24,x,y+1,26,ASHLAR);
			c.box(x,y-1,27,x,y,27,PALE);
			c.put(x,y+1,27,COPING);
			if (d%4==0) {
				c.box(x,y+1,25,x,y+3,26,HONEY);
				c.put(x,y+4,26,Blocks.SANDSTONE_WALL);
				c.put(x,y+5,26,COPING);
			}
			int sail=73-2*d;
			if (d<=8) c.box(x,sail,24,x,y-2,25,d==0 ? OCHRE:ASHLAR);
		}
		for (int s : SIDES) {
			int x=s*19;
			pier(x,26,48,3);
			pinnacle(x,48,26,4,21);
			c.line(x,41,29,s*12,64,29,HONEY);
			c.line(x,43,29,s*12,66,29,PALE);
			for (int n=0;n<=7;n++) {
				int top=43+3*n;
				c.box(x-s*n,top-3,27,x-s*n,top,28,ASHLAR);
				c.stair(x-s*n,top+1,29,Blocks.SANDSTONE_STAIRS,s>0 ? Direction.WEST:Direction.EAST);
			}
		}
	}

	private void porch() {
		if (!c.near(-21,18,21,49)) return;
		// Staggered archivolts narrow towards the interior. A fan vault masks the underside of the gallery.
		for (int i=0;i<4;i++) {
			int z=23+i*4, span=8+i;
			for (int x=-span;x<=span;x++) {
				int u=Math.abs(x), y=24+i*2-u-u*u/(span*2);
				c.box(x,y,z-2,x,32,z+1,i==3 ? ASHLAR : SHADE);
				c.box(x,y-1,z,x,y+1,z+2,i==1 ? OAK : HONEY);
				c.put(x,y,z+3,u%4==0 ? GILT : PALE);
				if (i==3) c.put(x,y+1,z+3,COPING);
			}
			for (int s : SIDES) {
				int x=span*s;
				c.box(x-s,1,z-1,x+s,16,z+1,HONEY);
				c.box(x-s,1,z-1,x+s,4,z+2,BED);
				c.box(x,5,z+2,x,14,z+2,Blocks.QUARTZ_PILLAR);
				c.box(x-s,14,z-1,x+s,15,z+2,ASHLAR);
			}
		}
		for (int x=-14;x<=14;x++) {
			c.box(x,32,20,x,33,37,ASHLAR);
			c.box(x,34,36,x,34,38,PALE);
			c.put(x,35,37,Blocks.SANDSTONE_WALL);
			c.put(x,36,37,COPING);
			if (x%4==0) {
				c.box(x,32,37,x,33,39,HONEY);
				c.put(x,34,39,COPING);
				c.put(x,31,38,Blocks.IRON_CHAIN);
				c.put(x,30,38,LIGHT);
			}
		}
		for (int s : SIDES) {
			int x=14*s;
			pier(x,36,37,3);
			pinnacle(x,37,36,4,18);
			for (int i=0;i<=11;i++) {
				int y=30-i-i*i/11;
				c.box(x-1,y,36+i,x+1,y+3,36+i,HONEY);
				c.box(x,y+4,36+i,x,y+4,36+i,PALE);
			}
			pier(x,46,12,2);
			pinnacle(x,12,46,2,10);
		}
	}

	private void pier(int x,int z,int height,int r) {
		if (!c.near(x-r-1,z-r-1,x+r+1,z+r+1)) return;
		c.box(x-r+1,1,z-r+1,x+r-1,height,z+r-1,HONEY);
		for (int s : SIDES) {
			c.box(x+s*r,2,z-1,x+s*r,height,z+1,ASHLAR);
			c.box(x-1,2,z+s*r,x+1,height,z+s*r,ASHLAR);
			c.box(x+s*r,4,z,x+s*r,height-2,z,PALE);
			c.box(x,4,z+s*r,x,height-2,z+s*r,PALE);
		}
		c.box(x-r,1,z-r,x+r,3,z+r,BED);
		for (int h=4;h<height-4;h+=14) {
			course(x,h,z,0,r+1,h==4?STONE:ASHLAR);
			course(x,h+1,z,0,r+1,COPING);
			course(x,h+1,z,0,r,HONEY);
		}
		course(x,height,z,0,r+1,PALE);
	}

	private void tower(int x,int z,int h,boolean front) {
		if (!c.near(x-16,z-15,x+16,z+16)) return;
		for (int i=-12;i<=12;i++) for (int j=-12;j<=12;j++) {
			int u=x+i,v=z+j,r=Math.max(Math.abs(i),Math.abs(j)),d=Math.abs(i)+Math.abs(j);
			if (d>17 || !c.near(u,v,u,v)) continue;
			c.put(u,0,v,STONE);
			if (r<=8 && d<=12) continue;
			c.box(u,1,v,u,5,v,BED);
			c.box(u,6,v,u,13,v,STONE);
			c.box(u,14,v,u,h,v,d>=16 ? ASHLAR:HONEY);
		}
		for (int y : new int[]{6,25,h-3,h}) {
			course(x,y,z,10,14,y==6?STONE:ASHLAR);
			course(x,y+1,z,11,14,y==h?PALE:COPING);
		}
		for (int s : SIDES) {
			for (int y=10;y<h-13;y+=18) {
				lancet(x,y,z+10*s,false,5,16,c.glass,ASHLAR);
				lancet(x+10*s,y,z,true,5,16,c.glass,ASHLAR);
				for (int i=-4;i<=4;i++) {
					int top=y+15-2*Math.abs(i);
					c.box(x+i,y,z+12*s,x+i,top,z+12*s,i==0 ? ASHLAR:c.glass);
					c.box(x+12*s,y,z+i,x+12*s,top,z+i,i==0 ? ASHLAR:c.glass);
					c.box(x+i,top+1,z+12*s,x+i,top+2,z+13*s,PALE);
					c.box(x+12*s,top+1,z+i,x+13*s,top+2,z+i,PALE);
				}
			}
			for (int t : SIDES) {
				int u=x+s*9, v=z+t*9;
				pier(u,v,h+4,3);
				pinnacle(u,h+4,v,4,front?25:15);
				for (int k=0;k<=9;k++) {
					c.box(u+3*s,2,v+t*k/2,u+4*s,20-2*k,v+t*k/2,HONEY);
					c.box(u+s*k/2,2,v+3*t,u+s*k/2,20-2*k,v+4*t,HONEY);
				}
			}
		}
		entrance(x,z);
		course(x,h,z,0,13,ASHLAR);
		int top=h+(front?21:13);
		for (int i=0;i<8;i++) {
			double a=(i+.5)*Math.PI/4;
			int u=x+(int)Math.round(10*Math.sin(a)),v=z+(int)Math.round(10*Math.cos(a));
			pierAt(u,h,v,top);
		}
		if (front && x>0) clock(x,h+10,z+11);
		else bell(x,top-4,z);
		course(x,top,z,0,12,HONEY);
		course(x,top+1,z,0,13,PALE);
		if (front) {
			pinnacle(x,top+2,z,13,132-top);
			c.put(x,133,z,GILT);
			c.box(x,134,z,x,135,z,Blocks.QUARTZ_PILLAR);
			c.put(x,136,z,Blocks.END_ROD);
		} else pinnacle(x,top+2,z,13,22);
	}

	private void pierAt(int x,int y,int z,int h) {
		c.box(x-1,y,z-1,x+1,h,z+1,HONEY);
		for (int s : SIDES) {
			c.box(x+2*s,h-3,z,x+2*s,h,z,ASHLAR);
			c.box(x,h-3,z+2*s,x,h,z+2*s,ASHLAR);
			c.box(x+2*s,y+1,z,x+2*s,y+3,z,STONE);
			c.box(x,y+1,z+2*s,x,y+3,z+2*s,STONE);
		}
		c.put(x,h-4,z+1,LIGHT);
	}

	private void entrance(int x,int z) {
		c.box(x-3,1,z+8,x+3,10,z+14,Blocks.AIR);
		c.box(x-2,27,z+8,x+2,31,z+14,Blocks.AIR);
		c.box(x-7,26,z+7,x+7,26,z+15,HONEY);
		c.box(x-7,13,z-8,x+7,13,z-6,SHADE);
		for (int i=1;i<=13;i++) for (int u=4;u<=6;u++) {
			c.stair(x+u,i,z+6-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			c.stair(x-u,i+13,z+i-6,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			c.put(x+u,i-1,z+6-i,SHADE);
			c.put(x-u,i+12,z+i-6,SHADE);
		}
		for (int i=-7;i<=7;i++) {
			c.put(x+i,27,z+15,Blocks.SANDSTONE_WALL);
			c.put(x+i,28,z+15,COPING);
			if (i%3==0) {
				c.line(x+i,21,z+12,x+i,25,z+15,ASHLAR);
				c.put(x+i,29,z+15,Blocks.LANTERN);
			}
			if (Math.abs(i)>4) continue;
			int y=14-Math.abs(i);
			c.box(x+i,y-1,z+11,x+i,y+1,z+14,ASHLAR);
			c.put(x+i,y,z+15,PALE);
		}
	}

	private void bell(int x,int y,int z) {
		c.box(x-1,y,z-1,x+1,y+4,z+1,OAK);
		for (int i=0;i<10;i++) {
			int r=i<3 ? 2 : i<7 ? 4 : i<9 ? 5 : 6;
			course(x,y-i,z,0,r,i==2 || i==9 ? GILT:COPPER);
		}
		course(x,y-10,z,0,2,INK);
	}

	private void clock(int x,int y,int z) {
		for (int i=-10;i<=10;i++) for (int j=-10;j<=10;j++) {
			int d=i*i+j*j;
			if (d>105) continue;
			boolean hour=Math.cos(12*Math.atan2(j,i))>.68;
			Block face=d>=87 ? OAK : d>=68 ? GILT : d>=41 && hour ? INK : HONEY;
			c.box(x+i,y+j,z-1,x+i,y+j,z,face);
			if (d>=87) c.box(x+i,y+j,z+1,x+i,y+j,z+2,ASHLAR);
			if (d>=68 && d<87 && hour) c.put(x+i,y+j,z+1,LIGHT);
		}
		c.line(x,y,z+1,x-4,y+3,z+1,OAK);
		c.line(x,y,z+1,x+3,y+6,z+1,OAK);
		c.put(x,y,z+2,GILT);
	}

	private void pinnacle(int x,int y,int z,int r,int height) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		boolean needle=height>40;
		for (int i=0;i<=height;i++) {
			int radius=Math.max(1,(int)Math.round(r*Math.pow(1-i/(double)height,1.35)));
			course(x,y+i,z,Math.max(0,radius-2),radius,i<3 ? INK : i==height-3 ? GILT : needle ? PALE : OCHRE);
			for (int t : SIDES) {
				c.put(x+radius*t,y+i,z,needle ? Blocks.SMOOTH_QUARTZ : i%7==0?GILT:SHADE);
				c.put(x,y+i,z+radius*t,needle ? Blocks.SMOOTH_QUARTZ : i%7==0?GILT:SHADE);
				if (radius<7) continue;
				int n=chord(radius,(radius*7)/10);
				for (int s : SIDES) c.put(x+n*t,y+i,z+s*(radius*7/10),ASHLAR);
			}
		}
		c.put(x,y+height+1,z,GILT);
		c.put(x,y+height+2,z,Blocks.END_ROD);
	}

	private void gallery(int s) {
		if (!c.near(s>0 ? 42:-83,20,s>0 ? 83:-42,35)) return;
		for (int i=0;i<3;i++) {
			int u=(55+i*10)*s;
			for (int j=-5;j<=5;j++) {
				int y=19-Math.abs(j)-j*j/6;
				c.box(u+j,y,23,u+j,21,25,HONEY);
				c.box(u+j,y,26,u+j,y+1,26,PALE);
				c.put(u+j,y+2,26,COPING);
			}
			for (int t : SIDES) {
				pier(u+t*5,24,13,2);
				pinnacle(u+t*5,13,24,3,14);
			}
		}
	}
}
