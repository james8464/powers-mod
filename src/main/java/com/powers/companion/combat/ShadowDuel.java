package com.powers.companion.combat;

import java.util.List;

/** Two-cast lookahead for a marked opponent. Replan after each real hit, never reserve the second cast. */
final class ShadowDuel {
	static final int NO_ENERGY_POOL = -1;

	record State(double health, double maxHealth, double ward, boolean airborne, boolean chilled,
			boolean freezable, boolean recovering, boolean imminent, int energy, int targetEnergy, String resisted) {}

	record Plan(ShadowPowerAction action, String reason, double score) {}

	private ShadowDuel() {}

	// Only single-target attacks. A specific list of marks never authorizes an explosion or a global time stop.
	private static boolean focused(String id) {
		return switch (id) {
			case "void_beam", "energy_beam", "ice_manipulation", "lightning_strike", "energy_drain" -> true;
			default -> false;
		};
	}

	static Plan choose(List<ShadowPowerAction> legal, State state, ShadowLearningState experience,
			String context, String type) {
		ShadowPowerAction best = null;
		double value = Double.NEGATIVE_INFINITY;
		for (var first : legal) {
			if (!focused(first.id()) || first.cost() > state.energy()) continue;
			boolean drain = first.id().equals("energy_drain");
			if (drain && !state.recovering()) continue;
			boolean siphon = drain && state.targetEnergy() != NO_ENERGY_POOL;
			int gain = siphon
					? Math.min(ShadowPowerExecutor.DRAIN_LIMIT, state.targetEnergy()) - first.cost() : 0;
			if (siphon && gain <= 0) continue;
			double pressure = pressure(first.id(), state);
			double left = Math.max(0, state.ward() + state.health() - pressure);
			double score = Math.min(state.health() + state.ward(), pressure) - first.cost() * .12;
			if (left == 0) score += 100;
			else {
				int remaining = state.energy() + (siphon ? gain : -first.cost());
				double second = 0;
				for (var next : legal) {
					if (!focused(next.id()) || next.cost() > remaining) continue;
					if (next.id().equals("energy_drain")) continue;
					double nextHit = pressure(next.id(), state);
					double follow = Math.min(left, nextHit) + (nextHit >= left ? 30 : 0);
					if (first.id().equals("ice_manipulation") && next.id().equals("energy_beam")
							&& state.freezable() && !state.chilled() && state.ward() == 0)
						follow += state.imminent() ? 96 : 54;
					second = Math.max(second, follow);
				}
				score += second * .65;
			}
			if (state.chilled() && first.id().equals("energy_beam")) score += 36;
			if (state.airborne() && first.id().equals("lightning_strike")) score += 35;
			if (drain) score += siphon ? gain : 150;
			if (state.ward() > 0 && first.id().equals("void_beam")) score += 35;
			if (first.id().equals("void_beam") && !state.airborne()) score += 4;
			if (first.id().equals(state.resisted())) score -= 300;
			score += 22 * experience.modifier(context, type, first.id());
			if (score > value) {
				best = first;
				value = score;
			}
		}
		if (best == null) return null;
		String reason = switch (best.id()) {
			case "energy_drain" -> "I was running low. I took what I needed from them.";
			case "lightning_strike" -> state.airborne() ? "They were above us. A bolt reaches them before they can dive."
					: "A single bolt costs me almost nothing. I’m saving the rest for the next one.";
			case "ice_manipulation" -> "Ice pins them in place. Once they freeze, I can shatter it with a beam.";
			case "energy_beam" -> state.chilled() ? "They were already frozen. I wanted the ice to break."
					: "A clean line to the mark. No blast to catch you in.";
			default -> state.ward() > 0 ? "Their ward had to go first. I hit it with the Void."
					: "I had a clean shot. The Void takes one life at a time.";
		};
		return new Plan(best, reason, value);
	}

	private static double pressure(String id, State state) {
		if (id.equals("energy_drain") && state.targetEnergy() >= 0) return 0;
		return ShadowPowerExecutor.directDamage(id, state.maxHealth());
	}
}
