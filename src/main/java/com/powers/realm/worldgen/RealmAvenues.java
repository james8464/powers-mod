package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A nine-block procession route with raised mosaic bridges, watch lamps and freestanding triumphal gates. */
final class RealmAvenues {
	private RealmAvenues() { }

	static Block paving(RealmPalette p, int along, int cross) {
		int step = Math.abs(Math.floorMod(along + 6, 12) - 6);
		int d = step + cross;
		if (cross == 4) return step == 0 ? p.lamp() : step == 1 ? p.metal() : p.trim();
		if (d == 0) return p.lamp();
		if (d == 1) return p.carving();
		if (d == 2 || cross == 3) return p.seam();
		if (cross == 0) return p.metal();
		return step < 4 ? p.marble() : p.paving();
	}

	static void column(RealmLandscape land, int x, int z, int along, int cross, int top,
			RealmAtlas.District site, int edge) {
		RealmPalette p = land.p;
		int gate = Math.abs(Math.abs(site.gateX() - 8) + Math.abs(site.gateZ() - 8) - along);
		boolean bridge = site.island() && edge <= 20;
		int base = 64;
		int step = Math.abs(Math.floorMod(along + 8, 16) - 8);
		if (cross <= 5) {
			if (top < base) {
				if (cross == 5) {
					int arch = step < 2 ? top + 1 : base - (step < 3 ? 8 : step < 5 ? 5 : 3);
					land.fill(x, z, Math.max(top + 1, arch), base - 1, p.pillar());
					land.put(x, base - 1, z, step == 8 ? p.lamp() : p.metal());
				} else {
					land.fill(x, z, Math.max(top + 1, base - 2), base - 1, p.paving());
				}
			}
			land.put(x, base, z, cross == 5 ? p.marble() : paving(p, along, cross));
			if (bridge && cross == 5) {
				land.put(x, base + 1, z, step % 4 == 0 ? p.pillar() : p.cap());
				if (step % 4 == 0) land.put(x, base + 2, z, p.lamp());
			}
		}
		// A paired threshold stands before each approach, leaving the destination sky column open.
		int offset = along - 60;
		int near = Math.abs(Math.floorMod(offset + 96, 192) - 96);
		if (gate < 28) near = Math.abs(gate - 12);
		if (near <= 4 && edge >= 19 && gate > 5) {
			arch(land, x, z, cross, near, gate < 28, top);
		} else if (cross > 5 && !bridge) {
			if (cross == 6 && step == 0 && near > 4) {
				land.fill(x, z, top, 65, p.carving());
				land.fill(x, z, 66, 68, p.finial());
				land.put(x, 69, z, p.lamp());
				land.put(x, 70, z, p.cap());
			} else if ((cross == 7 || cross == 8) && step > 1 && near > 4) {
				land.put(x, top, z, cross == 8 ? p.seam() : p.trim());
				if (step <= 3) land.put(x, top + 1, z, p.cap());
				else if (land.realm == RealmAtlas.DARK) {
					land.put(x, top + 1, z, step == 6 ? p.lamp() : p.carving());
					if (step % 3 == 0) land.put(x, top + 2, z, p.finial());
				} else {
					land.plant(x, top + 1, z, RealmWilds.persistent(step == 7 ? Blocks.FLOWERING_AZALEA_LEAVES
							: land.realm == RealmAtlas.LIGHT ? Blocks.AZALEA_LEAVES : Blocks.PALE_OAK_LEAVES));
				}
			}
		}
	}

	// Each face of the gate carries the district's seal in the deep reveal under its hood.
	private static final String[] GLASS = {
			".#######.", "..#...#..", "..#####..", "...###...", "....#....",
			"...#.#...", "..#.#.#..", "..#####..", ".#######."
	};
	private static final String[] MASK = {
			"..#####..", ".#.....#.", "#.......#", "#.##.##.#", ".#.....#.",
			".#..#..#.", "..#...#..", "...#.#...", "....#...."
	};
	private static final String[] SAIL = {
			"....#....", "...##....", "..###.#..", ".####.##.", "....#....",
			"#########", ".#....##.", "..#####..", "........."
	};

