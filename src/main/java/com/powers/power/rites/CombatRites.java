package com.powers.power.rites;

import com.powers.PowerStatusEffects;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.magic.participant.MagicParticipants;
import com.powers.player.PlayerPowers;
import com.powers.power.ToggleKeyRules;
import com.powers.power.MagicUseGate;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.FlightAbility;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One sustained combat rite per bearer. No runtime changes to a grabbed entity's AI or gravity flags. */
public final class CombatRites {
	private static final Map<UUID, Channel> CHANNELS = new LinkedHashMap<>();
	private static final FlightAbility FLIGHT = new FlightAbility();

	private CombatRites() {}

	private static final class Channel {
		final ServerPlayer player;
		final ServerLevel level;
		final String id;
		final boolean dark;
		final UUID target;
		final int life;
		int age, dive, cuts, nextBurn;
		float lastPitch, lastYaw;
		double reach = 4.5;

		Channel(ServerPlayer owner, String id, boolean dark, LivingEntity target, int life) {
			player = owner;
			level = (ServerLevel) owner.level();
			this.id = id;
			this.dark = dark;
			this.target = target == null ? null : target.getUUID();
			this.life = life;
		}

		boolean valid() {
			return player.level() == level && !player.isSpectator() && MagicUseGate.ongoingAllowed(player);
		}

		LivingEntity held() {
			if (!(level.getEntity(target) instanceof LivingEntity held)
					|| held.distanceToSqr(player) > 32 * 32 || !player.hasLineOfSight(held)
					|| !CombatImpact.allowed(player, held) || !movable(player, held)) return null;
			return held;
		}

		void fly() {
			if (!player.getAbilities().mayfly) FLIGHT.tickActive(player, PlayerPowers.get(player));
		}

		void release() {
			if (!id.equals("stormheart")) return;
			var data = PlayerPowers.get(player);
			if (data.flightSnapshot() < 0 || ToggleKeyRules.anyOwnsAbility(data.getActiveToggles(), FLIGHT.id())) return;
			FlightAbility.restore(player);
			if (!player.getAbilities().mayfly && !player.onGround() && player.isAlive() && !player.isRemoved()) {
				player.addEffect(PowerStatusEffects.hidden(MobEffects.SLOW_FALLING, 100, 0, true, false));
			}
		}
	}

	public static boolean active(ServerPlayer player, String id) {
		Channel channel = CHANNELS.get(player.getUUID());
		return channel != null && channel.id.equals(id) && channel.player == player;
	}

	/** The client never names a target. Both mouse controls operate on the paid server channel. */
	private static Channel grip(ServerPlayer player) {
		if (!active(player, "grip")) return null;
		var channel = CHANNELS.get(player.getUUID());
		if (channel.valid() && MagicUseGate.passes(player, false, "telekinesis")) return channel;
		clear(player.getUUID());
		return null;
	}

	public static boolean adjustGrip(ServerPlayer player, int delta) {
		if (delta != 1 && delta != -1) return false;
		var channel = grip(player);
		if (channel == null) return false;
		if (channel.held() == null) {
			clear(player.getUUID());
			return false;
		}
		channel.reach = Math.clamp(channel.reach + delta, 2, 12);
		return true;
	}

	public static boolean finishGrip(ServerPlayer player, boolean rend) {
		var channel = grip(player);
		if (channel == null) return false;
		return releaseGrip(channel, rend ? CombatImpact.Finish.REND : CombatImpact.Finish.CRUSH);
	}

	private static boolean releaseGrip(Channel channel, CombatImpact.Finish finish) {
		ServerPlayer player = channel.player;
		LivingEntity held = channel.held();
		clear(player.getUUID());
		if (held == null || !PowerProtection.mayForceMove(player, held)) return false;
		CastPalette.run(channel.dark, () -> CombatImpact.release(player, held, channel.dark, finish));
		return true;
	}

	public static boolean cast(ServerPlayer player, String id, boolean dark) {
		if (!MagicUseGate.ongoingAllowed(player) || player.isSpectator()) return false;
		if (active(player, id)) {
			var channel = CHANNELS.get(player.getUUID());
			if (!channel.valid()) {
				clear(player.getUUID());
				return false;
			}
			if (id.equals("stormheart") && !player.isShiftKeyDown()) {
				if (channel.dive != 0) return false;
				channel.dive = 1;
				player.getAbilities().flying = false;
				player.onUpdateAbilities();
				CombatImpact.channel(player, CombatCue.Kind.DIVE, player.position(), player, channel.dark);
				dive(player);
				return true;
			}
			if (id.equals("grip")) return releaseGrip(channel, player.isShiftKeyDown() ? CombatImpact.Finish.CRUSH
					: player.isSprinting() ? CombatImpact.Finish.REND : CombatImpact.Finish.THROW);
			clear(player.getUUID());
			return true;
		}
		if (id.equals("sunder") || id.equals("effigy")) {
			return CombatImpact.unmake(player, id.equals("effigy"), dark);
		}
		if (CHANNELS.size() >= 64 && !CHANNELS.containsKey(player.getUUID())) return false;
		LivingEntity target = null;
		int life = 120;
		switch (id) {
			case "grip" -> {
				target = CombatImpact.aim(player, 30);
				// This continuous pull is for mobs. Never bill a player consent override on every tick.
				if (target == null || !movable(player, target) || !PowerProtection.mayForceMove(player, target)) return false;
				life = ControlResistance.adjustDuration(life, ControlResistance.outcome(target));
				if (life == 0) return false;
			}
			case "stormheart" -> life = 300;
			case "gaze" -> { }
			default -> { return false; }
		}
		clear(player.getUUID());
		var channel = new Channel(player, id, dark, target, life);
		CHANNELS.put(player.getUUID(), channel);
		if (id.equals("stormheart")) {
			channel.fly();
			CombatImpact.channel(player, CombatCue.Kind.SKY, player.position(), player, dark);
			player.getAbilities().flying = true;
			player.onUpdateAbilities();
			PowerFx.sound(channel.level, player.position(), SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7f, 1.55f);
		}
		PowerFx.sound(channel.level, player.position(), SoundEvents.BEACON_ACTIVATE, 0.65f, dark ? 0.55f : 1.45f);
		return true;
	}

