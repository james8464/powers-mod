package com.powers.companion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowDialogueEngineTest {
	@Test
	void wardOrdersReportOnlyRealOutcomesAndKeepPersuasionOutOfCommands() {
		var engine = new ShadowDialogueEngine();
		var memory = ShadowConversationMemory.empty().withInfluence(16);
		String cast = engine.powerResult("forcefield", true, "cast");
		assertTrue(cast.contains("ward is up"));
		assertTrue(ShadowAgendaVoice.forTurn("use forcefield", cast, memory).equals(cast));
		assertTrue(engine.powerResult("forcefield", false, "no_target").contains("target"));
		assertTrue(engine.powerResult("forcefield", true, "power_stopped").contains("ward is down"));
		assertTrue(engine.powerResult("forcefield", false, "inactive_power").contains("already down"));
		assertTrue(!ShadowAgendaVoice.forTurn("Why?", cast, memory).equals(cast));
	}

	@Test
	void mechanicsStayTruthfulWhileTheVoiceRetainsAQuietAgenda() {
		ShadowDialogueEngine engine = new ShadowDialogueEngine();
		String failure = engine.failure("no_target");
		assertTrue(failure.toLowerCase().contains("target"));
		String accepted = engine.accepted(ShadowRequest.simple(ShadowRequest.Kind.GUARD, "owner"));
		assertTrue(accepted.toLowerCase().contains("guard"));
		assertTrue(accepted.toLowerCase().contains("dark"));
	}
}
