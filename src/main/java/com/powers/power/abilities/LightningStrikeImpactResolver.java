package com.powers.power.abilities;

import com.powers.boss.BossReactionRules;
import com.powers.boss.FirstVesselRules;
import com.powers.entity.FirstVessel;
import com.powers.fx.VisualLightning;
import com.powers.PowerStatusEffects;
import com.powers.PowersBlocks;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.LoadedChunks;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.powers.thermal.MagicFluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Resolves loaded sky columns, protected bodies, and one finite conductive chain. */
final class LightningStrikeImpactResolver {
	private static final double SKY_HEIGHT = 28.0;
	private static final int MAX_HIT_HISTORY = 64;

	/** One loaded sky-to-surface endpoint and its pre-body result. */
	record StrikeSite(Vec3 sky, Vec3 point, BlockPos support,
			LightningStrikeRules.Counterplay counterplay) {
	}

	/** One completed verdict with evidence for lifecycle and Veil effects. */
	record ImpactResult(Vec3 point, int affected,
			LightningStrikeRules.Counterplay counterplay) {
	}

	/** Direct-impact evidence needed to seed exactly one wet chain. */
	private record DamageResult(int affected, LivingEntity chainOrigin,
			Set<UUID> struck, boolean empty) {
	}

	private LightningStrikeImpactResolver() {
	}

	/** Locates the initial lawful endpoint without loading a chunk. */
	static StrikeSite initialSite(ServerLevel level, ServerPlayer caster, Vec3 requested, boolean bodyStrike) {
		return locate(level, caster, requested, bodyStrike);
	}

	/** Returns the current loaded warning endpoint without mutating entities. */
	static StrikeSite previewSite(ServerLevel level, ServerPlayer caster, Vec3 requested, boolean bodyStrike) {
		return locate(level, caster, requested, bodyStrike);
	}

	/** Refuses a cast aimed directly at a body protected before payment commits. */
	static LightningStrikeRules.Counterplay initialBodyCounter(ServerLevel level,
			ServerPlayer caster, LivingEntity target) {
		if (target == null) return LightningStrikeRules.Counterplay.STRIKE;
		return LightningStrikeBodyResolver.resolve(level, caster, target,
				caster.getEyePosition(),
				level.getServer().getTickCount(), false);
	}

	/** Resolves one primary or Dominion verdict without harmful vanilla lightning. */
	static ImpactResult resolve(ServerLevel level, ServerPlayer caster,
			StormTribunal tribunal, Vec3 requested, LightningStrikeRules.Beat beat) {
		StrikeSite site = locate(level, caster, requested, tribunal.trackedTarget != null);
		if (site == null) {
			Vec3 point = finite(requested) ? requested : caster.position();
			return new ImpactResult(point, 0, LightningStrikeRules.Counterplay.UNLOADED);
		}
		LightningStrikeRules.Counterplay medium = site.counterplay();
		if (!LightningStrikeRules.impactAllowed(medium)) {
			return new ImpactResult(site.point(), 0, medium);
		}

		double radius = LightningStrikeRules.impactRadius(
				tribunal.baseRadius, beat, tribunal.empoweredImpact, medium);
		float damage = (float) (tribunal.baseDamage
				* LightningStrikeRules.damageMultiplier(
						beat, tribunal.empoweredImpact, medium));
		if (beat == LightningStrikeRules.Beat.PRIMARY) damage = com.powers.realm.ExileRecord.lightningDamage(caster, damage);
		DamageResult direct = damageTargets(level, caster, tribunal,
				site, radius, damage, beat);
		int affected = direct.affected();
		if (beat == LightningStrikeRules.Beat.PRIMARY && direct.chainOrigin() != null) {
			affected += conduct(level, caster, tribunal,
					direct.chainOrigin(), direct.struck());
		}
		// Dominion hits again four ticks later during the same vanilla flash.
		// Keep its damage and protection checks without a second bolt or thunder.
		if (beat == LightningStrikeRules.Beat.PRIMARY) {
			VisualLightning.spawn(level, site.point());
			if (tribunal.trackedTarget == null && direct.empty()
					&& (medium == LightningStrikeRules.Counterplay.STRIKE || medium == LightningStrikeRules.Counterplay.ROOF)) {
				divert(level, caster, site.point());
			}
		}
		return new ImpactResult(site.point(), affected, medium);
	}

