package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.AZALEA;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.PEONY;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POPPY;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;

/** Drip ledges and the old, half-buried approach. Placed before the stair carpenter cuts the path. */
final class IndigoMasonry {
	private IndigoMasonry() {}

	static void dress(KingdomCanvas c) {
		for (int turn=0;turn<4;turn++) {
			var face=new KingdomLot(c,0,0,turn);
			if (!face.near(-10,7,10,12)) continue;
			ledge(face,20,turn);
			ledge(face,76,turn+1);
			ledge(face,137,turn+2);
			corner(face,turn);
		}
		ivy(new KingdomLot(c,0,0,3),-4,17,13);
		ivy(new KingdomLot(c,0,0,3),2,35,17);
		ivy(new KingdomLot(c,0,0,0),4,73,20);
		ivy(new KingdomLot(c,0,0,1),-1,52,16);
		ivy(new KingdomLot(c,0,0,2),3,131,18);
	}

	private static void ledge(KingdomLot p,int y,int phase) {
		for (int u=-6;u<=6;u++) {
			boolean broken=phase%3==1 && u>-6 && u<0;
			p.put(u,y-1,9,broken ? MOSSY_COBBLESTONE : POLISHED_TUFF);
			p.put(u,y,9,broken ? TUFF : CHISELED_STONE_BRICKS);
			if (broken) continue;
			p.stair(u,y,10,u%3==0 ? MOSSY_STONE_BRICK_STAIRS : STONE_BRICK_STAIRS,Direction.NORTH);
			if ((u&1)==0) p.corbel(u,y-1,10,TUFF_BRICK_STAIRS,Direction.NORTH);
		}
		for (int s : new int[]{-1,1}) {
			p.box(6*s,y-1,9,7*s,y,9,MOSSY_STONE_BRICKS);
			p.box(8*s,y-1,8,8*s,y,8,POLISHED_TUFF);
		}
	}

	private static void corner(KingdomLot p,int turn) {
		for (int y=6;y<156;y+=8) {
			if (y%40==6 && turn==2) continue;
			p.box(8,y,8,8,y+1,8,TUFF_BRICKS);
			p.corbel(8,y-1,8,MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
			p.stair(8,y+2,8,STONE_BRICK_STAIRS,Direction.WEST);
		}
		p.box(8,1,8,9,4,9,MOSSY_COBBLESTONE);
		p.box(8,1,10,8,2,10,MOSSY_COBBLESTONE);
		p.stair(8,3,10,MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
		p.stair(9,5,8,STONE_BRICK_STAIRS,Direction.WEST);
		p.put(9,5,9,AZALEA_LEAVES);
		p.put(9,4,10,OAK_LEAVES);
		p.put(8,4,10,FLOWERING_AZALEA_LEAVES);
	}

	private static void ivy(KingdomLot p,int u,int top,int length) {
		if (!p.near(u-2,9,u+2,11)) return;
		for (int i=-2;i<=2;i++) {
			int y=top-Math.abs(i);
			p.box(u+i,y-1,10,u+i,y,10,i==1 ? AZALEA_LEAVES : OAK_LEAVES);
			p.put(u+i,y-2,9,MOSSY_COBBLESTONE);
			for (int j=2;j<length-(i*i+i+1)%7;j++) p.vine(u+i,y-j,10);
		}
	}

	static void orchard(KingdomCanvas c) {
		// A retaining wall disappears under the bank. Three broken pieces lie along its old line.
		c.box(12,1,-9,17,1,-9,MOSSY_COBBLESTONE);
		c.box(12,2,-9,14,2,-9,MOSSY_STONE_BRICKS);
		c.put(15,2,-9,STONE_BRICK_SLAB);
		c.put(12,3,-9,AZALEA_LEAVES);
		c.put(13,3,-9,OAK_LEAVES);
		c.put(13,2,-8,FLOWERING_AZALEA_LEAVES);
		c.put(12,1,-8,MOSS_BLOCK);
		c.put(13,1,-8,MOSS_BLOCK);
		c.put(14,1,-8,MOSS_CARPET);
		c.put(14,1,-6,MOSSY_COBBLESTONE_SLAB);
		c.put(15,1,-4,FERN);
		c.put(12,1,-5,POPPY);
		c.put(10,1,-4,AZALEA);
		c.put(11,1,-6,FLOWERING_AZALEA);
		c.put(11,1,-7,MOSSY_COBBLESTONE);
		c.put(11,2,-7,OAK_LEAVES);
		c.put(13,1,7,MOSSY_COBBLESTONE_SLAB);
		c.put(14,1,7,MOSSY_COBBLESTONE);
		c.put(15,1,8,FERN);
		c.put(15,1,6,POPPY);
		for (int s:new int[]{-1,1}) {
			int x=s>0 ? 14 : 16,z=s>0 ? 5 : -8;
			c.put(x,0,z,GRASS_BLOCK);
			c.put(x,1,z,PEONY);
			c.state(x,2,z,PEONY.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		}
	}
}
