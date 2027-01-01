package com.powers.companion;

import com.powers.player.PlayerPowers;
import com.powers.power.crystals.RealmReturn;
import com.powers.power.crystals.RealmWaystep;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.testing.TestingOverrides;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Private per-session sequence. Resolve pronouns after each result and never run generated commands. */
final class ShadowOrders {
	private static final Pattern SEPARATOR = Pattern.compile(
			"\\s*(?:[,;]?\\s+and then |,?\\s+then |,\\s*then |;\\s*|(?:,\\s*|\\s+and )(?=(?:remember|mark|save|come|watch|track|escort|guard|protect|return|give|take|bring|use|cast|hit|blast|zap|throw|shoot|defend|attack|heal|hide|follow|scan|find|sense|teleport|tp|wait|stay|scout|light|feed|strike|set|send|stop|make|conjure|show)\\b))");
	private static final Pattern XP = Pattern.compile(
			"^(give|grant|add|set|raise|increase|boost|conjure|make|award|get|i need|i want) (?:me |my |myself )?(?:(?:xp |experience )?levels? (?:to |by )?|(?:xp|experience) (?:to |by )?)?(\\d{1,6})(?: (?:xp|experience|levels?|points?|of|more|extra|to me)){0,4}$");
	private static final Pattern HOME = Pattern.compile(
			"^(?:(?:get|bring|take|send|move|carry|return|lead|guide|pull|warp|transport|teleport|tp|put|let) me |(?:go|head|return|travel|back|let me go|i want to go|i need to get|i need to go) )?(?:back )?(?:in |into |to )?(?:the |my )?(?:over ?world|normal world|main world|world of the living|real world|surface|home|body)(?: again)?$");
	private static final Pattern WATCH = Pattern.compile(
			"^(?:who needs (?:our |my )?help|(?:which|what) kingdoms? (?:needs? help|(?:is|are) (?:calling|under attack|in danger))"
					+ "|(?:check|listen to|read) (?:the )?(?:hub |watch )?bells|(?:any|are there any) calls for help)$");
	private static final Pattern HUB = Pattern.compile(
			"^(?:(?:get|bring|take|send|carry|lead|warp|move|teleport|tp|return|transport) me|go|head|travel|return)"
					+ " (?:back )?(?:into |to )?(?:the (?:rainbow )?hub|rainbow hub)(?: platform)?(?: again)?$");
	private final ArrayDeque<String> remaining;
	private final int deadline;
	private int next;
	private boolean returning;
	private boolean crossingToHub;
	private boolean returningToBody;
	boolean loading;

	private ShadowOrders(List<String> steps, int tick) {
		remaining = new ArrayDeque<>(steps);
		deadline = tick + 600;
	}

	static List<String> steps(String text) {
		String clean = text.toLowerCase(Locale.ROOT).strip().replaceAll("\\s+", " ").replaceFirst("[?!.]+$", "");
		return List.of(SEPARATOR.split(ShadowOrderLanguage.bindEscort(clean), 5));
	}

