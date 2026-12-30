package com.powers.fx;

import com.powers.config.PowersConfigLoader;
import com.powers.diagnostics.ServerRuntimeMetrics;
import com.powers.network.FxPayloadBatch;
import com.powers.network.MagicFxPackets;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/** Budgeted, recipient-indexed transport for compact server-authored visual cues. */
final class ServerFxTransport {
	private static final int VIEWER_LIMIT = 128;
	private static final double BURST_RANGE = 128.0;
	private static final double MAX_SEMANTIC_RANGE = FxLodScope.EVENT_SCALE.maximumRange();
	private static final Map<MinecraftServer, ViewerParticleBudget> BUDGETS = new WeakHashMap<>();
	private static final Map<MinecraftServer, AstralBudget> ASTRAL_BUDGETS = new WeakHashMap<>();
	private static final Map<ServerLevel, CachedViewers> VIEWERS = new WeakHashMap<>();
	private static final Map<MinecraftServer, AdaptiveState> ADAPTIVE = new WeakHashMap<>();
	private static final Map<MinecraftServer, LodCounters> LOD_METRICS = new WeakHashMap<>();

	private record CachedViewers(long tick, ViewerSpatialIndex<ServerPlayer> index) {
	}
	private record AdaptiveState(AdaptiveFxBudget budget, long tick, double scale) { }
	private static final class LodCounters {
		private long nearDeliveries;
		private long midDeliveries;
		private long farDeliveries;
		private long nearSamples;
		private long midSamples;
		private long farSamples;
		private long nearAudio;
		private long midAudio;
		private long farAudio;

		private void record(FxLodTier tier, int samples) {
			switch (tier) {
				case NEAR -> { nearDeliveries++; nearSamples += samples; }
				case MID -> { midDeliveries++; midSamples += samples; }
				case FAR -> { farDeliveries++; farSamples += samples; }
				case HIDDEN -> { }
			}
		}

		private PowerFx.LodSnapshot snapshot() {
			return new PowerFx.LodSnapshot(nearDeliveries, midDeliveries, farDeliveries,
					nearSamples, midSamples, farSamples, nearAudio, midAudio, farAudio);
		}

	}

	private ServerFxTransport() {
	}

	static void sighting(ServerPlayer viewer, Vec3 at) {
		ServerLevel level = viewer.level();
		long tick = level.getServer().getTickCount();
		double distance = viewer.getEyePosition().distanceToSqr(at);
		if (distance < 1 || distance > 64 * 64) return;
		int count = budget(level).claim(tick, viewer.getUUID(), viewer.getId(), 5, distance);
		if (count <= 0) return;
		ServerRuntimeMetrics.recordParticles(level.getServer(), tick, count);
		// Vanilla culls from the centre of the viewer's block on the server
		// and the camera on the client. Keep this a budgeted, private mark.
		boolean distant = distance >= 32 * 32 || !viewer.blockPosition().closerToCenterThan(at, 32);
		level.sendParticles(viewer, PowerFx.dust(CastPalette.INK, 1.35F), distant, false,
				at.x, at.y, at.z, count, .07, .09, .07, 0);
	}

	static void burst(ServerLevel level, Vec3 position, ParticleOptions particle,
			int count, double spread, double speed, boolean protectFirstPerson) {
		if (count <= 0) return;
		if (CastPalette.corrupted()) {
			if (particle instanceof net.minecraft.core.particles.DustParticleOptions dust) {
				particle = PowerFx.dust(CastPalette.THORN, dust.getScale());
			} else if (particle == com.powers.PowersParticles.MOTE || particle == com.powers.PowersParticles.SPARK
					|| particle == com.powers.PowersParticles.RIBBON) {
				particle = com.powers.PowersParticles.ECLIPSE;
			}
		}
		ViewerParticleBudget budget = budget(level);
		long tick = level.getServer().getTickCount();
		if (budget.exhausted(tick)) return;
		int adaptiveCount = AdaptiveFxBudget.scaleCount(count, adaptiveScale(level), 1);
		for (ServerPlayer viewer : nearby(level, position, BURST_RANGE)) {
			if (budget.exhausted(tick)) break;
			Vec3 eye = viewer.getEyePosition();
			double distanceSquared = eye.distanceToSqr(position);
			Vec3 offset = position.subtract(eye);
			double viewDot = offset.lengthSqr() < 1.0E-8 ? 1.0
					: viewer.getLookAngle().dot(offset.normalize());
			int requested = protectFirstPerson
					? ParticleBudget.viewerCount(adaptiveCount, distanceSquared, viewDot) : adaptiveCount;
			int granted = budget.claim(tick, viewer.getUUID(), viewer.getId(),
					requested, distanceSquared);
			if (granted <= 0) continue;
			ServerRuntimeMetrics.recordParticles(level.getServer(), tick, granted);
			level.sendParticles(viewer, particle, false, false, position.x, position.y, position.z,
					granted, spread, spread, spread, speed);
		}
	}

