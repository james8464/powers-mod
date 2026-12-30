package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RiftSpires.brace;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;

/** A climbing stage on the east and a high timber derrick to the west. */
final class ArchRigging {
	private static final Block SPAR=Blocks.STRIPPED_SPRUCE_WOOD, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block BOARD=Blocks.SPRUCE_PLANKS, DECK=Blocks.OAK_PLANKS;
	private static final Block SHOE=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block SPINDLE=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block COLLAR=Blocks.CUT_COPPER.waxed().exposed();

	private ArchRigging() {}

	static void paint(KingdomCanvas c,boolean west) {
		var p=new KingdomLot(c,0,0,0);
		if (c.near(9,7,25,12)) gangway(p);
		if (!c.near(9,-10,37,20)) return;
		int top=west?76:60;
		if (c.near(20,4,37,20)) {
			for (int x:new int[]{25,33}) for (int z:new int[]{7,14}) {
				p.box(x-1,0,z-1,x+1,1,z+1,SHOE);
				p.box(x,2,z,x,top+1,z,SPAR);
				p.put(x,2,z,SPINDLE);
				p.put(x,top+2,z,Blocks.LANTERN);
				p.put(x,4,z,Blocks.IRON_BLOCK);
			}
			for (int y=12;y<=top;y+=16) stage(p,y,west);
			p.box(29,0,9,29,top,9,SPAR);
			for (int y=1;y<=top;y++) p.workstation(29,y,10,Blocks.LADDER);
			p.put(29,top+1,9,Blocks.LANTERN);
			feet(p,west);
			if (!west) repair(p);
		}
		if (west) hoist(p);
		else if (c.near(22,-8,37,16)) split(p);
	}

	private static void gangway(KingdomLot p) {
		for (int x=10;x<=25;x++) {
			p.box(x,12,8,x,12,11,x%4==0?SPAR:BOARD);
			for (int z:new int[]{7,12}) {
				p.put(x,12,z,SPAR);
				if (x==25) continue;
				if (x%5!=0) p.across(x,13,z,Blocks.DARK_OAK_FENCE);
				else {
					p.put(x,13,z,COLLAR);
					p.put(x,14,z,Blocks.LANTERN);
					p.box(x,0,z,x,11,z,SPAR);
					p.put(x,1,z,SHOE);
					p.put(x,11,z,SPINDLE);
				}
			}
		}
		brace(p,OAK,16,2,12,19,9,12,20,10,12);
		brace(p,OAK,24,4,12,21,10,12);
	}

