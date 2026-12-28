package com.powers.power.crystals;

import com.powers.testing.TestingOverrides;
import com.powers.PowersItems;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualLightning;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.crystals.WaystepRules.Preview;
import com.powers.power.crystals.WaystepRules.Stop;
import com.powers.power.travel.DestinationFailure;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** A crystal can follow its own realm's roads without creating or consuming a body tether. */
public final class RealmWaystep {
	private static final Map<UUID, Preview> PREVIEWS = new HashMap<>();
	private static final Map<UUID, Channel> CHANNELS = new HashMap<>();
	private static final Map<UUID, Integer> LAST_STEP = new HashMap<>();

	private record Channel(RealmAtlas realm, Stop stop, Vec3 from, int entityId, UUID session, UUID body,
			Item crystal, InteractionHand hand, int started) {
		boolean gate() { return crystal == null; }
		int delay() { return gate() ? KingdomPassage.STRIKE_TICKS : WaystepRules.CHANNEL; }
	}

	private RealmWaystep() { }

	/** Returns false to pass ordinary use, including the return journey, to the crystal. */
	public static boolean handle(ServerPlayer player, InteractionHand hand, Item item) {
		if (!player.isShiftKeyDown() || player.getXRot() > 45.0F) return false;
		RealmAtlas realm = RealmAtlas.of(player.level());
		if (realm == null || !matches(player, realm, item)) return false;
		UUID owner = player.getUUID();
		if (CHANNELS.containsKey(owner)) return true;
		int now = player.level().getServer().getTickCount();
		Preview previous = PREVIEWS.get(owner);
		boolean confirm = player.getXRot() <= -60;
		if (confirm && (previous == null || !previous.active(realm, now))) {
			message(player, "choose");
			return true;
		}
		Preview selection = confirm ? previous : WaystepRules.select(previous, realm, now);
		if (!confirm && selection == previous) return true;
		if (!MagicUseGate.passes(player, true, "waystep")) return true;
		Stop stop = selection.stop();
		if (!confirm) {
			PREVIEWS.put(owner, selection);
			point(player, realm, stop, selection.index());
			return true;
		}

		return start(player, realm, stop, item, hand);
	}

	static boolean start(ServerPlayer player, RealmAtlas realm, Stop stop, Item item, InteractionHand hand) {
		UUID owner = player.getUUID();
		if (CHANNELS.containsKey(owner)) return true;
		int now = player.level().getServer().getTickCount();
		Integer last = LAST_STEP.get(owner);
		if (item != null && last != null && now - last < WaystepRules.COOLDOWN && !TestingOverrides.cooldownsDisabled(owner)) {
			message(player, "cooldown", (WaystepRules.COOLDOWN - (now - last) + 19) / 20);
			return true;
		}
		Channel channel = new Channel(realm, stop, player.position(), player.getId(), session(owner),
				BodyProxyManager.bodyIdForOwner(owner), item, hand, now);
		if (TravelChunkLoader.busy(owner)) {
			message(player, "busy");
		} else if (!valid(player, channel) || !sourceAllowed(player)
				|| !SafeDestinationResolver.validatePreload(player, player.level(),
						road(stop), TravelKind.CRYSTAL).allowed()) {
			message(player, "blocked");
		} else {
			PREVIEWS.remove(owner);
			CHANNELS.put(owner, channel);
			if (channel.gate()) {
				message(player, "gateway", stop.name());
				VisualLightning.spawn(player.level(), channel.from());
			} else {
				message(player, "channel", stop.name());
				PowerFx.sound(player.level(), channel.from(), PowersSounds.RIFT_OPEN, 0.6F, pitch(realm));
			}
		}
		return true;
	}

	private static boolean matches(ServerPlayer player, RealmAtlas realm, Item item) {
		return switch (realm) {
			case LIGHT -> item == PowersItems.LIGHT_CRYSTAL;
			case DARK -> item == PowersItems.DARK_CRYSTAL;
			case BETWEEN -> item == PowersItems.INDIGO_CRYSTAL || item == PowersItems.RAINBOW_CRYSTAL
					&& CrystalPowerRegistry.get(item) instanceof ModeCrystalAbility modes
					&& "middleworld".equals(modes.selectedActionId(player));
		};
	}

	private static UUID session(UUID owner) {
		return MindSessionManager.activeFor(owner).map(MindSessionManager.Session::id).orElse(null);
	}

