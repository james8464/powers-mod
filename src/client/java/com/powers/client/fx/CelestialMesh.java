package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.client.fx.CelestialRiteRenderer.Frame;
import com.powers.power.rites.CelestialRiteCue.Phase;
import net.minecraft.world.phys.Vec3;

/** Rotating photosphere, pitted lunar relief, solar prominences and impact ejecta. */
final class CelestialMesh {
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final Vec3 EAST = new Vec3(1, 0, 0);
	private static final Sphere CLOSE = new Sphere(68, 39);
	private static final Sphere FAR = new Sphere(22, 12);
	private final Frame f;
	private final VertexConsumer out;
	private final Vec3 front, right, up, point;
	private final double time, r;
	private final boolean fine;
	private final int hot, warm, cool;

	private CelestialMesh(VertexConsumer out, Frame frame, boolean priority) {
		this.out = out;
		f = frame;
		fine = f.detailed() && priority;
		point = f.center();
		time = f.still() ? 0 : f.age();
		r = f.radius();
		front = point.lengthSqr() < 1e-6 ? EAST : point.normalize().reverse();
		right = (Math.abs(front.y) < .97 ? UP : EAST).cross(front).normalize();
		up = front.cross(right);
		hot = f.dark() ? 0xEFF3EF : f.moon() ? 0xF5FFFF : 0xFFFFCF;
		warm = f.dark() ? 0x808888 : f.moon() ? 0x8ADFFF : 0xFFAD24;
		cool = f.dark() ? 0x020305 : f.moon() ? 0x2467CB : 0xD92F0A;
	}

	static void body(VertexConsumer out, Frame f, boolean priority) {
		if (f.radius() > .01) new CelestialMesh(out, f, priority).sphere();
	}

	static void light(VertexConsumer out, Frame f, boolean priority) {
		CelestialMesh mesh = new CelestialMesh(out, f, priority);
		if (f.phase() == Phase.IMPACT || f.phase() == Phase.FADE) mesh.ejecta();
		else if (f.radius() > .01) mesh.atmosphere();
	}

	/** Immutable unit samples. Relief and slow convection phase are evaluated once for both LODs. */
	private record Sample(double x, double y, double z, double heat, double phase, double basin) {
		static Sample at(double azimuth, double polar) {
			double y = Math.sin(polar), x = Math.cos(polar) * Math.cos(azimuth), z = Math.cos(polar) * Math.sin(azimuth);
			double flow = Math.sin(9 * x + 4 * Math.cos(5 * y + z)) + .68 * Math.cos(8 * z - 7 * y)
					+ .49 * Math.sin(19 * y + 4 * Math.sin(6 * x + 10 * z));
			double fleck = Math.sin(x * 91 + z * 113) * Math.cos(y * 130 - x * 17);
			double basin = .16 * flow + .13 * fleck;
			for (int i = 0; i < 61; i++) {
				double cy = 1 - 2 * (i + .5) / 61, a = 2.39996323 * i;
				double span = .062 + .18 * noise(i);
				double cos = (x * Math.cos(a) + z * Math.sin(a)) * Math.sqrt(1 - cy * cy) + cy * y;
				double d = (2 - 2 * cos) / (span * span);
				if (d < 1) basin -= .53 - .17 * d;
				else if (d < 1.65) basin += .32;
			}
			return new Sample(x, y, z, .6 + .155 * flow + .135 * fleck, flow * 2 + y * 12, basin);
		}
	}

	private static final class Sphere {
		final Sample[][] rows;
		final int width;
		Sphere(int w, int h) {
			width = w;
			rows = new Sample[h + 1][w];
			for (int y = 0; y <= h; y++) for (int x = 0; x < w; x++)
				rows[y][x] = Sample.at(Math.TAU * x / w, Math.PI * (y / (double) h - .5));
		}
	}

	/** A distant veil shades fog and cloud layers missed by the vanilla sky disc. */
	static void eclipse(VertexConsumer out, float amount, Frame f) {
		int zenith = f.dark() ? 0x010203 : 0x02091B;
		int edge = f.dark() ? 0x181B1D : f.moon() ? 0x142759 : 0x251823;
		for (int i = 0; i < 40; i++) {
			double a = Math.TAU * i / 40, b = Math.TAU * (i + 1) / 40;
			float x = (float) (82 * Math.cos(a)), z = (float) (82 * Math.sin(a));
			float u = (float) (82 * Math.cos(b)), v = (float) (82 * Math.sin(b));
			int high = zenith | ((int) (amount * 205) << 24);
			int horizon = edge | ((int) (amount * 176) << 24);
			out.addVertex(x, -26, z).setColor(zenith);
			out.addVertex(u, -26, v).setColor(zenith);
			out.addVertex(u, 0, v).setColor(horizon);
			out.addVertex(x, 0, z).setColor(horizon);
			out.addVertex(x, 0, z).setColor(horizon);
			out.addVertex(u, 0, v).setColor(horizon);
			out.addVertex(u * .61f, 62, v * .61f).setColor(high);
			out.addVertex(x * .61f, 62, z * .61f).setColor(high);
			out.addVertex(x * .61f, 62, z * .61f).setColor(high);
			out.addVertex(u * .61f, 62, v * .61f).setColor(high);
			out.addVertex(0, 82, 0).setColor(high);
			out.addVertex(0, 82, 0).setColor(high);
		}
	}

