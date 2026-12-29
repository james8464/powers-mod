package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Two files facing the gravel street. Each party stores its own tools under canvas. */
final class CampTents {
	private static final Block CLOTH=Blocks.WOOL.yellow(), BINDING=Blocks.WOOL.white();
	private static final Block POLE=Blocks.STRIPPED_OAK_WOOD;
	private static final Block STAVE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};
	private CampTents() {}

	static void pitch(KingdomLot camp,KingdomLot upper) {
		// Moving uphill from the pickets. The two rows leave space behind the tents for patrols.
		if (camp.near(-17,12,-5,21)) medic(camp.at(-11,17,3));
		if (camp.near(5,12,17,20)) mess(camp.at(11,16,1));
		if (camp.near(-17,2,-5,10)) armourer(camp.at(-11,6,3));
		if (camp.near(5,1,17,9)) fletcher(camp.at(11,5,1));
		if (camp.near(-17,-9,-5,-1)) scout(camp.at(-11,-5,3));
		if (camp.near(5,-10,17,-2)) signals(camp.at(11,-6,1));
		if (upper.near(-17,-21,-5,-13)) relief(upper.at(-11,-17,3));
		if (upper.near(5,-21,17,-13)) tailor(upper.at(11,-17,1));
		if (upper.near(-5,-26,5,-13)) command(upper.at(0,-20,0));
	}

	// The ridgepole projects over the ties. A folded-back flap makes each entrance
	// three blocks wide. The sewn hems meet the short outer pegs at the ground.
	private static void canvas(KingdomLot p,int back,int seam,boolean high) {
		int h=high?7:6;
		p.box(-3,0,-back,3,0,4,Blocks.SPRUCE_PLANKS);
		p.box(-2,0,4,2,0,5,Blocks.COARSE_DIRT);
		p.box(-1,0,4,1,0,6,Blocks.GRAVEL);
		for (int s:SIDES) {
			p.box(s*4,1,-back,s*4,h-4,4,CLOTH);
			for (int u=1;u<=4;u++) {
				int y=h-u;
				var face=s<0?Direction.EAST:Direction.WEST;
				for (int v=-back;v<=4;v++) {
					boolean hem=v==seam && u<4;
					p.put(s*u,y,v,hem?BINDING:CLOTH);
					p.stair(s*u,y+1,v,hem?Blocks.WOOL_STAIRS.white():Blocks.WOOL_STAIRS.yellow(),face);
				}
				p.box(s*u,1,-back,s*u,y,-back,CLOTH);
				if (u>=2) p.box(s*u,1,4,s*u,y,4,CLOTH);
			}
			p.box(2*s,1,4,2*s,h-2,4,POLE);
			p.put(s,h-1,4,CLOTH);
			p.put(2*s,h-2,5,Blocks.WOOL_SLAB.white());
			p.put(3*s,1,5,Blocks.OAK_FENCE);
			p.put(3*s,2,5,Blocks.WOOL_SLAB.yellow());
			p.put(3*s,1,-back-1,Blocks.OAK_FENCE);
			p.box(4*s,1,2,4*s,1,3,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		p.box(0,1,-back,0,h,-back,POLE);
		p.box(0,h-1,-back-1,0,h-1,5,POLE);
		p.box(0,h,-back,0,h+1,4,CLOTH);
		p.put(0,h+1,seam,BINDING);
		p.box(-2,h-2,4,2,h-2,4,POLE);
		p.hanging(0,h-2,5);
		p.put(0,h-2,0,Blocks.IRON_CHAIN);
		p.hanging(0,h-3,0);
		// Two bent ribs carry the load to the skids. Keep the command tent's
		// transverse doorway open through both sides of the final bay.
		bow(p,h,back==5?1:3);
		bow(p,h,1-back);
	}

	private static void bow(KingdomLot p,int h,int v) {
		for (int s:SIDES) {
			p.box(s*3,1,v,s*3,h-3,v,STAVE);
			p.corbel(s*2,h-3,v,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.box(s,h-2,v,s*2,h-2,v,POLE);
		}
		p.put(0,h-2,v,STAVE);
	}

	// A low sill, open shutter and a rolled hem. The vent on the reverse
	// face leaves just enough width between the post and the outside peg.
	private static void vent(KingdomLot p,int s,int back) {
		p.put(s*2,1,-back,POLE);
		p.across(s*2,2,-back,Blocks.OAK_FENCE);
		p.put(s*2,3,-back,STAVE);
		p.at(0,-back,2).shutter(-s*3,2,1,Blocks.SPRUCE_TRAPDOOR);
		p.put(s*2,1,-back-1,Blocks.OAK_SLAB);
	}

	private static void fly(KingdomLot p,int height,Block hem) {
		for (int s:SIDES) {
			p.box(s*2,1,6,s*2,height-2,6,Blocks.SPRUCE_FENCE);
			p.put(s*2,height-1,6,POLE);
		}
		for (int u=-2;u<=2;u++) {
			p.put(u,height,5,Math.abs(u)==2?hem:CLOTH);
			p.put(u,height,6,Math.abs(u)==1?BINDING:hem);
		}
	}

	// Weave the runners into the plank floor to keep the aisle level.
	private static void runner(KingdomLot p,Block dye) {
		p.box(-1,0,-1,1,0,3,dye);
		p.box(-1,0,2,1,0,2,BINDING);
		p.put(0,0,2,dye);
		p.put(0,0,0,BINDING);
	}

	// The western tents face east, so a real bed's headboard is against the outside wall.
	private static void cot(KingdomCanvas c,int z,Block blanket) {
		var bed=blanket.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST);
		c.state(-13,1,z,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		c.state(-12,1,z,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
	}

	private static void medic(KingdomLot p) {
		canvas(p,4,-3,false);
		fly(p,5,BINDING);
		runner(p,Blocks.WOOL.lightBlue());
		for (int s:SIDES) {
			vent(p,s,4);
			// A white cross stitched over the fold is readable from either watch.
			p.box(2*s,4,-1,2*s,4,1,BINDING);
			for (int u=1;u<=3;u++) p.stair(u*s,7-u,0,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			for (int v:new int[]{-1,1}) p.stair(2*s,5,v,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			p.box(3*s,2,-2,3*s,2,-1,Blocks.SPRUCE_SLAB);
			p.put(3*s,1,0,Blocks.BIRCH_PLANKS);
			p.put(3*s,2,0,Blocks.CARPET.white());
		}
		cot(p.c,15,Blocks.BED.white());
		cot(p.c,19,Blocks.BED.white());
		p.box(-2,1,-3,2,1,-3,Blocks.BIRCH_PLANKS);
		p.put(1,2,-3,Blocks.BREWING_STAND);
		p.put(-2,2,-3,Blocks.POTTED_AZURE_BLUET);
		p.put(-2,1,2,Blocks.WATER_CAULDRON);
		p.put(2,1,2,Blocks.BARREL);
		p.put(2,2,2,Blocks.POTTED_POPPY);
		p.put(2,1,5,Blocks.COMPOSTER);
		p.put(-2,1,5,Blocks.WATER_CAULDRON);
		p.box(-1,3,-4,1,3,-4,BINDING);
		p.box(0,2,-4,0,4,-4,BINDING);
	}

	private static void mess(KingdomLot p) {
		canvas(p,4,3,true);
		vent(p,1,4);
		runner(p,Blocks.WOOL.brown());
		// The hearth sits on brick. A shallow copper hood covers both ovens.
		p.box(-3,0,-3,-1,0,0,Blocks.BRICKS);
		p.box(-3,1,-3,-2,1,2,Blocks.OAK_PLANKS);
		p.workstation(-2,1,-2,Blocks.SMOKER);
		p.workstation(-2,1,-1,Blocks.FURNACE);
		p.put(-2,2,1,Blocks.CAKE);
		p.put(-2,2,2,Blocks.FLOWER_POT);
		p.box(2,1,-1,2,1,2,Blocks.SPRUCE_SLAB);
		p.put(2,1,-3,Blocks.HAY_BLOCK);
		p.put(2,2,-3,Blocks.PUMPKIN);
		p.put(1,1,-3,Blocks.BARREL);
		p.put(-2,1,5,Blocks.BARREL);
		p.put(-2,2,5,Blocks.MELON);
		p.put(1,1,-5,Blocks.COMPOSTER);
		p.put(-1,1,-5,Blocks.CAULDRON);
		p.box(-3,2,-2,-3,3,-1,Blocks.BRICKS);
		p.box(-2,3,-2,-2,3,-1,BRASS);
		p.box(-2,4,-2,-2,7,-2,Blocks.BRICKS);
		p.put(-2,8,-2,Blocks.COPPER_GRATE.waxed().exposed());
		p.put(-2,9,-2,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		p.box(-3,3,0,-3,3,2,Blocks.SPRUCE_SLAB);
		p.put(-3,2,0,Blocks.IRON_CHAIN);
		p.put(-3,2,2,Blocks.IRON_CHAIN);
		p.put(-3,1,0,Blocks.CAULDRON);
		p.put(3,1,2,Blocks.BARREL);
		p.put(3,2,2,Blocks.POTTED_RED_MUSHROOM);
		p.box(1,3,-4,2,3,-4,STAVE);
		p.box(1,4,-4,2,4,-4,Blocks.WOOL.orange());
		p.put(1,5,-4,Blocks.WOOL.orange());
	}

	private static void armourer(KingdomLot p) {
		canvas(p,3,-2,false);
		vent(p,1,3);
		p.box(-3,0,-2,0,0,3,Blocks.POLISHED_ANDESITE);
		p.box(-3,1,-2,-3,3,-1,Blocks.TUFF_BRICKS);
		p.box(-2,2,-2,-2,3,-2,Blocks.DEEPSLATE_BRICKS);
		p.box(-2,4,-2,-2,6,-2,Blocks.POLISHED_BASALT);
		p.put(-2,7,-2,Blocks.CHISELED_DEEPSLATE);
		p.put(-2,8,-2,Blocks.POLISHED_BLACKSTONE_WALL);
		p.put(-2,9,-2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		p.corbel(-2,3,-1,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
		p.box(2,3,-1,2,3,1,Blocks.SPRUCE_SLAB);
		p.box(3,1,0,3,1,1,STAVE);
		p.put(3,2,0,Blocks.GRINDSTONE);
		p.workstation(-2,1,-2,Blocks.BLAST_FURNACE);
		p.workstation(-2,1,-1,Blocks.SMITHING_TABLE);
		p.put(-2,1,2,Blocks.ANVIL);
		p.put(2,1,-2,Blocks.RAW_IRON_BLOCK);
		p.put(2,1,-1,Blocks.BARREL);
		p.put(2,2,-1,Blocks.LANTERN);
		p.put(2,1,2,Blocks.WATER_CAULDRON);
		p.workstation(-2,1,5,Blocks.GRINDSTONE);
		p.put(-1,1,-4,Blocks.COAL_BLOCK);
		p.put(0,1,-4,Blocks.BARREL);
	}

	private static void fletcher(KingdomLot p) {
		canvas(p,4,0,false);
		vent(p,-1,4);
		// Lift the canvas beside the bench. The open screen faces the lane
		// above the lockup, leaving the stair cap and both lamps untouched.
		var window=p.at(4,0,3);
		for (int u=-1;u<=1;u++) {
			window.put(u,1,0,STAVE);
			window.across(u,2,0,Blocks.OAK_FENCE);
			window.put(u,3,0,Blocks.OAK_SLAB);
		}
		p.box(3,1,0,3,1,2,POLE);
		p.box(-3,1,-1,-3,1,0,Blocks.HAY_BLOCK);
		p.put(-3,2,-1,Blocks.CARPET.yellow());
		p.box(-1,0,1,1,0,1,Blocks.WOOL.green());
		p.put(0,0,2,Blocks.WOOL.green());
		p.box(-1,3,-4,1,3,-4,STAVE);
		// The white seam splits into the two flights of an arrow.
		for (int s:SIDES) {
			var face=s<0?Direction.EAST:Direction.WEST;
			p.stair(2*s,5,1,Blocks.WOOL_STAIRS.white(),face);
			p.stair(s,6,2,Blocks.WOOL_STAIRS.white(),face);
		}
		p.put(0,7,3,BINDING);
		p.workstation(2,1,1,Blocks.FLETCHING_TABLE);
		p.workstation(2,1,0,Blocks.CRAFTING_TABLE);
		p.box(2,1,-3,2,2,-2,Blocks.STRIPPED_BIRCH_WOOD);
		p.put(-2,1,-3,Blocks.BARREL);
		p.put(-2,1,-2,Blocks.HAY_BLOCK);
		p.put(-2,2,-3,Blocks.FLOWER_POT);
		p.put(-2,1,2,Blocks.SPRUCE_SLAB);
		p.box(-1,1,-5,1,1,-5,Blocks.HAY_BLOCK);
		p.put(0,2,-5,Blocks.TARGET);
		p.put(-2,1,5,Blocks.BARREL);
	}

	private static void scout(KingdomLot p) {
		canvas(p,3,2,false);
		fly(p,5,Blocks.WOOL.green());
		vent(p,1,3);
		runner(p,Blocks.WOOL.green());
		p.box(-3,1,0,-3,1,1,STAVE);
		p.put(-3,2,1,Blocks.POTTED_BLUE_ORCHID);
		p.box(-2,2,-3,-1,3,-3,Blocks.STAINED_GLASS.lightBlue());
		p.at(0,-3,2).shutter(3,2,1,Blocks.OAK_TRAPDOOR);
		cot(p.c,-7,Blocks.BED.yellow());
		p.workstation(-2,1,1,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-2,1,-1,Blocks.BARREL);
		p.box(-1,1,-2,0,1,-2,Blocks.BOOKSHELF);
		p.put(-1,2,-2,Blocks.FLOWER_POT);
		p.put(2,1,2,Blocks.SPRUCE_SLAB);
		p.put(2,1,5,Blocks.MOSSY_COBBLESTONE);
		p.put(2,2,5,Blocks.POTTED_FERN);
	}

	private static void signals(KingdomLot p) {
		canvas(p,3,-1,true);
		vent(p,-1,3);
		runner(p,Blocks.WOOL.blue());
		// Signal strips ride above the tent, in line with the mast on the west wall.
		p.box(0,6,-3,0,11,-3,POLE);
		p.box(0,10,-2,0,10,0,Blocks.WOOL.blue());
		p.box(0,11,-2,0,11,1,CLOTH);
		p.put(0,11,-1,BINDING);
		p.put(0,12,-3,Blocks.LANTERN);
		p.box(2,3,-3,2,4,-3,Blocks.WOOL.blue());
		p.box(-1,4,-3,1,4,-3,STAVE);
		p.box(3,1,1,3,1,2,Blocks.BOOKSHELF);
		p.workstation(2,1,1,Blocks.NOTE_BLOCK);
		p.put(2,1,2,Blocks.BARREL);
		p.put(-2,1,-1,Blocks.COPPER_BLOCK.waxed().exposed());
		p.put(-2,2,-1,Blocks.LIGHTNING_ROD.waxed().exposed());
		p.box(1,1,-2,2,1,-2,Blocks.BOOKSHELF);
		p.put(1,2,-2,Blocks.LANTERN);
		p.put(-2,1,2,Blocks.LECTERN);
		p.put(-2,1,5,Blocks.OAK_PLANKS);
		p.put(-2,2,5,Blocks.BELL);
		p.workstation(2,3,5,Blocks.WALL_BANNER.yellow());
	}

	private static void relief(KingdomLot p) {
		canvas(p,4,3,false);
		runner(p,Blocks.WOOL.lightGray());
		// A raised strip along the ridge admits light above the two rows of beds.
		var ridge=p.at(0,0,1);
		for (int v=-1;v<=1;v++) {
			if (v!=0) p.put(0,6,v,Blocks.AIR);
			ridge.across(v,7,0,Blocks.OAK_FENCE);
			p.box(-1,8,v,1,8,v,Blocks.WOOL_SLAB.yellow());
		}
		for (int s:SIDES) {
			vent(p,s,4);
			p.box(3*s,1,-2,3*s,1,0,STAVE);
			p.put(3*s,2,0,Blocks.LANTERN);
			p.box(2*s,3,-2,2*s,3,0,Blocks.SPRUCE_SLAB);
			p.put(2*s,1,0,Blocks.BARREL);
			p.put(2*s,2,0,Blocks.WOOL_SLAB.white());
			p.put(3*s,1,1,Blocks.WOOL.yellow());
		}
		for (int z:new int[]{-19,-18,-16,-15}) cot(p.c,z,Blocks.BED.yellow());
		p.box(-2,1,-3,2,1,-3,Blocks.OAK_SLAB);
		p.workstation(2,1,2,Blocks.BARREL);
		p.put(-2,1,2,Blocks.CRAFTING_TABLE);
		p.put(-2,2,2,Blocks.FLOWER_POT);
		p.put(1,1,-5,Blocks.BARREL);
		p.put(2,1,-5,Blocks.HAY_BLOCK);
	}

	private static void tailor(KingdomLot p) {
		canvas(p,3,1,false);
		vent(p,-1,3);
		runner(p,Blocks.WOOL.orange());
		// Dyed swatches drying outside the rear. Keep the back patrol lane free.
		for (int s:SIDES) p.box(3*s,1,-5,3*s,3,-5,STAVE);
		p.box(-3,4,-5,3,4,-5,POLE);
		p.box(-2,2,-5,-2,3,-5,Blocks.WOOL.orange());
		p.put(-1,3,-5,BINDING);
		p.box(1,2,-5,2,3,-5,CLOTH);
		p.put(2,2,-5,BINDING);
		for (int v:new int[]{-2,-1}) {
			p.stair(-2,5,v,Blocks.WOOL_STAIRS.orange(),Direction.EAST);
			p.stair(-3,4,v,Blocks.WOOL_STAIRS.white(),Direction.EAST);
		}
		p.workstation(2,1,-1,Blocks.LOOM);
		p.workstation(2,1,0,Blocks.CRAFTING_TABLE);
		p.put(-2,1,-2,Blocks.BARREL);
		p.box(-3,1,0,-2,1,1,BINDING);
		p.put(-2,2,1,CLOTH);
		p.workstation(-2,3,5,Blocks.WALL_BANNER.yellow());
		p.workstation(2,3,5,Blocks.WALL_BANNER.white());
		p.put(2,1,-4,Blocks.WATER_CAULDRON);
		p.put(1,1,-4,Blocks.CAULDRON);
	}

	private static void command(KingdomLot p) {
		canvas(p,5,4,true);
		for (int s:SIDES) {
			vent(p,s,5);
			p.box(s,2,-5,s,5,-5,Blocks.WOOL.red());
			p.put(s,4,-5,CLOTH);
			p.box(2*s,4,-5,2*s,5,-5,STAVE);
			p.box(3*s,1,-3,3*s,1,-1,Blocks.BOOKSHELF);
			p.box(3*s,2,-3,3*s,2,-1,Blocks.SPRUCE_SLAB);
			p.box(2*s,4,0,2*s,4,2,STAVE);
			p.box(2*s,4,4,2*s,4,6,STAVE);
		}
		p.put(0,4,-5,BRASS);
		p.box(-2,5,6,2,5,6,STAVE);
		p.box(-2,6,5,2,6,6,CLOTH);
		p.box(-1,7,5,1,7,6,Blocks.WOOL.red());
		p.box(0,8,5,0,8,6,Blocks.WOOL_SLAB.yellow());
		p.put(0,5,6,BRASS);
		// Side flaps open onto the bunks and tailor’s stall. Carry the roof over both cuts.
		for (int s:SIDES) {
			p.box(4*s,1,2,4*s,2,3,Blocks.AIR);
			p.box(4*s,3,1,4*s,3,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(4*s,1,1,4*s,2,1,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		p.box(-2,1,-3,2,1,-2,Blocks.DARK_OAK_PLANKS);
		p.put(0,2,-2,Blocks.LECTERN);
		p.put(-2,2,-2,Blocks.LANTERN);
		p.put(2,2,-3,Blocks.POTTED_DANDELION);
		p.workstation(-2,1,2,Blocks.BARREL);
		p.put(2,1,2,Blocks.BOOKSHELF);
		for (int s:SIDES) {
			p.stair(2*s,1,0,Blocks.DARK_OAK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			p.box(3*s,1,5,3*s,4,5,Blocks.STRIPPED_SPRUCE_WOOD);
			p.workstation(3*s,4,6,Blocks.WALL_BANNER.yellow());
			p.put(3*s,5,5,Blocks.LANTERN);
		}
		p.box(-1,0,0,1,0,3,Blocks.WOOL.red());
	}
}
