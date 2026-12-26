package com.powers.power.rites;

import com.powers.config.PowersConfigLoader;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtection;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Top-down excavation of ordinary surface rock only. The owner can mend one crater per session at a time. */
final class CelestialCrater {
	private static final Set<Block> ROCK = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT,
			Blocks.ROOTED_DIRT, Blocks.STONE, Blocks.ANDESITE, Blocks.DIORITE, Blocks.GRANITE,
			Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF, Blocks.PODZOL, Blocks.MYCELIUM,
			Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.SNOW_BLOCK, Blocks.NETHERRACK, Blocks.END_STONE);
	private record Cut(ResourceKey<Level> dimension, Map<BlockPos, BlockState> removed) {}
	private static final Map<UUID, Cut> LAST = new HashMap<>();
	private static final List<BlockPos> BOWL = bowl();

	private CelestialCrater() {}

	private static List<BlockPos> bowl() {
		List<BlockPos> cells = new ArrayList<>();
		for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) for (int y = 0; y >= -7; y--) {
			if (x*x + z*z + 4*y*y <= 144) cells.add(new BlockPos(x, y, z));
		}
		cells.sort(Comparator.comparingDouble(p -> {
			int x = p.getX(), z = p.getZ(), y = p.getY();
			// A broad lip and seven asymmetric fractures survive even on a small terrain budget.
			double angle = Math.atan2(z, x);
			double fissure = Math.pow(.5 + .5 * Math.sin(7 * angle + .7 * Math.cos(3 * angle)), 5);
			return (x*x + z*z) * (1 - .53 * fissure + .08 * Math.sin(x * 1.3 + z * .46))
					+ 23 * Math.abs(y) + y * y;
		}));
		return List.copyOf(cells);
	}

	static void carve(ServerLevel level, ServerPlayer owner, Vec3 point, boolean moon) {
		if (!ResolvedPowerPolicy.resolve(level).allowTerrainDamage()) return;
		int limit = Math.min(512, PowersConfigLoader.get().terrainScars().maxBlocksPerCast());
		Map<BlockPos, BlockState> removed = new HashMap<>();
		BlockPos center = BlockPos.containing(point.add(0, -.08, 0));
		int inspected = 0;
		for (var offset : BOWL) {
			if (++inspected > limit * 3 + 24 || removed.size() >= limit) break;
			BlockPos pos = center.offset(moon ? -offset.getX() : offset.getX(), offset.getY(), offset.getZ());
			if (!inBounds(level, pos)) continue;
			BlockState old = level.getBlockState(pos);
			if (!ROCK.contains(old.getBlock()) || old.hasBlockEntity() || !old.getFluidState().isEmpty()
					|| !level.getBlockState(pos.above()).isAir()
					|| !PowerProtection.mayAffectBlock(owner, level, pos)
					|| AmethystDampening.isDampenedAt(level, pos)) continue;
			if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3)) removed.put(pos, old);
		}
		if (!removed.isEmpty()) LAST.put(owner.getUUID(), new Cut(level.dimension(), removed));
	}

	private static boolean inBounds(ServerLevel level, BlockPos pos) {
		return pos.getY() > level.getMinY() && pos.getY() < level.getMaxY() - 1
				&& level.getWorldBorder().isWithinBounds(pos)
				&& LoadedChunks.contains(level, pos)
				&& LoadedChunks.contains(level, pos.west()) && LoadedChunks.contains(level, pos.east())
				&& LoadedChunks.contains(level, pos.north()) && LoadedChunks.contains(level, pos.south());
	}

	static boolean restore(ServerPlayer player) {
		Cut cut = LAST.get(player.getUUID());
		ServerLevel level = (ServerLevel) player.level();
		if (cut == null || !cut.dimension.equals(level.dimension())) return false;
		int before = cut.removed.size();
		List<BlockPos> order = new ArrayList<>(cut.removed.keySet());
		order.sort(Comparator.comparingInt(BlockPos::getY));
		for (BlockPos pos : order) {
			var previous = cut.removed.get(pos);
			if (inBounds(level, pos) && level.getBlockState(pos).isAir()
					&& PowerProtection.mayAffectBlock(player, level, pos)
					&& level.isUnobstructed(previous, pos, CollisionContext.empty())
					&& level.setBlock(pos, previous, 3)) cut.removed.remove(pos);
		}
		if (cut.removed.isEmpty()) LAST.remove(player.getUUID());
		return cut.removed.size() < before;
	}

	static void clear(UUID owner) { LAST.remove(owner); }
	static void reset() { LAST.clear(); }
}
