package com.powers.realm;

import com.powers.realm.worldgen.RealmAtlas;
import java.util.List;

/** Two independent testimonies converge on a crossing. Keys are permanent save identities. */
public enum BellwakeStory {
	NIA(RealmAtlas.LIGHT, "Nia", "The Sunken Orrery", 0xF5D471,
			"I sent a kite across the river with every survivor’s name. It came back older than me. Help me find out how long we have been here.",
			"Send the kite • Slow Falling", "Hold the minute • Resistance",
			"If I start the clock, everyone here will age. If I leave it stopped, my little brother will never grow tall enough to see over the parapet.",
			"Yesterday he lost a tooth. I had forgotten children did that. He wants to meet you.",
			"I stayed beside him until I knew every line in his hand. Tonight I’ll draw him a window.",
			new Scene("Kite loom", -68, 0, Task.PAPER, "Hold paper in either hand at the loom.",
					"Rain darkens the paper. A child has drawn two banks of a river and a dotted line between them."),
			new Scene("Telescope", 68, 0, Task.SKY, "Look straight up beneath the telescope.",
					"Through the cracked lens you watch the same swallow cross the same inch of sky, over and over."),
			new Scene("Pendulum", 0, -68, Task.CAST, "Use an innate power beneath the split clock.",
					"The pendulum jumps a tooth. Behind a wall a boy takes his first breath in three centuries.")),
	KES(RealmAtlas.DARK, "Kes", "House of Unwritten Names", 0xACBBC9,
			"I cut the names out of the Court rolls. It saved our lives. Now my mother walks past me in the street. Bring me the last page.",
			"Restore the names • Night Vision", "Seal the names • Speed",
			"My mother could find me again. So could the Regent. Whose hands do you trust with a list of the living?",
			"She knew me by the way I knock. Three taps, a pause, then one. We have started a watch for the Regent.",
			"She passed me again today. This time I walked beside her and asked her name. She told me.",
			new Scene("Burnt registry", -68, 0, Task.CROUCH, "Crouch beside the open stone ledger.",
					"A second hand has written in the soot. ‘Please leave me out. I like the name I chose.’"),
			new Scene("Court scales", 68, 0, Task.EMPTY, "Stand before the scales with both hands empty.",
					"The white stone rises. The price of a true name is another person who still remembers it."),
			new Scene("Broken bell", 0, -68, Task.CAST, "Use an innate power under the broken bell.",
					"A roll of names unspools from the clapper. The last signature is your own, still wet.")),
	MARA(RealmAtlas.BETWEEN, "Mara", "The Last Ferry", 0x6ED7D0,
			"I have one crossing left in this hull. You know what it costs to move a minute and what a name can buy. Walk the quay with me.",
			"Launch the ferry • Water Breathing", "Light a new harbour • Regeneration",
			"The current will take us home once. We can also break the hull for timber and build a home here for the next ones who come through.",
			"I counted the people coming down the gangplank instead of the people we lost. My hands have stopped shaking.",
			"The keel is a roof beam now. At high tide you can still hear it creak. We’ve kept a room for you.",
			new Scene("Ferry lantern", -68, 0, Task.LIGHT, "Hold a torch or lantern in either hand by the mooring.",
					"The flame bends upriver. Someone on the far bank answers by uncovering a lamp."),
			new Scene("Shattered lens", 68, 0, Task.SKY, "Look straight up at the lighthouse.",
					"Twenty-three points of light travel across the lens. One of them is walking on the water."),
			new Scene("Archive", 0, -68, Task.BELL, "At the open ledger, cast an innate power with a bell in your off hand.",
					"A drop of ink falls upward. The book opens to a drawing of the ferry, with two courses traced in the margin."));

	enum Task { PAPER, SKY, CAST, CROUCH, EMPTY, LIGHT, BELL }
	record Scene(String name, int dx, int dz, Task task, String instruction, String discovery) {}

	final RealmAtlas realm;
	final String name, place, intro, first, second, dilemma, yes, no;
	final int color;
	final List<Scene> scenes;
	final String key;

	BellwakeStory(RealmAtlas realm, String name, String place, int color, String intro, String first, String second,
			String dilemma, String yes, String no, Scene west, Scene east, Scene north) {
		this.realm = realm;
		this.name = name;
		this.place = place;
		this.color = color;
		this.intro = intro;
		this.first = first;
		this.second = second;
		this.dilemma = dilemma;
		this.yes = yes;
		this.no = no;
		this.scenes = List.of(west, east, north);
		this.key = "bellwake_" + realm.path() + "_";
	}

	static BellwakeStory of(RealmAtlas realm) {
		return switch (realm) {
			case LIGHT -> NIA;
			case DARK -> KES;
			case BETWEEN -> MARA;
		};
	}

	int decision(List<String> log) {
		return log.contains(key + "1") ? 1 : log.contains(key + "2") ? 2 : 0;
	}

