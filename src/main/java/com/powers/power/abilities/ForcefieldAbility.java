package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.PowersSounds;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.mind.BodyProxyManager;
import com.powers.fx.PowerFx;
import com.powers.fx.CastPalette;
import com.powers.magic.participant.MagicParticipant;
import com.powers.magic.participant.MagicParticipant.Alignment;
import com.powers.magic.participant.MagicParticipants;
import com.powers.player.SkillSystem;
import com.powers.entity.PlayerLikeTarget;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.damage.LayeredDamageLedger;
import com.powers.power.damage.LayeredDamageResolver;
import com.powers.power.state.PowerEntityState;
import com.powers.progression.ScaledMagicValues;
import com.powers.protection.PowerProtection;
import com.powers.realm.OrangeInquiry;
import com.powers.spell.SpellFieldManager;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

/** Shares integrity-owned wards that fully absorb even the impact that breaks them. */
public class ForcefieldAbility extends Ability {
	static final double RADIUS = 1.32;
	private static final float BASE_INTEGRITY = 40.0f;

	public ForcefieldAbility() {
		super(PowersMod.id("forcefield"),
				Component.translatable("ability.powers.forcefield"),
				500, false);
	}

	/** The shield itself owns dismissal, so breaking it never leaves a stale toggle. */
	@Override
	public boolean isSelectionAction(ServerPlayer player) {
		return MagicShieldManager.global().active(player.getUUID(), player.level().getServer().getTickCount());
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = (ServerLevel) player.level();
		if (isSelectionAction(player)) {
			var ward = MagicShieldManager.global().snapshot(player.getUUID(), level.getServer().getTickCount()).orElseThrow();
			clear(player.getUUID());
			PowerFx.wardImpact(level, player.position().add(0, 1, 0), new Vec3(0, 1, 0),
					ward.dark() ? CastPalette.DARK : CastPalette.LIGHT, true);
			PowerFx.sound(level, player.position(), PowersSounds.WARD_FOLD, .7F, ward.dark() ? .81F : 1.06F);
			PowerMessages.overlay(player, Component.translatable("ability.powers.toggle_off", name()));
			return true;
		}
		ScaledMagicValues scaled = scaling(player);
		float integrity = (float) (BASE_INTEGRITY * innateLevel(player).capacityMultiplier());
		boolean reflective = scaled.unlockedVariants().contains("reflective_ward");
		boolean dark = SkillSystem.hasDarknessTag(player);
		// The caster is never displaced by a crowded entity-section prefix.
		boolean raised=raiseWard(level, player, player.getUUID(), integrity, reflective, dark);
		if (!raised || !OrangeInquiry.shelter(player,
				ally -> raiseWard(level, ally, player.getUUID(), integrity, reflective, dark))) {
			shareNearby(level, player, integrity, reflective, dark);
		}
		PowerFx.sound(level, player.position(), dark ? PowersSounds.WARD_SHADOW : PowersSounds.WARD_RAISE, .82F, 1F);
		return true;
	}

	private static void shareNearby(ServerLevel level, ServerPlayer player, float integrity, boolean reflective, boolean dark) {
		// The player list is current even as players cross a chunk seam. A crowd of mobs
		// in the first section must not push a consenting friend out of the sample.
		int remaining = 16;
		for (ServerPlayer ally : level.players()) {
			if (ally == player || !ally.isAlive() || ally.isSpectator()
					|| !ForcefieldRules.withinSharingRadius(ally.distanceToSqr(player))) continue;
			if (ally.isShiftKeyDown()) {
				ally.sendSystemMessage(Component.translatable("ability.powers.forcefield.opted_out"), true);
			} else if (remaining > 0 && raiseWard(level, ally, player.getUUID(), integrity, reflective, dark)) {
				remaining--;
			}
		}
		if (remaining == 0) return;
		for (LivingEntity target : com.powers.util.BoundedEntityCandidates.living(
				level, player.getBoundingBox().inflate(ForcefieldRules.SHARING_RADIUS), remaining,
				entity -> !(entity instanceof ServerPlayer) && entity.isAlive() && !entity.isSpectator()
						&& ForcefieldRules.mayShare(PlayerLikeTarget.isCompatible(entity), false, entity.distanceToSqr(player)))) {
			raiseWard(level, target, player.getUUID(), integrity, reflective, dark);
		}
	}

	private static boolean raiseWard(ServerLevel level, LivingEntity target, UUID sourceOwner,
			float integrity, boolean reflective, boolean dark) {
		long tick = level.getServer().getTickCount();
		var shields = MagicShieldManager.global();
		UUID ownerId = BodyProxyManager.mindIdentity(target);
		LivingEntity owner = resolveOwner(target, ownerId);
		if (owner == null || owner != target && owner.isShiftKeyDown()) return false;
		shields.active(ownerId, tick); // Drop a timed ward that expired between ambience ticks.
		if (!shields.raise(ownerId, sourceOwner, integrity,
				ForcefieldRules.expiryTick(), reflective, dark)) return false;
		showWard(level, target, ownerId, tick);
		if (owner instanceof ServerPlayer player) {
			shields.snapshot(ownerId, tick).ifPresent(ward -> reportIntegrity(player, ward.integrity()));
		}
		return true;
	}

