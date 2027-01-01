package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

/** One palette lock per touched section during the private, pre-lighting terrain stage. */
final class RealmChunkWriter implements RealmLandscape.Painter, AutoCloseable {
	private final ChunkAccess chunk;
	private final LevelChunkSection[] locked;
	private final Heightmap[] maps;
	private final int[] highest;
	private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

	RealmChunkWriter(ChunkAccess chunk) {
		this.chunk = chunk;
		// FlatLevelSource has already laid bedrock and primed the required heightmaps.
		// Retrogen, wrappers and custom chunks retain their own lighting and write hooks.
		var status = chunk.getPersistedStatus();
		if (chunk.getClass() == ProtoChunk.class && status == ChunkStatus.BIOMES
				&& status.heightmapsAfter().stream().allMatch(chunk::hasPrimedHeightmap)) {
			locked = new LevelChunkSection[chunk.getSections().length];
			highest = new int[256];
			java.util.Arrays.fill(highest, chunk.getMinY() - 1);
			maps = status.heightmapsAfter().stream().map(chunk::getHeightmap).toArray(Heightmap[]::new);
		} else {
			locked = null;
			maps = null;
			highest = null;
		}
	}

	@Override
	public void set(int x, int y, int z, BlockState state) {
		if (locked == null) {
			var old = chunk.setBlockState(cursor.set(x, y, z), state, 0);
			if (chunk.getClass() == ProtoChunk.class && old != null && old != state)
				queueFixture(x, y, z, old, state);
			return;
		}
		if (chunk.isOutsideBuildHeight(y)) return;
		int index = chunk.getSectionIndex(y);
		LevelChunkSection section = locked[index];
		if (section == null) {
			section = chunk.getSection(index);
			section.acquire();
			locked[index] = section;
		}
		// The normal section setter maintains fluid, block and random tick counts.
		var old = section.setBlockState(x & 15, y & 15, z & 15, state, false);
		if (old == state) return;
		queueFixture(x, y, z, old, state);
		int column = (z & 15) * 16 + (x & 15);
		highest[column] = Math.max(highest[column], y);
	}

	// ProtoChunk stores the state but does not register block entities. Mirror
	// WorldGenRegion's pending record so vanilla creates them during promotion.
	// A later pass may replace a stall with a road or turn a barrel into a furnace.
	private void queueFixture(int x, int y, int z, BlockState old, BlockState state) {
		if (old.getBlock() == state.getBlock()) return;
		if (old.hasBlockEntity()) chunk.removeBlockEntity(cursor.set(x, y, z));
		if (!state.hasBlockEntity()) return;
		var tag = new CompoundTag();
		tag.putInt("x", x);
		tag.putInt("y", y);
		tag.putInt("z", z);
		if (!SunrefugeSigns.inscribe(tag,state,x,y,z) && !FerryFold.inscribe(tag,state,x,y,z)
				&& !LodgeBooks.inscribe(tag,state,x,y,z) && !UnionColours.sew(tag,state,x,y,z)) tag.putString("id", "DUMMY");
		chunk.setBlockEntityNbt(tag);
	}

	@Override
	public void close() {
		if (locked == null) return;
		for (var section : locked) if (section != null) section.release();
		// No terrain painter reads the maps. Start each at the highest edit and let
		// vanilla decide what qualifies. If the old top was removed, update() at that
		// height also rescans below it. Columns edited only below their top are done.
		int min = chunk.getMinY();
		for (int col = 0; col < highest.length; col++) {
			int x = col & 15, z = col >> 4;
			if (highest[col] < min) continue;
			for (var map : maps) {
				int low = Math.max(min, map.getHighestTaken(x, z));
				for (int y = highest[col]; y >= low; y--) {
					var block = chunk.getSection(chunk.getSectionIndex(y)).getBlockState(x, y & 15, z);
					if (map.update(x, y, z, block)) break;
				}
			}
		}
	}
}
