package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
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
			for (var eye : new Vec3[]{Vec3.ZERO, new Vec3(-29999980, -64, 29999980)}) {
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
