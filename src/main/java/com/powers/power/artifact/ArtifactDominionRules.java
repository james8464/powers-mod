package com.powers.power.artifact;

import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;

/** Pure caps and scaling shared by the opposed artifacts' stateful rites. */
public final class ArtifactDominionRules {
	public static final int MAX_FIELDS = 4;
	public static final int MAX_NORMAL_GUARDIANS = 4;
	public static final int MAX_ELITE_GUARDIANS = 2;
	public static final int MAX_LOADED_GUARDIANS = 64;

	/** The carrier grants permission. The original rite determines what it does. */
	record Binding(ArtifactAlignment source, ArtifactAlignment effect) {
		static Binding direct(ArtifactAlignment alignment) {
			return new Binding(alignment, alignment);
		}

		static Binding of(ArtifactActionDefinition action) {
			return new Binding(action.alignment(),
					action.key().startsWith("dominion/") ? ArtifactAlignment.LIGHT : action.alignment());
		}
	}

	private ArtifactDominionRules() {
	}

	public static boolean mayStartField(int activeFields, boolean replacingOwnerField) {
		return replacingOwnerField || activeFields < MAX_FIELDS;
	}

	public static int guardiansToSpawn(int requested, int existingOwned, boolean elite) {
		int cap = elite ? MAX_ELITE_GUARDIANS : MAX_NORMAL_GUARDIANS;
		return Math.max(0, Math.min(Math.max(0, requested), cap - Math.max(0, existingOwned)));
	}

	/** Rejects a loaded summon before it can exceed global or per-owner AI budgets. */
	public static boolean guardianCanLoad(int loadedGuardians, int loadedForOwner, boolean elite) {
		int ownerCap = elite ? MAX_ELITE_GUARDIANS : MAX_NORMAL_GUARDIANS;
		return loadedGuardians < MAX_LOADED_GUARDIANS && loadedForOwner < ownerCap;
	}

	/** Throttles both successful and refused protection summons to a fixed cadence. */
	public static boolean guardianAttemptReady(long currentTick, long previousTick, int interval) {
		return currentTick >= previousTick
				&& currentTick - previousTick >= Math.max(1, interval);
	}

	public static float restoredHealth(ArtifactAlignment alignment, float maximumHealth) {
		float fraction = alignment == ArtifactAlignment.DARKNESS ? 0.35F : 0.45F;
		return Math.max(1.0F, Math.max(0.0F, maximumHealth) * fraction);
	}

	/** Absolute deadlines are exclusive: the ward is gone on its deadline tick. */
	public static boolean wardActive(long currentTick, long expiresAt) {
		return currentTick >= 0L && currentTick < expiresAt;
	}
}
