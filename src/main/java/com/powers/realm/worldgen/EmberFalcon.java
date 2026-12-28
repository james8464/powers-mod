package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;

/** A carved red kite taking flight from the keep, with individually swept primary feathers. */
final class EmberFalcon extends CrownSculpture {
	private static final Block SHADE=RED_NETHER_BRICKS, RED=DYED_TERRACOTTA.red(), EDGE=RED_SANDSTONE;
	private static final Block HONEY=GOLD_BLOCK, CREAM=SMOOTH_SANDSTONE;

	EmberFalcon(KingdomCanvas c) { super(c); }

	@Override void build() {
		for (int s:SIDES) gallery(s);
		if (!c.near(-76,-42,76,23)) return;
		// The ridge is saddled by two curved timber knees beneath a banded stone perch.
		for (int s:SIDES) {
			taper(DARK_OAK_WOOD,s*18,45,-7,3,s*7,71,-7,2);
			taper(STONE_BRICKS,s*18,44,-7,2,s*8,61,-7,2);
			taper(DARK_OAK_WOOD,s*7,61,-7,2,s*7,71,-7,2);
			for (int i=0;i<5;i++) {
				int x=s*(2+i*2);
				taper(i==0?EDGE:SHADE,x,84,-11,3,x+s*7,57+i*3,-38,1);
				taper(RED,x,84,-10,2,x+s*7,59+i*3,-38,0);
			}
			wing(s);
		}
		for (int h=62;h<72;h++) course(0,h,-7,0,h<68?7:h-61,h==70?HONEY:POLISHED_TUFF);
		oval(SHADE,0,87,-7,12,14,12);
		oval(RED,0,89,-3,11,14,12);
		oval(EDGE,0,88,2,9,11,9);
		for (int s:SIDES) {
			taper(RED,s*8,87,-4,4,s*5,76,-6,3);
			taper(HONEY,s*5,76,-6,2,s*6,73,-1,1);
			for (int k=-1;k<=1;k++) {
				taper(HONEY,s*6,73,-2,1,s*(6+k*2),71,2,0);
				c.put(s*(6+k*2),71,1,HONEY);
			}
			for (int i=0;i<3;i++) taper(CREAM,0,82+4*i,11,1,s*7,86+i*4,7,1);
		}
		// The head turns west. A pale feather collar separates it from the breast.
		taper(CREAM,0,95,2,7,-4,105,8,7);
		oval(CALCITE,-5,106,8,8,8,8);
		for (int i=0;i<3;i++) taper(CALCITE,-2,109-i*4,3,2,6,111-i*5,-1,0);
		oval(HONEY,-11,105,14,5,3,4);
		taper(EDGE,-13,105,15,2,-14,101,17,0);
		oval(POLISHED_BLACKSTONE,-5,107,15,2,2,1);
		c.put(-6,108,16,c.lamp);
		taper(CREAM,-10,108,14,1,-1,111,14,1);
		oval(POLISHED_BLACKSTONE,-12,107,7,1,2,2);
		c.put(-13,108,8,c.lamp);
	}

	private void wing(int s) {
		int lift=s<0?0:9;
		if (!c.near(s<0?-76:0,-34,s<0?0:76,6)) return;
		// Each blade curves at its own elbow. Separate tips let sky pass through the silhouette.
		for (int i=0;i<10;i++) {
			int a=10+i*3, b=23+i*3, u=b+12+i, v=78+i*5+lift;
			int low=82+i*3+lift, z=-10-i;
			taper(SHADE,s*a,91+i*2+lift,z,4,s*b,low,z-2,3);
			taper(SHADE,s*b,low,z-2,3,s*u,v,z-10,1);
			taper(RED,s*a,92+i*2+lift,z+3,3,s*b,low+1,z+1,2);
			taper(i<3?RED:EDGE,s*b,low+1,z+1,2,s*u,v+1,z-9,0);
			taper(HONEY,s*(a+2),91+i*2+lift,z+5,1,s*(b+3),low+3,z+2,0);
		}
		taper(RED,s*7,92,-5,6,s*31,111+lift,-11,5);
		taper(RED,s*31,111+lift,-11,5,s*47,111+lift,-18,3);
		taper(EDGE,s*8,95,0,3,s*30,113+lift,-7,2);
		taper(CREAM,s*8,96,2,1,s*30,114+lift,-5,1);
		taper(CREAM,s*30,114+lift,-5,1,s*49,113+lift,-15,1);
	}

	private void gallery(int s) {
		if (!c.near(s<0?-64:12,-62,s<0?-12:64,-48)) return;
		for (int j=0;j<2;j++) {
			int x=s*(26+j*24);
			arch(x,29,-57,12,false,STONE_BRICKS);
			arch(x,29,-53,12,false,POLISHED_TUFF);
			for (int i=-12;i<=12;i++) {
				int u=x+s*i, h=30+chord(12,i);
				c.box(u,h,-56,u,44,-54,CALCITE);
				c.box(u,44,-58,u,45,-52,STONE_BRICKS);
				c.box(u,46,-58,u,46,-52,DARK_OAK_PLANKS);
				c.box(u,47,-52,u,47,-52,RED_NETHER_BRICKS);
				c.box(u,47,-58,u,47,-58,RED_NETHER_BRICKS);
				if (i%4==0) {
					c.box(u,48,-52,u,49,-52,STONE_BRICKS);
					c.box(u,48,-58,u,49,-58,STONE_BRICKS);
				}
			}
		}
		post(38*s,-55,0,46,STONE_BRICKS);
	}
}
