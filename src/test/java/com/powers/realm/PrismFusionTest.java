package com.powers.realm;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.powers.realm.PrismFusion.Visit;
import static com.powers.realm.PrismFusion.colour;
import static com.powers.realm.worldgen.PrismBench.LEVER;
import static com.powers.realm.worldgen.PrismBench.PISTON;
import static com.powers.realm.worldgen.PrismBench.chest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrismFusionTest {
	@Test void theSevenLatchesAndOnlyTheLatchesCarryColour() {
		for (int x=2;x<=4;x++) for (int y=64;y<=67;y++) for (int z=-3041;z<=-3027;z++) {
			var p=new BlockPos(x,y,z);
			var expected=ColourKingdom.ALL.stream().filter(k->p.equals(chest(k))).findFirst().orElse(null);
			assertEquals(expected,colour(p),p::toString);
		}
		assertNull(colour(LEVER));
		assertNull(colour(PISTON));
	}

	@Test void everySubsetCanFinishInAnyOrderButRepeatsDoNotRefreshTheVisit() {
		var tether=new RealmTether(UUID.randomUUID(),UUID.randomUUID());
		for (int bits=0;bits<128;bits++) {
			var visit=new Visit(tether,bits,123);
			assertEquals(bits==127,visit.missing()==null);
			if (visit.missing()!=null) assertFalse(visit.heard(visit.missing()));
			for (var k:ColourKingdom.ALL.reversed()) {
				var next=visit.add(k,100);
				if (visit.heard(k)) assertSame(visit,next);
				else assertEquals(Integer.bitCount(visit.notes())+1,Integer.bitCount(next.notes()));
				visit=next;
			}
			assertNull(visit.missing());
			assertTrue(visit.current(tether,visit.until()-1));
			assertFalse(visit.current(tether,visit.until()));
			assertFalse(visit.current(new RealmTether(tether.session(),UUID.randomUUID()),100));
			assertFalse(visit.current(new RealmTether(UUID.randomUUID(),tether.body()),100));
		}
	}
}
