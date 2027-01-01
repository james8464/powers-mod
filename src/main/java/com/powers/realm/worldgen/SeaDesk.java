package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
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
			pair(land,x,PLANE,z,Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
			pair(land,x,PLANE+1,z,Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState());
		} else land.state(x,PLANE-1,z,StillMirrorBlock.surface());

		if (board) {
			// A single surviving oak key in a slate panel. Its position is also
			// used by the old plain boards, so both generations can offer the lesson.
			if (offset==1) {
				var brace=Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
						z<BOARD.getZ()?Direction.NORTH:Direction.SOUTH);
				land.state(x,PLANE+1,z,brace.setValue(StairBlock.HALF,Half.TOP));
				land.state(x,PLANE-2,z,brace);
			}
			if (offset==2) {
				pairBlock(land,x,z,2,Blocks.STRIPPED_DARK_OAK_WOOD);
				pairBlock(land,x,z,3,Blocks.BOOKSHELF);
				pairBlock(land,x,z,4,Blocks.BOOKSHELF);
				pairBlock(land,x,z,5,Blocks.STRIPPED_DARK_OAK_WOOD);
			} else {
				pairBlock(land,x,z,2,Blocks.STRIPPED_SPRUCE_WOOD);
				pairBlock(land,x,z,3,offset==0?Blocks.OAK_PLANKS:Blocks.DARK_PRISMARINE);
				pairBlock(land,x,z,4,Blocks.DARK_PRISMARINE);
				pairBlock(land,x,z,5,Blocks.STRIPPED_SPRUCE_WOOD);
				pairBlock(land,x,z,6,offset==0?Blocks.SEA_LANTERN:Blocks.STRIPPED_DARK_OAK_WOOD);
			}
			cap(land,x,z,offset==2?6:7,Blocks.DARK_OAK_SLAB);
		} else if (x==BOARD.getX()+1 && offset<=2) {
			// A divided chalk rail leaves a clear ray to the oak from either seat.
			if (offset>0) cap(land,x,z,2,Blocks.SPRUCE_SLAB);
			if (offset==2) {
				pairBlock(land,x,z,5,Blocks.CHISELED_STONE_BRICKS);
				cap(land,x,z,6,Blocks.DARK_OAK_SLAB);
			} else if (offset==1) {
				cap(land,x,z,6,Blocks.SPRUCE_SLAB);
			} else {
				pairBlock(land,x,z,5,Blocks.OCHRE_FROGLIGHT);
				cap(land,x,z,7,Blocks.DARK_OAK_SLAB);
			}
		}
		return true;
	}

	private static void pairBlock(RealmLandscape land,int x,int z,int height,Block block) {
		pair(land,x,PLANE+height,z,block.defaultBlockState());
	}

	private static void cap(RealmLandscape land,int x,int z,int height,Block slab) {
		var state=slab.defaultBlockState();
		land.state(x,PLANE+height,z,state);
		land.state(x,PLANE-1-height,z,state.setValue(SlabBlock.TYPE,SlabType.TOP));
	}

	private static void pair(RealmLandscape land,int x,int y,int z,BlockState state) {
		land.state(x,y,z,state);
		land.state(x,2*PLANE-1-y,z,StillMirrorBlock.reflection(state));
	}
}
