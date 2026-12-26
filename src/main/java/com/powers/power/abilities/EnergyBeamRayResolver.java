package com.powers.power.abilities;

import com.powers.PowersBlocks;
import com.powers.config.PowersConfig;
import com.powers.config.PowersConfigLoader;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.LoadedChunks;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.powers.thermal.MagicFluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Resolves finite Sunfire ray terminals and protected nearby target sets. */
public final class EnergyBeamRayResolver {
	/** The nearest endpoint, with either a body or a semantic terminal. */
	record RayResolution(Vec3 endpoint, LivingEntity target,
			EnergyBeamRules.Counterplay counterplay, BlockPos surfaceSupport,
			Direction surfaceFace) {
	}

	private EnergyBeamRayResolver() {
	}

	/** Recasts the player's server-owned aim against bodies, matter, wards, and water. */
	static RayResolution resolve(ServerLevel level, ServerPlayer caster, double range) {
		Vec3 origin = caster.getEyePosition();
		Vec3 direction = caster.getLookAngle();
		if (!finiteDirection(direction)) return new RayResolution(origin, null, null, null, null);
		direction = direction.normalize();
		HitResult picked = PowerTargeting.raycast(caster, range);
		double pickedDistance = picked.getType() == HitResult.Type.MISS
				? range : Math.min(range, origin.distanceTo(picked.getLocation()));
		LivingEntity target = picked instanceof EntityHitResult entityHit
				&& entityHit.getEntity() instanceof LivingEntity living ? living : null;
		List<EnergyBeamRules.Intercept> intercepts = new ArrayList<>();
		if (picked instanceof BlockHitResult blockHit && picked.getType() == HitResult.Type.BLOCK) {
			intercepts.add(new EnergyBeamRules.Intercept(
					blockCounter(level, blockHit), pickedDistance));
		}
		Vec3 pickedEnd = origin.add(direction.scale(pickedDistance));
		SpellFieldManager.firstHarmfulRayIntercept(level, caster.getUUID(), origin, pickedEnd)
				.ifPresent(hit -> intercepts.add(new EnergyBeamRules.Intercept(
						wardCounter(hit.counterplay()), hit.distance())));
		double safe = safeZoneDistance(level, origin, pickedEnd);
		if (Double.isFinite(safe)) {
			intercepts.add(new EnergyBeamRules.Intercept(EnergyBeamRules.Counterplay.SAFE_ZONE, Math.min(safe, pickedDistance)));
		}
		waterIntercept(level, origin, direction, Math.min(pickedDistance, safe)).ifPresent(intercepts::add);
		Optional<EnergyBeamRules.Intercept> terminal = EnergyBeamRules
				.nearestTerminal(intercepts, pickedDistance);
		if (target != null && terminal.isEmpty()) {
			Vec3 endpoint = picked.getLocation();
			if (ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null) {
				endpoint = wardContact(origin, endpoint, target.position().add(0, 1, 0));
			}
			return new RayResolution(endpoint, target, null, null, null);
		}
		if (terminal.isPresent()) {
			EnergyBeamRules.Intercept hit = terminal.get();
			BlockHitResult surface = hit.counterplay() == EnergyBeamRules.Counterplay.SURFACE
					&& picked instanceof BlockHitResult blockHit ? blockHit : null;
			return new RayResolution(origin.add(direction.scale(hit.distance())),
					null, hit.counterplay(), surface == null ? null : surface.getBlockPos(),
					surface == null ? null : surface.getDirection());
		}
		return new RayResolution(pickedEnd, null, null, null, null);
	}

	/** Clip presentation to the shell. Keep the victim for integrity loss or mending on damage beats. */
	public static Vec3 wardContact(Vec3 from, Vec3 to, Vec3 center) {
		double entry = VoidBeamRules.segmentSphereEntry(from.x, from.y, from.z,
				to.x, to.y, to.z, center.x, center.y, center.z, ForcefieldAbility.RADIUS);
		return entry > 0 ? from.add(to.subtract(from).normalize().scale(entry)) : to;
	}

	/** Returns nearest visible bodies in deterministic distance/UUID order. */
	static List<LivingEntity> nearbyTargets(ServerLevel level, ServerPlayer caster,
			Vec3 center, double radius, int scanLimit, LivingEntity excluded) {
		AABB bounds = AABB.ofSize(center, radius * 2.0, radius * 2.0, radius * 2.0);
		List<LivingEntity> targets = BoundedEntityCandidates.living(level, bounds,
				Math.max(32, Math.max(0, scanLimit) * 8),
				entity -> entity.isAlive() && entity != caster && entity != excluded
						&& !entity.isSpectator() && caster.hasLineOfSight(entity)
						&& entity.position().distanceToSqr(center) <= radius * radius,
				Comparator.comparingDouble((LivingEntity entity) ->
				entity.position().distanceToSqr(center)).thenComparing(
				entity -> entity.getStringUUID()));
		return targets.subList(0, Math.min(Math.max(0, scanLimit), targets.size()));
	}

