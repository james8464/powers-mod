package com.powers.spell;

import com.powers.PowersBlocks;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedSphereCursor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tick-local, protection-aware excavation. No peripheral column may request a chunk load. */
final class CelestialRuinTerrain {
	// Neighbour propagation across the loaded perimeter can synchronously generate chunks.
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS
			| Block.UPDATE_SKIP_ON_PLACE | Block.UPDATE_KNOWN_SHAPE;
	private static final int CORE_WRITES = 8_192;
	private static final int FRONT_WRITES = 6_144;
	private static final long SLICE_NANOS = 5_000_000L;
	private final ServerLevel level;
	private final BlockPos center;
	private final ResolvedPowerPolicy policy;
	private final BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
	private final boolean expanded;
	// One X slice revisits the same 16 Z chunks up to 241 times. Keep handles only
	// for this batch. Read live states and still route every mutation through the world.
	private final LevelChunk[] chunks = new LevelChunk[64];
	private int writes;
	private int inspected;

	CelestialRuinTerrain(ServerLevel level, BlockPos center, boolean expanded, ResolvedPowerPolicy policy) {
		this.level = level;
		this.center = center;
		this.expanded = expanded;
		this.policy = policy;
	}

	/** The full core is ticketed. Yield on real edits as well as inspected cube positions. */
	void crater(BoundedSphereCursor cursor, BoundedSphereCursor.Snapshot boundary) {
		long start = System.nanoTime();
		writes = 0;
		inspected = 0;
		if (!policy.allowTerrainDamage()) return;
		cursor.visit(CelestialRuinRules.BLOCKS_PER_TICK, boundary, (x, y, z) -> {
			target.set(center.getX() + x, center.getY() + y, center.getZ() + z);
			if (target.getY() >= level.getMinY() && target.getY() < level.getMaxY()
					&& level.getWorldBorder().isWithinBounds(target)) {
				LevelChunk chunk = chunk(target.getX(), target.getZ(), true);
				if (!chunk.getSection(chunk.getSectionIndex(target.getY())).hasOnlyAir()) {
					replace(chunk, Blocks.AIR.defaultBlockState());
				}
			}
			return writes < CORE_WRITES && ((++inspected & 255) != 0 || System.nanoTime() - start < SLICE_NANOS);
		});
	}

	/** Advance only whole surface samples. Both fronts resume from the same saved step. */
	int shock(int step, int windowEnd) {
		if (!policy.allowTerrainDamage()) return windowEnd;
		int end = Math.min(windowEnd, step + CelestialRuinRules.AFTERSHOCK_WORK_PER_TICK);
		long start = System.nanoTime();
		writes = 0;
		while (step < end && writes < FRONT_WRITES) {
			if (expanded && policy.celestialRuinTerrainDamage()) {
				int stop = CelestialRuinFront.start(step + 1);
				for (int i = CelestialRuinFront.start(step); i < stop; i++) {
					column(CelestialRuinFront.x(i), CelestialRuinFront.z(i), 0);
				}
			}
			var ray = CelestialRuinRules.aftershockOffset(step);
			double distance = Math.hypot(ray.x(), ray.z());
			// The inner samples are already covered by the expanding excavation.
			if (!expanded || distance > CelestialRuinRules.SURFACE_RADIUS) {
				int depth = CelestialRuinRules.structuralScarDepth(distance, step * 31);
				if (depth > 0) column(ray.x(), ray.z(), depth);
			}
			step++;
			if ((step & 15) == 0 && System.nanoTime() - start >= SLICE_NANOS) break;
		}
		return step;
	}

	/** A zero ray depth selects the continuous near-field surface rather than a distant streak. */
	void column(int dx, int dz, int rayDepth) {
		int x = center.getX() + dx;
		int z = center.getZ() + dz;
		target.set(x, center.getY(), z);
		if (!level.getWorldBorder().isWithinBounds(target)) return;
		var chunk = chunk(x, z, false);
		if (chunk == null) return;
		int depth = rayDepth == 0 ? CelestialRuinFront.depth(dx, dz) : rayDepth;
		if (depth <= 0) return;
		int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15);
		if (top < level.getMinY() || top >= level.getMaxY()) return;
		int bottom = Math.max(level.getMinY(), top - depth + 1);
		for (int y = top; y >= bottom; y--) {
			target.setY(y);
			// A blocked column keeps its foundations. Never mine through a protected chest.
			if (!replace(chunk, Blocks.AIR.defaultBlockState())) return;
		}
		// Inert fused rock leaves a permanent scar without spreading fire into protected land.
		if (expanded && depth >= 4 && bottom > level.getMinY() && policy.celestialRuinTerrainDamage()) {
			target.setY(bottom - 1);
			replace(chunk, ((dx * 31 ^ dz) & 7) == 0 ? Blocks.OBSIDIAN.defaultBlockState()
					: Blocks.BLACKSTONE.defaultBlockState());
		}
	}

	private LevelChunk chunk(int x, int z, boolean ticketed) {
		int cx = x >> 4, cz = z >> 4;
		int slot = (cx * 17 + cz) & (chunks.length - 1);
		var hit = chunks[slot];
		if (hit != null && hit.getPos().x() == cx && hit.getPos().z() == cz) return hit;
		// Only the core has passed the complete ticket readiness check. Outer rays
		// must never wait for a chunk or generate one beyond the loaded perimeter.
		var chunk = ticketed ? level.getChunk(cx, cz) : level.getChunkSource().getChunkNow(cx, cz);
		if (chunk != null) chunks[slot] = chunk;
		return chunk;
	}

	private boolean replace(LevelChunk chunk, BlockState replacement) {
		BlockState state = chunk.getBlockState(target);
		if (state.isAir()) return true;
		boolean livingForce = state.is(PowersBlocks.DARKNESS) || state.is(PowersBlocks.PURE_LIGHT);
		if (state.is(Blocks.BEDROCK) || !CelestialRuinRules.shouldDestroy(livingForce,
				policy.celestialRuinTerrainDamage(), state.hasBlockEntity(), policy.celestialRuinBlockEntityDamage())
				|| !PowerProtection.mayAffectBlock(level, target, policy, state)) return false;
		if (level.setBlock(target, replacement, FLAGS)) writes++;
		return true;
	}
}
