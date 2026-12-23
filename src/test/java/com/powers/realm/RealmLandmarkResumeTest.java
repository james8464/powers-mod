package com.powers.realm;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RealmLandmarkResumeTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void oldSavesAndIntermediateBuildsKeepTheOriginalFloorAndPiece() {
		var codec = RealmLandmarkSavedData.CODEC;
		var data = codec.parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
		data.checkpoint("light", "shrine", -33, 7);
		var saved = codec.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
		var restored = codec.parse(JsonOps.INSTANCE, saved).getOrThrow();
		assertEquals(new RealmLandmarkSavedData.Build(-33, 7), restored.resume("light", "shrine"));
		assertNull(restored.resume("dark", "shrine"));
		restored.complete("light", "shrine");
		assertNull(restored.resume("light", "shrine"));
		assertEquals(1, restored.completedCount());
	}
}