	private static void arch(RealmLandscape land,int x,int z,int cross,int along,boolean monumental,int top) {
		RealmPalette p=land.p;
		boolean dark=land.realm==RealmAtlas.DARK;
		int sill=monumental ? 85 : 79;
		Block course=switch (land.realm) {
			case DARK -> Blocks.POLISHED_DEEPSLATE;
			case LIGHT -> Blocks.SMOOTH_SANDSTONE;
			case BETWEEN -> Blocks.PRISMARINE_BRICKS;
		};
		Block roof=switch (land.realm) {
			case DARK -> Blocks.DEEPSLATE_TILES;
			case LIGHT -> Blocks.DARK_PRISMARINE;
			case BETWEEN -> Blocks.CUT_COPPER.waxed().oxidized();
		};
		if (cross>=5) {
			int u=Math.abs(cross-7);
			int r=Math.max(u,along);
			if (u>2 && along>1 || u+along>=6) return;
			land.fill(x,z,Math.min(top,64),65,p.trim());
			land.put(x,66,z,p.carving());
			land.put(x,67,z,p.metal());
			// Stepped plinth, recessed lantern window, load-bearing ribs and a copper cap.
			int high=sill+(dark ? 18 : 14);
			for (int y=68; y<=high; y++) {
				if (y>sill+6) {
					int w=Math.max(0,3-(y-sill-6)/(dark?3:2));
					if (r>w) continue;
					land.put(x,y,z,r==0 || u==0 || along==0 ? p.metal() : roof);
					continue;
				}
				boolean belt=y==sill-5 || y==sill+4 || y==sill+6;
				if (!belt && y>69 && (r==4 || r==3 && u!=1)) continue;
				Block b=belt ? p.trim() : y<71 ? course : r>=2 ? p.pillar() : p.marble();
				if (!belt && u==0 && along>=1 && y>=71 && y<sill+4) {
					b=along==1 ? p.lamp() : y==sill-4 ? p.metal() : p.lens();
				}
				if (u==1 && along==3 && y%6==0) b=p.carving();
				land.put(x,y,z,b);
			}
			if (r==0) {
				land.put(x,high+1,z,p.lamp());
				land.fill(x,z,high+2,high+4,p.finial());
			}
			return;
		}
		// The carving sits in a deep recess. The lintel and eaves project
		// on both sides so the image remains readable when the road is in full sun.
		int curve=dark ? cross : cross*cross/4;
		int arch=sill-curve-(along>=3 ? 1 : 0);
		if (along<=3) {
			land.put(x,arch,z,along==3 ? course : p.trim());
			land.put(x,arch+1,z,p.carving());
			land.put(x,arch+2,z,p.metal());
		}
		if (along==0 && cross==0) {
			land.fill(x,z,sill-4,sill-1,Blocks.IRON_CHAIN);
			land.put(x,sill-5,z,p.lamp());
			land.put(x,sill-6,z,p.cap());
		}
		int ridge=sill+14-cross;
		if (along==0) land.fill(x,z,arch+3,ridge,p.trim());
		if (along==1) {
			var seal=switch (land.realm) {case LIGHT -> GLASS; case DARK -> MASK; case BETWEEN -> SAIL;};
			int axis=Math.abs(x-8)<Math.abs(z-8)?x-8:z-8;
			for (int i=0;i<9;i++) {
				land.put(x,sill+10-i,z,seal[i].charAt(axis+4)=='#' ? p.lamp() : roof);
			}
		}
		land.put(x,ridge+1,z,along==4 ? p.metal() : roof);
		if (along<4) land.put(x,ridge,z,along==3 ? p.pillar() : roof);
	}
}
