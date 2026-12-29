package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

/** The south-facing salute deck. Coordinates are local to the keep. */
final class LarkspurCannon {
	private LarkspurCannon() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(21,13,33,26)) return;
		var deck=new KingdomLot(c,0,0,0);
		// The wall walk needs three clear lanes beside the ladder at x34 for a solo gunner.
		c.box(21,18,16,33,21,18,Blocks.AIR);
		c.box(21,17,16,33,17,18,Blocks.POLISHED_ANDESITE);
		c.box(21,17,17,33,17,17,Blocks.STONE_BRICKS);
		c.box(22,18,19,32,21,22,Blocks.AIR);
		c.box(22,17,19,32,17,25,Blocks.STRIPPED_DARK_OAK_WOOD);
		for (int x=21;x<=28;x++) {
			deck.corbel(x,16,15,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
			c.put(x,17,15,Blocks.STONE_BRICKS);
			if (x==21 || x==27) {
				c.put(x,18,15,Blocks.CHISELED_STONE_BRICKS);
				c.put(x,19,15,Blocks.LANTERN);
			} else deck.across(x,18,15,Blocks.DARK_OAK_FENCE);
		}
		c.box(22,16,24,32,16,24,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.box(22,17,25,32,17,25,Blocks.POLISHED_ANDESITE);
		for (int x:new int[]{22,26,28,32}) {
			// The eastern pair spring from the bastion one block further forward.
			int start=x>=29?23:22;
			for (int z=start;z<=25;z++) {
				int y=14+z-start;
				deck.corbel(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				if (y<17) c.box(x,y+1,z,x,17,z,Blocks.STONE_BRICKS);
			}
			c.put(x,17,25,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,18,25,Blocks.POLISHED_ANDESITE);
			deck.corbel(x,17,26,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			c.stair(x,18,19,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		}
		c.stair(27,18,19,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
		c.put(27,18,20,Blocks.GOLD_BLOCK);
		c.state(27,19,20,Blocks.BELL.defaultBlockState()
				.setValue(BlockStateProperties.BELL_ATTACHMENT,BellAttachType.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		c.box(27,18,21,27,18,25,Blocks.SPRUCE_PLANKS);
		c.put(27,19,25,Blocks.CHISELED_STONE_BRICKS);
		c.put(27,20,25,Blocks.LANTERN);
		gun(c,24);
		gun(c,30);
	}

	private static void gun(KingdomCanvas c,int x) {
		// Sight from the matching inlay on the walk. The button powers the solid breech.
		c.put(x,17,18,Blocks.CHISELED_STONE_BRICKS);
		c.put(x,17,19,Blocks.CUT_COPPER.waxed().exposed());
		c.box(x-2,18,20,x+2,18,24,Blocks.OBSIDIAN);
		c.box(x-1,18,25,x+1,18,25,Blocks.POLISHED_BLACKSTONE);
		c.put(x,19,21,Blocks.OBSIDIAN);
		c.state(x,19,20,Blocks.STONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		c.box(x,19,22,x,19,24,Blocks.WATER);
		c.state(x,19,25,Blocks.DISPENSER.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.SOUTH));
		c.put(x,20,25,Blocks.POLISHED_BLACKSTONE_SLAB);
		// Both runs end in signal lamps, one full block clear of the nozzle.
		// Nothing in the wire path powers the dispenser or the block above it.
		var wire=Blocks.REDSTONE_WIRE.defaultBlockState();
		var line=wire.setValue(BlockStateProperties.NORTH_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE);
		var cross=wire.setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE);
		for (int s:new int[]{-1,1}) {
			int rail=x+s,side=x+2*s;
			c.box(rail,19,22,rail,19,25,Blocks.OBSIDIAN);
			c.put(rail,20,22,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			c.put(rail,20,25,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			c.put(rail,18,20,Blocks.CUT_COPPER.waxed().exposed());
			c.state(rail,19,21,cross);
			c.state(side,19,21,wire.setValue(BlockStateProperties.SOUTH_REDSTONE,RedstoneSide.SIDE)
					.setValue(s>0 ? BlockStateProperties.WEST_REDSTONE : BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE));
			for (int z=22;z<=24;z++) c.state(side,19,z,line);
			c.put(side,19,25,Blocks.REDSTONE_LAMP);
		}
	}
}
