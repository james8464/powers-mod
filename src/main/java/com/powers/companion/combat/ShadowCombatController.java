package com.powers.companion.combat;

import com.powers.ai.PerceptionQueryProfile;
import com.powers.ai.PerceptionSnapshotRules;
import com.powers.ai.PerceptionSnapshotService;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.companion.ShadowCompanionStore;
import com.powers.companion.ShadowStance;
import com.powers.magic.participant.MagicParticipants;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.abilities.HorizonProjectiles;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Staggered controller: bounded target query, pure plan, one movement, optional one cast. */
public final class ShadowCombatController {
	public static final int MAX_TARGET_CANDIDATES = 64;
	public static final int PURSUIT_RANGE = 32;
	public static final int CREDIT_WINDOW_TICKS = 100;
	private static final int PLAN_INTERVAL = 10;
	private static final int CAST_INTERVAL = 20;
	private static final double MAX_LANE_AXIS_LENGTH = 96.0;
	private static final double MAX_LANE_VERTICAL_LENGTH = 48.0;
	private static final Map<UUID, RuntimeState> STATES = new HashMap<>();

	public record TickResult(boolean acted, String learnedState,
			ShadowTacticalPlanner.Decision decision) { }

	private static final class RuntimeState {
		private final ShadowLearningState learning;
		private final BoundedCombatLearner learner;
		private long lastCastAt = Long.MIN_VALUE / 2L;
		private long rescueReadyAt;
		private ShadowEncounterRole lastRole;
		private UUID creditTarget;
		private UUID resistedBy;
		private String resisted = "";
		private String lastReason = "";
		private long creditReadyAt;

		private RuntimeState(String encoded) {
			learning = ShadowLearningState.decode(encoded);
			learner = new BoundedCombatLearner(learning);
		}
	}

	private ShadowCombatController() {
	}

	public static boolean shouldPlan(int tick, long sessionId) {
		return Math.floorMod(tick, PLAN_INTERVAL) == Math.floorMod(sessionId, PLAN_INTERVAL);
	}

