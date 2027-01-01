package com.powers.companion;

import java.util.regex.Pattern;

/** Normalises direct requests, leaving plans, opinions and capability questions to dialogue. */
final class ShadowOrderLanguage {
	private static final Pattern REQUEST = Pattern.compile(
			"^(?:hey[, ]+)?(?:please[, ]+)?(?:(?:could|would|will|can) you (?:mind )?|i (?:want|need|order|command|would like) you to |i'd like you to |let's )?(?:please[, ]+)?");
	private static final Pattern INDIRECT = Pattern.compile(
			"^(?:how|why|when|should|would|could|can|did|do|if|are|is|tell me|explain) |"
			+ "\\b(?:if|unless|instead of|rather than|or|whether|without|but|and then|to help|to do|to make|in theory|before|don't|never|not)\\b");
	private static final Pattern HIT = Pattern.compile(
			"^(?:hit|strike|blast|attack|shoot) (.+?) with (?:your |a |an )?(.+)$");
	private static final Pattern THROW = Pattern.compile(
			"^(?:throw|shoot|launch|fire|send|hurl) (?:your |a |an )?(.+?) (?:at|towards?) (.+)$");
	private static final Pattern ESCORT = Pattern.compile(
			"\\b(?:follow|track) (?:the player )?([a-z0-9_]{1,16}) and (?:protect|defend|guard) (?:him|her|them)(?=$|[,;.!?]| then | and )");

	private ShadowOrderLanguage() {}

	// Bind the pronoun before splitting orders. A prior attack mark must never supply this name.
	static String bindEscort(String line) {
		return ESCORT.matcher(line).replaceAll("escort $1");
	}

