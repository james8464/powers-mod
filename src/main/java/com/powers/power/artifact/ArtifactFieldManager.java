package com.powers.power.artifact;

import com.powers.fx.CastPalette;
import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.ArtifactWeaponManager;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.abilities.ProjectileControl;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.BoundedRoundRobinQueue;
import com.powers.util.ChunkSpatialIndex;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Bounded one-per-owner singularities and solar firmaments. */
public final class ArtifactFieldManager {
	private static final int DURATION_TICKS = 160;
	private static final double RADIUS = 24.0;
	private static final int MAX_FIELD_WORK_PER_TICK = 32;
	private static final Map<UUID, Field> FIELDS = new HashMap<>();
	private static final ChunkSpatialIndex<UUID, Field> INDEX = new ChunkSpatialIndex<>(16);
	private static final BoundedRoundRobinQueue<UUID> WORK = new BoundedRoundRobinQueue<>();

	private record Field(ResourceKey<Level> dimension, Vec3 center,
			ArtifactDominionRules.Binding binding, long expiresAt) {
	}

	private ArtifactFieldManager() {
	}

	public static boolean start(ServerPlayer owner, Vec3 center, ArtifactAlignment alignment) {
		return start(owner, center, ArtifactDominionRules.Binding.direct(alignment));
	}

	static boolean start(ServerPlayer owner, Vec3 center, ArtifactDominionRules.Binding binding) {
		boolean replacing = FIELDS.containsKey(owner.getUUID());
		if (!ArtifactDominionRules.mayStartField(FIELDS.size(), replacing)) return false;
		UUID ownerId = owner.getUUID();
		remove(ownerId);
		Field field = new Field(owner.level().dimension(), center,
				binding, owner.level().getServer().getTickCount() + DURATION_TICKS);
		FIELDS.put(ownerId, field);
		INDEX.put(ownerId, dimensionId(field.dimension()), center.x, center.z, RADIUS, field);
		WORK.offer(ownerId);
		PowerFx.rune((ServerLevel) owner.level(), center, RADIUS,
				binding.effect() == ArtifactAlignment.DARKNESS ? CastPalette.INK : 0xFFF2B2, 64, 0.0);
		return true;
	}

	public static void tick(MinecraftServer server) {
		for (UUID ownerId : WORK.pollBatch(MAX_FIELD_WORK_PER_TICK)) {
			Field field = FIELDS.get(ownerId);
			if (field == null) continue;
			ServerLevel level = server.getLevel(field.dimension());
			ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
			if (level == null || owner == null || !owner.isAlive()
					|| owner.level() != level
					|| !ArtifactWeaponManager.maySustain(owner, field.binding().source())
					|| server.getTickCount() >= field.expiresAt()) {
				remove(ownerId);
				continue;
			}
			WORK.offer(ownerId);
			if (ArtifactFieldPulseRules.shouldPulse(server.getTickCount(), ownerId.hashCode())) {
				pulse(level, owner, field, server.getTickCount(), ownerId.hashCode());
			}
		}
	}

