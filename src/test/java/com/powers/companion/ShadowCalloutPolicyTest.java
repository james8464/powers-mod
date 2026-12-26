package com.powers.companion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowCalloutPolicyTest {
	@Test
	void criticalWarningsSurviveCriticalOnlyModeAndChatterCooldown() {
		assertTrue(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.OWNER_DANGER,
				ShadowCalloutMode.CRITICAL_ONLY, 1_000, 0, 1_000));
		assertFalse(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.ENGAGE,
				ShadowCalloutMode.CRITICAL_ONLY, 1_000, 0, 0));
		assertFalse(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.OWNER_DANGER,
				ShadowCalloutMode.VERBOSE, 1_050, 1_000, 0));
		assertTrue(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.OWNER_DANGER,
				ShadowCalloutMode.NORMAL, 1_100, 1_000, 1_100));
	}

	@Test
	void blockedAttemptsAndGuardFailureArePrivateAndThrottled() {
		for (var kind : new ShadowCalloutPolicy.Kind[]{ShadowCalloutPolicy.Kind.DREAM,
				ShadowCalloutPolicy.Kind.ANCHOR, ShadowCalloutPolicy.Kind.GUARD_DOWN}) {
			assertTrue(kind.privateOnly());
			assertFalse(ShadowCalloutPolicy.shouldEmit(kind, ShadowCalloutMode.NORMAL, 1_099, 1_000, 0));
			assertTrue(ShadowCalloutPolicy.shouldEmit(kind, ShadowCalloutMode.CRITICAL_ONLY, 1_100, 1_000, 0));
		}
	}

	@Test
	void purificationIsPrivateEvenWhenRevealedAndWillNotRepeatEveryStrike() {
		for (var kind : new ShadowCalloutPolicy.Kind[]{ShadowCalloutPolicy.Kind.PURIFICATION_BLOCKED,
				ShadowCalloutPolicy.Kind.PURIFICATION_EXPOSED}) {
			assertTrue(kind.privateOnly());
			assertTrue(kind.critical());
			for (int hit = 1; hit <= 30; hit++) {
				assertFalse(ShadowCalloutPolicy.shouldEmit(kind, ShadowCalloutMode.VERBOSE, 1_000 + 6 * hit, 1_000, 0));
			}
			assertTrue(ShadowCalloutPolicy.shouldEmit(kind, ShadowCalloutMode.CRITICAL_ONLY, 1_400, 1_000, 1_400));
		}
	}

	@Test
	void normalAndVerboseChatterUseDifferentGlobalFrequencyCaps() {
		assertFalse(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.ENGAGE,
				ShadowCalloutMode.NORMAL, 1_100, 0, 1_000));
		assertTrue(ShadowCalloutPolicy.shouldEmit(ShadowCalloutPolicy.Kind.ENGAGE,
				ShadowCalloutMode.VERBOSE, 1_100, 0, 1_000));
		for (ShadowCalloutPolicy.Kind kind : ShadowCalloutPolicy.Kind.values()) {
			assertFalse(ShadowCalloutPolicy.spoken(kind).isBlank());
			assertFalse(ShadowCalloutPolicy.visual(kind).isBlank());
		}
	}
}
