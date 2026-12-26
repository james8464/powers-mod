package com.powers.power.rites;

import com.powers.PowersParticles;
import com.powers.fx.PowerFx;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Replays the caster and eligible nearby creatures. Inventory, XP, energy, potion durations and world edits never roll back. */
final class TemporalMark {
	private static final int LIMIT = 1200;
	private static final int INTERVAL = 4;
	private static final int REPLAY_TICKS = 16;
	private final List<Vec3> trail = new ArrayList<>();
	private final Vec3 anchor;
	private final List<MobMoment> witnesses;
	private final Vec3 velocity;
	private final float yaw;
	private final float pitch;
	private final float health;
	private final int food;
	private final float saturation;
	private final int air;
	private final int fire;
	private final int ink;
	private final boolean dark;
	private int age;
	private int replay;
	private int cursor;

	TemporalMark(ServerPlayer player, boolean dark) {
		this.dark = dark;
		ink = TemporalRites.tint(dark);
		anchor = player.position();
		velocity = player.getDeltaMovement();
		yaw = player.getYRot();
		pitch = player.getXRot();
		health = player.getHealth();
		food = player.getFoodData().getFoodLevel();
		saturation = player.getFoodData().getSaturationLevel();
		air = player.getAirSupply();
		fire = player.getRemainingFireTicks();
		trail.add(anchor);
		witnesses = MobMoment.capture(player);
		PowerFx.eventRune(player.level(), anchor, 2.4, ink, 42, 0);
		PowerFx.sound(player.level(), anchor, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.55f, 1.5f);
		TemporalRites.note(player, "Moment bound for 60 seconds. Cast again to rewind.");
	}

	boolean retrace(ServerPlayer player) {
		if (replay > 0 || !safe(player, anchor)) {
			if (replay == 0) TemporalRites.note(player, "Your mark is blocked or too far away.");
			return false;
		}
		if (player.position().distanceToSqr(trail.getLast()) > .05) trail.add(player.position());
		replay = Math.min(REPLAY_TICKS, trail.size());
		cursor = trail.size();
		PowerFx.sound(player.level(), player.position(), SoundEvents.BEACON_DEACTIVATE, 0.75f, 1.65f);
		return true;
	}

	boolean tick(ServerPlayer player) {
		if (replay > 0) {
			if (player.isPassenger() || player.isVehicle()) return false;
			cursor = cursor * (replay - 1) / replay;
			if (--replay == 0) {
				if (!restore(player)) TemporalRites.note(player, "The way back closed.");
				return false;
			}
			Vec3 sample = trail.get(cursor);
			// Echoes show the path even over unsupported ground. Only teleport to valid, loaded samples.
			if ((replay & 1) == 0 && LoadedChunks.contains(player.level(), BlockPos.containing(sample))) {
				Vec3 spark = sample.add(0, 1, 0);
				PowerFx.spiral(player.level(), sample, .44, 1.74, dark ? 0x151516 : 0x8EFFF2, 15, replay * .52);
				PowerFx.burst(player.level(), spark, dark ? PowersParticles.ECLIPSE : PowersParticles.RIBBON, 8, .36, .04);
			}
			if (safe(player, sample)) step(player, sample, player.getYRot(), player.getXRot());
			return true;
		}
		if (++age >= LIMIT) {
			TemporalRites.note(player, "The bound moment has passed.");
			return false;
		}
		if (age % INTERVAL == 0 && player.position().distanceToSqr(trail.getLast()) > 0.05) {
			trail.add(player.position());
		}
		if (age % 10 == 0 && LoadedChunks.contains(player.level(), BlockPos.containing(anchor))) {
			double phase = -age * Math.PI / 120;
			Vec3 center = anchor.add(0, 0.1, 0);
			PowerFx.rune(player.level(), center, 1.35, ink, 24, phase / 6);
			if (age % 20 == 0) {
				PowerFx.spiral(player.level(), center, .58, 2.15, dark ? 0x0D0E0F : 0x89FEE3, 22, phase);
			}
			PowerFx.beam(player.level(), center, center.add(Math.sin(phase), 0, Math.cos(phase)),
					PowerFx.dust(dark ? 0x494949 : 0xF4FFFF, 0.7f), 7);
		}
		if (age >= LIMIT - 100 && age % 20 == 0) {
			PowerFx.sound(player.level(), player.position(), SoundEvents.AMETHYST_BLOCK_CHIME,
					0.45f, 0.65f + (LIMIT - age) * 0.01f);
			TemporalRites.note(player, "Rewind · " + ((LIMIT - age) / 20) + "s");
		}
		return true;
	}

	private boolean safe(ServerPlayer player, Vec3 destination) {
		return SafeDestinationResolver.validate(player, player.level(), destination, TravelKind.POWER).allowed();
	}

	private boolean step(ServerPlayer player, Vec3 destination, float yRot, float xRot) {
		Vec3 start = player.position();
		if (!player.teleportTo(player.level(), destination.x, destination.y, destination.z, Set.of(), yRot, xRot, false))
			return false;
		player.resetFallDistance();
		if (start.distanceToSqr(destination) < 1024) {
			PowerFx.beam(player.level(), start.add(0, 1, 0), destination.add(0, 1, 0), PowerFx.dust(ink, 0.9f), 12);
		}
		PowerFx.burst(player.level(), start.add(0, 1, 0), dark ? PowersParticles.ECLIPSE : PowersParticles.FRACTURE, 6, 0.42, 0.02);
		return true;
	}

	boolean restore(ServerPlayer player) {
		if (player.isPassenger() || player.isVehicle() || !safe(player, anchor)) return false;
		if (!step(player, anchor, yaw, pitch)) return false;
		player.setHealth(Math.min(health, player.getMaxHealth()));
		player.getFoodData().setFoodLevel(food);
		player.getFoodData().setSaturation(saturation);
		player.setAirSupply(air);
		player.setRemainingFireTicks(fire);
		player.setDeltaMovement(velocity);
		player.syncVelocity = true;
		player.setInvulnerableTime(20);
		for (var witness : witnesses) witness.rewind(player, ink);
		PowerFx.eventSpiral(player.level(), anchor, 1.65, 2.6, ink, 42, Math.PI);
		PowerFx.eventRune(player.level(), anchor, 2.6, ink, 42, Math.PI);
		PowerFx.sound(player.level(), anchor, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.7f, 1.8f);
		TemporalRites.note(player, "The moment returns.");
		return true;
	}
}
