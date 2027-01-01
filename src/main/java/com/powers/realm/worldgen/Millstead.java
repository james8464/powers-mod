package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The lower garden supplies honey, candles and flour to the mill. */
final class Millstead {
	private Millstead() {}

	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block CREAM=Blocks.SMOOTH_SANDSTONE;
	private static final Block RUSSET=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block FLASHING=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GOLD=Blocks.HONEYCOMB_BLOCK;

	static void verge(KingdomCanvas c,int x,int y,int z) {
		int d=-z;
		boolean trail=Math.abs(x-27)<2 && d<=295 && d>285
				|| d>=289 && d<=291 && x>=14 && x<=28 && y==15
				|| d>=290 && d<=292 && x>=28 && x<=48
				|| x>=45 && x<=48 && d>=292 && d<=294
				|| d>=312 && d<=314 && x>=60 && x<=83
				|| d>=314 && d<=325 && x>=81 && x<=85;
		double wind=noise(x,z,7);
		int seed=hash(x,z);
		if (trail) {
			c.put(x,y,z,wind>.3?Blocks.CUT_SANDSTONE:seed%5==0?Blocks.GRAVEL:CREAM);
			c.put(x,y+1,z,Blocks.AIR);
			return;
		}
		if (x>=53 && x<=55 && d>291 && d<=309) {
			c.box(x,y-8,z,x,y-1,z,x==53?Blocks.CUT_SANDSTONE:Blocks.SANDSTONE);
			if (x==53) {
				c.put(x,y,z,d%4==0?Blocks.CHISELED_SANDSTONE:Blocks.CUT_SANDSTONE);
				c.put(x,y+1,z,d%4==0?Blocks.OAK_LEAVES:Blocks.SMOOTH_SANDSTONE_SLAB);
				return;
			}
		}
		c.put(x,y,z,wind<-.38?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		Block cover=Blocks.AIR;
		if (wind>.11 && seed%3==0) {
			cover=seed%6==0?Blocks.OXEYE_DAISY:wind>.36?Blocks.ORANGE_TULIP:Blocks.DANDELION;
		} else if (seed%4==1) cover=Blocks.SHORT_GRASS;
		c.put(x,y+1,z,cover);
	}

	static void build(KingdomCanvas c) {
		if (c.near(12,-309,52,-281)) {
			var p=NorthPass.local(c,27,15,-299);
			cottage(p);
			hive(NorthPass.local(c,15,15,-292));
			hive(NorthPass.local(c,39,15,-294));
			hive(NorthPass.local(c,47,15,-295));
			corn(NorthPass.local(c,45,15,-301));
			// Tall orange catch post opposite the low canopy of the honey shop.
			p.box(-4,0,17,-4,1,17,Blocks.CUT_SANDSTONE);
			p.box(-4,2,17,-4,8,17,Blocks.STRIPPED_ACACIA_WOOD);
			p.box(-4,8,17,-4,8,15,BEAM);
			p.put(-4,9,17,RUSSET);
			p.hanging(-4,7,15);
			p.box(-4,4,16,-4,7,16,Blocks.WOOL.orange());
			p.put(-4,5,16,Blocks.WOOL.yellow());
		}
		if (c.near(69,-341,88,-310)) {
			var p=NorthPass.local(c,72,29,-316);
			hive(p);
			hive(NorthPass.local(c,84,29,-326));
			corn(NorthPass.local(c,79,29,-335));
		}
	}

	// Site a campfire in a stone-lined pit immediately beneath each full hive.
	// The south face remains open for glass bottles, shears and visiting bees.
	private static void hive(KingdomLot p) {
		if (!p.near(-2,-1,2,2)) return;
		p.box(-2,0,-1,2,0,1,Blocks.CUT_SANDSTONE);
		p.box(-2,1,-1,2,1,1,Blocks.AIR);
		p.put(0,-1,0,Blocks.STONE);
		p.put(0,0,0,Blocks.CAMPFIRE);
		p.c.state(0,1,0,Blocks.BEEHIVE.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH)
				.setValue(BlockStateProperties.LEVEL_HONEY,5));
		for (int s:CrownLandmarks.SIDES) {
			p.box(s,1,0,s,2,0,Blocks.OAK_FENCE);
			p.put(2*s,1,0,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_ORANGE_TULIP);
			p.box(2*s,2,-1,2*s,2,1,Blocks.SPRUCE_SLAB);
			for (int z=-1;z<=1;z++) p.stair(s,3,z,Blocks.SPRUCE_STAIRS,s<0?Direction.EAST:Direction.WEST);
		}
		p.box(0,3,-1,0,3,1,FLASHING);
		p.put(0,2,-1,GOLD);
	}

