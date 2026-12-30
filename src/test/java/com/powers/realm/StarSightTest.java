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

	@Test void bearingsUseMinecraftAxesAndIncludeHeight() {
		assertEquals("4 blocks south",StarSight.bearing(new Vec3(0,0,4)));
		assertEquals("8 blocks northwest and above",StarSight.bearing(new Vec3(-4,4,-5)));
		assertEquals("7 blocks below",StarSight.bearing(new Vec3(.4,-6,0)));
		assertEquals("1 block east",StarSight.bearing(new Vec3(1,0,0)));
	}
}
