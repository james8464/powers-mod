package com.powers.power.abilities;

/** A session toggle can only revoke the survival permission that it supplied. */
public final class FlightRules {
	private FlightRules() { }

	public static boolean grant(boolean nativeFlight, boolean mayFly) {
		return !nativeFlight && !mayFly;
	}

	public static boolean revoke(boolean nativeFlight, boolean granted) {
		return !nativeFlight && granted;
	}
}
