package com.powers.force;

import com.powers.PowersBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Identifies the two opposed kinds of spreading realm matter. */
public enum LivingForceKind {
	DARKNESS,
	PURE_LIGHT;

	/** Returns the registered block that embodies this force. */
	public Block block() {
		return this == DARKNESS ? PowersBlocks.DARKNESS : PowersBlocks.PURE_LIGHT;
	}

	/** Resolves only active force. Atlas terrain cannot supply a branch, trigger a clash or enter the aura index. */
	public static LivingForceKind from(BlockState state) {
		if (!(state.getBlock() instanceof LivingForceBlock) || LivingForceBlock.dormant(state)) return null;
		return state.is(PowersBlocks.DARKNESS) ? DARKNESS : PURE_LIGHT;
	}
}
