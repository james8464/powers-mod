package com.powers.power.abilities;

import com.powers.power.PowerTargeting;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.state.MagicShieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.fx.PowerFx;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import com.powers.power.Ability;
import com.powers.thermal.ThermalInfluence;
import com.powers.thermal.ThermalWorldService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Grow a crop, or spend one crouched healing pulse on nearby players and the caster's pets. */
public class PlantHealingAbility extends Ability {
	public PlantHealingAbility() {
		super(PowersMod.id("plant_healing_acceleration"),
				Component.translatable("ability.powers.plant_healing_acceleration"), 0, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = (ServerLevel) player.level();
		if (player.isShiftKeyDown()) return healNearby(level, player);
		HitResult hit = PowerTargeting.blockRay(player, scaledRange(player, 12.0));
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return false;
		// bonemeal the plant that was actually hit, not the empty block beyond it
		var pos = blockHit.getBlockPos();
		var plan = ThermalWorldService.plan(level, pos, ThermalInfluence.GROWTH);
		// Treat non-bonemealable plants as refusal so an inert cast is not charged.
		if (plan.isEmpty() || !ThermalWorldService.authorized(player, level, plan.get())
				|| !ThermalWorldService.commit(level, plan.get())) return false;
		if (scaledPotency(player, 1.0f) >= 1.25f) {
			ThermalWorldService.plan(level, pos, ThermalInfluence.GROWTH)
					.filter(second -> ThermalWorldService.authorized(player, level, second))
					.ifPresent(second -> ThermalWorldService.commit(level, second));
		}
		Vec3 center = Vec3.atCenterOf(pos);
		PowerFx.ring(level, center, 1.2, 0x66FF66, 16, 0);
		PowerFx.burst(level, center,
				PowerFx.dust(0x66FF66, 1.0F), 16, 0.5, 0.0);
		PowerFx.sound(level, center,
				net.minecraft.sounds.SoundEvents.BONE_MEAL_USE, 0.8f, 1.3f);
		PowerFx.spiral(level, center, 0.7, 1.8, 0x9AF59A, 14, player.tickCount * 0.1);
		return true;
	}

	private boolean healNearby(ServerLevel level, ServerPlayer caster) {
		float amount = scaledPotency(caster, 12.0F);
		boolean healed = healOne(level, caster, caster, amount);
		for (ServerPlayer target : BoundedEntityCandidates.ofClass(
				level, ServerPlayer.class, caster.getBoundingBox().inflate(2.0), 16,
				candidate -> candidate != caster && candidate.isAlive()
						&& !candidate.isSpectator())) {
			healed |= healOne(level, caster, target, amount);
		}
		// Keep pets out of the player budget, even when an entire kennel is present.
		for (Mob pet : BoundedEntityCandidates.ofClass(level, Mob.class,
				caster.getBoundingBox().inflate(2.0), 8, mob -> mob instanceof OwnableEntity companion
						&& companion.getOwner() == caster && mob.isAlive() && !mob.isSpectator()
						&& mob.getHealth() < mob.getMaxHealth() && PlantHealingRules.withinAura(mob.distanceToSqr(caster)))) {
			if (!caster.hasLineOfSight(pet) || AmethystDampening.blocksPowerImpact(pet)) continue;
			float before = pet.getHealth();
			pet.heal(amount);
			if (pet.getHealth() <= before) continue;
			healed = true;
			PowerFx.burst(level, pet.getEyePosition(), net.minecraft.core.particles.ParticleTypes.HEART, 2, .2, .01);
		}
		if (!healed) return false;
		PowerFx.ring(level, caster.position().add(0.0, 0.1, 0.0),
				2.0, 0x72F58A, 24, caster.tickCount * 0.08);
		PowerFx.sound(level, caster.position(),
				net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.35F);
		return true;
	}

	private static boolean healOne(ServerLevel level, ServerPlayer caster,
			ServerPlayer target, float amount) {
		if (target.level() != level || !target.isAlive() || target.isSpectator()
				|| !PlantHealingRules.withinAura(target.distanceToSqr(caster))
				|| AmethystDampening.blocksPowerImpact(target)
				|| target != caster && !caster.hasLineOfSight(target)) return false;
		float before = target.getHealth();
		float missing = Math.max(0, target.getMaxHealth() - before);
		if (missing > 0) target.heal(amount);
		float recovered = Math.max(0, target.getHealth() - before);
		// Only genuine surplus mends Light. A cancelled heal cannot become a free repair.
		float repair = MagicShieldManager.global().mend(target.getUUID(), level.getServer().getTickCount(),
				false, Math.max(0, amount - missing));
		if (recovered <= 0 && repair <= 0) return false;
		if (recovered > 0) com.powers.progression.BossContributionManager.recordSupport(caster, target, recovered);
		if (repair > 0) {
			PowerFx.burst(level, target.position().add(0, 1, 0), PowerFx.dust(0xFFD96C, 1.1F), 7, .56, .02);
			if (recovered <= 0) return true;
		}
		PowerFx.burst(level, target.position().add(0.0, 1.0, 0.0),
				PowerFx.dust(0x72F58A, 0.9F), 8, 0.35, 0.01);
		return true;
	}
}
