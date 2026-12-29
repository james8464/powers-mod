package com.powers.power.crystals;

import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** Return a tethered mind to its body, or find solid ground for a visitor brought in without one. */
public final class RealmReturn {
	private RealmReturn() { }

	public static boolean returnHome(ServerPlayer player) {
		if (player == null || !player.isAlive() || player.isRemoved()) return false;
		if (BodyProxyManager.hasSession(player, BodyProxyKind.REALM)) {
			boolean accepted = BodyProxyManager.returnToBody(player);
			// A queued return can still fail. Keep the gate latched until travel actually completes.
			// For deferred returns the normal gate poll observes the change of world.
			if (accepted && !BodyProxyManager.hasSession(player, BodyProxyKind.REALM)) {
				RealmWaystep.clear(player.getUUID());
			}
			return accepted;
		}
		if (player.level().dimension().equals(Level.OVERWORLD)) return true;
		if (!unbound(player)) return false;
		var source = player.level().dimension();
		var server = player.level().getServer();
		ServerLevel home = server.overworld();
		BlockPos spawn = server.getRespawnData().pos();
		int id = player.getId();
		if (LoadedChunks.contains(home, spawn)) return land(player, home, spawn);
		return TravelChunkLoader.request(player.getUUID(), home, spawn, "realm_return", (current, owner) -> {
			ServerPlayer traveller = current.getPlayerList().getPlayer(owner);
			if (traveller != null && traveller.getId() == id && traveller.level().dimension().equals(source)
					&& traveller.isAlive() && unbound(traveller)) land(traveller, current.overworld(), spawn);
		}, (current, owner) -> {
			ServerPlayer traveller = current.getPlayerList().getPlayer(owner);
			if (traveller != null) PowerMessages.overlay(traveller,
					net.minecraft.network.chat.Component.translatable("ability.powers.realm_load_timeout"));
		});
	}

	private static boolean unbound(ServerPlayer player) {
		return PlayerPowers.get(player).mindBody() == null
				&& MindSessionManager.activeFor(player.getUUID()).isEmpty();
	}

	private static boolean land(ServerPlayer player, ServerLevel home, BlockPos spawn) {
		for (var offset : MindscapeArrivalRules.horizontalOffsets()) {
			var column = spawn.offset(offset.x(), 0, offset.z());
			if (!LoadedChunks.contains(home, column)) continue;
			int y = home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
			Vec3 feet = new Vec3(column.getX() + 0.5, y, column.getZ() + 0.5);
			if (!SafeDestinationResolver.validate(player, home, feet, TravelKind.REALM_EXIT).allowed()) continue;
			if (player.teleport(new TeleportTransition(home, feet, Vec3.ZERO,
					player.getYRot(), player.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND)) == null) break;
			RealmWaystep.clear(player.getUUID());
			player.resetFallDistance();
			PowerFx.crossing(home, feet, player.getBbHeight(), player.getYRot(), true);
			return true;
		}
		PowerMessages.send(player, "ability.powers.no_room", 3);
		return false;
	}
}
