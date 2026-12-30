package com.powers.realm.worldgen;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.POTTED_FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_OAK_SAPLING;
import static net.minecraft.world.level.block.Blocks.SPORE_BLOSSOM;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;

/** A potting shed and its suspended drying rack share the piers below the royal walk. */
final class RiverArcade {
	private RiverArcade() {}

	static void paint(KingdomCanvas c) {
		for (int x:new int[]{303,310}) {
			for (int z:new int[]{269,279,283}) footing(c,x,z);
			for (int a=0;a<4;a++) {
				int h=27+a;
				c.box(x,h,270+a,x,h+1,270+a,DARK_OAK_WOOD);
				c.box(x,h,278-a,x,h+1,278-a,DARK_OAK_WOOD);
				c.box(x,h+2,270+a,x,32,270+a,a==0?STRIPPED_DARK_OAK_WOOD:SPRUCE_PLANKS);
				c.box(x,h+2,278-a,x,32,278-a,a==0?STRIPPED_DARK_OAK_WOOD:SPRUCE_PLANKS);
			}
			c.box(x,31,274,x,32,274,DARK_OAK_WOOD);
			c.box(x,33,269,x,33,279,STRIPPED_SPRUCE_WOOD);
			c.box(x,29,274,x,30,274,IRON_CHAIN);
			light(c,x,28,274);
		}
		// The earth in the upper bed sits in a tray. Carry the rim around its two exposed ends.
		for (int x:new int[]{302,311}) {
			c.box(x,36,267,x,40,270,DARK_OAK_WOOD);
			c.box(x,38,268,x,39,269,STRIPPED_SPRUCE_WOOD);
			c.box(x,40,268,x,40,269,AZALEA_LEAVES);
		}
		for (int x=303;x<=310;x++) {
			c.box(x,37,270,x,39,270,SPRUCE_PLANKS);
			c.put(x,40,270,STRIPPED_SPRUCE_WOOD);
			if (x%3==1) c.box(x,37,270,x,40,270,DARK_OAK_WOOD);
		}
		for (int x=301;x<=312;x++) {
			int rise=Math.min(2,Math.min(x-301,312-x));
			for (int z=278;z<=285;z++) {
				int y=25+rise;
				if (rise==2) c.put(x,y,z,z==278||z==285?DARK_OAK_WOOD:SPRUCE_PLANKS);
				else c.stair(x,y,z,SPRUCE_STAIRS,x<306?EAST:WEST);
			}
		}
		for (int z:new int[]{279,283}) {
			c.box(302,24,z,311,24,z,DARK_OAK_WOOD);
			c.box(303,25,z,310,26,z,STRIPPED_SPRUCE_WOOD);
			c.box(305,25,z,308,25,z,SPRUCE_PLANKS);
			c.put(304,23,z,SPRUCE_SLAB);
			c.put(309,23,z,SPRUCE_SLAB);
		}
		for (int x:new int[]{302,303,310,311}) {
			c.box(x,27,279,x,27,283,OAK_LEAVES);
			c.put(x,28,281,FLOWERING_AZALEA_LEAVES);
		}
		for (int z=279;z<=283;z++) for (int x:new int[]{303,310}) c.box(x,26,z,x,27,z,DARK_OAK_WOOD);
		for (int z:new int[]{279,283}) for (int x:new int[]{303,310}) {
			c.box(x,28,z,x,32,z,DARK_OAK_LOG);
			c.put(x,30,z,STRIPPED_DARK_OAK_WOOD);
		}
		shed(c);
	}

	private static void footing(KingdomCanvas c,int x,int z) {
		int deck=x==303?17:19;
		for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++) {
			int a=x+dx,b=z+dz;
			boolean corner=dx*dz!=0;
			int h=deck+(corner?0:1);
			c.box(a,8,b,a,h,b,corner?MOSSY_COBBLESTONE:STONE_BRICKS);
			if (!corner && (dx!=0 || dz!=0)) c.put(a,h+1,b,MOSSY_STONE_BRICK_SLAB);
		}
		c.put(x,deck+1,z,CHISELED_STONE_BRICKS);
		c.put(x,deck+2,z,STRIPPED_SPRUCE_LOG);
	}

	private static void shed(KingdomCanvas c) {
		// The catch tray faces the root path. Soil spilled out around the western end.
		for (int z=277;z<=285;z++) for (int x=304;x<=309;x++) {
			c.box(x,10,z,x,17,z,MOSSY_COBBLESTONE);
			c.put(x,18,z,x==304||x==309?DARK_OAK_WOOD:z==284?MOSSY_STONE_BRICKS:OAK_PLANKS);
			c.box(x,19,z,x,23,z,AIR);
		}
		c.box(304,19,282,309,19,282,STRIPPED_SPRUCE_WOOD);
		c.put(306,19,282,COMPOSTER);
		c.put(305,20,282,POTTED_FLOWERING_AZALEA);
		c.put(308,20,282,POTTED_FERN);
		c.put(309,20,282,LANTERN);
		c.box(304,20,283,309,20,283,SPRUCE_SLAB);
		c.box(304,21,283,309,23,283,OAK_LEAVES);
		c.box(305,21,283,308,22,283,AIR);
		c.put(304,21,283,FLOWERING_AZALEA_LEAVES);
		c.box(304,19,279,304,19,281,HAY_BLOCK);
		c.put(304,20,281,HAY_BLOCK);
		c.put(309,19,280,WATER_CAULDRON);
		c.put(309,19,279,CRAFTING_TABLE);
		c.box(305,24,281,308,24,281,STRIPPED_SPRUCE_WOOD);
		for (int x:new int[]{305,308}) {
			c.box(x,25,281,x,26,281,IRON_CHAIN);
			light(c,x,23,281);
		}
		for (int x:new int[]{306,307}) {
			c.put(x,23,281,AZALEA_LEAVES);
			c.put(x,22,281,x==306?HANGING_ROOTS:SPORE_BLOSSOM);
		}
		for (int x=305;x<=308;x++) {
			c.box(x,16,275,x,18,276,x==306||x==307?COBBLESTONE:ANDESITE);
			c.box(x,19,275,x,22,276,AIR);
		}
		for (int z=282;z<287;z++) {
			c.box(300,14,z,300,18,z,MOSS_BLOCK);
			c.put(300,19,z,z==285?AZALEA:OAK_LEAVES);
			if (z<285) c.put(300,20,z,z==282?OAK_LEAVES:FLOWERING_AZALEA_LEAVES);
		}
		c.box(307,19,284,309,19,284,STRIPPED_SPRUCE_WOOD);
		c.put(308,20,284,POTTED_OAK_SAPLING);
		c.put(307,20,284,POTTED_FERN);
	}

	private static void light(KingdomCanvas c,int x,int y,int z) {
		c.state(x,y,z,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}
}
