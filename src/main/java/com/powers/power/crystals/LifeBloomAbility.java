package com.powers.power.crystals;

import com.powers.entity.DarknessCreature;
import com.powers.force.ForceGrowth;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.artifact.ConversionRiteAbility;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.MagicShieldManager;
import com.powers.PowersEffects;
import com.powers.PowersMod;
import com.powers.PowerStatusEffects;
import com.powers.protection.PowerProtection;
import com.powers.spell.PurificationModeRules;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Life Bloom heals the caster and nearby companions without sustaining opposing players. */
public class LifeBloomAbility extends Ability {
	private static final int COOLDOWN_TICKS = 2400;
	private static final int RADIUS = 20;
	private static final int COMBAT_MEMORY_TICKS = 100;

	public LifeBloomAbility() {
		super(PowersMod.id("life_bloom"),
				Component.translatable("ability.powers.life_bloom"),
				COOLDOWN_TICKS, false, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = (ServerLevel) player.level();
		Vec3 origin = player.position().add(0, 1, 0);
		double radius = scaledRange(player, RADIUS);
		int blessingDuration = scaledDuration(player, 600);
		// Server player storage is maintained separately from ordinary sectioned
		// entities on some runtimes. Bless the caster explicitly so Life Bloom can
		// never omit its source, then inspect only nearby companions below.
		bless(player, player, blessingDuration, level);
		// Crowded mob farms must not exhaust the player inspection budget.
		var companions = BoundedEntityCandidates.ofClass(level, ServerPlayer.class,
				AABB.ofSize(origin, radius * 2, radius * 2, radius * 2), 256,
				other -> other != player && other.isAlive() && !other.isSpectator()
						&& CrystalTargeting.withinRadius(other.distanceToSqr(player), radius)
						&& canSupport(player, other));
		ConversionRiteAbility.breakInfusions(player, companions);
		for (ServerPlayer ally : companions) {
			bless(player, ally, blessingDuration, level);
		}
		catchRoots(player, Math.min(radius, 28));
		PowerFx.coloredBurst(level, origin, 0x00C853, 32, 2.0);
		PowerFx.burst(level, origin, PowerFx.dust(0xD8FF8A, 1.25F), 18, 1.6, 0.0);
		PowerFx.rune(level, origin, radius * 0.65, 0x78E06B, 36, 0.0);
		PowerFx.sound(level, player.position(), SoundEvents.TOTEM_USE, 1.0f, 0.8f);
		return true;
	}

	/** Aimed counter, never a radial snare. A miss or a ward leaves the normal blessing intact. */
	private void catchRoots(ServerPlayer caster, double range) {
		ServerLevel level = caster.level();
		Vec3 start = caster.getEyePosition();
		if (!LoadedChunks.insideWorld(level, new AABB(start, start.add(caster.getLookAngle().scale(range))))
				|| !(PowerTargeting.findLivingTarget(caster, range) instanceof DarknessCreature dark)
				|| dark.guardianOwner() != null || !dark.canAttack(caster) || dark.isInvisible()
				|| dark.isLeashed() || dark.isVehicle() || dark.isPassenger()
				|| !caster.hasLineOfSight(dark) || !CrystalTargeting.withinRadius(dark.distanceToSqr(caster), range)
				|| BodyProxyManager.isProxy(dark) || VesselPossessionAbility.controllerId(dark.getUUID()) != null
				|| EntityFreezeController.isFrozen(dark) || !MagicUseGate.ongoingAllowed(caster)
				|| AmethystDampening.blocksPowerImpact(caster) || AmethystDampening.isDampened(dark)
				|| AmethystDampening.isDampenedAt(level, dark.blockPosition())
				|| PowerProtection.isSafeZone(level, caster.position()) || !PowerProtection.hostileTarget(caster, dark)
				|| !PowerProtection.mayHarm(caster, dark) || !PowerProtection.mayRitual(caster, level, dark.blockPosition())
				|| MagicShieldManager.global().active(dark.getUUID(), level.getServer().getTickCount())
				|| SpellFieldManager.isSanctuaryProtected(level, dark)
				|| SpellFieldManager.blocksForcedMovement(level, dark, caster.getUUID())
				|| SpellFieldManager.firstHarmfulRayIntercept(level, caster.getUUID(), start, dark.getEyePosition()).isPresent())
			return;
		int duration = ControlResistance.adjustDuration(scaledDuration(caster, dark.eliteGuardian() ? 35 : 70),
				ControlResistance.outcome(dark));
		if (duration == 0 || !PowerProtection.mayForceMove(caster, dark) || !dark.rootByBloom(duration)) return;
		ForceGrowth.stillDarkness(caster, dark.blockPosition(), duration * 5);
		Vec3 feet = dark.position();
		PowerFx.burst(level, feet.add(0, .12, 0), new TrailParticleOption(feet.add(0, 1, 0), 0x78E06B, 10),
				10, .4, 0);
		PowerFx.sound(level, feet, SoundEvents.BONE_MEAL_USE, .85F, .7F);
	}

	private static boolean canSupport(ServerPlayer caster, ServerPlayer other) {
		if (caster.getTeam() != null && other.getTeam() != null && !caster.isAlliedTo(other)) return false;
		return !recentlyHurtBy(caster, other) && !recentlyHurtBy(other, caster);
	}

	private static boolean recentlyHurtBy(ServerPlayer victim, ServerPlayer attacker) {
		// Vanilla retains the player credit separately when a mob lands the next hit.
		return victim.getLastHurtByPlayer() == attacker || (victim.getLastHurtByMob() == attacker
				&& victim.tickCount - victim.getLastHurtByMobTimestamp() < COMBAT_MEMORY_TICKS);
	}

	private static void bless(ServerPlayer caster, ServerPlayer player, int duration, ServerLevel level) {
		// Cleanse ailments without deleting beneficial effects owned by potions,
		// beacons, other mods, or an active POWERS toggle.
		for (MobEffectInstance effect : java.util.List.copyOf(player.getActiveEffects())) {
			if (PurificationModeRules.removesEffect(PurificationModeRules.Mode.CLEANSE,
					effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL,
					effect.getEffect().equals(PowersEffects.AMETHYST_POISONING),
					effect.getEffect().equals(PowersEffects.EXHAUSTION))) {
				player.removeEffect(effect.getEffect());
			}
		}
		float before = player.getHealth();
		player.heal(player.getMaxHealth());
		com.powers.progression.BossContributionManager.recordSupport(
				caster, player, player.getHealth() - before);
		player.addEffect(PowerStatusEffects.hidden(MobEffects.REGENERATION, duration, 4, true, true));
		player.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION, duration, 3, true, true));
		player.addEffect(PowerStatusEffects.hidden(MobEffects.SATURATION, duration, 0, true, true));
		PowerFx.coloredBurst(level, player.position().add(0, 1, 0), 0x00C853, 12, 0.6);
	}
}
