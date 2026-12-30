package com.powers.power.crystals;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreationBlueprintRegistryTest {
	@Test
	void rejectsTruncatedOffsetsAndPropertiesThatDoNotFitTheBlock() {
		String json = """
				{"name":"Workshop","blocks":[{"pos":[%s,0,0],"block":"minecraft:%s","orientation":"%s"}]}
				""";
		for (var value : List.of("1.8", "1.0000000000000001", "1e-900", "-2147483648", "4294967296", "true", "\"1\"")) {
			assertThrows(IllegalArgumentException.class, () -> CreationBlueprintParser.parse(
					"powers:unsafe", object(json.formatted(value, "stone", ""))), value);
		}
		for (var invalid : List.of("north", "top", "z", "up")) {
			assertThrows(IllegalArgumentException.class, () -> CreationBlueprintParser.parse(
					"powers:unsafe", object(json.formatted("1", "stone", invalid))));
		}
		var ladder = CreationBlueprintParser.parse("powers:gallery", object(json.formatted("-2", "ladder", "east")));
		assertEquals("east", ladder.blocks().getFirst().orientation());
	}

	@Test
	void datapackBlockBlueprintEnforcesBudgetsAndMaterialAllowlist() {
		var valid = CreationBlueprintParser.parse("powers:test", object("""
				{"name":"Test shelter","blocks":[
				 {"pos":[0,0,0],"block":"minecraft:orange_concrete"},
				 {"pos":[1,0,0],"block":"minecraft:glowstone"}]}
				"""));
		assertEquals(2, valid.blocks().size());
		assertEquals("Test shelter", valid.name());

		assertThrows(IllegalArgumentException.class, () -> CreationBlueprintParser.parse(
				"powers:unsafe", object("""
						{"name":"Unsafe","blocks":[{"pos":[0,0,0],"block":"minecraft:chest"}]}
						""")));
		assertThrows(IllegalArgumentException.class, () -> CreationBlueprintParser.parse(
				"powers:oversize", object("""
						{"name":"Wide","blocks":[{"pos":[16,0,0],"block":"minecraft:stone"}]}
						""")));
	}

	@Test
	void vanillaTemplatesAreAnExplicitSmallAllowlist() {
		var approved = CreationBlueprintParser.parse("powers:plains", object("""
				{"name":"Plains shelter","template":"minecraft:village/plains/houses/plains_small_house_1"}
				"""));
		assertTrue(approved.isVanillaTemplate());
		assertThrows(IllegalArgumentException.class, () -> CreationBlueprintParser.parse(
				"powers:monument", object("""
						{"name":"Nope","template":"minecraft:monument/monument"}
						""")));
	}

	@Test
	void publicationIsAtomicAndSelectionOrderIsStable() {
		CreationBlueprintRegistry registry = new CreationBlueprintRegistry();
		assertTrue(registry.reload(List.of(
				document("powers:z", "{\"name\":\"Zed\",\"blocks\":[{\"pos\":[0,0,0],\"block\":\"minecraft:stone\"}]}"),
				document("powers:a", "{\"name\":\"Alpha\",\"blocks\":[{\"pos\":[0,0,0],\"block\":\"minecraft:glass\"}]}"))));
		assertEquals(List.of("powers:a", "powers:z"), registry.ids());

		assertFalse(registry.reload(List.of(
				document("powers:safe", "{\"name\":\"Safe\",\"blocks\":[{\"pos\":[0,0,0],\"block\":\"minecraft:stone\"}]}"),
				document("powers:unsafe", "{\"name\":\"Unsafe\",\"blocks\":[{\"pos\":[0,0,0],\"block\":\"minecraft:spawner\"}]}"))));
		assertEquals(List.of("powers:a", "powers:z"), registry.ids());
		assertEquals("powers:z", CreationBlueprintSelection.next("powers:a", registry.ids()));
		assertEquals("powers:a", CreationBlueprintSelection.next("missing", registry.ids()));
	}

	@Test
	void overloadedPackKeepsWheelAndCastOnTheSamePlansAfterReload() {
		var registry = new CreationBlueprintRegistry();
		String plan = """
				{"name":"Shelter","blocks":[{"pos":[0,0,0],"block":"minecraft:stone"}]}
				""";
		String workshop = "powers:orange_chamber";
		String saved = "custom:164";
		String longest = "b:" + "x".repeat(126);
		String tooLong = "a:" + "x".repeat(127);
		assertTrue(registry.reload(List.of(document(workshop, plan), document(saved, plan))));
		assertEquals(saved, CreationBlueprintRegistry.selectedId(saved, registry.ids()));

		var pack = new ArrayList<CreationBlueprintRegistry.Document>();
		pack.add(document(workshop, plan));
		for (int i = 164; i >= 100; i--) pack.add(document("custom:" + i, plan));
		pack.add(document(tooLong, plan));
		pack.add(document(longest, plan));
		assertTrue(registry.reload(pack));
		var ids = registry.ids();
		assertEquals(64, ids.size());
		assertEquals(longest, ids.getFirst());
		assertEquals("custom:161", ids.get(62));
		assertEquals(workshop, ids.getLast());
		for (String stale : List.of("", saved, tooLong, "removed:old_plan")) {
			assertFalse(ids.contains(stale));
			String current = CreationBlueprintRegistry.selectedId(stale, ids);
			assertEquals(workshop, current);
			assertEquals(registry.definitions().get(ids.indexOf(current)), registry.findOrFirst(current));
		}
		for (String visible : ids) assertEquals(visible, CreationBlueprintRegistry.selectedId(visible, ids));
		assertFalse(registry.reload(List.of(document(tooLong, plan))));
		assertEquals(ids, registry.ids());
		assertTrue(registry.reload(List.of(document("custom:only", plan))));
		assertEquals("custom:only", CreationBlueprintRegistry.selectedId(workshop, registry.ids()));
	}

	@Test
	void lookUpGestureDoesNotTrapTheOuterOrangeCrystalModeCycle() {
		assertFalse(CreationBlueprintSelection.isSelectionGesture(true, 0.0F));
		assertFalse(CreationBlueprintSelection.isSelectionGesture(false, -90.0F));
		assertTrue(CreationBlueprintSelection.isSelectionGesture(true, -71.0F));
	}

	private static CreationBlueprintRegistry.Document document(String id, String json) {
		return new CreationBlueprintRegistry.Document(id, object(json));
	}

	private static com.google.gson.JsonObject object(String json) {
		return JsonParser.parseString(json).getAsJsonObject();
	}
}
