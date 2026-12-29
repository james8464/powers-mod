package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The spring at the foot of the market. Paint before Larkspur's orchard and houses. */
final class LarkspurCommon {
	private LarkspurCommon() {}

	private static final int[] SIDES={-1,1};

	static void paint(KingdomCanvas town) {
		if (!town.near(-245,-319,-217,-291)) return;
		// The mouth of the well is at world 939, 78, -3364. Positive x is back towards the road.
		var c=new KingdomCanvas(town.index,town.minX+221,town.minZ+300,
				(x,y,z,state)->town.state(x-221,y+13,z-300,state));
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-22,-19,-3,-4)) pond(p);
		if (c.near(-16,-12,4,8)) {
			court(p);
			well(p);
			jetty(p);
			shelter(p);
			cart(p);
		}
		if (c.near(-24,-6,-16,3)) oak(p);
	}

	// The dark setts at the road give way to broken pale flags around the draw chain.
	// Rows run north to south. Spaces keep the existing turf, flowers and contour.
	private static final String[] FLAGS={
			"   f  g  ",
			"  mcpdmf ",
			"  pddccm ",
			"  cdpdapc",
			"  cpuuupc",
			"  dpuuudd",
			"  ppuuuca",
			" gmdcpdpg",
			" fdpdacc ",
			"   ccgm  "
	};

	private static void court(KingdomLot p) {
		for (int i=0;i<FLAGS.length;i++) for (int j=0;j<FLAGS[i].length();j++) {
			char tile=FLAGS[i].charAt(j);
			if (tile==' ') continue;
			int x=j-4,z=i-5;
			Block top=switch (tile) {
				case 'f','g' -> Blocks.GRASS_BLOCK;
				case 'm' -> Blocks.MOSSY_COBBLESTONE;
				case 'c' -> Blocks.COBBLESTONE;
				case 'd' -> Blocks.DIORITE;
				case 'a' -> Blocks.ANDESITE;
				default -> Blocks.SMOOTH_STONE;
			};
			sett(p,x,0,z,top);
			if (tile=='f') p.put(x,1,z,i==0?Blocks.CORNFLOWER:Blocks.OXEYE_DAISY);
		}
		for (int z=-3;z<=2;z++) {
			sett(p,-3,-1,z,Blocks.STONE_BRICKS);
			p.stair(-3,0,z,z==-3?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,EAST);
			for (int x=-4;x>=-5;x--) sett(p,x,-1,z,(x+z)%3==0 ? Blocks.GRAVEL : Blocks.ANDESITE);
			sett(p,-6,-2,z,Blocks.COBBLESTONE);
			p.stair(-6,-1,z,z==1?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_BRICK_STAIRS,EAST);
			for (int x=-7;x>=-8;x--) sett(p,x,-2,z,z==-1?Blocks.SMOOTH_STONE:Blocks.COBBLESTONE);
			if (z==-3) continue;
			sett(p,-9,-2,z,Blocks.STONE_BRICKS);
			p.stair(-9,-1,z,Blocks.SPRUCE_STAIRS,WEST);
		}
		for (int x=-8;x<=-6;x++) for (int z=-5;z<=-4;z++)
			sett(p,x,-2,z,x==-8?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
		for (int x:new int[]{-5,-9}) {
			sett(p,x,-1,-4,Blocks.GRASS_BLOCK);
			p.put(x,0,-4,x==-5?Blocks.FERN:Blocks.CORNFLOWER);
		}
	}

	private static void sett(KingdomLot p,int x,int y,int z,Block top) {
		p.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		p.put(x,y,z,top);
		p.box(x,y+1,z,x,y+4,z,Blocks.AIR);
	}

	private static void well(KingdomLot p) {
		p.box(-1,-3,-1,1,1,1,Blocks.STONE_BRICKS);
		p.put(0,-3,0,Blocks.MOSSY_COBBLESTONE);
		p.box(0,-2,0,0,1,0,Blocks.WATER);
		for (int s:SIDES) {
			p.put(0,1,s,s<0?Blocks.MOSSY_STONE_BRICKS:Blocks.POLISHED_ANDESITE);
			p.put(s,1,0,Blocks.CHISELED_STONE_BRICKS);
			p.box(s,2,0,s,5,0,Blocks.OAK_LOG);
			p.corbel(s,4,-1,Blocks.OAK_STAIRS,SOUTH);
			p.corbel(s,4,1,Blocks.OAK_STAIRS,NORTH);
			p.box(s,5,-1,s,5,1,Blocks.STRIPPED_OAK_WOOD);
			p.put(s,4,s,Blocks.STRIPPED_OAK_WOOD);
			p.hanging(s,3,s);
		}
		p.box(-1,5,0,1,5,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(0,3,0,0,4,0,Blocks.IRON_CHAIN);
		p.at(-1,0,1).workstation(0,3,1,Blocks.TRIPWIRE_HOOK);
		p.put(1,2,-1,Blocks.FLOWER_POT);
		for (int i=0;i<=1;i++) {
			int r=2-i,h=6+i;
			for (int a=-r;a<=r;a++) {
				p.stair(a,h,-r,Blocks.STONE_BRICK_STAIRS,SOUTH);
				p.stair(a,h,r,a==-1?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,NORTH);
				if (Math.abs(a)<r) {
					p.stair(-r,h,a,Blocks.STONE_BRICK_STAIRS,EAST);
					p.stair(r,h,a,Blocks.STONE_BRICK_STAIRS,WEST);
				}
			}
			p.box(1-r,h,1-r,r-1,h,r-1,Blocks.STONE_BRICKS);
		}
		p.put(0,8,0,Blocks.SMOOTH_STONE_SLAB);
	}

	// Surveyed shore in the low fold. The split rows leave a tongue of dry land for the old oak.
	private static final int[][] SHORE={
			{-6,-18,-15},{-7,-18,-15,-8,-6},{-8,-19,-14,-9,-5},{-9,-20,-14,-9,-5},
			{-10,-20,-13,-10,-5},{-11,-19,-5},{-12,-20,-5},{-13,-21,-4},
			{-14,-21,-5},{-15,-20,-6},{-16,-18,-5},{-17,-16,-7},{-18,-12,-8}
	};

	private static void pond(KingdomLot p) {
		for (int[] row:SHORE) for (int n=1;n<row.length;n+=2) {
			int z=row[0];
			for (int x=row[n];x<=row[n+1];x++) {
				int seed=hash(x,z);
				boolean deep=x>row[n] && x<row[n+1] && z<=-11 && z>=-16;
				int bed=deep?-5:-4;
				p.put(x,bed,z,deep?Blocks.CLAY:seed%3==0?Blocks.GRAVEL:Blocks.SAND);
				p.box(x,bed+1,z,x,-3,z,Blocks.WATER);
				p.box(x,-2,z,x,2,z,Blocks.AIR);
				if (deep && seed%5==0) p.put(x,-4,z,Blocks.SEAGRASS);
			}
		}
		for (int[] pad:new int[][]{{-19,-13},{-18,-14},{-17,-13},{-14,-9},{-10,-16},{-9,-17},{-6,-14}})
			p.put(pad[0],-2,pad[1],Blocks.LILY_PAD);
		for (int[] shore:new int[][]{{-20,-10},{-19,-16},{-16,-17},{-13,-18},{-6,-17},{-5,-15},{-13,-8}}) {
			int x=shore[0],z=shore[1];
			// Leave reed beds rooted at the waterline, even where the bank rises behind them.
			sett(p,x,-3,z,Blocks.SAND);
			p.box(x,-2,z,x,-1+hash(x,z)%2,z,Blocks.SUGAR_CANE);
		}
	}

	private static void jetty(KingdomLot p) {
		for (int x=-8;x<=-6;x++) for (int z=-11;z<=-6;z++) {
			p.box(x,-1,z,x,1,z,Blocks.AIR);
			p.put(x,-2,z,z==-10 || z==-6 ? Blocks.STRIPPED_SPRUCE_WOOD:Blocks.SPRUCE_PLANKS);
		}
		for (int x:new int[]{-9,-5}) for (int z:new int[]{-11,-7}) {
			p.box(x,-5,z,x,-1,z,Blocks.OAK_LOG);
		p.box(x,1,z,x,2,z,Blocks.AIR);
			if (x==-9 && z==-11) p.put(x,0,z,Blocks.LANTERN);
			else p.put(x,0,z,Blocks.SPRUCE_SLAB);
		}
		sett(p,-5,-2,-6,Blocks.COBBLESTONE);
		p.put(-5,-1,-6,Blocks.BARREL);
		p.put(-5,0,-6,Blocks.FLOWER_POT);
	}

	// Open-fronted field kitchen against the raised bank. Its roof falls away from the path.
	private static void shelter(KingdomLot p) {
		for (int x=-14;x<=-10;x++) for (int z=-2;z<=2;z++)
			sett(p,x,-1,z,x==-14 || Math.abs(z)==2 ? Blocks.COBBLESTONE : Blocks.OAK_PLANKS);
		p.box(-14,0,-2,-14,1,2,Blocks.MOSSY_COBBLESTONE);
		p.box(-14,2,-2,-14,2,2,Blocks.OAK_PLANKS);
		for (int s:SIDES) {
			p.box(-10,0,2*s,-10,4,2*s,Blocks.OAK_LOG);
			p.box(-14,0,2*s,-14,2,2*s,Blocks.OAK_LOG);
			p.box(-13,3,2*s,-12,3,2*s,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(-11,4,2*s,-10,4,2*s,Blocks.STRIPPED_SPRUCE_WOOD);
			p.corbel(-11,3,2*s,Blocks.SPRUCE_STAIRS,EAST);
			p.put(-10,0,2*s,Blocks.MOSSY_STONE_BRICKS);
		}
		for (int z=-3;z<=3;z++) {
			p.stair(-15,3,z,Blocks.SPRUCE_STAIRS,EAST);
			p.put(-14,3,z,Blocks.SPRUCE_PLANKS);
			p.stair(-13,4,z,Blocks.SPRUCE_STAIRS,EAST);
			p.put(-12,4,z,Blocks.SPRUCE_PLANKS);
			p.stair(-11,5,z,Blocks.DARK_OAK_STAIRS,EAST);
			p.put(-10,5,z,Blocks.DARK_OAK_PLANKS);
			p.stair(-9,5,z,Blocks.DARK_OAK_STAIRS,WEST);
		}
		p.box(-10,4,-1,-10,4,1,Blocks.STRIPPED_OAK_WOOD);
		p.hanging(-10,3,1);
		p.at(-13,-1,3).workstation(0,0,0,Blocks.SMOKER);
		p.box(-14,0,-1,-14,5,-1,Blocks.BRICKS);
		p.put(-14,6,-1,Blocks.BRICK_SLAB);
		p.put(-13,0,0,Blocks.SPRUCE_PLANKS);
		p.put(-13,1,0,Blocks.CAKE);
		p.put(-13,0,1,Blocks.CRAFTING_TABLE);
		p.put(-13,1,1,Blocks.POTTED_FERN);
		p.stair(-12,0,2,Blocks.SPRUCE_STAIRS,SOUTH);
		p.stair(-11,0,2,Blocks.SPRUCE_STAIRS,SOUTH);
		p.put(-12,0,-2,Blocks.BARREL);
		p.put(-11,0,-2,Blocks.WATER_CAULDRON);
		p.put(-12,1,-2,Blocks.FLOWER_POT);
	}

	private static void cart(KingdomLot p) {
		for (int x=-2;x<=3;x++) for (int z=5;z<=7;z++)
			sett(p,x,0,z,z==6 || x==-1 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK);
		p.box(-2,1,6,1,1,6,Blocks.STRIPPED_OAK_WOOD);
		p.box(-2,2,5,1,2,7,Blocks.SPRUCE_SLAB);
		for (int z:new int[]{5,7}) {
			p.at(-1,z,z==5?2:0).workstation(0,1,0,Blocks.GRINDSTONE);
			p.put(1,1,z,Blocks.SPRUCE_PLANKS);
			p.across(2,1,z,Blocks.OAK_FENCE);
			p.c.state(3,1,z,Blocks.OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.WEST,true));
			p.box(-2,2,z,-2,4,z,Blocks.OAK_FENCE);
			p.box(1,2,z,1,4,z,Blocks.OAK_FENCE);
		}
		for (int x=-2;x<=1;x++) {
			Block cloth=x%2==0 ? Blocks.WOOL.yellow():Blocks.WOOL.white();
			p.box(x,5,5,x,5,7,cloth);
			p.put(x,5,4,x%2==0?Blocks.WOOL_SLAB.yellow():Blocks.WOOL_SLAB.white());
		}
		p.put(-2,2,6,Blocks.BARREL);
		p.put(-1,2,5,Blocks.MELON);
		p.put(-1,2,6,Blocks.MELON);
		p.put(0,2,5,Blocks.PUMPKIN);
		p.put(0,2,6,Blocks.PUMPKIN);
		p.put(0,3,6,Blocks.PUMPKIN);
		p.put(1,2,6,Blocks.BARREL);
		p.hanging(-2,4,6);
		p.put(-2,1,5,Blocks.BARREL);
		p.put(-2,1,7,Blocks.HAY_BLOCK);
		p.put(3,1,6,Blocks.HAY_BLOCK);
	}

	private static void oak(KingdomLot p) {
		// A broad arm shades the landing, a broken lower fork leans over the water.
		crown(p,-20,6,-2,3);
		crown(p,-18,5,-3,2);
		crown(p,-22,4,-4,2);
		crown(p,-20,4,0,3);
		p.line(-20,1,-2,-22,4,-4,Blocks.OAK_WOOD);
		p.line(-20,1,-2,-18,5,-3,Blocks.OAK_WOOD);
		p.line(-20,2,-2,-20,4,0,Blocks.OAK_WOOD);
		p.box(-20,-3,-2,-20,6,-2,Blocks.OAK_LOG);
		p.box(-21,-3,-2,-21,-1,-2,Blocks.OAK_WOOD);
		p.box(-20,-3,-3,-20,-2,-3,Blocks.OAK_WOOD);
	}

	private static void crown(KingdomLot p,int x,int y,int z,int radius) {
		for (int i=-radius;i<=radius;i++) for (int k=-radius;k<=radius;k++) {
			int d=i*i+k*k;
			if (d>radius*radius) continue;
			int span=d<3?2:d<6?1:0;
			p.box(x+i,y-span,z+k,x+i,y+span,z+k,Blocks.OAK_LEAVES);
		}
	}
}
