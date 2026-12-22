package com.powers.power.state;

import net.minecraft.world.entity.Entity;

/** One collision only. Vanilla would otherwise bounce a returned arrow back into the ward. */
public interface WardReflection {
	void powers$markWardReturn(Entity defender);
}
