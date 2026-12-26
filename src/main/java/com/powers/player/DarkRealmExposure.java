package com.powers.player;

import com.powers.PowersMod;
import com.powers.audio.RealmSoundscape;
import com.powers.time.TemporalClocks;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import static com.powers.player.PlayerPowerAttachments.DARK_EXPOSURE;
import static com.powers.player.PlayerPowerAttachments.DARK_EXPOSURE_TICK;

/** Three lived days in the Dark Realm. Time changes, sleeping and offline hours add nothing. */
public final class DarkRealmExposure {
	private static final Identifier REALM = PowersMod.id("dark_realm");
	static final int DAY = 24_000;
	static final int THRESHOLD = 3 * DAY;

	private DarkRealmExposure() {}

	/** Reset on live departures, even if the player logs out before the next tick. */
	public static void initialize() {
		ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, from, to) -> {
			if (from.dimension().identifier().equals(REALM) && from != to && player.hasAttached(DARK_EXPOSURE_TICK)
					&& from.getServer().isRunning() && player.connection.isAcceptingMessages()) reset(player);
		});
	}

	/** Count once per active server tick. Only the duration survives a forced recall on logout. */
	public static void tick(ServerPlayer player) {
		if (!player.level().dimension().identifier().equals(REALM) || SkillSystem.hasDarknessTag(player)) return;
		Integer last = player.getAttached(DARK_EXPOSURE_TICK);
		var server = player.level().getServer();
		if (!player.isAlive() || player.isRemoved() || player.isSpectator()
				|| !TemporalClocks.worldAdvances(server)) return;
		int tick = server.getTickCount();
		if (last != null && last == tick) return;
		player.setAttached(DARK_EXPOSURE_TICK, tick);
		int elapsed = Math.clamp(player.getAttachedOrElse(DARK_EXPOSURE, 0), 0, THRESHOLD - 1) + 1;
		if (elapsed == THRESHOLD) {
			DarknessConversion.infect(player);
			return;
		}
		player.setAttached(DARK_EXPOSURE, elapsed);
		String warning = switch (elapsed) {
			case 1 -> "realm.powers.dark_stay";
			case DAY -> "realm.powers.dark_day_one";
			case 2 * DAY -> "realm.powers.dark_day_two";
			case THRESHOLD - 1_200 -> "realm.powers.dark_last";
			default -> null;
		};
		if (warning != null) {
			player.sendSystemMessage(Component.translatable(warning));
			RealmSoundscape.exposurePulse(player, (float) elapsed / THRESHOLD);
		}
	}

	/** A completed conversion or cure starts a fresh exposure window. */
	public static void reset(ServerPlayer player) {
		player.removeAttached(DARK_EXPOSURE);
		player.removeAttached(DARK_EXPOSURE_TICK);
	}
}
