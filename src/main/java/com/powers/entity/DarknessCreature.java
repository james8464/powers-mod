package com.powers.entity;

import com.powers.fx.PowerFx;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.SkillSystem;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.realm.ArchivistLifecycle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Black player-shaped guardian that attacks every living being outside darkness. */
public final class DarknessCreature extends AbstractPlayerLikeMob {
	private long rootedUntil;

	public DarknessCreature(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		addTag(SkillSystem.DARKNESS_TAG);
	}

	/** One short opening per creature, even if several Green bearers cast together. */
	public boolean rootByBloom(int ticks) {
		if (!(level() instanceof ServerLevel server) || ticks <= 0 || guardianOwner() != null
				|| rootedUntil != 0 && server.getGameTime() < rootedUntil + 80) return false;
		rootedUntil = server.getGameTime() + ticks;
		interruptVolley();
		getNavigation().stop();
		setDeltaMovement(0, getDeltaMovement().y, 0);
		return true;
	}

	boolean heldByBloom() {
		return rootedUntil > 0 && level().getGameTime() < rootedUntil && guardianOwner() == null
				&& VesselPossessionAbility.controllerId(getUUID()) == null;
	}

	@Override
	protected boolean usesSharedRangedCombat() {
		return !heldByBloom();
	}

	@Override
	public void travel(Vec3 input) {
		if (!heldByBloom()) {
			super.travel(input);
			return;
		}
		// Stop pursuit, not buoyancy, gravity, knockback, melee or the summon clock.
		getNavigation().stop();
		super.travel(new Vec3(0, input.y, 0));
		if (tickCount % 14 == 0 && level() instanceof ServerLevel server)
			PowerFx.burst(server, position().add(0, .28, 0), ParticleTypes.HAPPY_VILLAGER, 3, .26, .01);
	}

	@Override
	protected void registerTargetGoals() {
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new GuardianPerceptionTargetGoal(this));
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return super.canAttack(target) && !com.powers.realm.MiddleworldOutpostManager.protects(level())
				&& !ArchivistLifecycle.isArchivist(target)
				&& (target instanceof FirstVessel || GuardianFactionRules.mayTarget(
				ArtifactAlignment.DARKNESS, guardianOwner(), target.getUUID(),
				target.entityTags().contains(SkillSystem.DARKNESS_TAG)));
	}
}
