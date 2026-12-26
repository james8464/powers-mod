package com.powers.power.abilities;

import com.powers.config.PowersConfig;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyBeamWardTest {
	@Test
	void clippingEndsAtTheNearShellAndNeverExtendsPastTheTarget() {
		var from = new Vec3(3, 19, 9);
		var center = new Vec3(0, 1, 0);
		var contact = EnergyBeamRayResolver.wardContact(from, center, center);
		assertEquals(ForcefieldAbility.RADIUS, contact.distanceTo(center), 1e-6);
		assertEquals(from.distanceTo(center) - ForcefieldAbility.RADIUS, from.distanceTo(contact), 1e-6);
		var wall = from.lerp(center, .5);
		assertEquals(wall, EnergyBeamRayResolver.wardContact(from, wall, center));
		assertEquals(center, EnergyBeamRayResolver.wardContact(center, center, center));
	}

	@Test
	void safeZonesStopTheHeatEvenOnTangentContactBetweenSamples() {
		var zones = List.of(new PowersConfig.SafeZone("end", 2, 0, 0, 1),
				new PowersConfig.SafeZone("overworld", 9, 0, 0, 1),
				new PowersConfig.SafeZone("overworld", 4.25, 1, 0, 1));
		var end = new Vec3(12, 0, 0);
		assertEquals(4.25, EnergyBeamRayResolver.safeZoneDistance(zones, "overworld", Vec3.ZERO, end), 1e-6);
		assertEquals(0, EnergyBeamRayResolver.safeZoneDistance(zones, "end", new Vec3(2, 0, 0), end));
		assertEquals(Double.POSITIVE_INFINITY, EnergyBeamRayResolver.safeZoneDistance(zones, "nether", Vec3.ZERO, end));
	}
}
