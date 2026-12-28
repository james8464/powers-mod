package com.powers.protection;

import com.powers.companion.ShadowCompanionEntity;
import com.powers.mind.BodyProxyManager;
import com.powers.config.PowersConfig;
import com.powers.config.PowersConfigLoader;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.player.PlayerPowers;
import com.powers.magic.participant.MagicParticipants;
import com.powers.power.abilities.ControlResistance;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Central server-authoritative policy for safe zones, consent, and terrain mutation. */
public final class PowerProtection {
	private PowerProtection() {
	}

	public static boolean isSafeZone(ServerLevel level, Vec3 position) {
		String dimension = level.dimension().identifier().toString();
		for (PowersConfig.SafeZone zone : PowersConfigLoader.get().safeZones()) {
			if (!zone.dimension().equals(dimension)) continue;
			double dx = position.x - zone.x();
			double dy = position.y - zone.y();
			double dz = position.z - zone.z();
			if (dx * dx + dy * dy + dz * dz <= zone.radius() * zone.radius()) return true;
		}
		return false;
	}

	public static ProtectionDecision blockDecision(ServerPlayer caster, ServerLevel level, BlockPos pos) {
		return blockDecision((LivingEntity) caster, level, pos);
	}

	/** Entity-safe terrain decision used by Shadow, guardians, and player powers. */
	public static ProtectionDecision blockDecision(LivingEntity caster, ServerLevel level, BlockPos pos) {
		ResolvedPowerPolicy policy = ResolvedPowerPolicy.resolve(level);
		if (com.powers.realm.MiddleworldOutpostManager.protects(level)) return ProtectionDecision.DENY_SAFE_ZONE;
		ProtectionDecision builtIn = blockDecision(policy, isSafeZone(level, Vec3.atCenterOf(pos)),
				level.getBlockEntity(pos) != null);
		if (builtIn != ProtectionDecision.ALLOW) return builtIn;
		boolean adapterAllows = adapterAllows(ProtectionAction.TERRAIN,
				caster == null ? null : caster.getUUID(), null, level, pos);
		return blockDecision(policy, false, false, adapterAllows);
	}

	public static ProtectionDecision blockDecision(PowersConfig config, boolean safeZone, boolean blockEntity) {
		if (safeZone) return ProtectionDecision.DENY_SAFE_ZONE;
		if (!config.allowTerrainDamage()) return ProtectionDecision.DENY_TERRAIN;
		if (blockEntity && !config.allowBlockEntityDamage()) return ProtectionDecision.DENY_BLOCK_ENTITY;
		return ProtectionDecision.ALLOW;
	}

	public static ProtectionDecision blockDecision(ResolvedPowerPolicy policy,
			boolean safeZone, boolean blockEntity) {
		return blockDecision(policy, safeZone, blockEntity, true);
	}

	public static ProtectionDecision blockDecision(ResolvedPowerPolicy policy,
			boolean safeZone, boolean blockEntity, boolean adapterAllows) {
		if (safeZone) return ProtectionDecision.DENY_SAFE_ZONE;
		if (!policy.allowTerrainDamage()) return ProtectionDecision.DENY_TERRAIN;
		if (blockEntity && !policy.allowBlockEntityDamage()) return ProtectionDecision.DENY_BLOCK_ENTITY;
		return adapterAllows ? ProtectionDecision.ALLOW : ProtectionDecision.DENY_ADAPTER;
	}

	public static boolean mayAffectBlock(ServerPlayer caster, ServerLevel level, BlockPos pos) {
		return blockDecision(caster, level, pos) == ProtectionDecision.ALLOW;
	}

	/** Entity-safe terrain mutation check. */
	public static boolean mayAffectBlock(LivingEntity caster, ServerLevel level, BlockPos pos) {
		return blockDecision(caster, level, pos) == ProtectionDecision.ALLOW;
	}

