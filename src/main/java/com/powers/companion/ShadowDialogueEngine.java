package com.powers.companion;

import java.util.Locale;

/** Truthful deterministic task voice with a restrained Darkness agenda. */
public final class ShadowDialogueEngine {
	public String accepted(ShadowRequest request) {
		return switch (request.kind()) {
			case FOLLOW -> "I follow. The dark keeps pace without complaint.";
			case STAY -> "I remain here. Even still shadows are watching.";
			case GUARD -> request.subject().equals("owner") ? "I’ll guard you. The dark is watching."
					: "I will guard it. The dark remembers what enters.";
			case ATTACK -> "I see the target. Let it learn to fear your shadow.";
			case DEFEND -> "I will defend you. Depend on the dark for this breath.";
			case GET_ITEM -> "I will search for it; I will not pretend I found what is absent.";
			case CONJURE_ITEM -> "If the Darkness permits that object, I will shape it.";
			case SCOUT -> "I will scout ahead and return with only what I can verify.";
			case RANGE_PREFERENCE -> "I will alter my distance, but not abandon sound tactics.";
			case USE_POWER -> "I will use it when a legal target and enough Darkness remain.";
			case STOP_POWER, STOP -> "It ends now.";
			default -> "I heard you. The dark has not forgotten the request.";
		};
	}

	/** Speak only the committed outcome of an immediate power order. */
	public String powerResult(String id, boolean success, String reason) {
		if (!success) return failure(reason);
		boolean stop = "power_stopped".equals(reason);
		if ("forcefield".equals(id)) {
			return stop ? "My ward is down." : "My ward is up. Let them waste a volley.";
		}
		String name = id.replace('_', ' ');
		if (stop) return "I’ve released " + name + ".";
		return switch (id) {
			case "time_freeze" -> "Time stands still.";
			case "flight" -> "I’ll take the air.";
			case "invisibility" -> "Out of sight.";
			case "fireball" -> "Fireball away.";
			case "lightning_strike" -> "The storm answered.";
			default -> "I’ve cast " + name + ".";
		};
	}

	public String failure(String reason) {
		if ("gifted_ward".equals(reason)) return "I’m still wearing a borrowed ward. I can raise mine once it breaks.";
		if ("countered_or_blocked".equals(reason)) return "Something blocked that cast. Try a different angle or break their defences.";
		if ("server_work_budget".equals(reason)) return "Too many spells at once. Give me a moment.";
		if ("inactive_power".equals(reason)) return "That power is already down.";
		if ("friendly_target".equals(reason)) return "That’s a friend. Choose another target.";
		if ("protected_target".equals(reason)) return "That target is under protection.";
		if ("amethyst_suppressed".equals(reason)) return "Amethyst is choking my magic. Lead me away from it.";
		if ("unknown_power".equals(reason)) return "I don’t know that power.";
		String normalized = reason == null ? "" : reason.toLowerCase(Locale.ROOT);
		if (normalized.equals("target_too_far")) return "Bring that target within "
				+ com.powers.companion.combat.ShadowCombatController.PURSUIT_RANGE + " blocks of you.";
		if (normalized.contains("target")) return "I need a target. Look at an enemy and ask again.";
		if (normalized.contains("energy")) return "My Darkness energy was insufficient for that act.";
		if (normalized.contains("forbidden")) return "That object cannot be conjured. Some powers must remain earned.";
		if (normalized.contains("timeout")) return "The task expired before I could complete it.";
		if (normalized.contains("busy")) return "I am already carrying out another command.";
		return "I couldn’t finish that task.";
	}

	public String clarification(ShadowRequest request) {
		if ("unknown_name".equals(request.reason())) return "I cannot verify that name. Use its registry ID.";
		return "That name has several meanings: " + request.reason() + ". Which one?";
	}
}
