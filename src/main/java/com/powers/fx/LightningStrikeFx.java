package com.powers.fx;

import com.powers.PowersParticles;
import com.powers.PowersSounds;
import com.powers.power.abilities.LightningStrikeRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Cyan-gold storm choreography dedicated to the finite Storm Tribunal. */
public final class LightningStrikeFx {
	private static final int CYAN = 0x70E7FF;
	private static final int GOLD = 0xFFE58A;
	private static final int WHITE = 0xF5FFFF;
	private static final int STORM_BLUE = 0x355DCC;

	private LightningStrikeFx() {
	}

	public static void open(ServerLevel level, Vec3 sky, Vec3 point,
			double radius, boolean tracking, boolean soulEcho,
			boolean ancientMastery) {
		// One warning at the target. The vanilla bolt supplies the strike and thunder.
		PowerFx.clarityBurst(level, point.add(0.0, 0.18, 0.0),
				ParticleTypes.ELECTRIC_SPARK, 4, 0.35, 0.02);
		PowerFx.sound(level, point, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.36F, 1.58F);
	}

	public static void telegraph(ServerLevel level, Vec3 sky, Vec3 point,
			int ticksUntil, LightningStrikeRules.Beat beat) {
		if (ticksUntil != 1) return;
		if (beat == LightningStrikeRules.Beat.CROWN) {
			PowerFx.ring(level, point, 2.4, GOLD, 12, 0.0);
		} else {
			PowerFx.clarityBurst(level, point, ParticleTypes.ELECTRIC_SPARK, 2, 0.12, 0.02);
		}
	}

	public static void impact(ServerLevel level, Vec3 sky, Vec3 point,
			double radius, LightningStrikeRules.Beat beat,
			LightningStrikeRules.Counterplay medium, int affected,
			boolean empoweredImpact) {
		if (medium == LightningStrikeRules.Counterplay.PURE_LIGHT) {
			PowerFx.rune(level, point, radius, WHITE, 24, 0.0);
			PowerFx.sound(level, point, PowersSounds.LIGHT_CHORUS, 0.8F, 1.42F);
		} else if (medium == LightningStrikeRules.Counterplay.WATER) {
			PowerFx.burst(level, point, ParticleTypes.SPLASH, 6, 0.45, 0.10);
		}
		if (beat == LightningStrikeRules.Beat.CROWN) {
			PowerFx.rune(level, point, radius, GOLD, 20, Math.PI / 4.0);
		}
	}

	public static void chain(ServerLevel level, Vec3 from, Vec3 to,
			int link, boolean soulFork, LightningStrikeRules.Conductance medium) {
		PowerFx.beam(level, from, to, soulFork ? PowersParticles.RIBBON
				: ParticleTypes.ELECTRIC_SPARK, soulFork ? 10 : 5);
	}

	/** Gives every environmental or body counter a semantic double seal and sound. */
	public static void terminal(ServerLevel level, Vec3 point,
			LightningStrikeRules.Counterplay counterplay) {
		if (counterplay == null || LightningStrikeRules.impactAllowed(counterplay)) return;
		int color = switch (counterplay) {
			case UNOWNED, UNLOADED, RESISTED, ROOF, OBSTRUCTED -> 0x8A949C;
			case SAFE_ZONE -> 0x58C7FF;
			case AMETHYST -> 0xB36BFF;
			case SANCTUARY -> 0x8CFF98;
			case KINETIC_WARD, FORCEFIELD -> 0x40C4FF;
			case GROUNDING_ROD -> 0xD47A36;
			case BODY_ANCHOR -> 0xBCA7FF;
			case TIME_LOCK -> 0xE8FFFF;
			case DARKNESS -> CastPalette.DARK;
			case STRIKE, WATER, PURE_LIGHT -> CYAN;
		};
		PowerFx.rune(level, point, 1.18, color, 24,
				level.getGameTime() * 0.19);
		PowerFx.ring(level, point.add(0.0, 0.12, 0.0), 0.72,
				WHITE, 18, -level.getGameTime() * 0.27);
		PowerFx.clarityBurst(level, point,
				counterplay == LightningStrikeRules.Counterplay.DARKNESS
						? PowersParticles.ECLIPSE : PowersParticles.FRACTURE,
				18, 0.58, 0.10);
		PowerFx.clarityBurst(level, point, ParticleTypes.ELECTRIC_SPARK, 12, 0.48, 0.09);
		PowerFx.sound(level, point, switch (counterplay) {
			case AMETHYST -> PowersSounds.AMETHYST_FRACTURE;
			case DARKNESS -> PowersSounds.DARK_WHISPER;
			case BODY_ANCHOR -> PowersSounds.SOUL_TETHER;
			case TIME_LOCK -> PowersSounds.TIME_SUSPEND;
			case SAFE_ZONE, SANCTUARY, KINETIC_WARD, FORCEFIELD -> PowersSounds.WARD_IMPACT;
			case GROUNDING_ROD -> SoundEvents.COPPER_BULB_TURN_OFF;
			case UNOWNED, UNLOADED, ROOF, OBSTRUCTED, RESISTED -> SoundEvents.BEACON_DEACTIVATE;
			case STRIKE, WATER, PURE_LIGHT -> PowersSounds.INTERACTION_CLASH;
		}, 0.82F, counterplay == LightningStrikeRules.Counterplay.DARKNESS
				? 0.56F : 0.94F);
	}

