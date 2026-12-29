package com.powers.realm;

import com.powers.entity.KingdomNative;
import com.powers.player.PlayerPowers;
import com.powers.fx.VisualLightning;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** Each watch can call the Hub independently. Only confirmed hits reach this point. */
public final class KingdomDistress {
	private static final int QUIET_TICKS = 20 * 20;
	private static final String[] BEARINGS = {"north", "north-east", "east", "south-east",
			"south", "south-west", "west", "north-west"};
	private static final Map<MinecraftServer, EnumMap<ColourKingdom, Call>> CALLS = new WeakHashMap<>();
	private static final Vec3 HUB = new Vec3(ColourKingdom.HUB_X + .5, ColourKingdom.HUB_FLOOR_Y + 1,
			ColourKingdom.HUB_Z + .5);

	private KingdomDistress() {}

	private static final class Call {
		final Set<UUID> heard = new HashSet<>();
		final Set<UUID> guided = new HashSet<>();
		int lastHit;
		BlockPos post;
		boolean flashed;
	}

	static boolean covers(ColourKingdom kingdom,BlockPos home) {
		return Math.abs(home.getX()-kingdom.x())<=480 && Math.abs(home.getZ()-kingdom.z())<=480
				|| kingdom==ColourKingdom.YELLOW && RefugeResidents.LOOKOUT.equals(home);
	}

	public static void attacked(Entity victim, Entity attacker) {
		if (!(victim instanceof KingdomNative local) || !(victim instanceof Mob resident)
				|| !(attacker instanceof Mob enemy) || enemy.level() != victim.level()
				|| !(victim.level() instanceof ServerLevel level) || !MiddleworldOutpostManager.protects(level)
				|| !resident.hasHome() || !resident.isWithinHome()) return;
		var kingdom = local.kingdom();
		var home = resident.getHomePosition();
		if (!covers(kingdom,home)) return;

		var server = level.getServer();
		var active = CALLS.computeIfAbsent(server, ignored -> new EnumMap<>(ColourKingdom.class));
		var call = active.get(kingdom);
		int now = server.getTickCount();
		if (call == null || now - call.lastHit >= QUIET_TICKS) {
			call = new Call();
			active.put(kingdom, call);
		}
		call.lastHit = now;
		call.post = home.immutable();
	}

