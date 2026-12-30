package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.OrangeNeighbours.BEAM;
import static com.powers.realm.worldgen.OrangeNeighbours.CAP;
import static com.powers.realm.worldgen.OrangeNeighbours.CLAY;
import static com.powers.realm.worldgen.OrangeNeighbours.RIB;
import static com.powers.realm.worldgen.OrangeNeighbours.SIDES;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BLAST_FURNACE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CHISELED_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POTTED_ORANGE_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS_PANE;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Two amber bays flank the clock tower. */
final class OrangeClockmaker {
	private OrangeClockmaker() {}

	// Two amber work bays flank a deep clock case. The dial is read from
	// the avenue. Its pendulum and the weights can be seen from the shop.
	static void paint(KingdomLot p) {
		OrangeNeighbours.shell(p,9,11);
		p.box(-8,6,-10,8,6,-2,SPRUCE_PLANKS);
		for (int z:new int[]{-11,-1}) p.box(-8,6,z,8,6,z,BEAM);
		for (int s:SIDES) {
			p.box(s*9,6,-10,s*9,6,-2,BEAM);
			var end=p.at(s*9,-6,s>0?3:1);
			for (int y:new int[]{1,7}) {
				OrangeNeighbours.casement(end,y);
				OrangeNeighbours.casement(p.at(s*5,-11,2),y);
			}
			for (int z:new int[]{-10,-3}) p.box(s*9,2,z,s*9,10,z,BEAM);
			for (int z:new int[]{-1,-11}) {
				p.box(s*9,1,z,s*9,11,z,BEAM);
				p.put(s*9,1,z,Blocks.POLISHED_TUFF);
				p.put(s*9,6,z,CAP);
			}
			for (int z:new int[]{-4,-9}) {
				p.box(s*9,7,z,s*9,10,z,CLAY);
				p.corbel(s*10,11,z,DARK_OAK_STAIRS,s>0?WEST:EAST);
			}
			amberBay(p,s);
		}
		OrangeNeighbours.entrance(p,SPRUCE_DOOR);
		OrangeWorkshopRoofs.clock(p);
		dial(p);
		balcony(p);
		bench(p);
	}

	private static final String[] HOURS={
			"  +*+  ",
			" +.#.+ ",
			"+..#..+",
			"*..O##*",
			"+.....+",
			" +...+ ",
			"  +*+  "
	};

