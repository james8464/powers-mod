package com.powers.companion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ShadowReplyBudgetTest {
	@Test
	void burstsBackOffAndRecoverWithoutStarvingAnIdleHost() {
		var gate = new ShadowReplyBudget();
		for (int i = 0; i < 500; i++) assertEquals(i < 2, gate.reserve());
		gate.release(2400);
		assertFalse(gate.reserve());
		gate.release(0);
		assertTrue(gate.reserve());
		assertFalse(gate.reserve());
		gate.release(300);
		assertTrue(gate.reserve());
		gate.release(100);
		for (int i = 0; i < 500; i++) assertEquals(i < 3, gate.reserve());
	}

	@Test
	void hostEditionDetectionAndClosedWorkerFallback(@TempDir Path root) throws Exception {
		try (var compact = new ShadowInference(root, root)) {
			assertTrue(compact.model().contains("1.5B"));
		}
		Files.createFile(root.resolve("qwen3-4b"));
		var standard = new ShadowInference(root, root);
		assertTrue(standard.model().contains("4B"));
		standard.close();
		assertFalse(standard.ready());
		assertEquals("", standard.generate("question", "").getNow("blocked"));
	}
}
