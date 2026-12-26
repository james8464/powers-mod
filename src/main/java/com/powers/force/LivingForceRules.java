package com.powers.force;

import com.powers.allegiance.AllegianceMatrix;
import com.powers.allegiance.AllegianceReloadListener;
import java.util.Objects;

/** Pure affinity, opposition, spherical-boundary, and blast-falloff rules. */
public final class LivingForceRules {
	/** Gameplay response of an entity standing inside a living force aura. */
	public enum Affinity {
		NONE,
		WITHER,
		REFILL,
		RADIANCE
	}

	private LivingForceRules() {
	}

	/** Server-owned auras and clash cursors obey the global world clock. */
	public static boolean mayAdvance(boolean globallyStopped) {
		return !globallyStopped;
	}

	/** Darkness feeds its faction; Pure Light restores the uninfected and burns Darkness. */
	public static Affinity affinity(boolean darknessTagged, LivingForceKind force) {
		Objects.requireNonNull(force, "force");
		AllegianceMatrix.Faction actor = darknessTagged
				? AllegianceMatrix.Faction.DARKNESS : AllegianceMatrix.Faction.RADIANT;
		AllegianceMatrix.Faction aura = force == LivingForceKind.DARKNESS
				? AllegianceMatrix.Faction.DARKNESS : AllegianceMatrix.Faction.RADIANT;
		AllegianceMatrix.Relationship relationship = AllegianceReloadListener.snapshot().matrix()
				.resolve(new AllegianceMatrix.Profile(actor, AllegianceMatrix.Role.PLAYER),
						new AllegianceMatrix.Profile(aura, AllegianceMatrix.Role.FORCE), false);
		if (relationship == AllegianceMatrix.Relationship.HOSTILE) return Affinity.WITHER;
		if (relationship != AllegianceMatrix.Relationship.ALLY) return Affinity.NONE;
		return force == LivingForceKind.DARKNESS ? Affinity.REFILL : Affinity.RADIANCE;
	}

	/** Returns whether two living forces mutually annihilate on contact. */
	public static boolean opposes(LivingForceKind first, LivingForceKind second) {
		return Objects.requireNonNull(first, "first") != Objects.requireNonNull(second, "second");
	}

	/** Caps typed living-entity inspection for one catastrophic clash. */
	public static int clashEntityInspectionLimit() {
		return 256;
	}

	/** Integer sphere membership used by the bounded clash cursor. */
	public static boolean insideSphere(int x, int y, int z, int radius) {
		if (radius < 0) return false;
		long radiusSquared = (long) radius * radius;
		return (long) x * x + (long) y * y + (long) z * z <= radiusSquared;
	}

	/** Rejects terrain whose state or ownership makes conversion unsafe. */
	public static boolean mayReplace(boolean air, boolean fluid, boolean blockEntity,
			boolean immune, float destroySpeed) {
		return !air && !fluid && !blockEntity && !immune && destroySpeed >= 0.0F;
	}

	/** A one-in-N chance. Both prefer seams and soil. Sunlight favours Light, shade favours Darkness. */
	static int spreadOdds(LivingForceKind kind, float hardness, boolean exposed, boolean sky) {
		int resistance = hardness <= 1 ? 1 : hardness <= 3 ? 2 : 4;
		if (!exposed) resistance *= 2;
		if (sky == (kind == LivingForceKind.DARKNESS)) resistance *= 2;
		return resistance;
	}

	/** Quadratic blast falloff with a hard zero at and beyond the radius. */
	public static double clashDamage(double distance, double radius, double peakDamage) {
		if (!Double.isFinite(distance) || !Double.isFinite(radius) || !Double.isFinite(peakDamage)
				|| radius <= 0.0 || peakDamage <= 0.0 || distance >= radius) return 0.0;
		double remaining = 1.0 - Math.max(0.0, distance) / radius;
		return peakDamage * remaining * remaining;
	}

	/** Linear outward impulse with the same hard radius boundary as clash damage. */
	public static double clashImpulse(double distance, double radius, double peakImpulse) {
		if (!Double.isFinite(distance) || !Double.isFinite(radius) || !Double.isFinite(peakImpulse)
				|| radius <= 0.0 || peakImpulse <= 0.0 || distance >= radius) return 0.0;
		return peakImpulse * (1.0 - Math.max(0.0, distance) / radius);
	}
}
