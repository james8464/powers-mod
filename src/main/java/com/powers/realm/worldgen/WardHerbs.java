package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The dispensary garden, seen through the south windows of the ward. */
final class WardHerbs {
	private static final int[] SIDES={-1,1};
	private static final Block POST=Blocks.STRIPPED_SPRUCE_LOG;
	private static final Block LINTEL=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().weathered();

	private WardHerbs() {}

	static double edge(int x,int z) {
		int walks=Math.max(Math.abs(x)-19,Math.max(-26-z,z-19));
		int beds=Math.max(Math.abs(x)-15,Math.max(16-z,z-29));
		int d=Math.min(walks,beds);
		if (d<=0 || d>21 || z< -26) return d;
		return d*(1+.24*noise(x-41,z,7)+.11*noise(x,z+5,3));
	}

	// The sandstone cut shows through the grass on the high east bank.
	static boolean bank(KingdomCanvas c,int x,int y,int z,double blend,double grain,double fold,int seed) {
		if (blend<.06 || blend>.89 || grain+.42*fold<.19) return false;
		c.box(x,y-3,z,x,y-1,z,fold<0 ? Blocks.TUFF : Blocks.TERRACOTTA);
		c.put(x,y,z,grain>.61 ? Blocks.ANDESITE : Blocks.MOSS_BLOCK);
		if (seed%5==0) c.put(x,y+1,z,grain>.61 ? Blocks.COBBLESTONE_SLAB : Blocks.AZALEA_LEAVES);
		else if (grain<=.61 && seed%3==1) c.put(x,y+1,z,Blocks.FERN);
		return true;
	}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		paths(p);
		if (p.near(-15,-18,15,-12)) entrance(p);
		if (p.near(-16,8,-3,17)) dryingBeds(p);
		if (p.near(-15,20,-3,26)) cistern(p.at(-6,23,0));
		if (p.near(-2,20,15,29)) terraces(p);
		if (p.near(-14,25,-10,29)) potting(p.at(-12,27,2));
		if (p.near(2,21,17,33)) oak(p.at(11,28,0));
	}

	private static Block paving(int x,int z) {
		double wear=noise(x,z,4);
		return wear<-.34 ? Blocks.PACKED_MUD : wear>.37 ? Blocks.ANDESITE :
				hash(x,z)%5==0 ? Blocks.COBBLESTONE : Blocks.GRAVEL;
	}

	private static void paths(KingdomLot p) {
		// A pair of barrow tracks meet just below the first flight. Leave the
		// planted beds on either side of the main entrance intact.
		for (int s:SIDES) {
			for (int x=3;x<=17;x++) {
				p.put(x*s,0,-26,paving(x*s,-26));
				p.put(x*s,0,-25,x%5==0 ? Blocks.STONE_BRICKS : paving(x*s,-25));
			}
			for (int z=-24;z<18;z++) {
				int x=z< -20 ? 16 : z< -12 ? 17 : z<4 ? 16 : z<12 ? 17 : 16;
				p.put(s*x,0,z,paving(s*x,z));
				p.put(s*(x+1),0,z,paving(s*(x+1),z));
				if (z%9==0 || z%9==1) p.put(s*(x+2),1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
				else if (hash(s,z)%4==0) p.put(s*(x+2),1,z,z>3 ? Blocks.FERN : Blocks.SHORT_GRASS);
			}
			for (int z:new int[]{-17,8}) {
				p.put(s*19,1,z,Blocks.COBBLESTONE);
				p.put(s*19,2,z,Blocks.LANTERN);
			}
		}
		// Cut a broken dry-stone lip into the downhill shoulder.
		p.box(-19,1,-9,-19,1,-5,Blocks.MOSSY_COBBLESTONE);
		p.box(-19,1,-4,-19,1,-3,Blocks.COBBLESTONE_SLAB);
		p.box(-19,2,-7,-19,2,-6,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-19,1,-2,Blocks.FERN);
		p.box(-19,1,2,-19,1,4,Blocks.COBBLESTONE);
		p.put(-19,2,3,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-19,1,5,Blocks.MOSSY_COBBLESTONE_SLAB);
		for (int x=-17;x<=17;x++) {
			p.put(x,0,18,paving(x,18));
			p.put(x,0,19,x%7==0 ? Blocks.POLISHED_ANDESITE : paving(x,19));
		}
		for (int x=-11;x<=-2;x++) {
			p.put(x,0,20,paving(x,20));
			p.put(x,0,26,paving(x,26));
		}
		for (int z=21;z<=25;z++) {
			p.put(-10,0,z,paving(-10,z));
			p.put(-2,0,z,paving(-2,z));
		}
	}

	private static void entrance(KingdomLot p) {
		// A grated channel runs beside the water butts under the eaves.
		p.box(-13,1,-15,-9,1,-15,Blocks.SPRUCE_SLAB);
		p.box(-13,1,-14,-9,1,-13,Blocks.GRASS_BLOCK);
		p.box(-13,2,-14,-12,2,-14,Blocks.FERN);
		p.put(-11,2,-14,Blocks.LILY_OF_THE_VALLEY);
		p.put(-10,2,-14,Blocks.ALLIUM);
		p.put(-9,2,-14,Blocks.FERN);
		p.box(-12,2,-13,-10,2,-13,Blocks.AZALEA_LEAVES);
		p.put(-9,2,-13,Blocks.FLOWERING_AZALEA);
		p.put(-8,1,-14,Blocks.COMPOSTER);
		p.box(8,1,-17,8,1,-13,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.box(9,1,-16,10,1,-13,Blocks.GRASS_BLOCK);
		p.box(9,2,-15,9,2,-14,Blocks.ORANGE_TULIP);
		p.put(9,2,-16,Blocks.FERN);
		p.put(10,2,-14,Blocks.AZURE_BLUET);
		p.put(10,2,-13,Blocks.AZALEA);
		p.box(11,0,-16,11,0,-13,GRILLE);
		p.put(12,1,-13,Blocks.WATER_CAULDRON);
		p.put(12,1,-14,Blocks.WATER_CAULDRON);
		p.put(12,1,-15,Blocks.BARREL);
		p.put(12,2,-15,Blocks.POTTED_FERN);
	}

	private static void dryingBeds(KingdomLot p) {
		// Behind the west wing the herb racks stay out of the rain.
		for (int x=-16;x<=-4;x++) {
			p.put(x,0,11,paving(x,11));
			p.put(x,0,12,paving(x,12));
		}
		for (int z=13;z<=17;z++) {
			p.put(-7,0,z,paving(-7,z));
			p.put(-6,0,z,paving(-6,z));
		}
		p.box(-10,1,8,-4,1,8,LINTEL);
		p.box(-10,1,9,-4,1,9,Blocks.GRASS_BLOCK);
		p.box(-9,1,10,-5,1,10,Blocks.SPRUCE_SLAB);
		p.box(-9,2,9,-7,2,9,Blocks.FERN);
		p.put(-6,2,9,Blocks.ALLIUM);
		p.put(-5,2,9,Blocks.AZURE_BLUET);
		p.put(-4,2,9,Blocks.FERN);
		for (int x:new int[]{-10,-4}) {
			p.box(x,1,8,x,4,8,POST);
			p.corbel(x,3,9,Blocks.SPRUCE_STAIRS,NORTH);
		}
		p.box(-10,4,9,-4,4,9,LINTEL);
		p.box(-10,5,8,-4,5,9,Blocks.ACACIA_SLAB);
		p.hanging(-9,3,9);
		p.box(-7,3,9,-6,3,9,Blocks.HANGING_ROOTS);
		p.put(-10,1,13,Blocks.COMPOSTER);
		p.box(-10,1,14,-8,1,15,Blocks.GRASS_BLOCK);
		p.put(-8,2,14,Blocks.ALLIUM);
		p.put(-9,2,14,Blocks.LILY_OF_THE_VALLEY);
		p.put(-10,2,14,Blocks.FERN);
		p.box(-10,1,16,-9,1,16,Blocks.COBBLESTONE_SLAB);
		p.box(-9,2,15,-8,2,15,Blocks.AZALEA_LEAVES);
		p.put(-4,1,14,Blocks.WATER_CAULDRON);
		p.put(-4,1,15,Blocks.BARREL);
		p.put(-4,2,15,Blocks.POTTED_FERN);
		p.box(-4,0,16,-4,0,17,GRILLE);
	}

	private static void cistern(KingdomLot p) {
		// The water sits below the coping. A lined spillway
		// crosses the path under a grate and ends in a gravel soakaway.
		p.box(-8,-2,-1,-2,-1,1,Blocks.STONE_BRICKS);
		p.box(-7,-1,0,-2,-1,0,Blocks.WATER);
		p.box(-7,0,0,-2,0,0,GRILLE);
		p.put(-8,0,0,Blocks.GRAVEL);
		p.box(-2,-2,-2,2,-1,2,Blocks.STONE_BRICKS);
		p.box(-2,0,-2,2,0,2,Blocks.POLISHED_ANDESITE);
		p.box(-1,-1,-1,1,0,1,Blocks.WATER);
		p.put(-2,-1,0,Blocks.WATER);
		for (int s:SIDES) {
			p.box(-1,1,s*2,1,1,s*2,Blocks.STONE_BRICK_SLAB);
			p.box(2*s,1,-1,2*s,1,1,Blocks.MOSSY_COBBLESTONE_SLAB);
			p.put(2*s,1,-2,Blocks.CHISELED_STONE_BRICKS);
			p.put(2*s,1,2,Blocks.MOSSY_STONE_BRICKS);
		}
		p.put(0,1,-2,Blocks.SMOOTH_STONE_SLAB);
		p.put(2,2,-2,Blocks.LANTERN);
		p.box(-2,2,2,-2,4,2,POST);
		p.box(-2,5,2,0,5,2,LINTEL);
		p.box(0,5,0,0,5,2,LINTEL);
		p.put(-2,4,2,Blocks.CHISELED_COPPER.waxed().exposed());
		p.corbel(-1,4,2,Blocks.SPRUCE_STAIRS,WEST);
		p.box(0,2,0,0,4,0,Blocks.IRON_CHAIN);
		p.put(0,1,0,Blocks.CAULDRON);
	}

	private static void terraces(KingdomLot p) {
		p.box(0,1,20,14,1,28,Blocks.GRASS_BLOCK);
		p.box(0,1,20,14,1,20,Blocks.STONE_BRICKS);
		p.box(0,1,21,0,1,27,Blocks.MOSSY_COBBLESTONE);
		p.box(1,2,25,12,2,28,Blocks.GRASS_BLOCK);
		p.box(1,2,25,12,2,25,Blocks.MOSSY_STONE_BRICKS);
		p.box(1,1,29,9,2,29,Blocks.TUFF_BRICKS);
		for (int x=6;x<=7;x++) {
			p.put(x,1,20,Blocks.AIR);
			p.put(x,0,20,Blocks.ANDESITE);
			p.stair(x,1,21,Blocks.STONE_BRICK_STAIRS,SOUTH);
			p.box(x,1,22,x,1,24,Blocks.PACKED_MUD);
			p.stair(x,2,25,Blocks.COBBLESTONE_STAIRS,SOUTH);
			p.box(x,2,26,x,2,28,Blocks.ANDESITE);
		}
		p.box(1,1,24,13,1,24,Blocks.PACKED_MUD);
		p.stair(0,1,24,Blocks.MOSSY_COBBLESTONE_STAIRS,EAST);
		p.put(-1,0,24,Blocks.COBBLESTONE);
		for (int x:new int[]{0,5,8,14}) {
			p.put(x,1,20,POST);
			p.put(x,2,20,x==5 || x==8 ? Blocks.LANTERN : Blocks.SPRUCE_SLAB);
		}
		p.box(1,2,20,4,2,20,Blocks.SPRUCE_SLAB);
		p.box(9,2,20,13,2,20,Blocks.SPRUCE_SLAB);
		for (int x=1;x<=13;x++) {
			if (x==6 || x==7) continue;
			p.put(x,2,21,x<=4 ? Blocks.FERN : x<10 ? Blocks.AZURE_BLUET : Blocks.ALLIUM);
			if (x!=3 && x!=10) p.put(x,2,22,x<=5 ? Blocks.LILY_OF_THE_VALLEY : Blocks.SHORT_GRASS);
		}
		p.box(1,2,23,4,2,23,Blocks.SPRUCE_SLAB);
		p.box(9,2,23,13,2,23,Blocks.SPRUCE_SLAB);
		p.put(13,2,21,Blocks.COMPOSTER);
		p.put(13,2,22,Blocks.BARREL);
		p.put(13,3,22,Blocks.FLOWER_POT);
		p.put(1,3,26,Blocks.WATER_CAULDRON);
		p.put(2,3,26,Blocks.BARREL);
		p.put(2,4,26,Blocks.POTTED_AZURE_BLUET);
		p.put(3,3,26,Blocks.CRAFTING_TABLE);
		p.box(8,3,26,10,3,26,Blocks.ORANGE_TULIP);
		p.box(8,3,27,9,3,27,Blocks.AZURE_BLUET);
		p.box(2,3,29,5,3,29,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(8,3,29,Blocks.LANTERN);
	}

	private static void potting(KingdomLot p) {
		p.box(-2,0,-1,2,0,0,Blocks.STONE_BRICKS);
		for (int s:SIDES) {
			p.box(s*2,1,-1,s*2,4,-1,POST);
			p.box(s*2,4,0,s*2,4,1,LINTEL);
			p.corbel(s*2,3,0,Blocks.SPRUCE_STAIRS,NORTH);
		}
		p.box(-2,4,-1,2,4,-1,LINTEL);
		p.box(-2,5,-1,2,5,0,Blocks.SPRUCE_SLAB);
		p.box(-2,5,1,2,5,1,Blocks.ACACIA_SLAB);
		p.box(-1,1,0,1,1,0,Blocks.SPRUCE_PLANKS);
		p.workstation(-1,1,0,Blocks.BARREL);
		p.put(-1,2,0,Blocks.POTTED_FERN);
		p.put(0,2,0,Blocks.BREWING_STAND);
		p.put(1,2,0,Blocks.FLOWER_POT);
		p.put(2,1,0,Blocks.WATER_CAULDRON);
		p.put(-2,1,0,Blocks.COMPOSTER);
		p.hanging(-2,3,1);
	}

	private static void oak(KingdomLot p) {
		Block bark=Blocks.OAK_WOOD;
		// The broken fork leaves a window of sky over the potting bench.
		branch(p,-6,10,-2,3);
		branch(p,-3,12,-4,3);
		branch(p,-2,14,0,4);
		branch(p,2,11,2,3);
		branch(p,3,10,-2,3);
		p.box(0,3,0,0,10,0,Blocks.OAK_LOG);
		p.box(0,3,-1,0,6,-1,bark);
		p.box(-1,3,0,-1,4,0,bark);
		p.box(-1,7,0,-1,8,0,bark);
		p.box(-6,8,0,-1,8,0,bark);
		p.box(-6,8,-2,-6,9,-1,bark);
		p.box(-3,9,-4,-3,9,0,bark);
		p.box(-3,10,-4,-3,11,-4,bark);
		p.box(-2,10,0,0,10,0,bark);
		p.box(-2,11,0,-2,13,0,bark);
		p.box(0,8,0,3,8,0,bark);
		p.box(3,8,-2,3,9,-1,bark);
		p.box(2,9,0,2,9,2,bark);
		p.put(2,10,2,bark);
		p.put(-4,7,0,Blocks.IRON_CHAIN);
		p.hanging(-4,6,0);
	}

	private static void branch(KingdomLot p,int x,int y,int z,int r) {
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int seed=hash(x+a,y+z+b),depth=r*r-a*a-b*b;
			if (depth<0 || depth<=1 && seed%3==0) continue;
			int bottom=depth>r ? y-2 : y-1;
			p.box(x+a,bottom,z+b,x+a,depth>r+2 ? y+1 : y,z+b,Blocks.OAK_LEAVES);
			if (depth<=r && seed%4==0)
				p.put(x+a,bottom-1,z+b,seed%12==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
		}
	}
}
