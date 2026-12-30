package com.powers.realm.worldgen;

import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.IRON_DOOR;
import static net.minecraft.world.level.block.Blocks.LEVER;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Public iron doors stay shut. The prisoner that slips through them belongs to one visitor. */
final class BeaconCells {
	private BeaconCells() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		var face=p.at(-41,0,3);
		c.box(-50,1,-33,-41,8,-33,DEEPSLATE_BRICKS);
		c.box(-50,1,28,-41,8,28,DEEPSLATE_BRICKS);
		c.box(-50,8,-33,-41,8,28,DEEPSLATE_TILES);
		c.box(-40,8,-33,-32,8,28,POLISHED_ANDESITE);
		c.box(-39,7,-33,-33,7,28,IRON_BLOCK);
		for (int z=-27;z<=23;z+=10) {
			cell(c,face,z);
			for (int s=-4;s<=4;s++) {
				int a=Math.abs(s);
				c.put(-36,7,z+s,a<=1?SEA_LANTERN:SMOOTH_STONE);
				if (a==2 || a==4) c.box(-40,6,z+s,-32,6,z+s,POLISHED_DEEPSLATE);
				c.stair(-40,1,z+s,POLISHED_DEEPSLATE_STAIRS,WEST);
				c.stair(-32,1,z+s,POLISHED_DEEPSLATE_STAIRS,EAST);
				if (a<2) c.put(-35,0,z+s,IRON_BLOCK);
			}
			c.box(-40,1,z-2,-40,1,z+1,AIR);
			c.box(-31,1,z-5,-31,8,z+4,TUFF_BRICKS);
			c.box(-32,2,z-5,-32,5,z-5,CHISELED_TUFF_BRICKS);
			if (z==-17 || z==13) {
				c.box(-32,1,z-5,-29,5,z,AIR);
				c.box(-32,6,z-5,-29,6,z,IRON_BLOCK);
				for (int x=-32;x<=-29;x++) c.put(x,6,z-3,SEA_LANTERN);
			} else {
				for (int i=-2;i<=1;i++) for (int y=2;y<=4;y++) face.across(-z-i,y,10,IRON_BARS);
			}
			c.put(-32,3,z+1,OCHRE_FROGLIGHT);
			c.box(-40,1,z+4,-39,5,z+4,POLISHED_TUFF);
			c.put(-39,4,z+4,CHISELED_TUFF_BRICKS);
			c.put(-39,0,z-1,SEA_LANTERN);
		}
		c.box(-38,1,-5,-38,1,-3,POLISHED_DEEPSLATE);
		c.put(-38,1,-4,DARK_OAK_PLANKS);
		c.box(-32,1,-21,-29,5,-19,AIR);
		c.box(-41,1,-32,-41,7,-32,TUFF_BRICKS);
		c.box(-41,1,27,-41,7,27,TUFF_BRICKS);
	}

	private static void cell(KingdomCanvas c,KingdomLot face,int z) {
		c.box(-50,1,z-5,-41,7,z-5,DEEPSLATE_BRICKS);
		c.box(-41,1,z-4,-41,7,z+4,POLISHED_DEEPSLATE);
		for (int i=-4;i<=4;i++) {
			c.put(-42,0,z+i,DEEPSLATE_TILES);
			if (i<=-3 || i>=2) for (int y=2;y<=4;y++) face.across(-z-i,y,0,IRON_BARS);
			c.put(-41,5,z+i,CHISELED_TUFF_BRICKS);
			c.put(-40,6,z+i,POLISHED_TUFF);
		}
		c.box(-47,1,z+3,-44,1,z+3,SPRUCE_SLAB);
		c.put(-47,1,z+3,WOOL.lightGray());
		c.put(-49,1,z-3,CAULDRON);
		c.put(-44,1,z-3,BARREL);
		c.put(-45,7,z-2,IRON_CHAIN);
		face.hanging(-z+2,6,-4);
		c.box(-41,1,z-1,-41,4,z-1,IRON_BLOCK);
		var door=IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,EAST);
		c.state(-41,1,z-1,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		c.state(-41,2,z-1,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		c.put(-41,3,z-1,z==-7?STAINED_GLASS.orange():STAINED_GLASS.gray());
		c.put(-41,2,z,z==-7?CUT_COPPER.waxed().exposed():IRON_BLOCK);
		c.state(-40,2,z,LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,EAST));
	}
}
