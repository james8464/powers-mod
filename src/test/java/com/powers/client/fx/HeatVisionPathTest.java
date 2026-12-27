package com.powers.client.fx;

import com.powers.fx.CastPalette;
import com.powers.fx.HeatVision;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeatVisionPathTest {
	@Test
	void onlyDamagingRaysCarryTheBurnLoop() {
		for (boolean dark : new boolean[] {false, true}) {
			assertTrue(HeatVision.burns(HeatVision.tint(dark, false)));
			assertFalse(HeatVision.burns(HeatVision.tint(dark, true)));
			assertEquals(dark, CastPalette.isDark(HeatVision.tint(dark, true)));
		}
	}

	@Test
	void separatePlayersAndFocusFramesSurviveTheWireId() {
		for (int caster : new int[]{1, 39, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
			for (int age = 0; age < 64; age++) {
				long id = HeatVision.eventId(caster, -1, age);
				assertEquals(caster, HeatVision.caster(id));
				assertEquals(age, HeatVision.age(id));
				assertNotEquals(HeatVision.eventId(caster, 0, age), id);
			}
		}
		assertEquals(63, HeatVision.age(HeatVision.eventId(1, 600, 512)));
		assertEquals(CastPalette.DARK, HeatVision.tint(true, false));
		assertEquals(HeatVision.SUNFIRE, HeatVision.tint(false, false));
		assertEquals(HeatVision.MENDING, HeatVision.tint(false, true));
	}

	@Test
	void scaledEyesStayLevelAndConvergeAtTheServerPointEvenAtVerticalPitch() {
		var eye = new Vec3(12, 9, -5);
		for (float pitch : new float[]{-90, -45, 0, 45, 90}) {
			for (float yaw : new float[]{-130, 0, 90, 179}) {
				Vec3 direction = Vec3.directionFromRotation(pitch, yaw);
				var contact = eye.add(direction.scale(58));
				var path = HeatVisionPath.thirdPerson(eye, contact, pitch, yaw, 2);
				assertEquals(.5, path.left().distanceTo(path.right()), 1e-6);
				assertEquals(0, path.left().subtract(path.right()).dot(direction), 1e-5);
				assertEquals(1, path.up().length(), 1e-5);
				assertEquals(contact, path.contact());
				assertTrue(path.visibleRay());
			}
		}
	}

	@Test
	void firstPersonTapersAtTheCameraAndSuppressesStaleRaysAfterTurningAround() {
		Vec3 contact = new Vec3(0, 0, -9);
		var view = new CombatVision(new org.joml.Quaternionf(), 1.25f, .8f);
		var path = HeatVisionPath.firstPerson(view, contact);
		assertTrue(path.visibleRay());
		assertTrue(path.startWidth() < .003 && path.endWidth() > path.startWidth());
		assertEquals(-path.left().x, path.right().x, 1e-6);
		assertFalse(HeatVisionPath.firstPerson(view, contact.reverse()).visibleRay());
		var close = HeatVisionPath.firstPerson(view, new Vec3(0, 0, -.21));
		assertTrue(close.endWidth() <= close.startWidth());
	}

	@Test
	void crestTravelsAtAnEvenOnscreenRateAndStopsAtContact() {
		var view = new CombatVision(new org.joml.Quaternionf(), 1.25f, .8f);
		for (double distance : new double[]{.2, 4, 96}) {
			var path = HeatVisionPath.firstPerson(view, new Vec3(0, 0, -distance));
			for (var eye : new Vec3[]{path.left(), path.right()}) {
				for (double fraction : new double[]{0, .25, .5, .75, 1}) {
					double along = path.along(eye, fraction);
					assertTrue(along >= 0 && along <= 1);
					Vec3 point = eye.lerp(path.contact(), along);
					assertEquals(1 - fraction, (point.x / point.z) / (eye.x / eye.z), 1e-6);
				}
			}
		}
	}
}
