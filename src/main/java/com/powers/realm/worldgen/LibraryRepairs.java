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
		for (int x:new int[]{-8,0,8}) if (c.near(x-2,26,x+2,30))
			lamp(p.at(x,28,0),x==0);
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
