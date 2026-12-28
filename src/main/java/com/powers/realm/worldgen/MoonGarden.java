package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CALCITE_PILLAR;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_CALCITE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/**
 * At the Witness, a living cherry carries the eastern end of the star chain.
 * The western end hangs from the inner lip of a hammered, double-sided crescent.
 */
final class MoonGarden {
	private static final Block TURQUOISE = CUT_COPPER.waxed().oxidized();
	private static final Block TEAL = DARK_PRISMARINE, GILT = GOLD_BLOCK, LIGHT = PEARLESCENT_FROGLIGHT;
	private static final int[] SIDES = {-1,1};
	private final KingdomCanvas c;
	MoonGarden(KingdomCanvas c) { this.c=c; }

	void build() {
		if (!c.near(-112,-61,132,62)) return;
		if (c.near(-88,-44,44,8)) {
			moon();
			chain();
		}
		if (c.near(-112,-54,128,50)) grove();
		if (c.near(-28,20,28,48)) porch();
	}

	// Every column has a chased rim, recessed face, enamel inlay and a second raised lip.
	private void moon() {
		if (!c.near(-80,-44,43,4)) return;
		for (int x=Math.max(-80,c.minX);x<=Math.min(43,c.minX+15);x++) {
			int depth=-23-x/6;
			for (int y=38;y<=184;y++) {
				int a=x+7, b=y-111;
				int rim=73-CourtStone.radius(a,b);
				if (rim<0) continue;
				int bite=CourtStone.radius(x-20,y-126)-64;
				if (bite<0) continue;
				int d=Math.min(rim,bite);
				int h=Math.min(10,3+d);
				Block edge = d==0 || d==3 ? GILT : d<3 ? LIGHT : d==4 ? DARK_PRISMARINE :
						d==5 ? TURQUOISE : d==6 ? PRISMARINE_BRICKS : d==7 ? GILT : SMOOTH_QUARTZ;
				c.box(x,y,depth-h,x,y,depth+h,edge);
				if (d<8) continue;
				int band=Math.abs(CourtStone.radius(a-1,b+2)-59);
				int theta=(int)Math.round(Math.atan2(b,-a)*58);
				int jewel=band+CourtStone.repeat(theta,14);
				Block face = jewel==0 ? LIGHT : jewel<3 ? STAINED_GLASS.cyan() :
						jewel==3 || band==6 ? GILT : band==5 ? POLISHED_CALCITE_BRICKS :
						y<60 ? PRISMARINE_BRICKS : y<83 ? CALCITE : y<135 ? QUARTZ_BRICKS : SMOOTH_QUARTZ;
				for (int side:SIDES) {
					c.put(x,y,depth+h*side,face);
					if (jewel<4 || band==6) c.put(x,y,depth+(h+1)*side,face);
					if (jewel<2) c.put(x,y,depth+(h+2)*side,LIGHT);
				}
			}
		}
	}

	// A pendant star and two satellites hang on a real catenary in front of the moon.
	private void chain() {
		int px=-25,py=174,pz=-12;
		for (int x=-24; x<=42; x++) {
			int q=x-12,y=140+q*q/38,z=-6+x/4;
			c.line(px,py,pz,x,y,z,GILT);
			c.line(px,py+2,pz,x,y+2,z,TURQUOISE);
			px=x;py=y;pz=z;
		}
		star(7,112,-5,15,140);
		star(-15,136,-9,5,159);
		star(26,127,0,6,145);
	}

	private void star(int x,int y,int z,int r,int ceiling) {
		if (!c.near(x-r,z-4,x+r,z+4)) return;
		c.box(x,y+r,z,x,ceiling,z,IRON_CHAIN);
		for(int i=-r;i<=r;i++) for(int j=-r;j<=r;j++) {
			int a=Math.abs(i),b=Math.abs(j);
			int d=Math.min(Math.max(a,b)+3*Math.min(a,b), a+b+3*Math.abs(a-b));
			if(d>r) continue;
			int depth=d<r/2?3:d<r*3/4?2:1;
			c.box(x+i,y+j,z-depth,x+i,y+j,z+depth,
					d>=r-2 ? GILT : d>r/2 ? LIGHT : d==0 ? SEA_LANTERN : STAINED_GLASS.lightBlue());
		}
	}

