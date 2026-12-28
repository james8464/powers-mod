package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** A clear central well keeps the Archivist's spawn column open in all three libraries. */
public final class MiddleworldLibrary {
	@FunctionalInterface
	public interface Painter {
		void set(int x, int y, int z, Block block);
	}

	private static final int FLOOR = 64;
	private static final int RADIUS = 8;

	record Tile(BlockPos offset, Block material) {}

	private static final Map<String, List<Tile>> PLANS = Map.of(
			"between_archive", LibraryCourt.archive(),
			"between_scriptorium", LibraryCourt.scriptorium(),
			"between_observatory", LibraryCourt.observatory());

	private static final List<Tile> GARDENS = ReadingGardens.layout();

	private MiddleworldLibrary() {}

	static List<Tile> gardens() {
		return GARDENS;
	}

	static List<Tile> plan(String id) {
		return PLANS.getOrDefault(id, List.of());
	}

	/** Only the owning terrain chunk writes the road or the library. Existing worlds retain
	 * their original blocks and a visit never repairs damage or replaces a player build. */
	public static void paint(int minX, int minZ, Painter painter) {
		int reach = LibraryCourt.REACH;
		if (minX > 40 + reach || minX + 15 < -24 - reach || minZ > 48 || minZ + 15 < -24 - reach) return;
		int entryX = (int) RealmLayout.ENTRY_X;
		int entryZ = (int) RealmLayout.ENTRY_Z;
		for (var tile : GARDENS) {
			int x=entryX+tile.offset().getX(), z=entryZ+tile.offset().getZ();
			if (x>=minX && x<minX+16 && z>=minZ && z<minZ+16) {
				painter.set(x,FLOOR+tile.offset().getY(),z,tile.material());
			}
		}
		for (var outpost : MiddleworldOutpostRules.outposts()) {
			int ox = outpost.x(), oz = outpost.z();
			int length = Math.abs(ox-entryX)+Math.abs(oz-entryZ);
			int stepX = Integer.signum(ox-entryX), stepZ = Integer.signum(oz-entryZ);
			for (int n=1; n<length-RADIUS; n++) {
				int x=entryX+n*stepX, z=entryZ+n*stepZ;
				if (x>=minX && x<minX+16 && z>=minZ && z<minZ+16) {
					painter.set(x,FLOOR,z,Blocks.DARK_PRISMARINE);
				}
			}
			if (ox+reach < minX || ox-reach >= minX+16 || oz+reach < minZ || oz-reach >= minZ+16) continue;
			for (var tile : plan(outpost.id())) {
				int x=ox+tile.offset().getX(), z=oz+tile.offset().getZ();
				if (x>=minX && x<minX+16 && z>=minZ && z<minZ+16) {
					painter.set(x,FLOOR+tile.offset().getY(),z,tile.material());
				}
			}
		}
	}
}
