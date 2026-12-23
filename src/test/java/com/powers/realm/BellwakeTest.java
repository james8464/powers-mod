package com.powers.realm;

import com.powers.power.PowerRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BellwakeTest {
	@BeforeAll
	static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		PowerRegistry.initialize();
	}

	@Test
	void everyRegisteredAbilityHasItsOwnWitness() throws Exception {
		var lang = com.google.gson.JsonParser.parseString(Files.readString(
				Path.of("src/main/resources/assets/powers/lang/en_us.json"))).getAsJsonObject();
		var lines = new HashSet<String>();
		for (var power : PowerRegistry.getAll()) {
			assertEquals(power.id(), power.ability().id());
			assertTrue(lines.add(lang.get("bellwake.echo." + power.id().getPath()).getAsString()));
			assertTrue(lines.add(lang.get("bellwake.star." + power.id().getPath()).getAsString()));
		}
		assertEquals(46, lines.size());
	}

	@Test
	void answerRequiresBothAccountsAndAnIntentionalOfferingOnce() {
		var memories = new ArrayList<String>();
		for (var kind : RealmKind.values()) for (var site : RealmLayout.sites(kind)) {
			assertFalse(Bellwake.ready(memories, true, true));
			memories.addFirst(site.id());
		}
		assertFalse(Bellwake.ready(memories, false, true));
		assertFalse(Bellwake.ready(memories, true, false));
		assertTrue(Bellwake.ready(memories, true, true));
		memories.add("bellwake_answer_flight");
		assertFalse(Bellwake.ready(memories, true, true));
		assertEquals("flight", Bellwake.answer(memories));
	}
}
