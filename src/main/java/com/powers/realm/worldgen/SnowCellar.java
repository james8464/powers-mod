package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BIRCH_SLAB;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHEST;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.FURNACE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.HANGING_ROOTS;
import static net.minecraft.world.level.block.Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.POTTED_DANDELION;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SNOW;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BUTTON;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** South-facing entrance in a snowbank. The tiled stair drops eleven blocks to the switch. */
final class SnowCellar {
	private SnowCellar() {}

	private static final Block POST=STRIPPED_DARK_OAK_WOOD;
	private static final Block TRIM=CUT_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};

	static void paint(KingdomCanvas raw) {
		if (!raw.near(212,-365,236,-341)) return;
		var c=new KingdomCanvas(2,raw.minX-224,raw.minZ+353,
				(x,y,z,state)->raw.state(x+224,y+26,z-353,state));
		bank(c);
		stair(c);
		// Preserve the rock between the three rooms and the stair.
		var p=new KingdomLot(c,0,0,0);
		c.box(-2,-11,-12,2,-6,-4,DARK_OAK_PLANKS);
		c.box(-1,-10,-11,1,-7,-4,AIR);
		c.box(-1,-11,-11,1,-11,-4,BIRCH_PLANKS);
		c.box(0,-11,-8,0,-11,-6,WOOL.yellow());
		c.box(-1,-11,-7,1,-11,-7,WOOL.yellow());
		p.hanging(0,-7,-10);
		battery(c,p);
		quarters(c,p);
	}

	private static void bank(KingdomCanvas c) {
		for (int x=Math.max(-12,c.minX);x<=Math.min(12,c.minX+15);x++)
			for (int z=Math.max(-12,c.minZ);z<=Math.min(12,c.minZ+15);z++) {
				int a=Math.abs(x);
				var w=RealmLandscape.noise(x+82,z-11,4);
				int h=Math.clamp(12-z+a/3+(int)Math.round(w*1.7),0,4);
				if (a<=1 && z>=10) h=0;
				if (z<=9 && a<=3) h=4;
				if (h>0 && z<=5 && a<10) h+=Math.max(0,(int)Math.round(1.7+w*1.8-.21*Math.hypot(x+3,z+1)));
				c.box(x,0,z,x,h,z,DIRT);
				c.put(x,h,z,GRASS_BLOCK);
				if (z>=10 && a<2) {
					c.put(x,0,z,x==0 && z<12?COARSE_DIRT:SNOW_BLOCK);
					continue;
				}
				c.state(x,h+1,z,SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS,
						Math.clamp(2+(int)(w*4),1,5)));
			}
		// The split trunk and trailing roots mark the south face.
		c.box(-5,4,7,-5,6,7,DARK_OAK_LOG);
		c.box(-5,6,7,-3,6,7,DARK_OAK_LOG);
		c.box(-6,6,6,-4,7,8,DARK_OAK_LEAVES);
		c.box(-5,7,7,-2,7,8,DARK_OAK_LEAVES);
		c.box(-5,8,7,-2,8,7,SNOW);
		c.put(-2,1,10,MOSSY_COBBLESTONE);
		c.put(-2,2,10,MOSS_CARPET);
		c.box(2,1,10,2,2,10,ROOTED_DIRT);
		c.put(2,3,10,SNOW);
		c.box(-1,1,9,1,2,9,AIR);
		c.box(-1,0,9,1,0,9,POLISHED_ANDESITE);
		c.box(-1,3,9,1,3,9,ROOTED_DIRT);
		c.put(-1,2,9,HANGING_ROOTS);
		c.put(1,2,9,HANGING_ROOTS);
	}

	private static void stair(KingdomCanvas c) {
		for (int z=8;z>=-3;z--) {
			int y=Math.min(0,z-7);
			for (int s:SIDES) c.box(2*s,y,z,2*s,y+4,z,(z==8 || z==3 || z==-2)?POST:SPRUCE_PLANKS);
			c.box(-1,y+1,z,1,y+3,z,AIR);
			c.box(-1,y+4,z,1,y+4,z,z==8 || z==3 || z==-2 ? POST : DARK_OAK_PLANKS);
			if (z==8) c.box(-1,0,8,1,0,8,POLISHED_ANDESITE);
			else for (int i=-1;i<=1;i++) c.stair(i,y,z,POLISHED_ANDESITE_STAIRS,Direction.SOUTH);
			if (z==6 || z==0) {
				int side=z==6?-2:2;
				c.put(side,y+1,z,OCHRE_FROGLIGHT);
				c.put(side,y+2,z,TRIM);
			}
		}
	}

	// The gold conductor runs under the floor from the switch to the end rod.
	private static void battery(KingdomCanvas c,KingdomLot p) {
		if (!c.near(1,-12,12,-2)) return;
		c.box(2,-11,-12,12,-5,-2,IRON_BLOCK);
		c.box(3,-10,-11,11,-6,-3,AIR);
		c.box(2,-10,-8,2,-8,-6,AIR);
		// Brass-faced service benches mirror the conductor across the floor.
		for (int z:new int[]{-12,-2}) {
			c.box(6,-10,z,8,-7,z,SMOOTH_STONE);
			c.put(7,-8,z,TRIM);
			for (int x:new int[]{5,9}) {
				c.box(x,-10,z,x,-6,z,POLISHED_ANDESITE);
				c.put(x,-10,z,TRIM);
				c.put(x,-6,z,TRIM);
			}
			int v=z==-12?-11:-3;
			c.box(5,-10,v,9,-10,v,POLISHED_ANDESITE_SLAB);
			c.put(7,-10,v,TRIM);
			c.put(7,-9,v,LANTERN);
		}
		for (int x=3;x<=11;x++) for (int z=-11;z<=-3;z++) {
			int a=Math.abs(x-7), b=Math.abs(z+7);
			Block cell=(a+b==4 || a+b==0)?GOLD_BLOCK:a+b<4?IRON_BLOCK:a==4 && b==4?OCHRE_FROGLIGHT:POLISHED_ANDESITE;
			c.put(x,-11,z,cell);
			if (a+b==3) c.put(x,-5,z,TRIM);
			if (a==4 && b==4) {
				c.box(x,-10,z,x,-6,z,IRON_BARS);
				c.put(x,-8,z,TRIM);
			}
		}
		for (int x:new int[]{4,10}) {
			for (int z:new int[]{-3,-11}) {
				c.put(x,-6,z,TRIM);
				p.hanging(x,-7,z);
			}
		}
		for (int z:new int[]{-5,-9}) {
			c.box(11,-10,z,11,-6,z,TRIM);
			c.put(10,-10,z,HEAVY_WEIGHTED_PRESSURE_PLATE);
			c.put(10,-6,z,IRON_TRAPDOOR);
		}
		c.box(11,-9,-8,11,-7,-6,STAINED_GLASS.yellow());
		c.box(12,-9,-8,12,-7,-6,OCHRE_FROGLIGHT);
		c.put(7,-10,-7,END_ROD);
		c.put(7,-5,-7,GOLD_BLOCK);
		c.state(7,-6,-7,END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN));
		c.put(2,-9,-4,IRON_BLOCK);
		c.state(1,-9,-4,STONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
		c.put(2,-8,-4,TRIM);
		c.put(2,-10,-4,TRIM);
		c.put(2,-7,-7,CHISELED_STONE_BRICKS);
	}

	private static void quarters(KingdomCanvas c,KingdomLot p) {
		if (!c.near(-12,-12,-2,3)) return;
		c.box(-12,-11,-12,-2,-6,3,DARK_OAK_PLANKS);
		c.box(-11,-10,-11,-3,-7,2,AIR);
		c.box(-11,-11,-11,-3,-11,2,BIRCH_PLANKS);
		c.box(-2,-10,-8,-2,-8,-6,AIR);
		c.box(-2,-11,-8,-2,-11,-6,BIRCH_PLANKS);
		for (int z:new int[]{-11,-4,2}) {
			c.box(-11,-7,z,-3,-7,z,POST);
			c.box(-11,-10,z,-11,-7,z,POST);
			c.box(-3,-10,z,-3,-7,z,POST);
		}
		c.box(-11,-10,-4,-7,-8,-4,SPRUCE_PLANKS);
		c.box(-5,-10,-4,-3,-8,-4,BOOKSHELF);
		c.box(-10,-10,-4,-8,-9,-4,BOOKSHELF);
		c.put(-7,-9,-4,STRIPPED_OAK_LOG);
		c.put(-7,-10,-4,BARREL);
		p.hanging(-6,-8,-4);

		// Birch counter, a dry sink, a cupboard over the hearth and a lit breakfast table.
		var east=p.at(-11,-7,3);
		for (int j=-3;j<=2;j++) {
			Block base=switch(j) {
				case -3 -> BARREL;
				case -1,0 -> FURNACE;
				case 1 -> CAULDRON;
				default -> CRAFTING_TABLE;
			};
			east.workstation(j,-10,0,base);
			if (j>=-1 && j<=0) east.corbel(j,-8,0,POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			else east.workstation(j,-7,0,BARREL);
		}
		c.box(-11,-7,-7,-11,-7,-6,POLISHED_ANDESITE);
		p.hanging(-9,-7,-9);
		c.put(-10,-10,-10,BARREL);
		c.put(-10,-9,-10,POTTED_FERN);
		c.put(-7,-10,-8,END_ROD);
		c.box(-8,-9,-8,-6,-9,-8,BIRCH_SLAB);
		c.box(-8,-11,-9,-6,-11,-7,SPRUCE_PLANKS);
		c.box(-9,-10,-11,-7,-10,-11,SPRUCE_PLANKS);
		c.put(-8,-9,-11,CAKE);
		c.put(-7,-9,-11,POTTED_POPPY);
		c.box(-9,-8,-11,-7,-8,-11,DARK_OAK_SLAB);
		c.put(-6,-9,-12,STRIPPED_OAK_WOOD);
		p.stair(-5,-10,-8,DARK_OAK_STAIRS,Direction.EAST);
		p.stair(-7,-10,-6,DARK_OAK_STAIRS,Direction.SOUTH);
		c.box(-5,-10,-11,-4,-9,-11,BOOKSHELF);
		c.put(-4,-8,-11,POTTED_CORNFLOWER);
		c.put(-5,-8,-11,LANTERN);

		// A shared bunk with a shelf for the occupants' keepsakes and a chest at its foot.
		c.box(-10,-10,-1,-5,-10,0,CARPET.yellow());
		OrangeNeighbours.daybed(p,-8,-10,1,WOOL.yellow());
		c.box(-10,-8,2,-6,-8,2,SPRUCE_SLAB);
		c.put(-9,-7,2,POTTED_DANDELION);
		c.put(-7,-7,2,FLOWER_POT);
		p.hanging(-5,-7,-1);
		p.hanging(-10,-7,-2);
		c.box(-3,-10,-2,-3,-10,1,SPRUCE_PLANKS);
		var west=p.at(-3,0,1);
		west.workstation(0,-9,0,CHEST);
		west.workstation(1,-9,0,BARREL);
		c.put(-3,-9,-2,LANTERN);
	}
}
