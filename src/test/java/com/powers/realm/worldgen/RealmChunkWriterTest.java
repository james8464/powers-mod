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

	@Test void queuesOnlyFinalBlockEntitiesForVanillaChunkPromotion() {
		var containers=factory();
		for (boolean primed : new boolean[]{false,true}) {
			var pos=new ChunkPos(-14,-11);
			var batch=primed ? chunk(containers,pos) :
					new ProtoChunk(pos,UpgradeData.EMPTY,LevelHeightAccessor.create(-64,384),containers,null);
			var slot=pos.getBlockAt(3,64,7);
			var overwritten=slot.east();
			try (var writer=new RealmChunkWriter(batch)) {
				writer.set(slot.getX(),slot.getY(),slot.getZ(),Blocks.BELL.defaultBlockState());
				writer.set(overwritten.getX(),64,overwritten.getZ(),Blocks.BARREL.defaultBlockState());
				writer.set(overwritten.getX(),64,overwritten.getZ(),Blocks.OAK_PLANKS.defaultBlockState());
				writer.set(slot.getX(),64,slot.getZ(),Blocks.BLAST_FURNACE.defaultBlockState());
				writer.set(slot.getX(),65,slot.getZ(),Blocks.BELL.defaultBlockState());
			}
			assertEquals(java.util.Set.of(slot,slot.above()),batch.getBlockEntitiesPos());
			assertTrue(batch.getBlockEntities().isEmpty(),"Block entities are created during promotion");
			for (BlockPos key : batch.getBlockEntitiesPos()) {
				var nbt=batch.getBlockEntityNbt(key);
				assertEquals("DUMMY",nbt.getStringOr("id",""));
				assertEquals(key.getX(),nbt.getIntOr("x",0));
				assertEquals(key.getY(),nbt.getIntOr("y",0));
				assertEquals(key.getZ(),nbt.getIntOr("z",0));
				assertTrue(batch.getBlockState(key).hasBlockEntity());
			}
		}
	}

	@Test void everyShopFixtureSurvivesTheTerrainStage() {
		var pos=new ChunkPos(25 >> 4,-4106 >> 4);
		var batch=chunk(factory(),pos);
		try (var writer=new RealmChunkWriter(batch)) {
			new RealmLandscape(RealmAtlas.BETWEEN,pos.getMinBlockX(),pos.getMinBlockZ(),writer,Blocks.QUARTZ_BLOCK).paint();
		}
		var expected=new java.util.HashSet<BlockPos>();
		for (int x=0;x<16;x++) for (int z=0;z<16;z++) for (int y=64;y<112;y++) {
			var key=pos.getBlockAt(x,y,z);
			if (batch.getBlockState(key).hasBlockEntity()) expected.add(key);
		}
		assertTrue(expected.contains(new BlockPos(25,66,-4106)),"Foundry bell missing");
		assertEquals(expected,batch.getBlockEntitiesPos());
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
