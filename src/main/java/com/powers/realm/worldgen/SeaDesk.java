package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import static com.powers.realm.worldgen.StillSea.PLANE;

/** A west-facing lesson. The board is read from the east, through the gap between seats. */
public final class SeaDesk {
	public static final BlockPos BOARD=new BlockPos(-64,PLANE+3,920);
	public static final BlockPos LEFT=new BlockPos(-60,PLANE,922);
	public static final BlockPos RIGHT=new BlockPos(-60,PLANE,918);
	public static final BlockPos BREACH=new BlockPos(-66,PLANE-1,912);

	private SeaDesk() {}

	static boolean column(RealmLandscape land,int x,int z) {
		// Reserve whole 2x2 cells so a drifting bed cannot be cut in half. The narrow
		// lane meets the existing clear patch around the return stone on the east.
		if (x< -84 || x>=0 || z<906 || z>=930) return false;
		if (x>=-50 && z<916) return false;

		int offset=Math.abs(z-BOARD.getZ());
		boolean board=x==BOARD.getX() && offset<=2;
		if (x==LEFT.getX() && (z==LEFT.getZ() || z==RIGHT.getZ())) {
			var seat=Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST);
			land.state(x,PLANE,z,seat);
			land.state(x,PLANE-1,z,seat.setValue(StairBlock.HALF,Half.TOP));
		} else if (board && offset==2) {
			// Only the four contact cells replace glass. Solid shoes keep the whole
			// surface walkable if a chair or a post is later removed.
			pair(land,x,PLANE,z,Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState());
			pair(land,x,PLANE+1,z,Blocks.BIRCH_FENCE.defaultBlockState());
		} else land.state(x,PLANE-1,z,StillMirrorBlock.surface());

		if (board) {
			var image=StillMirrorBlock.reflection(StillMirrorBlock.fragment(Blocks.OAK_PLANKS));
			for (int y=PLANE+2;y<=PLANE+5;y++) {
				land.put(x,y,z,Blocks.OAK_PLANKS);
				land.state(x,2*PLANE-1-y,z,image);
			}
		}
		return true;
	}

	private static void pair(RealmLandscape land,int x,int y,int z,BlockState state) {
		land.state(x,y,z,state);
		land.state(x,2*PLANE-1-y,z,StillMirrorBlock.reflection(state));
	}
}
