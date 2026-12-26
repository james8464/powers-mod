package com.powers.force;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.BiPredicate;

/** Pure allegiance and hard workload caps for living-force incursions. */
public final class FactionInvasionRules {
	public static final int GLOBAL_INVADER_CAP = 64;
	public static final int NEARBY_INVADER_CAP = 3;
	public static final int INVADER_LIFETIME_TICKS = 2_400;
	public static final int PLAYER_ANCHOR_CAP = 64;
	private static final List<Offset> SCAR_OFFSETS = List.of(
			new Offset(0, 0), new Offset(1, 0), new Offset(-1, 0),
			new Offset(0, 1), new Offset(0, -1));

	private FactionInvasionRules() {
	}

	public static boolean shouldInvade(LivingForceKind kind, boolean darknessTagged) {
		return kind == LivingForceKind.DARKNESS ? !darknessTagged : darknessTagged;
	}

	public static List<Offset> scarOffsets() {
		return SCAR_OFFSETS;
	}

	/** A saturated query cannot prove the area has space for another invader. */
	static boolean hasPatrolRoom(int inspected, int invaders) {
		return inspected < GLOBAL_INVADER_CAP && invaders < NEARBY_INVADER_CAP;
	}

	/** Remove before spawning because a scar can enqueue its own player again. */
	static <K, V> void drainPending(LinkedHashMap<K, V> pending, BiPredicate<K, V> visit) {
		int limit = Math.min(PLAYER_ANCHOR_CAP, pending.size());
		for (int index = 0; index < limit; index++) {
			var entry = pending.pollFirstEntry();
			if (entry == null || !visit.test(entry.getKey(), entry.getValue())) break;
		}
	}

	public static int initialPlayerAnchor() {
		return 0;
	}

	public static AnchorWindow playerAnchorWindow(int playerCount, int nextAnchor) {
		if (playerCount <= 0) return new AnchorWindow(List.of(), 0, 0);
		int start = Math.floorMod(nextAnchor, playerCount);
		int size = Math.min(PLAYER_ANCHOR_CAP, playerCount);
		List<Integer> indexes = new ArrayList<>(size);
		for (int offset = 0; offset < size; offset++) {
			indexes.add((start + offset) % playerCount);
		}
		return new AnchorWindow(List.copyOf(indexes), start, playerCount);
	}

	public record AnchorWindow(List<Integer> indexes, int start, int playerCount) {
		public int nextAnchorAfterVisited(int visited) {
			if (playerCount == 0) return 0;
			int bounded = Math.clamp(visited, 0, indexes.size());
			return (start + bounded) % playerCount;
		}
	}

	public record Offset(int x, int z) {
	}
}
