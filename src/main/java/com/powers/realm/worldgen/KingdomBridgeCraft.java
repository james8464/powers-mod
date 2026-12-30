package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** Repairs above the two ancient arches. The keel, the waterway under it
 * and the straight cart lane are common to all the river crossings. */
final class KingdomBridgeCraft {
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block VERDIGRIS=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block PALE=Blocks.SMOOTH_QUARTZ;
	private static final Block GOLD=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block SPRUCE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block TAR=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block SLATE=Blocks.POLISHED_DEEPSLATE;

	// Read from the country bank, towards the city. The letters denote
	// cut stones, the metal line, a light and a rivet respectively.
	private record Inlay(Block dark,Block colour,Block light,Block line,String... rows) {}
	private static final Inlay[] BADGES={
			// Emberwatch. The falcon stooping over an anvil.
			new Inlay(Blocks.POLISHED_BLACKSTONE,Blocks.RED_NETHER_BRICKS,Blocks.SMOOTH_STONE,BRONZE,
					"d.......d",
					"dc.....cd",
					".dclllcd.",
					".dcl*ccd.",
					"..ddcdd..",
					"...c#c...",
					".llldlll.",
					"..ddddd..",
					"...ddd...",
					"..dd#dd.."),
			// Coppercross. Two shuttles, one passing under the other.
			new Inlay(Blocks.CUT_RED_SANDSTONE,VERDIGRIS,Blocks.CUT_SANDSTONE,BRONZE,
					".d.....c.",
					"d#d...c#c",
					".d#d.c#c.",
					"..d#d#c..",
					"...d*d...",
					"..c#d#d..",
					".c#c.d#d.",
					"c#c...d#d",
					".c.....d."),
			// Sunspire. Noon on a brass dial.
			new Inlay(Blocks.MUD_BRICKS,GOLD,PALE,Blocks.CUT_COPPER.waxed().unaffected(),
					"....#....",
					".#..c..#.",
					"..cdddc..",
					"..dlcld..",
					"#cdc*cdc#",
					"..dlcld..",
					"..cdddc..",
					".#..c..#.",
					"....#...."),
			// Elderbough. Two orchard cuttings bound onto older stock.
			new Inlay(TAR,Blocks.MOSS_BLOCK,OAK,Blocks.DARK_PRISMARINE,
					"......##.",
					".....#c#.",
					"....#lc#.",
					".##.#l#..",
					".#c#ld...",
					".#llld...",
					"..##ld.#.",
					"....ldl#.",
					"....ld#..",
					"...dl....",
					"..dl#d..."),
			// Tidehaven. A breaking wave curling over a second swell.
			new Inlay(Blocks.DARK_PRISMARINE,Blocks.PRISMARINE_BRICKS,PALE,VERDIGRIS,
					"....lll..",
					"...lcccl.",
					"..lcdd#cl",
					".lcdc.ll.",
					".lcd#....",
					"lccd#..ll",
					"ccdd#.lcc",
					"d#ddclccd",
					"..#dccdd.",
					"...#dd..."),
			// Nightglass. A north star set in a broken meridian.
			new Inlay(Blocks.DEEPSLATE_TILES,Blocks.DYED_TERRACOTTA.blue(),Blocks.CALCITE,BRONZE,
					"....l....",
					"...#l#...",
					".*d.l.dd.",
					".d.clc.d.",
					".#cllld#.",
					"llll*llll",
					".#dlllc#.",
					".d.clc.d.",
					".dd.l.d*.",
					"...#l#...",
					"....l....")
	};

	private KingdomBridgeCraft() {}

	static void paint(KingdomLot road) {
		var c=road.c;
		if (c.index>=BADGES.length || !road.near(-11,241,11,276)) return;
		var p=road.at(0,258,0);
		var timber=HouseStyle.of(p);
		// The Sword Gate gets its own lifting chains, bell deck, covered
		// walks and a wider landing. Two of the original piers survive.
		boolean sword=c.index==2 && c.near(-11,241,11,276);
		if (!sword) {
			var badge=BADGES[c.index];
			if (p.near(-4,-5,4,5)) inlay(p,badge);
			for (int side:SIDES) {
				if (p.near(side<0?-11:3,-17,side<0?-3:11,18)) edge(p,side,timber,badge);
			}
		}
		for (int s:SIDES) {
			// Local positive Z points to the river on either side.
			int face=s<0?1:3;
			if (!sword) BridgeLanterns.bank(p.at(s*7,-14,face),timber);
			BridgeLanterns.bank(p.at(s*7,14,face),timber);
			BridgeLanterns.pier(p.at(s*10,0,face),timber,sword);
		}
	}

	private static void inlay(KingdomLot p,Inlay badge) {
		for (int i=0;i<badge.rows.length;i++) {
			String row=badge.rows[i];
			for (int u=0;u<row.length();u++) {
				Block b=switch(row.charAt(u)) {
					case 'd' -> badge.dark;
					case 'c' -> badge.colour;
					case 'l' -> badge.light;
					case '#' -> badge.line;
					case '*' -> p.c.lamp;
					default -> null;
				};
				if (b!=null) p.put(u-4,0,i-badge.rows.length/2,b);
			}
		}
	}

