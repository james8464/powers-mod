package com.powers.companion;

import com.powers.companion.combat.ShadowPowerAction;
import com.powers.companion.combat.ShadowPowerCatalogue;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.companion.combat.ShadowPowerRuntime;
import com.powers.companion.combat.ShadowRequestRange;
import com.powers.power.Power;
import com.powers.power.PowerRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/** Parses and executes one bounded foreground Shadow command independently of body lifecycle. */
final class ShadowCommandRuntime {
	private static final ShadowDialogueEngine DIALOGUE = new ShadowDialogueEngine();
	private static volatile ShadowNameResolver nameResolver;

	private ShadowCommandRuntime() {
	}

	static boolean handle(ServerPlayer owner, String rawMessage) {
		ShadowCompanionData stored = ShadowCompanionStore.get(owner);
		ShadowRequest request = ShadowRequestParser.parse(rawMessage, stored.memory(), names());
		if (!request.addressed()) return ShadowWhisper.followUp(owner, rawMessage);
		if (!PrivateCompanionManager.eligible(owner)) {
			PrivateCompanionManager.reconcileEligibility(owner);
			ShadowCompanionMessaging.explainLock(owner);
			return true;
		}
		ShadowChatContext.markAddressed(owner, owner.level().getServer().getTickCount());
		if (ShadowWhisper.answer(owner, request)) return true;
		if (ShadowOrders.route(owner, request, names())) return true;
		if (PrivateCompanionManager.isRevealed(owner.getUUID()) && request.kind() != ShadowRequest.Kind.SENSE
				&& !ShadowFieldGuide.privateQuestion(request) && !ShadowJourneyGuide.privateFollowUp(owner,request)
				&& request.kind() != ShadowRequest.Kind.GUARD && request.kind() != ShadowRequest.Kind.GO_TO_PLACE
				&& request.kind() != ShadowRequest.Kind.VIEW && request.kind() != ShadowRequest.Kind.RETURN_VIEW) {
			ShadowCompanionMessaging.broadcastAddress(owner, request.original());
		}
		return execute(owner, request);
	}

