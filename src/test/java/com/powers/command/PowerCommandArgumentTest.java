package com.powers.command;

import com.mojang.brigadier.StringReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PowerCommandArgumentTest {
	@Test
	void travelDimensionConsumesACompleteNamespacedIdentifier() throws Exception {
		StringReader reader = new StringReader("minecraft:the_nether");

		assertEquals("minecraft:the_nether", PowerCommand.dimensionArgument().parse(reader));
		assertEquals(reader.getTotalLength(), reader.getCursor());
	}

	@Test
	void testActorSettingsDoNotSilentlyChangeMisspelledFlagsToFalse() {
		assertThrows(IllegalArgumentException.class,
				() -> TestActorCommandSupport.parse("10,darkness,tru,true,false,fireball"));
		assertThrows(IllegalArgumentException.class,
				() -> TestActorCommandSupport.parse("10,darkness,true,true,false,lightning,fireball"));
		assertEquals("", TestActorCommandSupport.parse("0,light,true,false,false,").scriptedAction());
	}
}
