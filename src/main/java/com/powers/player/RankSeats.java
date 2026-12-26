package com.powers.player;

import com.mojang.serialization.Codec;
import com.powers.PowersMod;
import com.powers.testing.TestingOverrides;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Both crowns belong to the save, including while the holders are offline. */
public final class RankSeats extends SavedData {
	public static final Codec<RankSeats> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING)
			.optionalFieldOf("holders", Map.of()).xmap(RankSeats::new, seats -> Map.copyOf(seats.holders)).codec();
	private static final SavedDataType<RankSeats> TYPE = new SavedDataType<>(PowersMod.id("rank_seats"),
			RankSeats::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
	private final Map<String, String> holders;

	RankSeats() { this(Map.of()); }
	private RankSeats(Map<String, String> saved) { holders = new HashMap<>(saved); }

	static int level(ServerPlayer player, boolean dark, int earned) {
		if (earned < 10) return earned;
		if (TestingOverrides.unrestricted(player.getUUID())) return 9;
		return player.level().getServer().overworld().getDataStorage().computeIfAbsent(TYPE)
				.claim(player.getUUID(), dark) ? 10 : 9;
	}

	boolean claim(UUID id, boolean dark) {
		String key = dark ? "nightfall" : "origin";
		String previous = holders.putIfAbsent(key, id.toString());
		if (previous == null) setDirty();
		return previous == null || previous.equals(id.toString());
	}
}