	static boolean execute(ServerPlayer owner, ShadowRequest request) {
		if (request.kind() != ShadowRequest.Kind.CONVERSE && request.kind() != ShadowRequest.Kind.DIAGNOSE) {
			var session = PrivateCompanionManager.session(owner.getUUID());
			if (session != null) session.powerFailure = null;
		}
		switch (request.kind()) {
			case ATTACK, DEFEND, USE_POWER, GET_ITEM, CONJURE_ITEM, SENSE, VIEW, SCOUT, GUARD, GO_TO_PLACE ->
					PrivateCompanionManager.answerOrder(owner);
			default -> { }
		}
		switch (request.kind()) {
			case FOLLOW, STAY, GUARD, STOP, GO_TO_PLACE, ATTACK, DEFEND, SCOUT -> {
				var current = PrivateCompanionManager.session(owner.getUUID());
				if (current != null && request.kind() != ShadowRequest.Kind.ATTACK && request.kind() != ShadowRequest.Kind.DEFEND) {
					if (current.hunt.active()) current.body.endHunt(false);
					current.hunt.cancel();
				}
				ShadowSenses.cancel(owner);
				ShadowWatch.cancel(PrivateCompanionManager.session(owner.getUUID()));
			}
			default -> { }
		}
		switch (request.kind()) {
			case VIEW, RETURN_VIEW -> ShadowCompanionMessaging.replyPrivate(owner, ShadowSight.change(owner,
					PrivateCompanionManager.session(owner.getUUID()), request.kind() == ShadowRequest.Kind.RETURN_VIEW));
			case SENSE -> ShadowCompanionMessaging.replyPrivate(owner, ShadowSenses.report(owner,
					PrivateCompanionManager.body(owner.getUUID()).orElse(null), request.subject()));
			case SCOUT -> {
				ShadowCompanionMessaging.replyPrivate(owner, ShadowSenses.scout(owner,
						PrivateCompanionManager.body(owner.getUUID()).orElse(null)));
				var session = PrivateCompanionManager.session(owner.getUUID());
				if (session != null && session.scout == null) session.orders = null;
			}
			case EMPTY -> ShadowCompanionMessaging.replyAndRemember(
					owner, request.original(), "Whose name is on your lips this time?");
			case TOO_LONG -> ShadowCompanionMessaging.replyAndRemember(
					owner, "", "Shorter orders, please. We have enemies to make.");
			case SUMMON -> PrivateCompanionManager.summon(owner);
			case DISMISS -> {
				PrivateCompanionManager.dismiss(owner);
				ShadowCompanionMessaging.replyPrivate(owner, "I return to the blade.");
			}
			case REVEAL -> {
				PrivateCompanionManager.request(owner);
				PrivateCompanionManager.setVisibility(owner, true);
				ShadowCompanionMessaging.reply(owner, "Let them see what walks beside you.");
			}
			case HIDE -> {
				PrivateCompanionManager.request(owner);
				PrivateCompanionManager.setVisibility(owner, false);
				ShadowCompanionMessaging.replyPrivate(owner, "Only you may see or hear me now.");
			}
			case FOLLOW -> setStance(owner, ShadowStance.FOLLOW, request);
			case STAY -> setStance(owner, ShadowStance.STAY, request);
			case GUARD, GO_TO_PLACE -> {
				if (request.kind() == ShadowRequest.Kind.GUARD && request.subject().equals("owner"))
					setStance(owner, ShadowStance.FOLLOW, request);
				else {
					String line = ShadowWatch.begin(owner, PrivateCompanionManager.session(owner.getUUID()),
							request.subject(), request.kind() == ShadowRequest.Kind.GUARD);
					if (request.subject().startsWith("track:") || request.subject().startsWith("escort:"))
						ShadowCompanionMessaging.replyPrivate(owner, line);
					else ShadowCompanionMessaging.privateTurn(owner, request.original(), ShadowAgendaVoice.forTurn(
							request.original(), line, ShadowCompanionStore.get(owner).memory()));
				}
			}
			case STOP -> stop(owner, request);
			case CLARIFY -> ShadowCompanionMessaging.replyAndRemember(
					owner, request.original(), DIALOGUE.clarification(request));
			case DIAGNOSE, CONVERSE -> {
				PrivateCompanionManager.request(owner);
				ShadowCompanionMessaging.answer(owner, request.original());
			}
			case FEEDBACK_GOOD, FEEDBACK_BAD -> explicitFeedback(owner, request);
			case RESET_LEARNING -> {
				PrivateCompanionManager.resetLearning(owner);
				ShadowCompanionMessaging.replyAndRemember(owner, request.original(),
						"A clean slate. Teach me how you want this fight won.");
			}
			case REMEMBER_PLACE -> rememberPlace(owner, request);
			case FORGET_PLACE -> forgetPlace(owner, request);
			case LIST_PLACES -> listPlaces(owner, request);
			case CALLOUT_MODE -> setCalloutMode(owner, request);
			case ATTACK, DEFEND, USE_POWER, STOP_POWER, GET_ITEM, CONJURE_ITEM,
					RANGE_PREFERENCE -> submit(owner, request);
			case NONE -> {
				return false;
			}
		}
		return true;
	}