	private static boolean valid(ServerPlayer player, Channel channel) {
		return player != null && MagicUseGate.ongoingAllowed(player) && player.getId() == channel.entityId()
				&& !player.isSpectator() && !player.isPassenger() && !player.isVehicle()
				&& player.hurtTime == 0
				&& RealmAtlas.of(player.level()) == channel.realm()
				&& tetherIntact(player, channel)
				&& (channel.gate()
						? KingdomPassage.onThreshold(player, channel.stop())
						: player.distanceToSqr(channel.from()) <= 1 && player.getItemInHand(channel.hand()).is(channel.crystal())
							&& matches(player, channel.realm(), channel.crystal()));
	}

	private static boolean tetherIntact(ServerPlayer player, Channel channel) {
		var active = MindSessionManager.activeFor(player.getUUID()).orElse(null);
		var saved = PlayerPowers.get(player).mindBody();
		return Objects.equals(channel.session(), active == null ? null : active.id())
				&& Objects.equals(channel.body(), BodyProxyManager.bodyIdForOwner(player.getUUID()))
				&& WaystepRules.tetherIntact(active == null ? null : active.kind(), channel.body() != null,
						saved == null ? null : saved.proxyKind());
	}

	private static boolean sourceAllowed(ServerPlayer player) {
		return SafeDestinationResolver.validateExact(player, player.level(), player.position(),
				TravelKind.CRYSTAL).allowed();
	}

	static void tick(MinecraftServer server) {
		KingdomPassage.tick(server, CHANNELS.keySet());
		if (CHANNELS.isEmpty()) return;
		// Already-loaded destinations can finish inline, removing the channel.
		for (UUID owner : new ArrayList<>(CHANNELS.keySet())) {
			Channel channel = CHANNELS.get(owner);
			if (channel == null) continue;
			ServerPlayer player = server.getPlayerList().getPlayer(owner);
			int age = server.getTickCount() - channel.started();
			if (!valid(player, channel)) {
				interrupt(server, owner);
				if (age > channel.delay()) TravelChunkLoader.cancel(server, owner);
				continue;
			}
			if (!channel.gate() && age < channel.delay() && age % 5 == 0) weave(player.level(), channel, age);
			if (age != channel.delay()) continue;
			if (TravelChunkLoader.busy(owner) || !sourceAllowed(player)) {
				interrupt(server, owner);
				continue;
			}
			TravelChunkLoader.request(owner, player.level(), BlockPos.containing(road(channel.stop())),
					channel.gate() ? "kingdom_passage" : "waystep", RealmWaystep::arrive, RealmWaystep::interrupt);
		}
	}

	private static void interrupt(MinecraftServer server, UUID owner) {
		Channel channel = CHANNELS.remove(owner);
		ServerPlayer player = server.getPlayerList().getPlayer(owner);
		if (player == null || channel == null || RealmAtlas.of(player.level()) != channel.realm()) return;
		PowerFx.cancelled(player.level(), player.position(), color(channel.realm()));
		message(player, channel.gate() ? "withdraw" : "interrupted");
	}

	private static Vec3 road(Stop stop) {
		return new Vec3(stop.x() + 0.5, 65, stop.z() + 0.5);
	}

