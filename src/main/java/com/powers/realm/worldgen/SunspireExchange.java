package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Grain exchange above the old weighbridge. The public stair links the street, olive terrace,
 * factors' gallery and clock walk, with a separate flight for the granary porters. */
final class SunspireExchange {
	private static final Block BASE = Blocks.TUFF_BRICKS;
	private static final Block STONE = Blocks.CUT_SANDSTONE;
	private static final Block STUCCO = Blocks.SMOOTH_SANDSTONE;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block TERRA = Blocks.BRICKS;
	private static final Block TIMBER = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block OAK = Blocks.DARK_OAK_WOOD;
	private static final Block BRONZE = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block AMBER = Blocks.OCHRE_FROGLIGHT;
	private static final Block MOTIF = Blocks.CHISELED_SANDSTONE;
	private static final Block HARVEST = Blocks.WOOL.yellow();

	private SunspireExchange() {}

	static void paint(KingdomLot p) {
		piazza(p);
		if (p.near(-10,-22,16,6)) {
			exchange(p);
			loggia(p);
			office(p);
			tiledRoof(p);
		}
		if (p.near(13,-21,22,12)) granary(p);
		if (p.near(-22,-6,-8,19)) oliveTerrace(p);
		if (p.near(-22,-18,-8,-4)) campanile(p.at(-15,-11,0));
		if (p.near(3,10,22,22)) produce(p);
		if (p.near(-20,14,-4,22)) flourCart(p);
		if (p.near(2,5,14,12)) weighingBeam(p);
	}

	private static void piazza(KingdomLot p) {
		for (int z=-22; z<=22; z++) for (int x=-22; x<=22; x++) {
			if (!p.near(x,z,x,z)) continue;
			int k=RealmLandscape.hash(x,z);
			if (z>11 && (x>19 || x< -18) && k%4<2) continue;
			Block b=switch (k%8) {
				case 0 -> Blocks.GRANITE;
				case 1 -> Blocks.BRICKS;
				case 2 -> Blocks.PACKED_MUD;
				default -> Blocks.MUD_BRICKS;
			};
			if (Math.abs(x)<=2) b=k%6==1 ? STONE : STUCCO;
			if (x%6==3 || x%6==-3 || z==4 || z==9) b=Blocks.POLISHED_ANDESITE;
			if (z>=6 && z<=14 && Math.abs(x)<6) {
				int radius=Math.abs(x)+Math.abs(z-10);
				if (radius==4) b=STONE;
				if (radius==3) b=Blocks.GLAZED_TERRACOTTA.yellow();
				if (radius==2) b=STUCCO;
				if (radius==1) b=BRONZE;
				if (radius==0) b=AMBER;
			}
			p.put(x,0,z,b);
		}
	}

