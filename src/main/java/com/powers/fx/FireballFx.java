package com.powers.fx;

import com.powers.PowersParticles;
import com.powers.PowersSounds;
import com.powers.power.abilities.FireballRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Ancient flame choreography dedicated to the chargeable Cinderheart. */
public final class FireballFx {
	private static final int EMBER = 0xFF5A24;
	private static final int GOLD = 0xFFD166;
	private static final int WHITE = 0xFFF4D6;
	private static final int COAL = 0x4A1710;
	private static final int STEAM = 0xD7F8FF;

	private FireballFx() {
	}

	public static void open(ServerLevel level, Vec3 point, int tier,
			boolean empoweredImpact, boolean ancientMastery) {
		PowerFx.sound(level, point, SoundEvents.FIRECHARGE_USE, 0.58F, 1.0F);
	}

	public static void charge(ServerLevel level, Vec3 point, int tier,
			boolean empoweredImpact, boolean ancientMastery) {
		PowerFx.sound(level, point, SoundEvents.FIRECHARGE_USE, 0.46F, 1.0F + tier * 0.12F);
	}

	public static void chargeDenied(ServerLevel level, Vec3 point, int tier,
			boolean launched) {
		PowerFx.sound(level, point, SoundEvents.BEACON_DEACTIVATE, 0.38F, 1.25F);
	}

	public static void launch(ServerLevel level, Vec3 point, Vec3 velocity, int tier,
			boolean ancientMastery) {
		PowerFx.sound(level, point, SoundEvents.FIRECHARGE_USE, 0.68F, 0.80F);
	}

	/** Shows control passing to a permitted reflector without hiding projectile ownership. */
	public static void reflected(ServerLevel level, Vec3 point, Vec3 velocity,
			int reflection, int limit) {
		Vec3 direction = velocity.lengthSqr() > 1.0E-8 ? velocity.normalize() : Vec3.ZERO;
		PowerFx.rune(level, point, 0.88 + reflection * 0.12, WHITE,
				18 + reflection * 4, reflection * Math.PI / 3.0);
		PowerFx.ring(level, point.add(0.0, 0.10, 0.0), 0.58 + reflection * 0.08,
				GOLD, 14 + reflection * 3, -reflection);
		PowerFx.beam(level, point.subtract(direction.scale(0.9)),
				point.add(direction.scale(1.2)), PowersParticles.FRACTURE, 12);
		PowerFx.clarityBurst(level, point, ParticleTypes.ELECTRIC_SPARK,
				12 + reflection * 3, 0.42, 0.13);
		PowerFx.sound(level, point, PowersSounds.INTERACTION_CLASH, 0.75F,
				1.48F - Math.min(0.42F, reflection * 0.11F));
		if (reflection >= limit) PowerFx.sound(level, point, PowersSounds.RUNE_HUM, 0.5F, 0.62F);
	}

	/** Seals an attempted reflection after its finite volley budget is exhausted. */
	public static void reflectionDenied(ServerLevel level, Vec3 point, int reflections) {
		PowerFx.rune(level, point, 0.94, COAL, 20, reflections * Math.PI / 4.0);
		PowerFx.ring(level, point.add(0.0, 0.12, 0.0), 0.62, EMBER,
				16, -level.getGameTime() * 0.2);
		PowerFx.clarityBurst(level, point, PowersParticles.FRACTURE, 18, 0.48, 0.10);
		PowerFx.sound(level, point, SoundEvents.BEACON_DEACTIVATE, 0.72F, 0.62F);
	}

