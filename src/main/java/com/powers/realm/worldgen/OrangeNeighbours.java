package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.ACACIA_DOOR;
import static net.minecraft.world.level.block.Blocks.ACACIA_PLANKS;
import static net.minecraft.world.level.block.Blocks.ACACIA_SLAB;
import static net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;
import static net.minecraft.world.level.block.Blocks.ACACIA_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.FURNACE;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POTTED_CORNFLOWER;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_RED_SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_WARPED_HYPHAE;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Three households on the harbour side of the avenue. Local south is the street. */
final class OrangeNeighbours {
	private OrangeNeighbours() {}

	static final int[] SIDES={-1,1};
	static final Block CLAY=DYED_TERRACOTTA.orange();
	static final Block BEAM=STRIPPED_DARK_OAK_WOOD;
	static final Block RIB=STRIPPED_ACACIA_WOOD;
	static final Block CAP=CUT_COPPER.waxed().unaffected();
	static final Block AMBER=STAINED_GLASS_PANE.orange();

	static void paint(KingdomCanvas c,int address) {
		if(!c.near(-10,-12,10,0)) return;
		var p=new KingdomLot(c,0,0,0);
		switch(address) {
			case 0 -> weaver(p);
			case 1 -> OrangeClockmaker.paint(p);
			case 2 -> artist(p);
		}
	}

	static void shell(KingdomLot p,int east,int height) {
		p.box(-9,0,-11,east,0,-1,OAK_PLANKS);
		p.box(-1,0,-4,1,0,0,POLISHED_ANDESITE);
		p.box(0,0,-4,0,0,0,SMOOTH_STONE);
		for(int z:new int[]{-1,-11}) {
			p.box(-9,1,z,east,1,z,POLISHED_DIORITE);
			p.box(-9,2,z,east,height,z,SMOOTH_QUARTZ);
			p.box(-9,height,z,east,height,z,BEAM);
		}
		for(int x:new int[]{-9,east}) {
			p.box(x,1,-11,x,1,-1,POLISHED_DIORITE);
			p.box(x,2,-11,x,height,-1,SMOOTH_QUARTZ);
			p.box(x,height,-11,x,height,-1,BEAM);
			for(int z:new int[]{-1,-11}) {
				p.box(x,1,z,x,height,z,QUARTZ_PILLAR);
				p.put(x,1,z,CHISELED_QUARTZ_BLOCK);
				p.put(x,height,z,RIB);
			}
		}
	}

