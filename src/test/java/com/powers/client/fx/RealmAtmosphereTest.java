package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.realm.worldgen.StillSea;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealmAtmosphereTest {
	@Test
	void stableDistinctRealmsRespectBudgetsAndFadeAtTheWorldBorder() {
		var signatures = new HashSet<Integer>();
		for (var realm : RealmAtmosphere.values()) {
			for (var eye : new Vec3[]{new Vec3(0, 65, 0), new Vec3(-29999980, 65, 29999980)}) {
				var still = sample(realm, eye, 0, 1);
				assertTrue(signatures.add(still.hash));
				assertEquals(still, sample(realm, eye, 0, 1));
				assertNotEquals(still.hash, sample(realm, eye, 0.125, 1).hash);
				assertTrue(still.count > 0 && still.count < 32000);
				assertEquals(0, still.count % 8);
				assertTrue(sample(realm, eye, 0, 0.25).count < still.count);
				assertEquals(0, sample(realm, eye, 0, 0).count);
			}
		}
	}

	@Test
	void mistReplacesTheForegroundOverOpenWaterAndFadesAcrossTheStrand() {
		for (var p : new Vec3[]{Vec3.ZERO, new Vec3(8, 67, -3064), new Vec3(-2048, 80, -1232),
				new Vec3(-736, 67, 0), new Vec3(736, 67, 0), new Vec3(8, 67, -576)}) {
			assertEquals(0, StillSea.openWater(p.x, p.z));
		}
		assertEquals(.5, StillSea.openWater(8, 616), 1e-6);
		assertEquals(.5, StillSea.openWater(-776, 0), 1e-6);
		assertEquals(.5, StillSea.openWater(8, -1192), 1e-6);
		var sea = RealmAtmosphere.BETWEEN;
		var eye = new Vec3(8.5, 66.62, 928.5);
		assertEquals(1, StillSea.openWater(eye.x, eye.z));
		var mist = sample(sea, eye, 0, 1);
		assertEquals(mist, sample(sea, eye, 0, 1));
		assertNotEquals(mist.hash, sample(sea, eye, 40, 1).hash);
		assertTrue(mist.count > 0 && mist.count <= 1024);
		assertEquals(mist.count / 2, sample(sea, eye, 0, .25).count);
		assertEquals(0, sample(sea, eye, 20, 0).count);
		assertEquals(0, sample(sea, eye.add(0, 45, 0), 20, 1).count);
	}

	@Test
	void streetsHideTheSkyBelowThePavementAndTheWhiteReachStaysStill() {
		var realm=RealmAtmosphere.BETWEEN;
		for (int y:new int[]{-64,0,25,52}) assertEquals(0,sample(realm,new Vec3(1160,y,-3074),0,1).count);
		assertTrue(sample(realm,new Vec3(1160,65,-3074),0,1).count>0);
		var glass=new Vec3(8.5,66.62,1256.5);
		var white=sample(realm,glass,0,1);
		assertTrue(white.count>0 && white.count<=1024);
		assertEquals(white,sample(realm,glass,180,1));
		assertEquals(0,sample(realm,glass,0,0).count);
	}

	@Test void theClockHouseKeepsTheSkyClearUpToTheRoof() {
		var clock=com.powers.realm.worldgen.Meridian.CENTRE;
		for (int h:new int[]{2,40,96,129}) for (int x:new int[]{-120,0,92})
			assertEquals(0,sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(clock.offset(x,h,0)),30,1).count);
		assertTrue(sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(clock.east(207)),30,1).count>0);
	}

	@Test void bothVersionsOfTheVillageHaveClearRoofs() {
		var bend=com.powers.realm.worldgen.RiverWorks.YARD;
		for (int x:new int[]{-165,0,83,151}) for (int h:new int[]{4,18,55})
			assertEquals(0,sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(bend.offset(x,h,-40)),40,1).count);
		assertTrue(sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(bend.south(285)),40,1).count>0);
	}

	@Test void theRiverTerraceHasAnUnbrokenSkyline() {
		var site=com.powers.realm.worldgen.UnionCity.CENTRE;
		for (int rise:new int[]{-11,2,53,155}) for (int offset:new int[]{-202,-38,0,146,221})
			assertEquals(0,sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(site.offset(0,rise,offset)),40,1).count);
		assertTrue(sample(RealmAtmosphere.BETWEEN,Vec3.atCenterOf(site.south(440)),40,1).count>0);
	}

	@Test void noSkyRibbonsBelowTheCrystalCeiling() {
		var hub=com.powers.realm.worldgen.BuriedHub.CENTRE;
		var sea=RealmAtmosphere.BETWEEN;
		for (int h:new int[]{4,35,86}) for (int x:new int[]{-75,0,64})
			assertEquals(0,sample(sea,Vec3.atCenterOf(hub.offset(x,h,26)),10,1).count);
		assertTrue(sample(sea,Vec3.atCenterOf(hub.above(135)),10,1).count>0);
	}

	private record Sample(int count, int hash) {}

	private Sample sample(RealmAtmosphere realm, Vec3 eye, double time, double scale) {
		int[] data = {0, 1};
		var out = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
				new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						for (var value : args) assertTrue(Math.abs((float) value) < 48);
						data[0]++;
					}
					data[1] = 31 * data[1] + Arrays.hashCode(args);
					return proxy;
				});
		realm.draw(out, eye, time, scale);
		return new Sample(data[0], data[1]);
	}
}
