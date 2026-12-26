package com.powers.power.rites;

import com.powers.PowersParticles;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.config.PowersConfigLoader;
import com.powers.fx.CastPalette;
import com.powers.fx.EnergyBeamFx;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualScarRules;
import com.powers.fx.VisualScarService;
import com.powers.magic.runtime.MagicRayCollisionRuntime;
import com.powers.mind.BodyProxyManager;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.EnergyBeamRayResolver;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Combat decisions stay on the server. High-health creatures take ordinary damage, never forced removal. */
final class CombatImpact {
	private CombatImpact() {}

	/** These repeated attacks carry no innate potency multiplier. Keep their PvP growth shallow. */
	private static float rankedDamage(ServerPlayer player, LivingEntity target, float base) {
		int rank = Math.clamp(SkillSystem.effectiveLevel(player), 0, SkillSystem.MAX_LEVEL);
		return base * (1f + rank * (target instanceof ServerPlayer ? .025f : .1f));
	}

	static LivingEntity aim(ServerPlayer player, int distance) {
		LivingEntity target = PowerTargeting.findLivingTarget(player, loadedRange(player, distance));
		return target != null && allowed(player, target) ? target : null;
	}

	private static int loadedRange(ServerPlayer player, int distance) {
		Vec3 origin = player.getEyePosition(), axis = player.getLookAngle();
		int previousX = Integer.MIN_VALUE, previousZ = Integer.MIN_VALUE;
		for (int i = 1; i <= distance; i++) {
			int x = (int) Math.floor(origin.x + axis.x * i) >> 4;
			int z = (int) Math.floor(origin.z + axis.z * i) >> 4;
			if (x == previousX && z == previousZ) continue;
			if (((ServerLevel) player.level()).getChunkSource().getChunkNow(x, z) == null) return i - 1;
			previousX = x;
			previousZ = z;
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
			if (!(brand ? printable(target) : ordinary(target)) || !allowed(player, target) || !player.hasLineOfSight(target)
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

	// A wild iron golem can be imprinted, but a player-built defender cannot.
	private static boolean printable(LivingEntity target) {
		return target instanceof Mob && !target.hasCustomName() && !target.isPassenger() && !target.isVehicle()
				&& !(target instanceof OwnableEntity pet && pet.getOwnerReference() != null)
				&& !(target instanceof TamableAnimal animal && animal.isTame())
				&& !(target instanceof AbstractHorse horse && horse.isTamed())
				&& target.getType() != EntityTypes.VILLAGER && !(target instanceof ShadowCompanionEntity)
				&& ControlResistance.outcome(target) == ControlResistance.Outcome.FULL
				&& (target instanceof IronGolem golem ? !golem.isPlayerCreated() && target.getMaxHealth() <= 100
						: target.getMaxHealth() <= 60);
	}

	private static boolean unravel(ServerPlayer player, LivingEntity target, boolean dark, CombatCue.Kind kind, boolean area) {
		boolean brand = kind == CombatCue.Kind.BRAND;
		var level = (ServerLevel) player.level();
		var point = target.getBoundingBox().getCenter();
		var shield = ForcefieldAbility.wardOwner(target, level.getServer().getTickCount());
		boolean execute = shield == null && (brand ? printable(target) : ordinary(target));
		float damage = rankedDamage(player, target, execute ? Math.max(32f, target.getMaxHealth() * 1.7f) : 14f);
		var direction = area ? point.subtract(player.getEyePosition()).normalize() : player.getLookAngle();
		var visual = brand && execute ? CombatCue.imprint(player, target, direction, dark)
				: cue(player, kind, point, direction, target, dark);
		var feet = target.getBoundingBox().inflate(.15);
		var existing = brand && execute ? BoundedEntityCandidates.ofClass(level, ItemEntity.class, feet, 24,
				item -> item.tickCount == 0) : List.<ItemEntity>of();
		boolean hit = target.hurtServer(level, PowerDamage.source(player), damage);
		if (!hit && shield == null) return false;

		if (brand && hit && execute && !target.isAlive()) {
			// Deliver the profile before the invisible metadata update. Vanilla still owns death, drops and XP.
			visual.send(player);
			target.setInvisible(true);
			var side = new Vec3(direction.z, 0, -direction.x).normalize();
			for (var item : BoundedEntityCandidates.ofClass(level, ItemEntity.class, feet, 24,
					e -> e.tickCount == 0 && e.getOwner() == null && !existing.contains(e))) {
				// Fan just-spawned drops away from the subject. Never remove loot or teleport it through walls.
				item.setDeltaMovement(side.scale((item.getId() & 1) == 0 ? .22 : -.22).add(0, .15, 0));
				item.syncVelocity = true;
			}
			if (!area) {
				PowerFx.sound(level, point, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), .95f, .50f);
				PowerFx.sound(level, point, SoundEvents.SCULK_CATALYST_BLOOM, .85f, 1.6f);
			}
			return true;
		}
		PowerFx.beam(level, player.getEyePosition(), point, dark || brand ? PowersParticles.ECLIPSE : PowersParticles.FRACTURE, 18);
		if (!hit) return true;
		if (!area) PowerFx.sound(level, point, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), .85f, brand ? .58f : 1.55f);
		PowerFx.burst(level, point, ParticleTypes.ASH, area ? 7 : 22, .45, .1);
		if (!target.isAlive() && execute) {
			target.setInvisible(true);
			visual.send(player);
			if (!area) PowerFx.sound(level, point, SoundEvents.SCULK_CATALYST_BLOOM, 1f, .66f);
		}
		return true;
	}

	static CombatCue project(ServerPlayer player, LivingEntity target, Vec3 direction, boolean dark) {
		ServerLevel level = (ServerLevel) player.level();
		var center = target.getBoundingBox().getCenter();
		var eye = player.getEyePosition();
		if (direction.lengthSqr() < .0001) direction = player.getLookAngle();
		direction = direction.normalize();
		// Continue the crosshair ray through the target. A ray parallel to it from the
		// entity center would shift the mark when aiming at a shoulder or head.
		var origin = eye.add(direction.scale(Math.max(0, center.subtract(eye).dot(direction))));
		Vec3 anchor = center, normal = Vec3.ZERO;
		for (int pass = 0; pass < 2; pass++) {
			Vec3 start = pass == 0 ? origin : center;
			Vec3 end = pass == 0 ? origin.add(direction.scale(8)) : center.add(0, -8, 0);
			if (!SingularityBounds.loaded(level, start, end)) continue;
			var hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if (hit.getType() != HitResult.Type.BLOCK || hit.isInside() || PowerProtection.isSafeZone(level, hit.getLocation())) continue;
			var face = hit.getDirection();
			// With no upright support keep the feet planted where the creature vanished.
			if (pass == 0 && face.getStepY() != 0) continue;
			normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
			anchor = hit.getLocation().add(normal.scale(.012));
			break;
		}
		var size = cue(player, CombatCue.Kind.BRAND, anchor, normal, target, dark);
		return new CombatCue(size.kind(), size.owner(), dark, anchor, normal, size.width(), size.height(),
				size.shape(), target.getId(), direction);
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
			target.hurtServer(level, PowerDamage.source(player),
					rankedDamage(player, target, target instanceof ServerPlayer ? 10f : 24f));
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

	record GazeResult(int cuts, boolean spentBeat) {
		static final GazeResult MISS = new GazeResult(0, false);
		static final GazeResult HIT = new GazeResult(0, true);
	}

	static GazeResult gaze(ServerPlayer player, boolean dark, int age, int cuts, boolean ready) {
		var level = (ServerLevel) player.level();
		Vec3 origin = player.getEyePosition();
		var hit = PowerTargeting.raycast(player, loadedRange(player, 56));
		Vec3 end = hit.getLocation();
		var target = hit instanceof EntityHitResult body && body.getEntity() instanceof LivingEntity living ? living : null;
		if (target != null && ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null) {
			end = EnergyBeamRayResolver.wardContact(origin, end, target.position().add(0, 1, 0));
		}
		double safe = EnergyBeamRayResolver.safeZoneDistance(level, origin, end);
		if (Double.isFinite(safe)) end = origin.add(end.subtract(origin).normalize().scale(safe));
		var shield = SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), origin, end);
		if (shield.isPresent()) end = shield.get().point();
		var reaction = MagicRayCollisionRuntime.publish(level, "energy_beam", player.getUUID(),
				origin, end, level.getServer().getTickCount());
		end = reaction.orElse(end);
		channel(player, CombatCue.Kind.GAZE, end, player, dark);
		if (age == 0) PowerFx.sound(level, origin, SoundEvents.BLAZE_SHOOT.value(), .65f, 1.72f);
		else if (age % 22 == 0) PowerFx.sound(level, origin, SoundEvents.BEACON_AMBIENT, .4f, 1.9f);
		if (Double.isFinite(safe) || shield.isPresent() || reaction.isPresent()) return GazeResult.MISS;

		if (target != null) {
			if (!ready || !allowed(player, target)) return GazeResult.MISS;
			if (target.hurtServer(level, PowerDamage.source(player), rankedDamage(player, target, 7f))) {
				target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 48));
				EnergyBeamFx.impact(level, end, 1);
			}
			// A shield or damage immunity still consumes this beat. Sweeping must not multiply DPS.
			return GazeResult.HIT;
		} else if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && age % 4 == 0) {
			BlockPos pos = block.getBlockPos();
			if (!LoadedChunks.contains(level, pos)) return GazeResult.MISS;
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
				PowerFx.burst(level, end, dark ? PowersParticles.ECLIPSE : ParticleTypes.FLAME, 6, .14, .06);
				PowerFx.sound(level, end, SoundEvents.BLAZE_SHOOT.value(), .46f, 1.81f);
				return new GazeResult(count, false);
			}
			if (age % 12 == 0) VisualScarService.request(level, player, pos, block.getDirection(),
					VisualScarRules.Impact.FIRE, player.getId() ^ age);
		}
		return GazeResult.MISS;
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
		target.hurtServer(level, new PowerDamage.Lightning(player), rankedDamage(player, target, damage));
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
