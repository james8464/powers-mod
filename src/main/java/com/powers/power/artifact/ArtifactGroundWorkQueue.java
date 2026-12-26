package com.powers.power.artifact;

import com.powers.force.ForceGrowth;
import com.powers.force.LivingForceKind;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.ArtifactWeaponManager;
import com.powers.util.FairOwnerWorkQueue;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** Bounded queued block conversion used by both artifact ground rites. */
public final class ArtifactGroundWorkQueue {
	private static final int MAX_QUEUED = 4_096;
	private static final int MAX_PER_TICK = 64;
	private static final FairOwnerWorkQueue<Work> QUEUE =
			new FairOwnerWorkQueue<>(MAX_QUEUED, Work::ownerId);

	private record Work(UUID ownerId, ResourceKey<Level> dimension, BlockPos position,
			ArtifactDominionRules.Binding binding) {
	}

	private ArtifactGroundWorkQueue() {
	}

	public static int enqueueDisc(ServerPlayer player, ArtifactAlignment alignment, int radius) {
		return enqueueDisc(player, ArtifactDominionRules.Binding.direct(alignment), radius);
	}

	static int enqueueDisc(ServerPlayer player, ArtifactDominionRules.Binding binding, int radius) {
		int accepted = 0;
		BlockPos origin = player.blockPosition().below();
		for (int dx = -radius; dx <= radius && QUEUE.size() < MAX_QUEUED; dx++) {
			for (int dz = -radius; dz <= radius && QUEUE.size() < MAX_QUEUED; dz++) {
				if (dx * dx + dz * dz > radius * radius) continue;
				BlockPos ground = findGround((ServerLevel) player.level(), origin.offset(dx, 0, dz));
				if (ground == null) continue;
				if (QUEUE.offer(new Work(player.getUUID(), player.level().dimension(), ground.immutable(),
						binding))) accepted++;
			}
		}
		return accepted;
	}

	public static void tick(MinecraftServer server) {
		for (Work work : QUEUE.pollBatch(MAX_PER_TICK)) {
			ServerPlayer owner = server.getPlayerList().getPlayer(work.ownerId());
			ServerLevel level = server.getLevel(work.dimension());
			if (owner == null || level == null || owner.level() != level
					|| !ArtifactWeaponManager.maySustain(owner, work.binding().source())) continue;
			ForceGrowth.seed(level, owner, work.position(), work.binding().effect() == ArtifactAlignment.DARKNESS
					? LivingForceKind.DARKNESS : LivingForceKind.PURE_LIGHT);
		}
	}

	private static BlockPos findGround(ServerLevel level, BlockPos around) {
		if (!LoadedChunks.contains(level, around)) return null;
		for (int offset = 2; offset >= -5; offset--) {
			BlockPos candidate = around.offset(0, offset, 0);
			if (!level.getBlockState(candidate).isAir()
					&& level.getBlockState(candidate.above()).isAir()) return candidate;
		}
		return null;
	}

	public static void forget(UUID ownerId) {
		QUEUE.removeOwner(ownerId);
	}

	public static void forget(UUID ownerId, ArtifactAlignment alignment) {
		QUEUE.removeOwner(ownerId, work -> work.binding().source() == alignment);
	}

	public static void clear() {
		QUEUE.clear();
	}
}
