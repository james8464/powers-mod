package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RealmChunkWriterTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	static PalettedContainerFactory factory() {
		var plains = VanillaRegistries.createWorldLookup().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
		var ids = new IdMapper<Holder<Biome>>();
		ids.add(plains);
		return new PalettedContainerFactory(Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY),
				Blocks.AIR.defaultBlockState(), null, plains, Strategy.createForNoiseBiomes(ids), null,
				Strategy.createForBiomes(ids), null);
	}

	static ProtoChunk chunk(PalettedContainerFactory factory, ChunkPos pos) {
		var chunk = new ProtoChunk(pos, UpgradeData.EMPTY, LevelHeightAccessor.create(-64, 384), factory, null);
		chunk.setPersistedStatus(ChunkStatus.BIOMES);
		chunk.setBlockState(new BlockPos(pos.getMinBlockX(), -64, pos.getMinBlockZ()), Blocks.BEDROCK.defaultBlockState(), 0);
		return chunk;
	}

	@Test void clearingAnOldPeakAndTransientAirAboveWaterMatchVanilla() {
		var factory = factory();
		var pos = new ChunkPos(-2, 60);
		var normal = chunk(factory, pos);
		var batch = chunk(factory, pos);
		var base = new BlockPos(pos.getMinBlockX(), 64, pos.getMinBlockZ());
		for (var c : new ProtoChunk[]{normal, batch}) {
			c.setBlockState(base, Blocks.STONE.defaultBlockState(), 0);
			c.setBlockState(base.above(8), Blocks.STONE.defaultBlockState(), 0);
		}
		try (var writer = new RealmChunkWriter(batch)) {
			RealmLandscape.Painter paint = (x,y,z,state) -> {
				normal.setBlockState(new BlockPos(x,y,z), state, 0);
				writer.set(x,y,z,state);
			};
			int a = base.getX(), b = base.getZ();
			paint.set(a, 72, b, Blocks.AIR.defaultBlockState());
			paint.set(a, 67, b, Blocks.WATER.defaultBlockState());
			paint.set(a, 230, b, Blocks.STONE.defaultBlockState());
			paint.set(a, 230, b, Blocks.AIR.defaultBlockState());
			paint.set(a+2, -16, b, Blocks.ICE.defaultBlockState());
			paint.set(a+3, 64, b, Blocks.STONE.defaultBlockState());
			paint.set(a+3, 85, b, Blocks.SHORT_GRASS.defaultBlockState());
			paint.set(a+4, 78, b, Blocks.GLASS.defaultBlockState());
			paint.set(a+4, 78, b, Blocks.AIR.defaultBlockState());
		}
		for (var type : ChunkStatus.BIOMES.heightmapsAfter())
			assertArrayEquals(normal.getHeightmap(type).getRawData(), batch.getHeightmap(type).getRawData());
	}

	@Test void matchesVanillaBeforeLightingAndReleasesLocks() {
		var factory = factory();
		for (var realm : RealmAtlas.values()) {
			for (ChunkPos pos : new ChunkPos[]{new ChunkPos(-8, -5), new ChunkPos(0, 16), new ChunkPos(1, 59), new ChunkPos(0, -263)}) {
				var normal = chunk(factory, pos);
				var batch = chunk(factory, pos);
				var cursor = new BlockPos.MutableBlockPos();
				RealmLandscape.Painter direct = (x,y,z,state) -> normal.setBlockState(cursor.set(x,y,z), state, 0);
				try (var writer = new RealmChunkWriter(batch)) {
					var plan = new RealmLandscape(realm, pos.getMinBlockX(), pos.getMinBlockZ(),
							(x,y,z,state) -> { direct.set(x,y,z,state); writer.set(x,y,z,state); }, Blocks.QUARTZ_BLOCK);
					plan.paint();
					MonumentArchive.place(realm, normal, direct);
					MonumentArchive.place(realm, batch, writer);
				}
				for (int i = 0; i < normal.getSections().length; i++) {
					var a = normal.getSection(i);
					var b = batch.getSection(i);
					assertEquals(a.hasOnlyAir(), b.hasOnlyAir());
					assertEquals(a.isRandomlyTicking(), b.isRandomlyTicking());
					for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
						assertSame(a.getBlockState(x,y,z), b.getBlockState(x,y,z));
					}
				}
				for (var type : ChunkStatus.BIOMES.heightmapsAfter()) {
					assertArrayEquals(normal.getHeightmap(type).getRawData(), batch.getHeightmap(type).getRawData());
				}
				batch.setBlockState(cursor.set(pos.getMinBlockX(), 64, pos.getMinBlockZ()), Blocks.AIR.defaultBlockState(), 0);
			}
		}
	}
}
