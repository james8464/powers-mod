package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The exchange. The two lanes through the market stay open after the shutters go up. */
final class AlpineMarket {
	static final Block WHITE=Blocks.SMOOTH_QUARTZ, CHALK=Blocks.CALCITE, SILVER=Blocks.POLISHED_DIORITE;
	static final Block GREY=Blocks.POLISHED_TUFF, COIN=Blocks.CHISELED_COPPER.waxed().unaffected();
	static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, DARK=Blocks.DARK_OAK_WOOD, OAK=Blocks.STRIPPED_OAK_WOOD;
	static final Block TIMBER=Blocks.SPRUCE_PLANKS, BRACE=Blocks.DARK_OAK_STAIRS, LIGHT=Blocks.OCHRE_FROGLIGHT;
	static final Block RED=Blocks.WOOL.red(), HEM=Blocks.WOOL.yellow(), LINEN=Blocks.WOOL.white();
	static final int[] SIGNS={-1,1};

	private AlpineMarket() {}

	static void paint(KingdomCanvas raw) {
		if (!raw.near(-351,-440,-277,-374)) return;
		var c=new KingdomCanvas(0,raw.minX+314,raw.minZ+407,(x,y,z,s)->raw.state(x-314,y+37,z-407,s));
		for (int x=Math.max(-37,c.minX);x<=Math.min(37,c.minX+15);x++)
			for (int z=Math.max(-33,c.minZ);z<=Math.min(33,c.minZ+15);z++) pave(c,x,z);
		if (c.near(-24,-33,24,-11)) FactorHall.paint(new KingdomLot(c,0,-23,0));
		if (c.near(-37,-11,-21,17)) AlpineGuilds.smith(new KingdomLot(c,-30,3,3));
		if (c.near(21,-11,37,9)) AlpineGuilds.dyer(new KingdomLot(c,30,-1,1));
		if (c.near(-8,-9,8,5)) island(new KingdomLot(c,0,-2,0));
		kiosk(new KingdomLot(c,-16,-6,0),0,4);
		kiosk(new KingdomLot(c,-15,8,3),1,4);
		kiosk(new KingdomLot(c,-14,21,3),2,5);
		kiosk(new KingdomLot(c,16,-6,1),3,4);
		kiosk(new KingdomLot(c,13,6,0),4,5);
		kiosk(new KingdomLot(c,15,21,1),5,3);
		yard(new KingdomLot(c,0,0,0));
	}

	private static void pave(KingdomCanvas c,int x,int z) {
		int a=Math.abs(x),h=hash(x,z);
		double wear=noise(x,z,6)+.25*noise(x-17,z-5,3);
		boolean approach=a<=3 || z>=10 && z<=14 && x>0;
		boolean seam=a==4 || x>=4 && z==15 || x>4 && z==9;
		boolean rim=a>=36 || z>=32 || z<=-32;
		Block slab=wear<-.39 ? (h%3==0?Blocks.DIORITE:Blocks.SMOOTH_STONE) : SILVER;
		if (rim && !approach) slab=Blocks.STONE_BRICKS;
		if (seam && !approach) slab=h%14==0?COIN:Blocks.POLISHED_ANDESITE;
		if (z==28 && a<10) slab=a==4?COIN:Blocks.SMOOTH_STONE;
		if ((a==20 && z>=-10 && z<=27 || z==27 && a>4) && !approach)
			slab=h%4==0?Blocks.COPPER_GRATE.waxed().weathered():GREY;
		c.put(x,0,z,slab);
	}

