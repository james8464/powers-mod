package com.powers.realm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiddleworldOutpostRulesTest {
	@Test
	void outpostsAndRoadsStayInsideTheSmallLoadedWorldBudget() {
		assertEquals(3, MiddleworldOutpostRules.outposts().size());
		assertTrue(MiddleworldOutpostRules.maxBlocksPerPulse() <= 64);
		assertTrue(MiddleworldOutpostRules.roadLength() <= 80);
		assertFalse(MiddleworldOutpostRules.createsTeleportHub());
	}

	@Test
	void theArchiveWeatherCannotRevealTravellersAcrossTheRealm() {
		for (var post:MiddleworldOutpostRules.outposts())
			assertTrue(MiddleworldOutpostRules.inWeather(post.x(),65,post.z()));
		assertTrue(MiddleworldOutpostRules.inWeather(72,65,8));
		assertFalse(MiddleworldOutpostRules.inWeather(72.01,65,8));
		assertFalse(MiddleworldOutpostRules.inWeather(8,59,8));
		assertFalse(MiddleworldOutpostRules.inWeather(8,106,8));
		assertFalse(MiddleworldOutpostRules.inWeather(-2324,99,2204));
		assertFalse(MiddleworldOutpostRules.inWeather(5,74,-3155));
	}

	@Test
	void dreamWeatherCyclesWithoutUsingRealPrecipitation() {
		assertEquals(MiddleworldOutpostRules.DreamWeather.STILL,
				MiddleworldOutpostRules.weatherAt(0));
		assertEquals(MiddleworldOutpostRules.DreamWeather.MOTES,
				MiddleworldOutpostRules.weatherAt(MiddleworldOutpostRules.WEATHER_PERIOD_TICKS));
		assertEquals(MiddleworldOutpostRules.DreamWeather.ECHOES,
				MiddleworldOutpostRules.weatherAt(MiddleworldOutpostRules.WEATHER_PERIOD_TICKS * 2L));
		assertFalse(MiddleworldOutpostRules.usesPrecipitation());
	}
}
