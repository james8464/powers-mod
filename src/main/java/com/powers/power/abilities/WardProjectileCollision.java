package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.entity.DarknessFireballProjectile;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.magic.participant.MagicParticipant.Alignment;
import com.powers.power.damage.LayeredDamageLedger;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Intercepts projectiles before their hit callbacks can affect a protected body. */
public final class WardProjectileCollision {
	public enum Result { PASS, STOP, RETURN }
	private record Contact(LivingEntity target, LivingEntity shieldOwner, Vec3 point, Vec3 normal, double distance) {}

	private static final TagKey<EntityType<?>> WARD_SHARDS =
			TagKey.create(Registries.ENTITY_TYPE, PowersMod.id("ward_shards"));
	private static final float SHARD_DAMAGE = 5F;

	private WardProjectileCollision() {}

	/**
	 * Tagged shards apply status changes even when damage is cancelled. Absorb their
	 * five damage at contact, before the projectile can run its own hit callback.
	 * Untagged and utility projectiles keep their native behaviour.
	 */
	public static boolean shard(Projectile shot, EntityHitResult contact) {
		if (!(shot.level() instanceof ServerLevel level) || MagicShieldManager.global().isEmpty()
				|| !shot.typeHolder().is(WARD_SHARDS) || shot.isRemoved()
				|| !(contact.getEntity() instanceof LivingEntity target) || target == shot.getOwner()) return false;
		var owner = ForcefieldAbility.wardOwner(target, level.getServer().getTickCount());
		if (owner == null || owner == shot.getOwner()) return false;
		var source = shot.damageSources().thrown(shot, shot.getOwner());
		if (!ForcefieldAbility.absorbDamage(owner, target, source, SHARD_DAMAGE)) return false;
		LayeredDamageLedger.global().recordIncoming(SHARD_DAMAGE);
		// The reflection path takes ownership and has already reversed its velocity.
		if (shot.getOwner() != owner) shot.discard();
		return true;
	}