	private static void explicitFeedback(ServerPlayer owner, ShadowRequest request) {
		boolean positive = request.kind() == ShadowRequest.Kind.FEEDBACK_GOOD;
		boolean applied = PrivateCompanionManager.applyFeedback(owner, positive);
		String reply = applied
				? positive ? "You liked that? I’ll remember." : "Too much? I’ll favour another approach."
				: "Let me strike first. Then you can judge my work.";
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), reply);
	}

	private static void rememberPlace(ServerPlayer owner, ShadowRequest request) {
		var result = ShadowPlaceCommands.rememberPlace(owner, request.subject());
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (!result.accepted() && session != null) session.orders = null;
		String reply = result.accepted()
				? result.updated() ? "I’ve moved the mark." : "I’ve marked this place in the dark."
				: "Sixteen marks already. Tell me which one to erase.";
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), reply);
	}

	private static void forgetPlace(ServerPlayer owner, ShadowRequest request) {
		boolean removed = ShadowPlaceCommands.forgetPlace(owner, request.subject()).removed();
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), removed
				? "I’ve erased the mark." : "I know no place by that name.");
	}

	private static void listPlaces(ServerPlayer owner, ShadowRequest request) {
		String names = ShadowPlaceCommands.placeNames(owner);
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), names.isEmpty()
				? "You haven’t given me a place to remember yet." : "I remember " + names + ".");
	}

	private static void setCalloutMode(ServerPlayer owner, ShadowRequest request) {
		ShadowCalloutMode mode = ShadowCalloutMode.parse(request.subject());
		ShadowCompanionStore.update(owner, state -> state.withCalloutMode(mode));
		String description = mode == ShadowCalloutMode.CRITICAL_ONLY
				? "I’ll be silent until danger comes."
				: mode == ShadowCalloutMode.VERBOSE
						? "I’ll tell you every move I see."
						: "I’ll keep my warnings brief.";
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), description);
	}

	static void tickConjuration(ServerPlayer owner, PrivateCompanionSession session) {
		ShadowConjurationManager.Outcome outcome = ShadowConjurationManager.tick(owner, session.body);
		if (!outcome.pending()) finishTask(owner, session, outcome.accepted(), outcome.reason());
	}

	static void clear() {
		nameResolver = null;
	}

	static String failure(String reason) {
		return DIALOGUE.failure(reason);
	}

	private static void setStance(ServerPlayer owner, ShadowStance stance, ShadowRequest request) {
		PrivateCompanionManager.request(owner);
		PrivateCompanionManager.body(owner.getUUID()).ifPresent(body ->
				body.endHunt(request.kind() == ShadowRequest.Kind.GUARD));
		ShadowCompanionStore.update(owner, state -> state.withStance(stance));
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), DIALOGUE.accepted(request));
	}

	private static void stop(ServerPlayer owner, ShadowRequest request) {
		PrivateCompanionSession session = PrivateCompanionManager.session(owner.getUUID());
		if (session != null) {
			ShadowSight.close(owner, session);
			session.tasks.cancel("owner_stop");
			session.body.endHunt(false);
			session.lastOrderTarget = null;
			if (ShadowConjurationManager.active(owner.getUUID())) {
				ShadowConjurationManager.interrupt(owner, session.body, "owner_stop");
			}
		}
		ShadowCompanionStore.update(owner, state -> state.withStance(ShadowStance.FOLLOW));
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), DIALOGUE.accepted(request));
	}

	private static void submit(ServerPlayer owner, ShadowRequest request) {
		PrivateCompanionManager.request(owner);
		PrivateCompanionSession session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null) {
			ShadowCompanionMessaging.replyAndRemember(
					owner, request.original(), "Draw me from the blade first. Say “shadow, come”.");
			return;
		}
		long now = owner.level().getGameTime();
		ShadowTask task = ShadowTask.create(request.kind(), request.subject(), request.count(),
				now, now + taskLifetime(request.kind()), 0);
		ShadowTask.Result result = session.tasks.submit(task);
		if (!result.accepted()) {
			session.orders = null;
			ShadowCompanionMessaging.replyAndRemember(
					owner, request.original(), DIALOGUE.failure(result.reason()));
			return;
		}
		ShadowCompanionStore.update(owner, state -> state.withStance(
				state.stance() == ShadowStance.STAY ? ShadowStance.STAY : ShadowStance.TASK)
				.withMemory(rememberReferent(state.memory(), request)));
		// Power orders resolve in this call. Give one truthful answer after the attempt.
		if (request.kind() != ShadowRequest.Kind.USE_POWER && request.kind() != ShadowRequest.Kind.STOP_POWER
				&& request.kind() != ShadowRequest.Kind.ATTACK && request.kind() != ShadowRequest.Kind.DEFEND) {
			ShadowCompanionMessaging.replyAndRemember(owner, request.original(), DIALOGUE.accepted(request));
		}
		// Validation and execution are separate authored stages. The executor below
		// remains the only authority and owns every payment/rollback side effect.
		session.tasks.advance();
		switch (request.kind()) {
			case CONJURE_ITEM -> executeConjuration(owner, session, request);
			case GET_ITEM -> executeRetrieval(owner, session, request);
			case USE_POWER -> executePower(owner, session, request);
			case STOP_POWER -> stopPower(owner, session, request);
			case RANGE_PREFERENCE -> setRangePreference(owner, session, request);
			case ATTACK, DEFEND -> executeCombatOrder(owner, session, request);
			default -> { }
		}
	}

	private static void setRangePreference(ServerPlayer owner,
			PrivateCompanionSession session, ShadowRequest request) {
		ShadowRequestRange range = switch (request.range()) {
			case CLOSE -> ShadowRequestRange.CLOSE;
			case MID -> ShadowRequestRange.MID;
			case FAR -> ShadowRequestRange.FAR;
			case AUTO -> ShadowRequestRange.AUTO;
		};
		ShadowCompanionStore.update(owner, state -> state.withCombatRange(range));
		finishTask(owner, session, true, "range_preference_updated");
	}

	private static void executeCombatOrder(ServerPlayer owner,
			PrivateCompanionSession session, ShadowRequest request) {
		var choice = session.hunt.begin(owner, session, request);
		if (choice.failure() != null) {
			finishTask(owner, session, false, choice.failure());
			return;
		}
		LivingEntity target = choice.target();
		session.body.orderAttack(target);
		session.lastOrderTarget = target.getUUID();
		String targetName = target.getName().getString();
		ShadowCompanionStore.update(owner, state -> state.withStance(ShadowStance.FOLLOW).withMemory(state.memory()
				.rememberReferent(ShadowConversationMemory.ReferentType.ENTITY, targetName)
				.rememberReferent(ShadowConversationMemory.ReferentType.TASK, "attack")));
		session.tasks.complete("combat_order_accepted");
		String spokenName = target instanceof net.minecraft.world.entity.Mob && !target.hasCustomName()
				? "the " + targetName.toLowerCase(java.util.Locale.ROOT) : targetName;
		String line = DIALOGUE.engage(spokenName, request.kind() == ShadowRequest.Kind.DEFEND,
				com.powers.entity.CombatCombinations.wardIntegrity(owner.level(), target) > 0,
				session.body.hasLineOfSight(target), target.getY() > session.body.getEyeY() + 1,
				target.getHealth() <= target.getMaxHealth() * 0.25f, ShadowCompanionStore.get(owner).memory());
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), session.hunt.acceptance(line));
	}

	private static void executePower(ServerPlayer owner, PrivateCompanionSession session,
			ShadowRequest request) {
		String id = localId(request.subject());
		ShadowPowerAction action = ShadowPowerCatalogue.find(id);
		if (action == null) {
			finishTask(owner, session, false, "unknown_power", request);
			return;
		}
		if (id.equals("forcefield") && !request.targetName().equals("me") && com.powers.power.state.MagicShieldManager.global()
				.snapshot(session.body.getUUID(), owner.level().getServer().getTickCount())
				.filter(ward -> !session.body.getUUID().equals(ward.sourceOwner())).isPresent()) {
			finishTask(owner, session, false, "gifted_ward", request);
			return;
		}
		var choice = ShadowOrderTarget.cast(owner, session.body, request);
		if (choice.failure() != null) {
			finishTask(owner, session, false, choice.failure(), request);
			return;
		}
		var result = ShadowPowerExecutor.execute((ServerLevel) session.body.level(), session.body,
				choice.target(), action, new ShadowPowerExecutor.ExecutionContext(owner, true,
						owner.level().getServer().getTickCount(), true));
		if (result.success()) {
			session.battle.cast(action, owner.level().getServer().getTickCount());
			choice.remember(owner, session, request, id);
		}
		finishTask(owner, session, result.success(), result.reason(), request);
	}

	private static void stopPower(ServerPlayer owner, PrivateCompanionSession session,
			ShadowRequest request) {
		String id = localId(request.subject());
		boolean active = ShadowPowerRuntime.active(owner.getUUID(), id);
		if (active) ShadowPowerRuntime.stop(owner, session.body, id);
		finishTask(owner, session, active, active ? "power_stopped" : "inactive_power", request);
	}

	private static void executeConjuration(ServerPlayer owner,
			PrivateCompanionSession session, ShadowRequest request) {
		Identifier id = Identifier.tryParse(request.subject());
		if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
			finishTask(owner, session, false, "unknown_item");
			return;
		}
		var outcome = ShadowConjurationManager.begin(owner, session.body,
				BuiltInRegistries.ITEM.getValue(id), request.count());
		if (!outcome.accepted()) finishTask(owner, session, false, outcome.reason());
		else if (!outcome.pending()) finishTask(owner, session, true, outcome.reason());
	}

	private static void executeRetrieval(ServerPlayer owner,
			PrivateCompanionSession session, ShadowRequest request) {
		Identifier id = Identifier.tryParse(request.subject());
		if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
			finishTask(owner, session, false, "unknown_item");
			return;
		}
		var found = ShadowItemRetrieval.find((ServerLevel) session.body.level(),
				session.body.position(), BuiltInRegistries.ITEM.getValue(id),
				request.count(), owner.getUUID());
		if (found.isEmpty()) {
			finishTask(owner, session, false, "item_not_found_within_32_blocks");
			return;
		}
		ShadowItemRetrieval.deliver(owner, found.get(), request.count());
		finishTask(owner, session, true, "item_retrieved");
	}

	private static void finishTask(ServerPlayer owner, PrivateCompanionSession session,
			boolean success, String reason) {
		finishTask(owner, session, success, reason, null);
	}

	private static void finishTask(ServerPlayer owner, PrivateCompanionSession session,
			boolean success, String reason, ShadowRequest power) {
		if (!success) session.orders = null;
		ShadowTask.Result result = success ? session.tasks.complete(reason) : session.tasks.fail(reason);
		ShadowCompanionStore.update(owner, state -> state.withStance(
				state.stance() == ShadowStance.STAY ? ShadowStance.STAY : ShadowStance.FOLLOW)
				.withMemory(success ? state.memory() : state.memory().rememberFailure(reason)));
		boolean suppressed = !success && "amethyst_suppressed".equals(result.reason());
		if (power != null || suppressed) {
			String line = suppressed ? ShadowBattleMemory.suppression(owner)
					: DIALOGUE.powerResult(localId(power.subject()), success, result.reason());
			if (!success) {
				session.powerFailure = line;
				session.failureDeadline = owner.level().getServer().getTickCount() + 600L;
			}
			ShadowCompanionMessaging.replyAndRemember(owner, power == null ? "" : power.original(), line);
			return;
		}
		String line = success ? switch (reason) {
			case "conjured" -> "There. Fresh from the dark. Try to keep it this time.";
			case "dark_crystal_conjured" -> "The Dark Crystal is yours. Feel it beating?";
			case "item_retrieved" -> "Found it. It’s yours again.";
			default -> "As you wish.";
		} : DIALOGUE.failure(result.reason());
		ShadowCompanionMessaging.replyAndRemember(owner, "", line);
	}

	private static ShadowConversationMemory rememberReferent(
			ShadowConversationMemory memory, ShadowRequest request) {
		// Unresolved names or failed casts must not displace the last confirmed target or power.
		if (request.kind() == ShadowRequest.Kind.ATTACK || request.kind() == ShadowRequest.Kind.DEFEND
				|| request.kind() == ShadowRequest.Kind.USE_POWER || request.kind() == ShadowRequest.Kind.STOP_POWER) {
			return memory.rememberReferent(ShadowConversationMemory.ReferentType.TASK, "pending");
		}
		ShadowConversationMemory.ReferentType type = switch (request.kind()) {
			case GET_ITEM, CONJURE_ITEM -> ShadowConversationMemory.ReferentType.ITEM;
			default -> ShadowConversationMemory.ReferentType.TASK;
		};
		return memory.rememberReferent(type, request.subject()).rememberReferent(
				ShadowConversationMemory.ReferentType.TASK, request.kind().name().toLowerCase());
	}

	private static long taskLifetime(ShadowRequest.Kind kind) {
		return switch (kind) {
			case ATTACK, DEFEND -> 20L * 60L * 5L;
			case CONJURE_ITEM -> ShadowConjurationRules.DARK_CRYSTAL_CHANNEL_TICKS + 200L;
			case SCOUT, GET_ITEM -> 20L * 60L;
			default -> 20L * 20L;
		};
	}

	private static String localId(String id) {
		return id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
	}

	static ShadowNameResolver names() {
		ShadowNameResolver cached = nameResolver;
		if (cached != null) return cached;
		Map<String, String> powers = new HashMap<>();
		for (Power power : PowerRegistry.getAll()) {
			String id = power.id().toString();
			powers.put(id, id);
			powers.put(power.id().getPath().replace('_', ' '), id);
			powers.putIfAbsent(power.name().getString(), id);
		}
		powers.putIfAbsent("lightning", "powers:lightning_strike");
		// Sword-exclusive invocations share the same spoken-name route as innate powers.
		// They have no PowerRegistry entry because only Shadow may execute them.
		for (ShadowPowerAction action : ShadowPowerCatalogue.actions()) {
			String id = action.id();
			powers.putIfAbsent(id, id);
			powers.putIfAbsent(id.replace('_', ' '), id);
			powers.putIfAbsent("powers:" + id, id);
		}
		Map<String, String> items = new HashMap<>();
		BuiltInRegistries.ITEM.keySet().forEach(id -> {
			items.put(id.toString(), id.toString());
			items.putIfAbsent(id.getPath().replace('_', ' '), id.toString());
		});
		cached = ShadowNameResolver.from(powers, items);
		nameResolver = cached;
		return cached;
	}
}
