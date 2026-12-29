package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Three live induction bays beside a narrow iron walk. The loading arch opens east. */
final class LarkspurCells {
	private LarkspurCells() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-25,-38,-9,-29)) return;
		c.box(-25,0,-38,-9,1,-29,Blocks.STONE_BRICKS);
		c.box(-25,2,-38,-9,5,-29,Blocks.DEEPSLATE_BRICKS);
		c.box(-24,1,-37,-10,5,-30,Blocks.AIR);
		c.box(-24,0,-35,-9,0,-33,Blocks.IRON_BLOCK);
		c.box(-9,1,-35,-9,4,-33,Blocks.AIR);
		c.box(-25,6,-38,-9,6,-29,Blocks.SMOOTH_STONE);
		roof(c);
		for (int x=-23;x<=-11;x+=4) {
			c.box(x,1,-31,x,4,-31,Blocks.POLISHED_BASALT);
			c.box(x,1,-36,x,4,-36,Blocks.POLISHED_BASALT);
			c.box(x,5,-36,x,5,-31,Blocks.STONE_BRICKS);
			for (int z:new int[]{-36,-31}) {
				c.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
				c.put(x,4,z,Blocks.POLISHED_ANDESITE);
			}
			brace(c,x,-35,Direction.NORTH);
			brace(c,x,-32,Direction.SOUTH);
			for (int z:new int[]{-38,-29}) {
				c.box(x,1,z,x,5,z,Blocks.STONE_BRICKS);
				c.put(x,2,z,Blocks.CHISELED_STONE_BRICKS);
			}
		}
		for (int x=-21;x<=-13;x+=4) cell(c,x);
		// A pair of fluted piers and an iron lintel leave the three-wide passage clear.
		for (int z:new int[]{-36,-32}) {
			c.box(-9,1,z,-9,5,z,Blocks.STONE_BRICKS);
			c.put(-9,2,z,Blocks.CHISELED_STONE_BRICKS);
			c.put(-10,1,z,Blocks.GOLD_BLOCK);
			c.put(-10,2,z,z==-36?Blocks.BELL:Blocks.LANTERN);
		}
		c.box(-9,5,-35,-9,5,-33,Blocks.IRON_BLOCK);
		c.put(-9,5,-34,Blocks.CHISELED_POLISHED_BLACKSTONE);
		// Inset gold ring around the receiving stone at the end of the walk.
		c.box(-24,1,-36,-24,4,-32,Blocks.POLISHED_BLACKSTONE);
		c.box(-24,2,-35,-24,2,-33,Blocks.GOLD_BLOCK);
		c.box(-24,1,-34,-24,3,-34,Blocks.GOLD_BLOCK);
		c.put(-24,2,-34,Blocks.LODESTONE);
		for (int z:new int[]{-36,-32}) rod(c,-23,3,z,Direction.EAST);
		c.put(-24,4,-34,Blocks.OCHRE_FROGLIGHT);
	}

	private static void cell(KingdomCanvas c,int x) {
		c.box(x-1,1,-31,x+1,4,-30,Blocks.GOLD_BLOCK);
		c.box(x-1,5,-31,x+1,5,-30,Blocks.SMOOTH_STONE);
		c.box(x-1,0,-32,x+1,0,-32,Blocks.POLISHED_BLACKSTONE);
		c.put(x,-1,-34,Blocks.POLISHED_BLACKSTONE);
		c.put(x,0,-34,Blocks.TINTED_GLASS);
		for (int i=-1;i<=1;i++) {
			c.stair(x+i,1,-32,Blocks.COBBLESTONE_STAIRS,Direction.SOUTH);
			if (i==0) continue;
			c.state(x+i,2,-32,Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH)
					.setValue(BlockStateProperties.OPEN,true));
			rod(c,x+i,3,-32,Direction.NORTH);
		}
		// Strong power from the attached lever lights the indicator through the gold core.
		c.put(x,3,-31,Blocks.REDSTONE_LAMP);
		c.state(x,2,-32,Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		rod(c,x,5,-34,Direction.DOWN);
		// Cool air enters from a barred north slit. Exposed copper feeds run beneath it.
		c.box(x-1,1,-37,x+1,1,-37,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(x-1,2,-37,x+1,2,-37,Blocks.CUT_COPPER.waxed().exposed());
		c.box(x-1,3,-38,x+1,4,-38,Blocks.STAINED_GLASS.yellow());
		for (int i=-1;i<=1;i++) for (int y=3;y<=4;y++)
			c.state(x+i,y,-37,Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.EAST,true)
					.setValue(BlockStateProperties.WEST,true));
		c.box(x-1,5,-37,x+1,5,-37,Blocks.SMOOTH_STONE);
		c.put(x,3,-29,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void rod(KingdomCanvas c,int x,int y,int z,Direction facing) {
		c.state(x,y,z,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,facing));
	}

	private static void brace(KingdomCanvas c,int x,int z,Direction facing) {
		c.state(x,4,z,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HALF,Half.TOP)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,facing));
	}

	private static void roof(KingdomCanvas c) {
		// Low hipped slate under a copper ridge. Three capped vents line up with the batteries.
		for (int i=0;i<3;i++) {
			int y=7+i,a=-25+i,b=-9-i,n=-38+i,s=-29-i;
			c.box(a+1,y,n+1,b-1,y,s-1,Blocks.DEEPSLATE_TILES);
			for (int x=a;x<=b;x++) {
				c.stair(x,y,n,Blocks.DEEPSLATE_TILE_STAIRS,Direction.SOUTH);
				c.stair(x,y,s,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
			}
			for (int z=n+1;z<s;z++) {
				c.stair(a,y,z,Blocks.DEEPSLATE_TILE_STAIRS,Direction.EAST);
				c.stair(b,y,z,Blocks.DEEPSLATE_TILE_STAIRS,Direction.WEST);
			}
		}
		c.box(-22,10,-34,-12,10,-33,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		for (int x=-21;x<=-13;x+=4) {
			c.box(x,8,-30,x,8,-30,Blocks.STONE_BRICKS);
			c.put(x,9,-30,Blocks.IRON_BARS);
			c.put(x,10,-30,Blocks.SMOOTH_STONE_SLAB);
		}
	}
}
