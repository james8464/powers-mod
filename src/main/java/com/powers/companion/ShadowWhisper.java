package com.powers.companion;

import net.minecraft.server.level.ServerPlayer;

import java.util.regex.Pattern;

/** A question about our bond never summons a body, opens a camera or enters dialogue history. */
final class ShadowWhisper {
	enum Question { NONE, MIND, PRESENCE, WITNESS, CONFIDENCE, MY_EYES, YOUR_EYES }

	private static final Pattern OPENING=Pattern.compile("^(?:(?:and|but|so|wait|then|be honest|tell me|tell me honestly)[, ]+)?"
			+"(?:(?:can|could|would) you tell me )?");
	private static final Pattern END=Pattern.compile("(?: (?:right now|now|at the moment|too|as well|anymore|still|please))?[?!. ]*$");
	private static final Pattern MIND=Pattern.compile("(?:(?:are you|is (?:this|that|it|your voice|shadow)) (?:really |still )?(?:all |just |only )?"
			+"(?:in(?:side)? my (?:head|mind|thoughts)|my imagination|a voice in my head|real)"
			+"|am i (?:just |really )?(?:imagining (?:you|this|things|your voice|all (?:of )?this)|hearing (?:voices|things)|talking to myself)"
			+"|(?:did i make you up|do you (?:live|exist) (?:only )?in my (?:head|mind)|are you real or am i (?:just )?imagining (?:you|things)))");
	private static final Pattern PRESENCE=Pattern.compile("(?:are you (?:still |really )?(?:hidden|visible|invisible|concealed|revealed|out in the open|"
			+"inside the blade|(?:back )?in (?:my|the) (?:blade|sword)|dismissed|here|with me)|(?:can|could) you be (?:heard|seen)"
			+"|(?:are you|is your (?:body|voice)) (?:visible|invisible|hidden|audible) to (?:me|others|everyone|anyone else|other players))");
	private static final String PERSON="(?!(?:you|i|we)\\b)(?:anyone|anybody|someone|somebody|everyone|everybody|people|others|(?:the |other |nearby )?players?"
			+"|(?:my|our|that|this|the) (?:friends?|team|teammates?|player|guy|people nearby|person|players?)|[a-z0-9_]{1,16})(?: else| here| nearby| around us)?";
	private static final String NOTICE="(?:see|hear|notice|spot|detect|sense|read)(?: (?:or|and) (?:see|hear))?";
	private static final String SECRET="(?:you|us|this|me talking to you|that|your (?:voice|words|messages?|replies)|"
			+"what (?:i|we|you) (?:say|said|type)|(?:our|this|the) (?:chat|conversation|message|whisper))";
	private static final Pattern WITNESS=Pattern.compile("(?:(?:who(?: else)? (?:can|could|would)|can (?:that|this) (?:person|player|friend)) "
			+"(?:see|notice|spot) you|who(?: else)? (?:sees|notices) you)");
	private static final Pattern AUDIENCE=Pattern.compile("(?:(?:can|could|will|would|did|do|does) "+PERSON+" (?:still |actually |really )?"+NOTICE+" "+SECRET+"(?: (?:and|or) (?:hear|see) you)?"
			+"|who(?: else)? (?:(?:can|could|did|will) "+NOTICE+"|sees|hears|notices) "+SECRET
			+"|(?:why )?am i the only one (?:who|that) (?:can )?(?:"+NOTICE+"|sees|hears) you"
			+"|(?:can|could) only i (?:see|hear) you|(?:is|are) "+PERSON+" (?:able to "+NOTICE+"|listening to|watching) you)");
	private static final Pattern CONFIDENCE=Pattern.compile("(?:(?:is|will) (?:this|that|our chat|our conversation|this conversation|this chat|what i say)"
			+" (?:stay |be )?(?:private|a secret|between us|just between us|public)|(?:can|should|do) i (?:tell|warn) "+PERSON+" (?:about you|you'?re here)"
			+"|(?:do|does|will|would) "+PERSON+" know (?:about you|you(?:'re| are) here|you exist|i(?:'m| am) talking to you)"
			+"|(?:will|would|did) (?:i|that|this|talking to you) give you away|can anyone else hear (?:me|what you(?:'re| are) saying))");
	private static final Pattern MY_EYES=Pattern.compile("(?:(?:can|could|do) you (?:actually |really )?"
			+"(?:(?:see|look|watch) (?:through|with|out of) my eyes|see (?:what i (?:can )?see|(?:what|where) i(?:'m| am) looking(?: at)?)|(?:read|hear) my (?:mind|thoughts))"
			+"|are you (?:using my eyes|(?:looking|seeing|watching) through my eyes))");
	private static final Pattern YOUR_EYES=Pattern.compile("(?:(?:can|could|how (?:do|can)) i (?:(?:look|see) through your eyes|borrow your eyes|see what you see)"
			+"|am i (?:seeing|looking) through your eyes)");

	private ShadowWhisper() {}

