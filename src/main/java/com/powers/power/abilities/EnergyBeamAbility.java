package com.powers.power.abilities;

import com.powers.fx.CastPalette;
import com.powers.PowerStatusEffects;
import com.powers.PowersMod;
import com.powers.fx.EnergyBeamFx;
import com.powers.fx.VisualScarRules;
import com.powers.fx.VisualScarService;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.MagicRayCollisionRuntime;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.thermal.ThermalInfluence;
import com.powers.thermal.ThermalWorldService;
import com.powers.util.LoadedChunks;
import com.powers.power.PowerDamage;
import com.powers.power.state.EntityFreezeController;
import com.powers.progression.ScaledMagicValues;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.PowerMessages;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Sustain a live-aim pair of eye beams until release, suppression or exhaustion. */
public final class EnergyBeamAbility extends Ability {
	private static final Identifier POWER_ID = PowersMod.id("energy_beam");
	private static final double BASE_RANGE = 48.0;
	private static final float BASE_DAMAGE = 4.0F;
	private static final int BASE_BURN_TICKS = 60;
	private static final double STEAM_RADIUS = 3.0;
	private static final double FLARE_RADIUS = 3.5;
	private static final double SPLIT_RADIUS = 5.0;
	private static final double STEAM_FORCE = 0.8;
	private static final int UPKEEP = 18;
	private static final int MAX_ACTIVE_CHANNELS = 64;
	private static final Map<UUID, Channel> ACTIVE = new LinkedHashMap<>();

	public EnergyBeamAbility() {
		super(POWER_ID, net.minecraft.network.chat.Component.translatable(
				"ability.powers.energy_beam"), 12, false);
	}

	/** A second press is a free release, even before the startup cooldown finishes. */
	@Override
	public boolean isSelectionAction(ServerPlayer player) {
		return player != null && ACTIVE.containsKey(player.getUUID());
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		UUID owner = player.getUUID();
		Channel previous = ACTIVE.remove(owner);
		if (previous != null) {
			EnergyBeamFx.complete(player.level(), player.getEyePosition(), previous.ancientMastery);
			return true;
		}
		if (ACTIVE.size() >= MAX_ACTIVE_CHANNELS) return false;
		ScaledMagicValues scaled = scaling(player);
		Set<String> variants = scaled.unlockedVariants();
		long now = player.level().getServer().getTickCount();
		Channel channel = new Channel(player.level().dimension(), CastScalingContext.currentSource(), now,
				VesselCombat.castingAs(player),
				Math.min(96.0, BASE_RANGE * scaled.rangeMultiplier()),
				(float) (BASE_DAMAGE * scaled.potencyMultiplier()),
				Math.max(20, (int) Math.round(BASE_BURN_TICKS * scaled.durationMultiplier())),
				variants.contains("empowered_impact"), variants.contains("ancient_mastery"),
				CombatTerrainImpact.tier(player, CastScalingContext.currentSource(), "energy_beam"),
				player.getEyePosition());
		// Lock support intent for the whole channel. A slipping aim or a shattered
		// shield must never turn a friendly transfer into a damaging pulse.
		channel.mending = player.isShiftKeyDown() && channel.castSource == CastSource.INNATE;
		ACTIVE.put(owner, channel);
		EnergyBeamFx.focus((ServerLevel) player.level(), player, 0, channel.mending);
		PowerMessages.send(player, "ability.powers.energy_beam.cast", 4);
		return true;
	}

