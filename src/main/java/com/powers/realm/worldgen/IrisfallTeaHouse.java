package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Irisfall’s tea rooms face the printers across the south road. */
final class IrisfallTeaHouse {
	private IrisfallTeaHouse() {}

	// Tatami and low tables line the left window. The pink stair rises
	// behind sliding paper screens. A reading lamp marks each booth.
	static void interior(KingdomLot p,HouseStyle m) {
		p.box(-4,0,-5,4,0,5,Blocks.BAMBOO_MOSAIC);
		for (int x:new int[]{-4,-1,2}) p.box(x,0,-5,x,0,5,m.post());
		p.box(-4,1,-5,-2,3,-5,Blocks.BOOKSHELF);
		p.box(-1,1,-5,4,1,-4,m.timber());
		p.state(0,1,-4,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
		p.put(1,2,-4,Blocks.POTTED_BAMBOO);
		p.workstation(2,1,-4,Blocks.SMOKER);
		p.put(2,2,-4,Blocks.BREWING_STAND);
		p.workstation(4,1,-4,Blocks.BARREL);
		p.put(4,2,-4,Blocks.FLOWER_POT);
		p.box(2,3,-5,3,5,-5,Blocks.MUD_BRICKS);
		p.corbel(2,4,-4,m.stair(),Direction.NORTH);
		p.corbel(3,4,-4,m.stair(),Direction.NORTH);
		p.put(3,3,-4,Blocks.IRON_CHAIN);
		p.hanging(3,2,-4);
		p.box(-1,2,-5,2,4,-5,Blocks.STAINED_GLASS.white());
		p.box(0,2,-5,0,4,-5,m.post());
		p.box(-1,5,-5,3,5,-5,m.post());
		p.box(-4,1,0,-1,4,0,m.post());
		p.box(-3,2,0,-2,3,0,Blocks.STAINED_GLASS.white());
		// The front booth faces the street. The quieter table has a tea tray and blossoms.
		p.box(-3,4,0,-2,4,0,Blocks.CHERRY_PLANKS);
		p.box(-3,5,0,-2,5,0,Blocks.CHERRY_SLAB);
		// Keep the full turn from the entrance to the first step at (3,3) open.
		p.workstation(-1,1,-4,Blocks.BARREL);
		p.put(-1,2,-4,Blocks.POTTED_PINK_TULIP);
		for(int z:new int[]{-2,3}) {
			p.box(-4,0,z-1,-1,0,z+1,Blocks.CHERRY_PLANKS);
			p.box(-4,1,z,-2,1,z,m.timber());
			p.box(-4,1,z-1,-2,1,z-1,Blocks.CARPET.pink());
			p.box(-4,1,z+1,-2,1,z+1,Blocks.CARPET.pink());
			p.put(-4,2,z,z<0 ? Blocks.POTTED_PINK_TULIP : Blocks.FLOWER_POT);
			p.put(-3,2,z,z<0 ? Blocks.CARPET.red() : Blocks.CAKE);
			p.put(-2,2,z,Blocks.FLOWER_POT);
			p.box(-4,5,z,2,5,z,m.post());
			p.put(-3,4,z,Blocks.PEARLESCENT_FROGLIGHT);
			lampBase(p,-3,3,z);
			p.put(1,4,z,Blocks.IRON_CHAIN);
			p.hanging(1,3,z);
		}
		p.box(2,1,-2,2,4,3,m.post());
		for (int z:new int[]{-1,0,2}) p.box(2,2,z,2,3,z,Blocks.STAINED_GLASS.white());
		p.box(2,5,-2,2,5,3,m.post());
		HouseWorkrooms.flight(p.at(3,3,0),0,6,Blocks.CHERRY_STAIRS);
		for(int z=-2;z<=1;z++) p.at(2,z,1).across(0,7,0,Blocks.DARK_OAK_FENCE);
		p.box(3,7,1,4,7,1,m.post());
		p.put(4,8,1,Blocks.POTTED_BAMBOO);
		teaLoft(p,m);
	}

	// The stair opens towards the herb press. Leave the entire landing clear.
	private static void teaLoft(KingdomLot p, HouseStyle m) {
		p.box(-2,6,-2,1,6,4,Blocks.STRIPPED_BAMBOO_BLOCK);
		p.box(-1,6,-1,0,6,3,Blocks.BAMBOO_MOSAIC);
		p.box(-2,6,0,-2,6,2,m.post());
		p.box(1,6,0,1,6,2,m.post());
		for (int z : new int[]{-3,4}) {
			p.box(-4,11,z,4,11,z,m.post());
			for (int x : CrownLandmarks.SIDES)
				p.corbel(4*x,10,z,m.stair(),x<0 ? Direction.WEST : Direction.EAST);
			int x=z<0 ? 2 : -3;
			p.put(x,10,z,Blocks.PEARLESCENT_FROGLIGHT);
			lampBase(p,x,9,z);
		}

		// The keeper reads the ledger from the foot of the bed.
		HouseRooms.berth(p.at(-4,0,0),6,m,true);
		p.box(-4,7,-5,-1,8,-5,Blocks.BOOKSHELF);
		p.box(-4,9,-5,-1,9,-5,m.slab());
		p.box(-4,7,-4,-3,7,-4,m.timber());
		p.put(-4,8,-4,Blocks.POTTED_AZALEA);
		p.state(-2,7,-4,Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING,Direction.SOUTH)
				.setValue(LecternBlock.HAS_BOOK,true));
		p.workstation(-4,7,-1,Blocks.BARREL);
		p.put(-4,8,-1,Blocks.LANTERN);
		p.stair(-4,7,5,m.stair(),Direction.NORTH);
		p.stair(-3,7,5,m.stair(),Direction.NORTH);
		p.put(-2,7,5,m.timber());
		p.put(-2,8,5,Blocks.POTTED_PINK_TULIP);

		// A drying rail over the sorting bench. The leaves hang from the
		// beam, with daylight between the trays and the top of the sill.
		p.box(2,7,3,4,7,3,m.timber());
		p.workstation(4,7,3,Blocks.BARREL);
		p.put(2,8,3,Blocks.FLOWER_POT);
		p.put(3,8,3,Blocks.CARPET.green());
		p.put(4,8,3,Blocks.POTTED_FERN);
		p.box(2,11,3,4,11,3,m.post());
		p.put(2,10,3,Blocks.AZALEA_LEAVES);
		p.put(3,10,3,Blocks.HANGING_ROOTS);
		p.put(4,10,3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,9,3,Blocks.HANGING_ROOTS);
	}

