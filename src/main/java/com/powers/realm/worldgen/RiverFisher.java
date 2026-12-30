package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static com.powers.realm.worldgen.RiverMarket.BAND;
import static com.powers.realm.worldgen.RiverMarket.BEAM;
import static com.powers.realm.worldgen.RiverMarket.FIR;
import static com.powers.realm.worldgen.RiverMarket.GLASS;
import static com.powers.realm.worldgen.RiverMarket.OAK;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The net mender's house. Fish come in at the low float, go to the ice
 * counter or through the green door to the smoker on the opposite wall. */
final class RiverFisher {
	private RiverFisher() {}

	static void paint(KingdomLot p) {
		stage(p);
		frame(p);
		supper(p);
		loft(p);
		roof(p);
		firstCatch(p);
	}

	private static void stage(KingdomLot p) {
		p.box(-7,0,-7,5,0,6,Blocks.OAK_PLANKS);
		p.box(4,0,-5,7,0,7,Blocks.SPRUCE_PLANKS);
		p.box(-5,0,6,4,0,7,FIR);
		p.box(-6,0,-6,3,0,3,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{-6,-1,3,6}) {
			int back=x==6?-5:-6;
			p.box(x,-1,back,x,-1,6,BEAM);
			for (int z:new int[]{back,2,6}) RiverMarket.pile(p,x,z,0);
		}
		for (int z:new int[]{-6,-1,3,6}) p.box(-7,-1,z,z==-6?4:7,-1,z,FIR);
		for (int x=-6;x<=3;x++) RiverMarket.lip(p,x,0,-8);
		for (int z=-6;z<=4;z++) RiverMarket.lip(p,-8,0,z);
		RiverMarket.bridge(p,1);

		// Two steps down in half blocks. The folded net is hung above
		// the baskets so the whole length of the water's edge can be fished.
		p.box(-5,-1,8,4,-1,10,Blocks.SPRUCE_PLANKS);
		for (int x=0;x<=1;x++) p.stair(x,0,8,Blocks.OAK_STAIRS,NORTH);
		for (int x:new int[]{-5,3}) {
			RiverMarket.pile(p,x,8,0);
			RiverMarket.pile(p,x,11,0);
			p.put(x,1,11,x<0?Blocks.LANTERN:Blocks.BIRCH_SLAB);
		}
		p.box(-5,1,7,-5,4,7,OAK);
		p.box(-2,0,7,-2,3,7,BEAM);
		p.box(-5,4,7,-2,4,7,FIR);
		p.put(-4,3,7,Blocks.COBWEB);
		p.put(-3,3,7,Blocks.COBWEB);
		p.put(-4,2,7,Blocks.COBWEB);
		p.put(-4,1,7,Blocks.BARREL);
		p.put(-3,1,7,Blocks.COMPOSTER);
		p.put(-2,0,8,Blocks.DRIED_KELP_BLOCK);
		p.put(-5,0,9,Blocks.BARREL);
		p.put(-4,0,9,Blocks.WATER_CAULDRON);
	}

