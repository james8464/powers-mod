package com.powers.power.abilities;

import com.powers.item.ArtifactWeaponManager;
import com.powers.item.CrystalItem;
import com.powers.mind.BodyProxyManager;
import com.powers.network.PacketRateLimiter;
import com.powers.network.VesselControlPackets;
import com.powers.player.PlayerPowerAffinity;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AbilityActivationService;
import com.powers.power.PowerTargeting;
import com.powers.power.crystals.ChronoStopAbility;
import com.powers.power.crystals.CreativityManifestationAbility;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.artifact.ConversionRiteAbility;
import com.powers.power.crystals.DreamwalkingAbility;
import com.powers.power.crystals.InfernoAbility;
import com.powers.power.crystals.MindscapeCrystalAbility;
import com.powers.power.crystals.ModeCrystalAbility;
import com.powers.power.crystals.SoulLinkAbility;
import com.powers.power.rites.RiteCasting;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellCastingManager;
import com.powers.spell.SwordSpell;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** All remote interactions resolve the host's live equipment, resources and aim on the server. */
public final class VesselCombat {
	private static final ScopedValue<ServerPlayer> CASTING_HOST = ScopedValue.newInstance();
	private static final int INPUT_TIMEOUT = 10;

	private VesselCombat() {
	}

	/** Owned by exactly one lease. Never transfer items or persist controller inputs. */
	static final class State {
		private final int originalSlot;
		private final Map<String, Ability> borrowed = new HashMap<>();
		private int heldPower = -1;
		private boolean heldUse;
		private ItemStack using;
		private long lastFrame;
		private long lastAction = Long.MIN_VALUE;

		State(LivingEntity host) {
			originalSlot = host instanceof ServerPlayer p ? p.getInventory().getSelectedSlot() : -1;
			if (host.isUsingItem()) host.stopUsingItem();
		}
	}

	/** The ordinary magic lock remains in force for the host's own packets and every other player. */
	public static boolean castingAs(ServerPlayer player) {
		return CASTING_HOST.isBound() && CASTING_HOST.get() == player;
	}

	static void apply(ServerPlayer owner, LivingEntity host, VesselControlPackets.InputPayload input, State state) {
		long now = host.level().getServer().getTickCount();
		if (host.isSpectator() || EntityFreezeController.isFrozen(host)
				|| PowerProtection.isSafeZone((ServerLevel) host.level(), host.position())) return;
		boolean powerPressed = input.powerSlot() >= 0 && input.powerSlot() != state.heldPower;
		boolean usePressed = input.useHeld() && !state.heldUse;
		state.lastFrame = now;
		state.heldPower = input.powerSlot();
		state.heldUse = input.useHeld();

		if (host instanceof ServerPlayer player) {
			if (player.getInventory().getSelectedSlot() != input.hotbarSlot()) {
				stopUse(player, state, false);
				selectSlot(player, input.hotbarSlot());
			}
			if (state.using != null && !input.useHeld()) {
				stopUse(player, state, true);
				state.lastAction = now;
			}
			if (state.lastAction == now || player.isUsingItem()) return;
			if (powerPressed || usePressed) {
				state.lastAction = now;
				boolean previous = player.isShiftKeyDown();
				try {
					player.setShiftKeyDown(input.crouch());
					if (powerPressed) castInnate(player, input.powerSlot(), state);
					else useWeapon(player, state);
				} finally {
					player.setShiftKeyDown(previous);
				}
				return;
			}
		}
		if (input.attackEntityId() == -1 || state.lastAction == now) return;
		state.lastAction = now;
		strike(owner, host, input.attackEntityId());
	}

	static void tick(LivingEntity host, State state, long now) {
		if (state.using != null && now - state.lastFrame >= INPUT_TIMEOUT) stopUse(host, state, false);
	}

