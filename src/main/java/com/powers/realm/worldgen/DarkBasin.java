package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;

/** Two facing crescents raised from the dormant plain. A traveller heading
 * north-west from the crystal landing can walk through both cuts at Y65. */
public final class DarkBasin {
	public static final BlockPos CENTRE=new BlockPos(-248,RealmLandscape.FLOOR,-248);

	private static final int RADIUS=112;
	private static final double DIAGONAL=Math.sqrt(.5);

	private DarkBasin() {}

	static boolean intersects(RealmLandscape land) {
		return land.minX<=CENTRE.getX()+RADIUS && land.minX+15>=CENTRE.getX()-RADIUS
				&& land.minZ<=CENTRE.getZ()+RADIUS && land.minZ+15>=CENTRE.getZ()-RADIUS;
	}

	// Absolute top block Y. Take the lower of the rising tiers and their
	// reverse slopes so the outside stays as climbable as the inside.
	static int surface(int worldX,int worldZ) {
		int x=worldX-CENTRE.getX(), z=worldZ-CENTRE.getZ();
		int r2=x*x+z*z;
		if (r2>=RADIUS*RADIUS || r2<=32*32) return RealmLandscape.FLOOR;
		double inner=radius(Math.max(0,Math.abs(x)-3),z)-32;
		double outer=Math.min(RADIUS-Math.sqrt(r2),115-Math.max(radius(x+1,z-6),radius(x-1,z+6)));

		// The wide southern entry gathers into a narrower cut on the far side.
		// The two high shoulders fall away into unequal viewing galleries.
		double along=(x+z)*DIAGONAL, across=(x-z)*DIAGONAL;
		double bend=along/48-along*along/4800;
		double opening=5.5+along/40+along*along/1500;
		double cheek=Math.abs(across-bend)-opening;
		double saddle=24+Math.abs(along-5)*.44+across*.04;
		double depth=Math.min(Math.min(inner,outer),Math.min(cheek,saddle));
		return RealmLandscape.FLOOR+terrace((int)depth);
	}

	private static double radius(int x,int z) {
		return Math.sqrt(x*x+z*z);
	}

	// Pauses at 3, 10, 17 and 24 leave alternating narrow and broad landings
	// without a double-height riser, even where the two slopes meet.
	private static int terrace(int h) {
		if (h<=0) return 0;
		if (h>3) h--;
		if (h>10) h=Math.max(10,h-2);
		if (h>17) h--;
		if (h>24) h=Math.max(24,h-2);
		return Math.min(h,32);
	}
}
