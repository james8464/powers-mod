package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeaconPatrolTest {
	@Test void eachBeatReturnsWithoutTeleportingOrSnappingRound() {
		for (var lane:BeaconScene.LANES) {
			int period=(lane.length()*8+20)*2;
			var last=lane.at(0);
			assertEquals(last,lane.at(period));
			double distance=0;
			for (int t=1;t<=period;t++) {
				var now=lane.at(t);
				double step=now.point().distanceTo(last.point());
				assertTrue(step<=.125);
				assertTrue(Math.abs(Math.IEEEremainder(now.yaw()-last.yaw(),360))<15);
				assertEquals(87,now.point().y);
				if (lane.east()) assertEquals(lane.z()+.5,now.point().z);
				else assertEquals(lane.x()+.5,now.point().x);
				distance+=step;
				last=now;
			}
			assertEquals(2.*lane.length(),distance);
		}
	}

	@Test void darknessMasksAPatientWalkerButRunningCarries() {
		var watch=new BeaconScene.Watch(Vec3.ZERO,0);
		assertTrue(watch.notices(new Vec3(0,0,14),5,false));
		assertFalse(watch.notices(new Vec3(0,0,14.01),15,false));
		assertFalse(watch.notices(new Vec3(0,0,4),4,false));
		assertTrue(watch.notices(new Vec3(0,0,6),0,true));
		assertFalse(watch.notices(new Vec3(0,0,6.01),0,true));
		assertFalse(watch.notices(new Vec3(0,0,-3),15,false));
		assertFalse(watch.notices(new Vec3(0,4,1),15,false));
		assertTrue(new BeaconScene.Watch(Vec3.ZERO,-90).notices(new Vec3(8,0,0),15,false));
	}

	@Test void onlyTheElevenAuthoredSwitchesBelongToTheEscape() {
		for (int z=-28;z<=38;z++)
			assertEquals(Set.of(-19,-9,1,11,21,31).contains(z),BeaconRescue.cell(new BlockPos(1568,88,z)));
		for (int x=1600;x<1620;x++)
			assertEquals(x>=1606 && x<=1610,BeaconRescue.machine(new BlockPos(x,87,-7)));
		assertFalse(BeaconRescue.cell(BeaconRescue.LATCH.below()));
		assertFalse(BeaconRescue.cell(BeaconRescue.LATCH.west()));
		assertFalse(BeaconRescue.machine(BeaconRescue.CONTROL.above()));
		assertFalse(BeaconRescue.machine(BeaconRescue.CONTROL.south()));
	}
}
