package com.powers.migration;

import com.powers.player.PlayerPowers;
import com.powers.power.PowerAffinity;
import com.powers.power.PowerRegistry;

import java.util.ArrayList;
import java.util.List;

/** Deterministic, idempotent normalization for released player-save shapes. */
public final class SaveMigrationRules {
	private SaveMigrationRules() {
	}

	/** Compare resolved powers so a legacy bare name cannot run the same toggle twice. */
	public static boolean hasDistinctPowers(List<String> slots) {
		if (slots == null || slots.size() != PlayerPowers.SLOT_COUNT) return false;
		for (int i = 0; i < slots.size(); i++) {
			var power = PowerRegistry.get(slots.get(i));
			if (power == null) return false;
			for (int j = 0; j < i; j++) {
				if (power == PowerRegistry.get(slots.get(j))) return false;
			}
		}
		return true;
	}

	/**
	 * Preserves a genuinely unassigned new player, but repairs any non-empty
	 * partial, duplicate, oversized, forbidden, or retired innate loadout.
	 */
	public static List<String> canonicalPowerSlots(List<String> stored, PowerAffinity affinity) {
		if (stored == null || stored.isEmpty()) return List.of();
		PowerAffinity safeAffinity = affinity == null ? PowerAffinity.RADIANT : affinity;
		List<String> normalized = new ArrayList<>(PlayerPowers.SLOT_COUNT);
		for (String id : stored) {
			if (normalized.size() >= PlayerPowers.SLOT_COUNT) break;
			normalized.add(id == null ? "" : id);
		}
		while (normalized.size() < PlayerPowers.SLOT_COUNT) {
			normalized.add("powers:retired_missing_slot");
		}
		return PowerRegistry.reconcile(normalized, safeAffinity);
	}
}
