package com.powers.realm.worldgen;

import com.powers.force.LivingForceBlock;
import com.powers.force.LivingForceKind;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Applies the local stone and lighting palette only during atlas generation, never to player builds. */
final class RealmMaterials {
	private static final BlockState DIM = Blocks.COPPER_BULB.waxed().oxidized().defaultBlockState()
			.setValue(BlockStateProperties.LIT, true);
	private static final BlockState EMBER = Blocks.COPPER_BULB.waxed().weathered().defaultBlockState()
			.setValue(BlockStateProperties.LIT, true);

	private RealmMaterials() {}

	static RealmLandscape.Painter landscape(RealmAtlas realm, RealmLandscape.Painter painter) {
		if (realm == RealmAtlas.BETWEEN) return painter;
		var stone = LivingForceBlock.terrain(realm == RealmAtlas.DARK ? LivingForceKind.DARKNESS : LivingForceKind.PURE_LIGHT);
		return (x, y, z, state) -> painter.set(x, y, z, terrain(realm, state, stone, y));
	}

	static BlockState terrain(RealmAtlas realm, BlockState state, BlockState stone, int y) {
		if (realm == RealmAtlas.DARK) {
			// The terrain palette uses raw basalt and blackstone for bedrock courses, cliffs and earth.
			if (state.is(Blocks.BASALT) || state.is(Blocks.BLACKSTONE)) return stone;
			return lamp(state, y);
		}
		return realm == RealmAtlas.LIGHT && state.is(Blocks.SEA_LANTERN) ? stone : state;
	}

	static BlockState lamp(BlockState state, int y) {
		if (state.getLightEmission() == 0) return state;
		// The high rose windows keep their backlight. Lower courses guide the eye at levels 4 and 8.
		if (y >= 96 && state.is(Blocks.PEARLESCENT_FROGLIGHT)) return state;
		if (state.is(Blocks.PEARLESCENT_FROGLIGHT) || state.is(Blocks.SEA_LANTERN)
				|| state.is(Blocks.OCHRE_FROGLIGHT) || state.is(Blocks.VERDANT_FROGLIGHT)) return y > 70 ? EMBER : DIM;
		if (state.is(Blocks.SHROOMLIGHT) || state.is(Blocks.GLOWSTONE)) return EMBER;
		return state;
	}
}
