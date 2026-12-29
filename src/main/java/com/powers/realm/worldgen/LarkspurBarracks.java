package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Two night watches on either side of the sally port. Local coordinates in the keep. */
final class LarkspurBarracks {
	private LarkspurBarracks() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(0,-40,27,-28)) return;
		c.box(12,0,-36,18,0,-29,Blocks.GRASS_BLOCK);
		for (int z=-39;z<=-28;z++) for (int x=14;x<=16;x++) {
			c.put(x,0,z,Math.floorMod(x+z*2,5)==0?Blocks.COBBLESTONE:Blocks.COARSE_DIRT);
		}
		c.put(15,0,-37,Blocks.GOLD_BLOCK);
		var p=new KingdomLot(c,15,-37,0);
		p.box(-1,1,-3,1,5,0,Blocks.AIR);
		for (int s:new int[]{-1,1}) {
			p.box(s*2,1,1,s*2,6,1,Blocks.STONE_BRICKS);
			p.put(s*2,2,1,Blocks.CHISELED_STONE_BRICKS);
			p.workstation(s*2,4,2,Blocks.WALL_TORCH);
			p.put(s*2,7,1,Blocks.STONE_BRICK_SLAB);
			p.corbel(s,5,1,Blocks.STONE_BRICK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			for (int y=1;y<=5;y++) p.across(s,y,-1,Blocks.IRON_BARS);
		}
		p.box(-1,6,1,1,6,1,Blocks.STONE_BRICKS);
		p.box(0,5,1,0,5,1,Blocks.CHISELED_STONE_BRICKS);
		for (int y=4;y<=5;y++) p.across(0,y,-1,Blocks.IRON_BARS);
		p.workstation(0,1,-1,Blocks.DARK_OAK_FENCE_GATE);
		p.put(0,7,1,Blocks.CUT_SANDSTONE);
		for (int x:new int[]{1,18}) {
			int east=x==1?12:26;
			boolean infirmary=x==18;
			c.box(x,0,-36,east,0,-29,Blocks.SPRUCE_PLANKS);
			c.box(x,1,-36,east,4,-29,Blocks.POLISHED_DIORITE);
			c.box(x+1,1,-35,east-1,3,-30,Blocks.AIR);
			c.box(x+1,4,-35,east-1,4,-30,Blocks.SPRUCE_PLANKS);
			for (int u=x;u<=east;u++) {
				c.stair(u,4,-29,Blocks.BRICK_STAIRS,Direction.NORTH);
				c.stair(u,4,-36,Blocks.BRICK_STAIRS,Direction.SOUTH);
				c.box(u,5,-35,u,5,-30,Blocks.BRICKS);
				c.box(u,6,-34,u,6,-31,Blocks.BRICKS);
				c.box(u,7,-33,u,7,-32,Blocks.BRICK_SLAB);
			}
			int door=infirmary?x:east;
			c.box(door,1,-33,door,3,-32,Blocks.AIR);
			int way=infirmary?-1:1;
			c.box(door+way,4,-35,door+way,4,-30,Blocks.BRICK_SLAB);
			for (int z:new int[]{-35,-30}) c.put(door+way,1,z,Blocks.END_ROD);
			var front=new KingdomLot(c,door,-33,infirmary?1:3);
			front.workstation(0,4,1,Blocks.WALL_BANNER.yellow());
			for (int u=x+2;u<=east-2;u+=3) {
				c.put(u,2,-29,Blocks.STAINED_GLASS.yellow());
				c.put(u,3,-28,Blocks.BRICK_SLAB);
				c.put(u,1,-28,Blocks.END_ROD);
				c.put(u,2,-36,Blocks.STAINED_GLASS.yellow());
				var bed=(infirmary?Blocks.BED.white():Blocks.BED.yellow()).defaultBlockState()
						.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
				c.state(u,1,-35,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
				c.state(u,1,-34,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
				c.put(u-1,1,-35,Blocks.SPRUCE_PLANKS);
				c.put(u-1,2,-35,Blocks.LANTERN);
				c.put(u,1,-30,Blocks.SPRUCE_SLAB);
			}
			int back=infirmary?east-1:x+1;
			c.put(back,1,-31,infirmary?Blocks.CAULDRON:Blocks.SMITHING_TABLE);
			c.put(back,1,-32,Blocks.CRAFTING_TABLE);
			c.put(back,2,-32,infirmary?Blocks.POTTED_OXEYE_DAISY:Blocks.LANTERN);
			c.box(back,1,-34,back,2,-33,infirmary?Blocks.BOOKSHELF:Blocks.BARREL);
		}
	}
}