	private void sphere() {
		Sphere mesh = fine ? CLOSE : FAR;
		double spin = time * (f.moon() ? .009 : .021);
		double cs = Math.cos(spin), sn = Math.sin(spin);
		// The opaque mesh writes depth. Compute each transformed vertex only once per row.
		Vec3[] last = new Vec3[mesh.width], next = new Vec3[mesh.width];
		int[] previous = new int[mesh.width], shade = new int[mesh.width];
		for (int row = 0; row < mesh.rows.length; row++) {
			for (int i = 0; i < mesh.width; i++) {
				Sample s = mesh.rows[row][i];
				double x = s.x * cs - s.z * sn, z = s.x * sn + s.z * cs;
				double limb = Math.pow(1 - Math.clamp(z, 0, 1), 3);
				double heat = s.heat + .145 * Math.sin(s.phase + time * .081);
				double height = r * (1 + (f.moon() ? .027 * s.basin : .022 * heat));
				next[i] = point.add(right.scale(x * height)).add(up.scale(s.y * height)).add(front.scale(z * height));
				int rgb;
				if (f.moon()) {
					double sun = Math.clamp(.28 - .78 * x + .31 * s.y + .16 * z, 0, 1);
					int shadow = f.dark() ? 0x020305 : 0x142444;
					int relief = mix(f.dark() ? 0x101416 : 0x486F9B, hot, .75 + s.basin * .65);
					rgb = mix(shadow, relief, (f.dark() ? .26 : .96) * sun);
					rgb = mix(rgb, hot, limb * .86);
				} else if (f.dark()) {
					rgb = mix(0x010102, 0x505356, Math.pow(Math.clamp(heat, 0, 1), 6));
					rgb = mix(rgb, hot, limb * .95);
				} else {
					double power = heat - .23 * limb + .09 * z;
					rgb = power < .48 ? mix(0x8C1802, 0xFF8410, power / .48)
							: mix(0xFF8410, 0xFFFDC2, (power - .48) / .46);
				}
				shade[i] = 0xFF000000 | rgb;
			}
			if (row > 0) for (int i = 0; i < mesh.width; i++) {
				int j = (i + 1) % mesh.width;
				v(last[i], previous[i]); v(last[j], previous[j]); v(next[j], shade[j]); v(next[i], shade[i]);
			}
			Vec3[] tmp = last; last = next; next = tmp;
			int[] tmpColor = previous; previous = shade; shade = tmpColor;
		}
	}

	private void atmosphere() {
		int n = fine ? 84 : 32;
		for (int i = 0; i < n; i++) {
			double a = Math.TAU * i / n, b = Math.TAU * (i + 1) / n;
			Vec3 left = radial(a), side = radial(b);
			double h = (f.moon() ? .24 : .44) + .23 * noise(i);
			strip(left, side, .97, 1.055, alpha(hot, .99), alpha(warm, .5));
			strip(left, side, 1.055, 1.0 + h, alpha(warm, .55), alpha(cool, 0));
			if (!f.moon()) strip(left, side, 1, 2.19, alpha(cool, .21), alpha(cool, 0));
		}
		if (f.still()) return;
		if (f.moon()) satellites();
		else prominences();
		if (f.phase() == Phase.FLIGHT && f.path().lengthSqr() > .05) {
			double length = Math.min(f.age() * 1.15, r * 8);
			for (int i = 0; i < (fine ? 17 : 8); i++) {
				double a = i * 2.39996 + time * .06;
				Vec3 dir = radial(a);
				Vec3 start = point.add(dir.scale(r * .93));
				Vec3 end = point.subtract(f.path().scale(length * (.36 + .64 * noise(i + 3))))
						.add(radial(a - .9).scale(r * .22));
				line(start, end, r * .09, alpha(warm, .58), alpha(cool, 0));
			}
		}
	}

