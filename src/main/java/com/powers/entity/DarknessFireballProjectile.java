package com.powers.entity;

import com.powers.realm.ArchivistLifecycle;

import com.powers.fx.CastPalette;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.fx.PowerFx;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Unsaved, terrain-safe fireball used by player-shaped darkness combatants. */
public final class DarknessFireballProjectile extends LargeFireball {
	private static final double RADIUS = 5.0;
	private final boolean radiant;
	private final java.util.UUID directedTarget;
	private final java.util.UUID originalCaster;

	public DarknessFireballProjectile(ServerLevel level, LivingEntity owner, Vec3 direction) {
		this(level, owner, direction, false);
	}

	DarknessFireballProjectile(ServerLevel level, LivingEntity owner, Vec3 direction, boolean radiant) {
		this(level, owner, direction, radiant, null);
	}

	/** Capture only the exact authorized target, so a delayed explosion cannot inherit a later order. */
	public DarknessFireballProjectile(ServerLevel level, ShadowCompanionEntity owner, Vec3 direction,
			java.util.UUID directedTarget) {
		this(level, owner, direction, false, directedTarget);
	}

	private DarknessFireballProjectile(ServerLevel level, LivingEntity owner, Vec3 direction,
			boolean radiant, java.util.UUID directedTarget) {
		super(level, owner, direction, 0);
		this.radiant = radiant;
		this.directedTarget = directedTarget;
		this.originalCaster = owner.getUUID();
		PowerEntityState.markEphemeral(this);
	}

	/** The projectile keeps its original faction when its controller changes. */
	public boolean radiant() {
		return radiant;
	}

	/** Ward sweeps and blast victims share exactly the same faction override. */
	public boolean permitsVictim(LivingEntity victim) {
		if (getOwner() instanceof ShadowCompanionEntity shadow) {
			if (shadow.ownerId() == null || !(level() instanceof ServerLevel level)) return false;
			var owner = level.getServer().getPlayerList().getPlayer(shadow.ownerId());
			if (owner == null || !ShadowCombatController.orderable(owner, shadow, victim)
					|| !PowerProtection.mayHarm(owner, victim)) return false;
			if (shadow.getUUID().equals(originalCaster) && victim.getUUID().equals(directedTarget)) return true;
		}
		if (getOwner() instanceof AbstractPlayerLikeMob && ArchivistLifecycle.isArchivist(victim)) return false;
		return radiant == victim.entityTags().contains(SkillSystem.DARKNESS_TAG);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		// The bounded detonation below owns all damage; suppress vanilla's extra six points.
	}

	@Override
	protected void onHit(HitResult hit) {
		if (!(level() instanceof ServerLevel level) || !(getOwner() instanceof LivingEntity owner)) {
			discard();
			return;
		}
		ShadowCompanionEntity shadow = owner instanceof ShadowCompanionEntity body ? body : null;
		var master = shadow == null || shadow.ownerId() == null ? null
				: level.getServer().getPlayerList().getPlayer(shadow.ownerId());
		if (shadow != null && (master == null || master.level() != level)) {
			discard();
			return;
		}
		Vec3 center = hit.getLocation();
		AABB bounds = AABB.ofSize(center, RADIUS * 2.0, RADIUS * 2.0, RADIUS * 2.0);
		for (LivingEntity target : BoundedEntityCandidates.living(level, bounds, 48,
				candidate -> candidate != owner && candidate.isAlive()
						&& !owner.isAlliedTo(candidate)
						&& permitsVictim(candidate)
						&& candidate.distanceToSqr(center) <= RADIUS * RADIUS
						&& !AmethystDampening.isDampened(candidate)
						&& !PowerProtection.isSafeZone(level, candidate.position())
						&& !SpellFieldManager.isSanctuaryProtected(level, candidate),
				Comparator.comparingDouble(candidate -> candidate.distanceToSqr(center)))) {
			double falloff = 1.0 - Math.sqrt(target.distanceToSqr(center)) / RADIUS;
			if (target.hurtServer(level, PowerDamage.projectileSource(owner, this),
					(float) (18.0 + 22.0 * Math.max(0.0, falloff)))) {
				if (radiant) target.setRemainingFireTicks(0);
				else target.igniteForSeconds(8.0F);
			}
		}
		PowerFx.burst(level, center, radiant ? com.powers.PowersParticles.GLYPH
				: com.powers.PowersParticles.ECLIPSE, 28, 1.5, 0.12);
		PowerFx.rune(level, center, RADIUS, radiant ? 0xFFE89B : CastPalette.DARK,
				28, level.getGameTime() * 0.08);
		PowerFx.sound(level, center, SoundEvents.GENERIC_EXPLODE.value(), 1.5F,
				radiant ? 1.4F : 0.55F);
		discard();
	}
}
