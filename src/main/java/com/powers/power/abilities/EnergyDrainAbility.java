package com.powers.power.abilities;

import com.powers.companion.ShadowGuard;
import com.powers.fx.CastPalette;
import com.powers.PowerStatusEffects;
import com.powers.PowersEffects;
import com.powers.PowersMod;
import com.powers.entity.PlayerLikeTarget;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AbilityArithmetic;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.Power;
import com.powers.power.PowerTargeting;
import com.powers.power.PowerDamage;
import com.powers.protection.PowerProtection;
import com.powers.util.PowerMessages;
import com.powers.network.PowersPackets;
import com.powers.spell.ChannelRules;
import com.powers.spell.ChannelState;
import com.powers.spell.ChannelStatus;
import com.powers.spell.SpellFieldManager;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Maintains interruptible soul-tethers that transfer energy and leave a fully
 * drained target exhausted; transient links are cleared at lifecycle edges.
 */
public class EnergyDrainAbility extends Ability {
	private static final net.minecraft.resources.Identifier POWER_ID = PowersMod.id("energy_drain");
	// 30 seconds of exhaustion after a full drain
	private static final int EXHAUSTION_TICKS = 600;
	// The finite two-second channel leaves a visible interruption window.
	private static final int RITUAL_TICKS = 40;
	// The hard range bound lets either participant escape the channel.
	private static final double MAX_RANGE_SQ = 48.0 * 48.0;
	private static final Map<UUID, Ritual> RITUALS = new HashMap<>();
	private static final Set<Item> RODS = Set.copyOf(Items.LIGHTNING_ROD.asList());

	private record Ritual(UUID casterId, UUID targetId, ResourceKey<Level> dimension,
			CastSource castSource, ChannelState state,
			double maximumRangeSquared, int exhaustionTicks, double transferRatio,
			int resistanceProgress, int conversionCap, int convertedEnergy, int giftLimit) {
		Ritual withResistanceProgress(int progress) {
			return new Ritual(casterId, targetId, dimension, castSource, state,
					maximumRangeSquared, exhaustionTicks, transferRatio,
					progress, conversionCap, convertedEnergy, giftLimit);
		}

		Ritual withState(ChannelState updated) {
			return new Ritual(casterId, targetId, dimension, castSource, updated,
					maximumRangeSquared, exhaustionTicks, transferRatio,
					resistanceProgress, conversionCap, convertedEnergy, giftLimit);
		}

		Ritual withConvertedEnergy(int granted) {
			return new Ritual(casterId, targetId, dimension, castSource, state,
					maximumRangeSquared, exhaustionTicks, transferRatio,
					resistanceProgress, conversionCap, convertedEnergy + Math.max(0, granted), giftLimit);
		}
	}

	public EnergyDrainAbility() {
		super(POWER_ID,
				Component.translatable("ability.powers.energy_drain"), 600, false);
	}

