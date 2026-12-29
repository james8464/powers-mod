package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The street still trades grain. A second stair under the hoist leads to the old cistern. */
final class SecondPulseHall {
	private SecondPulseHall() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(4,127,40,145)) return;
		// The south avenue's granary. Face east, with +u to the right and +v towards the road.
		var p=new KingdomLot(c,17,136,1);
		watch(p);
		cistern(p);
		flight(p);
		pulse(p);
		beds(p);
	}

	private static void watch(KingdomLot p) {
		for (int v=5;v<=13;v++) {
			int radius=v==13?1:2;
			p.box(-radius,1,v,radius,3,v,Blocks.AIR);
			p.box(-radius,0,v,radius,0,v,v==6 || v==11 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
			if (v<11) for (int s:new int[]{-1,1}) p.put(s*2,0,v,Blocks.POLISHED_TUFF);
		}
		// Guard's counter, with a hay bale for a seat and an amber sash facing the ferry.
		p.box(3,0,5,4,0,6,Blocks.OAK_PLANKS);
		p.put(3,1,3,Blocks.HAY_BLOCK);
		p.workstation(3,1,5,Blocks.LECTERN);
		p.put(4,1,5,Blocks.BARREL);
		p.put(4,2,5,Blocks.LANTERN);
		p.box(-4,0,5,-3,0,6,Blocks.OAK_PLANKS);
		p.put(-3,1,5,Blocks.WATER_CAULDRON);
		p.put(-4,1,5,Blocks.STRIPPED_OAK_WOOD);
		p.put(-4,2,5,Blocks.POTTED_OXEYE_DAISY);
		for (int s:new int[]{-1,1}) {
			p.box(3*s,1,4,3*s,6,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.put(3*s,1,4,Blocks.CHISELED_SANDSTONE);
			p.box(3*s,6,2,3*s,6,5,Blocks.STRIPPED_SPRUCE_WOOD);
			p.corbel(2*s,5,4,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.box(2*s,1,-1,2*s,1,4,Blocks.CUT_SANDSTONE);
			p.box(2*s,2,1,2*s,2,3,Blocks.SMOOTH_SANDSTONE_SLAB);
			p.put(2*s,2,4,Blocks.LANTERN);
		}
		p.box(-3,6,5,3,6,5,Blocks.STRIPPED_OAK_WOOD);
		for (int u=-3;u<=3;u++) {
			p.put(u,7,5,Math.abs(u)==2?Blocks.WOOL.white():Blocks.WOOL.yellow());
			p.put(u,6,6,Math.abs(u)==2?Blocks.POLISHED_CALCITE_SLAB:Blocks.SANDSTONE_SLAB);
		}
		p.box(3,6,6,3,6,10,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(3,4,7,3,5,9,Blocks.WOOL.yellow());
		p.put(3,4,8,Blocks.WOOL.white());
		p.put(3,3,7,Blocks.WOOL.yellow());
		p.put(3,3,9,Blocks.WOOL.yellow());
		p.hanging(3,5,10);
	}

	private static void flight(KingdomLot p) {
		for (int i=0;i<10;i++) {
			int v=4-i;
			p.box(-1,1-i,v,1,3-i,v,Blocks.AIR);
			for (int u=-1;u<=1;u++)
				p.stair(u,-i,v,u==0?Blocks.SMOOTH_SANDSTONE_STAIRS:Blocks.SANDSTONE_STAIRS,Direction.SOUTH);
			for (int s:new int[]{-1,1}) {
				int top=Math.min(0,3-i);
				p.box(2*s,-i,v,2*s,top,v,Blocks.CUT_SANDSTONE);
				if (i==3 || i==7) {
					p.put(2*s,1-i,v,Blocks.OCHRE_FROGLIGHT);
					p.put(2*s,2-i,v,Blocks.CHISELED_SANDSTONE);
				}
			}
			if (i>=4) p.box(-1,4-i,v,1,4-i,v,i%3==0?Blocks.STRIPPED_OAK_WOOD:Blocks.SMOOTH_SANDSTONE);
		}
		// Reveal the entire height of the apse only on the last step.
		p.box(-1,-9,-6,1,-5,-6,Blocks.AIR);
		p.box(-1,-10,-6,1,-10,-6,Blocks.SMOOTH_SANDSTONE);
		for (int s:new int[]{-1,1}) {
			p.box(2*s,-9,-6,2*s,-4,-6,Blocks.CUT_SANDSTONE);
			p.corbel(s,-5,-6,Blocks.SANDSTONE_STAIRS,s<0?Direction.WEST:Direction.EAST);
		}
	}

	private static void cistern(KingdomLot p) {
		p.box(-9,-10,-23,9,-1,-6,Blocks.TUFF_BRICKS);
		p.box(-8,-9,-22,8,-2,-7,Blocks.AIR);
		p.box(-8,-10,-22,8,-10,-7,Blocks.POLISHED_TUFF);
		p.box(-1,-10,-18,1,-10,-7,Blocks.SMOOTH_SANDSTONE);
		for (int s:new int[]{-1,1}) {
			p.box(9*s,-7,-21,9*s,-4,-7,Blocks.CUT_SANDSTONE);
			p.box(8*s,-9,-22,8*s,-9,-7,Blocks.TUFF_BRICK_SLAB);
			p.box(2*s,-10,-16,2*s,-10,-7,Blocks.CUT_SANDSTONE);
			p.box(2*s,-10,-15,7*s,-10,-14,Blocks.CUT_SANDSTONE);
			p.box(7*s,-2,-22,8*s,-3,-7,Blocks.SANDSTONE);
			p.box(5*s,-2,-22,6*s,-2,-7,Blocks.SMOOTH_SANDSTONE);
			// Narrow windows into the plugged conduits.
			for (int v:new int[]{-19,-11}) {
				p.box(9*s,-8,v-1,9*s,-5,v+1,Blocks.SEA_LANTERN);
				p.box(8*s,-8,v-1,8*s,-5,v+1,s<0?Blocks.STAINED_GLASS.lightBlue():Blocks.STAINED_GLASS.yellow());
				p.box(7*s,-8,v,7*s,-4,v,Blocks.CUT_SANDSTONE);
				p.put(7*s,-9,v,Blocks.CHISELED_TUFF_BRICKS);
			}
			for (int v:new int[]{-21,-16,-13,-8}) {
				p.box(7*s,-9,v,8*s,-4,v,Blocks.POLISHED_TUFF);
				p.put(6*s,-9,v,Blocks.CHISELED_TUFF);
				p.box(6*s,-8,v,6*s,-5,v,Blocks.CUT_SANDSTONE);
				p.put(6*s,-4,v,Blocks.CHISELED_SANDSTONE);
				p.box(4*s,-3,v,6*s,-3,v,Blocks.CUT_SANDSTONE);
				p.box(s,-2,v,5*s,-2,v,Blocks.CUT_SANDSTONE);
				var outside=s<0?Direction.WEST:Direction.EAST;
				p.corbel(5*s,-4,v,Blocks.SMOOTH_SANDSTONE_STAIRS,outside);
				p.corbel(3*s,-3,v,Blocks.SMOOTH_SANDSTONE_STAIRS,outside);
				p.put(0,-2,v,Blocks.CHISELED_SANDSTONE);
			}
		}
		// A suspended frame in the crossing. Keep the centre of the aisle open to the heart.
		for (int s:new int[]{-1,1}) {
			p.box(3*s,-5,-13,3*s,-4,-13,Blocks.IRON_CHAIN);
			p.box(3*s,-5,-11,3*s,-5,-13,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.hanging(3*s,-6,-11);
		}
		p.box(-2,-5,-13,2,-5,-13,Blocks.STRIPPED_DARK_OAK_WOOD);
	}

	private static void pulse(KingdomLot p) {
		// The two halves of a compression collar above the old drain, each on its own footing.
		p.box(-5,-9,-22,5,-2,-21,Blocks.DEEPSLATE_BRICKS);
		p.box(-3,-8,-20,3,-4,-20,Blocks.OCHRE_FROGLIGHT);
		p.box(-3,-8,-19,3,-4,-19,Blocks.STAINED_GLASS.orange());
		for (int s:new int[]{-1,1}) {
			p.box(4*s,-9,-21,4*s,-4,-19,Blocks.POLISHED_DEEPSLATE);
			p.box(3*s,-8,-19,3*s,-5,-19,Blocks.CUT_COPPER.waxed().exposed());
			p.put(3*s,-4,-19,Blocks.CHISELED_COPPER.waxed().exposed());
			p.box(s,-3,-19,2*s,-3,-19,Blocks.CUT_COPPER.waxed().exposed());
			p.box(2*s,-7,-18,2*s,-5,-18,Blocks.CUT_SANDSTONE);
			p.put(2*s,-8,-18,Blocks.CHISELED_SANDSTONE);
			p.box(s,-4,-18,2*s,-4,-18,Blocks.DYED_TERRACOTTA.yellow());
			p.put(s,-5,-18,Blocks.POLISHED_BLACKSTONE);
			p.box(s,-6,-18,s,-7,-18,Blocks.NETHER_WART_BLOCK);
			p.put(s,-8,-18,Blocks.POLISHED_BLACKSTONE);
			p.box(s,-9,-18,3*s,-9,-18,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.put(3*s,-9,-19,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.put(3*s,-10,-17,Blocks.CUT_COPPER.waxed().exposed());
			p.put(3*s,-9,-17,s<0?Blocks.GOLD_BLOCK:Blocks.OBSIDIAN);
			p.box(4*s,-9,-18,4*s,-9,-17,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		}
		p.box(0,-3,-19,0,-2,-19,Blocks.IRON_CHAIN);
		p.put(0,-4,-18,Blocks.OCHRE_FROGLIGHT);
		p.put(0,-6,-18,Blocks.POLISHED_BLACKSTONE);
		p.put(0,-7,-18,Blocks.NETHER_WART_BLOCK);
		p.put(0,-8,-18,Blocks.REDSTONE_BLOCK);
		p.put(0,-9,-18,Blocks.CHISELED_POLISHED_BLACKSTONE);
	}

	private static void beds(KingdomLot p) {
		// One open bed, folded linen at the foot, and the blue mark for a second traveller.
		p.put(-7,-9,-15,Blocks.WOOL.white());
		p.put(-7,-9,-14,Blocks.WOOL.lightBlue());
		p.put(-7,-8,-15,Blocks.CARPET.white());
		p.box(-6,-9,-15,-6,-9,-14,Blocks.OAK_SLAB);
		p.put(-5,-10,-15,Blocks.LAPIS_BLOCK);
		p.put(-7,-9,-17,Blocks.BARREL);
		p.put(-7,-8,-17,Blocks.POTTED_BLUE_ORCHID);
		p.put(-5,-9,-17,Blocks.WATER_CAULDRON);
		p.box(-6,-9,-10,-6,-9,-9,Blocks.OAK_PLANKS);
		p.put(-6,-8,-9,Blocks.POTTED_FERN);
		p.put(-6,-8,-10,Blocks.LANTERN);
		// The other cot is gone. A copper pipe runs directly to the dark terminal.
		p.box(7,-9,-15,7,-9,-14,Blocks.CUT_COPPER.waxed().weathered());
		p.put(7,-9,-17,Blocks.CUT_COPPER.waxed().weathered());
		p.box(5,-10,-17,7,-10,-17,Blocks.CUT_COPPER.waxed().weathered());
		p.put(7,-8,-15,Blocks.BREWING_STAND);
		p.put(7,-8,-14,Blocks.FLOWER_POT);
		p.box(7,-8,-17,7,-5,-17,Blocks.POLISHED_BLACKSTONE_WALL);
		p.put(7,-4,-17,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.workstation(6,-9,-11,Blocks.BARREL);
		p.put(6,-8,-11,Blocks.POTTED_RED_MUSHROOM);
		p.box(6,-9,-10,6,-9,-9,Blocks.BOOKSHELF);
		p.put(6,-8,-9,Blocks.LANTERN);
	}
}