	/** Marks Wardcraft grounding a hostile projectile without reflecting ownership. */
	public static void groundedProjectile(ServerLevel level, Vec3 column,
			Vec3 projectile, int index) {
		PowerFx.beam(level, column.add(0.0, 0.4, 0.0), projectile,
				PowersParticles.RIBBON, 8);
		PowerFx.rune(level, projectile, 0.42, CYAN, 12,
				index * Math.PI / 5.0);
		PowerFx.clarityBurst(level, projectile, ParticleTypes.ELECTRIC_SPARK,
				8, 0.22, 0.08);
		if (index == 0) PowerFx.sound(level, projectile,
				PowersSounds.WARD_IMPACT, 0.52F, 1.62F);
	}

	/** Shows Insight tearing open a veil only after accepted damage. */
	public static void revelation(ServerLevel level, Vec3 point) {
		PowerFx.rune(level, point, 0.94, CYAN, 22, Math.PI / 4.0);
		PowerFx.ring(level, point.add(0.0, 0.14, 0.0), 0.56,
				GOLD, 16, -Math.PI / 4.0);
		PowerFx.clarityBurst(level, point, PowersParticles.GLYPH, 14, 0.48, 0.06);
		PowerFx.clarityBurst(level, point, com.powers.PowersParticles.GLYPH, 10, 0.38, 0.08);
		PowerFx.sound(level, point, SoundEvents.AMETHYST_BLOCK_CHIME, 0.84F, 1.78F);
	}

	/** Leaves Veil's bounded false storm images after one successful primary verdict. */
	public static void afterimage(ServerLevel level, Vec3 center,
			int memoriesCleared) {
		for (int image = 0; image < 3; image++) {
			double angle = level.getGameTime() * 0.17 + image * Math.PI * 2.0 / 3.0;
			Vec3 point = center.add(Math.cos(angle) * 1.6, 0.2,
					Math.sin(angle) * 1.6);
			PowerFx.rune(level, point, 0.52, STORM_BLUE, 12, -angle);
			PowerFx.spiral(level, point, 0.28, 1.8, CYAN, 10, angle);
		}
		PowerFx.clarityBurst(level, center, PowersParticles.RIBBON,
				14 + Math.min(12, memoriesCleared * 2), 1.2, 0.07);
		PowerFx.sound(level, center, PowersSounds.RIFT_CLOSE, 0.58F, 1.34F);
	}

	public static void close(ServerLevel level, Vec3 center, double radius,
			boolean completed, boolean amethyst, boolean frozen) {
		if (!amethyst && !frozen) return;
		PowerFx.clarityBurst(level, center, PowersParticles.FRACTURE, 8, 0.5, 0.08);
		PowerFx.sound(level, center, amethyst ? PowersSounds.AMETHYST_FRACTURE
				: PowersSounds.TIME_SUSPEND, 0.66F, 0.76F);
	}
}