	/** Advances all channels on the common authoritative end-server-tick callback. */
	public static void tickAll(MinecraftServer server) {
		long now = server.getTickCount();
		Iterator<Map.Entry<UUID, Channel>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Channel> entry = iterator.next();
			Channel channel = entry.getValue();
			ServerPlayer owner = server.getPlayerList().getPlayer(entry.getKey());
			ServerLevel originalLevel = server.getLevel(channel.dimension);
			boolean sameDimension = owner != null
					&& owner.level().dimension().equals(channel.dimension);
			boolean dampened = owner != null && AmethystDampening.isDampened(owner);
			boolean frozen = MagicUseGate.timeLocked(owner);
			boolean ownsPower = owner != null && !owner.isSpectator() && !owner.isSleeping()
					&& ServerCastLifecycle.mayContinue(owner, channel.castSource, POWER_ID)
					&& channel.borrowed == VesselPossessionAbility.isControlledPlayer(owner.getUUID());
			if (!EnergyBeamRules.channelContinues(owner != null, sameDimension,
					owner != null && owner.isAlive(), dampened, frozen, ownsPower)) {
				if (originalLevel != null) {
					Vec3 point = sameDimension && owner != null
							? owner.getEyePosition() : channel.lastVisualPoint;
					CastPalette.run(channel.corrupted, () -> EnergyBeamFx.interrupted(originalLevel, point, dampened));
				}
				iterator.remove();
				if (owner != null && !owner.isRemoved()) PowersPackets.syncTo(owner);
				continue;
			}

			ServerLevel level = (ServerLevel) owner.level();
			channel.lastVisualPoint = owner.getEyePosition();
			long age = Math.max(0L, now - channel.startedAt);
			if (age > 0 && age % 20 == 0) {
				if (!PlayerPowers.get(owner).consumeEnergy(UPKEEP)) {
					EnergyBeamFx.complete(level, channel.lastVisualPoint, channel.ancientMastery);
					PowerMessages.send(owner, "energy.powers.empty", 6);
					iterator.remove();
					PowersPackets.syncTo(owner);
					continue;
				}
				PowersPackets.syncTo(owner);
			}
			if ((age & 1L) == 0L) {
				owner.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS,
						4, 0, true, false));
			}
			if (EnergyBeamRules.phase(channel.startedAt, now) == EnergyBeamRules.Phase.FOCUS) {
				if (age > 0L && (age & 1L) == 0L) {
					CastPalette.run(channel.corrupted, () -> EnergyBeamFx.focus(level, owner, (int) age, channel.mending));
				}
				continue;
			}

			boolean damageBeat = EnergyBeamRules.damageBeat(channel.startedAt, now);
			if (!EnergyBeamRules.visualFrame(channel.startedAt, now)) continue;
			EnergyBeamRayResolver.RayResolution ray = EnergyBeamRayResolver.resolve(
					level, owner, channel.range);
			Vec3 origin = owner.getEyePosition();
			var collision = MagicRayCollisionRuntime.publish(level, "energy_beam",
					owner.getUUID(), origin, ray.endpoint(), now);
			CastPalette.run(channel.corrupted, () -> EnergyBeamFx.ray(level, owner, collision.orElse(ray.endpoint()),
					(int) age, channel.mending));
			channel.visualFrames++;
			if (collision.isPresent()) {
				resetStreak(channel);
				continue;
			}
			if (damageBeat) {
				channel.damageBeats++;
				CastPalette.run(channel.corrupted, () -> resolveDamageBeat(level, owner, channel, ray));
			}
		}
	}

	/** Drops one owner's runtime-only channel at respawn or disconnect. */
	public static void clear(UUID owner) {
		ACTIVE.remove(owner);
	}

	/** Drops every channel after the server has finished returning player bodies. */
	public static void clearAll() {
		ACTIVE.clear();
	}

	/** Immutable live counters used by production-entrypoint acceptance tests. */
	public static ChannelDiagnostics diagnosticsForTest(UUID owner) {
		Channel channel = ACTIVE.get(owner);
		return channel == null ? new ChannelDiagnostics(0, 0, 0)
				: new ChannelDiagnostics(channel.visualFrames, channel.damageBeats,
						channel.scorchRequests);
	}

	public record ChannelDiagnostics(int visualFrames, int damageBeats, int scorchRequests) {
	}

	private static void resolveDamageBeat(ServerLevel level, ServerPlayer caster,
			Channel channel, EnergyBeamRayResolver.RayResolution ray) {
		if (channel.mending) {
			if (ray.target() != null && !ray.target().isShiftKeyDown()
					&& EnergyBeamRayResolver.targetCounter(level, caster, ray.target(), caster.getEyePosition())
					== EnergyBeamRules.Counterplay.FORCEFIELD) {
				var shields = com.powers.power.state.MagicShieldManager.global();
				if (shields.mend(BodyProxyManager.mindIdentity(ray.target()), level.getServer().getTickCount(),
						channel.corrupted, channel.baseDamage * 1.5f) > 0) {
					com.powers.fx.PowerFx.burst(level, ray.endpoint(), net.minecraft.core.particles.ParticleTypes.WAX_ON,
							5, .32, .06);
				}
			}
			return;
		}
		if (ray.counterplay() == EnergyBeamRules.Counterplay.WATER) {
			resetStreak(channel);
			steamPulse(level, caster, channel, ray.endpoint());
			return;
		}
		if (ray.counterplay() == EnergyBeamRules.Counterplay.SURFACE) {
			resetStreak(channel);
			if (ray.surfaceSupport() != null && ray.surfaceFace() != null) {
				requestScorch(level, caster, channel, ray.surfaceSupport(), ray.surfaceFace(),
						ray.endpoint());
				burnSurface(level, caster, ray.surfaceSupport(), ray.surfaceFace(), ray.endpoint(), channel.terrainTier);
			}
			EnergyBeamFx.impact(level, ray.endpoint(), 1);
			return;
		}
		if (ray.counterplay() != null) {
			resetStreak(channel);
			EnergyBeamFx.countered(level, ray.endpoint(), ray.counterplay());
			return;
		}
		if (ray.target() == null) {
			resetStreak(channel);
			return;
		}

		EnergyBeamRules.Counterplay counterplay = EnergyBeamRayResolver.targetCounter(
				level, caster, ray.target(), caster.getEyePosition());
		float attemptedDamage = (float) EnergyBeamRules.scorchDamage(
				channel.baseDamage, channel.lastTarget != null
						&& channel.lastTarget.equals(ray.target().getUUID()) ? channel.streak + 1 : 1);
		if (counterplay != null) {
			resetStreak(channel);
			if (counterplay == EnergyBeamRules.Counterplay.FORCEFIELD) {
				ray.target().hurtServer(level, PowerDamage.source(caster), attemptedDamage);
			}
			EnergyBeamFx.countered(level, ray.endpoint(), counterplay);
			return;
		}

		boolean sameTarget = ray.target().getUUID().equals(channel.lastTarget);
		int streak = EnergyBeamRules.nextStreak(sameTarget, channel.streak);
		float damage = (float) EnergyBeamRules.scorchDamage(channel.baseDamage, streak);
		if (!ray.target().hurtServer(level, PowerDamage.source(caster), damage)) {
			resetStreak(channel);
			EnergyBeamFx.countered(level, ray.endpoint(), EnergyBeamRules.Counterplay.RESISTED);
			return;
		}
		channel.lastTarget = ray.target().getUUID();
		channel.streak = streak;
		BlockPos scorchSupport = ray.target().blockPosition().below();
		requestScorch(level, caster, channel, scorchSupport, Direction.UP, ray.endpoint());
		if (ray.target().getTicksFrozen() > 0) com.powers.entity.CombatCombinations.breakFrost(level, ray.target());
		BrittleArmorManager.breakWithFire(ray.target(), true);
		if (!ray.target().fireImmune() && !ray.target().isInWater()) {
			ray.target().setRemainingFireTicks(Math.max(ray.target().getRemainingFireTicks(),
					EnergyBeamRules.burnTicks(channel.baseBurnTicks, streak)));
		}
		EnergyBeamFx.impact(level, ray.endpoint(), streak);

		if (EnergyBeamRules.flareReady(channel.empoweredImpact, streak,
				channel.flared, channel.flared ? 1 : 0)) {
			channel.flared = true;
			solarFlare(level, caster, channel, ray.target(), ray.endpoint(), damage);
		}
		ancientSplits(level, caster, channel, ray.target(), ray.endpoint(), damage);
	}

	private static long nowSeed(Channel channel, Vec3 point) {
		return channel.startedAt ^ Double.doubleToLongBits(point.x)
				^ Long.rotateLeft(Double.doubleToLongBits(point.z), 17);
	}

	private static void requestScorch(ServerLevel level, ServerPlayer caster, Channel channel,
			BlockPos support, Direction face, Vec3 point) {
		if (VisualScarService.request(level, caster, support, face,
				VisualScarRules.Impact.BEAM, Long.hashCode(nowSeed(channel, point)))) {
			channel.scorchRequests++;
		}
	}

	private static void steamPulse(ServerLevel level, ServerPlayer caster,
			Channel channel, Vec3 center) {
		EnergyBeamFx.steam(level, center);
		float damage = (float) EnergyBeamRules.steamDamage(channel.baseDamage);
		for (LivingEntity target : EnergyBeamRayResolver.nearbyTargets(
				level, caster, center, STEAM_RADIUS,
				EnergyBeamRules.auxiliaryTargetLimit(), null)) {
			EnergyBeamRules.Counterplay counterplay = EnergyBeamRayResolver.targetCounter(
					level, caster, target, center);
			if (counterplay != null) {
				if (counterplay == EnergyBeamRules.Counterplay.FORCEFIELD) {
					target.hurtServer(level, PowerDamage.source(caster), damage);
				}
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target), counterplay);
				continue;
			}
			if (!target.hurtServer(level, PowerDamage.source(caster), damage)) {
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target),
						EnergyBeamRules.Counterplay.RESISTED);
				continue;
			}
			if (!BodyProxyManager.isProxy(target) && !EntityFreezeController.isFrozen(target)
					&& PowerProtection.mayForceMove(caster, target)
					&& !SpellFieldManager.blocksForcedMovement(level, target, caster.getUUID())) {
				Vec3 impulse = EnergyBeamRules.steamImpulse(center, target.position(), STEAM_FORCE);
				impulse = ControlResistance.adjustImpulse(impulse, ControlResistance.outcome(target));
				if (level.noBlockCollision(target, target.getBoundingBox().move(impulse))) {
					target.setDeltaMovement(target.getDeltaMovement().add(impulse));
					target.syncVelocity = true;
				}
			}
		}
	}

	private static void solarFlare(ServerLevel level, ServerPlayer caster, Channel channel,
			LivingEntity primary, Vec3 center, float primaryDamage) {
		EnergyBeamFx.flare(level, center);
		float flareDamage = Math.max(channel.baseDamage * 0.5F, primaryDamage * 0.45F);
		for (LivingEntity target : EnergyBeamRayResolver.nearbyTargets(
				level, caster, center, FLARE_RADIUS,
				EnergyBeamRules.auxiliaryTargetLimit(), primary)) {
			EnergyBeamRules.Counterplay counterplay = EnergyBeamRayResolver.targetCounter(
					level, caster, target, center);
			if (counterplay != null) {
				if (counterplay == EnergyBeamRules.Counterplay.FORCEFIELD) {
					target.hurtServer(level, PowerDamage.source(caster), flareDamage);
				}
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target), counterplay);
				continue;
			}
			if (!target.hurtServer(level, PowerDamage.source(caster), flareDamage)) {
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target),
						EnergyBeamRules.Counterplay.RESISTED);
			}
		}
	}

	private static void ancientSplits(ServerLevel level, ServerPlayer caster, Channel channel,
			LivingEntity primary, Vec3 impact, float primaryDamage) {
		int limit = EnergyBeamRules.splitLimit(channel.ancientMastery);
		if (limit <= 0) return;
		float damage = (float) EnergyBeamRules.splitDamage(primaryDamage);
		int index = 0;
		for (LivingEntity target : EnergyBeamRayResolver.nearbyTargets(
				level, caster, impact, SPLIT_RADIUS,
				limit * 3, primary)) {
			if (index >= limit || !primary.hasLineOfSight(target)) continue;
			EnergyBeamRules.Counterplay counterplay = EnergyBeamRayResolver.targetCounter(
					level, caster, target, impact);
			if (counterplay != null) {
				if (counterplay == EnergyBeamRules.Counterplay.FORCEFIELD) {
					target.hurtServer(level, PowerDamage.source(caster), damage);
				}
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target), counterplay);
				continue;
			}
			if (!target.hurtServer(level, PowerDamage.source(caster), damage)) {
				EnergyBeamFx.countered(level, EnergyBeamRayResolver.bodyCenter(target),
						EnergyBeamRules.Counterplay.RESISTED);
				continue;
			}
			Vec3 targetCenter = EnergyBeamRayResolver.bodyCenter(target);
			EnergyBeamFx.split(level, impact, targetCenter, index);
			index++;
		}
	}

	/** Ignite a supported contact, never a cell behind a ward or inside a protected block. */
	private static void burnSurface(ServerLevel level, ServerPlayer caster, BlockPos pos, Direction face,
			Vec3 contact, int tier) {
		if (!LoadedChunks.contains(level, pos) || !PowerProtection.mayAffectBlock(caster, level, pos)) return;
		var state = level.getBlockState(pos);
		if (state.hasBlockEntity() || !state.getFluidState().isEmpty()
				|| state.getDestroySpeed(level, pos) < 0) return;
		if (state.is(net.minecraft.tags.BlockTags.ICE) || state.is(net.minecraft.tags.BlockTags.SNOW)) {
			ThermalWorldService.apply(caster, level, pos, ThermalInfluence.FIREBALL);
			return;
		}
		CombatTerrainImpact.rayScar(level, caster, caster.getEyePosition(), contact, tier, 0xFFD166);
		// A cutting beam may have already removed the block. Kindle the exposed cut itself.
		BlockPos fire = level.isEmptyBlock(pos) ? pos : pos.relative(face);
		if (LoadedChunks.contains(level, fire) && level.isEmptyBlock(fire)) {
			ThermalWorldService.apply(caster, level, fire, ThermalInfluence.FIREBALL);
		}
	}

	private static void resetStreak(Channel channel) {
		channel.lastTarget = null;
		channel.streak = 0;
	}

	/** Mutable channel state is private and accessed only from the server tick thread. */
	private static final class Channel {
		private boolean mending;
		private final boolean corrupted = CastPalette.corrupted();
		private final ResourceKey<Level> dimension;
		private final CastSource castSource;
		private final long startedAt;
		private final boolean borrowed;
		private final double range;
		private final float baseDamage;
		private final int baseBurnTicks;
		private final boolean empoweredImpact;
		private final boolean ancientMastery;
		private final int terrainTier;
		private Vec3 lastVisualPoint;
		private UUID lastTarget;
		private int streak;
		private boolean flared;
		private int visualFrames;
		private int damageBeats;
		private int scorchRequests;

		private Channel(ResourceKey<Level> dimension, CastSource castSource,
				long startedAt, boolean borrowed,
				double range, float baseDamage, int baseBurnTicks, boolean empoweredImpact,
				boolean ancientMastery, int terrainTier, Vec3 lastVisualPoint) {
			this.dimension = dimension;
			this.castSource = castSource;
			this.startedAt = startedAt;
			this.borrowed = borrowed;
			this.range = range;
			this.baseDamage = baseDamage;
			this.baseBurnTicks = baseBurnTicks;
			this.empoweredImpact = empoweredImpact;
			this.ancientMastery = ancientMastery;
			this.terrainTier = Math.clamp(terrainTier, 0, 10);
			this.lastVisualPoint = lastVisualPoint;
		}
	}
}
