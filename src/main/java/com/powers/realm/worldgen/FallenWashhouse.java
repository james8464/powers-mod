package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The boiler stack held the west roof up. East of the vat the roof fell into the drying yard. */
final class FallenWashhouse {
	private static final Block TIE=Blocks.STRIPPED_DARK_OAK_WOOD, POST=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block ASH=Blocks.POLISHED_BASALT, SUN=Blocks.WOOL.yellow();
	private static final int[] SIDES={-1,1};
	private static final int[] RIDGE={96,95,94,92,91,90,89,88,88,87,87};
	private static final int[] BREAK={-23,-24,-25,-25,-27,-26,-29,-28,-27,-25,-26};

	private FallenWashhouse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-44,-15,-12,15)) return;
		for (int x=-40;x<=-12;x++) {
			int width=x<=-20?8:2;
			for (int z=-width;z<=width;z++) {
				boolean edge=Math.abs(z)==width;
				int h=RealmLandscape.hash(x,z);
				Block paving=edge?Blocks.STONE_BRICKS:(h&3)==0?Blocks.ANDESITE:Blocks.POLISHED_ANDESITE;
				if (x< -20 && !edge) paving=x%5==0?POST:Blocks.OAK_PLANKS;
				if (x>=-25 && z>3 && (h&3)!=1) paving=Blocks.BLACKSTONE;
				c.put(x,80,z,paving);
			}
		}
		for (int s:SIDES) {
			wall(c,s);
			for (int x:new int[]{-40,-35,-30,-25,-20}) truss(c,x,s);
			for (int i=0;i<=10;i++) roof(c,i,s);
		}
		boiler(c);
		washroom(c);
		yard(c);
	}

	private static void wall(KingdomCanvas c,int s) {
		int z=8*s;
		for (int x=-39;x<=-21;x++) {
			int i=Math.floorMod(x,5);
			if (i==0) continue;
			boolean broken=s>0 && x>=-28;
			boolean window=i==2 || i==3;
			int height=broken?Math.max(1,-x-22):6;
			for (int j=1;j<=height;j++) {
				Block stone=j==1?Blocks.STONE_BRICKS:j<3?Blocks.COBBLESTONE:Blocks.ANDESITE;
				if (j==6) stone=TIE;
				else if (j>=3 && window) stone=broken?ASH:Blocks.STAINED_GLASS.lightGray();
				c.put(x,80+j,z,stone);
			}
			if (window && !broken) {
				c.stair(x,82,z+s,Blocks.STONE_BRICK_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
				c.put(x,85,z+s,Blocks.SPRUCE_TRAPDOOR);
			}
		}
		for (int i=0;i<8;i++) {
			c.box(-40,81,s*i,-40,86,s*i,i==4?POST:Blocks.STONE_BRICKS);
			c.box(-40,87,s*i,-40,RIDGE[i]-1,s*i,i%3==0?TIE:Blocks.SPRUCE_PLANKS);
			if (i==1 || i==2) c.box(-40,88,s*i,-40,90,s*i,Blocks.STAINED_GLASS.yellow());
			if (i<5) continue;
			c.box(-20,81,s*i,-20,s<0?86:82,s*i,i==5?POST:Blocks.COBBLESTONE);
			if (s<0) c.box(-20,83,s*i,-20,85,s*i,i==5?TIE:Blocks.STAINED_GLASS.yellow());
		}
	}

	private static void truss(KingdomCanvas c,int x,int s) {
		boolean torn=x>=-25 && s>0;
		int z=8*s;
		c.box(x,81,z,x,82,z,Blocks.TUFF_BRICKS);
		c.box(x,83,z,x,torn?84:87,z,torn?ASH:POST);
		c.stair(x,81,z+s,Blocks.COBBLESTONE_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
		if (torn) return;
		int end=x== -20?4:x== -25?2:0;
		c.box(x,87,10*s,x,87,end*s,TIE);
		c.line(x,84,7*s,x,86,5*s,POST);
		if (end!=0) {
			c.put(x,87,(end-1)*s,ASH);
			return;
		}
		c.line(x,88,6*s,x,93,s,POST);
		c.box(x,88,0,x,95,0,TIE);
	}

	private static void roof(KingdomCanvas c,int i,int s) {
		int end=s<0?-19-(i<4?4-i:0):BREAK[i];
		for (int x=-42;x<=end;x++) {
			int y=RIDGE[i]-(x>=-28?1:0)-(x>=-24?1:0);
			boolean rim=x== -42 || x== -41;
			boolean charred=x==end || s>0 && x==end-1;
			Block rafter=charred?ASH:rim?TIE:POST;
			c.box(x,y-2,s*i,x,y-1,s*i,rafter);
			if (i==0 || charred) c.put(x,y,s*i,charred?Blocks.BLACKSTONE:TIE);
			else if (x== -34 && (i==2 || i==6) || Math.abs(x+34)==1 && (i==3 || i==5)
					|| Math.abs(x+34)==2 && i==4 || x== -23 && i==7) c.put(x,y,s*i,SUN);
			else c.stair(x,y,s*i,rim || i<3 || i>7?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
			if (i==0 && !charred) c.put(x,y+1,0,Blocks.DARK_OAK_SLAB);
		}
	}

	private static void boiler(KingdomCanvas c) {
		c.box(-39,81,-6,-36,86,-2,Blocks.BRICKS);
		c.box(-39,87,-5,-37,98,-3,Blocks.BRICKS);
		for (int y:new int[]{86,94,98}) c.box(-40,y,-6,-36,y,-2,Blocks.STONE_BRICKS);
		c.box(-39,99,-5,-37,99,-3,Blocks.BLACKSTONE);
		c.box(-39,100,-5,-39,101,-4,Blocks.CRACKED_STONE_BRICKS);
		c.put(-37,100,-3,Blocks.BRICK_SLAB);
		for (int z=-5;z<=-3;z++) {
			c.put(-36,81,z,Blocks.MAGMA_BLOCK);
			c.put(-35,81,z,Blocks.COPPER_GRATE.waxed().oxidized());
			c.put(-35,82,z,Blocks.SMOOTH_STONE_SLAB);
			c.put(-36,83,z,Blocks.POLISHED_ANDESITE);
		}
		for (int z:new int[]{-6,-2}) c.box(-35,81,z,-35,84,z,Blocks.STONE_BRICKS);
		c.put(-35,85,-2,Blocks.LANTERN);
		c.box(-39,81,2,-38,82,5,Blocks.SPRUCE_WOOD);
		c.box(-37,81,3,-37,81,5,Blocks.SPRUCE_WOOD);
		c.put(-38,83,4,Blocks.SPRUCE_SLAB);
	}

	private static void washroom(KingdomCanvas c) {
		// Laundry still hangs across the warm half of the room.
		c.box(-35,85,5,-26,85,5,POST);
		for (int x:new int[]{-35,-26}) c.box(x,81,5,x,85,5,TIE);
		c.box(-34,82,5,-32,84,5,SUN);
		c.box(-34,82,5,-32,82,5,Blocks.WOOL.white());
		c.box(-30,83,5,-29,84,5,Blocks.WOOL.white());
		c.put(-27,84,5,SUN);
		c.box(-34,81,-7,-29,81,-6,Blocks.SPRUCE_PLANKS);
		c.put(-33,82,-6,Blocks.LOOM);
		c.put(-31,82,-7,Blocks.POTTED_DANDELION);
		c.put(-29,82,-6,SUN);
		c.put(-29,83,-6,Blocks.CARPET.white());
		c.stair(-32,81,-4,Blocks.OAK_STAIRS,Direction.SOUTH);
		c.box(-27,81,-7,-26,82,-7,Blocks.BARREL);
		c.put(-25,81,-7,Blocks.BARREL);
		c.put(-25,82,-7,Blocks.LANTERN);
		c.box(-30,85,0,-30,86,0,Blocks.IRON_CHAIN);
		c.state(-30,84,0,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.box(-27,80,-1,-25,80,1,Blocks.POLISHED_ANDESITE);
		c.put(-26,80,0,Blocks.OCHRE_FROGLIGHT);
		c.state(-26,81,0,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
		c.put(-26,81,-2,Blocks.BARREL);
		c.put(-26,82,-2,Blocks.LANTERN);
		c.put(-26,81,2,Blocks.SPRUCE_SLAB);
		c.put(-27,81,2,Blocks.SPRUCE_SLAB);
	}

	private static void yard(KingdomCanvas c) {
		c.box(-20,81,-4,-20,87,-4,TIE);
		c.box(-20,86,-7,-20,86,-6,SUN);
		c.box(-19,86,-4,-19,86,-1,POST);
		c.box(-19,84,-3,-19,85,-2,SUN);
		c.put(-19,83,-3,Blocks.WOOL.white());
		c.put(-19,85,-1,Blocks.IRON_CHAIN);
		c.state(-19,84,-1,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.box(-19,81,-6,-18,81,-5,Blocks.BARREL);
		c.put(-19,82,-6,Blocks.BARREL);
		c.put(-18,82,-5,Blocks.POTTED_DANDELION);
		// The ridge tile and two spars landed together, still pinned at one end.
		for (int i=0;i<=8;i++) {
			int y=84-i/3,z=4+i;
			c.box(-24,y,z,-20,y,z,Blocks.DARK_OAK_PLANKS);
			c.put(-24,y,z,ASH);
			c.put(-20,y,z,TIE);
			c.put(-22,y+1,z,i<5?Blocks.SPRUCE_SLAB:Blocks.BLACKSTONE_SLAB);
			if (i==3 || i==7) c.put(-23,y,z,SUN);
		}
		c.line(-25,84,3,-17,81,7,ASH);
		c.line(-21,83,9,-16,81,12,POST);
		c.box(-24,81,10,-21,81,12,Blocks.BLACKSTONE);
		c.box(-21,81,4,-20,83,6,Blocks.COBBLESTONE);
		c.put(-18,81,4,Blocks.STONE_BRICK_SLAB);
		c.put(-17,81,3,Blocks.BLACKSTONE_SLAB);
		c.put(-23,81,13,Blocks.CRACKED_STONE_BRICKS);
		c.put(-24,81,14,Blocks.COBBLESTONE_SLAB);
		c.box(-36,81,-13,-36,84,-13,POST);
		c.box(-28,81,-13,-28,84,-13,POST);
		c.box(-36,85,-13,-28,85,-13,Blocks.SPRUCE_WOOD);
		c.box(-35,82,-13,-33,84,-13,Blocks.WOOL.white());
		c.box(-31,83,-13,-29,84,-13,SUN);
		c.put(-30,82,-13,SUN);
	}
}
