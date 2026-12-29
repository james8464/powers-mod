package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Hand-planned quarters. Read each row south, west, north, east around the palace.
 * Within a quarter the first four plots line the avenues, the rest wrap the ring road. */
final class KingdomStreets {
	private KingdomStreets() {}

	private static final String[][] QUARTERS = {
			{"MFNRXFHA", "RHFAHBFR", "FNRBFRHA", "HRMFRABH"}, // ironworks and tournament grounds
			{"MMHARBDH", "HMDHXNFR", "DMHMMRHD", "MNAMDHFM"}, // dyers' steps and cloth fairs
			{"MBANGWHG", "WHMGBAHG", "GANWXGMB", "HBMAGWHG"}, // grain exchange
			{"MGHGAGBG", "GBNAHGCG", "HGBGGHAW", "AGHMXGNC"}, // garden courts
			{"MDNDXBHC", "DHMDBHCM", "BNHMAGHD", "HBCMDHMD"}, // lock basins
			{"MOHCBHAC", "CNBGCBHA", "OHCAXBCM", "AGHCAMNO"}, // chart houses
			{"MCGNBGAC", "HGBGXHOM", "CABNCGHC", "GCAMHBGO"}  // cloisters
	};
	private static final int[] X = {48, 48, 123, 187, 123, 187, 123, 187};
	private static final int[] Z = {123, 187, 48, 48, 123, 123, 187, 187};

	static void paint(KingdomCanvas c) {
		for (int side = 0; side < 4; side++) {
			KingdomLot q = new KingdomLot(c, 0, 0, side);

			if (q.near(-24, 77, 24, 240)) avenue(q, side);
			if (q.near(-214, 72, 214, 161)) {
				ring(q, 91, side);
				ring(q, 155, side);
			}
			if (q.near(24, 24, 214, 214)) {
				String plan = QUARTERS[c.index][side];
				for (int n = 0; n < X.length; n++) {
					if (plan.charAt(n)=='X') {
						if (q.near(100,100,146,154)) landmark(q.at(123,123,0));
						continue;
					}
					int style = 31 * c.index + 11 * side + n;
					int salt = RealmLandscape.hash(style, side);
					int x = X[n] + (X[n] == 48 ? 0 : salt%5-2);
					int z = Z[n] + (Z[n] == 48 ? 0 : salt/11%5-2);
					if (!q.near(x-23, z-23, x+23, z+23)) continue;
					int turn = switch (n) {
						case 0, 1 -> 1;
						case 2, 3 -> 2;
						default -> style & 3;
					};
					district(q.at(x, z, turn), plan.charAt(n), style);
					// Sunspire's two flour markets face the avenue. Both mills catch the southern wind.
					if (c.index==2 && (side==0 && n==0 || side==1 && n==2))
						SunspireMills.paint(q.at(x,z,-side),side==0);
				}
			}
			if (q.near(-225, 211, 240, 240)) KingdomRamparts.build(q, side);
		}
	}

	// The lane beyond each workshop steps down to the old wall road at local z=155.
	static void landmark(KingdomLot p) {
		for (int side=0;side<4;side++) if (QUARTERS[p.c.index][side].indexOf('X')>=0) {
			GuildSteps.plant(p,side);
			break;
		}
		if (!p.near(-23,-23,23,23)) return;
		switch (p.c.index) {
			case 0 -> EmberwatchForge.paint(p);
			case 1 -> CoppercrossDyers.paint(p);
			case 2 -> SunspireExchange.paint(p);
			case 3 -> ElderboughMill.paint(p);
			case 4 -> TidehavenShipyard.paint(p);
			case 5 -> NightglassObservatory.paint(p);
			case 6 -> IrisfallGarden.paint(p);
		}
	}

	static void district(KingdomLot p, char plan, int style) {
		switch (plan) {
			case 'N' -> Headwaters.grow(p,style);
			case 'B' -> BakersClose.paint(p, style);
			case 'M' -> MarketHall.build(p, style);
			case 'H' -> KingdomBuildings.row(p, style);
			case 'A' -> GuildCourt.build(p, style);
			case 'F' -> KingdomCourts.foundry(p, style);
			case 'R' -> KingdomCourts.tiltyard(p, style);
			case 'W' -> KingdomBuildings.windmill(p, style);
			case 'G' -> KingdomCourts.orchard(p, style);
			case 'D' -> KingdomCourts.wharf(p, style);
			case 'C' -> KingdomBuildings.cloister(p, style);
			case 'O' -> KingdomCourts.orrery(p, style);
			default -> throw new IllegalArgumentException("Unknown court " + plan);
		}
	}

	private static void avenue(KingdomLot q, int side) {
		KingdomCanvas c = q.c;
		int start = switch (side) { case 0 -> 77; case 2 -> 79; default -> 86; };
		int seed = 17*c.index + side*31;
		VillageWays.road(q, start, 240, side);
		for (int s = -1; s <= 1; s += 2) VillageFronts.bank(q, s, side, seed + 13*s + 16);
		tradeCounter(q.at(-9, 124, 3), side, false);
		tradeCounter(q.at(9, 201, 1), side, true);
		MarketStreet.paint(q,side);
	}

