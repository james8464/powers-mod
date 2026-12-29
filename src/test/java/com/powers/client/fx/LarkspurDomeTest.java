package com.powers.client.fx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LarkspurDomeTest {
	@Test
	void mergedPanelsExactlyCoverTheFiveExposedVoxelSurfaces() {
		boolean[][][] covered=new boolean[5][112][112];
		int squares=0,panels=0,glints=0;
		float floor=56,peak=0;
		var sections=LarkspurDome.Mesh.SECTIONS;
		assertTrue(sections.length<=3*Long.SIZE);
		for (var section:sections) for (var f:section.faces()) {
			panels++;
			floor=Math.min(floor,f.y());
			peak=Math.max(peak,f.endY());
			boolean top=f.y()==f.endY(),alongZ=f.x()==f.endX();
			int side=top?4:alongZ?(f.x()>0?0:1):(f.z()>0?2:3);
			int width=(int)(alongZ?f.endZ()-f.z():f.endX()-f.x());
			int height=(int)(top?f.endZ()-f.z():f.endY()-f.y());
			assertTrue(width>=1 && height>=1);
			if (f.phase()>=0) {
				glints++;
				assertEquals(1,width*height);
			}
			assertTrue(f.low()>0 && f.high()>0 && Math.max(f.low(),f.high())+42<180);
			float plane=top ? f.y() : Math.abs(alongZ?f.x():f.z());
			for (int i=0;i<width;i++) for (int j=0;j<height;j++) {
				int u=(int)((alongZ?f.z():f.x())+.5f)+i;
				int v=(int)(top?f.z()+.5f:f.y())+j;
				assertFalse(covered[side][u+56][v+56]);
				covered[side][u+56][v+56]=true;
				// The centre just inside each pane is in the sphere. Its adjacent voxel is outside.
				double radial=u*u+(top ? v*v : square(Math.max(.5,v+.5)));
				assertTrue(radial+square(plane-.5)<=56*56);
				assertTrue(radial+square(plane+.5)>56*56);
				squares++;
			}
		}
		assertEquals(-10,floor);
		assertEquals(56,peak);
		assertEquals(33961,squares);
		assertTrue(panels<16000 && glints>100 && glints<1500);
	}

	private static double square(double v) {
		return v*v;
	}

	@Test
	void loweredScreenEffectsKeepTheShieldStill() {
		assertEquals(0,LarkspurDome.sweep(157,.25));
		assertEquals(0,LarkspurDome.sweep(0,1));
		assertEquals(44,LarkspurDome.sweep(300,1));
	}
}
