package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import com.powers.magic.MagicActionCatalogue;
import com.powers.magic.MagicOrigin;
import com.powers.network.InvocationCue;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** Compare actual geometry, independently of hue and the six fallback patterns. */
class BellwakeSkyTest {
	@Test
	void everyInnateHasAUniqueStationaryChartInReducedMotion() {
		var paths = new HashSet<Long>();
		for (var action : MagicActionCatalogue.defaults().definitions()) {
			int seed = action.signature().glyphSeed();
			if (action.origin() != MagicOrigin.INNATE) {
				assertNull(BellwakeSky.forSeed(seed));
				continue;
			}
			assertNotNull(BellwakeSky.forSeed(seed));
			var cue = new InvocationCue(CastPalette.DARK, seed, 0);
			var reduced = sample(cue, .05, true);
			assertTrue(paths.add(reduced.geometry), action.id().value());
			assertEquals(reduced.geometry, sample(cue, .86, true).geometry);
			var full = sample(cue, .05, false);
			assertNotEquals(full.geometry, sample(cue, .86, false).geometry);
			assertTrue(full.vertices > reduced.vertices);
			assertEquals(full.geometry, sample(new InvocationCue(0xFFF88A, seed, 2), .05, false).geometry);
		}
		assertEquals(23, paths.size());
	}

	private Frame sample(InvocationCue cue, double age, boolean reduced) {
		var frame = new Frame();
		var out = (VertexConsumer) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						float z = (float) args[2];
						assertTrue(z < -.4 && z > -.9);
						assertTrue(Math.hypot((float) args[0], (float) args[1]) / -z > .23);
						for (Object value : args) frame.geometry = 31 * frame.geometry + Float.floatToIntBits((float) value);
						frame.vertices++;
					}
					if (method.getName().equals("setColor") && args.length == 1 && cue.rgb() == CastPalette.DARK) {
						int color = (int) args[0];
						assertEquals((color & 255) * 0x010101, color & 0xffffff);
					}
					return proxy;
				});
		new InvocationRenderer.Stroke(new Quaternionf(), 1, cue, age, 1, reduced).draw(out);
		assertTrue(frame.vertices > 0 && frame.vertices <= 600);
		assertEquals(0, frame.vertices % 4);
		return frame;
	}

	private static final class Frame {
		private int vertices;
		private long geometry;
	}
}
