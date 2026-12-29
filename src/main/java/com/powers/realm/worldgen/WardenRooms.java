package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CANDLE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHEST;
import static net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLAZED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.JUKEBOX;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_ORANGE_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WALL_TORCH;

/** The public feast, musicians' gallery and private rooms share a single stair. */
final class WardenRooms {
	private WardenRooms() {}

	static void paint(KingdomCanvas c,KingdomLot hall) {
		galleries(c,hall);
		feast(c,hall);
		chambers(c,hall);
		stairs(c,hall);
	}

	private static void galleries(KingdomCanvas c,KingdomLot h) {
		c.box(-12,6,-9,-7,6,8,SPRUCE_PLANKS);
		c.box(6,6,-9,11,6,8,SPRUCE_PLANKS);
		c.box(-6,6,6,5,6,8,SPRUCE_PLANKS);
		for (int x:new int[]{-7,6}) {
			var rail=h.at(x,0,1);
			int inward=x<0 ? 1 : -1;
			c.box(x,6,-9,x,6,6,WardenHouse.TIMBER);
			for (int z=-9;z<6;z++) rail.across(z,7,0,DARK_OAK_FENCE);
			for (int z:new int[]{-8,-1,6}) {
				c.box(x,1,z,x,11,z,WardenHouse.TIMBER);
				c.put(x,1,z,STRIPPED_SPRUCE_WOOD);
				h.corbel(x,5,z+1,SPRUCE_STAIRS,Direction.NORTH);
				h.corbel(x,5,z-1,SPRUCE_STAIRS,Direction.SOUTH);
				h.corbel(x+inward,11,z,DARK_OAK_STAIRS,inward>0 ? Direction.WEST : Direction.EAST);
				c.box(x,11,z,x+5*inward,11,z,WardenHouse.TIMBER);
				c.box(x,8,z,x,9,z,STRIPPED_SPRUCE_WOOD);
				h.workstation(x,3,z+1,WALL_TORCH);
			}
		}
		for (int x=-6;x<=5;x++) {
			h.across(x,7,6,DARK_OAK_FENCE);
			c.put(x,6,6,WardenHouse.TIMBER);
		}
		for (int z:new int[]{-8,-1,6}) c.box(-1,11,z,0,11,z,WardenHouse.TIMBER);
		for (int x:new int[]{-8,8}) for (int z:new int[]{-5,3}) {
			h.hanging(x,5,z);
			h.hanging(x,11,z);
		}
		// A clerk's bench on the east gallery and a window seat over the doors.
		h.box(9,7,-3,10,7,0,BOOKSHELF);
		h.put(9,8,-2,POTTED_OXEYE_DAISY);
		h.put(9,8,0,LANTERN);
		c.stair(8,7,-1,DARK_OAK_STAIRS,Direction.WEST);
		for (int x=-3;x<=2;x++) c.stair(x,7,10,SPRUCE_STAIRS,Direction.SOUTH);
		h.box(-3,7,8,2,7,8,WardenHouse.CLOTH);
	}

	private static void stairs(KingdomCanvas c,KingdomLot h) {
		if (!c.near(-12,-9,-9,6)) return;
		// Both flights rise north. A one-block landing opens sideways onto the gallery.
		for (int flight=0;flight<=1;flight++) {
			int base=flight*6, start=5-flight*7;
			var rail=h.at(-9,0,1);
			var wall=h.at(-12,0,1);
			for (int i=0;i<6;i++) {
				int y=base+i+1,z=start-i;
				for (int x=-11;x<=-10;x++) {
					if (i>0) c.box(x,base+1,z,x,y-1,z,STRIPPED_SPRUCE_WOOD);
					c.stair(x,y,z,OAK_STAIRS,Direction.NORTH);
					c.box(x,y+1,z,x,base+9,z,AIR);
				}
				c.box(-9,base+1,z,-9,y,z,SPRUCE_PLANKS);
				rail.across(z,y+1,0,DARK_OAK_FENCE);
				if (z!=-5) {
					wall.across(z,base+7,0,DARK_OAK_FENCE);
					rail.across(z,base+7,0,DARK_OAK_FENCE);
				}
			}
			for (int x=-11;x<=-10;x++) h.across(x,base+7,start+1,DARK_OAK_FENCE);
		}
	}

	private static void feast(KingdomCanvas c,KingdomLot h) {
		// A woven runner joins the threshold and the head of the feast.
		c.box(-4,1,-7,3,1,3,CARPET.brown());
		c.box(-3,1,-6,2,1,2,WardenHouse.CLOTH);
		c.box(-2,1,3,1,1,8,WardenHouse.CLOTH);
		c.box(-4,1,7,3,1,7,WardenHouse.CLOTH);
		for (int z:new int[]{-6,-2,2,7}) for (int x:new int[]{-4,3})
			c.put(x,1,z,CARPET.yellow());
		var top=DARK_OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int z=-6;z<=1;z++) for (int x=-2;x<=1;x++) {
			if ((z==-6 || z==1) && WardenHouse.radius(x)==1) h.corbel(x,1,z,DARK_OAK_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
			else c.state(x,1,z,top);
		}
		for (int x:new int[]{-3,2}) for (int z:new int[]{-5,-2,0})
			c.stair(x,1,z,SPRUCE_STAIRS,x<0 ? Direction.WEST : Direction.EAST);
		c.stair(0,1,-7,DARK_OAK_STAIRS,Direction.NORTH);
		c.put(-1,1,-4,DARK_OAK_PLANKS);
		c.put(-1,2,-4,CAKE);
		c.put(0,2,-1,POTTED_ORANGE_TULIP);
		for (int z:new int[]{-5,0}) for (int x:new int[]{-2,1})
			c.put(x,2,z,OAK_PRESSURE_PLATE);
		for (int x:new int[]{-2,1}) {
			c.state(x,2,-3,CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,3)
					.setValue(BlockStateProperties.LIT,true));
			// Twin long suspension bars with four lights, high enough to see the amber window.
			c.box(x,9,-1,x,10,-1,IRON_CHAIN);
			c.box(x,8,-3,x,8,1,STRIPPED_SPRUCE_WOOD);
			for (int z:new int[]{-3,1}) h.hanging(x,7,z);
		}
		c.box(-1,8,-1,0,8,-1,GLAZED_TERRACOTTA.orange());
		c.box(-1,9,5,0,11,5,IRON_CHAIN);
		h.hanging(-1,8,5);
		h.hanging(0,8,5);

