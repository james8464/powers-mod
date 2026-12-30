package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** The south row, drawn facing local south. Doors swing inward from the street. */
final class OrangeRow {
	private OrangeRow() {}

	private static final int[] SIDES={-1,1};
	private static final Block PLASTER=Blocks.SMOOTH_QUARTZ;
	private static final Block SILL=Blocks.POLISHED_DIORITE;
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RED=Blocks.STRIPPED_ACACIA_WOOD;
	private static final Block CLAY=Blocks.DYED_TERRACOTTA.orange();
	private static final Block CAP=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block MINT=Blocks.STAINED_GLASS_PANE.lime();

	static void paint(KingdomCanvas c,int address) {
		if (!c.near(-10,-12,10,0)) return;
		var p=new KingdomLot(c,0,0,0);
		switch (address) {
			case 0 -> orangery(p);
			case 1 -> apothecary(p);
			case 2 -> bakeCourt(p);
		}
	}

	private static void room(KingdomLot p,int west,int east,int rear,int front,int top) {
		p.box(west,0,rear,east,0,front,Blocks.OAK_PLANKS);
		for (int z:new int[]{rear,front}) {
			p.box(west,1,z,east,1,z,SILL);
			p.box(west,2,z,east,top-1,z,PLASTER);
			p.box(west,top,z,east,top,z,OAK);
		}
		for (int x:new int[]{west,east}) {
			p.box(x,1,rear,x,1,front,SILL);
			p.box(x,2,rear,x,top-1,front,PLASTER);
			p.box(x,top,rear,x,top,front,OAK);
			for (int z:new int[]{rear,front}) {
				p.box(x,2,z,x,top-1,z,Blocks.QUARTZ_PILLAR);
				p.put(x,top,z,RED);
			}
		}
	}