	// Each shop faces its merchant one block beyond the counter, on the clear side of the paving.
	private static void tradeCounter(KingdomLot p, int side, boolean outer) {
		if (!p.near(-3,-3,3,3)) return;
		var c = p.c;
		var m = HouseStyle.of(p);
		// The outer counter receives cargo, the inner one fronts a working bench.
		p.box(-2,0,-2,2,0,2,m.timber());
		p.box(-2,1,2,2,1,2,m.post());
		p.workstation(0,1,2,switch(c.index) {
			case 0 -> Blocks.GRINDSTONE;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.COMPOSTER;
			case 3 -> Blocks.FLETCHING_TABLE;
			case 4 -> Blocks.BARREL;
			case 5 -> Blocks.CARTOGRAPHY_TABLE;
			default -> Blocks.BREWING_STAND;
		});
		for (int s:CrownLandmarks.SIDES) {
			p.box(2*s,1,-2,2*s,5,-2,m.post());
			p.box(2*s,2,2,2*s,4,2,m.post());
			p.put(2*s,1,-2,m.foot());
			p.put(2*s,4,2,m.timber());
			p.shutter(s,1,3,m.screen());
		}
		p.box(-2,5,-2,2,5,-2,m.post());
		p.box(-2,4,2,2,4,2,m.post());
		if (outer) {
			for (int x=-3;x<=3;x++) {
				Block stripe=Math.abs(x)==2 ? Blocks.WOOL.white() : p.cloth();
				int hem=Math.abs(x)==3?4:5;
				p.box(x,6,-3,x,6,-1,stripe);
				p.box(x,5,0,x,5,2,stripe);
				p.box(x,hem,3,x,5,3,stripe);
				if (x==0) p.put(0,4,3,c.accent);
			}
			p.workstation(-1,1,-2,Blocks.BARREL);
			p.workstation(-1,2,-2,Blocks.BARREL);
			p.box(0,1,-2,1,1,-2,m.timber());
			p.put(0,2,-2,side%2==0 ? Blocks.LANTERN : Blocks.FLOWER_POT);
		} else {
			for (int x=-3;x<=3;x++) {
				int h=8-Math.abs(x);
				p.box(x,5,-2,x,h,-2,m.upper());
				p.box(x,h-1,2,x,h,2,m.timber());
				p.box(x,h,-3,x,h,3,Math.abs(x)==3?m.post():m.roof());
				p.box(x,h+1,-3,x,h+1,3,m.ridge());
			}
			p.box(0,6,2,0,7,2,m.post());
			p.box(-1,5,3,1,5,3,p.cloth());
			p.put(0,6,3,c.accent);
			p.box(-1,1,-2,1,1,-2,m.timber());
			p.box(-1,3,-2,1,3,-2,m.slab());
			p.workstation(0,2,-2,switch(c.index) {
				case 0 -> Blocks.SMITHING_TABLE;
				case 1 -> Blocks.WOOL.orange();
				case 2 -> Blocks.HAY_BLOCK;
				case 3 -> Blocks.POTTED_FERN;
				case 4 -> Blocks.DRIED_KELP_BLOCK;
				case 5 -> Blocks.BOOKSHELF;
				default -> Blocks.POTTED_ALLIUM;
			});
			p.hanging(-1,4,1);
			p.put(-1,5,1,m.post());
		}
		int right = (side&1)==0?1:-1;
		// The street side of the counter and the job block itself stay accessible.
		p.put(right,2,2,switch (c.index) {
			case 0 -> Blocks.ANVIL;
			case 1 -> Blocks.FLOWER_POT;
			case 2 -> outer ? Blocks.MELON : Blocks.CAKE;
			case 3 -> Blocks.POTTED_OAK_SAPLING;
			case 4 -> Blocks.POTTED_BAMBOO;
			case 5 -> Blocks.SOUL_LANTERN;
			default -> Blocks.POTTED_AZURE_BLUET;
		});
	}

	private static void ring(KingdomLot q, int radius, int side) {
		for (int s = -1; s <= 1; s += 2) {
			if (!q.near(6*s, radius-19, 214*s, radius+6)) continue;
			int seed = q.c.index * 47 + side*23 + 11*s + radius;
			InnerTerraces.lane(q, radius, side, s);
			if (radius != 91 || !q.near(97*s,72,214*s,87)) continue;
			// The old wall walk grew into a ribbon of houses and gardens. Paths break
			// through to the plots on the other side of the former wall.
			for (int i = 0; i < 7; i++) {
				int x = s*(105+i*16+(seed+i*7)%3);
				int z = 78+(seed+i*5)%2;
				if (!q.near(x-7,72,x+7,87)) continue;
				int style = seed+i*31;
				if (i==3 || i==6 && s>0) {
					KingdomCourts.tree(q,x,78,style,5);
					VillageFronts.bench(q.at(x,84,0));
				} else if (style%4==0) KingdomCourts.stall(q.at(x,z+1,0),style);
				else KingdomBuildings.house(q.at(x,z,0),4+style%3,5,1+style%2,style);
			}
		}
		StreetCut.spurs(q,radius,side);
	}
}
