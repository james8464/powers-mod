package com.powers.realm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.powers.PowersMod;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** World-owned per-site landmark completion, avoiding repeated realm rewrites after restarts. */
public final class RealmLandmarkSavedData extends SavedData {
	record Build(int floor, int next) {
		static final Codec<Build> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("floor").forGetter(Build::floor),
				Codec.intRange(0, 128).fieldOf("next").forGetter(Build::next)
		).apply(instance, Build::new));
	}

	public static final Codec<RealmLandmarkSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.listOf().optionalFieldOf("completed_sites", List.of()).forGetter(data -> data.progress.snapshot()),
			Codec.unboundedMap(Codec.STRING, Build.CODEC).optionalFieldOf("builds", Map.of())
					.forGetter(data -> Map.copyOf(data.builds))
	).apply(instance, RealmLandmarkSavedData::new));
	public static final SavedDataType<RealmLandmarkSavedData> TYPE = new SavedDataType<>(
			PowersMod.id("realm_landmarks"), RealmLandmarkSavedData::new, CODEC,
			DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final RealmLandmarkProgress progress;
	private final Map<String, Build> builds;

	public RealmLandmarkSavedData() {
		this(List.of(), Map.of());
	}

	private RealmLandmarkSavedData(List<String> snapshot, Map<String, Build> partial) {
		builds = new HashMap<>(partial);
		progress = new RealmLandmarkProgress(snapshot);
	}

	boolean isComplete(String dimension, String site) {
		return progress.isComplete(dimension, site);
	}

	public List<String> missing(String dimension, List<String> sites) {
		return progress.missing(dimension, sites);
	}

	/** Counts unplaced template pieces in older saves without loading chunks or resuming edits. */
	public int unfinishedLegacyPieces() {
		int remaining = 0;
		for (var entry : builds.entrySet()) {
			String key = entry.getKey();
			String site = key.substring(key.lastIndexOf('/') + 1);
			remaining += Math.max(0, RealmLandmarkTemplates.pieces(site).size() - entry.getValue().next());
		}
		return remaining;
	}

	Build resume(String dimension, String site) {
		return builds.get(dimension + "/" + site);
	}

	void checkpoint(String dimension, String site, int floor, int next) {
		builds.put(dimension + "/" + site, new Build(floor, next));
		setDirty();
	}

	public void complete(String dimension, String site) {
		builds.remove(dimension + "/" + site);
		if (progress.complete(dimension, site)) setDirty();
	}

	public int completedCount() {
		return progress.completedCount();
	}
}
