package com.powers.companion;

import com.powers.realm.Bellwake;
import com.powers.realm.ColourKingdom;
import com.powers.realm.WatchPost;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Shadow's account of the two bells. Only the owner's discovered memories open the last page. */
final class BellwakeWitness {
	private static final Pattern PASSENGER = Pattern.compile(
			"^(?:who|what|how|why|was|did|tell me|explain) .*\\b(?:eighth (?:fare|passenger|traveller|traveler)|"
					+ "the open door|iven.s daughter|let (?:it|them) in)\\b.*");
	private static final Pattern SUBJECT = Pattern.compile(
			"\\b(last ferry|sunken orrery|unwritten names|bellwake|bellwake's|bell keeper|bellkeeper|iven|mara|third bell|cracked bell|twenty[- ]three stars|23 stars)\\b");
	private static final Pattern FOLLOW = Pattern.compile(
			"(?:and )?(?:then|go on|what next|what happened next|tell me more|what about (?:him|her|you)|"
					+ "why|why me|where is he|who was missing|what do i do|how do i answer|what do you want|were you there)[?!. ]*");
	private static final Pattern TESTIMONY = Pattern.compile("\\b(Bellwake|Mara|Iven|whole world one face)\\b");

	private BellwakeWitness() {}

	static boolean passenger(String question) {
		return PASSENGER.matcher(question).matches();
	}

	static String answer(String question, List<ShadowConversationMemory.Turn> turns, Supplier<List<String>> discovered) {
		String q = question.strip().toLowerCase(Locale.ROOT).replace('’', '\'');
		String last = turns.isEmpty() ? "" : turns.getLast().shadow();
		boolean follow = FOLLOW.matcher(q).matches() && TESTIMONY.matcher(last).find();
		if (q.matches(".*\\b(who (made|created|forged) (the )?darkness|where did (the )?darkness come from|origin of (the )?darkness|why (is darkness an infection|do you look like me)|who (are|were) the unseen)\\b.*")) {
			return "The Unseen erased a street in Bellwake. The first bearer taught his shadow to remember it. That was how Darkness began.";
		}
		if (follow && last.contains("how Darkness began") || q.contains("why did the crystals reject")) {
			return "Every mirror in Bellwake showed his face. The crystals fled before he could give the whole world one face.";
		}
		if (follow && last.contains("whole world one face")) {
			return "The infection kept practising. Look at my hands. Look at yours. Tell me which of us you think it drew first.";
		}
		if (passenger(q) || FOLLOW.matcher(q).matches() && last.contains("eighth fare")) {
			var log = discovered.get();
			for (var k : ColourKingdom.ALL) {
				var post = WatchPost.at(k.ordinal());
				if (!log.contains(post.key())) {
					return (last.contains("eighth fare") ? "You want a name. Take a brush to " :
							"Ask who held the door. Start at ") + post.place + " in " + k.capital()
							+ ". The copper at " + post.plate.toShortString() + " remembers the eighth fare.";
				}
			}
			if (last.contains("carried her")) {
				return "He invited it in. You did the same when you first called me. Shall I tell you what the difference is?";
			}
			return "Iven’s daughter was asleep. Something carried her across. He saw its hands and opened the door anyway. That was the eighth fare.";
		}
		if (last.contains("what the difference is?") && (FOLLOW.matcher(q).matches()
				|| q.matches("(?:yes|please|tell me|what.s the difference|what is it)[?!. ]*")))
			return "You can still order me to leave. Iven never learned how.";
		if (!follow && !SUBJECT.matcher(q).find()) return "";
		if (q.contains("my sword") || q.contains("my blade") || q.contains("my weapon")) return "";
		List<String> memories = discovered.get();
		String power = Bellwake.answer(memories);
		if (q.contains("where") && q.contains("mara") || q.contains("choice") || q.contains("decis")
				|| q.contains("ferry") || q.contains("orrery") || q.contains("unwritten names")
				|| q.contains("harbour") || q.contains("outcome") || q.contains("journey")) {
			String reaction = com.powers.realm.BellwakeStory.shadow(memories);
			return reaction.isEmpty() ? "Walk east to X 280, then north to Z -264. Read the stone in Light and Darkness. At the Last Ferry you’ll see which account survived." : reaction;
		}
		boolean complete = Bellwake.complete(memories);
		if (opinion(q) || q.contains("were you there")) {
			return power.isEmpty()
					? "I was under the stairs at Bellwake. I heard the sky break. I want to hear a mortal give it an order for once. Answer the third bell."
					: "You answered Bellwake. For one breath the sky waited for your permission to move. Imagine making it wait a little longer.";
		}
		if (follow && last.contains("inside the First Vessel") || q.contains("third bell") || q.contains("answer") || q.contains("what do i do")
				|| q.contains("what next") || q.contains("journal") || q.contains("progress")) {
			return next(memories, power, complete);
		}
		if (q.contains("mara") || q.contains("who was missing") || q.contains("blank")
				|| q.contains("iven") || q.contains("keeper") || q.contains("where is he")
				|| follow && last.contains("Mara")) {
			if (!power.isEmpty()) return "Iven heard you. " + next(memories, power, true);
			if (complete) return "Iven was the twenty-third. Press your ear to the silence between blows. He’s still ringing that cracked bell inside the First Vessel.";
			if (last.contains("Mara wrote") && follow) return next(memories, power, false);
			return q.contains("mara") || q.contains("blank") || q.contains("missing") || follow && last.contains("Mara")
					? "Mara wrote twenty-two names and left one line blank. I watched her sharpen the quill three times before she gave up."
					: "Iven rang the cracked bell twice. Once to warn them. Once to guide them home. Yet Mara left a blank in her ledger.";
		}
		if (q.contains("star") || q.contains("power") || follow && last.contains("held both")) {
			return "Twenty-three ordinary acts rose as stars over Bellwake. An old woman’s umbrella became a forcefield. Mara counted only twenty-two names.";
		}
		if (q.contains("concord") || q.contains("court") || q.contains("vessel") || follow) {
			return "The Concord froze Bellwake’s last perfect moment. The Court cut every name loose. The First Vessel held both to save a town. Look up.";
		}
		return "At Bellwake the sky fell so low the weathervane scratched it. I heard the bell twice. Then the First Vessel opened both hands.";
	}

	static boolean opinion(String question) {
		String q = question.toLowerCase(Locale.ROOT);
		return q.contains("why me") || q.contains("what do you want") || q.contains("what about you");
	}

	private static String next(List<String> memories, String power, boolean complete) {
		if (!power.isEmpty()) return "You answered Bellwake with " + power.replace('_', ' ')
				+ ". I heard the echo turn back. Something on the other side knows your voice now.";
		if (complete) return "Take a bell to Middleworld. Hold it in your off hand and cast an innate power. Choose carefully. Bellwake will remember your answer.";
		int light = 0, dark = 0;
		for (int i = 1; i <= 6; i++) {
			if (memories.contains("light_memory_" + i)) light++;
			if (memories.contains("dark_memory_" + i)) dark++;
		}
		return "Six memories in Light. Six in Darkness. You have " + light + " in Light and " + dark
				+ " in Darkness. Check /powers bellwake. Bring me both accounts.";
	}
}