	static void beam(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle, int steps) {
		beam(level, from, to, particle, steps, FxLodScope.LOCAL);
	}

	static void eventBeam(ServerLevel level, Vec3 from, Vec3 to,
			ParticleOptions particle, int steps) {
		beam(level, from, to, particle, steps, FxLodScope.EVENT_SCALE);
	}

	private static void beam(ServerLevel level, Vec3 from, Vec3 to,
			ParticleOptions particle, int steps, FxLodScope scope) {
		if (steps <= 0 || !finite(from) || !finite(to)) return;
		BeamFxStyle style = CastPalette.corrupted() ? BeamFxStyle.COLORED : BeamFxStyle.from(particle);
		int color = CastPalette.corrupted()
				? CastPalette.DARK : BeamFxStyle.color(particle);
		long eventId = Integer.toUnsignedLong(Objects.hash((long) level.getServer().getTickCount(), from, to, style, color));
		dispatchBeam(level, from, to, steps, scope, style, color, eventId, null);
	}

	static void heatVision(ServerLevel level, ServerPlayer owner, Vec3 to, int age, boolean mending) {
		Vec3 from = owner.getEyePosition();
		if (!finite(from) || !finite(to)) return;
		int tint = HeatVision.tint(CastPalette.corrupted(), mending);
		long id = HeatVision.eventId(owner.getId(), level.getServer().getTickCount(), age);
		dispatchBeam(level, from, to, 6, FxLodScope.LOCAL, BeamFxStyle.HEAT_VISION, tint, id, owner);
	}

	private static void dispatchBeam(ServerLevel level, Vec3 from, Vec3 to, int steps, FxLodScope scope,
			BeamFxStyle style, int color, long eventId, ServerPlayer channelOwner) {
		int requested = AdaptiveFxBudget.scaleCount(Math.min(64, steps), adaptiveScale(level), 4);
		if (scope != FxLodScope.LOCAL) requested = Math.max(FxShapeFamily.BEAM.minimumSamples(), requested);
		Vec3 midpoint = from.add(to).scale(0.5);
		ViewerParticleBudget budget = budget(level);
		long tick = level.getServer().getTickCount();
		if (channelOwner == null && budget.exhausted(tick)) return;
		FxPayloadBatch.Beam payloads = FxPayloadBatch.beam(eventId, style,
				from.x, from.y, from.z, to.x, to.y, to.z, color);
		// The owner's eye geometry and looping sound share one renewal. Its client emits
		// no particles for this cue. Nearby observers still draw from the shared budget.
		if (channelOwner != null) {
			if (channelOwner.level() == level && !channelOwner.isRemoved())
				MagicFxPackets.sendBeam(channelOwner, payloads.forCount(1, true));
			if (budget.exhausted(tick)) return;
		}
		for (ServerPlayer viewer : nearby(level, midpoint, scope.maximumRange())) {
			if (viewer == channelOwner) continue;
			if (budget.exhausted(tick)) break;
			int granted = claim(budget, tick, viewer, midpoint, requested,
					scope, FxShapeFamily.BEAM);
			if (granted <= 0) continue;
			ServerRuntimeMetrics.recordParticles(level.getServer(), tick, granted);
			boolean override = Math.max(viewer.getEyePosition().distanceToSqr(from),
					viewer.getEyePosition().distanceToSqr(to)) > 32.0 * 32.0;
			MagicFxPackets.sendBeam(viewer, payloads.forCount(granted, override));
		}
	}

	// Charts are client geometry. Budget individual cues instead of spending the
	// particle pool, which can already be exhausted by a ritual's impact effects.
	static final class AstralBudget {
		private final ViewerParticleBudget renewals = new ViewerParticleBudget(256, 2, 128.0);
		private final ViewerParticleBudget releases = new ViewerParticleBudget(512, 4, 128.0);

