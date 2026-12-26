package com.powers.realm;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BellwakeRubbingsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void allNinePagesFitAndEachRealmHasAnIndependentBook() {
		var keys = new HashSet<String>();
		var pages = new HashSet<String>();
		var log = new ArrayList<String>();
		for (var story : BellwakeStory.values()) {
			var book = BellwakeRubbings.book(story);
			assertEquals(3, book.pages().size());
			assertEquals(0, BellwakeRubbings.count(story, log));
			for (int index : new int[]{1, 0, 2}) {
				String key = BellwakeRubbings.key(story, index);
				assertTrue(keys.add(key));
				log.add(key);
				log.add(key);
				String text = book.pages().get(index).raw().getString();
				assertTrue(pages.add(text));
				assertTrue(text.length() <= 205, text);
				assertTrue(text.startsWith(story.scenes.get(index).name()));
			}
			assertEquals(3, BellwakeRubbings.count(story, log));
			assertFalse(story.mayChoose(log));
		}
	}
}
