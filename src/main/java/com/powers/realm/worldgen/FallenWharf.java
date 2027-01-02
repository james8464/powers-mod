package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.FURNACE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POTTED_DANDELION;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The quay survived the blast. The net loft has become a dormitory and the ferry is taking on food. */
final class FallenWharf {
	private static final int[] SIDES={-1,1};

	private FallenWharf() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-40,53,40,96)) return;
		if (c.near(-35,53,34,80)) quay(c);
		if (c.near(6,53,32,71)) dormitory(c);
		if (c.near(-34,78,10,90)) ferry(c);
		if (c.near(-39,66,-25,81)) derrick(c);
	}

	private static void quay(KingdomCanvas c) {
		for (int z=53;z<=66;z++) for (int x=-4;x<=4;x++) {
			int v=RealmLandscape.hash(x,z)&7;
			c.put(x,96,z,Math.abs(x)==4?STONE_BRICKS:v<2?COBBLESTONE:v<4?ANDESITE:STONE_BRICKS);
		}
		c.box(-32,93,65,31,95,65,COBBLESTONE);
		c.box(-32,96,65,31,96,66,STONE_BRICKS);
		c.box(-32,93,66,31,95,66,STONE_BRICKS);
		c.box(-33,96,67,32,96,77,OAK_PLANKS);
		for (int z:new int[]{67,72,77}) {
			c.box(-33,95,z,32,95,z,STRIPPED_DARK_OAK_WOOD);
			c.box(-33,96,z,32,96,z,SPRUCE_PLANKS);
			for (int x=-30;x<=30;x+=6) {
				if (x==0) continue;
				boolean edge=z!=72 && x!=18;
				c.box(x,90,z,x,edge?97:96,z,SPRUCE_LOG);
				c.box(x-1,94,z,x+1,94,z,STRIPPED_SPRUCE_WOOD);
				if (!edge) continue;
				if (x%12==0 || x==-6 || x==6) {
					c.box(x,98,z,x,100,z,SPRUCE_FENCE);
					c.put(x,101,z,OCHRE_FROGLIGHT);
					c.put(x,102,z,DARK_OAK_SLAB);
				} else c.put(x,98,z,SPRUCE_SLAB);
			}
		}
		for (int s:SIDES) {
			c.box(4*s,96,66,4*s,96,77,STRIPPED_SPRUCE_WOOD);
			c.box(4*s,95,67,4*s,95,77,DARK_OAK_WOOD);
			c.box(4*s,90,73,4*s,94,73,DARK_OAK_LOG);
			c.box(2*s,96,72,2*s,96,76,CUT_SANDSTONE);
			c.box(-1,96,74+s*2,1,96,74+s*2,CUT_SANDSTONE);
			c.put(2*s,96,74,OCHRE_FROGLIGHT);
			c.put(s,96,74,DYED_TERRACOTTA.yellow());
			c.put(0,96,74+s,DYED_TERRACOTTA.yellow());
		}
		c.put(0,96,74,LODESTONE);
		c.box(-24,97,68,-21,97,69,HAY_BLOCK);
		c.box(-23,98,69,-22,98,69,HAY_BLOCK);
		c.box(-20,97,68,-20,98,68,BARREL);
		c.box(-19,97,68,-18,97,69,BARREL);
		c.put(-19,98,69,LANTERN);
		c.box(24,97,75,27,97,76,BARREL);
		c.box(26,98,76,27,98,76,SPRUCE_PLANKS);
		c.put(25,98,75,FLOWER_POT);
		c.box(20,97,75,21,97,75,CRAFTING_TABLE);
		c.box(30,90,72,30,96,72,SPRUCE_LOG);
		c.box(31,90,76,31,96,76,SPRUCE_LOG);
		c.box(-11,96,78,-9,96,80,OAK_PLANKS);
	}

	private static void dormitory(KingdomCanvas c) {
		c.box(9,95,55,29,95,67,STONE_BRICKS);
		c.box(9,96,55,29,96,67,OAK_PLANKS);
		for (int s:SIDES) {
			int z=61+6*s,x=19+10*s;
			c.box(9,97,z,29,103,z,STONE);
			c.box(9,97,z,29,98,z,COBBLESTONE);
			c.box(9,102,z,29,102,z,STONE_BRICKS);
			c.box(9,103,z,29,103,z,STRIPPED_SPRUCE_WOOD);
			for (int i=0;i<4;i++) {
				int u=10+5*i;
				c.box(u,99,z,u+2,101,z,STAINED_GLASS.yellow());
				c.box(u,98,z+s,u+2,98,z+s,STONE_BRICK_SLAB);
				c.box(u,102,z+s,u+2,102,z+s,SPRUCE_SLAB);
				if (i==0 || i==3) {
					c.box(u,98,z+s,u+2,98,z+s,SPRUCE_PLANKS);
					c.put(u,99,z+s,POTTED_DANDELION);
					c.put(u+2,99,z+s,POTTED_FERN);
				}
			}
			c.box(x,97,56,x,103,66,STONE_BRICKS);
			c.box(x,99,59,x,101,63,STAINED_GLASS.yellow());
			c.box(x,97,61,x,108,61,SPRUCE_LOG);
			c.box(x,103,55,x,103,67,STRIPPED_SPRUCE_WOOD);
			c.box(x+s,98,59,x+s,98,63,SPRUCE_SLAB);
			for (int v=-5;v<=5;v++) {
				int h=109-Math.abs(v);
				c.box(x,104,61+v,x,h,61+v,Math.abs(v)==2?STRIPPED_SPRUCE_WOOD:OAK_PLANKS);
				if (Math.abs(v)<2) c.box(x,105,61+v,x,107,61+v,STAINED_GLASS.yellow());
			}
			c.put(x+s,108,61,OCHRE_FROGLIGHT);
			c.box(x+s,104,61,x+s,107,61,IRON_CHAIN);
			c.state(x+s,103,61,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
			for (int v=1;v<=8;v++) {
				int h=111-v,zr=61+s*v;
				var inward=s>0?Direction.NORTH:Direction.SOUTH;
				for (int u=7;u<=31;u++) {
					boolean edge=u==7 || u==31 || v==8;
					c.stair(u,h,zr,edge?DARK_OAK_STAIRS:(u==14 || u==24)?OAK_STAIRS:SPRUCE_STAIRS,inward);
					c.put(u,h-1,zr,edge?DARK_OAK_PLANKS:SPRUCE_PLANKS);
				}
			}
		}
		c.box(7,110,61,31,110,61,SPRUCE_PLANKS);
		c.box(6,111,61,32,111,61,DARK_OAK_SLAB);
		for (int x=9;x<=29;x+=5) {
			c.box(x,103,54,x,103,68,STRIPPED_SPRUCE_WOOD);
			for (int z:new int[]{55,67}) {
				c.box(x,96,z,x,103,z,SPRUCE_LOG);
				c.box(x,96,z,x,97,z,STONE_BRICKS);
			}
			if (x==9 || x==29) continue;
			c.box(x,101,61,x,102,61,IRON_CHAIN);
			c.state(x,100,61,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
		c.box(17,97,67,21,101,67,AIR);
		c.box(16,97,67,16,101,67,STRIPPED_DARK_OAK_WOOD);
		c.box(22,97,67,22,101,67,STRIPPED_DARK_OAK_WOOD);
		c.box(16,101,67,22,101,67,STRIPPED_DARK_OAK_WOOD);
		for (int x=16;x<=22;x++) {
			c.box(x,101,68,x,101,69,x%2==0?WOOL.yellow():WOOL.white());
			c.put(x,100,70,x%2==0?WOOL.yellow():WOOL.white());
		}
		for (int x:new int[]{16,22}) c.box(x,97,70,x,99,70,SPRUCE_FENCE);
		c.box(18,97,57,20,97,66,CARPET.yellow());
		c.box(19,97,58,19,97,65,CARPET.white());
		for (int x:new int[]{11,14,17,21,24,27}) bunk(c,x);
		c.box(10,97,63,14,97,65,SPRUCE_PLANKS);
		c.put(11,98,64,CAKE);
		c.put(13,98,65,LANTERN);
		for (int x=11;x<=14;x++) c.stair(x,97,62,SPRUCE_STAIRS,Direction.NORTH);
		c.box(25,97,64,27,97,66,BRICKS);
		c.box(26,98,65,27,112,66,BRICKS);
		c.box(26,98,64,27,99,64,FURNACE);
		c.box(25,111,64,28,111,67,STONE_BRICK_SLAB);
		c.box(26,113,65,27,113,66,STONE_BRICK_WALL);
		c.put(24,97,65,CAULDRON);
		c.put(24,97,66,BARREL);
	}

	private static void bunk(KingdomCanvas c,int x) {
		c.box(x-1,97,56,x-1,101,56,STRIPPED_OAK_LOG);
		c.box(x-1,97,58,x-1,101,58,STRIPPED_OAK_LOG);
		c.box(x,99,56,x,99,58,SPRUCE_PLANKS);
		var bed=BED.white().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		for (int y:new int[]{97,100}) {
			c.state(x,y,56,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			c.state(x,y,57,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		}
		for (int y=97;y<=100;y++)
			c.state(x-1,y,59,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		c.put(x+1,97,56,BARREL);
		c.put(x+1,98,56,x%2==1?LANTERN:FLOWER_POT);
	}

	private static void derrick(KingdomCanvas c) {
		c.box(-32,96,70,-28,97,74,STONE_BRICKS);
		c.box(-31,98,71,-29,99,73,STRIPPED_DARK_OAK_WOOD);
		c.box(-30,100,72,-30,112,72,SPRUCE_LOG);
		c.box(-30,109,67,-30,110,81,STRIPPED_SPRUCE_WOOD);
		c.line(-30,101,72,-30,109,80,DARK_OAK_PLANKS);
		c.line(-30,104,72,-30,109,67,DARK_OAK_PLANKS);
		for (int s:SIDES) {
			c.box(-30+s,100,72,-30+s,101,72,BARREL);
			c.box(-30+s,108,67,-30+s,111,68,STONE_BRICKS);
			c.put(-30+s,110,80,SPRUCE_PLANKS);
		}
		c.box(-30,101,80,-30,109,80,IRON_CHAIN);
		c.box(-31,99,79,-29,100,81,HAY_BLOCK);
		c.box(-31,98,79,-29,98,81,SPRUCE_SLAB);
		c.put(-30,113,72,LANTERN);
	}

	private static void ferry(KingdomCanvas c) {
		// A flared, high-sided stern narrows to a swept-up prow at the east end.
		for (int x=-29;x<=4;x++) {
			int w=Math.min(4,Math.min(x+31,(6-x)/3));
			int h=x<=-25 || x>=1?98:x<=-21 || x>=-4?97:96;
			for (int i=0;i<4;i++) {
				int width=Math.max(0,w-3+i);
				c.box(x,91+i,85-width,x,91+i,85+width,DARK_OAK_PLANKS);
			}
			c.box(x,95,85-w,x,95,85+w,SPRUCE_PLANKS);
			c.box(x,96,85-w,x,h,85+w,OAK_PLANKS);
			for (int s:SIDES) {
				int z=85+w*s;
				c.box(x,96,z,x,h,z,STRIPPED_SPRUCE_WOOD);
				if (x<-11 || x>-9) c.put(x,h+1,z,DARK_OAK_SLAB);
				if (x%5==0 && w==4) c.put(x,95,z,STAINED_GLASS.yellow());
				if (x==-25 || x==0) {
					c.put(x,h+1,z,SPRUCE_LOG);
					c.put(x,h+2,z,LANTERN);
				}
			}
		}
		c.line(3,98,85,10,101,85,STRIPPED_DARK_OAK_WOOD);
		c.box(-28,99,83,-25,101,87,STRIPPED_DARK_OAK_WOOD);
		for (int z:new int[]{83,87}) c.box(-27,100,z,-26,100,z,STAINED_GLASS.yellow());
		c.box(-29,102,82,-24,102,88,SPRUCE_SLAB);
		c.box(-18,97,82,-16,98,83,HAY_BLOCK);
		c.box(-18,97,84,-17,97,85,BARREL);
		c.box(-12,97,85,-12,122,85,SPRUCE_LOG);
		c.box(-13,97,84,-11,98,86,STRIPPED_DARK_OAK_WOOD);
		c.box(-14,113,83,-10,113,87,DARK_OAK_PLANKS);
		c.box(-14,114,83,-10,114,83,SPRUCE_FENCE);
		c.line(-12,119,85,8,100,85,STRIPPED_DARK_OAK_WOOD);
		c.line(-12,119,85,-28,103,85,STRIPPED_DARK_OAK_WOOD);
		c.box(-11,120,85,-7,122,85,WOOL.yellow());
		c.box(-6,119,86,-4,121,86,WOOL.yellow());
		c.put(-4,120,86,AIR);
		// The mainsail bows out over the water, with the reefed jib on the opposite tack.
		c.box(-24,101,85,-12,101,85,STRIPPED_SPRUCE_WOOD);
		for (int i=0;i<13;i++) {
			int top=117-i,depth=top-102;
			for (int j=0;j<=depth;j++) {
				int bulge=(int)Math.round(2.5*Math.sin(Math.PI*j/depth)*Math.sin(Math.PI*i/13));
				c.put(-13-i,102+j,85+bulge,
						j==1 || j==depth-1?WOOL.yellow():j==0?WOOL.lightGray():WOOL.white());
			}
		}
		for (int i=0;i<=13;i++) {
			for (int y=102;y<=115-i;y++) {
				int z=84-(int)Math.round(1.5*Math.sin(Math.PI*i/13));
				c.put(-9+i,y,z,y==103?WOOL.yellow():WOOL.white());
			}
		}
		c.line(-9,102,84,4,102,84,STRIPPED_SPRUCE_WOOD);
		c.line(-12,100,85,-9,102,84,STRIPPED_SPRUCE_WOOD);
	}
}
