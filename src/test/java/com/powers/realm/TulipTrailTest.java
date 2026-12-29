package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.powers.realm.HarbourOrders.Job.FLOWERS;
import static com.powers.realm.HarbourOrders.NOTE;
import static com.powers.realm.HarbourOrders.QUAY_CHEST;
import static com.powers.realm.HarbourOrders.STEMS;
import static com.powers.realm.HarbourOrders.TRADER;
import static com.powers.realm.HarbourOrders.tulipTrail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TulipTrailTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void theTraderOnlyPointsToTheChestWhileTheParcelIsWaiting() {
		String hint=tulipTrail(List.of());
		assertTrue(hint.contains(TRADER.toShortString()));
		assertFalse(hint.contains(QUAY_CHEST.toShortString()));
		assertTrue(tulipTrail(List.of(NOTE)).contains(QUAY_CHEST.toShortString()));
		String destination=tulipTrail(List.of(NOTE,STEMS));
		assertTrue(destination.contains("10 orange tulips") && destination.contains(FLOWERS.pos.toShortString()));
		assertFalse(destination.contains(QUAY_CHEST.toShortString()));
		assertTrue(tulipTrail(List.of(NOTE,FLOWERS.key())).startsWith("Your tulips are at the gazebo."));
	}
}
