package com.powers.client.fx;

import com.powers.fx.AstralSign;

/** Hand-plotted star charts on a twenty-unit grid. Revisited stars close a figure. */
final class AstralChart {
	private static final AstralChart COMPASS = new AstralChart(0,10, 4,-5, 0,-2, -4,-5, 0,10, 0,-2, 0,-9);
	private static final AstralChart EYE = new AstralChart(-10,0, -4,4, 0,5, 4,4, 10,0, 0,-5, -10,0, 0,0, 0,5);
	private static final AstralChart STAR = new AstralChart(0,10, 6,-8, -10,3, 10,3, -6,-8, 0,10);
	private static final AstralChart COMET = new AstralChart(9,8, -3,3, -8,-2, -6,-7, -1,-8, 3,-3, 9,8, -3,-3);
	private static final AstralChart ANCHOR = new AstralChart(-7,0, -9,-2, 0,-9, 9,-2, 7,0, 9,-2, 0,-9, 0,5, -2,7, 0,9, 2,7, 0,5);
	private static final AstralChart SUN = new AstralChart(0,10, 3,3, 10,0, 3,-3, 0,-10, -3,-3, -10,0, -3,3, 0,10);
	private static final AstralChart BREACH = new AstralChart(-7,-6, -3,0, -6,1, 2,9, 0,3, 6,4, -7,-6);
	private static final AstralChart UNBIND = new AstralChart(-9,4, -5,7, 1,-2, 6,-5, 9,0, 6,5, -1,2, -5,-7, -9,-4);
	private static final AstralChart PULSE = new AstralChart(-10,0, -6,0, -4,-4, -1,9, 2,-8, 5,3, 6,0, 10,0);
	private static final AstralChart HOURGLASS = new AstralChart(-6,8, 6,8, -5,-8, 5,-8, -6,8);
	private static final AstralChart SPROUT = new AstralChart(0,-9, 0,0, -5,5, -9,5, -7,1, 0,0, 3,6, 9,9, 8,3, 0,0);
	private static final AstralChart HEARTH = new AstralChart(0,-8, -9,1, -7,6, -4,7, 0,4, 4,7, 7,6, 9,1, 0,-8);

	private static final AstralChart HERALD = new AstralChart(-9,8, -6,0, 0,-6, 6,0, 9,8, 3,5, 0,0, -3,5, -9,8);
	private static final AstralChart SEAL = new AstralChart(0,10, -8,0, 0,-10, 8,0, 0,10, 0,-10, -3,0, 3,0, 0,-10);
	private static final AstralChart BOND = new AstralChart(-10,0, -5,5, 2,0, -5,-5, -10,0, 10,0, 5,5, -2,0, 5,-5, 10,0);
	private static final AstralChart DAWN = new AstralChart(-10,-3, -5,-2, -3,3, 0,5, 3,3, 5,-2, 10,-3, -10,-3);
	private static final AstralChart GATE = new AstralChart(-8,-9, -5,-9, -5,4, 0,10, 5,4, 5,-9, 8,-9);
	private static final AstralChart DOME = new AstralChart(0,10, -8,5, -6,-3, 0,-10, 6,-3, 8,5, 0,10, 0,-10);
	private static final AstralChart PHOENIX = new AstralChart(0,-9, -4,2, -10,9, -7,1, 0,-4, 7,1, 10,9, 4,2, 0,-9);
	private static final AstralChart ORBIT = new AstralChart(10,0, 3,6, -5,4, -7,-3, 0,-7, 6,-2, 2,3, -2,1, 0,0);
	private static final AstralChart HOST = new AstralChart(-9,6, -4,0, 0,10, 4,0, 9,6, 6,-5, -6,-5, -9,6);

	private final int[] xy;

	private AstralChart(int... xy) {
		this.xy = xy;
	}

	int stars() { return xy.length / 2; }
	double x(int i) { return xy[i * 2] * 0.1; }
	double y(int i) { return xy[i * 2 + 1] * 0.1; }

	static AstralChart of(AstralSign sign) {
		return switch (sign) {
			case COMPASS -> COMPASS;
			case EYE -> EYE;
			case STAR -> STAR;
			case COMET -> COMET;
			case ANCHOR -> ANCHOR;
			case SUN -> SUN;
			case BREACH -> BREACH;
			case UNBIND -> UNBIND;
			case PULSE -> PULSE;
			case HOURGLASS -> HOURGLASS;
			case SPROUT -> SPROUT;
			case HEARTH -> HEARTH;
			case HERALD -> HERALD;
			case SEAL -> SEAL;
			case BOND -> BOND;
			case DAWN -> DAWN;
			case GATE -> GATE;
			case DOME -> DOME;
			case PHOENIX -> PHOENIX;
			case HOST -> HOST;
			case ORBIT -> ORBIT;
		};
	}
}
