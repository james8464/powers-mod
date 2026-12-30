package com.powers.realm;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.powers.realm.ColourKingdom.BLUE;
import static com.powers.realm.ColourKingdom.RED;
import static com.powers.realm.SecondColour.AZURE;
import static com.powers.realm.SecondColour.CRIMSON;
import static com.powers.realm.SecondColour.facet;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SecondColourTest {
	@Test void theBlueReadingComesFromBelowTheWaves() {
		var eye=new Vec3(40.5,66.62,938.5);
		var up=Vec3.directionFromRotation(-54.2F,-90);
		var down=Vec3.directionFromRotation(34.3F,-90);
		assertNotNull(facet(eye,up,CRIMSON));
		assertNotNull(facet(eye,down,AZURE));
		assertNull(facet(eye,up,AZURE));
		assertNull(facet(eye,down,CRIMSON));
		assertNull(facet(eye,down.scale(-1),AZURE));
		assertNull(facet(eye,Vec3.ZERO,AZURE));
		assertNull(facet(eye,new Vec3(Double.NaN,0,0),AZURE));
		assertNull(facet(eye.add(0,0,6),up,CRIMSON));
		assertNull(facet(eye,Vec3.directionFromRotation(-30,-90),AZURE));
		assertNull(facet(eye,Vec3.directionFromRotation(23,-90),AZURE));
	}

	@Test void bothFaresAndTheReadingAreNeededForEitherDirection() {
		String red=SevenFares.key(RED),blue=SevenFares.key(BLUE);
		var both=List.of(red,blue,SecondColour.COMPLETE);
		assertSame(RED,SecondColour.opposite(BLUE,both));
		assertSame(BLUE,SecondColour.opposite(RED,both));
		for (var k:ColourKingdom.ALL) {
			assertNotEquals(TempleRite.key(k),SecondColour.READ);
			assertNotEquals(TempleRite.key(k),SecondColour.COMPLETE);
			if (k!=RED && k!=BLUE) assertNull(SecondColour.opposite(k,both));
			for (var missing:both)
				assertNull(SecondColour.opposite(k,both.stream().filter(key -> !key.equals(missing)).toList()));
		}
	}
}
