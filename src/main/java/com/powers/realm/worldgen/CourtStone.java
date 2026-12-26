package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A single column above the processional floor, expressed in local storeys. */
record CourtStone(RealmLandscape land, int x, int z) {
	void set(int y, Block block) {
		land.put(x, 64 + y, z, block);
	}

	void state(int y, BlockState state) {
		land.state(x, 64 + y, z, state);
	}

	void shaft(int lo, int hi, Block block) {
		land.fill(x, z, 64 + lo, 64 + hi, block);
	}

	void foundation(Block floor) {
		set(-11, Blocks.BEDROCK);
		shaft(-10, -3, land.p.cliff());
		shaft(-2, -1, land.p.paving());
		set(0, floor);
	}

	static int repeat(int value, int spacing) {
		return Math.abs(Math.floorMod(value + spacing / 2, spacing) - spacing / 2);
	}

	static int radius(int x, int z) {
		return (int) Math.round(Math.sqrt((double) x * x + (double) z * z));
	}

	static boolean place(RealmLandscape land, int x, int z) {
		int u = Math.abs(x - 8), v = 8 - z;
		return switch (land.realm) {
			case LIGHT -> DawnPalace.place(land, x, z, u, v);
			case DARK -> NightAbbey.place(land, x, z, u, -v);
			case BETWEEN -> WitnessVillage.place(land, x, z, u, v);
		};
	}
}