	public static Result arrow(AbstractArrow arrow, double baseDamage) {
		if (!(arrow instanceof Arrow || arrow instanceof SpectralArrow)
				|| !(arrow.level() instanceof ServerLevel level)) return Result.PASS;
		Contact hit = first(level, arrow);
		if (hit == null) return Result.PASS;
		float amount = (float) Math.ceil(baseDamage * arrow.getDeltaMovement().length());
		var impact = ForcefieldAbility.intercept(hit.shieldOwner(), hit.target(), amount, hit.normal());
		if (!impact.blocked()) return Result.PASS;
		LayeredDamageLedger.global().recordIncoming(amount);
		arrow.setPos(hit.point());
		arrow.syncVelocity = true;
		if (impact.reflective() && (arrow.getOwner() == null
				|| !(arrow.getOwner() instanceof LivingEntity attacker)
				|| PowerProtection.mayPowerDamage(hit.target(), attacker))
				&& PowerEntityState.tryReflect(arrow, 1)) {
			var pickup = arrow.pickup;
			arrow.setOwner(hit.target());
			arrow.pickup = pickup;
			arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-1.15));
			PowerFx.sound(level, hit.point(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, 1.85f);
			return Result.RETURN;
		}
		arrow.clearFire();
		arrow.setNoGravity(false);
		arrow.setDeltaMovement(0, -0.08, 0);
		return Result.STOP;
	}

	public static boolean fireball(Fireball ball) {
		if (!(ball instanceof LargeFireball || ball instanceof SmallFireball)
				|| !(ball.level() instanceof ServerLevel level)) return false;
		Contact hit = first(level, ball);
		if (hit == null) return false;
		float amount = ball instanceof LargeFireball large ? FireballAbility.wardDamage(large) : 5;
		ServerPlayer controller = ball instanceof LargeFireball large ? FireballAbility.wardController(large) : null;
		Alignment attack = ball instanceof DarknessFireballProjectile bolt
				? (bolt.radiant() ? Alignment.RADIANT : Alignment.DARKNESS)
				: ForcefieldAbility.magicAlignment(controller);
		var impact = ForcefieldAbility.intercept(hit.shieldOwner(), hit.target(), amount, hit.normal(), attack);
		if (!impact.blocked()) return false;
		LayeredDamageLedger.global().recordIncoming(amount);
		if (ball instanceof LargeFireball large) FireballAbility.intercepted(large);
		else ball.discard();
		// Cosmetic only. Neither vanilla explosions nor Cinderheart area damage run here.
		PowerFx.burst(level, hit.point(), ParticleTypes.EXPLOSION, 1, 0, 0);
		PowerFx.burst(level, hit.point(), impact.dark() || attack == Alignment.DARKNESS
				? PowerFx.dust(CastPalette.DARK, 1.0F) : ParticleTypes.SOUL_FIRE_FLAME, 10, 0.16, 0.08);
		PowerFx.sound(level, hit.point(), SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 1.55F);
		return true;
	}

	private static Contact first(ServerLevel level, Projectile shot) {
		var shields = MagicShieldManager.global();
		if (shields.isEmpty() || shot.isRemoved() || EntityFreezeController.isFrozen(shot)) return null;
		Vec3 start = shot.position();
		Vec3 motion = shot.getDeltaMovement();
		double length = motion.length();
		// Bound spatial intake even for externally edited velocities.
		if (!(length > 1.0E-6 && length <= 32)) return null;
		Vec3 direction = motion.scale(1.0 / length);
		var owner = shot.getOwner();
		if (GlobalTimeStopManager.isStopped(level.getServer())
				&& (!(owner instanceof ServerPlayer actor) || !GlobalTimeStopManager.mayAct(actor))) return null;
		long now = level.getServer().getTickCount();
		double radius = ForcefieldAbility.RADIUS;
		Contact first = null;
		for (var target : BoundedEntityCandidates.living(level,
				new AABB(start, start.add(motion)).inflate(radius, radius + 1, radius), 48,
				entity -> entity != owner)) {
			LivingEntity shieldOwner = ForcefieldAbility.wardOwner(target, now);
			if (shieldOwner == null || shieldOwner == owner
					|| shot instanceof DarknessFireballProjectile bolt && !bolt.permitsVictim(target)
					|| owner != null && (owner.isAlliedTo(target) || target.isAlliedTo(owner))) continue;
			Vec3 center = target.position().add(0, 1, 0);
			Vec3 delta = center.subtract(start);
			double along = delta.dot(direction);
			double outside = delta.lengthSqr() - radius * radius;
			double discriminant = along * along - outside;
			if (along <= 0 || outside < 0 || discriminant <= 0) continue;
			double distance = along - Math.sqrt(discriminant);
			if (distance > length || first != null && (distance > first.distance()
					|| distance == first.distance() && target.getId() >= first.target().getId())) continue;
			Vec3 point = start.add(direction.scale(distance));
			first = new Contact(target, shieldOwner, point, point.subtract(center).normalize(), distance);
		}
		if (first == null) return null;
		// An intervening wall, body or spell barrier must resolve first.
		var collision = ProjectileUtil.getHitResultOnMoveVector(shot,
				other -> other != owner && other.canBeHitByProjectile());
		if (collision.getType() != HitResult.Type.MISS
				&& collision.getLocation().distanceToSqr(start) < first.distance() * first.distance()) return null;
		if (owner != null && SpellFieldManager.firstHarmfulRayIntercept(level, owner.getUUID(),
				start, first.point()).isPresent()) return null;
		if ((PowerEntityState.isPowerProjectile(shot) || shot instanceof DarknessFireballProjectile)
				&& (!PowerProtection.mayPowerDamage(owner, first.target())
				|| SpellFieldManager.isSanctuaryProtected(level, first.target())
				|| com.powers.power.AmethystDampening.isDampened(first.shieldOwner()))) return null;
		return first;
	}
}
