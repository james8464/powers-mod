package com.powers.companion;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Deterministic bounded parser. It describes intent but can never authorize an action. */
public final class ShadowRequestParser {
	private static final Pattern ADDRESS = Pattern.compile(
			"(?i)^(?:hey[, ]+)?shadow(?:\\s*[,!]|\\s+(?!(?:is|was|has|does|seems|looks|says|can be)\\b))");
	private static final Pattern COUNT_ITEM = Pattern.compile("^(?:please )?(?:bring|get|fetch)(?: me)?(?: (\\d{1,3}))? (.+)$");
	private static final Pattern CONJURE = Pattern.compile("^(?:please )?(?:conjure|create|make)(?: me)?(?: (\\d{1,3}))? (.+)$");
	private static final Pattern REMEMBER_PLACE = Pattern.compile(
			"^(?:remember (?:this place|here)|mark (?:this place|here)) as (.+)$");
	private static final Pattern GO_TO_PLACE = Pattern.compile("^(?:go|move) to (?:place )?(.+)$");
	private static final Pattern FORGET_PLACE = Pattern.compile("^forget place (.+)$");
	private static final Set<String> REVEAL = Set.of("reveal yourself", "show yourself", "be seen", "reveal");
	private static final Set<String> HIDE = Set.of("hide yourself", "hide", "be unseen", "conceal yourself");
	private static final Set<String> DISMISS = Set.of("leave me", "dismiss", "vanish", "go away");
	private static final Set<String> SUMMON = Set.of("come to me", "appear", "come", "manifest");
	private static final Set<String> GOOD_FEEDBACK = Set.of("good", "good job", "well done");
	private static final Set<String> BAD_FEEDBACK = Set.of(
			"don't do that", "dont do that", "do not do that");
	private static final Set<String> RESET_LEARNING = Set.of(
			"reset what you learned", "forget combat feedback", "reset combat learning");

	private ShadowRequestParser() {
	}

