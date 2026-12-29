package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.powers.StillMirrorBlock;
import com.powers.realm.worldgen.WhiteReach;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** The glass sea has empty space beneath it. Draw just the reflected bodies into that space. */
final class StillSeaReflections {
	private static final int PLANE = 65, RANGE = 16, LIMIT = 6;
	private static final Identifier MIDDLEWORLD = Identifier.fromNamespaceAndPath("powers", "middleworld");
	private static final RenderStateDataKey<List<LivingEntityRenderState>> BODIES = RenderStateDataKey.create();
	// Only ordinary, upright vanilla models. No arbitrary renderer hooks or modded avatar subclasses.
	private static final Set<Class<?>> SUPPORTED = Set.of(AvatarRenderer.class, SkeletonRenderer.class,
			ZombieRenderer.class, CreeperRenderer.class, SpiderRenderer.class, PigRenderer.class,
			CowRenderer.class, VillagerRenderer.class);

	private StillSeaReflections() {}

	static void initialize() {
		// Vanilla empties entityRenderStates before COLLECT_SUBMITS. Keep only the nearest
		// eligible poses on this frame, never references to live entities or previous frames.
		LevelExtractionEvents.END_EXTRACTION.register(StillSeaReflections::extract);
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			var frame = context.levelState();
			var bodies = frame.getData(BODIES);
			if (bodies == null || bodies.isEmpty()) return;
			var eye = frame.cameraRenderState.pos;
			int hue = ARGB.srgbLerp((float) WhiteReach.light(eye.x, eye.z), 0xADD8ED, 0xD4DBE3);
			for (var body : bodies) draw(body, eye, context.submitNodeCollector(), hue);
		});
	}

	private static void extract(LevelExtractionContext context) {
		if (!MIDDLEWORLD.equals(context.level().dimension().identifier())) return;
		var frame = context.levelState();
		var camera = frame.cameraRenderState;
		if (camera == null || camera.isPanoramicMode || camera.pos == null) return;
		// Keep the same horizon while crossing an inlay, even though gold does not reflect.
		RealmAtmosphere.whiteHorizon(frame);
		var eye = camera.pos;
		if (eye.y <= PLANE + .05 || eye.y > PLANE + RANGE || !mirror(context, eye.x, eye.z)) return;
		var client = Minecraft.getInstance();
		var player = client.player;
		var dispatcher = client.getEntityRenderDispatcher();
		var bodies = new ArrayList<LivingEntityRenderState>(LIMIT);
		// Vanilla omits the camera player in first person. Extract its pose once, only
		// when looking down enough to see it. This never calls render or submit.
		boolean self = camera.isFirstPerson && player != null && client.getCameraEntity() == player;
		if (self && camera.xRot > 15 && !player.isInvisible() && !player.isSpectator()
				&& dispatcher.getRenderer(player).getClass() == AvatarRenderer.class) {
			consider(context, bodies, dispatcher.extractEntity(player, camera.cameraEntityPartialTicks), eye);
		}
		for (var state : frame.entityRenderStates) {
			if (self && state instanceof AvatarRenderState avatar && avatar.id == player.getId()) continue;
			consider(context, bodies, state, eye);
		}
		if (!bodies.isEmpty()) frame.setData(BODIES, bodies);
	}

	private static boolean mirror(LevelExtractionContext context, double x, double z) {
		var pos = BlockPos.containing(x, PLANE - 1, z);
		return context.level().hasChunk(pos.getX() >> 4, pos.getZ() >> 4) && context.level().getBlockState(pos).getBlock() instanceof StillMirrorBlock;
	}

	private static void consider(LevelExtractionContext context, List<LivingEntityRenderState> bodies,
			EntityRenderState state, Vec3 eye) {
		if (!(state instanceof LivingEntityRenderState s) || s.isInvisible || s.isInvisibleToPlayer || s.isBaby
				|| s.deathTime > 0 || s.isUpsideDown || s.isAutoSpinAttack || s.passengerOffset != null
				|| s.y < PLANE - .01 || s.y > PLANE + 5 || s.scale <= 0 || s.scale > 2
				|| !(s.hasPose(Pose.STANDING) || s.hasPose(Pose.CROUCHING))
				|| s instanceof AvatarRenderState a && (a.isSpectator || a.skin == null || a.getClass() != AvatarRenderState.class)
				|| s instanceof HumanoidRenderState h && (h.isPassenger || h.isFallFlying)) return;
		double dist = eye.distanceToSqr(s.x, s.y, s.z);
		if (dist > RANGE * RANGE) return;
		int i = bodies.size();
		while (i > 0) {
			var other = bodies.get(i - 1);
			if (dist >= eye.distanceToSqr(other.x, other.y, other.z)) break;
			i--;
		}
		if (i == LIMIT) return;
		var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(s);
		if (renderer == null || !SUPPORTED.contains(renderer.getClass())) return;
		// Guard both feet and the point where the ray to the reflected head traverses the sheet.
		double t = (eye.y - PLANE) / (eye.y - PLANE + s.y + s.eyeHeight - PLANE);
		if (!mirror(context, s.x, s.z) || !mirror(context, eye.x + t * (s.x - eye.x), eye.z + t * (s.z - eye.z))) return;
		if (bodies.size() == LIMIT) bodies.removeLast();
		bodies.add(i, s);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void draw(LivingEntityRenderState s, Vec3 eye, SubmitNodeCollector collector, int hue) {
		if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(s) instanceof LivingEntityRenderer renderer)
				|| !SUPPORTED.contains(renderer.getClass())) return;
		var offset = renderer.getRenderOffset(s);
		var pose = new PoseStack();
		pose.translate(s.x + offset.x - eye.x, 2 * PLANE - s.y - offset.y - eye.y - .005, s.z + offset.z - eye.z);
		pose.scale(s.scale, -s.scale, s.scale);
		pose.rotateDegrees(Axis.YP, 180 - s.bodyRot);
		float scale = s instanceof AvatarRenderState ? .9375f : 1f;
		pose.scale(-scale, -scale, scale);
		pose.translate(0, -1.501f, 0);
		// The negative determinant reverses winding. Use vanilla's two-sided entity pipeline,
		// suppress outlines and let the sea surface and other geometry depth-test normally.
		double distance = Math.sqrt(eye.distanceToSqr(s.x, s.y, s.z));
		int alpha = (int) (170 * Math.min(1, (RANGE - distance) / 4));
		if (alpha <= 0) return;
		collector.submitModel(renderer.getModel(), s, pose, RenderTypes.entityTranslucent(renderer.getTextureLocation(s), false),
				s.lightCoords, OverlayTexture.NO_OVERLAY, alpha << 24 | hue, null, EntityRenderState.NO_OUTLINE);
	}
}
