package com.powers.realm;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExileRecordTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void directionsGiveThePriceBeforePaymentAndOnlyRecallKnownPatrols() {
		var first=ExileRecord.guide(List.of());
		assertTrue(first.contains("834, 86, -3147") && first.contains("824, 75, -3142") && first.contains("empty main hand"));
		var offer=ExileRecord.guide(List.of(ExileRecord.READ));
		assertTrue(offer.contains("4 gold ingots") && offer.contains("10%") && offer.contains("main-hand stack"));
		for (int mask=0;mask<4;mask++) {
			var log=new java.util.ArrayList<>(List.of(ExileRecord.READ,ExileRecord.COMPLETE));
			if ((mask&1)!=0) log.add(Lockup.HOME);
			if ((mask&2)!=0) log.add(CinderCountermand.COMPLETE);
			var receipt=ExileRecord.guide(log);
			assertEquals((mask&1)!=0,receipt.contains("two names"));
			assertEquals((mask&2)!=0,receipt.contains("flour carts"));
			assertFalse(receipt.contains("4 gold ingots"));
			assertTrue(receipt.contains("full gold armour") && receipt.contains("10%"));
		}
	}

	@Test
	void unownedLightningKeepsItsDamage() {
		assertFalse(ExileRecord.empowered(null));
		assertEquals(7.5F,ExileRecord.lightningDamage(null,7.5F));
	}
}