	private static Vec3 landing(ServerPlayer player, Stop stop) {
		ServerLevel level = player.level();
		Vec3 road = road(stop);
		var result = SafeDestinationResolver.validate(player, level, road, TravelKind.CRYSTAL);
		if (result.allowed()) return clearHeadroom(level, road)
				? com.powers.realm.worldgen.ResonantGate.openLanding(player, road) : null;
		if (level.getChunkSource().getGenerator() instanceof com.powers.realm.worldgen.RealmGenerator) return null;
		// Legacy realms can have a different surface. Never search around a travel guard.
		if (result.failure() != DestinationFailure.HAZARD && result.failure() != DestinationFailure.COLLISION
				|| !LoadedChunks.contains(level, BlockPos.containing(road))) return null;
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, stop.x(), stop.z());
		Vec3 surface = new Vec3(road.x, y, road.z);
		return SafeDestinationResolver.validate(player, level, surface, TravelKind.CRYSTAL).allowed()
				&& clearHeadroom(level, surface) ? surface : null;
	}

	// A crouching player must be able to stand up. Fire and portals have no solid collision.
	private static boolean clearHeadroom(ServerLevel level, Vec3 destination) {
		BlockPos feet = BlockPos.containing(destination);
		return level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir();
	}

	private static void arrive(MinecraftServer server, UUID owner) {
		ServerPlayer player = server.getPlayerList().getPlayer(owner);
		Channel channel = CHANNELS.get(owner);
		if (channel == null) return;
		if (player != null) AmethystDampening.update(player);
		if (!valid(player, channel) || !sourceAllowed(player)) {
			interrupt(server, owner);
			return;
		}
		CHANNELS.remove(owner);
		Vec3 target = landing(player, channel.stop());
		ServerLevel level = player.level();
		if (target == null || !KingdomPassage.intact(level, channel.stop()) || player.teleport(new TeleportTransition(level, target, Vec3.ZERO,
				channel.stop().yaw(), channel.stop().equals(KingdomPassage.HUB) ? -16 : 0, TeleportTransition.DO_NOTHING)) == null) {
			message(player, "blocked");
			return;
		}
		if (!TestingOverrides.cooldownsDisabled(owner)) LAST_STEP.put(owner, server.getTickCount());
		player.resetFallDistance();
		if (channel.gate()) KingdomPassage.arrived(owner, channel.stop());
		int rgb = color(channel.realm());
		PowerFx.spiral(level, channel.from(), 1.1, 2.7, rgb, 22, 0);
		PowerFx.rune(level, target, 2.1, rgb, 32, Math.toRadians(channel.stop().yaw()));
		PowerFx.spiral(level, target, 1.3, 3.4, rgb, 24, Math.PI);
		PowerFx.sound(level, target, PowersSounds.RIFT_CLOSE, 0.75F, pitch(channel.realm()));
		message(player, "arrival", channel.stop().name());
	}

	private static void point(ServerPlayer player, RealmAtlas realm, Stop stop, int index) {
		Vec3 base = player.position().add(0, 0.35, 0);
		Vec3 delta = road(stop).subtract(base).multiply(1, 0, 1);
		Vec3 direction = delta.normalize();
		Vec3 tip = base.add(direction.scale(3.2));
		var dust = PowerFx.dust(color(realm), 1.25F);
		if (delta.lengthSqr() > 1) {
			PowerFx.beam(player.level(), base, tip, dust, 12);
			Vec3 side = new Vec3(direction.z, 0, -direction.x).scale(0.55);
			Vec3 tail = tip.subtract(direction.scale(0.85));
			PowerFx.beam(player.level(), tail.add(side), tip, dust, 5);
			PowerFx.beam(player.level(), tail.subtract(side), tip, dust, 5);
		}
		PowerFx.sound(player.level(), base, PowersSounds.CRYSTAL_RESONATE, 0.4F, pitch(realm) + index * 0.1F);
		message(player, "preview", stop.name(), WaystepRules.heading(delta.x, delta.z), Math.round(delta.length()));
	}

	private static void weave(ServerLevel level, Channel channel, int age) {
		double progress = (double) age / WaystepRules.CHANNEL;
		int rgb = color(channel.realm());
		PowerFx.rune(level, channel.from(), 1.8 - progress, rgb, 16, progress * Math.PI);
		PowerFx.spiral(level, channel.from(), 0.95 - progress * 0.5, 0.6 + progress * 2.3, rgb, 12,
				-progress * Math.TAU);
		if (age == 15) {
			PowerFx.sound(level, channel.from(), switch (channel.realm()) {
				case DARK -> PowersSounds.DARK_WHISPER;
				case LIGHT -> PowersSounds.LIGHT_CHORUS;
				case BETWEEN -> PowersSounds.CRYSTAL_RESONATE;
			}, 0.5F, pitch(channel.realm()));
		}
	}

	private static int color(RealmAtlas realm) {
		return switch (realm) {
			case LIGHT -> 0xFFDE84;
			case DARK -> 0x0B0B0D;
			case BETWEEN -> 0x77F4E4;
		};
	}

	private static float pitch(RealmAtlas realm) {
		return realm == RealmAtlas.DARK ? 0.68F : realm == RealmAtlas.LIGHT ? 1.22F : 0.98F;
	}

	private static void message(ServerPlayer player, String action, Object... args) {
		PowerMessages.overlay(player, Component.translatable("waystep.powers." + action, args));
	}

	static void clear(UUID player) {
		KingdomPassage.forget(player);
		PREVIEWS.remove(player);
		CHANNELS.remove(player);
		LAST_STEP.remove(player);
	}

	static void clearAll() {
		KingdomPassage.clear();
		PREVIEWS.clear();
		CHANNELS.clear();
		LAST_STEP.clear();
	}
}
