package com.powers.realm.worldgen;

import com.google.gson.JsonParser;
import com.powers.realm.RealmLayout;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonumentArchiveTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void allTilesDecodeAtTheirAuthoredCoordinatesAndCounts() throws Exception {
		try (var in = getClass().getResourceAsStream("/monuments/extents.json")) {
			var extents = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			var ids = new HashSet<String>();
			for (var realm : RealmAtlas.values()) for (var d : realm.districts()) {
				assertTrue(ids.add(d.id()));
				assertEquals(0, (d.x() | d.z()) & 15);
				assertFalse(d.contains(d.gateX(), d.gateZ()));
				assertTrue(Math.hypot(Math.abs(d.x() - 8) + d.radiusX(), Math.abs(d.z() - 8) + d.radiusZ())
						< RealmLayout.TETHER_RADIUS);
				var archive = MonumentArchive.get(d);
				int blocks = 0;
				int chunks = 0;
				for (int x = -d.radiusX() >> 4; x <= d.radiusX() >> 4; x++) {
					for (int z = -d.radiusZ() >> 4; z <= d.radiusZ() >> 4; z++) {
						int tx = d.x() + x * 16, tz = d.z() + z * 16;
						int count = archive.visit(x, z, (lx, y, lz, state) -> {
							if (!d.contains(tx + lx, tz + lz) || y < -127 || y > 255 || state.hasBlockEntity()) {
								throw new AssertionError(d.id() + " " + (tx + lx) + "," + y + "," + (tz + lz) + " " + state);
							}
						});
						if (count != 0) chunks++;
						blocks += count;
					}
				}
				var entry = extents.getAsJsonObject(d.id());
				assertEquals(entry.get("blocks").getAsInt(), blocks, d.id());
				assertEquals(entry.get("chunks").getAsInt(), chunks, d.id());
			}
			assertEquals(extents.size(), ids.size());
		}
	}
}
