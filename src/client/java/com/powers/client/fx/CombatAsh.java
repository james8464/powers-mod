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
		double width = cue.width() * 1.45;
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
				tile(out, point, side, up, rx + .027, ry + .024,
						cue.dark() ? 0x791218 : 0x9F522B, fade * (.12 + .65 * Math.exp(-18 * t)));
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
				double p = Math.clamp((t - row * .29) * 1.45, 0, 1);
				var point = center.add(side.scale((x - 5.5) * cue.width() * .10 + drift * p))
						.add(0, (.5 - row) * cue.height() + p * p * (1.9 + drift), 0)
						.add(cue.to().scale(p * (1.3 + drift)));
				double r = (.041 + .014 * drift) * (1 - p * .7);
				int rgb = cue.dark() ? (seed % 6 == 0 ? 0x761918 : 0x050409)
						: p < .15 ? 0xFFF0B5 : seed % 4 == 0 ? 0xFFAA41 : 0x45352A;
				tile(out, point, side, UP, r, r, rgb, Math.min(1, (1 - p) * 3) * scale);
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
