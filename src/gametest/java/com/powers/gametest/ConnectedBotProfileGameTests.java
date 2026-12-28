package com.powers.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import java.util.UUID;
import com.powers.magic.runtime.MagicRayCollisionRuntime;
import com.powers.magic.runtime.MagicRuntime;
import com.powers.performance.ServerTickProfiler;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.Power;
import com.powers.power.PowerAbilityRuntime;
import com.powers.power.PowerRegistry;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Manual, wall-clock performance acceptance with real embedded connections and JFR output. */
public final class ConnectedBotProfileGameTests {
	private static final int PROFILE_TICKS = 36_000;
	private static final int PHASE_GAP = 10;
	private static final List<String> PROFILE_ACTIONS = List.of(
			"lightning_strike", "energy_beam", "thunderclap");

	public ConnectedBotProfileGameTests() {
	}

	/** All ordered input pairs, including the second click on the same ability. */
	@GameTest(maxTicks = 1500, padding = 64)
	public void orderedInnatePairsSurviveDisconnect(GameTestHelper helper) {
		InnatePairSweep.start(helper, false);
	}

	/** Repeat with enough headroom and health for follow-ups after a damaging first hit. */
	@GameTest(maxTicks = 1500, padding = 64)
	public void durableTargetPairsSurviveDisconnect(GameTestHelper helper) {
		InnatePairSweep.start(helper, true);
	}

	@GameTest(maxTicks = 300, padding = 64)
	public void allInnatesShareOneServerTick(GameTestHelper helper) {
		InnatePairSweep.simultaneous(helper);
	}

