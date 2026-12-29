package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

final class VineDescent {
	private VineDescent() {}

	// A wet seam on the eastern cheek. The four through strands, backing, top step
	// and landing share a chunk. A climber can enter sideways from the hoist and
	// slide down without jumping.
	static void paint(KingdomCanvas c) {
		var vine=Blocks.VINE.defaultBlockState().setValue(BlockStateProperties.EAST,true);
		c.box(9,44,2,9,103,5,Blocks.AIR);
		for (int z=-1;z<=7;z++) {
			int top=switch (z) {
				case -1,7 -> 87;
				case 0,6 -> 89;
				case 1,2 -> 91;
				default -> 90;
			};
			c.box(11,42,z,14,top-3,z,Blocks.TUFF);
			c.box(11,top-2,z,12,top,z,Blocks.TUFF);
			c.box(10,top+1,z,12,104,z,Blocks.AIR);
			for (int y=43;y<=top;y++) {
				double wet=noise(z+11,y,4)+.24*noise(z,y,2);
				Block stone=wet>.38 ? Blocks.MOSS_BLOCK : wet>-.06 ? Blocks.MOSSY_COBBLESTONE :
						wet>-.32 ? Blocks.COBBLESTONE : y<58 ? Blocks.COBBLED_DEEPSLATE : Blocks.TUFF;
				c.put(11,y,z,y==top?Blocks.MOSS_BLOCK:stone);
				if (z>=2 && z<=5) {
					if (y>=44) c.state(10,y,z,vine);
					continue;
				}
				// Taper the outer ribbons into the broken shelves beside the main drop.
				boolean fringe=switch (z) {
					case 0 -> y>=66 && y<=81;
					case 1 -> y>=52 && y<=85;
					case 6 -> y>=47 && y<=81;
					case 7 -> y>=66 && y<=77;
					default -> false;
				};
				if (fringe) c.state(10,y,z,vine);
				else c.put(10,y,z,wet<-.15 && y<83 ? Blocks.AIR : stone);
			}
		}
		// Crusts at the edge of the seep let light through a few of the roots.
		for (int y:new int[]{50,68,83}) {
			int z=y==68?1:6;
			c.put(11,y,z,Blocks.VERDANT_FROGLIGHT);
			c.put(10,y+1,z,Blocks.MOSS_BLOCK);
			c.put(9,y+1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
			c.put(10,y,z,Blocks.COBWEB);
		}
		c.box(10,85,1,10,90,1,Blocks.MOSSY_COBBLESTONE);
		c.put(10,91,1,Blocks.MOSS_BLOCK);
		c.put(10,92,1,Blocks.FERN);

		// The worn plank stub forks north before the first westbound stair.
		var rail=Blocks.SPRUCE_FENCE.defaultBlockState()
				.setValue(BlockStateProperties.NORTH,true).setValue(BlockStateProperties.SOUTH,true);
		for (int z=6;z<=11;z++) {
			c.box(8,89,z,10,103,z,Blocks.AIR);
			c.box(8,87,z,10,87,z,z==7 || z==11?Blocks.DARK_OAK_WOOD:Blocks.TUFF);
			c.box(8,88,z,10,88,z,z>=9?Blocks.SPRUCE_PLANKS:Blocks.MOSSY_COBBLESTONE);
			c.put(9,88,z,z>=8?Blocks.SPRUCE_PLANKS:Blocks.ANDESITE);
			if (z==6 || z==7 || z==11) c.put(8,89,z,z==6 ? Blocks.MOSSY_COBBLESTONE : Blocks.STRIPPED_SPRUCE_WOOD);
			else c.state(8,89,z,rail);
		}
		c.box(9,89,6,9,90,6,Blocks.MOSSY_COBBLESTONE);
		c.put(9,91,6,Blocks.LANTERN);
		c.put(10,88,6,Blocks.MOSS_BLOCK);
		c.line(8,86,7,11,83,7,Blocks.DARK_OAK_WOOD);
		c.line(8,86,11,11,83,11,Blocks.DARK_OAK_WOOD);

		// Dry footing on the north bank. Keep the west kerb above the lava recovery
		// steps and take the last two blocks left to rejoin the original causeway.
		for (int z=-6;z<=5;z++) {
			c.box(8,41,z,10,42,z,Blocks.DEEPSLATE);
			c.box(8,43,z,10,43,z,z<0?Blocks.POLISHED_TUFF:Blocks.MOSSY_COBBLESTONE);
			c.box(8,44,z,9,47,z,Blocks.AIR);
			if (z<=1) c.box(10,44,z,10,47,z,Blocks.AIR);
			c.put(9,43,z,z==-2 || z==3 ? Blocks.ANDESITE : Blocks.TUFF_BRICKS);
			c.box(7,41,z,7,43,z,Blocks.BLACKSTONE);
			if (z>=-3) c.put(7,44,z,z%3==0 ? Blocks.POLISHED_BLACKSTONE : Blocks.BLACKSTONE_SLAB);
			else c.box(7,44,z,7,47,z,Blocks.AIR);
		}
		c.put(7,45,3,Blocks.LANTERN);
		c.put(7,45,-3,Blocks.LANTERN);
	}
}
