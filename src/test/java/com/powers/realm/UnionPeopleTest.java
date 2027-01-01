package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import com.powers.realm.worldgen.UnionCity;
import com.powers.realm.worldgen.UnionFair;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnionPeopleTest {
	@BeforeAll static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test void everyResidentHasAMarkerAndStandingRoomInTheFinishedCity() {
		var chunks=new HashMap<BlockPos,Map<BlockPos,BlockState[]>>();
		var ids=new HashSet<String>();
		var feet=new HashSet<BlockPos>();
		for (var k:ColourKingdom.ALL) for (var home:KingdomPopulation.streets(k)) ids.add(home.id());
		for (var home:KingdomPopulation.UNION) {
			var pos=home.feet();
			assertTrue(ids.add(home.id()),home::id);
			assertTrue(feet.add(pos),home::id);
			assertEquals(UnionCity.CENTRE.getY()+1,pos.getY());
			var station=assertInstanceOf(KingdomPopulation.Station.class,home.job());
			assertFalse(station.goods()==Items.AIR);
			var marker=station.marker();
			assertEquals(pos.getX()>>4,marker.getX()>>4,home::id);
			assertEquals(pos.getZ()>>4,marker.getZ()>>4,home::id);
			var origin=new BlockPos(pos.getX()&~15,pos.getY(),pos.getZ()&~15);
			var chunk=chunks.computeIfAbsent(origin,start->KingdomPopulationTerrain.doorways(start,start.offset(15,0,15)));
			var row=chunk.get(pos);
			assertTrue(row[0].isSolidRender() && row[1].isAir() && row[2].isAir(),
					()->home.id()+" at "+pos+" on "+row[0]+" under "+row[1]+" and "+row[2]);
			var marks=chunk.get(new BlockPos(marker.getX(),pos.getY(),marker.getZ()));
			int i=marker.getY()-pos.getY()+1;
			assertTrue(station.present(marks[i],marks[i+1]),()->home.id()+" at "+marker+" found "+marks[i]);
			assertFalse(station.present(Blocks.AIR.defaultBlockState(),marks[i+1]));
		}
	}

	@Test void mixedCrowdLeavesTheFiringLaneAndTheGrainRoadClear() {
		var colours=new EnumMap<ColourKingdom,Integer>(ColourKingdom.class);
		int inner=0,outer=0,watch=0;
		for (var home:KingdomPopulation.UNION) {
			colours.merge(home.kingdom(),1,Integer::sum);
			var pos=home.feet().subtract(UnionCity.CENTRE);
			int x=Math.abs(pos.getX());
			assertTrue(x>=4,home::id);
			assertTrue(home.feet().getX()+5<UnionFair.LINE.getX(),home::id);
			if (x<=5) {
				assertFalse(home.eastWest(),home::id);
				if (pos.getZ()<136) inner++;
				else {
					assertTrue(home.near(UnionCity.LANDING.above()));
					outer++;
				}
			}
			if (pos.getZ()==152) watch++;
		}
		assertEquals(10,inner);
		assertEquals(2,outer);
		assertEquals(2,watch);
		for (var k:ColourKingdom.ALL) assertTrue(colours.getOrDefault(k,0)>=4,k::id);
	}

	@Test void watchSharesEachStationChunkAndAcceptsAnyOrder() {
		var offered=new java.util.ArrayList<String>();
		offered.add(UnionWatch.SEAL);
		var ids=new HashSet<java.util.UUID>();
		var homes=new HashMap<BlockPos,String>();
		for (var post:UnionVolunteers.POSTS.reversed()) {
			assertTrue(ids.add(post.id()));
			var feet=post.feet();
			homes.put(feet,post.memory());
			var marker=post.station().marker();
			assertEquals(feet.getX()>>4,marker.getX()>>4);
			assertEquals(feet.getZ()>>4,marker.getZ()>>4);
			var states=KingdomPopulationTerrain.doorway(marker);
			assertTrue(post.station().present(states[1],states[2]),post::memory);
			assertFalse(UnionVolunteers.complete(offered));
			assertTrue(UnionVolunteers.guide(offered).contains(UnionVolunteers.POSTS.getFirst().feet().toShortString()));
			offered.add(post.memory());
		}
		assertEquals(3,homes.size());
		assertTrue(UnionVolunteers.complete(offered));
		KingdomPopulationTerrain.check(homes);
	}
}