	// The trunk coils around the northeast buttress. Its boughs part around the star.
	private void grove() {
		if (c.near(23,-44,67,35)) {
			limb(44,-2,-6,10,50,32,-14,8);
			limb(50,32,-14,8,42,59,-16,8);
			limb(42,59,-16,8,52,81,-4,7);
			limb(52,81,-4,7,49,112,2,5);
			limb(49,112,2,5,39,141,4,4);
			limb(39,141,4,4,46,171,2,2);
			limb(46,171,2,2,42,184,10,1);
			limb(43,5,-6,6,27,1,-33,2);
			limb(43,8,-5,5,42,1,18,3);
			limb(42,1,18,3,29,1,34,1);
			limb(44,5,-6,5,57,0,10,1);
		}
		limb(49,48,-15,6,68,71,-28,4);
		limb(68,71,-28,4,82,79,-33,2);
		limb(82,79,-33,2,99,97,-35,1);
		limb(51,80,-4,6,77,102,9,4);
		limb(77,102,9,4,93,109,19,3);
		limb(93,109,19,3,115,125,16,1);
		limb(76,102,9,4,69,126,4,3);
		limb(69,126,4,3,77,153,5,2);
		limb(77,153,5,2,96,165,-1,1);
		limb(48,110,2,4,64,139,-12,3);
		limb(64,139,-12,3,61,166,-18,2);
		limb(61,166,-18,2,79,182,-23,1);
		limb(45,161,3,3,29,177,5,2);
		limb(29,177,5,2,22,195,3,1);
		limb(50,84,-4,5,35,86,14,3);
		limb(35,86,14,3,18,92,21,2);
		limb(18,92,21,2,10,101,23,1);
		limb(44,60,-14,6,62,68,17,4);
		limb(62,68,17,4,79,74,20,2);
		limb(79,74,20,2,86,81,23,1);
		limb(62,68,17,4,51,75,34,1);

		// The smaller, older tree emerges from the foot of the crescent.
		limb(-45,-1,6,6,-48,25,2,5);
		limb(-48,25,2,5,-39,47,-7,4);
		limb(-39,47,-7,4,-32,61,-13,4);
		limb(-47,29,2,4,-60,50,5,4);
		limb(-60,50,5,4,-83,58,3,2);
		limb(-83,58,3,2,-92,70,12,1);
		limb(-60,50,5,4,-54,66,21,2);
		limb(-54,66,21,2,-39,75,16,1);
		limb(-45,11,6,4,-30,1,28,1);

		cloud(96,98,-34,17,8,15);
		cloud(88,87,-31,20,9,16);
		cloud(113,125,15,15,8,14);
		cloud(96,114,16,21,11,17);
		cloud(83,119,11,15,11,16);
		cloud(74,135,4,13,10,15);
		cloud(97,166,-3,21,10,16);
		cloud(80,156,5,19,9,15);
		cloud(82,185,-22,20,10,17);
		cloud(66,174,-18,18,11,19);
		cloud(61,192,-8,14,11,15);
		cloud(43,185,7,21,12,21);
		cloud(23,197,3,18,10,14);
		cloud(22,183,12,15,9,13);
		cloud(22,98,23,17,6,12);
		cloud(12,102,24,12,6,9);
		cloud(85,82,23,19,9,17);
		cloud(65,78,25,17,7,14);
		cloud(51,77,34,14,8,13);
		cloud(-96,72,10,14,9,14);
		cloud(-78,63,7,22,10,17);
		cloud(-53,68,19,19,11,15);
		cloud(-38,75,16,14,8,12);
		hang(82,21,74,21);
		hang(56,32,70,32);
		hang(35,22,94,27);
		hang(107,18,115,24);
		hang(-73,11,56,19);
		hang(-40,17,68,18);
	}

	private void hang(int x,int z,int y,int length) {
		Daybreak.lantern(c,x,y-length,z,length+6,STAINED_GLASS.pink());
	}

	private void limb(int x,int y,int z,int radius,int a,int b,int d,int end) {
		if(!c.near(Math.min(x,a)-radius,Math.min(z,d)-radius,Math.max(x,a)+radius,Math.max(z,d)+radius)) return;
		int n=Math.max(Math.abs(y-b),Math.max(Math.abs(x-a),Math.abs(z-d)));
		for(int i=0;i<=n;i++) {
			double t=i/(double)n;
			int cx=x+(int)Math.round((a-x)*t),cz=z+(int)Math.round((d-z)*t);
			int h=y+(int)Math.round((b-y)*t),r=radius+(int)Math.round((end-radius)*t);
			if(!c.near(cx-r,cz-r,cx+r,cz+r)) continue;
			for(int u=Math.max(cx-r,c.minX);u<=Math.min(cx+r,c.minX+15);u++)
				for(int v=Math.max(cz-r,c.minZ);v<=Math.min(cz+r,c.minZ+15);v++) {
					int p=(cx-u)*(cx-u)+(cz-v)*(cz-v);
					if(p>r*r) continue;
					int dy=Math.abs(y-b)==n?0:(int)Math.sqrt(r*r-p);
					int grain=CourtStone.repeat(u+2*v+h/5,8);
					c.box(u,h-dy,v,u,h+dy,v,grain<=1?CHERRY_WOOD:grain==2?STRIPPED_DARK_OAK_WOOD:DARK_OAK_WOOD);
				}
		}
	}

