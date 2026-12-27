package com.powers.companion;

import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowPowerCatalogue;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.entity.CombatCombinations;
import com.powers.entity.PlayerLikeTarget;
import com.powers.network.NamedLivingTargetIndex;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.UUID;

/** A single owner-local watch. No chunk tickets, saved locations of players or cross-world pursuit. */
final class ShadowWatch {
	private final ResourceKey<Level> dimension;
	private final UUID body;
	private final UUID quarry;
	private final Vec3 post;
	private final String name;
	private final int started;
	private final boolean defend;
	private boolean walking;
	private int nextCheck;
	private int nextReport;
	private Vec3 lastReport;

	private ShadowWatch(PrivateCompanionSession session, int tick, UUID quarry,
			Vec3 post, String name, boolean defend) {
		this.dimension = session.body.level().dimension();
		this.body = session.body.getUUID();
		this.quarry = quarry;
		this.post = post;
		this.name = name;
		this.started = tick;
		this.nextCheck = tick;
		this.nextReport = tick;
		this.defend = defend;
		this.walking = quarry == null && session.body.distanceToSqr(post) > 4;
	}

	static boolean busy(ShadowCompanionEntity body) {
		var session = PrivateCompanionManager.session(body.ownerId());
		return session != null && session.body == body && session.watch != null;
	}

	boolean walking() { return walking; }

	static void cancel(PrivateCompanionSession session) {
		if (session == null || session.watch == null) return;
		session.watch = null;
		session.body.getNavigation().stop();
	}

	private static String reject(PrivateCompanionSession session, String reason) {
		if (session != null) session.orders = null;
		return reason;
	}

	static String begin(ServerPlayer owner, PrivateCompanionSession session, String subject, boolean defend) {
		if (session == null || session.body == null || !session.body.isAlive() || session.body.level() != owner.level())
			return reject(session, "I can’t reach you from here.");
		var body = session.body;
		if (ShadowMagicState.blockedNow(owner, body)) return reject(session, ShadowBattleMemory.suppression(owner));
		int now = owner.level().getServer().getTickCount();
		if (subject.startsWith("track:")) {
			var found = NamedLivingTargetIndex.resolve(owner.level().getServer(), subject.substring(6));
			if (!(found.target() instanceof ServerPlayer player) || !inReach(owner, body, player))
				return reject(session, "No clear trail. I need a nearby player with locator consent.");
			body.orderAttack(null);
			body.getNavigation().stop();
			var watch = new ShadowWatch(session, now, player.getUUID(), null, player.getScoreboardName(), false);
			session.watch = watch;
			watch.lastReport = player.position();
			watch.nextReport = now + 100;
			return "I have " + watch.name + ". " + ShadowSenses.bearing(body, player.position())
					+ " I’ll tell you when they move.";
		}
		Vec3 mark;
		String label;
		if (defend && subject.matches("here|this (?:place|village|spot|area|position)|our position|there|it")) {
			mark = subject.equals("there") || subject.equals("it") || body.distanceToSqr(owner) <= 16 ? body.position() : owner.position();
			label = BlockPos.containing(mark).toShortString();
		} else {
			var place = ShadowCompanionStore.get(owner).places().find(subject).orElse(null);
			if (place == null) return reject(session, "I don’t know that place. Mark it for me first.");
			if (!owner.level().dimension().identifier().toString().equals(place.dimension()))
				return reject(session, "That mark lies in another realm.");
			mark = Vec3.atBottomCenterOf(place.position());
			label = place.name();
		}
		if (!ShadowSenses.observable(owner, BlockPos.containing(mark), null))
			return reject(session, "That ground is sealed against me.");
		if (body.distanceToSqr(mark) > ShadowPlaceNavigationRules.MAX_DISTANCE_SQUARED
				|| body.distanceToSqr(mark) > 4 && !ShadowSenses.loaded(owner.level(), body.position(), mark))
			return reject(session, "I can’t feel the whole path. Bring me closer to " + label + ".");
		body.orderAttack(null);
		body.getNavigation().stop();
		var watch = new ShadowWatch(session, now, null, mark, label, defend);
		if (watch.walking && !body.getNavigation().moveTo(mark.x, mark.y, mark.z, 1.15))
			return reject(session, "The path to " + label + " is blocked.");
		session.watch = watch;
		if (!watch.walking && !defend) watch.arrived(owner, session);
		if (defend && !watch.walking) return "I will guard it. Any monsters that come close are mine.";
		return watch.status(owner, session);
	}

	private static boolean inReach(ServerPlayer owner, ShadowCompanionEntity body, ServerPlayer player) {
		return player != owner && player.isAlive() && !player.isRemoved() && player.level() == body.level()
				&& body.distanceToSqr(player) <= 32 * 32 && owner.distanceToSqr(player) <= 64 * 64
				&& ShadowSenses.loaded(owner.level(), body.position(), player.position())
				&& ShadowSenses.observable(owner, player);
	}