	static String direct(String input, ShadowConversationMemory memory) {
		String line = REQUEST.matcher(input.strip().replaceAll("\\s+", " ").replace('’', '\'').replaceFirst("[.?!]+$", "")).replaceFirst("")
				.replaceFirst("(?:,? please|,? now|(?<!coming),? for me|,? right now|,? thanks|,? if you (?:can|could)|,? would you)+$", "");
		if (line.matches("what are you doing|how is it going|where are you|report in|status report|are you there yet|what are your orders"))
			return "sense watch report";
		if (line.equals("don't do that") || line.equals("do not do that")) return line;
		if (line.matches("am i safe|is it safe here|is anyone else here|tell me who is around"))
			return line.contains("safe") ? "sense danger" : "sense players";
		if (line.matches("(?:what|who)(?:'s| is) (?:after|coming for|attacking|targeting) me|is (?:anything|anyone) after me"))
			return "sense danger";
		if (line.equals("give me back my eyes") || line.equals("give me back control")) return line;
		if (line.startsWith("why did") || line.startsWith("why didn't")) return input;
		line = line.replaceFirst("^(?:use|using|with|through|via) (?:the |your )?darkness(?: powers?| magic| abilities)?(?: to| and|,)? ", "");
		line = line.replaceFirst("^(?:use|using) (?:your |the )?(?:darkness |dark |shadow )?(?:powers?|magic|abilities) to ", "")
				.replaceFirst(" (?:using|with) (?:your |the )?(?:darkness|dark magic|shadow magic|darkness powers|powers)$", "")
				.replaceFirst("^(?:kill|finish|take) (.+?) (?:off|down|out)$", "attack $1")
				.replaceFirst("^i (?:want|need) (.+) (?:gone|dead|dealt with)$", "attack $1");
		if (line.matches("(?:use|cast|attack|conjure|make|throw|launch) .+ (?:to|when|while|after) .+")) return "";
		if (line.matches("(?:(?:do|cast|use) (?:that|it) )?(?:again|once more|one more time)|same again")) {
			String task = memory.recent(ShadowConversationMemory.ReferentType.TASK);
			if (task.equals("ward_owner")) return "use forcefield on me";
			if (task.equals("attack")) return "attack them";
			String prior = memory.recent(ShadowConversationMemory.ReferentType.POWER);
			String target = memory.recent(ShadowConversationMemory.ReferentType.ENTITY);
			if (task.equals("self_power") && !prior.isBlank()) return "use " + prior;
			if (task.equals("use_power") && !prior.isBlank()) return "use " + prior + (target.isBlank() ? "" : " on " + target);
		}
		if (line.equals("don't let anything hurt me")) return "guard me";
		if (line.matches("(?:don't|dont) wander off")) return "follow me";
		if (line.matches("(?:stop|cancel|end) (?:the |your )?(?:hunt|watch|patrol|pursuit|tracking|guard duty|guarding|following|scouting|escort|orders?)"))
			return "stop";
		if (line.equals("keep an eye on me")) return "guard me";
		line = line.replaceFirst("^(?:protect|defend|watch over|keep watch over|guard) (here|there|this (?:place|spot|village|area|position)|our position)(?: while i(?:'m| am) (?:away|gone))?$", "guard $1")
				.replaceFirst("^(?:stand guard|keep watch) (?:at |over )?", "guard ")
				.replaceFirst("^(?:track|tail|follow|keep an eye on|watch) (?:the player )?([a-z0-9_]{1,16})(?: and (?:let me know|tell me) (?:if|when) they move| and report back)?$", "track $1");
		if (line.equals("track me")) return "follow me";
		if (INDIRECT.matcher(line).find()) return "";
		line = bindEscort(line)
				.replaceFirst("^(?:watch over|guard (?:the )?player|escort (?:the )?player) ([a-z0-9_]{1,16})$", "escort $1")
				.replaceFirst("^(?:protect|defend|guard) ([a-z0-9_]{1,16}) from (?:the )?(?:monsters|mobs|hostiles)$", "escort $1")
				.replaceFirst("^keep ([a-z0-9_]{1,16}) (?:safe|alive)(?: from (?:monsters|mobs|hostiles))?$", "escort $1");
		if (line.equals("escort me")) return "guard me";
		if (line.matches("^(?:i|we) (?:can )?see .+[,;] (?:please )?(?:kill|attack|take out|deal with) (?:them|it)$"))
			return "attack " + line.replaceFirst("^(?:i|we) (?:can )?see ", "").split("[,;]", 2)[0] + " in my sight";
		if (line.matches("(?:mark|pick out|single out|tag) (?!here |this (?:spot|place|location) |my position |our position ).+")
				&& !line.contains(" as ")) return "sense marks " + line.substring(line.indexOf(' ') + 1).replaceFirst("^out ", "");
		if (line.matches("(?:shield|ward) me|(?:put|cast|raise|give me|throw) (?:a |your )?(?:force ?field|ward|shield)(?: (?:on|around|over) me)?")
				&& line.contains(" me")) return "use forcefield on me";
		line = line.replaceFirst("^(?:now |next |quick,? )+", "")
				.replaceFirst("^(?:finish|take) (him|her|them|it) (?:off|out)$", "attack $1")
				.replaceFirst("^finish (him|her|them|it)$", "attack $1")
				.replaceFirst("^freeze (?!time$)(.+)$", "use ice manipulation on $1")
				.replaceFirst("^shatter (him|her|them|it)$", "use energy beam on $1");
		line = line.replaceFirst("^(?:i(?:'d| would) like (?:you to )?|do me a favou?r and |go on and |be good and )", "")
				.replaceFirst("^(?:just |quickly |go ahead and |go and |be a dear and )+", "");
		if (line.matches("(?:come|return|get|head|run|fly|teleport|tp|hurry|move|warp)(?: back)? (?:over )?(?:to me|here|to my (?:side|location|position)|by my side|beside me|next to me)|(?:return|come) at once|return|regroup(?: with me)?")) return "come";
		line = line.replaceFirst("^(?:save|mark|remember|record) (?:this|here|this spot|our position|my position|this location) (?:as|under) ", "remember here as ")
				.replaceFirst("^(?:get|take|move|bring|warp|send) (.+?) (?:back )?(?:over )?(?:to|into) (?:my |our )?(?:base|camp)$", "teleport $1 to " + (line.endsWith("camp") ? "camp" : "base"))
				.replaceFirst("^(?:get|bring|pull|summon) ([a-z0-9_]{1,16}(?: and [a-z0-9_]{1,16})*) (?:over )?here$", "teleport $1 to me")
				.replaceFirst("^(?:keep|make) (.+?) (?:safe|alive)$", "protect $1")
				.replaceFirst("^(?:watch over|keep an eye on|protect) me$", "guard me")
				.replaceFirst("^(?:zap|electrocute|smite) (.+)$", "use lightning on $1")
				.replaceFirst("^(?:set|light) (.+) (?:on fire|ablaze)$", "use fireball on $1")
				.replaceFirst("^(?:fireball|burn) (.+)$", "use fireball on $1")
				.replaceFirst("^(?:shield|protect) (?!me$)(.+)$", "defend $1")
				.replaceFirst("^(?:scan the area for|look for|track down|locate) ", "sense ")
				.replaceFirst("^(?:give|summon|spawn) (?:me )?", "conjure ");
		var hit = HIT.matcher(line);
		if (hit.matches()) return "use " + hit.group(2) + " on " + hit.group(1);
		var shot = THROW.matcher(line);
		if (shot.matches()) return "use " + shot.group(1) + " on " + shot.group(2);
		return switch (line) {
			case "keep watch", "cover my back", "make sure i survive", "watch my back", "cover me", "keep me safe", "stay close", "protect me" -> "guard me";
			case "where are you get back here", "get back here", "back to me", "i need you here", "get to my side", "come back", "come here", "get over here", "i need you" -> "come";
			case "come with me", "stick with me", "keep up", "on me" -> "follow me";
			case "hold position", "hold your position", "stay put", "wait for me" -> "stay";
			case "fight back", "hit back", "defend yourself", "protect yourself", "retaliate" -> "attack your attacker";
			case "back off", "stand down", "stop attacking", "leave them alone", "cease fire", "call it off" -> "stop";
			case "who else is here", "who's nearby", "who is nearby", "any players nearby" -> "sense players";
			case "check for threats", "check our surroundings", "anything dangerous nearby", "any threats", "any threats nearby", "look for trouble" -> "sense danger";
			case "see if the coast is clear", "check the path ahead", "check ahead", "go check ahead", "take a look ahead" -> "scout ahead";
			case "show me your view", "let me see what you see" -> "show me what you see";
			default -> line.replaceFirst("^(?:go after|take down|focus on|kill|take out|hit|strike|engage|eliminate|slay|dispatch|deal with|hunt down|hunt|destroy|wipe out|get rid of|clear out|finish off|take care of|bring down|cut down) ", "attack ")
					.replaceFirst("^(?:use|cast) (?:a|an|your) ", "use ")
					.replaceFirst("^protect ", "defend ");
		};
	}
}