	/** A chosen recipient keeps the original caster's alignment even after they leave. */
	public static boolean grantWard(ServerPlayer caster, LivingEntity target, float integrity, boolean dark) {
		if (target.level() != caster.level() || !target.isAlive() || target.isSpectator()
				|| !Float.isFinite(integrity) || integrity <= 0) return false;
		return raiseWard((ServerLevel) caster.level(), target, caster.getUUID(), integrity, false, dark);
	}

	private static void reportIntegrity(ServerPlayer player, float integrity) {
		PowerMessages.overlay(player, Component.translatable("ability.powers.forcefield.integrity",
				(int) Math.ceil(integrity)));
	}

	/** Raises a fixed-integrity, non-reflective ward for an unranked spell target. */
	public static void raiseSpellWard(ServerLevel level, LivingEntity target, float integrity) {
		raiseWard(level, target, BodyProxyManager.mindIdentity(target), integrity, false, false);
	}

	/** Resolves a shell at the struck body to the mind whose integrity will pay for the impact. */
	public static LivingEntity wardOwner(LivingEntity target, long tick) {
		if (!target.isAlive() || target.isSpectator()) return null;
		UUID owner = BodyProxyManager.mindIdentity(target);
		return MagicShieldManager.global().active(owner, tick) ? resolveOwner(target, owner) : null;
	}

	private static LivingEntity resolveOwner(LivingEntity target, UUID owner) {
		if (owner.equals(target.getUUID())) return target;
		if (!(target.level() instanceof ServerLevel level)
				|| !ResolvedPowerPolicy.resolve(level).projectionBodiesVulnerable()) return null;
		return level.getServer().getPlayerList().getPlayer(owner);
	}

	public static boolean absorbDamage(LivingEntity target, DamageSource source, float amount) {
		return absorbDamage(target, target, source, amount);
	}

