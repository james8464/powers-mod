package com.powers.progression;

import com.powers.player.DarknessQuestRules;
import com.powers.player.QuestRoute;
import com.powers.player.SkillQuestRules;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Human-readable descriptions of the mechanics that maze branches actually unlock. */
public final class RankPresentation {
	private static final float MINIMUM_READABLE_SCALE = 0.55F;

	private RankPresentation() {
	}

	/** Returns truthful compact UI copy without exposing retired percentage perks. */
	public static String summary(RankNode node) {
		if (node.canonical()) {
			return "Innate tier " + node.depth()
					+ " · strength, range, duration, damage and capacity";
		}
		return switch (node.branch()) {
			case "might" -> "Empowered Impact · boss-scale offensive transformation";
			case "motion" -> "Second Step · kinetic movement transformation";
			case "insight" -> "True Sight · reveals concealed magical traces";
			case "wardcraft" -> "Reflective Ward · forcefield reflection transformation";
			case "communion" -> "Soul Echo · stronger soul transfer and echoes";
			case "veil" -> "Afterimage · quieter residue and hostile forgetting";
			case "dominion" -> "Ancient Mastery · capstone power transformation";
			case "abyss" -> "Dark Resurgence · Darkness amplification at low energy";
			default -> "Connected title · unlocks a new route through the Labyrinth";
		};
	}

	/** Explain the next unearned tier and missing connections on demand. */
	public static String requirements(RankNode node, RankGraph graph, java.util.Set<String> completed,
			int earned, boolean darkness) {
		String parents = node.parents().stream().filter(id -> !completed.contains(id))
				.map(graph::node).map(RankNode::title).collect(Collectors.joining(", "));
		String hint = parents.isEmpty() ? "" : "\nAwaken " + parents + " first.";
		if (node.depth() <= earned) return hint;
		int next = earned + 1;
		String routes = darkness ? describe(DarknessQuestRules.routes(next), deed -> switch (deed) {
			case PASSIVE -> "passive mobs";
			case VILLAGER -> "villagers";
			case BABY_VILLAGER -> "baby villagers";
			case WOLF -> "wolves";
			case IRON_GOLEM -> "iron golems";
		}) : describe(SkillQuestRules.routes(next), deed -> switch (deed) {
			case POWER_USE -> "casts";
			case POWER_KILL -> "power kills";
			case LIGHT_MEMORY -> "Light memories";
			case BOSS_KILL -> "boss kills";
		});
		return hint + "\nNext rank (" + next + ") · " + (darkness ? "Defeat" : "Reach")
				+ " in total\n" + routes;
	}

	private static <T extends Enum<T>> String describe(List<QuestRoute<T>> routes,
			java.util.function.Function<T, String> name) {
		return routes.stream().map(route -> route.thresholds().entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> entry.getValue() + " " + quantity(name.apply(entry.getKey()), entry.getValue()))
				.collect(Collectors.joining(", "))).collect(Collectors.joining("\nor "));
	}

	private static String quantity(String plural, int count) {
		if (count != 1) return plural;
		return plural.endsWith("ies") ? plural.substring(0, plural.length() - 3) + "y"
				: plural.substring(0, plural.length() - 1);
	}

	/** Fits one label inside its lane while retaining a legible lower bound. */
	public static float readableScale(int availableWidth, int measuredWidth) {
		if (availableWidth <= 0 || measuredWidth <= 0) return 1.0F;
		return Math.clamp(availableWidth / (float) measuredWidth,
				MINIMUM_READABLE_SCALE, 1.0F);
	}
}
