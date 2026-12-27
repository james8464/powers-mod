package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.spell.CelestialRuinPresentation;
import com.powers.spell.CelestialRuinRules;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** One immutable sky per frame, independent of overlapping casters and particle budgets. */
record RitualSky(AstralSign sign, Vec3 origin, boolean dark, int tint, double age, double opacity, Stage stage) {
	enum Stage { GATHER, RELEASE, WARNING, IMPACT }

	// Match the footprint and lifetime of the nearby caster cue. A utility cast
	// should never build up into a second, distant weather system.
	private static int localSpan(AstralSign sign) {
		return switch (sign) {
			case EYE -> 14;
			case HOURGLASS -> 9;
			case SUN -> 8;
			case SPROUT -> 7;
			case UNBIND -> 6;
			default -> 0;
		};
	}

	static boolean hasCanopy(AstralSign sign) {
		return sign.skyVisible() && localSpan(sign) == 0;
	}

	boolean local() {
		return localSpan(sign) > 0;
	}

	static RitualSky nearest(List<ClientAstralRenderer.Bloom> blooms, ResourceKey<Level> dimension,
			Vec3 camera, double time) {
		ClientAstralRenderer.Bloom chosen = null;
		double best = Double.POSITIVE_INFINITY;
		for (var bloom : blooms) {
			var sign = bloom.sign();
			if (!sign.skyVisible() || !dimension.equals(bloom.dimension()) || bloom.expired((long) time)) continue;
			double distance = camera.distanceToSqr(bloom.center());
			double range = ClientAstralRenderer.viewRange(sign);
			if (distance <= range * range && distance <= best) {
				best = distance;
				chosen = bloom;
			}
		}
		if (chosen == null) return null;
		boolean channel = chosen.channel();
		double elapsed = time - chosen.start();
		int fadeTicks = channel ? 5 : hasCanopy(chosen.sign()) ? 32 : 13;
		double fade = smooth((chosen.until() - time) / fadeTicks);
		double strength = channel ? 0.48 * smooth(elapsed / 14) : 0.48 + 0.52 * smooth(elapsed / 8);
		return new RitualSky(chosen.sign(), chosen.center().subtract(camera), chosen.shape().phase() < 0,
				chosen.shape().color(), elapsed, fade * strength, channel ? Stage.GATHER : Stage.RELEASE);
	}

	static RitualSky warning(Vec3 origin, boolean dark, double age, int lease) {
		double fade = smooth(age / 20) * smooth(lease / 12.0);
		return new RitualSky(AstralSign.COMET, origin, dark, 0xFFB461, age, fade, Stage.WARNING);
	}

	static RitualSky impact(Vec3 origin, boolean dark, double age) {
		double fade = smooth((CelestialRuinPresentation.AFTERMATH_TICKS - age) / 280);
		return new RitualSky(AstralSign.COMET, origin, dark, 0xFF7546, age, fade, Stage.IMPACT);
	}

	static double smooth(double t) {
		double u = Math.clamp(t, 0, 1);
		return u * u * (3 - 2 * u);
	}

	/** Grow the outer storm in the final ten seconds without speeding up its rotation. */
	double span(boolean reduced) {
		if (local()) return localSpan(sign);
		return switch (stage) {
			case WARNING -> reduced ? 142 : 142 + 58 * smooth((age - CelestialRuinRules.COUNTDOWN_TICKS + 200) / 200);
			case IMPACT -> reduced ? 200 : 200 + 260 * smooth(age / 94);
			case GATHER -> sign == AstralSign.COMET ? 34 : 42;
			case RELEASE -> {
				double extent = switch (sign) {
					case COMET -> 112;
					case HOST, DAWN, PHOENIX -> 124;
					case STAR, BREACH, HERALD, SEAL -> 104;
					default -> 76;
				};
				double first = sign == AstralSign.COMET ? 34 : 42;
				yield reduced ? extent : first + (extent - first) * smooth(age / 26);
			}
		};
	}

	void draw(VertexConsumer out, double scale, boolean reduced) {
		if (opacity * scale < 0.005) return;
		new RitualSkyMesh(out, this, scale, reduced).draw();
		if (stage == Stage.WARNING || stage == Stage.IMPACT) {
			new HeavenfallMesh(out, this, scale, reduced).draw();
		}
	}
}