	static void end(LivingEntity host, State state) {
		stopUse(host, state, false);
		if (!(host instanceof ServerPlayer player)) return;
		// The host client can still predict a slot change while its input packets are suppressed.
		selectSlot(player, state.originalSlot);
		if (player.connection != null && !player.isRemoved()) player.containerMenu.sendAllDataToRemote();
		if (state.borrowed.isEmpty()) return;
		var data = PlayerPowers.get(player);
		var id = player.getUUID();
		var server = player.level().getServer();
		// Cancel only channels and toggles started through this control session.
		for (var entry : state.borrowed.entrySet()) {
			switch (entry.getValue()) {
				case InfernoAbility a -> InfernoAbility.clear(id);
				case EnergyBeamAbility a -> EnergyBeamAbility.clear(id);
				case EnergyDrainAbility a -> EnergyDrainAbility.cancelSource(id);
				case VoidBeamAbility a -> VoidBeamAbility.clear(id);
				case StarfallAbility a -> StarfallAbility.clear(server, id);
				case SuperSpeedAbility a -> SuperSpeedAbility.clear(server, id);
				case SpeedBurstAbility a -> SpeedBurstAbility.clear(id);
				case GravityDisplacementAbility a -> GravityDisplacementAbility.cancelField(server, id);
				case LightningStrikeAbility a -> LightningStrikeAbility.clear(server, id);
				case SwordSpell spell -> {
					if (spell.channeling(player)) SpellCastingManager.markDamaged(player);
				}
				default -> {
					// A borrowed Size Morph may now be under a ceiling too low for the restored body.
					if (!entry.getValue().isToggle() || !data.isToggleActive(entry.getKey())
							|| !entry.getValue().canDeactivateToggle(player, data)) continue;
					entry.getValue().activateToggleOff(player, data);
					data.setToggleActive(player, entry.getKey(), false);
				}
			}
		}
	}

	private static void selectSlot(ServerPlayer player, int slot) {
		if (slot < 0 || slot > 8) return;
		player.getInventory().setSelectedSlot(slot);
		if (player.connection != null && !player.isRemoved())
			player.connection.send(new ClientboundSetHeldSlotPacket(slot));
	}

	private static void stopUse(LivingEntity host, State state, boolean release) {
		ItemStack stack = state.using;
		state.using = null;
		if (stack == null || !host.isUsingItem() || host.getUseItem() != stack) return;
		if (release) host.releaseUsingItem();
		else host.stopUsingItem();
	}

	// Never open a second camera or picker, freeze the server, or start an independent catastrophe.
	private static boolean direct(Ability ability) {
		if (ability instanceof RiteCasting cast) return switch (cast.rite) {
			case SUNDER, EFFIGY, SUNDERING, RECLAIM, TREMOR -> true;
			default -> false;
		};
		return ability != null && !ability.requiresInput() && !(ability instanceof VesselPossessionAbility)
				&& !(ability instanceof ConversionRiteAbility)
				&& !(ability instanceof AstralProjectionAbility) && !(ability instanceof DreamwalkingAbility)
				&& !(ability instanceof MindscapeCrystalAbility) && !(ability instanceof SoulLinkAbility)
				&& !(ability instanceof TimeFreezeToggleAbility) && !(ability instanceof ChronoStopAbility)
				&& !(ability instanceof CreativityManifestationAbility)
				&& !ability.id().getPath().equals("spell/celestial_ruin")
				&& !ability.id().getPath().equals("spell/soul_compass")
				&& !ability.id().getPath().equals("spell/cartographers_star");
	}

	private static void castInnate(ServerPlayer player, int slot, State state) {
		if (slot < 0 || slot >= PlayerPowers.SLOT_COUNT) return;
		var power = PlayerPowers.get(player).getPower(slot);
		if (power == null || !PlayerPowerAffinity.permits(player, power) || !direct(power.ability())
				|| !PacketRateLimiter.allow(player, PacketRateLimiter.Lane.ACTIVATION)) return;
		String key = power.id().toString();
		var result = ScopedValue.where(CASTING_HOST, player).call(
				() -> AbilityActivationService.activate(player, power.ability(), key));
		if (result == AbilityActivationService.Result.ACTIVATED) state.borrowed.put(key, power.ability());
	}

