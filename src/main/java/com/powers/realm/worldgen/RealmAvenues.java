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
		int near = Math.abs(Math.floorMod(offset + 48, 96) - 48);
		if (gate < 28) near = Math.abs(gate - 12);
		if (near <= 2 && edge >= 19 && gate > 5) {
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

	private static void arch(RealmLandscape land, int x, int z, int cross, int along, boolean monumental, int top) {
		RealmPalette p = land.p;
		boolean dark = land.realm == RealmAtlas.DARK;
		int rise = monumental ? 7 : 0;
		int sill = 76 + rise;
		if (cross >= 5) {
			int radius = Math.max(Math.abs(cross - 7), along);
			if (radius > 2) return;
			land.fill(x, z, top, 66, p.paving());
			land.put(x, 67, z, p.seam());
			if (radius == 2 && along == 2 && cross != 7) return;
			int spike = (dark ? 12 : 8) - radius * 4;
			for (int y = 68; y <= sill + spike; y++) {
				Block block = radius == 0 || y == 68 || y == sill ? p.trim() : p.pillar();
				if (y == sill - 2 || y == sill + 1) block = p.carving();
				if (cross == 7 && along == 2) block = y % 5 == 1 ? p.lamp() : p.lens();
				if (y == sill + spike) block = p.metal();
				land.put(x, y, z, block);
			}
			if (radius == 0) {
				land.put(x, sill + spike + 1, z, p.lamp());
				land.fill(x, z, sill + spike + 2, sill + spike + 4, p.finial());
			}
			return;
		}
		if (along > 1) return;
		int curve = dark ? cross : cross < 2 ? 0 : cross == 4 ? 4 : cross - 1;
		int y = sill - curve;
		land.put(x, y, z, along == 0 ? p.lamp() : p.trim());
		land.put(x, y + 1, z, p.carving());
		land.put(x, y + 2, z, p.metal());
		if (cross == 0 && along == 0) {
			land.put(x, y - 1, z, p.lamp());
			land.put(x, y - 2, z, p.lens());
		}
		// Cut through the crest with a diamond oculus.
		if (along == 0 && cross <= 3) {
			land.put(x, sill + 2 + cross, z, p.trim());
			land.put(x, sill + 8 - cross, z, p.trim());
			if (cross < 3) land.fill(x, z, sill + 3 + cross, sill + 7 - cross, p.lens());
			if (cross == 0) land.put(x, sill + 5, z, p.lamp());
		}
	}
}
