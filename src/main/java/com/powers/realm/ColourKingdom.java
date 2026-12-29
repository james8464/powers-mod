package com.powers.realm;

import java.util.List;
import java.util.Locale;

/** Fixed survey points in the outer Middleworld. The first seven entries are stable save IDs. */
public enum ColourKingdom {
	RED("Red", "Emberwatch", 0, -1, 0xE64836),
	ORANGE("Orange", "Coppercross", 1, -1, 0xEE8529),
	YELLOW("Yellow", "Sunspire", 1, 0, 0xF6D342),
	GREEN("Green", "Elderbough", 1, 1, 0x62C853),
	BLUE("Blue", "Tidehaven", -1, 1, 0x53BFF3),
	INDIGO("Indigo", "Nightglass", -1, 0, 0x6969DA),
	VIOLET("Violet", "Irisfall", -1, -1, 0xCD73DA);

	public static final int HUB_X = 8;
	public static final int HUB_Z = -3064;
	public static final int HUB_FLOOR_Y = 67;
	public static final int LAUNCH_X = 22;
	public static final int LAUNCH_FLOOR_Y = 66;
	public static final int LAUNCH_Z = 52;
	public static final int WICK_X = -18;
	public static final int WICK_FLOOR_Y = 79;
	public static final int WICK_Z = -4566;
	public static final int RETURN_Z = 156;
	public static final List<ColourKingdom> ALL = List.of(values());
	private final String title;
	private final String colourName;
	private final String capital;
	private final int dx;
	private final int dz;
	private final int colour;

	ColourKingdom(String colourName, String capital, int dx, int dz, int colour) {
		this.colourName = colourName;
		this.capital = capital;
		this.title = colourName + " Kingdom · " + capital;
		this.dx = dx;
		this.dz = dz;
		this.colour = colour;
	}

	public String title() { return title; }
	public String colourName() { return colourName; }
	public String capital() { return capital; }
	public String id() { return name().toLowerCase(Locale.ROOT); }
	public int colour() { return colour; }
	public int x() { return HUB_X + 1152 * dx; }
	public int z() { return HUB_Z + 1152 * dz; }
	public int markerX() { return dx*(dz==0?14:10); }
	public int markerZ() { return dz*(dx==0?14:10); }
	public int gateX() { return dx * (dz == 0 ? 52 : 36); }
	public int gateZ() { return dz * (dx == 0 ? 52 : 36); }
}
