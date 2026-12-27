package com.powers.power.crystals;

import com.powers.mind.BodyProxyKind;
import com.powers.mind.MindSessionManager;
import com.powers.realm.worldgen.RealmAtlas;

/** The last stop in each realm is always the home road. */
final class WaystepRules {
	static final int CHANNEL = 30;
	static final int COOLDOWN = 120;

	record Stop(String name, int x, int z, float yaw) { }

	record Preview(RealmAtlas realm, int index, int selectedAt) {
		boolean active(RealmAtlas current, int now) {
			return current == realm && now - selectedAt < 200;
		}

		Stop stop() {
			if (index == count(realm)-1) return new Stop("Heartway", 8, 8, 0);
			if (realm == RealmAtlas.BETWEEN && index == realm.districts().size()) return KingdomPassage.HUB;
			var district = realm.districts().get(index);
			return new Stop(district.name(), district.gateX(), district.gateZ(),
					yaw(district.x() - district.gateX(), district.z() - district.gateZ()));
		}
	}

	static int count(RealmAtlas realm) {
		return realm.districts().size() + (realm == RealmAtlas.BETWEEN ? 2 : 1);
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