	String status(ServerPlayer owner, PrivateCompanionSession session) {
		if (quarry == null) return walking ? "I’m making for " + name + "."
				: defend ? "I’m watching " + name + ". Any monsters that come close are mine." : "I’m at " + name + ".";
		var player = owner.level().getServer().getPlayerList().getPlayer(quarry);
		return player != null && session.body.level() == owner.level() && inReach(owner, session.body, player)
				? name + " is still in reach. " + ShadowSenses.bearing(session.body, player.position())
				: "I’ve lost the trail.";
	}

	private void arrived(ServerPlayer owner, PrivateCompanionSession session) {
		walking = false;
		session.body.getNavigation().stop();
		if (!defend) {
			session.watch = null;
			ShadowCompanionStore.update(owner, state -> state.withStance(ShadowStance.STAY));
		}
	}

	private static void end(ServerPlayer owner, PrivateCompanionSession session, String line) {
		cancel(session);
		session.orders = null;
		ShadowCompanionMessaging.replyPrivate(owner, line);
	}

	void tick(ServerPlayer owner, PrivateCompanionSession session, int now) {
		var shadow = session.body;
		if (dimension != owner.level().dimension() || shadow.level() != owner.level()
				|| !body.equals(shadow.getUUID()) || ShadowMagicState.actionsSuppressed(shadow)) {
			end(owner, session, "The bond broke. I’ve abandoned the watch.");
			return;
		}
		if (now - nextCheck < 0) return;
		nextCheck = now + (walking ? 5 : 20);
		if (quarry != null) {
			follow(owner, session, now);
			return;
		}
		if (!LoadedChunks.contains(owner.level(), BlockPos.containing(post))
				|| !ShadowSenses.observable(owner, BlockPos.containing(post), null)) {
			end(owner, session, "I can’t reach " + name + " any longer.");
			return;
		}
		if (walking) {
			if (shadow.distanceToSqr(post) <= 4) {
				arrived(owner, session);
				ShadowCompanionMessaging.replyPrivate(owner, status(owner, session));
			} else if (shadow.getNavigation().isDone() || now - started >= 500) {
				end(owner, session, "The path to " + name + " broke off. I’ve stopped here.");
			}
			return;
		}
		if (now - started >= 6000 || shadow.distanceToSqr(post) > 16 * 16) {
			end(owner, session, "My watch at " + name + " has ended.");
			return;
		}
		guard(owner, session, now);
	}

	private void follow(ServerPlayer owner, PrivateCompanionSession session, int now) {
		var shadow = session.body;
		var player = owner.level().getServer().getPlayerList().getPlayer(quarry);
		if (player == null || !inReach(owner, shadow, player) || now - started >= 1800) {
			end(owner, session, "I’ve broken off the pursuit.");
			return;
		}
		if (shadow.distanceToSqr(player) > 6 * 6) {
			if (!shadow.getNavigation().moveTo(player, 1.15)) {
				end(owner, session, "They’ve slipped beyond my reach.");
				return;
			}
		} else shadow.getNavigation().stop();
		if (now - nextReport >= 0 && player.distanceToSqr(lastReport) >= 8 * 8) {
			String course = player.getY() < lastReport.y - 4 ? " went down." :
					player.getY() > lastReport.y + 4 ? " climbed higher." : " moved.";
			lastReport = player.position();
			nextReport = now + 100;
			ShadowCompanionMessaging.replyPrivate(owner, name + course + " " + ShadowSenses.bearing(shadow, lastReport));
		}
	}

	private void guard(ServerPlayer owner, PrivateCompanionSession session, int now) {
		var shadow = session.body;
		if (shadow.distanceToSqr(post) > 4 && shadow.getNavigation().isDone()) {
			if (!ShadowSenses.loaded(owner.level(), shadow.position(), post)
					|| !shadow.getNavigation().moveTo(post.x, post.y, post.z, 1.15)) {
				end(owner, session, "I’ve been driven off " + name + ".");
				return;
			}
		}
		var threats = BoundedEntityCandidates.living(owner.level(), AABB.ofSize(post, 24, 20, 24), 32,
				e -> e instanceof Enemy && !(e instanceof PlayerLikeTarget) && e.distanceToSqr(post) <= 144
						&& ShadowCombatController.opponent(owner, shadow, e) && ShadowSenses.observable(owner, e)
						&& ShadowSenses.loaded(owner.level(), shadow.position(), e.position()) && shadow.hasLineOfSight(e),
				Comparator.comparingDouble(e -> e.distanceToSqr(post)));
		if (threats.isEmpty()) return;
		LivingEntity enemy = threats.getFirst();
		String id = CombatCombinations.chilled(enemy) ? "energy_beam" : "ice_manipulation";
		var spell = ShadowPowerCatalogue.find(id);
		var result = ShadowPowerExecutor.execute(owner.level(), shadow, enemy, spell,
				new ShadowPowerExecutor.ExecutionContext(owner, false, now));
		if (result.success()) session.battle.cast(spell, now);
		if (now - nextReport < 0) return;
		nextReport = now + 200;
		String kind = enemy.getType().getDescription().getString();
		String outcome = !result.success() ? "My shot failed." : enemy.isAlive() ? "It’s still standing." : "It fell.";
		ShadowCompanionMessaging.replyPrivate(owner, kind + " at " + name + ". " + outcome);
	}
}
