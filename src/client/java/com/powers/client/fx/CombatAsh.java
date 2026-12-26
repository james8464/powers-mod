package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.CombatCue;
import net.minecraft.world.phys.Vec3;

/** Raster silhouettes fracture into rising flecks. The surface print uses no terrain or entity edits. */
final class CombatAsh {
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final Vec3 NORTH = new Vec3(0, 0, -1);
	private static final String[][] MASKS = {
			{"000111111000","000111111000","000111111000","000111111000",
			 "011111111110","110111111011","110111111011","110111111011",
			 "110111111011","110111111011","000111111000","000110011000",
			 "000110011000","000110011000","001110011100","001110011100"},
			{"001111111100","001111111100","001001100100","001001100100",
			 "001110011100","001100001100","001101101100","000111111000",
			 "000111111000","000111111000","000111111000","000111111000",
			 "011111111110","011110011110","011110011110","011110011110"},
			{"100000000001","010011110010","011111111110","001111111100",
			 "110111111011","001111111100","010111111010","100011110001"},
			{"100000000110","110000011111","011111111111","011111111111",
			 "011111111110","011111111100","011000001100","011000001100",
			 "011000001100","011000001100"},
			{"000111111000","000111111000","000100001000","000111111000",
			 "011111111110","010001100010","010111111010","010001100010",
			 "010111111010","010001100010","000111111000","000100001000",
			 "000100001000","000100001000","001100001100","001100001100"},
			{"000111111000","000111111000","000111111000","000111111100",
			 "000111111100","000111111000","001111111100","011111111110",
			 "011111111110","011111111110","001111111100","001111111100",
			 "001111111100","000110011000","000110011000","000110011000"},
			{"000000011100","000000111110","000000111111","000000111100",
			 "100001111000","111111111100","011111111100","011111111100",
			 "001111111000","000100010000","000100010000","000110011000"},
			{"000111111000","000111111000","000111111000","000111111000",
			 "011111111110","010011110010","010011110010","010011110010",
			 "010011110010","010010010010","010010010010","010010010010",
			 "010010010010","010010010010","000010010000","000010010000"}
	};

	private CombatAsh() {}

	static String[] mask(int shape) { return MASKS[shape]; }

	static void implode(VertexConsumer out, CombatCue cue, Vec3 center, double t, double alpha, boolean reduced) {
		double collapse = Math.max(0, 1 - 2.6 * t);
		double radius = .66 * Math.max(cue.height(), cue.width()) * collapse * collapse + .11;
		Vec3 side = center.cross(UP).normalize();
		if (side.lengthSqr() < .5) side = NORTH;
		for (int i = 0; i < (reduced ? 12 : 34); i++) {
			double angle = i * 2.39996 + t * 2.2;
			var axis = side.scale(Math.cos(angle)).add(UP.scale(Math.sin(angle)));
			double scatter = Math.max(0, t - .38) * (1.6 + Math.sin(i * 7.7));
			var tip = center.add(axis.scale(radius + scatter));
			var end = tip.add(axis.scale(.34 * collapse + .1));
			CombatRenderer.line(out, tip, end, .051, 0xd51320, .56 * alpha * (1 - t));
			CombatRenderer.line(out, tip, end, .021, cue.dark() ? 0x050205 : 0xffc6a4, alpha * (1 - t));
		}
	}

	static void dust(VertexConsumer out, CombatCue cue, Vec3 center, double t, double scale, boolean reduced) {
		Vec3 side = center.cross(UP).normalize();
		if (side.lengthSqr() < .5) side = NORTH;
		boolean rend = cue.kind() == CombatCue.Kind.REND;
		String[] image = MASKS[cue.shape()];
		for (int y = 0; y < image.length; y++) {
			double row = (y + .5) / image.length;
			for (int x = 0; x < 12; x += reduced ? 2 : 1) {
				if (image[y].charAt(x) == '0') continue;
				int seed = (y * 12 + x + cue.owner() * 31) * 0x9E3779B9;
				double drift = (((seed ^ (seed >>> 16)) & 255) - 128) / 128.0;
				double p = Math.clamp((t - row * .24) * 1.34, 0, 1);
				if (p >= 1) continue;
				double heat = Math.sin(p * Math.PI);
				double wind = Math.sin(5 * p + row * 4) * .57 + drift * 1.54;
				double rise = p * (1.85 + drift) + heat * ((seed >>> 10 & 255) / 255.0);
				if (rend) {
					double direction = x < 6 ? -1 : 1;
					wind += direction * Math.min(13, 3.6 / Math.max(.001, p));
					rise = .42 * rise + drift * .52 * heat;
				}
				var point = center.add(side.scale((x - 5.5) * cue.width() * .13 + wind * p))
						.add(0, (.5 - row) * cue.height() + rise, 0)
						.add(cue.to().scale(p * (1.3 + drift)));
				double r = (.070 + .022 * drift) * (1 - p * .66);
				boolean ember = seed % 3 == 0;
				int rgb = cue.dark() ? (ember ? 0x292526 : 0x050409)
						: p < .12 ? 0xFFF0B5 : ember ? 0xFFAC42 : 0x45352A;
				if (rend && !cue.dark()) rgb = ember ? 0xff2542 : 0x3c060e;
				double alpha = Math.min(1, (1 - p) * 3) * scale;
				if (ember && !reduced) {
					tile(out, point, side, UP, r * 2.4, r * 2.4, cue.dark() ? 0x020202 : 0xff8127, .31 * alpha);
					var trail = point.add(side.scale(-wind * .095 * heat)).add(0, -.27 * heat, 0);
					if (!rend) {
						// A second, thinner dust layer curls back around the bright core.
						double spin = p * 8 + x * 2.4;
						var grain = point.add(side.scale(.64 * heat * Math.sin(spin))).add(0, heat * .49 * Math.cos(spin), 0);
						tile(out, grain, side, UP, r * .51, r * .55, cue.dark() ? 0x101010 : 0x452d23, alpha);
						tile(out, grain.lerp(point, .48), side, UP, r * .27, r * .31, rgb, alpha);
					}
					CombatRenderer.line(out, point, trail, r * .35, rgb, .62 * alpha);
				}
				tile(out, point, side, UP, r, r, rgb, alpha);
			}
		}
	}

	private static void tile(VertexConsumer out, Vec3 center, Vec3 side, Vec3 up,
			double w, double h, int rgb, double alpha) {
		var x = side.scale(w);
		var y = up.scale(h);
		CombatRenderer.quad(out, center.subtract(x).subtract(y), center.add(x).subtract(y),
				center.add(x).add(y), center.subtract(x).add(y), rgb, alpha);
	}
}
