package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The dry yard between Red and Orange. The lane bends east towards the stalls. */
public final class FerryStand {
	private static final int X=11,Z=-26;
	private static final Block[] WOOL={Blocks.WOOL.red(),Blocks.WOOL.orange(),Blocks.WOOL.yellow(),
			Blocks.WOOL.lime(),Blocks.WOOL.lightBlue(),Blocks.WOOL.blue(),Blocks.WOOL.purple()};
	private static final BlockPos[] POSTS={at(-5,1),at(-4,-1),at(-2,-2),at(0,-2),at(2,-2),at(4,-1),at(5,1)};
	private static final String[] YARD={
			"  fffffvfff  ",
			" ff.m...c.ff ",
			"ff.........ff",
			"fm.*..c..*.mf",
			"f..m...c....f",
			"    ^^^^^    ",
			"    -----    "
	};

	private FerryStand() {}

	private static BlockPos at(int x,int z) {
		return new BlockPos(ColourKingdom.HUB_X+X+x,67,ColourKingdom.HUB_Z+Z+z);
	}

	public static BlockPos socket(ColourKingdom k) { return POSTS[k.ordinal()]; }
	public static Block wool(ColourKingdom k) { return WOOL[k.ordinal()]; }
	public static Direction face(ColourKingdom k) {
		return switch (k) {
			case RED -> Direction.EAST;
			case VIOLET -> Direction.WEST;
			default -> Direction.SOUTH;
		};
	}

	public static boolean intact(Level level,ColourKingdom k) {
		var pos=socket(k);
		if (!level.hasChunk(pos.getX()>>4,pos.getZ()>>4) || !level.getBlockState(pos).is(wool(k))
				|| !level.getBlockState(pos.below()).is(Blocks.COBBLESTONE_WALL)) return false;
		var cap=level.getBlockState(pos.above());
		return cap.is(Blocks.SMOOTH_STONE_SLAB) && cap.getValue(BlockStateProperties.SLAB_TYPE)==SlabType.BOTTOM;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(X-6,Z-3,X+6,Z+3)) return;
		for (int j=0;j<YARD.length;j++) for (int i=0;i<YARD[j].length();i++) {
			char tile=YARD[j].charAt(i);
			if (tile==' ') continue;
			int x=X+i-6,z=Z+j-3;
			c.put(x,0,z,tile=='*'?Blocks.OCHRE_FROGLIGHT:Blocks.POLISHED_TUFF);
			c.box(x,2,z,x,3,z,Blocks.AIR);
			if (tile=='-') c.put(x,1,z,Blocks.AIR);
			else if (tile=='f') {
				c.put(x,1,z,Blocks.STRIPPED_OAK_LOG);
				c.state(x,2,z,Blocks.OAK_FENCE.defaultBlockState()
						.setValue(BlockStateProperties.NORTH,rail(i,j-1))
						.setValue(BlockStateProperties.SOUTH,rail(i,j+1))
						.setValue(BlockStateProperties.WEST,rail(i-1,j))
						.setValue(BlockStateProperties.EAST,rail(i+1,j)));
			} else if (tile=='^' || tile=='v') {
				c.stair(x,1,z,Blocks.STONE_BRICK_STAIRS,tile=='^'?Direction.NORTH:Direction.SOUTH);
			} else if (tile=='*') c.put(x,1,z,Blocks.COPPER_GRATE.waxed().exposed());
			else c.put(x,1,z,switch(tile) {
				case 'm' -> Blocks.MOSSY_STONE_BRICKS;
				case 'c' -> Blocks.COBBLESTONE;
				default -> j==4 || i==7 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS;
			});
		}
		for (var k:ColourKingdom.ALL) {
			int x=socket(k).getX()-ColourKingdom.HUB_X,z=socket(k).getZ()-ColourKingdom.HUB_Z;
			c.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,2,z,Blocks.COBBLESTONE_WALL);
			c.put(x,3,z,wool(k));
			c.put(x,4,z,Blocks.SMOOTH_STONE_SLAB);
		}
	}

	private static boolean rail(int i,int j) {
		return j>=0 && j<YARD.length && i>=0 && i<YARD[j].length() && YARD[j].charAt(i)=='f';
	}
}
