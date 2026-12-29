package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.powers.PowersItems;
import com.powers.realm.ChamberGifts;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;

/** Project the actual obtainable item above the glass. No drop, display entity or chunk ticket. */
final class SuspendedCrystal {
	private static final Identifier MIDDLE = Identifier.fromNamespaceAndPath("powers","middleworld");
	private static final RenderStateDataKey<View> VIEW = RenderStateDataKey.create();
	private record View(ItemStackRenderState item, double x, double y, double z, float turn) {}

	private SuspendedCrystal() {}

	static void initialize() {
		LevelExtractionEvents.END_EXTRACTION.register(SuspendedCrystal::extract);
		LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
			var view = ctx.levelState().getData(VIEW);
			if (view == null) return;
			var pose = new PoseStack();
			pose.translate(view.x,view.y,view.z);
			pose.rotateDegrees(Axis.YP,view.turn);
			pose.scale(.86F,.86F,.86F);
			view.item.submit(pose,ctx.submitNodeCollector(),0xf000f0,OverlayTexture.NO_OVERLAY,0);
		});
	}

	private static void extract(LevelExtractionContext ctx) {
		var level = ctx.level();
		if (!MIDDLE.equals(level.dimension().identifier())) return;
		var frame = ctx.levelState();
		var camera = frame.cameraRenderState;
		if (camera == null || camera.pos == null || camera.isPanoramicMode) return;
		var eye = camera.pos;
		boolean red = eye.x < 0;
		BlockPos p = red ? ChamberGifts.RED : ChamberGifts.ORANGE;
		if (eye.distanceToSqr(p.getX()+.5,p.getY()+2.5,p.getZ()+.5) > 32*32
				|| !level.hasChunk(p.getX()>>4,p.getZ()>>4) || !level.getBlockState(p).is(Blocks.LODESTONE)
				|| !level.getBlockState(p.above()).is(red ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.orange())
				|| !level.getBlockState(p.above(2)).isAir()) return;
		var client = Minecraft.getInstance();
		var item = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(item,
				(red ? PowersItems.RED_CRYSTAL : PowersItems.ORANGE_CRYSTAL).getDefaultInstance(),
				ItemDisplayContext.FIXED,level,null,0);
		double t = FxAccessibility.reducedMotion(client) ? 0 : (level.getGameTime()%240) + camera.cameraEntityPartialTicks;
		frame.setData(VIEW,new View(item,p.getX()+.5-eye.x,p.getY()+2.5-eye.y+.045*Math.sin(t*Math.PI/40),
				p.getZ()+.5-eye.z,(red ? 0 : 90) + 1.5F*(float)t));
	}
}
