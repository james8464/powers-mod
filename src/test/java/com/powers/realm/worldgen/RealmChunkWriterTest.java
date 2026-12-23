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

	@Test void matchesVanillaBeforeLightingAndReleasesLocks() {
		var factory = factory();
		for (var realm : RealmAtlas.values()) {
			for (ChunkPos pos : new ChunkPos[]{new ChunkPos(-8, -5), new ChunkPos(0, 16)}) {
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
