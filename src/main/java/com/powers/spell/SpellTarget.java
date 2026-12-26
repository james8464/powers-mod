package com.powers.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Immutable target captured when a ritual begins, so channel completion cannot jump aim. */
record SpellTarget(UUID entityId, BlockPos blockPos, Vec3 hitPoint, SpellFieldManager.DispelTarget field, boolean available,
		boolean singularity, com.powers.power.rites.Rite focus) {
	SpellTarget(UUID entityId, BlockPos blockPos, Vec3 hitPoint, SpellFieldManager.DispelTarget field,
			boolean available, boolean singularity) {
		this(entityId, blockPos, hitPoint, field, available, singularity, null);
	}
	SpellTarget(UUID entityId, BlockPos blockPos, Vec3 hitPoint, SpellFieldManager.DispelTarget field, boolean available) {
		this(entityId, blockPos, hitPoint, field, available, false);
	}
	boolean unlocked(net.minecraft.server.level.ServerPlayer player) {
		var rite = singularity ? com.powers.power.rites.Rite.HORIZON : focus;
		return rite == null || com.powers.power.rites.RiteCasting.unlocked(player, rite);
	}

	static SpellTarget none() {
		return new SpellTarget(null, null, null, null, true);
	}

	static SpellTarget missing() {
		return new SpellTarget(null, null, null, null, false);
	}

	static SpellTarget entity(LivingEntity target) {
		return target == null ? missing() : new SpellTarget(target.getUUID(), null, null, null, true);
	}

	static SpellTarget block(BlockPos target) {
		return target == null ? missing() : new SpellTarget(null, target.immutable(), null, null, true);
	}

	// Rechecking the block centre at a shallow angle can strike the neighbouring floor tile.
	static SpellTarget surface(BlockHitResult hit) {
		BlockPos block = hit.getBlockPos().immutable();
		Vec3 inside = hit.getLocation().lerp(Vec3.atCenterOf(block), 1.0e-5);
		return new SpellTarget(null, block, inside, null, true);
	}

	static SpellTarget dispel(LivingEntity entity, SpellFieldManager.DispelTarget field) {
		return new SpellTarget(entity == null ? null : entity.getUUID(), null, null, field, entity != null || field != null);
	}
}
