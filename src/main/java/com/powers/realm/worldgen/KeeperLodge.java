package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** The spare gear from the bridge hangs in the stable. A single bed is made up by the fire. */
final class KeeperLodge {
	private KeeperLodge() {}

	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		p.box(-2,0,-6,5,0,1,Blocks.OAK_PLANKS);
		for (int z:new int[]{-6,1}) {
			p.box(-2,1,z,5,1,z,Blocks.COBBLESTONE);
			p.box(-2,2,z,5,4,z,Blocks.STRIPPED_OAK_WOOD);
			p.box(-2,5,z,5,5,z,BEAM);
			for (int x:new int[]{-2,1,5}) p.box(x,1,z,x,5,z,Blocks.DARK_OAK_LOG);
		}
		for (int x:new int[]{-2,5}) {
			p.box(x,1,-5,x,1,0,Blocks.MOSSY_COBBLESTONE);
			p.box(x,2,-5,x,4,0,Blocks.SPRUCE_PLANKS);
			p.box(x,5,-5,x,5,0,BEAM);
		}
		p.box(1,3,1,1,4,1,Blocks.WOOL.yellow());
		var door=Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH);
		c.state(1,1,1,door);
		c.state(1,2,1,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		window(p.at(-1,1,0));
		window(p.at(3,1,0));
		window(p.at(5,-2,3));
		window(p.at(1,-6,2));
		roof(p);
		quarters(p);
		byre(p);
		arrival(p);
	}

	private static void window(KingdomLot wall) {
		for (int x=0;x<=1;x++) {
			wall.across(x,2,0,Blocks.STAINED_GLASS_PANE.yellow());
			wall.across(x,3,0,Blocks.GLASS_PANE);
			wall.put(x,1,1,Blocks.SPRUCE_SLAB);
			wall.put(x,4,1,Blocks.DARK_OAK_SLAB);
		}
		for (int y=2;y<=3;y++) wall.shutter(-1,y,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void roof(KingdomLot p) {
		for (int x=-3;x<=6;x++) {
			int top=11-Math.abs(x-1);
			if (x>=-2 && x<=5) for (int z:new int[]{-6,1}) {
				p.box(x,6,z,x,top-1,z,x%3==1?BEAM:Blocks.SPRUCE_PLANKS);
			}
			for (int z=-7;z<=2;z++) {
				boolean rim=z==-7 || z==2;
				p.put(x,top-1,z,rim || z==-2?BEAM:Blocks.DARK_OAK_PLANKS);
				if (x==1) {
					p.put(x,top,z,Blocks.STONE_BRICKS);
					p.put(x,top+1,z,Blocks.STONE_BRICK_SLAB);
				} else {
					Block tile=rim ? Blocks.DARK_OAK_STAIRS : x>=4 && z<0 && z>-5 ?
							Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS;
					p.stair(x,top,z,tile,x<1?Direction.EAST:Direction.WEST);
				}
			}
		}
		p.put(1,7,1,Blocks.OCHRE_FROGLIGHT);
		p.put(1,8,1,Blocks.STAINED_GLASS.yellow());
		p.box(0,6,2,2,6,2,BEAM);
		p.box(0,9,2,2,9,2,Blocks.DARK_OAK_SLAB);
		for (int x:new int[]{0,2}) p.box(x,7,2,x,8,2,Blocks.DARK_OAK_FENCE);
		p.box(4,2,-5,4,9,-5,Blocks.BRICKS);
		p.put(4,10,-5,Blocks.CHISELED_STONE_BRICKS);
		p.put(4,11,-5,Blocks.CAMPFIRE);
		for (int turn=0;turn<4;turn++) p.at(4,-5,turn).shutter(0,11,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void quarters(KingdomLot p) {
		var bed=Blocks.BED.yellow().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		p.c.state(-1,1,-5,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(-1,1,-4,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(0,1,-5,Blocks.SPRUCE_PLANKS);
		p.put(0,2,-5,Blocks.LANTERN);
		p.box(2,1,-5,2,3,-5,Blocks.BOOKSHELF);
		p.workstation(3,1,-5,Blocks.BARREL);
		p.put(3,2,-5,Blocks.FLOWER_POT);
		p.workstation(4,1,-5,Blocks.SMOKER);
		p.box(3,4,-4,4,4,-4,Blocks.BRICK_SLAB);
		p.put(3,4,-5,Blocks.BRICK_SLAB);
		p.put(4,1,-4,Blocks.WATER_CAULDRON);
		p.box(-1,1,-1,-1,1,0,Blocks.SPRUCE_PLANKS);
		p.at(-1,0,3).workstation(0,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.stair(0,1,-1,Blocks.OAK_STAIRS,Direction.EAST);
		p.put(-1,2,-1,Blocks.POTTED_FERN);
		p.box(3,1,-2,4,1,-2,Blocks.OAK_PLANKS);
		p.put(4,2,-2,Blocks.CAKE);
		p.put(3,2,-2,Blocks.POTTED_DANDELION);
		p.stair(4,1,-1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.box(0,1,-3,2,1,-2,Blocks.CARPET.yellow());
		p.box(-1,5,-2,4,5,-2,BEAM);
		p.put(1,4,-2,Blocks.IRON_CHAIN);
		p.hanging(1,3,-2);
	}

	private static void byre(KingdomLot p) {
		p.box(-9,0,-4,-3,0,3,Blocks.COARSE_DIRT);
		p.box(-9,1,-4,-3,1,-4,Blocks.MOSSY_COBBLESTONE);
		p.box(-9,2,-4,-3,4,-4,Blocks.SPRUCE_PLANKS);
		p.box(-9,1,-3,-9,2,3,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-4,3}) {
			p.box(-9,4,z,-3,4,z,BEAM);
			for (int x:new int[]{-9,-7,-3}) {
				p.put(x,1,z,Blocks.COBBLESTONE);
				p.box(x,2,z,x,4,z,Blocks.DARK_OAK_LOG);
			}
		}
		for (int x=-10;x<=-3;x++) {
			int y=5+(x+9)/2;
			for (int z=-5;z<=4;z++) {
				boolean edge=z==-5 || z==4;
				if (x%2==0) p.stair(x,y,z,edge?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,Direction.EAST);
				else p.put(x,y,z,edge?BEAM:Blocks.SPRUCE_PLANKS);
				if (z==-4 || z==3) p.box(x,4,z,x,y-1,z,Blocks.SPRUCE_PLANKS);
			}
		}
		p.box(-6,4,3,-4,4,3,Blocks.AIR);
		p.box(-7,5,3,-3,5,3,BEAM);
		p.box(-8,1,-3,-7,1,-2,Blocks.HAY_BLOCK);
		p.put(-8,2,-3,Blocks.HAY_BLOCK);
		p.c.state(-8,1,0,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
		p.put(-8,1,1,Blocks.SPRUCE_STAIRS);
		p.c.state(-7,1,2,Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.SOUTH,true));
		p.workstation(-3,1,-3,Blocks.BARREL);
		p.workstation(-4,2,-3,Blocks.TRIPWIRE_HOOK);
		p.workstation(-5,2,-3,Blocks.TRIPWIRE_HOOK);
		p.put(-6,1,-3,Blocks.GRINDSTONE);
		p.box(-6,2,-3,-6,4,-3,Blocks.IRON_CHAIN);
		p.put(-6,5,-3,BEAM);
		p.hanging(-8,3,3);
		p.box(-6,0,-1,-4,0,2,Blocks.ROOTED_DIRT);
		p.box(-6,0,3,-4,0,6,Blocks.GRAVEL);
	}

	private static void arrival(KingdomLot p) {
		// Bare flagstones by the bell. Riders can lead the horse straight through the south bay.
		p.box(-3,0,3,7,0,5,Blocks.COARSE_DIRT);
		p.box(0,0,1,2,0,4,Blocks.ANDESITE);
		p.put(6,0,4,Blocks.GOLD_BLOCK);
		p.at(6,4,1).workstation(0,1,0,Blocks.BELL);
		p.box(0,4,2,3,4,2,BEAM);
		p.box(0,4,3,3,4,3,Blocks.SPRUCE_SLAB);
		p.hanging(1,3,2);
		p.box(5,1,2,5,9,2,Blocks.DARK_OAK_LOG);
		p.put(5,10,2,Blocks.LANTERN);
		p.box(5,9,3,5,9,5,BEAM);
		p.box(5,7,3,5,8,4,Blocks.WOOL.yellow());
		p.put(5,6,3,Blocks.WOOL.yellow());
		p.put(5,8,5,Blocks.WOOL.white());
		p.put(5,1,3,Blocks.MOSSY_COBBLESTONE);
		p.put(5,2,3,Blocks.LANTERN);
		p.box(7,1,0,8,1,0,Blocks.MOSSY_COBBLESTONE);
		p.put(8,1,1,Blocks.COBBLESTONE);
		p.put(8,1,2,Blocks.COBBLESTONE_SLAB);
		p.put(8,2,0,Blocks.AZALEA_LEAVES);
		p.put(7,2,0,Blocks.POTTED_FERN);
		p.put(-2,1,6,Blocks.OAK_LEAVES);
		p.box(-1,1,7,2,1,7,Blocks.AZALEA_LEAVES);
		p.put(2,2,7,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(0,1,6,Blocks.CORNFLOWER);
		p.put(3,1,6,Blocks.DANDELION);
		p.put(-9,1,5,Blocks.FERN);
		p.put(-8,1,6,Blocks.AZALEA);
		p.put(-7,1,6,Blocks.POPPY);
	}
}