	@Override
	public boolean activate(ServerPlayer caster, PlayerPowers.PlayerPowersData data) {
		boolean giving = CastScalingContext.currentSource() == CastSource.INNATE && caster.isShiftKeyDown();
		LivingEntity target = PowerTargeting.findLivingTarget(caster, giving ? EnergyGift.REACH : scaledRange(caster, 32.0));
		// A Time Shift leaves the caster standing inside their own vulnerable proxy.
		if (target == null || !target.isAlive() || caster.getUUID().equals(BodyProxyManager.mindIdentity(target))) {
			com.powers.knowledge.MagicAttemptReporter.failure(caster, "energy_drain",
					com.powers.knowledge.MagicFailureReason.NO_TARGET);
			PowerMessages.send(caster, "ability.powers.no_living_target", 4);
			return false;
		}
		if (AmethystDampening.isDampened(target)) {
			com.powers.knowledge.MagicAttemptReporter.failure(caster, "energy_drain",
					com.powers.knowledge.MagicFailureReason.AMETHYST);
			PowerMessages.send(caster, "amethyst.powers.target_protected", 4);
			return false;
		}
		if (giving) {
			int cap = 40 + 8 * Math.clamp(com.powers.player.SkillSystem.effectiveLevel(caster), 0, 10);
			if (!(target instanceof ServerPlayer receiver) || !EnergyGift.permitted(caster, receiver)) {
				PowerMessages.overlay(caster, Component.literal("Both crouch. Your ally must hold redstone dust."));
				return false;
			}
			if (!ownsPower(caster) || RITUALS.containsKey(caster.getUUID())
					|| EnergyGift.available(caster, receiver, cap) == 0) {
				PowerMessages.overlay(caster, Component.literal("No energy can be transferred."));
				return false;
			}
			long end = caster.level().getServer().getTickCount() + EnergyGift.DURATION;
			RITUALS.put(caster.getUUID(), new Ritual(caster.getUUID(), receiver.getUUID(),
					caster.level().dimension(), CastSource.INNATE,
					new ChannelState(end, caster.getX(), caster.getY(), caster.getZ(), "energy_drain", false),
					EnergyGift.REACH * EnergyGift.REACH, 0, 0, 0, 0, 0, cap));
			PowerFx.sound((ServerLevel) caster.level(), caster.position(),
					com.powers.PowersSounds.CRYSTAL_RESONATE, .58F, 1.19F);
			PowerMessages.overlay(receiver, Component.literal("Receiving energy. Stand to stop."));
			return true;
		}
		if (!PowerProtection.mayHarm(caster, target)
				|| SpellFieldManager.isSanctuaryProtected((ServerLevel) target.level(), target)
				|| ShadowGuard.intercept(caster, target, ShadowGuard.Threat.DRAIN)) return false;

		long endsAt = caster.level().getServer().getTickCount() + scaledDuration(caster, RITUAL_TICKS);
		double maximumRange = scaledRange(caster, Math.sqrt(MAX_RANGE_SQ));
		double transferRatio = scaling(caster).unlockedVariants().contains("soul_echo") ? 0.75 : 0.50;
		RITUALS.put(caster.getUUID(), new Ritual(caster.getUUID(), target.getUUID(),
				target.level().dimension(), CastScalingContext.currentSource(),
				new ChannelState(endsAt, caster.getX(), caster.getY(), caster.getZ(), "energy_drain", false),
				maximumRange * maximumRange, scaledDuration(caster, EXHAUSTION_TICKS), transferRatio,
				0, PlayerLikeTarget.isCompatible(target) ? 0
						: EnergyDrainRules.mobConversionCap(target.getMaxHealth()), 0, 0));
		PowerFx.sound((ServerLevel) caster.level(), target.position(),
				com.powers.PowersSounds.SIPHON, .92F, .91F);
		if (target instanceof ServerPlayer targetPlayer) {
			int ticks = EnergyDrainRules.RESISTANCE_TICKS;
			if (targetPlayer.isShiftKeyDown() && earthed(targetPlayer)) ticks /= 2;
			PowerMessages.overlay(targetPlayer, Component.translatable("ability.powers.energy_drain.resist", ticks));
		}
		return true;
	}

	// Called only during hostile resistance. Delay the memory read until the
	// victim has both a vanilla rod and a solid footing on this tick.
	private static boolean earthed(ServerPlayer player) {
		if (!RODS.contains(player.getOffhandItem().getItem()) || !player.onGround()
				|| player.isPassenger() || player.getAbilities().flying || player.isFallFlying()) return false;
		var floor = player.getOnPos();
		return player.level().getBlockState(floor).isFaceSturdy(player.level(), floor, Direction.UP)
				&& (TestingOverrides.unrestricted(player.getUUID())
						|| PlayerPowers.get(player).realmMemories().contains(EnergyDrainRules.EARTHED));
	}

