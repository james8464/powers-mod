package com.powers.mixin;

import com.powers.client.animation.FlightPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extend the leading arm and trail the opposite leg, yielding to use and attack animations. */
@Mixin(PlayerModel.class)
abstract class FlightModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
			at = @At("TAIL"))
	private void powers$cruise(AvatarRenderState state, CallbackInfo callback) {
		float weight = state.getDataOrDefault(FlightPose.EXTENSION, 0.0F);
		if (weight <= 0) return;
		PlayerModel model = (PlayerModel) (Object) this;
		boolean right = state.mainArm == HumanoidArm.RIGHT;
		var trailingLeg = right ? model.leftLeg : model.rightLeg;
		trailingLeg.xRot += 0.23F * weight;
		model.head.xRot += (-1.28F - model.head.xRot) * weight;
		if (state.isUsingItem || state.swingAnimation > 0) return;
		var lead = right ? model.rightArm : model.leftArm;
		var rear = right ? model.leftArm : model.rightArm;
		lead.xRot += (-3.10F - lead.xRot) * weight;
		lead.zRot += (right ? -0.12F : 0.12F) * weight;
		rear.xRot += (0.28F - rear.xRot) * weight;
		rear.zRot += (right ? -0.20F : 0.20F) * weight;
	}
}
