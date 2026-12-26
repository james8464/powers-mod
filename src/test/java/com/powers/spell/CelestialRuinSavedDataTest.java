package com.powers.spell;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CelestialRuinSavedDataTest {
	@Test
	void radialCoreAndItsIndependentPendingBoundarySurviveRestart() {
		var done = new com.powers.util.BoundedSphereCursor(120).preview(Integer.MAX_VALUE);
		var original = new CelestialRuinSavedData.Snapshot("minecraft:overworld", 2, 80, 9,
				"123e4567-e89b-12d3-a456-426614174000", 0, true, done, 8_000,
				"bowl", done, 12_000, false, true, 2_781, 10_240, 9);
		var encoded = CelestialRuinSavedData.CODEC.encodeStart(JsonOps.INSTANCE,
				new CelestialRuinSavedData(List.of(original))).getOrThrow();
		var restored = CelestialRuinSavedData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
		assertEquals(original, restored.snapshots().getFirst());
	}

	@Test
	void codecRoundTripPreservesCountdownAndDestructionCursor() {
		CelestialRuinSavedData.Snapshot snapshot = new CelestialRuinSavedData.Snapshot(
				"powers:dark_realm", 12, 90, -4,
				"123e4567-e89b-12d3-a456-426614174000", 417, true,
				new com.powers.util.BoundedSphereCursor.Snapshot(120, -17, 42, 8, false));
		CelestialRuinSavedData original = new CelestialRuinSavedData(List.of(snapshot));

		JsonElement encoded = CelestialRuinSavedData.CODEC.encodeStart(JsonOps.INSTANCE, original).getOrThrow();
		CelestialRuinSavedData decoded = CelestialRuinSavedData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();

		assertEquals(List.of(snapshot), decoded.snapshots());
	}

	@Test
	void originalDarkPaletteSurvivesRestartAndLegacyDataDefaultsToLight() {
		var cursor = new com.powers.util.BoundedSphereCursor(120).snapshot();
		var snapshot = new CelestialRuinSavedData.Snapshot("minecraft:overworld", 2, 80, 9,
				"123e4567-e89b-12d3-a456-426614174000", 900, false, cursor, 0,
				"", cursor, 0, true, true);
		var encoded = CelestialRuinSavedData.CODEC.encodeStart(JsonOps.INSTANCE,
				new CelestialRuinSavedData(List.of(snapshot))).getOrThrow();
		var restored = CelestialRuinSavedData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
		assertEquals(snapshot, restored.snapshots().getFirst());
		encoded.getAsJsonObject().getAsJsonArray("rituals").get(0).getAsJsonObject().remove("dark");
		encoded.getAsJsonObject().getAsJsonArray("rituals").get(0).getAsJsonObject().remove("expanded");
		var legacy = CelestialRuinSavedData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
		assertFalse(legacy.snapshots().getFirst().dark());
		assertFalse(legacy.snapshots().getFirst().expanded());
		assertEquals(-1, legacy.snapshots().getFirst().bowlStep());
		assertEquals(0, legacy.snapshots().getFirst().rank());
	}

	@Test
	void codecPreservesWriteAheadDestructiveCommit() {
		var start = new com.powers.util.BoundedSphereCursor.Snapshot(120, -20, 3, 4, false);
		var end = new com.powers.util.BoundedSphereCursor.Snapshot(120, -19, 4, 5, false);
		CelestialRuinSavedData.Snapshot snapshot = new CelestialRuinSavedData.Snapshot(
				"minecraft:overworld", 2, 80, 9,
				"123e4567-e89b-12d3-a456-426614174000", 0, true, start, 42,
				"crater", end, 42);

		JsonElement encoded = CelestialRuinSavedData.CODEC.encodeStart(JsonOps.INSTANCE,
				new CelestialRuinSavedData(List.of(snapshot))).getOrThrow();
		CelestialRuinSavedData decoded = CelestialRuinSavedData.CODEC.parse(
				JsonOps.INSTANCE, encoded).getOrThrow();

		assertEquals(snapshot, decoded.snapshots().getFirst());
		assertFalse(decoded.snapshots().getFirst().pendingPhase().isBlank());
	}
}