	/** Gives every non-detonating impact terminal a distinct counter-seal. */
	public static void terminal(ServerLevel level, Vec3 point,
			FireballRules.ImpactDecision decision, int tier) {
		if (decision == null || decision == FireballRules.ImpactDecision.DETONATE
				|| decision == FireballRules.ImpactDecision.WATER
				|| decision == FireballRules.ImpactDecision.FROST) return;
		int primary = switch (decision) {
			case UNOWNED -> 0x8A8F96;
			case SAFE_ZONE -> 0x58C7FF;
			case AMETHYST -> 0xB36BFF;
			case SANCTUARY -> 0x8CFF98;
			case KINETIC_WARD, FORCEFIELD -> 0x40C4FF;
			case DETONATE, WATER, FROST -> EMBER;
		};
		PowerFx.rune(level, point, 0.88 + tier * 0.12, primary,
				18 + tier * 3, level.getGameTime() * 0.15);
		PowerFx.ring(level, point.add(0.0, 0.12, 0.0), 0.58 + tier * 0.08,
				WHITE, 14 + tier * 2, -level.getGameTime() * 0.22);
		PowerFx.clarityBurst(level, point,
				decision == FireballRules.ImpactDecision.AMETHYST
						? ParticleTypes.ELECTRIC_SPARK : PowersParticles.FRACTURE,
				14 + tier * 2, 0.46, 0.09);
		PowerFx.sound(level, point, switch (decision) {
			case AMETHYST -> PowersSounds.AMETHYST_FRACTURE;
			case SANCTUARY, KINETIC_WARD, FORCEFIELD, SAFE_ZONE -> PowersSounds.WARD_IMPACT;
			case UNOWNED -> SoundEvents.BEACON_DEACTIVATE;
			case DETONATE, WATER, FROST -> PowersSounds.INTERACTION_CLASH;
		}, 0.72F, decision == FireballRules.ImpactDecision.UNOWNED ? 0.65F : 0.92F);
	}

	/** Transforms opposed water or frost into a no-ignition pressure cloud. */
	public static void steam(ServerLevel level, Vec3 point, double radius,
			boolean frost, int tier) {
		PowerFx.rune(level, point, Math.min(4.8, radius), frost ? 0x82E9FF : STEAM,
				28 + tier * 4, level.getGameTime() * 0.16);
		PowerFx.ring(level, point.add(0.0, 0.12, 0.0), Math.min(3.8, radius * 0.72),
				WHITE, 22 + tier * 3, -level.getGameTime() * 0.22);
		PowerFx.clarityBurst(level, point.add(0.0, 0.5, 0.0), com.powers.PowersParticles.RIBBON,
				28 + tier * 8, Math.min(2.2, radius * 0.48), 0.16);
		PowerFx.clarityBurst(level, point.add(0.0, 0.5, 0.0), ParticleTypes.GUST,
				8 + tier * 2, Math.min(1.5, radius * 0.32), 0.13);
		PowerFx.sound(level, point, SoundEvents.FIRE_EXTINGUISH, 1.15F, frost ? 0.72F : 0.88F);
		PowerFx.sound(level, point, PowersSounds.INTERACTION_CLASH, 0.82F, 1.28F);
	}

	public static void impact(ServerLevel level, Vec3 point, double radius, int tier,
			int affectedTargets, boolean empoweredImpact, boolean ancientMastery) {
		// Only a fully charged hit gets a secondary silhouette.
		if (tier >= 3) {
			PowerFx.ring(level, point, Math.min(4.0, radius), EMBER, 16, 0.0);
		}
		PowerFx.burst(level, point, ParticleTypes.EXPLOSION, 1, 0.0, 0.0);
		PowerFx.sound(level, point, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.16F);
	}

	/** Collapses an invalid, interrupted, or expired heart without an impact. */
	public static void extinguish(ServerLevel level, Vec3 point, int tier,
			boolean expired, boolean amethyst, boolean frozen) {
		if (!amethyst && !frozen) {
			PowerFx.burst(level, point, ParticleTypes.SMOKE, 2, 0.14, 0.02);
			PowerFx.sound(level, point, SoundEvents.FIRE_EXTINGUISH, 0.4F, 0.9F);
			return;
		}
		int color = amethyst ? 0xB36BFF : 0xE8FFFF;
		PowerFx.rune(level, point, 0.72 + tier * 0.12, color,
				16 + tier * 3, Math.PI);
		PowerFx.clarityBurst(level, point, amethyst ? ParticleTypes.ELECTRIC_SPARK
				: expired ? ParticleTypes.SMOKE : PowersParticles.FRACTURE,
				12 + tier * 3, 0.42, 0.065);
		PowerFx.sound(level, point, amethyst ? PowersSounds.AMETHYST_FRACTURE
				: frozen ? PowersSounds.TIME_SUSPEND : SoundEvents.FIRE_EXTINGUISH,
				0.68F, expired ? 0.72F : 0.92F);
	}

	public static void blocked(ServerLevel level, Vec3 point) {
		PowerFx.sound(level, point, SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.2F);
	}
}
