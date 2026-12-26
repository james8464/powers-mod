package com.powers.power.rites;

import com.powers.fx.PowerFx;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.util.PowerMessages;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Owner-bound, finite rites. All durations advance on simulation ticks, never wall time. */
public final class TemporalRites {
	private static final Map<UUID, State> OWNERS = new HashMap<>();
	private static UUID clockOwner;

	private TemporalRites() {}

	private static final class State {
		final ServerPlayer player;
		final ServerLevel level;
		TemporalMark mark;
		TemporalStride stride;
		RealityBloom bloom;
		int quickening;
		boolean darkClock;

		State(ServerPlayer player) {
			this.player = player;
			this.level = player.level();
		}

		boolean empty() {
			return mark == null && stride == null && bloom == null && quickening == 0;
		}

		boolean valid(ServerPlayer current) {
			return player == current && level == current.level() && !current.isRemoved();
		}

		void stopClock() {
			quickening = 0;
			if (player.getUUID().equals(clockOwner)) clockOwner = null;
		}

		void advanceClock() {
			var clock = clock(level);
			if (level.clockManager().getInstance(clock).isPaused()) {
				stopClock();
				return;
			}
			int elapsed = 240 - quickening;
			// Sample cumulative displacement. The moving sky gains exactly one day
			// per full channel, with no persistent rate override or world tick change.
			level.clockManager().addTicks(clock, displacement(elapsed + 1) - displacement(elapsed));
			if (elapsed % 4 == 0) {
				double t = (elapsed + 2) * Math.PI / 240;
				Vec3 base = player.position().add(0, 0.14, 0);
				double a = elapsed * 0.09;
				double r = 2.2 + Math.sin(t);
				Vec3 hand = base.add(r * Math.cos(a), 0.15, r * Math.sin(a));
				int ink = tint(darkClock);
				PowerFx.beam(level, base, hand, PowerFx.dust(ink, 0.65f), 8);
				PowerFx.spiral(level, hand, 0.24, 1.75, ink, 12, a);
				if (elapsed % 12 == 0) {
					PowerFx.rune(level, base, r, ink, 36, -a / 12);
					PowerFx.sound(level, base, SoundEvents.AMETHYST_BLOCK_CHIME, 0.42f, (float)(0.65 + Math.sin(t)));
				}
			}
			if (--quickening == 0) stopClock();
		}
	}

	private static int displacement(int tick) {
		double t = tick / 240.0;
		return (int) Math.round(24000 * (t - .65 * Math.sin(Math.TAU * t) / Math.TAU));
	}

	private static Holder<WorldClock> clock(ServerLevel level) {
		return level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
	}

	static int tint(boolean dark) {
		return dark ? 0x18191C : 0xFFD478;
	}

	static void note(ServerPlayer player, String text) {
		PowerMessages.overlay(player, Component.literal(text));
	}

	public static boolean cast(ServerPlayer player, String id, boolean dark) {
		if (!player.isAlive() || player.isSpectator() || player.isRemoved()) return false;
		UUID owner = player.getUUID();
		State previous = OWNERS.get(owner);
		if (previous != null && !previous.valid(player)) clear(owner);
		if (!OWNERS.containsKey(owner) && OWNERS.size() >= 64) return false;
		State state = OWNERS.computeIfAbsent(owner, ignored -> new State(player));
		boolean success = switch (id) {
			case "rewind" -> {
				if (player.isPassenger() || player.isVehicle()) yield false;
				if (state.mark != null) yield state.mark.retrace(player);
				if (!SafeDestinationResolver.validate(player, player.level(), player.position(), TravelKind.POWER).allowed()) {
					note(player, "Stand on clear, solid ground to bind the moment.");
					yield false;
				}
				state.mark = new TemporalMark(player, dark);
				yield true;
			}
			case "quickening" -> {
				if (state.quickening > 0) {
					state.stopClock();
					yield true;
				}
				if (clockOwner != null || state.level.dimension() != Level.OVERWORLD
						|| state.level.clockManager().getInstance(clock(state.level)).isPaused()) {
					note(player, "The Overworld clock is beyond your reach.");
					yield false;
				}
				clockOwner = owner;
				state.quickening = 240;
				state.darkClock = dark;
				PowerFx.sound(state.level, player.position(), SoundEvents.BEACON_ACTIVATE, 0.75f, 1.3f);
				note(player, "The hours bend. Cast again to release the sky.");
				yield true;
			}
			case "stillstride" -> {
				if (state.stride != null) {
					state.stride.close();
					state.stride = null;
					yield true;
				}
				state.stride = TemporalStride.start(player, dark);
				yield state.stride != null;
			}
			case "rewrite" -> {
				if (state.bloom != null) yield state.bloom.undo(player);
				state.bloom = RealityBloom.start(player, dark);
				yield state.bloom != null;
			}
			default -> false;
		};
		if (state.empty()) OWNERS.remove(owner);
		return success;
	}

	public static boolean active(ServerPlayer player, String id) {
		State state = OWNERS.get(player.getUUID());
		if (state == null || !state.valid(player)) return false;
		return switch (id) {
			case "rewind" -> state.mark != null;
			case "quickening" -> state.quickening > 0;
			case "stillstride" -> state.stride != null;
			case "rewrite" -> state.bloom != null;
			default -> false;
		};
	}

	public static boolean preventDeath(ServerPlayer player, DamageSource source) {
		if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)
				|| !active(player, "rewind") || AmethystDampening.isDampened(player)
				|| !GlobalTimeStopManager.mayAct(player) || EntityFreezeController.isFrozen(player)) return false;
		State state = OWNERS.get(player.getUUID());
		TemporalMark mark = state.mark;
		state.mark = null;
		return mark.restore(player);
	}

	public static boolean suspended(Entity entity) {
		return TemporalStride.suspended(entity);
	}

	public static void tick(MinecraftServer server) {
		if (OWNERS.isEmpty() || server.tickRateManager().isFrozen()) return;
		RealityBloom.beginTick();
		for (State state : List.copyOf(OWNERS.values())) {
			ServerPlayer player = state.player;
			UUID owner = player.getUUID();
			if (!state.valid(player) || !MagicUseGate.ongoingAllowed(player) || player.isSpectator()) {
				clear(owner);
				continue;
			}
			if (state.mark != null && !state.mark.tick(player)) state.mark = null;
			if (state.stride != null && !state.stride.tick()) {
				state.stride.close();
				state.stride = null;
			}
			if (state.quickening > 0) state.advanceClock();
			if (state.bloom != null && !state.bloom.tick(player)) state.bloom = null;
			if (state.empty()) OWNERS.remove(owner, state);
		}
	}

	public static void clear(UUID owner) {
		State state = OWNERS.remove(owner);
		if (state == null) return;
		state.stopClock();
		if (state.stride != null) state.stride.close();
	}

	public static void reset() {
		for (UUID owner : List.copyOf(OWNERS.keySet())) clear(owner);
		clockOwner = null;
	}
}
