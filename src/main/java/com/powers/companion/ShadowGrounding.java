package com.powers.companion;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Selects evidence for the current turn. An owner can correct a name, but a generated line cannot. */
record ShadowGrounding(String evidence, String anchor, String fallback, String lead, boolean planAdvice) {
	ShadowGrounding(String evidence, String anchor, String fallback, String lead) {
		this(evidence, anchor, fallback, lead, false);
	}

	private ShadowGrounding(String evidence, String anchor, String fallback) {
		this(evidence, anchor, fallback, "");
	}

	private static final ShadowGrounding NONE = new ShadowGrounding("", "", "");
	private static final Pattern BETRAYAL = Pattern.compile(
			"\\b(?:i(?:'d|'ll| will| shall| would| want to| intend to| plan to| could| might)? (?:betray|abandon|kill|destroy|hurt|turn against) you"
					+ "|i (?:want|need|wish) you (?:dead|gone)|i (?:dream of|long for|welcome|await|want|desire) "
					+ "(?:your (?:demise|death|destruction|downfall)|(?:hurting|killing|betraying) you))\\b");
	private static final Pattern NAMING = Pattern.compile(
			"(?i)\\b(?:(?:i(?:'m| am)? |let's )?(?:call(?:ed|ing)?|name[d]?|rename[d]?|naming) (?:my|the|our) (?:sword|blade|weapon)(?: to)?"
					+ "|(?:my|the|our) (?:sword|blade|weapon)(?:'s name)? is(?: now)?(?: named| called)?)"
					+ " [\"“']?([\\p{L}][\\p{L}\\p{N}'-]{0,30})(?=[\\s.,!?\"”]|$)");
	private static final Pattern FOLLOW_UP = Pattern.compile("(?i)\\b(it|that|this|instead|now|then|again|why|what changed)\\b");
	private static final Pattern BLADE = Pattern.compile("(?i)\\b(blade|sword|weapon|its name|call it|name it|called it|named it)\\b");
	private static final Pattern RECALL = Pattern.compile("(?i)\\b(what|which|remind|remember|recall|forgot|forget)\\b");
	private static final Pattern HAND = Pattern.compile("(?i)\\b(off[ -]?hand|main[ -]?hand|hands?|hold(?:ing)?|swapped|equipped)\\b");

	static ShadowGrounding forTurn(String scene, String previousOff, String question,
			List<ShadowConversationMemory.Turn> history) {
		return forTurn(scene, previousOff, question, history, ShadowIntentHistory.read(history, question));
	}

