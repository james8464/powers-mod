package com.powers;

import com.powers.force.LivingForceBlock;
import com.powers.force.LivingForceKind;
import com.powers.forge.ArcaneCrucibleBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * The blocks of the light and dark realms. darkness is pitch black and
 * pure light blazes at full brightness, and both are completely
 * unbreakable, exactly like bedrock.
 */
public final class PowersBlocks {
	private static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "ingredients"));

	public static final ResourceKey<Block> DARKNESS_KEY = key("darkness");
	// Realm boundaries stay unbreakable so ordinary mining cannot bypass confinement.
	public static final Block DARKNESS = register(DARKNESS_KEY,
			properties -> new LivingForceBlock(LivingForceKind.DARKNESS, properties), BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.strength(-1.0F, 3600000.0F)
			.noLootTable()
			.sound(BlockSoundSets.STONE)
			.randomTicks());

	public static final ResourceKey<Block> PURE_LIGHT_KEY = key("pure_light");
	// Full emission keeps the Light Realm readable without weakening its unbreakable boundary.
	public static final Block PURE_LIGHT = register(PURE_LIGHT_KEY,
			properties -> new LivingForceBlock(LivingForceKind.PURE_LIGHT, properties), BlockBehaviour.Properties.of()
			.mapColor(MapColor.QUARTZ)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.strength(-1.0F, 3600000.0F)
			.noLootTable()
			.sound(BlockSoundSets.STONE)
			.randomTicks()
			.lightLevel((state) -> 15));

	public static final ResourceKey<Block> AMETHYST_WARD_KEY = key("amethyst_ward");
	// redstone-powered ward; while powered it dampens powers, and glows brighter to show it's on
	public static final Block AMETHYST_WARD = register(AMETHYST_WARD_KEY,
			AmethystWardBlock::new, BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_PURPLE)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.strength(5.0F, 1200.0F)
					.sound(BlockSoundSets.AMETHYST_BLOCK)
					.lightLevel(state -> AmethystWardBlock.isPowered(state) ? 10 : 2));

	public static final ResourceKey<Block> ARCANE_CRUCIBLE_KEY = key("arcane_crucible");
	public static final Block ARCANE_CRUCIBLE = register(ARCANE_CRUCIBLE_KEY,
			ArcaneCrucibleBlock::new, BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_PURPLE)
					.strength(6.0F, 1200.0F)
					.sound(BlockSoundSets.DEEPSLATE)
					.lightLevel(state -> state.getValue(ArcaneCrucibleBlock.LIT) ? 9 : 0));

	// Only generated in gate frames, with no corresponding block item.
	public static final ResourceKey<Block> KINGDOM_PORTAL_KEY = key("kingdom_portal");
	public static final Block KINGDOM_PORTAL = Registry.register(BuiltInRegistries.BLOCK, KINGDOM_PORTAL_KEY,
			new KingdomPortalBlock(BlockBehaviour.Properties.of().setId(KINGDOM_PORTAL_KEY)
					.mapColor(MapColor.COLOR_BLUE)
					.noCollision().noOcclusion().noTerrainParticles()
					.strength(-1.0F, 3600000.0F).pushReaction(PushReaction.IMMOVEABLE)
					.noLootTable().lightLevel(state -> 13)));

	// Terrain-only. These contain neither items nor inventories and never need a ticker.
	public static final ResourceKey<Block> ASH_GRASS_KEY = key("ash_grass");
	public static final Block ASH_GRASS = Registry.register(BuiltInRegistries.BLOCK, ASH_GRASS_KEY,
			new AshGrassBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.SHORT_GRASS)
					.setId(ASH_GRASS_KEY).noLootTable()));
	public static final ResourceKey<Block> STILL_MIRROR_KEY = key("still_mirror");
	public static final Block STILL_MIRROR = Registry.register(BuiltInRegistries.BLOCK, STILL_MIRROR_KEY,
			new StillMirrorBlock(memoryProperties(STILL_MIRROR_KEY)));
	public static final ResourceKey<Block> MEMORY_FRAGMENT_KEY = key("memory_fragment");
	public static final Block MEMORY_FRAGMENT = Registry.register(BuiltInRegistries.BLOCK, MEMORY_FRAGMENT_KEY,
			new MemoryFragmentBlock(memoryProperties(MEMORY_FRAGMENT_KEY)));

	private static BlockBehaviour.Properties memoryProperties(ResourceKey<Block> key) {
		return BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_LIGHT_BLUE)
				.noOcclusion().noTerrainParticles().noLootTable().sound(BlockSoundSets.GLASS)
				.strength(-1.0F, 3600000.0F).pushReaction(PushReaction.IMMOVEABLE)
				.isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false)
				.isViewBlocking((state, level, pos, box) -> false).isRedstoneConductor((state, level, pos) -> false);
	}

	private PowersBlocks() {
	}

	private static ResourceKey<Block> key(String name) {
		return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(PowersMod.MOD_ID, name));
	}

	private static Block register(ResourceKey<Block> blockKey, BlockBehaviour.Properties properties) {
		return register(blockKey, Block::new, properties);
	}

	private static Block register(ResourceKey<Block> blockKey,
			java.util.function.Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		ModItemIds.register(ModItemIds.create(blockKey.identifier().getPath()),
				(p) -> new BlockItem(block, p), new Item.Properties().stacksTo(64));
		return block;
	}

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS_TAB)
				.register((creativeTab) -> {
					creativeTab.accept(DARKNESS);
					creativeTab.accept(PURE_LIGHT);
					creativeTab.accept(AMETHYST_WARD);
					creativeTab.accept(ARCANE_CRUCIBLE);
				});
	}
}
