package com.powers.power.crystals;

import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import com.powers.PowersMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Resolves and atomically preflights one bounded blueprint before world mutation. */
public final class CreationBlueprintService {
	private static final int MAX_TEMPLATE_MATERIALS = 32;
	private static final Set<String> DENIED_TEMPLATE_BLOCKS = Set.of(
			"minecraft:command_block", "minecraft:chain_command_block", "minecraft:repeating_command_block",
			"minecraft:spawner", "minecraft:trial_spawner", "minecraft:vault");
	private static final Set<String> STRIPPED_TEMPLATE_BLOCKS = Set.of(
			"minecraft:structure_block", "minecraft:structure_void", "minecraft:jigsaw");

	private CreationBlueprintService() { }

	public record Target(BlockPos pos, BlockState state) { }

	public static boolean place(ServerPlayer player, ServerLevel level, BlockPos origin,
			CreationBlueprintDefinition definition) {
		return place(player, level, origin, definition, false);
	}

	static boolean place(ServerPlayer player, ServerLevel level, BlockPos origin,
			CreationBlueprintDefinition definition, boolean showConstruction) {
		List<Target> targets;
		try {
			targets = resolve(level, origin, definition);
		} catch (UnsafeTemplateException rejected) {
			PowersMod.LOGGER.warn("Rejected unsafe block {} in creation template {}",
					rejected.blockId, definition.template());
			return false;
		}
		if (!definition.isVanillaTemplate()) {
			Rotation rotation = switch (Direction.fromYRot(player.getYRot())) {
				case NORTH -> Rotation.CLOCKWISE_180;
				case EAST -> Rotation.COUNTERCLOCKWISE_90;
				case WEST -> Rotation.CLOCKWISE_90;
				default -> Rotation.NONE;
			};
			targets = targets.stream().map(target -> new Target(
					origin.offset(target.pos().subtract(origin).rotate(rotation)),
					target.state().rotate(rotation))).toList();
		}
		if (occupied(level, targets, definition.clearFloor())) return false;
		boolean placed = CreationBlueprintPreflight.placeAtomically(targets,
				target -> mayPlace(player, level, target.pos()),
				target -> level.setBlockAndUpdate(target.pos(), target.state()))
				== CreationBlueprintPreflight.Result.PLACED;
		if (placed && showConstruction) reveal(level, targets);
		return placed;
	}

	/** Trace the actual roofline. One fleck per sampled column, two spatially separated impacts. */
	private static void reveal(ServerLevel level, List<Target> targets) {
		var skyline = new LinkedHashMap<Long, Target>();
		for (var t : targets) {
			skyline.merge(t.pos().atY(0).asLong(), t, (a, b) -> a.pos().getY() >= b.pos().getY() ? a : b);
		}
		boolean dark = CastPalette.corrupted();
		var dust = PowerFx.dust(dark ? CastPalette.THORN : 0xFFBA58, 1.1F);
		int stride = (skyline.size() + 39) / 40;
		int index = 0;
		Target crown = targets.getFirst();
		for (var t : skyline.values()) {
			if (t.pos().getY() > crown.pos().getY()) crown = t;
			if (index++ % stride == 0) {
				PowerFx.burst(level, Vec3.atCenterOf(t.pos()).add(0, .56, 0), dust, 2, .12, .02);
			}
		}
		Target base = targets.getFirst();
		placeSound(level, base, 1.1F, .62F);
		placeSound(level, crown, .92F, 1.26F);
		PowerFx.sound(level, Vec3.atCenterOf(crown.pos()), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, dark ? .55F : 1.24F);
	}

	private static void placeSound(ServerLevel level, Target part, float volume, float pitch) {
		var set = part.state().getSounds(level);
		set.placeSound().ifPresent(event -> PowerFx.sound(level, Vec3.atCenterOf(part.pos()),
				event.value(), set.volume() * volume, set.pitch() * pitch));
	}

