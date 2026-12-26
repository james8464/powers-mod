package com.powers.realm.worldgen;

import net.minecraft.world.level.Level;

import java.util.List;

/** Permanent road coordinates. The hub and the six original memory sites stay in place. */
public enum RealmAtlas {
	LIGHT("light_realm",
			new District("chess_cathedral", "Hall of Judgement", 0, 256, 59, 94, 8, 148),
			new District("medieval_village", "Clockmakers’ Quarter", 400, 0, 38, 61, 348, 8),
			new District("tuscany_hills", "Sunspire Hills", -544, 0, 233, 180, -296, 8)),
	DARK("dark_realm",
			new District("sanctum_veil", "The Hollow Court", 0, 256, 156, 79, 8, 164),
			new District("bodiam_castle", "Gatehouse of the Veil", 432, 0, 105, 105, 312, 8),
			new District("kingdom", "The Conquered Keep", -496, 0, 124, 227, -358, 8),
			new District("dragons_hearth", "The Broken Crossing", 0, -528, 128, 367, 8, -146)),
	BETWEEN("middleworld",
			new District("nordic_village", "The Witness", 0, 224, 58, 55, 8, 155),
			new District("osoi", "Spire Islands", 544, 0, 101, 122, 428, 8),
			new District("sanctum_wasser", "The Suspended Font", -480, 0, 139, 146, -326, 8));

	private final String path;
	private final List<District> districts;

	RealmAtlas(String path, District... sites) {
		this.path = path;
		this.districts = List.of(sites);
	}

	public List<District> districts() { return districts; }

	public static RealmAtlas of(Level level) {
		return fromId(level.dimension().identifier().toString());
	}

	public static RealmAtlas fromId(String id) {
		return switch (id) {
			case "powers:light_realm" -> LIGHT;
			case "powers:dark_realm" -> DARK;
			case "powers:middleworld" -> BETWEEN;
			default -> null;
		};
	}

	public String path() { return path; }

	/** Radii include both edges. The gate is on the axis leading back to the hub. */
	public record District(String id, String name, int x, int z, int radiusX, int radiusZ, int gateX, int gateZ) {
		public boolean island() {
			return !id.equals("tuscany_hills") && !id.equals("sanctum_veil");
		}

		public boolean contains(int wx, int wz) {
			int dx = wx - x, dz = wz - z;
			if (Math.abs(dx) > radiusX || Math.abs(dz) > radiusZ) return false;
			return switch (id) {
				case "medieval_village" -> dx <= 20;
				case "nordic_village" -> dz <= 52;
				case "sanctum_veil" -> dx <= 155 && dz >= -76;
				case "tuscany_hills" -> dx <= 232;
				default -> true;
			};
		}
	}
}