		// Serving hatch under the far gallery, baskets and a stack of clean dishes.
		for (int z=-7;z<=-3;z++) {
			h.at(10,z,1).workstation(0,1,0,z==-5 ? SMOKER : BARREL);
			c.put(10,2,z,z==-7 ? FLOWER_POT : z==-3 ? LANTERN : CARPET.white());
		}
		c.put(9,1,-7,COMPOSTER);
		c.put(10,1,3,CAULDRON);
		c.put(10,1,4,CRAFTING_TABLE);
	}

	private static void chambers(KingdomCanvas c,KingdomLot h) {
		// A short anteroom closes the stair off from the private quarters.
		c.box(-12,13,-5,-6,17,-5,OAK_PLANKS);
		c.box(-6,13,-9,-6,17,-5,WardenHouse.TIMBER);
		c.box(-6,14,-8,-6,15,-7,WardenHouse.AMBER);
		WardenHouse.door(c,-7,13,-5,DARK_OAK_DOOR,Direction.SOUTH,DoorHingeSide.LEFT);
		c.put(-8,15,-5,WardenHouse.LIGHT);
		h.hanging(-9,17,-8);
		for (int x:new int[]{-8,-1,6}) {
			c.box(x,17,-9,x,17,8,WardenHouse.TIMBER);
			for (int z:new int[]{-3,5}) {
				c.put(x,16,z,IRON_CHAIN);
				h.hanging(x,15,z);
			}
		}
		c.box(-3,13,-2,2,13,2,CARPET.brown());
		c.box(-2,13,-1,1,13,1,WardenHouse.CLOTH);
		h.workstation(0,13,0,LECTERN);
		c.put(-2,13,-2,LANTERN);
		c.put(1,13,-2,FLOWER_POT);
		// An oak canopy over a single bed. All four bookcases face the orange rug.
		for (int x:new int[]{3,5}) {
			c.box(x,13,-8,x,14,-8,WardenHouse.TIMBER);
			c.box(x,13,-7,x,14,-7,BOOKSHELF);
			c.box(x,15,-8,x,15,-7,DARK_OAK_SLAB);
		}
		c.box(4,15,-8,4,15,-7,DARK_OAK_SLAB);
		var bed=BED.orange().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		c.state(4,13,-7,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		c.state(4,13,-8,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		c.box(2,13,-6,6,13,-4,WardenHouse.CLOTH);
		c.put(2,13,-7,OAK_PLANKS);
		c.put(2,14,-7,POTTED_POPPY);

		// The two music boxes share a painted scene of a ship leaving the bay at sunset.
		c.box(8,13,-8,9,13,-8,JUKEBOX);
		c.box(7,14,-9,10,17,-9,WardenHouse.TIMBER);
		h.workstation(8,16,-9,GLAZED_TERRACOTTA.orange());
		h.at(9,-9,3).workstation(0,16,0,GLAZED_TERRACOTTA.yellow());
		h.workstation(8,15,-9,GLAZED_TERRACOTTA.lightBlue());
		h.at(9,-9,1).workstation(0,15,0,GLAZED_TERRACOTTA.cyan());
		c.put(10,13,-8,OAK_PLANKS);
		c.put(10,14,-8,POTTED_FERN);
		for (int z=-6;z<=-3;z++) {
			var drawers=h.at(11,z,1);
			drawers.workstation(0,13,0,BARREL);
			drawers.workstation(0,14,0,z==-4 ? CHISELED_BOOKSHELF : BOOKSHELF);
		}

		// Two storage bays, a displaced drawer and six empty trunks, each with a clear lid.
		c.box(-12,13,0,-12,16,5,BOOKSHELF);
		for (int z:new int[]{0,1,4}) h.at(-12,z,3).workstation(0,14,0,CHISELED_BOOKSHELF);
		c.box(-11,13,7,-8,14,7,BOOKSHELF);
		c.put(-9,14,7,FLOWER_POT);
		c.put(-11,15,7,LANTERN);
		h.at(-10,4,3).workstation(0,13,0,CHEST);
		h.at(-6,1,1).workstation(0,13,0,CHEST);
		h.workstation(-3,13,-8,CHEST);
		h.at(1,-6,3).workstation(0,13,0,CHEST);
		h.at(7,5,2).workstation(0,13,0,CHEST);
		h.at(10,2,1).workstation(0,13,0,CHEST);
		h.at(-5,3,2).workstation(0,13,0,BARREL);
		c.put(-5,13,4,CARPET.white());
		c.put(-4,13,5,CARPET.white());
		c.put(-6,13,6,CRAFTING_TABLE);
		c.put(-6,14,6,LANTERN);
		c.put(10,13,6,CRAFTING_TABLE);
		c.put(10,14,6,POTTED_ORANGE_TULIP);
		h.at(2,10,2).workstation(0,13,0,BARREL);
		c.put(2,14,10,LANTERN);
	}
}