	// A single canopy over two counters. The central passage frames the scales
	// on the hall's pediment. Sacks sit by the baker and roses by the graftsman.
	private static void island(KingdomLot p) {
		for (int z=-6;z<=6;z++) {
			int v=Math.abs(z),y=v<=1?7:v<=4?6:5;
			for (int x=-7;x<=7;x++) {
				int a=Math.abs(x);
				p.put(x,y,z,a==7 && v<6 ? HEM : a==5 ? LINEN : RED);
				if (v==6 && a%2==1) p.put(x,y-1,z,a==7?HEM:RED);
				if (v==1 || v==4) p.put(x,y-1,z,a==5 ? LINEN : RED);
			}
		}
		for (int s:SIGNS) {
			for (int d:SIGNS) {
				p.box(6*s,1,d*5,6*s,5,d*5,BEAM);
				p.box(3*s,1,d*5,3*s,5,d*5,OAK);
				p.box(3*s,4,d*5,6*s,4,d*5,DARK);
				p.hanging(4*s,3,d*5);
			}
			p.box(6*s,1,-4,6*s,1,4,BEAM);
			p.box(3*s,1,-4,3*s,1,4,TIMBER);
			p.box(6*s,5,-4,6*s,5,4,OAK);
			p.box(3*s,5,-4,3*s,5,4,OAK);
			for (int v:new int[]{-4,0,4}) p.put(s*3,1,v,Blocks.DYED_TERRACOTTA.yellow());
		}
		p.box(-5,1,-4,-5,2,-3,Blocks.HAY_BLOCK);
		p.workstation(-6,1,-1,Blocks.SMOKER);
		p.put(-6,1,2,Blocks.CRAFTING_TABLE);
		p.put(-6,1,4,Blocks.BARREL);
		for (int z:new int[]{-3,0,3}) p.put(-3,2,z,Blocks.CAKE);
		p.put(-3,2,2,Blocks.HONEYCOMB_BLOCK);
		p.box(5,1,-4,5,1,-3,Blocks.OAK_LEAVES);
		p.put(6,1,1,Blocks.COMPOSTER);
		p.put(6,1,2,Blocks.BARREL);
		p.put(6,2,3,Blocks.POTTED_BLUE_ORCHID);
		p.put(6,2,-1,Blocks.POTTED_RED_TULIP);
		p.put(3,2,-3,Blocks.POTTED_CORNFLOWER);
		p.put(3,2,-2,Blocks.POTTED_POPPY);
		p.put(3,2,1,Blocks.POTTED_AZURE_BLUET);
		p.put(3,2,3,Blocks.POTTED_DANDELION);
		p.put(3,2,4,Blocks.POTTED_PINK_TULIP);
	}

