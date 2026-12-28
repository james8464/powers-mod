package com.powers.realm.worldgen;

import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_WOOD;

/** Elderbough's watch tree and its hanging lamps. */
final class WallOak {
	private WallOak() {}

	static void paint(KingdomLot p) {
		// The watch shelter nestles under a sprawling oak. The outer limbs follow the wall.
		for (int i=0;i<16;i++) {
			int x=-3+i/5;
			p.box(x-3,20+i,-2,x+3,20+i,2,DARK_OAK_WOOD);
			p.box(x-2,20+i,-3,x+2,20+i,3,OAK_WOOD);
		}
		for(int s:CrownLandmarks.SIDES) {
			p.line(-2,25,0,10*s,20,3,DARK_OAK_WOOD);
			p.line(-2,26,1,10*s,20,4,OAK_WOOD);
			p.box(9*s,21,2,9*s,24,4,AZALEA_LEAVES);
		}
		limb(p,0,32,0,-7,44,-2,3);
		limb(p,-7,43,-2,-15,46,0,2);
		limb(p,-7,42,-2,-5,52,-4,2);
		limb(p,0,33,0,7,39,1,3);
		limb(p,5,38,1,12,49,2,2);
		limb(p,8,42,2,16,43,0,1);
		limb(p,0,33,1,-6,39,6,2);
		bough(p,-14,47,0,7,7);
		bough(p,-5,53,-4,9,6);
		bough(p,5,48,-3,8,7);
		bough(p,13,50,2,8,7);
		bough(p,-5,40,6,7,4);
		bough(p,15,44,1,6,5);
		for(int d:new int[]{-15,-9,8,14}) {
			int y=d==-9 ? 38:44;
			p.box(d,y-9,3,d,y+3,3,IRON_CHAIN);
			p.hanging(d,y-10,3);
		}
	}

	private static void limb(KingdomLot p,int x,int y,int z,int u,int h,int v,int r) {
		for(int i=1-r;i<r;i++) for(int j=1-r;j<r;j++)
			p.line(x+i,y,z+j,u+i,h,v+j,i>0 ? OAK_WOOD:DARK_OAK_WOOD);
	}

	private static void bough(KingdomLot p,int x,int y,int z,int a,int b) {
		for (int u=-a;u<=a;u++) for(int v=-b;v<=b;v++) {
			if (!p.near(x+u,z+v,x+u,z+v)) continue;
			double edge=1-u*u/(double)(a*a)-v*v/(double)(b*b);
			if(edge<0) continue;
			int h=(int)(4*Math.sqrt(edge)), rise=(u+v)/4;
			p.box(x+u,y-2-h/2+rise,z+v,x+u,y+h+rise,z+v,edge<.15?OAK_LEAVES:AZALEA_LEAVES);
			if (edge<.27 && v>0 && u%3!=0)
				p.box(x+u,y-5-Math.abs(u%4)+rise,z+v,x+u,y-2+rise,z+v,u<0?FLOWERING_AZALEA_LEAVES:OAK_LEAVES);
		}
	}
}
