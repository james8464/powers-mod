package com.powers.knowledge;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeIndexTest {
	@Test
	void registryFactsNeedWholeNames() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		assertEquals(false, KnowledgeService.mentions("does it suppress lightning", "minecraft:light"));
		assertEquals(false, KnowledgeService.mentions("redstone", "minecraft:stone"));
		assertEquals(false, KnowledgeService.mentions("minecraft:light_gray_wool", "minecraft:light"));
		assertTrue(KnowledgeService.mentions("find a redstone torch nearby", "minecraft:redstone_torch"));
		assertTrue(KnowledgeService.mentions("craft minecraft:redstone_torch", "minecraft:redstone_torch"));
	}

	@Test
	void namedRitesResolveWithoutHijackingOpenConversationOrBypassingRank() {
		var index = new KnowledgeIndex(List.of(
				entry("powers:generated/actions/hearth_sanctuary", "Hearth Sanctuary", List.of(), "Wild Grimoire", 0),
				entry("powers:generated/actions/forcefield", "Forcefield", List.of(), "Toggle the ward", 2)));
		assertEquals("Wild Grimoire", index.definition("What is hearth sanctuary?", 0));
		assertEquals("Wild Grimoire", index.definition("How do I cast Hearth Sanctuary?", 9));
		assertEquals("", index.definition("What is a forcefield?", 1));
		assertEquals("Toggle the ward", index.definition("How does a forcefield work?", 2));
		assertEquals("", index.definition("Should we give him a forcefield?", 2));
	}

	@Test
	void smallTalkDoesNotMatchTheDefiniteArticleOrPartOfAnotherWord() {
		var index = new KnowledgeIndex(List.of(
				entry("cosmology", "The Four Claims", List.of("lore"), "four courts", 0),
				entry("ring", "Ring", List.of("ring"), "a ring", 0)));
		assertEquals("", index.answer("If you could choose a colour for the sunrise, which one?", 1).entryId());
		assertEquals("", index.answer("explore spring", 1).entryId());
		assertEquals("ring", index.answer("explain the ring", 1).entryId());
	}

	@Test
	void equalScoresKeepTheLexicallyFirstVisibleEntry() {
		var index = new KnowledgeIndex(List.of(
				entry("z", "Shield", List.of("guard"), "last", 0),
				entry("a", "Shield", List.of("guard"), "first", 0)));
		assertEquals("first", index.answer("guard", 0).answer());
	}

	private static KnowledgeEntry entry(String id, String title, List<String> keywords,
			String answer, int revealRank) {
		return new KnowledgeEntry(id, title, keywords, answer,
				List.of("powers:knowledge_entries/" + id), revealRank);
	}

	@Test
	void exactTitleAndKeywordMatchesOutrankLooseTokenOverlap() {
		KnowledgeIndex index = new KnowledgeIndex(List.of(
				entry("darkness", "Living Darkness", List.of("darkness block", "spread"),
						"Darkness spreads through vulnerable terrain.", 0),
				entry("sword", "Shadow Sword", List.of("darkness weapon", "artifact"),
						"The sword routes invocations.", 0)));

		KnowledgeAnswer answer = index.answer("How does a darkness block spread?", 0);
		assertEquals("darkness", answer.entryId());
		assertTrue(answer.confidence() >= 0.7);
	}

	@Test
	void progressionSpoilersAreFilteredUntilRevealRank() {
		KnowledgeIndex index = new KnowledgeIndex(List.of(
				entry("herald", "The Hidden Herald", List.of("boss herald"), "A final herald waits.", 8)));

		assertTrue(index.answer("Where is the hidden herald?", 4).answer().contains("cannot yet"));
		assertEquals("herald", index.answer("Where is the hidden herald?", 8).entryId());
	}

	@Test
	void noMatchAdmitsUncertaintyInsteadOfInventingARecipe() {
		KnowledgeIndex index = new KnowledgeIndex(List.of());
		KnowledgeAnswer answer = index.answer("craft a crystal", 10);
		assertEquals(0.0, answer.confidence());
		assertTrue(answer.answer().contains("cannot verify"));
	}
}