	static ShadowGrounding forTurn(String scene, String previousOff, String question,
			List<ShadowConversationMemory.Turn> history, ShadowIntentHistory intentions) {
		String q = question.toLowerCase(Locale.ROOT).replace('’', '\'');
		String opening = ShadowReflection.opening(q, history);
		if (!opening.isEmpty()) return new ShadowGrounding("You protect the player even at your own expense.", "", "", opening);
		String declared = declaration(question);
		String name = declared.isBlank() ? swordName(history) : declared;
		boolean tactics = intentions.relevant(q) || q.contains("plan") || q.contains("fight") || q.contains("combo") || q.contains("what should")
				|| q.contains("tactic") || q.contains("what now") || q.contains("how do we") || q.contains("deal with");
		if (tactics) {
			if (scene.contains(" low air")) return strategy("Surface now. Even I cannot drown for you.");
			if (scene.contains(" burning")) return strategy("Extinguish yourself first. Save the flames for someone else.");
			if (scene.contains(" critically hurt")) return strategy("Break their line of sight. Heal before you give them another shot.");
		}
		var recall = intentions.recall(q);
		if (recall != null) return recall;
		String main = field(scene, " main hand=");
		String off = field(scene, " off hand=");
		String weather = field(scene, " weather=");
		String recent = history.isEmpty() ? "" : history.getLast().owner();
		boolean followUp = FOLLOW_UP.matcher(q).find();
		boolean offHand = q.contains("offhand") || q.contains("off hand") || q.contains("off-hand");
		boolean past = q.contains("previously") || q.contains("used to") || q.contains("had before")
				|| q.contains("holding before") || q.contains("was in") && q.contains("before");
		boolean change = q.contains("swap") || q.contains("changed") || q.contains("instead");
		if (!declared.isBlank() && !HAND.matcher(q).find()) {
			return new ShadowGrounding("Your master just named the blade " + declared + ". This replaces any older name. React to it.",
					declared, declared + ". A fine last word for our enemies.", declared + ".");
		}
		if (BLADE.matcher(q).find() && !name.isEmpty() && RECALL.matcher(q).find()
				&& (q.contains("call") || q.contains("name") || q.contains("remind") || q.contains("remember"))
				&& !HAND.matcher(q).find()) {
			String previous = previousName(history, name);
			if (!previous.isEmpty()) {
				return new ShadowGrounding("The new name is " + name + ". It replaced " + previous
						+ ". Acknowledge the change in one sentence.", name,
						previous + " is dead. You call it " + name + " now.");
			}
			return new ShadowGrounding("Your master named the blade " + name + ". Answer briefly in your own words.",
					name, "You named it " + name + ". I remember every edge.");
		}
		boolean changed = !previousOff.isBlank() && !previousOff.equals(off);
		boolean equipmentContext = !intentions.statesPlan(q);
		boolean implicit = followUp && equipmentContext && HAND.matcher(recent).find() && !HAND.matcher(q).find()
				&& !BLADE.matcher(q).find() && !q.contains("weather") && !q.contains("see");
		if (!off.isBlank() && (offHand || implicit || !q.contains("main") && (past && q.contains("holding") || change && changed && equipmentContext))) {
			if (!previousOff.isBlank() && past) {
				return new ShadowGrounding("Previous off hand " + previousOff + ", current off hand " + off + ". Name the previous one.",
						previousOff, "Before this, your off hand " + held(previousOff) + ".");
			}
			String comparison = changed && change ? " Previous off hand " + previousOff + "." : "";
			String use = switch (off) {
				case "golden apple", "enchanted golden apple" -> "Eat it just before battle for regeneration and absorption.";
				case "shield" -> "Face the incoming blow and raise it to block.";
				case "totem of undying" -> "Keep it in hand to cheat death once.";
				case "torch" -> "Place it to light the ground.";
				default -> "";
			};
			String answer = changed && change ? "Your off hand " + held(previousOff) + ". Now it " + holds(off) + "."
					: "Your off hand " + holds(off) + ".";
			return new ShadowGrounding("Your master's current off hand " + off + "." + comparison
					+ " Give one short tactical suggestion. " + use, off, (answer + " " + use).strip(), answer);
		}
		if (!weather.isBlank() && (q.contains("weather") || q.contains("raining") || q.contains("storm"))) {
			boolean includeBlade = !name.isEmpty() && BLADE.matcher(q).find();
			String blade = includeBlade ? " Their blade is called " + name + ". Include it." : "";
			String sky = "The sky is " + switch (weather) {
						case "rain" -> "bleeding rain.";
						case "thunder" -> "alive with thunder.";
						default -> "clear.";
					};
			String intent = q.contains("threat") || q.contains("taunt")
					? " Address an enemy directly. Use the weather as cover. The blade cannot change the weather." : "";
			return new ShadowGrounding("Current weather " + weather + ". Mention it." + blade + intent,
					weather, includeBlade ? sky + " Let them hear " + name + " coming." : sky,
					includeBlade ? sky + (intent.isEmpty() ? " " + name : " You will hear " + name + " before") : "");
		}
		if (!name.isEmpty() && BLADE.matcher(q).find() && !HAND.matcher(q).find() && !q.contains("which weapon")) {
			return new ShadowGrounding("The player calls their blade " + name + ". Use its name.", name,
					name + ". A fine last word for our enemies.");
		}
		if (!main.isBlank() && (q.contains("hand") || q.contains("weapon") || q.contains("swap") || q.contains("holding"))) {
			return new ShadowGrounding("Latest equipment: main hand " + main + (off.isBlank() ? "" : ", off hand " + off) + ".",
					"", "Your main hand " + holds(main) + (off.isBlank() ? "." : ". Your off hand " + holds(off) + "."));
		}
		if (q.matches(".*\\b(?:looking at|see|watching)\\b.*")) {
			boolean player = q.contains("am i") || q.contains("do i") || q.contains("can i") || q.contains("i'm looking");
			int start = player ? 0 : scene.indexOf("You (Shadow)");
			String sight = start < 0 ? "" : field(scene.substring(start), " looking at=");
			if (!sight.isBlank()) {
				String who = player ? "Your master sees " : "You, Shadow, see ";
				String subject = switch (sight) {
					case "owner" -> "you";
					case "Shadow" -> "me";
					case "unclear", "unknown" -> "nothing clearly";
					default -> article(sight);
				};
				String answer = (player ? "You see " : "I see ") + subject + ".";
				return new ShadowGrounding(who + sight + ".", "", answer, answer);
			}
		}
		String ward = field(scene, " ward=");
		if (!ward.isBlank() && (q.contains("my ward") || q.contains("my forcefield") || q.contains("my force field"))) {
			String integrity = "Your ward has " + ward + " integrity.";
			return new ShadowGrounding(integrity + " If broken it absorbs the final hit.", ward,
					integrity + " Keep an exit clear.", integrity);
		}
		if (tactics) {
			if (scene.contains(" magic suppressed")) return strategy("Amethyst binds me. Get us clear before you ask me to cast.");
			var advice = intentions.advice(q, scene);
			if (advice != null) return advice;
			String enemy = field(scene, " combat target=");
			if (enemy.isEmpty() && (q.matches(".*\\b(it|that)\\b.*"))) enemy = field(scene, " looking at=");
			if (off.equals("shield") && (enemy.equals("skeleton") || enemy.equals("stray") || enemy.equals("pillager"))) {
				return strategy("Face the " + enemy + " with your shield raised. Close in between shots.");
			}
			if (enemy.equals("creeper")) return strategy("Keep the creeper at range. Back away if it starts to hiss.");
			if (!ward.isBlank()) return strategy("Your ward has " + ward + " integrity. It takes the hit that breaks it. Find cover before the next.");
			if (scene.contains("main hand=shadow_sword")) {
				if (weather.equals("rain") || weather.equals("thunder")) {
					return strategy("Use Lightning Strike on wet targets. They can chain the bolt. Avoid lightning rods.");
				}
				return strategy("Use your Shadow Sword to freeze a target with Ice Manipulation. Line up Energy Beam while they’re trapped.");
			}
		}
		return NONE;
	}