	/** Only a lawful player strike on empty ground or a roof can draw the Vessel away. */
	private static void divert(ServerLevel level, ServerPlayer caster, Vec3 point) {
		var bounds = new AABB(point, point).inflate(FirstVesselRules.HEARING_RANGE);
		for (var boss : BoundedEntityCandidates.ofClass(level, FirstVessel.class, bounds,
				BossReactionRules.MAX_BOSS_CANDIDATES, vessel -> PowerProtection.hostileTarget(caster, vessel)
						&& FirstVesselRules.hearsThunder(vessel.distanceToSqr(point)))) {
			if (!EntityFreezeController.isFrozen(boss)
					&& LightningStrikeBodyResolver.resolve(level, caster, boss, point,
							level.getServer().getTickCount(), true) == LightningStrikeRules.Counterplay.STRIKE) {
				boss.investigateThunder(level, point);
			}
		}
	}

	/** Finds a roof catch or supporting surface, then classifies the vertical sky path. */
	private static StrikeSite locate(ServerLevel level, ServerPlayer caster, Vec3 requested, boolean bodyStrike) {
		if (!finite(requested)) return null;
		BlockPos column = BlockPos.containing(requested);
		if (!level.getWorldBorder().isWithinBounds(column)
				|| !LoadedChunks.contains(level, column)) return null;

		int requestedY = Math.max(level.getMinY(),
				Math.min(level.getMaxY() - 1, column.getY()));
		int highestBlockingY = level.getHeight(Heightmap.Types.MOTION_BLOCKING,
				column.getX(), column.getZ()) - 1;
		boolean inAir = bodyStrike && requested.y > highestBlockingY + 1.1;
		if (!inAir && (highestBlockingY < level.getMinY()
				|| highestBlockingY >= level.getMaxY())) return null;
		BlockPos support = inAir ? column : column.atY(highestBlockingY);
		BlockState state = level.getBlockState(support);
		boolean roof = LightningStrikeRules.roofCatch(highestBlockingY, requestedY);
		Vec3 point = requested;
		if (!inAir) {
			var shape = state.getCollisionShape(level, support);
			if (shape.isEmpty() && state.getFluidState().isEmpty()) return null;
			double surface = state.getFluidState().isEmpty() ? shape.bounds().maxY : 1.0;
			point = new Vec3(requested.x, support.getY() + surface + 0.02, requested.z);
		}
		double availableSky = level.getMaxY() - 0.1 - point.y;
		Vec3 sky = point.add(0.0, Math.max(0.0,
				Math.min(SKY_HEIGHT, availableSky)), 0.0);
		SpellFieldManager.RayWardHit ward = SpellFieldManager.firstHarmfulRayIntercept(
				level, caster.getUUID(), sky, point).orElse(null);
		boolean sanctuary = ward != null
				&& ward.counterplay() == VoidBeamRules.Counterplay.SANCTUARY;
		boolean kineticWard = ward != null
				&& ward.counterplay() == VoidBeamRules.Counterplay.KINETIC_WARD;
		if (ward != null) {
			point = ward.point();
			support = BlockPos.containing(point);
		}
		boolean amethyst = state.is(AmethystDampening.AMETHYST_BLOCKS)
				|| AmethystDampening.findPoweredWard(level, support).isPresent();
		LightningStrikeRules.Counterplay counterplay = LightningStrikeRules.environmentDecision(
				true, true, PowerProtection.isSafeZone(level, point), amethyst,
				sanctuary, kineticWard, state.is(PowersBlocks.DARKNESS),
				state.getFluidState().is(MagicFluidTags.WATER),
				state.is(PowersBlocks.PURE_LIGHT), roof);
		return new StrikeSite(sky, point, support, counterplay);
	}

