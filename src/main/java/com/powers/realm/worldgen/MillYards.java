package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Wind catches the tall ridge mills, but the damp orchard has short, tightly
 * reefed canvas. The different jobs on the ground can be read from the sails. */
enum MillYards {
	THRESHING(HousePlan.HALL, 3, 18, 14, 3, 4),
	BAKEHOUSE(HousePlan.TWIN, 2, 13, 10, 1, 3),
	HIGH_MILL(HousePlan.LOGGIA, 4, 24, 18, 4, 4),
	SAIL_LOFT(HousePlan.SALTBOX, 3, 17, 12, -2, 3),
	CIDER(HousePlan.HALL, 2, 14, 11, -3, 2);

	private final HousePlan plan;
	private final int floors, axis, radius, slant, cloth;

	MillYards(HousePlan plan, int floors, int axis, int radius, int slant, int cloth) {
		this.plan=plan;
		this.floors=floors;
		this.axis=axis;
		this.radius=radius;
		this.slant=slant;
		this.cloth=cloth;
	}

	static MillYards lot(int city,int style) {
		// KingdomStreets reserves 11 addresses per side. Sunspire has one
		// mill facing each wind. The only one beneath a forest is Elderbough's.
		if (city==3) return CIDER;
		return switch ((style-31*city)/11) {
			case 1 -> BAKEHOUSE;
			case 2 -> HIGH_MILL;
			case 3 -> SAIL_LOFT;
			default -> THRESHING;
		};
	}

	void mill(KingdomLot p,int style) {
		plan.raise(p.at(0,-7,0),6,6,floors,style,true);
		if(p.near(-6,-13,6,-1)) millstones(p);
		if(!p.near(-radius,-1,radius,7)) return;
		// The long axle passes through the upper face of the mill. Every spar
		// has a timber core one block behind the stitched edge of its sail.
		p.box(-1,axis-1,-1,1,axis+1,5,Blocks.DARK_OAK_WOOD);
		for (int turn=0;turn<4;turn++) {
			boolean furled=this==SAIL_LOFT && turn==3;
			for (int i=2;i<=radius;i++) {
				int width=i<4 ? 0 : furled ? 1 : Math.min(cloth,i-3);
				int leading=i*slant/6;
				for (int j=0;j<=width;j++) {
					int bend=leading-(slant<0 ? -j : j);
					int x=switch(turn) {case 0 -> i; case 1 -> -bend; case 2 -> -i; default -> bend;};
					int y=axis+switch(turn) {case 0 -> bend; case 1 -> i; case 2 -> -bend; default -> -i;};
					boolean rib=i==radius || i==radius-4 || i==6;
					if (j==0) {
						p.put(x,y,4,Blocks.DARK_OAK_WOOD);
						p.put(x,y,5,rib ? Blocks.CUT_COPPER.waxed().exposed() : Blocks.STRIPPED_SPRUCE_WOOD);
					} else {
						if (rib) p.put(x,y,4,Blocks.STRIPPED_OAK_WOOD);
						p.put(x,y,5,furled || j==cloth && this!=HIGH_MILL ? p.cloth() :
								this==CIDER && i%5==0 ? Blocks.WOOL.lime() : Blocks.WOOL.white());
					}
				}
			}
		}
		p.box(-1,axis,6,1,axis,6,Blocks.CUT_COPPER.waxed().exposed());
		p.box(0,axis-1,6,0,axis+1,6,Blocks.CUT_COPPER.waxed().exposed());
		p.put(0,axis,7,Blocks.CHISELED_COPPER.waxed().exposed());
	}

	private void millstones(KingdomLot p) {
		p.box(1,1,-10,4,1,-7,Blocks.POLISHED_ANDESITE);
		p.box(2,2,-9,3,2,-8,Blocks.SMOOTH_STONE);
		p.box(2,3,-9,2,5,-9,Blocks.DARK_OAK_LOG);
		p.box(1,5,-9,5,5,-9,Blocks.STRIPPED_SPRUCE_WOOD);
		p.workstation(3,2,-7,this==CIDER ? Blocks.WATER_CAULDRON : Blocks.GRINDSTONE);
		p.workstation(4,2,-7,Blocks.BARREL);
		p.box(-2,1,-12,0,1,-12,Blocks.SPRUCE_PLANKS);
		p.put(-2,2,-12,Blocks.LANTERN);
		p.workstation(0,2,-12,this==BAKEHOUSE ? Blocks.SMOKER : Blocks.CRAFTING_TABLE);
		p.box(3,1,-4,5,1,-3,this==CIDER ? Blocks.MOSS_BLOCK : Blocks.HAY_BLOCK);
		if(this==CIDER) p.put(4,2,-3,Blocks.FLOWERING_AZALEA);
		else if(this==BAKEHOUSE) p.put(4,2,-3,Blocks.CAKE);
		else p.put(4,2,-3,Blocks.COMPOSTER);
	}