	private void strip(Vec3 a, Vec3 b, double inner, double outer, int bright, int faint) {
		v(point.add(a.scale(r * inner)), bright); v(point.add(b.scale(r * inner)), bright);
		v(point.add(b.scale(r * outer)), faint); v(point.add(a.scale(r * outer)), faint);
	}

	private void satellites() {
		// Debris crosses both in front of and behind the limb on a tilted orbital plane.
		Vec3 axis = right.scale(.9).add(up.scale(.436));
		Vec3 pitch = right.scale(-.436).add(up.scale(.9)).scale(.38).add(front.scale(.925));
		for (int i = 0; i < (fine ? 67 : 20); i++) {
			double a = 2.4 * i + (.037 + .012 * noise(i + 8)) * time;
			double orbit = r * (1.42 + .32 * noise(i + 94));
			Vec3 p = point.add(axis.scale(orbit * Math.cos(a))).add(pitch.scale(orbit * Math.sin(a)));
			spark(p, r * (.024 + .077 * noise(i)), alpha(i % 4 == 0 ? hot : warm, .94));
		}
	}

	private void prominences() {
		// Each long filament has a different birth phase, vorticity and hot foot.
		int steps = fine ? 10 : 5;
		for (int i = 0; i < (fine ? 53 : 16); i++) {
			double a = time * .021 + i * 2.399963;
			double phase = time * .031 + noise(i + 7);
			phase -= Math.floor(phase);
			double surge = Math.sin(phase * Math.PI);
			double reach = .085 + (i % 5 == 1 ? .65 : .27) * surge * (.5 + .5 * noise(i));
			double twist = (.17 + .38 * noise(i + 11)) * (i % 3 == 0 ? 1 : -.72);
			Vec3 last = point.add(radial(a).scale(r * .965));
			for (int j = 1; j <= steps; j++) {
				double t = (double) j / steps;
				double height = i % 5 == 1 ? Math.sin(2.8 * t) : t;
				double theta = a + twist * t * t + .034 * Math.sin(time * .18 + t * 9 + i);
				Vec3 tip = point.add(radial(theta).scale(r * (.98 + reach * height)))
						.add(front.scale(r * .06 * Math.sin(theta * 5)));
				double flare = (1 - t) * surge;
				line(last, tip, r * (.008 + .049 * flare), alpha(warm, .71 * flare), alpha(cool, .33 * flare));
				if (i % 2 == 1) line(last, tip, r * (.002 + .012 * flare),
						alpha(hot, .91 * flare), alpha(warm, .8 * flare));
				last = tip;
			}
			Vec3 fleck = point.add(radial(a - phase * .2).scale(r * (1.1 + phase * .82)));
			spark(fleck, r * .015 * surge, alpha(hot, surge));
		}
	}

	private void fountain(double u) {
		// The twisting core lasts longer than the outward pressure wave, exposing the bowl as it gutters.
		double grow = CelestialRiteRenderer.smooth(u * 6);
		double power = grow * (1 - CelestialRiteRenderer.smooth((u - .39) / .61));
		double spin = time * (f.moon() ? -.14 : .105);
		int count = fine ? 57 : 24;
		for (int i = 0; i < count; i++) {
			double a = i * 2.399963 + spin;
			double phase = noise(i) + u * (1.4 + noise(i + 22));
			phase -= Math.floor(phase);
			double radius = 4.85 * noise(i + 95);
			double roar = Math.sin(Math.PI * phase);
			double height = (2.1 + 13 * roar * (1.0 - radius / 5.85)) * power;
			Vec3 base = point.add(ground(a).scale(radius)).add(0, -.22, 0);
			for (int j = 1; j <= 5; j++) {
				double t = j / 5.0;
				double bend = .64 * t + .25 * Math.sin(i + 4 * t + time * .29);
				double spread = f.moon() ? radius * (1 - .6 * t) : radius + (1.4 + .4 * noise(i)) * t;
				Vec3 tip = point.add(ground(a + bend).scale(spread)).add(0, height * t, 0);
				double width = (.12 + .82 * (1 - t)) * power;
				line(base, tip, width * 1.7, alpha(cool, .59 * (1 - t) * power), alpha(cool, .18 * power));
				line(base, tip, width, alpha(mix(hot, warm, t), .95 * power), alpha(warm, (1 - t) * power));
				base = tip;
			}
			Vec3 spray = point.add(ground(a + phase).scale(radius + 4.6 * phase))
					.add(0, (2 + 12 * noise(i + 36)) * phase * power, 0);
			spark(spray, (.086 + .18 * noise(i + 52)) * power, alpha(hot, .97 * roar));
			if (!fine) continue;
			// Split the corona into tapering cracks at the lip. Tiny offsets prevent ground z-fighting.
			double length = (1.2 + 5 * noise(i + 18)) * power;
			Vec3 scar = point.add(ground(i).multiply(1, 0, 1).scale(4.35)).add(0, .03, 0);
			for (int j = 1; j <= 4; j++) {
				Vec3 tip = scar.add(ground(i + .5 * Math.sin(8.3 * i + j * 5.4)).multiply(1, 0, 1).scale(length / 4));
				line(scar, tip, .09 * (1.17 - j * .21), alpha(warm, power), alpha(cool, power * .69));
				scar = tip;
			}
		}
	}