	private static void kiosk(KingdomLot p,int trade,int width) {
		if (!p.near(-width,-3,width,3)) return;
		int post=width-1;
		for (int s:SIGNS) {
			p.box(s*post,1,-2,s*post,5,-2,BEAM);
			p.box(s*post,1,2,s*post,4,2,BEAM);
			p.box(s*post,4,-2,s*post,4,2,DARK);
			p.corbel(s*post,3,1,BRACE,Direction.SOUTH);
			p.put(s*post,2,3,Blocks.OAK_SLAB);
			p.put(s*post,1,3,Blocks.DYED_TERRACOTTA.yellow());
		}
		p.box(-post,1,2,post,1,2,OAK);
		p.box(-post,1,-2,post,1,-2,TIMBER);
		p.box(-post,4,2,post,4,2,BEAM);
		p.box(-post,5,-2,post,5,-2,DARK);
		p.hanging(-post+1,3,2);
		for (int u=-width;u<=width;u++) {
			int a=Math.abs(u);
			Block cloth=a==width-1?HEM:RED;
			p.box(u,6,-3,u,6,-1,cloth);
			p.box(u,5,-1,u,5,2,cloth);
			p.put(u,4,3,a==width?HEM:RED);
			if ((a+trade)%2==0) p.put(u,3,3,a==post?HEM:RED);
			if (a<post) p.shutter(u,1,3,Blocks.OAK_TRAPDOOR);
		}
		switch (trade) {
			case 0 -> {
				p.put(-2,1,-2,Blocks.BREWING_STAND);
				p.box(0,1,-2,2,1,-2,Blocks.BOOKSHELF);
				p.put(1,2,-2,Blocks.POTTED_CACTUS);
				p.put(-1,2,2,Blocks.POTTED_FERN);
				p.put(0,2,2,Blocks.FLOWER_POT);
				p.put(2,2,2,Blocks.POTTED_ALLIUM);
				p.put(-2,1,0,Blocks.WATER_CAULDRON);
			}
			case 1 -> {
				p.box(-2,1,-2,-2,3,-2,LINEN);
				p.box(-1,1,-2,-1,2,-2,HEM);
				p.box(0,1,-2,0,3,-2,RED);
				p.box(1,1,-2,1,2,-2,Blocks.WOOL.orange());
				p.put(2,1,-2,Blocks.LOOM);
				p.put(-1,2,2,Blocks.CARPET.red());
				p.put(0,2,2,Blocks.CARPET.orange());
				p.put(1,2,2,Blocks.CARPET.yellow());
			}
			case 2 -> {
				p.box(-3,1,-2,0,2,-1,Blocks.HAY_BLOCK);
				p.box(-2,3,-2,0,3,-2,Blocks.HAY_BLOCK);
				p.workstation(2,1,-2,Blocks.BARREL);
				p.put(3,1,-1,Blocks.COMPOSTER);
				p.put(-1,2,2,Blocks.PUMPKIN);
				p.put(0,2,2,Blocks.MELON);
				p.put(2,2,2,Blocks.PUMPKIN);
			}
			case 3 -> {
				p.put(-1,2,2,Blocks.GRINDSTONE);
				p.put(1,1,2,Blocks.SMITHING_TABLE);
				p.put(2,1,0,Blocks.ANVIL);
				p.box(-2,1,-2,-1,2,-2,Blocks.COAL_BLOCK);
				p.workstation(1,1,-2,Blocks.BLAST_FURNACE);
				p.put(2,2,-2,Blocks.LANTERN);
			}
			case 4 -> {
				p.box(0,1,-2,2,2,-2,Blocks.HONEYCOMB_BLOCK);
				p.put(-2,1,-2,Blocks.BARREL);
				p.put(-1,2,2,Blocks.CAKE);
				p.put(1,2,2,Blocks.CAKE);
				p.put(2,2,2,Blocks.POTTED_DANDELION);
			}
			default -> {
				p.put(0,1,-2,Blocks.FLETCHING_TABLE);
				p.put(1,1,-2,Blocks.CARTOGRAPHY_TABLE);
				p.box(-1,1,-2,-1,2,-2,Blocks.BOOKSHELF);
				p.put(1,2,2,Blocks.LANTERN);
				p.put(0,2,2,Blocks.CARPET.white());
			}
		}
	}

	private static void yard(KingdomLot p) {
		for (int s:SIGNS) {
			for (int z:new int[]{-11,16,29}) {
				int x=(z<0?10:z==16?7:6)*s;
				p.box(x,1,z,x,2,z,GREY);
				p.box(x,3,z,x,4,z,Blocks.DARK_OAK_FENCE);
				p.put(x,5,z,Blocks.LANTERN);
			}
			for (int z=18;z<30;z++) {
				p.put(35*s,1,z,Blocks.STONE_BRICKS);
				p.put(34*s,1,z,Blocks.OAK_LEAVES);
				if (z%3==0) p.put(34*s,2,z,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			p.box(s*26,1,23,s*30,1,23,TIMBER);
			for (int x:new int[]{26,30}) {
				p.stair(s*x,1,23,BRACE,s*x>0?Direction.EAST:Direction.WEST);
				p.put(s*x,1,24,Blocks.POTTED_POPPY);
			}
			p.box(s*26,1,22,s*30,1,22,Blocks.OAK_LEAVES);
		}
		p.box(-32,1,25,-30,2,27,Blocks.HAY_BLOCK);
		p.box(-31,3,25,-30,3,26,Blocks.HAY_BLOCK);
		p.box(-29,1,26,-28,1,27,Blocks.HAY_BLOCK);
		p.put(-28,1,25,Blocks.BARREL);
		p.box(23,1,17,25,1,18,Blocks.BARREL);
		p.box(24,2,17,25,2,17,Blocks.BARREL);
		p.put(24,3,17,Blocks.LANTERN);
	}
}
