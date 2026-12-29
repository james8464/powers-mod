package com.powers.realm;

import com.powers.power.crystals.CrystalAbilityCatalog;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RainbowAnswersTest {
	@Test
	void everyStolenGiftHasExactlyOneFusedCounter() {
		var modes = ColourKingdom.ALL.stream().map(KingdomAnswers::mode).toList();
		assertEquals(List.of("inferno","clone_swarm","size_shift","life_bloom","chrono_stop","middleworld","soul_link"),modes);
		assertEquals(new HashSet<>(CrystalAbilityCatalog.defaults().get("rainbow_crystal")),new HashSet<>(modes));
		for (var k : ColourKingdom.ALL) assertSame(k,KingdomAnswers.kingdom(KingdomAnswers.gift(k)));
		assertNull(KingdomAnswers.kingdom("world_suture"));
		assertNull(KingdomAnswers.kingdom("last_firmament"));
	}
}
