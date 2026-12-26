package com.powers.power.rites;

import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.VoidBeamRules;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.realm.MiddleworldOutpostManager;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Sweep the whole flight segment. A single shield can sacrifice its integrity to save the ground below. */
final class CelestialImpact {
	record Hit(Vec3 point, boolean stopped) {}

	private CelestialImpact() {}

	static Hit trace(ServerLevel level, ServerPlayer owner, Vec3 from, Vec3 to) {
		if (!loaded(level, from, to)) return new Hit(from, true);
		var block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, owner));
		Vec3 end = block.getLocation();
		var ward = SpellFieldManager.firstHarmfulRayIntercept(level, owner.getUUID(), from, end).orElse(null);
		if (ward != null) end = ward.point();
		double distance = from.distanceTo(end);
		LivingEntity first = null;
		LivingEntity shield = null;
		for (LivingEntity candidate : BoundedEntityCandidates.living(level, new AABB(from, end).inflate(1.8), 48,
				target -> valid(owner, target))) {
			LivingEntity holder = ForcefieldAbility.wardOwner(candidate, level.getServer().getTickCount());
			double along;
			if (holder != null) {
				Vec3 c = candidate.position().add(0, 1, 0);
				along = VoidBeamRules.segmentSphereEntry(from.x, from.y, from.z, end.x, end.y, end.z,
						c.x, c.y, c.z, 1.32);
			} else {
				var box = candidate.getBoundingBox().inflate(0.32);
				Vec3 point = box.contains(from) ? from : box.clip(from, end).orElse(null);
				along = point == null ? Double.NaN : from.distanceTo(point);
			}
			if (!(along >= 0 && along < distance)) continue;
			distance = along;
			first = candidate;
			shield = holder;
		}
		if (first != null) {
			Vec3 point = from.add(to.subtract(from).normalize().scale(distance));
			if (shield != null) {
				if (PowerProtection.mayHarm(owner, first) && !AmethystDampening.isDampened(first)
						&& !SpellFieldManager.isSanctuaryProtected(level, first))
					ForcefieldAbility.absorbDamage(shield, first, PowerDamage.source(owner), 72f);
				return new Hit(point, true);
			}
			return new Hit(point, false);
		}
		if (ward != null) return new Hit(end, true);
		return block.getType() == HitResult.Type.MISS ? null : new Hit(end, false);
	}

	private static boolean loaded(ServerLevel level, Vec3 from, Vec3 to) {
		AABB area = new AABB(from, to).inflate(.01);
		if (!level.getWorldBorder().isWithinBounds(area) || area.minY < level.getMinY() || area.maxY >= level.getMaxY())
			return false;
		// Even a diagonal across a four-chunk corner must not load a missing neighbour.
		for (int x = (int) Math.floor(area.minX) >> 4; x <= (int) Math.floor(area.maxX) >> 4; x++)
			for (int z = (int) Math.floor(area.minZ) >> 4; z <= (int) Math.floor(area.maxZ) >> 4; z++)
				if (level.getChunkSource().getChunkNow(x, z) == null) return false;
		return true;
	}

	private static boolean valid(ServerPlayer owner, LivingEntity target) {
		return target != owner && target.isAlive() && !target.isSpectator()
				&& !owner.isAlliedTo(target) && !target.isAlliedTo(owner)
				&& (!(target instanceof ServerPlayer player) || owner.canHarmPlayer(player));
	}

	static boolean permitted(ServerLevel level, ServerPlayer owner, Vec3 center) {
		var pos = BlockPos.containing(center);
		return !MiddleworldOutpostManager.protects(level) && LoadedChunks.contains(level, pos)
				&& level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level, center)
				&& PowerProtection.mayRitual(owner, level, pos) && !AmethystDampening.isDampenedAt(level, pos);
	}

	static void burst(ServerLevel level, ServerPlayer owner, Vec3 center, boolean moon, boolean dark) {
		double diameter = CelestialMotion.RADIUS * 2;
		var nearby = BoundedEntityCandidates.living(level, AABB.ofSize(center, diameter, diameter, diameter),
				128, target -> valid(owner, target), Comparator.comparingDouble(t -> t.distanceToSqr(center)));
		for (int i = 0; i < Math.min(48, nearby.size()); i++) {
			LivingEntity target = nearby.get(i);
			Vec3 point = target.getBoundingBox().getCenter();
			double strength = CelestialMotion.strength(center.distanceTo(point));
			if (strength <= 0 || !loaded(level, center, point) || !PowerProtection.mayHarm(owner, target)
					|| SpellFieldManager.isSanctuaryProtected(level, target)
					|| AmethystDampening.isDampened(target)) continue;
			Vec3 start = center.add(point.subtract(center).normalize().scale(0.07));
			if (level.clip(new ClipContext(start, point, ClipContext.Block.COLLIDER,
					ClipContext.Fluid.NONE, target)).getType() != HitResult.Type.MISS) continue;
			if (!target.hurtServer(level, PowerDamage.source(owner), (float) (strength * (moon ? 56 : 72)))
					|| !target.isAlive() || BodyProxyManager.isProxy(target)) continue;
			if (moon) {
				target.clearFire();
				target.setTicksFrozen(Math.max(target.getTicksFrozen(), (int) (strength * 250)));
			} else target.igniteForSeconds((float) (strength * 8));
			if (EntityFreezeController.isFrozen(target) || SpellFieldManager.blocksForcedMovement(level, target, owner.getUUID())
					|| !PowerProtection.mayForceMove(owner, target)) continue;
			Vec3 impulse = point.subtract(center).multiply(1, 0, 1).normalize()
					.scale(moon ? -2.45 : 2.8).add(0, moon ? 0.55 : 1.28, 0).scale(strength);
			Vec3 motion = ControlResistance.adjustImpulse(impulse, ControlResistance.outcome(target));
			if (motion.lengthSqr() < 1.0e-6 || !loaded(level, point, point.add(motion))
					|| !level.noBlockCollision(target, target.getBoundingBox().move(motion))) continue;
			target.setDeltaMovement(motion);
			target.syncVelocity = true;
		}
		int color = dark ? 0x252524 : moon ? 0xA0E5FF : 0xFF9C29;
		PowerFx.sound(level, center, SoundEvents.GENERIC_EXPLODE.value(), 6f, moon ? .4f : .63f);
		PowerFx.sound(level, center, dark ? PowersSounds.DARK_WHISPER : moon ? PowersSounds.AMETHYST_FRACTURE
				: PowersSounds.LIGHT_CHORUS, 3.5f, moon ? 1.4f : .57f);
		PowerFx.coloredBurst(level, center.add(0, 1, 0), color, 42, 3.6);
		PowerFx.burst(level, center, ParticleTypes.EXPLOSION_EMITTER, 1, .2, .01);
		CelestialCrater.carve(level, owner, center, moon);
	}
}
