package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.REDSTONE_TORCH;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** A ridge windmill converted to a watch. The millwright has left the sails reefed. */
final class MillWatch {
	private MillWatch() {}

	static void build(KingdomCanvas c,int x,int y,int z) {
		for(int a=-6;a<=6;a++) for(int b=-6;b<=6;b++) {
			int r=Math.max(Math.max(Math.abs(a),Math.abs(b)),Math.abs(a)+Math.abs(b)-2);
			if(r>6) continue;
			int u=x+a,v=z+b;
			c.box(u,y-2,v,u,y,v,STONE_BRICKS);
			if(r<=4) c.box(u,y+1,v,u,y+24,v,AIR);
			if(r==5) c.box(u,y+1,v,u,y+7,v,TUFF_BRICKS);
			if(r==4) {
				c.box(u,y+8,v,u,y+16,v,STONE_BRICKS);
				c.box(u,y+17,v,u,y+23,v,STRIPPED_DARK_OAK_WOOD);
			}
			for(int h=8;h<=24;h+=8) {
				if(r<=5) c.put(u,y+h,v,r>=4?POLISHED_ANDESITE:SPRUCE_PLANKS);
				if(r==5) c.put(u,y+h-1,v,STONE_BRICKS);
			}
			if (r==6) {
				c.put(u,y+24,v,POLISHED_DIORITE);
				c.put(u,y+25,v,Math.abs(a)+Math.abs(b)==8?CHISELED_STONE_BRICKS:STONE_BRICK_WALL);
			}
			if(r<=3) c.put(u,y,v,POLISHED_ANDESITE);
		}
		for(int s:new int[]{-1,1}) {
			for(int t:new int[]{-1,1}) {
				int u=x+3*s,v=z+3*t;
				c.box(u,y,v,u,y+10,v,STONE_BRICKS);
				c.box(u,y+11,v,u,y+23,v,DARK_OAK_LOG);
				c.put(u,y+10,v,CHISELED_STONE_BRICKS);
				c.box(u,y+11,v,u,y+12,v,POLISHED_ANDESITE);
				c.put(u,y+22,v,LANTERN);
				c.box(u,y+25,v,u,y+27,v,IRON_BARS);
				c.put(u,y+28,v,REDSTONE_TORCH);
			}
			for(int h:new int[]{2,10,18}) {
				int side=h==2?5:4;
				c.box(x+s*side,y+h,z,x+s*side,y+h+3,z,STAINED_GLASS.red());
				c.stair(x+s*(side+1),y+h-1,z,STONE_BRICK_STAIRS,s==1?Direction.WEST:Direction.EAST);
				c.box(x-1,y+h,z+side*s,x+1,y+h+2,z+side*s,STAINED_GLASS.white());
			}
			c.box(x+2*s,y,z-5,x+2*s,y+5,z-5,STRIPPED_SPRUCE_LOG);
			c.put(x+2*s,y+4,z-6,LANTERN);
		}
		c.box(x-1,y+1,z-5,x+1,y+4,z-5,AIR);
		c.box(x-2,y+5,z-5,x+2,y+5,z-5,DARK_OAK_WOOD);
		for(int i=0;i<3;i++) c.box(x-3+i,y+5+i,z-8+i,x+3-i,y+5+i,z-8+i,RED_NETHER_BRICK_STAIRS);
		// One continuous ladder through the meal floor and gearing gallery.
		c.box(x-4,y+1,z+1,x-4,y+24,z+1,STRIPPED_SPRUCE_LOG);
		c.box(x-3,y+1,z+1,x-3,y+25,z+1,AIR);
		for(int h=1;h<=24;h++)
			c.state(x-3,y+h,z+1,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		c.box(x+2,y+1,z+1,x+3,y+2,z+2,HAY_BLOCK);
		c.put(x+2,y+1,z,CRAFTING_TABLE);
		c.put(x-2,y+1,z-2,COMPOSTER);
		c.put(x+1,y+9,z,SMOOTH_STONE);
		c.put(x+1,y+10,z,GRINDSTONE);
		c.box(x+1,y+11,z,x+1,y+19,z,STRIPPED_DARK_OAK_WOOD);
		c.box(x+1,y+19,z-7,x+1,y+19,z,DARK_OAK_WOOD);
		c.put(x-1,y+17,z+2,CARTOGRAPHY_TABLE);
		c.box(x-1,y+17,z-3,x,y+17,z-3,BOOKSHELF);
		c.put(x-1,y+18,z-3,POTTED_POPPY);
		c.put(x+2,y+17,z+2,CRAFTING_TABLE);
		c.put(x+2,y+18,z+2,LANTERN);
		// Meal sacks and a two-seat bench beneath the west window.
		c.box(x+2,y+9,z-2,x+2,y+10,z-1,HAY_BLOCK);
		for(int a=-2;a<=-1;a++) c.stair(x-3,y+9,z+a,SPRUCE_STAIRS,Direction.WEST);
		c.put(x,y+17,z+2,BOOKSHELF);
		c.put(x,y+18,z+2,LANTERN);
		for(int h:new int[]{1,9,17}) {
			c.put(x-2,y+h,z+2,BOOKSHELF);
			c.put(x-2,y+h+1,z+2,LANTERN);
		}
		for(int d:new int[]{-1,1}) for(int i=1;i<=9;i++) {
			c.put(x+1+i*d,y+19,z-7,STRIPPED_SPRUCE_WOOD);
			c.put(x+1,y+19+i*d,z-7,STRIPPED_SPRUCE_WOOD);
			if(i<3) continue;
			for(int j=1;j<=2;j++) {
				var sail=i==8||j==2?WOOL.red():WOOL.white();
				c.put(x+1+i*d,y+19+j*d,z-7,sail);
				c.put(x+1-j*d,y+19+i*d,z-7,sail);
			}
		}
		c.put(x+1,y+19,z-8,CHISELED_COPPER.waxed().exposed());
	}
}
