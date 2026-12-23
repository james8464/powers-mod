package com.powers.util;

import java.util.ArrayList;
import java.util.List;

/** Stateful, allocation-bounded traversal of integer positions inside a sphere. */
public final class BoundedSphereCursor {
	/** Serializable exact traversal state; the next call starts at x/y/z. */
	public record Snapshot(int radius, int x, int y, int z, boolean finished) {
	}

	/** Immutable offset relative to the caller's chosen centre. */
	public record Offset(int x, int y, int z) {
	}

	private final int radius;
	private int x;
	private int y;
	private int z;
	private boolean finished;

	public BoundedSphereCursor(int radius) {
		this.radius = Math.max(0, radius);
		this.x = -this.radius;
		this.y = -this.radius;
		this.z = -this.radius;
	}

	public BoundedSphereCursor(Snapshot snapshot) {
		this.radius = Math.max(0, snapshot.radius());
		this.x = Math.clamp(snapshot.x(), -radius, radius + 1);
		this.y = Math.clamp(snapshot.y(), -radius, radius);
		this.z = Math.clamp(snapshot.z(), -radius, radius);
		this.finished = snapshot.finished() || this.x > radius;
	}

	/** Examines at most {@code maximumChecks} cube positions and returns those in the sphere. */
	public List<Offset> take(int maximumChecks) {
		if (maximumChecks <= 0 || finished) {
			return List.of();
		}
		List<Offset> result = new ArrayList<>(maximumChecks);
		int checked = 0;
		while (!finished && checked++ < maximumChecks) {
			int currentX = x;
			int currentY = y;
			int currentZ = z;
			advance();
			long distanceSquared = (long) currentX * currentX
					+ (long) currentY * currentY + (long) currentZ * currentZ;
			if (distanceSquared <= (long) radius * radius) {
				result.add(new Offset(currentX, currentY, currentZ));
			}
		}
		return result;
	}

	/** Computes a write-ahead boundary without allocating or traversing a volume of offsets. */
	public Snapshot preview(int checks) {
		if (finished || checks <= 0) return snapshot();
		long width = 2L * radius + 1;
		long nextZ = (long) z + radius + checks;
		long nextY = (long) y + radius + nextZ / width;
		long nextX = x + nextY / width;
		if (nextX > radius) return new Snapshot(radius, radius + 1, -radius, -radius, true);
		return new Snapshot(radius, (int) nextX, (int) (nextY % width - radius),
				(int) (nextZ % width - radius), false);
	}

	/** Resumable non-allocating traversal. A visitor may yield after consuming a position. */
	public void visit(int checks, Snapshot boundary, Visitor visitor) {
		if (boundary.radius() != radius) throw new IllegalArgumentException("Mismatched sphere radius");
		while (checks-- > 0 && !finished
				&& (x != boundary.x() || y != boundary.y() || z != boundary.z())) {
			int ox = x, oy = y, oz = z;
			advance();
			if ((long) ox * ox + (long) oy * oy + (long) oz * oz <= (long) radius * radius
					&& !visitor.visit(ox, oy, oz)) return;
		}
	}

	@FunctionalInterface
	public interface Visitor {
		boolean visit(int x, int y, int z);
	}

	public boolean finished() {
		return finished;
	}

	public Snapshot snapshot() {
		return new Snapshot(radius, x, y, z, finished);
	}

	private void advance() {
		if (++z <= radius) {
			return;
		}
		z = -radius;
		if (++y <= radius) {
			return;
		}
		y = -radius;
		if (++x > radius) {
			finished = true;
		}
	}
}
