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
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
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
	public static final String EMBER_ARRIVAL = "ember_lodge_arrival";
	private static final int MAX_PLATFORM_BODIES = 128;
	private static final Map<UUID, Preview> PREVIEWS = new HashMap<>();
	private static final Map<UUID, Channel> CHANNELS = new HashMap<>();
	private static final Map<UUID, Integer> LAST_STEP = new HashMap<>();

	private record Channel(RealmAtlas realm, Stop stop, Vec3 from, int entityId, UUID session, UUID body,
			Item crystal, InteractionHand hand, int started) {
		boolean gate() { return crystal == null; }
		boolean indigo() {
			return gate() && (stop.equals(IndigoPassage.SEA) || stop.equals(IndigoPassage.FOOT)
					|| stop.equals(IndigoPassage.GALLERY));
		}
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

	/** A named order selects the same road as preview + confirm, with the same held-item checks. */
	public static boolean toHub(ServerPlayer player) {
		if (RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN || channeling(player.getUUID())) return false;
		for (var hand : InteractionHand.values()) {
			var item = player.getItemInHand(hand).getItem();
			if (!matches(player, RealmAtlas.BETWEEN, item)) continue;
			if (!MagicUseGate.passes(player, true, "waystep")) return false;
			start(player, RealmAtlas.BETWEEN, KingdomPassage.HUB, item, hand);
			return channeling(player.getUUID());
		}
		return false;
	}

	public static boolean channeling(UUID owner) {
		return CHANNELS.containsKey(owner);
	}

	public static boolean onHubPlatform(ServerPlayer player) {
		return RealmAtlas.of(player.level()) == RealmAtlas.BETWEEN
				&& (onPlatform(player, KingdomPassage.HUB, 4) || onPlatform(player, KingdomPassage.LEGACY_HUB, 1));
	}

	private static boolean onPlatform(ServerPlayer player, Stop stop, int radius) {
		var pos = player.blockPosition();
		return pos.getY() == stop.floorY() + 1 && Math.abs(pos.getX() - stop.x()) <= radius
				&& Math.abs(pos.getZ() - stop.z()) <= radius && KingdomPassage.intact(player.level(), stop);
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
			if (channel.indigo()) IndigoPassage.failed(player,stop,"The passage is sealed.");
			else message(player, "blocked");
		} else {
			PREVIEWS.remove(owner);
			CHANNELS.put(owner, channel);
			if (channel.gate()) {
				message(player, "gateway", stop.name());
				if (channel.indigo()) IndigoPassage.sparks(player,false);
				else VisualLightning.spawn(player.level(), channel.from());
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
					channel.gate() || channel.stop().equals(KingdomPassage.HUB) ? "kingdom_passage" : "waystep",
					RealmWaystep::arrive, RealmWaystep::interrupt);
		}
	}

	private static void interrupt(MinecraftServer server, UUID owner) {
		Channel channel = CHANNELS.remove(owner);
		ServerPlayer player = server.getPlayerList().getPlayer(owner);
		if (player == null || channel == null || RealmAtlas.of(player.level()) != channel.realm()) return;
		if (channel.indigo()) {
			IndigoPassage.failed(player,channel.stop(),"The crossing slipped away.");
			return;
		}
		PowerFx.cancelled(player.level(), player.position(), color(channel.realm()));
		message(player, channel.gate() ? "withdraw" : "interrupted");
	}

	private static Vec3 road(Stop stop) {
		return new Vec3(stop.x() + 0.5, stop.floorY() + 1, stop.z() + 0.5);
	}

	public static Vec3 hubLanding(ServerPlayer player) {
		return landing(player, KingdomPassage.HUB);
	}

	static Vec3 landing(ServerPlayer player, Stop stop) {
		ServerLevel level = player.level();
		Vec3 road = road(stop);
		if (stop.equals(IndigoPassage.SEA) && !IndigoPassage.seaReady(level)) return null;
		if (!KingdomPassage.intact(level, stop)) return null;
		if (stop.equals(KingdomPassage.HUB)) return platform(player, road, 4);
		if (stop.equals(KingdomPassage.LEGACY_HUB)) return platform(player, road, 1);
		if (stop.equals(WaystepRules.MEADOW) || stop.equals(WaystepRules.COAST)) {
			// In older chunks these were open sea. Never fall through to the legacy heightmap.
			var marker = BlockPos.containing(road).below();
			var expected = stop.equals(WaystepRules.COAST) ? Blocks.PACKED_MUD : Blocks.CHISELED_STONE_BRICKS;
			if (RealmAtlas.of(level) != RealmAtlas.BETWEEN || !LoadedChunks.contains(level, marker)
					|| !level.getBlockState(marker).is(expected)) return null;
			return platform(player, road, 1);
		}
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

	/** A denied centre seals the whole pad.
	 * Occupants and physical obstructions only take their own spaces out of use. */
	private static Vec3 platform(ServerPlayer player, Vec3 center, int radius) {
		ServerLevel level = player.level();
		if (!SafeDestinationResolver.validateExact(player, level, center, TravelKind.CRYSTAL).allowed()) return null;
		var bounds = player.getBoundingBox().move(center.subtract(player.position()));
		var zone = bounds.inflate(radius, 0, radius);
		var nearby = BoundedEntityCandidates.collectBatch(level, EntityTypeTest.forClass(LivingEntity.class),
				zone, MAX_PLATFORM_BODIES, body -> !(body instanceof ServerPlayer) && body.isAlive() && !body.isSpectator());
		// A truncated crowd could conceal a traveller already on the tile.
		if (nearby.inspected() >= MAX_PLATFORM_BODIES) return null;
		// The section index can lag a second traveller by a tick on a cold
		// platform. Player positions change immediately, even before tracking starts.
		var occupants = new ArrayList<>(nearby.candidates());
		for (var other : level.players()) {
			if (other != player && other.isAlive() && !other.isSpectator() && zone.intersects(other.getBoundingBox())) {
				occupants.add(other);
				if (occupants.size() >= MAX_PLATFORM_BODIES) return null;
			}
		}
		for (var offset : MindscapeArrivalRules.horizontalOffsets()) {
			if (Math.max(Math.abs(offset.x()), Math.abs(offset.z())) > radius) break;
			var point = center.add(offset.x(), 0, offset.z());
			if (!clearHeadroom(level, point)) continue;
			var box = bounds.move(offset.x(), 0, offset.z());
			if (occupants.stream().anyMatch(body -> box.intersects(body.getBoundingBox()))) continue;
			if (SafeDestinationResolver.validate(player, level, point, TravelKind.CRYSTAL).allowed()) return point;
		}
		return null;
	}

	// A crouching player must be able to stand up. Fire and portals have no solid collision.
	private static boolean clearHeadroom(ServerLevel level, Vec3 destination) {
		BlockPos feet = BlockPos.containing(destination);
		// Beacon Coast straddles two chunks. Never synchronously load a fallback tile.
		return LoadedChunks.contains(level, feet) && level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir();
	}

	private static void arrive(MinecraftServer server, UUID owner) {
		arrive(server, owner, false);
	}

	private static void arrive(MinecraftServer server, UUID owner, boolean legacy) {
		ServerPlayer player = server.getPlayerList().getPlayer(owner);
		Channel channel = CHANNELS.get(owner);
		if (channel == null) return;
		if (player != null) AmethystDampening.update(player);
		if (!valid(player, channel) || !sourceAllowed(player)) {
			interrupt(server, owner);
			return;
		}
		ServerLevel level = player.level();
		boolean hub = channel.stop().equals(KingdomPassage.HUB);
		if (!legacy && hub && KingdomPassage.oldPool(level)
				&& SafeDestinationResolver.validateExact(player, level, road(channel.stop()), TravelKind.CRYSTAL).allowed()) {
			// The old arrival stone is one chunk farther south. Obtain its ticket without
			// synchronously loading it, then recheck the player's channel before committing.
			TravelChunkLoader.request(owner, level, BlockPos.containing(road(KingdomPassage.LEGACY_HUB)),
					"kingdom_passage", (current, id) -> arrive(current, id, true), RealmWaystep::interrupt);
			return;
		}
		CHANNELS.remove(owner);
		Vec3 target = landing(player, legacy ? KingdomPassage.LEGACY_HUB : channel.stop());
		float yaw = target != null && hub && channel.gate() ? KingdomPassage.facing(owner, target) : channel.stop().yaw();
		if (target == null || player.teleport(new TeleportTransition(level, target, Vec3.ZERO,
				yaw, hub ? -6 : 0, TeleportTransition.DO_NOTHING)) == null) {
			if (channel.indigo()) IndigoPassage.failed(player,channel.stop(),"The far landing is unsafe.");
			else message(player, "blocked");
			return;
		}
		if (!TestingOverrides.cooldownsDisabled(owner)) LAST_STEP.put(owner, server.getTickCount());
		player.resetFallDistance();
		if (channel.gate()) {
			KingdomPassage.arrived(owner, channel.stop());
			com.powers.realm.KingdomDistress.onArrival(player);
		}
		if (channel.indigo()) {
			IndigoPassage.sparks(player,true);
			if (channel.stop().equals(IndigoPassage.SEA)) {
				com.powers.realm.StillSeaTrial.begin(player);
				player.sendSystemMessage(Component.literal("Still Sea · Pale beam ahead to the foot of Indigo Tower. Gold by the seven stones to the loft.")
						.withColor(0xC3B6F3),true);
			} else message(player,"arrival",channel.stop().name());
			return;
		}
		int rgb = color(channel.realm());
		PowerFx.spiral(level, channel.from(), 1.1, 2.7, rgb, 22, 0);
		PowerFx.rune(level, target, 2.1, rgb, 32, Math.toRadians(yaw));
		PowerFx.spiral(level, target, 1.3, 3.4, rgb, 24, Math.PI);
		if (channel.stop().equals(KingdomPassage.EMBER_LODGE)) {
			if (PlayerPowers.get(player).discoverRealmMemory(EMBER_ARRIVAL))
				player.sendSystemMessage(Component.literal("Ember Lodge · A promise cut into the sill reads “Keep a place "
						+ "for the one who will bring our names home.” Someone has set two chairs. The western trail at Z −4519 leads to the temple.").withColor(0xECA889));
			// The cold arch stands three blocks north of the landing. Only the traveller hears it close.
			var arch = road(channel.stop()).add(0, 1.5, -3);
			player.connection.send(new ClientboundSoundPacket(
					BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BRITTLE_ICE_CRACK),
					SoundSource.BLOCKS, arch.x, arch.y, arch.z, .5F, .85F, player.getRandom().nextLong()));
		} else {
			PowerFx.sound(level, target, PowersSounds.RIFT_CLOSE, 0.75F, pitch(channel.realm()));
		}
		message(player, "arrival", channel.stop().name());
		if (channel.stop().equals(WaystepRules.MEADOW))
			player.sendSystemMessage(Component.literal("A bell rings under the grass. Touch the lapis two blocks south with an empty hand.").withColor(0x92E6EE));
		else if (channel.stop().equals(WaystepRules.COAST))
			player.sendSystemMessage(Component.literal("Across the bay, lanterns mark the pier. A drain runs beneath the island’s eastern bank.").withColor(0x92E6EE));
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
