package com.powers.power.rites;

import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtection;
import com.powers.realm.MiddleworldOutpostManager;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Swept volumes must stay inside the border and already loaded terrain, even across chunk corners. */
final class SingularityBounds {
	private SingularityBounds() {}

	static boolean loaded(ServerLevel level, Vec3 from, Vec3 to) {
		return loaded(level, new AABB(from, to).inflate(.01));
	}

	static boolean loaded(ServerLevel level, AABB area) {
		if (!level.getWorldBorder().isWithinBounds(area) || area.minY < level.getMinY() || area.maxY >= level.getMaxY())
			return false;
		for (int x = (int) Math.floor(area.minX) >> 4; x <= (int) Math.floor(area.maxX) >> 4; x++)
			for (int z = (int) Math.floor(area.minZ) >> 4; z <= (int) Math.floor(area.maxZ) >> 4; z++)
				if (level.getChunkSource().getChunkNow(x, z) == null) return false;
		return true;
	}

	static boolean permitted(ServerLevel level, ServerPlayer owner, Vec3 center) {
		var pos = BlockPos.containing(center);
		return !MiddleworldOutpostManager.protects(level) && LoadedChunks.contains(level, pos)
				&& level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level, center)
				&& PowerProtection.mayRitual(owner, level, pos) && !AmethystDampening.isDampenedAt(level, pos);
	}
}