	private static void exchange(KingdomLot p) {
		p.box(-9,0,-20,14,0,-5,STONE);
		p.box(-9,9,-20,14,9,4,Blocks.BIRCH_PLANKS);
		// Ashlar at the carts, ochre stucco above the ledgers, light stone at the eaves.
		for (int turn=0; turn<4; turn++) {
			if (turn==0) continue;
			boolean west=turn==1;
			int len=turn==2 ? 23 : 15;
			KingdomLot face=switch (turn) {
				case 1 -> p.at(-9,-20,1);
				case 2 -> p.at(14,-20,2);
				default -> p.at(14,-5,3);
			};
			face.box(0,1,0,len,2,0,BASE);
			face.box(0,3,0,len,8,0,STONE);
			face.box(0,9,0,len,9,0,TIMBER);
			face.box(0,10,0,len,17,0,STUCCO);
			face.box(0,18,0,len,18,0,IVORY);
			for (int i=2; i<=len-2; i+=5) {
				face.box(i-1,4,0,i+1,7,0,Blocks.STAINED_GLASS.yellow());
				face.box(i,4,0,i,6,0,Blocks.IRON_BARS);
				face.box(i-1,3,1,i+1,3,1,Blocks.SANDSTONE_SLAB);
				if (!west) window(face.at(i,0,0));
			}
		}
		p.box(-9,1,-12,-9,5,-10,Blocks.AIR);
		p.box(-9,10,-13,-9,14,-10,Blocks.AIR);
		p.box(14,1,-12,14,5,-10,Blocks.AIR);
		for (int x=-9; x<=15; x+=6) {
			p.box(x,1,-5,x,8,-5,TIMBER);
			p.box(x,1,-5,x,2,-5,BASE);
			p.box(x,8,-20,x,8,4,OAK);
			for (int z=-16; z<=2; z+=9) {
				p.put(x,7,z,Blocks.IRON_CHAIN);
				p.put(x,6,z,AMBER);
			}
		}
		p.box(-9,8,-5,15,8,-5,OAK);
		// Count sacks on the west, test weights on the east. Leave the cart lane open.
		p.box(-8,1,-17,-4,1,-13,Blocks.SPRUCE_PLANKS);
		p.box(-8,2,-17,-5,3,-15,Blocks.HAY_BLOCK);
		p.box(-7,4,-16,-6,4,-15,Blocks.HAY_BLOCK);
		p.box(-8,2,-14,-7,2,-13,Blocks.WOOL.white());
		p.box(4,1,-15,8,1,-9,TIMBER);
		p.box(5,2,-13,7,2,-11,Blocks.SMOOTH_STONE);
		p.put(6,2,-9,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(8,2,-14,Blocks.LANTERN);
		p.box(6,3,-12,6,6,-12,OAK);
		p.box(3,6,-12,9,6,-12,BRONZE);
		for (int x=3; x<=9; x+=6) {
			p.box(x,3,-12,x,5,-12,Blocks.IRON_CHAIN);
			p.put(x,2,-12,Blocks.CAULDRON);
		}
		p.box(10,9,-14,11,9,-6,Blocks.AIR);
		for (int i=0; i<9; i++) for (int x=10; x<=11; x++) {
			if (i>0) p.put(x,i,-6-i,TIMBER);
			p.stair(x,i+1,-6-i,Blocks.BIRCH_STAIRS,Direction.NORTH);
		}
	}

	private static void loggia(KingdomLot p) {
		for (int x=-9; x<=15; x+=6) {
			p.box(x,1,3,x,7,4,Blocks.QUARTZ_PILLAR);
			p.box(x,1,3,x,1,5,BASE);
			p.box(x,2,3,x,2,4,MOTIF);
			p.box(x,6,3,x,6,4,Blocks.CHISELED_QUARTZ_BLOCK);
			p.box(x-1,7,3,x+1,7,4,IVORY);
			p.box(x,8,3,x,9,4,STONE);
			p.put(x,8,5,Blocks.GLAZED_TERRACOTTA.yellow());
			p.put(x,6,5,BRONZE);
			p.put(x,5,5,Blocks.IRON_CHAIN);
			p.put(x,4,5,AMBER);
			p.box(x,10,4,x,11,4,IVORY);
			p.put(x,12,4,Blocks.SANDSTONE_SLAB);
		}
		for (int x=-6; x<=12; x+=6) {
			// Projecting voussoirs and a dropped keystone leave the spandrels in shade.
			for (int i=-2; i<=2; i++) {
				int h=8-Math.abs(i);
				p.box(x+i,h,3,x+i,9,4,STONE);
				p.put(x+i,h,4,IVORY);
				p.put(x+i,h,5,i==0 ? BRONZE : Blocks.SMOOTH_QUARTZ_SLAB);
				if (i!=0) p.stair(x+i,h+1,5,Blocks.QUARTZ_STAIRS,i<0 ? Direction.EAST : Direction.WEST);
			}
			p.put(x,7,5,MOTIF);
			p.box(x-2,10,4,x+2,10,4,Blocks.SANDSTONE_SLAB);
			p.box(x-2,10,3,x+2,10,3,Blocks.SANDSTONE_SLAB);
		}
		p.box(-9,9,5,15,9,5,TERRA);
		p.box(-9,9,6,15,9,6,Blocks.BRICK_SLAB);
		p.box(-7,1,0,-4,1,1,Blocks.SPRUCE_PLANKS);
		p.workstation(-6,1,1,Blocks.BELL);
		p.put(-4,2,1,Blocks.FLOWER_POT);
		p.box(5,1,0,8,1,1,Blocks.SPRUCE_PLANKS);
		p.put(5,2,0,Blocks.LANTERN);
		p.put(7,2,1,Blocks.CAKE);
	}

	private static void office(KingdomLot p) {
		p.box(-9,10,-5,14,17,-5,STUCCO);
		p.box(-9,18,-5,14,18,-5,IVORY);
		for (int x=-6; x<=12; x+=6) {
			if (x==0 || x==12) {
				p.box(x-1,10,-5,x+1,14,-5,Blocks.AIR);
				p.box(x-2,15,-4,x+2,15,-4,TIMBER);
				p.put(x,16,-4,MOTIF);
			} else window(p.at(x,-5,0));
		}
		for (int x=-8; x<=7; x+=5) {
			p.box(x,10,-19,x+2,13,-19,Blocks.BOOKSHELF);
			p.box(x,10,-17,x+2,10,-16,Blocks.OAK_PLANKS);
			p.put(x,11,-17,Blocks.LANTERN);
			p.stair(x+1,10,-15,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.box(x,17,-19,x,17,-5,TIMBER);
			p.put(x,16,-11,Blocks.IRON_CHAIN);
			p.put(x,15,-11,AMBER);
		}
		// The balcony keeps the brokers within sight of both weighing tables.
		for (int x=-8; x<=7; x+=5) {
			p.box(x,10,2,x,15,2,TIMBER);
			p.box(x,15,-4,x,15,3,TIMBER);
			p.line(x,12,2,x,15,-1,OAK);
		}
		for (int z=-3; z<=3; z+=2) {
			p.box(-9,16,z,8,16,z,OAK);
			for (int x=-9; x<=8; x++) {
				int f=RealmLandscape.hash(x,z);
				if (f%6==1) continue;
				p.put(x,17,z,f%5==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
				if (f%4==0) p.box(x,15,z+1,x,16,z+1,Blocks.AZALEA_LEAVES);
			}
		}
		for (int x=-5; x<=5; x+=10) {
			p.box(x-1,10,-1,x+1,10,-1,Blocks.OAK_PLANKS);
			p.put(x,11,-1,Blocks.POTTED_DANDELION);
			p.stair(x,10,0,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.stair(x,10,-2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
	}

	private static void window(KingdomLot p) {
		p.box(-1,11,0,1,15,0,Blocks.STAINED_GLASS.yellow());
		p.box(0,11,0,0,14,0,TIMBER);
		p.put(0,16,0,Blocks.GLASS);
		p.box(-1,10,1,1,10,1,BRONZE);
		for (int s=-1; s<=1; s+=2) {
			p.box(s*2,11,1,s*2,14,1,TERRA);
			p.stair(s*2,15,1,Blocks.BRICK_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.stair(s,16,1,Blocks.BRICK_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			p.put(s,11,1,s<0 ? Blocks.POTTED_RED_TULIP : Blocks.POTTED_FERN);
		}
		p.put(0,16,1,MOTIF);
	}

	private static void tiledRoof(KingdomLot p) {
		for (int i=0; i<=8; i++) {
			int h=18+i/2;
			int x0=-10+i,x1=16-i,z0=-21+i,z1=-4-i;
			Block cap=i%2==0 ? Blocks.BRICK_SLAB : TERRA;
			p.box(x0,h,z0,x1,h,z0,cap);
			p.box(x0,h,z1,x1,h,z1,cap);
			p.box(x0,h,z0,x0,h,z1,cap);
			p.box(x1,h,z0,x1,h,z1,cap);
			for (int x=x0; x<=x1; x+=x1-x0) {
				p.put(x,h,z0,BRONZE);
				p.put(x,h,z1,BRONZE);
			}
		}
		p.box(-3,22,-15,8,23,-10,Blocks.STAINED_GLASS.yellow());
		for (int x=-3; x<=8; x+=2) {
			p.put(x,23,-15,OAK);
			p.put(x,23,-10,OAK);
			p.put(x,22,-12,AMBER);
		}
		p.box(-4,24,-16,9,24,-9,TERRA);
		p.box(-3,25,-15,8,25,-10,TERRA);
		p.box(-2,26,-14,7,26,-11,Blocks.BRICK_SLAB);
		p.box(-1,26,-13,6,26,-12,BRONZE);
	}

	private static void campanile(KingdomLot p) {
		for (int t=0; t<4; t++) {
			KingdomLot face=p.at(0,0,t).at(0,5,0);
			face.box(-5,1,0,5,5,0,BASE);
			face.box(-5,6,0,5,14,0,STONE);
			face.box(-5,15,0,5,28,0,TERRA);
			for (int y=5; y<=29; y+=8) {
				face.box(-5,y,1,5,y,1,IVORY);
				face.box(-5,y-1,1,5,y-1,1,Blocks.SANDSTONE_SLAB);
			}
			for (int s=-1; s<=1; s+=2) {
				face.box(s*5,1,0,s*5,34,0,STUCCO);
				for (int y=2; y<=28; y+=3) face.put(s*5,y,1,MOTIF);
				face.box(3*s,30,0,3*s,34,0,Blocks.QUARTZ_PILLAR);
				face.box(4*s,30,0,4*s,34,0,STONE);
				face.box(2*s,34,0,2*s,35,0,IVORY);
				face.box(2*s,15,0,2*s,18,0,Blocks.STAINED_GLASS.yellow());
				face.box(2*s,7,0,2*s,11,0,Blocks.STAINED_GLASS.yellow());
			}
			clock(face);
		}
		p.box(-4,5,-4,4,5,4,STONE);
		p.box(-4,9,-4,4,9,4,Blocks.OAK_PLANKS);
		p.box(-5,29,-5,5,29,5,Blocks.OAK_PLANKS);
		p.box(-1,6,5,2,8,6,Blocks.AIR);
		p.box(5,1,-1,6,4,1,Blocks.AIR);
		p.box(5,10,-2,6,12,1,Blocks.AIR);
		p.box(1,9,-1,2,9,2,Blocks.AIR);
		for (int i=0; i<4; i++) for (int x=1; x<=2; x++)
			p.stair(x,6+i,2-i,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
		p.box(-2,29,3,2,29,3,Blocks.AIR);
		p.box(0,10,0,0,28,0,OAK);
		for (int t=0; t<4; t++) {
			KingdomLot flight=p.at(0,0,t);
			int y=9+5*t;
			for (int i=0; i<5; i++) {
				flight.put(-3,y+i,2-i,TIMBER);
				flight.stair(-3,y+1+i,2-i,Blocks.OAK_STAIRS,Direction.NORTH);
			}
			flight.box(-4,y+5,-4,-3,y+5,-3,OAK);
			flight.line(-3,y+4,-3,0,y+2,0,OAK);
			flight.put(-2,y+5,-2,AMBER);
		}
		p.box(-6,35,-6,6,35,6,IVORY);
		p.box(-4,34,0,4,34,0,OAK);
		p.box(0,33,0,0,33,0,Blocks.IRON_CHAIN);
		p.box(-1,31,-1,1,32,1,BRONZE);
		p.box(-2,30,-2,2,30,2,Blocks.SMOOTH_RED_SANDSTONE_SLAB);
		p.workstation(-3,30,0,Blocks.BELL);
		p.workstation(0,30,-3,Blocks.BELL);
		for (int r=7; r>=0; r--) {
			int y=43-r;
			p.box(-r,y,-r,r,y,r,TERRA);
			for (int s=-1; s<=1; s+=2) for (int x=-r; x<=r; x++) {
				p.stair(x,y+1,s*r,Blocks.BRICK_STAIRS,s>0 ? Direction.NORTH : Direction.SOUTH);
				p.stair(s*r,y+1,x,Blocks.BRICK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			}
		}
		p.box(0,44,0,0,49,0,Blocks.DARK_OAK_FENCE);
		p.put(0,50,0,AMBER);
		p.box(1,47,0,4,49,0,HARVEST);
		p.box(4,46,0,7,48,0,Blocks.WOOL.white());
	}

	private static void clock(KingdomLot p) {
		// Four identical clock faces show the opening bell at ten past ten.
		for (int x=-4; x<=4; x++) for (int dy=-4; dy<=4; dy++) {
			int r=x*x+dy*dy;
			if (r>20) continue;
			Block face=r>=16 ? BRONZE : IVORY;
			if (r>=16 && (x==0 || dy==0)) face=AMBER;
			if (r==9 || r==8) face=Blocks.POLISHED_BLACKSTONE;
			p.put(x,24+dy,1,face);
		}
		p.line(0,24,2,3,26,2,OAK);
		p.line(0,24,2,-2,25,2,OAK);
		p.put(0,24,2,Blocks.GOLD_BLOCK);
	}

	private static void oliveTerrace(KingdomLot p) {
		p.box(-21,5,-6,-9,5,12,STONE);
		p.box(-21,1,-5,-21,4,12,BASE);
		for (int x=-20; x<=-10; x+=5) for (int z=-4; z<=12; z+=8) {
			p.box(x,1,z,x,4,z,Blocks.QUARTZ_PILLAR);
			p.box(x-1,4,z,x+1,4,z,STONE);
		}
		for (int i=0; i<5; i++) for (int x=-14; x<=-11; x++) {
			if (i>0) p.box(x,1,17-i,x,i,17-i,BASE);
			p.stair(x,i+1,17-i,Blocks.SANDSTONE_STAIRS,Direction.NORTH);
		}
		p.box(-21,6,-3,-21,6,12,Blocks.SANDSTONE_SLAB);
		p.box(-20,6,12,-15,6,12,Blocks.SANDSTONE_SLAB);
		p.box(-9,6,-3,-9,6,12,Blocks.SANDSTONE_SLAB);
		p.box(-19,6,1,-15,6,5,Blocks.CUT_SANDSTONE);
		p.box(-18,6,2,-16,6,4,Blocks.ROOTED_DIRT);
		p.box(-17,7,3,-17,10,3,Blocks.OAK_LOG);
		p.line(-17,9,3,-15,13,3,Blocks.OAK_WOOD);
		p.line(-17,8,3,-19,12,5,Blocks.OAK_WOOD);
		for (int x=-4; x<=4; x++) for (int z=-4; z<=4; z++) {
			int mix=RealmLandscape.hash(x,z);
			if (x*x+z*z>16+mix%4) continue;
			int h=12+(x>0 ? 1 : 0)+mix%2;
			p.box(-17+x,h-1,3+z,-17+x,h+1,3+z,Blocks.AZALEA_LEAVES);
		}
		p.box(-19,6,9,-16,6,9,Blocks.OAK_PLANKS);
		p.put(-17,7,9,Blocks.POTTED_DANDELION);
		p.put(-19,7,9,Blocks.LANTERN);
		for (int x=-18; x<=-16; x++) p.stair(x,6,10,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
	}

	private static void granary(KingdomLot p) {
		p.box(21,1,-20,21,7,9,STONE);
		for (int z=-20; z<=10; z+=6) {
			p.box(15,1,z,15,12,z,OAK);
			p.box(21,1,z,21,8,z,OAK);
			p.line(15,7,z,18,10,z,TIMBER);
		}
		for (int x=14; x<=22; x++) {
			int y=12-(x-14)/2;
			p.box(x,y,-21,x,y,11,TERRA);
			p.box(x,y+1,-21,x,y+1,11,x%2==0 ? Blocks.BRICK_SLAB : TERRA);
		}
		for (int z=-19; z<=3; z++) {
			if (z>=-13 && z<=-10) continue;
			int h=2+Math.floorMod(z,4);
			p.box(18,1,z,20,h,z,Blocks.HAY_BLOCK);
			p.put(18,h+1,z,Blocks.WOOL.white());
		}
		p.box(16,7,8,16,7,12,TIMBER);
		p.box(16,4,12,16,6,12,Blocks.IRON_CHAIN);
		p.box(15,2,12,17,2,12,Blocks.SPRUCE_PLANKS);
		p.put(16,3,12,Blocks.HAY_BLOCK);
	}

	private static void produce(KingdomLot p) {
		for (int x=5; x<=13; x+=8) {
			p.box(x,1,14,x,6,14,OAK);
			p.box(x,1,20,x,5,20,OAK);
			p.put(x,4,13,AMBER);
		}
		for (int x=4; x<=14; x++) {
			Block stripe=x%4<2 ? HARVEST : Blocks.WOOL.white();
			p.box(x,7,13,x,7,15,stripe);
			p.box(x,6,16,x,6,18,stripe);
			p.box(x,5,19,x,5,21,stripe);
		}
		p.box(5,1,18,13,1,19,Blocks.SPRUCE_PLANKS);
		for (int x=6; x<=12; x++) {
			p.put(x,2,18,x%2==0 ? Blocks.PUMPKIN : Blocks.MELON);
			p.put(x,2,19,x%3==0 ? Blocks.FLOWER_POT : Blocks.CAKE);
		}
		p.box(17,1,16,20,1,20,Blocks.WOOL.white());
		p.box(18,2,17,19,2,19,Blocks.HAY_BLOCK);
	}

	private static void flourCart(KingdomLot p) {
		p.box(-12,2,19,-7,2,21,TIMBER);
		p.box(-11,3,19,-8,3,21,Blocks.WOOL.white());
		p.box(-10,4,20,-9,4,20,Blocks.HAY_BLOCK);
		for (int z=18; z<=22; z+=4) {
			p.box(-10,1,z,-10,3,z,OAK);
			p.box(-11,2,z,-9,2,z,OAK);
			p.put(-10,2,z,BRONZE);
		}
		p.box(-7,2,19,-4,2,19,OAK);
		p.box(-7,2,21,-4,2,21,OAK);
		p.put(-5,1,19,Blocks.SPRUCE_FENCE);
		p.put(-5,1,21,Blocks.SPRUCE_FENCE);
	}

	// The brass beam tips towards the full grain pan on the left. The right pan
	// carries the stamped bronze weights kept with the tally desk.
	private static void weighingBeam(KingdomLot p) {
		for (int x=4;x<=12;x++) {
			p.put(x,0,9,x==8 ? MOTIF : STONE);
			p.put(x,0,10,x==8 ? BRONZE : IVORY);
		}
		p.box(7,1,8,9,1,10,STONE);
		p.box(8,2,8,8,8,10,OAK);
		p.put(8,5,10,MOTIF);
		p.box(8,9,8,8,9,10,BRONZE);
		p.line(3,8,9,13,10,9,TIMBER);
		for(int s:CrownLandmarks.SIDES) {
			int x=8+4*s, y=4+s;
			for(int z:new int[]{8,10}) {
				p.put(x,y+5,z,BRONZE);
				p.box(x,y+1,z,x,y+4,z,Blocks.IRON_CHAIN);
			}
			p.box(x-1,y,8,x+1,y,10,Blocks.SMOOTH_SANDSTONE_SLAB);
			p.put(x,y,9,BRONZE);
			p.put(x,y+1,9,s<0 ? Blocks.HAY_BLOCK : Blocks.CHISELED_COPPER.waxed().exposed());
			if (s<0) p.put(x+1,y,9,Blocks.WOOL.white());
		}
		p.box(7,1,11,9,1,11,Blocks.OAK_PLANKS);
		p.workstation(8,2,11,Blocks.LECTERN);
		p.put(7,2,11,Blocks.LANTERN);
		p.put(9,2,11,Blocks.FLOWER_POT);
	}
}
