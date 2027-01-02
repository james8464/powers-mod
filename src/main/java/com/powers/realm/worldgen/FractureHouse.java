package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The supper room snapped along the east wall. The runner continues over both broken ends. */
final class FractureHouse {
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD, POST=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block SNOW=Blocks.SNOW_BLOCK, WHITE=Blocks.SMOOTH_QUARTZ, ICE=Blocks.PACKED_ICE;
	private static final Block AURORA=Blocks.STAINED_GLASS.lightBlue(), SKY=Blocks.WOOL.lightBlue();
	private static final int[] SIDES={-1,1};
	// Half section through the snow hood, measured out from the ridge.
	private static final int[] ARCH={168,168,167,166,164,163,162,161,161,160,160,159};

	private FractureHouse() {}

	static void paint(KingdomCanvas c) {
		if (c.index!=5 || !c.near(-14,-29,14,-5)) return;
		for (int z=Math.max(c.minZ,-29);z<=Math.min(c.minZ+15,-5);z++) {
			int d=z+17;
			for (int x=Math.max(c.minX,-14);x<=Math.min(c.minX+15,14);x++) {
				int r=Math.abs(x), along=Math.abs(d);
				// A long blue blade carries the west hearth. The thin east leaf has peeled away.
				double split=noise(x,z,4)*1.7+noise(x-48,z,2);
				int keel=(int)Math.round(19-Math.abs(x+3+d*.24)*1.5-along*.94+split);
				int spur=(int)Math.round(14-Math.abs(x-6)*2-Math.abs(d-5)*1.7+split);
				int depth=Math.max(keel,spur);
				if (depth>0) ice(c,x,z,depth);
				int edge=along<=8?9:along==9?8:along==10?6:along==11?4:2;
				if (x>5 && d<3 && d> -6) edge=6+Math.abs(d+1)/2;
				if (r<=edge) {
					boolean border=r==edge || along==9 || d==4 || d== -5;
					c.put(x,153,z,border?BEAM:POST);
					c.put(x,154,z,border?Blocks.DARK_OAK_PLANKS:Blocks.SPRUCE_PLANKS);
					if (r<=1) c.put(x,154,z,r==1 && along%5==0?Blocks.WOOL.white():SKY);
					else if (r==2 && along<9) c.put(x,154,z,along==4?Blocks.SEA_LANTERN:Blocks.BIRCH_PLANKS);
				}
				if (r<=11 && along<=10 && !(x>1 && d<5 && d> -7 && x>3+Math.abs(d+1)+(z&1)))
					hood(c,x,z,ARCH[r],along==10);
			}
		}
		for (int z:new int[]{-26,-22,-13,-8}) frame(c,z);
		entrance(c);
		library(c);
		supper(c);
	}

	private static void ice(KingdomCanvas c,int x,int z,int depth) {
		int foot=153-depth;
		c.box(x,foot,z,x,152,z,ICE);
		c.put(x,foot,z,Blocks.BLUE_ICE);
		if (depth<4) return;
		int seam=150-Math.floorMod(x+z/2,5);
		if (seam>foot) c.box(x,seam,z,x,seam+1,z,Blocks.BLUE_ICE);
		c.put(x,152,z,depth>9?Blocks.ANDESITE:Blocks.CALCITE);
	}

	private static void hood(KingdomCanvas c,int x,int z,int h,boolean verge) {
		int r=Math.abs(x);
		boolean beam=verge || z== -22 || z== -13;
		c.put(x,h-1,z,beam?BEAM:r<2?AURORA:ICE);
		c.put(x,h,z,verge?POST:r==0?AURORA:SNOW);
		if (r==4 || r==2 || r==3) c.put(x,h+1,z,verge?BEAM:SNOW);
		if (r==11 || r==0) c.put(x,h+1,z,Blocks.SMOOTH_QUARTZ_SLAB);
		if (r==11 && z%3!=0) c.box(x,h-1-Math.floorMod(z,4),z,x,h-1,z,ICE);
	}

