package com.powers.power.rites;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Observer interpolation, packet bounds and the complete server command surface. */
class OrbitMotionTest {
	@Test
	void retainedRitesMatchTheDialAndCommandTree() {
		var root = RiteCasting.commands().build();
		var keys = java.util.Set.of("quickening","rewind","rewrite","stillstride","stormheart","grip",
				"gaze","sunder","effigy","horizon","sundering","reclaim","tremor","lodestone","refuge","silence");
		assertEquals(keys, Rite.DIAL.stream().map(r -> r.key).collect(java.util.stream.Collectors.toSet()));
		var expected = new java.util.HashSet<>(keys);
		expected.addAll(java.util.List.of("release","near","far","crush","rend"));
		assertEquals(expected, root.getChildren().stream().map(node -> node.getName()).collect(java.util.stream.Collectors.toSet()));
	}

	@Test
	void growthIsContinuousBoundedAndRankDependent() {
		assertEquals(.4, OrbitMotion.radius(0));
		assertTrue(OrbitMotion.growth(10) > OrbitMotion.growth(1));
		assertEquals(1, OrbitMotion.growth(10));
		for (int i = 1; i <= OrbitMotion.MAX_AGE; i++) {
			assertTrue(OrbitMotion.radius(i) > OrbitMotion.radius(i - 1));
			assertTrue(OrbitMotion.pullRadius(i) > OrbitMotion.radius(i));
		}
		assertEquals(10, OrbitMotion.radius(5000));
		assertEquals(32, OrbitMotion.pullRadius(5000));
		assertTrue(OrbitMotion.pull(new Vec3(2, 1, 0), 800, false, false).x < 0);
		var fromCaster = new Vec3(0, -3.25, -20);
		assertTrue(OrbitMotion.pullRadius(0) > fromCaster.length());
		for (boolean dark : new boolean[]{false, true}) {
			var launch = OrbitMotion.pull(fromCaster, 0, dark, true).scale(OrbitMotion.growth(0));
			assertTrue(launch.z > .25 && launch.y > .16);
			assertTrue(launch.dot(fromCaster) < 0);
			assertTrue(OrbitMotion.pull(new Vec3(0, 4, 0), 0, dark, true).y < 0);
			assertTrue(Double.isFinite(OrbitMotion.pull(Vec3.ZERO, 0, dark, true).length()));
		}
	}

	@Test
	void everyStageRequiresMoreLightningAndStrongCastersDoMore() {
		int i = 0;
		for (int age : new int[]{0, 200, 500, 900}) {
			assertEquals(i, OrbitMotion.stage(age));
			int required = OrbitMotion.disruptionRequired(age);
			assertEquals(new int[]{12,24,48,96}[i++], (int) Math.ceil(required / (double) OrbitMotion.disruption(10)));
			assertTrue(OrbitMotion.disruption(10) > OrbitMotion.disruption(1));
		}
	}

	@Test
	void flightSnapshotsEncodeTheRealSourceOnlyWhenPresent() {
		var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
		try {
			for (int age : new int[]{-5,-4,-3,-2,-1,0,140,1200}) {
				var from = age <= OrbitCue.DEBRIS ? new net.minecraft.core.BlockPos(12, 105, -67) : null;
				var cue = new OrbitCue(8256, new Vec3(25000001.75, -10, -24.25), true, age, from, from == null ? 0 : 827);
				OrbitCue.CODEC.encode(buffer, cue);
				assertTrue(buffer.readableBytes() <= 42);
				assertEquals(cue, OrbitCue.CODEC.decode(buffer));
				assertEquals(0, buffer.readableBytes());
			}
		} finally {
			buffer.release();
		}
		for (int age : new int[]{-6,-4,1201}) assertThrows(IllegalArgumentException.class,
				() -> new OrbitCue(7, Vec3.ZERO, false, age, null, 0));
		assertThrows(IllegalArgumentException.class, () -> new OrbitCue(7, new Vec3(Double.NaN, 0, 0), false, 0, null, 0));
	}
}