	/** An aimed bolt lands at the feet on solid ground, even for a boss taller than the blast diameter. */
	private static double impactDistanceSqr(LivingEntity body, Vec3 point, UUID trackedTarget) {
		return body.getUUID().equals(trackedTarget)
				? body.getBoundingBox().distanceToSqr(point) : bodyCenter(body).distanceToSqr(point);
	}

	/** A breaking ward spent this beat. A chain or fork cannot immediately hit the exposed body. */
	private static void strikeWard(ServerLevel level, ServerPlayer caster, LivingEntity body,
			float damage, Set<UUID> struck) {
		if (damage > 0 && struck.add(body.getUUID())) {
			body.hurtServer(level, new PowerDamage.Lightning(caster), damage);
		}
	}

	/** Applies deterministic nearest-first body work and finds one legal wet source. */
	private static DamageResult damageTargets(ServerLevel level, ServerPlayer caster,
			StormTribunal tribunal, StrikeSite site, double radius,
			float centreDamage, LightningStrikeRules.Beat beat) {
		AABB bounds = AABB.ofSize(site.point().add(0.0, radius * 0.35, 0.0),
				radius * 2.0, radius * 2.3, radius * 2.0);
		List<LivingEntity> candidates = BoundedEntityCandidates.living(level, bounds,
				LightningStrikeRules.directCandidateLimit(),
				entity -> entity.isAlive() && entity != caster && !entity.isSpectator()
						&& impactDistanceSqr(entity, site.point(), tribunal.trackedTarget) <= radius * radius,
				Comparator.comparingDouble((LivingEntity entity) ->
						impactDistanceSqr(entity, site.point(), tribunal.trackedTarget)).thenComparing(
						entity -> entity.getStringUUID()));

		int limit = Math.min(LightningStrikeRules.targetLimit(
				tribunal.empoweredImpact, tribunal.ancientMastery), candidates.size());
		int affected = 0;
		LivingEntity chainOrigin = null;
		Set<UUID> struck = new LinkedHashSet<>();
		struck.add(caster.getUUID());
		long now = level.getServer().getTickCount();
		for (int index = 0; index < limit; index++) {
			LivingEntity target = candidates.get(index);
			if (tribunal.hits.getOrDefault(target.getUUID(), 0) >= 2) continue;
			if (!lineClear(level, site.point(), target)) {
				continue;
			}
			LightningStrikeRules.Counterplay counter = LightningStrikeBodyResolver.resolve(
					level, caster, target, site.point(), now, true);
			double distance = Math.sqrt(impactDistanceSqr(target, site.point(), tribunal.trackedTarget));
			float damage = (float) (centreDamage
					* LightningStrikeRules.falloff(distance, radius));
			if (counter != LightningStrikeRules.Counterplay.STRIKE) {
				if (counter == LightningStrikeRules.Counterplay.FORCEFIELD) {
					strikeWard(level, caster, target, damage, struck);
				}
				continue;
			}
			boolean hurt = damage > 0.0F
					&& target.hurtServer(level, new PowerDamage.Lightning(caster), damage);
			if (!hurt) {
				continue;
			}
			if (beat == LightningStrikeRules.Beat.PRIMARY && target instanceof com.powers.entity.FirstVessel vessel
					&& target.getUUID().equals(tribunal.trackedTarget)) {
				vessel.breakStormSeal(level);
			}
			recordHit(tribunal, target.getUUID());
			struck.add(target.getUUID());
			affected++;
			LightningStrikeRules.Counterplay secondary = LightningStrikeRules.secondaryDecision(
					true, BodyProxyManager.isProxy(target), EntityFreezeController.isFrozen(target));
			if (secondary != LightningStrikeRules.Counterplay.STRIKE) {
				continue;
			}
			if (tribunal.trueSight) reveal(target);
			if (beat == LightningStrikeRules.Beat.PRIMARY && chainOrigin == null
					&& target.isAlive()) {
				var medium = LightningConductanceRuntime.classify(level, target);
				if (medium != LightningStrikeRules.Conductance.NONE
						&& medium != LightningStrikeRules.Conductance.LIGHTNING_ROD) {
					chainOrigin = target;
				}
			}
		}
		return new DamageResult(affected, chainOrigin, struck, candidates.isEmpty());
	}

