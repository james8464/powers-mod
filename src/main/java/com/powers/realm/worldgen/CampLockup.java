package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A disused cistern beneath the company street. The dry walk starts at 834, 74, -3136. */
final class CampLockup {
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block TILE=Blocks.CUT_COPPER.waxed().exposed();

	private CampLockup() {}

	static void paint(KingdomCanvas lower) {
		if (!lower.near(-5,-15,21,13)) return;
		var c=new KingdomCanvas(2,lower.minX,lower.minZ,(x,y,z,state)->lower.state(x,y-11,z,state));
		var p=new KingdomLot(c,0,0,0);
		c.box(-5,-2,-15,21,7,7,Blocks.TUFF_BRICKS);
		c.box(-4,1,-14,19,6,6,Blocks.AIR);
		walk(p);
		cells(p);
		visits(p);
		shutter(p);
		stairs(c);
	}

	// Two files of flagstones run through the narrow gap between the fletcher and the mess.
	private static void stairs(KingdomCanvas c) {
		c.box(16,-1,6,20,5,13,Blocks.STONE_BRICKS);
		c.box(17,1,6,19,4,12,Blocks.AIR);
		c.box(17,0,6,19,0,12,Blocks.POLISHED_ANDESITE);
		c.put(17,0,9,Blocks.LODESTONE);
		for (int z:new int[]{9,12}) {
			c.box(5,11,z,6,12,z,Blocks.TUFF_BRICKS);
			c.put(5,13,z,Blocks.LANTERN);
			c.put(6,13,z,Blocks.TUFF_BRICK_SLAB);
			c.box(6,11,z,9,11,z,Blocks.COBBLESTONE);
		}
		for (int i=0;i<11;i++) {
			int x=6+i,y=11-i;
			c.box(x,y-1,9,x,Math.min(11,y+3),12,Blocks.TUFF_BRICKS);
			c.box(x,y+1,10,x,y+3,11,Blocks.AIR);
			for (int z=10;z<=11;z++) c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
			if (i>=4) c.box(x,y+4,10,x,y+4,11,i%3==0?POST:Blocks.MOSSY_STONE_BRICKS);
			if (i==3 || i==8) {
				c.put(x,y+1,9,Blocks.OCHRE_FROGLIGHT);
				c.put(x,y+2,9,Blocks.CHISELED_STONE_BRICKS);
			}
		}
		c.box(20,1,8,20,4,8,POST);
		c.put(18,4,11,Blocks.OCHRE_FROGLIGHT);
		c.put(18,4,7,Blocks.STRIPPED_OAK_WOOD);
		c.state(18,3,7,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void walk(KingdomLot p) {
		// The high water mark is above the present waterline. Only the crown is still green.
		for (int z=-14;z<=6;z++) for (int x=-4;x<=19;x++) {
			int n=hash(x,z);
			if (n%5==0) p.put(x,0,z,n%3==0?Blocks.ANDESITE:Blocks.POLISHED_TUFF);
			if (x!=-4 && z!=6 && z!=-14) continue;
			for (int y=1;y<=6;y++) {
				double damp=noise(x+z,y,3)+.13*y;
				Block block=y==1 ? Blocks.COBBLED_DEEPSLATE : damp>.85 ? Blocks.MOSSY_STONE_BRICKS
						: damp>.54 ? Blocks.MOSSY_COBBLESTONE : damp<-.18 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
				p.put(x,y,z,block);
			}
		}
		// One chunk owns the shallow pool, its underwater lip and all four retaining sides.
		var lip=Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true);
		for (int x=6;x<=11;x++) for (int z=-5;z<=-2;z++) {
			p.put(x,-1,z,x==8 && z==-3?Blocks.SEA_LANTERN:Blocks.DARK_PRISMARINE);
			if (x==6 || x==11 || z==-5 || z==-2) p.c.state(x,0,z,lip);
			else p.put(x,0,z,Blocks.WATER);
		}
		for (int x:new int[]{1,5,13,18}) {
			p.box(x,1,5,x,6,5,Blocks.POLISHED_TUFF);
			p.put(x,1,5,Blocks.CHISELED_TUFF_BRICKS);
			p.box(x,6,-8,x,6,5,Blocks.STONE_BRICKS);
			for (int z:new int[]{-7,4}) p.corbel(x,5,z,Blocks.STONE_BRICK_STAIRS,z<0?Direction.NORTH:Direction.SOUTH);
		}
		for (int x:new int[]{5,13}) {
			p.put(x,5,1,Blocks.IRON_CHAIN);
			p.hanging(x,4,1);
		}
		p.box(6,5,5,12,6,5,Blocks.MOSSY_STONE_BRICKS);
		p.box(7,2,6,11,3,6,Blocks.SEA_LANTERN);
		for (int x=7;x<=11;x++) for (int y=2;y<=3;y++) p.across(x,y,5,Blocks.IRON_BARS);
		p.box(7,1,5,11,1,5,Blocks.SMOOTH_BASALT);
		p.put(6,1,5,Blocks.WATER_CAULDRON);
		p.put(11,4,5,Blocks.COBWEB);
	}

	private static void cells(KingdomLot p) {
		p.box(1,1,-13,1,6,-9,Blocks.STONE_BRICKS);
		p.box(9,1,-13,9,6,-9,Blocks.TUFF_BRICKS);
		p.box(17,1,-13,17,6,-9,Blocks.STONE_BRICKS);
		for (int x=1;x<=17;x++) {
			boolean pier=x==1 || x==17 || x>=6 && x<=12;
			p.box(x,5,-9,x,6,-9,x%3==0?Blocks.MOSSY_STONE_BRICKS:Blocks.STONE_BRICKS);
			for (int y=1;y<=4;y++) {
				if (y==3) p.put(x,y,-9,Blocks.POLISHED_BLACKSTONE);
				else if (pier) p.put(x,y,-9,Blocks.POLISHED_TUFF);
				else p.across(x,y,-9,Blocks.IRON_BARS);
			}
		}
		for (int x:new int[]{7,11}) {
			var door=Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
			p.c.state(x,1,-9,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
			p.c.state(x,2,-9,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			for (int z:new int[]{-8,-10}) p.put(x,1,z,Blocks.STONE_PRESSURE_PLATE);
			for (int a:new int[]{x-1,x+1}) p.workstation(a,2,-8,Blocks.REDSTONE_WALL_TORCH);
		}
		for (int x:new int[]{5,13}) {
			p.put(x,1,-8,TILE);
			p.put(x,0,-8,Blocks.POLISHED_BLACKSTONE);
		}
		// One place was prepared for a visit. Only a broken cuff and splinters lie in the other.
		p.box(2,1,-13,2,1,-11,Blocks.HAY_BLOCK);
		p.put(2,2,-13,Blocks.CARPET.white());
		p.put(2,2,-12,Blocks.CARPET.yellow());
		p.put(3,1,-13,Blocks.OAK_PLANKS);
		p.put(3,2,-13,Blocks.POTTED_POPPY);
		p.put(5,1,-13,Blocks.CAULDRON);
		p.put(4,5,-12,Blocks.IRON_CHAIN);
		p.put(4,6,-12,POST);
		p.hanging(4,4,-12);
		p.box(15,3,-13,15,6,-13,Blocks.IRON_CHAIN);
		p.put(15,1,-12,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(16,1,-11,Blocks.SPRUCE_SLAB);
		p.put(13,1,-13,Blocks.CRACKED_DEEPSLATE_BRICKS);
		p.put(15,4,-10,Blocks.COBWEB);
		p.put(14,3,-14,Blocks.VERDANT_FROGLIGHT);
	}

	private static void visits(KingdomLot p) {
		// Leave one eye-level slot through the grille. Both sides still have the same flower.
		var screen=p.at(0,-3,3);
		for (int z=-8;z<=5;z++) {
			if (z==-6 || z==0 || z==4) p.box(0,1,z,0,6,z,POST);
			else {
				p.put(0,1,z,Blocks.SPRUCE_PLANKS);
				for (int y=2;y<=5;y++) if (z!=-3 || y!=2) screen.across(-3-z,y,0,Blocks.IRON_BARS);
				p.put(0,6,z,Blocks.SPRUCE_WOOD);
			}
		}
		p.box(-3,1,-9,0,6,-9,Blocks.TUFF_BRICKS);
		p.box(-3,1,5,0,6,5,Blocks.TUFF_BRICKS);
		p.put(-2,0,-3,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.put(-3,1,-4,Blocks.SPRUCE_STAIRS);
		p.put(-1,1,-5,Blocks.OAK_PLANKS);
		p.put(-1,2,-5,Blocks.POTTED_POPPY);
		p.put(1,1,-5,Blocks.SPRUCE_PLANKS);
		p.put(2,1,-5,Blocks.BARREL);
		p.put(2,2,-5,Blocks.POTTED_POPPY);
		p.put(1,1,-2,Blocks.BOOKSHELF);
		p.put(2,1,-2,Blocks.CRAFTING_TABLE);
		p.c.state(2,1,-4,Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING,Direction.NORTH));
		p.put(2,2,-2,Blocks.LANTERN);
		p.at(2,-3,3).workstation(0,1,0,Blocks.LECTERN);
		p.put(-2,6,-1,Blocks.OCHRE_FROGLIGHT);
		p.put(-1,5,4,Blocks.COBWEB);
	}

	private static void shutter(KingdomLot p) {
		for (int z=-8;z<=5;z++) {
			p.box(20,1,z,20,6,z,POST);
			p.put(20,2,z,Blocks.OAK_PLANKS);
			p.put(20,5,z,Blocks.SPRUCE_PLANKS);
			if (z==-7 || z==1 || z==4) p.box(19,1,z,19,6,z,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		p.put(19,2,-3,Blocks.TARGET);
		p.put(19,2,-4,Blocks.REDSTONE_LAMP);
		p.put(19,2,-2,Blocks.REDSTONE_LAMP);
		var button=Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST);
		p.c.state(19,2,-6,button);
		p.c.state(19,2,0,button);
		p.box(19,1,2,19,1,3,Blocks.BARREL);
		p.put(19,2,2,Blocks.LANTERN);
		p.put(19,2,3,Blocks.FLOWER_POT);
	}
}
