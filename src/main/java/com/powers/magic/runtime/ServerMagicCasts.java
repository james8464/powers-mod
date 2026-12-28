package com.powers.magic.runtime;

import com.powers.PowersSounds;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.knowledge.MagicAttemptReporter;
import com.powers.knowledge.MagicFailureReason;
import com.powers.magic.InteractionContext;
import com.powers.magic.InteractionOutcome;
import com.powers.magic.InteractionResolution;
import com.powers.magic.MagicActionDefinition;
import com.powers.magic.MagicActionId;
import com.powers.magic.MagicOrigin;
import com.powers.magic.MagicSignature;
import com.powers.magic.fx.MagicCastPresentation;
import com.powers.magic.fx.MagicFxEvent;
import com.powers.network.MagicFxPackets;
import com.powers.player.SkillSystem;
import com.powers.progression.PowerScalingService;
import com.powers.util.PowerMessages;
import com.powers.time.TemporalClocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * Minecraft adapter for the pure {@link MagicRuntime}. It derives identity,
 * dimension, position, and time from server state and translates semantic
 * reactions into the existing budgeted audiovisual primitives.
 */
public final class ServerMagicCasts {
	private ServerMagicCasts() {
	}

	/**
	 * Resolves nearby interactions before callers spend energy or start a
	 * cooldown. The supplied ID must come from a server registry, never a packet.
	 */
	public static PreparedMagicCast prepare(ServerPlayer player, String actionId, CastSource source) {
		var registrySnapshot = MagicRuntime.catalogue().snapshot();
		MagicActionDefinition definition = registrySnapshot.definition(new MagicActionId(actionId));
		if (definition == null) {
			throw new IllegalArgumentException("Unregistered server magic action: " + actionId);
		}
		MagicCastContext context = new MagicCastContext(definition, player.getUUID(),
				player.level().dimension().identifier().toString(),
				PresenceAnchor.fixed(player.getX(), player.getY() + 1.0, player.getZ()),
				Math.max(4.0, definition.baseRange()),
				TemporalClocks.world((ServerLevel) player.level()).value(),
				InteractionContext.DEFAULT);
		MagicRuntime runtime = MagicRuntime.global();
		MagicCastPreview preview = runtime.previewCast(context);
		PreparedMagicCast prepared = new PreparedMagicCast(context, preview, source, registrySnapshot,
				source == CastSource.ARTIFACT ? CastPalette.corrupted()
						: CastPalette.themed(definition.significance()) && SkillSystem.hasDarknessTag(player));
		if (!prepared.allowed()) {
			runtime.emitBlockingReactions(preview,
					event -> emitReaction((ServerLevel) player.level(), event));
			PowerMessages.overlay(player,
					Component.translatable("ability.powers.interaction_blocked"));
			MagicAttemptReporter.failure(player, actionId, MagicFailureReason.MAGIC_COLLISION);
		}
		return prepared;
	}

	/** Registers residue and emits the ceremony after successful ability execution. */
	public static MagicPresenceId commit(PreparedMagicCast prepared, ServerPlayer player) {
		if (!prepared.allowed()) throw new IllegalStateException("Blocked magic cannot commit");
		MagicRuntime runtime = MagicRuntime.global();
		ServerLevel reactionLevel = originalLevel(prepared, player);
		runtime.emitReactions(prepared.preview(), event -> emitReaction(reactionLevel, event));
		MagicCastContext completed = prepared.context().rebased(
				player.level().dimension().identifier().toString(),
				PresenceAnchor.fixed(player.getX(), player.getY() + 1.0, player.getZ()),
				TemporalClocks.world((ServerLevel) player.level()).value());
		MagicPresenceId presenceId = runtime.commitCast(completed, prepared.adjustment());
		try {
			emitCast((ServerLevel) player.level(), completed, presenceId, player, prepared);
			MagicAttemptReporter.success(player, completed.definition().id().value());
			return presenceId;
		} catch (RuntimeException failure) {
			runtime.removePresence(presenceId);
			throw failure;
		}
	}

	private static ServerLevel originalLevel(PreparedMagicCast prepared, ServerPlayer player) {
		Identifier dimension = Identifier.tryParse(prepared.context().dimension());
		if (dimension != null) {
			ServerLevel level = player.level().getServer().getLevel(
					ResourceKey.create(Registries.DIMENSION, dimension));
			if (level != null) return level;
		}
		return (ServerLevel) player.level();
	}

	/** Executes gameplay while its resolved multipliers are visible to the scaling service. */
	public static <T> T execute(PreparedMagicCast prepared, Supplier<T> operation) {
		if (!prepared.allowed()) throw new IllegalStateException("Blocked magic cannot execute");
		return CastScalingContext.withSource(prepared.source(),
				() -> CastScalingContext.with(prepared.adjustment(),
						() -> CastPalette.during(prepared.corrupted(), operation)));
	}