	/** Bulk terrain operations use the current batch policy and the state being replaced.
	 * Safe zones and external claim adapters still run separately at each position. */
	public static boolean mayAffectBlock(ServerLevel level, BlockPos pos,
			ResolvedPowerPolicy policy, net.minecraft.world.level.block.state.BlockState state) {
		if (com.powers.realm.MiddleworldOutpostManager.protects(level)) return false;
		boolean safe = !PowersConfigLoader.get().safeZones().isEmpty() && isSafeZone(level, Vec3.atCenterOf(pos));
		return blockDecision(policy, safe, state.hasBlockEntity()) == ProtectionDecision.ALLOW
				&& adapterAllows(ProtectionAction.TERRAIN, null, null, level, pos);
	}

	/** Unowned persistent/spread mutation check. */
	public static boolean mayAffectBlock(ServerLevel level, BlockPos pos) {
		return blockDecision((LivingEntity) null, level, pos) == ProtectionDecision.ALLOW;
	}

	public static boolean mayForceMove(ServerPlayer caster, ServerPlayer target) {
		return targetAccess(caster, target, ConsentKind.TELEPORT, false, null);
	}

	/** Entity-safe overload used by knockback, levitation and time powers. */
	public static boolean mayForceMove(ServerPlayer caster, LivingEntity target) {
		return caster == target || targetAccess(caster, target, ConsentKind.TELEPORT, false, null);
	}

	/** Save the consent owner at the start of a sustained pull. A free cast has no override. */
	public static UUID paidMovementOverride(ServerPlayer caster, LivingEntity target) {
		return paidOverride(caster, target, ConsentKind.TELEPORT);
	}

	/** Revalidate the current claim, resistance and consent without charging an admission fee again. */
	public static boolean mayContinueForceMove(ServerPlayer caster, LivingEntity target, UUID overrideRecipient) {
		return caster == target || targetAccess(caster, target, ConsentKind.TELEPORT, true, overrideRecipient);
	}

	/** Hostile contact must respect the person behind a projected body, even on pressure-only hits. */
	public static boolean hostileTarget(ServerPlayer caster, LivingEntity target) {
		if (caster == target || caster.level() != target.level() || !target.isAlive() || target.isSpectator()
				|| caster.isAlliedTo(target)) return false;
		if (target instanceof ShadowCompanionEntity shadow
				&& (!shadow.revealed() || caster.getUUID().equals(shadow.ownerId()))) return false;
		if (BodyProxyManager.isProxy(target)) {
			var owner = caster.level().getServer().getPlayerList().getPlayer(BodyProxyManager.mindIdentity(target));
			return owner != null && caster != owner && !owner.isCreative()
					&& !caster.isAlliedTo(owner) && caster.canHarmPlayer(owner);
		}
		return !(target instanceof ServerPlayer other) || !other.isCreative() && caster.canHarmPlayer(other);
	}

	/** Safe zones prevent offensive power damage regardless of target type. */
	public static boolean mayHarm(ServerPlayer caster, LivingEntity target) {
		if (com.powers.realm.MiddleworldOutpostManager.protects(target.level())) return false;
		return caster == target || !isSafeZone((ServerLevel) target.level(), target.position())
				&& adaptersAllow(ProtectionAction.DAMAGE, caster, target,
						(ServerLevel) target.level(), target.blockPosition());
	}

	/** Event-level safety net covering every POWERS damage source, including persisted unowned events. */
	public static boolean mayPowerDamage(net.minecraft.world.entity.Entity source, LivingEntity target) {
		if (com.powers.entity.KingdomDefender.blocksDamage(target, source)) return false;
		if (source == target) return true;
		ServerLevel level = (ServerLevel) target.level();
		if (isSafeZone(level, target.position())) return false;
		ServerPlayer actor = source instanceof ServerPlayer player ? player : null;
		return adaptersAllow(ProtectionAction.DAMAGE, actor, target, level, target.blockPosition());
	}

