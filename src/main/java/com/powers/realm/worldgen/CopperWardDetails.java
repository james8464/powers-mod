package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Garden-facing rooms of the infirmary. The hall hearth shares its back
 * with the ward's linen cupboard and draws through a hollow chimney. */
final class CopperWardDetails {
	private static final Block BEAM=Blocks.DARK_OAK_WOOD,TIE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD,IVORY=Blocks.SMOOTH_SANDSTONE;
	private static final Block BRACE=Blocks.DARK_OAK_STAIRS,BONE=Blocks.SMOOTH_SANDSTONE_STAIRS;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block LIP=Blocks.CUT_COPPER_SLAB.waxed().unaffected();
	private static final Block FLASHING=Blocks.CUT_COPPER_STAIRS.waxed().exposed();
	private static final Block SLATE=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final int[] SIDES={-1,1};

	private CopperWardDetails() {}

	static void paint(KingdomLot p) {
		if (p.near(-12,-17,1,-5)) {
			bay(p);
			beds(p);
			curtains(p);
		}
		if (p.near(-11,-6,11,7)) hall(p);
		if (p.near(-15,-16,4,10)) {
			dormer(p.at(-12,-9,1));
			roofLights(p);
		}
		if (p.near(-2,-6,2,-2)) hearth(p);
	}

	private static void bay(KingdomLot p) {
		// A continuous oak reveal gives both pillows a view over the herb beds.
		p.box(-10,5,-14,0,9,-14,OAK);
		for (int x=-9;x<=-1;x++) {
			p.across(x,6,-14,Blocks.GLASS_PANE);
			p.across(x,7,-14,Blocks.GLASS_PANE);
			p.across(x,8,-14,Math.abs(x+5)>=3 ? Blocks.STAINED_GLASS_PANE.orange() : Blocks.GLASS_PANE);
			p.corbel(x,5,-15,BONE,SOUTH);
			p.stair(x,9,-15,Blocks.ACACIA_STAIRS,SOUTH);
		}
		p.box(-10,10,-15,0,10,-15,BEAM);
		p.box(-9,9,-13,-1,9,-13,TIE);
		for (int s:SIDES) {
			int x=-5+s*5;
			p.box(x,5,-13,x,8,-13,BEAM);
			p.corbel(x-s,8,-13,Blocks.OAK_STAIRS,s<0?WEST:EAST);
			p.box(x,5,-15,x,9,-15,TIE);
			p.put(x,9,-15,BRASS);
			p.put(x,5,-15,COPPER);
			p.box(x,1,-15,x,3,-15,Blocks.TUFF_BRICKS);
			p.put(x,4,-15,Blocks.CHISELED_STONE_BRICKS);
			p.corbel(x-s,4,-15,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
			int slit=-5+s*3;
			p.across(slit,2,-14,Blocks.IRON_BARS);
			p.put(slit,2,-13,Blocks.OCHRE_FROGLIGHT);
			p.put(slit,3,-14,Blocks.POLISHED_ANDESITE);
		}
		p.box(-6,1,-15,-4,1,-15,Blocks.TUFF_BRICKS);
		p.box(-5,2,-15,-5,4,-15,Blocks.STONE_BRICKS);
		p.put(-5,4,-15,Blocks.CHISELED_STONE_BRICKS);
		p.put(-5,5,-15,BEAM);
		p.put(-5,5,-16,BRASS);
		p.hanging(-5,4,-16);
		// The exposed gable above the window carries a small louvred vent.
		p.box(-6,16,-14,-4,18,-14,BEAM);
		for (int y=16;y<=18;y++) {
			p.put(-5,y,-15,Blocks.ACACIA_SLAB);
			p.put(-6,y,-15,TIE);
			p.put(-4,y,-15,TIE);
		}
		p.put(-5,19,-15,BRASS);
	}

	private static void beds(KingdomLot p) {
		for (int x:new int[]{-6,-3}) {
			p.put(x,5,-13,Blocks.STRIPPED_OAK_LOG);
			p.stair(x,6,-13,Blocks.OAK_STAIRS,NORTH);
			p.put(x,4,-10,Blocks.STRIPPED_ACACIA_WOOD);
		}
		for (int x:new int[]{-7,-2}) {
			p.put(x,5,-12,TIE);
			p.put(x,6,-12,Blocks.POTTED_ORANGE_TULIP);
		}
		p.box(-5,5,-13,-4,5,-13,OAK);
		p.put(-5,6,-13,Blocks.FLOWER_POT);
		p.put(-4,4,-11,BRASS);

		// A direct neighbour signal keeps the reading lamp independent of
		// the patient bell. The lever sits on the outer bedside cabinet.
		p.box(-1,5,-12,-1,5,-11,BEAM);
		p.put(-1,6,-12,Blocks.REDSTONE_LAMP);
		p.put(-1,7,-12,Blocks.ACACIA_SLAB);
		p.c.state(-1,6,-11,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH));
	}

