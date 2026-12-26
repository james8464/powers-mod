package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.OrbitCue;

import net.minecraft.world.phys.Vec3;

import static com.powers.client.fx.CombatRenderer.line;

/** Lightning scours the rim. The final strike pulls the fragments back into the singularity. */
final class OrbitAftershock {
	private OrbitAftershock() {}

	static void draw(VertexConsumer out, OrbitCue cue, Vec3 p, double age, double size, double opacity, boolean low) {
		boolean implode = cue.age() == OrbitCue.IMPLODE;
		boolean blue = !implode;
		int hot = cue.dark() ? 0x9c9c9e : blue ? 0xd4fcff : 0xfff6ce;
		int edge = cue.dark() ? 0x040407 : blue ? 0x30a4ff : implode ? 0xffbb4d : 0xff5418;
		double t = age / (implode ? 28 : 15);
		if (t < 0 || t >= 1 || p.lengthSqr() < .64) return;
		double scale = Math.min((implode ? 6 : 2) + size, .68 * p.length());
		double fade = opacity * (1 - t);
		double front = 1 - Math.pow(1 - t, 3);
		int slices = low ? 24 : 64;
		Vec3 prev = null;
		for (int k = 0; k <= slices; k++) {
			double a = k * Math.TAU / slices;
			double r = scale * (.12 + .88 * front) * (1 + .018 * Math.sin(a * 9 + cue.owner()));
			Vec3 v = p.add(r * Math.cos(a), r * (.11 * Math.sin(a + cue.owner()) + .03 * Math.sin(a * 5)), r * Math.sin(a));
			if (prev != null) {
				line(out, prev, v, .053 * scale * (1 - t), edge, .55 * fade);
				line(out, prev, v, .013 * scale, hot, fade);
			}
			prev = v;
		}
		if (low) return;
		Vec3 side = p.cross(new Vec3(0, 1, 0)).normalize();
		double peak = Math.pow(1 - t, 5);
		Vec3 ray = side.scale(scale * (1.32 - .62 * peak));
		line(out, p.subtract(ray), p.add(ray), scale * .12 * peak, edge, .64 * fade);
		line(out, p.subtract(ray), p.add(ray), scale * .027 * peak, hot, fade);
		int shards = implode ? 47 : 23;
		for (int i = 0; i < shards; i++) {
			double angle = i * 2.399963 + cue.owner() + (implode ? 3 * t : 0);
			double speed = .36 + .62 * ((i * 13 % 23) / 23.0);
			double spread = scale * speed;
			double y = !implode ? .48 * Math.cos(i * 11) : .3 + .82 * ((i * 17 % 29) / 29.0);
			Vec3 axis = new Vec3(Math.cos(angle), y, Math.sin(angle)).scale(spread);
			double progress = implode ? 1 - front : front;
			Vec3 head = p.add(axis.scale(progress)).add(0, -scale * t * t * (implode ? 0 : .88), 0);
			Vec3 tail = head.add(axis.scale((implode ? .23 : -.24) * (1 - t))).add(0, implode ? 0 : t * scale * .1, 0);
			line(out, tail, head, .016 * scale * (1 - t), edge, fade);
			line(out, head.lerp(tail, .58), head, .005 * scale, hot, fade);
		}
	}
}
