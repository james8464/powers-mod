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
				"gaze","sunder","effigy","horizon","choir");
		assertEquals(keys, Rite.DIAL.stream().map(r -> r.key).collect(java.util.stream.Collectors.toSet()));
		var expected = new java.util.HashSet<>(keys);
		expected.addAll(java.util.List.of("release","near","far","crush","rend"));
		assertEquals(expected, root.getChildren().stream().map(node -> node.getName()).collect(java.util.stream.Collectors.toSet()));
	}

	@Test
	void sixStarsSpiralToSeparateImpactsAndFinishAtTheWell() {
		var center = new Vec3(-19, 64, 47);
		for (int i = 0; i < OrbitMotion.COUNT; i++) {
			int start = OrbitMotion.launchTick(i);
			int end = OrbitMotion.impactTick(i);
			assertEquals(0.0, OrbitMotion.progress(i, start - 1));
			assertEquals(1.0, OrbitMotion.progress(i, end + 1));
			var from = OrbitMotion.comet(center, i, start);
			for (int age = start + 1; age <= end; age++) {
				var to = OrbitMotion.comet(center, i, age);
				assertTrue(from.y > to.y && from.distanceTo(to) < 4);
				from = to;
			}
			assertEquals(center.y, from.y);
			assertEquals((OrbitMotion.COUNT - 1 - i) * 1.24, from.distanceTo(center), .00001);
		}
		assertEquals(OrbitMotion.CHOIR_TICKS, OrbitMotion.impactTick(OrbitMotion.COUNT - 1));
	}

	@Test
	void palettesAndBroadsidesSurviveTheWire() {
		var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
		try {
			for (int age : new int[]{-7,-2,-1,0,140}) for (int mask = 0; mask < 4; mask++) {
				var cue = new OrbitCue(8256, (mask & 1) != 0, new Vec3(25000001.75, -10, -24.25), (mask & 2) != 0, age);
				OrbitCue.CODEC.encode(buffer, cue);
				assertTrue(buffer.readableBytes() <= 42);
				assertEquals(cue, OrbitCue.CODEC.decode(buffer));
				assertEquals(0, buffer.readableBytes());
			}
		} finally {
			buffer.release();
		}
	}

	@Test
	void badAgesAndPositionsAreRejected() {
		for (int age : new int[]{-8,161}) assertThrows(IllegalArgumentException.class,
				() -> new OrbitCue(7, true, Vec3.ZERO, false, age));
		assertThrows(IllegalArgumentException.class, () -> new OrbitCue(7, true, new Vec3(Double.NaN, 0, 0), false, 0));
	}
}
