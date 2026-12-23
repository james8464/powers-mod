package com.powers.realm;

import com.powers.realm.worldgen.RealmAtlas;
import java.util.List;

/** Two independent records converge on a crossing. Keys are permanent save identities. */
public enum BellwakeStory {
	ORRERY(RealmAtlas.LIGHT, "Orrery", "The Sunken Orrery", 0xF5D471,
			"The brass plate shows a city struck from a map. Every street is gone. Yet the ink still casts a shadow.",
			"Start the clock • Slow Falling", "Hold the minute • Resistance",
			"The Unseen could erase a city between ticks. The Concord stopped time here. Turn the key and the children grow up. So does the infection.",
			"The minute hand moves. A child’s height mark rises a finger above the last. Black veins climb the timber beside it.",
			"A swallow hangs in the air above its nest. Under the eaves, the first black root freezes just short of an egg.",
			new Scene("Kite loom", -68, 0, Task.PAPER, "Hold paper in either hand at the loom.",
					"Rain darkens the paper. A child has drawn two banks of a river and a dotted line between them."),
			new Scene("Telescope", 68, 0, Task.SKY, "Look straight up beneath the telescope.",
					"Through the cracked lens you watch the same swallow cross the same inch of sky, over and over."),
			new Scene("Pendulum", 0, -68, Task.CAST, "Use an innate power beneath the split clock.",
					"The pendulum jumps a tooth. Behind a wall a boy takes his first breath in three centuries.")),
	REGISTRY(RealmAtlas.DARK, "Registry", "House of Unwritten Names", 0xACBBC9,
			"The Court recorded the first successful recovery here. A whole street grew back from one man’s shadow. Every door opened with his key.",
			"Restore the names • Night Vision", "Seal the names • Speed",
			"The register lets the lost find one another. A second set of letters is forming underneath. Something in the ink is learning to read.",
			"Lights come on beside each name. One more light shines under the binding.",
			"The pages fuse. Somewhere in the dark, a family invents a knock that only they know.",
			new Scene("Burnt registry", -68, 0, Task.CROUCH, "Crouch beside the open stone ledger.",
					"A second hand has written in the soot. ‘Please leave me out. I like the name I chose.’"),
			new Scene("Court scales", 68, 0, Task.EMPTY, "Stand before the scales with both hands empty.",
					"The white stone rises. The price of a true name is another person who still remembers it."),
			new Scene("Broken bell", 0, -68, Task.CAST, "Use an innate power under the broken bell.",
					"A roll of names unspools from the clapper. The last signature is your own, still wet.")),
	FERRY(RealmAtlas.BETWEEN, "Ferry", "The Last Ferry", 0x6ED7D0,
			"The manifest lists the same ship twice. One carried survivors. The other arrived before it sailed. Its only cargo was a shadow.",
			"Launch the ferry • Water Breathing", "Light a new harbour • Regeneration",
			"The keel holds enough crystal for a single crossing or a beacon. Send the survivors home with whatever followed them, or leave a light for the next lost city?",
			"The wake crosses the river. A second wake turns back halfway.",
			"At high tide the old keel shines through the roof of the new harbour. Far offshore another light answers.",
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
			case LIGHT -> ORRERY;
			case DARK -> REGISTRY;
			case BETWEEN -> FERRY;
		};
	}

	int decision(List<String> log) {
		return log.contains(key + "1") ? 1 : log.contains(key + "2") ? 2 : 0;
	}

	boolean available(List<String> log) {
		return this != FERRY || ORRERY.decision(log) != 0 && REGISTRY.decision(log) != 0 && Bellwake.complete(log);
	}

	Scene next(List<String> log) {
		if (!log.contains(key + "met") || !available(log) || decision(log) != 0) return null;
		boolean reverse = this == REGISTRY || this == FERRY && ORRERY.decision(log) == 2;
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
		return decision(log) == 1 ? yes : no;
	}

	public static String outcome(List<String> log) {
		if (FERRY.decision(log) == 0) return "";
		return (ORRERY.decision(log) == 1 ? "A boy a year taller " : "A boy forever eight ")
				+ (REGISTRY.decision(log) == 1 ? "calls every family by name " : "recognises each family by its knock ")
				+ (FERRY.decision(log) == 1 ? "as the ferry comes home." : "as the new harbour opens its gates.");
	}

	public static String shadow(List<String> log) {
		if (log.contains("bellwake_reunion")) return FERRY.decision(log) == 1
				? "I heard the fourth note. Iven crossed safely. Who do you suppose brought the empty boat back to me?"
				: "I walked through your new harbour yesterday. Nobody asked my name. Your hospitality will be remembered.";
		if (FERRY.decision(log) != 0) return outcome(log) + (FERRY.decision(log) == 1
				? " You sent my witnesses away. How inconvenient." : " A harbour between worlds. And who, precisely, will guard the door while you sleep?");
		if (REGISTRY.decision(log) != 0) return REGISTRY.decision(log) == 1
				? "You published the names. The Regent and I both read." : "You struck the names from the record. Clever. Now only I know where to look.";
		if (ORRERY.decision(log) != 0) return ORRERY.decision(log) == 1
				? "You started the clock. Now the infection has time to grow." : "You held a whole town inside one minute. And they call me cruel.";
		return "";
	}
}
