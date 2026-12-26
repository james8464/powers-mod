package com.powers.power.rites;

import java.util.List;
import java.util.Locale;

/** The eleven glyphs on the astrolabe. Each draws on an existing school of magic. */
public enum Rite {
	SUN("starfall", 9, 100, 90, 0xffbb51, "Sunfall", "Raise a sun. Aim and cast again to hurl it. Burns a crater."),
	MOON("gravity_displacement", 8, 80, 75, 0xabdaff, "Moonfall", "Draw down the moon. Cast again to launch it. Tears out a crater."),
	QUICKENING("time_freeze", 5, 35, 35, 0xffdb8b, "Hour Tide", "Rush daylight forward. Cast again to halt the tide."),
	REWIND("time_shift", 7, 60, 90, 0x62e1cb, "Last Thread", "Anchor your life for 60s. Recast or take lethal damage to return."),
	REWRITE("plant_healing_acceleration", 6, 55, 45, 0x99db82, "Worldweave", "Change the local biome. Cast again within 60s to undo."),
	STILLSTRIDE("super_speed", 5, 36, 25, 0x89f1fc, "Stillstride", "Outrun nearby mobs and projectiles. Recast to stop."),
	STORMHEART("lightning_strike", 7, 64, 40, 0x8daeff, "Stormheart", "Take flight in a storm. Recast to dive. Sneak and recast to land."),
	GRIP("telekinesis", 2, 24, 8, 0xff5b68, "Red Grip", "Seize a mob. Recast to throw. Sneak and recast to crush."),
	GAZE("energy_beam", 3, 28, 10, 0xff8653, "Ember Eyes", "Sweep twin rays through enemies and trees. Recast to stop."),
	SUNDER("energy_drain", 4, 40, 18, 0xffdcab, "Unbinding", "Unravel a creature into a cloud of dust."),
	EFFIGY("void_beam", 6, 48, 24, 0xbaaeda, "Hollow Print", "Sever a creature from its shadow. A fatal hit leaves an imprint.");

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

	public boolean celestial() { return this == SUN || this == MOON; }
}
