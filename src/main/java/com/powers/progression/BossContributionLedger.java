package com.powers.progression;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/** Bounded server-thread encounter ledger with deterministic one-shot resolution. */
public final class BossContributionLedger {
	private static final int MAX_ENCOUNTERS = 64;
	private static final int MAX_TRACKED_PER_ENCOUNTER = 512;
	private static final int MAX_RESOLVED_ENCOUNTERS = 128;
	private final LinkedHashMap<UUID, Encounter> encounters = new LinkedHashMap<>(16, 0.75F, true);
	private final LinkedHashSet<UUID> resolvedEncounters = new LinkedHashSet<>();

	public boolean noteDamage(UUID encounter, UUID player, double amount, long tick) {
		return note(encounter, player, amount, 0.0, 0, tick);
	}

	public boolean noteSupport(UUID encounter, UUID player, double amount, long tick) {
		return note(encounter, player, 0.0, amount, 0, tick);
	}

	public boolean noteControl(UUID encounter, UUID player, int ticks, long tick) {
		return note(encounter, player, 0.0, 0.0, Math.max(0, ticks), tick);
	}

	public boolean hasRecentActivity(UUID encounter, UUID player, long tick) {
		Encounter state = encounters.get(encounter);
		Contribution contribution = state == null ? null : state.contributors.get(player);
		return contribution != null && BossContributionRules.recent(contribution.lastTick, tick);
	}

	public List<UUID> resolve(UUID encounter, long tick, Predicate<UUID> active) {
		return resolve(encounter, tick, null, active);
	}

	/** Reserve one of the ordinary awards even if the finishing hit came after the roster filled. */
	public List<UUID> resolve(UUID encounter, long tick, UUID finisher, Predicate<UUID> active) {
		if (encounter == null || tick < 0 || active == null || resolvedEncounters.contains(encounter)) return List.of();
		Encounter state = encounters.remove(encounter);
		rememberResolved(encounter);
		List<UUID> result = new ArrayList<>();
		if (finisher != null && active.test(finisher)) result.add(finisher);
		if (state != null) {
			// At capacity compare each player's strongest role in multiples of its own threshold.
			// UUID breaks ties and keeps reward delivery deterministic regardless of packet order.
			state.contributors.entrySet().stream()
					.filter(entry -> !entry.getKey().equals(finisher) && entry.getValue().qualifies())
					.filter(entry -> BossContributionRules.recent(entry.getValue().lastTick, tick))
					.sorted(Comparator.<Map.Entry<UUID, Contribution>>comparingDouble(entry -> entry.getValue().score())
							.reversed().thenComparing(Map.Entry::getKey))
					.map(Map.Entry::getKey)
					.filter(active)
					.limit(BossContributionRules.MAX_CONTRIBUTORS - result.size())
					.forEach(result::add);
		}
		result.sort(null);
		return List.copyOf(result);
	}

	public int activeEncounters() {
		return encounters.size();
	}

	public void clear() {
		encounters.clear();
		resolvedEncounters.clear();
	}

	private boolean note(UUID encounter, UUID player, double damage, double support,
			int controlTicks, long tick) {
		if (encounter == null || player == null || tick < 0 || resolvedEncounters.contains(encounter)
				|| (!BossContributionRules.validAmount(damage)
				&& !BossContributionRules.validAmount(support) && controlTicks <= 0)) return false;
		Encounter state = encounter(encounter);
		Contribution current = state.contributors.get(player);
		if (current == null && !state.makeRoom(tick)) return false;
		if (current != null && tick < current.lastTick) return false;
		if (current == null || !BossContributionRules.recent(current.lastTick, tick)) current = new Contribution();
		current.damage = saturating(current.damage, damage);
		current.support = saturating(current.support, support);
		long totalControl = (long) current.controlTicks + controlTicks;
		current.controlTicks = (int) Math.min(Integer.MAX_VALUE, totalControl);
		current.lastTick = tick;
		state.contributors.putLast(player, current);
		boolean qualified = current.qualifies();
		if (qualified) state.partial.remove(player);
		else state.partial.addLast(player);
		return qualified;
	}

	private Encounter encounter(UUID id) {
		Encounter state = encounters.get(id);
		if (state != null) return state;
		if (encounters.size() >= MAX_ENCOUNTERS) {
			var iterator = encounters.keySet().iterator();
			if (iterator.hasNext()) {
				iterator.next();
				iterator.remove();
			}
		}
		state = new Encounter();
		encounters.put(id, state);
		return state;
	}

	private void rememberResolved(UUID id) {
		if (resolvedEncounters.size() >= MAX_RESOLVED_ENCOUNTERS) {
			var iterator = resolvedEncounters.iterator();
			if (iterator.hasNext()) {
				iterator.next();
				iterator.remove();
			}
		}
		resolvedEncounters.add(id);
	}

	private static double saturating(double current, double addition) {
		if (!BossContributionRules.validAmount(addition)) return current;
		double result = current + addition;
		return Double.isFinite(result) ? result : Double.MAX_VALUE;
	}

	private static final class Encounter {
		private final LinkedHashMap<UUID, Contribution> contributors = new LinkedHashMap<>();
		private final LinkedHashSet<UUID> partial = new LinkedHashSet<>();

		// Both collections are in last-action order. A packed raid never needs a per-hit scan.
		private boolean makeRoom(long tick) {
			if (contributors.size() < MAX_TRACKED_PER_ENCOUNTER) return true;
			var oldest = contributors.firstEntry();
			if (!BossContributionRules.recent(oldest.getValue().lastTick, tick)) {
				contributors.pollFirstEntry();
				partial.remove(oldest.getKey());
			} else if (!partial.isEmpty()) {
				contributors.remove(partial.removeFirst());
			} else return false;
			return true;
		}
	}

	private static final class Contribution {
		private double damage;
		private double support;
		private int controlTicks;
		private long lastTick = -1;

		private double score() {
			return Math.max(damage / BossContributionRules.DAMAGE_THRESHOLD, Math.max(
					support / BossContributionRules.SUPPORT_THRESHOLD,
					(double) controlTicks / BossContributionRules.CONTROL_TICK_THRESHOLD));
		}

		private boolean qualifies() {
			return BossContributionRules.qualifies(damage, support, controlTicks);
		}
	}
}
