package com.powers.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

/** Non-generating chunk-presence checks for server-authoritative validation. */
public final class LoadedChunks {
	private LoadedChunks() {
	}

	public static boolean contains(ServerLevel level, BlockPos pos) {
		return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
	}

	/** Check a finite swept body before requesting any world collision shapes. */
	public static boolean insideWorld(ServerLevel level, AABB area) {
		if (!level.getWorldBorder().isWithinBounds(area) || area.minY < level.getMinY() || area.maxY >= level.getMaxY())
			return false;
		for (int x = (int) Math.floor(area.minX) >> 4; x <= (int) Math.floor(area.maxX) >> 4; x++)
			for (int z = (int) Math.floor(area.minZ) >> 4; z <= (int) Math.floor(area.maxZ) >> 4; z++)
				if (level.getChunkSource().getChunkNow(x, z) == null) return false;
		return true;
	}
}
