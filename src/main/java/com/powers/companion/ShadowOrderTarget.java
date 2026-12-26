package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.network.NamedLivingTargetIndex;
import com.powers.network.NamedTargetRules;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Resolves explicit commands against loaded identities. A failed name never falls back to a bystander. */
record ShadowOrderTarget(LivingEntity target, String failure) {
	private static final java.util.regex.Pattern FOLLOW_UP = java.util.regex.Pattern.compile(
			"(?i)\\b(?:him|her|them|it)(?=\\s+with\\b|(?:\\s+(?:please|now|off|out))?[!?.]*$)"
					+ "|^(?:(?:do|cast|use) (?:that|it) |same )?(?:again|once more|one more time)[!?.]*$");

	void remember(ServerPlayer owner, PrivateCompanionSession session, ShadowRequest request, String id) {
		boolean aimed = ShadowPowerExecutor.requiresTarget(id) && target != null;
		if (aimed) session.lastOrderTarget = target.getUUID();
		String task = target == owner && id.equals("forcefield") ? "ward_owner" : aimed ? "use_power" : "self_power";
		ShadowCompanionStore.update(owner, state -> {
			var memory = state.memory();
			if (aimed) memory = memory.rememberReferent(ShadowConversationMemory.ReferentType.ENTITY,
					target.getName().getString());
			return state.withMemory(memory.rememberReferent(ShadowConversationMemory.ReferentType.POWER, request.subject())
					.rememberReferent(ShadowConversationMemory.ReferentType.TASK, task));
		});
	}

	private static ShadowOrderTarget followUp(ServerPlayer owner, ShadowCompanionEntity shadow) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null || session.lastOrderTarget == null) return new ShadowOrderTarget(null, "no_target");
		var entity = owner.level().getEntity(session.lastOrderTarget);
		return entity instanceof LivingEntity living && living.isAlive()
				? checked(owner, shadow, living) : new ShadowOrderTarget(null, "lost_mark");
	}

	static ShadowOrderTarget attack(ServerPlayer owner, ShadowCompanionEntity shadow, ShadowRequest request) {
		if (request.kind() == ShadowRequest.Kind.DEFEND) {
			if (request.subject().equals("owner")) return checked(owner, shadow, owner.getLastAttacker());
			var resolved = NamedLivingTargetIndex.resolve(owner.level().getServer(), request.subject());
			if (resolved.status() == NamedTargetRules.Status.AMBIGUOUS) {
				return new ShadowOrderTarget(null, "ambiguous_target");
			}
			LivingEntity ally = resolved.target();
			if (ally == null || !ally.isAlive() || ally.level() != owner.level()
					|| ally.distanceToSqr(owner) > ShadowCombatController.PURSUIT_RANGE * ShadowCombatController.PURSUIT_RANGE) return new ShadowOrderTarget(null, "no_target");
			// Defending someone must never select that person as the attack target.
			var attacker = ally.getLastAttacker();
			return checked(owner, shadow, attacker == ally ? null : attacker);
		}
		if (FOLLOW_UP.matcher(request.original()).find()) return followUp(owner, shadow);
		if (!request.subject().isBlank()) return named(owner, shadow, request.subject());
		return checked(owner, shadow, aimed(owner, shadow));
	}

	static ShadowOrderTarget cast(ServerPlayer owner, ShadowCompanionEntity shadow, ShadowRequest request) {
		if (request.targetName().equals("me") && (request.subject().equals("forcefield")
				|| request.subject().equals("powers:forcefield"))) return new ShadowOrderTarget(owner, null);
		if (!request.targetName().isBlank() && FOLLOW_UP.matcher(request.original()).find()) return followUp(owner, shadow);
		if (!request.targetName().isBlank()) return named(owner, shadow, request.targetName());
		LivingEntity target = shadow.getTarget();
		if (ShadowSight.active(owner) || target == null || !target.isAlive()) target = aimed(owner, shadow);
		return new ShadowOrderTarget(target, null);
	}

	private static LivingEntity aimed(ServerPlayer owner, ShadowCompanionEntity shadow) {
		return ShadowSight.active(owner) ? ShadowSight.target(owner, shadow)
				: PowerTargeting.findLivingTarget(owner, 128.0);
	}

	private static ShadowOrderTarget named(ServerPlayer owner, ShadowCompanionEntity shadow, String name) {
		var resolved = NamedLivingTargetIndex.resolve(owner.level().getServer(), name);
		if (resolved.status() == NamedTargetRules.Status.AMBIGUOUS) {
			return new ShadowOrderTarget(null, "ambiguous_target");
		}
		return checked(owner, shadow, resolved.target());
	}

	private static ShadowOrderTarget checked(ServerPlayer owner, ShadowCompanionEntity shadow, LivingEntity target) {
		if (target == null) return new ShadowOrderTarget(null, "no_target");
		if (!ShadowCombatController.orderable(owner, shadow, target)) return new ShadowOrderTarget(null, "friendly_target");
		int range = ShadowCombatController.PURSUIT_RANGE;
		if (owner.distanceToSqr(target) > range * range) return new ShadowOrderTarget(null, "target_too_far");
		if (!PowerProtection.mayHarm(owner, target)
				|| SpellFieldManager.isSanctuaryProtected((ServerLevel) owner.level(), target)) {
			return new ShadowOrderTarget(null, "protected_target");
		}
		return new ShadowOrderTarget(target, null);
	}
}
