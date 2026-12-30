package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.MindSessionManager;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.realm.KingdomAnswers;
import com.powers.realm.RealmHeraldCourtRules;
import com.powers.spell.SpellFieldManager;
import com.powers.testing.TestingOverrides;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** A single volley hangs in place long enough to dodge. Only tracking clients see a
 * zero velocity. The real shot retains its exact motion, shooter and save data. */
final class LastBell {
	private static final Identifier POWER = PowersMod.id("telekinesis");
	private static final int RANGE = 12, DURATION = 30, MAX_SHOTS = 8, MAX_VOLLEYS = 32;
	private static final Map<UUID, Volley> ACTIVE = new HashMap<>();
	private static final Set<Projectile> HELD = Collections.newSetFromMap(new IdentityHashMap<>());

	private record Flight(Projectile shot, Entity owner, Vec3 position, Vec3 velocity) {
		boolean unchanged(ServerLevel level) {
			return shot.level() == level && !shot.isRemoved() && shot.isAlive() && shot.getOwner() == owner
					&& shot.position().equals(position) && shot.getDeltaMovement().equals(velocity);
		}
	}

	private record Volley(ServerPlayer caster, CastSource source, int end, List<Flight> flights) {}

	private LastBell() {}

	static boolean suspended(Projectile shot) {
		return !HELD.isEmpty() && HELD.contains(shot);
	}

	static boolean ringing(ServerPlayer player) {
		return ACTIVE.containsKey(player.getUUID());
	}

	static boolean ring(ServerPlayer caster) {
		var stone = caster.getOffhandItem();
		boolean testing = TestingOverrides.cooldownsDisabled(caster.getUUID());
		if (ringing(caster) || !testing && caster.getCooldowns().isOnCooldown(stone)) return notice(caster, "bell_wait");
		if (ACTIVE.size() >= MAX_VOLLEYS || !ready(caster)) return notice(caster, "bell_closed");

		var shots = HorizonProjectiles.nearby(caster, caster.getBoundingBox().inflate(RANGE));
		if (shots.isEmpty()) return notice(caster, "bell_empty");
		shots.removeIf(shot -> caster.distanceToSqr(shot) > RANGE * RANGE || !reachable(caster, shot));
		var selected = new ArrayList<Projectile>(MAX_SHOTS);
		for (var shot : shots) {
			if (incoming(caster, shot)) selected.add(shot);
			if (selected.size() == MAX_SHOTS) break;
		}
		var ally = shareVolley(caster, shots, selected);
		if (!qualifies(selected)) return notice(caster, "bell_empty");
		var flights = new ArrayList<Flight>(selected.size());
		for (var shot : selected) {
			flights.add(new Flight(shot, shot.getOwner(), shot.position(), shot.getDeltaMovement()));
		}

		int end = caster.level().getServer().getTickCount() + DURATION;
		ACTIVE.put(caster.getUUID(), new Volley(caster, CastScalingContext.currentSource(), end, flights));
		for (var flight : flights) {
			HELD.add(flight.shot);
			sync(flight.shot, true);
			PowerFx.clarityBurst(caster.level(), flight.position, PowerFx.dust(0xFFBC38, .78F), 5, .18, .015);
		}
		if (!testing) caster.getCooldowns().addCooldown(stone, RealmHeraldCourtRules.CRYSTAL_PARRY_TICKS);
		PowerFx.sound(caster.level(), caster.getEyePosition(), SoundEvents.BELL_BLOCK, .65F, 1.18F);
		notice(caster, "last_bell");
		if (ally != null) notice(ally, "last_bell");
		return true;
	}

	private static boolean ready(ServerPlayer p) {
		return !p.isSpectator() && !p.isSleeping() && MagicUseGate.ongoingAllowed(p)
				&& !MindSessionManager.blocksOrdinaryMagic(p.getUUID()) && !AmethystDampening.blocksPowerImpact(p)
				&& !GlobalTimeStopManager.isStopped(p.level().getServer())
				&& !PowerProtection.isSafeZone(p.level(), p.position())
				&& PowerProtection.mayRitual(p, p.level(), p.blockPosition());
	}

	private static boolean reachable(ServerPlayer caster, Projectile shot) {
		return caster.distanceToSqr(shot) <= 20 * 20 && TelekinesisAbility.canRedirect(caster, shot)
				&& LoadedChunks.insideWorld(caster.level(), new AABB(caster.getEyePosition(), shot.position()))
				&& TelekinesisAbility.visible(caster, shot.position());
	}

	private static boolean qualifies(List<Projectile> shots) {
		return shots.size() >= 2 || !shots.isEmpty() && shots.getFirst() instanceof Fireball;
	}

