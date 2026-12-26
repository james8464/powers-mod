package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.OrbitCue;
import com.powers.power.rites.OrbitMotion;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrbitGeometryTest {
	private int count;
	private final VertexConsumer out = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
			new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
				if (method.getName().equals("addVertex")) {
					for (int j = 0; j < 3; j++) assertTrue(Float.isFinite(((Number) args[j]).floatValue()));
					count++;
				}
				return proxy;
			});

	@Test
	void lensStaysFiniteOverheadAndWhileGrowthSaturates() {
		for (var p : List.of(new Vec3(0, 19, 0), new Vec3(.5, -.2, 1), new Vec3(9, 3, -17))) {
			for (boolean low : new boolean[]{false, true}) for (boolean dark : new boolean[]{false, true}) {
				for (double t : new double[]{.25, 35, 125.5, 233, 548, 950, 1200, 5200}) {
					count = 0;
					double gap = p.length() - OrbitMotion.radius(t);
					HorizonLens.occult(out, p, t);
					assertEquals(gap < .73 ? 0 : 640, count);
					HorizonLens.draw(out, p, t, dark, 1, low);
					if (gap <= .08) {
						assertEquals(0, count, "Camera inside the horizon must stay unobscured");
						continue;
					}
					assertTrue(count > 0 && count <= (low ? 1500 : 8000));
					assertEquals(0, count % 4);
				}
			}
			count = 0;
			HorizonLens.draw(out, p, -1, false, 1, false);
			HorizonLens.draw(out, p, 28, false, 0, false);
			HorizonLens.draw(out, Vec3.ZERO, 28, false, 1, false);
			assertEquals(0, count);
		}
	}

	@Test
	void aftershocksExpireEvenWithNoFurtherPackets() {
		var p = new Vec3(0, 1, 17);
		for (int event : new int[]{OrbitCue.IMPLODE, OrbitCue.HIT}) {
			var cue = new OrbitCue(12, p, false, event, null, 0);
			count = 0;
			OrbitAftershock.draw(out, cue, p, 5.5, 5, 1, false);
			int full = count;
			assertTrue(full > 0 && full < 1000);
			count = 0;
			OrbitAftershock.draw(out, cue, p, 5.5, 5, 1, true);
			assertTrue(count > 0 && count < full);
			count = 0;
			OrbitAftershock.draw(out, cue, p, 28, 5, 1, false);
			assertEquals(0, count);
		}
	}
}
