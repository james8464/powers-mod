package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ShadowOrdersTest {
	private final ShadowConversationMemory memory = ShadowConversationMemory.empty();
	private final ShadowNameResolver names = ShadowNameResolver.from(Map.of(), Map.of());

	@Test
	void exchangeNeedsAnExplicitOrderForTheOwnersTwoBodies() {
		for (String yes:List.of("swap places", "switch positions with me", "please trade spots", "swap with me"))
			assertEquals("exchange",ShadowOrders.action(yes,memory),yes);
		for (String no:List.of("do not swap places", "swap places with Tom", "swap my sword",
				"what if we switch places", "can Tom swap with me", "switch places with that zombie"))
			assertEquals("",ShadowOrders.action(no,memory),no);
	}

	@Test
	void addressedOrdersAllowOrdinarySpeechButNotMentionsOrNegativeIntent() {
		for (String order : List.of("shadow, come back to me", "Hey Shadow! Could you please get back here?",
				"Shadow hurry back to my side", "Shadow, I need you to regroup with me.")) {
			assertEquals(ShadowRequest.Kind.SUMMON, ShadowRequestParser.parse(order, memory, names).kind(), order);
		}
		assertEquals(ShadowRequest.Kind.NONE, ShadowRequestParser.parse("shadow is gone", memory, names).kind());
		assertEquals(ShadowRequest.Kind.RETURN_VIEW, ShadowRequestParser.parse("Shadow give me back my eyes", memory, names).kind());
		for (String s : List.of("if i get hurt take me home", "never give me 50 levels", "do not teleport alex here",
				"what if you gave me xp", "i have 20 levels", "give me 30 diamonds", "how do i return to the overworld")) {
			assertEquals("", ShadowOrders.action(s, memory), s);
		}
	}

	@Test
	void handlesNamedGroupsAndPreservesNegativeCoordinates() {
		var steps = ShadowOrders.steps("Take me to the Overworld and then watch my back, then teleport Alex and Finch to -20, 80, 20.");
		assertEquals(3, steps.size());
		assertEquals("home", ShadowOrders.action(steps.getFirst(), memory));
		assertEquals(ShadowRequest.Kind.GUARD, ShadowRequestParser.parse("shadow, " + steps.get(1), memory, names).kind());
		assertEquals("move", ShadowOrders.action(steps.getLast(), memory));
		assertEquals(new ShadowPassage(List.of("alex", "finch"), "-20 80 20"), ShadowPassage.parse(steps.getLast()));
		assertEquals(new ShadowPassage(List.of("me"), "waypoint old bridge"),
				ShadowPassage.parse("take me back to waypoint old bridge"));
		assertEquals(new ShadowPassage(List.of("finch"), "4 100 -4"), ShadowPassage.parse("tp finch 4,100,-4"));
		assertEquals("move", ShadowOrders.action("bring Alex over here", memory));
		assertEquals("move", ShadowOrders.action("take me back to my base", memory));
		assertEquals(ShadowRequest.Kind.REMEMBER_PLACE, ShadowRequestParser.parse(
				"Shadow save this spot as old bridge", memory, names).kind());
		assertNull(ShadowPassage.parse("tp @a to 10 30 40"));
		assertNull(ShadowPassage.parse("teleport alex to -1 32"));
	}

	@Test
	void toolsRespectQuantitiesAndDistinguishPointsFromLevels() {
		for (String s : List.of("take me to the overworld", "get me home", "bring me back to the over world",
				"could you find me a way back to the main world please?", "use your darkness to get me out of here")) {
			assertEquals("home", ShadowOrders.action(s, memory), s);
		}
		for (String s : List.of("take me to the Rainbow Hub", "please bring me back to the hub",
				"could you find me a way to the Rainbow Hub?", "teleport me to the Rainbow Hub platform")) {
			assertEquals("hub", ShadowOrders.action(s, memory), s);
		}
		for (var question : List.of("Who needs our help?", "Listen to the bells", "Which kingdoms are under attack?", "Any calls for help?"))
			assertEquals("bells", ShadowOrders.action(question, memory), question);
		assertEquals("", ShadowOrders.action("don't take me to the Rainbow Hub", memory));
		assertEquals("", ShadowOrders.action("how do I get to the Rainbow Hub?", memory));
		assertEquals("move", ShadowOrders.action("take me to waypoint Rainbow Hub", memory));
		assertEquals("move", ShadowOrders.action("teleport Alex to Hub", memory));
		assertEquals("addLevels30", ShadowOrders.action("give me 30 xp levels", memory));
		assertEquals("addLevels25", ShadowOrders.action("could you give me twenty five levels please?", memory));
		assertEquals("setLevels45", ShadowOrders.action("get me to level forty-five", memory));
		assertEquals("addPoints40", ShadowOrders.action("grant me 40 experience points", memory));
		assertEquals("setLevels6", ShadowOrders.action("set my xp level to six", memory));
	}
}