	// Each missile counts once. A lone arrow aimed at a nearer ally must not
	// prevent a rescue farther away, or combine with a third person's arrow.
	private static ServerPlayer shareVolley(ServerPlayer caster, List<Projectile> shots, List<Projectile> selected) {
		if (selected.size() == MAX_SHOTS || shots.size() == selected.size()) return null;
		shots.removeAll(selected);
		var candidates = BoundedEntityCandidates.ofClass(caster.level(), ServerPlayer.class, caster.getBoundingBox().inflate(6), 8,
				p -> p != caster && p.distanceToSqr(caster) <= 36 && !p.isCreative()
						&& KingdomAnswers.acceptsRescue(caster, p) && ready(p)
						&& LoadedChunks.insideWorld(caster.level(), new AABB(caster.getEyePosition(), p.getEyePosition()))
						&& TelekinesisAbility.visible(caster, p.getEyePosition())
						&& PowerProtection.mayRitual(caster, caster.level(), p.blockPosition()));
		candidates.sort(Comparator.comparingDouble((ServerPlayer p) -> caster.distanceToSqr(p))
				.thenComparing(ServerPlayer::getUUID));
		for (var ally : candidates) {
			var extra = shots.stream().filter(shot -> incoming(ally, shot)).limit(MAX_SHOTS - selected.size()).toList();
			if (extra.isEmpty() || selected.isEmpty() && !qualifies(extra)) continue;
			selected.addAll(extra);
			return ally;
		}
		return null;
	}

	private static boolean incoming(ServerPlayer defender, Projectile shot) {
		var start = shot.position();
		var velocity = shot.getDeltaMovement();
		var body = defender.getBoundingBox().inflate(.15 + shot.getBbWidth() * .5);
		if (velocity.dot(body.getCenter().subtract(start)) <= 0
				|| !body.contains(start) && body.clip(start, start.add(velocity.scale(20))).isEmpty()) return false;
		var shooter = shot.getOwner();
		return shooter != defender && (shooter == null || !shooter.isAlliedTo(defender))
				&& !SpellFieldManager.isSanctuaryProtected(defender.level(), defender)
				&& PowerProtection.mayPowerDamage(shooter, defender)
				&& LoadedChunks.insideWorld(defender.level(), new AABB(defender.getEyePosition(), start))
				&& TelekinesisAbility.visible(defender, start);
	}

	static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		int now = server.getTickCount();
		for (var it = ACTIVE.values().iterator(); it.hasNext();) {
			var volley = it.next();
			var p = volley.caster;
			int left = volley.end - now;
			if (left <= 0 || server.getPlayerList().getPlayer(p.getUUID()) != p || !ready(p)
					|| !ServerCastLifecycle.mayContinue(p, volley.source, POWER)) {
				it.remove();
				volley.flights.forEach(LastBell::release);
				continue;
			}
			volley.flights.removeIf(flight -> {
				Projectile shot = flight.shot;
				if (!flight.unchanged(p.level()) || left % 3 == 0 && (!reachable(p, shot)
						|| !PowerProtection.mayRitual(p, p.level(), shot.blockPosition())
						|| AmethystDampening.isDampenedAt(p.level(), shot.blockPosition()))) {
					release(flight);
					return true;
				}
				if (left % 3 == 0) sync(shot, true);
				if (left == 6) PowerFx.clarityBurst(p.level(), flight.position, PowerFx.dust(0x282024, .72F), 4, .2, .02);
				return false;
			});
			if (volley.flights.isEmpty()) it.remove();
		}
	}

	private static void sync(Projectile shot, boolean held) {
		if (!(shot.level() instanceof ServerLevel level) || shot.isRemoved()) return;
		var chunks = level.getChunkSource();
		chunks.sendToTrackingPlayers(shot, ClientboundEntityPositionSyncPacket.of(shot));
		chunks.sendToTrackingPlayers(shot, new ClientboundSetEntityMotionPacket(shot.getId(),
				held ? Vec3.ZERO : shot.getDeltaMovement()));
	}

	private static void release(Flight flight) {
		if (HELD.remove(flight.shot)) sync(flight.shot, false);
	}

	static void clear(UUID owner) {
		var volley = ACTIVE.remove(owner);
		if (volley != null) volley.flights.forEach(LastBell::release);
	}

	static void clearAll() {
		ACTIVE.values().forEach(volley -> volley.flights.forEach(LastBell::release));
		ACTIVE.clear();
		HELD.clear();
	}

	private static boolean notice(ServerPlayer p, String suffix) {
		p.sendSystemMessage(Component.translatable("ability.powers.telekinesis." + suffix).withColor(0xFFC46B), true);
		return false;
	}
}