	private static String held(String item) {
		return item.equals("empty") ? "was empty" : "held " + article(item);
	}

	private static String holds(String item) {
		return item.equals("empty") ? "is empty" : "holds " + article(item);
	}

	private static String article(String item) {
		return ("aeiou".indexOf(item.charAt(0)) >= 0 ? "an " : "a ") + item;
	}

	private static ShadowGrounding strategy(String advice) {
		return new ShadowGrounding("Tactical advice to give in your own voice: " + advice, "", advice);
	}

	static String swordName(List<ShadowConversationMemory.Turn> history) {
		for (int i = history.size() - 1; i >= 0; i--) {
			String value = declaration(history.get(i).owner());
			if (!value.isEmpty()) return value;
		}
		return "";
	}

	private static String previousName(List<ShadowConversationMemory.Turn> history, String current) {
		for (int i = history.size() - 1; i >= 0; i--) {
			String value = declaration(history.get(i).owner());
			if (!value.isEmpty() && !value.equalsIgnoreCase(current)) return value;
		}
		return "";
	}

	private static String declaration(String input) {
		String line = input.replace('’', '\'');
		var match = NAMING.matcher(line);
		String value = "";
		while (match.find()) {
			String found = match.group(1);
			String prefix = line.substring(0, match.start()).toLowerCase(Locale.ROOT);
			if (prefix.matches(".*\\b(?:did|do|should|could|can|would) i (?:just|really|ever|actually) *")
					|| prefix.matches(".*\\b(did|do|should|could|would|can|will|shall|might) *")
					|| prefix.matches(".*\\b(don't|never|not|what|please don't) *")) continue;
			if (!Character.isUpperCase(found.codePointAt(0)) && !line.substring(match.start(), match.start(1))
					.toLowerCase(Locale.ROOT).matches(".*(?:call(?:ing|ed)?|name[d]?|naming) .*")) continue;
			if (found.matches("(?i)is|to|again|now|yesterday|today|the|that|if|what|for|a|or|and|last")) continue;
			value = found.replaceFirst("'$", "");
		}
		return value;
	}

	static String field(String scene, String key) {
		int at = scene.indexOf(key);
		if (at < 0) return "";
		int start = at + key.length();
		int end = start;
		while (end < scene.length() && !Character.isWhitespace(scene.charAt(end))) end++;
		return scene.substring(start, end).replace('_', ' ');
	}

	boolean supports(String line) {
		String lower = line.toLowerCase(Locale.ROOT);
		if (BETRAYAL.matcher(lower.replace('’', '\'')).find()) return false;
		if (lower.isBlank() || lower.contains("[") || lower.contains("]") || lower.contains("verified facts")
				|| lower.contains("in one sentence") || lower.contains("earlier player intention")) return false;
		// A recalled goal must not be followed by a second, invented commitment.
		if (!lead.isEmpty() && fallback.equals(lead + " " + anchor + ".")
				&& lower.matches(".*[.!?]\\s+\\S.*")) return false;
		if (planAdvice && lower.matches(
				".*\\b(?:fire|burning|lightning|lava|flames?|explode[ds])\\b.*")) return false;
		if (!anchor.isEmpty() && !Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(anchor.toLowerCase(Locale.ROOT))
				+ "(?![\\p{L}\\p{N}])").matcher(lower).find()) return false;
		if (anchor.endsWith("golden apple") && (lower.contains("attack") || lower.contains("distract")
				|| lower.contains("snack") || lower.contains("strength"))) return false;
		return true;
	}
}