	/** Only a traveller who heard this particular call gets a bearing on the nine-stone return pad. */
	public static void onArrival(ServerPlayer player) {
		if (!MiddleworldOutpostManager.protects(player.level()) || !player.isAlive() || player.isSpectator()
				|| Math.abs(player.getY() - 65) > .02) return;
		var server = player.level().getServer();
		var active = CALLS.get(server);
		if (active == null) return;
		var feet = player.blockPosition();
		for (var entry : active.entrySet()) {
			var city = entry.getKey();
			if (Math.abs(feet.getX() - city.x()) > 1 || Math.abs(feet.getZ() - city.z() - ColourKingdom.RETURN_Z) > 1)
				continue;
			var call = entry.getValue();
			if (server.getTickCount() - call.lastHit >= QUIET_TICKS || !call.heard.contains(player.getUUID())
					|| !call.guided.add(player.getUUID())) return;
			int dx = call.post.getX() - feet.getX(), dz = call.post.getZ() - feet.getZ();
			long distance = Math.round(Math.hypot(dx, dz));
			int octant = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8);
			String where = distance == 0 ? "here" : "about " + distance + (distance == 1 ? " block " : " blocks ")
					+ BEARINGS[octant];
			player.sendSystemMessage(Component.literal(city.capital() + " · The watch called from " + where
					+ " at " + call.post.toShortString() + ".").withColor(city.colour()));
			return;
		}
	}

	/** The watch reports a last known post. No tracking of individual entities or distant chunk reads. */
	public static String report(ServerPlayer player) {
		if (!MiddleworldOutpostManager.protects(player.level()))
			return "Take me to the Rainbow Hub. I can hear all seven watches there.";
		boolean hub = player.position().distanceToSqr(HUB) <= 80 * 80;
		var log = PlayerPowers.get(player).realmMemories();
		long linked = hub ? 7 : ColourKingdom.ALL.stream()
				.filter(k -> log.contains(WatchPost.at(k.ordinal()).key())).count();
		var server = player.level().getServer();
		var active = CALLS.get(server);
		var lines = new java.util.StringJoiner(" ");
		if (active != null) active.forEach((kingdom, call) -> {
			if ((hub || log.contains(WatchPost.at(kingdom.ordinal()).key()))
					&& server.getTickCount() - call.lastHit < QUIET_TICKS)
				lines.add(kingdom.colourName() + " gate. " + kingdom.capital() + ", post at X "
						+ call.post.getX() + ", Z " + call.post.getZ() + ".");
		});
		if (lines.length() != 0) return lines.toString();
		var orange = ColourKingdom.ORANGE;
		if (Math.hypot(player.getX() - orange.x(), player.getZ() - orange.z()) <= 512) {
			String route = HarbourOrders.forCargo(log, player.getMainHandItem());
			if (!route.isEmpty()) return (linked == 0 ? "I can’t hear the bells here. " : "No calls. ") + route;
		}
		if (linked == 0) return "I need a bell to listen through. Take me to the Hub or brush a watch post north of a city.";
		if (linked < 7) return "Quiet. I can hear " + linked + " of the seven watches from here.";
		return "The bells are silent. Even I can’t hear a fight out there.";
	}

	static void tick(ServerLevel level) {
		var server = level.getServer();
		var active = CALLS.get(server);
		if (active == null) return;
		for (var it = active.entrySet().iterator(); it.hasNext();) {
			var entry = it.next();
			var kingdom = entry.getKey();
			var call = entry.getValue();
			boolean quiet = server.getTickCount() - call.lastHit >= QUIET_TICKS;
			var gate = BlockPos.containing(HUB).offset(kingdom.gateX(), 0, kingdom.gateZ());
			boolean visible = !quiet && LoadedChunks.contains(level, gate);
			ClientboundLevelParticlesPacket[] trails = null;
			for (var player : level.players()) {
				if (!player.isAlive() || player.position().distanceToSqr(HUB) > 80 * 80) continue;
				if (quiet) {
					if (call.heard.contains(player.getUUID()))
						player.sendSystemMessage(Component.translatable("realm.powers.watch_quiet", kingdom.capital())
								.withColor(kingdom.colour()));
				} else {
					if (call.heard.add(player.getUUID())) signal(player, kingdom, gate, call.post);
					if (!visible) continue;
					if (trails == null) trails = archSignal(kingdom);
					for (var trail : trails) player.connection.send(trail);
				}
			}
			if (quiet) {
				it.remove();
			} else if (trails != null && !call.flashed) {
				VisualLightning.spawn(level, Vec3.atCenterOf(gate.above(14)), true);
				call.flashed = true;
			}
		}
		if (active.isEmpty()) clear(server);
	}

	// Two streams climb the inner face of the calling arch and meet beneath its keystone.
	// Share the same pair of packets across the court for this one-second bell interval.
	private static ClientboundLevelParticlesPacket[] archSignal(ColourKingdom kingdom) {
		var out = new Vec3(kingdom.gateX(), 0, kingdom.gateZ()).normalize();
		var crown = HUB.add(out.scale(43)).add(0, 17, 0);
		var sparks = new TrailParticleOption(crown, kingdom.colour(), 20);
		var pair = new ClientboundLevelParticlesPacket[2];
		for (int i = 0; i < 2; i++) {
			int side = i == 0 ? -6 : 6;
			var start = crown.add(out.z * side, -6, -out.x * side);
			pair[i] = new ClientboundLevelParticlesPacket(sparks, true, false,
					start.x, start.y, start.z, .22F, .32F, .22F, 0F, 5);
		}
		return pair;
	}

	private static void signal(ServerPlayer player, ColourKingdom kingdom, BlockPos gate, BlockPos post) {
		player.sendSystemMessage(Component.translatable("realm.powers.watch_call", kingdom.capital(),
				kingdom.colourName(), gate.getX(), gate.getZ(), post.getX(), post.getZ()).withColor(kingdom.colour()));
		// Keep the bell audible across the court but pan it towards the right arch.
		var ear = player.getEyePosition();
		var sound = ear.add(Vec3.atCenterOf(gate).subtract(ear).normalize().scale(4));
		player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BELL_BLOCK),
				SoundSource.AMBIENT, sound.x, sound.y, sound.z, .7f, .76f + kingdom.ordinal() * .08f,
				player.getRandom().nextLong()));
	}

	public static void clear(MinecraftServer server) {
		CALLS.remove(server);
	}
}
