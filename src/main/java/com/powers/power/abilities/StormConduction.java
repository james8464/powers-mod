package com.powers.power.abilities;

import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** A natural strike shares a single pulse with one waiting conductor.
 * Leave the rod's block state, scheduled redstone tick, fire and damage to vanilla. */
public final class StormConduction {
	private static final String RECOVERY = "powers:storm_conduction";
	private static final int REACH = 8;

	private StormConduction() {}

	public static void onRodStrike(ServerLevel level, BlockPos rod, LightningBolt bolt) {
		if (bolt.getCause() != null || !level.isThundering() || !LoadedChunks.contains(level, rod)) return;
		var state = level.getBlockState(rod);
		if (!(state.getBlock() instanceof LightningRodBlock) || !state.getValue(LightningRodBlock.POWERED)
				|| PowerProtection.isSafeZone(level, Vec3.atCenterOf(rod)) || AmethystDampening.isDampenedAt(level, rod)) return;
		Vec3 point = Vec3.atCenterOf(rod);
		var candidates = BoundedEntityCandidates.collect(level,
				net.minecraft.world.level.entity.EntityTypeTest.forClass(ServerPlayer.class),
				new AABB(rod).inflate(REACH), 32,
				player -> player.isShiftKeyDown() && player.isHolding(Items.COPPER_INGOT)
						&& player.distanceToSqr(point) <= REACH * REACH && !player.isSpectator(),
				Comparator.comparingDouble((ServerPlayer player) -> player.distanceToSqr(point))
						.thenComparing(ServerPlayer::getUUID));
		for (var player : candidates) {
			if (conduct(player, rod, point)) return;
		}
	}

	private static boolean conduct(ServerPlayer player, BlockPos rod, Vec3 point) {
		ServerLevel level = player.level();
		var data = PlayerPowers.get(player);
		if (data.cooldownReadyAt(RECOVERY) > level.getGameTime() || data.energy() >= data.energyCapacity()
				|| !LightningStrikeAbility.ownsLightning(player) || !MagicUseGate.ongoingAllowed(player)
				|| MindSessionManager.blocksOrdinaryMagic(player.getUUID())
				|| PowerProtection.isSafeZone(level, player.position()) || !PowerProtection.mayRitual(player, level, rod)) return false;
		int rank = SkillSystem.effectiveLevel(player);
		if (rank < 8) return false;
		Vec3 eye = player.getEyePosition();
		boolean unloaded = BlockGetter.traverseBlocks(eye, point, level,
				(world, pos) -> LoadedChunks.contains(world, pos) ? null : Boolean.TRUE, ignored -> Boolean.FALSE);
		if (unloaded || SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), eye, point).isPresent()) return false;
		var hit = level.clip(new ClipContext(eye, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(rod)) return false;
		int before = data.energy();
		if (!data.regenerateEnergy(16 + (rank - 8) * 4)) return false;
		data.setCooldown(RECOVERY, level.getGameTime() + 1200);
		PowersPackets.syncTo(player);
		PowerFx.burst(level, eye.add(0, -.5, 0), ParticleTypes.ELECTRIC_SPARK, 8, .22, .04);
		PowerFx.sound(level, player.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.35F);
		PowerMessages.overlay(player, Component.literal("Storm charge  +" + (data.energy() - before) + " energy"));
		return true;
	}
}
