package com.powers.client.screen;

import com.powers.cooldown.CooldownPresentation;
import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactActionCategory;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactActionSnapshot;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.power.abilities.SizeMorphRules;
import com.powers.power.rites.Rite;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** Immutable server-authored live data shared by the quick wheel and full catalogue. */
public record ArtifactMenuState(
		long revision,
		ArtifactAlignment alignment,
		String selectedKey,
		int rank,
		int sizeMorphOption,
		int energy,
		List<String> favourites,
		List<String> recents,
		List<ArtifactActionDefinition> actions,
		List<ArtifactActionSnapshot> snapshots) {
	public ArtifactMenuState {
		rank = Math.clamp(rank, 0, 10);
		energy = Math.max(0, energy);
		favourites = List.copyOf(favourites);
		recents = List.copyOf(recents);
		actions = List.copyOf(actions);
		snapshots = List.copyOf(snapshots);
		sizeMorphOption = SizeMorphRules.isValidOption(sizeMorphOption)
				? sizeMorphOption : SizeMorphRules.normalOption();
	}

	public static ArtifactMenuState fromPacket(long revision, String alignment, String selectedKey, int rank,
			int sizeMorphOption, int energy, List<String> favourites,
			List<String> recents,
			List<ArtifactActionSnapshot> snapshots) {
		ArtifactAlignment parsed = ArtifactAlignment.fromSerialized(alignment);
		return new ArtifactMenuState(revision, parsed, selectedKey, rank, sizeMorphOption,
				energy, favourites, recents, ArtifactActionCatalogue.forAlignment(parsed), snapshots);
	}

	public ArtifactMenuState withFavourites(List<String> updated) {
		return new ArtifactMenuState(revision, alignment, selectedKey, rank, sizeMorphOption,
				energy, updated, recents, actions, snapshots);
	}

	public ArtifactActionDefinition action(String key) {
		if (key == null) return null;
		for (var action : actions) if (action.key().equals(key)) return action;
		return null;
	}

	/** Keep a single cooldown timeline when switching between the wheel and the catalogue. */
	ArtifactMenuState advanced(int elapsedTicks) {
		if (elapsedTicks <= 0 || snapshots.stream().noneMatch(value -> value.cooldownTicks() > 0)) return this;
		var advanced = snapshots.stream().map(value -> value.cooldownTicks() == 0 ? value
				: new ArtifactActionSnapshot(value.key(), value.category(), value.cost(), value.energySaved(),
						ArtifactWheelRules.remainingCooldown(value.cooldownTicks(), elapsedTicks),
						value.cooldownMaximumTicks(), value.active(), value.locked(), value.variant())).toList();
		return new ArtifactMenuState(revision, alignment, selectedKey, rank, sizeMorphOption,
				energy, favourites, recents, actions, advanced);
	}

	ArtifactActionSnapshot status(ArtifactActionDefinition action) {
		var snapshot = snapshot(action);
		return snapshot != null ? snapshot : new ArtifactActionSnapshot(action.key(), action.category(),
				action.energyCost(), 0, 0, action.baseCooldownTicks(), false, rank < action.requiredRank(), -1);
	}

	public int cost(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? action.energyCost() : snapshot.cost();
	}

	public int cooldown(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? 0 : snapshot.cooldownTicks();
	}

	public int energySaved(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? 0 : snapshot.energySaved();
	}

	public int cooldownMaximum(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? action.baseCooldownTicks() : snapshot.cooldownMaximumTicks();
	}

	public boolean active(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot != null && snapshot.active();
	}

	public boolean locked(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? rank < action.requiredRank() : snapshot.locked();
	}

	public int variant(ArtifactActionDefinition action) {
		ArtifactActionSnapshot snapshot = snapshot(action);
		return snapshot == null ? -1 : snapshot.variant();
	}

	public int optionFor(ArtifactActionDefinition action) {
		return switch (action.abilityId()) {
			case "size_shift" -> action.key().equals("crystal/size_shift") ? -1 : sizeMorphOption;
			case "gravity_displacement" -> com.powers.item.artifact.ArtifactMenuRules
					.normalizeGravityOption(variant(action));
			default -> -1;
		};
	}

	static Rite rite(ArtifactActionDefinition action) {
		if (action.category() != ArtifactActionCategory.ROUTED_RITE) return null;
		for (Rite rite : Rite.DIAL) if (action.abilityId().equals(rite.key)) return rite;
		return null;
	}

	static Component plainName(ArtifactActionDefinition action) {
		var rite = rite(action);
		if (rite != null) return Component.literal(rite.title);
		String key = switch (action.category()) {
			case ROUTED_POWER -> "power.powers.";
			case ROUTED_SPELL -> "spell.powers.";
			default -> "ability.powers.";
		};
		return Component.translatableWithFallback(key + action.abilityId(), humanize(action.abilityId()));
	}

	private static Component description(ArtifactActionDefinition action) {
		var rite = rite(action);
		if (rite != null) return switch (rite) {
			case QUICKENING -> Component.translatable("screen.powers.artifact.rite.quickening");
			case GAZE -> Component.translatable("screen.powers.artifact.rite.gaze");
			case GRIP -> Component.translatable("screen.powers.artifact.rite.grip");
			default -> Component.literal(rite.hint);
		};
		String key = switch (action.category()) {
			case ROUTED_POWER -> "power.powers." + action.abilityId() + ".description";
			case ROUTED_SPELL -> "spell.powers.index.purpose." + action.abilityId();
			default -> "ability.powers." + action.abilityId() + ".description";
		};
		return Component.translatableWithFallback(key, humanize(action.abilityId()));
	}

	public Component actionName(ArtifactActionDefinition action) {
		return plainName(action).copy().withStyle(locked(action) ? ChatFormatting.DARK_GRAY
						: action.category() == ArtifactActionCategory.DOMINION
								? alignment == ArtifactAlignment.DARKNESS
										? ChatFormatting.WHITE : ChatFormatting.GOLD
								: ChatFormatting.GRAY);
	}

	Component rowLabel(ArtifactActionDefinition action, ArtifactActionSnapshot status, int remaining) {
		String stateText = status.locked()
				? Component.translatable("screen.powers.artifact.row.locked", action.requiredRank()).getString()
				: status.active() ? Component.translatable("screen.powers.artifact.row.active").getString()
				: remaining > 0 ? Component.translatable("screen.powers.artifact.row.cooldown",
						CooldownPresentation.wholeSeconds(remaining)).getString()
				: Component.translatable("screen.powers.artifact.row.ready").getString();
		return Component.empty().append("    ").append(actionName(action)).append("  ")
				.append(Component.translatable("screen.powers.artifact.row.cost", status.cost()))
				.append("  ").append(stateText);
	}

	public Component tooltip(ArtifactActionDefinition action) {
		return tooltip(action, cooldown(action));
	}

	Component tooltip(ArtifactActionDefinition action, int remaining) {
		Component live = Component.translatable("screen.powers.artifact.tooltip.live",
				cost(action), energy, action.requiredRank(), CooldownPresentation.tenths(remaining),
				CooldownPresentation.tenths(cooldownMaximum(action)));
		if (energySaved(action) > 0) live = live.copy().append("\n").append(
				Component.translatable("screen.powers.artifact.tooltip.malignember",
						energySaved(action)));
		return Component.empty().append(sourceName(action.category())).append("\n")
				.append(description(action)).append("\n")
				.append(live);
	}

	public static Component sourceName(ArtifactActionCategory source) {
		return Component.translatable("screen.powers.artifact.source."
				+ source.name().toLowerCase(Locale.ROOT));
	}

	private static String humanize(String value) {
		String[] words = value.split("_");
		StringBuilder result = new StringBuilder();
		for (String word : words) {
			if (!result.isEmpty()) result.append(' ');
			result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return result.toString();
	}

	private ArtifactActionSnapshot snapshot(ArtifactActionDefinition action) {
		for (var value : snapshots) if (value.key().equals(action.key())) return value;
		return null;
	}
}
