package com.powers.item.artifact;

import java.util.List;

/** Player-facing filters in display order. Saved and Recent preserve the player's own ordering. */
public enum ArtifactCatalogueTab {
	ALL,
	INNATE,
	RITES,
	SPELLS,
	CRYSTALS,
	SWORD,
	FAVOURITES,
	RECENT;

	/** Keep the loadout and history tabs even before the first selection. */
	public static List<ArtifactCatalogueTab> forActions(List<ArtifactActionDefinition> actions) {
		return List.of(values()).stream()
				.filter(tab -> tab == ALL || tab == FAVOURITES || tab == RECENT
						|| actions.stream().anyMatch(action -> tab.includes(action, false, false)))
				.toList();
	}

	boolean includes(ArtifactActionDefinition action, boolean saved, boolean recent) {
		return switch (this) {
			case ALL -> true;
			case FAVOURITES -> saved;
			case RECENT -> recent;
			case INNATE -> action.category() == ArtifactActionCategory.ROUTED_POWER;
			case RITES -> action.category() == ArtifactActionCategory.ROUTED_RITE;
			case SPELLS -> action.category() == ArtifactActionCategory.ROUTED_SPELL;
			case CRYSTALS -> action.category() == ArtifactActionCategory.ROUTED_CRYSTAL;
			case SWORD -> action.category() == ArtifactActionCategory.DOMINION;
		};
	}
}