	private static void corn(KingdomLot p) {
		if (!p.near(-4,-4,4,4)) return;
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			if (Math.abs(x)+Math.abs(z)>6) continue;
			if (x==0 && z==0) {
				p.state(0,0,0,Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP)
						.setValue(BlockStateProperties.WATERLOGGED,true));
				p.put(0,1,0,Blocks.LIGHT);
			} else {
				p.c.state(x,0,z,Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7));
				p.c.state(x,1,z,Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,
						Math.abs(x)+Math.abs(z)>5?6:7));
			}
		}
	}

	private static void cottage(KingdomLot p) {
		if (!p.near(-10,-9,10,9)) return;
		p.box(-7,0,-5,7,0,5,Blocks.OAK_PLANKS);
		p.box(-7,1,-5,7,1,5,Blocks.AIR);
		p.put(0,0,2,FLASHING);
		p.box(-7,6,-5,7,6,5,BEAM);
		p.box(-7,5,-5,7,5,-5,BEAM);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			boolean end=(turn&1)==1;
			int w=end?5:7, z=end?7:5;
			f.box(-w,1,z,w,5,z,CREAM);
			f.box(-w,1,z,w,1,z,Blocks.CUT_SANDSTONE);
			f.box(-w,5,z,w,5,z,BEAM);
			for (int s:CrownLandmarks.SIDES) {
				int centre=end?2*s:4*s;
				f.box(s*w,1,z,s*w,6,z,BEAM);
				f.box(s*(end?4:2),1,z,s*(end?4:2),5,z,BEAM);
				for (int i=centre-1;i<=centre+1;i++) {
					f.across(i,2,z,Blocks.STAINED_GLASS_PANE.white());
					f.across(i,3,z,Blocks.STAINED_GLASS_PANE.yellow());
					f.put(i,1,z+1,Blocks.SPRUCE_SLAB);
					f.put(i,4,z+1,Blocks.ACACIA_SLAB);
				}
				f.shutter(centre+s*2,2,z+1,Blocks.SPRUCE_TRAPDOOR);
			}
			if (end) {
				for (int y=7;y<=12;y++) {
					int span=12-y;
					f.box(-span,y,7,span,y,7,Blocks.DYED_TERRACOTTA.orange());
					f.put(0,y,7,y<=9?Blocks.STAINED_GLASS.yellow():BEAM);
				}
			}
		}
		p.box(-1,1,5,1,4,5,Blocks.AIR);
		p.put(0,4,5,GOLD);
		p.box(-2,0,5,2,0,8,Blocks.CUT_SANDSTONE);
		p.box(-2,1,6,2,1,8,Blocks.AIR);
		for (int s:CrownLandmarks.SIDES) {
			p.box(2*s,1,8,2*s,4,8,BEAM);
			p.box(2*s,4,5,2*s,4,8,BEAM);
			p.put(s,4,7,BEAM);
			p.hanging(s,3,7);
		}
		for (int z=6;z<=9;z++) {
			int y=z<8?5:4;
			p.box(-3,y,z,3,y,z,z%2==0?RUSSET:Blocks.ACACIA_SLAB);
		}
		for (int x=-9;x<=9;x++) {
			for (int z=-7;z<=7;z++) {
				int a=Math.abs(z), y=13-a;
				Block roof=Math.abs(x)==9?Blocks.DARK_OAK_STAIRS:Blocks.BRICK_STAIRS;
				if (a==0) p.put(x,y,z,Math.abs(x)>=8?BEAM:FLASHING);
				else p.stair(x,y,z,roof,z<0?Direction.SOUTH:Direction.NORTH);
				p.put(x,y-1,z,Math.abs(x)>=8?BEAM:a>4?RUSSET:Blocks.ACACIA_PLANKS);
			}
		}
		// Porch roof above the entrance is lower than the main ridge.
		p.box(-6,7,0,6,8,1,Blocks.AIR);
		p.box(-1,6,-3,1,6,-3,Blocks.AIR);
		for (int step=0;step<6;step++) {
			p.stair(-4+step,step+1,-3,Blocks.SPRUCE_STAIRS,Direction.EAST);
			p.put(-4+step,step,-3,BEAM);
		}
		p.box(-6,1,-1,-6,1,2,Blocks.SPRUCE_PLANKS);
		p.workstation(-6,2,-1,Blocks.WATER_CAULDRON);
		p.put(-6,2,0,Blocks.POTTED_ORANGE_TULIP);
		p.put(-6,2,2,GOLD);
		p.workstation(-3,1,3,Blocks.LECTERN);
		p.box(4,1,-4,5,12,-3,Blocks.BRICKS);
		p.box(4,13,-4,5,13,-3,Blocks.BRICK_SLAB);
		p.put(4,13,-3,Blocks.CAMPFIRE);
		p.workstation(4,1,-2,Blocks.SMOKER);
		p.workstation(5,1,-2,Blocks.FURNACE);
		p.put(6,1,0,Blocks.CRAFTING_TABLE);
		p.box(6,1,1,6,1,3,Blocks.BARREL);
		p.put(6,2,2,Blocks.CANDLE);
		counter(p);
		p.box(4,7,1,5,7,2,Blocks.BOOKSHELF);
		p.put(4,8,2,Blocks.LANTERN);
		p.put(-5,7,0,Blocks.LOOM);
		p.put(-5,7,1,Blocks.BARREL);
		p.put(0,7,0,Blocks.CARPET.orange());
		p.hanging(3,5,0);
		p.hanging(-3,5,0);
		p.box(-1,10,0,-1,11,0,Blocks.IRON_CHAIN);
		p.hanging(-1,9,0);
	}

	// Honey and wax are kept apart on opposite sides of the cottage. The counter
	// opens on the west so a player can still reach the smoker and the shelves.
	private static void counter(KingdomLot p) {
		p.box(0,1,-1,4,1,-1,Blocks.STRIPPED_OAK_WOOD);
		p.put(0,1,-1,BEAM);
		p.put(4,1,-1,BEAM);
		p.put(0,2,-1,Blocks.POTTED_DANDELION);
		p.put(3,2,-1,Blocks.CANDLE);
		p.shutter(1,1,0,Blocks.SPRUCE_TRAPDOOR);
		p.shutter(3,1,0,Blocks.SPRUCE_TRAPDOOR);
		p.put(2,1,-1,GOLD);
		p.box(0,0,1,3,0,1,Blocks.STRIPPED_OAK_WOOD);
		// A lit, glazed cupboard under the high end of the stairs.
		p.box(1,1,-4,3,1,-4,BEAM);
		p.box(1,2,-4,3,2,-4,Blocks.BARREL);
		p.box(1,3,-4,3,3,-4,Blocks.ACACIA_SLAB);
		p.box(2,4,-4,3,4,-4,GOLD);
		p.put(2,4,-4,Blocks.OCHRE_FROGLIGHT);
		p.box(2,4,-3,3,4,-3,Blocks.STAINED_GLASS.orange());
		p.box(2,5,-4,3,5,-3,BEAM);
		p.box(2,5,-1,4,5,-1,BEAM);
		p.hanging(3,4,-1);
		p.put(-4,0,0,RUSSET);
		p.put(-3,0,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(-5,1,0,-3,1,1,Blocks.CARPET.orange());
	}
}