	/** Lets a detached physical body consume the shield owned by its remote mind. */
	public static boolean absorbDamage(LivingEntity shieldOwner, LivingEntity visualTarget,
			DamageSource source, float amount) {
		if (MagicShieldManager.global().isEmpty()
				|| !MagicShieldManager.global().active(shieldOwner.getUUID(), visualTarget.level().getServer().getTickCount())
				|| !ForcefieldRules.interceptable(source.is(DamageTypes.GENERIC_KILL),
				source.is(DamageTypes.FELL_OUT_OF_WORLD), amount)) return false;
		boolean lightning = source.is(DamageTypes.LIGHTNING_BOLT)
				|| source instanceof com.powers.power.PowerDamage.Lightning;
		Entity direct = source.getDirectEntity();
		Vec3 center = visualTarget.position().add(0, 1, 0);
		Vec3 normal = lightning ? new Vec3(0, 1, 0)
				: direct instanceof Projectile shot ? shot.getDeltaMovement().reverse()
				: source.getSourcePosition() == null ? Vec3.ZERO : source.getSourcePosition().subtract(center);
		normal = normal.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : normal.normalize();
		Alignment attack = com.powers.power.PowerDamage.isPowerDamage(source)
				? magicAlignment(source.getEntity()) : Alignment.NEUTRAL;
		MagicShieldManager.Impact impact = intercept(shieldOwner, visualTarget, amount, normal, attack);
		if (!impact.blocked()) return false;
		ServerLevel level = (ServerLevel) visualTarget.level();
		if (lightning) com.powers.fx.WardGrounding.discharge(level, center);
		Vec3 contact = center.add(normal.scale(RADIUS));
		if (impact.reflective()) {
			if (direct instanceof Projectile projectile && ProjectileControl.available(projectile)
					&& PowerEntityState.tryReflect(projectile, 1)) {
				if (projectile instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow) {
					((com.powers.power.state.WardReflection) arrow).powers$markWardReturn(visualTarget);
				}
				ProjectileControl.transferOwner(projectile, shieldOwner);
				if (impact.audible()) PowerFx.sound(level, contact, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, .52F, 1.85F);
				PowerFx.beam(level, contact, contact.add(normal.scale(1.6)), PowerFx.dust(impact.dark() ? CastPalette.DARK : 0xABFFFF, 0.65f), 8);
				projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-1.15));
				projectile.syncVelocity = true;
			}
			Entity attacker = source.getEntity();
			if (shieldOwner instanceof ServerPlayer player
					&& attacker instanceof net.minecraft.world.entity.LivingEntity living && attacker != player
					&& PowerProtection.mayForceMove(player, living)
					&& !SpellFieldManager.blocksForcedMovement(level, living, player.getUUID())) {
				Vec3 away = attacker.position().subtract(visualTarget.position()).normalize().scale(0.65);
				attacker.push(away.x, 0.25, away.z);
				if (impact.audible()) PowerFx.clash(level, center, attacker.position().add(0, 1, 0),
						impact.dark() ? CastPalette.DARK : 0x40C4FF, impact.dark() ? CastPalette.THORN : 0xFFFFFF);
			}
		}
		return true;
	}

	static Alignment magicAlignment(Entity source) {
		if (source instanceof com.powers.entity.RealmHerald herald) {
			return herald.realmKind() == com.powers.realm.RealmKind.DARK ? Alignment.DARKNESS : Alignment.RADIANT;
		}
		if (!(source instanceof LivingEntity caster)) return Alignment.NEUTRAL;
		if (caster.entityTags().contains(SkillSystem.DARKNESS_TAG)) return Alignment.DARKNESS;
		return MagicParticipants.resolve(caster).map(MagicParticipant::alignment).orElse(Alignment.NEUTRAL);
	}

	static MagicShieldManager.Impact intercept(LivingEntity shieldOwner, LivingEntity visualTarget,
			float amount, Vec3 normal) {
		return intercept(shieldOwner, visualTarget, amount, normal, Alignment.NEUTRAL);
	}

	static MagicShieldManager.Impact intercept(LivingEntity shieldOwner, LivingEntity visualTarget,
			float amount, Vec3 normal, Alignment attack) {
		ServerLevel level = (ServerLevel) visualTarget.level();
		long tick = level.getServer().getTickCount();
		var shields = MagicShieldManager.global();
		int previous = shields.fractureStage(shieldOwner.getUUID(), tick);
		var impact = shields.absorb(shieldOwner.getUUID(), amount, tick, attack);
		if (!impact.blocked()) return impact;
		LayeredDamageLedger.global().recordWard(new LayeredDamageResolver.WardDecision(
				true, amount, impact.blockedDamage(), impact.integritySpent(),
				impact.integrity(), impact.shattered()));
		if (!impact.shattered() && previous != impact.fractureStage()) {
			showWard(level, visualTarget, shieldOwner.getUUID(), tick);
		}
		Vec3 center = visualTarget.position().add(0, 1, 0);
		if (shieldOwner instanceof ServerPlayer player) reportIntegrity(player, impact.integrity());
		int color = impact.dark() ? CastPalette.DARK : CastPalette.LIGHT;
		Vec3 contact = center.add(normal.scale(RADIUS));
		PowerFx.wardImpact(level, center, normal, color, impact.shattered());
		PowerFx.burst(level, contact, impact.dark()
				? PowerFx.dust(CastPalette.THORN, 1.0F) : net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
				impact.shattered() ? 16 : 5, 0.16, 0.08);
		if (impact.shattered()) {
			PowerFx.sound(level, contact, net.minecraft.sounds.SoundEvents.GLASS.breakSound().orElseThrow().value(),
					.95F, impact.dark() ? .56F : .74F);
		} else if (impact.audible()) {
			float pitch = (impact.dark() ? 1.01F : 1.27F) - .17F * impact.fractureStage();
			PowerFx.sound(level, contact, PowersSounds.WARD_IMPACT, .78F, pitch);
		}
		return impact;
	}

	private static void showWard(ServerLevel level, LivingEntity target, UUID owner, long tick) {
		MagicShieldManager.global().snapshot(owner, tick).ifPresent(ward -> {
			int fracture = ward.fractureStage();
			int color = ward.dark() ? CastPalette.DARK : CastPalette.LIGHT;
			PowerFx.ward(level, target.position().add(0, 1, 0), color, fracture, target.getId());
		});
	}

	public static void tickAll(MinecraftServer server) {
		long tick = server.getTickCount();
		if (tick % 10 != 0 || MagicShieldManager.global().isEmpty()) return;
		for (UUID owner : MagicShieldManager.global().activeOwners(tick)) {
			UUID body = BodyProxyManager.bodyIdForOwner(owner);
			LivingEntity target = findLiving(server, body == null ? owner : body);
			if (target == null || !target.isAlive()) continue;
			ServerLevel level = (ServerLevel) target.level();
			showWard(level, target, owner, tick);
		}
	}

	private static LivingEntity findLiving(MinecraftServer server, UUID owner) {
		for (ServerLevel level : server.getAllLevels()) {
			Entity entity = level.getEntity(owner);
			if (entity instanceof LivingEntity living) return living;
		}
		return null;
	}

	public static void clear(UUID player) {
		MagicShieldManager.global().remove(player);
	}

	public static void clearAll() {
		MagicShieldManager.global().clear();
	}
}
