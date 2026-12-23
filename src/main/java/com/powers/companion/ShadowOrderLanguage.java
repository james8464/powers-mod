package com.powers.companion;

import java.util.regex.Pattern;

/** Normalises direct requests, leaving plans, opinions and capability questions to dialogue. */
final class ShadowOrderLanguage {
	private static final Pattern REQUEST = Pattern.compile(
			"^(?:hey[, ]+)?(?:please[, ]+)?(?:(?:could|would|will|can) you |i (?:want|need) you to )?(?:please[, ]+)?");
	private static final Pattern INDIRECT = Pattern.compile(
			"^(?:how|why|when|should|would|could|can|did|do|if|are|is|tell me|explain) |"
			+ "\\b(?:if|unless|instead of|rather than|or|whether|without|but|and then|to help|to do|to make|in theory|before|don't|never|not)\\b");
	private static final Pattern HIT = Pattern.compile(
			"^(?:hit|strike|blast|attack|shoot) (.+?) with (?:your |a |an )?(.+)$");
	private static final Pattern THROW = Pattern.compile(
			"^(?:throw|shoot|launch|fire|send|hurl) (?:your |a |an )?(.+?) (?:at|towards?) (.+)$");

	private ShadowOrderLanguage() {}

	static String direct(String input, ShadowConversationMemory memory) {
		String line = REQUEST.matcher(input.replace('’', '\'')).replaceFirst("")
				.replaceFirst("(?:,? please|,? now|,? for me)$", "");
		if (line.equals("don't do that") || line.equals("do not do that")) return line;
		if (line.startsWith("why did") || line.startsWith("why didn't")) return input;
		if (line.matches("(?:use|cast|attack|conjure|make|throw|launch) .+ (?:to|when|while|after) .+")) return "";
		if (line.matches("(?:do (?:that|it) |cast (?:that|it) |use (?:that|it) )?again")
				&& memory.recent(ShadowConversationMemory.ReferentType.TASK).equals("use_power")) {
			String prior = memory.recent(ShadowConversationMemory.ReferentType.POWER);
			String target = memory.recent(ShadowConversationMemory.ReferentType.ENTITY);
			if (!prior.isBlank()) return "use " + prior + (target.isBlank() ? "" : " on " + target);
		}
		if (INDIRECT.matcher(line).find()) return "";
		var hit = HIT.matcher(line);
		if (hit.matches()) return "use " + hit.group(2) + " on " + hit.group(1);
		var shot = THROW.matcher(line);
		if (shot.matches()) return "use " + shot.group(1) + " on " + shot.group(2);
		return switch (line) {
			case "watch my back", "cover me", "keep me safe", "stay close", "protect me" -> "guard me";
			case "come back", "come here", "get over here", "i need you" -> "come";
			case "come with me", "stick with me", "keep up", "on me" -> "follow me";
			case "hold position", "hold your position", "stay put", "wait for me" -> "stay";
			case "back off", "stand down", "stop attacking", "leave them alone", "cease fire", "call it off" -> "stop";
			case "who's nearby", "who is nearby", "any players nearby" -> "sense players";
			case "anything dangerous nearby", "any threats", "any threats nearby", "look for trouble" -> "sense danger";
			case "check ahead", "go check ahead", "take a look ahead" -> "scout ahead";
			case "show me your view", "let me see what you see" -> "show me what you see";
			default -> line.replaceFirst("^(?:go after|take down|focus on|kill|take out) ", "attack ")
					.replaceFirst("^(?:use|cast) (?:a|an|your) ", "use ")
					.replaceFirst("^protect ", "defend ");
		};
	}
}
