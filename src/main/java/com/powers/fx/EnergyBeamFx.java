package com.powers.fx;

import com.powers.PowersParticles;
import com.powers.PowersSounds;
import com.powers.power.abilities.EnergyBeamRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Ancient solar choreography dedicated to the channeled Sunfire Energy Beam. */
public final class EnergyBeamFx {
	private static final int SUN_GOLD = 0xFFD166;
	private static final int SUN_WHITE = 0xFFF4D6;
	private static final int EMBER = 0xFF6B1A;

	private EnergyBeamFx() {
	}

	/** Only the eyes brighten during focus, leaving the crosshair clear. */
	public static void focus(ServerLevel level, ServerPlayer owner, int age, boolean mending) {
		Vec3 eye = owner.getEyePosition();
		ServerFxTransport.heatVision(level, owner, eye.add(owner.getLookAngle()), age, mending);
		if (age == 0) {
			PowerFx.sound(level, eye, PowersSounds.RUNE_HUM, 0.58F, 1.36F);
			PowerFx.sound(level, eye, SoundEvents.BEACON_POWER_SELECT, 0.44F, 1.72F);
		}
	}

	/** Both eyes share one terminal and one budgeted update per tick. */
	public static void ray(ServerLevel level, ServerPlayer owner, Vec3 to, int age, boolean mending) {
		ServerFxTransport.heatVision(level, owner, to, age, mending);
		if (age == EnergyBeamRules.FOCUS_TICKS) {
			PowerFx.sound(level, owner.getEyePosition(),
					mending ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BLAZE_SHOOT.value(), 0.72F, 1.55F);
		} else if (EnergyBeamRules.damageBeat(0, age)) {
			PowerFx.sound(level, owner.getEyePosition(), PowersSounds.RUNE_HUM, 0.34F, 1.63F);
		}
	}

	/** The heat stays at the actual point of contact. */
	public static void impact(ServerLevel level, Vec3 point, int streak) {
		int tier = Math.clamp(streak, 1, 3);
		PowerFx.burst(level, point, ParticleTypes.SMOKE, 2 + tier, 0.09, 0.032);
		PowerFx.burst(level, point, CastPalette.corrupted() ? PowersParticles.ECLIPSE : ParticleTypes.FLAME,
				3 + tier * 2, 0.08, 0.052 + tier * 0.013);
		PowerFx.coloredBurst(level, point, tier == 3 ? SUN_WHITE : EMBER, 2 + tier, 0.11);
		PowerFx.sound(level, point, SoundEvents.FIRE_EXTINGUISH, 0.32F, 1.17F + tier * 0.14F);
	}

	/** Transforms a water-grounded damage beat into a readable steam pressure bloom. */
	public static void steam(ServerLevel level, Vec3 point) {
		PowerFx.burst(level, point, ParticleTypes.POOF, 6, 0.34, 0.055);
		PowerFx.burst(level, point, ParticleTypes.SPLASH, 10, 0.42, 0.17);
		PowerFx.sound(level, point, SoundEvents.FIRE_EXTINGUISH, 1.2F, 0.72F);
		PowerFx.sound(level, point, PowersSounds.INTERACTION_CLASH, 0.8F, 1.32F);
	}

	/** Shows one Ancient Mastery fork without implying recursive chaining. */
	public static void split(ServerLevel level, Vec3 from, Vec3 to, int index) {
		PowerFx.beam(level, from, to, index == 0 ? PowersParticles.SPARK : PowersParticles.RIBBON,
				10);
		PowerFx.beam(level, from, to, PowerFx.dust(index == 0 ? 0xFFF4D6 : 0xFFB347, 1.0F), 7);
		PowerFx.ring(level, to, 0.5, index == 0 ? SUN_WHITE : SUN_GOLD,
				12, level.getGameTime() * 0.15);
		PowerFx.burst(level, to, ParticleTypes.FLAME, 8, 0.3, 0.08);
		PowerFx.sound(level, to, SoundEvents.FIRECHARGE_USE, 0.42F, 1.55F + index * 0.14F);
	}