	public static TickResult tick(ServerLevel level, ShadowCompanionEntity shadow,
			ServerPlayer owner, int serverTick, long sessionId, ShadowRequestRange preference,
			String encodedLearning) {
		if (!shouldPlan(serverTick, sessionId)) return new TickResult(false, "", null);
		RuntimeState state = STATES.computeIfAbsent(shadow.getUUID(), ignored ->
				new RuntimeState(encodedLearning));
		String updated = completeCredit(level, owner, shadow, state, serverTick);
		boolean holding = ShadowCompanionStore.get(owner).stance() == ShadowStance.STAY && !shadow.followingAttackOrder();
		boolean canRescue = serverTick >= state.rescueReadyAt && serverTick - state.lastCastAt >= CAST_INTERVAL;
		boolean intercept = canRescue && shadow.revealed() && !holding && shadow.distanceToSqr(owner) <= 256
				&& shadow.energy() >= ShadowPowerCatalogue.find("forcefield").cost()
				&& !MagicShieldManager.global().active(owner.getUUID(), serverTick)
				&& !com.powers.companion.ShadowMagicState.actionsSuppressed(shadow) && incoming(owner);
		LivingEntity target = chooseTarget(level, owner, shadow, holding);
		// A shot can arrive before its shooter is visible. Preserve any chosen target.
		if ((intercept || canRescue && target != null && needsWard(ratio(owner), threatens(owner, target),
				serverTick, state.rescueReadyAt)) && ShadowPowerExecutor.protectOwner(level, shadow, owner, serverTick)) {
			state.rescueReadyAt = serverTick + 600L;
			state.lastCastAt = serverTick;
			state.lastRole = ShadowEncounterRole.RESCUE;
			state.lastReason = intercept ? "A shot was coming straight at you. I got my ward there first."
					: "You were bleeding and they were still on you. My ward bought you time.";
			if (target != null && !holding) move(shadow, owner, target, ShadowTacticalPlanner.Movement.INTERPOSE);
			return new TickResult(true, updated, new ShadowTacticalPlanner.Decision(state.lastRole,
					ShadowEngagementMode.RESCUE, ShadowPowerCatalogue.find("forcefield"),
					ShadowTacticalPlanner.Movement.INTERPOSE, 1, 1, 0));
		}
		if (target == null) {
			if (shadow.getTarget() != null) {
				shadow.setTarget(null);
				shadow.getNavigation().stop();
				if (!holding) shadow.getNavigation().moveTo(owner, 1.2);
				state.lastRole = ShadowEncounterRole.DISENGAGE;
				return new TickResult(false, updated, new ShadowTacticalPlanner.Decision(
						state.lastRole, ShadowEngagementMode.RECOVER, null,
						ShadowTacticalPlanner.Movement.RECOVER, 0.0, 0, 0));
			}
			return new TickResult(false, updated, null);
		}
		if (!holding) shadow.setTarget(target);
		shadow.getLookControl().setLookAt(target, 45, 45);

		boolean ordered = shadow.followingAttackOrder();
		boolean visible = shadow.hasLineOfSight(target);
		boolean unsafeFiringLane = !visible || allyInLane(level, owner, shadow, target);
		ShadowCombatFacts facts = facts(owner, shadow, target, preference, unsafeFiringLane);
		List<ShadowPowerAction> legal = new ArrayList<>(ShadowPowerCatalogue.actions().size());
		// Ordinary mobs pay in health. A participant can only give up its actual reserve.
		int reserve = ShadowDuel.NO_ENERGY_POOL;
		boolean ownerWarded = MagicShieldManager.global().active(owner.getUUID(), serverTick);
		for (ShadowPowerAction action : ShadowPowerCatalogue.actions()) {
			// A single-target bolt lands from above and has no splash. It may
			// bypass a crowded beam lane, but never a wall or a protection check.
			boolean overhead = ordered && visible && action.id().equals("lightning_strike");
			if (ordered && unsafeFiringLane && !overhead) continue;
			if (holding && action.intent() == ShadowPowerAction.Intent.MOBILITY) continue;
			if (!visible && ShadowPowerExecutor.requiresTarget(action.id())) continue;
			if (action.toggle() && ShadowPowerRuntime.active(owner.getUUID(), action.id())) continue;
			if (ownerWarded && facts.ownerHealthRatio() < .3
					&& action.intent() == ShadowPowerAction.Intent.DEFENSE) continue;
			if (action.cost() > shadow.energy()) continue;
			if (action.id().equals("energy_drain")) {
				var victim = MagicParticipants.resolve(target);
				if (victim.isPresent()) {
					reserve = victim.get().energy();
					if (reserve <= action.cost()) continue;
				}
			}
			if (ShadowPowerRuntime.canReserve(action.workClass(), serverTick)
					&& !(unsafeFiringLane && !overhead && action.range() == ShadowPowerAction.RangeMode.FAR
					&& action.intent() == ShadowPowerAction.Intent.OFFENSE)) legal.add(action);
		}
		boolean chilled = com.powers.entity.CombatCombinations.chilled(target);
		boolean closing = facts.distance() >= 6 && target.getKnownMovement().dot(
				owner.position().subtract(target.position()).normalize()) > 0.12;
		// A stationary mark still needs a damaging opener. Reuse the ice-to-beam sequence.
		boolean defending = shadow.revealed() && recentAttacker(shadow) == target;
		boolean openWithIce = ordered || defending || closing || facts.ownerThreatened() || facts.targetRanged();
		boolean clear = (chilled || openWithIce) && !unsafeFiringLane;
		ShadowTacticalPlanner.Decision decision = ShadowTacticalPlanner.choose(legal, facts,
				state.learning, clear && chilled, clear && openWithIce);
		ShadowDuel.Plan plan = null;
		if (ordered) {
			if (visible && !facts.suppressed()) {
				var position = new ShadowDuel.State(target.getHealth() + target.getAbsorptionAmount(), target.getMaxHealth(),
						com.powers.entity.CombatCombinations.wardIntegrity(level, target),
						target.getY() > shadow.getEyeY() + 1 && !target.onGround(), chilled,
						target.canFreeze() && !target.isOnFire(), facts.energyRatio() < .22 || facts.shadowHealthRatio() < .4,
						closing || facts.ownerThreatened(), shadow.energy(), reserve,
						target.getUUID().equals(state.resistedBy) ? state.resisted : "");
				plan = ShadowDuel.choose(legal, position, state.learning, facts.contextKey(decision.mode()),
						facts.archetype().name().toLowerCase(java.util.Locale.ROOT));
			}
			decision = new ShadowTacticalPlanner.Decision(decision.role(), decision.mode(),
					plan == null ? null : plan.action(), decision.movement(), plan == null ? 0 : plan.score(),
					decision.evaluatedCount(), decision.rejectedUnsafeCount());
		} else if (!clear) decision = maybeExplore(decision, legal, facts, shadow);
		state.lastRole = decision.role();
		boolean reposition = (ordered || defending) && !clear && decision.role() != ShadowEncounterRole.DISENGAGE
				&& decision.role() != ShadowEncounterRole.RESCUE;
		if (!holding) move(shadow, owner, target, reposition ? ShadowTacticalPlanner.Movement.ORBIT : decision.movement());
		if (decision.action() == null || serverTick - state.lastCastAt < CAST_INTERVAL) {
			return new TickResult(false, updated, decision);
		}
		var result = ShadowPowerExecutor.execute(level, shadow, target, decision.action(),
				new ShadowPowerExecutor.ExecutionContext(owner, !ordered, serverTick));
		if (!result.success()) {
			if (ordered && result.reason().equals("countered_or_blocked")) {
				state.resistedBy = target.getUUID();
				state.resisted = decision.action().id();
			}
			return new TickResult(false, updated, decision);
		}
		state.lastReason = plan == null ? "" : unsafeFiringLane
				? "Someone crossed my line of fire. I sent a bolt down from above." : plan.reason();
		state.resistedBy = null;
		state.lastCastAt = serverTick;
		String context = facts.contextKey(decision.mode());
		String type = facts.archetype().name().toLowerCase();
		if (state.learner.openCredit(context, type, decision.action().id(), serverTick,
				ratio(target), ratio(owner), ratio(shadow))) {
			state.creditTarget = target.getUUID();
			state.creditReadyAt = serverTick + CREDIT_WINDOW_TICKS;
		}
		state.learning.rememberChoice(context, type, decision.action().id());
		updated = state.learning.encode();
		return new TickResult(true, updated, decision);
	}

