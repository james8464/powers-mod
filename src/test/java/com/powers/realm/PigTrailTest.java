package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static com.powers.realm.KingdomDefenderPosts.BIRCH_GATE;
import static com.powers.realm.PigTrail.COMPLETE;
import static com.powers.realm.PigTrail.FOUND;
import static com.powers.realm.PigTrail.STRIPE;
import static com.powers.realm.PigTrail.TRAIL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PigTrailTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test void thePigClearsTheShutGateAndStaysOnTheFinishedLane() {
		var gate=Vec3.atBottomCenterOf(BIRCH_GATE);
		assertEquals(gate.add(0,0,-1),PigTrail.dash(0));
		var path=new HashMap<BlockPos,String>();
		for (int tick=0;tick<=56;tick++) {
			var feet=PigTrail.dash(tick);
			if (Math.abs(feet.z-gate.z)<.4) assertTrue(feet.y-gate.y>1.5,"Gate collision at "+tick);
			if (tick>0) assertTrue(feet.distanceTo(PigTrail.dash(tick-1))<.75,"Discontinuous run at "+tick);
			var tile=BlockPos.containing(feet.x,gate.y,feet.z);
			if (!tile.equals(BIRCH_GATE)) path.put(tile,"piglet");
		}
		assertTrue(PigTrail.dash(56).distanceTo(gate.add(-8,0,3))<.01);
		KingdomPopulationTerrain.check(path);
	}

	@Test void aClearRoadLeadsAwayFromTheOrangeReturnPortal() {
		var city=ColourKingdom.ORANGE;
		assertEquals(new BlockPos(city.x(),64,city.z()+ColourKingdom.RETURN_Z-20),STRIPE);
		var crossing=KingdomPopulationTerrain.doorways(STRIPE.west().above(),STRIPE.east().above());
		for (var row:crossing.values()) assertTrue(row[0].is(Blocks.STRIPPED_BIRCH_WOOD) && row[1].isAir());
		var road=KingdomPopulationTerrain.doorways(STRIPE.north(7).above(),STRIPE.north().above());
		for (var row:road.values()) assertTrue(row[0].isSolidRender() && row[1].isAir());
	}

	@Test void shadowGivesDirectionsForTheCurrentLegOnly() {
		assertTrue(PigTrail.guide(List.of()).contains(BIRCH_GATE.toShortString()));
		String trail=PigTrail.guide(List.of(TRAIL));
		assertTrue(trail.contains(STRIPE.toShortString()) && trail.contains("north") && trail.contains("carrot"));
		String home=PigTrail.guide(List.of(TRAIL,FOUND));
		assertTrue(home.contains(BIRCH_GATE.toShortString()));
		assertFalse(home.contains(STRIPE.toShortString()));
		assertFalse(PigTrail.guide(List.of(TRAIL,FOUND,COMPLETE)).contains(BIRCH_GATE.toShortString()));
	}
}