	static Question question(String line) {
		if (line==null || line.length()>ShadowRequest.MAX_MESSAGE_LENGTH) return Question.NONE;
		String q=END.matcher(OPENING.matcher(ShadowFieldGuide.normalize(line)).replaceFirst("")).replaceFirst("");
		if (MIND.matcher(q).matches()) return Question.MIND;
		if (PRESENCE.matcher(q).matches()) return Question.PRESENCE;
		if (MY_EYES.matcher(q).matches()) return Question.MY_EYES;
		if (YOUR_EYES.matcher(q).matches()) return Question.YOUR_EYES;
		if (WITNESS.matcher(q).matches()) return Question.WITNESS;
		if (AUDIENCE.matcher(q).matches()) return Question.PRESENCE;
		if (CONFIDENCE.matcher(q).matches()) return Question.CONFIDENCE;
		return Question.NONE;
	}

	static Question question(ShadowRequest request) {
		return switch (request.kind()) {
			case CONVERSE, DIAGNOSE -> question(request.original());
			default -> Question.NONE;
		};
	}

	static boolean answer(ServerPlayer owner,ShadowRequest request) {
		return whisper(owner,question(request));
	}

	// Ordinary, unaddressed chat remains public. Only accept the same narrow questions
	// during this owner's existing focus, even if still inside the public reply cooldown.
	static boolean followUp(ServerPlayer owner,String line) {
		if (!ShadowChatContext.focused(owner)) return false;
		Question q=question(line);
		if (q==Question.NONE) return false;
		if (!PrivateCompanionManager.eligible(owner)) {
			ShadowCompanionMessaging.explainLock(owner);
			return true;
		}
		return whisper(owner,q);
	}

	private static boolean whisper(ServerPlayer owner,Question q) {
		if (q==Question.NONE) return false;
		ShadowCompanionMessaging.replyPrivate(owner,reply(owner,q));
		return true;
	}

	private static String reply(ServerPlayer owner,Question q) {
		var id=owner.getUUID();
		var body=PrivateCompanionManager.body(id).filter(b -> b.isAlive() && !b.isRemoved()).orElse(null);
		if (body==null) {
			if (!PrivateCompanionManager.requested(id)) {
				if (q==Question.YOUR_EYES || q==Question.MY_EYES)
					return "I’m in the blade. No eyes to lend you. Call me out first.";
				return "I’m in the blade. You can still hear me. Nobody else gets so much as a whisper.";
			}
			return PrivateCompanionManager.isRevealed(id)
					? "No body yet. You’ve let my voice out, though. Say ‘Shadow, hide’ before the others hear us."
					: "No body yet. Just my voice in your head. Keep it that way if you want us unnoticed.";
		}
		if (q==Question.MY_EYES || q==Question.YOUR_EYES) {
			if (ShadowSight.active(owner)) return "Those are my eyes you’re using. Your body stayed behind. Crouch to take your sight back.";
			if (q==Question.MY_EYES) return "I can follow your aim. Point at a creature and tell me to take it down. Your thoughts are still yours.";
			return "Come within thirty-two blocks. Say ‘Shadow, let me see through your eyes’. Find somewhere safe to leave your body first.";
		}
		if (!PrivateCompanionManager.isRevealed(id)) return switch (q) {
			case MIND -> "You wish you’d imagined me. I’m in your head. Only you see me, only you hear me.";
			case CONFIDENCE -> "Keep my name to yourself. They can’t see or hear me. I’d rather they found out the hard way.";
			default -> "Only you can see or hear me. If your friend asks, you were talking to yourself.";
		};
		String seen=body.isInvisible() ? "My body’s invisible, but my voice carries." : "I’m revealed. Anyone with a clear view can see me.";
		if (q==Question.MIND) seen="You didn’t imagine me. "+seen;
		if (q==Question.WITNESS && !body.isInvisible()) {
			String name=witness(owner,body);
			if (!name.isEmpty()) seen=name+" has a clear view of me. I’d keep our little arrangement quiet.";
		}
		return seen+" This whisper stays between us. Our usual words reach everyone. Say ‘Shadow, hide’.";
	}

	/** Only the player under the owner's crosshair can be named. Never look up a name supplied in chat. */
	private static String witness(ServerPlayer owner,ShadowCompanionEntity body) {
		if (!ShadowSenses.bound(owner,body) || ShadowSight.active(owner) || owner.getCamera()!=owner
				|| ShadowMagicState.actionsSuppressed(body)
				|| !(ShadowSenses.sight(owner).entity() instanceof ServerPlayer player) || player==owner
				|| !ShadowSenses.observable(owner,player) || !owner.hasLineOfSight(player)
				|| player.distanceToSqr(body)>32*32 || !ShadowSenses.loaded(owner.level(),player.getEyePosition(),body.getEyePosition())
				|| !ShadowQuarry.inView(player.getLookAngle(),body.getEyePosition().subtract(player.getEyePosition()))
				|| !player.hasLineOfSight(body)) return "";
		return player.getScoreboardName();
	}
}
