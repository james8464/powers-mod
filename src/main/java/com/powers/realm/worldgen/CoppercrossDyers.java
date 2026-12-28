package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Spinners' gallery, drying court and the stepped dye pans along the eastern millrace. */
final class CoppercrossDyers {
	private static final Block LIME = Blocks.SMOOTH_QUARTZ;
	private static final Block PLINTH = Blocks.CHISELED_SANDSTONE;
	private static final Block WOOD = Blocks.STRIPPED_ACACIA_WOOD;
	private static final Block BEAM = Blocks.DARK_OAK_WOOD;
	private static final Block CLAY = Blocks.DYED_TERRACOTTA.orange();
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PATINA = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block SUN = Blocks.OCHRE_FROGLIGHT;
	private static final Block CREAM = Blocks.WOOL.white();
	private static final Block GOLD = Blocks.WOOL.yellow();
	private static final Block SILK = Blocks.WOOL.orange();

	private CoppercrossDyers() {}

	static void paint(KingdomLot p) {
		pavement(p);
		if (p.near(-22,-22,8,-1)) {
			house(p);
			carving(p);
			weavingFloor(p);
			dryingRoof(p);
		}
		if (p.near(3,-19,21,-1)) cupola(p.at(12,-10,0));
		if (p.near(-22,2,-9,20)) saltShed(p);
		if (p.near(16,-22,22,22)) millrace(p);
		if (p.near(-10,-1,19,22)) dyeYard(p);
		if (p.near(-22,2,17,21)) tenterFrames(p);
		if (p.near(-23,19,-5,23)) saffron(p);
	}

	private static void pavement(KingdomLot p) {
		for (int z=-22; z<=22; z++) for (int x=-22; x<=22; x++) {
			if (!p.near(x,z,x,z)) continue;
			int k=RealmLandscape.hash(x,z);
			if (z>0 && (x>17 || x< -19 || z>18) && k%3==0) continue;
			Block b=switch (k%9) {
				case 0,1 -> Blocks.PACKED_MUD;
				case 2 -> Blocks.GRANITE;
				case 3 -> Blocks.TERRACOTTA;
				default -> Blocks.MUD_BRICKS;
			};
			if (Math.abs(x)<2 || z==0 || z==-1) b=k%5==0 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE;
			if (Math.abs(x)==2) b=(z%4==0) ? Blocks.CHISELED_RED_SANDSTONE : CLAY;
			p.put(x,0,z,b);
		}
	}

	private static void house(KingdomLot p) {
		p.box(-19,0,-21,6,0,-6,Blocks.BIRCH_PLANKS);
		p.box(-19,1,-21,6,14,-21,Blocks.QUARTZ_BRICKS);
		p.box(-19,1,-20,-19,14,-6,LIME);
		p.box(6,1,-20,6,14,-6,LIME);
		p.box(-19,1,-6,6,14,-6,LIME);
		for (int y=0; y<=7; y+=7) {
			int h=y+7;
			p.box(-19,h,-21,6,h,-6,y==0 ? Blocks.BIRCH_PLANKS : Blocks.SMOOTH_SANDSTONE);
			p.box(6,y+1,-15,6,y+5,-10,Blocks.AIR);
			for (int z=-19; z<=-9; z+=5) {
				p.box(-19,y+2,z-1,-19,y+5,z+1,Blocks.STAINED_GLASS.orange());
				p.box(-20,y+1,z-1,-20,y+1,z+1,COPPER);
				p.box(-20,y+6,z-1,-20,y+6,z+1,WOOD);
				p.box(-20,y+2,z-2,-20,y+5,z-2,Blocks.QUARTZ_PILLAR);
				p.put(-20,y+2,z,Blocks.POTTED_ORANGE_TULIP);
			}
			for (int x=-17; x<6; x+=5) {
				p.box(x-1,y+2,-21,x+1,y+5,-21,Blocks.STAINED_GLASS.yellow());
				p.box(x-1,y+1,-22,x+1,y+1,-22,COPPER);
				p.box(x-1,y+6,-22,x+1,y+6,-22,WOOD);
				p.box(x+2,y+1,-22,x+2,y+6,-22,PLINTH);
			}
			for (int x=-12; x<=0; x+=6) {
				p.box(x,y+1,-20,x,y+6,-20,WOOD);
				p.box(x,y+6,-20,x,y+6,-6,WOOD);
				p.put(x,y+5,-12,Blocks.IRON_CHAIN);
				p.put(x,y+4,-12,SUN);
			}
		}
		// Opposed flights share a broad turn at the back of the house.
		p.box(-18,7,-14,-17,7,-8,Blocks.AIR);
		p.box(-15,14,-15,-14,14,-9,Blocks.AIR);
		for (int i=0; i<7; i++) for (int x=-18; x<=-17; x++) {
			p.stair(x,1+i,-8-i,Blocks.BIRCH_STAIRS,Direction.NORTH);
			p.stair(x+3,8+i,-15+i,Blocks.BIRCH_STAIRS,Direction.SOUTH);
		}
		p.box(-16,1,-14,-16,6,-8,Blocks.QUARTZ_BRICKS);
		p.box(-16,8,-14,-16,13,-9,Blocks.QUARTZ_BRICKS);
		p.box(-16,1,-12,-16,6,-12,CLAY);
		p.box(-16,8,-12,-16,13,-12,CLAY);
		p.put(-16,3,-9,SUN);
		p.put(-16,11,-14,SUN);
	}