	private static void emitCast(ServerLevel level, MagicCastContext cast, MagicPresenceId presenceId,
			ServerPlayer player, PreparedMagicCast prepared) {
		if (MagicCastPresentation.vanillaLightning(cast.definition().id().value())) return;
		CastSource source = prepared.source();
		boolean dark = prepared.corrupted();
		com.powers.network.InvocationCue.send(player, cast.definition(), dark);
		// Even bespoke casts acquire roots at their origin. Never reveal an invisible caster.
		if (dark && !player.isInvisible() && source != CastSource.SPELL
				&& !cast.definition().id().value().equals("invisibility")) {
			double phase = Math.floorMod(cast.definition().signature().glyphSeed(), 360) * Math.PI / 180;
			PowerFx.rune(level, player.position(), 1.2, CastPalette.DARK, 8, phase);
		}
		if (!cast.definition().genericCeremony()) return;
		boolean ranked = cast.definition().origin() == MagicOrigin.INNATE
				&& source.appliesPlayerRank(true);
		var scaled = ranked
				? PowerScalingService.forPlayer(player, cast.definition().id().value())
				: PowerScalingService.unranked(cast.definition().id().value());
		MagicCastPresentation presentation = MagicCastPresentation.forAction(cast.definition(),
				ranked ? SkillSystem.effectiveLevel(player) : 0, scaled.unlockedVariants());
		if (presentation.genericBeatCount() == 0) return;
		MagicSignature signature = cast.definition().signature();
		Vec3 origin = new Vec3(cast.anchor().x(), cast.anchor().y(), cast.anchor().z());
		long eventId = Integer.toUnsignedLong(java.util.Objects.hash(cast.owner(),
				cast.definition().id(), cast.gameTime(), presenceId.value()));
		MagicFxPackets.broadcast(level, MagicFxEvent.cast(eventId, signature.motif(),
				presentation.soundCue(), origin.x, origin.y, origin.z, dark ? CastPalette.DARK : signature.primaryColor(),
				dark ? CastPalette.THORN : signature.secondaryColor(), signature.glyphSeed(), presentation.intensity(),
				presentation.genericBeatCount()));
		if (!MagicCastPresentation.needsGenericSound(cast.definition())) return;
		float volume = 0.45F + presentation.intensity() * 0.12F;
		float pitch = 0.84F + presentation.intensity() * 0.035F
				+ Math.floorMod(signature.glyphSeed(), 7) * 0.01F;
		PowerFx.sound(level, origin, PowersSounds.forCue(presentation.soundCue()), volume, pitch);
	}

	private static void emitReaction(ServerLevel level, MagicReactionEvent event) {
		Vec3 from = new Vec3(event.cast().anchor().x(), event.cast().anchor().y(), event.cast().anchor().z());
		Vec3 to = new Vec3(event.existing().anchor().x(), event.existing().anchor().y(),
				event.existing().anchor().z());
		Vec3 midpoint = from.add(to).scale(0.5);
		var cue = event.resolution().cue();

		// Recasting into your own residual magic is common. Keep the mechanics,
		// but reserve the large clash for different powers and opposing casters.
		if (event.cast().owner().equals(event.existing().owner())
				&& event.cast().definition().id().equals(event.existing().action())
				&& (event.resolution().outcome() == InteractionOutcome.RESONATE
						|| event.resolution().outcome() == InteractionOutcome.AMPLIFY)) {
			MagicReactionEffects.apply(level, event, midpoint, false);
			return;
		}
		// A collision can absorb a ward, push a target or reveal a hidden body.
		// Keep its mechanics and private outcome while omitting the second ceremony.
		if (MagicCastPresentation.vanillaLightning(event.cast().definition().id().value())
				|| MagicCastPresentation.vanillaLightning(event.existing().action().value())) {
			MagicReactionEffects.apply(level, event, midpoint, false);
			announceInteraction(level, event.cast().owner(), event.existing().owner(), event.resolution().outcome());
			return;
		}
		PowerFx.clash(level, from, to, cue.primaryColor(), cue.secondaryColor());
		PowerFx.rune(level, midpoint, 0.7 + cue.intensity() * 0.22, cue.primaryColor(),
				8 + cue.intensity() * 4, Math.floorMod(cue.glyphSeed(), 360) * Math.PI / 180.0);
		PowerFx.coloredBurst(level, midpoint, cue.secondaryColor(), 4 + cue.intensity() * 3,
				0.25 + cue.intensity() * 0.08);
		PowerFx.sound(level, midpoint, PowersSounds.forCue(cue.sound()),
				0.55f + cue.intensity() * 0.13f, 0.88f + cue.intensity() * 0.045f);
		long eventId = Integer.toUnsignedLong(java.util.Objects.hash(event.cast().owner(),
				event.cast().definition().id(), event.cast().gameTime(), event.existing().id()));
		String collisionSound = cue.motif().equals("annihilating_beam_clash") ? "beam_ring" : cue.sound();
		MagicFxPackets.broadcast(level, MagicFxEvent.interaction(eventId, cue.motif(), collisionSound,
				midpoint.x, midpoint.y, midpoint.z, cue.primaryColor(), cue.secondaryColor(),
				cue.glyphSeed(), cue.intensity()));
		MagicReactionEffects.apply(level, event, midpoint, true);
		announceInteraction(level, event.cast().owner(), event.existing().owner(), event.resolution().outcome());
		if (event.resolution().outcome() == InteractionOutcome.TRANSFORM) {
			PowerFx.burst(level, midpoint, com.powers.PowersParticles.RIBBON, 8 + cue.intensity() * 2, 0.5, 0.04);
			PowerFx.sound(level, midpoint, SoundEvents.FIRE_EXTINGUISH, 0.9f, 0.75f);
		} else if (event.resolution().blocksFirst()) {
			PowerFx.cancelled(level, from, cue.primaryColor());
		} else if (event.resolution().outcome() == InteractionOutcome.RESONATE
				|| event.resolution().outcome() == InteractionOutcome.AMPLIFY) {
			PowerFx.sound(level, midpoint, SoundEvents.ENCHANTMENT_TABLE_USE, 0.8f, 1.35f);
		}
	}

