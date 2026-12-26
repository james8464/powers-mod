package com.powers.power.rites;

import com.mojang.serialization.JsonOps;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HorizonSavedDataTest {
	@org.junit.jupiter.api.BeforeAll
	static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void closedStoreCanReopenWorldAndSaveTheFinalCollapse(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) {
		var original = well(UUID.randomUUID(), UUID.randomUUID());
		var fixer = net.minecraft.util.datafix.DataFixers.getDataFixer();
		var access = net.minecraft.core.RegistryAccess.EMPTY;
		try (var store = new net.minecraft.world.level.storage.SavedDataStorage(folder, fixer, access)) {
			store.computeIfAbsent(HorizonSavedData.TYPE).put(original);
			store.saveAndJoin();
		}
		try (var store = new net.minecraft.world.level.storage.SavedDataStorage(folder, fixer, access)) {
			var world = store.get(HorizonSavedData.TYPE);
			assertEquals(List.of(original), world.wells());
			assertTrue(world.remove(original));
			store.saveAndJoin();
		}
		try (var store = new net.minecraft.world.level.storage.SavedDataStorage(folder, fixer, access)) {
			assertTrue(store.get(HorizonSavedData.TYPE).wells().isEmpty());
		}
	}

	private static HorizonSavedData.Well well(UUID id, UUID owner) {
		return new HorizonSavedData.Well(id, owner, Level.NETHER,
				new Vec3(-31.75, 86.125, 812.5), true, 9, 499 * 20 + 19, 959);
	}

	@Test
	void restartPreservesFractionalGrowthAndAllPreviousStrikes() {
		var original = well(UUID.randomUUID(), UUID.randomUUID());
		var data = new HorizonSavedData();
		data.put(original);
		var encoded = HorizonSavedData.CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
		var restored = HorizonSavedData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
		assertEquals(List.of(original), restored.wells());
		assertEquals(1, restored.ownedBy(original.caster()).remaining());
		assertTrue(restored.remove(original));
		assertTrue(restored.wells().isEmpty());
		assertTrue(restored.isDirty());
		assertFalse(restored.remove(original));
	}

	@Test
	void duplicateEntriesCannotStealAnExistingCastOrDuplicateAnOwner() {
		var original = well(UUID.randomUUID(), UUID.randomUUID());
		var duplicate = well(UUID.randomUUID(), original.caster());
		var data = new HorizonSavedData(List.of(original, duplicate, well(original.id(), UUID.randomUUID())));
		assertEquals(List.of(original), data.wells());
		assertThrows(IllegalStateException.class, () -> data.put(duplicate));
		assertFalse(data.remove(duplicate));
	}

	@Test
	void collapsedAndMalformedCoresCannotRespawn() {
		var original = well(UUID.randomUUID(), UUID.randomUUID());
		var encoded = HorizonSavedData.Well.CODEC.encodeStart(JsonOps.INSTANCE, original).getOrThrow().getAsJsonObject();
		for (var key : List.of("rank", "units", "disruption")) {
			var invalid = encoded.deepCopy();
			invalid.addProperty(key, -1);
			assertTrue(HorizonSavedData.Well.CODEC.parse(JsonOps.INSTANCE, invalid).isError());
		}
		encoded.addProperty("disruption", 960);
		assertTrue(HorizonSavedData.Well.CODEC.parse(JsonOps.INSTANCE, encoded).isError());
	}
}
