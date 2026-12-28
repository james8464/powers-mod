package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A shared oven, an inn and a covered bench around a dogleg footpath. */
final class BakersClose {
	private BakersClose() {}

	static void paint(KingdomLot p,int seed) {
		for (int z=-23;z<=23;z++) {
			int bend=z<0 ? -2 : Math.min(3,z/3-2);
			if (!p.near(bend-3,z,bend+3,z)) continue;
			for (int a=-3;a<=3;a++) {
				int u=bend+a;
				int wear=RealmLandscape.hash(seed+u,z)%8;
				p.put(u,0,z,Math.abs(a)==3 ? Blocks.COBBLESTONE : wear<2 ? Blocks.GRAVEL :
						wear<6 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT);
			}
		}
		HousePlan.LOGGIA.raise(p.at(-13,-10,0),7,8,seed%3==0 ? 2 : 3,seed);
		HousePlan.SALTBOX.raise(p.at(11,-12,1),8,7,2,seed+2);
		HousePlan.TWIN.raise(p.at(15,6,1),6,5,1,seed+7);
		KingdomCourts.tree(p,-16,14,seed+2,5);
		KingdomCourts.tree(p,16,18,seed+7,4);
		oven(p.at(-16,4,1));
		for (int x=-13;x<=-3;x++) {
			for (int z=0;z<=2;z++) p.put(x,0,z,(x+z)%7==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
		}
		for (int x=-10;x<=-5;x++) {
			p.put(x,1,6,x==-8 ? Blocks.BARREL : Blocks.SPRUCE_PLANKS);
			p.put(x,2,6,x==-10 ? Blocks.LANTERN : Blocks.SPRUCE_SLAB);
			p.stair(x,1,8,Blocks.OAK_STAIRS,Direction.SOUTH);
		}
		for (int z=11;z<20;z++) {
			p.put(-5,0,z,Blocks.ROOTED_DIRT);
			p.put(-5,1,z,z%4==1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
		}
		rack(p.at(6,14,1));
		if (p.near(-12,4,-4,10)) bakehouse(p);
		if (p.near(6,13,15,22)) yard(p);
	}

	// The stone cooling bench opens towards the tables. The back half shields
	// the last batch from the oven sparks while the front roof admits daylight.
	private static void bakehouse(KingdomLot p) {
		var m=HouseStyle.of(p);
		for(int x:new int[]{-11,-4}) {
			for(int z:new int[]{5,9}) {
				p.box(x,1,z,x,5,z,m.post());
				p.put(x,1,z,m.foot());
				p.put(x,4,z,m.timber());
			}
			p.box(x,6,4,x,6,10,m.post());
		}
		for(int z=4;z<=10;z++) {
			int y=10-Math.abs(z-7);
			for(int x=-12;x<=-4;x++) {
				p.put(x,y-1,z,m.post());
				if (z==7) p.put(x,y,z,m.roof());
				else if (z==8 && x>=-9 && x<=-6) p.put(x,y,z,Blocks.GLASS);
				else p.stair(x,y,z,m.tile(),z>7 ? Direction.NORTH : Direction.SOUTH);
			}
		}
		p.box(-11,6,5,-4,6,5,m.post());
		p.box(-11,6,9,-4,6,9,m.post());
		p.box(-10,3,5,-5,3,5,m.timber());
		p.box(-10,5,5,-5,5,5,m.slab());
		for(int x=-9;x<=-6;x++) p.put(x,4,5,x==-7 ? Blocks.FLOWER_POT : Blocks.CAKE);
		p.put(-7,5,9,Blocks.IRON_CHAIN);
		p.hanging(-7,4,9);
	}

	private static void yard(KingdomLot p) {
		var m=HouseStyle.of(p);
		// The inn has a well for the kneading trough, sunk below a covered capstan.
		var well=p.at(11,18,0);
		well.box(-2,-1,-2,2,1,2,m.foot());
		well.box(-1,0,-1,1,0,1,Blocks.WATER);
		well.box(-1,1,-1,1,1,1,Blocks.AIR);
		for(int s:CrownLandmarks.SIDES) {
			well.box(s*2,2,0,s*2,6,0,m.post());
			well.put(s*2,4,0,m.timber());
			well.box(s*2,6,-2,s*2,6,2,m.post());
		}
		well.box(-2,4,0,2,4,0,m.timber());
		well.box(0,2,0,0,3,0,Blocks.IRON_CHAIN);
		well.put(0,1,0,Blocks.CAULDRON);
		well.box(-3,7,-2,3,7,2,m.roof());
		well.box(-2,8,-1,2,8,1,m.ridge());
		well.hanging(0,6,2);
	}

	private static void oven(KingdomLot p) {
		if (!p.near(-4,-5,4,3)) return;
		p.box(-3,1,-4,3,2,2,Blocks.COBBLESTONE);
		p.box(-3,3,-4,3,5,1,Blocks.BRICKS);
		p.box(-2,6,-3,2,6,0,Blocks.BRICKS);
		p.box(-1,6,-3,1,13,-1,Blocks.GRANITE);
		p.box(-1,12,-3,1,12,-1,Blocks.BRICKS);
		p.box(-1,14,-3,1,14,-1,Blocks.BRICK_SLAB);
		p.put(0,14,-2,Blocks.BLACKSTONE);
		p.box(-1,3,0,1,4,1,Blocks.POLISHED_BLACKSTONE_BRICKS);
		for (int x=-1;x<=1;x++) {
			p.workstation(x,3,1,Blocks.SMOKER);
			p.put(x,5,1,Blocks.CHISELED_TUFF_BRICKS);
		}
		for (int s : CrownLandmarks.SIDES) {
			p.box(2*s,1,2,2*s,4,2,Blocks.STONE_BRICKS);
			p.put(2*s,5,2,Blocks.LANTERN);
			p.box(3*s,1,3,4*s,2,3,Blocks.SPRUCE_LOG);
		}
	}

	private static void rack(KingdomLot p) {
		for (int s : CrownLandmarks.SIDES) {
			p.box(3*s,1,0,3*s,6,0,Blocks.SPRUCE_LOG);
			p.put(3*s,7,0,Blocks.LANTERN);
			p.put(s,1,0,Blocks.HAY_BLOCK);
			p.put(s,2,0,Blocks.HAY_BLOCK);
		}
		p.box(-3,6,0,3,6,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int i=-2;i<=2;i++) {
			Block cloth=i<0 ? p.cloth() : Blocks.WOOL.white();
			if (i!=0) p.box(i,i<0 ? 4 : 3,0,i,5,0,cloth);
		}
	}
}
