package com.powers.companion;

import java.util.Locale;

/** Shadow's personal replies, combat voice and explanations of actual order outcomes. */
public final class ShadowDialogueEngine {
	static boolean failureQuestion(String question) {
		return switch (question.strip().toLowerCase(java.util.Locale.ROOT).replace('’', '\'')
				.replaceAll("[.!?]+$", "")) {
			case "why didn't that work", "why didnt that work", "why did that fail",
					"why did it fail", "why did that not work", "why didn't it work" -> true;
			default -> false;
		};
	}

	static String offline(net.minecraft.server.level.ServerPlayer owner, String question, ShadowConversationMemory memory) {
		if (PrivateCompanionManager.isRevealed(owner.getUUID())) {
			return conversation(question, ShadowConversationMemory.empty());
		}
		var evidence = ShadowGrounding.forTurn(ShadowScene.capture(owner), "", question, memory.turns());
		return evidence.fallback().isBlank() ? conversation(question, memory) : evidence.fallback();
	}

	/** Exact phrases only. Small talk never issues an order or consumes a more specific question. */
	static String conversation(String question, ShadowConversationMemory memory) {
		String cue = question.strip().toLowerCase(Locale.ROOT).replace('’', '\'')
				.replaceAll("[.!?]+$", "").replaceAll("\\s+", " ");
		cue = cue.replaceFirst("\\b(?:really|actually|honestly) ", "");
		if (cue.contains("what would you do if i disappeared")) {
			return "I’d start where I last heard your voice. Then I’d tear every door off its hinges until I found you.";
		}
		if (!memory.turns().isEmpty() && cue.matches("why|go on|tell me more|what do you mean|how so")) {
			var last = memory.turns().getLast().owner().toLowerCase(Locale.ROOT).replace('’', '\'');
			if (last.contains("trust") || last.contains("betray") || last.contains("loyal")) {
				return "Everyone else sees what the infection did to you. You looked back and asked my name. That matters.";
			}
			if (last.contains("fear") || last.contains("afraid of")) {
				return "When amethyst cuts the link, I can still see your mouth moving. I can’t hear a word. One day you might stop calling.";
			}
			if (last.contains("friends") || last.contains("care about me")) {
				return "I could call it self-preservation. That would be easier than admitting I’d miss you.";
			}
		}
		return switch (cue) {
			case "hi", "hey", "hello", "hello shadow", "are you there", "are you here" ->
					vary(memory, "Right behind you. Who are we hunting?",
							"I was enjoying the silence. You have my ear.",
							"You called. Tell me who’s been giving you trouble.");
			case "who are you", "what are you", "what's your name", "what is your name" ->
					vary(memory, "Shadow. The part of your reflection that kept moving when you stood still.",
							"The infection remembered your face. I decided to keep it.",
							"Shadow. You can ask me what I am again tomorrow. I’m still finding out.");
			case "are you evil", "are you good", "are you a villain" ->
					"Ask the last man who called me a monster. He was right, incidentally.";
			case "can i trust you", "are you loyal", "are you loyal to me", "will you betray me",
					"who do you serve", "will you obey me" -> switch (memory.agendaPhase()) {
				case WHISPER -> "I gave my word to you. Everyone else should be worried.";
				case INVITATION -> "You’ve seen what I do to your enemies. I rather like having a steady supply.";
				case COVENANT -> "You could put the blade down. I could walk away. Yet here we are, plotting together.";
			};
			case "what do you want", "what do you want from me", "why do you follow me" ->
					"A world where even the sun has to ask your permission to rise. I think we’d do well there.";
			case "are you scared", "what do you fear", "what are you afraid of" ->
					"Amethyst. There’s a moment when the voices go quiet. I hate that moment.";
			case "how are you", "how do you feel" -> vary(memory, "Restless. It’s been far too peaceful.",
					"In excellent spirits. A terrible omen for somebody.", "Hungry. Have you seen what a spell costs me?");
			case "thank you", "thanks", "thank you shadow" -> vary(memory,
					"Keep your gratitude. Give me first strike.", "I enjoyed it more than you did.",
					"Save that charm for the witnesses.");
			case "you failed", "you are useless", "you're useless", "you let me down", "you did nothing" ->
					vary(memory, "I owe you better. Where did I lose you? Give me the order again.",
							"That stings. Say “guard” and I’ll keep between you and trouble.",
							"Point out the one who got through. I owe them a visit.");
			case "do you care about me", "are we friends", "do you like me", "would you miss me" ->
					vary(memory, "I’ve grown rather fond of you. If you repeat that in public I’ll deny every word.",
							"I notice when you go quiet. I used to enjoy the silence.",
							"Look at us. Two faces the same and somehow you’re the one I worry about.");
			case "i'm scared", "i am scared", "i'm afraid", "i feel alone", "i'm lonely", "i'm worried" ->
					vary(memory, "I’m here. What’s weighing on you?",
							"Then we take this slowly. You can tell me the part you left out.",
							"Stay with me a moment. We have time to think.");
			case "i trust you", "i need you", "i missed you", "i miss you" ->
					vary(memory, "Careful. I might get used to hearing that.", "Then let me earn it. What do you need?",
							"You know, I had a very clever answer ready. I’ve forgotten it.");
			case "what can you do", "help", "how do i command you" ->
					"Say “shadow, guard” to keep me close. Point and say “attack that mob”, or send me after the nearest skeleton. I can scout, fetch, cast or bring you home. Try “take me to the Overworld then watch my back”.";
			case "how do i see through your eyes", "how do i see what you see", "can i see what you see" ->
					"Say “shadow, view” and borrow my eyes. Say “shadow, return my sight” when you’ve seen enough.";
			case "can you find things", "what can you sense", "how do i find enemies" ->
					"Tell me “shadow, sense” and what to hunt for. Say “shadow, what do you see?” for what’s in front of me.";
			case "how do we fight", "what's the plan", "what should i cast", "how do we win" ->
					"Freeze them. Then put an energy beam through the ice. That little crack is my favourite sound.";
			case "what should i do next", "what now" -> memory.recentFailure().isEmpty()
					? "Pick a place worth keeping. Tell me “shadow, remember this place as home” and we’ll build from there."
					: "Tell me what you want to try again. This time we’ll make it count.";
			case "will you attack another darkness player", "will you attack darkness", "can you attack allies" ->
					"The Darkness has no throne above you. Give me a name. If a truce binds my hands, you’ll hear about it.";
			default -> "";
		};
	}