		boolean claim(long tick, java.util.UUID viewer, int sessionId, AstralSign sign,
				boolean channel, double distanceSquared) {
			if (distanceSquared > sign.viewRange() * sign.viewRange()) return false;
			return (channel ? renewals : releases).claim(tick, viewer, sessionId, 1, distanceSquared) == 1;
		}
	}

	static void astral(ServerLevel level, Vec3 center, AstralSign sign, boolean channel,
			boolean dark, double radius, int color) {
		if (!finite(center)) return;
		MinecraftServer server = level.getServer();
		long tick = server.getTickCount();
		AstralBudget budget = ASTRAL_BUDGETS.computeIfAbsent(server, ignored -> new AstralBudget());
		double phase = sign.phase(dark);
		long id = Integer.toUnsignedLong(Objects.hash(tick, center, phase, channel));
		FxPayloadBatch.Shape payloads = FxPayloadBatch.shape(id, ShapeFxKind.ASTRAL,
				center.x, center.y, center.z, radius, channel ? -2.6 : 3.4, color, phase);
		int detail = AdaptiveFxBudget.scaleCount(channel ? 14 : 18, adaptiveScale(level), 6);
		for (ServerPlayer viewer : nearby(level, center, sign.viewRange())) {
			double distanceSquared = viewer.getEyePosition().distanceToSqr(center);
			if (!budget.claim(tick, viewer.getUUID(), viewer.getId(), sign, channel, distanceSquared)) continue;
			boolean distant = distanceSquared > 48.0 * 48.0;
			MagicFxPackets.sendShape(viewer, payloads.forCount(distant ? 6 : detail, distant));
		}
	}

	static void shape(ServerLevel level, Vec3 center, double radius, double height,
			int rgb, int points, double phase, ShapeFxKind kind) {
		shape(level, center, radius, height, rgb, points, phase, kind, FxLodScope.LOCAL);
	}

	static void eventShape(ServerLevel level, Vec3 center, double radius, double height,
			int rgb, int points, double phase, ShapeFxKind kind) {
		shape(level, center, radius, height, rgb, points, phase, kind, FxLodScope.EVENT_SCALE);
	}

	private static void shape(ServerLevel level, Vec3 center, double radius, double height,
			int rgb, int points, double phase, ShapeFxKind kind, FxLodScope scope) {
		rgb = CastPalette.shape(kind, rgb);
		int requested = kind.requestedParticles(points);
		if (requested <= 0 || !finite(center) || !Double.isFinite(radius)
				|| !Double.isFinite(height) || !Double.isFinite(phase)) return;
		requested = AdaptiveFxBudget.scaleCount(requested, adaptiveScale(level), 6);
		ViewerParticleBudget budget = budget(level);
		long tick = level.getServer().getTickCount();
		boolean essential = kind == ShapeFxKind.WARD || kind == ShapeFxKind.WARD_BREAK;
		if (!essential && budget.exhausted(tick)) return;
		long eventId = Integer.toUnsignedLong(Objects.hash(tick, center, radius,
				height, rgb, phase, kind));
		FxPayloadBatch.Shape payloads = FxPayloadBatch.shape(eventId, kind,
				center.x, center.y, center.z, radius, height, rgb, phase);
		FxShapeFamily family = switch (kind) {
			case RING, WARD, WARD_HIT, WARD_BREAK -> FxShapeFamily.RING;
			case RUNE, ASTRAL -> FxShapeFamily.RUNE;
			case SPIRAL, DARKNESS_AURA, DEPARTURE, ARRIVAL -> FxShapeFamily.SPIRAL;
		};
		if (scope != FxLodScope.LOCAL) requested = Math.max(family.minimumSamples(), requested);
		for (ServerPlayer viewer : nearby(level, center, scope.maximumRange())) {
			if (!essential && budget.exhausted(tick)) break;
			// Ward renewals carry entity state, not particles. A crowded spell must
			// never exhaust the owner's membrane or swallow a shatter notification.
			if (kind == ShapeFxKind.WARD && viewer.distanceToSqr(center) <= 64 * 64) {
				MagicFxPackets.sendShape(viewer, payloads.forCount(1, false));
				continue;
			}
			int granted = claim(budget, tick, viewer, center, requested, scope, family);
			if (granted <= 0 && kind == ShapeFxKind.WARD_BREAK) {
				MagicFxPackets.sendShape(viewer, payloads.forCount(1, false));
			}
			if (granted <= 0) continue;
			ServerRuntimeMetrics.recordParticles(level.getServer(), tick, granted);
			double centerDistance = viewer.getEyePosition().distanceTo(center);
			boolean override = requiresDistanceOverride(centerDistance, radius, height);
			MagicFxPackets.sendShape(viewer, payloads.forCount(granted, override));
		}
	}

