package com.powers.power.crystals;

import com.powers.mind.BodyProxyKind;
import com.powers.mind.MindSessionManager;
import com.powers.realm.RealmLayout;
import com.powers.realm.worldgen.RealmAtlas;

import java.util.ArrayList;
import java.util.List;

import static com.powers.realm.worldgen.BeaconCoast.BEACH;
import static com.powers.realm.worldgen.BeyondMeadow.WAYSTEP;

/** The last stop in each realm is always the home road. */
final class WaystepRules {
	static final int CHANNEL = 30;
	static final int COOLDOWN = 120;
	static final Stop MEADOW = new Stop("Ash Meadow", WAYSTEP.getX(), WAYSTEP.getZ(), 0, WAYSTEP.getY());
	static final Stop COAST = new Stop("Beacon Coast", BEACH.getX(), BEACH.getZ(), 0, BEACH.getY());

	record Stop(String name, int x, int z, float yaw, int floorY) {
		Stop(String name, int x, int z, float yaw) { this(name, x, z, yaw, 64); }
	}

	// Only Middleworld still generates the old district roads.
	private static final List<Stop> DARK = List.of(new Stop("Castle", 280, -525, 0), KingdomPassage.HOME);
	private static final List<Stop> LIGHT = List.of(new Stop("Palace", RealmLayout.PALACE_X, RealmLayout.PALACE_Z, 180), KingdomPassage.HOME);
	private static final List<Stop> BETWEEN = middleworldRoads();

	private static List<Stop> middleworldRoads() {
		var roads = new ArrayList<Stop>();
		for (var d : RealmAtlas.BETWEEN.districts()) {
			roads.add(new Stop(d.name(), d.gateX(), d.gateZ(), yaw(d.x() - d.gateX(), d.z() - d.gateZ())));
		}
		roads.add(KingdomPassage.HUB);
		roads.add(new Stop("Still Sea", 8, 928, 0));
		roads.add(MEADOW);
		roads.add(COAST);
		roads.add(KingdomPassage.HOME);
		return List.copyOf(roads);
	}

	private static List<Stop> roads(RealmAtlas realm) {
		return switch (realm) {
			case DARK -> DARK;
			case LIGHT -> LIGHT;
			case BETWEEN -> BETWEEN;
		};
	}

	record Preview(RealmAtlas realm, int index, int selectedAt) {
		boolean active(RealmAtlas current, int now) {
			return current == realm && now - selectedAt < 200;
		}

		Stop stop() {
			return roads(realm).get(index);
		}
	}

	static int count(RealmAtlas realm) {
		return roads(realm).size();
	}

	static Preview select(Preview previous, RealmAtlas realm, int now) {
		if (previous == null || !previous.active(realm, now)) return new Preview(realm, 0, now);
		if (now - previous.selectedAt < 9) return previous;
		return new Preview(realm, (previous.index + 1) % count(realm), now);
	}

	// Command arrivals have no body. Half-completed journeys and other mind powers are ineligible.
	static boolean tetherIntact(MindSessionManager.Kind session, boolean body, BodyProxyKind saved) {
		if (session == null) return !body && saved == null;
		return session == MindSessionManager.Kind.REALM && body && saved == BodyProxyKind.REALM;
	}

	static float yaw(double dx, double dz) {
		return (float) Math.toDegrees(Math.atan2(-dx, dz));
	}

	static String heading(double dx, double dz) {
		return switch (Math.floorMod(Math.round(yaw(dx, dz) / 45), 8)) {
			case 0 -> "S";
			case 1 -> "SW";
			case 2 -> "W";
			case 3 -> "NW";
			case 4 -> "N";
			case 5 -> "NE";
			case 6 -> "E";
			default -> "SE";
		};
	}

	private WaystepRules() { }
}
