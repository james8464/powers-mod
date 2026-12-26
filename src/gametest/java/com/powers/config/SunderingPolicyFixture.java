package com.powers.config;

/** Scope a terrain-disabled server policy to one synchronous rite test. */
public final class SunderingPolicyFixture {
	private SunderingPolicyFixture() {}

	public static void withoutTerrain(Runnable test) {
		try (var policy = PowersConfigLoader.installForGameTest(
				"{\"schemaVersion\":4,\"allowTerrainDamage\":false}")) {
			test.run();
		} catch (Exception failure) {
			throw new IllegalStateException(failure);
		}
	}
}
