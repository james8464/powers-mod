package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Profiles measured from the WorldEdit escarpment selection. A snow line follows the stone beds. */
final class UnionRidge {
	private static final int[] PROFILE=profile();
	private static final Block[] BEDS={Blocks.DEEPSLATE,Blocks.TUFF,Blocks.TUFF,Blocks.STONE,
			Blocks.ANDESITE,Blocks.STONE,Blocks.DIORITE,Blocks.CALCITE};

	private UnionRidge() {}

	private static int[] profile() {
		int[] top=new int[111*39];
		for (int v=0;v<39;v++) for (int u=0;u<111;u++)
			for (int y=52;y>0;y--) if (StoneAtlas.shelf(u,y,v)) {
				top[v*111+u]=y;
				break;
			}
		return top;
	}

	static double relief(int x,int z) {
		int u=Math.abs(Math.floorMod(x+z/2+91,220)-110);
		int v=Math.abs(Math.floorMod(z-x/3+27,76)-38);
		return PROFILE[v*111+u]*.19+noise(x,z,10)*3+noise(x,z,4)*1.7;
	}

	static void stone(KingdomCanvas c,int x,int y,int z,double strata) {
		double fold=noise(x+42,z-37,14)*9+noise(x-6,z,5)*2;
		int bank=(int)Math.round(strata+fold);
		int band=StoneAtlas.tone(x,bank+7,z);
		Block face=BEDS[band];
		if (bank<42 && fold< -2.5) face=Blocks.MOSSY_COBBLESTONE;
		if (bank<64 && noise(x+13,z,17)<-.39) face=Blocks.TUFF;
		int base=bank>84?5:3;
		c.box(x,y-base,z,x,y-1,z,face);
		if (bank>=93) c.put(x,y,z,Blocks.SNOW_BLOCK);
		else if (bank>=79) {
			c.put(x,y,z,band==7?Blocks.CALCITE:Blocks.DIORITE);
			if (fold>0) c.put(x,y+1,z,Blocks.SNOW);
		} else if (bank<35 && fold<0) c.put(x,y,z,Blocks.MOSS_BLOCK);
		else c.put(x,y,z,face);
	}
}
