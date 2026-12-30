package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** One folded sheet over the Still Sea. The front and the back both face the seven stones. */
public final class SevenPrisms {
	private SevenPrisms() {}

	private static final Block INK=Blocks.DYED_TERRACOTTA.blue();
	private static final Block RIM=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block BRASS=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block LIGHT=Blocks.SEA_LANTERN;
	private static final Block[][] RAYS={
			{Blocks.RED_NETHER_BRICKS,Blocks.CONCRETE.red(),Blocks.WOOL.red(),Blocks.WOOL.pink()},
			{Blocks.DYED_TERRACOTTA.red(),Blocks.CONCRETE.orange(),Blocks.WOOL.orange(),Blocks.WOOL.yellow()},
			{Blocks.DYED_TERRACOTTA.orange(),Blocks.CONCRETE.yellow(),Blocks.WOOL.yellow(),Blocks.END_STONE_BRICKS},
			{Blocks.DYED_TERRACOTTA.green(),Blocks.MOSS_BLOCK,Blocks.WOOL.lime(),Blocks.END_STONE},
			{Blocks.CONCRETE.cyan(),Blocks.CONCRETE.lightBlue(),Blocks.WOOL.lightBlue(),Blocks.PACKED_ICE},
			{Blocks.CONCRETE.blue(),Blocks.DYED_TERRACOTTA.blue(),Blocks.WOOL.blue(),Blocks.WOOL.lightBlue()},
			{Blocks.DYED_TERRACOTTA.purple(),Blocks.CONCRETE.purple(),Blocks.WOOL.magenta(),Blocks.WOOL.pink()}
	};

	private static final String[] CUT={
			"   2333331   ",
			" 23*43222331 ",
			"3444332111120",
			" 12221100000 ",
			"   1100000   "
	};

	/** Verify the original face, including its reversed twin below the mirror. */
	public static boolean matchesFacet(BlockPos pos,BlockState state) {
		int y=pos.getY();
		if (pos.getX()!=70 || y<18 || y>111) return false;
		int u=pos.getZ()-928;
		if (u<4 || u>16) return false;
		var expected=pixel(2,u,y<StillSea.PLANE?40-y:y-89);
		return expected!=null && state.is(expected);
	}

	static void column(RealmLandscape land,int x,int z) {
		int u=z-928, layer=Math.abs(x-72);
		if (layer>2 || Math.abs(u)>22) return;
		for (int v=-22;v<=22;v++) {
			Block block=pixel(layer, u, v);
			if (block==null) continue;
			land.put(x,89+v,z,block);
			land.put(x,40-v,z,block);
		}
	}

	// u increases to the reader's right when walking east from the dive.
	private static Block pixel(int layer,int u,int v) {
		int w=Math.abs(u), h=Math.abs(v), edge=Math.max(Math.max(w,h),w+h-18);
		if (edge>22) return null;
		int index=3-Math.clamp(Math.round(v/6f),-3,3);
		int y=v-(3-index)*6;
		Block[] ray=RAYS[index];
		if (layer==0) {
			if (edge==22) return INK;
			if (edge==21) return RIM;
			if (w+h>=36 || w==20 && h<=15 || h==20 && w<=15) return Blocks.CHISELED_SANDSTONE;
			return h+w>28 ? Blocks.SMOOTH_SANDSTONE : Blocks.SMOOTH_QUARTZ;
		}
		if (edge==22) return w==h || Math.min(w,h)==0 ? LIGHT : BRASS;
		if (edge==21 && layer==1 && (w+h>=34 || w+h<=25)) return RIM;
		if (layer==1 && (w==19 && h==15 || h==19 && w==15)) return LIGHT;
		// Facets stand proud of a dark key line. The same colour runs back to the clasp.
		if (u>=4 && u<=16 && Math.abs(y)<=2) {
			char ch=CUT[2-y].charAt(u-4);
			if (ch!=' ') return layer==1 ? INK : ch=='*' ? LIGHT : ray[Math.min(3,ch-'0')];
		}
		if (layer==2) return null;
		if (u>=-7 && u<=4) {
			int reach=Math.clamp(u+6,0,9);
			for (int i=-3;i<=3;i++) {
				int level=Math.round(i*(3+reach/3f));
				if (v==level) return RAYS[3-i][2];
			}
		}
		return clasp(u+10,v);
	}

	private static Block clasp(int x,int y) {
		int w=Math.abs(x), h=Math.abs(y), d=w*2+h;
		// An eight-point star at each end of the spindle.
		if (w+Math.abs(h-17)<=2) return w==0 && h==17 ? LIGHT : BRASS;
		if (d<=14) {
			if (d>=13) return INK;
			if (d>=11) return BRASS;
			if (w==0 || h==0 || d<=4) return LIGHT;
			return RAYS[Math.clamp(3-Math.round(y/3f),0,6)][x>0 ? 1 : 2];
		}
		if (d==17 || d==18 && h<4) return RIM;
		if (w==8 && h==0) return LIGHT;
		return null;
	}
}