	private static void door(KingdomLot p,int x,int y,int z,Block wood) {
		var state=wood.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH);
		p.c.state(x,y,z,state);
		p.c.state(x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	private static void threshold(KingdomLot p,Block jamb,Block wood) {
		p.box(-1,0,0,1,0,0,Blocks.POLISHED_ANDESITE);
		p.box(0,0,-3,0,0,0,Blocks.SMOOTH_STONE);
		p.box(0,1,-1,0,2,-1,Blocks.AIR);
		p.box(-1,1,0,1,3,0,jamb);
		door(p,0,1,0,wood);
		p.put(0,3,0,Blocks.CHISELED_RED_SANDSTONE);
	}

	private static void light(KingdomLot p,int x,int beamY,int z) {
		p.put(x,beamY-1,z,Blocks.IRON_CHAIN);
		p.hanging(x,beamY-2,z);
	}

	private static void window(KingdomLot wall,int y,Block pane) {
		for (int u=-1;u<=1;u++) {
			wall.across(u,y,0,Blocks.GLASS_PANE);
			wall.across(u,y+1,0,pane);
			wall.put(u,y-1,1,Blocks.POLISHED_DIORITE_SLAB);
			wall.corbel(u,y+2,1,Blocks.ACACIA_STAIRS,Direction.NORTH);
		}
		for (int s:SIDES) for (int h=y;h<=y+1;h++) wall.shutter(s*2,h,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void berth(KingdomLot p,int x,int y,int z,Block bed) {
		var state=bed.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		p.c.state(x,y,z,state.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(x,y,z+1,state.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(x+1,y,z,Blocks.SPRUCE_PLANKS);
		p.put(x+1,y+1,z,Blocks.LANTERN);
	}

	private static void orangery(KingdomLot p) {
		room(p,-5,5,-11,-1,5);
		OrangeShopfronts.gable(p,0,5,-1,5);
		for (int s:SIDES) {
			p.box(s*5,1,-7,s*5,3,-5,Blocks.AIR);
			p.box(s*5,4,-7,s*5,4,-5,RED);
			sideWing(p,s);
		}
		threshold(p,CLAY,Blocks.DARK_OAK_DOOR);
		OrangeShopfronts.citrus(p);
		p.box(-4,5,-6,4,5,-6,OAK);
		for (int x:new int[]{-4,4}) {
			p.corbel(x,4,-6,Blocks.DARK_OAK_STAIRS,x<0?Direction.WEST:Direction.EAST);
			p.box(x,5,-10,x,5,-2,OAK);
		}
		light(p,0,5,-6);
		for (int z:new int[]{-1,-11}) {
			for (int x=-3;x<=3;x++) {
				int top=9-Math.abs(x);
				p.box(x,6,z,x,top,z,Blocks.STAINED_GLASS.orange());
				p.put(x,top,z,Blocks.STAINED_GLASS.yellow());
			}
			p.put(0,7,z,Blocks.OCHRE_FROGLIGHT);
		}
		window(p.at(2,-11,2),2,Blocks.STAINED_GLASS_PANE.yellow());
		p.box(-4,1,-10,-2,1,-10,Blocks.BRICKS);
		p.box(-3,2,-10,-3,11,-10,Blocks.BRICKS);
		p.put(-3,12,-10,Blocks.BRICK_SLAB);
		p.workstation(-3,1,-10,Blocks.SMOKER);
		p.put(-2,2,-10,Blocks.POTTED_FERN);
		for (int x=-4;x<=-2;x++) p.corbel(x,3,-9,Blocks.BRICK_STAIRS,Direction.NORTH);
		p.put(-4,4,-9,Blocks.FLOWER_POT);
		p.put(-3,4,-9,Blocks.CHISELED_RED_SANDSTONE);
		p.workstation(-1,1,-10,Blocks.BARREL);
		p.put(0,1,-10,Blocks.SPRUCE_PLANKS);
		p.put(0,2,-10,Blocks.CARPET.white());
		// A fired-clay orange on the shared wall, visible from both the table and the glasshouse.
		p.box(5,2,-10,5,3,-8,CLAY);
		p.put(5,3,-10,Blocks.DYED_TERRACOTTA.yellow());
		p.put(5,4,-9,Blocks.DYED_TERRACOTTA.green());
		p.put(5,4,-8,Blocks.DYED_TERRACOTTA.lime());
		p.box(4,1,-10,4,1,-8,Blocks.SPRUCE_SLAB);
		p.box(1,1,-10,3,1,-10,Blocks.SPRUCE_PLANKS);
		p.workstation(1,1,-10,Blocks.BARREL);
		p.put(2,2,-10,Blocks.POTTED_ORANGE_TULIP);
		p.put(3,1,-10,Blocks.WATER_CAULDRON);
		p.box(-2,1,-4,-2,1,-3,Blocks.ACACIA_PLANKS);
		p.put(-2,2,-3,Blocks.POTTED_DANDELION);
		p.stair(-3,1,-4,Blocks.OAK_STAIRS,Direction.WEST);
		p.stair(-1,1,-4,Blocks.OAK_STAIRS,Direction.EAST);
		p.box(1,1,-7,3,1,-5,Blocks.CARPET.yellow());
		p.box(1,1,-6,3,1,-6,Blocks.CARPET.orange());
		for (int z:new int[]{-8,-4}) p.put(2,1,z,Blocks.CARPET.white());
		berth(p,-8,1,-9,Blocks.BED.yellow());
		p.box(-8,3,-9,-7,3,-9,Blocks.OAK_SLAB);
		p.box(-8,1,-7,-7,1,-6,Blocks.CARPET.white());
		p.box(-8,1,-3,-6,2,-3,Blocks.BOOKSHELF);
		p.put(-7,3,-3,Blocks.POTTED_CORNFLOWER);
		p.put(-6,4,-3,Blocks.IRON_CHAIN);
		p.hanging(-6,3,-3);
		p.box(-6,5,-3,-6,6,-3,RED);
		p.put(7,1,-3,Blocks.ACACIA_PLANKS);
		p.put(6,2,-3,Blocks.POTTED_AZALEA);
		p.put(7,2,-3,Blocks.FLOWER_POT);
		p.at(6,-3,2).workstation(0,1,0,Blocks.BARREL);
		p.put(0,4,-10,OAK);
		p.corbel(-1,4,-10,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.corbel(1,4,-10,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.workstation(0,3,-10,Blocks.SPRUCE_SHELF);
	}

	// The west wing is roofed in acacia. To the east the same rafters hold glass.
	private static void sideWing(KingdomLot p,int s) {
		p.box(s*6,0,-10,s*9,0,-2,s<0?Blocks.SPRUCE_PLANKS:Blocks.POLISHED_ANDESITE);
		for (int i=6;i<=10;i++) {
			int x=i*s,top=14-i;
			for (int z:new int[]{-10,-2}) if (i<10) {
				p.put(x,1,z,SILL);
				p.box(x,2,z,x,top-1,z,i==7 || s>0 && i<9?Blocks.GLASS:PLASTER);
			}
			for (int z=-11;z<=-1;z++) {
				if (s>0 && i<10 && z>-10 && z<-2 && z!=-6) {
					p.put(x,top,z,Blocks.GLASS);
					p.put(x,top-1,z,Blocks.GLASS);
				} else {
					p.put(x,top-1,z,s>0?CAP:OAK);
					p.stair(x,top,z,s>0?Blocks.CUT_COPPER_STAIRS.waxed().unaffected():Blocks.ACACIA_STAIRS,
							s>0?Direction.WEST:Direction.EAST);
				}
			}
		}
		p.box(s*9,1,-10,s*9,1,-2,SILL);
		p.box(s*9,2,-9,s*9,4,-3,s>0?Blocks.GLASS:PLASTER);
		if (s<0) {
			window(p.at(-9,-6,1),2,Blocks.STAINED_GLASS_PANE.yellow());
			return;
		}
		for (int z:new int[]{-10,-6,-2}) p.box(9,2,z,9,4,z,CAP);
		for (int z:new int[]{-8,-4}) {
			p.put(8,1,z,CLAY);
			p.put(8,2,z,Blocks.OAK_FENCE);
			p.box(8,3,z-1,8,4,z+1,Blocks.AZALEA_LEAVES);
			p.put(7,4,z,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(8,3,z+1,Blocks.SHROOMLIGHT);
		}
		p.put(8,1,-6,Blocks.COMPOSTER);
		p.put(6,1,-9,Blocks.WATER_CAULDRON);
	}

	private static void apothecary(KingdomLot p) {
		room(p,-9,9,-11,-1,6);
		threshold(p,Blocks.CUT_RED_SANDSTONE,Blocks.SPRUCE_DOOR);
		p.box(-8,6,-10,8,6,-2,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			window(p.at(s*9,-5,s>0?3:1),2,MINT);
			window(p.at(s*5,-11,2),2,MINT);
			p.box(s*9,7,-11,s*9,10,s>0?-3:-1,PLASTER);
			p.box(s*9,11,-11,s*9,11,s>0?-3:-1,OAK);
			window(p.at(s*9,-6,s>0?3:1),8,MINT);
		}
		p.box(-9,7,-11,9,10,-11,PLASTER);
		p.box(-9,11,-11,9,11,-11,OAK);
		for (int s:SIDES) window(p.at(s*5,-11,2),8,MINT);
		p.box(-9,7,-1,0,11,-1,PLASTER);
		p.box(0,7,-3,0,11,-1,Blocks.QUARTZ_PILLAR);
		p.box(1,7,-3,9,10,-3,PLASTER);
		p.box(0,11,-3,9,11,-3,RED);
		OrangeShopfronts.gable(p,-5,4,-1,11);
		// The eastern roof turns through ninety degrees and stops short of the balcony.
		for (int z=-12;z<=-2;z++) {
			int y=14-Math.abs(z+7)/2;
			for (int x=0;x<=10;x++) {
				if (x<10 && z>-12 && z<-2) p.box(x,11,z,x,y-1,z,x==9?PLASTER:Blocks.BIRCH_PLANKS);
				p.put(x,y-1,z,RED);
				p.put(x,y,z,z%2==0?Blocks.SMOOTH_RED_SANDSTONE_SLAB:CLAY);
			}
		}
		p.box(-1,11,-11,-1,12,-3,PLASTER);
		p.box(-1,13,-11,-1,13,-3,RED);
		OrangeShopfronts.dispensary(p);
		readingPorch(p);

		// A herb counter under the front window and small drawers beneath the stair.
		for (int x:new int[]{-8,-2,6}) p.box(x,5,-10,x,5,-2,OAK);
		p.box(-8,5,-6,-2,5,-6,RED);
		for (int x:new int[]{-8,-2}) {
			p.box(x,2,-2,x,4,-2,OAK);
			p.corbel(x,4,-3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		}
		p.box(-6,4,-6,-5,4,-6,Blocks.SPRUCE_SLAB);
		for (int x:new int[]{-7,-4}) p.put(x,4,-6,Blocks.SPRUCE_PLANKS);
		p.put(-7,3,-6,Blocks.HANGING_ROOTS);
		p.put(-4,3,-6,Blocks.HANGING_ROOTS);
		p.box(-8,1,-2,-2,1,-2,Blocks.SPRUCE_PLANKS);
		p.put(-7,2,-2,Blocks.POTTED_RED_MUSHROOM);
		p.put(-5,2,-2,Blocks.POTTED_FERN);
		p.put(-4,2,-2,Blocks.POTTED_BROWN_MUSHROOM);
		p.box(-7,1,-6,-3,1,-6,OAK);
		p.put(-6,2,-6,Blocks.BREWING_STAND);
		p.put(-4,2,-6,Blocks.FLOWER_POT);
		p.put(-3,2,-6,Blocks.LANTERN);
		p.put(-8,1,-6,Blocks.WATER_CAULDRON);
		p.box(-8,1,-10,-7,4,-10,Blocks.BOOKSHELF);
		p.put(-6,1,-10,Blocks.CRAFTING_TABLE);
		for (int x=-5;x<=-3;x++) {
			p.workstation(x,1,-10,Blocks.BARREL);
			p.corbel(x,3,-10,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		p.put(-5,2,-10,Blocks.POTTED_CACTUS);
		p.put(-3,2,-10,Blocks.POTTED_FERN);
		p.put(-5,4,-10,Blocks.POTTED_ALLIUM);
		p.put(-4,4,-10,Blocks.POTTED_CORNFLOWER);
		p.put(-3,4,-10,Blocks.FLOWER_POT);
		p.box(-8,1,-5,-7,1,-4,Blocks.CARPET.green());
		p.box(-8,1,-4,-7,1,-4,Blocks.CARPET.lime());
		p.box(8,1,-9,8,2,-7,Blocks.BOOKSHELF);
		p.put(8,3,-8,Blocks.POTTED_RED_TULIP);
		p.at(8,-9,1).workstation(0,2,0,Blocks.BIRCH_SHELF);
		p.box(8,4,-9,8,4,-7,Blocks.ACACIA_SLAB);
		p.box(-7,11,-8,-1,11,-8,OAK);
		p.box(-5,11,-10,-5,11,-2,OAK);
		p.box(-5,12,-5,-5,15,-5,RED);
		p.box(3,1,-2,6,1,-2,Blocks.SPRUCE_PLANKS);
		p.put(3,2,-2,Blocks.POTTED_DANDELION);
		p.put(6,2,-2,Blocks.POTTED_WHITE_TULIP);
		for (int x:new int[]{-5,3}) light(p,x,6,-4);
		p.box(-1,6,-9,2,6,-8,Blocks.AIR);
		for (int z=-9;z<=-8;z++) for (int i=1;i<=6;i++) {
			int x=5-i;
			if (i>1) p.box(x,1,z,x,i-1,z,Blocks.SPRUCE_PLANKS);
			if (i>2 && z==-8) p.workstation(x,1,z,Blocks.BARREL);
			p.stair(x,i,z,Blocks.OAK_STAIRS,Direction.WEST);
		}
		for (int x=-1;x<=3;x++) {
			p.across(x,7,-7,Blocks.DARK_OAK_FENCE);
			p.across(x,7,-10,Blocks.DARK_OAK_FENCE);
		}
		p.box(3,7,-9,3,7,-8,Blocks.BOOKSHELF);
		p.put(3,8,-9,Blocks.LANTERN);
		p.box(-8,7,-3,-8,10,-2,Blocks.BOOKSHELF);
		p.box(-7,7,-6,-4,7,-4,Blocks.CARPET.lime());
		p.box(-8,11,-5,-1,11,-5,OAK);
		light(p,-6,11,-5);
		berth(p,7,7,-10,Blocks.BED.lime());
		// The last shelf at the stair rail doubles as a window seat under the green light.
		p.put(4,7,-10,Blocks.BOOKSHELF);
		p.put(4,8,-10,Blocks.POTTED_FERN);
		p.workstation(5,7,-10,Blocks.BARREL);
		p.stair(6,7,-10,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.box(8,7,-8,8,10,-8,Blocks.BOOKSHELF);
		p.at(8,-8,1).workstation(0,9,0,Blocks.CHISELED_BOOKSHELF);
		p.box(7,10,-10,8,10,-9,Blocks.SPRUCE_SLAB);
		p.box(5,7,-9,6,7,-8,Blocks.CARPET.lime());
		p.box(5,7,-7,7,7,-7,Blocks.CARPET.white());
		p.put(7,7,-8,Blocks.CARPET.lime());
		p.box(-6,7,-10,-4,7,-10,Blocks.OAK_PLANKS);
		p.put(-6,8,-10,Blocks.POTTED_WHITE_TULIP);
		p.stair(-5,7,-9,Blocks.OAK_STAIRS,Direction.SOUTH);
		p.box(6,7,-4,8,7,-4,Blocks.OAK_PLANKS);
		p.at(7,-4,2).workstation(0,7,0,Blocks.LECTERN);
		p.put(8,8,-4,Blocks.LANTERN);
	}

	private static void readingPorch(KingdomLot p) {
		p.box(0,6,-2,9,6,0,Blocks.ACACIA_PLANKS);
		for (int x:new int[]{1,9}) {
			p.box(x,1,0,x,5,0,Blocks.QUARTZ_PILLAR);
			p.corbel(x,5,-1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.put(x,7,0,CAP);
			for (int z=-2;z<=-1;z++) p.at(x,z,1).across(0,7,0,Blocks.DARK_OAK_FENCE);
		}
		for (int x=2;x<=8;x++) p.across(x,7,0,Blocks.DARK_OAK_FENCE);
		door(p,4,7,-3,Blocks.SPRUCE_DOOR);
		p.box(3,9,-3,5,9,-3,Blocks.STAINED_GLASS.lime());
		for (int x:new int[]{2,6,7,8}) {
			p.across(x,8,-3,MINT);
			p.across(x,9,-3,MINT);
		}
		p.stair(7,7,-1,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.put(8,7,-2,Blocks.BOOKSHELF);
		p.put(8,8,-2,Blocks.POTTED_FERN);
		p.put(6,7,-1,Blocks.OAK_SLAB);
		OrangeShopfronts.canopy(p);
	}

	// The ovens and dining room have separate roofs. Dough can be carried across the
	// sheltered yard without going out onto the street. Each hatch has a walk-through beside it.
	private static void bakeCourt(KingdomLot p) {
		p.box(-2,0,-11,2,0,-1,Blocks.STONE_BRICKS);
		p.box(-1,0,-9,1,0,-1,Blocks.POLISHED_ANDESITE);
		p.box(-2,1,-11,2,5,-11,Blocks.BRICKS);
		window(p.at(0,-11,2),2,Blocks.STAINED_GLASS_PANE.orange());
		for (int s:SIDES) {
			int centre=s*6,inner=s*3,front=s<0?-1:-2;
			room(p,centre-3,centre+3,-11,front,5);
			OrangeShopfronts.gable(p,centre,3,front,5);
			OrangeShopfronts.bay(p,centre,front,Blocks.STAINED_GLASS_PANE.yellow());
			window(p.at(centre,-11,2),2,Blocks.STAINED_GLASS_PANE.orange());
			window(p.at(9*s,-6,s>0?3:1),2,Blocks.STAINED_GLASS_PANE.orange());
			for (int z:new int[]{-11,front}) {
				p.box(centre-1,6,z,centre+1,7,z,Blocks.STAINED_GLASS.yellow());
				p.put(centre,7,z,Blocks.OCHRE_FROGLIGHT);
				p.put(centre,8,z,Blocks.CHISELED_RED_SANDSTONE);
				for (int x:new int[]{centre-3,centre+3}) p.box(x,1,z,x,5,z,OAK);
			}
			p.box(inner,1,-8,inner,3,-7,Blocks.AIR);
			p.box(inner,2,-5,inner,3,-3,Blocks.AIR);
			p.box(inner,1,-5,inner,1,-3,Blocks.SPRUCE_PLANKS);
			for (int z:new int[]{-9,-6,-2}) p.box(inner,1,z,inner,4,z,RED);
			p.box(inner,4,-9,inner,4,-2,OAK);
			p.box(centre-2,5,-6,centre+2,5,-6,OAK);
			p.hanging(centre,4,-6);
		}
		threshold(p,Blocks.BRICKS,Blocks.ACACIA_DOOR);
		p.box(-2,4,0,2,4,0,OAK);
		for (int s:SIDES) {
			p.box(s*2,1,0,s*2,3,0,Blocks.CUT_RED_SANDSTONE);
			p.put(s*2,2,0,Blocks.OCHRE_FROGLIGHT);
			p.put(s*2,1,-1,Blocks.POLISHED_ANDESITE);
		}
		// Bands of glass between the red canvas awnings light the kneading bench below.
		for (int z=-11;z<=0;z++) {
			boolean rafter=z==-11 || z==-6 || z==0;
			for (int x=-2;x<=2;x++) {
				int y=7-Math.abs(x);
				Block cloth=z%3==0?Blocks.GLASS:x==0?Blocks.WOOL.white():Blocks.WOOL.orange();
				p.put(x,y-1,z,rafter?OAK:cloth);
				p.put(x,y,z,rafter?RED:cloth);
			}
		}
		light(p,0,6,-6);
		p.box(-2,1,-10,2,1,-10,Blocks.OAK_PLANKS);
		p.put(-2,2,-10,Blocks.FLOWER_POT);
		p.put(2,2,-10,Blocks.POTTED_FERN);
		p.workstation(-1,1,-10,Blocks.CRAFTING_TABLE);
		p.put(1,2,-10,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(3,2,-4,Blocks.CAKE);
		for (int s:SIDES) {
			p.workstation(s*2,3,-10,Blocks.BARREL);
			p.corbel(s*2,4,-10,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(s,1,-8,Blocks.CARPET.orange());
		}
		p.put(0,1,-8,Blocks.CARPET.white());
		p.put(0,2,-10,Blocks.CARPET.white());
		p.put(-3,2,-4,Blocks.OAK_PRESSURE_PLATE);

		p.box(-8,1,-10,-4,3,-10,Blocks.BRICKS);
		for (int x:new int[]{-8,-5}) {
			p.workstation(x,1,-10,x==-8?Blocks.FURNACE:Blocks.SMOKER);
			p.box(x,4,-10,x,x==-8?10:12,-10,Blocks.BRICKS);
		}
		p.workstation(-7,1,-10,Blocks.BARREL);
		for (int x=-8;x<=-5;x++) p.corbel(x,3,-9,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.put(-7,4,-9,Blocks.FLOWER_POT);
		p.put(-6,4,-9,Blocks.POTTED_RED_MUSHROOM);
		p.at(-8,-5,3).workstation(0,1,0,Blocks.BARREL);
		p.put(-8,2,-5,Blocks.CARPET.white());
		p.box(-8,1,-3,-8,2,-2,Blocks.HAY_BLOCK);
		p.put(-8,1,-4,Blocks.WATER_CAULDRON);
		p.box(-6,1,-5,-6,1,-3,Blocks.BIRCH_PLANKS);
		p.put(-6,2,-5,Blocks.CAKE);
		p.put(-6,2,-4,Blocks.CARPET.white());
		p.put(-6,2,-3,Blocks.FLOWER_POT);
		p.workstation(-4,1,-2,Blocks.BARREL);
		p.put(-4,2,-2,Blocks.LANTERN);

		p.box(5,1,-6,7,1,-6,Blocks.DARK_OAK_PLANKS);
		p.put(6,2,-6,Blocks.POTTED_POPPY);
		for (int x:new int[]{5,7}) {
			p.put(x,2,-6,Blocks.OAK_PRESSURE_PLATE);
			p.stair(x,1,-7,Blocks.OAK_STAIRS,Direction.NORTH);
			p.stair(x,1,-5,Blocks.OAK_STAIRS,Direction.SOUTH);
		}
		p.box(4,1,-10,4,3,-9,Blocks.BOOKSHELF);
		berth(p,7,1,-10,Blocks.BED.orange());
		p.box(5,1,-9,6,1,-8,Blocks.CARPET.orange());
		p.box(7,3,-10,8,3,-10,Blocks.OAK_SLAB);
		OrangeShopfronts.bakery(p);
		p.box(-8,0,-9,-4,0,-7,Blocks.POLISHED_ANDESITE);
		p.box(-7,0,-8,-5,0,-7,Blocks.SMOOTH_STONE);
		for (int x:new int[]{-8,-5}) {
			p.put(x,2,-10,Blocks.CHISELED_TUFF_BRICKS);
			p.corbel(x,4,-9,Blocks.BRICK_STAIRS,Direction.NORTH);
			p.box(x,5,-9,x,6,-9,Blocks.BRICKS);
		}
		p.box(-7,2,-10,-6,2,-10,Blocks.MUD_BRICKS);
		p.workstation(-6,1,-10,Blocks.SMOKER);
		p.box(4,4,-10,8,4,-10,Blocks.SPRUCE_PLANKS);
		p.box(4,4,-9,4,4,-7,Blocks.DARK_OAK_SLAB);
		p.box(8,4,-9,8,4,-7,Blocks.DARK_OAK_SLAB);
		p.box(5,1,-3,7,1,-3,Blocks.SPRUCE_PLANKS);
		p.put(5,2,-3,Blocks.POTTED_WHITE_TULIP);
		p.put(6,2,-3,Blocks.CARPET.orange());
		p.at(7,-3,2).workstation(0,1,0,Blocks.BARREL);
		p.put(7,2,-3,Blocks.FLOWER_POT);
	}
}
