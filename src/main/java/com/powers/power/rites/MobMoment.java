package com.powers.power.rites;

import com.powers.fx.PowerFx;
import com.powers.magic.participant.MagicParticipants;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Spatial snapshots only. Never keep a chunk alive, resummon a body or roll back loot, damage or AI data. */
record MobMoment(UUID uuid, int entityId, Vec3 position, Vec3 velocity, float yaw, float pitch) {
	private static boolean ordinary(ServerPlayer owner, Mob mob) {
		var level = owner.level();
		return mob.isAlive() && !mob.isRemoved() && !mob.isVehicle() && !mob.isPassenger() && !mob.isLeashed()
				&& !mob.isInvisible() && mob.getMaxHealth() <= 60 && !BodyProxyManager.isProxy(mob)
				&& !(mob instanceof OwnableEntity pet && pet.getOwnerReference() != null)
				&& ControlResistance.outcome(mob) == ControlResistance.Outcome.FULL
				&& !MagicShieldManager.global().active(mob.getUUID(), level.getServer().getTickCount())
				&& !AmethystDampening.isDampened(mob) && !EntityFreezeController.isFrozen(mob)
				&& !SpellFieldManager.blocksForcedMovement(level, mob, owner.getUUID())
				&& MagicParticipants.resolve(mob).map(p -> p.consentAuthority().permitsAutomatedTarget()).orElse(true)
				&& PowerProtection.mayForceMove(owner, mob);
	}

	static List<MobMoment> capture(ServerPlayer owner) {
		return BoundedEntityCandidates.ofClass(owner.level(), Mob.class, owner.getBoundingBox().inflate(12), 24,
				mob -> mob.distanceToSqr(owner) <= 144 && ordinary(owner, mob)).stream().limit(12)
				.map(mob -> new MobMoment(mob.getUUID(), mob.getId(), mob.position(), mob.getDeltaMovement(),
						mob.getYRot(), mob.getXRot())).toList();
	}

	void rewind(ServerPlayer owner, int ink) {
		var level = owner.level();
		if (!(level.getEntity(uuid) instanceof Mob mob) || mob.getId() != entityId || !ordinary(owner, mob)
				|| mob.distanceToSqr(position) > 32 * 32 || mob.distanceToSqr(position) < .01
				|| !PowerProtection.mayRitual(owner, level, BlockPos.containing(position))
				|| !SafeDestinationResolver.validate(mob, level, position, TravelKind.POWER).allowed()) return;
		var bounds = mob.getBoundingBox().move(position.subtract(mob.position()));
		if (!BoundedEntityCandidates.ofClass(level, LivingEntity.class, bounds, 8,
				living -> living != mob && living.isAlive()).isEmpty()) return;
		Vec3 previous = mob.position();
		if (!mob.teleportTo(level, position.x, position.y, position.z, Set.of(), yaw, pitch, false)) return;
		mob.getNavigation().stop();
		mob.setDeltaMovement(velocity);
		mob.syncVelocity = true;
		mob.resetFallDistance();
		PowerFx.beam(level, previous.add(0, .55, 0), position.add(0, .55, 0), PowerFx.dust(ink, .78f), 14);
		PowerFx.spiral(level, position, .56, 1.4, ink, 14, 0);
	}
}