	static String action(String input, ShadowConversationMemory memory) {
		String s = ShadowOrderLanguage.direct(input.toLowerCase(Locale.ROOT), memory);
		if (s.isEmpty()) return "";
		String direct = s;
		s = s.replaceFirst("^(?:i want|i need|i'd like|let me|help me) (?:to )?(?:travel|go|get|return|head|make it) ", "take me ")
				.replaceFirst("^(?:find|get|open|make) (?:me )?(?:a|the) (?:way|portal|path|passage) ", "take me ")
				.replaceFirst(" (?:using|through|with|via) (?:the |your )?darkness$", "");
		if (ShadowExchange.matches(s)) return "exchange";
		if (ShadowDiversion.matches(s)) return "divert";
		if (WATCH.matcher(s).matches()) return "bells";
		if (HUB.matcher(s).matches()) return "hub";
		if (!direct.contains(" level ") && !HOME.matcher(direct).matches() && ShadowPassage.parse(direct) != null) return "move";
		if (HOME.matcher(s).matches() || s.matches("(?:get|take|bring) me out of (?:here|this realm)|return me to life"))
			return "home";

		if (s.matches("restore me to full health|top (?:me|my health) up|give me full health|conjure full health|heal me|restore my health|heal me up|fix me up|patch me up|fill my health|i need healing")) return "heal";
		if (s.matches("i need food|i am starving|fill me up|feed me|fill my hunger(?: bar)?|restore my hunger|i'm starving")) return "feed";
		if (s.matches("extinguish me|put me out|put out the fire on me")) return "extinguish";
		if (s.matches("clear my (?:effects|debuffs)|cleanse me|cure me")) return "cleanse";
		if (!s.matches(".*\\b(?:xp|experience|levels?)\\b.*")) return "";
		s = ShadowAmounts.digits(s).replaceFirst("^(?:put|take|get|bring) me (?:at |up )?to level ", "set level to ")
				.replaceFirst("^(?:level me up by|bump me up by) ", "add levels ")
				.replaceFirst("^(?:level me up to|make me level) ", "set level to ")
				.replaceFirst("^conjure (?:my )?level ", "set level ")
				.replaceFirst("^(?:i need |i want )?another ", "add ");
		var xp = XP.matcher(s);
		if (xp.matches()) {
			boolean set = xp.group(1).equals("set") || s.contains(" to ") && !s.endsWith("to me");
			return (set ? "set" : "add") + (s.contains("level") ? "Levels" : "Points") + xp.group(2);
		}
		return "";
	}

