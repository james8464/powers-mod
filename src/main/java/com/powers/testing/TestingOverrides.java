package com.powers.testing;

import com.powers.progression.RankGraph;
import com.powers.progression.RankProgress;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Session-only, operator-controlled limits used for manual power verification. */
public final class TestingOverrides {
	private static final Map<UUID, State> STATES = new HashMap<>();

	// Never attach a test maze to a player save. Keep the two paths independent.
	private static final Map<UUID, Map<Boolean, RankProgress>> MAZES = new HashMap<>();

	public static RankProgress maze(UUID id, boolean dark, RankGraph graph) {
		if (!unrestricted(id)) throw new IllegalStateException("Testing is off");
		return MAZES.computeIfAbsent(id, key -> new HashMap<>()).computeIfAbsent(dark, key ->
				RankProgress.migrateLegacy(graph, 10));
	}

	public static boolean focus(UUID id, boolean dark, RankGraph graph, String node) {
		if (!unrestricted(id) || graph.node(node) == null) return false;
		var progress = maze(id, dark, graph);
		var completed = new java.util.LinkedHashSet<>(progress.completed());
		// A tester can awaken any branch without earning advancements or spending real progression.
		completeBranch(graph, completed, node);
		MAZES.get(id).put(dark, new RankProgress(completed, node));
		return true;
	}

	private static void completeBranch(RankGraph graph, java.util.Set<String> path, String node) {
		if (path.add(node)) graph.node(node).parents().forEach(parent -> completeBranch(graph, path, parent));
	}

	public static void resetMaze(UUID id, boolean dark) {
		var paths = MAZES.get(id);
		if (paths != null) paths.remove(dark);
	}

	public record State(boolean energyDisabled, boolean cooldownsDisabled, boolean unrestricted) {
		public static final State DEFAULT = new State(false, false, false);
	}

	private TestingOverrides() {
	}

	public static State state(UUID playerId) {
		return STATES.getOrDefault(playerId, State.DEFAULT);
	}

	public static boolean energyDisabled(UUID playerId) {
		return state(playerId).energyDisabled();
	}

	public static boolean cooldownsDisabled(UUID playerId) {
		return state(playerId).cooldownsDisabled();
	}

	public static boolean unrestricted(UUID playerId) {
		return state(playerId).unrestricted();
	}

	/** Only the permission-checked master command enables access beyond cost overrides. */
	public static void setUnrestricted(UUID playerId, boolean enabled) {
		setState(playerId, enabled ? new State(true, true, true) : State.DEFAULT);
	}

	public static void setAll(UUID playerId, boolean disabled) {
		setState(playerId, new State(disabled, disabled, false));
	}

	public static void setEnergyDisabled(UUID playerId, boolean disabled) {
		State current = state(playerId);
		setState(playerId, new State(disabled, current.cooldownsDisabled(), current.unrestricted()));
	}

	public static void setCooldownsDisabled(UUID playerId, boolean disabled) {
		State current = state(playerId);
		setState(playerId, new State(current.energyDisabled(), disabled, current.unrestricted()));
	}

	public static void clear(UUID playerId) {
		STATES.remove(playerId);
		MAZES.remove(playerId);
	}

	public static void clearAll() {
		STATES.clear();
		MAZES.clear();
	}

	/** Returns the post-payment pool without mutating persisted player data. */
	public static int energyAfterCost(int current, int cost, boolean disabled) {
		return disabled ? current : Math.max(0, current - Math.max(0, cost));
	}

	/** Converts a saved recovery into the effective recovery seen by gameplay. */
	public static int cooldownRemaining(int remaining, boolean disabled) {
		return disabled ? 0 : Math.max(0, remaining);
	}

	private static void setState(UUID playerId, State state) {
		if (!state.unrestricted()) MAZES.remove(playerId);
		if (State.DEFAULT.equals(state)) STATES.remove(playerId);
		else STATES.put(playerId, state);
	}
}