	private static void curtains(KingdomLot p) {
		// Gather the linen under two brass rings, clear of the sightline.
		for (int x=-8;x<=-2;x++) p.across(x,8,-9,Blocks.DARK_OAK_FENCE);
		for (int s:SIDES) {
			int x=-5+4*s;
			p.put(x,8,-9,BRASS);
			p.put(x,9,-9,Blocks.IRON_CHAIN);
			p.box(x,5,-9,x,7,-9,Blocks.WOOL.white());
			p.put(x,6,-9,Blocks.WOOL.orange());
			p.put(x-s,7,-9,Blocks.WOOL.white());
			p.shutter(x,6,-8,Blocks.ACACIA_TRAPDOOR);
			p.corbel(x-s,8,-6,Blocks.OAK_STAIRS,s<0?WEST:EAST);
			p.put(x,9,-6,BRASS);
			p.put(x,9,-11,BRASS);
		}
		p.box(-8,10,-11,-1,12,-6,TIE);
		p.box(-7,10,-10,-2,11,-7,Blocks.AIR);
		p.box(-7,12,-10,-2,12,-7,Blocks.BIRCH_PLANKS);
		for (int x:new int[]{-7,-2}) for (int z=-10;z<=-7;z++)
			p.corbel(x,11,z,Blocks.SPRUCE_STAIRS,x< -5?WEST:EAST);
		for (int x:new int[]{-6,-3}) {
			p.put(x,12,-9,Blocks.OCHRE_FROGLIGHT);
			p.put(x,11,-9,Blocks.COPPER_GRATE.waxed().exposed());
		}
	}

	private static void hall(KingdomLot p) {
		// Short hammer beams at the ends leave the apothecary aisle open.
		for (int x:new int[]{-9,-4,3,10}) {
			for (int z:new int[]{0,5}) {
				p.corbel(x,8,z==0?-1:6,BRACE,z==0?SOUTH:NORTH);
				p.put(x,8,z,Blocks.DARK_OAK_SLAB);
			}
			p.box(x,10,1,x,10,4,OAK);
		}
		for (int x:new int[]{-7,0,7}) {
			p.box(x-1,10,1,x+1,10,4,Blocks.BIRCH_PLANKS);
			for (int s:SIDES) {
				p.box(x+s,10,1,x+s,10,4,TIE);
				p.corbel(x+s,9,2,Blocks.OAK_STAIRS,s<0?WEST:EAST);
				p.c.state(x+s,9,3,Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
						.setValue(BlockStateProperties.HALF,Half.TOP));
			}
			p.put(x,10,2,BRASS);
			p.put(x,10,4,COPPER);
		}
		// Patient registers and the little desk facing the ward door.
		p.box(-10,5,-3,-8,5,-3,TIE);
		p.box(-10,6,-3,-9,7,-3,Blocks.BOOKSHELF);
		p.workstation(-10,8,-3,Blocks.SPRUCE_SHELF);
		p.put(-8,6,-3,Blocks.LANTERN);
		p.box(-8,9,-3,-2,9,-3,BEAM);
		p.put(-7,8,-3,COPPER);
		p.put(-2,8,-3,COPPER);
		p.corbel(-6,8,-3,BRACE,WEST);
		p.corbel(-3,8,-3,BRACE,EAST);
		for (int x:new int[]{-10,-9,-8}) {
			p.put(x,4,-1,TIE);
			p.put(x,4,-2,Blocks.SPRUCE_PLANKS);
		}
		p.box(3,4,3,10,4,3,TIE);
		p.box(3,4,4,10,4,4,OAK);
		p.put(3,4,3,BRASS);
		p.put(10,4,3,BRASS);
		p.workstation(6,7,-3,Blocks.SPRUCE_SHELF);
		p.put(7,6,-3,Blocks.POTTED_RED_MUSHROOM);
		p.box(2,4,-3,3,4,0,Blocks.SMOOTH_STONE);
		p.box(4,4,-2,6,4,0,Blocks.POLISHED_ANDESITE);
		p.put(2,4,0,BRASS);
		p.put(6,4,0,BRASS);
		p.box(3,5,-3,3,7,-3,TIE);
		p.workstation(3,6,-3,Blocks.SPRUCE_SHELF);
		p.put(3,8,-3,BRASS);
	}