	private static ShadowTacticalPlanner.Decision maybeExplore(
			ShadowTacticalPlanner.Decision chosen, List<ShadowPowerAction> legal,
			ShadowCombatFacts facts, ShadowCompanionEntity shadow) {
		boolean unsafe = facts.suppressed() || facts.boss() || facts.ownerHealthRatio() < .5
				|| facts.shadowHealthRatio() < .5 || facts.allyInFiringLane();
		if (chosen.action() == null || !BoundedCombatLearner.shouldExplore(
				shadow.getRandom().nextDouble(), unsafe, 0)) return chosen;
		for (ShadowPowerAction candidate : legal) {
			if (!candidate.id().equals(chosen.action().id())
					&& candidate.intent() == chosen.action().intent()) {
				return new ShadowTacticalPlanner.Decision(chosen.role(), chosen.mode(), candidate,
						chosen.movement(), chosen.score(), chosen.evaluatedCount(),
						chosen.rejectedUnsafeCount());
			}
		}
		return chosen;
	}

	/** A reason belongs to one successful pulse, never a planned or failed attack. */
	public static String reason(ShadowCompanionEntity body, long tick) {
		var state = STATES.get(body.getUUID());
		return state == null || state.lastCastAt != tick ? "" : state.lastReason;
	}

	public static void clearBody(UUID body) {
		STATES.remove(body);
	}

	public static void clear() {
		STATES.clear();
	}

	public record Diagnostics(int bodies, int contexts, int targetTypes, int creditWindows,
			String roles) { }

	public static Diagnostics diagnostics() {
		int contexts = 0;
		int types = 0;
		int credits = 0;
		Map<ShadowEncounterRole, Integer> roles = new EnumMap<>(ShadowEncounterRole.class);
		for (RuntimeState state : STATES.values()) {
			contexts += state.learning.contextCount();
			types += state.learning.typeCount();
			if (state.learner.activeCredit()) credits++;
			if (state.lastRole != null) roles.merge(state.lastRole, 1, Integer::sum);
		}
		String roleSummary = java.util.Arrays.stream(ShadowEncounterRole.values())
				.filter(role -> roles.containsKey(role))
				.map(role -> role.name().toLowerCase(java.util.Locale.ROOT)
						+ "=" + roles.get(role))
				.collect(java.util.stream.Collectors.joining(","));
		return new Diagnostics(STATES.size(), contexts, types, credits,
				roleSummary.isEmpty() ? "none" : roleSummary);
	}

