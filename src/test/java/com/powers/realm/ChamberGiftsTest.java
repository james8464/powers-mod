package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.powers.realm.ChamberGifts.guide;
import static com.powers.realm.ChamberGifts.key;
import static com.powers.realm.ColourKingdom.ORANGE;
import static com.powers.realm.ColourKingdom.RED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChamberGiftsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void eitherKindOfTrustOpensOrangeWithoutRequiringAnUnrelatedReceipt() {
		var log=new ArrayList<String>();
		String seal=guide(ORANGE,List.of(OrangeInquiry.COMPLETE));
		assertTrue(seal.contains("943, 45, -4551"));
		for (var job:HarbourOrders.Job.values()) {
			assertTrue(guide(ORANGE,log).contains("Missing Seal"));
			log.add(job.key());
		}
		assertEquals(seal,guide(ORANGE,log));
		log.add(key(ORANGE));
		assertTrue(guide(ORANGE,log).contains("Clone Swarm"));
	}

	@Test
	void redRequiresEachOtherThroneAndDoesNotCountTempleVisits() {
		var log=new ArrayList<>(List.of(SevenFares.key(RED),key(ORANGE)));
		for (var city:ColourKingdom.ALL) log.add(TempleRite.key(city));
		for (var city:ColourKingdom.ALL) if (city!=RED) {
			assertTrue(guide(RED,log).contains(SevenFares.copper(city)));
			log.add(SevenFares.key(city));
		}
		assertTrue(guide(RED,log).contains("-81, 58, -4560"));
		assertTrue(guide(RED,List.of(key(RED))).contains("quiet Teleport"));
		assertEquals("",guide(ColourKingdom.BLUE,log));
	}
}
