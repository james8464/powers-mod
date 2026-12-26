package com.powers.power.abilities;

import com.powers.companion.ShadowCalloutRuntime;
import com.powers.companion.ShadowGuard;
import com.powers.PowersMod;
import com.powers.entity.PlayerLikeTarget;
import com.powers.entity.TestActorPowerState;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.PersistentDimensionDiagnostics;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerTargeting;
import com.powers.progression.PowerScalingService;
import com.powers.util.PowerMessages;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import com.powers.util.BoundedEntityCandidates;

/** Applies a temporary dimensional binding used to counter forced travel. */
public class DimensionalAnchorAbility extends Ability {
	// 2 minutes before the anchor fades
	private static final int ANCHOR_TICKS = 2400;
	public static long renewedDeadline(long now, long currentDeadline, int durationTicks) {
		return Math.max(now, currentDeadline) + Math.max(1, durationTicks);
	}
	public static long remainingTicks(long now, long deadline) { return Math.max(0L, deadline - now); }

	public DimensionalAnchorAbility() {
		super(PowersMod.id("dimensional_anchor"),
				Component.translatable("ability.powers.dimensional_anchor"),
				1200, false);
	}

	public static boolean isAnchored(LivingEntity target) {
		return anchorDimension(target) != null;
	}

	public static ResourceKey<Level> anchorDimension(LivingEntity target) {
		String dimensionId;
		if (target instanceof ServerPlayer player) {
			PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
			PlayerPowers.AnchorState anchor = data.dimensionalAnchor();
			if (anchor == null) return null;
			if (anchor.expiresAt() <= player.level().getGameTime()) {
				data.clearDimensionalAnchor();
				return null;
			}
			dimensionId = anchor.dimensionId();
		} else if (target instanceof PlayerLikeTarget) {
			dimensionId = TestActorPowerState.anchorDimensionId(
					target.getUUID(), target.level().getGameTime());
			if (dimensionId == null) return null;
		} else if (BodyProxyManager.isProxy(target)) {
			dimensionId = LocalBodyAnchorRegistry.global().dimensionId(
					target.getUUID(), target.level().getGameTime());
			if (dimensionId == null) return null;
		} else {
			return null;
		}
		Identifier id = Identifier.tryParse(dimensionId);
		if (id != null) {
			ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
			if (target.level().getServer().getLevel(key) != null) return key;
			PersistentDimensionDiagnostics.record("anchor", dimensionId);
		}
		if (target instanceof ServerPlayer player) PlayerPowers.get(player).clearDimensionalAnchor();
		else if (target instanceof PlayerLikeTarget) TestActorPowerState.clearAnchor(target.getUUID());
		else LocalBodyAnchorRegistry.global().remove(target.getUUID());
		return null;
	}

	/** Exact target-owned state used by HUD/commands without maintaining a second anchor clock. */
	public static AnchorSnapshot snapshot(LivingEntity target) {
		ResourceKey<Level> dimension = anchorDimension(target);
		if (dimension == null) return null;
		long deadline = target instanceof ServerPlayer player
				? PlayerPowers.get(player).dimensionalAnchor().expiresAt()
				: target instanceof PlayerLikeTarget ? target.level().getGameTime() + 1L
				: LocalBodyAnchorRegistry.global().deadline(
						target.getUUID(), target.level().getGameTime());
		return new AnchorSnapshot(dimension.identifier().toString(), deadline,
				remainingTicks(target.level().getGameTime(), deadline));
	}

	public record AnchorSnapshot(String dimensionId, long deadline, long remainingTicks) { }

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		LivingEntity target = PowerTargeting.findLivingTarget(player,
				PowerScalingService.range(player, "dimensional_anchor", 32.0));
		if (!anchorable(target)) {
			com.powers.knowledge.MagicAttemptReporter.failure(player, "dimensional_anchor",
					com.powers.knowledge.MagicFailureReason.NO_TARGET);
			PowerMessages.send(player, "ability.powers.no_player_target", 4);
			return false;
		}

