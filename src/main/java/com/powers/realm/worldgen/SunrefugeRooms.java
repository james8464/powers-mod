package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.SunrefugeCourt.SIDES;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

final class SunrefugeRooms {
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_WOOD, BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block BRICK=Blocks.STONE_BRICKS, PALE=Blocks.SMOOTH_SANDSTONE;
	private static final Block GOLD=Blocks.GOLD_BLOCK, STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block TRIM=Blocks.SMOOTH_SANDSTONE_STAIRS, LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final Block WHITE=Blocks.CARPET.white(), HONEY=Blocks.CARPET.yellow();

	private SunrefugeRooms() {}

	static void paint(KingdomLot p) {
		for (int x=-9;x<=9;x++) for (int z=-11;z<=6;z++) {
			boolean border=Math.abs(x)==9 || z==-11;
			boolean parquet=((x+z)&1)==0;
			p.put(x,0,z,border?POST:parquet?Blocks.OAK_LOG:Blocks.OAK_PLANKS);
			if (Math.abs(x)<=2 && z>=-4) p.put(x,1,z,parquet?HONEY:WHITE);
		}
		for (int z:new int[]{-10,-5,1,6}) truss(p,z);
		for (int s:SIDES) {
			p.box(6*s,8,-10,6*s,8,6,POST);
			p.box(6*s,9,-10,6*s,9,6,BEAM);
			p.box(5*s,11,-10,5*s,11,6,BEAM);
			for (int z:new int[]{-4,-3,0,2,3,4}) p.stair(s*5,1,z,Blocks.OAK_STAIRS,s<0?WEST:EAST);
			p.box(s*8,1,2,s*8,3,5,Blocks.BOOKSHELF);
			p.box(s*8,4,2,s*8,4,5,BEAM);
			p.at(8*s,1,s<0?3:1).workstation(0,1,0,Blocks.LECTERN);
			p.put(8*s,1,-5,Blocks.BARREL);
			p.put(8*s,2,-5,Blocks.LANTERN);
			p.box(8*s,1,-8,8*s,1,-6,OAK);
			p.workstation(8*s,2,-7,Blocks.BREWING_STAND);
		}
		dais(p);
		if (p.near(-15,-9,-10,3)) kitchen(p);
		if (p.near(10,-8,15,3)) records(p);
	}