	boolean available(List<String> log) {
		return this != MARA || NIA.decision(log) != 0 && KES.decision(log) != 0 && Bellwake.complete(log);
	}

	Scene next(List<String> log) {
		if (!log.contains(key + "met") || !available(log) || decision(log) != 0) return null;
		boolean reverse = this == KES || this == MARA && NIA.decision(log) == 2;
		for (int i = 0; i < 3; i++) {
			int index = reverse && i < 2 ? 1 - i : i;
			if (!log.contains(key + "site" + index)) return scenes.get(index);
		}
		return null;
	}

	boolean mayChoose(List<String> log) {
		return available(log) && decision(log) == 0 && log.contains(key + "met") && next(log) == null;
	}

	String memory(List<String> log) {
		return switch (this) {
			case NIA -> switch (MARA.decision(log)) {
				case 1 -> decision(log) == 1 ? "He steered the boat. He could see over the rail all by himself." : "I flew the kite ahead of the boat. He watches it from the window I drew him.";
				case 2 -> "The first thing I built on the quay was a kite shop. There’s a hook above the door for yours.";
				default -> decision(log) == 1 ? yes : no;
			};
			case KES -> switch (MARA.decision(log)) {
				case 1 -> decision(log) == 1 ? "I read the passenger list aloud. For the first time, I got to say my own name." : "No manifest. I knew every passenger by their knock.";
				case 2 -> decision(log) == 1 ? "I carve names over doors now. Mine is the first house on the left." : "At this harbour you choose a new name at the gate. Mine is still Kes.";
				default -> decision(log) == 1 ? yes : no;
			};
			case MARA -> decision(log) == 1 ? yes : no;
		};
	}

	public static String outcome(List<String> log) {
		if (MARA.decision(log) == 0) return "";
		return (NIA.decision(log) == 1 ? "A boy a year taller " : "A boy forever eight ")
				+ (KES.decision(log) == 1 ? "calls every family by name " : "recognises each family by its knock ")
				+ (MARA.decision(log) == 1 ? "as the ferry comes home." : "as the new harbour opens its gates.");
	}

	String afterword(List<String> log) {
		return switch (this) {
			case NIA -> decision(log) == 1
					? "My brother has grown out of his boots. I’m sending you the laces. They’re just long enough for the tail of a kite."
					: "Today he asked why I keep drawing the sun in a different place. I told him about you. He made me draw you in the window too.";
			case KES -> decision(log) == 1
					? "The Regent came for the register. Every house answered the door when he called my name. He went away empty-handed."
					: "Mother calls me neighbour. She saved me a seat at her table. I never thought that word could mean so much.";
			case MARA -> decision(log) == 1
					? "Iven taught his daughter to steer by the kite star. I am learning to sleep through the sound of bells."
					: "We fixed the bell above the harbour gate. When somebody arrives we give them the rope. They decide whether to ring it.";
		};
	}

	public static String testimony(List<String> log, String question) {
		if (question.matches(".*\\bnia\\b.*")) {
			if (question.contains("where") || NIA.decision(log) == 0) return "Nia waits beneath the orrery in Light, X 280, Z -264. Bring paper. She still thinks the wind can read.";
			return NIA.decision(log) == 1 ? "Nia’s brother is growing up because of you. Do you suppose he’ll thank you for growing old?"
					: "You held a whole town inside one minute for Nia. And they call me cruel.";
		}
		if (question.matches(".*\\bkes\\b.*")) {
			if (question.contains("where") || KES.decision(log) == 0) return "Kes keeps the crossing in Darkness, X 280, Z -264. Go with empty hands. He has a horror of scales.";
			return KES.decision(log) == 1 ? "You let Kes publish the names. The Regent and I both read."
					: "You struck the names from the record. Clever. Now only I know where to look.";
		}
		if (question.contains("where") && question.contains("mara")) return "In Middleworld. X 280, Z -264. Bring light for her lamp and a bell for her brother.";
		return shadow(log);
	}

	public static String shadow(List<String> log) {
		if (log.contains("bellwake_reunion")) return MARA.decision(log) == 1
				? "I heard the fourth note. Iven crossed safely. Who do you suppose brought the empty boat back to me?"
				: "I walked through your new harbour yesterday. Nobody asked my name. Your hospitality will be remembered.";
		if (MARA.decision(log) != 0) return outcome(log) + (MARA.decision(log) == 1
				? " You sent my witnesses away. How inconvenient." : " A harbour between worlds. And who, precisely, will guard the door while you sleep?");
		if (KES.decision(log) != 0) return KES.decision(log) == 1
				? "You let Kes publish the names. The Regent and I both read." : "You struck the names from the record. Clever. Now only I know where to look.";
		if (NIA.decision(log) != 0) return NIA.decision(log) == 1
				? "You gave Nia her tomorrow. One day she’ll ask you to take it back." : "You held a whole town inside one minute for Nia. And they call me cruel.";
		return "";
	}
}