	// Finish the material before orienting it so a dark copy keeps its stair, beam and slab geometry.
	private static BlockState material(CreationBlueprintDefinition.BlockEntry entry) {
		var state = finish(BuiltInRegistries.BLOCK.getValue(entry.block()).defaultBlockState());
		return switch (entry.orientation()) {
			case "" -> state;
			case "x", "z" -> state.setValue(BlockStateProperties.AXIS,
					"x".equals(entry.orientation()) ? Direction.Axis.X : Direction.Axis.Z);
			case "top" -> state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
			default -> state.setValue(BlockStateProperties.HORIZONTAL_FACING, switch (entry.orientation()) {
				case "north" -> Direction.NORTH;
				case "south" -> Direction.SOUTH;
				case "east" -> Direction.EAST;
				case "west" -> Direction.WEST;
				default -> throw new IllegalArgumentException("Unknown orientation");
			});
		};
	}

	private static BlockState finish(BlockState state) {
		if (!CastPalette.corrupted()) return state;
		if (state.is(Blocks.CUT_COPPER.weathering().unaffected()) || state.is(Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE))
				|| state.is(Blocks.TERRACOTTA)) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		if (state.is(Blocks.STRIPPED_OAK_LOG) || state.is(Blocks.STRIPPED_SPRUCE_LOG)
				|| state.is(Blocks.CHERRY_LOG)) return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
		if (state.is(Blocks.OAK_LOG) || state.is(Blocks.SPRUCE_LOG)) return Blocks.DARK_OAK_LOG.defaultBlockState();
		if (state.is(Blocks.SPRUCE_STAIRS) || state.is(Blocks.OAK_STAIRS)) return Blocks.DARK_OAK_STAIRS.defaultBlockState();
		if (state.is(Blocks.SANDSTONE_STAIRS)) return Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState();
		if (state.is(Blocks.LANTERN)) return Blocks.SOUL_LANTERN.defaultBlockState();
		if (state.is(Blocks.GLASS) || state.getBlock() instanceof net.minecraft.world.level.block.StainedGlassBlock)
			return Blocks.STAINED_GLASS.pick(DyeColor.BLACK).defaultBlockState();
		if (state.is(Blocks.SMOOTH_SANDSTONE) || state.is(Blocks.POLISHED_DIORITE) || state.is(Blocks.CALCITE))
			return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
		if (state.is(Blocks.SMOOTH_SANDSTONE_SLAB) || state.is(Blocks.STONE_BRICK_SLAB))
			return Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState();
		if (state.is(Blocks.STONE_BRICKS) || state.is(Blocks.CUT_SANDSTONE))
			return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
		if (state.is(Blocks.CHISELED_SANDSTONE) || state.is(Blocks.CHISELED_STONE_BRICKS))
			return Blocks.CHISELED_DEEPSLATE.defaultBlockState();
		if (state.is(Blocks.SPRUCE_PLANKS) || state.is(Blocks.OAK_PLANKS))
			return Blocks.DARK_OAK_PLANKS.defaultBlockState();
		if (state.is(Blocks.SPRUCE_SLAB)) return Blocks.DARK_OAK_SLAB.defaultBlockState();
		if (state.is(Blocks.CONCRETE.pick(DyeColor.ORANGE))) return Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState();
		if (state.is(Blocks.SEA_LANTERN)) return Blocks.SHROOMLIGHT.defaultBlockState();
		return state;
	}

	// A single bounded query protects bodies without rejecting a player in the clear central aisle.
	private static boolean occupied(ServerLevel level, List<Target> targets, boolean clearFloor) {
		if (targets.isEmpty()) return false;
		BlockPos first = targets.getFirst().pos();
		int x0 = first.getX(), x1 = x0, y0 = first.getY(), y1 = y0, z0 = first.getZ(), z1 = z0;
		for (var target : targets) {
			var p = target.pos();
			x0 = Math.min(x0, p.getX());
			y0 = Math.min(y0, p.getY());
			z0 = Math.min(z0, p.getZ());
			x1 = Math.max(x1, p.getX());
			y1 = Math.max(y1, p.getY());
			z1 = Math.max(z1, p.getZ());
		}
		// A shelter with open exits needs headroom in the gaps as well as at solid targets.
		if (clearFloor) {
			for (var pos : BlockPos.betweenClosed(x0, y0, z0, x1, y0 + 1, z1)) {
				if (!vacant(level, pos)) return true;
			}
		}
		var bounds = new AABB(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1);
		var batch = BoundedEntityCandidates.collectBatch(level, EntityTypeTest.forClass(LivingEntity.class),
				bounds, 64, entity -> entity.isAlive() && !entity.isSpectator());
		if (batch.inspected() >= 64) return true;
		for (var body : batch.candidates()) {
			for (var target : targets) {
				BlockPos p = target.pos();
				if (body.getBoundingBox().intersects(p.getX(), p.getY(), p.getZ(),
						p.getX() + 1, p.getY() + 1, p.getZ() + 1)) return true;
			}
		}
		return false;
	}

	static List<Target> resolve(ServerLevel level, BlockPos origin, CreationBlueprintDefinition definition) {
		if (!definition.isVanillaTemplate()) {
			return definition.blocks().stream().map(entry -> new Target(
					origin.offset(entry.offset().x(), entry.offset().y(), entry.offset().z()),
					material(entry))).toList();
		}
		var template = level.getStructureTemplateManager().get(definition.template()).orElse(null);
		if (template == null || template.getSize().getX() > CreationBlueprintParser.MAX_SPAN
				|| template.getSize().getY() > CreationBlueprintParser.MAX_SPAN
				|| template.getSize().getZ() > CreationBlueprintParser.MAX_SPAN) {
			PowersMod.LOGGER.warn("Rejected missing/oversize creation template {} size={}",
					definition.template(), template == null ? "missing" : template.getSize());
			return List.of();
		}
		StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
		Map<BlockPos, BlockState> unique = new LinkedHashMap<>();
		Set<String> materials = new HashSet<>();
		BuiltInRegistries.BLOCK.stream().forEach(block -> {
			if (block == Blocks.AIR) return;
			for (var info : template.filterBlocks(origin, settings, block)) {
				if (info.state().isAir()) continue;
				String blockId = BuiltInRegistries.BLOCK.getKey(info.state().getBlock()).toString();
				if (DENIED_TEMPLATE_BLOCKS.contains(blockId)) throw new UnsafeTemplateException(blockId);
				if (STRIPPED_TEMPLATE_BLOCKS.contains(blockId)) continue;
				materials.add(blockId);
				unique.put(info.pos(), info.state());
			}
		});
		if (unique.isEmpty() || unique.size() > CreationBlueprintParser.MAX_BLOCKS
				|| materials.size() > MAX_TEMPLATE_MATERIALS) {
			PowersMod.LOGGER.warn("Rejected creation template {} blocks={} materials={}",
					definition.template(), unique.size(), materials.size());
			return List.of();
		}
		List<Target> result = new ArrayList<>(unique.size());
		unique.forEach((pos, state) -> result.add(new Target(pos, state)));
		return List.copyOf(result);
	}

	private static boolean mayPlace(ServerPlayer player, ServerLevel level, BlockPos pos) {
		return vacant(level, pos) && PowerProtection.mayAffectBlock(player, level, pos);
	}

	private static boolean vacant(ServerLevel level, BlockPos pos) {
		if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
				|| !level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return false;
		var state = level.getBlockState(pos);
		return state.isAir() || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.FERN);
	}

	private static final class UnsafeTemplateException extends RuntimeException {
		private final String blockId;

		private UnsafeTemplateException(String blockId) {
			this.blockId = blockId;
		}
	}
}
