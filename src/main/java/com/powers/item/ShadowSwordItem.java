package com.powers.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.PowersBlocks;
import com.powers.boss.FirstVesselRitual;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.UseOnContext;

/** Pure-darkness blade whose server-validated menu channels shared and dark magic. */
public final class ShadowSwordItem extends MythicArtifactItem {
	public ShadowSwordItem(Properties properties) {
		super(properties.stacksTo(1).fireResistant());
	}

	@Override
	public ArtifactAlignment alignment() {
		return ArtifactAlignment.DARKNESS;
	}

	/** Scale the cooled vanilla hit before crits, armor and wards, without adding a second damage event. */
	@Override
	public float getAttackDamageBonus(Entity victim, float damage, DamageSource source) {
		if (!(source.getDirectEntity() instanceof ServerPlayer owner)
				|| !owner.getMainHandItem().is(this)
				|| !ArtifactWeaponManager.authorized(owner, alignment())) return 0;
		return com.powers.item.artifact.ArtifactScalingRules.shadowMeleeBonus(
				damage, ArtifactWeaponManager.rank(owner, alignment()));
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(getDescriptionId())
				.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD);
	}

	/** Crouch-use on a completed Arcane Crucible altar invokes the First Vessel. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.isSecondaryUseActive()
				&& context.getLevel().getBlockState(context.getClickedPos()).getBlock()
				== PowersBlocks.ARCANE_CRUCIBLE) {
			if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
			if (context.getPlayer() instanceof ServerPlayer player
					&& FirstVesselRitual.invoke(player, context.getClickedPos())) {
				return InteractionResult.SUCCESS_SERVER;
			}
			return InteractionResult.FAIL;
		}
		return super.useOn(context);
	}

}