	/** Choose the least recently heard line, using only this owner's bounded dialogue history. */
	private static String vary(ShadowConversationMemory memory, String first, String second, String third) {
		int a = -1, b = -1, c = -1;
		for (int i = 0; i < memory.turns().size(); i++) {
			String line = memory.turns().get(i).shadow();
			if (line.startsWith(first)) a = i;
			if (line.startsWith(second)) b = i;
			if (line.startsWith(third)) c = i;
		}
		return a <= b && a <= c ? first : b <= c ? second : third;
	}

	/** Vary the acknowledgement before appending a name. A new target is still the same listener. */
	String engage(String name, boolean defend, boolean ward, boolean visible, boolean high,
			boolean wounded, ShadowConversationMemory memory) {
		if (!visible) return name + " slipped out of sight. I’ll find an angle.";
		if (ward) return name + " has a ward. Let’s see what breaks first.";
		if (defend) return name + " picked the wrong fight. Get behind me.";
		if (wounded) return vary(memory, "Already bleeding? How kind. Leave me ", "I’ll finish ",
				"Almost dead. Don’t waste another strike on ") + name + ".";
		if (high) return vary(memory, "Eyes up. I’ve got ", "Save your arrows. I’ll bring down ",
				"Nothing hides in my sky. Not even ") + name + ".";
		return vary(memory, "I have ", "Leave me ", "My turn. I want ") + name + ".";
	}

	public String accepted(ShadowRequest request) {
		return switch (request.kind()) {
			case FOLLOW -> "Lead on. I’ll watch your back.";
			case STAY -> "Here, then. Let’s see who strays too close.";
			case GUARD -> request.subject().equals("owner") ? "I’ll guard you. Let them try their luck in the dark."
					: "I will guard it. The dark remembers every footstep.";
			case ATTACK -> "A name and a death wish. Let me find them.";
			case DEFEND -> "Stay close. Anyone who reaches for you answers to me.";
			case GET_ITEM -> "Let me search the ground.";
			case CONJURE_ITEM -> "Let’s see what I can tease out of the dark.";
			case SCOUT -> "I’ll go ahead. Keep your blade handy.";
			case RANGE_PREFERENCE -> switch (request.range()) {
				case CLOSE -> "Close enough to see their nerve break. Excellent.";
				case MID -> "I’ll stay within striking distance.";
				case FAR -> "I’ll keep my distance and let the storm speak.";
				case AUTO -> "I’ll choose how close to get.";
			};
			case USE_POWER -> "At your word.";
			case STOP_POWER, STOP -> "Enough, then.";
			default -> "As you wish.";
		};
	}

