package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/** Short-lived, depth-tested blossom wave. Only the server's biome edits persist. */
record TemporalGarden(Vec3 center, long start, boolean dark, boolean season, List<Sprout> buds) {
	private record Sprout(Vec3 root, double distance, double rotation, double height) {}

	static TemporalGarden seed(ClientLevel level, BlockPos origin, boolean dark, boolean season) {
		Vec3 center = Vec3.atBottomCenterOf(origin);
		var buds = new ArrayList<Sprout>();
		var rng = new SplittableRandom(origin.asLong());
		// One sample per patch on cast, never a per-frame world scan.
		for (int i = 0; i < 110; i++) {
			double angle = i * 2.39996323;
			double radius = Math.sqrt((i + 1) / 110.0) * 13.8;
			int x = origin.getX() + (int) Math.round(radius * Math.cos(angle));
			int z = origin.getZ() + (int) Math.round(radius * Math.sin(angle));
			if (!level.hasChunk(x >> 4, z >> 4)) continue;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			if (Math.abs(y - origin.getY()) > 4 || y <= level.getMinY()) continue;
			var soil = new BlockPos(x, y - 1, z);
			if (!level.getBlockState(soil).isCollisionShapeFullBlock(level, soil)) continue;
			Vec3 root = new Vec3(x + rng.nextDouble(.2, .8), y + .04, z + rng.nextDouble(.2, .8));
			buds.add(new Sprout(root, radius, angle, rng.nextDouble(.46, 1.56)));
		}
		return new TemporalGarden(center, level.getGameTime(), dark, season, List.copyOf(buds));
	}

	TemporalGarden matchBiome(ClientLevel level) {
		var pos = BlockPos.containing(center);
		if (!level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return this;
		var biome = level.getBiome(pos);
		boolean actual = biome.is(Biomes.SNOWY_PLAINS) || biome.is(Biomes.DESERT);
		return actual == season ? this : new TemporalGarden(center, start, dark, actual, buds);
	}

	void draw(VertexConsumer out, Vec3 eye, double now, double scale) {
		double t = now - start;
		if (t < 0 || t >= 76 || center.distanceToSqr(eye) > 48 * 48) return;
		double radius = .7 + 13.3 * Math.sin(Math.min(1, t / 32) * Math.PI * .5);
		double alpha = scale * Math.min(1, (76 - t) / 19);
		int rim = dark ? 0x17151A : season ? 0x7BD9FF : 0xF986BD;
		int petal = dark ? (season ? 0x6A5140 : 0xCBC6B9) : season ? 0xE2FDFF : 0xFFF5D9;
		if (t < 38) {
			double opacity = alpha * Math.clamp((38 - t) / 10, 0, 1);
			Vec3 base = center.subtract(eye).add(0, .06, 0);
			Vec3 prev = base.add(radius, 0, 0);
			Vec3 crest = prev.add(0, 1.5, 0);
			for (int i = 1; i <= 80; i++) {
				double a = Math.TAU * i / 80;
				double h = 1.45 + .61 * Math.sin(8 * a + t * .18) + .57 * Math.sin(a * 13 - t * .13);
				Vec3 point = base.add(radius * Math.cos(a), 0, radius * Math.sin(a));
				Vec3 tip = point.add(0, h, 0);
				CombatRenderer.quad(out, prev, point, tip, crest, rim, .17 * opacity);
				CombatRenderer.line(out, crest, tip, .021, petal, .73 * opacity);
				if (i % 4 == 0) CombatRenderer.line(out, point, tip, .014, petal, .45 * opacity);
				prev = point;
				crest = tip;
			}
		}
		for (Sprout bud : buds) {
			if (bud.distance > radius) break;
			double age = t - Math.asin((bud.distance - .7) / 13.3) * 64 / Math.PI;
			double grow = Math.clamp(age / 9, 0, 1);
			double height = bud.height * grow;
			double a = bud.rotation;
			Vec3 root = bud.root.subtract(eye);
			Vec3 top = root.add(.16 * Math.sin(t * .075 + a) * height, height, .11 * Math.cos(a) * height);
			Vec3 side = new Vec3(Math.cos(a), 0, Math.sin(a));
			Vec3 mid = root.lerp(top, .62);
			Vec3 bend = mid.add(side.scale(.11 * grow));
			CombatRenderer.line(out, root, bend, .025 * grow, rim, .92 * alpha);
			CombatRenderer.line(out, bend, top, .017 * grow, rim, .83 * alpha);
			// Petals peel away in the updraft. Snowy casts instead branch like frost.
			double drift = Math.max(0, age - 24 - 5 * Math.sin(a)) * .047;
			for (int k = 0; k < 5; k++) {
				double b = a + k * Math.TAU / 5 + drift * 1.8;
				Vec3 axis = new Vec3(Math.cos(b), .5 + .24 * Math.sin(b + t * .12), Math.sin(b));
				Vec3 wing = new Vec3(-axis.z, 0, axis.x).scale((season ? .034 : .086) * grow);
				Vec3 origin = top.add(axis.scale(drift * .59)).add(0, drift * (1 + k * .17), 0);
				Vec3 spine = axis.scale((season ? .42 : .25) * grow);
				Vec3 middle = origin.add(spine.scale(.58));
				CombatRenderer.quad(out, origin, middle.add(wing), origin.add(spine), middle.subtract(wing),
						k % 3 == 0 ? rim : petal, alpha * .86);
			}
		}
	}
}
