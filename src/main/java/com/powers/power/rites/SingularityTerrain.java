package com.powers.power.rites;

import com.powers.PowersBlocks;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.WeakHashMap;

/** Samples the first exposed surface on each ray. No block entities, item drops, tickets or falling entities. */
public final class SingularityTerrain {
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS
			| Block.UPDATE_SKIP_ON_PLACE | Block.UPDATE_KNOWN_SHAPE;
	private static final WeakHashMap<MinecraftServer, Budget> BUDGETS = new WeakHashMap<>();
	private static final class Budget {
		int tick, rays, writes;
	}

	private SingularityTerrain() {}

	static void consume(ServerPlayer owner, Vec3 center, int age, boolean dark) {
		if (age < 200 && age % 4 != 0) return;
		ServerLevel level = owner.level();
		var server = level.getServer();
		var budget = BUDGETS.computeIfAbsent(server, ignored -> new Budget());
		int tick = server.getTickCount();
		if (budget.tick != tick) {
			budget.tick = tick;
			budget.rays = budget.writes = 0;
		}
		if (budget.rays >= 160 || budget.writes >= 32 || !ResolvedPowerPolicy.resolve(level).allowTerrainDamage()
				|| !SingularityBounds.permitted(level, owner, center)) return;
		int limit = switch (OrbitMotion.stage(age)) {
			case 0 -> 1;
			case 1 -> 2;
			case 2 -> 5;
			default -> 10;
		};
		int attempts = limit * 4;
		double reach = Math.min(OrbitMotion.pullRadius(age), 3.5 + 2 * OrbitMotion.radius(age));
		// Use server time, not the saturated age, so mature holes keep sampling new surfaces.
		int phase = tick * 67 + owner.getId() * 17;
		for (int i = 0; i < attempts && budget.rays < 160 && budget.writes < 32; i++) {
			budget.rays++;
			double angle = (phase + i) * 2.399963229728653;
			// Half of the sky was invisible to the old cone, leaving unsupported roofs.
			// Sweep both poles explicitly and rotate the remaining rays over the sphere.
			double y = i == 0 && (age <= 4 || tick % 20 == 0) ? -1
					: i == 1 && tick % 5 == 0 ? 1 : Math.floorMod(phase * 31 + i * 37, 100) * .02 - .99;
			double horizontal = Math.sqrt(1 - y * y);
			Vec3 end = center.add(Math.cos(angle) * horizontal * reach, y * reach, Math.sin(angle) * horizontal * reach);
			if (!SingularityBounds.loaded(level, center, end)) continue;
			BlockPos hit = BlockGetter.traverseBlocks(center, end, level,
					(world, pos) -> world.getBlockState(pos).isAir() ? null : pos.immutable(), ignored -> null);
			if (hit == null) continue;
			var state = extract(owner, center, hit);
			if (state == null) continue;
			budget.writes++;
			OrbitCue.debris(owner, center, dark, hit, state);
			if (--limit == 0) break;
		}
	}

	/** Returns the exact, pre-edit state only after the world accepted the removal. */
	public static BlockState extract(ServerPlayer owner, Vec3 center, BlockPos pos) {
		ServerLevel level = owner.level();
		if (!LoadedChunks.contains(level, pos) || !level.getWorldBorder().isWithinBounds(pos)) return null;
		var state = level.getBlockState(pos);
		if (state.isAir() || state.hasBlockEntity() || !state.getFluidState().isEmpty()
				|| state.is(BlockTags.PORTALS) || state.is(BlockTags.NETHER_PORTAL_FRAME)
				|| state.is(BlockTags.WITHER_IMMUNE) || state.is(BlockTags.DRAGON_IMMUNE)
				|| state.is(PowersBlocks.DARKNESS) || state.is(PowersBlocks.PURE_LIGHT)
				|| state.getDestroySpeed(level, pos) < 0 || AmethystDampening.isDampenedAt(level, pos)
				|| !PowerProtection.mayAffectBlock(owner, level, pos)
				|| SpellFieldManager.firstHarmfulRayIntercept(level, owner.getUUID(), center, Vec3.atCenterOf(pos)).isPresent()
				|| level.getBlockState(pos) != state) return null;
		if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS)) return null;
		ScarMemory.record(level, pos, state);
		return state;
	}
}
