package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A tide window above the open water gate. The fish-scale leadwork encloses a
 * pale pearl. The two curved side roofs carry rain from the clerestory to the pools. */
final class TideFacade extends CrownLandmarks {
	private static final Block CHALK=Blocks.SMOOTH_QUARTZ;
	private static final Block IVORY=Blocks.QUARTZ_BRICKS;
	private static final Block COLUMN=Blocks.QUARTZ_PILLAR;
	private static final Block SLATE=Blocks.DARK_PRISMARINE;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block TILE=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block MIST=Blocks.STAINED_GLASS.lightBlue();
	private static final Block DEEP=Blocks.STAINED_GLASS.blue();

	TideFacade(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-35,7,35,42)) return;
		// Keep the nave and its trusses behind the new front. The returns on either side
		// step back to the two towers, leaving deep shade between the projecting piers.
		c.box(-33,1,22,33,69,27,Blocks.AIR);
		c.box(-10,38,21,10,38,21,Blocks.AIR);
		for (int i=-33;i<=33;i++) {
			int d=Math.abs(i), top=66-d;
			int front=d<13 ? 26 : d<22 ? 24 : 22;
			c.box(i,1,22,i,top,front,IVORY);
			c.box(i,1,front,i,4,front+1,SLATE);
			c.box(i,top,22,i,top+1,front+1,TILE);
			if (d<13) continue;
			int v=d<22 ? 29 : 27;
			// The ghost of the roof pitch is hidden behind swept parapets.
			int y=d<22 ? 53-(d-13)*(d-13)/8 : 42-(d-22)/2;
			c.box(i,top-3,front,i,y,v,CHALK);
			c.box(i,y,front,i,y+1,v+1,SLATE);
			c.box(i,y+2,front,i,y+2,v, COPPER);
			c.put(i,y,v+2,Blocks.PRISMARINE_BRICK_SLAB);
		}
		for (int s : SIDES) {
			sideLight(s,17,24,40);
			sideLight(s,27,22,34);
			colonnade(s);
			pinnacle(12*s,31,56,15);
			pinnacle(22*s,29,42,9);
			pinnacle(32*s,27,36,7);
		}
		pearl();
		porch();
		lighthouse();
	}

	private void sideLight(int s,int centre,int z,int peak) {
		for (int j=-4;j<=4;j++) {
			int x=(centre+j)*s;
			int h=peak-2*Math.abs(j);
			c.box(x,5,22,x,h,z,Blocks.AIR);
			c.box(x,6,z,x,h,z,Math.abs(j)==4 || j==0 ? SLATE : DEEP);
			for (int y=7;y<h;y++) {
				if (j==0 || Math.abs(j)==4) continue;
				int phase=Math.floorMod(y+Math.abs(j),8);
				if (phase==0 || phase==4) c.put(x,y,z,MIST);
				if (phase==2 && Math.abs(j)==2) c.put(x,y,z-1,c.lamp);
			}
			c.box(x,h,z,x,h+2,z+1,SLATE);
			c.box(x,h+2,z+2,x,h+3,z+2,CHALK);
			c.box(x,20,z+1,x,21,z+2,Blocks.PRISMARINE_BRICKS);
			c.box(x,22,z+2,x,22,z+3,CHALK);
			if (j%2==0) c.box(x,23,z+1,x,h,z+1,COLUMN);
		}
	}

	private void colonnade(int s) {
		for (int i=12;i<=32;i++) {
			int x=i*s, span=i<=22 ? 17 : 27;
			int y=10+chord(5,i-span), v=span==17 ? 33 : 31;
			c.box(x,17,24,x,18,v,IVORY);
			c.box(x,18,24,x,18,v+1,SLATE);
			c.box(x,y,v-2,x,17,v,CHALK);
			c.put(x,y,v+1,COPPER);
			c.box(x,19,24,x,19,v-1,COPPER);
			c.put(x,19,v,Blocks.PRISMARINE_BRICK_SLAB);
			if (i%2==0) c.put(x,20,v-1,Blocks.QUARTZ_SLAB);
			if (i==span) {
				c.box(x,12,v-2,x,15,v-2,Blocks.IRON_CHAIN);
				c.put(x,11,v-2,c.lamp);
			}
		}
		for (int u : new int[]{12,22,32}) {
			int x=u*s, v=u==32 ? 31 : 33;
			c.box(x-2,0,22,x+2,0,v+2,SLATE);
			c.box(x-2,1,v-2,x+2,3,v+2,Blocks.PRISMARINE_BRICKS);
			c.box(x-1,4,v-1,x+1,17,v+1,COLUMN);
			c.box(x-2,10,v-2,x+2,11,v+2,IVORY);
			c.box(x-2,12,v-2,x+2,12,v+2,COPPER);
			c.put(x,7,v+1,c.lamp);
			c.box(x-1,13,24,x+1,19,v,IVORY);
		}
	}

	private void pinnacle(int x,int z,int eave,int h) {
		c.box(x-1,18,22,x+1,eave,z,IVORY);
		c.box(x,20,z,x,eave-3,z+1,COLUMN);
		c.box(x-2,eave-2,z-2,x+2,eave,z+2,SLATE);
		for (int j : SIDES) {
			c.box(x+j,19,z,x+j,eave-4,z,Blocks.PRISMARINE_BRICKS);
			c.box(x+j,eave+1,z-1,x+j,eave+4,z+1,COLUMN);
		}
		c.box(x,eave+1,z,x,eave+4,z,c.lamp);
		for (int i=0;i<h;i++) {
			int width=(h-i)*3/h;
			course(x,eave+5+i,z,0,width,i<2 ? SLATE : TILE);
		}
		c.put(x,eave+h+5,z,Blocks.END_ROD);
	}

	private void pearl() {
		if (!c.near(-14,22,14,34)) return;
		for (int i=-12;i<=12;i++) {
			int d=Math.abs(i), top=49+chord(12,d), spring=27+d/2;
			if (d<11) {
				c.box(i,spring,22,i,top,26,Blocks.AIR);
				for (int y=spring;y<top;y++) {
					int v=y-43, r=i*i+v*v;
					// Two staggered rows of arcs are cut from the same sheet of glass.
					int row=(y-25)/5;
					int rib=Math.floorMod(i+3*(row%2),6)-3;
					int band=Math.floorMod(y-25,5);
					boolean lead=rib*rib+band*band>=15;
					Block glass=r<=7 ? c.lamp : r<=13 ? MIST : r<=19 ? SLATE :
							lead ? Blocks.STAINED_GLASS.cyan() : row%2==0 ? DEEP : MIST;
					c.put(i,y,25,glass);
					if (r>19 && r<40) c.put(i,y,26,CHALK);
					if (r>=40 && r<=51) c.box(i,y,26,i,y,27,COPPER);
					if (d==7 && y<52 || d==3 && (y<35 || y>50)) c.box(i,y,26,i,y,27,COLUMN);
					if (band==0 && rib==0 && r>70) c.put(i,y,24,c.lamp);
				}
			}
			int foot=d==12 ? 49 : 49+chord(12,d+1);
			c.box(i,foot,25,i,top+1,30,SLATE);
			c.box(i,foot+2,30,i,top+3,31,CHALK);
			c.box(i,foot+4,30,i,top+5,32,COPPER);
			c.box(i,top+5,22,i,top+6,32,SLATE);
			if (d>=10) c.box(i,32,26,i,top,29,d==10 ? SLATE : CHALK);
			if (d==0) c.put(i,top,31,c.lamp);
		}
	}

	private void porch() {
		if (!c.near(-13,22,13,41)) return;
		for (int i=-11;i<=11;i++) {
			int d=Math.abs(i);
			int h=16+chord(11,d);
			int foot=d==11 ? 16 : 16+chord(11,d+1);
			c.box(i,foot,28,i,h+4,36,CHALK);
			c.box(i,foot,30,i,h,31,Blocks.PRISMARINE_BRICKS);
			c.box(i,foot,35,i,h,36,IVORY);
			c.box(i,foot+2,36,i,h+2,37,SLATE);
			c.box(i,h+3,36,i,h+4,38,COPPER);
			c.box(i,h+5,30,i,h+5,38,TILE);
			if (d<=7) {
				int y=9+chord(7,d);
				c.box(i,1,22,i,y,28,Blocks.AIR);
				c.box(i,y+1,26,i,y+2,29,SLATE);
				c.box(i,y+3,27,i,h-1,28,IVORY);
				c.put(i,y+3,29,COPPER);
				for (int j=y+4;j<h-1;j++) {
					Block b=d==0 || j==y+4 ? COLUMN : d%3==0 ? SLATE : j%3==0 ? DEEP : MIST;
					c.put(i,j,28,b);
					if (d%3==1 && j==y+6) c.put(i,j,27,c.lamp);
				}
			}
		}
		for (int s : SIDES) {
			int x=10*s;
			c.box(x-2,1,25,x+2,4,39,SLATE);
			c.box(x-1,5,26,x+1,18,37,COLUMN);
			c.box(x-2,15,32,x+2,17,38,IVORY);
			c.box(x-1,5,38,x+1,14,38,Blocks.PRISMARINE_BRICKS);
			c.box(x,6,39,x,12,39,COLUMN);
			c.put(x,13,39,c.lamp);
		}
		c.box(0,18,32,0,26,32,Blocks.IRON_CHAIN);
		course(0,18,32,0,2,SLATE);
		course(0,17,32,0,1,c.lamp);
	}

	// An octagonal lantern socketed into the ridge behind the main window.
	private void lighthouse() {
		if (!c.near(-11,7,11,30)) return;
		for (int x=-9;x<=9;x++) {
			int d=chord(9,x);
			c.box(x,65-Math.abs(x),18-d,x,70,18+d,CHALK);
		}
		course(0,70,18,0,10,SLATE);
		course(0,71,18,0,11,COPPER);
		course(0,72,18,0,11,IVORY);
		for (int j=0;j<8;j++) {
			int x=(int)Math.round(8*Math.cos(j*Math.PI/4));
			int z=18+(int)Math.round(8*Math.sin(j*Math.PI/4));
			c.box(x-1,73,z-1,x+1,83,z+1,COLUMN);
			c.box(x-1,82,z-1,x+1,83,z+1,SLATE);
		}
		for (int y=73;y<=81;y++) {
			course(0,y,18,0,4,c.lamp);
			course(0,y,18,5,5,y==73 || y==81 ? SLATE : MIST);
		}
		course(0,84,18,0,11,SLATE);
		for (int i=0;i<=16;i++) {
			int r=Math.max(1,(int)Math.round(11*Math.pow(1-i/16.0,1.65)));
			course(0,85+i,18,Math.max(0,r-2),r,i<2 ? COPPER : TILE);
			for (int s : SIDES) {
				c.put(r*s,85+i,18,SLATE);
				c.put(0,85+i,18+r*s,SLATE);
			}
		}
		c.box(0,102,18,0,106,18,COLUMN);
		c.put(0,107,18,Blocks.END_ROD);
	}
}
