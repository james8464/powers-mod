package com.powers.power.crystals;

import com.powers.PowersMod;
import com.powers.fx.PowerFx;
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
import net.minecraft.world.phys.Vec3;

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
		return CreationBlueprintSelection.isSelectionGesture(player.isCrouching(), player.getXRot());
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		CreationBlueprintRegistry registry = CreationBlueprintReloadListener.registry();
		if (isSelectionAction(player)) {
			String next = CreationBlueprintSelectionStore.advance(player, registry.ids());
			CreationBlueprintDefinition selected = registry.findOrFirst(next);
			if (selected == null) return false;
			PowerMessages.overlay(player, Component.translatable(
					"crystal.powers.blueprint_selected", selected.name()));
			return true;
		}
		ServerLevel level = (ServerLevel) player.level();
		HitResult hit = player.pick(scaledRange(player, BASE_REACH), 1.0f, false);
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return false;
		BlockPos center = blockHit.getBlockPos().relative(blockHit.getDirection());
		String selectedId = CreationBlueprintSelectionStore.selected(player, registry.ids());
		CreationBlueprintDefinition selected = registry.findOrFirst(selectedId);
		if (selected == null) return false;
		if (!CreationBlueprintService.place(player, level, center, selected)) {
			PowerMessages.overlay(player, Component.translatable("crystal.powers.blueprint_blocked", selected.name()));
			return false;
		}
		Vec3 centerVec = Vec3.atCenterOf(center);
		PowerFx.ring(level, centerVec, 3.2, 0xFF9800, 28, 0);
		if ("powers:orange_chamber".equals(selectedId)) {
			for (int x : new int[]{-2, 2}) for (int z : new int[]{-2, 2}) {
				PowerFx.spiral(level, centerVec.add(x, 0, z), 0.8, 4.4, 0xFF9800, 14, 0);
			}
			PowerFx.rune(level, centerVec.add(0, 4.6, 0), 2.2, 0xFFD180, 24, Math.PI / 4);
		} else {
			PowerFx.spiral(level, centerVec, 2.2, 2.5, 0xFF9800, 28, 0);
		}
		PowerFx.rune(level, centerVec, 2.7, 0xFFD180, 32, Math.PI / 8);
		PowerFx.sound(level, centerVec,
				net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL, 1.0f, 1.2f);
		return true;
	}
}