	public static ShadowRequest parse(String raw, ShadowConversationMemory memory,
			ShadowNameResolver names) {
		String stripped = raw == null ? "" : raw.strip();
		var address = ADDRESS.matcher(stripped);
		if (!address.find()) return ShadowRequest.unaddressed();
		String original = stripped.substring(address.end()).strip();
		if (original.isEmpty()) return request(ShadowRequest.Kind.EMPTY, "", 1, original);
		if (original.length() > ShadowRequest.MAX_MESSAGE_LENGTH) {
			return request(ShadowRequest.Kind.TOO_LONG, "", 1, "");
		}
		String command = ShadowOrderLanguage.direct(normalize(original), memory);
		if (command.isEmpty()) return request(ShadowRequest.Kind.CONVERSE, "", 1, original);
		if (command.equals("wake me up") || command.equals("wake me") || command.equals("snap me out of it")
				|| command.equals("bring me back to my body") || command.equals("return me to my body")
				|| command.equals("break the link on me") || command.equals("give me back control"))
			return request(ShadowRequest.Kind.WAKE, "", 1, original);
		if (command.equals("what do you see") || command.equals("what are you looking at")
				|| command.equals("what can you see") || command.equals("report what you see")) {
			return request(ShadowRequest.Kind.SENSE, "sight", 1, original);
		}
		if (command.equals("show me what you see") || command.equals("let me see through your eyes")
				|| command.equals("see through your eyes") || command.equals("share your sight")
				|| command.equals("view") || command.equals("use your eyes")) {
			return request(ShadowRequest.Kind.VIEW, "", 1, original);
		}
		if (command.equals("return my sight") || command.equals("stop viewing")
				|| command.equals("stop sharing") || command.equals("give me back my eyes")) {
			return request(ShadowRequest.Kind.RETURN_VIEW, "", 1, original);
		}
		for (String verb : List.of("sense", "detect", "scan", "find")) {
			if (command.equals(verb) || command.startsWith(verb + " ")) {
				String subject = command.substring(verb.length()).strip()
						.replaceFirst("^(for |nearby |the nearest )", "");
				return request(ShadowRequest.Kind.SENSE, subject.isBlank() ? "danger" : subject, 1, original);
			}
		}
		if (GOOD_FEEDBACK.contains(command)) return request(ShadowRequest.Kind.FEEDBACK_GOOD, "", 1, original);
		if (BAD_FEEDBACK.contains(command)) return request(ShadowRequest.Kind.FEEDBACK_BAD, "", 1, original);
		if (RESET_LEARNING.contains(command)) return request(ShadowRequest.Kind.RESET_LEARNING, "", 1, original);
		Matcher rememberPlace = REMEMBER_PLACE.matcher(command);
		if (rememberPlace.matches()) return request(ShadowRequest.Kind.REMEMBER_PLACE,
				rememberPlace.group(1), 1, original);
		Matcher goToPlace = GO_TO_PLACE.matcher(command);
		if (goToPlace.matches()) return request(ShadowRequest.Kind.GO_TO_PLACE,
				goToPlace.group(1), 1, original);
		Matcher forgetPlace = FORGET_PLACE.matcher(command);
		if (forgetPlace.matches()) return request(ShadowRequest.Kind.FORGET_PLACE,
				forgetPlace.group(1), 1, original);
		if (command.equals("list places") || command.equals("what places do you remember")) {
			return request(ShadowRequest.Kind.LIST_PLACES, "", 1, original);
		}
		if (command.matches("callouts (?:critical|normal|verbose)")) {
			return request(ShadowRequest.Kind.CALLOUT_MODE, after(command, "callouts "), 1, original);
		}
		if (REVEAL.contains(command)) return request(ShadowRequest.Kind.REVEAL, "", 1, original);
		if (HIDE.contains(command)) return request(ShadowRequest.Kind.HIDE, "", 1, original);
		if (DISMISS.contains(command)) return request(ShadowRequest.Kind.DISMISS, "", 1, original);
		if (SUMMON.contains(command)) return request(ShadowRequest.Kind.SUMMON, "", 1, original);
		if (command.equals("follow") || command.equals("follow me")) return request(ShadowRequest.Kind.FOLLOW, "owner", 1, original);
		if (command.equals("stay") || command.equals("stay here") || command.equals("wait here")) return request(ShadowRequest.Kind.STAY, "here", 1, original);
		if (command.equals("guard") || command.equals("guard me")) return request(ShadowRequest.Kind.GUARD, "owner", 1, original);
		if (command.matches("(?:track|escort) [a-z0-9_]{1,16}"))
			return request(ShadowRequest.Kind.GUARD, command.replace(' ', ':'), 1, original);
		if (command.startsWith("guard ")) return request(ShadowRequest.Kind.GUARD, after(command, "guard "), 1, original);
		if (command.startsWith("defend ")) {
			String who = after(command, "defend ");
			return request(ShadowRequest.Kind.DEFEND, who.equals("me") ? "owner" : resolvePronoun(who, memory,
					ShadowConversationMemory.ReferentType.ENTITY), 1, original);
		}
		if (isDiagnose(command)) return request(ShadowRequest.Kind.DIAGNOSE, memory.recentFailure(), 1, original);
		ShadowRequest range = rangePreference(command, original);
		if (range != null) return range;
		if (command.startsWith("stop ")) return resolvePower(ShadowRequest.Kind.STOP_POWER,
				after(command, "stop "), original, memory, names);
		if (command.equals("stop") || command.equals("cancel") || command.equals("enough")) return request(ShadowRequest.Kind.STOP, "", 1, original);
		if (command.equals("attack") || command.equals("target")) {
			return request(ShadowRequest.Kind.ATTACK, "", 1, original);
		}
		if (command.startsWith("attack ") || command.startsWith("fight ") || command.startsWith("target ")) {
			String target = command.substring(command.indexOf(' ') + 1).strip();
			return request(ShadowRequest.Kind.ATTACK, resolvePronoun(target, memory,
					ShadowConversationMemory.ReferentType.ENTITY), 1, original);
		}
		if (command.startsWith("use ") || command.startsWith("cast ")) {
			String query = after(command, command.startsWith("use ") ? "use " : "cast ");
			String[] parts = query.split(" (?:on|at|against) ", 2);
			ShadowRequest cast = resolvePower(ShadowRequest.Kind.USE_POWER, parts[0], original, memory, names);
			if (parts.length == 1 || cast.kind() != ShadowRequest.Kind.USE_POWER) return cast;
			String name = resolvePronoun(parts[1], memory, ShadowConversationMemory.ReferentType.ENTITY);
			return new ShadowRequest(true, cast.kind(), cast.subject(), cast.count(), cast.range(),
					original, "", name);
		}
		Matcher get = COUNT_ITEM.matcher(command);
		if (get.matches()) return resolveItem(ShadowRequest.Kind.GET_ITEM, get, original, names);
		Matcher conjure = CONJURE.matcher(command);
		if (conjure.matches()) return resolveItem(ShadowRequest.Kind.CONJURE_ITEM, conjure, original, names);
		if (command.startsWith("scout") || command.startsWith("search ahead")) return request(ShadowRequest.Kind.SCOUT, afterOptional(command, "scout"), 1, original);
		return request(ShadowRequest.Kind.CONVERSE, "", 1, original);
	}

