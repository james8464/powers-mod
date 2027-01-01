package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A lava lake between two old basalt flows, west of the builders' yard. */
final class BelowReach {
	private BelowReach() {}

	static void paint(KingdomCanvas yard) {
		var c=new KingdomCanvas(1,yard.minX+20,yard.minZ-20,(x,y,z,b)->yard.state(x-20,y,z+20,b));
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			double seam=noise(x,z,13), rubble=noise(x+71,z,4);
			double r=Math.hypot(x,(z+20)*.93)+seam*7+rubble*2;
			if(r>=85) continue;
			int cliff=(int)Math.max(0,(r-60)*1.12);
			int roof=Math.clamp((int)(65+seam*5+rubble*3-cliff),41,68);
			int floor=Math.clamp((int)(17+cliff*1.14+noise(z,x,9)*5+rubble*2),16,roof-2);
			c.box(x,16,z,x,floor,z,rubble>.55?Blocks.MAGMA_BLOCK:cliff<9?Blocks.NETHERRACK:Blocks.BASALT);
			if(floor<23) c.box(x,floor+1,z,x,23,z,Blocks.LAVA);
			c.box(x,Math.max(24,floor+1),z,x,roof-1,z,Blocks.AIR);
			c.box(x,roof,z,x,roof+1,z,seam<-.63?Blocks.BLACKSTONE:Blocks.DEEPSLATE);
			if(cliff>1 && seam>.48 && rubble<-.33 && roof>floor+9) {
				int tip=roof-4-(int)(seam*4);
				c.put(x,roof,z,Blocks.SHROOMLIGHT);
				c.box(x,tip+1,z,x,roof-1,z,Blocks.WEEPING_VINES_PLANT);
				c.put(x,tip,z,Blocks.WEEPING_VINES);
			}
			if((x+47)*(x+47)+2*(z+16)*(z+16)<=7 || x==48 && (z==1 || z==5))
				c.box(x,24,z,x,roof-1,z,Blocks.LAVA);
		}
		// Follow the remains of the eastern viaduct. Only its last watch fire survives.
		if (c.near(18,-27,47,11)) {
			spur(c,36,-17,10,8,37,-3);
			spur(c,29,-13,7,6,31,1);
			spur(c,24,3,6,8,34,1);
			beacon(c,36,-17,37);
		}
		// A broken ridge on the bell side, then two lower teeth by the return stone.
		if (c.near(-44,-24,-13,16)) {
			spur(c,-33,-11,11,13,42,4);
			spur(c,-26,-15,7,8,36,2);
			spur(c,-20,7,7,9,31,-2);
		}
		if (c.near(-37,15,39,45)) {
			spur(c,-23,30,14,12,39,-5);
			spur(c,-7,33,7,9,30,1);
			spur(c,21,29,13,14,44,6);
			spur(c,32,31,7,9,33,1);
			beacon(c,-23,30,39);
		}
		BelowCourt.paint(c);
	}

	// The summit is displaced from the foot. Column heights depend only on world
	// position, so a chunk can generate either half of a ridge independently.
	private static void spur(KingdomCanvas c,int cx,int cz,int rx,int rz,int peak,int lean) {
		for (int x=Math.max(cx-rx,c.minX);x<=Math.min(cx+rx,c.minX+15);x++)
			for (int z=Math.max(cz-rz,c.minZ);z<=Math.min(cz+rz,c.minZ+15);z++) {
				int u=x-cx,v=z-cz;
				double width=rx*.82+(u<0?-lean:lean)*.26;
				double d=Math.hypot((u+.12*v)/width,(double)v/rz);
				double chip=noise(x-9,z,3);
				double height=(1-d)*(peak-22)+chip*2.8+noise(z,x,6);
				int top=Math.abs(u)<=1 && Math.abs(v)<=1 ? peak : Math.min(peak-1,22+(int)Math.floor(height));
				if (top<23) continue;
				c.box(x,20,z,x,top,z,chip<-.3?Blocks.BLACKSTONE:Blocks.BASALT);
				if (top<26 && chip>.35) c.put(x,top,z,Blocks.MAGMA_BLOCK);
				if (top>=27 && chip>.38) c.box(x,top-2,z,x,top,z,Blocks.NETHERRACK);
			}
	}

	private static void beacon(KingdomCanvas c,int x,int z,int y) {
		c.box(x-1,y,z-1,x+1,y,z+1,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.put(x,y+1,z,Blocks.SOUL_SOIL);
		c.put(x,y+2,z,Blocks.SOUL_FIRE);
		for (int side:new int[]{-1,1}) {
			c.put(x+side,y+1,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			c.put(x,y+1,z+side,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			c.box(x+side,y-2,z+side,x+side,y+1,z+side,Blocks.POLISHED_BASALT);
			c.put(x+side,y+2,z+side,Blocks.BLACKSTONE_WALL);
			c.put(x+side,y+3,z+side,Blocks.SOUL_LANTERN);
		}
	}
}