	private static void stage(KingdomLot p,int y,boolean west) {
		for (int x=25;x<=33;x++) p.box(x,y,7,x,y,14,x==29 || x==25 || x==33?SPAR:DECK);
		p.box(24,y-1,7,34,y-1,7,SPAR);
		p.box(24,y-1,14,34,y-1,14,SPAR);
		for (int x:new int[]{25,33}) {
			p.box(x,y-1,6,x,y-1,15,SPAR);
			p.put(x,y-1,15,SPINDLE);
			p.put(x,y-1,6,COLLAR);
			p.box(x+1,y-2,14,x+1,y-2,14,OAK);
			p.put(x,y+1,14,COLLAR);
			p.put(x,y+1,7,COLLAR);
			if (y>12) {
				brace(p,OAK,x,y-15,7,x,y-9,10,x,y-3,14);
				p.box(x,y-8,7,x,y-8,14,SPAR);
			}
		}
		for (int x=26;x<=32;x++) {
			p.across(x,y+1,14,Blocks.DARK_OAK_FENCE);
			p.across(x,y+1,7,Blocks.DARK_OAK_FENCE);
		}
		for (int z=8;z<=13;z++) {
			var rail=Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.NORTH,true)
					.setValue(BlockStateProperties.SOUTH,true);
			p.c.state(33,y+1,z,rail);
			if (y!=12 || z>11) p.c.state(25,y+1,z,rail);
		}
		int low=y==12?3:y-15;
		if ((y==28 || y==60)==west) brace(p,OAK,25,low,14,29,(low+y)/2,14,33,y-2,14);
		else brace(p,OAK,33,low,14,29,(low+y)/2,14,25,y-2,14);
		p.hanging(west?26:32,y-2,7);
		p.put(26,y+1,8,Blocks.BARREL);
		if (y==12 || y==60) p.put(26,y+2,8,Blocks.LANTERN);
		else {
			p.box(26,y+1,9,26,y+1,10,BOARD);
			p.put(26,y+2,10,Blocks.LANTERN);
			p.put(26,y+2,8,Blocks.BARREL);
		}
		if (y==28 && west || y==44 && !west) {
			p.put(32,y+1,12,Blocks.CARTOGRAPHY_TABLE);
			p.put(32,y+1,11,Blocks.BARREL);
			p.put(32,y+2,11,Blocks.LANTERN);
			p.workstation(31,y+1,12,Blocks.LECTERN);
		}
	}

	private static void feet(KingdomLot p,boolean west) {
		brace(p,SPAR,21,1,16,22,6,16,25,13,16);
		brace(p,SPAR,36,1,14,35,7,14,33,12,14);
		p.box(20,0,15,22,1,17,SHOE);
		p.box(35,0,13,37,1,15,SHOE);
		p.box(25,12,14,25,12,16,SPAR);
		p.put(25,12,16,SPINDLE);
		p.box(26,0,16,32,0,19,Blocks.COARSE_DIRT);
		p.box(28,0,11,30,0,19,Blocks.COBBLED_DEEPSLATE);
		p.put(29,0,10,Blocks.POLISHED_ANDESITE);
		if (west) {
			p.box(22,1,18,27,1,18,Blocks.SPRUCE_LOG);
			p.box(23,1,19,27,1,19,SPAR);
			p.box(22,2,18,26,2,18,SPAR);
			p.put(27,2,18,Blocks.STONECUTTER);
			p.put(23,3,18,Blocks.LANTERN);
			p.box(31,1,17,32,2,18,Blocks.BARREL);
			p.put(31,1,19,Blocks.CRAFTING_TABLE);
		} else {
			p.box(24,1,18,27,1,19,BOARD);
			p.put(26,2,18,Blocks.LANTERN);
			p.put(27,2,19,Blocks.CHIPPED_ANVIL);
			p.box(32,1,17,34,1,18,Blocks.RAW_IRON_BLOCK);
			p.box(33,2,17,34,2,17,Blocks.IRON_BLOCK);
			p.put(31,1,17,Blocks.BARREL);
			p.put(31,2,17,Blocks.LANTERN);
		}
	}

	// The small winch is holding the free end of the gold hoop.
	private static void repair(KingdomLot p) {
		p.box(29,60,4,31,60,7,SPAR);
		p.put(30,60,4,SPINDLE);
		p.box(29,61,5,31,61,5,COLLAR);
		p.box(29,62,5,31,62,5,Blocks.DARK_OAK_SLAB);
		p.put(30,61,4,Blocks.IRON_BLOCK);
		p.box(32,61,6,32,62,6,OAK);
		p.box(31,62,6,33,62,6,SPAR);
	}

	private static void split(KingdomLot p) {
		brace(p,SPAR,34,1,7,34,18,7,36,25,5,35,33,1);
		brace(p,SPAR,33,18,7,36,27,5,35,33,1,32,38,-2);
		p.box(32,27,5,36,27,7,BOARD);
		p.box(34,29,4,36,29,4,COLLAR);
		brace(p,OAK,33,43,7,34,46,3,35,48,-2);
		brace(p,SPAR,33,46,7,33,49,4,34,50,-2);
		p.box(33,48,0,36,48,0,COLLAR);
		p.box(34,42,-2,34,49,-2,Blocks.IRON_CHAIN);
		p.box(34,36,-2,34,41,-2,SPAR);
		p.put(34,36,-2,SPINDLE);
		p.box(33,45,8,33,52,8,SPAR);
	}

	private static void hoist(KingdomLot p) {
		p.box(30,76,9,32,83,11,SPAR);
		p.box(30,78,9,32,78,11,COLLAR);
		p.box(9,81,10,37,82,10,SPAR);
		p.box(9,82,11,36,82,11,BOARD);
		p.box(9,82,9,36,82,9,BOARD);
		p.box(10,83,10,36,83,10,OAK);
		for (int z:new int[]{9,11}) {
			brace(p,OAK,17,81,z,24,79,z,30,79,z);
			brace(p,SPAR,10,83,z,23,85,z,30,87,z,35,84,z);
			p.box(30,83,z,30,87,z,SPAR);
			for (int x:new int[]{10,17,23,30,35}) {
				p.put(x,82,z,SPINDLE);
				p.box(x,83,z,x,x==30?87:x==23?85:84,z,COLLAR);
			}
		}
		p.box(34,79,9,36,81,11,Blocks.POLISHED_DEEPSLATE);
		p.box(35,78,9,35,81,11,Blocks.IRON_BLOCK);
		p.box(29,88,9,31,88,11,Blocks.SPRUCE_SLAB);
		p.put(30,88,10,SPINDLE);
		p.put(30,89,10,Blocks.LANTERN);
		p.put(9,81,11,SPINDLE);
		p.put(9,81,9,SPINDLE);
		for (int x:new int[]{10,14}) {
			p.box(x,72,10,x,80,10,Blocks.IRON_CHAIN);
			p.put(x,71,10,SPINDLE);
			p.box(x,67,10,x,70,10,Blocks.IRON_BARS);
		}
		p.box(9,66,9,15,66,11,SPAR);
		p.box(11,67,9,13,68,11,Blocks.POLISHED_BASALT);
		p.box(11,69,10,13,69,10,Blocks.OBSIDIAN);
		p.put(12,70,10,Blocks.CHISELED_DEEPSLATE);
		p.put(12,68,11,Blocks.CRYING_OBSIDIAN);
		p.put(15,67,10,Blocks.SOUL_LANTERN);
	}
}
