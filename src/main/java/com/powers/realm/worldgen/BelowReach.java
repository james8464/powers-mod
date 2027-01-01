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
		BelowCourt.paint(c);
	}
}
