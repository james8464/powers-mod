package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

/** A field experiment behind the reading hall. The relays run entirely on vanilla updates. */
final class SignalMeadow {
	private SignalMeadow() {}

	static void build(KingdomLot p) {
		// The old bank bends around the west end. The south side stays level with the hall.
		p.box(-14,1,-3,-4,1,-3,Blocks.GRASS_BLOCK);
		p.box(0,1,-3,7,1,-3,Blocks.GRASS_BLOCK);
		p.box(-9,1,-2,-8,1,-2,Blocks.GRASS_BLOCK);
		p.put(1,1,-2,Blocks.MOSS_BLOCK);
		p.put(2,1,-2,Blocks.GRASS_BLOCK);
		p.box(-14,1,-2,-10,1,-2,Blocks.GRASS_BLOCK);
		p.box(-14,1,-1,-12,1,1,Blocks.GRASS_BLOCK);
		p.box(3,1,-2,6,1,-2,Blocks.GRASS_BLOCK);
		p.put(5,1,-1,Blocks.GRASS_BLOCK);
		for (int x:new int[]{-13,-9,-8,3,5}) p.put(x,2,-3,Blocks.POPPY);
		for (int x:new int[]{-12,-10,-7,-4,0,1,6}) p.put(x,2,-3,Blocks.SHORT_GRASS);
		p.box(-11,1,-2,-11,1,0,Blocks.GRASS_BLOCK);
		p.put(-11,2,-1,Blocks.FERN);
		p.put(-2,1,-3,Blocks.POPPY);
		p.put(-3,1,-3,Blocks.SHORT_GRASS);
		p.put(-4,1,-2,Blocks.FERN);
		oak(p);
		p.put(-10,1,0,Blocks.POPPY);
		p.put(-9,1,1,Blocks.POPPY);
		p.put(-8,1,2,Blocks.SHORT_GRASS);
		p.put(-3,1,2,Blocks.POPPY);
		p.put(2,1,1,Blocks.POPPY);
		for (int x:new int[]{1,2,4,5,6,8,9}) {
			int z=x<5?0:x<8?1:2;
			p.put(x,0,z,Blocks.COARSE_DIRT);
			p.put(x,1,z,Blocks.AIR);
		}

		// All three stages share a chunk. Each lamp conducts into a note block
		// and the next repeater. The lever and straight lead face the approach.
		p.put(0,0,0,Blocks.STRIPPED_OAK_WOOD);
		p.state(0,1,0,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
		p.state(-1,1,0,Blocks.REDSTONE_WIRE.defaultBlockState()
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE));
		for (int step=0;step<3;step++) {
			int x=-3-2*step;
			p.put(x+1,0,0,Blocks.SMOOTH_STONE);
			p.state(x+1,1,0,Blocks.REPEATER.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST)
					.setValue(BlockStateProperties.DELAY,step==0?1:4));
			p.put(x,1,0,Blocks.REDSTONE_LAMP);
			p.put(x,0,-1,Blocks.OAK_PLANKS);
			p.state(x,1,-1,Blocks.NOTE_BLOCK.defaultBlockState()
					.setValue(BlockStateProperties.NOTEBLOCK_INSTRUMENT,NoteBlockInstrument.BASS)
					.setValue(BlockStateProperties.NOTE,8+step*5));
			p.put(x,2,-1,Blocks.AIR);
		}
	}

	// A split trunk grows out of the high bank, away from the open note blocks.
	private static void oak(KingdomLot p) {
		EmberWood.crown(p.c,-13,9,-3,3,Blocks.OAK_LEAVES);
		EmberWood.crown(p.c,-10,7,-2,2,Blocks.OAK_LEAVES);
		EmberWood.crown(p.c,-15,6,-4,2,Blocks.OAK_LEAVES);
		p.box(-13,2,-2,-13,6,-2,Blocks.OAK_LOG);
		p.box(-13,5,-3,-13,9,-3,Blocks.OAK_LOG);
		p.box(-13,5,-2,-10,5,-2,Blocks.OAK_WOOD);
		p.box(-10,6,-2,-10,7,-2,Blocks.OAK_LOG);
		p.box(-15,5,-3,-14,5,-3,Blocks.OAK_WOOD);
		p.put(-15,6,-3,Blocks.OAK_LOG);
		p.put(-12,2,-2,Blocks.OAK_WOOD);
		p.put(-13,2,-1,Blocks.OAK_WOOD);
		p.put(-12,2,-1,Blocks.FERN);
	}
}