	private static void lampBase(KingdomLot p,int x,int y,int z) {
		p.state(x,y,z,Blocks.CHERRY_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
	}

	static void frontage(KingdomLot p,HouseStyle m) {
		p.put(3,2,7,Blocks.POTTED_BAMBOO);
		p.put(-3,2,7,Blocks.CAKE);
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*5,1,9,s*5,7,9,m.post());
			p.box(s*5,5,7,s*5,5,9,m.post());
			p.box(s*3,4,9,s*3,5,9,Blocks.PEARLESCENT_FROGLIGHT);
			lampBase(p,s*3,3,9);
			p.box(s*4,7,7,s*4,11,7,m.post());
			p.box(s,8,7,s*3,10,7,Blocks.STAINED_GLASS.white());
		}
		p.box(-5,6,9,5,6,9,m.post());
		for(int x=-6;x<=6;x++) {
			int y=Math.abs(x)>=5?7:6;
			p.box(x,y,7,x,y,9,m.post());
			p.stair(x,y,10,m.tile(),Direction.NORTH);
			p.put(x,y+1,9,m.ridge());
		}
		p.box(0,8,7,0,10,7,m.post());
		p.box(-4,7,8,4,7,8,m.timber());
		for(int s:CrownLandmarks.SIDES) {
			p.box(5*s,7,8,5*s,10,8,m.post());
			p.box(5*s,10,8,5*s,10,9,m.post());
			p.put(s*5,9,9,Blocks.OCHRE_FROGLIGHT);
			lampBase(p,s*5,8,9);
			p.box(2*s,11,7,5*s,11,8,Blocks.STRIPPED_MANGROVE_WOOD);
		}
	}
}
