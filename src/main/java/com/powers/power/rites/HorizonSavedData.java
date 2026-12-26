package com.powers.power.rites;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.powers.PowersMod;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/** An overworld ledger enforces one cast per owner across every dimension.
 * Entries contain no player, level or chunk references. */
public final class HorizonSavedData extends SavedData {
	static final int LIMIT = 32;

	public record Well(UUID id, UUID caster, ResourceKey<Level> dimension, Vec3 center, boolean dark,
			int rank, int units, int disruption) {
		static final Codec<Well> CODEC = RecordCodecBuilder.<Well>create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Well::id),
				UUIDUtil.CODEC.fieldOf("caster").forGetter(Well::caster),
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Well::dimension),
				Vec3.CODEC.fieldOf("center").forGetter(Well::center),
				Codec.BOOL.fieldOf("dark").forGetter(Well::dark),
				Codec.intRange(0, 10).fieldOf("rank").forGetter(Well::rank),
				Codec.intRange(0, OrbitMotion.MAX_AGE * 20).fieldOf("units").forGetter(Well::units),
				Codec.INT.fieldOf("disruption").forGetter(Well::disruption)
		).apply(instance, Well::new)).validate(well ->
				well.center.lengthSqr() < 2E15 && well.disruption >= 0 && well.remaining() > 0
						? DataResult.success(well) : DataResult.error(() -> "Invalid Event Horizon"));

		public int age() { return units / 20; }
		public int remaining() { return OrbitMotion.disruptionRequired(age()) - disruption; }
	}

	static final Codec<HorizonSavedData> CODEC = Well.CODEC.listOf(0, LIMIT)
			.fieldOf("horizons").xmap(HorizonSavedData::new, HorizonSavedData::wells).codec();
	static final SavedDataType<HorizonSavedData> TYPE = new SavedDataType<>(
			PowersMod.id("event_horizons"), HorizonSavedData::new, CODEC,
			DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final java.util.Map<UUID, Well> entries = new java.util.LinkedHashMap<>();
	private List<Well> snapshot = List.of();

	HorizonSavedData() {}

	HorizonSavedData(List<Well> wells) {
		var ids = new HashSet<UUID>();
		for (var well : wells) {
			if (entries.size() == LIMIT) break;
			if (!entries.containsKey(well.caster()) && ids.add(well.id())) entries.put(well.caster(), well);
		}
		snapshot = List.copyOf(entries.values());
	}

	public static HorizonSavedData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Well> wells() {
		if (snapshot == null) snapshot = List.copyOf(entries.values());
		return snapshot;
	}

	Well ownedBy(UUID owner) { return entries.get(owner); }

	void put(Well well) {
		var previous = entries.get(well.caster());
		if (previous != null && !previous.id().equals(well.id()) || previous == null && entries.size() >= LIMIT)
			throw new IllegalStateException("Horizon ownership conflict");
		if (well.equals(previous)) return;
		entries.put(well.caster(), well);
		snapshot = null;
		setDirty();
	}

	boolean remove(Well well) {
		if (!entries.remove(well.caster(), well)) return false;
		snapshot = null;
		setDirty();
		return true;
	}
}
