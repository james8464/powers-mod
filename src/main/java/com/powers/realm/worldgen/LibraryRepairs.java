package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.GreatStacks.DARK;
import static com.powers.realm.worldgen.GreatStacks.WALNUT;

/** The broken window lets rain in. The glazier works on the dry side of the aisle. */
final class LibraryRepairs {
	private LibraryRepairs() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-20,16,16,35)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-19,17,-8,35)) leak(p);
		if (c.near(9,23,16,32)) bench(p);
		p.put(-2,0,34,Blocks.CHISELED_COPPER.waxed().exposed());
		if (c.near(-7,29,-5,35)) leaf(p.at(-6,32,3));
		for (int x:new int[]{-8,0,8}) if (c.near(x-2,26,x+2,30))
			lamp(p.at(x,28,0),x==0);
	}

	// The hinge is the book jamb at Z 35. Leave a passage beside the free edge
	// at Z 28 for the glazier walking from the benches to the broken window.
	private static void leaf(KingdomLot p) {
		var oak=Blocks.STRIPPED_OAK_WOOD;
		var honey=Blocks.STRIPPED_SPRUCE_WOOD;
		var brass=Blocks.CUT_COPPER.waxed().unaffected();
		var pale=Blocks.POLISHED_ANDESITE_STAIRS;
		p.box(-2,1,0,3,7,0,WALNUT);
		p.box(-2,2,0,2,4,0,Blocks.DARK_OAK_WOOD);
		p.box(-2,7,0,2,8,0,honey);
		p.put(3,8,0,WALNUT);
		p.box(-1,9,0,1,9,0,WALNUT);
		p.put(0,10,0,Blocks.CHISELED_STONE_BRICKS);

		// The diagonal brace ends just short of the lamp on the old bookshelf.
		var back=p.at(0,-1,2);
		for (int h:new int[]{1,7}) {
			back.box(-2,h,0,1,h,0,honey);
			back.put(-3,h,0,brass);
			back.put(2,h,0,brass);
		}
		for (int i=-2;i<=1;i++) back.shutter(i,i+4,0,Blocks.SPRUCE_TRAPDOOR);

		for (int s:GreatStacks.SIDES) {
			Direction out=s<0?Direction.WEST:Direction.EAST;
			int side=3*s;
			p.put(side,1,1,Blocks.CHISELED_STONE_BRICKS);
			p.stair(side,2,1,pale,out.getOpposite());
			p.box(side,3,1,side,6,1,Blocks.OAK_WOOD);
			p.put(side,5,1,brass);
			p.corbel(side,7,1,pale,out.getOpposite());
			p.stair(side,8,1,pale,out.getOpposite());
			p.stair(2*s,9,0,pale,out.getOpposite());
			p.stair(s,10,0,pale,out.getOpposite());
			p.corbel(2*s,8,1,Blocks.OAK_STAIRS,out.getOpposite());
			p.put(2*s,7,1,honey);
			p.put(s,8,1,oak);
			p.stair(s,9,1,Blocks.OAK_STAIRS,out.getOpposite());

			// Match the old porter's luminous sockets with two fresh end-grain inlays.
			p.put(2*s,5,0,Blocks.PEARLESCENT_FROGLIGHT);
			p.c.state(-6,5,32-s,Blocks.STRIPPED_BIRCH_LOG.defaultBlockState()
					.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
			p.box(s,6,0,2*s,6,0,DARK);
			p.corbel(s,6,1,Blocks.DARK_OAK_STAIRS,out.getOpposite());
			p.put(s,7,1,oak);
			if (s<0) p.corbel(2*s,6,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			else p.stair(2*s,6,1,Blocks.SPRUCE_STAIRS,out);
			p.stair(2*s,4,1,Blocks.OAK_STAIRS,out);
			p.put(s,4,1,oak);

			// Opposing half steps leave a dark smile that rises at both corners.
			p.put(s,1,1,honey);
			p.stair(s,2,1,Blocks.OAK_STAIRS,out);
			p.corbel(s,3,1,Blocks.OAK_STAIRS,out.getOpposite());
			p.corbel(2*s,1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(2*s,2,1,oak);
		}
		p.put(-2,3,1,Blocks.CHISELED_COPPER.waxed().oxidized());
		p.put(2,3,1,oak);
		p.put(0,1,1,oak);
		p.put(0,2,1,Blocks.OAK_SLAB);
		p.put(0,3,1,oak);
		p.corbel(0,4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.stair(0,5,1,Blocks.OAK_STAIRS,Direction.NORTH);
		p.box(0,6,1,0,7,1,oak);
		p.put(0,8,1,brass);
		p.put(0,9,1,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
	}

	private static void lamp(KingdomLot p,boolean main) {
		int y=main ? 6 : 8;
		p.box(0,y+1,0,0,11,0,Blocks.IRON_CHAIN);
		p.put(0,y,0,Blocks.CHISELED_COPPER.waxed().unaffected());
		p.put(0,y-1,0,Blocks.OCHRE_FROGLIGHT);
		p.put(0,y-2,0,Blocks.DARK_OAK_SLAB);
		for (int i=0;i<4;i++) {
			var arm=p.at(0,0,i);
			arm.shutter(0,y-1,1,Blocks.SPRUCE_TRAPDOOR);
			if (!main) continue;
			arm.corbel(0,y,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			arm.put(0,y,2,Blocks.CUT_COPPER.waxed().unaffected());
			arm.put(0,y+1,2,Blocks.CANDLE);
			arm.hanging(0,y-1,2);
		}
	}

	private static void leak(KingdomLot p) {
		// The stain extends from the sill to the joint above the gallery.
		p.box(-16,12,32,-14,12,35,Blocks.SPRUCE_PLANKS);
		p.box(-15,12,30,-14,12,32,Blocks.MOSS_BLOCK);
		p.box(-14,12,23,-14,12,29,DARK);
		p.box(-13,12,24,-13,12,26,Blocks.MOSS_BLOCK);
		p.put(-15,11,35,Blocks.OAK_LEAVES);
		p.put(-15,11,34,Blocks.AZALEA_LEAVES);
		p.put(-16,11,34,Blocks.OAK_LEAVES);
		p.put(-13,11,26,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-13,11,25,Blocks.AZALEA_LEAVES);
		p.put(-14,11,26,Blocks.OAK_LEAVES);
		p.put(-11,12,25,DARK);
		p.box(-12,11,25,-11,11,25,Blocks.COBWEB);
		p.put(-12,10,25,Blocks.COBWEB);
		p.put(-13,11,24,Blocks.COBWEB);
		p.put(-13,10,24,Blocks.COBWEB);
		p.put(-16,10,19,Blocks.COBWEB);
		p.put(-17,11,19,Blocks.COBWEB);
		p.put(-15,9,19,Blocks.COBWEB);
		trail(p,-15,10,35,2);
		trail(p,-16,10,34,6);
		trail(p,-14,11,33,5);
		trail(p,-15,11,30,9);
		trail(p,-14,11,29,3);
		trail(p,-13,10,26,7);
		trail(p,-14,10,26,4);
		trail(p,-13,10,25,8);
		trail(p,-10,10,19,4);
		trail(p,-11,10,19,7);
		trail(p,-12,10,19,6);
		for (int[] v:new int[][]{{-16,34},{-17,33},{-17,32},{-18,32},{-17,31},{-15,30},
				{-15,29},{-15,28},{-14,29},{-13,26},{-11,25},{-12,24},{-13,24},{-10,19}}) {
			int x=v[0],z=v[1];
			p.put(x,0,z,Blocks.MOSSY_STONE_BRICKS);
			if ((x+z)%3!=0) p.put(x,1,z,Blocks.MOSS_CARPET);
		}
		p.put(-16,1,34,Blocks.FERN);
		p.put(-16,0,34,Blocks.MOSS_BLOCK);
		p.put(-15,1,30,Blocks.WATER_CAULDRON);
		p.put(-16,1,30,Blocks.CAULDRON);
		p.put(-13,1,26,Blocks.CAULDRON);
		p.put(-15,1,29,Blocks.MOSS_CARPET);
	}

	private static void trail(KingdomLot p,int x,int top,int z,int bottom) {
		p.box(x,bottom+1,z,x,top,z,Blocks.CAVE_VINES_PLANT);
		p.c.state(x,bottom,z,Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25,25));
	}

	private static void bench(KingdomLot p) {
		// Two uncut lights stand on edge, with a smaller one on the stone.
		for (int x:new int[]{12,16}) {
			p.box(x,1,25,x,4,25,WALNUT);
			p.box(x,1,24,x,1,26,DARK);
			p.put(x,5,25,Blocks.SPRUCE_SLAB);
		}
		p.box(13,1,25,15,1,25,Blocks.SPRUCE_PLANKS);
		p.box(13,4,25,15,4,25,DARK);
		for (int x=13;x<=15;x++) {
			p.across(x,2,25,Blocks.STAINED_GLASS_PANE.red());
			p.across(x,3,25,x==14 ? Blocks.STAINED_GLASS_PANE.yellow() : Blocks.STAINED_GLASS_PANE.orange());
		}
		p.hanging(15,3,26);
		p.put(15,4,26,DARK);
		p.box(13,1,28,15,1,28,WALNUT);
		p.workstation(15,2,28,Blocks.GRINDSTONE);
		p.put(14,2,28,Blocks.STAINED_GLASS.red());
		p.put(13,2,28,Blocks.LANTERN);
		p.workstation(12,1,28,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(11,1,28,Blocks.BARREL);
		p.put(11,2,28,Blocks.FLOWER_POT);
		p.stair(13,1,30,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(16,1,30,Blocks.CRAFTING_TABLE);
		p.put(16,2,30,Blocks.POTTED_POPPY);
	}
}