	private void ejecta() {
		boolean muted = f.phase() == Phase.FADE || f.still();
		double u = Math.min(1, f.age() / (muted ? 12 : 48));
		double fade = 1 - CelestialRiteRenderer.smooth(u * u);
		if (fade <= 0) return;
		double radius = (muted ? 1 : 18) * (1 - Math.pow(1 - u, 4));
		if (!muted) fountain(u);
		int n = muted ? 18 : fine ? 84 : 40;
		for (int i = 0; i < n; i++) {
			double a = Math.TAU * i / n, b = Math.TAU * (i + 1) / n;
			Vec3 left = ground(a), next = ground(b);
			double high = (.48 + 2.96 * noise(i + 23)) * fade * (muted ? .16 : 1);
			Vec3 p = point.add(left.scale(radius)), q = point.add(next.scale(radius));
			v(p, alpha(hot, .82 * fade)); v(q, alpha(hot, .82 * fade));
			v(q.add(0, high * .72, 0), alpha(warm, 0)); v(p.add(0, high, 0), alpha(warm, 0));
			if (muted) continue;
			double life = Math.min(1, u * (1 + 1.2 * noise(i + 4)));
			double speed = 2.3 + 11 * noise(i + 29);
			Vec3 head = plume(left, speed, i, life), tail = plume(left, speed, i, Math.max(0, life - .12));
			if (life < 1) {
				line(tail, head, .23 * (1 - u), alpha(cool, .08), alpha(warm, fade));
				spark(head, .19 * fade, alpha(hot, fade));
			}
			double rise = Math.min(1, u * 1.11);
			double rim = 4.8 + noise(i + 8);
			double h = (1.8 + 5 * noise(i + 7)) * Math.sin(Math.PI * rise);
			Vec3 foot = point.add(left.scale(rim));
			Vec3 tip = foot.add(left.scale(h * .42)).add(0, h, 0);
			v(foot, alpha(hot, fade)); v(point.add(next.scale(rim)), alpha(warm, fade));
			v(tip.add(next.scale(.18)), alpha(cool, .01)); v(tip, alpha(warm, fade * .4));
		}
	}

	private Vec3 plume(Vec3 direction, double speed, int i, double t) {
		double height = (f.moon() ? 8 : 11) * (1 - .65 * noise(i + 42));
		return point.add(direction.scale(speed * (f.moon() ? 1 - t : t)))
				.add(0, 4 * height * t * (1 - t), 0);
	}

	private void spark(Vec3 p, double size, int color) {
		v(p.add(up.scale(size * 1.6)), color); v(p.add(right.scale(size * .53)), color);
		v(p.subtract(up.scale(size * 1.6)), color); v(p.subtract(right.scale(size * .53)), color);
	}

	private void line(Vec3 a, Vec3 b, double width, int c1, int c2) {
		Vec3 axis = b.subtract(a).cross(front).normalize().scale(width);
		if (axis.lengthSqr() < 1.0e-9) axis = right.scale(width);
		v(a.subtract(axis), c1); v(a.add(axis), c1); v(b.add(axis), c2); v(b.subtract(axis), c2);
	}

	private Vec3 ground(double angle) { return new Vec3(Math.cos(angle), .26 * Math.sin(angle * 9) / 18, Math.sin(angle)); }
	private Vec3 radial(double angle) { return right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle))); }
	private int alpha(int rgb, double a) { return ((int) (255 * Math.clamp(a * f.gain(), 0, 1)) << 24) | rgb; }
	private void v(Vec3 p, int argb) { out.addVertex((float) p.x, (float) p.y, (float) p.z).setColor(argb); }

	private static double noise(int i) {
		double n = Math.sin(1.715 * i + .172) * 13373.7;
		return n - Math.floor(n);
	}

	private static int mix(int a, int b, double amount) {
		double t = Math.clamp(amount, 0, 1);
		int red = (int) ((a >> 16) * (1 - t) + (b >> 16) * t);
		int green = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int blue = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return red << 16 | green << 8 | blue;
	}
}
