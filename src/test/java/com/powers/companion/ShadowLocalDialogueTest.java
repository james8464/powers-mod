package com.powers.companion;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ShadowLocalDialogueTest {
	@Test
	void preservesRecentRolesAndNewestWorldObservationWithoutCredentials() {
		var history = IntStream.range(0, 6).mapToObj(index ->
				new ShadowConversationMemory.Turn("owner" + index, "reply" + index)).toList();
		String request = ShadowLocalDialogue.body("test", history, "sees=wolf",
				"ward active", "password=xyz 127.0.0.1 what about now?");
		var messages = JsonParser.parseString(request).getAsJsonObject().getAsJsonArray("messages");
		assertEquals(10, messages.size());
		assertFalse(request.contains("owner1"));
		assertFalse(request.contains("xyz"));
		assertFalse(request.contains("127.0.0.1"));
		assertTrue(request.contains("reply5"));
		assertTrue(messages.get(0).getAsJsonObject().get("content").getAsString().contains("sees=wolf"));
		assertTrue(request.contains("ward active"));
		assertTrue(request.contains("what about now?"));
		assertEquals("assistant", messages.get(8).getAsJsonObject().get("role").getAsString());
		assertFalse(ShadowLocalDialogue.body("test", List.of(), "", "", "hi").contains("reply5"));
	}

	@Test
	void perspectivesAndHeldItemsStaySeparate() {
		String owner = "Your ally main hand=stone_axe looking at=oak_log";
		String scene = owner + "\nYou (Shadow): looking at=skeleton";
		assertTrue(ShadowLocalDialogue.focus(scene, "What can you see?", List.of()).contains("skeleton"));
		assertFalse(ShadowLocalDialogue.focus(scene, "What can you see?", List.of()).contains("oak"));
		assertTrue(ShadowLocalDialogue.focus(scene, "Which weapon?", List.of()).contains("stone axe"));
		assertEquals("", ShadowLocalDialogue.focus(owner, "What can you see?", List.of()));
	}

	@Test
	void rejectsBrokenOutputAndKeepsProseLiteral() {
		String response = "{\"choices\":[{\"message\":{\"content\":\"Shadow: Nice axe.\"},\"finish_reason\":\"stop\"}]}";
		assertEquals("Nice axe.", ShadowLocalDialogue.parse(response));
		assertEquals("", ShadowLocalDialogue.parse(response.replace("stop", "length")));
		assertEquals("", ShadowLocalDialogue.parse(response.replace("Shadow: Nice axe.", "/kill @a")));
		assertEquals("", ShadowLocalDialogue.parse(response.replace("Nice axe.", "a".repeat(257))));
		assertEquals("", ShadowLocalDialogue.parse("{}"));
	}
}
