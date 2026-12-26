package com.powers.entity;

import com.powers.allegiance.AllegianceMatrix;
import net.minecraft.world.phys.Vec3;
import com.powers.allegiance.AllegianceReloadListener;

/** Pure faction and ranged-cast cadence shared by player-shaped mobs. */
public final class PlayerLikeMobRules {
	public enum Cast { NONE, LIGHTNING, FIREBALL }

	private static final int CAST_INTERVAL = 80;

	private PlayerLikeMobRules() {
	}

	public static boolean mayTarget(boolean hostile, boolean darknessTagged) {
		if (!hostile) return false;
		AllegianceMatrix.Faction target = darknessTagged
				? AllegianceMatrix.Faction.DARKNESS : AllegianceMatrix.Faction.RADIANT;
		return AllegianceReloadListener.snapshot().matrix().resolve(
				new AllegianceMatrix.Profile(AllegianceMatrix.Faction.DARKNESS,
						AllegianceMatrix.Role.SHADOW),
				new AllegianceMatrix.Profile(target, AllegianceMatrix.Role.PLAYER), false)
				== AllegianceMatrix.Relationship.HOSTILE;
	}

	/** Applies the same faction immunity to revenge targeting as proactive targeting. */
	public static boolean mayRetaliate(boolean hostile, boolean darknessTagged) {
		return mayTarget(hostile, darknessTagged);
	}

	/** Keep blasts off the caster at melee distance and wear down intact wards directly. */
	static Cast volley(Cast opener, boolean followUp, boolean shielded, double distanceSquared) {
		if (shielded || distanceSquared < 25) return Cast.LIGHTNING;
		if (!followUp) return opener;
		return opener == Cast.FIREBALL ? Cast.LIGHTNING : Cast.FIREBALL;
	}

	/** Lead strafing targets horizontally. A teleport must not fling a shot across the map. */
	static Vec3 lead(Vec3 difference, Vec3 velocity) {
		double speed = velocity.horizontalDistance();
		if (!Double.isFinite(speed) || speed < .02 || speed > 1.5) return difference.normalize();
		double ticks = Math.min(3 / speed, Math.min(9, difference.length() * .5));
		return difference.add(velocity.x * ticks, 0, velocity.z * ticks).normalize();
	}

	/** Alternates two readable attacks without evaluating a cast every AI tick. */
	public static Cast castAt(int tick) {
		int phase = Math.floorMod(tick, CAST_INTERVAL * 2);
		if (phase == 0) {
			return Cast.LIGHTNING;
		}
		return phase == CAST_INTERVAL ? Cast.FIREBALL : Cast.NONE;
	}
}
