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

	// Resume loaded libraries in memory only. After a restart, inspect the actual blocks again.
	private final Map<String, Integer> libraryOffsets = new HashMap<>();
	private final RealmLandmarkProgress progress;
	private final Map<String, Build> builds;

	public RealmLandmarkSavedData() {
		this(List.of(), Map.of());
	}

	private RealmLandmarkSavedData(List<String> snapshot, Map<String, Build> partial) {
		builds = new HashMap<>(partial);
		progress = new RealmLandmarkProgress(snapshot);
	}

	int libraryOffset(String site) {
		return libraryOffsets.getOrDefault(site, 0);
	}

	void libraryOffset(String site, int next) {
		libraryOffsets.put(site, next);
	}

	boolean isComplete(String dimension, String site) {
		return progress.isComplete(dimension, site);
	}

	public List<String> missing(String dimension, List<String> sites) {
		return progress.missing(dimension, sites);
	}

	Build resume(String dimension, String site) {
		return builds.get(dimension + "/" + site);
	}

	void checkpoint(String dimension, String site, int floor, int next) {
		builds.put(dimension + "/" + site, new Build(floor, next));
		setDirty();
	}

	public void complete(String dimension, String site) {
		libraryOffsets.remove(site);
		builds.remove(dimension + "/" + site);
		if (progress.complete(dimension, site)) setDirty();
	}

	public int completedCount() {
		return progress.completedCount();
	}
}
