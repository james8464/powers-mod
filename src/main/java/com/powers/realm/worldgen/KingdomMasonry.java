package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Coursed finishes for the kingdoms. Keep dressed trim, timber, painted clay, cut stone details
 * and every directional state intact. Adjacent faces share one weather line at corners. */
final class KingdomMasonry {
	private KingdomMasonry() {}

	private static final Block VERDIGRIS = Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block OLD_COPPER = Blocks.CUT_COPPER.waxed().weathered();

	static RealmLandscape.Painter finish(int city,RealmLandscape.Painter target) {
		return (x,y,z,state) -> target.set(x,y,z,y<=0 ? state : shade(city,x,y,z,state));
	}

	static BlockState shade(int city,int x,int y,int z,BlockState state) {
		Block block=state.getBlock();
		boolean brick=block==Blocks.STONE_BRICKS;
		boolean lime=block==Blocks.CALCITE || block==Blocks.QUARTZ_BRICKS;
		boolean tuff=block==Blocks.TUFF_BRICKS;
		boolean sandstone=block==Blocks.SMOOTH_SANDSTONE;
		boolean slate=block==Blocks.DEEPSLATE_TILES;
		if (!(brick || lime || tuff || sandstone || slate || block==VERDIGRIS)) return state;

		// A sloping transition across several courses. The second field follows the wall up
		// without scattering individual contrasting blocks across an otherwise even surface.
		double bank=RealmLandscape.noise(x+city*37,z,9);
		double wash=RealmLandscape.noise(x+city*37+(y>>2),z-(y>>1),5);
		int tone=StoneAtlas.tone(x+city*11,2*y,z);
		double course=y+3*bank+wash+(tone-3)*.45;
		Block out=block;
		if (brick) {
			if (tone==0 && city!=3 && city!=6) out=Blocks.DEEPSLATE_BRICKS;
			else if (course<2 && (city==3 || city==6)) out=Blocks.MOSSY_STONE_BRICKS;
			else if (course<4) out=Blocks.TUFF_BRICKS;
			else if (course<9 && wash<.12) out=Blocks.CRACKED_STONE_BRICKS;
			else if (course>31 && wash>.32) out=Blocks.ANDESITE;
		} else if (lime) {
			if (course<3) out=city==1 || city==2 ? Blocks.CUT_SANDSTONE : Blocks.POLISHED_DIORITE;
			else if (course<11 && wash<.48) out=Blocks.CALCITE;
			else if (course>25 && wash>.13 || course>48) out=Blocks.SMOOTH_QUARTZ;
		} else if (sandstone) {
			if (course<4) out=Blocks.SANDSTONE;
			else if (wash<-.45 && course<22) out=Blocks.CUT_SANDSTONE;
		} else if (tuff) {
			if (course<3) out=Blocks.TUFF;
			else if (wash>.42 && course>7) out=Blocks.POLISHED_TUFF;
		} else if (slate) {
			if (course<4 || wash<-.52) out=Blocks.DEEPSLATE_BRICKS;
		} else if (wash+bank*.35<-.55) out=OLD_COPPER;
		return out==block ? state : out.defaultBlockState();
	}
}