	/** Shared destination hook for every non-recovery portal or teleport route. */
	public static boolean mayPortal(LivingEntity subject, ServerLevel target, BlockPos destination) {
		ServerPlayer actor = subject instanceof ServerPlayer player ? player : null;
		return adaptersAllow(ProtectionAction.PORTAL, actor, subject, target, destination);
	}

	/** Shared claim hook for all grimoire rituals after their target is locked. */
	public static boolean mayRitual(ServerPlayer caster, ServerLevel level, BlockPos focus) {
		return adaptersAllow(ProtectionAction.RITUAL, caster, null, level, focus);
	}

	private static boolean adaptersAllow(ProtectionAction action, ServerPlayer caster,
			LivingEntity target, ServerLevel level, BlockPos position) {
		return adapterAllows(action, caster == null ? null : caster.getUUID(),
				target == null ? null : target.getUUID(), level, position);
	}

	private static boolean adapterAllows(ProtectionAction action, java.util.UUID actor,
			java.util.UUID target, ServerLevel level, BlockPos position) {
		return PowerProtectionAdapters.allows(new ProtectionQuery(action, level, position, actor, target));
	}

	private static boolean controlAllowed(ServerPlayer caster, LivingEntity target) {
		ControlResistance.Outcome outcome = ControlResistance.evaluate(caster, target, "forced_movement");
		return outcome == ControlResistance.Outcome.FULL
				|| outcome == ControlResistance.Outcome.RESISTED;
	}

	public static boolean mayLocate(ServerPlayer caster, ServerPlayer target) {
		return mayLocate(caster, (LivingEntity) target);
	}

	/** Applies observation protection to named mobs as well as consent-aware players. */
	public static boolean mayLocate(ServerPlayer caster, LivingEntity target) {
		return targetAccess(caster, target, ConsentKind.LOCATOR, false, null);
	}

	public static UUID paidLocatorOverride(ServerPlayer caster, LivingEntity target) {
		return paidOverride(caster, target, ConsentKind.LOCATOR);
	}

	public static boolean mayContinueLocate(ServerPlayer caster, LivingEntity target, UUID overrideRecipient) {
		return targetAccess(caster, target, ConsentKind.LOCATOR, true, overrideRecipient);
	}

	public static boolean mayBringCompanion(ServerPlayer caster, ServerPlayer target) {
		ServerLevel level = (ServerLevel) target.level();
		if (isSafeZone(level, target.position())
				|| !adaptersAllow(ProtectionAction.MOVEMENT, caster, target,
						level, target.blockPosition())) return false;
		boolean ordinary = !ResolvedPowerPolicy.resolve(level).requireCompanionConsent()
				|| PlayerPowers.get(target).allowsConsent(ConsentKind.COMPANION);
		return ConsentOverrideRuntime.authorize(caster, target, ConsentKind.COMPANION, ordinary);
	}

	public static boolean mayDreamwalk(ServerPlayer caster, ServerPlayer target) {
		return mayDreamwalk(caster, (LivingEntity) target);
	}

	public static boolean mayDreamwalk(ServerPlayer caster, LivingEntity target) {
		return targetAccess(caster, target, ConsentKind.DREAMWALK, false, null);
	}

	/** Permission to steer the host across a claim boundary is independent of permission to observe. */
	public static boolean maySteer(ServerPlayer controller, LivingEntity host, Vec3 destination) {
		ServerLevel level = (ServerLevel) host.level();
		BlockPos at = BlockPos.containing(destination);
		return level.getWorldBorder().isWithinBounds(at) && !isSafeZone(level, destination)
				&& adaptersAllow(ProtectionAction.MOVEMENT, controller, host, level, at);
	}

	public static boolean mayPossess(ServerPlayer caster, ServerPlayer target) {
		return mayPossess(caster, (LivingEntity) target);
	}

