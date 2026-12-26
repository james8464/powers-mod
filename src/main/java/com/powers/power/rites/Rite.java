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
	EFFIGY("void_beam", 6, 48, 24, 0xadacaa, "Hollow Print", "Burn a shadow onto a wall or floor. Sneak for a group."),
	HORIZON("gravity_displacement", 7, 65, 42, 0x69d7eb, "Event Horizon", "Consumes terrain and creatures. Use repeated Lightning Strikes."),
	SUNDERING("thunderclap", 6, 54, 36, 0xd59065, "Sundering", "Split earth and launch grounded foes. Sneak to shock without digging."),
	RECLAIM("plant_healing_acceleration", 4, 32, 16, 0x86c582, "Reclamation", "Mend nearby earth torn up by magic in the last two minutes."),
	TREMOR("telekinesis", 2, 12, 6, 0xe3bf93, "Tremorsense", "Stand on solid ground to sense hostile footsteps, even below you."),
	LODESTONE("gravity_displacement", 3, 28, 18, 0xadbfce, "Magnetism", "Aim at a lodestone to draw nearby arrows out of flight."),
	REFUGE("forcefield", 5, 48, 30, 0xffdb75, "Last Sanctuary", "Aim at a bell to shelter villagers and mend matching wards."),
	SILENCE("dimensional_anchor", 8, 62, 45, 0xbeb3de, "Great Silence", "Aim at amethyst from afar to extend its reach. Break it to end the spell.");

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
