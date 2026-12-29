package com.powers.client.fx;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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
	void theBrokenArcGrowsOverTheMoatAndRejoinsTheSamePanes() {
		record Pane(float x,float y,float z,float x1,float y1,float z1) {}
		assertEquals(0,LarkspurDome.Mesh.forCells(0).length);
		assertSame(LarkspurDome.Mesh.SECTIONS,LarkspurDome.Mesh.forCells(3));
		var previous=new HashSet<Pane>();
		for (int cells=1;cells<=3;cells++) {
			var stage=LarkspurDome.Mesh.forCells(cells);
			assertSame(stage,LarkspurDome.Mesh.forCells(cells));
			var panes=new HashSet<Pane>();
			boolean left=false,right=false,crest=false;
			for (var section:stage) for (var f:section.faces()) {
				panes.add(new Pane(f.x(),f.y(),f.z(),f.endX(),f.endY(),f.endZ()));
				if (cells==3) continue;
				assertTrue(f.z()>=30 && f.y()>=4 && f.low()>0 && f.high()+42<180);
				left|=f.x()<-16;
				right|=f.endX()>12;
				crest|=f.x()<2 && f.endX()>-2 && f.y()>=22;
			}
			if (cells<3) {
				assertTrue(left && right && crest);
				assertTrue(stage.length<LarkspurDome.Mesh.SECTIONS.length/2);
			}
			assertTrue(panes.size()>previous.size() && panes.containsAll(previous));
			previous=panes;
		}
	}

	@Test
	void theRefugeBellStaysVisibleAtTheShellWithoutDimmingTheDistantKeep() {
		var centre=new Vec3(946.5,96,-3512.5);
		assertTrue(LarkspurDome.nearFade(new Vec3(934.5,93,-3567.5))<.2);
		assertTrue(LarkspurDome.nearFade(centre.add(0,56,0))<.2);
		assertEquals(.5,LarkspurDome.nearFade(centre.add(51.5,-10,0)),.001);
		assertEquals(.5,LarkspurDome.nearFade(centre.add(60.5,0,0)),.001);
		assertEquals(1,LarkspurDome.nearFade(centre));
		assertEquals(1,LarkspurDome.nearFade(centre.add(0,0,66)));
		assertEquals(1,LarkspurDome.nearFade(centre.add(0,-20,56)));
	}

	@Test
	void loweredScreenEffectsKeepTheShieldStill() {
		assertEquals(0,LarkspurDome.sweep(157,.25));
		assertEquals(0,LarkspurDome.sweep(0,1));
		assertEquals(44,LarkspurDome.sweep(300,1));
	}
}