	@GameTest(manualOnly = false, maxTicks = PROFILE_TICKS * 3 + PHASE_GAP * 3, padding = 64)
	@SuppressWarnings("removal")
	public void connectedTenFiftyAndHundredPlayerProfiles(GameTestHelper helper) {
		int profileTicks = requestedTicks();
		List<Integer> populations = requestedPopulations();
		int burst = Integer.getInteger("powers.profile.burst", 1);
		boolean saturation = Boolean.getBoolean("powers.profile.saturation");
		if (burst < 1 || burst > Math.min(50, populations.getFirst())) {
			throw new IllegalArgumentException("Burst must be 1–50 and cannot exceed the player count");
		}
		int beamTicks = Integer.getInteger("powers.profile.beamTicks", 0);
		if (beamTicks < 0 || beamTicks > 100 || beamTicks > 0 && beamTicks >= 2 * (populations.getFirst() / burst)) {
			throw new IllegalArgumentException("Release must precede the same bot’s next cast and be within 0–100 ticks");
		}
		List<ServerPlayer> bots = new ArrayList<>(populations.getLast());
		int[] attempts = new int[populations.size()];
		int[] successes = new int[populations.size()];
		int[][] rejected = new int[populations.size()][PROFILE_ACTIONS.size()];
		helper.onEachTick(() -> exerciseCombatWorkload(helper, populations, bots,
				attempts, successes, rejected, burst, beamTicks, saturation));
		for (int phase = 0; phase < populations.size(); phase++) {
			int expected = populations.get(phase);
			int phaseIndex = phase;
			long startTick = (long) phase * (profileTicks + PHASE_GAP);
			helper.runAtTickTime(startTick, () -> {
				connectUntil(helper, bots, expected);
				helper.assertTrue(helper.getLevel().getServer().getPlayerCount() >= expected,
						"Could not establish " + expected + " embedded player connections");
				helper.assertTrue(ServerTickProfiler.start(helper.getLevel().getServer(), expected,
						profileTicks, profileLabel(expected, profileTicks, burst, beamTicks), true),
						"A previous profiling phase was still active");
			});
			helper.runAtTickTime(startTick + profileTicks + 1L, () -> {
				helper.assertFalse(ServerTickProfiler.status(
						helper.getLevel().getServer()).active(),
						"The " + expected + "-player profile did not publish");
				helper.assertTrue(helper.getLevel().getServer().getPlayerCount() == expected,
						"Embedded players disconnected during the profile");
				int capped = saturation ? rejected[phaseIndex][PROFILE_ACTIONS.indexOf("energy_beam")] : 0;
				com.powers.PowersMod.LOGGER.info("POWERS_BURST players={} attempted={} accepted={} capped_beams={} rejected={} {}",
						expected, attempts[phaseIndex], successes[phaseIndex], capped, PROFILE_ACTIONS,
						java.util.Arrays.toString(rejected[phaseIndex]));
				helper.assertTrue(!saturation || capped > 0, "Saturation scenario never reached the beam limit");
				helper.assertTrue(attempts[phaseIndex] >= (profileTicks / 2 - 1) * burst
								&& successes[phaseIndex] + capped == attempts[phaseIndex],
						"Completed " + successes[phaseIndex] + "/" + attempts[phaseIndex]
								+ " casts in the " + expected + "-player phase, rejected " + PROFILE_ACTIONS
								+ " = " + java.util.Arrays.toString(rejected[phaseIndex]));
			});
		}
		// Leave while the final casts are still running. Verify the real leave hooks
		// before the test server shuts down and wipes all remaining runtime state.
		helper.runAtTickTime((long) populations.size() * (profileTicks + PHASE_GAP) - 7L, () -> {
			var beam = PowerRegistry.get("energy_beam").ability();
			long activeBefore = bots.stream().filter(beam::isSelectionAction).count();
			var reason = new DisconnectionDetails(Component.literal("End combat profile"));
			for (ServerPlayer bot : bots) bot.connection.onDisconnect(reason);
			helper.runAfterDelay(3, () -> {
				helper.assertTrue(helper.getLevel().getServer().getPlayerCount() == 0,
						"Embedded players remained online after disconnect");
				for (ServerPlayer bot : bots) {
					helper.assertFalse(beam.isSelectionAction(bot), "Disconnected owner retained a beam");
					helper.assertTrue(TestingOverrides.State.DEFAULT.equals(TestingOverrides.state(bot.getUUID())),
							"Disconnected owner retained testing overrides");
				}
				var magic = MagicRuntime.global();
				helper.assertTrue(magic.activePresenceCount() == 0 && magic.activePresenceCellCount() == 0
								&& MagicRayCollisionRuntime.activeSegmentCount() == 0,
						"Disconnect retained magic presences, cells, or collision segments");
				com.powers.PowersMod.LOGGER.info("POWERS_CLEANUP disconnected={} beams_before={} "
						+ "remaining_players=0 beams=0 overrides=0 presences=0 cells=0 rays=0",
						bots.size(), activeBefore);
				helper.succeed();
			});
		});
	}

	private static void exerciseCombatWorkload(GameTestHelper helper, List<Integer> populations,
			List<ServerPlayer> bots, int[] attempts, int[] successes, int[][] rejected, int burst, int beamTicks, boolean saturation) {
		var server = helper.getLevel().getServer();
		ServerTickProfiler.Status status = ServerTickProfiler.status(server);
		if (!status.active() || (server.getTickCount() & 1) != 0) return;
		int phase = populations.indexOf(status.expectedPlayers());
		if (phase < 0 || bots.size() < status.expectedPlayers()) return;
		for (int i = 0; i < burst; i++) {
			int attempt = attempts[phase]++;
			int botIndex = attempt % status.expectedPlayers();
			// Rotate on later laps when the population divides evenly by the action count.
			int action = (botIndex + attempt / status.expectedPlayers()) % PROFILE_ACTIONS.size();
			ServerPlayer bot = bots.get(botIndex);
			boolean activated = cast(helper, bot, botIndex, PROFILE_ACTIONS.get(action), beamTicks);
			if (activated) successes[phase]++;
			else {
				rejected[phase][action]++;
				if (saturation && PROFILE_ACTIONS.get(action).equals("energy_beam")) {
					var beam = PowerRegistry.get("energy_beam").ability();
					long channels = bots.stream().filter(beam::isSelectionAction).count();
					helper.assertTrue(channels == 64, "Rejected beam with " + channels + " active channels");
				}
			}
			ServerTickProfiler.recordAction(server, activated);
		}
	}

