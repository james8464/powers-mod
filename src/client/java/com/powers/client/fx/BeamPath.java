package com.powers.client.fx;

import com.powers.fx.CastPalette;
import com.powers.fx.BeamFxStyle;
import net.minecraft.world.phys.Vec3;

/** Server segment plus an orthogonal basis for its cosmetic corona. No hit extrapolation. */
record BeamPath(Vec3 start, Vec3 end, Vec3 axis, Vec3 side, Vec3 up, double length, Kind kind, long seed) {
	enum Kind {
		CHAIN(0x92DCFF, 0xE4FAFF, 5),
		SOLAR(0xFF962E, 0xFFF5CB, 3),
		VOID(0xB975FF, 0x260A3F, 7),
		SHADOW(CastPalette.THORN, CastPalette.INK, 5),
		CORRUPTED(CastPalette.THORN, CastPalette.INK, 5);

		final int edge, core, ticks;

		Kind(int edge, int core, int ticks) {
			this.edge = edge;
			this.core = core;
			this.ticks = ticks;
		}
	}

	// Each ray has several particle layers. Only the tinted core owns geometry.
	static Kind kind(BeamFxStyle style, int color) {
		if (style == BeamFxStyle.ELECTRIC) return Kind.CHAIN;
		if (style != BeamFxStyle.COLORED) return null;
		return switch (color) {
			case CastPalette.DARK -> Kind.CORRUPTED;
			case 0xFFD166 -> Kind.SOLAR;
			case 0x6D32A8 -> Kind.VOID;
			case 0x48105F, 0xA1222C -> Kind.SHADOW;
			default -> null;
		};
	}

	static BeamPath create(Vec3 start, Vec3 end, Kind kind, long seed) {
		Vec3 delta = end.subtract(start);
		double length = delta.length();
		if (!(length >= 0.5 && length <= 256)) return null;
		Vec3 axis = delta.scale(1 / length);
		Vec3 side = axis.cross(Math.abs(axis.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
		return new BeamPath(start, end, axis, side, side.cross(axis), length, kind, seed);
	}

	double distanceSquared(Vec3 camera) {
		double along = Math.clamp(camera.subtract(start).dot(axis), 0, length);
		return camera.distanceToSqr(start.add(axis.scale(along)));
	}

	int segments(double distanceSquared, boolean reduced) {
		if (reduced) return 1;
		int cap = distanceSquared > 64 * 64 ? 8 : distanceSquared > 32 * 32 ? 14 : 24;
		return Math.clamp((int) Math.ceil(length * 1.5), 8, cap);
	}

	/** Stable bends between impacts. The solar helix travels outward, the void helix inward. */
	Vec3 strand(int index, int segments, double time) {
		if (index <= 0) return start;
		if (index >= segments) return end;
		double t = (double) index / segments;
		double radius = Math.min(0.22, length * 0.055) * Math.sin(Math.PI * t);
		double angle;
		if (kind == Kind.CHAIN) {
			long hash = (seed + index * 0x9E3779B9L) * 0x85EBCA6BL;
			angle = ((hash ^ (hash >>> 17)) & 1023) * Math.PI / 512;
		} else {
			angle = t * Math.PI * Math.min(6, segments / 4.0)
					+ time * (kind == Kind.VOID ? 0.34 : -0.48);
			if (kind == Kind.CORRUPTED) {
				angle += 0.9 * Math.sin(t * 18 + time * 0.42);
				radius *= 0.67 + 0.33 * Math.cos(t * 29 - time * 0.62);
			}
		}
		return start.lerp(end, t).add(side.scale(radius * Math.cos(angle)))
				.add(up.scale(radius * Math.sin(angle)));
	}
}
