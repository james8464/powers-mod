package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** The west chain drive links the clock to its repair shop. Local heights above the mirror. */
public final class WestMill {
	private static final int X=-104;
	public static final BlockPos LANDING=Meridian.CENTRE.offset(X+12,0,0);
	public static final BlockPos SOCKET=Meridian.CENTRE.offset(X-8,1,-3);

	private WestMill() {}

	static boolean inside(int x,int z) {
		return Math.abs(x-X)<=30 && Math.abs(z)<=24;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(X-30,-24,-39,24)) return;
		var p=new KingdomLot(c,X,0,0);
		var rim=Blocks.POLISHED_DEEPSLATE;
		var pin=Blocks.CHISELED_COPPER.waxed().exposed();
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.abs(x-X),b=Math.abs(z);
			if (inside(x,z) && a+b<=51) {
				int edge=Math.min(51-a-b,Math.min(30-a,24-b));
				c.box(x,-Math.min(5,edge+1),z,x,-1,z,edge<2?rim:Blocks.BRICKS);
				c.put(x,0,z,edge==0?rim:edge==1?pin:Blocks.POLISHED_GRANITE);
			}
			if(x<X+26 || x>=-38 || b>5) continue;
			int n=Math.floorMod(-x-40,12);
			c.box(x,-2,z,x,-1,z,b==5?rim:Blocks.DARK_OAK_WOOD);
			c.put(x,0,z,b==5?rim:b==4?pin:b==3?Blocks.COPPER_GRATE.waxed().exposed():
					b==0 && n==0?Blocks.OCHRE_FROGLIGHT:Blocks.SPRUCE_PLANKS);
			if(b==5) {
				c.put(x,1,z,n==0?pin:Blocks.DARK_OAK_FENCE);
				if(n==0) c.put(x,2,z,Blocks.LANTERN);
			}
			if(b==4 && n<=4) c.box(x,-5+Math.abs(n-2),z,x,-3,z,rim);
		}
		MeridianFoundry.paint(p);
		MeridianRepairs.paint(p);
		p.put(12,0,0,Blocks.LODESTONE);
		p.put(-8,1,-3,pin);
	}
}
