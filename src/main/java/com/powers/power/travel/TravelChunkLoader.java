package com.powers.power.travel;

import com.powers.PowersMod;
import com.powers.util.LoadedChunks;
import com.powers.util.ScheduledTaskQueue;
import com.powers.util.ServerCallbackGate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/** Requests one destination per player with bounded readiness and exact ticket cleanup. */
public final class TravelChunkLoader {
	public static final int MAX_FOLLOWUP_TICKS = 60;
	public static final Budget DEFAULT_BUDGET = new Budget(80, 200);
	private static final Budget KINGDOM_BUDGET = new Budget(140, DEFAULT_BUDGET.ticketTicks());
	private static final int TICKET_RADIUS = 1;
	private static final int MAX_ACTIVE_TICKETS = 64;
	private static final int MAX_ACTIVE_PER_DIMENSION = 24;
	private static final Map<UUID, Pending> PENDING = new HashMap<>();
	private static final Map<UUID, Lease> READY_LEASES = new HashMap<>();
	private static String lastRefusal = "none";

	/* Keep Minecraft's bootstrapped TicketType lazy so pure policy tests can load this utility safely. */
	private static final class TicketHolder {
		private static final TicketType TRAVEL = new TicketType(
				DEFAULT_BUDGET.ticketTicks(), TicketType.FLAG_LOADING);
	}

	public enum Resolution { READY, TIMEOUT, REPLACED, CANCELLED }

	/** Completion re-enters through the active server and stable owner identity. */
	@FunctionalInterface
	public interface ResolutionCallback {
		void run(MinecraftServer server, UUID owner);
	}

	/** Pure exact-once state shared by future, timeout, replacement, and disconnect paths. */
	public static final class RequestState {
		private final AtomicReference<Resolution> resolution = new AtomicReference<>();

		public boolean resolve(Resolution outcome) {
			return resolution.compareAndSet(null, Objects.requireNonNull(outcome, "outcome"));
		}

		public Resolution resolution() {
			return resolution.get();
		}
	}

	/** Server-tick bounds for one load request and its later teleport animation. */
	public record Budget(int waitTicks, int ticketTicks) {
		public Budget {
			if (waitTicks < 1 || ticketTicks < waitTicks + MAX_FOLLOWUP_TICKS) {
				throw new IllegalArgumentException("Travel tickets must cover loading and follow-up travel");
			}
		}

		public boolean readyInTime(long startedAt, long readyAt) {
			return readyAt >= startedAt && readyAt - startedAt <= waitTicks;
		}
	}

	private static final class Pending {
		private final UUID owner;
		private final ResourceKey<Level> dimension;
		private final BlockPos destination;
		private final ChunkPos chunk;
		private final long startedAt;
		private final String reason;
		private final ResolutionCallback ready;
		private final ResolutionCallback failed;
		private final long epoch;
		private final RequestState state = new RequestState();
		private ScheduledTaskQueue.TaskToken timeoutToken;

		private Pending(UUID owner, ServerLevel level, BlockPos destination,
				long startedAt, String reason, ResolutionCallback ready,
				ResolutionCallback failed, long epoch) {
			this.owner = owner;
			this.dimension = level.dimension();
			this.destination = destination.immutable();
			this.chunk = ChunkPos.containing(destination);
			this.startedAt = startedAt;
			this.reason = reason;
			this.ready = ready;
			this.failed = failed;
			this.epoch = epoch;
		}
	}

	private record Lease(UUID owner, ResourceKey<Level> dimension, ChunkPos chunk, String reason,
			long deadline, ScheduledTaskQueue.TaskToken releaseToken) {
	}

	public record TicketDiagnostic(UUID owner, String dimension, String reason,
			long deadline, String state) { }

	public record Diagnostics(int active, int limit, int perDimensionLimit,
			String lastRefusal, java.util.List<TicketDiagnostic> tickets) { }

	// A new city can still be building when the ordinary four-second deadline arrives.
	// Keep the same ticket lifetime, follow-up allowance and admission limits.
	static Budget budget(String reason) {
		return "kingdom_passage".equals(reason) ? KINGDOM_BUDGET : DEFAULT_BUDGET;
	}

	private TravelChunkLoader() {
	}

	/** Starts or replaces the sole pending destination load owned by a player UUID. */
	public static boolean request(UUID owner, ServerLevel level, BlockPos destination,
			ResolutionCallback ready, ResolutionCallback timedOut) {
		return request(owner, level, destination, "travel", ready, timedOut);
	}