	private static void frame(KingdomCanvas c,int z) {
		for (int s:SIDES) {
			int x=s*8;
			c.box(x,151,z,x,160,z,BEAM);
			c.put(x,154,z,Blocks.CHISELED_STONE_BRICKS);
			c.box(x,159,z,5*s,159,z,POST);
			c.line(x,156,z,5*s,159,z,BEAM);
			c.line(5*s,160,z,s,165,z,BEAM);
			c.box(s,164,z,s,166,z,POST);
			c.box(x,153,z,6*s,153,z,BEAM);
		}
		c.box(-7,160,z,7,160,z,BEAM);
		c.box(-2,161,z,2,161,z,POST);
		c.put(0,159,z,Blocks.IRON_CHAIN);
		c.state(0,158,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void entrance(KingdomCanvas c) {
		for (int s:SIDES) {
			c.box(s*3,154,-8,s*3,160,-8,POST);
			c.box(s*4,155,-8,s*7,155,-8,BEAM);
			c.box(s*4,156,-8,s*7,159,-8,AURORA);
			c.box(s*6,156,-8,s*6,159,-8,POST);
			c.box(s*3,158,-7,s*3,159,-7,BEAM);
			c.put(s*3,157,-7,Blocks.SEA_LANTERN);
			c.put(s*3,156,-7,Blocks.DARK_OAK_SLAB);
			c.box(7*s,155,-26,7*s,158,-26,Blocks.BOOKSHELF);
		}
		for (int x=-5;x<=5;x++) {
			int r=Math.abs(x);
			c.box(x,161,-8,x,ARCH[r]-2,-8, r==0 || r==4?POST:AURORA);
			if (r<3) c.put(x,164-r,-8,Blocks.SEA_LANTERN);
			c.put(x,160,-7,Blocks.DARK_OAK_SLAB);
		}
	}

	private static void library(KingdomCanvas c) {
		c.box(-8,155,-25,-8,159,-9,POST);
		c.box(-8,156,-20,-8,158,-15,AURORA);
		c.box(-8,156,-18,-8,158,-18,BEAM);
		c.box(-7,155,-20,-7,155,-15,Blocks.SPRUCE_SLAB);
		for (int z:new int[]{-25,-14}) {
			c.box(-7,155,z,-7,158,z+3,Blocks.BOOKSHELF);
			c.box(-7,159,z,-7,159,z+3,Blocks.SPRUCE_SLAB);
		}
		c.box(-9,154,-20,-9,155,-15,BEAM);
		c.box(-10,156,-20,-9,156,-15,SNOW);
		c.box(-10,157,-20,-10,157,-15,Blocks.SMOOTH_QUARTZ_SLAB);
		c.box(8,155,-12,8,158,-9,POST);
		c.box(8,156,-11,8,157,-10,Blocks.BOOKSHELF);
		c.box(8,155,-25,8,158,-23,Blocks.BOOKSHELF);
	}

	private static void supper(KingdomCanvas c) {
		// The table has become two halves on opposite sides of the blue runner.
		for (int s:SIDES) {
			int x=s*4;
			c.box(x,155,-20,x,155,-15,WHITE);
			c.box(x,156,-20,x,156,-15,Blocks.SMOOTH_QUARTZ_SLAB);
			c.put(x,156,-19,Blocks.SEA_LANTERN);
			for (int z:new int[]{-19,-18,-16})
				c.stair(s*6,155,z,Blocks.SMOOTH_QUARTZ_STAIRS,s<0?Direction.WEST:Direction.EAST);
			c.stair(x,155,-21,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			c.stair(x,155,-14,Blocks.QUARTZ_STAIRS,Direction.SOUTH);
			c.box(x,157,-19,x,159,-19,Blocks.IRON_CHAIN);
			c.box(x,160,-21,x,160,-14,POST);
		}
	}
}