	private static void announceInteraction(ServerLevel level, java.util.UUID first, java.util.UUID second,
			InteractionOutcome outcome) {
		var message = net.minecraft.network.chat.Component.translatable(
				MagicInteractionArbitrator.presentationKey(outcome), MagicInteractionArbitrator.presentationIcon(outcome));
		ServerPlayer firstPlayer = level.getServer().getPlayerList().getPlayer(first);
		if (firstPlayer != null) firstPlayer.sendSystemMessage(message, true);
		ServerPlayer secondPlayer = level.getServer().getPlayerList().getPlayer(second);
		if (secondPlayer != null && secondPlayer != firstPlayer) secondPlayer.sendSystemMessage(message, true);
	}

	/** Emits a deduplicated physical-handle collision through the normal reaction vocabulary. */
	static void emitPhysicalPresenceReaction(ServerLevel level, MagicReactionEvent event) {
		emitReaction(level, event);
	}

	/** Emits an already-resolved physical ray collision at its true intersection. */
	static void emitPhysicalRayReaction(ServerLevel level,
			MagicRayCollisionIndex.Collision collision,
			InteractionResolution resolution) {
		Vec3 midpoint = collision.point();
		var cue = resolution.cue();
		Vec3 firstDirection = collision.submitted().end().subtract(collision.submitted().start()).normalize();
		Vec3 secondDirection = collision.existing().end().subtract(collision.existing().start()).normalize();
		Vec3 from = midpoint.subtract(firstDirection.scale(1.2));
		Vec3 to = midpoint.subtract(secondDirection.scale(1.2));
		PowerFx.clash(level, from, to, cue.primaryColor(), cue.secondaryColor());
		PowerFx.rune(level, midpoint, 0.7 + cue.intensity() * 0.22, cue.primaryColor(),
				8 + cue.intensity() * 4, Math.floorMod(cue.glyphSeed(), 360) * Math.PI / 180.0);
		PowerFx.coloredBurst(level, midpoint, cue.secondaryColor(), 4 + cue.intensity() * 3,
				0.25 + cue.intensity() * 0.08);
		long eventId = Integer.toUnsignedLong(java.util.Objects.hash(
				collision.submitted().owner(), collision.existing().owner(),
				collision.submitted().action(), collision.existing().action(),
				collision.submitted().gameTime()));
		String collisionSound = cue.motif().equals("annihilating_beam_clash") ? "beam_ring" : cue.sound();
		MagicFxPackets.broadcast(level, MagicFxEvent.interaction(eventId, cue.motif(), collisionSound,
				midpoint.x, midpoint.y, midpoint.z, cue.primaryColor(), cue.secondaryColor(),
				cue.glyphSeed(), cue.intensity()));
		announceInteraction(level, collision.submitted().owner(), collision.existing().owner(), resolution.outcome());
		if (cue.motif().equals("annihilating_beam_clash")) {
			MagicReactionEffects.annihilatingBeamClash(level, collision.submitted(),
					collision.existing(), midpoint);
		} else {
			PowerFx.sound(level, midpoint, PowersSounds.forCue(cue.sound()),
					0.55F + cue.intensity() * 0.13F, 0.88F + cue.intensity() * 0.045F);
		}
	}
}