	static boolean route(ServerPlayer owner, ShadowRequest request, ShadowNameResolver names) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (request.kind() == ShadowRequest.Kind.TOO_LONG || request.original().isEmpty()) return false;
		var memory = ShadowCompanionStore.get(owner).memory();
		List<String> parts = steps(request.original());
		// Listening to a bell must not cancel an active hunt or a crossing.
		String single = parts.size() == 1 ? action(parts.getFirst(), memory) : null;
		if ("bells".equals(single)) {
			report(owner, session);
			return true;
		}
		if ("".equals(single)) {
			if (session != null && direct(request) && request.kind() != ShadowRequest.Kind.SENSE) session.orders = null;
			return false;
		}
		if (parts.size() > 4) {
			ShadowCompanionMessaging.replyPrivate(owner, "Give me four orders at a time. Which comes first?");
			return true;
		}
		for (String part : parts) {
			if (!action(part, memory).isEmpty()) continue;
			var command = ShadowRequestParser.parse("shadow, " + part, memory, names);
			if (!direct(command) || command.kind() == ShadowRequest.Kind.DISMISS && !part.equals(parts.getLast())) {
				if (request.kind() == ShadowRequest.Kind.CONVERSE && part.equals(parts.getFirst())) return false;
				ShadowCompanionMessaging.replyPrivate(owner, "I haven’t started. What do you mean by “" + part + "”?");
				return true;
			}
		}
		PrivateCompanionManager.answerOrder(owner);
		session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null) {
			ShadowCompanionMessaging.replyPrivate(owner, "I’m still bound to the blade. Give me a moment to recover.");
			return true;
		}
		int now = owner.level().getServer().getTickCount();
		interrupt(owner, session);
		if (session.hunt.active()) {
			session.hunt.cancel();
			session.body.endHunt(false);
		}
		session.orders = new ShadowOrders(parts, now);
		session.orders.tick(owner, session, now);
		return true;
	}

	private static void report(ServerPlayer owner, PrivateCompanionSession session) {
		if (session == null) PrivateCompanionManager.answerOrder(owner);
		var current = PrivateCompanionManager.session(owner.getUUID());
		if (current == null) ShadowCompanionMessaging.replyPrivate(owner, "I’m still bound to the blade.");
		else ShadowCompanionMessaging.replyPrivate(owner, ShadowMagicState.blockedNow(owner, current.body)
				? ShadowBattleMemory.suppression(owner) : com.powers.realm.KingdomDistress.report(owner));
	}

	private static boolean direct(ShadowRequest request) {
		return switch (request.kind()) {
			case NONE, CONVERSE, DIAGNOSE, CLARIFY, EMPTY, TOO_LONG -> false;
			default -> true;
		};
	}

	boolean tick(ServerPlayer owner, PrivateCompanionSession session, int now) {
		if (now > deadline) {
			fail(owner, "Time ran out. I’ve stopped the remaining orders.");
			return false;
		}
		if (loading || now < next) return false;
		if (crossingToHub) {
			if (RealmWaystep.channeling(owner.getUUID())) return false;
			if (!RealmWaystep.onHubPlatform(owner)) {
				fail(owner, "The path closed. We’re still on this side.");
				return false;
			}
			crossingToHub = false;
			recallBody(owner);
			ShadowCompanionMessaging.replyPrivate(owner, "Seven kingdoms within reach. Pick one.");
		}
		if (returning) {
			if (TravelChunkLoader.busy(owner.getUUID())) return false;
			if (owner.level().dimension() != Level.OVERWORLD || PlayerPowers.get(owner).mindBody() != null) {
				if (returningToBody && PlayerPowers.get(owner).mindBody() == null) {
					returningToBody = false;
					if (RealmReturn.returnHome(owner)) return true;
				}
				fail(owner, "I couldn’t reach the Overworld. The crossing is blocked.");
				return false;
			}
			returning = false;
			recallBody(owner);
			ShadowCompanionMessaging.replyPrivate(owner, "Back in the Overworld. I’m here.");
		}
		if (remaining.isEmpty()) {
			session.orders = null;
			return false;
		}
		if (session.hunt.active() || session.tasks.active().isPresent() || ShadowSenses.scouting(session.body)
				|| session.watch != null && session.watch.walking()) return false;
		String part = remaining.removeFirst();
		next = now + 5;
		var memory = ShadowCompanionStore.get(owner).memory();
		String tool = action(part, memory);
		if (tool.isEmpty()) {
			ShadowCommandRuntime.execute(owner, ShadowRequestParser.parse("shadow, " + part, memory, ShadowCommandRuntime.names()));
			return PrivateCompanionManager.session(owner.getUUID()) != session;
		}
		if (ShadowMagicState.blockedNow(owner, session.body)) {
			fail(owner, ShadowBattleMemory.suppression(owner));
			return false;
		}
		if (tool.equals("exchange")) {
			ShadowExchange.perform(owner, session.body, this);
			return session.orders == this;
		}
		if (tool.equals("divert")) {
			ShadowDiversion.draw(owner, session.body, this, ShadowOrderLanguage.direct(part, memory));
			return session.orders == this;
		}
		if (tool.equals("bells")) {
			report(owner, session);
			return true;
		}
		if (tool.equals("hub")) {
			if (RealmAtlas.of(owner.level()) != RealmAtlas.BETWEEN) {
				fail(owner, "Get us into Middleworld first. I can reach the Hub from there.");
			} else if (RealmWaystep.onHubPlatform(owner)) {
				ShadowCompanionMessaging.replyPrivate(owner, "You’re standing on the Hub platform.");
			} else if (RealmWaystep.toHub(owner)) {
				crossingToHub = true;
				ShadowCompanionMessaging.replyPrivate(owner, "Hold that crystal still. I’ll take us through.");
			} else fail(owner, "I need an open road and an Indigo Crystal, or a Rainbow Crystal set to Middleworld, in your hand.");
			return true;
		}
		if (tool.equals("home")) {
			returningToBody = PlayerPowers.get(owner).mindBody() != null;
			if (owner.level().dimension() == Level.OVERWORLD && PlayerPowers.get(owner).mindBody() == null) {
				ShadowCompanionMessaging.replyPrivate(owner, "We’re already in the Overworld.");
			} else if (RealmReturn.returnHome(owner)) {
				returning = true;
				ShadowCompanionMessaging.replyPrivate(owner, "I’ve found the way back. Stay close.");
			} else fail(owner, "I can’t open the crossing from here. Check the realm seal.");
			return true;
		}
		if (!privileged(owner)) {
			fail(owner, "That takes operator authority on this server.");
			return false;
		}
		if (tool.equals("move")) {
			ShadowPassage.begin(owner, ShadowPassage.parse(ShadowOrderLanguage.direct(part, memory)), this);
			return true;
		}
		String reply = switch (tool) {
			case "heal" -> { owner.setHealth(owner.getMaxHealth()); yield "Your wounds are closed."; }
			case "feed" -> { owner.getFoodData().eat(20, 1F); yield "That should keep you on your feet."; }
			case "extinguish" -> { owner.clearFire(); yield "The flames are out."; }
			case "cleanse" -> { owner.removeAllEffects(); yield "I’ve stripped away the effects."; }
			default -> {
				int amount = Integer.parseInt(tool.replaceFirst("^[a-zA-Z]+", ""));
				if (amount > 10000 || tool.startsWith("setPoints") && amount >= owner.getXpNeededForNextLevel()) {
					fail(owner, "Give me at most 10,000. Set points within your current level or ask for levels.");
					yield "";
				}
				if (tool.startsWith("setLevels")) owner.setExperienceLevels(amount);
				else if (tool.startsWith("setPoints")) owner.setExperiencePoints(amount);
				else if (tool.startsWith("addLevels")) owner.giveExperienceLevels(amount);
				else owner.giveExperiencePoints(amount);
				yield "Done. You’re level " + owner.experienceLevel + " with " + Math.round(owner.experienceProgress * owner.getXpNeededForNextLevel()) + " points towards the next.";
			}
		};
		if (!reply.isEmpty()) ShadowCompanionMessaging.privateTurn(owner, part, reply);
		return false;
	}

	static boolean privileged(ServerPlayer owner) {
		return owner.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
				|| TestingOverrides.unrestricted(owner.getUUID());
	}

	void fail(ServerPlayer owner, String message) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null || session.orders != this) return;
		session.orders = null;
		ShadowCompanionMessaging.replyPrivate(owner, message);
	}

	private static void interrupt(ServerPlayer owner, PrivateCompanionSession session) {
		ShadowSenses.cancel(owner);
		ShadowWatch.cancel(session);
		if (session.tasks.active().isPresent()) {
			session.tasks.cancel("new_order");
			session.body.getNavigation().stop();
			if (ShadowConjurationManager.active(owner.getUUID()))
				ShadowConjurationManager.interrupt(owner, session.body, "new_order");
		}
	}

	static void recall(ServerPlayer owner) {
		PrivateCompanionManager.answerOrder(owner);
		ShadowCompanionMessaging.replyPrivate(owner, recallBody(owner) ? "I’m at your side." : "Something’s blocking my way.");
	}

	private static boolean recallBody(ServerPlayer owner) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (session == null) return false;
		interrupt(owner, session);
		session.hunt.cancel();
		session.body.endHunt(false);
		ShadowCompanionStore.update(owner, state -> state.withStance(ShadowStance.FOLLOW));
		var point = PrivateCompanionRules.followPoint(owner.position(), owner.getLookAngle());
		var box = session.body.getBoundingBox().move(point.subtract(session.body.position()));
		if (!owner.level().getWorldBorder().isWithinBounds(box) || !owner.level().noBlockCollision(session.body, box))
			point = owner.position();
		return PrivateCompanionManager.travelBody(session.body, owner.level(), point);
	}
}