	// A dry stage for threshing, a cooling rack, a store tower, a canvas
	// repair scaffold and a cider press occupy the old lean-to respectively.
	void workshop(KingdomLot q,HouseStyle m) {
		for (int s:CrownLandmarks.SIDES) {
			q.box(7*s,1,-4,7*s,7,-4,m.post());
			q.box(7*s,1,3,7*s,7,3,m.post());
			q.box(7*s,7,-4,7*s,7,3,m.post());
			q.box(7*s,1,3,7*s,2,3,m.foot());
			q.corbel(6*s,6,3,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			q.box(5*s,5,3,5*s,6,3,Blocks.IRON_CHAIN);
			q.hanging(5*s,4,3);
		}
		q.box(-7,7,3,7,7,3,m.post());
		q.box(-7,7,-4,7,7,-4,m.post());
		q.box(-7,0,-4,7,0,3,Blocks.SPRUCE_PLANKS);
		for (int z=-5;z<=4;z++) {
			int h=this==CIDER ? 12-Math.abs(z) : this==BAKEHOUSE ? 9-z/3 : 10-Math.abs(z)/2;
			q.box(-8,h,z,8,h,z,m.roof());
			q.box(-8,h+1,z,8,h+1,z,m.ridge());
			for (int side:CrownLandmarks.SIDES) q.box(side*7,7,z,side*7,h,z,m.post());
		}
		q.box(-6,1,-3,-3,2,-1,this==CIDER ? Blocks.MOSS_BLOCK : Blocks.HAY_BLOCK);
		q.workstation(-6,1,1,Blocks.BARREL);
		q.put(-5,1,1,Blocks.WATER_CAULDRON);
		switch(this) {
			case THRESHING -> {
				q.box(-6,3,-3,-4,4,-2,Blocks.HAY_BLOCK);
				q.box(0,1,-2,5,1,0,Blocks.STRIPPED_OAK_WOOD);
				q.box(1,2,-2,3,2,-1,Blocks.HAY_BLOCK);
				q.workstation(5,2,0,Blocks.COMPOSTER);
				q.box(0,7,-4,0,7,3,m.post());
				q.box(0,4,1,0,6,1,Blocks.IRON_CHAIN);
				q.put(0,3,1,Blocks.HAY_BLOCK);
			}
			case BAKEHOUSE -> {
				q.box(3,1,-3,6,5,-1,Blocks.BRICKS);
				q.box(4,6,-3,5,14,-2,Blocks.MUD_BRICKS);
				q.box(4,14,-3,5,14,-2,Blocks.BRICK_SLAB);
				for (int x=4;x<=5;x++) {
					q.workstation(x,1,-1,Blocks.SMOKER);
					q.put(x,2,-1,Blocks.SHROOMLIGHT);
					q.shutter(x,2,0,Blocks.IRON_TRAPDOOR);
				}
				q.box(-3,1,2,3,1,2,Blocks.STRIPPED_SPRUCE_WOOD);
				q.put(-2,2,2,Blocks.CAKE);
				q.put(2,2,2,Blocks.POTTED_DANDELION);
			}
			case HIGH_MILL -> {
				for(int h=1;h<=18;h++) {
					int radius=h<15 ? 3 : 18-h;
					for (int x=-radius;x<=radius;x++) {
						int z=CrownLandmarks.chord(radius,x);
						q.box(3+x,h,-z,3+x,h,z,h>=15 ? Blocks.BRICKS :
								h%4==1 ? Blocks.STRIPPED_OAK_WOOD : Blocks.CUT_SANDSTONE);
					}
				}
				q.box(2,1,3,4,3,3,Blocks.HAY_BLOCK);
				q.box(2,4,3,4,4,4,m.post());
				q.box(3,12,3,3,12,5,m.post());
				q.box(3,7,5,3,11,5,Blocks.IRON_CHAIN);
				q.workstation(3,6,5,Blocks.BARREL);
			}
			case SAIL_LOFT -> {
				q.box(-2,1,0,5,1,1,Blocks.STRIPPED_SPRUCE_WOOD);
				for (int x=-2;x<=5;x++) {
					q.box(x,7,-4,x,7,0,m.post());
					q.box(x,3+Math.abs(x-1)/2,0,x,6,0,x==3 ? q.cloth() : Blocks.WOOL.white());
				}
				q.workstation(5,2,1,Blocks.LOOM);
				q.box(-1,2,1,3,2,1,Blocks.CARPET.white());
			}
			case CIDER -> {
				q.box(0,1,-2,6,1,2,Blocks.SPRUCE_PLANKS);
				q.box(0,2,0,0,6,0,m.post());
				q.box(6,2,0,6,6,0,m.post());
				q.box(0,6,0,6,6,0,m.post());
				q.box(3,4,0,3,6,0,Blocks.STRIPPED_SPRUCE_LOG);
				q.box(1,4,-1,5,4,1,m.timber());
				q.box(1,2,-1,5,2,1,Blocks.MELON);
				q.workstation(3,2,2,Blocks.COMPOSTER);
				q.box(-5,3,-2,-3,3,-1,Blocks.FLOWERING_AZALEA_LEAVES);
			}
		}
	}
}
