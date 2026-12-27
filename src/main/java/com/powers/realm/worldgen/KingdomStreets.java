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
	private static final int[] LANES = {48, 123, 187};

	static void paint(KingdomCanvas c) {
		for (int side = 0; side < 4; side++) {
			KingdomLot q = new KingdomLot(c, 0, 0, side);
			if (q.near(13, 13, 214, 214)) lanes(q);
			if (q.near(-24, 77, 24, 240)) avenue(q, side);
			if (q.near(-214, 86, 214, 160)) {
				ring(q, 91);
				ring(q, 155);
			}
			if (q.near(24, 24, 211, 211)) {
				String plan = QUARTERS[c.index][side];
				for (int n = 0; n < X.length; n++) {
					int x = X[n], z = Z[n];
					if (!q.near(x-23, z-23, x+23, z+23)) continue;
					int style = 31 * c.index + 11 * side + n;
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

	private static void lanes(KingdomLot q) {
		for (int center : LANES) {
			int start = center == 48 ? 96 : 13;
			for (int i = -2; i <= 2; i++) {
				Block paving = i == 0 ? Blocks.TUFF : Blocks.COARSE_DIRT;
				q.box(start,0,center+i,214,0,center+i,paving);
				q.box(center+i,0,start,center+i,0,214,paving);
			}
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
		// Leave even the paving beneath the return portal to the portal builder.
		if (side == 0) {
			causeway(q, start, 139);
			causeway(q, 170, 240);
		} else causeway(q, start, 240);
		tradeCounter(q.at(-9, 124, 3));
		tradeCounter(q.at(9, 201, 1));
		for (int d = 98; d <= 210; d += 16) {
			for (int sign = -1; sign <= 1; sign += 2) {
				int x = 15 * sign;
				if (!q.near(x-2, d-3, x+2, d+3)) continue;
				q.box(x-1, 1, d-1, x+1, 1, d+1, c.base);
				q.box(x, 2, d, x, 7, d, c.timber);
				q.box(x, 6, d-3, x, 6, d+3, c.trim);
				for (int a = -3; a <= 3; a += 6) {
					q.put(x, 5, d+a, Blocks.IRON_CHAIN);
					q.put(x, 4, d+a, c.lamp);
				}
				q.box(x, 8, d, x, 11, d, c.trim);
				q.box(x, 8, d+1, x, 11, d+3, q.cloth());
				q.put(x, 9, d+2, c.accent);
				q.put(x, 12, d, c.lamp);
			}
		}
		for (int sign = -1; sign <= 1; sign += 2) {
			for (int d = 106; d <= 202; d += 32) {
				int x = 20 * sign;
				if (!q.near(x-4,d-6,x+4,d+6)) continue;
				if (d == 138 || d == 202) KingdomCourts.tree(q, x, d, d + side, 3);
				else KingdomCourts.stall(q.at(x, d, sign > 0 ? 1 : 3), d + side + sign);
			}
		}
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

	private static void causeway(KingdomLot q, int start, int end) {
		if (!q.near(-12,start,12,end)) return;
		KingdomCanvas c = q.c;
		for (int x = -12; x <= 12; x++) {
			int a = Math.abs(x);
			Block b = switch (a) {
				case 0, 8, 12 -> c.trim;
				case 3, 7 -> c.base;
				case 9, 10, 11 -> Blocks.POLISHED_ANDESITE;
				default -> Blocks.STONE_BRICKS;
			};
			q.box(x,0,start,x,0,end,b);
		}
		for (int d = start; d <= end; d++) {
			if (!q.near(-9,d,9,d)) continue;
			int r = Math.abs(Math.floorMod(d+8,16)-8);
			if (r <= 4) {
				q.put(4-r,0,d,c.accent);
				q.put(r-4,0,d,c.accent);
				if (r == 0) q.put(0,0,d,c.lamp);
			}
			if (r == 8) {
				q.put(-8,0,d,c.lamp);
				q.put(8,0,d,c.lamp);
			}
		}
	}

	private static void ring(KingdomLot q, int radius) {
		if (!q.near(-214, radius-5, 214, radius+5)) return;
		for (int s = -1; s <= 1; s += 2) {
			for (int d = -4; d <= 4; d++) {
				Block path = Math.abs(d) == 4 ? q.c.trim : d == 0 ? q.c.base : Blocks.COBBLESTONE;
				q.box(s*13, 0, radius+d, s*214, 0, radius+d, path);
			}
			for (int x = 31; x < 214; x += 16) {
				if (Math.abs(x - 91) < 10 || Math.abs(x - 155) < 10
						|| !q.near(s*x-1, radius-5, s*x+1, radius+5)) continue;
				q.put(s*x,0,radius,q.c.lamp);
				for (int dz = -5; dz <= 5; dz += 10) {
					q.put(s*x,1,radius+dz,q.c.base);
					q.box(s*x,2,radius+dz,s*x,3,radius+dz,Blocks.DARK_OAK_FENCE);
					q.put(s*x,4,radius+dz,q.c.lamp);
					q.put(s*x,5,radius+dz,Blocks.DARK_OAK_SLAB);
				}
			}
		}
	}
}
