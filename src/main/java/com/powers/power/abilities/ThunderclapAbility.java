package com.powers.power.abilities;

import com.powers.PowerStatusEffects;
import com.powers.PowersMod;
import com.powers.entity.CombatCombinations;
import com.powers.fx.ThunderclapFx;
import com.powers.fx.VisualScarRules;
import com.powers.fx.VisualScarService;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.state.EntityFreezeController;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A directional blast that loses pressure with distance and cannot reach through cover. */
public final class ThunderclapAbility extends Ability {
	private static final double BASE_RANGE = 32.0;

	public ThunderclapAbility() {
		super(PowersMod.id("thunderclap"), Component.translatable("ability.powers.thunderclap"),
				240, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = player.level();
		Vec3 origin = player.getEyePosition();
		Vec3 look = player.getLookAngle().normalize();
		double range = Math.min(64, scaledRange(player, BASE_RANGE));
		AABB bounds = AABB.ofSize(origin, range * 2, range * 2, range * 2);
		float damage = scaledPotency(player, 50F);
		int duration = scaledDuration(player, 80);
		double force = Math.min(3.45, 2.2 * scaling(player).potencyMultiplier());
		for (var target : BoundedEntityCandidates.living(level, bounds, 160,
				e -> e != player && e.isAlive() && !e.isSpectator() && !player.isAlliedTo(e))) {
			Vec3 center = target.getBoundingBox().getCenter();
			Vec3 offset = center.subtract(origin);
			double pressure = ThunderclapRules.pressure(offset, look, range);
			if (pressure == 0 || !exposed(player, origin, center)
					|| AmethystDampening.isDampened(target) || !PowerProtection.mayHarm(player, target)
					|| SpellFieldManager.isSanctuaryProtected(level, target)) continue;
			boolean warded = CombatCombinations.wardIntegrity(level, target) > 0;
			boolean brittle = !warded && CombatCombinations.chilled(target);
			boolean hurt = target.hurtServer(level, PowerDamage.source(player),
					(float) (damage * pressure * (brittle ? 1.25 : 1)));
			if (warded) continue;
			if (hurt && brittle) CombatCombinations.breakFrost(level, target);
			if (!target.isAlive() || BodyProxyManager.isProxy(target)) continue;
			var control = ControlResistance.evaluate(player, target, "thunderclap");
			int controlTicks = ControlResistance.adjustDuration((int) Math.ceil(duration * pressure), control);
			if (hurt && controlTicks > 0) {
				target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, controlTicks, 3, false, true));
				target.addEffect(PowerStatusEffects.hidden(MobEffects.WEAKNESS, controlTicks, 2, false, true));
				com.powers.progression.BossContributionManager.recordControl(player, target, controlTicks);
			}
			if (controlTicks <= 0 || EntityFreezeController.isFrozen(target)
					|| SpellFieldManager.blocksForcedMovement(level, target, player.getUUID())
					|| !PowerProtection.mayForceMove(player, target)) continue;
			Vec3 direction = offset.normalize().add(look.scale(.35)).normalize();
			Vec3 impulse = direction.scale(force).add(0, .42, 0).scale(pressure);
			impulse = ControlResistance.adjustImpulse(impulse, control);
			if (!PowerProtection.maySteer(player, target, target.position().add(impulse))) continue;
			target.setDeltaMovement(impulse);
			target.syncVelocity = true;
		}
		for (var shot : BoundedEntityCandidates.ofClass(level, Projectile.class, bounds, 96,
				p -> p.isAlive() && p.getDeltaMovement().lengthSqr() > .0001 && !TelekinesisAbility.suspended(p))) {
			Vec3 offset = shot.position().subtract(origin);
			double pressure = ThunderclapRules.pressure(offset, look, range);
			if (pressure <= 0 || !TelekinesisAbility.canRedirect(player, shot)
					|| !exposed(player, origin, shot.position())) continue;
			Vec3 impulse = offset.normalize().add(look.scale(.5)).normalize().scale(3.8 * pressure);
			shot.setDeltaMovement(impulse);
			shot.syncVelocity = true;
		}

		Vec3 end = level.clip(new ClipContext(origin, origin.add(look.scale(range)), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, player)).getLocation();
		double distance = origin.distanceTo(end);
		Vec3 release = origin.add(look.scale(Math.min(1.5, distance * .75)));
		var echo = ThunderclapEnvironment.probe(level, release, look);
		BlockPos support = BlockPos.containing(release).below(2);
		VisualScarService.request(level, player, support, Direction.UP, VisualScarRules.Impact.THUNDERCLAP,
				level.getServer().getTickCount());
		if (Math.abs(look.y) < .65 && distance >= 2) {
			CombatTerrainImpact.thunderclap(level, player, origin, look, distance,
					CombatTerrainImpact.tier(player, CastScalingContext.currentSource(), "thunderclap"));
		}
		ThunderclapFx.release(level, release, look, distance, echo.echo(), echo.point());
		return true;
	}

	private static boolean exposed(ServerPlayer caster, Vec3 from, Vec3 to) {
		return caster.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster))
				.getType() == HitResult.Type.MISS
				&& SpellFieldManager.firstHarmfulRayIntercept(caster.level(), caster.getUUID(), from, to).isEmpty();
	}
}
