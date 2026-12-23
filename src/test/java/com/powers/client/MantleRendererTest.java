package com.powers.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Proxy;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MantleRendererTest {
	@Test
	void regaliaStaysFiniteAndLocalAtEveryDetailLevel() {
		int[] vertices = {0};
		var out = (VertexConsumer) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						for (var coordinate : args) assertTrue(Math.abs((float) coordinate) < 4);
						vertices[0]++;
					}
					return proxy;
				});
		for (var role : MantleRenderer.Role.values()) {
			for (boolean casting : new boolean[]{false, true}) {
				int limit = 400;
				for (boolean sparse : new boolean[]{false, true}) {
					vertices[0] = 0;
					var frame = new MantleRenderer.Frame(role, Vec3.ZERO, 1.77, 54, .8, casting, sparse);
					MantleRenderer.draw(frame, out);
					assertTrue(vertices[0] > 0 && vertices[0] <= limit);
					assertEquals(0, vertices[0] % 4);
					limit = vertices[0];
				}
			}
		}
	}
}
