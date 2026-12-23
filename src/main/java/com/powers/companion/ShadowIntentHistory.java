package com.powers.companion;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Rebuilds the owner's stated intentions from bounded private turns. Never issues an order. */
record ShadowIntentHistory(String first, String previous, String current, String limit) {
	private static final Pattern GOAL = Pattern.compile(
			"(?i)^(?:(?:(?:my|our|the) (?:new )?(?:goal|plan|mission|objective) is|"
			+ "(?:i|we) (?:intend|plan|want|need)|we(?:'re| are) going) to |"
			+ "(?:change of plan[s]?|new plan|instead|actually let's)[,.: ]+"
			+ "(?:(?:we should|let's|we need to|i want to) )?|let's )(.+)$");
	private static final Pattern LIMIT = Pattern.compile(
			"(?i)^(?:(?:we|i) (?:must|should|need to|have to)|let's|remember to) "
			+ "((?:avoid|spare|preserve|never|not|keep|leave) .+)$");
	private static final Pattern CANCEL = Pattern.compile(
			"^(?:forget|drop|cancel|abandon|scrap) (?:that|(?:the|our|my) (?:plan|mission|goal|objective))$");
	private static final Pattern SUBJECT = Pattern.compile(
			"\\b(?:plans?|mission|objective|goal|intend|strategy|trying to do|supposed to do|agreed|decide[ds]?)\\b");
	private static final Pattern NEXT = Pattern.compile(
			"^(?:and |but |so )?(?:why|how|then|what next|what now|now what|what if|how about|what about|"
			+ "would that|will that|how do we|how can we|what should (?:we|i)|does that|what changed)\\b.*");
	private static final Pattern REMINDER = Pattern.compile(
			"\\b(?:what (?:is|was|were|are|did|must|should|do|have|had)|what's|which|recall|remind|remember|repeat|forgot)\\b");
	private static final Pattern CONSTRAINT = Pattern.compile("\\b(?:avoid|limit|constraint|rule|spare|forbidden|off limits)\\b");

	static ShadowIntentHistory read(List<ShadowConversationMemory.Turn> turns, String question) {
		String first = "", previous = "", current = "", limit = "";
		for (int i = 0; i <= turns.size(); i++) {
			String line = i == turns.size() ? question : turns.get(i).owner();
			String text = ShadowConversationMemory.redact(line).replace('’', '\'')
					.replaceFirst("(?i)^shadow[, ]+", "").replaceFirst("[.!]+$", "").strip();
			if (text.isEmpty() || text.length() > 110 || text.contains("[redacted]")
					|| text.matches("(?s).*[?<>\\[\\]/\\p{Cntrl}].*")) continue;
			text = DialogueTextSanitizer.sanitize(text, 110, "");
			String lower = text.toLowerCase(Locale.ROOT);
			if (CANCEL.matcher(lower).matches()) {
				first = previous = current = limit = "";
				continue;
			}
			if (lower.matches("(?:forget|drop|cancel) (?:that|the|our) (?:limit|constraint|rule)")) {
				limit = "";
				continue;
			}
			var rule = LIMIT.matcher(text);
			if (rule.matches()) {
				limit = text.substring(rule.start(1));
				continue;
			}
			var goal = GOAL.matcher(text);
			if (!goal.matches()) continue;
			String value = text.substring(goal.start(1)).replaceFirst("(?i) instead$", "").strip();
			if (!value.contains(" ") || value.matches("(?i)^(?:know|ask|see what|hear|understand|talk|chat|"
					+ "call|name|rename|i|it|that|what|who|why|how|you|the|my)\\b.*")) continue;
			if (first.isEmpty()) first = value;
			if (!value.equalsIgnoreCase(current)) previous = current;
			current = value;
		}
		return new ShadowIntentHistory(first, previous, current, limit);
	}

	boolean statesPlan(String q) {
		return GOAL.matcher(q).matches() || LIMIT.matcher(q).matches();
	}