	/** Starts a bounded request with an operator-visible, non-sensitive reason. */
	public static boolean request(UUID owner, ServerLevel level, BlockPos destination,
			String reason, ResolutionCallback ready, ResolutionCallback timedOut) {
		Objects.requireNonNull(owner, "owner");
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(destination, "destination");
		Objects.requireNonNull(ready, "ready");
		Objects.requireNonNull(timedOut, "timedOut");
		MinecraftServer server = level.getServer();
		if (server == null) return false;
		long epoch = ServerCallbackGate.capture(server);
		boolean replacing = busy(owner);
		int active = pendingRequestCount();
		int inDimension = activeInDimension(level);
		if (!mayAdmit(active, inDimension, replacing)) {
			lastRefusal = "backpressure owner=" + owner + "; dimension="
					+ level.dimension().identifier() + "; reason=" + safeReason(reason);
			timedOut.run(server, owner);
			return false;
		}
		releaseLease(server, owner);
		Pending previous = PENDING.get(owner);
		if (previous != null) settle(server, previous, Resolution.REPLACED);
		Pending pending = new Pending(owner, level, destination, server.getTickCount(),
				safeReason(reason), ready, timedOut, epoch);
		PENDING.put(owner, pending);
		pending.timeoutToken = PowersMod.scheduleDelayed(server, budget(pending.reason).waitTicks() + 1,
				owner, level.dimension(), owner, "travel_timeout",
				(current, task) -> settleByOwner(current, task.subjectId(), Resolution.TIMEOUT));
		if (!pending.timeoutToken.accepted()) {
			settle(server, pending, Resolution.TIMEOUT);
			return false;
		}
		if (LoadedChunks.contains(level, destination)) {
			level.getChunkSource().addTicketWithRadius(TicketHolder.TRAVEL, pending.chunk, TICKET_RADIUS);
			settle(server, pending, Resolution.READY);
			return true;
		}
		RequestState request = pending.state;
		try {
			level.getChunkSource().addTicketAndLoadWithRadius(TicketHolder.TRAVEL, pending.chunk, TICKET_RADIUS)
					.whenComplete((ignored, error) -> finishAsync(owner, epoch, request, error == null));
		} catch (RuntimeException error) {
			settle(server, pending, Resolution.TIMEOUT);
			return false;
		}
		return true;
	}

	/** Includes the follow-up lease used during realm body creation. */
	public static boolean owns(UUID owner, String reason) {
		var load = PENDING.get(owner);
		var lease = READY_LEASES.get(owner);
		return load != null && reason.equals(load.reason) || lease != null && reason.equals(lease.reason());
	}

	/** A second step on the same route may replace its own arrival ticket, never a pending journey. */
	public static boolean canContinue(UUID owner,String reason) {
		var lease=READY_LEASES.get(owner);
		return !PENDING.containsKey(owner) && (lease==null || lease.reason().equals(reason));
	}

	public static boolean busy(UUID owner) {
		return PENDING.containsKey(owner) || READY_LEASES.containsKey(owner);
	}

	/** Cancels one player's pending load on disconnect or lifecycle invalidation. */
	public static boolean cancel(MinecraftServer server, UUID owner) {
		Pending pending = PENDING.get(owner);
		boolean cancelled = pending != null && settle(server, pending, Resolution.CANCELLED);
		boolean leased = READY_LEASES.containsKey(owner);
		if (leased) releaseLease(server, owner);
		return cancelled || leased;
	}

	/** Releases all live tickets at server shutdown. */
	public static void clear(MinecraftServer server) {
		for (Pending pending : new ArrayList<>(PENDING.values())) {
			settle(server, pending, Resolution.CANCELLED);
		}
		PENDING.clear();
		for (UUID owner : new ArrayList<>(READY_LEASES.keySet())) releaseLease(server, owner);
		READY_LEASES.clear();
		lastRefusal = "none";
	}

	/** Number of bounded, temporary destination-loading tickets. */
	public static int pendingRequestCount() {
		return PENDING.size() + READY_LEASES.size();
	}

	static boolean mayAdmit(int active, int inDimension, boolean replacing) {
		return replacing || active < MAX_ACTIVE_TICKETS && inDimension < MAX_ACTIVE_PER_DIMENSION;
	}

	static String safeReason(String reason) {
		String safe = reason == null ? "" : reason.codePoints()
				.filter(codePoint -> !Character.isISOControl(codePoint))
				.limit(48).collect(StringBuilder::new, StringBuilder::appendCodePoint,
						StringBuilder::append).toString().trim();
		return safe.isEmpty() ? "unknown" : safe;
	}

