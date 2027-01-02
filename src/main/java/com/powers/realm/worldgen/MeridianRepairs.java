package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A stopped line shaft, a patient on trestles and a basket beside the stove. */
final class MeridianRepairs {
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, IRON=Blocks.POLISHED_DEEPSLATE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block PIN=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block RUST=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block MESH=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block LIP=Blocks.CUT_COPPER_SLAB.waxed().exposed();
	private static final Block WOOD=Blocks.DARK_OAK_WOOD, LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private MeridianRepairs() {}

	static void paint(KingdomLot p) {
		if(p.near(-15,-9,-1,-3)) patient(p);
		if(p.near(-19,-15,19,-10)) drive(p);
		if(p.near(4,-8,18,-4)) tools(p);
		if(p.near(-18,5,-2,15)) hearth(p);
		if(p.near(2,5,19,15)) stock(p);
	}

	private static void patient(KingdomLot p) {
		// An open handwheel socket faces the lane. Leave the floor plate at -8,-3 free.
		p.box(-14,1,-7,-2,1,-4,Blocks.SPRUCE_PLANKS);
		for(int x=-14;x<=-2;x++) {
			p.topSlab(x,1,-7,Blocks.DARK_OAK_SLAB);
			p.topSlab(x,1,-4,Blocks.DARK_OAK_SLAB);
		}
		for(int s:SIDES) {
			int x=-8+s*6;
			p.box(x,1,-7,x,1,-4,IRON);
			p.put(x,1,-4,PIN);
			p.box(x,1,-9,x,8,-9,WOOD);
			p.box(x,8,-9,x,8,-5,WOOD);
			p.corbel(x,7,-8,Blocks.DARK_OAK_STAIRS,NORTH);
			p.put(x,8,-5,PIN);
			p.box(x,6,-5,x,7,-5,Blocks.IRON_CHAIN);
			p.hanging(x,5,-5);
		}
		p.box(-14,8,-6,-2,8,-6,IRON);
		p.box(-10,8,-6,-8,8,-6,RUST);
		p.box(-9,6,-6,-9,7,-6,Blocks.IRON_CHAIN);
		p.put(-9,5,-6,PIN);
		p.put(-9,4,-6,MESH);
		// The hoist has lifted the chest plate clear of the broken contact.
		p.box(-10,2,-6,-7,2,-5,BRASS);
		p.put(-9,2,-5,IRON);
		p.put(-8,2,-5,PIN);
		p.put(-9,3,-5,Blocks.STAINED_GLASS.red());
		p.box(-13,2,-6,-12,3,-5,JADE);
		p.put(-11,2,-6,IRON);
		p.put(-11,2,-5,IRON);
		p.put(-13,3,-5,LAMP);
		p.put(-12,3,-5,Blocks.POLISHED_BLACKSTONE);
		p.put(-13,4,-6,LIP);
		p.put(-12,4,-6,LIP);
		p.put(-13,2,-5,MESH);
		p.box(-6,2,-6,-6,2,-5,IRON);
		for(int z=-6;z<=-5;z++) {
			int boot=z==-5?-3:-4;
			p.box(-5,2,z,boot,2,z,JADE);
			p.put(boot,2,z,IRON);
			p.put(boot,3,z,LIP);
		}
		p.box(-10,2,-7,-8,2,-7,RUST);
		p.put(-7,2,-7,PIN);
		p.put(-10,2,-4,PIN);
		p.put(-9,2,-4,LIP);
		p.put(-6,2,-4,LIP);
		p.put(-5,2,-4,Blocks.POLISHED_BLACKSTONE_SLAB);
	}

	private static void drive(KingdomLot p) {
		p.box(-19,1,-15,19,1,-13,Blocks.POLISHED_TUFF);
		p.box(-19,6,-14,19,6,-14,IRON);
		for(int x:new int[]{-18,-10,1,12,18}) {
			p.box(x,2,-14,x,9,-14,WOOD);
			p.put(x,6,-14,PIN);
			p.put(x,10,-14,Blocks.LANTERN);
			p.box(x,2,-13,x,3,-13,RUST);
		}
		wheel(p.at(-5,-12,0),5);
		wheel(p.at(4,-12,0),3);
		for(int s:SIDES) {
			int x=s*15;
			p.box(x-2,2,-15,x+2,2,-11,IRON);
			p.box(x-1,3,-14,x+1,8,-12,RUST);
			for(int y=3;y<=8;y+=4) p.box(x-1,y,-11,x+1,y,-11,BRASS);
			p.box(x,4,-11,x,6,-11,Blocks.STAINED_GLASS.orange());
			p.box(x,4,-12,x,6,-12,LAMP);
			p.put(x,7,-10,PIN);
			p.box(x,9,-13,x,11,-13,JADE);
			p.box(x,11,-13,x-9*s,11,-13,JADE);
			p.put(x,11,-13,PIN);
			p.box(x-9*s,7,-13,x-9*s,10,-13,JADE);
			p.put(x-9*s,6,-13,PIN);
		}
	}

	private static void wheel(KingdomLot p,int r) {
		int rim=r*(r-1);
		for(int x=-r;x<=r;x++) for(int h=-r;h<=r;h++) {
			int d=x*x+h*h;
			if(d>r*r+r) continue;
			boolean spoke=x==0 || h==0 || Math.abs(x)==Math.abs(h);
			if(d>=rim) {
				p.put(x,6+h,0,spoke?PIN:BRASS);
				if(spoke) p.put(x,6+h,-1,IRON);
			} else if(spoke) p.put(x,6+h,0,WOOD);
		}
		p.box(0,6,-1,0,6,1,PIN);
		p.put(0,6,2,Blocks.CHISELED_POLISHED_BLACKSTONE);
	}

