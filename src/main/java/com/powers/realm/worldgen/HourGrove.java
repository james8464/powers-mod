package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** An old passage worn through the bottom of a stone wheel. The pin on
 * the right still carries the chain, the matching weight lies in the grass. */
final class HourGrove {
	// Half sections from the buried spring to the keystone. The central
	// five blocks stay open even where the ring sinks into the ground.
	private static final int[] OUT={6,7,8,9,9,10,10,10,10,10,10,10,10,9,9,8,7,6,5,3};
	private static final int[] IN={3,3,4,5,6,7,7,8,8,8,8,8,8,7,6,5,4,2,0,0};
	private static final Block PIN=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block CHAIN=Blocks.COPPER_CHAIN.waxed().exposed();

	private HourGrove() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-16,-9,16,18)) return;
		paving(c);
		if (c.near(-12,-4,12,4)) {
			ring(c);
			hips(c);
			crown(c);
		}
		if (c.near(-9,4,-5,8)) casework(c);
		c.put(7,0,5,Blocks.CHISELED_QUARTZ_BLOCK);
		c.state(7,1,5,Blocks.ENDER_CHEST.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		c.put(7,2,5,Blocks.AIR);
		fragments(c);
	}

	private static void ring(KingdomCanvas c) {
		for (int i=0;i<OUT.length;i++) {
			int y=i+1;
			for (int x=-OUT[i];x<=OUT[i];x++) {
				int a=Math.abs(x);
				if (a<IN[i]) continue;
				c.put(x,y,0,a==IN[i]?Blocks.POLISHED_DEEPSLATE:Blocks.DEEPSLATE_BRICKS);
				// A pale inclusion crosses the eastern shoulder. On the west
				// only a short section is exposed beneath the slipped facing.
				int vein=y+x/3;
				Block stone=vein==16?Blocks.DIORITE:vein==15||vein==17?Blocks.ANDESITE:
						a==OUT[i]?Blocks.COBBLED_DEEPSLATE:Blocks.DEEPSLATE_BRICKS;
				c.put(x,y,-1,stone);
				if (x==-10 && y>=8 && y<=10 || x==5 && y==19) continue;
				if (x<0 && y>=7 && y<=10) stone=Blocks.TUFF;
				if (x+y==6 || x-y==2 || x==-2 && y>=18) stone=Blocks.CRACKED_DEEPSLATE_BRICKS;
				c.put(x,y,1,stone);
			}
		}
		// Broken outer moulding. The last stones on the right have slid
		// forward and caught on the bronze bearing.
		for (int s:new int[]{-1,1}) {
			Direction inward=s<0?EAST:WEST;
			c.stair(s*10,14,0,Blocks.COBBLED_DEEPSLATE_STAIRS,inward);
			c.stair(s*9,16,-1,Blocks.DEEPSLATE_BRICK_STAIRS,inward);
			c.stair(s*8,17,0,Blocks.DEEPSLATE_BRICK_STAIRS,inward);
			c.stair(s*7,18,1,Blocks.ANDESITE_STAIRS,inward);
			c.stair(s*4,20,0,Blocks.COBBLED_DEEPSLATE_STAIRS,inward);
			c.box(s*9,10,2,s*9,12,2,Blocks.POLISHED_DEEPSLATE);
			c.put(s*9,11,2,PIN);
			c.put(s*9,13,2,Blocks.DEEPSLATE_BRICK_SLAB);
		}
		c.box(7,14,2,8,14,2,Blocks.ANDESITE);
		c.stair(8,15,2,Blocks.ANDESITE_STAIRS,WEST);
		c.box(6,15,2,6,16,2,Blocks.DEEPSLATE_BRICKS);
		c.put(6,15,3,PIN);
		c.box(6,7,3,6,14,3,CHAIN);
		c.put(6,6,3,Blocks.IRON_CHAIN);
		c.put(6,5,3,CHAIN);
	}

	private static void hips(KingdomCanvas c) {
		for (int s:new int[]{-1,1}) {
			c.box(3*s,0,-2,9*s,0,2,Blocks.NETHER_BRICKS);
			c.box(s*5,1,-1,s*8,2,1,Blocks.RED_NETHER_BRICKS);
			c.box(s*7,3,-1,s*8,3,1,Blocks.CRACKED_NETHER_BRICKS);
			for (int a=4;a<=9;a++) {
				int x=a*s;
				int h=a<6?1:a<8?2:1;
				c.stair(x,h,-2,Blocks.RED_NETHER_BRICK_STAIRS,SOUTH);
				if (h>1) c.put(x,1,-2,Blocks.NETHER_BRICKS);
				if (x==5 || x==-9) continue;
				c.put(x,1,2,Blocks.RED_NETHER_BRICKS);
				c.stair(x,h+1,2,Blocks.RED_NETHER_BRICK_STAIRS,NORTH);
				if (h>1) c.put(x,2,2,Blocks.NETHER_BRICKS);
				if (x!=-4 && x!=8) c.stair(x,1,3,Blocks.RED_NETHER_BRICK_STAIRS,NORTH);
			}
			c.put(3*s,1,2,Blocks.RED_NETHER_BRICK_SLAB);
			c.put(9*s,1,0,Blocks.MOSSY_COBBLESTONE);
			c.put(10*s,1,0,Blocks.MOSSY_COBBLESTONE_SLAB);
		}
		c.put(5,1,2,Blocks.MOSS_BLOCK);
		c.put(5,2,2,Blocks.FERN);
		c.put(-9,1,2,Blocks.RED_NETHER_BRICK_SLAB);
		c.put(-8,1,4,Blocks.RED_NETHER_BRICK_SLAB);
	}

	private static void crown(KingdomCanvas c) {
		c.box(-1,19,2,1,20,2,Blocks.POLISHED_DEEPSLATE);
		c.put(0,19,2,Blocks.CHISELED_DEEPSLATE);
		c.put(0,18,2,Blocks.CRACKED_DEEPSLATE_BRICKS);
		c.box(-5,19,-1,-3,19,1,Blocks.MOSS_BLOCK);
		c.box(-6,18,0,-5,18,1,Blocks.MOSSY_COBBLESTONE);
		c.box(-5,20,0,-3,20,1,Blocks.OAK_LEAVES);
		c.put(-4,21,0,Blocks.AZALEA_LEAVES);
		c.put(-6,19,1,Blocks.AZALEA_LEAVES);
		c.box(-8,16,1,-7,17,1,Blocks.OAK_LEAVES);
		c.put(-8,16,1,Blocks.MOSSY_COBBLESTONE);
		c.put(-7,17,1,Blocks.MOSS_BLOCK);
		c.put(-9,16,1,Blocks.AZALEA_LEAVES);
		c.put(-8,15,1,Blocks.MOSSY_COBBLESTONE);
		c.box(2,20,0,3,20,1,Blocks.MOSSY_COBBLESTONE);
		c.put(3,21,0,Blocks.OAK_LEAVES);
		c.put(4,20,1,Blocks.OAK_LEAVES);
		ivy(c,-8,16,9);
		ivy(c,-7,17,13);
		ivy(c,-5,19,15);
		ivy(c,-4,19,11);
		ivy(c,-3,19,17);
		ivy(c,3,20,16);
		ivy(c,4,19,18);
		ivy(c,10,12,7);
	}

	private static void ivy(KingdomCanvas c,int x,int start,int end) {
		var vine=Blocks.VINE.defaultBlockState().setValue(BlockStateProperties.NORTH,true);
		for (int y=start;y>=end;y--) c.state(x,y,2,vine);
	}

	// The lamp sits directly on the redstone core. Only the lower
	// shutters receive power, leaving the upper four free to open.
	private static void casework(KingdomCanvas c) {
		c.box(-8,0,5,-6,0,7,Blocks.POLISHED_ANDESITE);
		for (int x=-8;x<=-6;x+=2) for (int z=5;z<=7;z+=2) {
			c.box(x,1,z,x,2,z,Blocks.STRIPPED_OAK_LOG);
			c.put(x,3,z,Blocks.OAK_SLAB);
		}
		c.put(-7,1,6,Blocks.REDSTONE_BLOCK);
		c.state(-7,2,6,Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT,true));
		for (Direction face:Direction.Plane.HORIZONTAL) {
			int x=-7+face.getStepX(),z=6+face.getStepZ();
			var panel=Blocks.OAK_TRAPDOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,face);
			var shutter=panel.setValue(BlockStateProperties.OPEN,true);
			c.state(x,1,z,shutter.setValue(BlockStateProperties.POWERED,true));
			c.state(x,2,z,shutter);
			c.state(x,3,z,panel);
		}
		c.put(-7,3,6,Blocks.OAK_TRAPDOOR);
		// The outboard shutters catch the light in front of the recessed lamp.
		for (int x=-8;x<=-6;x++) for (int y=1;y<=2;y++) {
			c.state(x,y,8,Blocks.OAK_TRAPDOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH).setValue(BlockStateProperties.OPEN,true));
		}
	}

	private static void paving(KingdomCanvas c) {
		// Wide threshold worn to a single track. Paving never changes
		// the ground height, including at the two interaction points.
		c.box(-2,0,-2,2,0,2,Blocks.STONE_BRICKS);
		c.box(-1,0,-3,1,0,3,Blocks.ANDESITE);
		c.box(-2,0,0,2,0,0,Blocks.POLISHED_DEEPSLATE);
		c.put(-2,0,1,Blocks.MOSSY_STONE_BRICKS);
		c.put(1,0,-2,Blocks.CRACKED_STONE_BRICKS);
		c.put(2,0,-2,Blocks.MOSSY_COBBLESTONE);
		c.put(-1,0,-4,Blocks.COBBLESTONE);
		c.put(0,0,-4,Blocks.GRAVEL);
		c.put(1,0,-5,Blocks.COARSE_DIRT);
		c.put(0,0,0,Blocks.CHISELED_STONE_BRICKS);
		c.box(-1,0,4,0,0,6,Blocks.GRAVEL);
		c.box(0,0,7,1,0,10,Blocks.COARSE_DIRT);
		c.put(-1,0,7,Blocks.MOSSY_COBBLESTONE);
		c.put(1,0,4,Blocks.CRACKED_STONE_BRICKS);
		c.put(-2,0,5,Blocks.STONE_BRICKS);
		c.put(-3,0,5,Blocks.MOSSY_STONE_BRICKS);
		c.put(-4,0,6,Blocks.COARSE_DIRT);
		c.put(1,0,6,Blocks.COARSE_DIRT);
		c.put(2,0,6,Blocks.GRAVEL);
		c.put(3,0,6,Blocks.ANDESITE);
		c.put(3,0,7,Blocks.MOSSY_STONE_BRICKS);
		c.put(4,0,7,Blocks.CRACKED_STONE_BRICKS);
		c.put(5,0,6,Blocks.POLISHED_ANDESITE);
		c.put(6,0,6,Blocks.QUARTZ_BRICKS);
		c.box(-1,0,11,1,0,13,Blocks.STONE_BRICKS);
		c.put(-1,0,13,Blocks.MOSSY_STONE_BRICKS);
		c.put(1,0,11,Blocks.CRACKED_STONE_BRICKS);
		c.put(0,0,12,Blocks.LODESTONE);
		c.box(-1,0,14,0,0,15,Blocks.GRAVEL);
		c.box(-1,0,16,0,0,18,Blocks.COARSE_DIRT);
		c.put(-1,0,17,Blocks.GRASS_BLOCK);
		c.put(1,0,18,Blocks.GRAVEL);
	}

	private static void fragments(KingdomCanvas c) {
		// Fallen counterweight. Two links survive in the turf beside it.
		c.box(-13,0,3,-11,1,5,Blocks.MOSSY_COBBLESTONE);
		c.box(-13,2,3,-12,2,4,Blocks.DEEPSLATE_BRICKS);
		c.put(-12,2,5,PIN);
		c.put(-11,2,4,Blocks.DEEPSLATE_BRICK_SLAB);
		c.put(-12,3,4,Blocks.MOSS_BLOCK);
		c.put(-12,4,4,Blocks.FERN);
		for (int z=6;z<=7;z++) c.state(-12,1,z,CHAIN.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
		c.box(-15,1,1,-14,1,2,Blocks.OAK_LEAVES);
		c.put(-14,2,2,Blocks.AZALEA_LEAVES);
		c.put(-13,1,2,Blocks.MOSSY_COBBLESTONE_SLAB);
		// The missing cap of the eastern plinth rests beside the chest.
		c.box(9,0,4,11,1,6,Blocks.QUARTZ_BRICKS);
		c.box(10,2,5,10,4,5,Blocks.QUARTZ_PILLAR);
		c.put(10,5,5,Blocks.DIORITE_SLAB);
		c.stair(9,2,5,Blocks.QUARTZ_STAIRS,EAST);
		c.stair(10,2,6,Blocks.QUARTZ_STAIRS,NORTH);
		c.put(11,1,6,Blocks.DIORITE);
		c.put(11,2,6,Blocks.OAK_LEAVES);
		c.put(12,1,5,Blocks.QUARTZ_SLAB);
		c.put(8,1,7,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(7,1,7,Blocks.POLISHED_DIORITE_SLAB);
		c.put(8,1,8,Blocks.QUARTZ_SLAB);
		c.put(-6,1,11,Blocks.POLISHED_DEEPSLATE);
		c.put(-6,2,11,Blocks.DEEPSLATE_BRICK_SLAB);
		c.put(-5,1,11,Blocks.COBBLED_DEEPSLATE_SLAB);
		c.put(5,1,12,Blocks.QUARTZ_SLAB);
		c.put(6,1,13,Blocks.MOSSY_COBBLESTONE_SLAB);
		// Cornflowers have taken root in the gaps between fallen slabs.
		c.put(-5,1,9,Blocks.CORNFLOWER);
		c.put(-6,1,10,Blocks.CORNFLOWER);
		c.put(-7,1,9,Blocks.SHORT_GRASS);
		c.put(-4,1,8,Blocks.FERN);
		c.put(4,1,4,Blocks.CORNFLOWER);
		c.put(5,1,5,Blocks.SHORT_GRASS);
		c.put(11,1,9,Blocks.CORNFLOWER);
		c.put(10,1,9,Blocks.CORNFLOWER);
		c.put(10,1,8,Blocks.AZALEA_LEAVES);
		c.put(11,1,8,Blocks.OAK_LEAVES);
		c.put(12,1,8,Blocks.FERN);
		c.put(-10,1,-5,Blocks.CORNFLOWER);
		c.put(-8,1,-4,Blocks.SHORT_GRASS);
		c.put(-9,1,-5,Blocks.SHORT_GRASS);
		c.put(7,1,-7,Blocks.CORNFLOWER);
		c.put(8,1,-6,Blocks.CORNFLOWER);
		c.put(6,1,-5,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(-4,1,15,Blocks.CORNFLOWER);
		c.put(-5,1,15,Blocks.FERN);
		c.put(-4,1,14,Blocks.SHORT_GRASS);
	}
}
