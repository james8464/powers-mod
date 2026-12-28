package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The gaps left between houses are working gardens. Follow the materials around
 * each town, from the cloth vat to the drying frame or from the hive to the wax press. */
final class HouseGreens {
	private HouseGreens() {}

	static void plot(KingdomLot p,int side,boolean east,int distance) {
		var m=HouseStyle.of(p);
		p.box(-1,0,3,1,0,11,m.timber());
		p.box(-1,1,3,1,1,11,Blocks.AIR);
		if (!p.near(-6,-6,6,6)) return;
		switch (p.c.index) {
			case 1 -> silk(p,m,side);
			case 2 -> field(p,m,side,east);
			case 3 -> garden(p,m,side,east);
			case 4 -> lock(p,m,side,distance);
			case 6 -> paper(p,m,side,east);
			default -> throw new IllegalArgumentException("No vacant garden in this district");
		}
	}

	// This three-sided frame stands well back from the aisle. The shade faces
	// the market. The longer rafter over the greenhouses points away from it.
	private static void shed(KingdomLot p,HouseStyle m,int span,int top,boolean glazed) {
		for(int s:CrownLandmarks.SIDES) {
			for(int z=-2;z<=2;z+=4) {
				p.box(s*span,1,z,s*span,top-1,z,m.post());
				p.put(s*span,1,z,m.foot());
				p.corbel(s*(span-1),top-2,z,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			}
			p.box(s*span,top-1,-3,s*span,top-1,3,m.post());
			p.box(-span,top-1,s*2,span,top-1,s*2,m.post());
		}
		for(int x=-span-1;x<=span+1;x++) {
			int h=top+span+1-Math.abs(x);
			p.box(x,h-1,-3,x,h-1,3,m.post());
			if(x==0) p.box(x,h,-3,x,h,3,m.ridge());
			else for(int z=-3;z<=3;z++) {
				if(glazed && Math.abs(z)<=1) p.box(x,h-1,z,x,h,z,Blocks.GLASS);
				else p.stair(x,h,z,Math.abs(z)==3 ? m.stair() : m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		p.box(0,top-1,-2,0,top+span-1,-2,m.post());
		p.put(0,top,2,p.c.lamp);
		p.put(0,top,3,p.c.glass);
		p.hanging(span-1,top-2,-2);
	}

	private static void silk(KingdomLot p,HouseStyle m,int side) {
		p.box(-5,0,-5,5,0,4,m.timber());
		p.box(-4,0,-4,4,0,3,m.upper());
		switch(side) {
			case 0 -> {
				// Samples hang from separate bars so the buyer can see the weave against the light.
				for(int s:CrownLandmarks.SIDES) {
					p.box(s*4,1,-4,s*4,7,-4,m.post());
					p.box(s*4,1,2,s*4,5,2,Blocks.ACACIA_FENCE);
					p.box(s*4,1,2,s*4,2,2,m.post());
					p.put(s*4,6,2,Blocks.LANTERN);
					p.box(s*2,1,3,s*4,1,3,m.timber());
					p.workstation(3*s,1,3,Blocks.LOOM);
					p.put(2*s,2,3,HouseFront.pot(1));
				}
				p.box(-5,7,-4,5,7,-4,m.post());
				p.box(-4,5,2,4,5,2,m.post());
				for(int x=-4;x<=4;x++) {
					Block colour=x< -1 ? Blocks.WOOL.yellow() : x<2 ? p.cloth() : Blocks.WOOL.red();
					p.box(x,2+Math.abs(x)%2,-4,x,6,-4,colour);
					if(x==0 || Math.abs(x)==3) continue;
					for(int z=-3;z<=2;z++) p.put(x,z< -2 ? 7 : z<1 ? 6 : 5,z,
							Math.abs(x)==4 ? p.cloth() : Blocks.WOOL.white());
				}
			}
			case 1 -> {
				shed(p.at(-2,-2,0),m,2,5,false);
				p.box(-3,1,-3,-1,1,-1,Blocks.CUT_RED_SANDSTONE);
				p.box(-2,1,-3,-2,1,-1,Blocks.WATER_CAULDRON);
				p.box(2,1,-4,4,1,2,Blocks.CLAY);
				p.box(3,2,-4,4,2,-3,Blocks.TERRACOTTA);
				p.workstation(3,1,2,Blocks.FURNACE);
				p.put(2,2,2,Blocks.FLOWER_POT);
				p.box(-4,1,4,-2,1,4,m.post());
				p.box(-4,2,4,-3,2,4,p.cloth());
			}
			case 2 -> {
				shed(p.at(1,-2,0),m,3,6,true);
				p.box(-1,1,-3,3,1,-3,m.timber());
				p.workstation(1,1,-3,Blocks.LOOM);
				p.stair(1,1,-2,Blocks.ACACIA_STAIRS,Direction.SOUTH);
				for(int x=-3;x<=3;x+=2) {
					p.box(x,1,3,x,4,3,m.post());
					p.put(x,5,3,m.slab());
					if(x<3 && x!=-1) p.box(x+1,2,3,x+1,4,3,x<0 ? Blocks.WOOL.white() : p.cloth());
				}
				p.box(-4,4,3,4,4,3,m.post());
			}
			case 3 -> {
				p.box(-4,1,-4,-2,2,3,Blocks.WOOL.orange());
				p.box(-3,3,-3,-2,3,1,Blocks.WOOL.white());
				p.box(2,1,-3,4,1,3,m.post());
				p.box(3,2,-4,3,5,3,m.timber());
				for (int z=-3;z<=2;z++) {
					int h=7-Math.abs(z)/2;
					p.box(1,h,z,5,h,z,z%2==0 ? p.cloth() : Blocks.WOOL.white());
					p.box(3,5,z,3,h-1,z,m.post());
				}
				p.workstation(2,2,3,Blocks.BARREL);
				p.put(2,3,3,Blocks.LANTERN);
			}
		}
	}

	private static void field(KingdomLot p,HouseStyle m,int side,boolean east) {
		int s=east ? -1 : 1;
		p.box(1*s,0,-5,5*s,0,4,Blocks.PACKED_MUD);
		p.box(-5*s,0,-4,-2*s,0,3,Blocks.ROOTED_DIRT);
		if(east) shed(p.at(-2,-2,1),m,2,side+4,false);
		else KingdomCourts.tree(p,-2,-2,side,3);
		for (int z=-3;z<=2;z++) {
			p.put(-4*s,1,z,z<0 ? Blocks.HAY_BLOCK : Blocks.MELON);
			if (z< -1) p.put(-4*s,2,z,Blocks.HAY_BLOCK);
			p.put(-3*s,1,z,z<0 ? Blocks.PUMPKIN : Blocks.HAY_BLOCK);
		}
		switch(side) {
			case 0 -> {
				// Cart bed, axles and a pair of shafts ready for the grain road.
				p.box(2,2,-3,4,2,1,m.timber());
				p.box(2,3,-3,4,3,0,Blocks.HAY_BLOCK);
				p.box(3,4,-3,4,4,-1,Blocks.HAY_BLOCK);
				for(int x=2;x<=4;x+=2) {
					p.box(x,1,-2,x,1,0,m.post());
					p.box(x,2,2,x,2,5,Blocks.OAK_FENCE);
					p.box(x,3,-3,x,3,0,Blocks.OAK_FENCE);
				}
			}
			case 1 -> {
				p.box(2*s,1,-2,4*s,1,1,Blocks.MUD_BRICKS);
				p.box(2*s,2,-2,4*s,3,-1,Blocks.BRICKS);
				p.workstation(3*s,1,1,Blocks.SMOKER);
				p.box(4*s,4,-2,4*s,east ? 6 : 8,-2,Blocks.BRICK_WALL);
				p.box(2*s,1,4,4*s,1,4,m.timber());
				p.put(2*s,2,4,east ? Blocks.CAKE : Blocks.POTTED_DANDELION);
				p.put(4*s,2,4,Blocks.LANTERN);
			}
			case 2 -> {
				p.box(2*s,1,-2,2*s,6,-2,m.post());
				p.box(4*s,1,-2,4*s,6,-2,m.post());
				p.box(s,6,-2,5*s,6,-2,m.post());
				p.box(3*s,3,-2,3*s,5,-2,Blocks.OAK_FENCE);
				p.box(2*s,2,-2,4*s,2,-2,Blocks.OAK_SLAB);
				p.box(2*s,1,-2,4*s,1,0,Blocks.COMPOSTER);
				p.workstation(3*s,1,3,east ? Blocks.BARREL : Blocks.WATER_CAULDRON);
				p.put(4*s,1,3,Blocks.PUMPKIN);
			}
			case 3 -> {
				p.box(2*s,1,0,4*s,1,3,m.timber());
				p.workstation(3*s,2,0,Blocks.GRINDSTONE);
				p.put(2*s,2,3,Blocks.FLOWER_POT);
				p.put(4*s,2,3,Blocks.LANTERN);
				p.box(4*s,2,1,4*s,5,1,m.post());
				p.box(s,5,1,4*s,5,1,m.post());
				p.box(s,3,1,s,4,1,Blocks.IRON_CHAIN);
				p.put(s,2,1,east ? Blocks.HAY_BLOCK : Blocks.MELON);
			}
		}
	}

	private static void garden(KingdomLot p,HouseStyle m,int side,boolean east) {
		int s=east ? 1 : -1;
		if (side==1 || side==2) shed(p.at(2*s,-2,0),m,2,east ? 5 : 6,side==1);
		else KingdomCourts.tree(p,2*s,-2,side+5,3);
		p.box(-5*s,0,-4,-2*s,0,4,m.foot());
		p.box(-4*s,1,-3,-2*s,1,3,m.post());
		for(int z=-2;z<=2;z++) {
			p.put(-3*s,1,z,Blocks.MOSS_BLOCK);
			p.put(-3*s,2,z,switch(side) {
				case 0 -> z<0 ? Blocks.AZALEA : Blocks.FLOWERING_AZALEA;
				case 1 -> z==0 ? Blocks.WATER_CAULDRON : Blocks.FERN;
				case 2 -> z<1 ? Blocks.POTTED_RED_MUSHROOM : Blocks.POTTED_BROWN_MUSHROOM;
				default -> z%2==0 ? Blocks.POTTED_OAK_SAPLING : Blocks.POTTED_FERN;
			});
		}
		p.box(2*s,1,3,4*s,1,3,m.timber());
		p.workstation(2*s,1,3,east ? Blocks.COMPOSTER : Blocks.BARREL);
		p.put(4*s,2,3,Blocks.LANTERN);
		if(side==0 || side==3) {
			p.box(-4*s,1,-3,-4*s,6,-3,m.post());
			p.box(-4*s,1,3,-4*s,6,3,m.post());
			p.box(-4*s,6,-3,-4*s,6,3,m.post());
			for(int z=-3;z<=3;z+=2) p.box(-5*s,6,z,-2*s,6,z,m.post());
			p.box(-5*s,7,-2,-3*s,7,3,Blocks.OAK_LEAVES);
			p.box(-4*s,5,3,-3*s,6,3,Blocks.FLOWERING_AZALEA_LEAVES);
			p.hanging(-2*s,5,1);
		} else {
			p.box(2*s,1,-3,3*s,1,-1,m.timber());
			p.workstation(2*s,1,-2,side==1 ? Blocks.WATER_CAULDRON : Blocks.BREWING_STAND);
			p.put(3*s,2,-1,side==1 ? Blocks.POTTED_OAK_SAPLING : Blocks.POTTED_BROWN_MUSHROOM);
		}
	}

	// Both halves of the paired basin use a continuous bed. The plank walk
	// comes in from the road and folds around the wet side to the mooring posts.
	private static void lock(KingdomLot p,HouseStyle m,int side,int distance) {
		boolean near=distance<(side==0 ? 180 : side==1 ? 155 : 120);
		int s=near ? -1 : 1;
		p.box(-5,-1,-6,5,0,5,Blocks.PRISMARINE_BRICKS);
		p.box(-4,0,-5,4,0,3,Blocks.WATER);
		p.box(-1,0,-4,1,0,6,m.timber());
		p.box(2*s,0,-5,4*s,0,4,m.timber());
		for(int z=-5;z<=4;z+=3) {
			p.box(-4*s,0,z,-4*s,2,z,m.post());
			if(z==4 || z==-5) p.put(-4*s,3,z,Blocks.LANTERN);
		}
		switch(side) {
			case 0 -> {
				p.box(4*s,1,-2,4*s,7,-2,m.post());
				p.box(-3*s,7,-2,4*s,7,-2,m.post());
				p.box(-3*s,3,-2,-3*s,6,-2,Blocks.IRON_CHAIN);
				p.workstation(-3*s,2,-2,Blocks.BARREL);
				p.line(4*s,4,-2,s,7,-2,m.timber());
				p.workstation(3*s,1,2,Blocks.BARREL);
				p.box(2*s,1,3,4*s,1,3,near ? Blocks.WOOL.white() : Blocks.DRIED_KELP_BLOCK);
			}
			case 1 -> {
				shed(p.at(2*s,-2,0),m,2,5,false);
				p.box(2*s,1,-3,3*s,1,-1,Blocks.DRIED_KELP_BLOCK);
				p.box(2*s,1,1,4*s,1,1,m.timber());
				p.workstation(2*s,2,1,Blocks.CARTOGRAPHY_TABLE);
				p.put(3*s,2,1,Blocks.DEAD_BRAIN_CORAL_BLOCK);
			}
			case 2 -> {
				p.box(3*s,1,-4,3*s,7,-4,m.post());
				p.box(3*s,1,3,3*s,7,3,m.post());
				p.box(3*s,7,-4,3*s,7,3,m.post());
				for(int z=-3;z<=2;z++) {
					int hem=2+Math.abs(z+1)/2;
					p.box(3*s,hem,z,3*s,6,z,z%3==0 ? p.cloth() : Blocks.WOOL.white());
				}
				p.workstation(2*s,1,2,Blocks.LOOM);
			}
			case 3 -> {
				p.box(-3*s,1,-4,-3*s,1,2,m.post());
				p.box(-2*s,1,-3,-2*s,1,1,m.slab());
				p.box(-3*s,2,-4,-3*s,2,-3,m.timber());
				p.box(-3*s,2,1,-3*s,2,2,m.timber());
				p.box(2*s,1,-2,4*s,1,0,Blocks.SPRUCE_PLANKS);
				p.workstation(2*s,2,-1,Blocks.GRINDSTONE);
				p.workstation(4*s,2,0,Blocks.BARREL);
			}
		}
	}

	private static void paper(KingdomLot p,HouseStyle m,int side,boolean east) {
		int s=east ? 1 : -1;
		p.box(-4,0,-4,4,0,4,Blocks.POLISHED_ANDESITE);
		p.box(-3,0,-3,3,0,3,Blocks.BAMBOO_MOSAIC);
		KingdomCourts.tree(p,-3*s,-2,side+4,3);
		p.box(2*s,1,-4,4*s,1,3,m.timber());
		p.put(4*s,2,3,Blocks.POTTED_ALLIUM);
		for(int z=-4;z<=2;z+=6) {
			p.box(4*s,1,z,4*s,6,z,m.post());
			p.box(2*s,5,z,4*s,5,z,m.post());
			p.box(s,6,z,5*s,6,z,Blocks.CHERRY_PLANKS);
			p.put(2*s,4,z,Blocks.IRON_CHAIN);
			p.hanging(2*s,3,z);
		}
		p.box(4*s,6,-4,4*s,6,2,m.post());
		p.box(2*s,6,-4,2*s,6,2,m.post());
		for(int z=-3;z<=1;z++) {
			p.box(2*s,6,z,4*s,6,z,side==3 ? Blocks.GLASS : Blocks.CHERRY_LEAVES);
			p.put(3*s,2,z,switch(side) {
				case 0 -> z==0 ? Blocks.WATER_CAULDRON : Blocks.STRIPPED_BIRCH_WOOD;
				case 1 -> z%2==0 ? Blocks.FLOWER_POT : Blocks.BOOKSHELF;
				case 2 -> z<0 ? Blocks.CHERRY_PLANKS : Blocks.WOOL.white();
				default -> Blocks.BOOKSHELF;
			});
		}
		p.box(-4*s,1,4,-2*s,1,4,m.post());
		p.put(-4*s,2,4,Blocks.LANTERN);
		p.workstation(-2*s,2,4,switch (side) {
			case 0 -> Blocks.COMPOSTER;
			case 1 -> Blocks.BREWING_STAND;
			case 2 -> Blocks.LOOM;
			default -> Blocks.LECTERN;
		});
		if(east) p.box(-4*s,1,3,-2*s,1,3,m.slab());
		else p.box(-5*s,1,1,-3*s,1,2,Blocks.FLOWERING_AZALEA_LEAVES);
	}
}
