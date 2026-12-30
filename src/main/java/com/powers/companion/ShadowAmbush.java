package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.power.MagicUseGate;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;

/** Read only the combat controller's current opponent. Never search for a second target. */
final class ShadowAmbush {
	private ShadowAmbush() {}

	static String warning(ServerPlayer owner, ShadowCompanionEntity shadow) {
		if (!(shadow.getTarget() instanceof Mob mob) || !(mob instanceof Enemy) || mob.getTarget()!=owner) return null;
		boolean fuse=mob instanceof Creeper creeper && (creeper.getSwellDir()>0 || creeper.isIgnited());
		if (!fuse && (!mob.isUsingItem() || !mob.getUseItem().is(Items.BOW))) return null;
		if (mob.distanceToSqr(owner)>(fuse?6*6:16*16)) return null;
		String side=bearing(owner.getYRot(),mob.getX()-owner.getX(),mob.getZ()-owner.getZ());
		if (side==null || owner.isCreative() || owner.isSpectator() || owner.getCamera()!=owner
				|| ShadowSight.active(owner) || !ShadowSenses.bound(owner,shadow)
				|| shadow.distanceToSqr(owner)>24*24 || !MagicUseGate.ongoingAllowed(owner)
				|| ShadowMagicState.actionsSuppressed(shadow) || EntityFreezeController.isFrozen(shadow)
				|| EntityFreezeController.isFrozen(mob) || VesselPossessionAbility.controllerOf(mob)!=null
				|| !ShadowCombatController.opponent(owner,shadow,mob)) return null;
		var level=owner.level();
		if (!ShadowSenses.loaded(level,owner.getEyePosition(),mob.getEyePosition())
				|| !ShadowSenses.loaded(level,shadow.getEyePosition(),mob.getEyePosition())
				|| !ShadowSenses.observable(owner,mob) || PowerProtection.isSafeZone(level,owner.position())
				|| !PowerProtection.mayHarm(owner,mob) || SpellFieldManager.isSanctuaryProtected(level,mob)
				|| !owner.hasLineOfSight(mob) || !shadow.hasLineOfSight(mob)) return null;
		return (fuse?"Creeper ":"Archer ")+side+"!";
	}

	/** Horizontal 120-degree rear arc. Looking straight up still leaves left and right intact. */
	static String bearing(float yaw,double dx,double dz) {
		double squared=dx*dx+dz*dz;
		if (squared<.25) return null;
		double angle=Math.toRadians(yaw),sin=Math.sin(angle),cos=Math.cos(angle);
		double behind=dx*sin-dz*cos;
		if (!(behind>0 && behind*behind>=squared*.25)) return null;
		double left=dx*cos+dz*sin;
		if (left*left<=squared*.1) return "behind you";
		return left>0?"behind you on the left":"behind you on the right";
	}
}
