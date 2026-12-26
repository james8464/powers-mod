package com.powers.companion;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ShadowWatchTest {
	private ShadowRequest parse(String order) {
		return ShadowRequestParser.parse("Shadow, " + order, ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of(), Map.of()));
	}

	@Test
	void keepsOrdersSpecificAndDistinguishesTheOwnerFromAFollowedPlayer() {
		for (String command : List.of("track Finch", "please follow Finch and tell me when they move",
				"tail Finch", "could you keep an eye on Finch?")) {
			var request = parse(command);
			assertEquals(ShadowRequest.Kind.GUARD, request.kind());
			assertEquals("track:finch", request.subject());
		}
		assertEquals("owner", parse("keep an eye on me").subject());
		assertEquals(ShadowRequest.Kind.FOLLOW, parse("follow me").kind());
		assertEquals(ShadowRequest.Kind.STOP, parse("end your watch").kind());
		assertEquals(ShadowRequest.Kind.SENSE, parse("report in").kind());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("never follow Finch").kind());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("should we track Finch?").kind());
		assertEquals("this village", parse("protect this village while I'm gone").subject());
		assertEquals(3, ShadowOrders.steps("go to camp, then scan for danger and guard there").size());
	}
}
