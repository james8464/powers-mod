package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Adjacent blocks share the same damp course, plaster patches and sun-bleached upper stonework.
 * Only solid building materials change. The local grade of a street is its own waterline. */
final class KingdomMasonry {
	private KingdomMasonry() {}

	static RealmLandscape.Painter finish(int city,RealmLandscape.Painter target) {
		return (x,y,z,state) -> target.set(x,y,z,y<=0 ? state : shade(city,x,y,z,state));
	}

	private static final Block CLAY=Blocks.DYED_TERRACOTTA.red();
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block TEAL=Blocks.CUT_COPPER.waxed().oxidized();

	private static BlockState shade(int city,int x,int y,int z,BlockState state) {
		Block block=state.getBlock();
		boolean brick=block==Blocks.STONE_BRICKS || block==Blocks.COBBLESTONE || block==Blocks.ANDESITE;
		boolean pale=block==Blocks.CALCITE || block==Blocks.SMOOTH_QUARTZ || block==Blocks.QUARTZ_BRICKS;
		boolean wood=block==Blocks.SPRUCE_PLANKS || block==Blocks.DARK_OAK_PLANKS;
		if (!brick && !pale && !wood && block!=Blocks.SMOOTH_SANDSTONE && block!=Blocks.TUFF_BRICKS
				&& block!=Blocks.DEEPSLATE_TILES && block!=CLAY && block!=OCHRE && block!=COPPER && block!=TEAL) return state;
		// Broad tilted patches break at a different height on each side of a corner.
		int field=RealmLandscape.hash((x+2*city-(y>>2))>>3,(z+(y>>1))>>3);
		int patch=RealmLandscape.hash((x+(z>>2))>>2,((z+y/3)>>2)+31*(y>>2));
		int grain=RealmLandscape.hash(x+y*17,z-y*3);
		int exposed=(field&15)+(patch&15)+(grain&7);
		int height=y+(patch>>8&7)+(grain>>8&3)-5;
		Block out=block;
		if (brick) {
			if (height<4) out=exposed<13 ? Blocks.MOSSY_COBBLESTONE : exposed<23 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF;
			else if (height<12) out=exposed<14 ? Blocks.TUFF_BRICKS : exposed<19 ? Blocks.CRACKED_STONE_BRICKS : block;
			else if (height<40) out=exposed<10 ? Blocks.CRACKED_STONE_BRICKS : exposed>24 ? Blocks.ANDESITE : block;
			else if (exposed>21) out=height>=66 ? Blocks.POLISHED_ANDESITE : Blocks.STONE;
		} else if (pale) {
			if (height<4) out=city==1 ? Blocks.CUT_SANDSTONE : Blocks.POLISHED_DIORITE;
			else if (height<17 && exposed<19) out=exposed<11 ? Blocks.DIORITE : Blocks.CALCITE;
			else if (exposed<13) out=height<33 ? Blocks.CALCITE : Blocks.QUARTZ_BRICKS;
			else if (height>49 && exposed>24) out=Blocks.SMOOTH_QUARTZ;
		} else if (block==Blocks.SMOOTH_SANDSTONE) {
			if (height<5 || exposed>26) out=Blocks.CUT_SANDSTONE;
			else if (exposed<13) out=Blocks.SANDSTONE;
		} else if (wood) {
			if (exposed<9 || height<5 && exposed<16)
				out=block==Blocks.DARK_OAK_PLANKS ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.STRIPPED_SPRUCE_WOOD;
		} else if (block==Blocks.TUFF_BRICKS) {
			if (exposed<12) out=height<6 ? Blocks.TUFF : Blocks.POLISHED_TUFF;
		} else if (block==Blocks.DEEPSLATE_TILES) {
			if (exposed<16) out=exposed<8 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_BRICKS;
		} else if (block==CLAY) {
			if (height>20 && exposed<16) out=exposed<10 ? Blocks.RED_NETHER_BRICKS : Blocks.MANGROVE_PLANKS;
		} else if (block==OCHRE) {
			if (exposed<12) out=Blocks.STRIPPED_BAMBOO_BLOCK;
		} else if (block==COPPER && exposed<9 || block==TEAL && exposed<14) {
			out=Blocks.CUT_COPPER.waxed().weathered();
		}
		return out.defaultBlockState();
	}
}
