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
			 "011000001100","011000001100"}
	};

	private CombatAsh() {}

	static void brand(VertexConsumer out, CombatCue cue, Vec3 center, double t, double scale) {
		var normal = cue.to();
		Vec3 up = Math.abs(normal.y) > .5 ? NORTH : UP;
		Vec3 side = up.cross(normal);
		String[] image = MASKS[cue.shape()];
		double width = cue.width() * (cue.shape() == 3 ? 1.82 : 1.45);
		if (up == UP) center = center.add(0, cue.height() * .21, 0);
		double height = cue.height() * 1.06;
		double fade = scale * Math.min(1, 6 * (1 - t));
		for (int y = 0; y < image.length; y++) {
			double row = (.5 - (y + .5) / image.length) * height;
			for (int x = 0; x < 12; ) {
				if (image[y].charAt(x) == '0') { x++; continue; }
				int start = x++;
				while (x < 12 && image[y].charAt(x) != '0') x++;
				var point = center.add(up.scale(row)).add(side.scale((x + start - 12) * width / 24));
				double rx = (x - start) * width / 24;
				double ry = height / (2 * image.length);
				double burn = Math.exp(-12 * t);
				tile(out, point, side, up, rx + .094, ry + .081,
						cue.dark() ? 0x09090c : 0xf47124, .36 * fade * burn);
				tile(out, point, side, up, rx + .034, ry + .028,
						cue.dark() ? 0x292626 : 0xffa749, fade * (.12 + .85 * burn));
				tile(out, point.add(normal.scale(.001)), side, up, rx, ry, 0x060505, .94 * fade);
			}
		}
	}

	static void dust(VertexConsumer out, CombatCue cue, Vec3 center, double t, double scale, boolean reduced) {
		Vec3 side = center.cross(UP).normalize();
		if (side.lengthSqr() < .5) side = NORTH;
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
				var point = center.add(side.scale((x - 5.5) * cue.width() * .13 + wind * p))
						.add(0, (.5 - row) * cue.height() + rise, 0)
						.add(cue.to().scale(p * (1.3 + drift)));
				double r = (.070 + .022 * drift) * (1 - p * .66);
				boolean ember = seed % 3 == 0;
				int rgb = cue.dark() ? (ember ? 0x292526 : 0x050409)
						: p < .12 ? 0xFFF0B5 : ember ? 0xFFAC42 : 0x45352A;
				double alpha = Math.min(1, (1 - p) * 3) * scale;
				if (ember && !reduced) {
					tile(out, point, side, UP, r * 2.4, r * 2.4, cue.dark() ? 0x020202 : 0xff8127, .31 * alpha);
					var trail = point.add(side.scale(-wind * .095 * heat)).add(0, -.27 * heat, 0);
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