	private static void edge(KingdomLot p,int s,HouseStyle m,Inlay b) {
		int city=p.c.index;
		for (int z=-17;z<=18;z++) {
			if (!p.near(-11,z,11,z)) continue;
			int d=Math.abs(z);
			int w=d<=1?10:d==2?9:d==3?8:7;
			int x=w*s;
			if (d<4) {
				p.box(7*s,0,z,x,0,z,m.timber());
				if (d<2) p.put(8*s,0,z,d==0?b.line:m.post());
			}
			p.put(6*s,0,z,m.foot());
			p.put(x,0,z,m.post());
			p.put(x,-1,z,d==0 || d==14 ? b.line : m.foot());
			if (d>=2 && d<=4) {
				// Carry each diagonal parapet joint over its own end grain.
				p.put(x+s,0,z,m.post());
				p.put(x+s,1,z,m.foot());
			}
			switch (city) {
				case 0 -> forge(p,s,z,d,b);
				case 1 -> loom(p,s,z,d,b);
				case 2 -> dial(p,s,z,d,b);
				case 3 -> orchard(p,s,z,d,b);
				case 4 -> foam(p,s,z,d,b);
				case 5 -> chart(p,s,z,d,b);
			}
			if (d==0 || d==14) continue;
			if (d<5 || d==7 || d==13 || d==15 || d>=17) {
				boolean joint=d==7 || d==2;
				p.put(x,1,z,joint?m.post():m.foot());
				p.put(x,2,z,joint?m.ridge():m.slab());
				if (d==7) {
					p.put(x,2,z,city==4?VERDIGRIS:BOSS);
					p.put(x,3,z,city==5?Blocks.SOUL_LANTERN:Blocks.LANTERN);
				}
			} else {
				Block rail=switch(city) {
					case 1 -> Blocks.ACACIA_FENCE;
					case 3 -> Blocks.SPRUCE_FENCE;
					case 4 -> Blocks.DARK_OAK_FENCE;
					default -> Blocks.IRON_BARS;
				};
				p.at(x,z,1).across(0,1,0,rail);
				p.put(x,2,z,Blocks.AIR);
			}
		}
	}

	private static void forge(KingdomLot p,int s,int z,int d,Inlay b) {
		// Paired iron-shod tracks with replaceable riveted heel plates.
		p.put(5*s,0,z,d<5?b.dark:Blocks.POLISHED_TUFF);
		if (d>5 && d<=15) p.put(3*s,0,z,d==14?BOSS:Blocks.POLISHED_ANDESITE);
		if (d==6 || d==13 || d==15) p.box(3*s,0,z,6*s,0,z,b.dark);
		if (d==7 || d==14 || d==2) p.put(5*s,0,z,BOSS);
		if (d==0 || d==1 || d==6) p.put(6*s,0,z,b.colour);
	}

	private static void loom(KingdomLot p,int s,int z,int d,Inlay b) {
		// Herringbone edges turn through the binding of each shuttle.
		p.put(5*s,0,z,b.dark);
		if (d==0 || d==9) p.put(5*s,0,z,BOSS);
		if (d>=5 && d<=13) {
			int u=3+Math.abs(d-9)/2;
			p.put(u*s,0,z,d==9?b.line:s*z<0?b.colour:b.dark);
			if (d==7 || d==11) p.put((u+1)*s,0,z,b.line);
		}
		if (d==14) p.box(3*s,0,z,6*s,0,z,b.line);
		if (d==2 || d==12 || d==16) p.put(6*s,0,z,b.colour);
	}

	private static void dial(KingdomLot p,int s,int z,int d,Inlay b) {
		p.put(5*s,0,z,Blocks.CUT_SANDSTONE);
		if (d==0 || d==6 || d==12) p.box(4*s,0,z,6*s,0,z,b.colour);
		if (d>4 && d<=15 && d%2==0) {
			p.put((d%6==0?3:4)*s,0,z,b.line);
			p.put(5*s,0,z,b.light);
		}
		if (d==14 || d==2) p.put(6*s,0,z,BOSS);
	}

	private static void orchard(KingdomLot p,int s,int z,int d,Inlay b) {
		p.put(5*s,0,z,d==0 || d>=13?TAR:SPRUCE);
		if (d>5 && d<=12) {
			int x=3+Math.abs(d-9)/2;
			p.put(x*s,0,z,TAR);
			if (d==9) p.put(4*s,0,z,b.light);
			if (d==7 || d==11) p.put((x+1)*s,0,z,b.line);
		}
		if (d==6 || d==14) p.box(3*s,0,z,6*s,0,z,OAK);
		if (d==2 || d==14) p.put(6*s,0,z,b.line);
	}

	private static void foam(KingdomLot p,int s,int z,int d,Inlay b) {
		// A pair of breaking crests, displaced by one plank.
		p.put(5*s,0,z,b.dark);
		if (d==2 || d==14) p.box(5*s,0,z,6*s,0,z,b.light);
		int f=d-(s*z>0?1:0);
		if (f>=6 && f<=12) {
			int x=f<8?5:f<11?4:3;
			p.put(x*s,0,z,b.colour);
			if (f==8 || f==11) p.put((x+1)*s,0,z,b.light);
			if (f==12) p.put(4*s,0,z,b.dark);
		}
	}

	private static void chart(KingdomLot p,int s,int z,int d,Inlay b) {
		p.put(5*s,0,z,d==4 || d==12 ? b.line : SLATE);
		if (d==8 || d==11) p.put((d==8?4:3)*s,0,z,b.dark);
		if (d==14) p.box(3*s,0,z,6*s,0,z,b.dark);
		if (d==7 || d==10 || d==14) {
			int x=d==10?3:d==14?5:4;
			p.put(x*s,0,z,d==10 && s*z<0?p.c.lamp:b.light);
			p.put((x+1)*s,0,z,b.line);
		}
	}
}
