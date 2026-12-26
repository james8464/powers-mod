package com.powers.companion;

/** Pure priority and frequency rules for Shadow's non-authoritative callouts. */
public final class ShadowCalloutPolicy {
	public static final int CRITICAL_REPEAT_TICKS = 100;
	public static final int NORMAL_CHATTER_TICKS = 200;
	public static final int VERBOSE_CHATTER_TICKS = 80;

	public enum Kind {
		ARRIVAL(true), DREAM(true), ANCHOR(true), GUARD_DOWN(true), WATCHED(true),
		OWNER_DANGER(true), INTRUSION(true), SUPPRESSED(true), ENGAGE(false), DISENGAGE(false);

		private final boolean critical;

		Kind(boolean critical) {
			this.critical = critical;
		}

		public boolean privateOnly() {
			return this == ARRIVAL || this == DREAM || this == ANCHOR || this == GUARD_DOWN || this == WATCHED;
		}

		public boolean critical() { return critical; }
	}

	private ShadowCalloutPolicy() { }

	public static boolean shouldEmit(Kind kind, ShadowCalloutMode mode, long now,
			long lastKindAt, long lastChatterAt) {
		if (kind.critical()) return elapsed(now, lastKindAt) >= CRITICAL_REPEAT_TICKS;
		if (mode == ShadowCalloutMode.CRITICAL_ONLY) return false;
		long cooldown = mode == ShadowCalloutMode.VERBOSE
				? VERBOSE_CHATTER_TICKS : NORMAL_CHATTER_TICKS;
		return elapsed(now, lastKindAt) >= cooldown && elapsed(now, lastChatterAt) >= cooldown;
	}

	public static String spoken(Kind kind) {
		return switch (kind) {
			case ARRIVAL -> "Someone’s teleporting in. Let’s give them a welcome.";
			case DREAM -> "A trespasser at the door of your dreams. Stay sharp.";
			case ANCHOR -> "Someone tried to bind you to this realm. Their spell failed.";
			case GUARD_DOWN -> "Someone’s reaching for you. I can’t hold them back.";
			case WATCHED -> "We’re being watched. How brave of them.";
			case OWNER_DANGER -> "Fall back now. I won’t lose you here.";
			case INTRUSION -> "Enemy close. Draw your blade.";
			case SUPPRESSED -> "Amethyst. I can’t cast here.";
			case ENGAGE -> "I’ve found our prey.";
			case DISENGAGE -> "Clear for now. Pity.";
		};
	}

	public static String visual(Kind kind) {
		return switch (kind) {
			case ARRIVAL -> "SHADOW: INCOMING TELEPORT";
			case DREAM -> "SHADOW: DREAMWALK ATTEMPT";
			case ANCHOR -> "SHADOW: BINDING ATTEMPT";
			case GUARD_DOWN -> "SHADOW: GUARD UNAVAILABLE";
			case WATCHED -> "SHADOW: UNSEEN OBSERVER";
			case OWNER_DANGER -> "SHADOW WARNING: OWNER IN DANGER";
			case INTRUSION -> "SHADOW WARNING: HOSTILE CLOSE";
			case SUPPRESSED -> "SHADOW WARNING: AMETHYST SUPPRESSION";
			case ENGAGE -> "SHADOW: ENGAGING";
			case DISENGAGE -> "SHADOW: CLEAR";
		};
	}

	private static long elapsed(long now, long previous) {
		if (now < previous) return Long.MAX_VALUE;
		return now - previous;
	}
}
