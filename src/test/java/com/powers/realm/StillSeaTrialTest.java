package com.powers.realm;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static com.powers.realm.StillSeaTrial.Result.EXPIRED;
import static com.powers.realm.StillSeaTrial.Result.LEFT;
import static com.powers.realm.StillSeaTrial.Result.PASSED;
import static com.powers.realm.StillSeaTrial.Result.WAITING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StillSeaTrialTest {
	private static final Vec3 LANDING=new Vec3(8.5,65,928.5);

	@Test
	void oneContinuousHoldEndsWithTheReflectionTwoBlocksAway() {
		for (int yaw:new int[]{0,90,180,270}) {
			var trial=new StillSeaTrial(1,yaw);
			double distance=trial.approach(LANDING).distanceTo(LANDING);
			assertEquals(12,distance,1e-8);
			for (int i=1;i<=60;i++) {
				assertEquals(i==60?PASSED:WAITING,trial.advance(LANDING,true));
				double now=trial.approach(LANDING).distanceTo(LANDING);
				assertTrue(now<distance && now>=2);
				distance=now;
			}
			assertEquals(2,distance,1e-8);
		}
	}

	@Test
	void walkingSlowlyLiftingOffAndTakingAnItemEachBreakTheHold() {
		var trial=new StillSeaTrial(2,180);
		for (int i=0;i<90;i++) assertEquals(WAITING,trial.advance(LANDING.add(.01*i,0,0),true));
		for (int i=0;i<59;i++) assertEquals(WAITING,trial.advance(LANDING,true));
		assertEquals(WAITING,trial.advance(LANDING.add(0,.15,0),true));
		for (int i=0;i<59;i++) assertEquals(WAITING,trial.advance(LANDING,true));
		assertEquals(WAITING,trial.advance(LANDING,false));
		for (int i=0;i<59;i++) assertEquals(WAITING,trial.advance(LANDING,true));
		assertEquals(PASSED,trial.advance(LANDING.add(.015,0,0),true));
	}

	@Test
	void theLastTickCanCountButWalkingToTheReturnBeamEndsTheTrial() {
		for (int delay:new int[]{340,341}) {
			var trial=new StillSeaTrial(3,180);
			for (int i=0;i<399;i++) assertEquals(WAITING,trial.advance(LANDING,i>=delay));
			assertEquals(delay==340?PASSED:EXPIRED,trial.advance(LANDING,true));
		}
		var trial=new StillSeaTrial(4,180);
		assertEquals(WAITING,trial.advance(LANDING.add(0,0,-6),true));
		assertEquals(LEFT,trial.advance(LANDING.add(0,0,-6.01),true));
	}
}