	private static void frame(KingdomLot p) {
		for (int z:new int[]{-6,3}) {
			p.box(-6,1,z,3,4,z,Blocks.OAK_PLANKS);
			p.box(-6,5,z,3,5,z,BEAM);
			for (int x:new int[]{-6,-2,1,3}) p.box(x,1,z,x,5,z,OAK);
			for (int x=-5;x<=-3;x++) {
				p.across(x,2,z,Blocks.GLASS_PANE);
				p.across(x,3,z,GLASS);
			}
		}
		for (int x:new int[]{-6,3}) {
			int sign=x==3?1:-1;
			var face=p.at(x,0,sign==1?3:1);
			for (int z=-6;z<=3;z++) {
				int h=5+Math.min(z+7,4-z);
				p.box(x,1,z,x,h,z,Blocks.BIRCH_PLANKS);
				p.put(x,1,z,FIR);
				p.put(x,5,z,BEAM);
				if (z==-6 || z==-2 || z==1 || z==3) p.box(x,1,z,x,5,z,OAK);
				if (z>=-5 && z<=-3) {
					face.across(-sign*z,2,0,Blocks.GLASS_PANE);
					face.across(-sign*z,3,0,GLASS);
				}
			}
			for (int i=-4;i<=0;i++) p.put(x,6,i,FIR);
			for (int i=-3;i<=-1;i++) {
				face.across(-sign*i,7,0,Blocks.GLASS_PANE);
				face.across(-sign*i,8,0,GLASS);
			}
			face.box(sign*4,6,1,sign*4,7,1,BEAM);
			face.shutter(sign*4,8,1,Blocks.DARK_OAK_TRAPDOOR);
			face.shutter(0,7,1,Blocks.DARK_OAK_TRAPDOOR);
			face.put(sign*2,9,1,BAND);
		}
		WardenHouse.door(p.c,3,1,0,Blocks.OAK_DOOR,WEST,DoorHingeSide.RIGHT);
		WardenHouse.door(p.c,0,1,3,Blocks.SPRUCE_DOOR,NORTH,DoorHingeSide.LEFT);
		var market=p.at(3,0,3);
		for (int x:new int[]{-1,1}) {
			market.put(x,1,1,Blocks.MOSSY_COBBLESTONE);
			market.box(x,2,1,x,4,1,FIR);
			market.corbel(x,4,2,Blocks.DARK_OAK_STAIRS,NORTH);
		}
		market.hanging(0,3,2);
		for (int i=-2;i<=2;i++) market.stair(i,4,2,Blocks.SPRUCE_STAIRS,NORTH);
		market.box(-2,5,1,2,5,1,FIR);
		market.put(0,4,1,BAND);
		market.workstation(2,4,1,Blocks.WALL_BANNER.green());
		RiverMarket.sill(market,4,1,1,Blocks.POTTED_AZURE_BLUET);
		RiverMarket.vine(market,6,5,1,2);
	}

	private static void supper(KingdomLot p) {
		p.box(-5,1,-5,-4,1,-5,Blocks.BARREL);
		p.box(-5,1,-2,-5,1,2,FIR);
		p.put(-5,1,-2,Blocks.WATER_CAULDRON);
		p.put(-5,1,-1,Blocks.CRAFTING_TABLE);
		p.at(-5,0,3).workstation(0,1,0,Blocks.SMOKER);
		p.put(-5,2,0,Blocks.BRICKS);
		p.corbel(-5,3,0,Blocks.BRICK_STAIRS,WEST);
		p.put(-5,2,1,Blocks.FLOWER_POT);
		p.put(-5,2,2,Blocks.LANTERN);
		p.box(-3,1,1,-2,1,1,Blocks.BIRCH_PLANKS);
		p.stair(-3,1,2,Blocks.SPRUCE_STAIRS,SOUTH);
		p.stair(-2,1,2,Blocks.SPRUCE_STAIRS,SOUTH);
		p.c.state(-3,2,1,Blocks.CAKE.defaultBlockState().setValue(BlockStateProperties.BITES,3));
		p.put(-2,2,1,Blocks.POTTED_BROWN_MUSHROOM);
		p.put(-1,1,-2,Blocks.BOOKSHELF);
		p.put(-2,1,-2,Blocks.BOOKSHELF);
		p.put(-3,1,-2,Blocks.OAK_PLANKS);
		p.put(-3,2,-2,Blocks.LANTERN);
		p.box(-2,0,-1,1,0,0,Blocks.WOOL.green());
		p.box(0,0,-1,0,0,0,Blocks.WOOL.lime());
		p.put(0,4,0,Blocks.IRON_CHAIN);
		p.hanging(0,3,0);
	}