	/** Grows one unique nearest-neighbour chain and an optional one-node Communion fork. */
	private static int conduct(ServerLevel level, ServerPlayer caster,
			StormTribunal tribunal, LivingEntity origin, Set<UUID> struck) {
		LivingEntity current = origin;
		int affected = 0;
		double range = LightningStrikeRules.chainRange(tribunal.empoweredImpact);
		int limit = LightningStrikeRules.chainLimit(
				tribunal.empoweredImpact, tribunal.ancientMastery);
		for (int link = 0; link < limit; link++) {
			LivingEntity next = nearestConductiveCandidate(level, caster, current, struck, range);
			if (next == null) break;
			LightningStrikeRules.Conductance medium =
					LightningConductanceRuntime.classify(level, next);
			LightningStrikeRules.Counterplay counter = LightningStrikeBodyResolver.resolve(
					level, caster, next, bodyCenter(current),
					level.getServer().getTickCount(), true);
			double distance = current.distanceTo(next);
			boolean loaded = LoadedChunks.contains(level, next.blockPosition());
			if (!lineClear(level, bodyCenter(current), next)) {
				break;
			}
			if (medium == LightningStrikeRules.Conductance.LIGHTNING_ROD) {
				break;
			}
			if (!LightningStrikeRules.chainEligible(medium, loaded,
					struck.contains(next.getUUID()), distance, range, counter)) {
				if (counter == LightningStrikeRules.Counterplay.FORCEFIELD) {
					float attempted = (float) (tribunal.baseDamage
							* LightningStrikeRules.chainDamageMultiplier(link, medium));
					strikeWard(level, caster, next, attempted, struck);
				}
				break;
			}

			float damage = (float) (tribunal.baseDamage
					* LightningStrikeRules.chainDamageMultiplier(link, medium));
			if (damage <= 0.0F
					|| !next.hurtServer(level, new PowerDamage.Lightning(caster), damage)) {
				break;
			}
			struck.add(next.getUUID());
			recordHit(tribunal, next.getUUID());
			affected++;
			LightningStrikeRules.Counterplay secondary = LightningStrikeRules.secondaryDecision(
					true, BodyProxyManager.isProxy(next), EntityFreezeController.isFrozen(next));
			if (secondary != LightningStrikeRules.Counterplay.STRIKE) {
				break;
			}
			if (tribunal.trueSight) reveal(next);
			if (LightningStrikeRules.forkAllowed(tribunal.soulEcho, link)) {
				affected += fork(level, caster, tribunal, next, struck, range);
			}
			current = next;
		}
		return affected;
	}

