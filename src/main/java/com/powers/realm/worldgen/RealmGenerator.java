package com.powers.realm.worldgen;

import com.mojang.serialization.MapCodec;
import com.powers.PowersMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** The atlas is painted once, while the owning chunk is still private to world generation. */
public final class RealmGenerator extends FlatLevelSource {
	private static final MapCodec<RealmGenerator> ATLAS = FlatLevelGeneratorSettings.CODEC
			.fieldOf("settings").xmap(RealmGenerator::new, RealmGenerator::settings);
	private final RealmAtlas realm;

	public RealmGenerator(FlatLevelGeneratorSettings settings) {
		super(settings);
		var key = settings.getBiome().unwrapKey().orElseThrow();
		this.realm = RealmAtlas.fromId(key.identifier().toString());
		if (realm == null) throw new IllegalArgumentException("Unknown atlas biome " + key);
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, PowersMod.id("atlas"), ATLAS);
	}

	@Override
	protected MapCodec<RealmGenerator> codec() { return ATLAS; }

	@Override
	public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random,
			StructureManager structures, WorldGenRegion region, Set<Holder<Biome>> biomes) {
		return super.buildTerrain(chunk, blender, random, structures, region, biomes).thenApply(result -> {
			try (var writer = new RealmChunkWriter(result)) {
				var dressed = StoneFinish.dress(realm, writer);
				RealmLandscape.generate(realm, result, RealmMaterials.landscape(realm, dressed));
				if (realm == RealmAtlas.BETWEEN) MonumentArchive.place(realm, result, dressed);
			}
			if (realm == RealmAtlas.BETWEEN) ResonantGate.generate(realm, result);
			return result;
		});
	}
}