	private static void carving(KingdomLot p) {
		// Recessed three-lobed bays. The upper row opens onto the sample walk.
		p.box(-20,7,-5,5,7,-3,Blocks.SMOOTH_SANDSTONE);
		for (int y=0; y<=7; y+=7) {
			for (int x=-18; x<=0; x+=6) {
				p.box(x,y+1,-5,x,y+6,-4,CLAY);
				p.box(x,y+1,-3,x,y+6,-3,Blocks.QUARTZ_PILLAR);
				p.put(x,y+1,-3,PLINTH);
				p.put(x,y+5,-3,Blocks.CHISELED_RED_SANDSTONE);
				p.box(x-1,y+6,-3,x+1,y+6,-3,LIME);
				p.box(x-1,y+7,-3,x+1,y+7,-3,COPPER);
				p.stair(x-1,y+5,-3,Blocks.QUARTZ_STAIRS,Direction.EAST);
				p.stair(x+1,y+5,-3,Blocks.QUARTZ_STAIRS,Direction.WEST);
			}
			for (int x=-15; x<=3; x+=6) {
				boolean open=x==-3 || x==3 || y>0 && x==-9;
				p.box(x-2,y+1,-6,x+2,y+5,-6,open ? Blocks.AIR : Blocks.STAINED_GLASS.orange());
				p.put(x,y+6,-6,Blocks.STAINED_GLASS.yellow());
				if (!open) {
					p.box(x,y+1,-6,x,y+4,-6,Blocks.QUARTZ_PILLAR);
					p.box(x-2,y+1,-5,x+2,y+1,-5,COPPER);
					p.put(x,y+2,-5,Blocks.POTTED_FERN);
				}
				for (int s=-1; s<=1; s+=2) {
					p.put(x+2*s,y+5,-6,CLAY);
					p.put(x+s,y+6,-4,CLAY);
					p.put(x+2*s,y+6,-4,WOOD);
				}
				p.box(x-2,y+7,-3,x+2,y+7,-3,Blocks.CUT_SANDSTONE);
				p.put(x,y+6,-3,Blocks.CHISELED_QUARTZ_BLOCK);
				p.put(x,y+5,-3,SUN);
				p.put(x,y+4,-3,Blocks.IRON_CHAIN);
			}
		}
		// The cart aisle spans the two central bays, with a pendant where the arches meet.
		p.box(0,1,-6,0,4,-3,Blocks.AIR);
		p.box(0,5,-6,0,5,-3,WOOD);
		p.put(0,5,-3,SUN);
		p.box(-18,8,-3,4,8,-3,COPPER);
		for (int x=-18; x<=3; x+=3) {
			p.put(x,8,-3,Blocks.CHISELED_RED_SANDSTONE);
			if (x%6!=0) p.put(x,9,-3,Blocks.POTTED_AZURE_BLUET);
		}
		// A projecting oriel over the west stair, with diamond glass and a copper hood.
		p.box(-20,7,-5,-14,7,-2,WOOD);
		p.box(-19,8,-5,-15,13,-2,Blocks.STAINED_GLASS.orange());
		p.box(-18,8,-5,-16,12,-3,Blocks.AIR);
		p.box(-18,8,-6,-16,12,-6,Blocks.AIR);
		for (int s=-1; s<=1; s+=2) {
			p.box(-17+2*s,8,-2,-17+2*s,13,-2,WOOD);
			p.put(-17+s,11,-2,Blocks.STAINED_GLASS.yellow());
			p.box(-17+2*s,3,-4,-17+2*s,6,-4,PLINTH);
			p.box(-17+2*s,1,-4,-17+2*s,2,-4,CLAY);
		}
		p.put(-17,10,-2,Blocks.STAINED_GLASS.yellow());
		p.put(-17,12,-2,Blocks.STAINED_GLASS.yellow());
		p.put(-17,11,-2,SUN);
		for (int i=0; i<=3; i++)
			p.box(-20+i,14+i,-6,-14-i,14+i,-1-i,i==0 ? PATINA : COPPER);
		p.put(-17,18,-4,Blocks.LANTERN);
	}