	/** Resolves body-local and intervening protections before damage is attempted. */
	static EnergyBeamRules.Counterplay targetCounter(ServerLevel level,
			ServerPlayer caster, LivingEntity target, Vec3 rayOrigin) {
		if (AmethystDampening.isDampened(target)) return EnergyBeamRules.Counterplay.AMETHYST;
		if (!PowerProtection.mayHarm(caster, target)) return EnergyBeamRules.Counterplay.SAFE_ZONE;
		if (SpellFieldManager.isSanctuaryProtected(level, target)) {
			return EnergyBeamRules.Counterplay.SANCTUARY;
		}
		Optional<SpellFieldManager.RayWardHit> ward = SpellFieldManager.firstHarmfulRayIntercept(
				level, caster.getUUID(), rayOrigin, bodyCenter(target));
		if (ward.isPresent()) return wardCounter(ward.get().counterplay());
		if (ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null) {
			return EnergyBeamRules.Counterplay.FORCEFIELD;
		}
		return null;
	}

	/** Returns the stable centre used by rays and counter ceremonies. */
	static Vec3 bodyCenter(LivingEntity target) {
		return target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
	}

	/** Resolve each sphere once, including tangent hits that half-block sampling could miss. */
	public static double safeZoneDistance(ServerLevel level, Vec3 from, Vec3 to) {
		var zones = PowersConfigLoader.get().safeZones();
		if (zones.isEmpty()) return Double.POSITIVE_INFINITY;
		return safeZoneDistance(zones, level.dimension().identifier().toString(), from, to);
	}

	static double safeZoneDistance(List<PowersConfig.SafeZone> zones, String dimension, Vec3 from, Vec3 to) {
		double best = Double.POSITIVE_INFINITY;
		for (var zone : zones) {
			if (!zone.dimension().equals(dimension)) continue;
			double entry = VoidBeamRules.segmentSphereEntry(from.x, from.y, from.z,
					to.x, to.y, to.z, zone.x(), zone.y(), zone.z(), zone.radius());
			if (entry < best) best = entry;
		}
		return best;
	}

	private static Optional<EnergyBeamRules.Intercept> waterIntercept(ServerLevel level,
			Vec3 origin, Vec3 direction, double maximumDistance) {
		int samples = EnergyBeamRules.waterSamples(maximumDistance);
		BlockPos previous = null;
		for (int index = 0; index <= samples; index++) {
			double distance = index == 0 ? 0 : maximumDistance * index / samples;
			Vec3 point = index == 0 ? origin : origin.add(direction.scale(distance));
			BlockPos pos = BlockPos.containing(point);
			if (pos.equals(previous)) continue;
			previous = pos;
			if (LoadedChunks.contains(level, pos) && level.getFluidState(pos).is(MagicFluidTags.WATER)) {
				return Optional.of(new EnergyBeamRules.Intercept(EnergyBeamRules.Counterplay.WATER, distance));
			}
		}
		return Optional.empty();
	}

	private static EnergyBeamRules.Counterplay blockCounter(ServerLevel level,
			BlockHitResult hit) {
		BlockState state = level.getBlockState(hit.getBlockPos());
		if (state.is(AmethystDampening.AMETHYST_BLOCKS)) {
			return EnergyBeamRules.Counterplay.AMETHYST;
		}
		if (state.is(PowersBlocks.PURE_LIGHT)) return EnergyBeamRules.Counterplay.PURE_LIGHT;
		if (state.is(PowersBlocks.DARKNESS)) return EnergyBeamRules.Counterplay.DARKNESS;
		return EnergyBeamRules.Counterplay.SURFACE;
	}

	private static EnergyBeamRules.Counterplay wardCounter(
			VoidBeamRules.Counterplay counterplay) {
		return counterplay == VoidBeamRules.Counterplay.SANCTUARY
				? EnergyBeamRules.Counterplay.SANCTUARY
				: EnergyBeamRules.Counterplay.KINETIC_WARD;
	}

	private static boolean finiteDirection(Vec3 direction) {
		return direction != null && Double.isFinite(direction.x) && Double.isFinite(direction.y)
				&& Double.isFinite(direction.z) && direction.lengthSqr() > 1.0E-8;
	}
}