		return apply(player, target);
	}

	/** Shared by the Deep Grimoire; the former random power now delegates here. */
	public static boolean apply(ServerPlayer player, LivingEntity target) {
		if (!anchorable(target) || AmethystDampening.isDampened(target)
				|| !com.powers.protection.PowerProtection.mayForceMove(player, target)) {
			if (target instanceof ServerPlayer host && host != player) ShadowCalloutRuntime.anchorAttempt(host);
			PowerMessages.send(player, "amethyst.powers.target_protected", 4);
			return false;
		}
		ControlResistance.Outcome control = ControlResistance.outcome(target);
		ResourceKey<Level> dim = target.level().dimension();
		String dimName = dim.identifier().getPath();
		int duration = ControlResistance.adjustDuration(
				PowerScalingService.duration(player, "dimensional_anchor", ANCHOR_TICKS), control);
		if (duration <= 0 || ShadowGuard.intercept(player, target, ShadowGuard.Threat.ANCHOR)) return false;
		long now = target.level().getGameTime();
		long currentDeadline = target instanceof ServerPlayer targetPlayer
				&& PlayerPowers.get(targetPlayer).dimensionalAnchor() != null
				? PlayerPowers.get(targetPlayer).dimensionalAnchor().expiresAt()
				: BodyProxyManager.isProxy(target)
				? LocalBodyAnchorRegistry.global().deadline(target.getUUID(), now) : now;
		long expiresAt = renewedDeadline(now, currentDeadline, duration);
		if (target instanceof ServerPlayer targetPlayer) {
			PlayerPowers.get(targetPlayer).setDimensionalAnchor(dim.identifier().toString(), expiresAt);
			com.powers.power.artifact.ArtifactGateManager.stabilizeExisting(
					player, targetPlayer.getUUID(), target.position(), duration);
		} else if (BodyProxyManager.isProxy(target)) {
			if (!LocalBodyAnchorRegistry.global().bind(target.getUUID(),
					dim.identifier().toString(), now, duration)) return false;
			expiresAt = LocalBodyAnchorRegistry.global().deadline(target.getUUID(), now);
		} else {
			TestActorPowerState.anchor(target.getUUID(), dim.identifier().toString(), expiresAt);
		}

		ServerLevel targetLevel = (ServerLevel) target.level();
		PowerFx.rune(targetLevel, target.position().add(0, 1.0, 0), 1.6, 0x8A2BE2, 20, 0.5);
		PowerFx.burst(targetLevel, target.position().add(0, 1.5, 0),
				com.powers.PowersParticles.GLYPH, 12, 0.75, 0.05);
		PowerFx.sound(targetLevel, target.position(), SoundEvents.BEACON_ACTIVATE, 0.8f, 1.1f);
		PowerFx.beam(targetLevel, player.getEyePosition(), target.getEyePosition(),
				PowerFx.dust(0x8A2BE2, 0.8F), 18);
		PowerFx.ring(targetLevel, target.position().add(0, 0.08, 0), 4.0, 0x8A2BE2, 28,
				targetLevel.getGameTime() * 0.04);

		if (target instanceof ServerPlayer targetPlayer) {
			PowerMessages.sendImportant(targetPlayer, "ability.powers.anchored", 3, dimName);
			targetPlayer.sendSystemMessage(Component.literal("Dimensional anchor: "
					+ remainingTicks(now, expiresAt) + " ticks remaining"), true);
		}
		PowerMessages.sendImportant(player, "ability.powers.anchor_applied", 3,
				PlayerLikeTarget.username(target), dimName);

		// The visible circle is functional: allied player-like participants inside it
		// receive the same target-owned deadline, with every route still consulting
		// that participant's single authoritative anchor attachment.
		AABB circle = AABB.ofSize(target.position(), 8.0, 4.0, 8.0);
		for (LivingEntity ally : BoundedEntityCandidates.living(targetLevel, circle, 16,
				candidate -> candidate != target && candidate.isAlive() && target.isAlliedTo(candidate)
						&& anchorable(candidate))) {
			if (!com.powers.protection.PowerProtection.mayForceMove(player, ally)
					|| AmethystDampening.isDampened(ally)
					|| ShadowGuard.intercept(player, ally, ShadowGuard.Threat.ANCHOR)) continue;
			if (ally instanceof ServerPlayer allyPlayer) {
				PlayerPowers.AnchorState existing = PlayerPowers.get(allyPlayer).dimensionalAnchor();
				long allyDeadline = renewedDeadline(now,
						existing == null ? now : existing.expiresAt(), duration);
				PlayerPowers.get(allyPlayer).setDimensionalAnchor(dim.identifier().toString(), allyDeadline);
				allyPlayer.sendSystemMessage(Component.literal("Group anchor: "
						+ remainingTicks(now, allyDeadline) + " ticks remaining"), true);
			} else if (BodyProxyManager.isProxy(ally)) {
				LocalBodyAnchorRegistry.global().bind(ally.getUUID(),
						dim.identifier().toString(), now, duration);
			} else {
				TestActorPowerState.anchor(ally.getUUID(), dim.identifier().toString(), expiresAt);
			}
			PowerFx.beam(targetLevel, target.getEyePosition(), ally.getEyePosition(),
					PowerFx.dust(0x8A2BE2, 0.7F), 10);
		}

		return true;
	}

	private static boolean anchorable(LivingEntity target) {
		if (target == null) return false;
		boolean loadedBody = target.level() instanceof ServerLevel level
				&& DimensionalStabilizationRules.localBody(
						com.powers.util.LoadedChunks.contains(level, target.blockPosition()),
						BodyProxyManager.isProxy(target));
		return PlayerLikeTarget.isCompatible(target) || loadedBody;
	}
}