	private static boolean cast(GameTestHelper helper, ServerPlayer bot, int botIndex, String action, int beamTicks) {
		Vec3 origin = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 4)));
		bot.snapTo(origin.add(botIndex % 10, 0.0, botIndex / 10), 0.0F, 0.0F);
		bot.setDeltaMovement(Vec3.ZERO);
		PowerAbilityRuntime.rollbackFailedActivation(bot, action);
		MagicRuntime.global().clearOwner(bot.getUUID());
		PlayerPowers.get(bot).forceRestoreEnergy();
		Power power = PowerRegistry.get(action);
		boolean success = power != null && AbilityActivationService.activate(
				bot, power.ability(), power.id().toString()) == AbilityActivationService.Result.ACTIVATED;
		// A timed press uses the normal second-click path. Count initial casts only.
		if (success && beamTicks > 0 && action.equals("energy_beam")) {
			helper.runAfterDelay(beamTicks, () -> {
				if (power.ability().isSelectionAction(bot)) {
					helper.assertTrue(AbilityActivationService.activate(bot, power.ability(), power.id().toString())
							== AbilityActivationService.Result.ACTIVATED, "Beam release was rejected");
				}
			});
		}
		return success;
	}

	// GameTestHelper's mock holds every outbound message until the entire run ends.
	// Consume writes at the client boundary so a long session measures the server's live set.
	private static ServerPlayer connect(GameTestHelper helper, int index) {
		var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "profile-" + index), false);
		var level = helper.getLevel();
		var bot = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation()) {
			@Override public GameType gameMode() { return GameType.CREATIVE; }
		};
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection) {
			@Override protected void handleOutboundMessage(Object message) {
				ReferenceCountUtil.release(message);
			}
		};
		helper.runBeforeTestEnd(channel::finishAndReleaseAll);
		level.getServer().getPlayerList().placeNewPlayer(connection, bot, cookie);
		return bot;
	}

	private static void connectUntil(GameTestHelper helper, List<ServerPlayer> bots, int target) {
		Vec3 origin = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 4)));
		while (bots.size() < target) {
			int index = bots.size();
			ServerPlayer bot = connect(helper, index);
			bot.snapTo(origin.add(index % 10, 0.0, index / 10), 0.0F, 0.0F);
			bot.setPermanentlyInvulnerable(true);
			PlayerPowers.PlayerPowersData data = PlayerPowers.get(bot);
			data.setSkillLevel(bot, 10);
			data.setSlots(bot, PROFILE_ACTIONS.stream()
					.map(id -> "powers:" + id).toList());
			TestingOverrides.setAll(bot.getUUID(), true);
			bots.add(bot);
		}
	}

	private static int requestedTicks() {
		return Math.clamp(Integer.getInteger("powers.profile.ticks", PROFILE_TICKS),
				200, PROFILE_TICKS);
	}

	private static List<Integer> requestedPopulations() {
		int population = Integer.getInteger("powers.profile.population", 0);
		if (population == 0) return List.of(10, 50, 100);
		if (population < 1 || population > 500) {
			throw new IllegalArgumentException(
					"powers.profile.population must be 1–500");
		}
		return List.of(population);
	}

	private static String profileLabel(int players, int ticks, int burst, int beamTicks) {
		String label = ticks == PROFILE_TICKS ? players + "p-30m"
				: players + "p-smoke-" + ticks + "t";
		if (burst > 1) label += "-burst-" + burst;
		return beamTicks == 0 ? label : label + "-hold-" + beamTicks;
	}
}
