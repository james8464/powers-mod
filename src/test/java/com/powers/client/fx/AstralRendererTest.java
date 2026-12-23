package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.ShapeFxKind;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import com.powers.spell.SpellEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AstralRendererTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private ShapeFxPayload cue(double phase, boolean channel) {
		return new ShapeFxPayload(1, ShapeFxKind.ASTRAL, 0, 0, 0, 2, channel ? -2.6 : 3.4, 14, 0xAAFF55, phase);
	}

	@Test
	void everySpellAndArtifactSignHasItsOwnChartAndTwoPolarities() {
		var spells = new HashSet<AstralSign>();
		for (SpellEffect effect : SpellEffect.values()) assertTrue(spells.add(AstralSign.of(effect)));
		var charts = new HashSet<AstralChart>();
		for (AstralSign sign : AstralSign.values()) {
			assertTrue(charts.add(AstralChart.of(sign)));
			assertEquals(sign, AstralSign.decode(sign.phase(true)));
			assertEquals(sign, AstralSign.decode(sign.phase(false)));
			assertTrue(sign.phase(true) < 0 && sign.phase(false) > 0);
		}
		assertNull(AstralSign.decode(2.5));
		assertNull(AstralSign.decode(0));
		assertNull(AstralSign.decode(Double.NaN));
	}

	@Test
	void refreshMaintainsPhaseInterruptionExpiresAndReleaseReplacesChannel() {
		var active = new ArrayList<ClientAstralRenderer.Bloom>();
		for (int t = 0; t <= 200; t += 5) {
			ClientAstralRenderer.add(active, cue(-4, true), Vec3.ZERO, Level.OVERWORLD, t, t * 0.2);
		}
		assertEquals(1, active.size());
		var b = active.getFirst();
		assertEquals(0, b.start());
		assertEquals(0.0, b.heading());
		assertFalse(b.expired(205));
		assertTrue(b.expired(211));
		assertTrue(b.expired(-1));
		ClientAstralRenderer.add(active, cue(-4, false), Vec3.ZERO, Level.OVERWORLD, 201, 0);
		assertEquals(1, active.size());
		assertEquals(201, active.getFirst().start());
		assertFalse(active.getFirst().channel());
		for (int i = 0; i < 90; i++) {
			ClientAstralRenderer.add(active, cue(1, false), Vec3.ZERO, Level.OVERWORLD, 205, 0);
		}
		assertEquals(12, active.size());
	}

	@Test
	void everyChartSubmitsFiniteBoundedQuadsAtFractionalTicks() {
		int[] vertices = {0};
		var out = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
				new Class<?>[] {VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						for (Object value : args) assertTrue(Float.isFinite((float) value));
						vertices[0]++;
					}
					return proxy;
				});
		for (var sign : AstralSign.values()) {
			for (boolean dark : new boolean[]{true, false}) {
				var bloom = new ClientAstralRenderer.Bloom(sign, cue(sign.phase(dark), sign == AstralSign.ORBIT),
						Level.OVERWORLD, Vec3.ZERO, 0, 34, 0.7);
				for (Vec3 offset : new Vec3[]{Vec3.ZERO, new Vec3(4, -1, 3), new Vec3(0, -5, 0)}) {
					for (boolean reduced : new boolean[]{true, false}) {
						vertices[0] = 0;
						ClientAstralRenderer.draw(out, bloom, offset, 16.5, 1, reduced);
						assertEquals(0, vertices[0] % 4);
						assertTrue(vertices[0] > 0 && vertices[0] < 800);
					}
				}
			}
		}
	}
}
