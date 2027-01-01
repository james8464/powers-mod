package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CAMPFIRE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHEST;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.COBWEB;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PACKED_MUD;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.REDSTONE_ORE;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.TUFF_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_STAIRS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** An old ropewalk below the east shoulder of Glass Wood. A party can bind compasses here before splitting up. */
final class TwineHollow {
	private TwineHollow() {}

	static void paint(KingdomCanvas c) {
		KingdomLot p=new KingdomLot(c,-361,-349,0);
		if (!p.near(-4,-29,10,1)) return;
		// Cut across the grain of the hill. Leave the roots and the scar on the surface intact.
		for (int i=0;i<7;i++) {
			int z=-2-i,y=22-i;
			p.box(-1,y-1,z,2,y+3,z,TUFF);
			p.box(0,y,z,1,y+3,z,AIR);
			for (int x=0;x<=1;x++) p.stair(x,y,z,i==3?MOSSY_STONE_BRICK_STAIRS:STONE_BRICK_STAIRS,Direction.SOUTH);
			if (i>=4) p.box(-1,y+4,z,2,y+4,z,ANDESITE);
		}
		// The old bank varies by several blocks here. Cut the entire stair throat
		// before seating the timber lintel, including plants above the old soil.
		p.box(-1,25,-5,2,29,-1,AIR);
		p.box(0,23,-5,1,24,-3,AIR);
		p.box(0,22,-5,1,22,-4,AIR);
		p.box(0,22,0,1,22,-1,ANDESITE);
		p.box(0,23,0,1,26,-1,AIR);
		p.box(-1,21,-1,-1,23,-1,MOSSY_COBBLESTONE);
		p.put(-1,24,-1,LANTERN);
		p.box(2,21,-1,2,22,-1,STONE_BRICKS);
		p.put(2,23,-1,LODESTONE);
		p.put(2,24,-1,AIR);
		for (int x:new int[]{-1,2}) {
			p.box(x,22,-3,x,24,-3,STRIPPED_SPRUCE_LOG);
			p.put(x,25,-2,SPRUCE_SLAB);
			p.box(x,20,-5,x,23,-5,STRIPPED_SPRUCE_LOG);
			p.box(x,24,-5,x,24,-4,DARK_OAK_WOOD);
			p.box(x,23,-2,x,24,-2,MOSSY_STONE_BRICKS);
			p.put(x,25,-1,AIR);
			p.corbel(x,23,-4,SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(-1,24,-5,2,24,-5,DARK_OAK_WOOD);
		p.box(-1,25,-3,2,25,-3,DARK_OAK_WOOD);
		p.box(-1,25,-5,2,25,-4,MOSS_BLOCK);
		p.put(0,26,-4,FERN);
		p.put(2,26,-5,SHORT_GRASS);
		p.box(0,23,-6,1,23,-6,DARK_OAK_WOOD);
		p.box(0,23,-5,1,23,-5,SPRUCE_PLANKS);
		p.box(0,24,-4,1,24,-4,SPRUCE_PLANKS);
		p.put(-1,18,-7,OCHRE_FROGLIGHT);

		// Two chambers joined by a dogleg. Unequal ledges keep the seam of clay visible.
		int[] left ={ 0, 0,-1,-2,-2,-3,-3,-3,-2,-1, 0, 2, 2, 1, 1, 0, 0, 1, 2, 3};
		int[] right={ 2, 3, 4, 5, 7, 7, 8, 8, 7, 6, 5, 6, 7, 8, 8, 9, 8, 8, 7, 6};
		int[] roof ={19,20,20,21,21,22,22,22,21,20,19,19,20,21,21,22,22,21,20,19};
		for (int i=0;i<left.length;i++) {
			int z=-9-i;
			for (int x=left[i]-1;x<=right[i]+1;x++) {
				int edge=Math.min(x-left[i],right[i]-x);
				int top=roof[i]-Math.max(0,2-edge);
				p.box(x,14,z,x,roof[i]+1,z,TUFF);
				p.put(x,16+(i>10?1:0),z,i<8?GRANITE:ANDESITE);
				if (edge<0) continue;
				p.box(x,16,z,x,Math.max(18,top),z,AIR);
				p.put(x,15,z,edge==0?MOSS_BLOCK:edge==1?COARSE_DIRT:ANDESITE);
			}
		}
		p.box(2,15,-29,7,20,-29,TUFF);
		for (int x:new int[]{0,1}) p.box(x,16,-9,x,19,-9,AIR);
		// Worn shale by the door gives way to packed earth at the old loom.
		p.box(0,15,-10,1,15,-9,STONE);
		p.box(1,15,-13,2,15,-12,STONE);
		p.put(2,15,-14,COBBLESTONE);
		p.box(3,15,-15,4,15,-14,PACKED_MUD);
		p.box(2,15,-16,4,15,-16,COARSE_DIRT);
		p.put(4,15,-17,ROOTED_DIRT);
		p.put(1,15,-17,ROOTED_DIRT);
		p.box(2,15,-18,3,15,-17,PACKED_MUD);
		loft(p);
		cleft(p);
	}

	private static void loft(KingdomLot p) {
		p.box(-2,15,-16,0,15,-13,SPRUCE_PLANKS);
		p.box(5,15,-17,7,15,-14,DARK_OAK_PLANKS);
		for (int x:new int[]{-2,6}) {
			p.box(x,16,-14,x,20,-14,STRIPPED_SPRUCE_LOG);
			p.corbel(x+(x<0?1:-1),20,-14,SPRUCE_STAIRS,x<0?Direction.WEST:Direction.EAST);
		}
		p.box(-2,21,-14,6,21,-14,DARK_OAK_WOOD);
		p.put(1,20,-14,IRON_CHAIN);
		p.hanging(1,19,-14);
		p.put(-2,16,-13,CRAFTING_TABLE);
		p.put(-2,17,-13,FLOWER_POT);
		p.at(-2,-15,3).workstation(0,16,0,CHEST);
		p.workstation(-1,16,-16,BARREL);
		p.put(-1,17,-16,LANTERN);
		p.put(-2,19,-15,COBWEB);
		// A rough bunk under the old net. The fire has already gone out.
		p.box(-2,16,-17,-1,16,-17,DARK_OAK_SLAB);
		p.state(0,16,-13,CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,false));
		p.put(0,16,-15,CARPET.orange());
		p.put(0,16,-16,CARPET.brown());
		p.at(6,-15,1).workstation(0,16,0,LOOM);
		p.put(6,16,-16,WOOL.white());
		p.put(7,16,-16,WOOL.lightGray());
		p.put(7,17,-16,WOOL.white());
		p.box(5,18,-14,5,20,-14,IRON_CHAIN);
		p.put(5,18,-15,COBWEB);
		p.put(6,19,-15,COBWEB);
		p.box(3,16,-19,3,19,-19,TUFF);
		p.box(2,16,-19,2,18,-19,ANDESITE);
		p.put(5,16,-17,TUFF_SLAB);
		p.put(-1,16,-11,MOSSY_COBBLESTONE_SLAB);
		p.put(4,16,-12,COBBLESTONE_SLAB);
		p.put(1,16,-18,TUFF_SLAB);
	}

	private static void cleft(KingdomLot p) {
		// The split runs behind the old braces. Only reflected firelight reaches the bend.
		p.box(6,16,-22,6,18,-22,SPRUCE_LOG);
		p.box(2,19,-22,6,19,-22,DARK_OAK_WOOD);
		p.box(2,16,-22,2,18,-22,SPRUCE_LOG);
		p.put(2,17,-21,LANTERN);
		p.put(2,16,-21,COBBLESTONE);
		p.put(1,16,-24,TUFF_STAIRS);
		p.box(2,16,-27,7,20,-27,BASALT);
		p.box(3,16,-27,6,19,-27,BLACKSTONE);
		p.box(4,16,-27,5,18,-27,STAINED_GLASS.red());
		p.box(4,16,-28,5,18,-28,AIR);
		p.box(4,16,-29,5,18,-29,SHROOMLIGHT);
		p.put(4,17,-29,MAGMA_BLOCK);
		p.put(5,16,-28,MAGMA_BLOCK);
		p.put(4,16,-27,BLACKSTONE);
		p.put(5,17,-27,STAINED_GLASS.orange());
		p.put(3,19,-26,BASALT);
		p.put(4,19,-26,BLACKSTONE);
		p.put(5,19,-26,POLISHED_BLACKSTONE_SLAB);
		p.put(6,19,-26,BASALT);
		p.put(6,17,-26,MAGMA_BLOCK);
		p.put(4,18,-27,STAINED_GLASS.orange());
		p.put(5,15,-26,BLACKSTONE);
		p.put(5,16,-26,POLISHED_BLACKSTONE_SLAB);
		p.put(5,18,-27,BLACKSTONE);
		p.box(6,16,-26,7,17,-26,BLACKSTONE);
		p.put(6,18,-26,POLISHED_BLACKSTONE_SLAB);
		p.put(3,16,-26,BASALT);
		p.put(4,15,-26,MAGMA_BLOCK);
		p.put(3,15,-25,BLACKSTONE);
		p.put(3,16,-25,POLISHED_BLACKSTONE_SLAB);
		p.put(6,15,-24,BLACKSTONE);
		p.put(7,16,-23,COBWEB);
		p.put(0,17,-25,REDSTONE_ORE);
	}
}
