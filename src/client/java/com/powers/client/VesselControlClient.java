package com.powers.client;

import com.powers.network.VesselControlPackets;
import com.powers.network.VesselControlPackets.StatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** Reads the owner's bindings without letting spectator controls switch the active camera. */
public final class VesselControlClient {
	private static StatePayload state = StatePayload.OFF;
	private static boolean attackHeld, attackPressed, usePressed, useHeld, useArmed;
	private static boolean astralReturnArmed, preventHeldUse;
	private static int ticks, hotbarSlot, sentSlot, hostId = -1, powerSlot = -1, openingPower = -1;
	private static long sequence;

	private VesselControlClient() {
	}

	public static void handle(StatePayload next) {
		if (state.active() && !next.active()) preventHeldUse = Minecraft.getInstance().options.keyUse.isDown();
		boolean same = next.active() && next.sessionId().equals(state.sessionId());
		state = next;
		// A status update must never reset sequence numbers or repeat an attack.
		if (same) return;
		astralReturnArmed = false;
		hostId = -1;
		attackPressed = usePressed = useHeld = false;
		hotbarSlot = sentSlot = Math.max(0, next.hotbarSlot());
		powerSlot = -1;
		ticks = 0;
		sequence = 0L;
		var client = Minecraft.getInstance();
		attackHeld = client.options.keyAttack.isDown();
		useArmed = !client.options.keyUse.isDown();
		openingPower = next.active() ? heldPower() : -1;
	}

	static StatePayload state() {
		return state;
	}

	public static boolean active() {
		return state.active();
	}

	/** The release click must not use the owner's held item on the first frame back. */
	public static boolean interceptUse() {
		return active() || preventHeldUse || requestRelease();
	}

	/** Emergency return always uses its own network budget, even during a charged shot. */
	public static boolean requestRelease() {
		if ((!active() && !astralReturnArmed) || !ClientPlayNetworking.canSend(VesselControlPackets.ReleasePayload.TYPE)) {
			return false;
		}
		preventHeldUse = Minecraft.getInstance().options.keyUse.isDown();
		ClientPlayNetworking.send(new VesselControlPackets.ReleasePayload(state.sessionId()));
		return true;
	}

	/** Consume spectator clicks before vanilla can open its teleport menu or change targets. */
	public static void captureBindings(Minecraft client) {
		if (!active()) return;
		var options = client.options;
		while (options.keyAttack.consumeClick()) attackPressed = true;
		while (options.keyUse.consumeClick()) usePressed = true;
		while (options.keySpectatorHotbar.consumeClick()) { }
		for (int slot = 0; slot < options.keyHotbarSlots.length; slot++) {
			while (options.keyHotbarSlots[slot].consumeClick()) {
				if (state.playerHost()) hotbarSlot = slot;
			}
		}
	}

	public static boolean scroll(double delta) {
		if (!state.playerHost() || delta == 0.0) return false;
		hotbarSlot = Math.floorMod(hotbarSlot + (delta > 0 ? -1 : 1), 9);
		return true;
	}

	static KeyMapping binding(int slot) {
		return switch (slot) {
			case 0 -> PowersClient.slotKey1;
			case 1 -> PowersClient.slotKey2;
			default -> PowersClient.slotKey3;
		};
	}

	private static int heldPower() {
		for (int slot = 0; slot < 3; slot++) if (binding(slot).isDown()) return slot;
		return -1;
	}

	private static int readPower() {
		int pressed = -1;
		for (int slot = 0; slot < 3; slot++) {
			KeyMapping key = binding(slot);
			while (key.consumeClick()) if (slot != openingPower) pressed = slot;
		}
		// Holding the key used to enter a vessel must never spend the host's energy.
		if (openingPower >= 0 && !binding(openingPower).isDown()) openingPower = -1;
		if (pressed >= 0) return pressed;
		int held = heldPower();
		return held == openingPower ? -1 : held;
	}

	/**
	 * Vanilla applies mouse sensitivity and inversion to the local player, even while spectating.
	 * Drive the host from that input, never from the previous network echo. Keep interpolation
	 * endpoints coherent so rendering and the attack ray agree between control packets.
	 */
	public static boolean predictLook(Minecraft client) {
		if (!active() || client.player == null || !(client.getCameraEntity() instanceof LivingEntity host)
				|| host == client.player || host.getId() != state.hostId() || !host.isAlive()) return false;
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
		var keys = client.options;
		if (!keys.keyUse.isDown()) preventHeldUse = false;
		if (!active()) {
			if (client.player == null || !client.player.isSpectator()
					|| !ClientPowerState.isToggleActive("powers:astral_projection")) {
				astralReturnArmed = false;
			} else if (!keys.keyUse.isDown()) {
				astralReturnArmed = true;
			}
			return;
		}
		boolean world = client.gui.screen() == null && client.gui.overlay() == null;
		int pressed = readPower();
		boolean attack = world && (attackPressed || keys.keyAttack.isDown());
		boolean use = world && useArmed && (usePressed || keys.keyUse.isDown());
		attackPressed = usePressed = false;
		if (!keys.keyUse.isDown()) useArmed = true;
		boolean crouch = world && keys.keyShift.isDown();
		if (use && (!state.playerHost() || crouch)) {
			if (requestRelease()) useArmed = false;
			return;
		}
		if (!predictLook(client)) return;
		int attackId = -1;
		if (attack && !attackHeld) {
			if (state.playerHost()) attackId = VesselControlPackets.RAYCAST_ATTACK;
			else if (client.hitResult instanceof EntityHitResult hit) attackId = hit.getEntity().getId();
		}
		attackHeld = attack;
		int power = world && state.playerHost() ? pressed : -1;
		boolean changed = useHeld != use || powerSlot != power || sentSlot != hotbarSlot || attackId != -1;
		if (++ticks % 2 != 0 && !changed) return;

		float forward = (keys.keyUp.isDown() ? 1.0F : 0.0F) - (keys.keyDown.isDown() ? 1.0F : 0.0F);
		float strafe = (keys.keyLeft.isDown() ? 1.0F : 0.0F) - (keys.keyRight.isDown() ? 1.0F : 0.0F);
		useHeld = use;
		powerSlot = power;
		sentSlot = hotbarSlot;
		ClientPlayNetworking.send(new VesselControlPackets.InputPayload(
				sequence++, world ? forward : 0, world ? strafe : 0, world && keys.keyJump.isDown(), crouch,
				client.player.getYRot(), client.player.getXRot(), hotbarSlot, attackId, useHeld, powerSlot, state.sessionId()));
	}
}