	private static void weavingFloor(KingdomLot p) {
		// Loom benches leave a broad central aisle, with the pattern archive upstairs.
		for (int x=-11; x<=4; x+=5) {
			p.box(x,1,-19,x+2,1,-17,WOOD);
			p.workstation(x+1,1,-17,Blocks.LOOM);
			p.put(x,2,-19,Blocks.LANTERN);
			p.put(x+1,2,-18,x<0 ? SILK : CREAM);
			p.box(x,8,-19,x+2,10,-19,Blocks.BOOKSHELF);
			p.box(x,8,-18,x+2,8,-18,Blocks.BIRCH_PLANKS);
			p.put(x+1,9,-18,Blocks.POTTED_DEAD_BUSH);
			p.stair(x,8,-17,Blocks.BIRCH_STAIRS,Direction.SOUTH);
		}
		p.box(-12,1,-11,-6,1,-10,Blocks.ACACIA_PLANKS);
		p.put(-10,1,-10,Blocks.CRAFTING_TABLE);
		p.put(-7,2,-11,Blocks.LANTERN);
		for (int x=-12; x<=-6; x+=2) {
			p.box(x,2,-11,x,3,-11,x%4==0 ? GOLD : SILK);
			p.put(x,4,-11,Blocks.BIRCH_SLAB);
		}
		p.box(-12,8,-9,3,8,-8,Blocks.BAMBOO_MOSAIC);
		p.box(-3,8,-9,-1,8,-8,Blocks.AIR);
		for (int x=-11; x<=2; x+=3) {
			if (x>=-3 && x<=-1) continue;
			p.put(x,9,-8,x%2==0 ? CREAM : SILK);
			p.put(x,9,-9,Blocks.LANTERN);
		}
	}

	private static void dryingRoof(KingdomLot p) {
		p.box(-20,14,-21,-20,14,-6,Blocks.SMOOTH_SANDSTONE);
		p.box(-20,15,-21,6,15,-21,COPPER);
		p.box(-20,15,-21,-20,15,-6,COPPER);
		p.box(-13,15,-5,4,15,-5,PLINTH);
		for (int x=-12; x<=0; x+=3) {
			p.box(x,14,-5,x,16,-5,Blocks.QUARTZ_PILLAR);
			p.put(x,17,-5,Blocks.SMOOTH_QUARTZ_SLAB);
		}
		for (int z=-18; z<=-11; z+=7) {
			p.box(-12,15,z,-12,21,z,BEAM);
			p.box(1,15,z,1,21,z,BEAM);
			p.box(-13,20,z,2,20,z,WOOD);
			p.put(-12,22,z,Blocks.LANTERN);
			p.put(1,22,z,Blocks.LANTERN);
			for (int x=-11; x<=-1; x+=4) {
				int hem=z==-11 ? 16+Math.floorMod(x,3) : 16;
				Block cloth=x==-7 ? CREAM : z==-11 ? SILK : Blocks.WOOL.red();
				p.box(x,hem,z,x+2,19,z,cloth);
				p.box(x,hem,z,x+2,hem,z,cloth==CREAM ? SILK : GOLD);
				p.put(x+1,hem-1,z,cloth);
			}
		}
	}