	static boolean requiresDistanceOverride(double centerDistance, double radius, double height) {
		if (!Double.isFinite(centerDistance) || !Double.isFinite(radius) || !Double.isFinite(height)) {
			return true;
		}
		return centerDistance + Math.hypot(radius, height) > 32.0;
	}

	static void clear() {
		BUDGETS.clear();
		ASTRAL_BUDGETS.clear();
		VIEWERS.clear();
		ADAPTIVE.clear();
		LOD_METRICS.clear();
	}

	static void resetLodMetrics(MinecraftServer server) {
		LOD_METRICS.remove(server);
		// Fabric's parallel GameTests reuse one mock-player UUID. Clear only that
		// server's ephemeral allowance so another test cannot consume this proof's budget.
		BUDGETS.remove(server);
		ASTRAL_BUDGETS.remove(server);
	}

	static PowerFx.LodSnapshot lodSnapshot(MinecraftServer server) {
		LodCounters counters = LOD_METRICS.get(server);
		return counters == null ? new PowerFx.LodSnapshot(0, 0, 0, 0, 0, 0, 0, 0, 0)
				: counters.snapshot();
	}

	private static int claim(ViewerParticleBudget budget, long tick, ServerPlayer viewer,
			Vec3 position, int requested, FxLodScope scope, FxShapeFamily family) {
		double distanceSquared = viewer.getEyePosition().distanceToSqr(position);
		var lod = FxLodPolicy.decide(Math.sqrt(distanceSquared), requested, scope, family);
		if (!lod.visible()) return 0;
		int granted = budget.claim(tick, viewer.getUUID(), viewer.getId(),
				ParticleBudget.viewerCount(lod.particleCount(), distanceSquared), distanceSquared);
		if (granted > 0) LOD_METRICS.computeIfAbsent(viewer.level().getServer(),
				ignored -> new LodCounters()).record(lod.tier(), granted);
		return granted;
	}

	private static ViewerParticleBudget budget(ServerLevel level) {
		int serverLimit = PowersConfigLoader.get().maxParticlesPerTick();
		int viewerLimit = Math.min(VIEWER_LIMIT, Math.max(1, serverLimit));
		ViewerParticleBudget budget = BUDGETS.get(level.getServer());
		if (budget == null || budget.serverLimit() != serverLimit
				|| budget.viewerLimit() != viewerLimit) {
			budget = new ViewerParticleBudget(serverLimit, viewerLimit, MAX_SEMANTIC_RANGE);
			BUDGETS.put(level.getServer(), budget);
		}
		return budget;
	}

	private static List<ServerPlayer> nearby(ServerLevel level, Vec3 center, double range) {
		long tick = level.getServer().getTickCount();
		CachedViewers cached = VIEWERS.get(level);
		if (cached == null || cached.tick() != tick) {
			ViewerSpatialIndex<ServerPlayer> index = new ViewerSpatialIndex<>(16);
			for (ServerPlayer player : level.players()) index.put(player, player.getX(), player.getZ());
			cached = new CachedViewers(tick, index);
			VIEWERS.put(level, cached);
		}
		return cached.index().nearby(center.x, center.z, range);
	}

	private static boolean finite(Vec3 point) {
		return Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z);
	}

	private static double adaptiveScale(ServerLevel level) {
		MinecraftServer server = level.getServer();
		long tick = server.getTickCount();
		AdaptiveState state = ADAPTIVE.get(server);
		if (state != null && state.tick() == tick) return state.scale();
		AdaptiveFxBudget controller = state == null ? new AdaptiveFxBudget(100) : state.budget();
		double mspt = server.getAverageTickTimeNanos() / 1_000_000.0;
		double scale = controller.update(mspt);
		ADAPTIVE.put(server, new AdaptiveState(controller, tick, scale));
		return scale;
	}
}