	private static void door(KingdomLot p,int x,int z,Block wood,Direction face) {
		var state=wood.defaultBlockState().setValue(DoorBlock.FACING,face);
		p.c.state(x,1,z,state);
		p.c.state(x,2,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	static void entrance(KingdomLot p,Block wood) {
		p.box(-1,1,0,1,3,0,CLAY);
		p.box(0,1,-1,0,2,-1,AIR);
		door(p,0,0,wood,Direction.SOUTH);
		p.put(0,3,-1,OCHRE_FROGLIGHT);
		p.put(0,3,0,STAINED_GLASS.orange());
		for(int s:SIDES) {
			p.put(s,4,0,SMOOTH_RED_SANDSTONE_SLAB);
			p.put(s,1,-1,CUT_RED_SANDSTONE);
		}
		p.put(0,4,0,CUT_RED_SANDSTONE);
	}

	static void casement(KingdomLot wall,int base) {
		for(int u=-1;u<=1;u++) {
			wall.put(u,base,1,SMOOTH_QUARTZ_SLAB);
			wall.across(u,base+1,0,GLASS_PANE);
			wall.across(u,base+2,0,STAINED_GLASS_PANE.yellow());
			wall.put(u,base+3,1,DARK_OAK_SLAB);
		}
		for(int s:SIDES) for(int y=base+1;y<=base+2;y++)
			wall.shutter(2*s,y,1,ACACIA_TRAPDOOR);
	}

	static void daybed(KingdomLot p,int x,int y,int z,Block quilt) {
		for(int s:SIDES) {
			p.stair(x+2*s,y,z,DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(x+s,y,z,quilt);
			p.put(x+s,y+1,z,CARPET.white());
		}
		p.put(x,y,z,quilt);
	}

	// A low double pitch with a ribbon of daylight over the weaving table.
	private static void weaver(KingdomLot p) {
		shell(p,9,5);
		entrance(p,DARK_OAK_DOOR);
		for(int s:SIDES) {
			casement(p.at(s*6,-1,0),1);
			casement(p.at(s*9,-6,s>0?3:1),1);
			casement(p.at(s*5,-11,2),1);
			p.box(s*3,1,0,s*3,4,0,POLISHED_ANDESITE);
			p.box(s*2,1,-1,s*2,4,-1,POLISHED_ANDESITE);
			p.put(s*2,1,0,POLISHED_ANDESITE_SLAB);
			p.corbel(s*2,4,0,POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			p.across(s*2,2,-1,GLASS_PANE);
			p.across(s*2,3,-1,AMBER);
			p.put(s*3,5,0,CHISELED_RED_SANDSTONE);
			p.box(s*5,0,0,s*7,0,0,MOSS_BLOCK);
			p.put(s*8,1,0,AZALEA_LEAVES);
			p.put(s*9,1,0,FLOWERING_AZALEA_LEAVES);
		}
		p.box(-2,5,0,2,5,0,CLAY);
		p.box(-8,5,-5,8,5,-5,BEAM);
		for(int x=-10;x<=10;x++) for(int z=-12;z<=0;z++) {
			int d=Math.min(10-Math.abs(x),6-Math.abs(z+6));
			int y=6+d/2;
			if(d>0) p.put(x,y-1,z,d==1?RIB:BIRCH_PLANKS);
			if(d==0) p.put(x,y,z,SMOOTH_RED_SANDSTONE_SLAB);
			else if(d==6 && Math.abs(x)<=4) {
				p.put(x,y-1,z,STAINED_GLASS.yellow());
				p.put(x,y,z,x%4==0?CAP:GLASS);
			} else p.put(x,y,z,d%2==0?ACACIA_SLAB:d==1?CLAY:ACACIA_PLANKS);
		}
		for(int x:new int[]{-4,0,4}) {
			p.box(x,6,-5,x,7,-5,RIB);
			p.hanging(x,4,-5);
		}
		// The pantry shares a flue with the range. The door to the loom room stays open.
		p.box(-7,1,-10,-7,9,-10,BRICKS);
		p.put(-7,10,-10,BRICK_WALL);
		p.put(-7,11,-10,BRICK_SLAB);
		p.box(-8,1,-10,-4,1,-10,SPRUCE_PLANKS);
		p.workstation(-8,1,-10,BARREL);
		p.workstation(-7,1,-10,SMOKER);
		p.workstation(-6,1,-10,FURNACE);
		p.put(-5,2,-10,POTTED_FERN);
		p.put(-4,1,-10,WATER_CAULDRON);
		p.box(-2,1,-10,1,1,-10,BARREL);
		for (int x=-2;x<=1;x++) {
			p.put(x,2,-10,x<0?WOOL.yellow():WOOL.orange());
			p.put(x,3,-10,SPRUCE_SLAB);
		}
		p.box(-2,1,-8,1,1,-4,CARPET.yellow());
		p.box(-1,1,-7,0,1,-5,CARPET.orange());
		p.box(-8,1,-3,-8,3,-2,BOOKSHELF);
		p.box(-6,1,-6,-4,1,-6,SPRUCE_SLAB);
		for(int x:new int[]{-6,-4}) {
			p.stair(x,1,-5,OAK_STAIRS,Direction.SOUTH);
			p.stair(x,1,-7,OAK_STAIRS,Direction.NORTH);
		}
		p.box(3,1,-10,3,4,-8,STRIPPED_BIRCH_WOOD);
		p.box(3,1,-4,3,4,-2,STRIPPED_BIRCH_WOOD);
		p.box(3,5,-10,3,5,-2,BEAM);
		for(int i=0;i<4;i++) {
			Block yarn=switch(i) {case 0 -> WOOL.white(); case 1 -> WOOL.yellow(); case 2 -> WOOL.orange(); default -> WOOL.red();};
			p.put(4+i,2,-10,yarn);
			p.workstation(4+i,1,-10,i==0?BARREL:LOOM);
		}
		p.put(8,1,-10,CRAFTING_TABLE);
		p.put(8,2,-10,LANTERN);
		daybed(p,6,1,-2,WOOL.orange());
		p.box(5,1,-7,7,1,-5,CARPET.yellow());
		p.box(6,1,-7,6,1,-5,CARPET.orange());
	}

	// A north-light studio. Below the glass, a sunset in fired clay is still on its stretcher.
	private static void artist(KingdomLot p) {
		shell(p,3,6);
		entrance(p,DARK_OAK_DOOR);
		casement(p.at(-9,-6,1),1);
		casement(p.at(0,-11,2),1);
		for(int x=-8;x<=-3;x++) {
			p.put(x,1,0,CUT_RED_SANDSTONE);
			p.put(x,5,0,ACACIA_SLAB);
			for(int y=2;y<=5;y++)
				if(x==-6) p.put(x,y,-1,RIB);
				else p.across(x,y,-1,y==5?AMBER:GLASS_PANE);
		}
		for(int x:new int[]{-9,-6,-2,2}) {
			p.box(x,1,0,x,5,0,BEAM);
			p.put(x,1,0,POLISHED_ANDESITE);
			p.corbel(x,5,0,ACACIA_STAIRS,Direction.NORTH);
		}
		p.box(-9,6,0,3,6,0,RIB);
		for(int z=-12;z<=0;z++) {
			int h=7-z/2;
			if(z>=-11 && z<0) for(int x:new int[]{-9,3}) {
				p.box(x,6,z,x,h-1,z,SMOOTH_QUARTZ);
				p.put(x,h-1,z,BEAM);
			}
			for(int x=-10;x<=4;x++) {
				boolean light=x>-9 && x<3 && x%3!=0 && z<-2 && z>-10;
				if(light) {
					p.put(x,h-1,z,GLASS);
					p.put(x,h,z,GLASS);
				} else {
					p.put(x,h-1,z,x%3==0?BEAM:ACACIA_PLANKS);
					p.put(x,h,z,z%2==0?ACACIA_SLAB:CLAY);
				}
			}
		}
		p.box(-8,6,-11,2,10,-11,SMOOTH_QUARTZ);
		for(int x:new int[]{-9,3}) {
			var end=p.at(x,-9,x>0?3:1);
			for(int u=-1;u<=1;u++) {
				end.across(u,7,0,GLASS_PANE);
				end.across(u,8,0,AMBER);
			}
			end.put(0,6,1,CUT_RED_SANDSTONE_SLAB);
		}
		for(int x=-9;x<=3;x++) {
			if(x%3==0) p.box(x,6,-11,x,11,-11,RIB);
			else for(int y=8;y<=10;y++) p.across(x,y,-11,y==10?AMBER:GLASS_PANE);
		}
		for(int x:new int[]{-6,0}) {
			p.box(x,6,-6,x,8,-6,IRON_CHAIN);
			p.hanging(x,5,-6);
		}
		p.box(-8,1,-10,-2,6,-10,BEAM);
		p.box(-7,2,-10,-3,5,-10,DYED_TERRACOTTA.pink());
		p.box(-7,2,-10,-3,2,-10,DYED_TERRACOTTA.cyan());
		p.box(-7,3,-10,-3,3,-10,CLAY);
		p.put(-4,4,-10,OCHRE_FROGLIGHT);
		p.put(-7,3,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-7,4,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-6,3,-10,STRIPPED_WARPED_HYPHAE);
		p.put(-4,2,-10,GLAZED_TERRACOTTA.yellow());
		p.box(-7,1,-9,-3,1,-9,SPRUCE_SLAB);
		p.box(-6,1,-6,-4,1,-6,BIRCH_PLANKS);
		p.put(-6,2,-6,FLOWER_POT);
		p.put(-4,2,-6,POTTED_POPPY);
		p.stair(-5,1,-5,SPRUCE_STAIRS,Direction.SOUTH);
		p.workstation(-8,1,-8,LOOM);
		p.put(-8,1,-7,WATER_CAULDRON);
		p.workstation(-8,1,-6,BARREL);
		p.put(-8,2,-6,LANTERN);
		daybed(p,-5,1,-2,WOOL.green());
		p.box(2,1,-10,2,4,-8,BOOKSHELF);
		p.workstation(1,1,-10,CRAFTING_TABLE);
		p.put(1,2,-10,LANTERN);
		p.box(-1,1,-6,1,1,-3,CARPET.green());
		p.box(3,1,-7,3,3,-5,RIB);
		door(p,3,-6,ACACIA_DOOR,Direction.EAST);
		terrace(p);
	}

	private static void terrace(KingdomLot p) {
		p.box(4,0,-11,9,0,-1,SPRUCE_PLANKS);
		for(int z:new int[]{-11,-1}) {
			for(int x=4;x<9;x++) p.across(x,1,z,DARK_OAK_FENCE);
			p.box(9,1,z,9,5,z,BEAM);
			p.put(9,1,z,POLISHED_ANDESITE);
			p.box(4,5,z,9,5,z,RIB);
			p.hanging(8,4,z);
		}
		var rail=p.at(9,-6,3);
		for(int u=-4;u<=4;u++) rail.across(u,1,0,DARK_OAK_FENCE);
		p.box(9,5,-11,9,5,-1,BEAM);
		for(int z=-11;z<=-1;z+=2) p.box(4,6,z,10,6,z,SPRUCE_SLAB);
		p.stair(6,1,-9,OAK_STAIRS,Direction.NORTH);
		p.stair(6,1,-7,OAK_STAIRS,Direction.SOUTH);
		p.put(6,1,-8,DARK_OAK_PLANKS);
		p.put(6,2,-8,POTTED_CORNFLOWER);
		p.box(4,1,-3,4,1,-2,ACACIA_PLANKS);
		p.put(4,2,-3,POTTED_FERN);
		p.put(4,2,-2,LANTERN);
		p.box(8,1,-4,8,1,-2,MOSS_BLOCK);
		p.put(8,2,-4,AZALEA);
		p.put(8,2,-2,FLOWERING_AZALEA);

		// Keep the middle of the pergola open. Two trails run over the eaves onto the street.
		p.box(8,6,-5,9,6,-1,AZALEA_LEAVES);
		p.box(6,6,-2,9,6,-1,FLOWERING_AZALEA_LEAVES);
		p.box(8,4,0,8,6,0,AZALEA_LEAVES);
		p.box(10,2,-3,10,6,-3,AZALEA_LEAVES);
		p.put(10,3,-3,FLOWERING_AZALEA_LEAVES);
		p.box(4,6,-11,6,6,-9,AZALEA_LEAVES);
		p.box(5,4,-10,5,6,-10,FLOWERING_AZALEA_LEAVES);
		p.box(-10,6,-2,-10,7,0,AZALEA_LEAVES);
		p.box(-10,2,0,-10,5,0,AZALEA_LEAVES);
		p.box(-9,7,0,-6,7,0,FLOWERING_AZALEA_LEAVES);
		p.box(-8,5,0,-8,6,0,AZALEA_LEAVES);
	}
}
