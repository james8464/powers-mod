package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.powers.realm.LightBenchRite.*;
import static org.junit.jupiter.api.Assertions.*;

class LightBenchRiteTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test void onlyTheTwoCompletedJourneysOrUnrestrictedTestingOpenTheBench() {
		assertFalse(eligible(List.of(),false));
		assertFalse(eligible(List.of(SnowReturn.KEY),false));
		assertFalse(eligible(List.of(BeaconRescue.COMPLETE,COMPLETE),false));
		assertTrue(eligible(List.of(BeaconRescue.COMPLETE,SnowReturn.KEY),false));
		assertTrue(eligible(List.of(),true));
		assertEquals("bellwake_borrowed_light",COMPLETE);
		assertTrue(guide(List.of(BeaconRescue.COMPLETE)).contains("Second Breath"));
		assertTrue(guide(List.of(SnowReturn.KEY)).contains("Quiet Exit"));
		assertTrue(guide(List.of(BeaconRescue.COMPLETE,SnowReturn.KEY)).contains("0, 64, -3095"));
		assertTrue(guide(List.of(COMPLETE)).contains("under the Ferryman"));
	}

	@Test void goldCoversExactlyNineFloorTiles() {
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++)
			assertEquals(Math.abs(x)<=1 && Math.abs(z)<=1,overGold(x+.5,65,-3094.5+z));
		assertTrue(overGold(-1,65,-3096));
		assertTrue(overGold(1.999,65,-3093.001));
		assertFalse(overGold(2,65,-3095));
		assertFalse(overGold(-1.001,65,-3095));
		assertFalse(overGold(0,65,-3093));
		assertFalse(overGold(0,65,-3096.001));
		assertFalse(overGold(0,65.5,-3095));
		assertFalse(overGold(0,64,-3095));
	}
}