	/** Resolves Communion's reduced branch independently without extending the main chain. */
	private static int fork(ServerLevel level, ServerPlayer caster,
			StormTribunal tribunal, LivingEntity origin, Set<UUID> struck, double range) {
		LivingEntity target = nearestConductiveCandidate(level, caster, origin, struck, range);
		if (target == null) return 0;
		LightningStrikeRules.Conductance medium =
				LightningConductanceRuntime.classify(level, target);
		LightningStrikeRules.Counterplay counter = LightningStrikeBodyResolver.resolve(
				level, caster, target, bodyCenter(origin),
				level.getServer().getTickCount(), true);
		if (!lineClear(level, bodyCenter(origin), target)) {
			return 0;
		}
		if (medium == LightningStrikeRules.Conductance.LIGHTNING_ROD) {
			return 0;
		}
		if (!LightningStrikeRules.chainEligible(medium,
				LoadedChunks.contains(level, target.blockPosition()),
				struck.contains(target.getUUID()), origin.distanceTo(target), range, counter)) {
			if (counter == LightningStrikeRules.Counterplay.FORCEFIELD) {
				float attempted = (float) (tribunal.baseDamage
						* LightningStrikeRules.forkDamageMultiplier()
						* LightningStrikeRules.conductanceDamageScale(medium));
				strikeWard(level, caster, target, attempted, struck);
			}
			return 0;
		}
		float damage = (float) (tribunal.baseDamage
				* LightningStrikeRules.forkDamageMultiplier()
				* LightningStrikeRules.conductanceDamageScale(medium));
		if (damage <= 0.0F
				|| !target.hurtServer(level, new PowerDamage.Lightning(caster), damage)) {
			return 0;
		}
		struck.add(target.getUUID());
		recordHit(tribunal, target.getUUID());
		LightningStrikeRules.Counterplay secondary = LightningStrikeRules.secondaryDecision(
				true, BodyProxyManager.isProxy(target), EntityFreezeController.isFrozen(target));
		if (secondary == LightningStrikeRules.Counterplay.STRIKE && tribunal.trueSight) {
			reveal(target);
		}
		return 1;
	}

	/** Finds the nearest unique conductive body without pre-skipping a protected blocker. */
	private static LivingEntity nearestConductiveCandidate(ServerLevel level, ServerPlayer caster,
			LivingEntity origin, Set<UUID> struck, double range) {
		List<LivingEntity> candidates = BoundedEntityCandidates.living(level,
				origin.getBoundingBox().inflate(range),
				LightningStrikeRules.chainCandidateLimit(),
				candidate -> candidate.isAlive() && candidate != caster
						&& !candidate.isSpectator()
						&& !struck.contains(candidate.getUUID())
						&& candidate.distanceToSqr(origin) <= range * range
						&& LoadedChunks.contains(level, candidate.blockPosition())
						&& LightningConductanceRuntime.classify(level, candidate)
								!= LightningStrikeRules.Conductance.NONE,
				Comparator.comparingDouble((LivingEntity candidate) ->
						candidate.distanceToSqr(origin)).thenComparing(
						candidate -> candidate.getStringUUID()));
		return candidates.isEmpty() ? null : candidates.getFirst();
	}

	/** Insight reveals only a body that accepted damage and can carry secondary magic. */
	private static void reveal(LivingEntity target) {
		if (target instanceof ServerPlayer player) InvisibilityToggleAbility.reveal(player);
		target.addEffect(PowerStatusEffects.hidden(MobEffects.GLOWING, 80,
				0, true, true));
	}

	/** Records no more than two authored verdict hits per body and sixty-four identities. */
	private static void recordHit(StormTribunal tribunal, UUID target) {
		if (!tribunal.hits.containsKey(target)
				&& tribunal.hits.size() >= MAX_HIT_HISTORY) {
			UUID eldest = tribunal.hits.keySet().iterator().next();
			tribunal.hits.remove(eldest);
		}
		tribunal.hits.merge(target, 1, Integer::sum);
	}

	/** Prevents radial and chained electricity from crossing ordinary collision. */
	private static boolean lineClear(ServerLevel level, Vec3 impact, LivingEntity target) {
		Vec3 start = impact.add(0.0, 0.24, 0.0);
		HitResult hit = level.clip(new ClipContext(start, bodyCenter(target),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target));
		return hit.getType() == HitResult.Type.MISS;
	}

	private static Vec3 bodyCenter(LivingEntity entity) {
		return entity.position().add(0.0, entity.getBbHeight() * 0.52, 0.0);
	}

	private static boolean finite(Vec3 vector) {
		return vector != null && Double.isFinite(vector.x)
				&& Double.isFinite(vector.y) && Double.isFinite(vector.z);
	}
}
