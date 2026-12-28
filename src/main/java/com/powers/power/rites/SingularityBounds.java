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
		return LoadedChunks.insideWorld(level, area);
	}

	static boolean permitted(ServerLevel level, ServerPlayer owner, Vec3 center) {
		var pos = BlockPos.containing(center);
		return !MiddleworldOutpostManager.protects(level) && LoadedChunks.contains(level, pos)
				&& level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level, center)
				&& PowerProtection.mayRitual(owner, level, pos) && !AmethystDampening.isDampenedAt(level, pos);
	}
}
