package com.powers.companion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;

/** Owner-local target identities. No entity references, searches after acceptance or world tickets. */
final class ShadowHunt {
	private final ArrayDeque<UUID> pending = new ArrayDeque<>();
	private List<UUID> marked = List.of();
	private long marksUntil;
	private long nextCue;
	private boolean awaitingOrder;
	private long deadline;
	private long reportUntil;
	private int total;
	private int fallen;
	private int lost;
	private int unseen;
	private boolean group;
	private String lastReport = "";

	boolean active() {
		return !pending.isEmpty();
	}

	boolean preview(long now) {
		return awaitingOrder && now < marksUntil && !active();
	}

	void cancel() {
		awaitingOrder = false;
		pending.clear();
		marked = List.of();
	}

	// Recall ends pursuit, but the owner can still ask what happened. Only a new
	// target request replaces the subject of those questions, even if it fails.
	private void forgetReport() {
		lastReport = "";
		reportUntil = 0;
	}

	String mark(ServerPlayer owner, ShadowCompanionEntity body, String description, long now) {
		forgetReport();
		var query = ShadowQuarry.parse(description);
		if (query == null) query = ShadowQuarry.parse(description + " in my sight");
		// Even a failed search owns "them". It must not fall back to an older mark.
		awaitingOrder = true;
		marksUntil = now + 400;
		marked = List.of();
		if (query == null || !query.valid()) return "Give me between one and twelve marks.";
		var targets = query.select(owner, body);
		if (targets.isEmpty()) return "I see none of those in your sightline.";
		if (!ShadowMagicState.actionsSuppressed(body)) targets.forEach(target -> cue(owner, target));
		nextCue = now + 15;
		marked = targets.stream().map(LivingEntity::getUUID).toList();
		return switch (targets.size()) {
			case 1 -> "I’ve got that one in my sights. Just say the word.";
			case 2 -> "I see both of them. Say the word and I’ll cut them down.";
			default -> "I count " + targets.size() + ". I’ll remember their faces. Say when.";
		};
	}

	private static void cue(ServerPlayer owner, LivingEntity target) {
		com.powers.fx.PowerFx.sighting(owner, target.position().add(0, target.getBbHeight() + .38, 0));
	}

	/** Resolve every identity now. A missed mark is never replaced by a new arrival. */
	ShadowOrderTarget begin(ServerPlayer owner, PrivateCompanionSession session, ShadowRequest request) {
		forgetReport();
		var body = session.body;
		long now = owner.level().getServer().getTickCount();
		boolean attack = request.kind() == ShadowRequest.Kind.ATTACK;
		boolean useMarks = attack && awaitingOrder && request.original().toLowerCase(java.util.Locale.ROOT)
				.matches(".*\\b(?:them|those|those ones|the marks|the marked (?:mobs|ones))(?: (?:with|using) (?:your |the )?darkness)?(?: now| please)?[.!?]*");
		List<UUID> ids;
		LivingEntity first;
		ShadowQuarry query = attack && !useMarks ? ShadowQuarry.parse(request.subject()) : null;
		if ((useMarks || query != null) && ShadowMagicState.blockedNow(owner, body))
			return new ShadowOrderTarget(null, "amethyst_suppressed");
		if (useMarks) {
			var marks = marked;
			marked = List.of();
			if (now >= marksUntil) return new ShadowOrderTarget(null, "lost_mark");
			var targets = marks.stream().map(owner.level()::getEntity).filter(LivingEntity.class::isInstance)
					.map(LivingEntity.class::cast).filter(e -> ShadowQuarry.wild(e) && ShadowSenses.observable(owner, e)
							&& ShadowOrderTarget.checked(owner, body, e).failure() == null).toList();
			if (targets.isEmpty()) return new ShadowOrderTarget(null, "lost_mark");
			first = targets.getFirst();
			ids = targets.stream().map(LivingEntity::getUUID).toList();
		} else if (query != null) {
			if (!query.valid()) return new ShadowOrderTarget(null, "mark_count");
			var targets = query.select(owner, body);
			if (targets.isEmpty()) return new ShadowOrderTarget(null, "no_visible_mark");
			first = targets.getFirst();
			ids = targets.stream().map(LivingEntity::getUUID).toList();
		} else {
			var choice = ShadowOrderTarget.attack(owner, body, request);
			if (choice.failure() != null) return choice;
			first = choice.target();
			ids = List.of(first.getUUID());
		}
		cancel();
		group = useMarks || query != null;
		pending.addAll(ids);
		total = pending.size();
		fallen = lost = unseen = 0;
		deadline = now + 600;
		return new ShadowOrderTarget(first, null);
	}