	/** Erupts the single Empowered Impact flare as a bounded solar corona. */
	public static void flare(ServerLevel level, Vec3 point) {
		PowerFx.rune(level, point.add(0.0, 0.06, 0.0), 2.6, SUN_GOLD,
				38, level.getGameTime() * 0.12);
		PowerFx.ring(level, point.add(0.0, 0.7, 0.0), 2.0, SUN_WHITE,
				32, -level.getGameTime() * 0.16);
		PowerFx.burst(level, point, ParticleTypes.FLAME, 26, 1.3, 0.18);
		PowerFx.burst(level, point, PowersParticles.FRACTURE, 12, 1.15, 0.13);
		PowerFx.sound(level, point, SoundEvents.GENERIC_EXPLODE.value(), 1.35F, 1.26F);
		PowerFx.sound(level, point, PowersSounds.LIGHT_CHORUS, 1.1F, 1.48F);
	}

	/** Gives each terminal counter a distinct ancient-material response. */
	public static void countered(ServerLevel level, Vec3 point,
			EnergyBeamRules.Counterplay counterplay) {
		if (counterplay == null) return;
		int primary = switch (counterplay) {
			case SURFACE -> 0xD96B2B;
			case WATER -> 0xBDEFFF;
			case AMETHYST -> 0xB36BFF;
			case PURE_LIGHT -> 0xFFF4D6;
			case DARKNESS -> CastPalette.DARK;
			case KINETIC_WARD -> 0x70D6FF;
			case SANCTUARY -> 0x8CFF98;
			case FORCEFIELD -> 0x40C4FF;
			case SAFE_ZONE -> 0x58C7FF;
			case RESISTED -> 0xB9A98A;
		};
		int secondary = switch (counterplay) {
			case SURFACE -> EMBER;
			case WATER, KINETIC_WARD, FORCEFIELD, SAFE_ZONE -> SUN_WHITE;
			case AMETHYST -> 0x5E2A84;
			case PURE_LIGHT -> SUN_GOLD;
			case DARKNESS -> CastPalette.INK;
			case SANCTUARY -> 0xFFE8A3;
			case RESISTED -> 0x665C4B;
		};
		PowerFx.ring(level, point, 0.92, primary, 18, level.getGameTime() * 0.14);
		PowerFx.ring(level, point.add(0.0, 0.10, 0.0), 0.58, secondary,
				14, -level.getGameTime() * 0.19);
		PowerFx.burst(level, point,
				counterplay == EnergyBeamRules.Counterplay.AMETHYST
						? ParticleTypes.ELECTRIC_SPARK : PowersParticles.FRACTURE,
				14, 0.52, 0.09);
		if (counterplay == EnergyBeamRules.Counterplay.DARKNESS) {
			PowerFx.burst(level, point, com.powers.PowersParticles.ECLIPSE, 18, 0.58, 0.08);
		}
		PowerFx.sound(level, point, switch (counterplay) {
			case AMETHYST -> PowersSounds.AMETHYST_FRACTURE;
			case PURE_LIGHT -> PowersSounds.LIGHT_CHORUS;
			case DARKNESS -> PowersSounds.DARK_WHISPER;
			case SURFACE -> SoundEvents.FIRECHARGE_USE;
			case WATER -> SoundEvents.FIRE_EXTINGUISH;
			case KINETIC_WARD, SANCTUARY, FORCEFIELD, SAFE_ZONE -> PowersSounds.WARD_IMPACT;
			case RESISTED -> SoundEvents.BEACON_DEACTIVATE;
		}, 0.82F, counterplay == EnergyBeamRules.Counterplay.DARKNESS ? 0.62F : 1.08F);
	}

	/** Leave the camera clear while the eye light fades. */
	public static void interrupted(ServerLevel level, Vec3 point, boolean amethyst) {
		PowerFx.sound(level, point,
				amethyst ? PowersSounds.AMETHYST_FRACTURE : SoundEvents.BEACON_DEACTIVATE,
				0.66F, amethyst ? 0.92F : 0.72F);
	}

	public static void complete(ServerLevel level, Vec3 point, boolean ancientMastery) {
		PowerFx.sound(level, point, SoundEvents.BEACON_DEACTIVATE, 0.42F, ancientMastery ? 1.24F : 1.52F);
	}
}
