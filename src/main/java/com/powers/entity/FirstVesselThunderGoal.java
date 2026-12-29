package com.powers.entity;

import com.powers.boss.FirstVesselRules;
import com.powers.protection.PowerProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** One short investigation per boss. Keep the real combat target and never path up a distant tower. */
final class FirstVesselThunderGoal extends Goal {
	private final FirstVessel boss;
	private Vec3 focus;
	private int until;
	private int readyAt;

	FirstVesselThunderGoal(FirstVessel boss) {
		this.boss = boss;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	boolean listen(ServerLevel level, Vec3 impact) {
		if (boss.level() != level || boss.isNoAi() || boss.tickCount < readyAt || threatened()
				|| !FirstVesselRules.hearsThunder(boss.distanceToSqr(impact))
				|| !CombatFlankGoal.loaded(level, boss.position(), impact)) return false;
		focus = impact;
		until = boss.tickCount + FirstVesselRules.INVESTIGATION_TICKS;
		readyAt = boss.tickCount + FirstVesselRules.THUNDER_COOLDOWN;
		FirstVesselDialogue.announce(boss, level, "boss.powers.first_vessel.diverted");
		return true;
	}

	private boolean threatened() {
		var target = boss.getTarget();
		return target != null && target.isAlive() && boss.distanceToSqr(target) <= 5 * 5;
	}

	void cancel() { focus = null; }

	@Override public boolean canUse() {
		if (focus != null && (boss.tickCount >= until || threatened() || boss.isNoAi() || !boss.isAlive())) cancel();
		return focus != null;
	}

	@Override public boolean canContinueToUse() { return canUse(); }

	@Override public void start() {
		boss.getNavigation().stop();
		Vec3 direction = focus.subtract(boss.position()).multiply(1, 0, 1);
		if (direction.lengthSqr() < 4 || !(boss.level() instanceof ServerLevel level)) return;
		Vec3 step = boss.position().add(direction.normalize().scale(Math.min(8, direction.length())));
		if (!PowerProtection.isSafeZone(level, step))
			boss.getNavigation().moveTo(step.x, step.y, step.z, 1.05);
	}

	@Override public void tick() {
		if (focus != null) boss.getLookControl().setLookAt(focus.x, focus.y + 1, focus.z, 45, 35);
	}

	@Override public void stop() {
		cancel();
		boss.getNavigation().stop();
	}
}