	private static void loft(KingdomLot p) {
		p.box(-5,5,-5,2,5,2,Blocks.OAK_PLANKS);
		p.box(-3,5,-4,1,5,-3,Blocks.AIR);
		for (int i=0;i<5;i++) for (int z=-4;z<=-3;z++) {
			p.box(1-i,0,z,1-i,i,z,Blocks.SPRUCE_PLANKS);
			p.stair(1-i,i+1,z,Blocks.SPRUCE_STAIRS,WEST);
		}
		for (int x=-3;x<=1;x++) p.across(x,6,-2,Blocks.DARK_OAK_FENCE);
		p.box(-3,5,0,-2,5,1,Blocks.WOOL.green());
		p.put(-3,5,1,Blocks.WOOL.lime());
		var bed=Blocks.BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,EAST);
		p.c.state(1,6,0,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.c.state(2,6,0,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.put(2,6,1,Blocks.BARREL);
		p.put(2,7,1,Blocks.LANTERN);
		p.box(-5,6,-1,-5,6,1,Blocks.BOOKSHELF);
		p.put(-5,7,-1,Blocks.POTTED_FERN);
		p.box(-5,5,3,-1,5,5,FIR);
		p.box(-5,6,3,-1,8,3,Blocks.OAK_PLANKS);
		WardenHouse.door(p.c,-3,6,3,Blocks.OAK_DOOR,NORTH,DoorHingeSide.LEFT);
		for (int x:new int[]{-5,-1}) {
			p.box(x,1,5,x,8,5,OAK);
			p.put(x,5,5,BAND);
			p.box(x,6,4,x,6,5,BEAM);
			p.put(x,8,6,Blocks.STRIPPED_SPRUCE_WOOD);
			p.hanging(x,7,6);
			p.shutter(x,7,4,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int x=-4;x<=-2;x++) p.across(x,6,5,Blocks.SPRUCE_FENCE);
		p.across(-3,8,3,GLASS);
		p.put(-3,9,3,BEAM);
		p.box(-5,8,5,-1,8,5,FIR);
		p.put(-3,8,5,BAND);
	}

	private static void roof(KingdomLot p) {
		for (int z=-7;z<=4;z++) {
			int y=6+Math.min(z+7,4-z);
			for (int x=-7;x<=4;x++) {
				if (z>=2 && x>=-5 && x<=-1) continue;
				boolean edge=x==-7 || x==4;
				p.stair(x,y,z,edge?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,z< -1?SOUTH:NORTH);
				if (edge && z!=-2) p.corbel(x,y-1,z,Blocks.DARK_OAK_STAIRS,z< -1?NORTH:SOUTH);
			}
			if (z==-2 || z==-1) p.box(-7,12,z,4,12,z,Blocks.SPRUCE_SLAB);
		}
		// The ridge of the little porch runs through the main roof.
		for (int i=-3;i<=3;i++) {
			int y=10-Math.abs(i);
			for (int z=1;z<=6;z++) {
				p.stair(i-3,y,z,z==6?Blocks.DARK_PRISMARINE_STAIRS:Blocks.SPRUCE_STAIRS,i<0?EAST:WEST);
			}
			if (i==0) p.box(-3,11,1,-3,11,6,Blocks.DARK_PRISMARINE_SLAB);
		}
		for (int x=1;x<=3;x++) {
			p.put(x,6,5,Blocks.OAK_LEAVES);
			p.put(x,7,4,Blocks.AZALEA_LEAVES);
		}
		RiverMarket.vine(p,3,5,4,1);
		p.box(-7,6,3,-6,6,4,Blocks.OAK_LEAVES);
		p.put(-6,7,4,Blocks.FLOWERING_AZALEA_LEAVES);
		RiverMarket.vine(p,-6,5,4,2);
		p.box(-6,1,0,-6,12,0,Blocks.BRICKS);
		p.put(-6,8,0,Blocks.ANDESITE);
		p.put(-6,11,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(-6,13,0,Blocks.CAMPFIRE);
		p.put(-6,14,0,Blocks.COPPER_GRATE.waxed().exposed());
		for (int i=0;i<4;i++) p.at(-6,0,i).shutter(0,13,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void firstCatch(KingdomLot p) {
		// The weighted hem of the green sail shelters the counter. Leave
		// a full aisle between the fish on ice and the basket of coiled nets.
		for (int x=1;x<=7;x++) {
			Block cloth=x%3==0?Blocks.WOOL.white():Blocks.WOOL.green();
			p.box(x,5,4,x,5,5,cloth);
			p.put(x,4,5,cloth);
			p.stair(x,4,6,x%3==0?Blocks.WOOL_STAIRS.white():Blocks.WOOL_STAIRS.green(),NORTH);
		}
		for (int x:new int[]{1,7}) {
			RiverMarket.pile(p,x,6,4);
			p.put(x,3,6,BAND);
			p.hanging(x,3,7);
			p.put(x,4,7,FIR);
		}
		p.box(2,1,6,4,1,6,FIR);
		p.put(2,2,6,Blocks.PACKED_ICE);
		p.put(3,2,6,Blocks.BLUE_ICE);
		p.c.state(4,2,6,Blocks.SEA_PICKLE.defaultBlockState()
				.setValue(BlockStateProperties.WATERLOGGED,false).setValue(BlockStateProperties.PICKLES,3));
		p.put(7,1,5,Blocks.BARREL);
		p.put(7,1,4,Blocks.WATER_CAULDRON);
		p.put(4,1,4,Blocks.DRIED_KELP_BLOCK);
		p.workstation(2,1,4,Blocks.BARREL);
	}
}
