package com.powers.fx;

import com.powers.power.state.PowerEntityState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

/**
 * The client receives an ordinary vanilla bolt and handles sound and flashes.
 * Even a visualOnly vanilla server tick powers rods, cleans copper and emits a
 * game event. Keep this short-lived, unsaved presentation entity inert instead.
 */
public final class VisualLightning extends LightningBolt {
	private VisualLightning(ServerLevel level) {
		super(EntityTypes.LIGHTNING_BOLT, level);
		setVisualOnly(true);
		PowerEntityState.markEphemeral(this);
	}

	public static void spawn(ServerLevel level, Vec3 position) {
		spawn(level, position, false);
	}

	public static void spawn(ServerLevel level, Vec3 position, boolean silent) {
		VisualLightning bolt = new VisualLightning(level);
		bolt.setPos(position);
		bolt.setSilent(silent);
		level.addFreshEntity(bolt);
	}

	@Override
	public void tick() {
		// ServerLevel increments tickCount before dispatching tick().
		if (tickCount >= 6) discard();
	}
}