	private static void hearth(KingdomLot p) {
		// A stone firebox, a solid sill and a guard across the opening.
		p.box(-1,4,-5,1,22,-3,Blocks.BRICKS);
		p.box(-1,4,-3,1,4,-2,Blocks.POLISHED_ANDESITE);
		p.box(-1,5,-5,1,7,-5,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.put(0,4,-4,Blocks.HAY_BLOCK);
		p.c.state(0,5,-4,Blocks.CAMPFIRE.defaultBlockState()
				.setValue(BlockStateProperties.LIT,true).setValue(BlockStateProperties.SIGNAL_FIRE,true));
		p.across(0,5,-3,Blocks.IRON_BARS);
		p.put(0,6,-3,Blocks.AIR);
		p.box(-1,7,-3,1,7,-3,SLATE);
		p.put(0,7,-3,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(-1,7,-2,1,7,-2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		for (int s:SIDES) {
			p.put(s,5,-3,Blocks.POLISHED_TUFF);
			p.put(s,6,-3,Blocks.TUFF_BRICKS);
			p.corbel(s,6,-2,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
			p.stair(s,8,-3,Blocks.BRICK_STAIRS,s<0?EAST:WEST);
			p.put(s,8,-5,Blocks.POLISHED_ANDESITE);
		}
		p.put(0,8,-3,BRASS);
		p.put(0,6,-5,Blocks.CHISELED_TUFF_BRICKS);
		// The same flue emerges behind the valley. Keep its bore open
		// through the roof and four slots between the posts of the cap.
		p.box(-1,16,-5,1,16,-3,COPPER);
		p.box(-1,21,-5,1,21,-3,SLATE);
		p.box(-1,23,-5,1,23,-3,Blocks.AIR);
		for (int s:SIDES) {
			p.stair(2*s,16,-4,FLASHING,s<0?EAST:WEST);
			p.corbel(s*2,21,-4,Blocks.BRICK_STAIRS,s<0?EAST:WEST);
			p.corbel(0,21,-4+2*s,Blocks.BRICK_STAIRS,s<0?SOUTH:NORTH);
			p.put(s,23,-5,Blocks.BRICK_WALL);
			p.put(s,23,-3,Blocks.BRICK_WALL);
		}
		p.box(-1,24,-5,1,24,-3,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		p.box(0,6,-4,0,24,-4,Blocks.AIR);
		// A guard stops a rooftop visitor dropping all the way to the grate.
		p.across(0,22,-4,Blocks.IRON_BARS);
	}

	// The linen loft looks over the narrow side of the building. Depth is
	// stepped back to meet each course of acacia, right up to the valley.
	private static final int[] SLOPE={19,17,16,14,13,12,11,10};

	private static void dormer(KingdomLot p) {
		for (int x=-4;x<=4;x++) {
			int d=Math.abs(x),y=19-d;
			for (int z=-5;z<=2;z++) {
				int low=SLOPE[z+5];
				if (low>=y) continue;
				if (z<=0 && low+1<y) p.box(x,low+1,z,x,y-1,z,d>=3?BEAM:Blocks.ACACIA_PLANKS);
				if (z>0) p.put(x,y-1,z,BEAM);
				if (d==0) {
					p.put(0,y,z,z==2?IVORY:COPPER);
					p.put(0,y+1,z,z==2?Blocks.SMOOTH_SANDSTONE_SLAB:LIP);
				} else {
					Block tile=z==2 ? BONE : z==-1 ? FLASHING : Blocks.ACACIA_STAIRS;
					p.stair(x,y,z,tile,x<0?EAST:WEST);
				}
			}
		}
		p.box(-3,13,1,3,13,1,TIE);
		for (int x=-2;x<=2;x++) {
			p.box(x,14,-1,x,15,-1,Blocks.OCHRE_FROGLIGHT);
			p.across(x,14,0,Blocks.GLASS_PANE);
			p.across(x,15,0,Blocks.STAINED_GLASS_PANE.orange());
			p.stair(x,13,2,Blocks.ACACIA_STAIRS,NORTH);
		}
		p.box(0,14,0,0,17,0,BEAM);
		p.put(0,16,1,BRASS);
		for (int s:SIDES) {
			// The deep sill is carried down to two stone shoes either side
			// of the ward window. Its centre stays open for the planter.
			p.box(s*3,1,0,s*3,3,0,Blocks.TUFF_BRICKS);
			p.put(s*3,4,0,Blocks.CHISELED_STONE_BRICKS);
			p.box(s*3,5,0,s*3,10,0,TIE);
			p.put(s*3,9,0,BRASS);
			p.corbel(s*3,10,1,BRACE,NORTH);
			p.stair(s*3,1,1,Blocks.STONE_BRICK_STAIRS,NORTH);
			p.put(s*3,11,0,BEAM);
			p.box(s*3,14,1,s*3,15,1,OAK);
			p.put(s*3,13,1,BRASS);
			p.corbel(s*3,12,1,BRACE,NORTH);
			p.shutter(s*2,14,1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(s*2,15,1,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(s,16,1,BRACE,s<0?WEST:EAST);
		}
	}

	private static void roofLights(KingdomLot p) {
		// A short, vented ridge above the waiting room. The copper hood
		// carries on past both cheeks to keep rain off the grille.
		p.box(-7,20,1,-3,22,6,BEAM);
		p.box(-6,21,2,-4,21,5,Blocks.OCHRE_FROGLIGHT);
		for (int s:SIDES) {
			int x=-5+2*s;
			for (int z:new int[]{2,3,5}) {
				p.put(x,21,z,Blocks.COPPER_GRATE.waxed().exposed());
				p.put(x,20,z,TIE);
			}
			p.put(x,21,4,BRASS);
			for (int z=0;z<=7;z++) {
				boolean end=z==0 || z==7;
				p.stair(x,23,z,end?BONE:FLASHING,s<0?EAST:WEST);
				p.stair(x+s,22,z,end?BONE:FLASHING,s<0?EAST:WEST);
				p.put(x-s,23,z,end?IVORY:COPPER);
				p.put(x-s,24,z,LIP);
			}
		}
		p.box(-5,23,0,-5,23,7,BEAM);
		p.box(-5,24,0,-5,24,7,COPPER);
		p.put(-5,24,0,BRASS);
		p.put(-5,24,7,BRASS);
		// A glazed roof light on the other side of the linen loft. Lead
		// bars separate the two panes and run down to a copper drip edge.
		for (int z=-12;z<=-7;z++) {
			boolean edge=z==-12 || z==-7;
			p.put(0,13,z,edge?BEAM:Blocks.OCHRE_FROGLIGHT);
			p.put(1,12,z,edge?BEAM:Blocks.OCHRE_FROGLIGHT);
			p.put(2,12,z,COPPER);
			p.stair(2,13,z,FLASHING,WEST);
			if (edge || z==-10) {
				p.stair(0,15,z,FLASHING,WEST);
				p.stair(1,14,z,FLASHING,WEST);
				p.put(0,14,z,BEAM);
				p.put(1,13,z,BEAM);
			} else {
				p.box(0,14,z,0,15,z,Blocks.STAINED_GLASS.orange());
				p.box(1,13,z,1,14,z,Blocks.STAINED_GLASS.yellow());
			}
		}
	}
}
