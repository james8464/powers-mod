package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.power.state.EntityFreezeController;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;

/** Shared intake policy for effects that move, consume or claim a projectile. */
public final class ProjectileControl {
	private static final TagKey<EntityType<?>> IMMUNE =
			TagKey.create(Registries.ENTITY_TYPE, PowersMod.id("projectile_control_immune"));

	private ProjectileControl() {}

	/** An existing grip or time bubble may recheck its own shots. */
	public static boolean eligible(Projectile shot) {
		return shot.isAlive() && !shot.isRemoved() && !shot.isPassenger() && !shot.isVehicle()
				&& !shot.typeHolder().is(IMMUNE)
				&& (!(shot instanceof LargeFireball ball) || FireballAbility.wardDamage(ball) > 0);
	}

	/** Changing the shooter must not turn a mob's arrow into free ammunition. */
	public static void transferOwner(Projectile shot, Entity owner) {
		if (shot instanceof AbstractArrow arrow) {
			var pickup = arrow.pickup;
			arrow.setOwner(owner);
			arrow.pickup = pickup;
		} else {
			shot.setOwner(owner);
		}
	}

	/** A competing effect must leave suspended shots with their current controller. */
	public static boolean available(Projectile shot) {
		return eligible(shot) && !TelekinesisAbility.suspended(shot) && !EntityFreezeController.isFrozen(shot);
	}
}
