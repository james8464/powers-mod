package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

/** The old transfer bench in the verge west of the Red ferry road. */
public final class LightBench {
	private static final int X=-8, Z=-31;
	public static final BlockPos PAD=new BlockPos(ColourKingdom.HUB_X+X,RealmLandscape.FLOOR,ColourKingdom.HUB_Z+Z);
	public static final BlockPos ORANGE=PAD.west(3).above(2), BLUE=PAD.east(3).above(2);
	public static final BlockPos SIGNAL=PAD.north(2), LEVER=SIGNAL.above();

	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	// The clipped southwest corner preserves the diagonal footpath to the village.
	// Two surviving lengths of the Red arc run right up to the edge of the gold.
	private static final String[] COURSES={
			"TTBCBTT",
			"IAALAAI",
			"BCGGGCB",
			"ICGGGRI",
			" RGGGCT",
			" TABATT"
	};

	private LightBench() {}

	static void paint(KingdomCanvas hub) {
		if (!hub.near(X-6,Z-3,X+3,Z+2)) return;
		// Trim the raised moss verge where the two paths meet. Keep the bench
		// reachable from the village in both directions without a jump.
		for (int z=Z-3;z<=Z+2;z++) {
			int x=(int)Math.round(z*.41421356);
			hub.box(x,1,z,x,2,z,Blocks.AIR);
			hub.put(x,0,z,z==Z ? BRASS : Blocks.MOSSY_STONE_BRICKS);
		}
		var c=new KingdomCanvas(hub.index,hub.minX-X,hub.minZ-Z,(x,y,z,s)->hub.state(x+X,y,z+Z,s));
		for (int z=-3; z<=2; z++) for (int x=-3; x<=3; x++) {
			char key=COURSES[z+3].charAt(x+3);
			if (key==' ') continue;
			Block tile=switch (key) {
				case 'T' -> Blocks.POLISHED_TUFF;
				case 'A' -> Blocks.POLISHED_ANDESITE;
				case 'B' -> STUD;
				case 'C' -> BRASS;
				case 'I' -> Blocks.IRON_BLOCK;
				case 'R' -> Blocks.CONCRETE.red();
				case 'L' -> Blocks.REDSTONE_LAMP;
				case 'G' -> Blocks.GOLD_BLOCK;
				default -> throw new IllegalArgumentException("Unknown bench tile "+key);
			};
			c.put(x,0,z,tile);
			c.put(x,1,z,Blocks.AIR);
		}
		// A low stone backstop protects the two runs of exposed dust.
		c.box(-2,1,-3,2,1,-3,Blocks.POLISHED_TUFF_SLAB);
		c.put(0,1,-3,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		c.state(0,1,-2,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		station(c,-1,Blocks.STAINED_GLASS.orange());
		station(c,1,Blocks.STAINED_GLASS.lightBlue());
	}

	private static void station(KingdomCanvas c,int side,Block lens) {
		int x=3*side;
		// A repeater reads the side it faces. Both lines end at a lamp,
		// with a non-conducting grille between it and the piston seat.
		c.state(side,1,-2,Blocks.REDSTONE_WIRE.defaultBlockState()
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE));
		c.state(2*side,1,-2,Blocks.REPEATER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,side<0 ? Direction.EAST : Direction.WEST));
		c.put(x,1,-2,Blocks.REDSTONE_LAMP);
		c.put(x,1,-1,Blocks.COPPER_GRATE.waxed().exposed());
		c.put(x,2,-2,STUD);
		c.put(x,2,-1,Blocks.IRON_BLOCK);
		var trim=Blocks.CUT_COPPER_STAIRS.waxed().exposed();
		c.stair(x,3,-2,trim,Direction.SOUTH);
		c.stair(x,3,-1,trim,Direction.NORTH);
		c.state(x,1,0,Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.UP));
		c.put(x,2,0,lens);
	}
}
