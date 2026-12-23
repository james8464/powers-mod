package com.powers.realm;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import static com.powers.realm.BellwakeStory.REGISTRY;
import static com.powers.realm.BellwakeStory.FERRY;
import static com.powers.realm.BellwakeStory.ORRERY;
import static com.powers.realm.BellwakeStory.outcome;
import static com.powers.realm.BellwakeStory.shadow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BellwakeStoryTest {
	private static void chapter(BellwakeStory story, List<String> log, int answer) {
		assertNull(story.next(log));
		assertTrue(story.available(log));
		log.add(story.key+"met");
		assertFalse(story.mayChoose(log));
		var seen = new HashSet<BellwakeStory.Scene>();
		for (int i=0; i<3; i++) {
			var next = story.next(log);
			assertNotNull(next);
			if (story == FERRY && i == 0) assertEquals(ORRERY.decision(log) == 1 ? -68 : 68, next.dx());
			assertTrue(seen.add(next));
			log.add(story.key+"site"+story.scenes.indexOf(next));
		}
		assertTrue(story.mayChoose(log));
		log.add(story.key+answer);
		assertFalse(story.mayChoose(log));
		assertEquals(answer,story.decision(log));
		assertFalse(story.memory(log).isBlank());
	}

	@Test
	void everyEndingWorksInEitherOrderAndSurvivesAnOldCompletedSave() {
		for (boolean reverse : List.of(true,false)) {
			var endings = new HashSet<String>();
			for (int i=1;i<=2;i++) for (int k=1;k<=2;k++) for (int m=1;m<=2;m++) {
				var log = new ArrayList<String>();
				if (reverse) log.addAll(List.of("bellwake_answer_forcefield","bellwake_ferry"));
				chapter(reverse?REGISTRY:ORRERY,log,reverse?k:i);
				assertFalse(FERRY.available(log));
				chapter(reverse?ORRERY:REGISTRY,log,reverse?i:k);
				for (var kind : RealmKind.values()) for (var site : RealmLayout.sites(kind)) {
					assertFalse(FERRY.available(log));
					log.add(site.id());
				}
				String early = REGISTRY.memory(log);
				chapter(FERRY,log,m);
				assertEquals(early,REGISTRY.memory(log));
				assertTrue(endings.add(outcome(List.copyOf(log))));
				assertTrue(shadow(log).contains(outcome(log)));
			}
			assertEquals(8,endings.size());
		}
	}
}
