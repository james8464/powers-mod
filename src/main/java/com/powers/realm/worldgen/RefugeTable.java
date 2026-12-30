package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The old timber kitchen now feeds everyone. The eastern wall opens straight onto the long table. */
public final class RefugeTable {
	public static final BlockPos SMOKER=BuriedHub.CENTRE.offset(-12,1,-79);
	public static final BlockPos CAKE=BuriedHub.CENTRE.offset(2,2,-68);
	private static final int[] SIDES={-1,1};
	private static final int[] PITCH={16,15,13,11,10,9,8,7,6};

	private RefugeTable() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-25,-83,13,-61)) return;
		var yard=new KingdomLot(c,0,0,0);
		paving(c);
		if (c.near(-24,-83,-1,-67)) {
			var p=yard.at(-12,-75,0);
			shell(p);
			roof(p);
			cookhouse(p);
			pass(p);
		}
		if (c.near(-25,-69,-4,-61)) garden(yard);
		if (c.near(-4,-70,10,-62)) feast(yard);
		if (c.near(0,-82,10,-73)) trellis(yard);
	}

	// Each row gives the eroded shoulders of the two paths. The older road still
	// runs under the serving porch. A few reused red bricks mark the thresholds.
	private static void paving(KingdomCanvas c) {
		int[] left={-14,-14,-14,-14,-15,-15,-14,-14,-14};
		int[] right={-10,-10,-10,-9,-8,-7,-6,-6,-5};
		for (int j=0;j<9;j++) pave(c,-61-j,left[j],right[j]);
		for (int j=0;j<8;j++) pave(c,-61-j,j<2?-2:j==2?-4:-6,Math.min(9,2+2*j));
		for (int z=-72;z<=-70;z++) pave(c,z,-5,13);
		pave(c,-69,-5,9);
		for (int z=-83;z<=-61;z++) pave(c,z,10,z< -74 || z> -65?12:13);
		for (int x:new int[]{-11,-9,-7,-6}) c.put(x,0,-65,Blocks.COARSE_DIRT);
		c.box(-13,0,-68,-11,0,-68,Blocks.BRICKS);
		c.box(0,0,-64,3,0,-64,Blocks.ANDESITE);
	}

	private static void pave(KingdomCanvas c,int z,int a,int b) {
		if (z<c.minZ || z>c.minZ+15) return;
		for (int x=Math.max(c.minX,a);x<=Math.min(c.minX+15,b);x++) {
			boolean edge=x==a || x==b;
			int key=Math.floorMod(x*13+z*17+x*z,29);
			Block slab=edge?(key<10?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE)
					:key<5?Blocks.COBBLESTONE:key<16?Blocks.ANDESITE:key<26?Blocks.STONE:Blocks.STONE_BRICKS;
			c.put(x,0,z,slab);
		}
	}

	// The kitchen's origin lies at the crossing of the two clear aisles.
	private static void shell(KingdomLot p) {
		p.box(-7,0,-6,7,0,6,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-6,0,-5,6,0,5,Blocks.OAK_PLANKS);
		p.box(-1,0,-2,1,0,6,Blocks.SPRUCE_PLANKS);
		p.box(-3,0,-5,3,0,-2,Blocks.BRICKS);
		p.box(-2,0,-3,2,0,-2,Blocks.POLISHED_ANDESITE);
		p.box(2,0,3,7,0,5,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			int z=s*6;
			p.box(-7,1,z,7,1,z,Blocks.COBBLESTONE);
			p.box(-7,2,z,7,5,z,Blocks.STRIPPED_BIRCH_WOOD);
			p.box(-7,5,z,7,6,z,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int x=-6;x<=6;x++) p.box(x,7,z,x,PITCH[Math.abs(x)]-1,z,Blocks.BIRCH_PLANKS);
			p.box(0,7,z,0,15,z,Blocks.STRIPPED_OAK_LOG);
			p.box(-3,11,z,3,11,z,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int t:SIDES) {
				for (int x:new int[]{2,6,7}) {
					p.box(x*t,1,z,x*t,6,z,Blocks.STRIPPED_SPRUCE_LOG);
					p.put(x*t,1,z,Blocks.CHISELED_STONE_BRICKS);
				}
				p.box(4*t,7,z,4*t,9,z,Blocks.STRIPPED_OAK_LOG);
				p.box(1*t,7,z,3*t,7,z,Blocks.STRIPPED_SPRUCE_WOOD);
				p.box(1*t,10,z,3*t,10,z,Blocks.STRIPPED_OAK_WOOD);
				for (int y=8;y<=9;y++) {
					p.across(t,y,z,Blocks.STAINED_GLASS_PANE.yellow());
					p.across(2*t,y,z,Blocks.GLASS_PANE);
				}
				for (int x=3;x<=5;x++) for (int y=2;y<=4;y++)
					p.across(x*t,y,z,y==4?Blocks.STAINED_GLASS_PANE.yellow():Blocks.GLASS_PANE);
			}
			int x=7*s;
			p.box(x,1,-5,x,1,5,Blocks.STONE_BRICKS);
			p.box(x,2,-5,x,5,5,Blocks.STRIPPED_BIRCH_WOOD);
			for (int a:new int[]{-4,1,5}) p.box(x,1,a,x,5,a,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(x,6,-6,x,6,6,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		var west=p.at(-7,0,1);
		for (int x:new int[]{-2,-1,0,2,3,4}) for (int y=2;y<=4;y++) west.across(x,y,0,Blocks.GLASS_PANE);
		p.box(-1,1,6,1,4,6,Blocks.AIR);
		for (int s:SIDES) {
			p.box(2*s,1,7,2*s,6,7,Blocks.STRIPPED_OAK_LOG);
			p.put(2*s,1,7,Blocks.CHISELED_STONE_BRICKS);
			p.corbel(s,4,7,Blocks.DARK_OAK_STAIRS,s<0?WEST:EAST);
			p.box(3*s,1,7,5*s,1,7,Blocks.SPRUCE_PLANKS);
			p.shutter(6*s,3,7,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(6*s,2,7,Blocks.SPRUCE_TRAPDOOR);
			p.put(5*s,2,7,s<0?Blocks.POTTED_POPPY:Blocks.POTTED_FERN);
			p.put(3*s,2,7,Blocks.LANTERN);
			p.box(3*s,5,7,6*s,5,7,Blocks.DARK_OAK_SLAB);
			p.box(s,7,7,3*s,7,7,Blocks.SPRUCE_SLAB);
			p.corbel(3*s,6,7,Blocks.DARK_OAK_STAIRS,s<0?WEST:EAST);
			p.corbel(4*s,7,7,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
		}
		p.box(-2,5,7,2,5,7,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,5,7,Blocks.OCHRE_FROGLIGHT);
		p.box(-2,6,7,2,6,7,Blocks.SPRUCE_SLAB);
		p.box(0,7,7,0,13,7,Blocks.STRIPPED_SPRUCE_LOG);
		for (int s:SIDES) {
			p.box(s,11,7,2*s,11,7,Blocks.STRIPPED_SPRUCE_WOOD);
			p.corbel(2*s,10,7,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.corbel(s,12,7,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.put(3*s,8,7,Blocks.CHISELED_COPPER.waxed().exposed());
			p.put(s,7,7,Blocks.STRIPPED_OAK_WOOD);
			p.put(s,8,7,Blocks.POTTED_FERN);
		}
		p.put(0,9,7,Blocks.SHROOMLIGHT);
		p.shutter(0,9,8,Blocks.MANGROVE_TRAPDOOR);
	}

	private static void roof(KingdomLot p) {
		for (int x=-8;x<=8;x++) {
			int d=Math.abs(x), y=PITCH[d];
			for (int z=-8;z<=8;z++) {
				boolean end=Math.abs(z)==8;
				p.put(x,y-1,z,end?Blocks.STRIPPED_DARK_OAK_WOOD:Blocks.SPRUCE_PLANKS);
				if (x==0) {
					p.put(x,y,z,end?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.STRIPPED_DARK_OAK_WOOD);
					p.put(x,y+1,z,end?Blocks.DARK_OAK_FENCE:Blocks.DARK_OAK_SLAB);
					continue;
				}
				boolean patch=x>0 && z>=1 && z<=4 && d+z>=6 && d+z<=9;
				Block tile=end || d==8?Blocks.DARK_OAK_STAIRS:patch?Blocks.BRICK_STAIRS:Blocks.SPRUCE_STAIRS;
				int top=y;
				if (PITCH[d-1]-y==2) {
					p.put(x,y,z,end?Blocks.STRIPPED_DARK_OAK_WOOD:patch?Blocks.BRICKS:Blocks.SPRUCE_PLANKS);
					top++;
				}
				p.stair(x,top,z,tile,x<0?EAST:WEST);
			}
		}
		for (int z:new int[]{-5,0,5}) {
			p.box(-6,6,z,6,6,z,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int s:SIDES) {
				p.corbel(6*s,5,z,Blocks.DARK_OAK_STAIRS,s<0?WEST:EAST);
				p.box(4*s,7,z,4*s,8,z,Blocks.STRIPPED_OAK_LOG);
				p.corbel(3*s,7,z,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
				p.put(4*s,6,z,Blocks.CHISELED_COPPER.waxed().exposed());
				if (z>=0) {
					p.put(3*s,5,z,Blocks.IRON_CHAIN);
					p.hanging(3*s,4,z);
				}
			}
		}
		p.box(0,7,0,0,14,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-2,10,0,2,10,0,Blocks.STRIPPED_OAK_WOOD);
	}

	private static void cookhouse(KingdomLot p) {
		// Sleeved flue with a clay pot and a stone spark cap. Only the smoker burns fuel.
		p.box(-1,1,-5,1,5,-4,Blocks.BRICKS);
		p.box(-2,1,-4,2,1,-4,Blocks.POLISHED_ANDESITE);
		p.box(-2,3,-4,2,3,-4,Blocks.STONE_BRICKS);
		p.box(-1,6,-5,1,17,-4,Blocks.BRICKS);
		for (int y:new int[]{5,12,17}) p.box(-1,y,-5,1,y,-4,Blocks.POLISHED_ANDESITE);
		p.box(-1,18,-5,1,18,-4,Blocks.BRICK_SLAB);
		p.box(0,18,-5,0,19,-4,Blocks.BRICK_WALL);
		p.box(0,20,-5,0,20,-4,Blocks.BRICK_SLAB);
		for (int s:SIDES) {
			p.box(2*s,1,-5,2*s,4,-5,Blocks.STRIPPED_OAK_LOG);
			p.corbel(2*s,3,-3,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.put(2*s,2,-4,Blocks.LANTERN);
			p.box(3*s,1,-5,5*s,1,-5,Blocks.SPRUCE_PLANKS);
			p.put(4*s,2,-5,s<0?Blocks.POTTED_RED_MUSHROOM:Blocks.FLOWER_POT);
		}
		p.box(-2,4,-3,2,4,-3,Blocks.SMOOTH_STONE_SLAB);
		p.put(0,3,-4,Blocks.OCHRE_FROGLIGHT);
		p.put(0,2,-4,Blocks.AIR);
		p.put(0,2,-5,Blocks.CHISELED_STONE_BRICKS);
		p.workstation(0,1,-4,Blocks.SMOKER);
		p.box(-6,1,-4,-6,1,4,Blocks.OAK_PLANKS);
		p.put(-6,1,-3,Blocks.WATER_CAULDRON);
		p.put(-6,1,-1,Blocks.CRAFTING_TABLE);
		p.put(-6,2,0,Blocks.FLOWER_POT);
		p.put(-6,2,3,Blocks.POTTED_FERN);
		p.box(-6,2,4,-6,3,4,Blocks.BARREL);
		p.box(-6,4,1,-6,4,4,Blocks.SPRUCE_SLAB);
		p.box(-4,1,-1,-3,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.put(-3,2,-1,Blocks.PUMPKIN);
		p.put(-4,2,0,Blocks.POTTED_BROWN_MUSHROOM);
		p.put(-3,2,2,Blocks.CAKE);
		p.box(3,1,-2,4,1,0,Blocks.SPRUCE_PLANKS);
		p.put(4,2,-2,Blocks.PUMPKIN);
		p.put(4,2,-1,Blocks.FLOWER_POT);
		p.put(3,2,0,Blocks.CARPET.white());
		p.put(6,1,-4,Blocks.COMPOSTER);
		p.put(5,1,-4,Blocks.BARREL);
		p.put(5,2,-4,Blocks.POTTED_RED_MUSHROOM);
		p.box(-11,0,-4,-8,0,3,Blocks.COARSE_DIRT);
		p.box(-10,1,-4,-8,1,-1,Blocks.OAK_WOOD);
		p.box(-9,2,-4,-8,2,-3,Blocks.OAK_WOOD);
		p.box(-10,1,2,-9,1,2,Blocks.HAY_BLOCK);
		p.put(-9,2,2,Blocks.LANTERN);
		p.put(-11,1,1,Blocks.OAK_LOG);
		p.put(-9,1,0,Blocks.BARREL);
		p.put(-10,1,3,Blocks.SHORT_GRASS);
	}

	private static void pass(KingdomLot p) {
		p.box(7,1,2,7,4,5,Blocks.AIR);
		p.box(7,5,1,7,5,6,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(7,2,-3,7,4,0,Blocks.AIR);
		p.box(6,1,-3,8,1,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(7,5,-4,7,5,1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(7,2,-3,Blocks.POTTED_RED_MUSHROOM);
		p.put(7,2,-1,Blocks.MELON);
		p.put(8,2,0,Blocks.FLOWER_POT);
		p.box(8,0,-4,10,0,1,Blocks.SPRUCE_PLANKS);
		for (int z:new int[]{-4,1}) {
			p.box(10,1,z,10,4,z,Blocks.STRIPPED_OAK_LOG);
			p.put(10,1,z,Blocks.STONE_BRICKS);
			p.box(8,4,z,10,4,z,Blocks.STRIPPED_SPRUCE_WOOD);
			p.corbel(9,3,z,Blocks.SPRUCE_STAIRS,EAST);
			p.put(10,3,z,Blocks.OCHRE_FROGLIGHT);
		}
		p.box(10,4,-3,10,4,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int z=-5;z<=2;z++) {
			p.stair(9,5,z,Blocks.SPRUCE_STAIRS,WEST);
			p.put(10,5,z,Blocks.SPRUCE_SLAB);
			p.stair(11,4,z,Blocks.DARK_OAK_STAIRS,WEST);
		}
	}

	private static void garden(KingdomLot p) {
		// A stone seat and the roses still in flower beneath the last two street lamps.
		p.box(-22,0,-68,-20,0,-63,Blocks.MOSS_BLOCK);
		p.box(-19,0,-65,-16,0,-64,Blocks.COARSE_DIRT);
		p.box(-18,0,-63,-15,0,-63,Blocks.COBBLESTONE);
		for (int x=-21;x<=-19;x++) p.stair(x,1,-65,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(-21,1,-66,-19,1,-66,Blocks.OAK_LEAVES);
		p.box(-23,1,-65,-22,1,-63,Blocks.AZALEA_LEAVES);
		p.put(-22,2,-64,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-23,0,-62,Blocks.MOSS_BLOCK);
		p.put(-23,1,-62,Blocks.FERN);
		p.put(-25,1,-67,Blocks.SHORT_GRASS);
		p.put(-20,1,-67,Blocks.POPPY);
		for (int[] rose:new int[][]{{-22,-66},{-18,-67},{-16,-67},{-16,-62},{-8,-67},{-6,-67},{-6,-62}}) {
			int x=rose[0],z=rose[1];
			p.put(x,0,z,Blocks.GRASS_BLOCK);
			p.put(x,1,z,Blocks.ROSE_BUSH);
			p.c.state(x,2,z,Blocks.ROSE_BUSH.defaultBlockState()
					.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		}
		p.put(-17,1,-67,Blocks.FERN);
		p.put(-17,1,-66,Blocks.POPPY);
		p.put(-7,0,-67,Blocks.GRASS_BLOCK);
		p.put(-7,1,-67,Blocks.OXEYE_DAISY);
		p.put(-8,1,-63,Blocks.POPPY);
		p.put(-7,1,-61,Blocks.SHORT_GRASS);
		for (int x:new int[]{-18,-7}) {
			int z=x==-18?-65:-63;
			p.put(x,1,z,Blocks.STONE_BRICKS);
			p.box(x,2,z,x,3,z,Blocks.OAK_FENCE);
			p.put(x,4,z,Blocks.OCHRE_FROGLIGHT);
			p.put(x,5,z,Blocks.DARK_OAK_SLAB);
		}
	}

	private static void candles(KingdomCanvas c,int x,int count) {
		c.state(x,2,-68,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,count)
				.setValue(BlockStateProperties.LIT,true));
	}

	private static void feast(KingdomLot p) {
		var c=p.c;
		var top=Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=-3;x<=8;x++) {
			if (x==-3 || x==0 || x==4 || x==8) p.put(x,1,-68,Blocks.STRIPPED_OAK_LOG);
			else c.state(x,1,-68,top);
		}
		for (int x:new int[]{-3,-2,-1,1,2,4,5,6,8}) {
			if (x!=1 && x!=6) p.stair(x,1,-69,Blocks.OAK_STAIRS,NORTH);
			if (x!=-1 && x!=2) p.stair(x,1,-67,Blocks.OAK_STAIRS,SOUTH);
		}
		p.put(-3,2,-68,Blocks.POTTED_POPPY);
		p.put(-1,2,-68,Blocks.CARPET.white());
		p.put(1,2,-68,Blocks.FLOWER_POT);
		p.put(2,2,-68,Blocks.CAKE);
		p.put(3,2,-68,Blocks.CARPET.red());
		c.state(6,2,-68,Blocks.CAKE.defaultBlockState().setValue(BlockStateProperties.BITES,4));
		p.put(7,2,-68,Blocks.FLOWER_POT);
		candles(c,-2,2);
		candles(c,0,4);
		candles(c,5,3);
		candles(c,8,1);
		p.put(8,0,-62,Blocks.MOSS_BLOCK);
		p.put(8,1,-62,Blocks.AZALEA_LEAVES);
		p.put(9,1,-63,Blocks.AZALEA_LEAVES);
		p.put(7,1,-62,Blocks.POPPY);
		p.put(9,1,-64,Blocks.SHORT_GRASS);
	}

	// A borrowed piece of the orchard. The wash bench under its boughs catches
	// light from the beams even though the cavern never sees the sun.
	private static void trellis(KingdomLot p) {
		p.box(1,0,-80,8,0,-74,Blocks.MOSS_BLOCK);
		p.box(3,0,-78,5,0,-73,Blocks.COARSE_DIRT);
		p.box(2,0,-78,7,0,-76,Blocks.OAK_PLANKS);
		p.box(1,1,-79,8,1,-79,Blocks.OAK_LEAVES);
		p.put(1,1,-78,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(8,1,-80,Blocks.FLOWERING_AZALEA_LEAVES);
		for (int x:new int[]{1,7}) {
			p.box(x,1,-77,x,5,-77,Blocks.OAK_LOG);
			p.box(x,5,-79,x,5,-75,Blocks.STRIPPED_SPRUCE_WOOD);
			p.corbel(x==1?2:6,4,-77,Blocks.SPRUCE_STAIRS,x==1?WEST:EAST);
			p.hanging(x,4,-75);
		}
		p.box(0,5,-77,8,5,-77,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(1,5,-79,7,5,-79,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(1,5,-75,7,5,-75,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(1,6,-79,5,6,-76,Blocks.OAK_LEAVES);
		p.box(3,6,-77,8,6,-75,Blocks.AZALEA_LEAVES);
		p.box(2,7,-78,4,7,-77,Blocks.AZALEA_LEAVES);
		p.put(4,7,-76,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(6,4,-74,6,6,-74,Blocks.OAK_LEAVES);
		p.put(6,3,-74,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(2,1,-78,6,1,-78,Blocks.SPRUCE_PLANKS);
		p.put(2,2,-78,Blocks.LANTERN);
		p.put(3,1,-78,Blocks.WATER_CAULDRON);
		p.put(4,1,-78,Blocks.CAULDRON);
		p.put(6,1,-78,Blocks.BARREL);
		p.put(6,2,-78,Blocks.POTTED_FERN);
		p.put(2,1,-75,Blocks.MELON);
		p.put(1,1,-74,Blocks.PUMPKIN);
		p.put(7,1,-76,Blocks.FERN);
		p.put(8,1,-75,Blocks.FERN);
		p.put(9,1,-78,Blocks.SHORT_GRASS);
	}
}
