package com.powers.power.rites;

import java.util.List;
import java.util.Locale;

/** The glyphs on the astrolabe. Each draws on an existing school of magic. */
public enum Rite {
	QUICKENING("time_freeze", 5, 35, 35, 0xffdb8b, "Hour Tide", "Hold to race through a day. Release to stop."),
	REWIND("time_shift", 7, 60, 90, 0x62e1cb, "Last Thread", "Anchor your life for 60s. Recast or take lethal damage to return."),
	REWRITE("plant_healing_acceleration", 6, 55, 45, 0x99db82, "Worldweave", "Sneak for a second biome. Recast within 60s to undo."),
	STILLSTRIDE("super_speed", 5, 36, 25, 0x89f1fc, "Stillstride", "Outrun nearby mobs and projectiles. Recast to stop."),
	STORMHEART("lightning_strike", 7, 64, 40, 0x8daeff, "Stormheart", "Take flight in a storm. Recast to dive. Sneak and recast to land."),
	GRIP("telekinesis", 2, 24, 8, 0xff5b68, "Red Grip", "Hold, scroll to move. Left crushes, right rends. Release to throw."),
	GAZE("energy_beam", 3, 28, 10, 0xff8653, "Ember Eyes", "Hold to cut through enemies and trees. Release to stop."),
	SUNDER("energy_drain", 4, 40, 18, 0xffdcab, "Unbinding", "Snap a creature into dust. Sneak to sweep a group."),
	EFFIGY("void_beam", 6, 48, 24, 0xbaaeda, "Hollow Print", "Sever a creature from its shadow. Sneak to mark a group."),
	HORIZON("gravity_displacement", 7, 65, 42, 0x69d7eb, "Event Horizon", "Pull creatures into a gravity well. Cast again to eject them."),
	CHOIR("starfall", 8, 78, 54, 0xffcc86, "Meteor Choir", "Call six falling stars. A gravity well draws them to its heart.");

	public static final List<Rite> DIAL = List.of(values());
	public final String key;
	public final String school;
	public final int rank;
	public final int cost;
	public final int recovery;
	public final int color;
	public final String title;
	public final String hint;

	Rite(String school, int rank, int cost, int recovery, int color, String title, String hint) {
		this.key = name().toLowerCase(Locale.ROOT);
		this.school = school;
		this.rank = rank;
		this.cost = cost;
		this.recovery = recovery;
		this.color = 0xff000000 | color;
		this.title = title;
		this.hint = hint;
	}

	public boolean channelled() {
		return this == QUICKENING || this == GAZE || this == GRIP;
	}

}