	// The oak ceiling is open to the ridge. Double stone feet take the
	// thrust of the trusses. Keep the lanterns out of the view of the seat.
	private static void truss(KingdomLot p,int z) {
		for (int s:SIDES) {
			int x=6*s;
			p.box(x,1,z,x+s,7,z,BRICK);
			p.box(x,1,z,x+s,1,z,Blocks.POLISHED_ANDESITE);
			p.box(x,6,z,x+s,6,z,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,7,z,x+s,7,z,Blocks.POLISHED_TUFF);
			p.corbel(5*s,6,z,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
			p.put(5*s,7,z,BRICK);
			p.corbel(4*s,7,z,BRACE,s<0?WEST:EAST);
			p.box(5*s,9,z,5*s,13,z,POST);
			p.box(6*s,9,z,7*s,11,z,BEAM);
			p.corbel(4*s,11,z,BRACE,s<0?WEST:EAST);
			p.box(4*s,12,z,4*s,15,z,BEAM);
			p.box(3*s,14,z,3*s,16,z,BEAM);
			p.box(2*s,15,z,2*s,18,z,POST);
			p.box(s,17,z,s,19,z,POST);
			if (z==-10) continue;
			p.box(3*s,6,z,3*s,7,z,Blocks.IRON_CHAIN);
			p.hanging(3*s,5,z);
		}
		p.box(-8,8,z,8,8,z,POST);
		p.box(-5,9,z,5,9,z,BEAM);
		p.box(-3,15,z,3,15,z,POST);
		p.box(0,15,z,0,20,z,OAK);
		p.put(0,15,z,STUD);
		if (z!= -10) for (int s:SIDES) p.put(3*s,8,z,STUD);
	}

	private static void dais(KingdomLot p) {
		mosaic(p,-5,new String[]{"..*..",".....","..A.A","A/=/=","==A=="});
		mosaic(p,5,new String[]{"...*.","./...","/W.//","AA/W=","=AAA="});
		p.box(-4,1,-10,4,1,-6,Blocks.CUT_SANDSTONE);
		p.box(-3,2,-10,3,2,-7,PALE);
		for (int x=-4;x<=4;x++) p.stair(x,1,-5,Math.abs(x)==4?BRACE:TRIM,NORTH);
		for (int x=-3;x<=3;x++) p.stair(x,2,-6,Math.abs(x)==3?Blocks.OAK_STAIRS:TRIM,NORTH);
		for (int s:SIDES) {
			p.put(s*4,2,-6,Blocks.CHISELED_SANDSTONE);
			p.put(s*4,3,-6,Blocks.LANTERN);
			p.box(2*s,3,-10,2*s,8,-10,POST);
			p.box(2*s,3,-9,2*s,5,-9,Blocks.CUT_SANDSTONE);
			p.put(2*s,6,-9,STUD);
			p.put(2*s,7,-9,LAMP);
			p.put(2*s,8,-9,Blocks.SMOOTH_SANDSTONE_SLAB);
			p.box(s,3,-9,s,6,-9,PALE);
			p.put(s,7,-9,GOLD);
			p.put(s,3,-8,Blocks.CHISELED_SANDSTONE);
			p.stair(s,4,-8,TRIM,NORTH);
			p.put(s,3,-7,Blocks.SMOOTH_SANDSTONE_SLAB);
			p.workstation(s*2,5,-8,Blocks.WALL_BANNER.yellow());
		}
		p.box(-2,8,-10,2,8,-10,BEAM);
		p.box(0,3,-9,0,7,-9,GOLD);
		p.put(0,3,-8,GOLD);
		p.put(0,4,-9,Blocks.HONEYCOMB_BLOCK);
		p.put(0,8,-9,Blocks.CHISELED_SANDSTONE);
		p.put(0,9,-9,Blocks.SMOOTH_SANDSTONE_SLAB);
	}

	// A sunrise over the terraces and the pale ridge behind the pass.
	private static void mosaic(KingdomLot p,int x,String[] rows) {
		p.box(x-2,2,-10,x+2,7,-10,OAK);
		p.box(x-2,2,-9,x+2,2,-9,POST);
		for (int i=0;i<rows.length;i++) for (int j=0;j<5;j++) {
			Block tile=switch (rows[i].charAt(j)) {
				case '*' -> LAMP;
				case '/' -> Blocks.DYED_TERRACOTTA.yellow();
				case '=' -> Blocks.HONEYCOMB_BLOCK;
				case 'A' -> Blocks.DYED_TERRACOTTA.brown();
				case 'W' -> Blocks.CALCITE;
				default -> Blocks.DYED_TERRACOTTA.lightBlue();
			};
			p.put(x-2+j,7-i,-9,tile);
		}
		p.box(x-2,8,-9,x+2,8,-9,POST);
		p.box(x-2,2,-8,x+2,2,-8,Blocks.DARK_OAK_SLAB);
		for (int edge:new int[]{x-3,x+3}) p.box(edge,3,-9,edge,7,-9,POST);
	}

	private static void kitchen(KingdomLot p) {
		p.box(-14,1,-7,-10,1,-7,Blocks.SPRUCE_PLANKS);
		p.workstation(-14,1,-7,Blocks.BARREL);
		p.put(-13,2,-7,Blocks.LANTERN);
		p.put(-12,2,-7,Blocks.CAKE);
		p.put(-10,1,-7,Blocks.CAULDRON);
		p.box(-11,3,-7,-10,4,-7,Blocks.BARREL);
		p.box(-14,1,-6,-14,4,-4,Blocks.BRICKS);
		p.box(-14,5,-5,-14,12,-5,Blocks.BRICKS);
		p.put(-14,9,-5,Blocks.GRANITE);
		p.put(-14,12,-5,Blocks.CHISELED_TUFF_BRICKS);
		p.put(-14,13,-5,Blocks.BRICK_WALL);
		p.put(-14,14,-5,Blocks.BRICK_SLAB);
		var ovens=p.at(-13,-5,3);
		ovens.workstation(-1,1,0,Blocks.SMOKER);
		ovens.workstation(0,1,0,Blocks.FURNACE);
		ovens.workstation(1,1,0,Blocks.SMOKER);
		ovens.box(-1,3,0,1,3,0,BEAM);
		ovens.across(0,2,0,Blocks.IRON_BARS);
		p.put(-14,2,-5,Blocks.SHROOMLIGHT);
		p.put(-13,4,-5,Blocks.FLOWER_POT);
		p.box(-11,1,-5,-10,1,-4,Blocks.OAK_PLANKS);
		p.put(-11,2,-5,WHITE);
		p.put(-10,2,-5,Blocks.FLOWER_POT);
		p.stair(-11,1,-6,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(-14,1,0,-14,1,2,Blocks.BARREL);
		p.put(-14,2,0,Blocks.POTTED_FERN);
		p.put(-14,2,2,Blocks.LANTERN);
		p.workstation(-10,1,2,Blocks.CRAFTING_TABLE);
		p.put(-10,2,2,Blocks.POTTED_DANDELION);
		p.box(-11,1,0,-10,1,0,OAK);
		p.put(-10,2,0,Blocks.FLOWER_POT);
		p.box(-12,4,-2,-12,6,-2,Blocks.IRON_CHAIN);
		p.hanging(-12,3,-2);
	}

	private static void records(KingdomLot p) {
		var bed=Blocks.BED.yellow().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		for (int x:new int[]{11,14}) {
			p.c.state(x,1,-7,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			p.c.state(x,1,-6,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		}
		p.box(10,4,-7,14,4,-7,BEAM);
		p.put(10,1,-7,Blocks.BARREL);
		p.put(10,2,-7,Blocks.LANTERN);
		p.put(13,1,-7,Blocks.BARREL);
		p.put(13,2,-7,Blocks.POTTED_OXEYE_DAISY);
		p.box(10,1,-4,11,4,-4,Blocks.BOOKSHELF);
		p.put(11,4,-4,STUD);
		p.box(13,1,-4,14,1,-4,Blocks.SPRUCE_PLANKS);
		p.put(14,2,-4,Blocks.FLOWER_POT);
		p.put(13,2,-4,Blocks.LANTERN);
		p.box(10,1,-1,10,3,2,Blocks.BOOKSHELF);
		p.box(10,4,-1,10,4,2,POST);
		p.box(14,1,-1,14,1,2,Blocks.OAK_PLANKS);
		p.workstation(14,1,0,Blocks.CARTOGRAPHY_TABLE);
		p.put(14,2,-1,Blocks.POTTED_DANDELION);
		p.put(14,2,2,Blocks.LANTERN);
		p.stair(13,1,0,Blocks.OAK_STAIRS,WEST);
		p.workstation(11,1,2,Blocks.LECTERN);
		p.box(11,1,1,13,1,1,HONEY);
		p.put(12,1,1,WHITE);
	}
}
