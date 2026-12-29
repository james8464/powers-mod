package com.powers.magic;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicInteractionResolverTest {
	private static MagicActionCatalogue catalogue;
	private static MagicInteractionResolver resolver;

	@BeforeAll
	static void createResolver() {
		catalogue = MagicActionCatalogue.defaults();
		resolver = MagicInteractionResolver.defaults(catalogue);
	}

	@Test
	void everyUnorderedPairIncludingSelfHasMechanicsAndPresentation() {
		var pairs = resolver.allPairs();
		Set<ActionPair> unique = new HashSet<>();

		int actions = catalogue.definitions().size();
		assertEquals(actions * (actions + 1) / 2, pairs.size());
		for (ResolvedPair pair : pairs) {
			assertTrue(unique.add(pair.pair()), pair.pair().toString());
			assertNotNull(pair.resolution().outcome(), pair.pair().toString());
			assertTrue(pair.resolution().cue().isComplete(), pair.pair().toString());
			assertTrue(pair.resolution().hasFiniteMultipliers(), pair.pair().toString());
			assertTrue(!pair.resolution().mechanics().isBlank(), pair.pair().toString());
		}
	}

	@Test
	void completeInteractionMatrixHasAnExactMutationSensitiveContract() throws NoSuchAlgorithmException {
		MessageDigest digest = MessageDigest.getInstance("SHA-256");
		for (ResolvedPair pair : resolver.allPairs()) {
			InteractionResolution value = pair.resolution();
			String row = pair.pair() + "|" + value.outcome() + "|"
					+ Double.doubleToLongBits(value.firstPotencyMultiplier()) + "|"
					+ Double.doubleToLongBits(value.secondPotencyMultiplier()) + "|"
					+ Double.doubleToLongBits(value.firstDurationMultiplier()) + "|"
					+ Double.doubleToLongBits(value.secondDurationMultiplier()) + "|"
					+ Double.doubleToLongBits(value.firstRangeMultiplier()) + "|"
					+ Double.doubleToLongBits(value.secondRangeMultiplier()) + "|"
					+ value.replacementAspect() + "|" + value.blocksFirst() + "|"
					+ value.blocksSecond() + "|" + value.cue().motif() + "|"
					+ value.cue().sound() + "|" + value.cue().primaryColor() + "|"
					+ value.cue().secondaryColor() + "|" + value.cue().glyphSeed() + "|"
					+ value.cue().intensity() + "|" + value.mechanics() + "\n";
			digest.update(row.getBytes(StandardCharsets.UTF_8));
		}
		assertEquals("a245875889ebc8090fb35897679deaba00c2230ff9e289bb2247d58181afbd7e",
				HexFormat.of().formatHex(digest.digest()));
	}

	@Test
	void flameAndFrostTransformIntoSteamInEitherOrder() {
		InteractionResolution forward = resolve("fireball", "ice_manipulation");
		InteractionResolution reverse = resolve("ice_manipulation", "fireball");

		assertEquals(InteractionOutcome.TRANSFORM, forward.outcome());
		assertEquals("steam", forward.cue().motif());
		assertEquals(InteractionOutcome.TRANSFORM, reverse.outcome());
		assertEquals("steam", reverse.cue().motif());
		assertEquals(forward.firstPotencyMultiplier(), reverse.secondPotencyMultiplier());
	}

	@Test
	void dimensionalAnchorCancelsTravelBeforeItCanCommit() {
		InteractionResolution resolution = resolve("time_shift", "dimensional_anchor");

		assertEquals(InteractionOutcome.CANCEL, resolution.outcome());
		assertTrue(resolution.blocksFirst());
		assertEquals("anchor_chains", resolution.cue().motif());
	}

	@Test
	void lightAndDarknessFormAnEclipseContest() {
		InteractionResolution resolution = resolve("light_crystal", "dark_crystal");

		assertEquals(InteractionOutcome.CONTEST, resolution.outcome());
		assertEquals("eclipse", resolution.cue().motif());
	}

	@Test
	void infusionAndBloomLeaveTheDecisionToTheActiveRiteInBothOrders() {
		for (var pair : java.util.List.of(resolve("life_bloom", "darkness_infusion"),
				resolve("darkness_infusion", "life_bloom"))) {
			assertEquals(InteractionOutcome.CONTEST, pair.outcome());
			assertEquals("withered_bloom", pair.cue().motif());
			assertTrue(!pair.blocksFirst() && !pair.blocksSecond());
			assertEquals(1.0, pair.firstDurationMultiplier());
			assertEquals(1.0, pair.firstRangeMultiplier());
		}
		assertTrue(resolve("life_bloom", "nightfall_dominion").blocksFirst());
	}

	@Test
	void opposedRealmMatterMutuallyAnnihilates() {
		InteractionResolution resolution = resolve("darkness_block", "pure_light_block");

		assertEquals(InteractionOutcome.CANCEL, resolution.outcome());
		assertTrue(resolution.blocksFirst());
		assertTrue(resolution.blocksSecond());
		assertEquals("realm_annihilation", resolution.cue().motif());
	}

	@Test
	void crossingEnergyAndVoidBeamsDestabilizeWithTheirAuthoredClash() {
		InteractionResolution resolution = resolve("energy_beam", "void_beam");

		assertEquals(InteractionOutcome.DESTABILIZE, resolution.outcome());
		assertEquals("annihilating_beam_clash", resolution.cue().motif());
		assertEquals("celestial_ring", resolution.cue().sound());
		assertTrue(!resolution.blocksFirst());
		assertTrue(!resolution.blocksSecond());
	}

	@Test
	void sameAspectActionsResonateWhileUnrelatedActionsSafelyCoexist() {
		assertEquals(InteractionOutcome.RESONATE, resolve("fireball", "inferno").outcome());
		assertEquals(InteractionOutcome.COEXIST, resolve("flight", "soul_compass").outcome());
	}

	@Test
	void poweredAmethystWardOvercomesCrystalPriorityWithAFractureCue() {
		InteractionResolution resolution = resolve("chrono_stop", "amethyst_ward");

		assertEquals(InteractionOutcome.CANCEL, resolution.outcome());
		assertTrue(resolution.blocksFirst());
		assertEquals("amethyst_fracture", resolution.cue().motif());
	}

	@Test
	void groundingDampensStormsInEitherOrderAndLeavesUnrelatedPairsAlone() {
		var ground = new InteractionContext(false, true, false, 0, 0);
		var storm = catalogue.definition(new MagicActionId("lightning_strike"));
		var flight = catalogue.definition(new MagicActionId("flight"));
		var compass = catalogue.definition(new MagicActionId("soul_compass"));
		assertEquals("grounded_storm", resolver.resolve(storm, flight, ground).cue().motif());
		assertEquals("grounded_storm", resolver.resolve(flight, storm, ground).cue().motif());
		assertEquals(InteractionOutcome.COEXIST, resolver.resolve(flight, compass, ground).outcome());
	}

	@Test
	void twoRankPointsBreakAnOtherwiseBalancedEclipseForEitherCaster() {
		var light = catalogue.definition(new MagicActionId("call_radiant"));
		var dark = catalogue.definition(new MagicActionId("call_hollowed"));
		assertEquals(InteractionOutcome.CONTEST, resolver.resolve(light, dark,
				new InteractionContext(false, false, false, 1, 0)).outcome());
		assertTrue(resolver.resolve(light, dark, new InteractionContext(false, false, false, 2, 0))
				.blocksSecond());
		assertTrue(resolver.resolve(light, dark, new InteractionContext(false, false, false, 0, 2))
				.blocksFirst());
	}

	private static InteractionResolution resolve(String first, String second) {
		return resolver.resolve(catalogue.definition(new MagicActionId(first)),
				catalogue.definition(new MagicActionId(second)), InteractionContext.DEFAULT);
	}
}