	// Chamfered walls support a bell-shaped copper roof. Enter from the millrace or either house floor.
	private static void cupola(KingdomLot p) {
		for (int x=-9; x<=9; x++) for (int z=-9; z<=9; z++) {
			if (!p.near(x,z,x,z)) continue;
			int a=Math.abs(x), b=Math.abs(z), longSide=Math.max(a,b), shortSide=Math.min(a,b);
			int r=longSide+(2*shortSide+2)/5;
			if (r>9) continue;
			if (r<=7) {
				p.put(x,0,z,shortSide==0 ? CLAY : Blocks.SMOOTH_SANDSTONE);
				p.put(x,7,z,Blocks.ACACIA_PLANKS);
				p.put(x,14,z,Blocks.QUARTZ_BRICKS);
			}
			if (r==7) {
				boolean rib=shortSide==2 || a==b;
				p.box(x,1,z,x,21,z,rib ? CLAY : LIME);
				boolean opening=x<0 && b<=3 || z>0 && a<=1;
				for (int y=0; y<=14; y+=7) {
					if ((opening && (y==0 || x<0)) || (y==14 && !rib))
						p.box(x,y+1,z,x,y+5,z,Blocks.AIR);
					else if (!rib) p.box(x,y+2,z,x,y+5,z,Blocks.STAINED_GLASS.yellow());
				}
			}
			if (r==8) {
				for (int y=7; y<=21; y+=7) p.put(x,y,z,y==14 ? PATINA : COPPER);
				if (shortSide==2 || a==b) {
					p.box(x,1,z,x,20,z,Blocks.QUARTZ_PILLAR);
					for (int y=1; y<21; y+=7) {
						p.put(x,y,z,PLINTH);
						p.put(x,y+4,z,SUN);
						p.put(x,y+5,z,Blocks.CHISELED_RED_SANDSTONE);
					}
				}
			}
			if (r==9 && shortSide<=2) p.put(x,21,z,Blocks.SMOOTH_QUARTZ_SLAB);
			if (r<=8) {
				int base=switch (r) {
					case 8 -> 22; case 7 -> 23; case 6 -> 25; case 5 -> 28;
					case 4 -> 30; case 3 -> 31; case 2 -> 32; case 1 -> 34;
					default -> 36;
				};
				int height=r==6 ? 2 : r==1 || r==2 || r==5 || r==7 ? 1 : 0;
				Block metal=shortSide==0 || a==b ? PATINA : COPPER;
				p.box(x,base,z,x,base+height,z,metal);
				if (r==7 || r==3) p.put(x,base,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			}
		}
		p.box(0,35,0,0,39,0,Blocks.END_ROD);
		p.put(0,36,0,Blocks.GOLD_BLOCK);
		p.put(0,40,0,SUN);
		p.box(1,38,0,4,39,0,SILK);
		p.box(4,37,0,6,38,0,CREAM);
		p.box(0,20,0,0,34,0,Blocks.IRON_CHAIN);
		p.put(0,19,0,SUN);
		p.box(-2,1,-2,2,1,1,WOOD);
		p.box(-1,2,-1,1,2,0,Blocks.SMOOTH_SANDSTONE);
		p.workstation(0,1,1,Blocks.LOOM);
		p.box(0,3,0,0,5,0,SILK);
		p.box(-1,5,0,1,5,0,BEAM);
		p.box(-1,3,0,-1,4,0,Blocks.BIRCH_FENCE);
		p.box(1,3,0,1,4,0,Blocks.BIRCH_FENCE);
		p.box(-2,8,-2,2,8,2,Blocks.BAMBOO_MOSAIC);
		p.put(0,9,0,Blocks.LANTERN);
		for (int s=-1; s<=1; s+=2) p.box(4*s,15,-2,4*s,15,2,Blocks.BIRCH_SLAB);
	}

	private static void saltShed(KingdomLot p) {
		p.box(-21,0,3,-12,0,18,Blocks.SPRUCE_PLANKS);
		p.box(-21,1,3,-21,5,18,Blocks.CUT_SANDSTONE);
		for (int z=3; z<=18; z+=5) {
			p.box(-20,1,z,-20,6,z,BEAM);
			p.box(-12,1,z,-12,9,z,BEAM);
			p.line(-12,6,z,-15,9,z,WOOD);
			p.box(-20,5,z,-12,5,z,WOOD);
			p.put(-13,4,z,Blocks.IRON_CHAIN);
			p.put(-13,3,z,SUN);
		}
		for (int x=-22; x<=-10; x++) {
			int h=6+(22+x)/3;
			p.box(x,h,2,x,h,19,Blocks.BAMBOO_PLANKS);
			p.box(x,h+1,2,x,h+1,19,x%3==0 ? Blocks.ACACIA_SLAB : Blocks.BAMBOO_SLAB);
		}
		for (int z=4; z<=16; z++) {
			int reach=1+Math.floorMod(11*z,5);
			for (int i=0; i<=reach; i++) {
				int h=1+(reach-i)/2;
				p.box(-20+i,1,z,-20+i,h,z,i%3==0 ? Blocks.DIORITE : Blocks.CALCITE);
			}
		}
		p.box(-17,1,17,-14,1,18,Blocks.BIRCH_PLANKS);
		p.put(-16,2,17,Blocks.FLOWER_POT);
		p.put(-14,2,18,Blocks.LANTERN);
		p.box(-12,1,12,-10,1,17,Blocks.SMOOTH_SANDSTONE);
		p.box(-11,1,13,-11,1,16,Blocks.QUARTZ_BRICKS);
		p.box(-11,2,13,-11,2,16,Blocks.SMOOTH_QUARTZ_SLAB);
	}

	private static void millrace(KingdomLot p) {
		p.box(19,-2,-22,22,0,21,Blocks.MUD_BRICKS);
		p.box(20,-1,-21,21,0,20,Blocks.WATER);
		for (int z=-18; z<=18; z+=6) {
			p.box(22,1,z,22,2,z,BEAM);
			p.put(22,3,z,Blocks.LANTERN);
		}
		p.box(19,1,-1,22,1,1,Blocks.SPRUCE_PLANKS);
		p.box(19,1,13,22,1,15,Blocks.SPRUCE_PLANKS);
		for (int z=0; z<=14; z+=14) {
			for (int i=-1; i<=1; i++) p.stair(18,1,z+i,Blocks.SPRUCE_STAIRS,Direction.EAST);
		}
		p.box(19,1,4,19,6,4,BEAM);
		p.box(16,6,4,22,6,4,WOOD);
		p.box(20,3,4,20,5,4,Blocks.IRON_CHAIN);
		p.put(20,2,4,Blocks.CAULDRON);
		p.box(16,4,4,16,5,4,Blocks.IRON_CHAIN);
		p.put(16,3,4,PATINA);
	}

	private static void dyeYard(KingdomLot p) {
		vat(p.at(7,6,0),4,Blocks.STAINED_GLASS.red(),Blocks.WOOL.red());
		vat(p.at(14,12,0),3,Blocks.STAINED_GLASS.yellow(),GOLD);
		vat(p.at(6,17,0),3,Blocks.STAINED_GLASS.orange(),SILK);
		vat(p.at(-6,7,0),3,Blocks.STAINED_GLASS.pink(),Blocks.WOOL.pink());
		for (int x=-9; x<=12; x+=21) {
			p.box(x,1,5,x,11,5,BEAM);
			p.put(x,1,5,PLINTH);
			p.put(x,12,5,Blocks.LANTERN);
		}
		// The crossbar clears the lane and carries full lengths of cloth down into each bath.
		p.box(-10,10,5,13,10,5,WOOD);
		for (int x=-7; x<=8; x++) {
			if (Math.abs(x)<5) {
				p.put(x,9,5,x%3==0 ? GOLD : CREAM);
				continue;
			}
			int fold=x%2==0 ? 5 : 6;
			p.box(x,3,fold,x,9,fold,x<0 ? Blocks.WOOL.pink() : Blocks.WOOL.red());
			p.put(x,9,5,CREAM);
			p.put(x,4,fold,x<0 ? CREAM : SILK);
		}
		p.box(-8,1,14,-5,1,16,Blocks.SPRUCE_PLANKS);
		p.workstation(-7,1,16,Blocks.LOOM);
		p.put(-8,2,14,Blocks.POTTED_ORANGE_TULIP);
		p.put(-6,2,15,Blocks.LANTERN);
		p.box(-8,1,17,-7,1,18,Blocks.WATER_CAULDRON);
	}

	private static void vat(KingdomLot p, int r, Block glass, Block dye) {
		for (int x=-r; x<=r; x++) for (int z=-r; z<=r; z++) {
			int a=Math.abs(x), b=Math.abs(z);
			if (a+b>r*2-2) continue;
			if (Math.max(a,b)==r || a+b==r*2-2) {
				p.put(x,1,z,PATINA);
				p.put(x,2,z,WOOD);
				p.put(x,3,z,Blocks.SPRUCE_SLAB);
			} else {
				p.put(x,0,z,a+b<=1 ? SUN : dye);
				p.box(x,1,z,x,2,z,glass);
			}
		}
		p.stair(0,1,r+2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(0,1,r+1,WOOD);
		p.stair(0,2,r+1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.stair(0,3,r,Blocks.SPRUCE_STAIRS,Direction.NORTH);
	}

	// Wet wool stretches over the south end of the salt store. The strips get
	// lighter as the dyer uses up the bath, with knots over the two drying bars.
	private static void tenterFrames(KingdomLot p) {
		for(int z:new int[]{6,12,18}) {
			for(int x:new int[]{-21,-12}) {
				p.box(x,1,z,x,14,z,BEAM);
				p.put(x,11,z,PATINA);
				p.put(x,15,z,Blocks.ACACIA_SLAB);
				p.line(x,10,z,x+(x==-21 ? 3 : -3),13,z,WOOD);
			}
			p.box(-21,13,z,-12,13,z,WOOD);
			p.box(-20,14,z,-13,14,z,Blocks.BAMBOO_SLAB);
		}
		for(int x:new int[]{-18,-14}) {
			p.box(x,13,5,x,13,20,BEAM);
			p.put(x,12,20,Blocks.IRON_CHAIN);
			p.hanging(x,11,20);
			for(int z=7;z<=17;z++) {
				if(z==10 || z==12 || z==15) continue;
				Block hue=z<10 ? Blocks.WOOL.red() : z<15 ? SILK : GOLD;
				p.box(x,10+z%2,z,x,12,z,hue);
				p.box(x,13,z,x+1,13,z,CREAM);
				p.put(x+1,12,z,hue);
			}
		}
		// The paddles and cloth roller face the open end of the last dye bath.
		for(int x:new int[]{12,16}) {
			p.box(x,1,18,x,6,18,WOOD);
			p.put(x,3,18,PATINA);
			p.stair(x,7,18,Blocks.ACACIA_STAIRS,Direction.NORTH);
		}
		p.box(11,5,18,17,5,18,BEAM);
		p.box(13,5,17,15,6,18,GOLD);
		p.box(13,2,19,15,5,19,CREAM);
		p.box(13,4,19,15,4,19,GOLD);
		p.put(11,5,18,COPPER);
		p.box(11,1,18,11,3,18,BEAM);
		p.workstation(11,4,18,Blocks.GRINDSTONE);
		p.box(13,1,19,15,1,20,Blocks.BAMBOO_PLANKS);
		p.put(16,1,20,Blocks.WATER_CAULDRON);
	}

	private static void saffron(KingdomLot p) {
		for(int x=-23;x<=-6;x++) {
			int step=x< -18 ? 2 : x< -12 ? 1 : 0;
			for(int z=20;z<=23;z++) {
				int h=step+(z<22 ? 1 : 0);
				p.box(x,0,z,x,h,z,x%5==0 ? Blocks.CUT_RED_SANDSTONE : Blocks.CUT_SANDSTONE);
				if(z==20 && x%5!=0) {
					p.put(x,h,z,Blocks.DIRT);
					p.put(x,h+1,z,x%3==0 ? Blocks.AZALEA_LEAVES : Blocks.ORANGE_TULIP);
				} else if(z==21 && x%5==0) {
					p.put(x,h+1,z,BEAM);
					p.put(x,h+2,z,Blocks.LANTERN);
				} else if(z==21) p.put(x,h+1,z,Blocks.SANDSTONE_SLAB);
			}
		}
	}
}
