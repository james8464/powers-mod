package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import com.powers.realm.worldgen.RiverWorks;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BendResidentsTest {
	@BeforeAll static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test void onlyTheRestoredStreetAndGreenHollowHaveAttendants() {
		var homes=KingdomPopulation.BEND;
		assertEquals(5,homes.size());
		assertEquals(4,homes.stream().filter(home->home.near(RiverWorks.FULL)).count());
		assertEquals(1,homes.stream().filter(home->home.near(RiverWorks.TRADE)
				&& home.kingdom()==ColourKingdom.GREEN).count());
		var ids=new HashSet<String>();
		var addresses=new HashMap<BlockPos,String>();
		for (var home:homes) {
			assertTrue(ids.add(home.id()),home::id);
			assertFalse(home.near(RiverWorks.EMPTY),home::id);
			assertFalse(home.near(RiverWorks.REPORT),home::id);
			var pos=home.feet();
			addresses.put(pos,home.id());
			for (var route:List.of(RiverWorks.FULL,RiverWorks.TRADE,RiverWorks.SHOP))
				assertTrue(pos.distSqr(route)>9,home::id);
			var job=assertInstanceOf(KingdomPopulation.Station.class,home.job());
			assertFalse(KingdomPopulation.cargo(home)==Items.AIR);
			var marker=job.marker();
			assertEquals(pos.getX()>>4,marker.getX()>>4,home::id);
			assertEquals(pos.getZ()>>4,marker.getZ()>>4,home::id);
			var states=KingdomPopulationTerrain.doorway(marker);
			assertTrue(job.present(states[1],states[2]),()->home.id()+" at "+marker+" found "+states[1]);
			assertFalse(job.present(Blocks.AIR.defaultBlockState(),states[2]));
		}
		assertEquals(5,addresses.size());
		KingdomPopulationTerrain.check(addresses);
	}
}