	private static ShadowRequest resolvePower(ShadowRequest.Kind kind, String query, String original,
			ShadowConversationMemory memory, ShadowNameResolver names) {
		query = resolvePronoun(query, memory, ShadowConversationMemory.ReferentType.POWER);
		return resolve(kind, query, 1, original, names.resolve(ShadowNameResolver.Type.POWER, query));
	}

	private static ShadowRequest resolveItem(ShadowRequest.Kind kind, Matcher matcher,
			String original, ShadowNameResolver names) {
		int count = matcher.group(1) == null ? 1 : Integer.parseInt(matcher.group(1));
		String query = itemQuery(matcher.group(2));
		return resolve(kind, query, count, original, names.resolve(ShadowNameResolver.Type.ITEM, query));
	}

	private static ShadowRequest resolve(ShadowRequest.Kind kind, String query, int count,
			String original, ShadowNameResolver.Resolution resolution) {
		return switch (resolution.status()) {
			case FOUND -> new ShadowRequest(true, kind, resolution.value(), count,
					ShadowRequest.Range.AUTO, original, "");
			case AMBIGUOUS -> new ShadowRequest(true, ShadowRequest.Kind.CLARIFY, query, count,
					ShadowRequest.Range.AUTO, original, String.join(", ", resolution.candidates()));
			case MISSING -> new ShadowRequest(true, ShadowRequest.Kind.CLARIFY, query, count,
					ShadowRequest.Range.AUTO, original, "unknown_name");
		};
	}

	private static ShadowRequest rangePreference(String command, String original) {
		if (!command.matches("^(?:fight|stay|keep|use|prefer|maintain|combat|range|distance|engage|move|switch|attack|focus|stick|try|play|i prefer) .+")) return null;
		if (!(command.contains("fight") || command.contains("range") || command.contains("distance"))) return null;
		ShadowRequest.Range range = command.matches(".*\\b(?:far|farther|away|distance|ranged)\\b.*")
				? ShadowRequest.Range.FAR
				: command.matches(".*\\b(?:close|closer|melee|near)\\b.*") ? ShadowRequest.Range.CLOSE
				: command.matches(".*\\b(?:middle|mid|balanced)\\b.*") ? ShadowRequest.Range.MID : null;
		return range == null ? null : new ShadowRequest(true, ShadowRequest.Kind.RANGE_PREFERENCE,
				"combat", 1, range, original, "");
	}

	private static boolean isDiagnose(String command) {
		return command.startsWith("why did") || command.contains("why didn't")
				|| command.contains("why didnt") || command.startsWith("diagnose");
	}

	private static String resolvePronoun(String value, ShadowConversationMemory memory,
			ShadowConversationMemory.ReferentType type) {
		String stripped = value.replaceFirst("^(?:that|the) ", "").strip();
		if (Set.of("it", "him", "her", "them", "power", "that power").contains(stripped)) {
			String recent = memory.recent(type);
			return recent.isEmpty() ? stripped : recent;
		}
		return stripped;
	}

	private static String itemQuery(String value) {
		String query = value.replaceFirst("^(?:a|an|some) ", "").strip();
		if (query.endsWith("torches")) return query.substring(0, query.length() - 2);
		if (!query.contains(":") && query.endsWith("s") && query.length() > 2) return query.substring(0, query.length() - 1);
		return query;
	}

	private static ShadowRequest request(ShadowRequest.Kind kind, String subject, int count, String original) {
		return new ShadowRequest(true, kind, subject, count, ShadowRequest.Range.AUTO, original, "");
	}

	private static String after(String value, String prefix) {
		return value.substring(Math.min(prefix.length(), value.length())).strip();
	}

	private static String afterOptional(String value, String prefix) {
		String suffix = after(value, prefix);
		return suffix.isEmpty() ? "ahead" : suffix;
	}

	private static String normalize(String value) {
		return value.toLowerCase(Locale.ROOT).replaceAll("[.!?]+$", "")
				.replaceAll("\\s+", " ").strip();
	}
}
