package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RoseGate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoseVeilTest {
	@BeforeAll static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static BlockState open(BlockPos p) {
		var sill = RoseGate.TRIGGER;
		assertEquals(sill.getX() >> 4, p.getX() >> 4);
		assertEquals(sill.getZ(), p.getZ());
		if (p.equals(sill)) return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
		if (p.equals(sill.above(8))) return Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
		return Blocks.AIR.defaultBlockState();
	}

	@Test void visibleFromTheFlockAndOnlyInsideTheSevenWoolCourses() {
		assertTrue(RoseVeil.nearby(Vec3.atBottomCenterOf(PinkGlen.SHEEP)));
		var centre = Vec3.atCenterOf(RoseGate.TRIGGER);
		assertTrue(RoseVeil.nearby(centre.add(60,0,0)));
		assertFalse(RoseVeil.nearby(centre.add(60,.01,0)));
		long cells = RoseVeil.aperture(RoseVeilTest::open);
		assertEquals(37, Long.bitCount(cells));
		int[] rows = {28,62,127,127,127,62,28};
		for (int i=0; i<7; i++) assertEquals(rows[i], (cells >>> (7*i)) & 127);
	}

	@Test void brokenMarkersExtinguishTheVeilAndPlacedBlocksCutIndividualHoles() {
		var sill = RoseGate.TRIGGER;
		for (var broken : new BlockPos[]{sill, sill.above(8)})
			assertEquals(0, RoseVeil.aperture(p -> broken.equals(p) ? Blocks.AIR.defaultBlockState() : open(p)));
		var covered = sill.above(4);
		long cells = RoseVeil.aperture(p -> covered.equals(p) ? Blocks.STONE.defaultBlockState() : open(p));
		assertEquals(RoseVeil.aperture(RoseVeilTest::open) ^ (1L<<24), cells);
		assertEquals(36*4, sample(cells, 10, 0, -6).vertices);
		assertEquals(0, sample(0, 10, 1, -6).vertices);
	}

	@Test void noMotionStillCommunicatesTheOfferingAndPollenIsBoundedOnBothSides() {
		long cells = RoseVeil.aperture(RoseVeilTest::open);
		var still = sample(cells, 1, 0, -6);
		assertEquals(37*4, still.vertices);
		assertEquals(still, sample(cells, 271, .25, -6));
		assertNotEquals(sample(cells, 10, 1, -6), sample(cells, 70, 1, -6));
		for (int t=0; t<181; t+=9) {
			var few = sample(cells, t, .55, -6);
			var all = sample(cells, t, 1, 6);
			assertTrue(few.vertices >= still.vertices && few.vertices <= 40*4);
			assertTrue(all.vertices > still.vertices && all.vertices <= 42*4);
		}
	}

	private record Sample(int vertices, int hash) {}

	private static Sample sample(long cells, double time, double scale, float z) {
		int[] data = {0,1};
		float[] corners = new float[4];
		var out = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
				new Class<?>[]{VertexConsumer.class}, (proxy, method, args) -> {
					if (method.getName().equals("addVertex")) {
						float x=(float)args[0], y=(float)args[1];
						assertTrue(x>=0 && x<=7 && y>=0 && y<=7 && Math.abs((float)args[2]-z)<.04);
						int n = data[0]++ % 4;
						if (n<2) {
							corners[2*n]=x;
							corners[2*n+1]=y;
						} else if (n==2) {
							float area=(corners[2]-corners[0])*(y-corners[1])-(corners[3]-corners[1])*(x-corners[0]);
							assertTrue(area*z<0, "Winding faces the camera");
						}
					}
					if (method.getName().equals("setUv"))
						for (var uv : args) assertTrue((float)uv>=0 && (float)uv<=1.00001f);
					data[1] = 31*data[1] + Arrays.hashCode(args);
					return proxy;
				});
		RoseVeil.draw(out, 0,0,z, cells, time, scale, .125f,.875f,.125f,.875f);
		return new Sample(data[0],data[1]);
	}
}
