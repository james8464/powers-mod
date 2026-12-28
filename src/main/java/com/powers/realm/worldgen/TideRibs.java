package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE_SLAB;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LIGHT;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;

/** A shell-shaped vault above the harbour hall, raised on pairs of sweeping arches
 * that drain into the gardens. A daylight slot separates the outer and inner whorls. */
final class TideRibs extends CrownSculpture {
	private static final Block INK=DARK_PRISMARINE, LIGHT=SMOOTH_QUARTZ;
	private static final Block GREEN=CUT_COPPER.waxed().weathered(), TILE=CUT_COPPER.waxed().oxidized();

	TideRibs(KingdomCanvas c) { super(c); }

	@Override void build() {
		for (int s:SIDES) {
			fin(s,-36,74,49);
			fin(s,-19,s<0?85:66,59);
			fin(s,-3,65,49);
			for (int z=-36;z<-3;z++) {
				int x=68*s;
				c.box(x-2,20,z,x+2,22,z,QUARTZ_BRICKS);
				c.box(x-3,22,z,x+3,22,z,INK);
				c.box(x-3,23,z,x+3,23,z,PRISMARINE_BRICKS);
				c.box(x-3,24,z,x-3,24,z,QUARTZ_SLAB);
				c.box(x+3,24,z,x+3,24,z,QUARTZ_SLAB);
				if (z%8==0) {
					c.box(x-3,24,z,x+3,24,z,QUARTZ_BRICKS);
					c.put(x+3*s,25,z,c.lamp);
				}
			}
		}
		if (!c.near(-55,-46,37,1)) return;
		// The wide opening belongs to the north end, with stepped shell lips on both faces.
		taper(INK,-22,46,-26,6,-35,85,-26,4);
		taper(TILE,18,49,-26,7,16,95,-26,4);
		taper(LIGHT,24,47,-20,3,20,90,-20,2);
		for (int i=0;i<=360;i++) {
			double a=i*Math.PI/96, r=34-i*.08;
			int x=-10+(int)Math.round(r*Math.cos(a)), y=99+(int)Math.round(r*Math.sin(a));
			int depth=13-i/40;
			boolean seam=i<=1 || i%16<2;
			c.box(x-1,y-1,-26-depth,x+1,y+1,-26+depth,INK);
			for (int offset=-2;offset<=2;offset++) {
				int h=x+(int)Math.round(offset*Math.cos(a));
				int v=y+(int)Math.round(offset*Math.sin(a));
				Block stone=seam?LIGHT:offset<0?INK:offset==0?GREEN:TILE;
				c.box(h,v,-26-depth,h,v,-26+depth,stone);
				for (int s:SIDES) {
					int z=-26+depth*s;
					c.box(h,v,z,h,v,z+2*s,offset==0 && !seam?c.lamp:seam?PRISMARINE_BRICKS:LIGHT);
					if (seam) c.put(h,v,z+3*s,SEA_LANTERN);
				}
			}
		}
		// A twist of nacre runs from the last rib to the pearl. A second line of inlaid
		// copper follows it, allowing daylight through the rest of the shell.
		taper(INK,-6,89,-26,2,-3,95,-26,2);
		taper(GREEN,-3,95,-26,2,-8,99,-26,2);
		taper(LIGHT,-5,90,-23,1,-3,96,-23,1);
		taper(LIGHT,-3,96,-23,1,-8,99,-23,1);
		oval(LIGHT,-10,99,-26,5,5,6);
		oval(SEA_LANTERN,-10,99,-20,4,4,3);
	}

	private void fin(int s,int z,int reach,int spring) {
		int x=68*s;
		if (!c.near(s<0?-79:5,z-6,s<0?-5:79,z+6)) return;
		for (int y=1;y<=spring;y++) {
			int w=y<9?6:y<22?4:Math.max(1,5-(y-23)/8);
			int bend=Math.max(0,y-23);
			int u=x-s*bend*bend/119;
			c.box(u-w,y,z-2,u+w,y,z+2,y<=6?INK:y<=12?PRISMARINE_BRICKS:QUARTZ_BRICKS);
			c.box(u-1,y,z-3,u+1,y,z+3,y>12?LIGHT:TILE);
			c.put(u+w*s,y,z,y%12==2?SEA_LANTERN:TILE);
		}
		int dx=(spring-23)*(spring-23)/119;
		for (int i=0;i<=58-dx;i++) {
			int q=58-dx, u=s*(68-dx-i);
			int v=spring+(reach-spring)*i*(2*q-i)/(q*q);
			int w=2+(q-i)*(q-i)/460;
			c.box(u,v-w,z-2,u,v,z+2,QUARTZ_BRICKS);
			c.box(u,v,z-3,u,v+2,z+3,INK);
			c.box(u,v+3,z-2,u,v+3,z+2,TILE);
			for (int side:SIDES) {
				c.put(u,v-w,z+3*side,LIGHT);
				c.put(u,v-w+1,z+3*side,PRISMARINE_BRICKS);
				c.put(u,v+1,z+4*side,i%7==0?c.lamp:GREEN);
			}
			if (i%9==4) {
				c.box(u,v-w-6,z,u,v-w,z,IRON_CHAIN);
				c.box(u-1,v-w-7,z-1,u+1,v-w-7,z+1,DARK_PRISMARINE_SLAB);
				c.put(u,v-w-8,z,c.lamp);
			}
		}
		// Roll the end of the wave down onto the roof, keeping the inside hollow.
		taper(INK,s*10,reach,z,2,s*10,56,z,2);
		taper(LIGHT,s*13,reach-3,z,2,s*13,53,z,1);
	}
}