	private static void tools(KingdomLot p) {
		p.box(4,1,-7,17,1,-5,OAK);
		for(int x:new int[]{4,10,17}) {
			p.box(x,1,-7,x,4,-7,WOOD);
			p.put(x,1,-5,PIN);
			p.put(x,5,-7,Blocks.LANTERN);
		}
		p.box(5,3,-7,9,3,-7,MESH);
		p.box(11,3,-7,16,3,-7,Blocks.BOOKSHELF);
		p.workstation(5,2,-6,Blocks.GRINDSTONE);
		p.workstation(8,2,-6,Blocks.ANVIL);
		p.put(9,2,-6,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.workstation(12,2,-6,Blocks.LECTERN);
		p.put(14,2,-6,Blocks.FLOWER_POT);
		p.put(16,2,-6,PIN);
		p.stair(12,1,-4,Blocks.SPRUCE_STAIRS,SOUTH);
	}

	private static void hearth(KingdomLot p) {
		p.box(-18,1,10,-12,1,15,Blocks.STONE_BRICKS);
		p.box(-17,2,12,-13,5,15,Blocks.BRICKS);
		p.box(-16,2,12,-14,3,12,LAMP);
		p.box(-16,2,11,-14,3,11,MESH);
		p.box(-17,4,11,-13,4,11,IRON);
		p.put(-17,5,11,Blocks.POTTED_FERN);
		p.box(-16,6,13,-14,8,14,IRON);
		p.box(-15,9,13,-15,12,13,RUST);
		p.box(-10,1,6,-3,1,13,Blocks.CARPET.red());
		p.box(-9,1,7,-4,1,12,Blocks.CARPET.orange());
		p.box(-9,1,9,-6,1,11,Blocks.WOOL.brown());
		p.box(-9,2,9,-6,2,11,Blocks.CARPET.white());
		p.box(-10,1,9,-10,1,12,Blocks.SPRUCE_SLAB);
		p.box(-5,1,9,-5,1,12,Blocks.SPRUCE_SLAB);
		p.box(-9,1,12,-6,1,12,Blocks.SPRUCE_PLANKS);
		p.put(-8,2,11,Blocks.CARPET.lime());
		// The watchman keeps a washstand by the cot and dries gloves on the
		// rail over the stove. The narrow copper hood gathers into a flue.
		p.put(-11,1,7,Blocks.SPRUCE_PLANKS);
		p.put(-11,2,7,Blocks.FLOWER_POT);
		p.box(-18,2,11,-18,4,14,Blocks.SPRUCE_WOOD);
		p.put(-18,2,10,Blocks.SPRUCE_LOG);
		for(int x:new int[]{-17,-13}) {
			p.box(x,2,11,x,3,11,Blocks.STONE_BRICK_WALL);
			p.put(x,4,11,PIN);
			p.stair(x,6,12,Blocks.BRICK_STAIRS,x==-17?EAST:WEST);
		}
		p.box(-17,4,10,-13,4,10,LIP);
		p.put(-15,5,11,Blocks.LANTERN);
		p.box(-16,6,12,-14,6,12,RUST);
		p.box(-16,8,12,-14,8,12,JADE);
		p.put(-15,7,12,PIN);
		p.box(-12,1,13,-12,2,15,Blocks.BOOKSHELF);
		p.put(-12,3,13,Blocks.POTTED_FERN);
		p.put(-12,3,14,Blocks.LANTERN);
		p.put(-11,1,8,Blocks.WATER_CAULDRON);
		p.box(-5,1,14,-3,1,15,OAK);
		p.put(-5,2,14,Blocks.POTTED_DANDELION);
		p.put(-3,2,14,Blocks.LANTERN);
		p.stair(-2,1,14,Blocks.SPRUCE_STAIRS,EAST);
	}

	private static void stock(KingdomLot p) {
		for(int x:new int[]{4,11,18}) {
			p.box(x,1,13,x,7,13,WOOD);
			p.box(x,1,15,x,7,15,WOOD);
			p.put(x,8,13,Blocks.LANTERN);
		}
		for(int y=1;y<=7;y+=3) {
			p.box(4,y,13,18,y,15,WOOD);
			for(int x=5;x<=17;x++) {
				if(x==11 || (x+y)%4==0) continue;
				p.put(x,y+1,13,x<11?RUST:Blocks.BOOKSHELF);
				if((x+y)%3==0) p.put(x,y+2,13,x<11?MESH:OAK);
			}
		}
		p.box(2,1,6,8,1,8,OAK);
		p.put(4,2,7,Blocks.CARTOGRAPHY_TABLE);
		p.put(7,2,7,Blocks.POTTED_ORANGE_TULIP);
		p.stair(5,1,5,Blocks.DARK_OAK_STAIRS,NORTH);
		p.stair(9,1,7,Blocks.DARK_OAK_STAIRS,EAST);
		p.stair(2,1,9,Blocks.DARK_OAK_STAIRS,SOUTH);
		p.stair(8,1,9,Blocks.DARK_OAK_STAIRS,SOUTH);
		p.box(14,1,6,16,1,8,WOOD);
		p.put(15,2,7,Blocks.BOOKSHELF);
		p.put(16,2,6,Blocks.LANTERN);
		p.stair(13,1,7,Blocks.SPRUCE_STAIRS,WEST);
	}
}