	/** Exact owner/reason/deadline snapshot for {@code /powers diagnose}. */
	public static Diagnostics diagnostics() {
		java.util.List<TicketDiagnostic> tickets = new java.util.ArrayList<>();
		for (Pending pending : PENDING.values()) tickets.add(new TicketDiagnostic(pending.owner,
				pending.dimension.identifier().toString(), pending.reason,
				pending.startedAt + budget(pending.reason).waitTicks(), "loading"));
		for (Lease lease : READY_LEASES.values()) tickets.add(new TicketDiagnostic(lease.owner(),
				lease.dimension().identifier().toString(), lease.reason(), lease.deadline(), "ready"));
		tickets.sort(java.util.Comparator.comparing(value -> value.owner().toString()));
		return new Diagnostics(tickets.size(), MAX_ACTIVE_TICKETS, MAX_ACTIVE_PER_DIMENSION,
				lastRefusal, java.util.List.copyOf(tickets));
	}

	/** Ready destinations retain their ticket while delayed storms and body creation finish. */
	static int releaseDelayTicks(Resolution resolution) {
		return resolution == Resolution.READY ? MAX_FOLLOWUP_TICKS : 0;
	}

	private static boolean settle(MinecraftServer server, Pending pending, Resolution resolution) {
		if (!pending.state.resolve(resolution)) return false;
		PENDING.remove(pending.owner, pending);
		if (pending.timeoutToken != null) pending.timeoutToken.cancel();
		if (resolution == Resolution.READY) {
			int delay = releaseDelayTicks(resolution);
			ScheduledTaskQueue.TaskToken token = PowersMod.scheduleDelayed(
					server, delay, pending.owner, pending.dimension, pending.owner,
					"travel_ticket_release",
					(current, task) -> releaseLease(current, task.subjectId()));
			if (token.accepted()) {
				READY_LEASES.put(pending.owner,
						new Lease(pending.owner, pending.dimension, pending.chunk, pending.reason,
								server.getTickCount() + delay, token));
			} else {
				removeTicket(server, pending.dimension, pending.chunk);
			}
			pending.ready.run(server, pending.owner);
		} else {
			removeTicket(server, pending.dimension, pending.chunk);
			pending.failed.run(server, pending.owner);
		}
		return true;
	}

	private static void releaseLease(MinecraftServer server, UUID owner) {
		Lease lease = READY_LEASES.remove(owner);
		if (lease == null) return;
		lease.releaseToken().cancel();
		removeTicket(server, lease.dimension(), lease.chunk());
	}

	private static void removeTicket(MinecraftServer server, ResourceKey<Level> dimension, ChunkPos chunk) {
		// Minecraft coalesces equal type/radius tickets. A member of a party can
		// leave early while somebody else is still waiting for that same chunk.
		// Both bounded maps already exclude the request being released.
		for (Lease other : READY_LEASES.values()) {
			if (other.dimension().equals(dimension) && other.chunk().equals(chunk)) return;
		}
		for (Pending other : PENDING.values()) {
			if (other.dimension.equals(dimension) && other.chunk.equals(chunk)) return;
		}
		ServerLevel level = server.getLevel(dimension);
		if (level != null) level.getChunkSource().removeTicketWithRadius(
				TicketHolder.TRAVEL, chunk, TICKET_RADIUS);
	}

	private static int activeInDimension(ServerLevel level) {
		int count = 0;
		for (Pending pending : PENDING.values()) if (pending.dimension.equals(level.dimension())) count++;
		for (Lease lease : READY_LEASES.values()) if (lease.dimension().equals(level.dimension())) count++;
		return count;
	}

	static boolean ownsCompletion(long epoch, RequestState current, long callbackEpoch, RequestState callback) {
		return epoch == callbackEpoch && current == callback && current.resolution() == null;
	}

	private static void finishAsync(UUID owner, long epoch, RequestState request, boolean futureSucceeded) {
		ServerCallbackGate.execute(epoch, server -> {
			Pending pending = PENDING.get(owner);
			if (pending == null || !ownsCompletion(pending.epoch, pending.state, epoch, request)) return;
			ServerLevel level = server.getLevel(pending.dimension);
			boolean loaded = futureSucceeded && level != null && budget(pending.reason).readyInTime(
					pending.startedAt, server.getTickCount())
					&& LoadedChunks.contains(level, pending.destination);
			settle(server, pending, loaded ? Resolution.READY : Resolution.TIMEOUT);
		});
	}

	private static void settleByOwner(MinecraftServer server, UUID owner, Resolution resolution) {
		Pending pending = PENDING.get(owner);
		if (pending != null) settle(server, pending, resolution);
	}
}
