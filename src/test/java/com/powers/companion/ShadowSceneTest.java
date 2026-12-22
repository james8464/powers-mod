package com.powers.companion;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShadowSceneTest {
	@Test
	void taskOnlyReportsAuthoredStepsAndDoesNotAdvanceThem() {
		var tasks = new ShadowTaskController();
		assertEquals("idle", ShadowScene.task(tasks));
		tasks.submit(ShadowTask.create(ShadowRequest.Kind.ATTACK, "OtherPlayer 42 67 -101", 1, 10, 110, 0));
		assertEquals("engage_target/validate_target", ShadowScene.task(tasks));
		assertEquals("engage_target/validate_target", ShadowScene.task(tasks));
		tasks.advance();
		assertEquals("engage_target/engage", ShadowScene.task(tasks));
		tasks.cancel("test");
		assertEquals("idle", ShadowScene.task(tasks));
	}

	@Test
	void registryLabelsRejectPrivateOrUnboundedIdentifiers() {
		assertEquals("unknown", ShadowScene.label(null));
		assertEquals("shadow_sword", ShadowScene.label(Identifier.tryParse("powers:shadow_sword")));
		assertEquals("oak_log", ShadowScene.label(Identifier.tryParse("minecraft:oak_log")));
		for (String id : new String[] {"other:private", "powers:room_42_99_88",
				"minecraft:private/world", "powers:9ca97711-a158-4cf9-8b73-dff95dc9b84a",
				"minecraft:" + "a".repeat(49)}) {
			assertEquals("unknown", ShadowScene.label(Identifier.tryParse(id)));
		}
	}

	@Test
	void timeWrapsWithTheWorldClock() {
		assertEquals("dawn", ShadowScene.dayPart(-1));
		assertEquals("day", ShadowScene.dayPart(6_000));
		assertEquals("dusk", ShadowScene.dayPart(12_000));
		assertEquals("night", ShadowScene.dayPart(18_000));
		assertEquals("dawn", ShadowScene.dayPart(24_000));
	}
}
