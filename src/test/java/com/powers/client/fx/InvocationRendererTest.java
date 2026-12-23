package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.network.InvocationCue;
import java.lang.reflect.Proxy;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvocationRendererTest {
	@Test
	void allSixStrokesLeaveTheReticleClearWithinOneBoundedSubmission() {
		int[] count = {0};
		var out = (VertexConsumer) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						float z = (float) args[2];
						assertTrue(z < -.4 && z > -.9);
						assertTrue(Math.hypot((float) args[0], (float) args[1]) / -z > .23);
						count[0]++;
					}
					return proxy;
				});
		for (int pattern = 0; pattern <= 5; pattern++) {
			for (double t : new double[]{0, .35, .9}) {
				int previous = 601;
				for (boolean reduced : new boolean[]{false, true}) {
					count[0] = 0;
					var cue = new InvocationCue(0x121212, 778, pattern);
					new InvocationRenderer.Stroke(new Quaternionf(), 1, cue, t, 1, reduced).draw(out);
					assertTrue(count[0] > 0 && count[0] < previous);
					assertEquals(0, count[0] % 4);
					previous = count[0];
				}
			}
		}
	}
}
