package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.CombatCue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Snapshot the victim's pose once. Project each box onto the caster's view, then union
 * the scan lines so the mark has no seams or overlapping transparent body parts. */
final class VoidPrint {
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final int SIZE = 64;
	private record Strip(double left, double right, double y) {}
	private final List<Strip> strips = new ArrayList<>();
	private final Vec3 origin, side, up, center;
	private final double height, width, step;

	VoidPrint(Minecraft client, CombatCue cue) {
		var entity = client.level.getEntity(cue.target());
		var normal = cue.to();
		var forward = cue.direction().multiply(1, 0, 1).normalize();
		if (forward.lengthSqr() < .1) forward = new Vec3(0, 0, 1);
		boolean ground = Math.abs(normal.y) > .5;
		up = ground ? forward : UP;
		side = normal.lengthSqr() < .1 ? forward.cross(UP) : up.cross(normal).normalize();
		height = Math.clamp(cue.height() * (ground ? 1.64 : 1.11), .55, 6);
		center = ground ? cue.from().add(up.scale(height * .5)) : cue.from();
		origin = entity == null ? center : entity.getBoundingBox().getCenter();
		var boxes = new ArrayList<Vector3f[]>();
		if (entity instanceof LivingEntity living) {
			try {
				// Lay upright figures flat at their feet. Projecting an oblique camera
				// angle onto the floor would merge the arms with the chest.
				boolean upright = ground && (cue.shape() == 0 || cue.shape() == 4 || cue.shape() == 7);
				double yaw = Math.toRadians(living.yBodyRot);
				Vec3 axis = upright ? new Vec3(Math.cos(yaw), 0, Math.sin(yaw)) : forward.cross(UP);
				snapshot(client, living, axis, boxes);
			} catch (RuntimeException incompatibleModel) {
				// A custom renderer may require an active render pass. Fall back to its body class.
				boxes.clear();
			}
			if (living.isDeadOrDying()) living.setInvisible(true);
		}
		if (boxes.isEmpty()) {
			width = cue.width() * 1.44;
			String[] mask = CombatAsh.mask(cue.shape());
			step = 1.0 / mask.length;
			for (int y = 0; y < mask.length; y++) {
				for (int x = 0; x < 12;) {
					if (mask[y].charAt(x) == '0') { x++; continue; }
					int left = x++;
					while (x < 12 && mask[y].charAt(x) != '0') x++;
					strips.add(new Strip(left / 12.0 - .5, x / 12.0 - .5, .5 - (y + .5) * step));
				}
			}
		} else {
			step = 1.0 / SIZE;
			width = Math.clamp(raster(boxes) * cue.height() * 1.11, cue.width() * .72, cue.width() * 2.6);
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void snapshot(Minecraft client, LivingEntity living, Vec3 side, List<Vector3f[]> boxes) {
		if (!(client.getEntityRenderDispatcher().getRenderer(living) instanceof LivingEntityRenderer renderer)) return;
		var model = renderer.getModel();
		var state = renderer.createRenderState(living, 0f);
		double yaw = Math.toRadians(living.yBodyRot);
		double ax = side.x * Math.cos(yaw) + side.z * Math.sin(yaw);
		double az = side.x * Math.sin(yaw) - side.z * Math.cos(yaw);
		try {
			model.setupAnim(state);
			model.root().visit(new PoseStack(), (pose, name, index, cube) -> {
				if (boxes.size() >= 96) return;
				var corners = new Vector3f[8];
				for (int i = 0; i < 8; i++) {
					var p = new Vector3f((i & 1) == 0 ? cube.minX : cube.maxX,
							(i & 2) == 0 ? cube.minY : cube.maxY, (i & 4) == 0 ? cube.minZ : cube.maxZ);
					pose.pose().transformPosition(p.mul(.0625f));
					if (!p.isFinite()) return;
					corners[i] = p.set((float) (p.x * ax + p.z * az), p.y, 0);
				}
				boxes.add(corners);
			});
		} finally {
			model.resetPose();
		}
	}

	private double raster(List<Vector3f[]> boxes) {
		double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
		for (var box : boxes) for (var p : box) {
			x0 = Math.min(x0, p.x); x1 = Math.max(x1, p.x);
			y0 = Math.min(y0, p.y); y1 = Math.max(y1, p.y);
		}
		double dx = Math.max(.001, x1 - x0), dy = Math.max(.001, y1 - y0);
		for (int row = 0; row < SIZE; row++) {
			double y = y0 + (row + .5) * dy / SIZE;
			long bits = 0;
			for (var box : boxes) {
				double lo = x1, hi = x0;
				for (int i = 0; i < 8; i++) for (int axis = 1; axis <= 4; axis <<= 1) {
					if ((i & axis) != 0) continue;
					var a = box[i]; var b = box[i | axis];
					if ((a.y <= y) == (b.y <= y)) continue;
					double x = a.x + (b.x - a.x) * ((y - a.y) / (b.y - a.y));
					lo = Math.min(lo, x); hi = Math.max(hi, x);
				}
				if (hi <= lo) continue;
				int l = Math.clamp((int) ((lo - x0) * SIZE / dx), 0, SIZE - 1);
				int r = Math.clamp((int) Math.ceil((hi - x0) * SIZE / dx), l + 1, SIZE);
				bits |= (-1L << l) & (-1L >>> (SIZE - r));
			}
			while (bits != 0 && strips.size() < 320) {
				int l = Long.numberOfTrailingZeros(bits);
				int r = l + Long.numberOfTrailingZeros(~(bits >>> l));
				strips.add(new Strip(l * step - .5, r * step - .5, .5 - (row + .5) * step));
				bits = r >= SIZE ? 0 : bits & (-1L << r);
			}
		}
		return dx / dy;
	}

	void draw(VertexConsumer out, CombatCue cue, Vec3 eye, double age, double opacity, boolean low) {
		var p = origin.subtract(eye);
		if (age < 9 && p.lengthSqr() > .36) {
			double f = 1 - age / 9;
			Vec3 axis = UP.cross(p).normalize();
			if (axis.lengthSqr() < .01) axis = side;
			Vec3 vertical = p.cross(axis).normalize();
			double reach = Math.max(width, cue.height()) * (1.75 - f * .55);
			if (!low) {
				// A local photographic flash, never a full-screen white overlay.
				for (int i = 1; i <= 5; i++) {
					Vec3 x = axis.scale(reach * .34 * i);
					CombatRenderer.line(out, p.subtract(x), p.add(x), reach * .042 / i,
							cue.dark() ? 0x101010 : 0xfff9de, opacity * f * f);
				}
			}
			for (var s : strips) {
				Vec3 row = p.add(vertical.scale(s.y * cue.height()));
				CombatRenderer.line(out, row.add(axis.scale(s.left * width)), row.add(axis.scale(s.right * width)),
						step * cue.height() * .64, low || cue.dark() ? 0x030304 : 0xfffef0, opacity * f);
			}
		}
		if (cue.to().lengthSqr() < .5) return;
		var base = center.subtract(eye);
		double charTime = Math.max(0, 1 - age / 18);
		Vec3 half = up.scale(height * step * .51);
		for (var s : strips) {
			Vec3 row = base.add(up.scale(height * s.y));
			Vec3 a = row.add(side.scale(s.left * width)), b = row.add(side.scale(s.right * width));
			if (!low && charTime > 0) {
				var rim = side.scale(.068 * charTime);
				CombatRenderer.quad(out, a.subtract(rim).subtract(half), b.add(rim).subtract(half),
						b.add(rim).add(half), a.subtract(rim).add(half), cue.dark() ? 0x656568 : 0xffc27b, opacity * charTime);
			}
			CombatRenderer.quad(out, a.subtract(half), b.subtract(half), b.add(half), a.add(half), 0x030304, opacity * .98);
		}
	}
}