	/** Runs every server tick; drains a fraction of the target's energy while the ritual holds. */
	public static void tickAll(MinecraftServer server) {
		long now = server.getTickCount();
		for (var it = RITUALS.entrySet().iterator(); it.hasNext();) {
			Map.Entry<UUID, Ritual> entry = it.next();
			Ritual ritual = entry.getValue();
			ServerPlayer caster = server.getPlayerList().getPlayer(ritual.casterId());
			ServerLevel targetLevel = server.getLevel(ritual.dimension());
			LivingEntity target = targetLevel == null ? null
					: targetLevel.getEntity(ritual.targetId()) instanceof LivingEntity living ? living : null;
			boolean casterOnline = caster != null;
			boolean targetOnline = target != null && (!(target instanceof ServerPlayer targetPlayer)
					|| server.getPlayerList().getPlayer(targetPlayer.getUUID()) == targetPlayer);
			if (!casterOnline || !targetOnline || !caster.isAlive() || !target.isAlive()
					|| !MagicUseGate.ongoingAllowed(caster)
					|| !ServerCastLifecycle.mayContinue(caster, ritual.castSource(), ownsPower(caster))
					|| caster.level() != target.level()
					|| caster.distanceToSqr(target) > ritual.maximumRangeSquared()
					|| AmethystDampening.isDampened(target)
					|| (ritual.giftLimit() > 0
							? !(target instanceof ServerPlayer recipient) || !EnergyGift.permitted(caster, recipient)
							: !PowerProtection.mayHarm(caster, target))
					|| SpellFieldManager.isSanctuaryProtected((ServerLevel) target.level(), target)
					|| ChannelRules.status(ritual.state(), now, caster.getX(), caster.getY(), caster.getZ(),
							true, AmethystDampening.isDampened(caster)) == ChannelStatus.INTERRUPTED) {
				it.remove();
				if (caster != null) PowerMessages.overlay(caster,
						net.minecraft.network.chat.Component.translatable("spell.powers.interrupted"));
				continue;
			}
			if (ritual.giftLimit() > 0) {
				var recipient = (ServerPlayer) target;
				EnergyGift.pulse(caster, recipient, (int) (ritual.state().finishesAt() - now));
				if (now >= ritual.state().finishesAt()) {
					it.remove();
					EnergyGift.finish(caster, recipient, ritual.giftLimit());
				}
				continue;
			}
			if (target instanceof ServerPlayer targetPlayer) {
				boolean crouching = targetPlayer.isShiftKeyDown();
				boolean grounded = crouching && earthed(targetPlayer);
				int resistance = EnergyDrainRules.resistanceProgress(ritual.resistanceProgress(), crouching, grounded);
				if (resistance != ritual.resistanceProgress()) {
					ritual = ritual.withResistanceProgress(resistance);
					entry.setValue(ritual);
				}
				if (EnergyDrainRules.countered(resistance)) {
					it.remove();
					PowerFx.clash((ServerLevel) target.level(), target.getEyePosition(), caster.getEyePosition(),
							0xD8D8D8, CastPalette.DARK);
					var reply = Component.translatable("ability.powers.energy_drain.resisted");
					PowerMessages.overlay(targetPlayer, grounded ? reply.append(" · Grounded") : reply);
					PowerMessages.overlay(caster, Component.translatable("spell.powers.countered"));
					continue;
				}
				if (resistance > 0) {
					var progress = Component.translatable("ability.powers.energy_drain.resisting", resistance,
							EnergyDrainRules.RESISTANCE_TICKS);
					PowerMessages.overlay(targetPlayer, grounded ? progress.append(" · Grounded") : progress);
				}
			}
			ServerLevel level = (ServerLevel) caster.level();
			Vec3 from = caster.getEyePosition();
			Vec3 to = target.getEyePosition();
			var tether = PowerFx.dust(EnergyDrainRules.tetherStressColor(ritual.resistanceProgress()), 0.8F);
			PowerFx.beam(level, from, to, tether, 12);
			for (int i = 0; i < 8; i++) {
				double angle = Math.PI * 2.0 * i / 8.0 + now * 0.08;
				Vec3 rune = target.position().add(Math.cos(angle) * 1.4, 0.15, Math.sin(angle) * 1.4);
				PowerFx.burst(level, rune, tether, 2, 0.03, 0.0);
			}
			if (now >= ritual.state().finishesAt()) {
				// Apply Exhaustion only after the full channel completes successfully.
				if (PlayerLikeTarget.isCompatible(target)) {
					com.powers.magic.ActionTargetCapabilities.resolveParticipant("energy_drain", target,
							com.powers.magic.participant.ParticipantCapability.ENERGY_POOL)
							.participant().ifPresent(participant -> participant.setEnergy(0));
					if (target instanceof ServerPlayer targetPlayer) PowersPackets.syncTo(targetPlayer);
					target.addEffect(PowerStatusEffects.hidden(PowersEffects.EXHAUSTION,
							ritual.exhaustionTicks(), 0, false, true));
				} else {
					// The hit itself can shatter a ward. Only an accepted hit earns conversion and Wither.
					if (!target.hurtServer(level, PowerDamage.source(caster),
							EnergyDrainRules.mobCompletionDamage(target.getMaxHealth()))) {
						it.remove();
						continue;
					}
					target.addEffect(PowerStatusEffects.hidden(net.minecraft.world.effect.MobEffects.WITHER,
							200, 3, false, true));
					int grant = EnergyDrainRules.conversionGrant(120, ritual.convertedEnergy(),
							ritual.conversionCap());
					if (grant > 0) {
						PlayerPowers.get(caster).refundEnergy(grant);
						PowersPackets.syncTo(caster);
					}
				}
				PowerMessages.sendImportant(caster, "ability.powers.energy_drained", 3,
						target.getName().getString());
				it.remove();
				continue;
			}
			if (PlayerLikeTarget.isCompatible(target)) {
				var resolution = com.powers.magic.ActionTargetCapabilities.resolveParticipant(
						"energy_drain", target,
						com.powers.magic.participant.ParticipantCapability.ENERGY_POOL);
				if (!resolution.supported()) {
					com.powers.knowledge.MagicAttemptReporter.failure(caster, "energy_drain",
							resolution.failure());
					continue;
				}
				var participant = resolution.participant().orElseThrow();
				int targetEnergy = participant.energy();
				if (targetEnergy <= 0) continue;
				int ticksRemaining = (int) Math.max(1L, ritual.state().finishesAt() - now);
				int requested = AbilityArithmetic.drainStep(targetEnergy, ticksRemaining);
				int before = participant.energy();
				participant.consume(requested);
				int drained = before - participant.energy();
				if (drained <= 0) continue;
				if (target instanceof ServerPlayer targetPlayer) PowersPackets.syncTo(targetPlayer);
				PlayerPowers.PlayerPowersData casterData = PlayerPowers.get(caster);
				casterData.refundEnergy(Math.max(1, (int) Math.floor(drained * ritual.transferRatio())));
				PowersPackets.syncTo(caster);
			} else if (now % 10 == 0 && target.hurtServer(level, PowerDamage.source(caster),
					EnergyDrainRules.mobPulseDamage(target.getMaxHealth()))) {
				int grant = EnergyDrainRules.conversionGrant(5, ritual.convertedEnergy(),
						ritual.conversionCap());
				if (grant > 0) {
					PlayerPowers.get(caster).refundEnergy(grant);
					PowersPackets.syncTo(caster);
					ritual = ritual.withConvertedEnergy(grant);
					entry.setValue(ritual);
				}
			}
		}
	}

