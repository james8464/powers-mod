package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The back rail holds stock. Finished pieces face the visitor across a serving ledge. */
final class MarketWares {
	private MarketWares() {}

	static void display(KingdomLot p,int seed) {
		var m=HouseStyle.of(p);
		boolean supplier=(seed&1)==0;
		p.box(-4,4,-3,4,4,-3,m.timber());
		p.box(-3,5,-3,-3,5,-3,m.post());
		p.box(2,5,-3,2,5,-3,m.post());
		// Corner brackets carry the lights and keep the centre of the awning open.
		for (int side:CrownLandmarks.SIDES) {
			p.put(side*4,1,3,m.foot());
			p.put(side*4,3,3,m.slab());
			p.corbel(side*3,4,2,m.stair(),side<0 ? Direction.WEST : Direction.EAST);
			p.box(side*4,5,-3,side*4,5,2,m.post());
			p.box(side*4,1,-2,side*4,1,-1,m.timber());
			p.shutter(side*4,1,0,m.screen());
			if (seed%3==0) {
				p.put(side*4,6,3,m.post());
				p.stair(side*4,7,3,m.tile(),side<0 ? Direction.EAST : Direction.WEST);
			}
		}
		if (seed%3==0) {
			p.box(0,5,3,0,8,3,m.post());
			for(int side:CrownLandmarks.SIDES) p.across(side,6,2,m.transom());
			p.put(0,7,4,p.c.lamp);
			p.shutter(0,6,4,m.screen());
		}
		if (supplier) {
			p.workstation(-4,2,-1,Blocks.BARREL);
			p.put(4,2,-2,HouseFront.pot(p.c.index));
		} else {
			p.put(-4,2,-1,Blocks.LANTERN);
			p.workstation(4,2,-2,Blocks.CRAFTING_TABLE);
		}
		p.workstation(-3,1,-3,Blocks.BARREL);
		p.workstation(2,1,-3,Blocks.BARREL);
		for (int i=-3;i<=3;i++) if (i!=0) p.shutter(i,1,3,m.screen());
		switch (p.c.index) {
			case 0 -> {
				p.box(-2,2,-3,0,2,-3,Blocks.COAL_BLOCK);
				p.put(-1,3,-3,Blocks.COAL_BLOCK);
				p.workstation(-3,1,2,supplier?Blocks.BLAST_FURNACE:Blocks.SMITHING_TABLE);
				p.workstation(2,2,2,supplier?Blocks.ANVIL:Blocks.GRINDSTONE);
				p.put(3,1,0,Blocks.WATER_CAULDRON);
				p.box(-1,2,2,-1,3,2,Blocks.IRON_CHAIN);
				p.put(-1,4,2,m.post());
			}
			case 1 -> {
				for(int x=-3;x<=1;x++) {
					Block colour=x<=-2?Blocks.WOOL.red():x==0?Blocks.WOOL.yellow():p.cloth();
					p.box(x,2,-3,x,3,-3,colour);
					p.put(x,2,2,x%2==0?Blocks.CARPET.white():Blocks.CARPET.orange());
				}
				p.workstation(3,1,0,Blocks.LOOM);
				p.put(2,2,2,supplier?p.cloth():Blocks.WOOL.yellow());
			}
			case 2 -> {
				p.box(-2,2,-3,1,2,-3,supplier?Blocks.HAY_BLOCK:Blocks.HONEYCOMB_BLOCK);
				p.put(-2,3,-3,Blocks.HAY_BLOCK);
				p.put(1,3,-3,Blocks.HAY_BLOCK);
				p.put(-2,2,2,supplier?Blocks.PUMPKIN:Blocks.CAKE);
				p.put(-1,2,2,supplier?Blocks.MELON:Blocks.POTTED_DANDELION);
				p.put(2,2,2,Blocks.CAKE);
				p.workstation(3,1,0,Blocks.COMPOSTER);
			}
			case 3 -> {
				p.box(-2,2,-3,1,2,-3,Blocks.MOSS_BLOCK);
				p.put(-2,3,-3,Blocks.AZALEA);
				p.put(1,3,-3,Blocks.FLOWERING_AZALEA);
				p.put(-2,2,2,Blocks.POTTED_FERN);
				p.put(1,2,2,supplier?Blocks.POTTED_SPRUCE_SAPLING:Blocks.POTTED_RED_TULIP);
				p.put(2,2,2,Blocks.POTTED_OAK_SAPLING);
				p.put(3,1,0,Blocks.WATER_CAULDRON);
				p.box(-4,5,2,-3,6,3,Blocks.AZALEA_LEAVES);
			}
			case 4 -> {
				p.box(-2,2,-3,-1,2,-3,Blocks.DRIED_KELP_BLOCK);
				p.workstation(1,2,-3,Blocks.BARREL);
				p.workstation(-3,1,2,Blocks.BARREL);
				p.put(-2,2,2,supplier?Blocks.DEAD_BRAIN_CORAL_BLOCK:Blocks.DEAD_TUBE_CORAL_BLOCK);
				p.put(2,2,2,Blocks.POTTED_BAMBOO);
				p.workstation(3,1,0,Blocks.CARTOGRAPHY_TABLE);
			}
			case 5,6 -> {
				p.box(-2,2,-3,1,3,-3,Blocks.BOOKSHELF);
				p.workstation(-3,1,2,p.c.index==5?Blocks.CARTOGRAPHY_TABLE:Blocks.BOOKSHELF);
				p.workstation(1,2,2,Blocks.LECTERN);
				p.put(3,2,2,HouseFront.pot(p.c.index));
				p.workstation(3,1,0,supplier?Blocks.CRAFTING_TABLE:Blocks.BARREL);
				p.stair(2,1,-1,m.stair(),Direction.SOUTH);
			}
		}
	}

