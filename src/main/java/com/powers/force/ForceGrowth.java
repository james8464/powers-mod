package com.powers.force;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.power.AmethystDampening;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import com.powers.PowersParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keep the native state with the converted chunk, never in a global rollback queue.
 * Placed realm matter and pre-upgrade blocks are permanent roots with no original.
 * Each daughter follows one face back towards a shallower generation. Cutting the
 * connection causes the branch to retreat over successive vanilla random ticks.
 */
public final class ForceGrowth {
	static final int MAX_STEPS = 24;
	static final int PER_CHUNK = 512;
	private static final TagKey<Block> QUARANTINE_GLASS =
			TagKey.create(Registries.BLOCK, PowersMod.id("quarantine_glass"));

	record Imprint(int cell, BlockState original, boolean darkness, Optional<Direction> towardSource, int depth) {
		static final Codec<Imprint> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("cell").forGetter(Imprint::cell),
				BlockState.CODEC.fieldOf("original").forGetter(Imprint::original),
				Codec.BOOL.fieldOf("darkness").forGetter(Imprint::darkness),
				Direction.CODEC.optionalFieldOf("source").forGetter(Imprint::towardSource),
				Codec.intRange(0, MAX_STEPS).fieldOf("depth").forGetter(Imprint::depth)
		).apply(i, Imprint::new));

		LivingForceKind kind() {
			return darkness ? LivingForceKind.DARKNESS : LivingForceKind.PURE_LIGHT;
		}
	}

	private static final AttachmentType<Map<Integer, Imprint>> ROOTS = AttachmentRegistry.create(
			PowersMod.id("force_growth"), builder -> builder.persistent(Imprint.CODEC.listOf(0, PER_CHUNK)
					.xmap(ForceGrowth::index, map -> List.copyOf(map.values()))));

	// A passing spell, not persistent terrain. No clock or chunk ticket to maintain.
	private static final AttachmentType<Map<Integer, Long>> BLOOM = AttachmentRegistry.create(
			PowersMod.id("bloom_rest"), builder -> builder.initializer(HashMap::new));

	private ForceGrowth() {}

	static void initialize() {
		// Register chunk data before loading any dimensions.
	}

	private static Map<Integer, Imprint> index(List<Imprint> entries) {
		Map<Integer, Imprint> map = new HashMap<>();
		for (var entry : entries) map.put(entry.cell, entry);
		return Map.copyOf(map);
	}

	static int cell(BlockPos pos) {
		return (pos.getY() << 8) | ((pos.getZ() & 15) << 4) | (pos.getX() & 15);
	}

	private static LevelChunk loaded(ServerLevel level, BlockPos pos) {
		return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
	}

	private static Imprint get(ServerLevel level, BlockPos pos) {
		LevelChunk chunk = loaded(level, pos);
		return chunk == null ? null : chunk.getAttachedOrElse(ROOTS, Map.of()).get(cell(pos));
	}

	static void forget(ServerLevel level, BlockPos pos) {
		LevelChunk chunk = loaded(level, pos);
		if (chunk == null) return;
		var rests = chunk.getAttached(BLOOM);
		if (rests != null) rests.remove(cell(pos));
		var records = chunk.getAttached(ROOTS);
		if (records == null || !records.containsKey(cell(pos))) return;
		if (records.size() == 1) chunk.removeAttached(ROOTS);
		else {
			var next = new HashMap<>(records);
			next.remove(cell(pos));
			chunk.setAttached(ROOTS, Map.copyOf(next));
		}
	}

	/** Only existing, active Darkness within three blocks of the caught creature goes quiet. */
	public static void stillDarkness(ServerPlayer caster, BlockPos center, int ticks) {
		ServerLevel level = caster.level();
		long now = level.getGameTime();
		for (var offset : ForceContainmentRules.sphere()) {
			if (offset.distanceSquared() > 9) break;
			BlockPos pos = center.offset(offset.x(), offset.y(), offset.z());
			LevelChunk chunk = loaded(level, pos);
			if (chunk == null || LivingForceKind.from(chunk.getBlockState(pos)) != LivingForceKind.DARKNESS
					|| !PowerProtection.mayAffectBlock(caster, level, pos) || AmethystDampening.isDampenedAt(level, pos)) continue;
			var rests = chunk.getAttachedOrCreate(BLOOM);
			if (rests.size() >= PER_CHUNK) {
				rests.values().removeIf(until -> until <= now);
				if (rests.size() >= PER_CHUNK && !rests.containsKey(cell(pos))) continue;
			}
			rests.merge(cell(pos), now + ticks, Math::max);
		}
	}

	/** An unloaded parent suspends growth. A broken branch still retreats during Life Bloom. */
	static int depthOrRetreat(ServerLevel level, BlockPos pos, LivingForceKind kind) {
		LevelChunk chunk = loaded(level, pos);
		if (chunk == null) return -1;
		int id = cell(pos);
		Imprint entry = chunk.getAttachedOrElse(ROOTS, Map.of()).get(id);
		int depth = 0;
		if (entry != null && entry.kind() == kind && entry.towardSource.isPresent()) {
			BlockPos parent = pos.relative(entry.towardSource.get());
			if (!LoadedChunks.contains(level, parent)) return -1;
			Imprint earlier = get(level, parent);
			if (LivingForceKind.from(level.getBlockState(parent)) != kind || earlier != null && earlier.depth >= entry.depth) {
				restore(level, pos, entry, null);
				return -1;
			}
			depth = entry.depth;
		}
		if (kind == LivingForceKind.DARKNESS) {
			var rests = chunk.getAttached(BLOOM);
			Long until = rests == null ? null : rests.get(id);
			if (until != null) {
				if (until > level.getGameTime()) return -1;
				rests.remove(id);
			}
		}
		return depth;
	}

	/** Roots seeded by spells, artifacts and invasions remember the terrain they replace. */
	public static boolean seed(ServerLevel level, LivingEntity caster, BlockPos target, LivingForceKind kind) {
		return convert(level, caster, target, kind, null, 0);
	}

	public static boolean blight(ServerLevel level, LivingEntity caster, BlockPos target) {
		return seed(level, caster, target, LivingForceKind.DARKNESS);
	}

	static boolean convert(ServerLevel level, LivingEntity caster, BlockPos target,
			LivingForceKind kind, Direction towardSource, int depth) {
		LevelChunk chunk = loaded(level, target);
		if (chunk == null || depth > MAX_STEPS || !level.getWorldBorder().isWithinBounds(target)
				|| chunk.getAttachedOrElse(ROOTS, Map.of()).size() >= PER_CHUNK) return false;
		BlockState state = level.getBlockState(target);
		if (LivingForceKind.from(state) != null || !eligible(level, target, state)
				|| (kind == LivingForceKind.DARKNESS && state.is(QUARANTINE_GLASS) && goldSill(chunk, target))
				|| AmethystDampening.findPoweredWard(level, target).isPresent()
				|| !PowerProtection.mayAffectBlock(caster, level, target)
				|| level.getBlockState(target) != state) return false;
		if (!level.setBlock(target, kind.block().defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)
				|| !level.getBlockState(target).is(kind.block())) return false;
		var updated = new HashMap<>(chunk.getAttachedOrElse(ROOTS, Map.of()));
		int id = cell(target);
		updated.put(id, new Imprint(id, state, kind == LivingForceKind.DARKNESS, Optional.ofNullable(towardSource), depth));
		chunk.setAttached(ROOTS, Map.copyOf(updated));
		return true;
	}

	/** Only check a new infection. Repairing the sill neither purges nor traps an existing branch. */
	private static boolean goldSill(LevelChunk chunk, BlockPos glass) {
		var below = glass.mutable();
		for (int i = 0; i < 3; i++) {
			BlockState support = chunk.getBlockState(below.move(Direction.DOWN));
			if (support.is(Blocks.GOLD_BLOCK)) return true;
			if (!support.is(QUARANTINE_GLASS)) return false;
		}
		return false;
	}

	private static final Direction[] FACES = { Direction.UP, Direction.NORTH, Direction.EAST,
			Direction.SOUTH, Direction.WEST, Direction.DOWN };

	static Direction exposedFace(ServerLevel level, BlockPos pos) {
		for (Direction face : FACES) {
			var adjacent = pos.relative(face);
			if (LoadedChunks.contains(level, adjacent) && level.getBlockState(adjacent).isAir()) return face;
		}
		return null;
	}

	private static boolean eligible(ServerLevel level, BlockPos pos, BlockState state) {
		// No inventories, doors, plants, portals, machinery with a block entity or fluid storage.
		return LivingForceRules.mayReplace(state.isAir(), !state.getFluidState().isEmpty(),
				state.hasBlockEntity(), state.is(LivingForceManager.FORCE_SPREAD_IMMUNE),
				state.getDestroySpeed(level, pos)) && state.isCollisionShapeFullBlock(level, pos)
				&& level.getBlockEntity(pos) == null;
	}

	/** Corruption Relief restores only recorded Darkness within the existing spell circle. */
	public static int purify(ServerPlayer caster, double radius, int tier) {
		var level = caster.level();
		if (caster.isSpectator() || !caster.isAlive() || GlobalTimeStopManager.isStopped(level.getServer())) return 0;
		BlockPos center = caster.blockPosition();
		if (!PowerProtection.mayRitual(caster, level, center)) return 0;
		int limit = 12 * (1 + Math.clamp(tier, 0, 3));
		int restored = 0;
		for (var offset : ForceContainmentRules.sphere()) {
			if (offset.distanceSquared() > radius * radius) break;
			BlockPos pos = center.offset(offset.x(), offset.y(), offset.z());
			Imprint entry = get(level, pos);
			if (entry == null || !entry.darkness || !restore(level, pos, entry, caster)) continue;
			if (restored < 8) PowerFx.burst(level, Vec3.atCenterOf(pos).add(0, .55, 0),
					PowersParticles.MOTE, 3, .2, .04);
			if (++restored >= limit) break;
		}
		if (restored > 0) PowerFx.sound(level, caster.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, .75F, 1.2F);
		return restored;
	}

	private static boolean restore(ServerLevel level, BlockPos pos, Imprint entry, ServerPlayer caster) {
		if (!level.getBlockState(pos).is(entry.kind().block()) || !level.getWorldBorder().isWithinBounds(pos)
				|| !eligible(level, pos, entry.original) || !PowerProtection.mayAffectBlock(caster, level, pos)
				|| !level.getBlockState(pos).is(entry.kind().block())) return false;
		return level.setBlock(pos, entry.original, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
	}
}