	private static boolean movable(ServerPlayer player, LivingEntity target) {
		ServerLevel level = (ServerLevel) player.level();
		return !(target instanceof ServerPlayer)
				&& MagicParticipants.resolve(target).map(p -> p.consentAuthority().permitsAutomatedTarget()).orElse(true)
				&& ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) == null
				&& !SpellFieldManager.blocksForcedMovement(level, target, player.getUUID());
	}

	public static void tick(MinecraftServer server) {
		if (CHANNELS.isEmpty()) return;
		// Death and dimension callbacks during a hit may synchronously remove a different channel.
		for (var channel : List.copyOf(CHANNELS.values())) {
			UUID id = channel.player.getUUID();
			if (CHANNELS.get(id) != channel) continue;
			if (server.getPlayerList().getPlayer(id) != channel.player || !channel.valid()
					|| channel.age >= channel.life && channel.dive == 0) {
				clear(id);
				continue;
			}
			CastPalette.run(channel.dark, () -> advance(channel));
		}
	}

	private static void advance(Channel c) {
		ServerPlayer player = c.player;
		int age = c.age++;
		switch (c.id) {
			case "gaze" -> {
				// Refresh every server tick while sweeping, every other tick when perfectly still.
				if ((age & 1) == 1 && age != c.nextBurn && player.getXRot() == c.lastPitch
						&& player.getYRot() == c.lastYaw) return;
				c.lastPitch = player.getXRot();
				c.lastYaw = player.getYRot();
				var result = CombatImpact.gaze(player, c.dark, age, c.cuts, age >= c.nextBurn);
				c.cuts += result.cuts();
				if (result.spentBeat()) c.nextBurn = age + 10;
			}
			case "grip" -> {
				LivingEntity held = c.held();
				if (held == null || !PowerProtection.mayForceMove(player, held)) {
					clear(player.getUUID());
					return;
				}
				var grip = player.getEyePosition().add(player.getLookAngle().scale(c.reach));
				var center = held.getBoundingBox().getCenter();
				Vec3 pull = grip.subtract(center).scale(.38);
				if (pull.lengthSqr() > 2.25) pull = pull.normalize().scale(1.5);
				held.setDeltaMovement(ControlResistance.adjustImpulse(pull.add(0, .08, 0), ControlResistance.outcome(held)));
				held.syncVelocity = true;
				if (age % 3 == 0) CombatImpact.channel(player, CombatCue.Kind.GRIP, center, held, c.dark);
				if (age % 28 == 0) PowerFx.sound(c.level, center, SoundEvents.AMETHYST_BLOCK_RESONATE, .55f, .52f);
			}
			case "stormheart" -> {
				if (c.dive != 0) {
					player.resetFallDistance();
					if (player.onGround() || player.isInWater()) {
						clear(player.getUUID());
						CombatImpact.land(player, c.dark);
					} else if (c.dive++ > 45) clear(player.getUUID());
					else {
						if (c.dive % 2 == 0) CombatImpact.channel(player, CombatCue.Kind.DIVE, player.position(), player, c.dark);
						dive(player);
					}
					return;
				}
				c.fly();
				if (age % 5 == 0) CombatImpact.channel(player, CombatCue.Kind.STORM, player.position(), player, c.dark);
				if (age % 14 == 0)
					CombatImpact.discharge(player, c.dark, age);
			}
		}
	}

	private static void dive(ServerPlayer player) {
		Vec3 aim = player.getLookAngle();
		player.setDeltaMovement(aim.x * .68, -2.25, aim.z * .68);
		player.syncVelocity = true;
		player.resetFallDistance();
		PowerFx.beam((ServerLevel) player.level(), player.position(), player.position().add(0, 3, 0),
				net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, 12);
	}

	public static void clear(UUID id) {
		var old = CHANNELS.remove(id);
		if (old != null) old.release();
	}

	public static void reset() {
		for (var channel : List.copyOf(CHANNELS.values())) channel.release();
		CHANNELS.clear();
	}
}