	private static void pulse(ServerLevel level, ServerPlayer owner, Field field, int tick, int ownerHash) {
		boolean heavy = ArtifactFieldPulseRules.heavyPulse(tick, ownerHash);
		AABB bounds = AABB.ofSize(field.center(), RADIUS * 2.0, RADIUS * 2.0, RADIUS * 2.0);
		for (Projectile projectile : BoundedEntityCandidates.collect(level,
				EntityTypeTest.forClass(Projectile.class), bounds, 128,
				projectile -> ProjectileControl.available(projectile) && projectile.distanceToSqr(field.center()) <= RADIUS * RADIUS
						&& !PowerProtection.isSafeZone(level, projectile.position()),
				Comparator.comparingDouble(projectile -> projectile.distanceToSqr(field.center())))) {
			if (!visible(level, owner, field.center(), projectile.position())) continue;
			if (field.binding().effect() == ArtifactAlignment.DARKNESS) projectile.discard();
			else {
				Vec3 push = projectile.position().subtract(field.center()).normalize().scale(1.6);
				projectile.setDeltaMovement(push);
				projectile.syncVelocity = true;
			}
		}
		for (LivingEntity target : BoundedEntityCandidates.living(level, bounds, 192,
				candidate -> candidate != owner && candidate.isAlive()
						&& candidate.distanceToSqr(field.center()) <= RADIUS * RADIUS,
				Comparator.comparingDouble(candidate -> candidate.distanceToSqr(field.center())))) {
			var response = ArtifactWorldActions.response(owner, target, field.binding().effect());
			if (response == ArtifactWorldActions.Response.IGNORE) continue;
			if (response == ArtifactWorldActions.Response.SUPPORT) {
				if (heavy && visible(level, owner, field.center(), target.getEyePosition())) {
					target.heal(ArtifactWorldActions.allied(owner, target) ? 8.0F : 3.0F);
				}
				continue;
			}
			if (!visible(level, owner, field.center(), target.getEyePosition())) continue;
			ArtifactImpactRules.Decision decision = ArtifactImpactRules.decide(true,
					AmethystDampening.isDampened(target),
					PowerProtection.mayHarm(owner, target)
							&& !SpellFieldManager.isSanctuaryProtected(level, target),
					PowerProtection.mayForceMove(owner, target),
					SpellFieldManager.blocksForcedMovement(level, target, owner.getUUID()));
			if (!decision.damage() && !decision.move()) continue;
			Vec3 direction = field.binding().effect() == ArtifactAlignment.DARKNESS
					? field.center().subtract(target.position()) : target.position().subtract(field.center());
			if (decision.move() && direction.lengthSqr() > 1.0E-6) {
				Vec3 force = direction.normalize().scale(0.55);
				target.setDeltaMovement(target.getDeltaMovement().scale(0.55).add(force));
				target.syncVelocity = true;
			}
			if (decision.damage() && heavy && target.hurtServer(level, PowerDamage.source(owner),
					field.binding().effect() == ArtifactAlignment.DARKNESS ? 28.0F : 22.0F)) {
				target.addEffect(PowerStatusEffects.hidden(field.binding().effect() == ArtifactAlignment.DARKNESS
						? MobEffects.WITHER : MobEffects.WEAKNESS, 40, 2, false, true));
			}
		}
		if (tick % 5 == 0) {
			double phase = tick * 0.08;
			PowerFx.ring(level, field.center(), RADIUS,
					field.binding().effect() == ArtifactAlignment.DARKNESS ? CastPalette.DARK : 0xFFE89B,
					56, phase);
			PowerFx.spiral(level, field.center().add(0.0, -1.0, 0.0), RADIUS * 0.25, 8.0,
					field.binding().effect() == ArtifactAlignment.DARKNESS ? CastPalette.THORN : 0xFFFFFF,
					28, -phase);
			PowerFx.burst(level, field.center(), field.binding().effect() == ArtifactAlignment.DARKNESS
					? com.powers.PowersParticles.ECLIPSE : com.powers.PowersParticles.GLYPH, 10, 4.0, 0.05);
		}
	}

	private static boolean visible(ServerLevel level, ServerPlayer owner, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS;
	}

	public static void forget(UUID ownerId) {
		remove(ownerId);
	}

	public static void forget(UUID ownerId, ArtifactAlignment alignment) {
		Field field = FIELDS.get(ownerId);
		if (field != null && field.binding().source() == alignment) remove(ownerId);
	}

	/** True when one live aligned dominion contains the queried position. */
	public static boolean contains(ServerLevel level, Vec3 position, ArtifactAlignment alignment) {
		if (level == null || position == null || alignment == null) return false;
		long tick = level.getServer().getTickCount();
		return INDEX.nearby(dimensionId(level.dimension()), position.x, position.z, RADIUS)
				.stream().anyMatch(field -> field.expiresAt() > tick
				&& field.binding().effect() == alignment
				&& field.center().distanceToSqr(position) <= RADIUS * RADIUS);
	}

	public static void clear() {
		FIELDS.clear();
		INDEX.clear();
		WORK.clear();
	}

	public static int activeFieldCount() {
		return FIELDS.size();
	}

	public static ChunkSpatialIndex.Diagnostics spatialDiagnostics() {
		return INDEX.diagnostics();
	}

	/** Per-dimension spatial work counters for bounded operator diagnostics. */
	public static java.util.Map<String, ChunkSpatialIndex.Diagnostics> spatialDiagnosticsByDimension() {
		return INDEX.diagnosticsByDimension();
	}

	private static void remove(UUID ownerId) {
		FIELDS.remove(ownerId);
		INDEX.remove(ownerId);
		WORK.remove(ownerId);
	}

	private static String dimensionId(ResourceKey<Level> dimension) {
		return dimension.identifier().toString();
	}
}
