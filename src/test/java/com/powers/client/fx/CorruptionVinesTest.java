package com.powers.client.fx;

import com.powers.fx.BeamFxStyle;
import com.powers.fx.CastPalette;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CorruptionVinesTest {
	@Test
	void fixedBudgetBranchesGrowContinuouslyAndFinishBeforeFade() {
		assertEquals(99, CorruptionVines.ROOTS.size());
		for (var shoot : CorruptionVines.ROOTS) {
			assertEquals(0, shoot.extension(shoot.start()));
			assertEquals(0.5, shoot.extension(shoot.start() + 0.5));
			assertEquals(1, shoot.extension(9));
			assertTrue(Math.hypot(shoot.x() + shoot.dx(), shoot.z() + shoot.dz()) <= 1.13);
			assertEquals(0, shoot.dx() * shoot.nx() + shoot.dz() * shoot.nz(), 1e-10);
			assertTrue(shoot.thickness() > 0 && shoot.thickness() <= 0.033);
		}
	}

	@Test
	void onlyCoreOwnsTheCorruptedRayAndAllWardFacetsHaveVeins() {
		assertEquals(BeamPath.Kind.CORRUPTED, BeamPath.kind(BeamFxStyle.COLORED, CastPalette.DARK));
		assertNull(BeamPath.kind(BeamFxStyle.RIBBON, CastPalette.DARK));
		for (var cell : WardLattice.CELLS) assertEquals(cell.corners().size(), cell.spokes().size());
	}
}
