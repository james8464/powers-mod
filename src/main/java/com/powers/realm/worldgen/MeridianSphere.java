package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF;

/** The roof is the bearing of a brass astronomical instrument.
 * Its polar axis is tilted to the west, the equatorial ring lies perpendicular to it. */
final class MeridianSphere extends CrownSculpture {
	private static final Block INK=POLISHED_BLACKSTONE_BRICKS;
	private static final Block BRASS=CUT_COPPER.waxed().exposed();
	private static final Block GILT=CUT_COPPER.waxed().unaffected();
	private static final int Y=106, Z=-1;
	private static final int[][] ROSES={{-61,-44,73},{-60,-15,55},{60,-34,64}};

	MeridianSphere(KingdomCanvas c) { super(c); }

	@Override void build() {
		for (int[] p:ROSES) foundation(p[0],p[1],p[2]);
		if (!c.near(-36,-39,36,38)) return;
		// A drum sits astride the roof ridge, with a stepped shoulder supporting each pivot.
		for (int x=-13;x<=13;x++) {
			int d=chord(13,x);
			c.box(x,72-Math.abs(x),Z-d,x,74,Z+d,DEEPSLATE_TILES);
		}
		for (int i=0;i<6;i++) course(0,75+i,Z,0,16-i,i==0 || i==5?BRASS:i==1?ANDESITE:INK);
		for (int s:SIDES) {
			taper(DEEPSLATE_BRICKS,s*13,65,Z,4,s*26,93,Z,2);
			taper(POLISHED_ANDESITE,s*16,66,Z,2,s*29,92,Z,1);
			taper(DEEPSLATE_TILES,0,72,Z+s*12,4,0,104,Z+s*25,2);
			taper(BRASS,0,77,Z+s*10,2,0,106,Z+s*23,1);
		}
		// Three graduated scales. The third plane intersects the other two at the polar axis.
		for (int i=0;i<240;i++) {
			double angle=i*Math.PI/120, a=Math.cos(angle), b=Math.sin(angle);
			int x=round(27*a), y=round(27*b);
			c.box(x-1,Y+y-1,Z-1,x+1,Y+y+1,Z+1,INK);
			c.box(x,Y+y,Z-2,x,Y+y,Z+2,GILT);
			if (i%5==0) {
				int r=i%20==0?4:2;
				c.line(x,Y+y,Z+2,round((27-r)*a),Y+round((27-r)*b),Z+2,i%20==0?GOLD_BLOCK:BRASS);
			}
			x=round(22*a);
			int z=round(24*b);
			y=round(9*a);
			c.box(x-1,Y+y-1,Z+z-1,x+1,Y+y+1,Z+z+1,BRASS);
			c.box(x,Y+y,Z+z,x,Y+y+2,Z+z,i%20==0?SEA_LANTERN:GOLD_BLOCK);
			x=round(-7*a);
			y=round(17*a);
			z=round(18*b);
			c.box(x,Y+y-1,Z+z-1,x,Y+y+1,Z+z+1,i%20==0?SEA_LANTERN:GILT);
		}
		taper(GOLD_BLOCK,-11,133,Z,1,11,79,Z,1);
		// A four-pointed ice star, large enough to read through the meridian from the bridge.
		for (int s:SIDES) {
			taper(STAINED_GLASS.lightBlue(),0,Y,Z,4,0,Y+s*14,Z,0);
			taper(STAINED_GLASS.blue(),0,Y,Z,5,s*15,Y,Z,0);
			taper(SEA_LANTERN,0,Y,Z,2,0,Y+s*12,Z,0);
			taper(SEA_LANTERN,0,Y,Z,2,s*12,Y,Z,0);
			oval(BRASS,0,Y,Z+s*24,3,3,2);
			oval(SEA_LANTERN,0,Y,Z+s*26,1,1,1);
			oval(GILT,27*s,Y,Z,3,3,3);
			oval(SEA_LANTERN,27*s,Y,Z+3,1,1,1);
			oval(GOLD_BLOCK,-11*s,Y+27*s,Z,2,2,2);
		}
		oval(SEA_LANTERN,0,Y,Z,3,3,3);
	}

	private static int round(double value) { return (int)Math.round(value); }

	// The stone bearings are driven down into the exposed rock, taller on the windward side.
	private void foundation(int x,int z,int h) {
		int s=Integer.signum(x);
		if (!c.near(Math.min(0,x)-17,z-13,Math.max(0,x)+17,z+13)) return;
		for (int y=1;y<=h;y++) {
			int r=Math.max(4,10-y/10);
			course(x,y,z,Math.max(0,r-3),r,y<=18?TUFF:y<h-8?DEEPSLATE_BRICKS:INK);
		}
		for (int side:SIDES) {
			taper(POLISHED_BASALT,x+s*12,3,z+side*6,3,x+s*5,h-5,z+side*3,1);
			taper(POLISHED_ANDESITE,x+s*14,2,z+side*7,1,x+s*6,h-6,z+side*4,0);
			for (int a=0;a<2;a++) {
				int y=h-32+a*13;
				taper(INK,x,y,z+side*3,2,34*s,36+a*10,z+side*3,2);
				taper(POLISHED_ANDESITE,x,y+2,z+side*3,1,34*s,38+a*10,z+side*3,1);
			}
		}
		course(x,h,z,0,6,BRASS);
		course(x,h+1,z,0,7,SNOW_BLOCK);
		for (int i=0;i<22;i++) {
			int r=Math.max(1,6-i/3);
			course(x,h+i+2,z,0,r,i==12?BRASS:DEEPSLATE_TILES);
			c.put(x,h+i+2,z+r,i%6==5?SEA_LANTERN:POLISHED_BASALT);
		}
		c.put(x,h+24,z,END_ROD);
	}
}
