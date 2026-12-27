package com.powers.magic.runtime;

import com.powers.magic.InteractionContext;
import com.powers.magic.InteractionOutcome;
import com.powers.magic.MagicActionCatalogue;
import com.powers.magic.MagicActionId;
import com.powers.magic.MagicInteractionResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicRuntimeTest {
	private static final UUID CASTER = UUID.fromString("11111111-1111-1111-1111-111111111111");
	private static final UUID OTHER = UUID.fromString("22222222-2222-2222-2222-222222222222");
	private MagicActionCatalogue catalogue;
	private ActiveMagicIndex index;
	private MagicRuntime runtime;
	private List<MagicReactionEvent> cues;

	@BeforeEach
	void createRuntime() {
		catalogue = MagicActionCatalogue.defaults();
		index = new ActiveMagicIndex(16);
		runtime = new MagicRuntime(catalogue, MagicInteractionResolver.defaults(catalogue), index);
		cues = new ArrayList<>();
	}

	@Test
	void emptySingleAndExpiredPreviewsKeepIndependentImmutableEvidence() {
		var fire = cast("fireball", CASTER, 0, 64, 0, 32, 100);
		var empty = runtime.previewCast(fire);
		assertTrue(empty.reactions().isEmpty());
		var ice = presence("00000000-0000-0000-0000-000000000017", OTHER,
				"ice_manipulation", 1, 64, 1, 12, 101);
		index.register(ice);
		var hit = runtime.previewCast(fire);
		assertEquals(1, hit.reactions().size());
		assertEquals(List.of(hit.reactions().getFirst().resolution()), hit.adjustment().resolutions());
		assertEquals(empty, runtime.previewCast(fire.rebased("overworld", fire.anchor(), 101)));
		assertEquals(0, index.size());
		assertEquals(ice, hit.reactions().getFirst().existing());
		assertEquals(CastAdjustment.combine(List.of()), empty.adjustment());
	}

	@Test
	void anchorCancelsTravelBeforeAResidueCanCommit() {
		index.register(presence("00000000-0000-0000-0000-000000000001", OTHER,
				"dimensional_anchor", 0, 64, 0, 12, 200));
		MagicCastContext travel = cast("time_shift", CASTER, 0, 64, 0, 40, 100);

		MagicCastPreview preview = runtime.previewCast(travel);
		CastAdjustment adjustment = preview.adjustment();
		runtime.emitReactions(preview, cues::add);

		assertFalse(adjustment.allowed());
		assertEquals(InteractionOutcome.CANCEL, adjustment.resolutions().getFirst().outcome());
		assertEquals(1, index.size(), "the existing anchor remains; the blocked cast adds nothing");
		assertEquals(1, cues.size());
	}

	@Test
	void successfulCommitRegistersAdjustedResidueOnlyAfterExecution() {
		MagicCastContext fire = cast("fireball", CASTER, 0, 64, 0, 32, 100);
		CastAdjustment adjustment = runtime.previewCast(fire).adjustment();

		assertTrue(adjustment.allowed());
		assertEquals(0, index.size());
		MagicPresenceId id = runtime.commitCast(fire, adjustment);

		assertEquals(1, index.size());
		assertEquals(List.of(id), index.nearby("overworld", 0, 64, 0, 40, 100).stream()
				.map(MagicPresence::id).toList());
	}

	@Test
	void delayedExecutionRebasesResidueAtTheActualCompletionPlaceAndTick() {
		MagicCastContext started = cast("fireball", CASTER, 0, 64, 0, 32, 100);
		CastAdjustment adjustment = runtime.previewCast(started).adjustment();
		MagicCastContext completed = started.rebased("overworld", PresenceAnchor.fixed(24, 70, 24), 220);

		runtime.commitCast(completed, adjustment);

		assertTrue(index.nearby("overworld", 0, 64, 0, 2, 220).isEmpty());
		assertEquals(1, index.nearby("overworld", 24, 70, 24, 2, 220).size());
		assertEquals(1, index.nearby("overworld", 24, 70, 24, 2, 249).size());
		assertTrue(index.nearby("overworld", 24, 70, 24, 2, 250).isEmpty());
	}

	@Test
	void repeatedPairInOneCellAndTickEmitsOneReactionCue() {
		index.register(presence("00000000-0000-0000-0000-000000000002", OTHER,
				"ice_manipulation", 1, 64, 1, 12, 200));
		MagicCastContext fire = cast("fireball", CASTER, 0, 64, 0, 32, 100);

		runtime.emitReactions(runtime.previewCast(fire), cues::add);
		runtime.emitReactions(runtime.previewCast(fire), cues::add);

		assertEquals(1, cues.size());
		assertEquals("steam", cues.getFirst().resolution().cue().motif());
	}

	@Test
	void allowedPreviewHasNoReactionSideEffectsUntilSuccessfulCommitPathEmitsIt() {
		index.register(presence("00000000-0000-0000-0000-000000000004", OTHER,
				"ice_manipulation", 1, 64, 1, 12, 200));
		MagicCastContext fire = cast("fireball", CASTER, 0, 64, 0, 32, 100);

		MagicCastPreview preview = runtime.previewCast(fire);

		assertTrue(preview.allowed());
		assertTrue(cues.isEmpty());
		assertEquals(0, runtime.pendingCueKeys());
		runtime.emitReactions(preview, cues::add);
		assertEquals(1, cues.size());
		assertEquals(1, runtime.pendingCueKeys());
	}

	@Test
	void rejectedPreviewEmitsOnlyTheReactionThatActuallyBlockedTheCast() {
		index.register(presence("00000000-0000-0000-0000-000000000005", OTHER,
				"dimensional_anchor", 0, 64, 0, 12, 200));
		index.register(presence("00000000-0000-0000-0000-000000000006", OTHER,
				"ice_manipulation", 1, 64, 1, 12, 200));
		MagicCastPreview preview = runtime.previewCast(cast("time_shift", CASTER, 0, 64, 0, 40, 100));

		runtime.emitBlockingReactions(preview, cues::add);

		assertFalse(preview.allowed());
		assertEquals(1, cues.size());
		assertTrue(cues.getFirst().resolution().blocksFirst());
	}

	@Test
	void ownerAndServerCleanupRemoveRuntimeStateAndDedupeKeys() {
		index.register(presence("00000000-0000-0000-0000-000000000003", CASTER,
				"fireball", 0, 64, 0, 4, 200));
		assertEquals(1, runtime.clearOwner(CASTER));
		assertEquals(0, index.size());

		runtime.clearAll();
		assertEquals(0, runtime.pendingCueKeys());
	}

	@Test
	void explicitlyRemovedImpactPresenceCannotCollideAgain() {
		MagicPresence presence = presence("00000000-0000-0000-0000-000000000099", OTHER,
				"void_beam", 0, 64, 0, 4, 200);
		runtime.registerPresence(presence);

		assertTrue(runtime.removePresence(presence.id()));
		assertFalse(runtime.removePresence(presence.id()));
		assertTrue(runtime.previewCast(cast("starfall", CASTER, 0, 64, 0, 8, 100))
				.reactions().isEmpty());
	}

	@Test
	void everyOrderedPairRespectsExactContactTravelAndExpiry() {
		var actions = catalogue.definitions().stream()
				.filter(action -> action.origin() != com.powers.magic.MagicOrigin.EXTENSION).toList();
		var resolver = MagicInteractionResolver.defaults(catalogue);
		int checked = 0;
		for (var first : actions) {
			double radius = Math.max(4.0, first.baseRange());
			for (var second : actions) {
				var name = first.id().value() + " against " + second.id().value();
				double reach = Math.max(1.0, Math.min(128.0, second.baseRange()));
				// Tangent spheres meet exactly on a negative chunk boundary.
				var query = new MagicCastContext(first, CASTER, "overworld",
						PresenceAnchor.fixed(-16 + radius, 64, 0), radius, 100, InteractionContext.DEFAULT);
				var id = MagicPresenceId.random();
				runtime.registerPresence(new MagicPresence(id, second.id(), OTHER, "overworld",
						PresenceAnchor.fixed(-16 - reach, 64, 0), reach, 101));
				var expected = resolver.resolve(first, second, InteractionContext.DEFAULT);
				var edge = runtime.previewCast(query);
				assertEquals(List.of(expected), edge.adjustment().resolutions(), name);
				assertEquals(!expected.blocksFirst(), edge.allowed(), name);
				assertTrue(runtime.movePresence(id, "overworld",
						PresenceAnchor.fixed(-16 - reach - 1.0 / 4096, 64, 0)), name);
				assertTrue(runtime.previewCast(query).reactions().isEmpty(), name);

				// A mobile cast crosses dimensions, outlives its residue, then expires at tick 110.
				var top = PresenceAnchor.fixed(0, 64 + radius + reach, 0);
				assertTrue(runtime.rebindPresence(id, "nether", top, 110), name);
				var below = PresenceAnchor.fixed(0, 64, 0);
				assertTrue(runtime.previewCast(query.rebased("overworld", below, 101)).reactions().isEmpty(), name);
				var otherSide = runtime.previewCast(query.rebased("nether", below, 109));
				assertEquals(edge.adjustment(), otherSide.adjustment(), name);
				assertEquals(OTHER, otherSide.reactions().getFirst().existing().owner(), name);
				assertTrue(runtime.previewCast(query.rebased("nether", below, 110)).reactions().isEmpty(), name);
				assertEquals(0, runtime.activePresenceCount(), name);
				assertEquals(0, runtime.activePresenceCellCount(), name);
				assertFalse(runtime.movePresence(id, "overworld", below), name);
				checked++;
			}
		}
		assertEquals(4_225, checked);
	}

	private MagicCastContext cast(String action, UUID owner, double x, double y, double z,
			double queryRadius, long gameTime) {
		return new MagicCastContext(catalogue.definition(new MagicActionId(action)), owner,
				"overworld", PresenceAnchor.fixed(x, y, z), queryRadius, gameTime,
				InteractionContext.DEFAULT);
	}

	private static MagicPresence presence(String id, UUID owner, String action,
			double x, double y, double z, double radius, long expiresAt) {
		return new MagicPresence(new MagicPresenceId(UUID.fromString(id)), new MagicActionId(action), owner,
				"overworld", PresenceAnchor.fixed(x, y, z), radius, expiresAt);
	}
}
