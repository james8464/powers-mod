package com.powers.realm.worldgen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

/** Immutable compressed columns by district. Each worker inflates only its own 16 by 16 tile. */
final class MonumentArchive {
	private static final Map<String, MonumentArchive> LOADED = new ConcurrentHashMap<>();
	private final BlockState[] palette;
	private final Map<Integer, byte[]> tiles = new HashMap<>();

	private MonumentArchive(String id) {
		try (var stream = MonumentArchive.class.getResourceAsStream("/monuments/" + id + ".bin")) {
			if (stream == null) throw new IOException("Missing monument " + id);
			var input = new DataInputStream(new BufferedInputStream(stream));
			palette = new BlockState[bounded(input, 65536)];
			for (int i = 0; i < palette.length; i++) palette[i] = parse(input.readUTF());
			int count = bounded(input, 8192);
			for (int i = 0; i < count; i++) {
				int key = key(input.readInt(), input.readInt());
				byte[] tile = new byte[bounded(input, 512 * 1024)];
				input.readFully(tile);
				if (tiles.put(key, tile) != null) throw new IOException("Duplicate tile in " + id);
			}
			if (input.read() != -1) throw new IOException("Trailing bytes in " + id);
		} catch (IOException error) {
			throw new UncheckedIOException("Loading district " + id, error);
		}
	}

	static MonumentArchive get(RealmAtlas.District district) {
		return LOADED.computeIfAbsent(district.id(), MonumentArchive::new);
	}

	private static int bounded(DataInputStream input, int max) throws IOException {
		int n = input.readInt();
		if (n < 1 || n > max) throw new IOException("Invalid archive field " + n);
		return n;
	}

	private static int key(int x, int z) {
		return x << 16 | (z & 0xffff);
	}

	private static BlockState parse(String definition) {
		int start = definition.indexOf('[');
		Identifier id = Identifier.parse(start < 0 ? definition : definition.substring(0, start));
		var block = BuiltInRegistries.BLOCK.getValue(id);
		if (!id.equals(BuiltInRegistries.BLOCK.getKey(block))) throw new IllegalArgumentException("Missing " + id);
		var state = block.defaultBlockState();
		if (start < 0 || definition.endsWith("[]")) return state;
		for (String part : definition.substring(start + 1, definition.length() - 1).split(",")) {
			String[] pair = part.split("=", 2);
			var property = Objects.requireNonNull(block.getStateDefinition().getProperty(pair[0]), definition);
			state = assign(state, property, pair[1]);
		}
		return state;
	}

	private static <T extends Comparable<T>> BlockState assign(BlockState state, Property<T> property, String value) {
		return state.setValue(property, property.getValue(value).orElseThrow(
				() -> new IllegalArgumentException("Invalid block property " + property + "=" + value)));
	}

	static void place(RealmAtlas realm, ChunkAccess chunk, RealmLandscape.Painter painter) {
		int x = chunk.getPos().getMinBlockX(), z = chunk.getPos().getMinBlockZ();
		for (var d : realm.districts()) {
			int dx = x - d.x(), dz = z - d.z();
			if (dx > d.radiusX() || dx + 15 < -d.radiusX() || dz > d.radiusZ() || dz + 15 < -d.radiusZ()) continue;
			get(d).visit(dx >> 4, dz >> 4, (lx, y, lz, state) ->
					painter.set(x + lx, y + 64, z + lz, state));
		}
	}

	interface Sink {
		void block(int x, int y, int z, BlockState state);
	}

	int visit(int cx, int cz, Sink sink) {
		byte[] compressed = tiles.get(key(cx, cz));
		if (compressed == null) return 0;
		// Decode complete five-byte records in batches. A worker never buffers an entire district.
		try (var in = new GZIPInputStream(new ByteArrayInputStream(compressed), 4096)) {
			byte[] records = new byte[5 * 1024];
			int count = 0;
			for (int n; (n = in.readNBytes(records, 0, records.length)) > 0;) {
				if (n % 5 != 0 || count + n / 5 > 384 * 256) {
					throw new IOException("Bad district tile at " + cx + ", " + cz);
				}
				count += n / 5;
				for (int offset = 0; offset < n; offset += 5) {
					int xz = records[offset] & 255;
					int y = records[offset + 1] << 8 | records[offset + 2] & 255;
					int index = (records[offset + 3] & 255) << 8 | records[offset + 4] & 255;
					if (y < -127 || y > 255 || index >= palette.length) {
						throw new IOException("Bad district record at " + cx + ", " + cz);
					}
					sink.block(xz >> 4, y, xz & 15, palette[index]);
				}
			}
			return count;
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}
	}
}
