package com.powers.power.abilities;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Keep grounded targets on their conductive surface and flying ones inside their hitbox. */
final class SkyStrikeTarget {
	private SkyStrikeTarget() {}

	static Vec3 anchor(LivingEntity target) {
		if (target.onGround() || target.isInWater() || target.onClimbable()
				|| !target.level().noCollision(target, target.getBoundingBox().move(0, -0.05, 0))) {
			return target.position().add(0, 0.02, 0);
		}
		return target.getBoundingBox().getCenter();
	}
}
