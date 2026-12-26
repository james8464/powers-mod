package com.powers.power.travel;

/** Authority and consent category of a magical movement request. */
public enum TravelKind {
	POWER,
	CRYSTAL,
	PROJECTION,
	COMPANION,
	PLAYER_RETURN,
	/** Only for a fixed realm body recovered from server-owned state. */
	REALM_BODY,
	/** A personal Overworld crossing. Still subject to travel guards and world bounds. */
	REALM_EXIT,
	/** Internal fatal-mind path; never accepted from packets, powers, items, or commands. */
	FATAL_SOUL_RETURN,
	ADMIN_RECOVERY
}