	public static boolean mayPossess(ServerPlayer caster, LivingEntity target) {
		return targetAccess(caster, target, ConsentKind.POSSESSION, false, null);
	}

	/** Store the exact consent owner covered by a paid override, including a delegated Shadow body. */
	public static UUID paidControlOverride(ServerPlayer caster, LivingEntity target, boolean dreamwalk) {
		return paidOverride(caster, target, dreamwalk ? ConsentKind.DREAMWALK : ConsentKind.POSSESSION);
	}

	private static UUID paidOverride(ServerPlayer caster, LivingEntity target, ConsentKind kind) {
		ServerPlayer recipient = target instanceof ServerPlayer player ? player
				: MagicParticipants.resolve(target).flatMap(p -> p.consentOwner()).orElse(null);
		return recipient != null && ConsentOverrideRuntime.paidAtAdmission(caster, recipient, kind)
				? recipient.getUUID() : null;
	}

	/** Recheck claims, consent and immunity without repaying an entry cost or replaying impact effects. */
	public static boolean mayContinueControl(ServerPlayer caster, LivingEntity target, boolean dreamwalk,
			UUID overrideRecipient) {
		if (!dreamwalk) return targetAccess(caster, target, ConsentKind.POSSESSION, true, overrideRecipient);
		return mayContinueView(caster, target, overrideRecipient) && stillControllable(target);
	}

	/** A view-only camera carries no control rights and does not require control resistance checks. */
	public static boolean mayContinueView(ServerPlayer caster, LivingEntity target, UUID overrideRecipient) {
		return targetAccess(caster, target, ConsentKind.DREAMWALK, true, overrideRecipient);
	}

	private static boolean stillControllable(LivingEntity target) {
		var resistance = ControlResistance.outcome(target);
		return resistance == ControlResistance.Outcome.FULL || resistance == ControlResistance.Outcome.RESISTED;
	}

	private static boolean targetAccess(ServerPlayer caster, LivingEntity target, ConsentKind kind,
			boolean ongoing, UUID overrideRecipient) {
		boolean movement = kind == ConsentKind.POSSESSION || kind == ConsentKind.TELEPORT;
		ServerLevel level = (ServerLevel) target.level();
		ProtectionAction action = movement ? ProtectionAction.MOVEMENT : ProtectionAction.OBSERVE;
		if (isSafeZone(level, target.position())
				|| !adaptersAllow(action, caster, target, level, target.blockPosition())) return false;

		if (target instanceof ServerPlayer player) {
			var policy = ResolvedPowerPolicy.resolve(level);
			boolean required = switch (kind) {
				case LOCATOR -> policy.requireLocatorConsent();
				case DREAMWALK -> policy.requireDreamwalkConsent();
				case POSSESSION -> policy.requirePossessionConsent();
				case TELEPORT -> policy.requireTeleportConsent() && !policy.hostileForcedMovement();
				default -> throw new IllegalArgumentException("Unsupported target permission " + kind);
			};
			boolean ordinary = !required || PlayerPowers.get(player).allowsConsent(kind);
			if (ongoing) {
				if (!ordinary && caster != player && !(player.getUUID().equals(overrideRecipient)
						&& ConsentOverrideRuntime.carriesEmpyreanJewel(caster))) return false;
			} else if (!ConsentOverrideRuntime.authorize(caster, player, kind, ordinary)) return false;
		} else {
			var participant = MagicParticipants.resolve(target);
			if (participant.isPresent() && !participant.get().consentAuthority().permitsAutomatedTarget()) {
				var recipient = participant.get().consentOwner();
				if (recipient.isEmpty()) return false;
				if (kind == ConsentKind.LOCATOR && recipient.get() == caster) return true;
				if (!targetAccess(caster, recipient.get(), kind, ongoing, overrideRecipient))
					return false;
			}
		}

		// Entry to a view-only dream does not imply permission to take control.
		return !movement || (ongoing ? stillControllable(target) : controlAllowed(caster, target));
	}
}
