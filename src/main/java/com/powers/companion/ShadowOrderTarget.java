package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.network.NamedLivingTargetIndex;
import com.powers.network.NamedTargetRules;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;

import java.util.Comparator;
import java.util.Locale;
import java.util.Set;

/** Resolves explicit commands against loaded identities. A failed name never falls back to a bystander. */
record ShadowOrderTarget(LivingEntity target, String failure) {
	private static final Set<String> MOB = Set.of("mob", "mobs", "creature", "thing", "entity");
	private static final Set<String> HOSTILE = Set.of("hostile", "hostile mob", "monster", "monsters", "enemy", "enemies", "threat");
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

	private static ShadowOrderTarget followUp(ServerPlayer owner, ShadowCompanionEntity shadow, java.util.UUID mark) {
		var entity = owner.level().getEntity(mark);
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
		return resolve(owner, shadow, request.subject(), request.original());
	}

	static ShadowOrderTarget cast(ServerPlayer owner, ShadowCompanionEntity shadow, ShadowRequest request) {
		if (request.targetName().equals("me") && (request.subject().equals("forcefield")
				|| request.subject().equals("powers:forcefield"))) return new ShadowOrderTarget(owner, null);
		if (!request.targetName().isBlank()) return resolve(owner, shadow, request.targetName(), request.original());
		LivingEntity target = shadow.getTarget();
		if (ShadowSight.active(owner) || target == null || !target.isAlive()) target = aimed(owner, shadow);
		return new ShadowOrderTarget(target, null);
	}

	private static LivingEntity aimed(ServerPlayer owner, ShadowCompanionEntity shadow) {
		return ShadowSight.active(owner) ? ShadowSight.target(owner, shadow)
				: PowerTargeting.findLivingTarget(owner, 128.0);
	}

	private static ShadowOrderTarget resolve(ServerPlayer owner, ShadowCompanionEntity shadow,
			String description, String original) {
		boolean pronoun = FOLLOW_UP.matcher(original).find();
		if (pronoun) {
			var session = PrivateCompanionManager.session(owner.getUUID());
			if (session != null && session.lastOrderTarget != null) return followUp(owner, shadow, session.lastOrderTarget);
			if (original.matches("(?i).*(?:again|once more|one more time)[!?.]*$")) return new ShadowOrderTarget(null, "lost_mark");
		}
		String query = description.toLowerCase(Locale.ROOT).replaceFirst("^(?:this|that|the|a|an|some|any) ", "");
		if (query.equals("my attacker") || query.equals("your attacker")
				|| query.matches("(?:(?:one|mob|thing|enemy) (?:that |who )?|who(?:ever)? |what(?:ever)? )(?:just )?(?:attacked|hit|hurt|shot|is attacking|attacking|is shooting) (?:me|you)")) {
			LivingEntity attacker = ShadowCombatController.recentAttacker(query.endsWith("you")
					|| query.startsWith("your ") ? shadow : owner);
			return attacker == null ? new ShadowOrderTarget(null, "no_attacker") : checked(owner, shadow, attacker);
		}
		if (!pronoun && query.matches("this|that|one|my target|(?:what|who|whatever|whoever|one|mob|thing) (?:i'm|im|i am) (?:looking|aiming|pointing) at")) {
			return checked(owner, shadow, aimed(owner, shadow));
		}
		boolean nearest = query.startsWith("nearest ") || query.startsWith("closest ");
		String type = query.replaceFirst("^(?:nearest|closest|nearby) ", "").replaceFirst(" (?:nearby|near me|to me)$", "");
		boolean general = query.isBlank() || pronoun;
		boolean mob = MOB.contains(type);
		boolean hostile = HOSTILE.contains(type);
		boolean species = !general && !mob && !hostile;
		if (species && !nearest) {
			var resolved = NamedLivingTargetIndex.resolve(owner.level().getServer(), description);
			if (resolved.status() == NamedTargetRules.Status.AMBIGUOUS) return new ShadowOrderTarget(null, "ambiguous_target");
			if (resolved.target() != null) return checked(owner, shadow, resolved.target());
		}
		if (!nearest) {
			LivingEntity sighted = aimed(owner, shadow);
			if (sighted != null && sighted != shadow && sighted != owner
					&& (general || mob && sighted instanceof Mob || hostile && sighted instanceof Enemy
					|| species && species(sighted, type))) return checked(owner, shadow, sighted);
			// A generic order can refer to a real attacker, never to an arbitrary nearby player.
			LivingEntity current = shadow.getTarget();
			if (!(current instanceof Enemy) && !shadow.followingAttackOrder()) current = null;
			// Neutral mobs and players count when they actually attacked, even if already targeted.
			for (LivingEntity threat : new LivingEntity[]{ShadowCombatController.recentAttacker(owner),
					ShadowCombatController.recentAttacker(shadow), current}) {
				if (threat != null && (general || hostile || mob && threat instanceof Mob || species && species(threat, type))
						&& ShadowCombatController.canPursue(owner, shadow, threat)) return checked(owner, shadow, threat);
			}
			// After a stop, "it" needs a real referent. Never substitute a random bystander.
			if (pronoun) return new ShadowOrderTarget(null, "no_target");
		}
		int range = ShadowCombatController.PURSUIT_RANGE;
		var observer = ShadowSight.active(owner) ? shadow : owner;
		for (LivingEntity candidate : BoundedEntityCandidates.living(owner.level(), owner.getBoundingBox().inflate(range),
				ShadowCombatController.MAX_TARGET_CANDIDATES,
				e -> e != shadow && !(e instanceof ShadowCompanionEntity)
						&& (species ? species(e, type) : e instanceof Enemy)
						&& !(e instanceof OwnableEntity pet && pet.getOwnerReference() != null)
						&& !(e instanceof AbstractHorse horse && horse.isTamed()),
				Comparator.comparingDouble(e -> observer.distanceToSqr(e)))) {
			if (ShadowCombatController.opponent(owner, shadow, candidate)
					&& ShadowCombatController.canPursue(owner, shadow, candidate)
					&& ShadowSenses.observable(owner, candidate) && observer.hasLineOfSight(candidate))
				return new ShadowOrderTarget(candidate, null);
		}
		return new ShadowOrderTarget(null, species ? "no_target" : "no_hostile");
	}

	private static boolean species(LivingEntity entity, String query) {
		if (!(entity instanceof Mob)) return false;
		String path = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
		String name = path.replace('_', ' ');
		return path.equals(query) || name.equals(query) || (name + "s").equals(query)
				|| (name + "es").equals(query);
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
