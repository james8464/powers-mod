package com.powers.companion;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;

class ShadowCompanionDataTest {
	@Test
	void defaultsAndMutationsClampPersistentGameplayState() {
		var defaults = ShadowCompanionData.defaults();
		assertEquals(1_850, defaults.energy());
		assertEquals(ShadowStance.FOLLOW, defaults.stance());
		assertFalse(defaults.revealed());
		assertTrue(defaults.bodyUuid().isEmpty());
		assertEquals(0, defaults.places().size());
		assertEquals(ShadowCalloutMode.NORMAL, defaults.preferredCalloutMode());

		UUID body = UUID.fromString("2d4277a8-1716-4a35-bd28-1ba94484f9d4");
		var changed = defaults.withEnergy(9_999).withStance(null)
				.withRevealed(true).withBodyId(body).withRecallReadyAt(-40L)
				.withCalloutMode(ShadowCalloutMode.VERBOSE);
		assertEquals(1_850, changed.energy());
		assertEquals(ShadowStance.FOLLOW, changed.stance());
		assertTrue(changed.revealed());
		assertEquals(body, changed.bodyUuid().orElseThrow());
		assertEquals(0L, changed.recallReadyAt());
		assertEquals(ShadowCalloutMode.VERBOSE, changed.preferredCalloutMode());
	}

	@Test
	void idleAndUnchangedBodySamplesNeedNoAttachmentWrite() {
		var idle = ShadowCompanionData.defaults();
		assertSame(idle, ShadowCompanionData.defaults());
		assertSame(idle, idle.withoutBody());
		String id = "2d4277a8-1716-4a35-bd28-1ba94484f9d4";
		var active = idle.sampleBody(417, true, id);
		assertEquals(idle.withEnergy(417).withRevealed(true).withBodyId(UUID.fromString(id)), active);
		assertSame(active, active.sampleBody(417, true, id));
		assertEquals(active.withEnergy(418), active.sampleBody(418, true, id));
		assertEquals(active.withRevealed(false), active.sampleBody(417, false, id));
		assertEquals(active.withoutBody(), active.sampleBody(417, true, ""));
		assertTrue(idle.bodyUuid().isEmpty());
	}

	@Test
	void codecRoundTripsOnlySanitizedSaveSafeValues() {
		UUID body = UUID.fromString("2d4277a8-1716-4a35-bd28-1ba94484f9d4");
		var original = ShadowCompanionData.defaults().withEnergy(417)
				.withStance(ShadowStance.GUARD).withRevealed(true)
				.withBodyId(body).withRecallReadyAt(12_345L)
				.withPlaces(ShadowPlaceMemory.empty().remember("home",
						net.minecraft.resources.Identifier.parse("minecraft:overworld"),
						new net.minecraft.core.BlockPos(4, 70, -8)).memory());
		original = original.withCalloutMode(ShadowCalloutMode.CRITICAL_ONLY)
				.withEnergy(416).withLearnedCombat("bounded-feedback");
		assertEquals(1, original.places().size());
		assertEquals(ShadowCalloutMode.CRITICAL_ONLY, original.preferredCalloutMode());
		var encoded = ShadowCompanionData.CODEC.encodeStart(JsonOps.INSTANCE, original).getOrThrow();
		var decoded = ShadowCompanionData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
		assertEquals(original, decoded);
	}
}