	/** Speak only the committed outcome of an immediate power order. */
	public String powerResult(String id, boolean success, String reason) {
		if (!success) return failure(reason);
		if ("owner_ward".equals(reason)) return "Your ward is up. Let them waste their best shot.";
		boolean stop = "power_stopped".equals(reason);
		if ("forcefield".equals(id)) {
			return stop ? "My ward is down." : "My ward is up. Let them waste a volley.";
		}
		String name = id.replace('_', ' ');
		if (stop) return switch (id) {
			case "time_freeze" -> "Time moves again. They can finish screaming.";
			case "invisibility" -> "They can see me again.";
			case "nightfall_dominion" -> "I’ve let the night recede.";
			default -> "I’ve released " + name + ".";
		};
		return switch (id) {
			case "time_freeze" -> "Time stands still. Take your pick.";
			case "flight" -> "I’ll take the sky.";
			case "invisibility" -> "Watch their eyes. They’ll be looking for me.";
			case "fireball" -> "A little fire for our guest.";
			case "lightning_strike" -> "Hear that? The sky took our side.";
			case "energy_drain" -> "Their strength tastes exquisite.";
			case "call_hollowed" -> "The Hollowed have answered. Let them hunt.";
			case "blight_ground" -> "The rot has taken root.";
			case "nightfall_dominion" -> "Now the night belongs to us.";
			case "void_beam" -> "A sliver of the void, straight through the dark.";
			case "thunderclap" -> "I do love a loud entrance.";
			case "starfall" -> "I brought the heavens down.";
			case "ice_manipulation" -> "A touch of frost. Shall I break the ice?";
			case "energy_beam" -> "That beam should give them something to think about.";
			case "telekinesis" -> "Away with them.";
			case "breezy_bash" -> "Let them meet the wind.";
			case "super_speed" -> "Try to keep up.";
			case "speed_burst" -> "One step ahead.";
			case "size_shift" -> "They’ll have to look up now.";
			case "double_health" -> "It’ll take more than one blade to put me down.";
			case "vessel_possession" -> "I’ve slipped inside their guard.";
			case "astral_projection" -> "Right behind them. How careless.";
			case "time_shift" -> "I’ve closed the gap.";
			case "plant_healing_acceleration" -> "The roots have mended me.";
			default -> "I’ve cast " + name + ".";
		};
	}

	public String failure(String reason) {
		String cause = reason == null ? "" : reason.toLowerCase(Locale.ROOT);
		return switch (cause) {
			case "gifted_ward" -> "I’m still wearing a borrowed ward. I can raise mine once it breaks.";
			case "owner_warded" -> "Your ward still holds. I’ll save my strength.";
			case "ward_unreachable" -> "Stay in sight, within sixteen blocks. Amethyst can spoil the ward.";
			case "no_target" -> "I can’t see a target. Point one out and I’ll take it from there.";
			case "no_attacker" -> "The trail’s cold. I won’t waste a strike on a guess.";
			case "no_visible_mark" -> "I see none of those in front of you. Face them and try again.";
			case "mark_count" -> "Give me between one and twelve marks.";
			case "no_hostile" -> "Nothing hostile in sight. Point out a target if you want blood.";
			case "lost_mark" -> "I’ve lost the trail. Give me a fresh target.";
			case "countered_or_blocked" -> "Something stopped my spell. Give me a clear shot or break their defences.";
			case "server_work_budget" -> "Too many spells at once. Give me a heartbeat.";
			case "inactive_power" -> "That power is already down.";
			case "friendly_target" -> "Our own bonds shield that target from me.";
			case "protected_target" -> "That target is under protection. My blade can’t reach them here.";
			case "ambiguous_target" -> "Two or more answer to that name. Give me one clear target.";
			case "target_too_far" -> "Bring the target within "
					+ com.powers.companion.combat.ShadowCombatController.PURSUIT_RANGE + " blocks of you. I’ll do the rest.";
			case "amethyst_suppressed" -> "Amethyst is choking my magic. Lead me away from it.";
			case "unknown_power" -> "That spell eludes me. Name another.";
			case "full_energy_required" -> "That rite needs every drop of my strength. Wait until I’m full.";
			case "rite_requires_reveal" -> "Tell me “shadow, reveal yourself” first. The rite needs a body.";
			case "rite_already_active" -> "The rite is already under way.";
			case "dark_crystal_already_carried" -> "You already carry a Dark Crystal. One is enough.";
			case "item_not_found_within_32_blocks" -> "Nothing I can take within 32 blocks. Lead me closer.";
			case "unknown_item", "external_item_not_opted_in" -> "I can’t shape that object. Name another.";
			case "timeout" -> "I ran out of time. Give the order again.";
			case "busy" -> "I’m still following your last order. Say “shadow, stop” to call me off.";
			default -> {
				if (cause.contains("target")) yield "I need a target. Look at your prey or give me a name.";
				if (cause.contains("energy")) yield "My strength is spent. Give the Darkness time to feed me.";
				if (cause.contains("forbidden")) yield "That’s beyond my conjuring. We’ll have to earn it.";
				yield "It slipped my grasp.";
			}
		};
	}

	public String clarification(ShadowRequest request) {
		if ("unknown_name".equals(request.reason())) return "I don’t recognise that name. Give me its full name or ID.";
		return "Which did you mean? " + request.reason() + ".";
	}
}
