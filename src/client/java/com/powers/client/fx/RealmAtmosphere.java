package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.BeaconIsland;
import com.powers.realm.worldgen.BeyondMeadow;
import com.powers.realm.worldgen.FurnaceReach;
import com.powers.realm.worldgen.PineRing;
import com.powers.realm.worldgen.StillwaterHollow;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.SeaTemple;
import com.powers.realm.worldgen.StillSea;
import com.powers.realm.worldgen.Meridian;
import com.powers.realm.worldgen.WhiteReach;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.block.Blocks;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

/** World-anchored volumes shared by all observers without spawning entities or ticking particles. */
public enum RealmAtmosphere {
	LIGHT(0xffedb6, 0xffffff), DARK(0x010101, 0x808284), BETWEEN(0x6192a0, 0xe3fff9);

	private final int body;
	private final int rim;

	RealmAtmosphere(int body, int rim) {
		this.body = body;
		this.rim = rim;
	}

	public static void initialize() {
		StillSeaReflections.initialize();
		LampDial.initialize();
		SuspendedCrystal.initialize();
		HubPortalWake.initialize();
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			var mc = Minecraft.getInstance();
			if (mc.level == null) return;
			var realm = switch (mc.level.dimension().identifier().toString()) {
				case "powers:light_realm" -> LIGHT;
				case "powers:dark_realm" -> DARK;
				case "powers:middleworld" -> BETWEEN;
				default -> null;
			};
			if (realm == null) return;
			double scale = FxAccessibility.effectScale(mc);
			double time = FxAccessibility.reducedMotion(mc) ? 0
					: mc.level.getGameTime() + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			var eye = context.levelState().cameraRenderState.pos;
			if (realm == LIGHT) LampDial.submit(context.levelState(),context.submitNodeCollector(),eye);
			if (realm == BETWEEN) {
				RoseVeil.submit(mc,context.submitNodeCollector(),eye,time,scale);
				LarkspurDome.submit(mc.level,context.submitNodeCollector(),eye,time,scale);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, time, scale, LANDING, 0xffffcf48);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, time, scale, LAUNCH, 0xffff8220);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, time, scale, WICK, 0xffff8220);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, time, scale, StillSea.RETURN_STONE, 0xffbfefff);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, time, scale, StillSea.LESSON_STONE, 0xffffce72);
				arrivalBeam(mc.level, context.submitNodeCollector(), eye, 0, scale, StillSea.WITNESS_STONE, 0xffffedc0);
			}
			if (scale <= 0) return;
			context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
					(ignored, out) -> realm.draw(out, eye, time, scale));
		});
	}

	private static final BlockPos LANDING = new BlockPos(ColourKingdom.HUB_X,
			ColourKingdom.HUB_FLOOR_Y, ColourKingdom.HUB_Z);
	private static final BlockPos LAUNCH = new BlockPos(ColourKingdom.LAUNCH_X,
			ColourKingdom.LAUNCH_FLOOR_Y, ColourKingdom.LAUNCH_Z);
	private static final BlockPos WICK = new BlockPos(ColourKingdom.WICK_X,
			ColourKingdom.WICK_FLOOR_Y, ColourKingdom.WICK_Z);
	private static final Vector3fc ASH_SKY = ARGB.vector3fFromRGB24(0x090E17);
	private static final Vector3fc CLOCK_SKY = ARGB.vector3fFromRGB24(0xfff1dc);
	private static final Vector3fc REACH_SKY = ARGB.vector3fFromRGB24(0x8cbcf0);

	// The ferry sits above the landing, so a beacon block here could never see sky.
	private static void arrivalBeam(ClientLevel level, SubmitNodeCollector collector, Vec3 eye, double time, double scale,
			BlockPos stone, int colour) {
		if (stone.distToCenterSqr(eye) > 144 * 144 || !level.hasChunk(stone.getX() >> 4, stone.getZ() >> 4)
				|| !level.getBlockState(stone).is(Blocks.LODESTONE)) return;
		var pos = stone.mutable();
		var chunk = level.getChunkAt(stone);
		int height = 0;
		int limit = stone == StillSea.WITNESS_STONE ? 3 : stone == StillSea.LESSON_STONE ? 4 : stone == LANDING ? 56 : 128;
		while (height < limit && chunk.getBlockState(pos.move(0,1,0)).isAir()) height++;
		if (height == 0) return;
		// Keep the traveller's view clear while standing in the light.
		double dx = eye.x - stone.getX() - .5, dz = eye.z - stone.getZ() - .5;
		int start = dx*dx + dz*dz < 1 ? Math.max(0,(int)Math.ceil(eye.y - stone.getY())) : 0;
		if (start >= height) return;
		var pose = new PoseStack();
		pose.translate(stone.getX() - eye.x, stone.getY() + 1 - eye.y, stone.getZ() - eye.z);
		// These landmarks still guide travellers with screen effects disabled.
		float radius = (float)(.10 + .055 * scale);
		BeaconRenderer.submitBeaconBeam(pose, collector, BeaconRenderer.BEAM_LOCATION,
				1, (float)(time % 40), start, height - start, colour, radius, radius * 2);
	}

	// Fade distant debris before it silhouettes against the empty horizon, even at
	// long view distances. Leave boss, fluid and short visibility effects alone.
	static void whiteHorizon(LevelRenderState frame) {
		var camera = frame.cameraRenderState;
		var eye = camera.pos;
		double dial=Meridian.reach(eye.x,eye.z);
		if (dial>0 && eye.y>=StillSea.PLANE && camera.fogType==FogType.NONE) {
			var haze=camera.fogData;
			if (haze==null || haze.shouldCreateBossFog || haze.environmentalEnd<100) return;
			float blend=(float)(dial*FxAccessibility.effectScale(Minecraft.getInstance()));
			if (blend<=0) return;
			var sky=frame.skyRenderState;
			if (sky.skyColor!=null) sky.skyColor=blend==1?CLOCK_SKY:ARGB.srgbLerp(blend,sky.skyColor,CLOCK_SKY);
			sky.starBrightness*=1-blend;
			haze.environmentalStart=Math.min(haze.environmentalStart,288-188*blend);
			haze.environmentalEnd=Math.min(haze.environmentalEnd,384-172*blend);
			haze.color.x+=(1-haze.color.x)*blend;
			haze.color.y+=(.96f-haze.color.y)*blend;
			haze.color.z+=(.90f-haze.color.z)*blend;
			return;
		}
		if (eye.y >= 98 && camera.fogType == FogType.NONE) {
			dropMist(frame, eye);
			return;
		}
		double ash=com.powers.realm.worldgen.AshenGlass.weight(eye.x,eye.z);
		if (ash>0 && eye.y>=StillSea.PLANE && camera.fogType==FogType.NONE) {
			var mist=camera.fogData;
			if (mist==null || mist.shouldCreateBossFog || mist.environmentalEnd<60) return;
			float t=(float)(ash*Math.min(1,(98-eye.y)/17)*FxAccessibility.effectScale(Minecraft.getInstance()));
			if (t<=0) return;
			var sky=frame.skyRenderState;
			if (sky.skyColor!=null) sky.skyColor=t==1?ASH_SKY:ARGB.srgbLerp(t,sky.skyColor,ASH_SKY);
			// Keep the nearest hearth in view. Do not lift blindness, boss or fluid fog.
			mist.environmentalStart=Math.min(mist.environmentalStart,118-98*t);
			mist.environmentalEnd=Math.min(mist.environmentalEnd,288-216*t);
			mist.color.x+=(.032f-mist.color.x)*t;
			mist.color.y+=(.05f-mist.color.y)*t;
			mist.color.z+=(.075f-mist.color.z)*t;
			sky.starBrightness*=1-t;
			return;
		}
		double light = WhiteReach.light(eye.x, eye.z);
		if (light == 0 || eye.y < StillSea.PLANE || eye.y >= 98 || camera.fogType != FogType.NONE) return;
		var fog = camera.fogData;
		if (fog == null || fog.shouldCreateBossFog || fog.environmentalEnd < 76) return;
		float t = (float) (light * Math.min(1, (98 - eye.y) / 20) * FxAccessibility.effectScale(Minecraft.getInstance()));
		if (t <= 0) return;
		var sky = frame.skyRenderState;
		if (sky.skyColor != null) sky.skyColor = t == 1 ? REACH_SKY : ARGB.srgbLerp(t, sky.skyColor, REACH_SKY);
		sky.starBrightness *= 1 - t;
		fog.environmentalStart = Math.min(fog.environmentalStart, 91 - 47 * t);
		fog.environmentalEnd = Math.min(fog.environmentalEnd, 288 - 212 * t);
		fog.color.x += (.94f - fog.color.x) * t;
		fog.color.y += (.95f - fog.color.y) * t;
		fog.color.z += (.94f - fog.color.z) * t;
	}

	// A short fall through the cloud bank gives a fresh client time to stream the river.
	// Only a boat high over the plunge pool sees it. Never replace fluid or boss fog.
	private static void dropMist(LevelRenderState frame, Vec3 eye) {
		var lake = com.powers.realm.worldgen.CanopyRiver.SPLASH;
		if (Math.abs(eye.x - lake.getX()) > 16 || Math.abs(eye.z - lake.getZ()) > 16 || eye.y > 154) return;
		var mc = Minecraft.getInstance();
		var fog = frame.cameraRenderState.fogData;
		if (mc.player == null || mc.getCameraEntity() != mc.player
				|| !(mc.player.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.Boat)
				|| fog == null || fog.shouldCreateBossFog || fog.environmentalEnd < 76) return;
		float t = (float) (Math.clamp((eye.y - 98) / 36, 0, 1) * FxAccessibility.effectScale(mc));
		float opacity = t * t * (3 - 2 * t);
		fog.environmentalStart *= 1 - opacity;
		fog.environmentalEnd += (10 - fog.environmentalEnd) * opacity;
		fog.color.x += (.77f - fog.color.x) * opacity;
		fog.color.y += (.91f - fog.color.y) * opacity;
		fog.color.z += (.94f - fog.color.z) * opacity;
	}

	void draw(VertexConsumer out, Vec3 eye, double time, double scale) {
		// The drifting lines belong to the sky above the cities. Fade them out under their streets.
		if (this == BETWEEN) {
			scale *= Math.clamp((eye.y - 52) / 12., 0, 1);
			var yard=com.powers.realm.worldgen.RiverWorks.YARD;
			scale *= Math.clamp((Math.hypot(eye.x-yard.getX(),eye.z-yard.getZ())-206)/43,0,1);
			scale *= 1-Meridian.reach(eye.x,eye.z);
			scale *= 1-com.powers.realm.worldgen.ScarletWood.weight(eye.x,eye.z);
			scale *= 1-com.powers.realm.worldgen.UnionCity.weight(eye.x,eye.z);
			var refuge=com.powers.realm.worldgen.BuriedHub.CENTRE;
			double dx=eye.x-refuge.getX(),dz=eye.z-refuge.getZ();
			if (Math.abs(dx)<142 && Math.abs(dz)<142 && eye.y<196) {
				double beyond=(Math.sqrt(dx*dx+dz*dz)-113)/28;
				scale*=Math.clamp(Math.max(beyond,(eye.y-174)/22),0,1);
			}
		}
		if (scale <= 0) return;
		if (this == BETWEEN && eye.y >= StillSea.PLANE) {
			var lake = com.powers.realm.worldgen.CanopyRiver.SPLASH;
			double edge = Math.max(Math.abs(eye.x - lake.getX() + 25) - 93, Math.abs(eye.z - lake.getZ() + 68) - 115);
			scale *= Math.clamp(edge / 25, 0, 1);
			if (scale <= 0) return;
			double sea = StillSea.openWater(eye.x, eye.z);
			if (sea > 0) {
				double opacity = scale * sea * Math.clamp((98 - eye.y) / 20, 0, 1)
						* (1 - com.powers.realm.worldgen.AshenGlass.weight(eye.x,eye.z));
				if (opacity > .01) {
					float light = (float) WhiteReach.light(eye.x, eye.z);
					silvering(out, eye, opacity, scale >= .5 ? 32 : 16, light);
					fogBank(out, eye, time, opacity, false, light);
					if (scale >= .5) fogBank(out, eye, time, opacity, true, light);
				}
				scale *= 1 - sea;
				if (scale < .01) return;
			}
			if (sea < 1) {
				scale *= (1 - Math.max(BeyondMeadow.weight(eye.x, eye.z),BeaconIsland.weight(eye.x, eye.z)))
						* (1 - SeaTemple.weight(eye.x, eye.z)) * (1 - PinkGlen.weight(eye.x,eye.z))
						* (1 - FurnaceReach.weight(eye.x,eye.z)) * (1 - PineRing.weight(eye.x,eye.z))
						* (1 - StillwaterHollow.weight(eye.x,eye.z));
				if (scale < .01) return;
			}
		}
		int cx = (int) Math.floor(eye.x / 12), cz = (int) Math.floor(eye.z / 12);
		int cy = (int) Math.floor(eye.y / 24);
		for (int x = cx - 3; x <= cx + 3; x++) {
			for (int z = cz - 3; z <= cz + 3; z++) {
				int hash = x * 73428767 ^ z * 912931;
				hash = (hash ^ hash >>> 16) * 0x45d9f3b;
				double dx = x * 12 + 2 + (hash & 255) / 32.0 - eye.x;
				double dz = z * 12 + 2 + (hash >>> 8 & 255) / 32.0 - eye.z;
				double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance <= 3 || distance >= 35) continue;
				double fade = scale * Math.min(1, Math.min((distance - 3) / 6, (35 - distance) / 10));
				Vec3 across = new Vec3(-dz / distance, 0, dx / distance);
				for (int y = cy - 1; y <= cy + 1; y++) {
					int seed = hash ^ y * 506952113;
					double dy = y * 24 + 4 + (seed >>> 16 & 255) / 16.0 - eye.y;
					double alpha = fade * Math.clamp((24 - Math.abs(dy)) / 12, 0, 1);
					if (alpha < 0.01) continue;
					double phase = (seed >>> 24) * 0.19 + time * (this == DARK ? 0.004 : 0.008);
					Vec3 origin = new Vec3(dx, dy, dz);
					if (this == LIGHT || (seed & 3) != 0) veil(out, origin, across, phase, alpha);
					for (int j = 0; j < (scale < 0.5 ? 2 : 7); j++) {
						double t = phase + j * 2.4;
						double rise = Math.sin(t * 0.57) * 5;
						double offset = this == LIGHT ? rise * 0.32 : Math.sin(t) * 1.4;
						Vec3 p = origin.add(offset + Math.cos(t * 3), rise, Math.sin(t * 2));
						double size = (0.05 + 0.035 * Math.sin(t * 4)) * (this == BETWEEN ? 2 : 1);
						// Thin silver edges keep the black centre legible even against unlit stone.
						if (this == DARK) diamond(out, p, across, size * 1.35, rim, alpha * 105);
						else diamond(out, p, across, size * 2.6, body, alpha * 30);
						diamond(out, p, across, size, this == DARK ? body : rim, alpha * 185);
					}
				}
			}
		}
	}

	// The echo blocks otherwise read like a second sky. Shade only the underside of
	// the sheet, with a soft falloff inside the camera fog and no change to collision.
	private static void silvering(VertexConsumer out, Vec3 eye, double opacity, int sides, float light) {
		double y=StillSea.PLANE-.045-eye.y;
		Vec3 centre=new Vec3(0,y,0), far=new Vec3(47,y,0), near=new Vec3(12,y,0);
		int hue = ARGB.srgbLerp(light, 0x9bcbf0, 0xfff7e5);
		// At a grazing angle the sheet catches more sky. Directly below the
		// viewer, leave the reflected player and the lesson markers legible.
		int deep = ARGB.srgbLerp(light, 0x1d488a, 0xfff7e5);
		double centreAlpha = opacity * (98 + light * 20);
		double edge = opacity * (164 + light * 59);
		for (int i=1;i<=sides;i++) {
			double a=i*2*Math.PI/sides,x=Math.cos(a),z=Math.sin(a);
			Vec3 inner=new Vec3(x*12,y,z*12),outer=new Vec3(x*47,y,z*47);
			gradient(out, centre, near, inner, centre, deep, hue, centreAlpha, edge, edge, centreAlpha);
			quad(out,near,far,outer,inner,hue,edge,0,0,edge);
			far=outer;
			near=inner;
		}
	}

	// World-height mist, visible through the sheet as well as above it. Sample two
	// gentle waves in world space so the pale patches stay put as the camera turns.
	private static void fogBank(VertexConsumer out, Vec3 eye, double time, double opacity, boolean high, float light) {
		double radius = high ? 36 : 43;
		double height = StillSea.PLANE + (high ? 6.25 : 1.35) - eye.y;
		double density = opacity * (high ? 39 + light * 36 : 121 + light * 154);
		int hue = high ? ARGB.srgbLerp(light, 0xf1faff, 0xa5cdf6) : ARGB.srgbLerp(light, 0xdcefff, 0xfff9ec);
		var upper = new Vec3(0, high ? 2.4 + light * 16 : 5.6, 0);
		var lower = new Vec3(0, high ? -2 - light * 3 : -5 - light * 6, 0);
		Vec3 last = null;
		double previous = 0;
		for (int i = 0; i <= 16; i++) {
			double angle = i * (Math.PI / 8);
			double x = radius * Math.cos(angle), z = radius * Math.sin(angle);
			double wave = light == 1 ? 0 : (1 - light) * (
					.57 * Math.sin((eye.x + x) * .085 + (eye.z + z) * .04 + time * .0021)
					+ .43 * Math.cos((eye.x + x) * .03 - (eye.z + z) * .062 + time * .0016));
			double alpha = density * (.77 + wave * (high ? -.53 : .22));
			var point = new Vec3(x, height + wave * (high ? .52 : .24), z);
			if (last != null) {
				strip(out, last, point, upper, hue, previous, alpha, 0);
				strip(out, last, point, lower, hue, previous, alpha, 0);
			}
			last = point;
			previous = alpha;
		}
	}

	private void veil(VertexConsumer out, Vec3 origin, Vec3 across, double phase, double alpha) {
		int count = this == DARK ? 16 : 8;
		Vec3 last = null;
		double strength = 0;
		for (int i = 0; i <= count; i++) {
			double t = i / (double) count;
			double h = (t - 0.5) * (this == LIGHT ? 35 : 16);
			double wave = phase + t * 6;
			Vec3 p = switch (this) {
				case LIGHT -> origin.add(h * 0.32 + Math.sin(phase), h, h * 0.16);
				case DARK -> origin.add(1.3 * Math.sin(wave), h, 1.3 * Math.cos(wave));
				case BETWEEN -> origin.add(h, Math.sin(wave) * 0.65, h * 0.35);
			};
			double next = alpha * Math.sin(Math.PI * t);
			if (last != null) {
				Vec3 axis = this == BETWEEN ? new Vec3(0, 1, 0) : across;
				double width = this == LIGHT ? 2.6 : this == DARK ? 1.2 : 0.55;
				double density = this == DARK ? 108 : this == LIGHT ? 68 : 35;
				for (int side = -1; side <= 1; side += 2) {
					Vec3 edge = axis.scale(side * width);
					strip(out, last, p, edge, body, strength * density, next * density, 0);
				}
				Vec3 line = axis.scale(width * 0.26);
				double glint = this == DARK ? 28 : this == LIGHT ? 128 : 90;
				strip(out, last.add(line), p.add(line), axis.scale(this == DARK ? 0.068 : 0.046),
						rim, strength * glint, next * glint, 1);
			}
			strength = next;
			last = p;
		}
	}

	private static void strip(VertexConsumer out, Vec3 a, Vec3 b, Vec3 edge, int rgb, double start, double end, int flat) {
		quad(out, a, b, b.add(edge), a.add(edge), rgb, start, end, end * flat, start * flat);
	}

	private static void diamond(VertexConsumer out, Vec3 p, Vec3 axis, double size, int rgb, double alpha) {
		Vec3 side = axis.scale(size * 0.42);
		quad(out, p.add(0, size, 0), p.add(side), p.add(0, -size, 0), p.subtract(side),
				rgb, alpha * 0.25, alpha, alpha * 0.25, alpha);
	}

	private static void quad(VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb,
			double aa, double ab, double ac, double ad) {
		gradient(out, a, b, c, d, rgb, rgb, aa, ab, ac, ad);
	}

	private static void gradient(VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int inner, int outer,
			double aa, double ab, double ac, double ad) {
		point(out, a, inner, aa);
		point(out, b, outer, ab);
		point(out, c, outer, ac);
		point(out, d, inner, ad);
		point(out, d, inner, ad);
		point(out, c, outer, ac);
		point(out, b, outer, ab);
		point(out, a, inner, aa);
	}

	private static void point(VertexConsumer out, Vec3 p, int color, double alpha) {
		out.addVertex((float) p.x, (float) p.y, (float) p.z).setColor(color | (int) alpha << 24);
	}
}
