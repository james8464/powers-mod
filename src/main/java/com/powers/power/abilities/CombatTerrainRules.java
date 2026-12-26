package com.powers.power.abilities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/** Pure rank-to-work budgets for persistent offensive terrain scars. */
public final class CombatTerrainRules {
	/** Precomputed center-out columns keep small server budgets centered on the impact. */
	record Column(int x, int z, int depth) {
		int distanceSquared() {
			return x * x + z * z;
		}
	}

	private static final List<List<Column>> BOWLS = IntStream.rangeClosed(0, 10)
			.mapToObj(CombatTerrainRules::bowl).toList();

	static List<Column> craterColumns(int rank) {
		return BOWLS.get(clampRank(rank));
	}

	private static List<Column> bowl(int rank) {
		double radius = craterRadius(rank);
		int bound = (int) radius;
		var columns = new ArrayList<Column>();
		for (int x = -bound; x <= bound; x++) {
			for (int z = -bound; z <= bound; z++) {
				int distance = x * x + z * z;
				if (distance > radius * radius) continue;
				int depth = 1;
				if (rank >= 3 && distance <= radius * radius * .12) depth++;
				if (rank >= 7 && distance <= radius * radius * .028) depth++;
				columns.add(new Column(x, z, depth));
			}
		}
		columns.sort(Comparator.comparingInt(Column::distanceSquared));
		return List.copyOf(columns);
	}

	private CombatTerrainRules() {
	}

	public static int craterBudget(int rank) {
		return 16 + clampRank(rank) * 8;
	}

	/** Quick shots chip a face. Each paid charge restores more of the full crater. */
	static int fireballBudget(int rank, int charge) {
		int extra = Math.clamp(charge, 1, 4) - 1;
		int chip = 5 + clampRank(rank);
		return chip + (craterBudget(rank) - chip) * extra / 3;
	}

	public static int thunderclapBudget(int rank) {
		return 8 + clampRank(rank) * 4;
	}

	public static int rayBudget(int rank) {
		return 1 + (clampRank(rank) * 7 + 9) / 10;
	}

	public static double craterRadius(int rank) {
		return 1.5 + clampRank(rank) * 0.45;
	}

	public static float maximumHardness(int rank) {
		return 2.5F + clampRank(rank) * 0.75F;
	}

	/** Applies a server minimum without allowing either source to escape the authored ladder. */
	public static int effectiveTier(int authoredTier, int configuredMinimum) {
		return Math.max(clampRank(authoredTier), clampRank(configuredMinimum));
	}

	/** Enforces the administrator's hard per-cast mutation ceiling. */
	public static int cappedBudget(int requested, int configuredMaximum) {
		return Math.min(Math.max(0, requested), Math.max(1, configuredMaximum));
	}

	private static int clampRank(int rank) {
		return Math.clamp(rank, 0, 10);
	}
}
