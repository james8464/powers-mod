package com.powers.power.rites;

import com.powers.PowersParticles;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.config.PowersConfigLoader;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualScarRules;
import com.powers.fx.VisualScarService;
import com.powers.magic.runtime.MagicRayCollisionRuntime;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Combat decisions stay on the server. High-health creatures take ordinary damage, never forced removal. */
final class CombatImpact {
	private CombatImpact() {}

	static LivingEntity aim(ServerPlayer player, int distance) {
		LivingEntity target = PowerTargeting.findLivingTarget(player, loadedRange(player, distance));
		return target != null && allowed(player, target) ? target : null;
	}

	private static int loadedRange(ServerPlayer player, int distance) {
		Vec3 origin = player.getEyePosition(), axis = player.getLookAngle();
		for (int i = 1; i <= distance; i++) {
			if (!LoadedChunks.contains((ServerLevel) player.level(), BlockPos.containing(origin.add(axis.scale(i))))) return i - 1;
		}
		return distance;
	}

	static boolean allowed(ServerPlayer player, LivingEntity target) {
		ServerLevel level = (ServerLevel) player.level();
		return target != player && target.level() == level && target.isAlive() && !target.isSpectator()
				&& !player.isAlliedTo(target) && !BodyProxyManager.isProxy(target)
				&& !(target instanceof ShadowCompanionEntity shadow
						&& (!shadow.revealed() || player.getUUID().equals(shadow.ownerId())))
				&& !PowerProtection.isSafeZone(level, player.position())
				&& (!(target instanceof ServerPlayer other) || !other.isCreative() && player.canHarmPlayer(other))
				&& !EntityFreezeController.isFrozen(target) && !AmethystDampening.isDampened(target)
				&& PowerProtection.mayHarm(player, target) && !SpellFieldManager.isSanctuaryProtected(level, target)
				&& SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), player.getEyePosition(),
						target.getBoundingBox().getCenter()).isEmpty();
	}

	static boolean unmake(ServerPlayer player, boolean brand, boolean dark) {
		var kind = brand ? CombatCue.Kind.BRAND : CombatCue.Kind.DUST;
		if (!player.isShiftKeyDown()) {
			var target = aim(player, 42);
			return target != null && unravel(player, target, dark, kind, false);
		}

		var level = (ServerLevel) player.level();
		int hit = 0;
		for (var target : BoundedEntityCandidates.living(level, player.getBoundingBox().inflate(8), 48,
				e -> e instanceof Mob && e.isAlive() && e.distanceToSqr(player) <= 64
						&& !e.hasCustomName() && !e.isInvisible() && !e.isPassenger() && !e.isVehicle()
						&& !(e instanceof OwnableEntity pet && pet.getOwnerReference() != null)
						&& !(e instanceof TamableAnimal animal && animal.isTame())
						&& !(e instanceof AbstractHorse horse && horse.isTamed())
						&& e.getType() != EntityTypes.VILLAGER && !(e instanceof ShadowCompanionEntity),
				Comparator.comparingDouble((LivingEntity e) -> e.distanceToSqr(player)))) {
			if (!MagicUseGate.ongoingAllowed(player) || player.level() != level) break;
			if (!ordinary(target) || !allowed(player, target) || !player.hasLineOfSight(target)
					|| ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null) continue;
			if (unravel(player, target, dark, kind, true) && ++hit == 8) break;
		}
		if (hit == 0) return false;
		PowerFx.ring(level, player.position().add(0, .25, 0), 8, dark || brand ? CastPalette.INK : 0xffc765, 54, .2);
		PowerFx.sound(level, player.position(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.1f, brand ? .54f : 1.2f);
		return true;
	}

	private static boolean ordinary(LivingEntity target) {
		return !(target instanceof ServerPlayer) && target.getMaxHealth() <= 60
				&& ControlResistance.outcome(target) == ControlResistance.Outcome.FULL;
	}

	private static boolean unravel(ServerPlayer player, LivingEntity target, boolean dark, CombatCue.Kind kind, boolean area) {
		boolean brand = kind == CombatCue.Kind.BRAND;
		var level = (ServerLevel) player.level();
		var point = target.getBoundingBox().getCenter();
		var shield = ForcefieldAbility.wardOwner(target, level.getServer().getTickCount());
		boolean ordinary = ordinary(target);
		float damage = ordinary && shield == null ? Math.max(32f, target.getMaxHealth() * 1.7f) : 14;
		var direction = area ? point.subtract(player.getEyePosition()).normalize() : player.getLookAngle();
		var dust = cue(player, brand ? CombatCue.Kind.DUST : kind, point, direction, target, dark || brand);
		boolean hit = target.hurtServer(level, PowerDamage.source(player), damage);
		if (!hit && shield == null) return false;

		PowerFx.beam(level, player.getEyePosition(), point, dark || brand ? PowersParticles.ECLIPSE : PowersParticles.FRACTURE, 18);
		if (!hit) return true;
		if (!area) PowerFx.sound(level, point, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), .85f, brand ? .58f : 1.55f);
		PowerFx.burst(level, point, ParticleTypes.ASH, area ? 7 : 22, .45, .1);
		if (!target.isAlive() && ordinary) {
			// Hide just the vanilla death pose. Keep death callbacks, drops and XP intact.
			target.setInvisible(true);
			dust.send(player);
			if (!area) PowerFx.sound(level, point, SoundEvents.SCULK_CATALYST_BLOOM, 1f, .66f);
			if (brand) project(player, point, target, dark, direction);
		}
		return true;
	}

	private static void project(ServerPlayer player, Vec3 center, LivingEntity target, boolean dark, Vec3 direction) {
		ServerLevel level = (ServerLevel) player.level();
		for (Vec3 ray : new Vec3[]{direction.scale(6), new Vec3(0, -6, 0)}) {
			if (!LoadedChunks.contains(level, BlockPos.containing(center.add(ray)))) continue;
			var hit = level.clip(new ClipContext(center, center.add(ray), ClipContext.Block.COLLIDER,
					ClipContext.Fluid.NONE, player));
			if (hit.getType() != HitResult.Type.BLOCK || PowerProtection.isSafeZone(level, hit.getLocation())) continue;
			Direction face = hit.getDirection();
			var normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
			cue(player, CombatCue.Kind.BRAND, hit.getLocation().add(normal.scale(.008)), normal, target, dark).send(player);
			PowerFx.burst(level, hit.getLocation(), ParticleTypes.LARGE_SMOKE, 12, .15, .05);
			break;
		}
	}

	enum Finish { THROW, CRUSH, REND }

	static void release(ServerPlayer player, LivingEntity target, boolean dark, Finish finish) {
		var level = (ServerLevel) player.level();
		var center = target.getBoundingBox().getCenter();
		if (finish == Finish.CRUSH) {
			cue(player, CombatCue.Kind.CRUSH, center, player.getLookAngle(), target, dark).send(player);
			PowerFx.wardImpact(level, center, player.getLookAngle().reverse(), dark ? CastPalette.INK : 0xCD182F, true);
			PowerFx.burst(level, center, PowersParticles.FRACTURE, 26, .4, .14);
			PowerFx.sound(level, center, SoundEvents.WARDEN_SONIC_BOOM, .78f, 1.25f);
			target.hurtServer(level, PowerDamage.source(player), target instanceof ServerPlayer ? 10f : 24f);
		} else if (finish == Finish.REND) {
			if (unravel(player, target, dark, CombatCue.Kind.REND, false))
				PowerFx.sound(level, center, SoundEvents.WARDEN_SONIC_BOOM, .74f, 1.74f);
		} else {
			var impulse = ControlResistance.adjustImpulse(player.getLookAngle().scale(2.75).add(0, .35, 0),
					ControlResistance.outcome(target));
			target.setDeltaMovement(impulse);
			target.syncVelocity = true;
			PowerFx.beam(level, center, center.add(impulse), PowersParticles.RIBBON, 10);
			PowerFx.sound(level, center, SoundEvents.BLAZE_SHOOT.value(), .8f, .56f);
		}
	}

	static int gaze(ServerPlayer player, boolean dark, int age, int cuts) {
		var level = (ServerLevel) player.level();
		Vec3 origin = player.getEyePosition();
		var hit = PowerTargeting.raycast(player, loadedRange(player, 56));
		Vec3 end = hit.getLocation();
		var shield = SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), origin, end);
		if (shield.isPresent()) end = shield.get().point();
		var reaction = MagicRayCollisionRuntime.publish(level, "energy_beam", player.getUUID(),
				origin, end, level.getServer().getTickCount());
		end = reaction.orElse(end);
		channel(player, CombatCue.Kind.GAZE, end, player, dark);
		if (age % 22 == 0) PowerFx.sound(level, origin, SoundEvents.BEACON_AMBIENT, .55f, 1.9f);
		if (shield.isPresent() || reaction.isPresent()) return 0;

		if (hit instanceof EntityHitResult body && body.getEntity() instanceof LivingEntity target) {
			if (age % 10 == 0 && allowed(player, target)
					&& target.hurtServer(level, PowerDamage.source(player), 7f)) {
				target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 48));
				PowerFx.burst(level, end, ParticleTypes.FLAME, 7, .12, .09);
			}
		} else if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && age % 4 == 0) {
			BlockPos pos = block.getBlockPos();
			if (!LoadedChunks.contains(level, pos)) return 0;
			PowerFx.burst(level, end, ParticleTypes.SMOKE, 3, .07, .02);
			int budget = Math.min(48, PowersConfigLoader.get().terrainScars().maxBlocksPerCast()) - cuts;
			if (budget > 0 && cut(player, level, pos)) {
				// A short vertical seam makes sweeping across a canopy meaningful. Stop on either
				// side at the first gap, protected cell, tool-resistant block or non-wood.
				int count = 1;
				for (int sign = 1; sign >= -1; sign -= 2) {
					for (int i = 1; i <= 3 && count < budget; i++) {
						var next = pos.offset(0, i * sign, 0);
						if (!cut(player, level, next)) break;
						count++;
					}
				}
				PowerFx.burst(level, end, ParticleTypes.FLAME, 8, .18, .07);
				PowerFx.sound(level, end, SoundEvents.BLAZE_SHOOT.value(), .46f, 1.81f);
				return count;
			}
			if (age % 12 == 0) VisualScarService.request(level, player, pos, block.getDirection(),
					VisualScarRules.Impact.FIRE, player.getId() ^ age);
		}
		return 0;
	}

	private static boolean cut(ServerPlayer player, ServerLevel level, BlockPos pos) {
		if (!level.getWorldBorder().isWithinBounds(pos) || !LoadedChunks.contains(level, pos)) return false;
		var state = level.getBlockState(pos);
		return (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES))
				&& !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0
				&& !AmethystDampening.isDampenedAt(level, pos) && PowerProtection.mayAffectBlock(player, level, pos)
				&& level.destroyBlock(pos, true, player);
	}

	static void discharge(ServerPlayer player, boolean dark, int age) {
		var level = (ServerLevel) player.level();
		if (PowerProtection.isSafeZone(level, player.position())) return;
		var hit = PowerTargeting.raycast(player, loadedRange(player, 42));
		if (hit instanceof EntityHitResult body) {
			if (body.getEntity() instanceof LivingEntity living && !living.isInvisible() && allowed(player, living))
				strike(player, living, 11, dark, true);
			return;
		}

		// Looking out into open sky projects a path down from the reticle. A single
		// vertical clip stays in the same loaded chunk. No vanilla lightning or fire.
		var focus = hit.getLocation();
		if (hit.getType() == HitResult.Type.MISS) {
			focus = player.getEyePosition().lerp(focus, .44);
			if (!LoadedChunks.contains(level, BlockPos.containing(focus))) return;
			var floor = level.clip(new ClipContext(focus, focus.add(0, -52, 0),
					ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
			if (floor.getType() != HitResult.Type.MISS) focus = floor.getLocation();
		}
		if (!PowerProtection.isSafeZone(level, focus) && LoadedChunks.contains(level, BlockPos.containing(focus))
				&& level.getWorldBorder().isWithinBounds(BlockPos.containing(focus))
				&& !AmethystDampening.isDampenedAt(level, BlockPos.containing(focus))
				&& SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), player.getEyePosition(), focus).isEmpty()) {
			channel(player, CombatCue.Kind.SKY, focus, player, dark);
			PowerFx.burst(level, focus, ParticleTypes.ELECTRIC_SPARK, 9, .31, .18);
			if (age % 42 == 0) PowerFx.sound(level, focus, SoundEvents.LIGHTNING_BOLT_THUNDER, .52f, 1.63f);
			pulse(player, focus, 5, 3, 9, dark);
		}
		pulse(player, player.position(), 9, 3, 5, dark);
	}

	static void land(ServerPlayer player, boolean dark) {
		var level = (ServerLevel) player.level();
		var feet = player.position();
		PowerFx.beam(level, feet.add(0, 36, 0), feet, ParticleTypes.ELECTRIC_SPARK, 48);
		PowerFx.rune(level, feet.add(0, .1, 0), 5, dark ? CastPalette.DARK : 0xA7ECFF, 52, 0);
		PowerFx.burst(level, feet, PowersParticles.FRACTURE, 36, 2.25, .2);
		PowerFx.sound(level, feet, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5f, .76f);
		PowerFx.sound(level, feet, SoundEvents.WARDEN_SONIC_BOOM, .72f, 1.3f);
		channel(player, CombatCue.Kind.IMPACT, feet, player, dark);
		pulse(player, feet, 14, 10, 26, dark);
	}

	private static void pulse(ServerPlayer player, Vec3 center, int radius, int limit, float damage, boolean dark) {
		var level = (ServerLevel) player.level();
		for (var target : BoundedEntityCandidates.living(level, new net.minecraft.world.phys.AABB(center, center).inflate(radius), 48,
				e -> e.getType().getCategory() == MobCategory.MONSTER && !e.isInvisible() && e.isAlive()
						&& e.position().distanceToSqr(center) <= radius * radius,
				Comparator.comparingDouble((LivingEntity e) -> e.position().distanceToSqr(center)))) {
			if (!allowed(player, target) || !player.hasLineOfSight(target)) continue;
			strike(player, target, damage, dark, false);
			if (--limit == 0) break;
		}
	}

	private static void strike(ServerPlayer player, LivingEntity target, float damage, boolean dark, boolean sky) {
		var level = (ServerLevel) player.level();
		var point = target.getBoundingBox().getCenter();
		var origin = sky ? point.add(0, 28, 0) : player.getEyePosition();
		channel(player, sky ? CombatCue.Kind.SKY : CombatCue.Kind.ARC, point, target, dark);
		PowerFx.beam(level, origin, point, ParticleTypes.ELECTRIC_SPARK, 30);
		PowerFx.coloredBurst(level, point, dark ? CastPalette.INK : 0xBBEEFF, 9, .28);
		if (sky) PowerFx.sound(level, point, SoundEvents.LIGHTNING_BOLT_THUNDER, .7f, 1.8f);
		target.hurtServer(level, new PowerDamage.Lightning(player), damage);
	}

	static void channel(ServerPlayer player, CombatCue.Kind kind, Vec3 end, LivingEntity target, boolean dark) {
		cue(player, kind, player.getEyePosition(), end, target, dark).send(player);
	}

	private static CombatCue cue(ServerPlayer player, CombatCue.Kind kind, Vec3 start, Vec3 end, LivingEntity target, boolean dark) {
		var box = target.getBoundingBox();
		float width = (float) Math.clamp(box.maxX - box.minX, .15, 5);
		float height = Math.clamp(target.getBbHeight(), .18f, 5f);
		var type = target.getType();
		int shape = type == EntityTypes.CREEPER ? 1 : type == EntityTypes.SPIDER || type == EntityTypes.CAVE_SPIDER ? 2
				: type == EntityTypes.SKELETON || type == EntityTypes.STRAY ? 4 : type == EntityTypes.VILLAGER ? 5
				: type == EntityTypes.CHICKEN ? 6 : type == EntityTypes.ENDERMAN ? 7 : width > height * .55 ? 3 : 0;
		return new CombatCue(kind, player.getId(), dark, start, end, width, height, shape);
	}
}
