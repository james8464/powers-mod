package com.powers.realm;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CinderCountermandTest {
	@Test
	void bridgeFallBreaksCoverButWalkingBothHalvesOfTheStairsDoesNot() {
		for (int d=10;d<=61;d++) {
			int y=Math.clamp(d-17,25,37);
			var feet=new BlockPos(1160,y,-3064-d);
			assertTrue(CinderCountermand.inside(feet),feet::toString);
			assertTrue(CinderCountermand.inside(feet.above()),feet::toString);
		}
		var edge=CinderCountermand.ENTRY.north(22).above().east();
		assertTrue(CinderCountermand.inside(edge));
		assertFalse(CinderCountermand.inside(edge.east()));
		assertFalse(CinderCountermand.inside(edge.below()));
		assertTrue(CinderCountermand.inside(CinderCountermand.GUARD.west(12)));
		assertFalse(CinderCountermand.inside(CinderCountermand.GUARD.west(13)));
		assertFalse(CinderCountermand.inside(CinderCountermand.DECOY.above(30)));
	}

	@Test
	void guideOffersBothRoutesUntilEitherIsComplete() {
		String route=CinderCountermand.guide(List.of());
		for (var point:List.of(CinderCountermand.ENTRY,CinderCountermand.GUARD,CinderCountermand.DECOY))
			assertTrue(route.contains(point.toShortString()));
		assertTrue(route.contains("Orange Crystal") && route.contains("35 seconds"));
		assertFalse(CinderCountermand.guide(List.of(CinderCountermand.COMPLETE)).contains("35 seconds"));
	}
}
