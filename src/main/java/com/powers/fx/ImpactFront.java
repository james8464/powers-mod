package com.powers.fx;

/** Major events only. The moving front illustrates the direction of the underlying force. */
public enum ImpactFront {
	RIFT(6, true, 20), ECLIPSE(6, false, 28), CLASH(16, false, 20),
	SUTURE(24, true, 24), FIRMAMENT(32, false, 30);

	public final int reach;
	public final boolean inward;
	public final int ticks;

	ImpactFront(int reach, boolean inward, int ticks) {
		this.reach = reach;
		this.inward = inward;
		this.ticks = ticks;
	}

	/** Ordinary casts and smaller reactions have no world front. */
	public static ImpactFront forMotif(String motif) {
		return switch (motif) {
			case "star_rift" -> RIFT;
			case "eclipse" -> ECLIPSE;
			case "annihilating_beam_clash", "realm_annihilation" -> CLASH;
			case "world_suture" -> SUTURE;
			case "last_firmament" -> FIRMAMENT;
			default -> null;
		};
	}

	/** Distance from the epicentre in blocks at a fractional client tick. */
	public double radius(double age) {
		double t = Math.clamp(age / ticks, 0.0, 1.0);
		return reach * (inward ? 1 - t * t : t * (2 - t));
	}

	/** Soft onset and longer falloff prevent single-frame flashes. */
	public double opacity(double age) {
		return Math.clamp(Math.min(age / 3, (ticks - age) / 7), 0.0, 1.0);
	}
}