	private static void dial(KingdomLot p) {
		p.box(-3,7,-1,3,13,-1,CLAY);
		for (int row=0;row<HOURS.length;row++) for (int col=0;col<7;col++) {
			int x=col-3,y=13-row;
			char tile=HOURS[row].charAt(col);
			if (tile==' ') continue;
			boolean rim=tile=='*' || tile=='+';
			p.put(x,y,rim?0:-1,switch (tile) {
				case '+' -> BEAM;
				case '*' -> OCHRE_FROGLIGHT;
				case '#' -> Blocks.POLISHED_BLACKSTONE;
				case 'O' -> Blocks.CHISELED_COPPER.waxed().unaffected();
				default -> Blocks.SMOOTH_SANDSTONE;
			});
		}
		for (int s:SIDES) {
			p.box(s*4,1,0,s*4,14,0,Blocks.POLISHED_DIORITE);
			p.box(s*4,3,0,s*4,11,0,QUARTZ_PILLAR);
			p.put(s*4,1,0,Blocks.CHISELED_STONE_BRICKS);
			p.put(s*4,12,0,CHISELED_QUARTZ_BLOCK);
			p.put(s*4,13,0,CAP);
			p.box(s*3,2,-1,s*3,6,-1,BEAM);
			p.corbel(s*3,5,0,ACACIA_STAIRS,s<0?WEST:EAST);
			p.box(s*2,2,-1,s*2,4,-1,CLAY);
			p.put(s*2,1,0,Blocks.POLISHED_ANDESITE_STAIRS);
			p.put(s*2,4,0,BEAM);
			p.hanging(s*2,3,0);
			p.corbel(s,4,0,Blocks.SMOOTH_SANDSTONE_STAIRS,s<0?WEST:EAST);
			p.box(s,5,0,s*3,5,0,RIB);
			p.stair(s*3,6,0,ACACIA_STAIRS,s<0?EAST:WEST);
			p.put(s*2,6,0,Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		p.put(0,5,0,CHISELED_RED_SANDSTONE);
		p.put(0,6,0,Blocks.CHISELED_COPPER.waxed().exposed());
	}

	// A recessed balcony avoids the repair scaffold immediately west.
	private static void balcony(KingdomLot p) {
		p.box(-3,6,-12,3,6,-10,DARK_OAK_PLANKS);
		p.box(-2,6,-11,2,6,-11,SPRUCE_PLANKS);
		p.box(-2,7,-11,2,10,-11,AIR);
		p.box(-2,7,-10,2,10,-10,CLAY);
		OrangeNeighbours.door(p,0,7,-10,SPRUCE_DOOR,NORTH);
		p.put(0,9,-10,STAINED_GLASS.orange());
		p.box(-3,11,-12,3,11,-12,BEAM);
		for (int x=-2;x<=2;x++) p.across(x,7,-12,DARK_OAK_FENCE);
		for (int s:SIDES) {
			p.box(s*2,7,-10,s*2,10,-10,BEAM);
			for (int y=8;y<=9;y++) p.across(s,y,-10,STAINED_GLASS_PANE.yellow());
			p.box(s*3,7,-12,s*3,11,-12,BEAM);
			p.put(s*3,8,-12,CAP);
			p.corbel(s*3,5,-12,DARK_OAK_STAIRS,SOUTH);
			p.corbel(s*3,4,-11,ACACIA_STAIRS,SOUTH);
			p.corbel(s*2,10,-12,ACACIA_STAIRS,s<0?WEST:EAST);
			p.hanging(s*2,9,-12);
		}
		p.box(-3,10,-10,3,10,-10,BEAM);
		p.put(1,10,-9,BEAM);
		p.hanging(1,9,-9);
	}

	private static void bench(KingdomLot p) {
		// Walk in, turn left and ascend north. The last tread is flush with the upper floor.
		p.box(-7,6,-8,-6,6,-5,AIR);
		for(int x=-7;x<=-6;x++) for(int step=1;step<=6;step++) {
			int z=-2-step;
			if(step>1) p.box(x,1,z,x,step-1,z,SPRUCE_PLANKS);
			p.stair(x,step,z,SPRUCE_STAIRS,Direction.NORTH);
		}
		for(int z=-8;z<=-5;z++) {
			p.at(-8,z,1).across(0,7,0,DARK_OAK_FENCE);
			p.at(-5,z,1).across(0,7,0,DARK_OAK_FENCE);
			if(z<-6) p.workstation(-6,1,z,BARREL);
		}
		p.box(-7,7,-4,-5,7,-4,BOOKSHELF);
		p.put(-5,8,-4,LANTERN);
		p.box(-1,1,-10,1,4,-10,BEAM);
		p.box(-2,5,-10,2,5,-10,SPRUCE_PLANKS);
		p.box(-4,1,-10,-2,1,-10,BARREL);
		p.workstation(-4,2,-10,GRINDSTONE);
		p.put(-3,2,-10,LANTERN);
		p.box(-2,1,-7,1,1,-4,CARPET.orange());
		p.box(-1,1,-6,0,1,-5,CARPET.red());
		p.box(8,7,-9,8,7,-4,SPRUCE_PLANKS);
		p.put(8,8,-8,LANTERN);
		p.put(8,8,-4,POTTED_WHITE_TULIP);
		p.box(8,8,-9,8,10,-9,BOOKSHELF);
		p.box(8,10,-8,8,10,-3,BEAM);
		p.box(8,7,-3,8,9,-3,BOOKSHELF);
		p.put(0,4,-10,CHISELED_RED_SANDSTONE);
		p.box(0,2,-10,0,3,-10,IRON_CHAIN);
		p.put(0,1,-10,OCHRE_FROGLIGHT);
		p.box(3,1,-10,8,1,-10,SPRUCE_PLANKS);
		p.workstation(3,1,-10,SMITHING_TABLE);
		p.workstation(4,1,-10,BLAST_FURNACE);
		p.workstation(5,2,-10,GRINDSTONE);
		p.put(7,2,-10,POTTED_WHITE_TULIP);
		p.workstation(8,1,-10,BARREL);
		p.box(3,1,-6,6,1,-6,DARK_OAK_PLANKS);
		p.put(3,2,-6,LANTERN);
		p.put(5,2,-6,HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.stair(5,1,-7,ACACIA_STAIRS,Direction.NORTH);
		p.box(8,1,-4,8,4,-2,BOOKSHELF);
		for(int s:SIDES) {
			p.put(s*3,5,-5,IRON_CHAIN);
			p.hanging(s*3,4,-5);
			p.box(s*2,7,-10,s*2,9,-10,BOOKSHELF);
			p.put(s*3,7,-10,SPRUCE_PLANKS);
			p.put(s*3,8,-10,s>0?POTTED_ORANGE_TULIP:LANTERN);
		}
		p.box(0,13,-5,0,21,-5,IRON_CHAIN);
		p.box(-1,12,-5,1,12,-5,CAP);
		for(int x=-1;x<=1;x++) p.hanging(x,11,-5);
		OrangeNeighbours.daybed(p,6,7,-9,WOOL.red());
		p.box(-2,7,-7,2,7,-4,CARPET.red());
		p.box(-1,7,-6,1,7,-5,CARPET.orange());
		p.box(4,7,-2,6,7,-2,SPRUCE_PLANKS);
		p.workstation(5,7,-2,CARTOGRAPHY_TABLE);
		p.put(6,8,-2,LANTERN);
		p.stair(5,7,-3,OAK_STAIRS,Direction.NORTH);
		// A balance and parts drawers beside the escapement.
		for (int s:SIDES) {
			p.box(s*2,2,-10,s*2,4,-10,RIB);
			p.box(s,3,-9,s,4,-9,IRON_CHAIN);
			p.put(s,s<0?1:2,-9,Blocks.CHISELED_COPPER.waxed().exposed());
			if (s<0) p.put(s,2,-9,IRON_CHAIN);
			p.box(s*3,5,-8,s*3,5,-3,BEAM);
			p.box(s*3,10,-10,s*3,10,-1,BEAM);
			p.box(s*3,10,-3,s*3,11,-3,RIB);
		}
		p.box(-2,5,-9,2,5,-9,BEAM);
		for (int s:SIDES) p.put(s,5,-9,CAP);
		p.put(0,5,-9,CHISELED_RED_SANDSTONE);
		p.put(4,1,-8,Blocks.CHIPPED_ANVIL);
		p.box(8,1,-9,8,1,-7,BARREL);
		p.put(8,2,-9,Blocks.COPPER_GRATE.waxed().exposed());
		p.workstation(8,2,-7,Blocks.STONECUTTER);
		p.box(3,4,-10,8,4,-10,BEAM);
		p.corbel(8,3,-10,SPRUCE_STAIRS,NORTH);
		p.put(6,5,-10,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(4,6,-7,7,6,-7,BEAM);
	}

	private static void amberBay(KingdomLot p,int s) {
		int x=6*s;
		for (int u=x-1;u<=x+1;u++) {
			p.put(u,1,0,Blocks.POLISHED_ANDESITE);
			p.put(u,6,0,u==x?CAP:BEAM);
			p.put(u,11,0,BEAM);
			for (int y:new int[]{2,7}) {
				for (int h=0;h<4;h++) p.across(u,y+h,-1,u==x && h<3?STAINED_GLASS_PANE.yellow():OrangeNeighbours.AMBER);
				p.corbel(u,y+3,0,u==x?ACACIA_STAIRS:DARK_OAK_STAIRS,NORTH);
			}
		}
		p.box(8*s,2,0,8*s,10,0,BEAM);
		p.put(8*s,1,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(8*s,6,0,CAP);
		p.box(8*s,2,-1,8*s,10,-1,CLAY);
		p.box(4*s,2,-1,4*s,10,-1,BEAM);
		p.corbel(9*s,10,0,ACACIA_STAIRS,NORTH);
		p.put(9*s,6,0,CHISELED_RED_SANDSTONE);
		p.shutter(9*s,7,0,Blocks.SPRUCE_TRAPDOOR);
	}
}
