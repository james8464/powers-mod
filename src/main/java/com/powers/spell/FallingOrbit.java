package com.powers.spell;

import com.powers.power.PowerTargeting;
import com.powers.fx.AstralSign;
import com.powers.fx.PowerFx;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.ProjectileControl;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import java.util.HashMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ender pearl focus for Dimensional Anchor. No entity is teleported, detained or re-owned. */
final class FallingOrbit {
	private static final HashMap<UUID, FallingOrbit> ACTIVE = new HashMap<>();
	private static final int DURATION = 80;
	private final ServerLevel level;
	private final BlockPos floor;
	private final Vec3 center;
	private final boolean dark;
	private int age;

	private FallingOrbit(ServerPlayer owner, BlockPos floor) {
		this.level = owner.level();
		this.floor = floor;
		this.center = Vec3.atCenterOf(floor).add(0, 1.9, 0);
		this.dark = SkillSystem.hasDarknessTag(owner);
	}

	static SpellTarget acquire(ServerPlayer player, double range) {
		if (player.getOffhandItem().is(Items.NETHER_STAR)) {
			if (PowerTargeting.blockRay(player, range) instanceof BlockHitResult hit
					&& hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP) {
				var floor = SpellTarget.surface(hit);
				return new SpellTarget(null, floor.blockPos(), floor.hitPoint(), null, true, true);
			}
			return SpellTarget.missing();
		}
		if (!player.getOffhandItem().is(Items.ENDER_PEARL)) {
			return SpellTarget.entity(com.powers.power.PowerTargeting.findLivingTarget(player, range));
		}
		return PowerTargeting.blockRay(player, range) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
				&& hit.getDirection() == Direction.UP ? SpellTarget.surface(hit) : SpellTarget.missing();
	}

	static boolean selected(SpellDefinition spell, SpellTarget target) {
		return spell.effect() == SpellEffect.DIMENSIONAL_ANCHOR && target != null && target.focus() == null && target.blockPos() != null;
	}

	static boolean start(ServerPlayer player, BlockPos floor) {
		if (!player.getOffhandItem().is(Items.ENDER_PEARL) || ACTIVE.size() >= 16 || ACTIVE.containsKey(player.getUUID())) return false;
		var orbit = new FallingOrbit(player, floor);
		if (!orbit.valid(player)) return false;
		ACTIVE.put(player.getUUID(), orbit);
		PowerFx.sound(orbit.level, orbit.center, SoundEvents.END_PORTAL_FRAME_FILL, .85F, .62F);
		return true;
	}

	private boolean valid(ServerPlayer player) {
		return player != null && player.level() == level && player.isAlive() && !player.isSpectator()
				&& player.distanceToSqr(center) < 48 * 48 && MagicUseGate.ongoingAllowed(player)
				&& LoadedChunks.contains(level, floor) && level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
				&& level.isEmptyBlock(floor.above()) && level.isEmptyBlock(floor.above(2))
				&& !PowerProtection.isSafeZone(level, center) && PowerProtection.mayRitual(player, level, floor)
				&& !AmethystDampening.isDampenedAt(level, floor);
	}

	static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		var it = ACTIVE.entrySet().iterator();
		while (it.hasNext()) {
			var entry = it.next();
			var orbit = entry.getValue();
			if (++orbit.age % 2 != 0) continue;
			var player = server.getPlayerList().getPlayer(entry.getKey());
			if (!orbit.valid(player)) {
				it.remove();
				continue;
			}
			boolean release = orbit.age >= DURATION;
			orbit.pulse(player, release);
			if (release) it.remove();
		}
	}

	void pulse(ServerPlayer caster, boolean release) {
		if (age % 8 == 0 || age == 2) {
			AstralSign.ORBIT.sustain(level, center, dark, !release);
			if (age % 24 == 0) PowerFx.sound(level, center, SoundEvents.AMETHYST_BLOCK_CHIME, .7F, .65F + age * .01F);
		}
		double radius = release ? 4 : 6;
		AABB region = AABB.ofSize(center, radius * 2, 8, radius * 2);
		for (var mob : BoundedEntityCandidates.living(level, region, 24,
				e -> e.getType().getCategory() == MobCategory.MONSTER && e.isAlive())) {
			if (!eligible(caster, mob, radius) || !PowerProtection.mayForceMove(caster, mob)
					|| ForcefieldAbility.wardOwner(mob, level.getServer().getTickCount()) != null
					|| SpellFieldManager.blocksForcedMovement(level, mob, caster.getUUID())
					|| AmethystDampening.isDampened(mob)) continue;
			steer(mob, release, false);
		}
		for (Arrow arrow : BoundedEntityCandidates.ofClass(level, Arrow.class, region, 24, ProjectileControl::available)) {
			if (!(arrow.getOwner() instanceof LivingEntity shooter)
					|| shooter.getType().getCategory() != MobCategory.MONSTER || caster.isAlliedTo(shooter)
					|| arrow.getDeltaMovement().lengthSqr() < .0025 || arrow.isNoPhysics()
					|| !eligible(caster, arrow, radius)) continue;
			steer(arrow, release, true);
		}
		if (release) {
			PowerFx.sound(level, center, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), .45F, 1.6F);
			PowerFx.coloredBurst(level, center, AstralSign.ORBIT.tint(caster), 24, 1.1);
		}
	}

	private boolean eligible(ServerPlayer caster, Entity entity, double radius) {
		if (entity.isPassenger() || entity.isVehicle() || entity.distanceToSqr(center) > radius * radius
				|| caster.isAlliedTo(entity) || PowerProtection.isSafeZone(level, entity.position())) return false;
		return level.clip(new ClipContext(center, entity.getBoundingBox().getCenter(),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.MISS;
	}

	private void steer(Entity target, boolean release, boolean arrow) {
		Vec3 offset = target.getBoundingBox().getCenter().subtract(center);
		target.setDeltaMovement(velocity(offset, target.getDeltaMovement(), dark, arrow, release));
		target.syncVelocity = true;
	}

	static Vec3 velocity(Vec3 offset, Vec3 previous, boolean dark, boolean arrow, boolean release) {
		double radius = Math.hypot(offset.x, offset.z);
		double x = radius < .001 ? 1 : offset.x / radius;
		double z = radius < .001 ? 0 : offset.z / radius;
		if (release) return arrow ? new Vec3(0, -.65, 0) : new Vec3(x * .93, .42, z * .93);
		double pull = Math.clamp((1.45 - radius) * .22, -.64, .32);
		double spin = (dark ? -.35 : .35) * (arrow ? 1.35 : 1);
		double lift = Math.clamp(.12 - offset.y * .26, -.32, .4);
		return new Vec3(x * pull - z * spin, lift, z * pull + x * spin).add(previous.scale(Math.min(.17, .18 / Math.max(.01, previous.length()))));
	}

	static FallingOrbit active(UUID owner) { return ACTIVE.get(owner); }
	static void remove(UUID owner) { ACTIVE.remove(owner); }
	static void clear() { ACTIVE.clear(); }
}
