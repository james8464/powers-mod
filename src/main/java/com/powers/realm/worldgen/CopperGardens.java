package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.YELLOW_POPLAR_LEAVES;

/** The east tower's ladder opens onto an elevated citrus garden that climbs to the north watch.
 * The glasshouse has a double skin, a ribbed copper shell and a shaded citrus tree inside. */
final class CopperGardens extends CrownSculpture {
	private static final Block VERDIGRIS=CUT_COPPER.waxed().oxidized();
	private static final Block JADE=CUT_COPPER.waxed().weathered();
	private static final Block BRONZE=CUT_COPPER.waxed().exposed();
	private static final Block COPPER=CUT_COPPER.waxed().unaffected();
	private static final int X=65;

	CopperGardens(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(27,-53,85,50)) return;
		for (int z=-41;z<40;z+=20) {
			for (int s:SIDES) {
				int x=X+s*6;
				c.box(x-2,1,z-2,x+2,27,z+2,CUT_SANDSTONE);
				for (int t:SIDES) c.box(x+t*2,3,z,x+t*2,24,z,QUARTZ_PILLAR);
				for (int y:new int[]{2,11,24,26}) c.box(x-3,y,z-3,x+3,y+1,z+3,y==11?BRONZE:QUARTZ_BRICKS);
				if (z<39) {
					arch(x,14,z+10,10,true,SMOOTH_QUARTZ);
					c.box(x,25,z,x,27,z+20,CUT_SANDSTONE);
					c.box(x+s,26,z,x+s,28,z+20,BRONZE);
				}
			}
			if (z<39) {
				arch(X,19,z,6,false,QUARTZ_BRICKS);
				c.box(X-7,27,z,X+7,29,z+20,SMOOTH_SANDSTONE);
			}
		}
		for (int s:SIDES) {
			for (int z=18;z<37;z++) {
				int x=X+s*6;
				c.box(x-s,30,z,x,31,z,QUARTZ_BRICKS);
				if (z%7==0) citrus(x,31,z,4);
				else if (z%7==1) c.put(x,32,z,LANTERN);
				else c.put(x,32,z,OAK_LEAVES);
			}
			// Solid marble knees between the glasshouse and the main palace.
			for (int i=0;i<=26;i++) {
				int x=27+i;
				int y=48+(i-15)*(i-15)/16;
				c.box(x,y-4,9*s,x,y,9*s,SMOOTH_QUARTZ);
				c.box(x,y+1,9*s-1,x,y+1,9*s+1,BRONZE);
				c.put(x,y-4,10*s,QUARTZ_SLAB);
			}
		}
		glasshouse();
		for (int z=-15;z<=38;z++) {
			c.box(X-2,30,z,X+2,33,z,AIR);
			c.box(X-2,29,z,X+2,29,z,z%6==0?BRONZE:SMOOTH_QUARTZ);
		}
		for (int j=1;j<=21;j++) {
			int z=-15-j;
			c.box(X-3,30,z,X+3,29+j,z,QUARTZ_BRICKS);
			c.box(X-2,30+j,z,X+2,34+j,z,AIR);
			for (int x=X-2;x<=X+2;x++) c.stair(x,29+j,z,QUARTZ_STAIRS,Direction.NORTH);
			for (int s:SIDES) {
				int x=X+s*3;
				c.box(x,30+j,z,x,31+j,z,BRONZE);
				if (j%5==0) c.put(x,32+j,z,LANTERN);
			}
		}
		c.box(X-3,49,-47,X+3,50,-37,SMOOTH_SANDSTONE);
		c.box(X-2,51,-47,X+2,55,-37,AIR);
		for (int s:SIDES) c.box(X+s*3,51,-42,X+s*3,51,-37,QUARTZ_BRICKS);
	}

	private void glasshouse() {
		if (!c.near(X-20,-20,X+20,20)) return;
		for (int h=0;h<9;h++) {
			int r=11+h;
			course(X,21+h,0,0,r,h<6?SMOOTH_SANDSTONE:h==6?BRONZE:h==7?DARK_PRISMARINE:QUARTZ_BRICKS);
		}
		for (int i=0;i<12;i++) {
			double theta=(i+.5)*Math.PI/6;
			int x=X+(int)Math.round(15*Math.sin(theta)),z=(int)Math.round(15*Math.cos(theta));
			c.box(x-1,30,z-1,x+1,58,z+1,QUARTZ_PILLAR);
			for (int y:new int[]{31,44,57}) {
				c.box(x-2,y,z-2,x+2,y,z+2,BRONZE);
				c.box(x-1,y+1,z-1,x+1,y+2,z+1,CHISELED_QUARTZ_BLOCK);
			}
			c.box(x,47,z,x,54,z,c.lamp);
			if (i%3==0) citrus(x,32,z,7);
		}
		for (int s:SIDES) {
			citrus(X+s*7,29,-2,10);
			citrus(X+s*6,29,7,5);
		}
		for (int i=0;i<4;i++) {
			course(X,44+i,0,13,17+(i>>1),i==1?COPPER:QUARTZ_BRICKS);
			course(X,58+i,0,13,17+(i>>1),i<2?SMOOTH_SANDSTONE:VERDIGRIS);
		}
		// Drum, flare, convex shoulder and long taper of the cupola.
		for (int h=0;h<=39;h++) {
			int y=62+h;
			int r=h<6?15:h<14?15+(h-5)/2:h<22?19-(h-14)*(h-14)/18:
					Math.max(2,(int)Math.round(16*Math.pow((41-h)/19.0,1.55)));
			Block tile=h<6?c.glass:h<9?VERDIGRIS:h<18?JADE:h<26?BRONZE:COPPER;
			course(X,y,0,Math.max(0,r-2),r,tile);
			for (int i=0;i<12;i++) {
				double a=i*Math.PI/6;
				int x=X+(int)Math.round(r*Math.sin(a)),z=(int)Math.round(r*Math.cos(a));
				c.box(x-1,y,z-1,x+1,y,z+1,h<6?SMOOTH_QUARTZ:BRONZE);
				c.put(x+(int)Math.round(Math.sin(a)),y,z+(int)Math.round(Math.cos(a)),
						h%8==5?c.lamp:h>15?GOLD_BLOCK:CUT_SANDSTONE);
			}
		}
		oval(BRONZE,X,103,0,5,3,5);
		c.box(X,105,0,X,117,0,GOLD_BLOCK);
		oval(c.lamp,X,111,0,2,2,2);
		c.put(X,118,0,END_ROD);
	}

	private void citrus(int x,int floor,int z,int height) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		int y=floor+height;
		c.box(x-1,floor+1,z-1,x+1,floor+1,z+1,CUT_RED_SANDSTONE);
		c.box(x,floor+2,z,x,y,z,STRIPPED_OAK_WOOD);
		int r=height<=5?2:4;
		oval(OAK_LEAVES,x,y,z,r,r-1,r);
		oval(YELLOW_POPLAR_LEAVES,x,y+1,z,r-1,r,r-1);
		for (int s:SIDES) {
			c.put(x+s*r,y-1,z,c.accent);
			c.put(x,y-1,z+s*r,c.lamp);
		}
	}
}
