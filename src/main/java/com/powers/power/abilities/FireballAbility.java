package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.fx.FireballFx;
import com.powers.magic.runtime.MagicPresenceHandle;
import com.powers.magic.runtime.MagicPresenceId;
import com.powers.magic.runtime.PhysicalMagicPresences;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.Power;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.PowerEntityState;
import com.powers.progression.ScaledMagicValues;
import com.powers.spell.SpellFieldManager;
import com.powers.time.TemporalClocks;
import com.powers.time.TemporalSubsystem;
import com.powers.time.WorldTick;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import com.powers.thermal.MagicFluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Owns chargeable Cinderheart fireballs from summon through finite impact. */
public final class FireballAbility extends Ability {
	private static final Identifier POWER_ID = PowersMod.id("fireball");
	private static final int BASE_HOVER_TICKS = 240;
	private static final int MAX_ACTIVE_HEARTS = 64;
	// The next presence binds to the newest cast. A suspended shot can still be
	// charged, but only the projectile index owns the lifecycle of every salvo.
	private static final Map<UUID, Cinderheart> LATEST = new LinkedHashMap<>();
	private static final Map<UUID, Cinderheart> BY_PROJECTILE = new LinkedHashMap<>();

	public FireballAbility() {
		super(POWER_ID, Component.translatable("ability.powers.fireball"), 0, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = (ServerLevel) player.level();
		// The artifact wheel supplies the sneak input without changing the player's pose.
		boolean alternate = player.isShiftKeyDown();
		Cinderheart existing = LATEST.get(player.getUUID());
		if (existing != null && !existing.launched) {
			LargeFireball projectile = findProjectile(level.getServer(), existing);
			if (projectile == null || !existing.dimension.equals(level.dimension())
					|| TemporalClocks.world(level).value() >= existing.expiresAt) {
				if (projectile != null) {
					FireballFx.extinguish(level, projectile.position(), existing.tier,
							true, false, false);
				}
				removeState(existing, projectile, true);
			} else {
				if (alternate) return releaseExisting(player, projectile, existing);
				return chargeExisting(player, projectile, existing);
			}
		}
		if (!player.isAlive() || BY_PROJECTILE.size() >= MAX_ACTIVE_HEARTS) return false;

		Vec3 look = player.getLookAngle();
		if (!finiteDirection(look)) return false;
		Vec3 spawn = findSpawn(level, player, player.getEyePosition(), look.normalize());
		if (spawn == null) {
			FireballFx.blocked(level, player.getEyePosition().add(look.normalize().scale(1.2)));
			PowerMessages.send(player, "ability.powers.fireball.blocked", 3);
			return false;
		}

		LargeFireball projectile = new LargeFireball(level, player,
				alternate ? Vec3.ZERO : look.normalize(), 1);
		projectile.setPos(spawn);
		PowerEntityState.markPowerProjectile(projectile);
		if (!level.addFreshEntity(projectile)) return false;

		long now = TemporalClocks.world(level).value();
		ScaledMagicValues profile = scaling(player);
		Set<String> variants = profile.unlockedVariants();
		int hoverTicks = Math.min(360, scaledDuration(player, BASE_HOVER_TICKS));
		Cinderheart heart = new Cinderheart(player.getUUID(), projectile.getUUID(),
				CastScalingContext.currentSource(), CombatTerrainImpact.tier(
						player, CastScalingContext.currentSource(), "fireball"),
				level.dimension(), now, now + hoverTicks, profile.potencyMultiplier(),
				variants.contains("empowered_impact"), variants.contains("reflective_ward"),
				variants.contains("afterimage"), variants.contains("true_sight"),
				variants.contains("ancient_mastery"), spawn);
		LATEST.put(heart.originalOwner, heart);
		BY_PROJECTILE.put(heart.projectile, heart);
		if (!alternate) {
			// Keep vanilla flight. The impact hook still enforces wards and terrain policy.
			heart.launched = true;
			heart.expiresAt = FireballRules.launchExpiry(now);
			FireballFx.launch(level, spawn, look, heart.tier, heart.ancientMastery);
			return true;
		}
		FireballFx.open(level, spawn, heart.tier, heart.empoweredImpact, heart.ancientMastery);
		PowerMessages.send(player, "ability.powers.fireball.cast", 4);
		return true;
	}

	@Override
	public void bindPhysicalPresence(ServerPlayer player, PlayerPowers.PlayerPowersData data,
			MagicPresenceId presenceId) {
		Cinderheart heart = LATEST.get(player.getUUID());
		LargeFireball projectile = findProjectile(player.level().getServer(), heart);
		if (heart != null && projectile != null) {
			PhysicalMagicPresences.bindExistingEntity(presenceId, projectile,
					MagicPresenceHandle.Kind.PROJECTILE,
					WorldTick.at(heart.expiresAt));
		}
	}

	/** Checks lifecycle on control callbacks; simulates hearts only on their world clock. */
	public static void tickAll(MinecraftServer server) {
		boolean worldAdvances = TemporalClocks.worldAdvances(server, TemporalSubsystem.PROJECTILES);
		if (BY_PROJECTILE.isEmpty()) return;
		// Steam resolution and ward impacts can retire entries during this pass.
		for (Cinderheart heart : new ArrayList<>(BY_PROJECTILE.values())) {
			ServerPlayer originalOwner = server.getPlayerList().getPlayer(heart.originalOwner);
			ServerLevel level = server.getLevel(heart.dimension);
			LargeFireball projectile = findProjectile(server, heart);
			long now = level == null ? 0L : TemporalClocks.world(level).value();
			boolean sameDimension = originalOwner != null
					&& originalOwner.level().dimension().equals(heart.dimension);
			boolean dampened = originalOwner != null && AmethystDampening.isDampened(originalOwner);
			boolean frozen = originalOwner != null && EntityFreezeController.isFrozen(originalOwner);
			boolean expired = worldAdvances && now >= heart.expiresAt;
			boolean continues = FireballRules.ownerContinues(originalOwner != null, sameDimension,
					originalOwner != null && originalOwner.isAlive() && !originalOwner.isRemoved(),
					dampened, frozen, originalOwner != null && ServerCastLifecycle.mayContinue(
							originalOwner, heart.castSource, ownsFireSource(originalOwner)));
			if (level == null || projectile == null || !continues || expired) {
				if (level != null) {
					Vec3 point = projectile == null ? heart.lastPosition : projectile.position();
					FireballFx.extinguish(level, point, heart.tier, expired,
							dampened, frozen);
				}
				removeState(heart, projectile, true);
				continue;
			}

			if (heart.launched && !controllerValid(server, heart)) {
				FireballFx.extinguish(level, projectile.position(), heart.tier,
						false, false, false);
				removeState(heart, projectile, true);
				continue;
			}
			if (!worldAdvances) continue;
			if (!observeExternalController(projectile, heart)) {
				removeState(heart, projectile, true);
				continue;
			}

			if (!heart.launched) {
				projectile.setDeltaMovement(Vec3.ZERO);
				projectile.syncVelocity = true;
			} else if (interceptFlight(level, projectile, heart)) {
				removeState(heart, projectile, true);
				continue;
			}
			heart.lastPosition = projectile.position();
		}
	}

	/** The original owner remains responsible for suspended and deflected shots on disconnect. */
	public static void clear(MinecraftServer server, UUID owner) {
		for (Cinderheart heart : new ArrayList<>(BY_PROJECTILE.values())) {
			if (!heart.originalOwner.equals(owner)) continue;
			LargeFireball projectile = findProjectile(server, heart);
			if (projectile != null && projectile.level() instanceof ServerLevel level) {
				FireballFx.extinguish(level, projectile.position(), heart.tier, false, false, false);
			}
			removeState(heart, projectile, true);
		}
	}

	/** Clears every heart before server world references are discarded. */
	public static void clearAll(MinecraftServer server) {
		for (Cinderheart heart : new ArrayList<>(BY_PROJECTILE.values())) {
			LargeFireball projectile = server == null ? null : findProjectile(server, heart);
			if (projectile != null) projectile.discard();
		}
		LATEST.clear();
		BY_PROJECTILE.clear();
	}

	/** Authorizes the vanilla attack deflection hook and records finite controller transfer. */
	public static boolean allowDeflection(LargeFireball projectile,
			Entity deflectingEntity, boolean byAttack) {
		if (!(projectile.level() instanceof ServerLevel level)) return true;
		Cinderheart heart = BY_PROJECTILE.get(projectile.getUUID());
		if (heart == null) return false;
		if (!heart.launched) {
			if (!byAttack || !(deflectingEntity instanceof ServerPlayer controller)) {
				FireballFx.reflectionDenied(level, projectile.position(), 0);
				return false;
			}
			heart.launched = true;
			heart.controller = controller.getUUID();
			heart.expiresAt = FireballRules.launchExpiry(TemporalClocks.world(level).value());
			heart.lastPosition = projectile.position();
			FireballFx.launch(level, projectile.position(), controller.getLookAngle(),
					heart.tier, heart.ancientMastery);
			PowerMessages.send(controller, "ability.powers.fireball.launch", 3);
			return true;
		}

		int limit = FireballRules.reflectionLimit(heart.reflectiveWard, heart.ancientMastery);
		if (!FireballRules.reflectionAllowed(true, heart.reflections, limit)) {
			FireballFx.reflectionDenied(level, projectile.position(), heart.reflections);
			return false;
		}
		heart.reflections++;
		if (deflectingEntity instanceof ServerPlayer controller) {
			heart.controller = controller.getUUID();
		}
		Vec3 visualVelocity = deflectingEntity instanceof ServerPlayer controller
				? controller.getLookAngle() : projectile.getDeltaMovement();
		FireballFx.reflected(level, projectile.position(), visualVelocity,
				heart.reflections, limit);
		return true;
	}

	static ServerPlayer wardController(LargeFireball projectile) {
		Cinderheart heart = BY_PROJECTILE.get(projectile.getUUID());
		return heart == null ? null : projectile.level().getServer().getPlayerList().getPlayer(heart.controller);
	}

	static float wardDamage(LargeFireball projectile) {
		Cinderheart heart = BY_PROJECTILE.get(projectile.getUUID());
		return heart == null ? 6.0f : heart.launched ? FireballImpactResolver.impactDamage(heart) : 0;
	}

	static void intercepted(LargeFireball projectile) {
		Cinderheart heart = BY_PROJECTILE.get(projectile.getUUID());
		if (heart != null) removeState(heart, projectile, true);
		else projectile.discard();
	}

	/** Replaces vanilla owned-fireball explosions with the controlled impact contract. */
	public static void resolveImpact(LargeFireball projectile, HitResult hit) {
		if (!(projectile.level() instanceof ServerLevel level)) return;
		Cinderheart heart = BY_PROJECTILE.get(projectile.getUUID());
		if (heart == null) {
			projectile.discard();
			return;
		}
		FireballImpactResolver.resolve(level, projectile, heart, hit);
	}

	/** Releases a hovering heart while retaining the exact original owner. */
	private static boolean releaseExisting(ServerPlayer player, LargeFireball projectile,
			Cinderheart heart) {
		if (heart.launched || !heart.originalOwner.equals(player.getUUID())) return false;
		FireballRules.ReleaseState release = FireballRules.deliberateRelease(
				heart.originalOwner, player.getLookAngle());
		if (!release.launched() || !heart.originalOwner.equals(release.originalOwner())
				|| !heart.originalOwner.equals(release.controller())) return false;
		heart.launched = true;
		heart.controller = release.controller();
		heart.reflections = release.reflections();
		heart.expiresAt = FireballRules.launchExpiry(
				TemporalClocks.world((ServerLevel) projectile.level()).value());
		heart.lastPosition = projectile.position();
		projectile.setOwner(player);
		projectile.setDeltaMovement(release.velocity());
		projectile.syncVelocity = true;
		ServerLevel level = (ServerLevel) player.level();
		FireballFx.launch(level, projectile.position(), release.velocity(),
				heart.tier, heart.ancientMastery);
		PowerMessages.send(player, "ability.powers.fireball.launch", 3);
		return true;
	}

	/** Adds one paid tier and refreshes only the bounded hover window. */
	private boolean chargeExisting(ServerPlayer player, LargeFireball projectile,
			Cinderheart heart) {
		ServerLevel level = (ServerLevel) player.level();
		if (heart.launched) {
			FireballFx.chargeDenied(level, projectile.position(), heart.tier, heart.launched);
			PowerMessages.send(player, "ability.powers.fireball.sealed", 3);
			return false;
		}
		ScaledMagicValues profile = scaling(player);
		Set<String> variants = profile.unlockedVariants();
		heart.empoweredImpact |= variants.contains("empowered_impact");
		heart.afterimage |= variants.contains("afterimage");
		heart.trueSight |= variants.contains("true_sight");
		heart.ancientMastery |= variants.contains("ancient_mastery");
		if (!FireballRules.canCharge(heart.tier, heart.ancientMastery)) {
			FireballFx.chargeDenied(level, projectile.position(), heart.tier, false);
			PowerMessages.send(player, "ability.powers.fireball.sealed", 3);
			return false;
		}
		heart.tier = FireballRules.nextTier(heart.tier, heart.ancientMastery);
		heart.potencyMultiplier = Math.max(heart.potencyMultiplier, profile.potencyMultiplier());
		heart.expiresAt = FireballRules.extendedHoverExpiry(
				heart.startedAt, heart.expiresAt, TemporalClocks.world(level).value());
		FireballFx.charge(level, projectile.position(), heart.tier,
				heart.empoweredImpact, heart.ancientMastery);
		PowerMessages.send(player, "ability.powers.fireball.charge", 4, heart.tier);
		return true;
	}

	/** Intercepts dynamic wards, water, and frost between measured flight samples. */
	private static boolean interceptFlight(ServerLevel level, LargeFireball projectile,
			Cinderheart heart) {
		Vec3 current = projectile.position();
		SpellFieldManager.RayWardHit ward = SpellFieldManager.firstHarmfulRayIntercept(
				level, heart.controller, heart.lastPosition, current).orElse(null);
		if (ward != null) {
			FireballRules.ImpactDecision decision = switch (ward.counterplay()) {
				case SANCTUARY -> FireballRules.ImpactDecision.SANCTUARY;
				case KINETIC_WARD -> FireballRules.ImpactDecision.KINETIC_WARD;
				default -> null;
			};
			if (decision != null) {
				FireballFx.terminal(level, ward.point(), decision, heart.tier);
				return true;
			}
		}
		BlockState block = level.getBlockState(projectile.blockPosition());
		boolean water = projectile.isInWater() || block.getFluidState().is(MagicFluidTags.WATER);
		boolean frost = block.is(BlockTags.ICE) || block.is(BlockTags.SNOW);
		if (!water && !frost) return false;
		FireballImpactResolver.resolveSteam(level, projectile, heart, current, frost);
		return true;
	}

	/** Observes ownership changes made by other server powers and enforces this heart's cap. */
	static boolean observeExternalController(LargeFireball projectile,
			Cinderheart heart) {
		if (!(projectile.getOwner() instanceof ServerPlayer controller)
				|| controller.getUUID().equals(heart.controller)) return true;
		int limit = FireballRules.reflectionLimit(heart.reflectiveWard, heart.ancientMastery);
		if (!FireballRules.reflectionAllowed(heart.launched, heart.reflections, limit)) {
			if (projectile.level() instanceof ServerLevel level) {
				FireballFx.reflectionDenied(level, projectile.position(), heart.reflections);
			}
			return false;
		}
		if (!heart.launched) {
			heart.launched = true;
			heart.expiresAt = FireballRules.launchExpiry(
					TemporalClocks.world((ServerLevel) projectile.level()).value());
		} else {
			heart.reflections++;
		}
		heart.controller = controller.getUUID();
		if (projectile.level() instanceof ServerLevel level) {
			FireballFx.reflected(level, projectile.position(), projectile.getDeltaMovement(),
					heart.reflections, limit);
		}
		return true;
	}

	/** Returns a clear one-block spawn volume between 1.5 and five blocks forward. */
	private static Vec3 findSpawn(ServerLevel level, ServerPlayer player, Vec3 eye, Vec3 look) {
		for (double distance = 1.5; distance <= 5.0; distance += 0.5) {
			Vec3 candidate = eye.add(look.scale(distance));
			AABB volume = AABB.ofSize(candidate, 1.0, 1.0, 1.0);
			if (level.getWorldBorder().isWithinBounds(volume)
					&& level.noBlockCollision(player, volume)) return candidate;
		}
		return null;
	}

	/** Detects wards and fluids before an impact helper sees protected game state. */
	private static boolean controllerValid(MinecraftServer server, Cinderheart heart) {
		ServerPlayer controller = server.getPlayerList().getPlayer(heart.controller);
		return controller != null && controller.isAlive() && !controller.isRemoved()
				&& controller.level().dimension().equals(heart.dimension);
	}

	/** Returns the live owned fireball without storing a strong entity reference. */
	private static LargeFireball findProjectile(MinecraftServer server, Cinderheart heart) {
		if (server == null || heart == null) return null;
		ServerLevel level = server.getLevel(heart.dimension);
		if (level == null) return null;
		Entity entity = level.getEntity(heart.projectile);
		return entity instanceof LargeFireball fireball && fireball.isAlive() ? fireball : null;
	}

	/** Removes both indexes and optionally discards the entity. */
	private static void removeState(Cinderheart heart, LargeFireball projectile,
			boolean discard) {
		LATEST.remove(heart.originalOwner, heart);
		BY_PROJECTILE.remove(heart.projectile, heart);
		if (discard && projectile != null) projectile.discard();
	}

	/** Ends one controlled impact and records the vanilla projectile-land game event. */
	static void finishImpact(ServerLevel level, LargeFireball projectile,
			Cinderheart heart, Vec3 point) {
		level.gameEvent(GameEvent.PROJECTILE_LAND, point,
				GameEvent.Context.of(projectile, null));
		PhysicalMagicPresences.fixEntity(projectile, level, point,
				MagicPresenceHandle.Kind.IMPACT,
				com.powers.magic.runtime.MagicPresenceDeadline.after(
						TemporalClocks.world(level), 20L));
		removeState(heart, projectile, true);
	}

	/** Returns whether the player's innate Fireball still owns this projectile. */
	private static boolean ownsFireSource(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			Power power = data.getPower(slot);
			if (power != null && power.id().equals(POWER_ID)) return true;
		}
		return false;
	}

	/** Returns whether an aim vector can safely be normalized. */
	private static boolean finiteDirection(Vec3 direction) {
		return direction != null && Double.isFinite(direction.x)
				&& Double.isFinite(direction.y) && Double.isFinite(direction.z)
				&& direction.lengthSqr() > 1.0E-12;
	}

}