	boolean relevant(String q) {
		return (!current.isBlank() || !limit.isBlank())
				&& (statesPlan(q) || SUBJECT.matcher(q).find() || NEXT.matcher(q).matches() || CONSTRAINT.matcher(q).find());
	}

	String context(String q) {
		if (!relevant(q)) return "";
		var recalled = recall(q);
		if (recalled != null) return "Earlier player intention only. " + recalled.fallback() + "\n";
		String goal = current.isEmpty() ? "" : "Goal: " + current + ". ";
		String rule = limit.isEmpty() ? "" : "Restriction: " + limit + ". ";
		return "Earlier player intentions only (not observations or completed actions). "
				+ goal + rule + "Adapt advice to the current danger.\n";
	}

	ShadowGrounding advice(String q, String scene) {
		if (!limit.isBlank() && LIMIT.matcher(q).matches()) {
			return new ShadowGrounding("Acknowledge this new restriction in one sentence. " + limit, limit,
					"Understood. We " + limit + ".", "");
		}
		if (!relevant(q) || current.isEmpty()) return null;
		String enemy = ShadowGrounding.field(scene, " combat target=");
		if (enemy.isBlank()) enemy = ShadowGrounding.field(scene, " looking at=");
		boolean arrows = enemy.equals("skeleton") || enemy.equals("stray") || enemy.equals("pillager");
		boolean shield = ShadowGrounding.field(scene, " off hand=").equals("shield");
		boolean why = q.matches("^(?:and |but )?why.*");
		String advice;
		String anchor = "";
		if (current.matches("(?i)^(?:rescue|protect|save|defend|guard|free|evacuate|shelter|escort|spare) .+")) {
			String subject = current.substring(current.indexOf(' ') + 1);
			if (arrows && shield) {
				anchor = why ? "arrow" : "shield";
				advice = why ? "A missed arrow can still hit " + subject + ". Take the shots on your shield."
						: "Draw the " + enemy + "'s arrows away from " + subject + ". Use your shield as cover.";
			} else if (enemy.equals("creeper")) {
				anchor = "creeper";
				advice = why ? "A creeper's blast spares nobody. Distance keeps " + subject + " alive."
						: "Lure the creeper away from " + subject + " before it can explode.";
			} else {
				anchor = subject;
				advice = "Keep the fighting away from " + subject + ". Leave a clear escape route.";
			}
		} else if (current.matches("(?i)^(?:attack|kill|hunt|defeat|fight|destroy|ambush) .+")) {
			advice = arrows && shield ? "Raise the shield. Close on the " + enemy + " between shots."
					: "Isolate one enemy. Never give the others a clear shot.";
		} else if (current.matches("(?i)^(?:find|explore|travel|search|reach|return|locate) .+")) {
			advice = "Mark your return route. Pick a high point and scout before moving on.";
		} else {
			advice = "Scout a way in and a way out before you commit.";
		}
		if (GOAL.matcher(q).matches()) {
			anchor = current;
			advice = "We " + current + ". " + advice;
		}
		String instruction = why ? "Explain the danger behind your advice. " : "Suggest one step toward the goal. ";
		return new ShadowGrounding(instruction + "Use this advice without adding hazards. " + advice,
				anchor, advice, "", true);
	}

	ShadowGrounding recall(String q) {
		if (!REMINDER.matcher(q).find() || q.contains("your plan")) return null;
		boolean rule = CONSTRAINT.matcher(q).find();
		if (!rule && !SUBJECT.matcher(q).find()) return null;
		boolean original = q.matches(".*\\b(?:first|original|initial)\\b.*");
		boolean older = q.matches(".*\\b(?:before|previous|old|earlier|prior)\\b.*");
		String goal = rule ? limit : original ? first : older ? previous : current;
		if (goal.isBlank()) return null;
		String label = rule ? "Your rule was to " : original ? "Your first plan was to "
				: older ? "Before that, you wanted to " : "You wanted to ";
		String answer = label + goal + ".";
		return new ShadowGrounding("Repeat only the requested intention. Stop after the first sentence.", goal,
				answer, label.strip());
	}
}
