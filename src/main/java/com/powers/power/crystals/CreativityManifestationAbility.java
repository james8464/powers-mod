package com.powers.power.crystals;

import com.powers.power.PowerTargeting;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.player.CreationBlueprintSelectionStore;
import com.powers.power.Ability;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Builds the selected design, with the default workshop opening toward its caster. */
public class CreativityManifestationAbility extends Ability {
	private static final double BASE_REACH = 16.0;
	private static final int COOLDOWN_TICKS = 200;

	public CreativityManifestationAbility() {
		super(PowersMod.id("creativity_manifestation"),
				Component.translatable("ability.powers.creativity_manifestation"), COOLDOWN_TICKS, false, false);
	}

	@Override
	public boolean isSelectionAction(ServerPlayer player) {
		return CreationBlueprintSelection.isSelectionGesture(player.isShiftKeyDown(), player.getXRot());
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		CreationBlueprintRegistry registry = CreationBlueprintReloadListener.registry();
		if (isSelectionAction(player)) {
			com.powers.network.CrystalSelectorPackets.openBlueprints(player);
			return true;
		}
		ServerLevel level = (ServerLevel) player.level();
		HitResult hit = PowerTargeting.blockRay(player, scaledRange(player, BASE_REACH));
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return false;
		BlockPos center = blockHit.getBlockPos().relative(blockHit.getDirection());
		String selectedId = CreationBlueprintSelectionStore.selected(player, registry.ids());
		CreationBlueprintDefinition selected = registry.findOrFirst(selectedId);
		if (selected == null) return false;
		// Align the underside of the foundation with the clicked face, preserving the ground below it.
		int base = selected.blocks().stream().mapToInt(e -> e.offset().y()).min().orElse(0);
		if (!CreationBlueprintService.place(player, level, center.above(Math.max(0, -base)), selected, true)) {
			PowerMessages.overlay(player, Component.translatable("crystal.powers.blueprint_blocked", selected.name()));
			return false;
		}
		return true;
	}
}
