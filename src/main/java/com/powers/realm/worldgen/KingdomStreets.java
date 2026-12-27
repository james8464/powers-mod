package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Hand-planned quarters. Read each row south, west, north, east around the palace.
 * Within a quarter the first four plots line the avenues, the rest wrap the ring road. */
final class KingdomStreets {
	private KingdomStreets() {}

	private static final String[][] QUARTERS = {
			{"MFHRRFHA", "RHFAHRFR", "FHRFFRHA", "HRMFRAFH"}, // ironworks and tournament grounds
			{"MMHARMDH", "HMDHMHFR", "DMHMMRHD", "MHAMDHFM"}, // dyers' steps and cloth fairs
			{"MWAHGWHG", "WHMGWAHG", "GAHWHGWW", "HWMAGWHG"}, // grain exchange
			{"MGHGAGWG", "GGHAHGCG", "HGWGGHAW", "AGHMGGHC"}, // garden courts
			{"MDHDMDHC", "DHMDHDCM", "DDHMMHDD", "HDCMDHMD"}, // lock basins
			{"MOHCOHAC", "CHOGCOHA", "OHCAHOCO", "AOHCAMHO"}, // chart houses
			{"MCGHCGAC", "HGCCGHOM", "CAGHCGHC", "GCAMHCGO"}  // cloisters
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
					int style = 31 * c.index + 11 * side + n;
					int salt = RealmLandscape.hash(style, side);
					int x = X[n] + (X[n] == 48 ? salt%3-1 : salt%5-2);
					int z = Z[n] + (Z[n] == 48 ? salt/11%3-1 : salt/11%5-2);
					if (!q.near(x-23, z-23, x+23, z+23)) continue;
					int turn = switch (n) {
						case 0, 1 -> 1;
						case 2, 3 -> 2;
						default -> style & 3;
					};
					district(q.at(x, z, turn), plan.charAt(n), style);
				}
			}
			if (q.near(-225, 211, 240, 240)) KingdomRamparts.build(q, side);
		}
	}

	private static void district(KingdomLot p, char plan, int style) {
		switch (plan) {
			case 'M' -> KingdomCourts.bazaar(p, style);
			case 'H' -> KingdomBuildings.row(p, style);
			case 'A' -> KingdomBuildings.guild(p, style);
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
		tradeCounter(q.at(-9, 124, 3));
		tradeCounter(q.at(9, 201, 1));
		MarketStreet.paint(q,side);
	}

	// Each shop faces its merchant one block beyond the counter, on the clear side of the paving.
	private static void tradeCounter(KingdomLot p) {
		if (!p.near(-2, -2, 2, 2)) return;
		var c = p.c;
		p.box(-2, 0, -2, 2, 0, 2, Blocks.SPRUCE_PLANKS);
		p.box(-2, 1, 2, 2, 1, 2, Blocks.DARK_OAK_PLANKS);
		p.workstation(0, 1, 2, switch (c.index) {
			case 0 -> Blocks.GRINDSTONE;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.COMPOSTER;
			case 3 -> Blocks.FLETCHING_TABLE;
			case 4 -> Blocks.BARREL;
			case 5 -> Blocks.CARTOGRAPHY_TABLE;
			default -> Blocks.BREWING_STAND;
		});
		for (int s = -1; s <= 1; s += 2) {
			p.box(2*s, 1, -2, 2*s, 5, -2, c.timber);
			p.box(2*s, 2, 2, 2*s, 4, 2, c.timber);
			p.put(2*s, 3, 2, c.lamp);
			p.put(s, 1, -2, c.accent);
		}
		for (int x = -2; x <= 2; x++) {
			Block stripe = (x & 1) == 0 ? p.cloth() : Blocks.WOOL.white();
			p.box(x, 5, -2, x, 5, 0, stripe);
			p.box(x, 4, 1, x, 4, 2, stripe);
		}
	}

	private static void ring(KingdomLot q, int radius, int side) {
		for (int s = -1; s <= 1; s += 2) {
			if (!q.near(6*s, radius-19, 214*s, radius+6)) continue;
			int seed = q.c.index * 47 + side*23 + 11*s + radius;
			VillageWays.lane(q, radius, s, seed);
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
	}
}
