package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** The school's first dynamo. Its shattered rim lies beside a still-intact return bench. */
final class RelayVault {
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block RIVET=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block RUST=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block STEEL=Blocks.POLISHED_TUFF;
	private static final Block RUBY=Blocks.STAINED_GLASS.red();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final Block CASE=Blocks.DEEPSLATE_BRICKS;
	private static final Block STRIPE=Blocks.RED_NETHER_BRICKS;

	private RelayVault() {}

	static void build(KingdomLot p) {
		if (!p.near(12,-5,32,10)) return;
		shell(p);
		dynamo(p);
		repairBench(p);
		chamber(p);
		doorway(p);
	}

	private static void shell(KingdomLot p) {
		p.box(12,-12,-5,32,-12,10,Blocks.POLISHED_ANDESITE);
		p.box(13,-11,-4,31,-4,9,Blocks.AIR);
		p.box(12,-3,-5,32,-3,10,Blocks.DEEPSLATE_TILES);
		for (int y=-11;y<=-4;y++) {
			Block wall=switch (y) {
				case -11,-4 -> CASE;
				case -10,-5 -> STEEL;
				case -9 -> STRIPE;
				default -> Blocks.TUFF_BRICKS;
			};
			for (int x:new int[]{12,22,32}) p.box(x,y,-5,x,y,10,wall);
			for (int z:new int[]{-5,10}) p.box(12,y,z,32,y,z,wall);
		}

		// Arched compression ribs stop short of the overhead bus from the dynamo.
		for (int z:new int[]{-4,4,9}) {
			p.box(13,-4,z,31,-4,z,STEEL);
			for (int x:new int[]{13,21,23,31}) {
				int inward=x==13 || x==23 ? 1 : -1;
				p.box(x,-11,z,x,-5,z,CASE);
				p.put(x,-11,z,Blocks.CHISELED_TUFF_BRICKS);
				p.put(x,-8,z,RIVET);
				p.corbel(x+inward,-5,z,Blocks.POLISHED_TUFF_STAIRS,
						inward>0?Direction.WEST:Direction.EAST);
			}
		}
		for (int x:new int[]{17,21}) {
			p.box(x,-11,9,x,-7,9,Blocks.TUFF_BRICKS);
			p.put(x,-9,9,LAMP);
			p.put(x,-8,9,GRATE);
		}
		p.box(18,-11,10,20,-8,10,Blocks.AIR);
		p.box(17,-7,9,21,-7,9,STRIPE);
		p.put(19,-7,9,RIVET);
		p.box(19,-12,0,19,-12,10,STRIPE);
		p.box(19,-12,0,24,-12,0,STRIPE);
		p.put(19,-12,0,RIVET);
		p.put(19,-12,9,BRASS);
		p.box(19,-4,-3,19,-4,9,BRASS);
		for (int z:new int[]{-3,4,8}) {
			p.put(19,-4,z,RIVET);
			p.put(19,-5,z,Blocks.IRON_CHAIN);
			p.hanging(19,-6,z);
		}
	}

