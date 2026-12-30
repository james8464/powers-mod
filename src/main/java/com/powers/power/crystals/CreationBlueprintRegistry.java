package com.powers.power.crystals;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** Validates an entire datapack snapshot before atomically publishing it. */
public final class CreationBlueprintRegistry {
	public static final int MAX_CHOICES = 64;
	private static final int MAX_ID_LENGTH = 128;
	private static final String DEFAULT = "powers:orange_chamber";
	public record Document(String id, JsonObject json) { }
	private volatile List<CreationBlueprintDefinition> definitions = List.of();

	public boolean reload(List<Document> documents) {
		try {
			LinkedHashMap<String, CreationBlueprintDefinition> parsed = new LinkedHashMap<>();
			documents.stream().sorted(java.util.Comparator.comparing(Document::id)).forEach(document -> {
				var definition = CreationBlueprintParser.parse(document.id(), document.json());
				if (parsed.putIfAbsent(definition.id(), definition) != null) {
					throw new IllegalArgumentException("Duplicate blueprint " + definition.id());
				}
			});
			// Keep casts and packets on one list. Reserve the last slot for the
			// default workshop if an earlier namespace would push it off the wheel.
			var choices = new ArrayList<CreationBlueprintDefinition>(MAX_CHOICES);
			for (var plan : parsed.values()) {
				if (plan.id().length() > MAX_ID_LENGTH) continue;
				if (choices.size() == MAX_CHOICES) {
					if (plan.id().equals(DEFAULT)) choices.set(MAX_CHOICES - 1, plan);
					continue;
				}
				choices.add(plan);
			}
			if (choices.isEmpty()) return false;
			definitions = List.copyOf(choices);
			return true;
		} catch (RuntimeException rejected) {
			return false;
		}
	}

	public List<CreationBlueprintDefinition> definitions() {
		return definitions;
	}

	public List<String> ids() {
		return definitions.stream().map(CreationBlueprintDefinition::id).toList();
	}

	public static String selectedId(String saved, List<String> available) {
		if (available.contains(saved)) return saved;
		if (available.contains(DEFAULT)) return DEFAULT;
		return available.isEmpty() ? "" : available.getFirst();
	}

	public CreationBlueprintDefinition findOrFirst(String id) {
		var current = definitions;
		return current.stream().filter(definition -> definition.id().equals(id)).findFirst()
				.orElseGet(() -> current.isEmpty() ? null : current.getFirst());
	}
}
