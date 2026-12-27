package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LAPIS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PURPUR_BLOCK;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.VERDANT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.WARPED_PLANKS;

/** Local coordinates with a hard clip at the owning chunk. The caller translates to world space. */
final class KingdomCanvas {
	private record Palette(Block base, Block wall, Block trim, Block roof, Block accent, Block glass, Block lamp, Block timber) {}
	private static final Palette[] PALETTES = {
			new Palette(DEEPSLATE_BRICKS, DYED_TERRACOTTA.red(), GOLD_BLOCK, RED_NETHER_BRICKS, CONCRETE.red(),
					STAINED_GLASS.red(), SHROOMLIGHT, DARK_OAK_PLANKS),
			new Palette(TUFF_BRICKS, SMOOTH_SANDSTONE, CHISELED_RED_SANDSTONE, CUT_COPPER.waxed().exposed(), DYED_TERRACOTTA.orange(),
					STAINED_GLASS.orange(), OCHRE_FROGLIGHT, OAK_PLANKS),
			new Palette(STONE_BRICKS, SMOOTH_QUARTZ, GOLD_BLOCK, DYED_TERRACOTTA.yellow(), CONCRETE.yellow(),
					STAINED_GLASS.yellow(), OCHRE_FROGLIGHT, BIRCH_PLANKS),
			new Palette(MOSSY_STONE_BRICKS, CALCITE, STRIPPED_OAK_LOG, DARK_PRISMARINE, DYED_TERRACOTTA.lime(),
					STAINED_GLASS.green(), VERDANT_FROGLIGHT, SPRUCE_PLANKS),
			new Palette(PRISMARINE_BRICKS, QUARTZ_BRICKS, DARK_PRISMARINE, CUT_COPPER.waxed().oxidized(), CONCRETE.lightBlue(),
					STAINED_GLASS.lightBlue(), SEA_LANTERN, WARPED_PLANKS),
			new Palette(POLISHED_BLACKSTONE_BRICKS, DYED_TERRACOTTA.blue(), SMOOTH_QUARTZ, CONCRETE.blue(), LAPIS_BLOCK,
					STAINED_GLASS.blue(), SEA_LANTERN, DARK_OAK_PLANKS),
			new Palette(DEEPSLATE_TILES, PURPUR_BLOCK, QUARTZ_PILLAR, DYED_TERRACOTTA.purple(), GLAZED_TERRACOTTA.magenta(),
					STAINED_GLASS.purple(), PEARLESCENT_FROGLIGHT, CHERRY_PLANKS)
	};

	final int index, minX, minZ;
	final Block base, wall, trim, roof, accent, glass, lamp, timber;
	private final RealmLandscape.Painter output;

	KingdomCanvas finished() {
		return new KingdomCanvas(index,minX,minZ,KingdomMasonry.finish(index,output));
	}

	KingdomCanvas(int index, int minX, int minZ, RealmLandscape.Painter output) {
		this.index = index;
		this.minX = minX;
		this.minZ = minZ;
		this.output = output;
		var p = PALETTES[index];
		base = p.base; wall = p.wall; trim = p.trim; roof = p.roof;
		accent = p.accent; glass = p.glass; lamp = p.lamp; timber = p.timber;
	}

	boolean near(int x1, int z1, int x2, int z2) {
		return x1 <= minX + 15 && x2 >= minX && z1 <= minZ + 15 && z2 >= minZ;
	}

	void put(int x, int y, int z, Block block) {
		if ((x - minX | z - minZ) >>> 4 != 0) return;
		state(x, y, z, block.defaultBlockState());
	}

	void state(int x, int y, int z, BlockState block) {
		if ((x - minX | z - minZ) >>> 4 != 0) return;
		if (block.getBlock() instanceof LeavesBlock) block = block.setValue(LeavesBlock.PERSISTENT, true);
		output.set(x, y, z, block);
	}

	void stair(int x, int y, int z, Block block, Direction facing) {
		state(x, y, z, block.defaultBlockState().setValue(StairBlock.FACING, facing));
	}

	void box(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		int l = Math.max(minX, Math.min(x1, x2)), r = Math.min(minX + 15, Math.max(x1, x2));
		int n = Math.max(minZ, Math.min(z1, z2)), s = Math.min(minZ + 15, Math.max(z1, z2));
		if (l > r || n > s) return;
		int bottom = Math.min(y1, y2), top = Math.max(y1, y2);
		var state = block.defaultBlockState();
		if (block instanceof LeavesBlock) state = state.setValue(LeavesBlock.PERSISTENT, true);
		for (int x = l; x <= r; x++) for (int z = n; z <= s; z++)
			for (int y = bottom; y <= top; y++) output.set(x, y, z, state);
	}

	void line(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		if (!near(Math.min(x1,x2), Math.min(z1,z2), Math.max(x1,x2), Math.max(z1,z2))) return;
		int len = Math.max(1, Math.max(Math.abs(x1 - x2), Math.max(Math.abs(y1 - y2), Math.abs(z1 - z2))));
		for (int i = 0; i <= len; i++) {
			double t = (double) i / len;
			put(x1 + (int) Math.round((x2-x1)*t), y1 + (int) Math.round((y2-y1)*t),
					z1 + (int) Math.round((z2-z1)*t), block);
		}
	}
}
