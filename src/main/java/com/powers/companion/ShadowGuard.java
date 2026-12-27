package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.mind.BodyProxyManager;
import com.powers.player.SkillSystem;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.ConsentKind;
import com.powers.testing.TestingOverrides;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** A summoned Shadow can defend the owner's will without revealing itself or scanning the world. */
public final class ShadowGuard {
	private static final String RECOVERY = "shadow_guard";
	private static final int COST = 600;
	private static final int HOLD = 20;
	private static final int RECHARGE = 160;

	public enum Threat {
		POSSESSION(ConsentKind.POSSESSION, "A thief reached for your body. I broke their grip."),
		DREAMWALK(ConsentKind.DREAMWALK, "They came through your dreams. I was waiting."),
		VIEW(ConsentKind.DREAMWALK, "They tried to look through your eyes. I left them blind."),
		SCRY(ConsentKind.LOCATOR, "Someone went looking for your soul. I gave them silence."),
		ANCHOR(null, "They tried to bind you to this realm. I cut the knot."),
		TELEPORT(ConsentKind.TELEPORT, "They opened a gate under your feet. I shut it."),
		PASSAGE(ConsentKind.COMPANION, "I kept you on this side of their gate."),
		GRIP(null, "They reached for you. I broke their hold."),
		CHAIN(null, "They put a chain on you. I snapped it."),
		DRAIN(null, "They came to feed on your power. I severed the tether.");

		private final ConsentKind consent;
		private final String reply;

		Threat(ConsentKind consent, String reply) {
			this.consent = consent;
			this.reply = reply;
		}
	}

	private ShadowGuard() { }

	/** The sword anchors its owner's Shadow even when dismissed. This never summons or spends the combat guard. */
	public static boolean resistsPurification(ServerPlayer target) {
		if (target == null || !target.isAlive() || target.isRemoved() || target.isSpectator()
				|| !PrivateCompanionRules.hasShadowSelf(SkillSystem.hasDarknessTag(target),
						SkillSystem.effectiveLevel(target))) return false;
		boolean protectedByBlade = !AmethystDampening.update(target) && ArtifactWeaponManager.carries(target, ArtifactAlignment.DARKNESS);
		ShadowCalloutRuntime.purification(target, protectedByBlade);
		return protectedByBlade;
	}

	/** Call once at an authorized hostile commit boundary. This spends energy and must never run in a preview. */
	public static boolean intercept(ServerPlayer caster, LivingEntity target, Threat threat) {
		if (caster == null || caster == target || target == null || !caster.isAlive()
				|| !target.isAlive() || PrivateCompanionManager.activeSessionCount() == 0) return false;
		ServerPlayer owner = target instanceof ServerPlayer player ? player
				: BodyProxyManager.isProxy(target)
				? caster.level().getServer().getPlayerList().getPlayer(BodyProxyManager.mindIdentity(target)) : null;
		if (owner == null || owner == caster) return false;
		var id = owner.getUUID();
		var session = PrivateCompanionManager.session(id);
		if (session == null || !PrivateCompanionManager.eligible(owner)) return false;
		ShadowCompanionEntity body = session.body;
		if (body == null || !body.isAlive() || body.isRemoved() || !id.equals(body.ownerId())
				|| body.level() != owner.level()) return false;
		var data = PlayerPowers.get(owner);
		// Server-wide PvP permission is not personal trust. Honour a willing teammate's invitation.
		if (threat.consent != null && owner.isAlliedTo(caster) && data.allowsConsent(threat.consent)) return false;

		long now = owner.level().getGameTime();
		long remaining = data.cooldownReadyAt(RECOVERY) - now;
		boolean free = TestingOverrides.energyDisabled(id);
		boolean ready = remaining <= 0 || TestingOverrides.cooldownsDisabled(id);
		boolean holding = remaining > RECHARGE - HOLD && remaining <= RECHARGE;
		if (!GlobalTimeStopManager.mayAct(owner) || AmethystDampening.update(owner)
				|| ShadowMagicState.actionsSuppressed(body)
				|| body.revealed() && owner.distanceToSqr(body) > 24.0 * 24.0
				|| !holding && (!ready || !free && body.energy() < COST)) {
			ShadowCalloutRuntime.alert(owner, ShadowCalloutPolicy.Kind.GUARD_DOWN);
			return false;
		}
		if (!holding) {
			if (!free) body.setEnergy(body.energy() - COST);
			if (!TestingOverrides.cooldownsDisabled(id)) data.setCooldown(RECOVERY, now + RECHARGE);
			ShadowStatusSync.active(owner, body);
			notify(owner, session, now, threat.reply);
		}
		if (threat != Threat.PASSAGE) {
			PowerMessages.overlay(caster, Component.translatable("ability.powers.shadow_guard"));
		}
		// A hidden reflection cannot attack. A revealed guard must respect orders, sight and PvP.
		if (body.revealed() && threat != Threat.PASSAGE && !body.standingDown()
				&& !body.followingAttackOrder() && session.orders == null && session.watch == null
				&& session.scout == null && !ShadowConjurationManager.active(id)
				&& ShadowCompanionStore.get(owner).stance() != ShadowStance.STAY
				&& ShadowCombatController.canPursue(owner, body, caster)
				&& body.hasLineOfSight(caster) && ShadowSenses.observable(owner, caster)) {
			body.setTarget(caster);
			body.getLookControl().setLookAt(caster, 60, 60);
		}
		return true;
	}

	private static void notify(ServerPlayer owner, PrivateCompanionSession session, long now, String line) {
		if (session.nextGuardNotice > now) return;
		session.nextGuardNotice = now + HOLD;
		ShadowCompanionMessaging.replyPrivate(owner, line);
	}
}
