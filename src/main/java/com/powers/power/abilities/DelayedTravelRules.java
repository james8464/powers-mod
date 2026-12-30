package com.powers.power.abilities;

/** Pure lifecycle gates for delayed teleports and their last-moment companions. */
public final class DelayedTravelRules {
	public static final int QUIET_RANGE = 24;

	/** Only a deliberate local self-cast can suppress the storm. */
	public static boolean quiet(boolean self, boolean sameDimension, boolean redOffhand, double distanceSquared) {
		return quiet(self,sameDimension,redOffhand,distanceSquared,false);
	}

	static boolean quiet(boolean self, boolean sameDimension, boolean redOffhand, double distanceSquared, boolean rescued) {
		int limit=rescued ? 2*QUIET_RANGE : QUIET_RANGE;
		return self && sameDimension && redOffhand && distanceSquared>0 && distanceSquared<=limit*limit;
	}

	private DelayedTravelRules() {
	}

	public static boolean travellerMayContinue(boolean casterPresent, boolean casterAlive,
			boolean travellerAlive, boolean casterInOrigin, boolean travellerInOrigin,
			boolean casterDampened, boolean travellerDampened) {
		return casterPresent && casterAlive && travellerAlive && casterInOrigin && travellerInOrigin
				&& !casterDampened && !travellerDampened;
	}

	public static boolean companionMayTravel(boolean alive, boolean inOrigin,
			double distanceSquared, double radius) {
		return alive && inOrigin && Double.isFinite(distanceSquared) && distanceSquared >= 0.0
				&& Double.isFinite(radius) && radius >= 0.0 && distanceSquared <= radius * radius;
	}
}