	/** Opaque blossom core with a broken fringe, trailing sprays and persistent outer petals. */
	private void cloud(int x,int y,int z,int w,int h,int d) {
		if(!c.near(x-w,z-d,x+w,z+d)) return;
		for(int a=Math.max(x-w,c.minX);a<=Math.min(x+w,c.minX+15);a++)
			for(int b=Math.max(z-d,c.minZ);b<=Math.min(z+d,c.minZ+15);b++) {
				int seed=RealmLandscape.hash(a,b);
				double edge=1.-(double)((a-x)*(a-x))/(w*w)-(double)((b-z)*(b-z))/(d*d);
				double tuft=RealmLandscape.noise(a,b,5);
				if(edge+tuft*.18<.07 || edge<0) continue;
				int r=(int)Math.round(h*Math.sqrt(edge));
				int top=y+r+(int)Math.round(tuft*3)+seed%2;
				int low=y-r+(int)Math.round(tuft*2)-seed%3;
				if(r>3) {
					c.box(a,low,b,a,low+2,b,CHERRY_LEAVES);
					c.box(a,low+3,b,a,top-2,b,r<6 ? DYED_TERRACOTTA.pink() : WOOL.pink());
					c.box(a,top-1,b,a,top,b,CHERRY_LEAVES);
				} else c.box(a,low,b,a,top,b,CHERRY_LEAVES);
				if(edge<.38 && seed%8==0) {
					int length=2+(seed/8)%12;
					c.box(a,low-length,b,a,low-1,b,CHERRY_LEAVES);
					if(length>6 && seed%24==0) c.put(a,low-length-1,b,LIGHT);
				}
			}
	}

	/** Recessed, walkable portico. The journal axis and its 9-block public path stay open. */
	private void porch() {
		for(int s : SIDES) {
			for(int z : new int[]{32,40}) {
				int x=s*12;
				c.box(x-2,1,z-2,x+2,4,z+2,PRISMARINE_BRICKS);
				c.box(x-1,4,z-1,x+1,34,z+1,CALCITE_PILLAR);
				for(int y : new int[]{2,5,23,29,34})
					c.box(x-2,y,z-2,x+2,y,z+2,y==5||y==29?GILT:POLISHED_CALCITE_BRICKS);
			}
			for(int i=0;i<16;i++) {
				int x=s*i,h=29-i*i/14;
				int top=45-i;
				for(int z=34;z<=41;z++) {
					c.box(x,h,z,x,top,z,z>=40 ? TURQUOISE : POLISHED_CALCITE_BRICKS);
					c.put(x,h,z,z==39 ? GILT : CALCITE_PILLAR);
					c.put(x,top+1,z,z==41 ? GILT : TEAL);
				}
				c.box(x,h,42,x,h+1,42,SMOOTH_QUARTZ);
				c.put(x,h,43,GILT);
				c.stair(x,top+1,42,PRISMARINE_BRICK_STAIRS,s>0?Direction.WEST:Direction.EAST);
				for(int y=30;y<=41;y++) {
					int rose=i+Math.abs(y-35);
					if(rose<=5) c.put(x,y,42,rose==5 ? GILT : rose==0 ? LIGHT :
							i==0 || y==35 ? STAINED_GLASS.yellow() : TEAL);
				}
			}
			for(int z=33;z<=40;z++) {
				c.box(s*12,31,z,s*12,33,z,POLISHED_CALCITE_BRICKS);
				c.put(s*12,30,z,GILT);
			}
			Daybreak.lantern(c,s*8,15,38,12,STAINED_GLASS.cyan());
			c.box(s*12,6,43,s*12,18,43,IRON_CHAIN);
			c.state(s*12,5,43,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
			c.box(s*12,19,41,s*12,19,43,TURQUOISE);
		}
	}
}
