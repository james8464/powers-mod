package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** At each spoke the porters unload one of the things the destination is known for. */
final class FerryYards {
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block TRIM=Blocks.CHISELED_TUFF_BRICKS;
	private static final Block SLATE=Blocks.DEEPSLATE_TILES;
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] HANDS={-1,1};

	private FerryYards() {}

	static void paint(KingdomCanvas c,Block[] colours) {
		// The diagonal approaches stagger their plots on opposite sides of the wheel track.
		station(new KingdomLot(c,-11,-34,0),new KingdomLot(c,11,-34,0),0,colours[0]);
		station(new KingdomLot(c,16,-32,0),new KingdomLot(c,32,-16,1),1,colours[1]);
		station(new KingdomLot(c,34,-11,1),new KingdomLot(c,34,11,1),2,colours[2]);
		station(new KingdomLot(c,32,16,1),new KingdomLot(c,16,32,2),3,colours[3]);
		station(new KingdomLot(c,-16,32,2),new KingdomLot(c,-32,16,3),4,colours[4]);
		station(new KingdomLot(c,-34,11,3),new KingdomLot(c,-34,-11,3),5,colours[5]);
		station(new KingdomLot(c,-32,-16,3),new KingdomLot(c,-16,-32,0),6,colours[6]);
		station(new KingdomLot(c,11,34,2),new KingdomLot(c,-11,34,2),7,colours[7]);
	}

	private static void station(KingdomLot p,KingdomLot opposite,int gate,Block colour) {
		if (opposite.near(-3,-2,3,2)) bench(opposite,colour);
		if (!p.near(-3,-2,3,2)) return;
		p.box(-2,1,-1,2,1,1,Blocks.AIR);
		p.box(-2,0,-1,2,0,1,Blocks.POLISHED_TUFF);
		switch (gate) {
			case 0 -> forge(p);
			case 1 -> bells(p);
			case 2 -> dial(p);
			case 3 -> arbor(p);
			case 4 -> winch(p);
			case 5 -> compass(p);
			case 6 -> shelves(p);
			case 7 -> hearth(p);
		}
	}

	private static void bench(KingdomLot p,Block colour) {
		p.box(-2,0,-1,2,0,1,Blocks.STONE_BRICKS);
		p.box(-2,1,-1,2,1,1,Blocks.AIR);
		p.box(-2,1,-1,2,1,-1,Blocks.MOSS_BLOCK);
		for (int x=-1;x<=1;x++) {
			p.stair(x,1,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(x,2,-1,x==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
		}
		p.put(-2,1,0,TRIM);
		p.put(-2,2,0,Blocks.POLISHED_TUFF_SLAB);
		p.put(2,1,0,TRIM);
		p.box(2,2,0,2,4,0,OAK);
		p.put(2,3,0,colour);
		p.box(1,5,0,2,5,0,Blocks.DARK_OAK_SLAB);
		p.hanging(1,4,0);
	}

	private static void forge(KingdomLot p) {
		p.box(-1,1,-1,1,1,1,TRIM);
		p.box(-1,2,-1,1,3,0,Blocks.RED_NETHER_BRICKS);
		p.put(0,2,0,Blocks.MAGMA_BLOCK);
		p.put(0,3,0,Blocks.STAINED_GLASS.orange());
		p.put(0,3,-1,Blocks.SHROOMLIGHT);
		p.box(-1,4,-1,1,4,0,SLATE);
		p.box(0,5,-1,0,7,-1,Blocks.BRICKS);
		p.put(0,8,-1,Blocks.DEEPSLATE_BRICK_WALL);
		p.put(-2,1,1,Blocks.SMITHING_TABLE);
		p.put(2,1,0,Blocks.COAL_BLOCK);
		p.put(2,1,-1,Blocks.COAL_BLOCK);
		p.put(2,2,-1,Blocks.COAL_BLOCK);
	}

	private static void bells(KingdomLot p) {
		for (int s:HANDS) {
			p.box(2*s,1,0,2*s,5,0,OAK);
			p.put(2*s,1,0,TRIM);
			p.corbel(s,5,0,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.put(3*s,6,0,GREEN);
		}
		p.box(-2,6,0,2,6,0,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,5,0,Blocks.IRON_CHAIN);
		p.put(0,4,0,COPPER);
		p.box(-1,3,0,1,3,0,Blocks.CUT_COPPER.waxed().unaffected());
		p.put(0,2,0,LIGHT);
		p.put(-2,1,1,Blocks.BRICK_SLAB);
		p.put(2,1,1,Blocks.BRICK_SLAB);
	}

	private static void dial(KingdomLot p) {
		p.box(-2,1,-1,2,1,1,Blocks.CUT_SANDSTONE);
		for (int u=-2;u<=2;u++) {
			p.put(u,2,-1,Math.abs(u)==2 ? LIGHT : Blocks.SMOOTH_SANDSTONE_SLAB);
			p.put(u,2,1,Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		p.put(0,2,0,Blocks.CHISELED_SANDSTONE);
		p.put(1,2,0,Blocks.GOLD_BLOCK);
		p.put(0,3,0,Blocks.GOLD_BLOCK);
		p.put(0,4,0,Blocks.END_ROD);
		p.put(-2,2,0,Blocks.CHISELED_SANDSTONE);
	}

	private static void arbor(KingdomLot p) {
		for (int s:HANDS) {
			p.box(s*2,1,-1,s*2,4,-1,Blocks.STRIPPED_OAK_WOOD);
			p.box(s*2,1,0,s*2,1,1,Blocks.MOSS_BLOCK);
			p.put(s*2,2,0,Blocks.FLOWERING_AZALEA);
			p.put(s*2,2,1,Blocks.FERN);
		}
		p.box(-2,5,-1,2,5,-1,Blocks.SPRUCE_PLANKS);
		for (int x=-3;x<=3;x++) {
			p.box(x,6,-2,x,6,0,x==-1 || x==2 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
			p.box(x,5-Math.floorMod(x,3),0,x,5,0,x==0 ? Blocks.IRON_CHAIN : Blocks.AZALEA_LEAVES);
		}
		p.put(0,6,0,Blocks.SPRUCE_PLANKS);
		p.hanging(0,4,0);
		p.put(1,1,-1,Blocks.COMPOSTER);
	}

	private static void winch(KingdomLot p) {
		p.box(-2,0,-1,2,0,1,Blocks.SPRUCE_PLANKS);
		p.box(-1,1,-1,-1,6,-1,OAK);
		p.box(-2,6,-1,2,6,-1,Blocks.STRIPPED_SPRUCE_WOOD);
		p.line(-1,3,-1,2,6,-1,Blocks.SPRUCE_PLANKS);
		p.box(2,3,-1,2,5,-1,Blocks.IRON_CHAIN);
		p.put(2,2,-1,Blocks.DRIED_KELP_BLOCK);
		p.put(2,1,1,Blocks.DRIED_KELP_BLOCK);
		p.put(-1,3,0,GREEN);
		p.put(-1,1,1,TRIM);
		p.put(-1,2,1,Blocks.LANTERN);
	}

	private static void compass(KingdomLot p) {
		p.box(-1,1,-1,1,1,1,SLATE);
		p.put(0,2,0,Blocks.LAPIS_BLOCK);
		for (int x=-2;x<=2;x++) for (int y=-2;y<=2;y++) {
			if (CourtStone.radius(x,y)!=2) continue;
			p.put(x,4+y,0,x==0 || y==0 ? Blocks.SEA_LANTERN : GREEN);
		}
		p.line(-1,3,1,1,5,1,Blocks.SMOOTH_QUARTZ);
		p.put(0,4,1,Blocks.GOLD_BLOCK);
		p.put(2,1,-1,Blocks.CARTOGRAPHY_TABLE);
	}

	private static void shelves(KingdomLot p) {
		p.box(-2,1,-1,2,4,-1,Blocks.BOOKSHELF);
		for(int s:HANDS) {
			p.box(s*2,1,-1,s*2,5,-1,OAK);
			p.put(s*2,1,0,Blocks.CHERRY_PLANKS);
			p.put(s*2,2,0,Blocks.LANTERN);
		}
		p.box(-2,5,-1,2,5,0,Blocks.DARK_OAK_SLAB);
		p.box(-1,1,0,1,1,0,Blocks.CHERRY_PLANKS);
		p.put(-1,2,0,Blocks.CARPET.white());
		p.put(0,2,0,Blocks.CARPET.white());
		p.put(1,2,0,Blocks.CARPET.purple());
		p.put(0,1,1,Blocks.CHERRY_SLAB);
	}

	private static void hearth(KingdomLot p) {
		p.box(-2,1,-1,2,4,-1,Blocks.BRICKS);
		p.box(-1,2,-1,1,2,-1,Blocks.SHROOMLIGHT);
		p.box(-1,1,0,1,1,0,Blocks.SMOOTH_STONE_SLAB);
		for (int x=-1;x<=1;x++) p.across(x,2,0,Blocks.IRON_BARS);
		p.box(-1,3,0,1,3,0,Blocks.SPRUCE_SLAB);
		for (int s:HANDS) p.put(2*s,3,0,OAK);
		p.put(-2,4,0,Blocks.LANTERN);
		p.put(2,4,0,Blocks.LANTERN);
		p.box(-2,5,-1,2,5,-1,Blocks.STONE_BRICK_SLAB);
	}
}
