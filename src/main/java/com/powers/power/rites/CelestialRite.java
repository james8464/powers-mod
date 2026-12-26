package com.powers.power.rites;

import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.network.PowersPlayNetworking;
import com.powers.power.AmethystDampening;
import com.powers.power.rites.CelestialRiteCue.Phase;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.util.PowerMessages;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One summoned celestial body per caster. No ticking projectile entity or chunk tickets. */
public final class CelestialRite {
	private static final Map<UUID, Orbit> ORBITS = new HashMap<>();

	private static final class Orbit {
		final ResourceKey<Level> realm;
		final boolean moon;
		final boolean dark;
		int age;
		boolean queued;
		Vec3 start;
		Vec3 direction = Vec3.ZERO;

		Orbit(ServerPlayer owner, boolean moon, boolean dark) {
			realm = owner.level().dimension();
			this.moon = moon;
			this.dark = dark;
		}

		void release(ServerPlayer player) {
			start = player.getEyePosition();
			direction = player.getLookAngle().normalize();
			age = 0;
			send(player, Phase.FLIGHT, start);
			PowerFx.sound((ServerLevel) player.level(), start, PowersSounds.RIFT_CLOSE, 1.45f, moon ? 0.58f : 1.3f);
		}

		void send(ServerPlayer player, Phase phase, Vec3 center) {
			CelestialRiteCue cue = new CelestialRiteCue(player.getId(), phase, moon, dark,
					phase == Phase.DRAW || phase == Phase.FLIGHT ? age : 0, center,
					phase == Phase.FLIGHT ? direction : Vec3.ZERO);
			for (ServerPlayer viewer : ((ServerLevel) player.level()).players()) {
				if (viewer.position().distanceToSqr(center) <= 192 * 192
						&& ServerPlayNetworking.canSend(viewer, CelestialRiteCue.TYPE)) {
					PowersPlayNetworking.send(viewer, cue);
				}
			}
		}
	}

	private CelestialRite() {}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(CelestialRiteCue.TYPE, CelestialRiteCue.STREAM_CODEC);
	}

	/** A recast releases the body the caster already holds. An early tap queues release at full draw. */
	public static boolean cast(ServerPlayer player, boolean moon, boolean dark) {
		if (!player.isAlive() || player.isSpectator() || AmethystDampening.isDampened(player)) return false;
		ServerLevel level = (ServerLevel) player.level();
		Orbit orbit = ORBITS.get(player.getUUID());
		if (orbit != null) {
			if (!orbit.realm.equals(level.dimension()) || orbit.start != null || orbit.queued) return false;
			if (orbit.moon != moon) {
				PowerMessages.overlay(player, Component.literal(orbit.moon ? "You still hold the Moon." : "You still hold the Sun."));
				return false;
			}
			if (orbit.age < CelestialMotion.DRAW_TICKS) {
				orbit.queued = true;
				PowerMessages.overlay(player, Component.literal("Release bound. Keep your aim steady."));
			} else orbit.release(player);
			return true;
		}
		if (!PowerProtection.mayRitual(player, level, player.blockPosition())) return false;
		orbit = new Orbit(player, moon, dark);
		ORBITS.put(player.getUUID(), orbit);
		orbit.send(player, Phase.DRAW, player.getEyePosition());
		PowerFx.sound(level, player.position(), dark ? PowersSounds.DARK_WHISPER : PowersSounds.LIGHT_CHORUS,
				1.7f, moon ? 1.3f : 0.64f);
		PowerMessages.overlay(player, Component.literal((moon ? "Moon" : "Sun") + " drawn. Cast again to hurl it."));
		return true;
	}

	public static boolean holdingMoon(ServerPlayer player) {
		Orbit orbit = ORBITS.get(player.getUUID());
		return orbit != null && orbit.moon && active(player);
	}

	public static boolean active(ServerPlayer player) {
		Orbit o = ORBITS.get(player.getUUID());
		return o != null && o.start == null && !o.queued && o.realm.equals(player.level().dimension());
	}

	public static void tick(MinecraftServer server) {
		if (ORBITS.isEmpty()) return;
		for (UUID id : List.copyOf(ORBITS.keySet())) {
			Orbit o = ORBITS.get(id);
			if (o == null) continue;
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null || !player.isAlive() || player.isRemoved() || player.isSpectator()
					|| !o.realm.equals(player.level().dimension())) {
				ORBITS.remove(id);
				continue;
			}
			if (GlobalTimeStopManager.isStopped(server) && !GlobalTimeStopManager.mayAct(player)) continue;
			ServerLevel level = (ServerLevel) player.level();
			if (o.start == null) {
				if (++o.age >= CelestialMotion.LEASE_TICKS || AmethystDampening.isDampened(player)) {
					o.send(player, Phase.FADE, player.getEyePosition());
					PowerMessages.overlay(player, Component.literal(o.moon ? "The Moon slips free." : "The Sun slips free."));
					PowerFx.sound(level, player.position(), PowersSounds.SOUL_TETHER, 0.8f, 0.64f);
					ORBITS.remove(id);
				} else if (o.age == CelestialMotion.DRAW_TICKS && o.queued) {
					o.release(player);
				} else if (o.age % 10 == 0) {
					o.send(player, Phase.DRAW, player.getEyePosition());
				}
				continue;
			}
			Vec3 from = o.start.add(o.direction.scale(CelestialMotion.distance(o.age)));
			Vec3 to = o.start.add(o.direction.scale(CelestialMotion.distance(++o.age)));
			var hit = CelestialImpact.trace(level, player, from, to);
			if (hit == null && o.age < CelestialMotion.FLIGHT_TICKS) {
				if (o.age % 6 == 0) o.send(player, Phase.FLIGHT, to);
				continue;
			}
			ORBITS.remove(id);
			Vec3 center = hit == null ? to : hit.point();
			if (hit != null && hit.stopped() || !CelestialImpact.permitted(level, player, center)) {
				o.send(player, Phase.FADE, center);
				PowerMessages.overlay(player, Component.literal("The crossing failed. The light scatters."));
				PowerFx.sound(level, center, PowersSounds.AMETHYST_FRACTURE, 1.55f, 0.83f);
				continue;
			}
			o.send(player, Phase.IMPACT, center);
			CelestialImpact.burst(level, player, center, o.moon, o.dark);
		}
	}

	/** Restores only unobstructed air from the owner's last crater, never new construction. */
	public static boolean undo(ServerPlayer player) {
		return CelestialCrater.restore(player);
	}

	public static void clear(UUID owner) {
		ORBITS.remove(owner);
		CelestialCrater.clear(owner);
	}

	public static void reset() {
		ORBITS.clear();
		CelestialCrater.reset();
	}
}
