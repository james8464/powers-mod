package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillQuestTracker;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.LastRetreat;
import com.powers.testing.TestingOverrides;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

import java.util.Comparator;
import java.util.regex.Pattern;

/** A moment's distraction. Vanilla goals can change their minds on the very next tick. */
final class ShadowDiversion {
	static final int COST=200, RECOVERY=160;
	static final String KEY="powers:shadow_diversion";
	private static final Pattern ORDER=Pattern.compile("(?:draw|take|pull|steal) (?:the |their |all (?:the |their )?)?(?:fire|aggro|heat)(?: (?:off|from|away from) me)?"
			+"|(?:get|pull|take|draw|peel) (?:all )?(?:these |the |those |my )?(?:them|attackers|mobs|enemies|monsters|hostiles) (?:off (?:me|my back)|away from me)"
			+"|(?:distract|taunt|divert) (?:all )?(?:the |these |those |my )?(?:attackers|mobs|enemies|them|hostiles)(?: attacking me)?"
			+"|(?:make|get) them (?:attack|chase|target) you(?: instead)?");

	private static final Pattern SPECIFIC=Pattern.compile("(?:get|pull|take|draw|peel) (?:all )?(?:these |the |those )?([a-z_]{3,32}s) (?:off (?:me|my back)|away from me)");

	private ShadowDiversion() {}

	static boolean matches(String line) {
		if (ORDER.matcher(line).matches()) return true;
		var named=SPECIFIC.matcher(line);
		return named.matches() && ShadowQuarry.pluralSpecies(named.group(1));
	}

	private static boolean attacking(ServerPlayer owner,ShadowCompanionEntity body,LivingEntity entity) {
		return entity instanceof Mob mob && entity instanceof Enemy && mob.getTarget()==owner
				&& ShadowQuarry.wild(mob) && owner.distanceToSqr(mob)<=256 && body.distanceToSqr(mob)<=256
				&& !SkillQuestTracker.isBoss(mob) && mob.canAttack(body)
				&& ShadowSenses.observable(owner,mob) && ShadowCombatController.canPursue(owner,body,mob) && owner.hasLineOfSight(mob) && body.hasLineOfSight(mob);
	}

	static void draw(ServerPlayer owner,ShadowCompanionEntity body,ShadowOrders chain,String line) {
		if (!body.revealed()) {
			chain.fail(owner,"They can’t see me in your head. Reveal me first.");
			return;
		}
		if (!body.isAlive() || body.level()!=owner.level() || !GlobalTimeStopManager.mayAct(owner)
				|| ShadowMagicState.blockedNow(owner,body)) {
			chain.fail(owner,"I can’t draw them while I’m bound.");
			return;
		}
		var id=owner.getUUID();
		var data=PlayerPowers.get(owner);
		long now=owner.level().getGameTime(), left=data.cooldownReadyAt(KEY)-now;
		boolean free=TestingOverrides.energyDisabled(id), ready=TestingOverrides.cooldownsDisabled(id);
		if (!ready && left>0) {
			chain.fail(owner,"Give me "+((left+19)/20)+" more seconds.");
			return;
		}
		if (!free && body.energy()<COST) {
			chain.fail(owner,"I need "+COST+" energy to draw them off.");
			return;
		}
		var named=SPECIFIC.matcher(line);
		String species=!ORDER.matcher(line).matches() && named.matches()?named.group(1):null;
		var attackers=BoundedEntityCandidates.living(owner.level(),owner.getBoundingBox().inflate(16),
				ShadowCombatController.MAX_TARGET_CANDIDATES,e -> (species==null || ShadowOrderTarget.species(e,species)) && attacking(owner,body,e),
				Comparator.comparingDouble((LivingEntity e) -> owner.distanceToSqr(e)).thenComparingInt(LivingEntity::getId));
		int count=0, limit=LastRetreat.limit(owner);
		for (LivingEntity e:attackers) {
			if (!(e instanceof Mob mob) || mob.getTarget()!=owner) continue;
			mob.setTarget(body);
			if (mob.getTarget()==body && ++count==limit) break;
		}
		if (count==0) {
			chain.fail(owner,"No one I can draw. Let me see who’s chasing you. Get within sixteen blocks.");
			return;
		}
		if (!free) body.setEnergy(body.energy()-COST);
		if (!ready) data.setCooldown(KEY,now+RECOVERY);
		ShadowStatusSync.active(owner,body);
		ShadowCompanionMessaging.replyPrivate(owner,count==1?"I’ve got one. Move.":"I’ve got "+count+" of them. Run while they’re looking at me.");
	}
}