	private static void dynamo(KingdomLot p) {
		// Rotating the plan puts the exposed flywheel on the west side of the aisle.
		var wheel=p.at(15,0,3);
		for (int u=-3;u<=3;u++) for (int v=-3;v<=3;v++) {
			int r=u*u+v*v;
			if (r>10) continue;
			int y=-8+v;
			boolean burst=u>=1 && v>=1;
			wheel.put(u,y,-1,burst?Blocks.CRACKED_DEEPSLATE_BRICKS:CASE);
			if (r>=8) {
				if (!burst) wheel.put(u,y,0,u*v==0?RIVET:v<0?RUST:BRASS);
			} else if (r>=4) {
				wheel.put(u,y,0,burst?Blocks.BLACKSTONE:GRATE);
				if (!burst && r==4) wheel.put(u,y,1,RIVET);
			} else {
				wheel.put(u,y,0,u*v==0?LAMP:RUBY);
				wheel.put(u,y,1,r==0?RIVET:RUBY);
			}
		}
		for (int u:new int[]{-2,2}) {
			wheel.box(u,-11,-1,u,-11,1,CASE);
			wheel.put(u,-10,1,Blocks.CHISELED_TUFF_BRICKS);
			wheel.stair(u,-11,2,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
		}
		wheel.box(0,-8,-2,0,-8,-1,BRASS);
		wheel.box(-1,-4,0,1,-4,0,BRASS);
		wheel.box(0,-4,0,0,-4,10,BRASS);
		wheel.put(0,-4,4,RIVET);
		wheel.put(0,-4,7,RIVET);
		wheel.box(2,-12,1,3,-12,3,Blocks.CRACKED_DEEPSLATE_TILES);
		wheel.put(1,-11,2,GRATE);
		wheel.put(2,-11,3,Blocks.DEEPSLATE_TILE_SLAB);
		wheel.put(3,-11,1,RUST);
		wheel.put(3,-10,1,Blocks.DEEPSLATE_TILE_SLAB);
	}

	private static void repairBench(KingdomLot p) {
		var tools=p.at(13,7,3);
		tools.box(-1,-11,0,2,-11,0,Blocks.STRIPPED_SPRUCE_WOOD);
		tools.put(-1,-11,0,Blocks.SMITHING_TABLE);
		tools.workstation(0,-10,0,Blocks.GRINDSTONE);
		tools.put(1,-10,0,Blocks.FLOWER_POT);
		tools.put(2,-10,0,Blocks.LANTERN);
		tools.box(-1,-8,0,2,-8,0,Blocks.SPRUCE_SLAB);
		for (int u:new int[]{-1,2}) tools.put(u,-9,0,Blocks.DARK_OAK_FENCE);
		p.put(15,-11,8,Blocks.CHIPPED_ANVIL);
		p.box(14,-11,9,16,-11,9,Blocks.SPRUCE_PLANKS);
		p.put(15,-10,9,Blocks.RAW_COPPER_BLOCK);
		p.box(14,-8,9,16,-7,9,Blocks.BOOKSHELF);
		p.box(14,-9,9,16,-9,9,Blocks.SPRUCE_SLAB);

		// Behind smoked glass the surviving cells show how many windings were lost.
		for (int x=14;x<=20;x++) {
			p.put(x,-11,-4,CASE);
			p.put(x,-6,-4,STEEL);
			for (int y=-10;y<=-7;y++) {
				boolean rib=x%2==0;
				p.put(x,y,-4,rib?BRASS:x==15?Blocks.TINTED_GLASS:RUBY);
				if (!rib) p.put(x,y,-5,y==-10 || y==-7?GRATE:x==15?CASE:LAMP);
			}
		}
	}

	private static void doorway(KingdomLot p) {
		// Each lever strongly powers the same solid jamb beside the upper door half.
		// The return lever is within reach even if a second player closes the hatch.
		p.box(22,-11,-1,22,-9,1,STEEL);
		p.put(22,-10,2,Blocks.REDSTONE_LAMP);
		p.put(22,-10,1,BRASS);
		for (Direction side:new Direction[]{Direction.WEST,Direction.EAST}) {
			p.state(22+side.getStepX(),-10,1,Blocks.LEVER.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
					.setValue(BlockStateProperties.HORIZONTAL_FACING,side));
		}
		var door=Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
		p.state(22,-11,0,door);
		p.state(22,-10,0,door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		p.box(22,-8,-1,22,-8,1,BRASS);
		p.put(22,-8,0,LAMP);
		p.box(22,-10,5,22,-8,8,Blocks.STAINED_GLASS.gray());
		p.box(22,-10,-3,22,-8,-2,RUBY);
	}

	private static void chamber(KingdomLot p) {
		// Four overhead contacts point at the prototype. Leave the top of the stone open.
		for (int turn=0;turn<4;turn++) {
			var arm=p.at(26,0,turn);
			arm.box(-1,-12,2,1,-12,2,Blocks.SMOOTH_QUARTZ);
			arm.put(1,-12,1,CASE);
			arm.put(0,-12,1,BRASS);
			arm.put(2,-12,2,RIVET);
			arm.box(0,-4,0,0,-4,2,BRASS);
			arm.put(0,-4,2,RIVET);
			arm.put(0,-5,2,Blocks.IRON_CHAIN);
			arm.put(0,-6,2,GRATE);
			arm.put(0,-7,2,Blocks.SEA_LANTERN);
			arm.topSlab(0,-8,2,Blocks.SMOOTH_QUARTZ_SLAB);
		}
		p.put(26,-4,0,Blocks.SEA_LANTERN);
		p.put(26,-11,0,Blocks.LODESTONE);

		// The calibration wall has two rows of five indicators behind blue glass.
		for (int z=-2;z<=2;z++) {
			p.put(31,-11,z,STEEL);
			p.put(31,-8,z,GRATE);
			for (int y:new int[]{-10,-9}) {
				p.put(31,y,z,Blocks.STAINED_GLASS.lightBlue());
				p.put(32,y,z,Blocks.SEA_LANTERN);
			}
		}
		p.box(24,-11,9,30,-9,9,Blocks.BOOKSHELF);
		p.box(24,-8,9,30,-8,9,Blocks.DARK_OAK_SLAB);
		p.box(25,-11,6,29,-11,6,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(27,-11,6,Blocks.CARTOGRAPHY_TABLE);
		p.put(25,-10,6,Blocks.LANTERN);
		p.put(29,-10,6,Blocks.POTTED_FERN);
		p.stair(27,-11,7,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.box(27,-4,4,27,-6,4,Blocks.IRON_CHAIN);
		p.hanging(27,-7,4);
	}
}
