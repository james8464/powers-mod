package com.powers.realm;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StarSightTest {
	@Test void bothTheOcularAndTheFarWindowMustLineUp() {
		var eye=new Vec3(-396.5,133.62,-4564.5);
		var axis=new Vec3(-1,.47,0).normalize();
		assertTrue(StarSight.aligned(eye,axis));
		assertTrue(StarSight.aligned(eye.add(.45,0,.45),axis));
		assertFalse(StarSight.aligned(eye,axis.scale(-1)));
		assertFalse(StarSight.aligned(eye,new Vec3(0,1,0)));
		assertFalse(StarSight.aligned(eye,new Vec3(-1,.58,0).normalize()),"Near lens alone");
		assertFalse(StarSight.aligned(eye.add(0,0,1),new Vec3(-1,.47,-.025).normalize()),"Far window alone");
	}

	@Test void theBookOnlyExtendsTheForwardRayBetweenTheTwoRanges() {
		var south=new Vec3(0,0,1);
		assertFalse(StarSight.focused(24*24,south.scale(24),south));
		assertTrue(StarSight.focused(24.01*24.01,south.scale(24.01),south));
		assertTrue(StarSight.focused(40*40,south.scale(40),south));
		assertFalse(StarSight.focused(40.01*40.01,south.scale(40.01),south));
		assertFalse(StarSight.focused(32*32,south.scale(-32),south));
		assertFalse(StarSight.focused(32*32,south.scale(32),Vec3.ZERO));
	}

	@Test void theReticleIsRoundAtAnyPitchAndDoesNotWidenWithDistance() {
		var vertical=new Vec3(0,1,0);
		assertTrue(StarSight.focused(1033,new Vec3(3,32,0),vertical));
		assertFalse(StarSight.focused(1034,new Vec3(3.01,32,0),vertical));
		assertFalse(StarSight.focused(1036,new Vec3(2.5,32,2.5),vertical));
		var diagonal=new Vec3(2,-1,2);
		var axis=diagonal.scale(12);
		assertTrue(StarSight.focused(axis.lengthSqr(),axis,diagonal.normalize()));
		assertFalse(StarSight.focused(1314,axis.add(3,0,-3),diagonal.normalize()));
	}

	@Test void bearingsUseMinecraftAxesAndIncludeHeight() {
		assertEquals("4 blocks south",StarSight.bearing(new Vec3(0,0,4)));
		assertEquals("8 blocks northwest and above",StarSight.bearing(new Vec3(-4,4,-5)));
		assertEquals("7 blocks below",StarSight.bearing(new Vec3(.4,-6,0)));
		assertEquals("1 block east",StarSight.bearing(new Vec3(1,0,0)));
	}
}