	private static void useWeapon(ServerPlayer player, State state) {
		for (var hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.isEmpty() || !stack.isItemEnabled(player.level().enabledFeatures())) continue;
			var alignment = ArtifactWeaponManager.alignment(stack);
			if (alignment != null) {
				if (!ArtifactWeaponManager.authorized(player, alignment)) return;
				var selected = ArtifactWeaponManager.selected(player, alignment);
				if (selected == null || !direct(selected.ability())
						|| !PacketRateLimiter.allow(player, PacketRateLimiter.Lane.ARTIFACT)) return;
				var result = ScopedValue.where(CASTING_HOST, player).call(
						() -> ArtifactWeaponManager.activateSelected(player, alignment));
				if (result == AbilityActivationService.Result.ACTIVATED)
					state.borrowed.put(ArtifactWeaponManager.toggleKey(selected), selected.ability());
				return;
			}
			if (stack.getItem() instanceof CrystalItem crystal) {
				Ability binding = CrystalPowerRegistry.get(crystal);
				Ability selected = binding instanceof ModeCrystalAbility modes ? modes.selectedAbility(player) : binding;
				if (!direct(selected) || player.isShiftKeyDown() || binding.isSelectionAction(player)
						|| !PacketRateLimiter.allow(player, PacketRateLimiter.Lane.ACTIVATION)) return;
				if (ScopedValue.where(CASTING_HOST, player).call(() -> CrystalPowerRegistry.tryActivate(player, crystal)))
					state.borrowed.put("crystal/" + selected.id(), selected);
				return;
			}
			// Let vanilla enforce ammunition, enchantments, cooldowns, charging and durability.
			// No block interaction, inventories, placement, arbitrary item or food use.
			if (stack.has(DataComponents.CONSUMABLE)) continue;
			switch (stack.getUseAnimation()) {
				case BOW, CROSSBOW, TRIDENT, SPEAR, BLOCK -> {
					player.gameMode.useItem(player, player.level(), stack, hand);
					if (player.isUsingItem()) state.using = player.getUseItem();
					return;
				}
				default -> { }
			}
		}
	}

	private static void strike(ServerPlayer owner, LivingEntity host, int requested) {
		ItemStack stack = host.getMainHandItem();
		LivingEntity target;
		if (host instanceof ServerPlayer player) {
			double reach = Math.min(6.0, player.getAttackRangeWith(stack).effectiveMaxRange(player));
			target = PowerTargeting.findLivingTarget(player, reach);
			if (target == null || requested != VesselControlPackets.RAYCAST_ATTACK && target.getId() != requested
					|| !player.isWithinAttackRange(stack, target.getBoundingBox(), 0)
					|| player.cannotAttackWithItem(stack, 5)) return;
		} else {
			if (requested < 0 || !(host.level().getEntity(requested) instanceof LivingEntity living)
					|| !VesselControlRules.mayAttack(host.distanceToSqr(living), living.isAlive(), living == host)
					|| !host.hasLineOfSight(living)) return;
			target = living;
		}
		if (!target.isPickable() || !target.isAttackable() || !host.level().getWorldBorder().isWithinBounds(target.blockPosition())
				|| !stack.isItemEnabled(host.level().enabledFeatures()) || !mayStrike(owner, host, target)) return;
		host.swing(InteractionHand.MAIN_HAND, stack.getAttackAnimation(), true);
		if (host instanceof ServerPlayer player) {
			var piercing = stack.get(DataComponents.PIERCING_WEAPON);
			if (piercing != null) piercing.attack(player, EquipmentSlot.MAINHAND);
			else player.attack(target);
		} else host.doHurtTarget((ServerLevel) host.level(), target);
	}

	private static boolean mayStrike(ServerPlayer owner, LivingEntity host, LivingEntity target) {
		if (target == owner || target == host || !target.isAlive() || target.isSpectator()
				|| BodyProxyManager.isProxy(target) || owner.isAlliedTo(target) || host.isAlliedTo(target)
				|| !PowerProtection.mayHarm(owner, target)) return false;
		if (target instanceof ServerPlayer victim && (victim.isCreative() || !owner.canHarmPlayer(victim)
				|| host instanceof ServerPlayer p && !p.canHarmPlayer(victim))) return false;
		return !(host instanceof ServerPlayer player) || PowerProtection.mayHarm(player, target);
	}

	/** Also guard sweep hits, delayed powers and projectiles before they can spend a victim's ward. */
	public static boolean allowsDamage(LivingEntity target, DamageSource source) {
		var actor = source.getEntity();
		if (source.getDirectEntity() instanceof Projectile projectile) {
			var origin = PowerEntityState.controlledShot(projectile);
			if (origin != null && !(actor instanceof LivingEntity)) return false;
			if (origin != null && actor instanceof LivingEntity host && origin.host().equals(host.getUUID())) {
				var owner = target.level().getServer().getPlayerList().getPlayer(origin.owner());
				return owner != null && mayStrike(owner, host, target);
			}
		}
		if (!(actor instanceof LivingEntity host)) return true;
		ServerPlayer owner = VesselPossessionAbility.controllerOf(host);
		return owner == null || mayStrike(owner, host, target);
	}
}
