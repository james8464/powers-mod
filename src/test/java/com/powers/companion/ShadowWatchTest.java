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
	void onlyDirectRequestsCanWakeTheSpeaker() {
		for (String command : List.of("wake me up", "please wake me", "could you snap me out of it?",
				"bring me back to my body", "return me to my body", "break the link on me", "give me back control"))
			assertEquals(ShadowRequest.Kind.WAKE, parse(command).kind(), command);
		for (String command : List.of("do not wake me", "wake Finch up", "why did you wake me up?",
				"if I fall asleep wake me up", "wake me up tomorrow", "tell me how to wake me up"))
			org.junit.jupiter.api.Assertions.assertNotEquals(ShadowRequest.Kind.WAKE, parse(command).kind(), command);
		assertEquals(ShadowRequest.Kind.RETURN_VIEW, parse("stop sharing").kind());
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
		for (String command : List.of("escort Finch", "follow Finch and protect them", "watch over Finch",
				"protect Finch from monsters", "keep Finch safe", "guard player Finch")) {
			var request = parse(command);
			assertEquals(ShadowRequest.Kind.GUARD, request.kind(), command);
			assertEquals("escort:finch", request.subject(), command);
		}
		assertEquals(List.of("escort finch", "report in"), ShadowOrders.steps("follow Finch and protect them then report in"));
		assertEquals(ShadowRequest.Kind.STOP, parse("end your escort").kind());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("never escort Finch").kind());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("should we escort Finch?").kind());
		assertEquals(ShadowRequest.Kind.DEFEND, parse("protect Finch").kind());
		assertEquals("camp", parse("guard camp").subject());
		assertEquals("owner", parse("keep me safe").subject());
		assertEquals("danger", parse("who’s coming for me?").subject());
		assertEquals("danger", parse("who is coming for me?").subject());
		assertEquals("escort:finch", parse("escort Finch for me, please").subject());
		assertEquals(3, ShadowOrders.steps("go to camp, then scan for danger and guard there").size());
	}
}
