package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Paint only the owning tile in memory. Checking distant posts must never load those chunks. */
public final class KingdomRoadChecks {
	private KingdomRoadChecks() {}

	public static void check(GameTestHelper h, BlockPos feet, ColourKingdom kingdom, boolean guard) {
		int dx = feet.getX() - kingdom.x(), dz = feet.getZ() - kingdom.z();
		var bench = feet.offset(Math.abs(dx) == 6 ? Integer.signum(dx) : 0, 0, Math.abs(dz) == 6 ? Integer.signum(dz) : 0);
		var column = new BlockState[]{Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(),
				Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState()};
		new RealmLandscape(RealmAtlas.BETWEEN, feet.getX() & ~15, feet.getZ() & ~15, (x, y, z, state) -> {
			int i = y - feet.getY() + 1;
			if (x == feet.getX() && z == feet.getZ() && i >= 0 && i < 3) column[i] = state;
			if (x == bench.getX() && z == bench.getZ() && i == 1) column[3] = state;
		}, Blocks.SEA_LANTERN).paint();
		h.assertTrue(column[0].isSolidRender() && column[1].isAir() && column[2].isAir(),
				"Guard or trader would be unable to stand at " + feet);
		if (!guard) h.assertTrue(column[3].is(switch (kingdom) {
			case RED -> Blocks.GRINDSTONE;
			case ORANGE -> Blocks.LOOM;
			case YELLOW -> Blocks.COMPOSTER;
			case GREEN -> Blocks.FLETCHING_TABLE;
			case BLUE -> Blocks.BARREL;
			case INDIGO -> Blocks.CARTOGRAPHY_TABLE;
			case VIOLET -> Blocks.BREWING_STAND;
		}), "Missing " + kingdom + " trade station at " + bench);
	}
}
