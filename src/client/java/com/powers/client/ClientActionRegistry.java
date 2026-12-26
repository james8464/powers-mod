package com.powers.client;

import com.powers.item.artifact.ArtifactAlignment;

import java.util.EnumMap;

/** Server-authored catalogue revision and independent scroll positions for both artifacts. */
public final class ClientActionRegistry {
	private static long revision;
	private static final EnumMap<ArtifactAlignment, String> SELECTIONS = new EnumMap<>(ArtifactAlignment.class);
	private ClientActionRegistry() { }
	public static long revision() { return revision; }
	public static boolean accept(long current) {
		if (current < revision) return false;
		revision = Math.max(0L, current);
		return true;
	}
	public static boolean acceptArtifact(long current, String alignment, String actionKey) {
		ArtifactAlignment parsed;
		try {
			parsed = ArtifactAlignment.fromSerialized(alignment);
		} catch (IllegalArgumentException ignored) {
			return false;
		}
		if (!accept(current)) return false;
		SELECTIONS.put(parsed, actionKey == null ? "" : actionKey);
		return true;
	}
	public static String artifactActionKey(ArtifactAlignment alignment) {
		return SELECTIONS.getOrDefault(alignment, "");
	}
	public static void reset() { revision = 0L; SELECTIONS.clear(); }
}
