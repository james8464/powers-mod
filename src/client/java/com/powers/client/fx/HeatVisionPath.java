package com.powers.client.fx;

import net.minecraft.world.phys.Vec3;

/** Two eye sockets in camera space, aimed at the same server contact. */
record HeatVisionPath(Vec3 left, Vec3 right, Vec3 side, Vec3 up, Vec3 contact, boolean firstPerson, double scale) {
	/** Project just outside the viewport, even during FOV changes or a camera roll. */
	static HeatVisionPath firstPerson(CombatVision view, Vec3 contact) {
		Vec3 left = view.point(-1.05, -.26, .095f);
		Vec3 right = view.point(1.05, -.26, .095f);
		Vec3 side = left.subtract(right).normalize();
		Vec3 up = view.point(0, 0, .095f).cross(side).normalize();
		return new HeatVisionPath(left, right, side, up, contact, true, view.vertical());
	}

	static HeatVisionPath thirdPerson(Vec3 eye, Vec3 contact, float pitch, float yaw, double size) {
		double scale = Math.clamp(size, .0625, 16);
		Vec3 forward = Vec3.directionFromRotation(pitch, yaw).normalize();
		double radians = Math.toRadians(yaw);
		Vec3 horizontal = new Vec3(Math.cos(radians), 0, Math.sin(radians));
		Vec3 up = forward.cross(horizontal).normalize();
		Vec3 side = up.cross(forward);
		// Rotate around the neck. The face is four pixels in front of the pivot,
		// plus the outer skin layer.
		Vec3 center = eye.subtract(0, .12 * scale, 0).add(up.scale(.12 * scale)).add(forward.scale(.29 * scale));
		Vec3 half = side.scale(.125 * scale);
		return new HeatVisionPath(center.add(half), center.subtract(half), side, up, contact, false, scale);
	}

	/** Avoid projecting a stale endpoint across the viewer after a sudden turn or point-blank hit. */
	boolean visibleRay() {
		return contact.subtract(left).dot(side.cross(up)) > .04 * scale;
	}

	/** Perspective-correct progress keeps a glint visible as it traverses a long ray near the camera. */
	double along(Vec3 eye, double progress) {
		if (!firstPerson) return progress;
		Vec3 forward = side.cross(up);
		double near = eye.dot(forward);
		double far = Math.max(near, contact.dot(forward));
		return progress * near / ((1 - progress) * far + progress * near);
	}

	double startWidth() {
		return (firstPerson ? .0028 : .031) * scale;
	}

	double endWidth() {
		return Math.min(.034 * Math.sqrt(scale), .009 * contact.length());
	}
}