	static void stock(KingdomLot p,int i,int seed) {
		var m=HouseStyle.of(p);
		p.box(-2,1,-2,2,1,-1,m.post());
		Block load=switch(p.c.index) {
			case 0 -> Blocks.COAL_BLOCK;
			case 1 -> i==0?Blocks.WOOL.white():p.cloth();
			case 2 -> i==0?Blocks.HAY_BLOCK:Blocks.PUMPKIN;
			case 3 -> Blocks.MOSS_BLOCK;
			case 4 -> Blocks.DRIED_KELP_BLOCK;
			default -> Blocks.BOOKSHELF;
		};
		p.box(-2,2,-2,1,2,-1,load);
		p.box(-2,3,-2,-1,3,-2,load);
		p.workstation(2,2,-1,Blocks.BARREL);
		if ((seed+i)%2==0) p.put(2,3,-1,Blocks.LANTERN);
		else p.workstation(2,2,-2,Blocks.BARREL);
		for(int s:CrownLandmarks.SIDES) {
			p.box(3*s,1,-3,3*s,5,-3,m.post());
			p.box(3*s,5,-3,3*s,5,0,m.timber());
			p.corbel(3*s,4,-2,m.stair(),Direction.NORTH);
		}
		for (int x=-3;x<=3;x++) {
			p.box(x,6,-3,x,6,-2,m.roof());
			p.stair(x,6,-1,m.tile(),Direction.NORTH);
			p.put(x,5,0,m.slab());
		}
		// Only one of the storage bays faces the street. Leave the other open
		// to take a handcart, with its load roped to the back rail.
		p.box(-3,4,-3,3,4,-3,m.timber());
		p.box(-3,5,0,3,5,0,m.post());
		for (int d:CrownLandmarks.SIDES) {
			p.box(d*3,1,-3,d*3,2,-2,m.foot());
			p.shutter(d*2,1,0,m.screen());
		}
		if ((seed&1)==0) {
			p.box(-2,1,0,2,1,0,m.timber());
			p.put(-2,2,0,HouseFront.pot(p.c.index));
			p.workstation(1,2,0,Blocks.LECTERN);
		} else {
			for(int x:new int[]{-2,0}) p.box(x,2,-3,x,3,-3,Blocks.IRON_CHAIN);
			p.workstation(2,1,0,Blocks.BARREL);
		}
	}
}
