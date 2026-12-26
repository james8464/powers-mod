package com.powers.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Short contact trace for one horizontal wave. Never retains a level between beats. */
final class RingSurface {
	private final Column column;
	private int lastX = Integer.MIN_VALUE, lastZ;
	private double lastTop;

	interface Column {
		double top(int x, int z);
	}

	private RingSurface(Column column) {
		this.column = column;
	}

	static RingSurface near(ClientLevel level, Vec3 anchor) {
		var cell = new BlockPos.MutableBlockPos();
		int start = (int) Math.floor(anchor.y - .001);
		return resolve(anchor, (x, z) -> {
			if (!level.hasChunk(x >> 4, z >> 4)) return Double.NaN;
			// One step uphill, the normal support, or up to two blocks of fresh excavation.
			for (int y = start; y >= start - 3; y--) {
				cell.set(x, y, z);
				if (level.isOutsideBuildHeight(cell)) continue;
				var block = level.getBlockState(cell);
				var shape = block.getCollisionShape(level, cell);
				if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
				if (!block.getFluidState().isEmpty()) return y + 1;
			}
			return Double.NaN;
		});
	}

	static RingSurface resolve(Vec3 anchor, Column probe) {
		var ring = new RingSurface(probe);
		// Cast anchors are one block above the feet. Leave aerial clashes in the air.
		return Math.abs(ring.height(anchor.x, anchor.z) + 1 - anchor.y) <= .55 ? ring : null;
	}

	// The loop visits a circle in order, so adjacent samples usually share a column.
	double height(double x, double z) {
		int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
		if (bx != lastX || bz != lastZ) {
			lastX = bx;
			lastZ = bz;
			lastTop = column.top(bx, bz);
		}
		return lastTop;
	}
}