	private static String completeCredit(ServerLevel level, ServerPlayer owner,
			ShadowCompanionEntity shadow, RuntimeState state, int tick) {
		if (!state.learner.activeCredit() || tick < state.creditReadyAt) return "";
		LivingEntity target = state.creditTarget == null ? null
				: level.getEntity(state.creditTarget) instanceof LivingEntity living ? living : null;
		state.learner.completeCredit(tick, target == null || !target.isAlive() ? 0.0 : ratio(target),
				ratio(owner), ratio(shadow));
		state.creditTarget = null;
		return state.learning.encode();
	}

	private static boolean incoming(ServerPlayer owner) {
		AABB body = owner.getBoundingBox().inflate(.35);
		for (var shot : HorizonProjectiles.nearby(owner, body.inflate(16))) {
			Vec3 start = shot.position();
			Vec3 velocity = shot.getDeltaMovement().subtract(owner.getDeltaMovement());
			if (velocity.dot(body.getCenter().subtract(start)) <= 0) continue;
			var hit = body.clip(start, start.add(velocity.scale(8)));
			if (hit.isEmpty()) continue;
			double time = start.distanceTo(hit.get()) / velocity.length();
			Vec3 end = start.add(shot.getDeltaMovement().scale(time));
			if (owner.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
					ClipContext.Fluid.NONE, shot)).getType() == HitResult.Type.MISS) return true;
		}
		return false;
	}

	static boolean needsWard(double health, boolean threatened, long tick, long readyAt) {
		return health > 0 && health <= .45 && threatened && tick >= readyAt;
	}

	private static boolean threatens(ServerPlayer owner, LivingEntity target) {
		return target == recentAttacker(owner) || target instanceof Mob mob && mob.getTarget() == owner;
	}

	public static LivingEntity recentAttacker(LivingEntity victim) {
		if (victim.tickCount - victim.getLastHurtByMobTimestamp() >= 100) return null;
		var attacker = victim.getLastHurtByMob();
		return attacker != null && attacker.isAlive() && attacker.level() == victim.level() ? attacker : null;
	}

	private static LivingEntity chooseTarget(ServerLevel level, ServerPlayer owner,
			ShadowCompanionEntity shadow, boolean holding) {
		if (shadow.followingAttackOrder()) {
			if (canPursue(owner, shadow, shadow.getTarget())) return shadow.getTarget();
			shadow.orderAttack(null);
			shadow.getNavigation().stop();
		}
		if (shadow.standingDown()) return null;
		if (holding) {
			var attacker = shadow.revealed() ? recentAttacker(shadow) : null;
			return canPursue(owner, shadow, attacker) ? attacker : null;
		}
		LivingEntity[] preferredTargets = {
				recentAttacker(owner), shadow.revealed() ? recentAttacker(shadow) : null, shadow.getTarget(),
				owner.tickCount - owner.getLastHurtMobTimestamp() < 100 ? owner.getLastHurtMob() : null};
		for (LivingEntity preferred : preferredTargets) {
			if (canPursue(owner, shadow, preferred)) return preferred;
		}
		LivingEntity fallback = null;
		for (var observation : PerceptionSnapshotService.observe(level, owner.position(),
				24.0, 12.0, MAX_TARGET_CANDIDATES,
				candidate -> candidate.monster() && !candidate.darknessAligned(),
				PerceptionQueryProfile.SHADOW_TARGET)) {
			LivingEntity candidate = PerceptionSnapshotService.resolve(level, observation);
			if (!canPursue(owner, shadow, candidate)) continue;
			if (threatens(owner, candidate)) return candidate;
			if (fallback == null) fallback = candidate;
		}
		return fallback;
	}

	public static boolean canPursue(ServerPlayer owner, ShadowCompanionEntity shadow,
			LivingEntity target) {
		boolean directed = target != null && shadow.getTarget() == target && shadow.followingAttackOrder();
		return (directed ? orderable(owner, shadow, target) : opponent(owner, shadow, target))
				&& owner.distanceToSqr(target) <= PURSUIT_RANGE * PURSUIT_RANGE
				&& PowerProtection.mayHarm(owner, target)
				&& !SpellFieldManager.isSanctuaryProtected(owner.level(), target);
	}

	public static boolean opponent(ServerPlayer owner, ShadowCompanionEntity shadow, LivingEntity target) {
		return orderable(owner, shadow, target) && !target.entityTags().contains(SkillSystem.DARKNESS_TAG);
	}

	/** Explicit owner orders may override shared Darkness, never PvP or team policy. */
	public static boolean orderable(ServerPlayer owner, ShadowCompanionEntity shadow, LivingEntity target) {
		return target != null && target.isAlive() && target != owner && target != shadow
				&& target.level() == shadow.level() && target.level() == owner.level()
				&& !target.isSpectator() && !(target instanceof ServerPlayer player && player.isCreative())
				&& (!(target instanceof ServerPlayer player) || owner.canHarmPlayer(player))
				&& !owner.isAlliedTo(target) && !shadow.isAlliedTo(target);
	}

	private static ShadowCombatFacts facts(ServerPlayer owner, ShadowCompanionEntity shadow,
			LivingEntity target, ShadowRequestRange preference, boolean allyInLane) {
		var damage = target.getAttribute(Attributes.ATTACK_DAMAGE);
		double attack = damage == null ? 0.0 : damage.getValue();
		return new ShadowCombatFacts(Math.sqrt(shadow.distanceToSqr(target)), ratio(target),
				Math.clamp(attack / 24.0, 0.0, 1.0), target instanceof RangedAttackMob,
				target.getMaxHealth() >= 200.0F, ratio(owner), ratio(shadow),
				shadow.energy() / 1850.0, com.powers.companion.ShadowMagicState.actionsSuppressed(shadow),
				allyInLane, threatens(owner, target), preference);
	}

	private static boolean allyInLane(ServerLevel level, ServerPlayer owner,
			ShadowCompanionEntity shadow, LivingEntity target) {
		Vec3 from = shadow.getEyePosition();
		Vec3 to = target.getEyePosition();
		Vec3 delta = to.subtract(from);
		if (Math.abs(delta.x) > MAX_LANE_AXIS_LENGTH
				|| Math.abs(delta.z) > MAX_LANE_AXIS_LENGTH
				|| Math.abs(delta.y) > MAX_LANE_VERTICAL_LENGTH) return true;
		Vec3 center = from.add(to).scale(0.5);
		AABB lane = new AABB(from, to).inflate(1.5);
		for (var observation : PerceptionSnapshotService.observe(level, lane, center, 16,
				candidate -> !candidate.entityId().equals(shadow.getUUID())
						&& !candidate.entityId().equals(target.getUUID())
						&& PerceptionSnapshotRules.withinSegmentLane(candidate, from, to, 1.5),
				PerceptionQueryProfile.ALLY_LANE)) {
			var other = PerceptionSnapshotService.resolve(level, observation);
			if (other == null) continue;
			// A precise shot has no splash. The old blast margin put the owner in
			// the way of nearly every shot fired from just behind their shoulder.
			if (!shadow.followingAttackOrder() || other.getBoundingBox().inflate(.12).clip(from, to).isPresent()) return true;
		}
		return false;
	}

	private static void move(ShadowCompanionEntity shadow, ServerPlayer owner,
			LivingEntity target, ShadowTacticalPlanner.Movement movement) {
		switch (movement) {
			case APPROACH -> shadow.getNavigation().moveTo(target, 1.3);
			case ORBIT -> {
				Vec3 direction = target.position().subtract(shadow.position()).normalize();
				Vec3 side = new Vec3(-direction.z, 0.0, direction.x);
				Vec3 point = target.position().subtract(direction.scale(8.0)).add(side.scale(4.0));
				shadow.getNavigation().moveTo(point.x, point.y, point.z, 1.15);
			}
			case RETREAT -> {
				Vec3 away = shadow.position().subtract(target.position());
				if (away.lengthSqr() > 1.0E-6) shadow.setDeltaMovement(
						shadow.getDeltaMovement().add(away.normalize().scale(0.65)));
			}
			case INTERPOSE -> {
				Vec3 point = owner.position().add(target.position()).scale(0.5);
				shadow.getNavigation().moveTo(point.x, point.y, point.z, 1.35);
			}
			case RECOVER -> shadow.getNavigation().moveTo(owner, 1.2);
		}
	}

	private static double ratio(LivingEntity entity) {
		return entity.getMaxHealth() <= 0 ? 0.0
				: Math.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0, 1.0);
	}

}