	public static void clearAll() {
		RITUALS.clear();
	}

	/** Release a borrowed channel without canceling other casters targeting the host. */
	static void cancelSource(UUID caster) {
		RITUALS.remove(caster);
	}

	public static void clear(UUID player) {
		RITUALS.entrySet().removeIf(entry -> entry.getKey().equals(player)
				|| entry.getValue().targetId().equals(player));
	}

	public static void markDamaged(LivingEntity entity) {
		Ritual ritual = RITUALS.get(entity.getUUID());
		if (ritual != null) RITUALS.put(entity.getUUID(), ritual.withState(
				ritual.state().withDamaged(true)));
	}

	public static boolean isChanneling(UUID caster) {
		return RITUALS.containsKey(caster);
	}

	private static boolean ownsPower(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			Power power = data.getPower(slot);
			if (power != null && POWER_ID.equals(power.id())) return true;
		}
		return false;
	}

	public static boolean counterNearest(ServerPlayer counter, double range) {
		UUID nearest = null;
		double best = range * range;
		for (Ritual ritual : RITUALS.values()) {
			ServerPlayer caster = counter.level().getServer().getPlayerList().getPlayer(ritual.casterId());
			if (caster == null || caster == counter || caster.level() != counter.level()) continue;
			double distance = caster.distanceToSqr(counter);
			if (distance <= best) {
				best = distance;
				nearest = caster.getUUID();
			}
		}
		if (nearest == null) return false;
		Ritual ritual = RITUALS.remove(nearest);
		ServerPlayer caster = counter.level().getServer().getPlayerList().getPlayer(ritual.casterId());
		if (caster == null) return false;
		PowerFx.clash((ServerLevel) counter.level(), counter.getEyePosition(), caster.getEyePosition(),
				CastPalette.THORN, CastPalette.DARK);
		PowerMessages.overlay(caster,
				net.minecraft.network.chat.Component.translatable("spell.powers.countered"));
		return true;
	}
}
