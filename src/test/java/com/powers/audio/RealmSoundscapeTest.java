package com.powers.audio;

import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealmSoundscapeTest {
	@Test
	void eachRealmHasDistinctResponsesForCourtyardsAndShelters() {
		var scenes = new HashSet<RealmSoundscape.Scene>();
		for (var realm : RealmAtlas.values()) {
			for (int i = 0; i < 3; i++) assertTrue(scenes.add(RealmSoundscape.choose(realm, i, true)));
			assertNotEquals(RealmSoundscape.choose(realm, 1, false), RealmSoundscape.choose(realm, 1, true));
		}
		assertTrue(scenes.add(RealmSoundscape.choose(null, 0, false)));
		assertEquals(RealmSoundscape.Scene.values().length, scenes.size());
	}

	@Test
	void cuesStayQuietAndWithinStereoRangeOnBothSides() {
		Vec3 front = new Vec3(0, 0, 1);
		for (var scene : RealmSoundscape.Scene.values()) {
			int previous = -1;
			assertEquals(0, scene.beats.getFirst().delay());
			for (var beat : scene.beats) {
				assertTrue(beat.delay() > previous && beat.delay() % 5 == 0 && beat.delay() < 80);
				assertTrue(beat.gain() > 0 && beat.gain() < .7);
				Vec3 left = RealmSoundscape.origin(Vec3.ZERO, front, -1, beat);
				Vec3 right = RealmSoundscape.origin(Vec3.ZERO, front, 1, beat);
				assertEquals(left.x, -right.x, .00001);
				assertTrue(left.length() < 12);
				previous = beat.delay();
			}
		}
	}

	@Test
	void footstepsApproachFromBehindWithoutSnappingToNewAim() {
		Vec3 position = new Vec3(40, 90, 20);
		Vec3 facing = new Vec3(1, 0, 0);
		double previous = 12;
		for (var beat : RealmSoundscape.Scene.FOOTFALLS.beats) {
			Vec3 at = RealmSoundscape.origin(position, facing, 1, beat);
			assertTrue(at.x < position.x);
			assertTrue(at.distanceTo(position) < previous);
			previous = at.distanceTo(position);
		}
	}
}