	String acceptance(String single) {
		if (total == 1) return single;
		return total == 2 ? "Leave them both to me." : "All " + total + " of them. With pleasure.";
	}

	String answer(String question, long now) {
		String q = question.toLowerCase(java.util.Locale.ROOT).strip().replaceFirst("[?.!]+$", "");
		return switch (q) {
			case "how many are left", "how many left", "how many are still alive", "are they dead",
					"did you kill them", "did you get them", "is it dead", "are you done", "who's left",
					"how is the hunt going", "did you kill it", "how did it go", "how many did you kill" -> followUp(now);
			default -> "";
		};
	}

	private String followUp(long now) {
		if (active() || now >= reportUntil || lastReport.isEmpty() || fallen != total) return report(now);
		String count = total == 1 ? "that one" : total == 2 ? "both" : "all " + total;
		return "None left. I watched " + count + " fall.";
	}

	String report(long now) {
		if (!active()) return now < reportUntil ? lastReport : "";
		return fallen + " down. " + pending.size() + " left." + (lost > 0 ? " I lost " + lost + "." : "")
				+ (unseen > 0 ? " I’m moving for a clear shot." : "");
	}

	/** Run before the normal combat pulse so the fallback AI cannot substitute a bystander. */
	void tick(ServerPlayer owner, PrivateCompanionSession session, long now) {
		if (!active()) {
			// Repeat briefly for moving targets. Never reveal a mark through a wall or after suppression.
			if (!marked.isEmpty() && now >= nextCue && marksUntil - now > 330) {
				nextCue = now + 15;
				if (!ShadowMagicState.actionsSuppressed(session.body)) {
					for (UUID id : marked) {
						if (owner.level().getEntity(id) instanceof LivingEntity target && ShadowQuarry.wild(target)
								&& ShadowSenses.observable(owner, target) && owner.hasLineOfSight(target)) cue(owner, target);
					}
				}
			}
			return;
		}
		var body = session.body;
		boolean suppressed = ShadowMagicState.blockedNow(owner, body);
		if (now >= deadline || owner.level() != body.level() || suppressed) {
			lost += pending.size();
			pending.clear();
			finish(owner, session, now, suppressed
					? ShadowBattleMemory.suppression(owner) : "I lost the trail. I’m breaking off.");
			return;
		}
		while (!pending.isEmpty()) {
			var entity = owner.level().getEntity(pending.getFirst());
			if (entity instanceof LivingEntity mob && mob.isDeadOrDying()) fallen++;
			else if (entity instanceof LivingEntity target && (!group || ShadowQuarry.wild(target)
					&& ShadowSenses.observable(owner, target))
					&& ShadowOrderTarget.checked(owner, body, target).failure() == null) {
				unseen = body.hasLineOfSight(target) ? 0 : unseen + CompanionSyncRules.UPDATE_INTERVAL_TICKS;
				if (unseen < 80) {
					if (body.getTarget() != target || !body.followingAttackOrder()) {
						body.orderAttack(target);
						session.lastOrderTarget = target.getUUID();
					}
					return;
				}
				lost++;
			} else lost++;
			pending.removeFirst();
			unseen = 0;
		}
		String result = lost > 0 ? fallen + " down. I lost " + lost + "." : switch (total) {
			case 1 -> "That one’s dead.";
			case 2 -> "Both dead. You owe me a harder fight.";
			default -> "All " + total + " are dead. A pity there weren’t more.";
		};
		finish(owner, session, now, result);
	}

	private void finish(ServerPlayer owner, PrivateCompanionSession session, long now, String report) {
		session.body.endHunt(false);
		lastReport = report;
		reportUntil = now + 400;
		if (lost > 0) session.orders = null;
		ShadowCompanionMessaging.replyPrivate(owner, report);
	}

}
