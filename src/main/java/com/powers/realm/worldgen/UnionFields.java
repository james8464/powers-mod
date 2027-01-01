package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Each farm follows its own contour. Short staggered runs leave a headland for the cart. */
final class UnionFields {
	private static final BlockState WELL=Blocks.SPRUCE_SLAB.defaultBlockState()
			.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP).setValue(BlockStateProperties.WATERLOGGED,true);
	private static final BlockState WET=Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7);
	private static final BlockState RIPE=Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,7);
	private static final BlockState GREEN=RIPE.setValue(BlockStateProperties.AGE_7,6);

	// First centre and number of capstones along each nine-block strip, out from the road.
	private static final int[][] WEST={{181,10},{180,11},{183,12},{194,9},{191,8},{202,6},{207,7},{240,4},{244,3}};
	private static final int[][] EAST={{179,10},{181,11},{188,9},{184,6},{190,4},{228,6},{221,8},{231,6},{236,4},{241,2}};

	private UnionFields() {}

	static boolean plant(KingdomCanvas c,int x,int z,int seed) {
		int u=Math.abs(x);
		if (u<12 || u>=102 || z<176 || z>277) return false;
		int strip=(u-12)/9;
		int[][] field=x<0?WEST:EAST;
		if (strip>=field.length) return false;
		int start=field[strip][0],row=Math.floorDiv(z-start+3,7);
		if (row<0 || row>=field[strip][1]) return false;
		int cx=Integer.signum(x)*(16+9*strip),cz=start+7*row;
		// Stop whole runs at the clerk's court and wagon yard. Their later
		// foundations must never cut out the spring serving a surviving row.
		if (u<=30 && (x<0 ? cz>=198 && cz<=225 : cz>=204 && cz<=237)) return false;
		int dx=Math.abs(x-cx), dz=Math.abs(z-cz);
		int grade=UnionCity.height(cx,cz,Math.hypot(cx,cz));
		c.box(x,-28,z,x,grade-4,z,Blocks.STONE);
		c.box(x,grade-3,z,x,grade-1,z,Blocks.DIRT);
		// The Middleworld has no skylight. A replaceable vanilla light above a sealed
		// spring reaches the furthest ear at level 9. No fluid touches a step edge.
		if (dx+dz==0) {
			c.state(x,grade,z,WELL);
			c.put(x,grade+1,z,Blocks.LIGHT);
		} else if (dx+dz>6 || dx==4 && (strip==2 || strip==6)
				|| dz==3 && (row==0 || row==field[strip][1]-1) && noise(x,z,6)>.08) {
			c.put(x,grade,z,seed%5==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
			if (seed%3==0) c.put(x,grade+1,z,Blocks.SHORT_DRY_GRASS);
		} else {
			c.state(x,grade,z,WET);
			c.state(x,grade+1,z,seed%9==0?GREEN:RIPE);
		}
		return true;
	}
}
