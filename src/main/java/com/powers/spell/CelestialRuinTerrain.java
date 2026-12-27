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
	static final int COLUMNS_PER_TICK = 1_536;
	private static final int BOWL_WRITES = 28_672;
	private static final long BOWL_NANOS = 10_000_000L;
	private static final int CORE_WRITES = 14_336;
	private static final int FRONT_WRITES = 9_216;
	private static final long SLICE_NANOS = 5_000_000L;
	private final ServerLevel level;
	private final BlockPos center;
	private final ResolvedPowerPolicy policy;
	private final BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
	private final boolean expanded;
	private final int rank;
	// One X slice revisits the same 16 Z chunks up to 241 times. Keep handles only
	// for this batch. Read live states and still route every mutation through the world.
	private final LevelChunk[] chunks = new LevelChunk[64];
	private int writes;
	private int inspected;

	CelestialRuinTerrain(ServerLevel level, BlockPos center, boolean expanded, ResolvedPowerPolicy policy) {
		this(level, center, expanded, policy, 0);
	}

	CelestialRuinTerrain(ServerLevel level, BlockPos center, boolean expanded, ResolvedPowerPolicy policy, int rank) {
		this.rank = rank;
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

	/** Cut centre first, bottom up. Removing the surface last avoids rescanning
	 * the heightmap for every single block. Stop only between whole columns. */
	int bowl(int step, int windowEnd) {
		if (!policy.allowTerrainDamage()) return windowEnd;
		long start = System.nanoTime();
		writes = 0;
		int end = Math.min(windowEnd, step + COLUMNS_PER_TICK);
		while (step < end && writes < BOWL_WRITES) {
			excavate(CelestialRuinFront.x(step), CelestialRuinFront.z(step));
			step++;
			if (System.nanoTime() - start >= BOWL_NANOS) break;
		}
		return step;
	}

	void excavate(int dx, int dz) {
		excavate(dx, dz, true);
	}

	private void excavate(int dx, int dz, boolean ticketed) {
		int x = center.getX() + dx;
		int z = center.getZ() + dz;
		int depth = HeavenfallBowl.depth(dx, dz, x, z, rank);
		if (depth <= 0) return;
		target.set(x, center.getY(), z);
		if (!level.getWorldBorder().isWithinBounds(target)) return;
		var chunk = chunk(x, z, ticketed);
		if (chunk == null) return;
		int floor = Math.max(level.getMinY(), center.getY() - depth);
		int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
		// A shallow lip can still sever a village at street level. Include its roofs
		// without scanning empty sky or extending the blast below ground.
		int overhead = rank > 0 ? Math.max(24, depth) : depth;
		int ceiling = Math.min(level.getMaxY() - 1, Math.min(top + 1, center.getY() + overhead));
		// A flat test world may have just three layers above bedrock. Keep the
		// lowest replaceable layer for the burn, even if the wave arrived first.
		while (floor < ceiling && chunk.getBlockState(target.setY(floor)).is(Blocks.BEDROCK)) floor++;
		for (int y = floor + 1; y <= ceiling; y++) {
			if (chunk.getSection(chunk.getSectionIndex(y)).hasOnlyAir()) {
				y |= 15;
				continue;
			}
			target.setY(y);
			replace(chunk, Blocks.AIR.defaultBlockState());
		}
		if (floor < ceiling && policy.celestialRuinTerrainDamage()) {
			fuse(chunk, floor, true);
		}
	}

	/** Advance only whole surface samples. Both fronts resume from the same saved step. */
	int shock(int step, int windowEnd, int bowlStep) {
		if (!policy.allowTerrainDamage()) return windowEnd;
		int end = Math.min(windowEnd, step + CelestialRuinRules.AFTERSHOCK_WORK_PER_TICK);
		long start = System.nanoTime();
		writes = 0;
		// The core and surface share one tick budget. Transfer the freed core
		// slice to the outward wave as soon as all ticketed columns are done.
		boolean coreDone = expanded && bowlStep >= CelestialRuinFront.CORE_COLUMNS;
		long nanos = SLICE_NANOS + (coreDone ? BOWL_NANOS : 0);
		int limit = FRONT_WRITES + (coreDone ? BOWL_WRITES : 0);
		while (step < end && writes < limit) {
			if (expanded && policy.celestialRuinTerrainDamage()) {
				int stop = CelestialRuinFront.start(step + 1);
				// Lagging surface work must never dig away a finished floor.
				for (int i = Math.max(bowlStep >= 0 ? CelestialRuinFront.CORE_COLUMNS : 0, CelestialRuinFront.start(step)); i < stop; i++) {
					int dx = CelestialRuinFront.x(i), dz = CelestialRuinFront.z(i);
					int radius = CelestialRuinRules.craterRadius(rank);
					// Only the original core is ticketed. Sample larger rims in loaded chunks.
					if (rank > 0 && i >= CelestialRuinFront.CORE_COLUMNS && dx * dx + dz * dz < radius * radius) {
						excavate(dx, dz, false);
					} else column(dx, dz, 0);
				}
			}
			var ray = CelestialRuinRules.aftershockOffset(step);
			double distance = Math.hypot(ray.x(), ray.z());
			// The inner samples are already covered by the expanding excavation.
			if (!expanded || distance > CelestialRuinRules.SURFACE_RADIUS) {
				int depth = CelestialRuinRules.structuralScarDepth(distance, step * 31);
				if (depth > 0) {
					double scale = CelestialRuinRules.damageRadius(rank) / (double) CelestialRuinRules.DAMAGE_RADIUS;
					int x = (int) Math.round(ray.x() * scale), z = (int) Math.round(ray.z() * scale);
					column(x, z, depth + rank / 3);
					if (expanded && distance < 2_400 && policy.celestialRuinTerrainDamage()) {
						// Let the loaded outer streaks split into wider fractures.
						int side = (step & 1) == 0 ? 1 : -1;
						int dx = Math.abs(ray.z()) > Math.abs(ray.x()) ? side : 0;
						column(x + dx, z + (dx == 0 ? side : 0), Math.max(1, depth + rank / 3 - 1));
					}
				}
			}
			step++;
			if ((step & 3) == 0 && System.nanoTime() - start >= nanos) break;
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
		if (expanded && policy.celestialRuinTerrainDamage() && bottom <= level.getMinY() + 5) {
			int foundation = level.getMinY();
			while (foundation < top && chunk.getBlockState(target.setY(foundation)).is(Blocks.BEDROCK)) foundation++;
			bottom = Math.max(bottom, foundation + 1);
		}
		for (int y = top; y >= bottom; y--) {
			target.setY(y);
			// A blocked column keeps its foundations. Never mine through a protected chest.
			if (!replace(chunk, Blocks.AIR.defaultBlockState())) return;
		}
		if (expanded && depth >= 2 && bottom > level.getMinY() && policy.celestialRuinTerrainDamage()) {
			fuse(chunk, bottom - 1, false);
		}
	}

	/** Soul fire burns without spreading across claim boundaries. Both positions
	 * must independently pass terrain, safe-zone and adapter checks. */
	private void fuse(LevelChunk chunk, int floor, boolean core) {
		target.setY(floor);
		BlockState initial = chunk.getBlockState(target);
		if (initial.isAir() || !initial.getFluidState().isEmpty()) return;
		// A surviving sediment layer vitrifies in place. Its glass or ceramic
		// surface takes precedence over the soul-fire seam and cannot ignite.
		if (initial.is(Blocks.SAND) || initial.is(Blocks.RED_SAND) || initial.is(Blocks.CLAY)) {
			replace(chunk, (initial.is(Blocks.CLAY) ? Blocks.TERRACOTTA : Blocks.GLASS).defaultBlockState());
			return;
		}
		int x = target.getX(), z = target.getZ();
		double vein = HeavenfallBowl.vein(x, z);
		double seam = Math.abs(vein);
		int grain = HeavenfallBowl.mix(x, z) & 255;
		boolean burn = rank == 0 ? HeavenfallBowl.burns(x, z, core)
				: seam < .09 && grain < (core ? 66 : 22);
		Block rock;
		if (burn) rock = Blocks.SOUL_SOIL;
		else if (seam < .045 + grain * .00012) rock = Blocks.MAGMA_BLOCK;
		else if (seam < .19 + grain * .0003) rock = Blocks.OBSIDIAN;
		else if (vein > .58 + grain * .0009) rock = Blocks.BASALT;
		else rock = Blocks.BLACKSTONE;
		if (!replace(chunk, rock.defaultBlockState()) || !burn || !chunk.getBlockState(target).is(rock)) return;
		if (floor + 1 >= level.getMaxY()) return;
		target.setY(floor + 1);
		BlockState air = chunk.getBlockState(target);
		if (air.isAir() && PowerProtection.mayAffectBlock(level, target, policy, air)
				&& chunk.getBlockState(target) == air && chunk.getBlockState(target.below()).is(Blocks.SOUL_SOIL)
				&& level.setBlock(target, Blocks.SOUL_FIRE.defaultBlockState(), FLAGS)) writes++;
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
		if ((!livingForce && state.getDestroySpeed(level, target) < 0) || !CelestialRuinRules.shouldDestroy(livingForce,
				policy.celestialRuinTerrainDamage(), state.hasBlockEntity(), policy.celestialRuinBlockEntityDamage())
				|| !PowerProtection.mayAffectBlock(level, target, policy, state)) return false;
		if (chunk.getBlockState(target) != state) return false;
		if (state == replacement) return true;
		if (!level.setBlock(target, replacement, FLAGS)) return false;
		writes++;
		return true;
	}
}
