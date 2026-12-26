package com.powers.client;

import com.powers.network.VesselControlPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** Captures only bounded movement/hotbar/attack intent while the server owns a possession. */
public final class VesselControlClient {
	private static boolean active;
	private static boolean attackHeld;
	private static boolean astralReturnArmed;
	private static int ticks;
	private static int hostId = -1;
	private static long sequence;

	private VesselControlClient() {
	}

	public static void setActive(boolean value) {
		active = value;
		astralReturnArmed = false;
		hostId = -1;
		attackHeld = false;
		ticks = 0;
		sequence = 0L;
	}

	/** Sends the server-authoritative emergency return used by right-click while spectating. */
	public static boolean requestRelease() {
		if ((!active && !astralReturnArmed) || !ClientPlayNetworking.canSend(VesselControlPackets.ReleasePayload.TYPE)) {
			return false;
		}
		ClientPlayNetworking.send(new VesselControlPackets.ReleasePayload());
		return true;
	}

	/**
	 * Vanilla applies mouse sensitivity and inversion to the local player, even while spectating.
	 * Drive the host from that input, never from the previous network echo. Keep interpolation
	 * endpoints coherent so rendering and the attack ray agree between control packets.
	 */
	public static boolean predictLook(Minecraft client) {
		if (!active || client.player == null || !(client.getCameraEntity() instanceof LivingEntity host)
				|| host == client.player || !host.isAlive()) return false;
		var owner = client.player;
		if (hostId != host.getId()) {
			hostId = host.getId();
			owner.setYRot(host.getYHeadRot());
			owner.setXRot(host.getXRot());
		}
		float yaw = owner.getYRot();
		float pitch = Math.clamp(owner.getXRot(), -90.0F, 90.0F);
		host.setYRot(yaw);
		host.setYHeadRot(yaw);
		host.setXRot(pitch);
		host.yRotO = host.yHeadRotO = yaw;
		host.xRotO = pitch;
		return true;
	}

	public static void tick(Minecraft client) {
		// A held use key must never recall a new projection on the next repeat.
		if (client.player == null || !client.player.isSpectator()
				|| !ClientPowerState.isToggleActive("powers:astral_projection")) {
			astralReturnArmed = false;
		} else if (!client.options.keyUse.isDown()) {
			astralReturnArmed = true;
		}
		if (!predictLook(client)) return;
		boolean attack = client.options.keyAttack.isDown();
		int attackId = attack && !attackHeld && client.hitResult instanceof EntityHitResult entityHit
				? entityHit.getEntity().getId() : -1;
		attackHeld = attack;
		if (++ticks % 2 != 0 && attackId < 0) return;

		float forward = (client.options.keyUp.isDown() ? 1.0F : 0.0F)
				- (client.options.keyDown.isDown() ? 1.0F : 0.0F);
		float strafe = (client.options.keyLeft.isDown() ? 1.0F : 0.0F)
				- (client.options.keyRight.isDown() ? 1.0F : 0.0F);
		ClientPlayNetworking.send(new VesselControlPackets.InputPayload(
				sequence++, forward, strafe, client.options.keyJump.isDown(), client.options.keyShift.isDown(),
				client.player.getYRot(), client.player.getXRot(), client.player.getInventory().getSelectedSlot(), attackId));
	}
}
