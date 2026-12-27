package com.powers.magic.runtime;

import com.powers.PowersMod;
import com.powers.magic.InteractionOutcome;
import com.powers.magic.MagicActionDefinition;
import com.powers.magic.MagicOrigin;
import com.powers.player.PlayerPowers;
import com.powers.power.crystals.SoulLinkAbility;
import com.powers.power.state.MagicShieldManager;
import com.powers.progression.PowerScalingService;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Both players commit through the live interaction adapter. A third player probes
 * the combined field. This covers collision mechanics and scaling, while action
 * acceptance tests separately exercise individual item and ability entrypoints.
 */
public final class OrderedMultiplayerGameTests {
	private static final int WIDTH = 65;
	private static final int ORDERS_PER_TICK = 4;
	private static final Map<InteractionOutcome, Integer> EXPECTED = Map.of(
			InteractionOutcome.COEXIST, 1758, InteractionOutcome.RESONATE, 1061,
			InteractionOutcome.DAMPEN, 530, InteractionOutcome.CONTEST, 330,
			InteractionOutcome.CANCEL, 284, InteractionOutcome.CONSUME, 212,
			InteractionOutcome.DESTABILIZE, 32, InteractionOutcome.AMPLIFY, 12,
			InteractionOutcome.TRANSFORM, 6);

	@GameTest(maxTicks = 1_200, padding = 128)
	@SuppressWarnings("removal")
	public void allOrderedCastsResolveBetweenPlayers(GameTestHelper helper) {
		var players = List.of(helper.makeMockServerPlayerInLevel(), helper.makeMockServerPlayerInLevel(),
				helper.makeMockServerPlayerInLevel());
		var online = helper.getLevel().getServer().getPlayerList();
		helper.assertTrue(players.stream().map(ServerPlayer::getUUID).distinct().count() == 3
				&& players.stream().allMatch(p -> online.getPlayer(p.getUUID()) == p),
				"Three separate connected player identities required");
		for (var player : players) {
			player.setGameMode(GameType.SURVIVAL);
			player.setNoGravity(true);
		}
		var actions = MagicRuntime.catalogue().definitions().stream()
				.filter(a -> a.origin() != MagicOrigin.EXTENSION)
				.sorted(Comparator.comparing(MagicActionDefinition::id)).toList();
		helper.assertTrue(actions.size() == WIDTH, "Update ordered matrix after catalogue changes");
		var center = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 3, 4)));
		var run = new Matrix(helper, players, center, actions);
		helper.onEachTick(run::batch);
	}

	private static final class Matrix {
		private final GameTestHelper helper;
		private final List<ServerPlayer> players;
		private final Vec3 center;
		private final List<MagicActionDefinition> actions;
		private final EnumMap<InteractionOutcome, Integer> totals = new EnumMap<>(InteractionOutcome.class);
		private final MagicRuntime runtime = MagicRuntime.global();
		private StringJoiner receipts = new StringJoiner(",");
		private int cursor;
		private int blocked;
		private int fractures;
		private String order;

		Matrix(GameTestHelper helper, List<ServerPlayer> players, Vec3 center,
				List<MagicActionDefinition> actions) {
			this.helper = helper;
			this.players = players;
			this.center = center;
			this.actions = actions;
		}

		void batch() {
			// Each row spans at least 16 ticks. A pair and its reverse never share the cue deduplication window.
			for (int i = 0; i < ORDERS_PER_TICK && cursor < WIDTH * WIDTH; i++) {
				var first = actions.get(cursor / WIDTH);
				var second = actions.get(cursor % WIDTH);
				order = first.id().value() + " then " + second.id().value();
				int role = cursor % players.size();
				try {
					exercise(first, second, players.get(role), players.get((role + 1) % 3),
							players.get((role + 2) % 3));
				} finally {
					for (var player : players) {
						MagicShieldManager.global().remove(player.getUUID());
						SoulLinkAbility.clear(player.getUUID());
						runtime.clearOwner(player.getUUID());
					}
				}
				if (++cursor % WIDTH == 0) {
					PowersMod.LOGGER.info("POWERS_LIVE_ORDERS existing={} casts={}", first.id().value(), receipts);
					receipts = new StringJoiner(",");
				}
			}
			if (cursor == WIDTH * WIDTH) {
				helper.assertTrue(totals.equals(EXPECTED), "Ordered outcome totals changed " + totals);
				helper.assertTrue(blocked == 250 && fractures == 6,
						"Changed blocked casts or ward impacts " + blocked + "/" + fractures);
				helper.succeed();
			}
		}

		private void exercise(MagicActionDefinition first, MagicActionDefinition second,
				ServerPlayer owner, ServerPlayer challenger, ServerPlayer witness) {
			reset(owner, center.add(-1, 0, 0));
			reset(challenger, center.add(1, 0, 0));
			reset(witness, center.add(0, 20, 0));
			var initial = prepare(owner, first);
			check(initial.allowed() && initial.preview().reactions().isEmpty(), "stale initial field");
			var previous = commit(owner, initial);
			var expected = runtime.resolveInteraction(second.id().value(), first.id().value());
			String motif = expected.cue().motif();
			if (motif.equals("cleansing_rain")) {
				challenger.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 0));
				check(challenger.hasEffect(MobEffects.SLOWNESS), "missing cleanse fixture");
			}
			if (motif.equals("purifying_severance")) {
				var tether = first.id().value().equals("soul_link") ? owner : challenger;
				// Soul Link needs two targets. Return the witness outside the reaction radius
				// before testing whether purification breaks the entire link.
				witness.snapTo(center.add(0, 0, 2), 0, 0);
				check(new SoulLinkAbility().activate(tether, PlayerPowers.get(tether)), "soul link setup failed");
				check(SoulLinkAbility.snapshots().stream().anyMatch(link -> link.owner().equals(tether.getUUID())
						&& link.topology().stream().anyMatch(target -> target.target().equals(witness.getUUID()))),
						"witness was not linked");
				witness.snapTo(center.add(0, 20, 0), 0, 0);
			}
			var attempt = prepare(challenger, second);
			var events = attempt.preview().reactions();
			check(events.size() == 1 && events.getFirst().existing().equals(previous)
					&& events.getFirst().cast().owner().equals(challenger.getUUID()), "wrong presence or caster");
			check(events.getFirst().resolution().equals(expected)
					&& attempt.allowed() != expected.blocksFirst(), "reversed caller or incorrect decision");
			var adjustment = attempt.adjustment();
			check(adjustment.potencyMultiplier() == Math.min(2.0, expected.firstPotencyMultiplier())
					&& adjustment.rangeMultiplier() == Math.min(2.0, expected.firstRangeMultiplier())
					&& adjustment.durationMultiplier() == Math.min(2.0, expected.firstDurationMultiplier()),
					"incorrect caller scaling");
			MagicPresence next = null;
			if (attempt.allowed()) next = commit(challenger, attempt);
			else blocked++;
			verifyEffect(owner, challenger, witness, motif, expected.cue().intensity());
			var overlap = runtime.previewCast(new MagicCastContext(second, witness.getUUID(),
					previous.dimension(), PresenceAnchor.fixed(center.x, center.y + 1, center.z),
					4.0, initial.context().gameTime(), initial.context().interactionContext())).reactions();
			check(overlap.size() == (next == null ? 1 : 2)
					&& overlap.stream().anyMatch(event -> event.existing().equals(previous)),
					"third player saw missing or phantom field");
			if (next != null) {
				var registered = next;
				check(overlap.stream().anyMatch(event -> event.existing().equals(registered)),
						"second residue lost its identity");
			}
			check(runtime.clearOwner(owner.getUUID()) == 1 && runtime.presence(previous.id()) == null,
					"first owner cleanup failed");
			check(next == null || next.equals(runtime.presence(next.id())), "cleanup crossed ownership");
			check(runtime.clearOwner(challenger.getUUID()) == (next == null ? 0 : 1), "second residue leaked");
			totals.merge(expected.outcome(), 1, Integer::sum);
			receipts.add(second.id().value() + ":" + expected.outcome() + ":" + motif
					+ (attempt.allowed() ? ":commit" : ":block"));
		}

		private MagicPresence commit(ServerPlayer player, PreparedMagicCast prepared) {
			var context = prepared.context();
			var action = context.definition();
			var id = action.id().value();
			var before = CastScalingContext.current();
			var route = CastScalingContext.currentSource();
			var baseline = CastScalingContext.withSource(prepared.source(),
					() -> PowerScalingService.forPlayer(player, id));
			var values = ServerMagicCasts.execute(prepared, () -> {
				check(CastScalingContext.currentSource() == prepared.source()
						&& CastScalingContext.current() == prepared.adjustment(), "wrong execution context");
				if (id.equals("forcefield")) MagicShieldManager.global().raise(player.getUUID(), 40, Long.MAX_VALUE);
				return PowerScalingService.forPlayer(player, id);
			});
			check(before == CastScalingContext.current() && CastScalingContext.currentSource() == route,
					"cast modifiers escaped their scope");
			var adjustment = prepared.adjustment();
			check(values.potencyMultiplier() == baseline.potencyMultiplier() * adjustment.potencyMultiplier()
					&& values.rangeMultiplier() == baseline.rangeMultiplier() * adjustment.rangeMultiplier()
					&& values.durationMultiplier() == baseline.durationMultiplier() * adjustment.durationMultiplier(),
					"scaled gameplay values drifted");
			var residue = runtime.presence(ServerMagicCasts.commit(prepared, player));
			check(residue != null && residue.owner().equals(player.getUUID()) && residue.action().equals(action.id())
					&& residue.anchor().equals(context.anchor()) && residue.dimension().equals(context.dimension())
					&& residue.radius() == Math.clamp(action.baseRange() * adjustment.rangeMultiplier(), 1.0, 128.0)
					&& residue.expiresAt() == context.gameTime()
					+ Math.max(1L, Math.round(action.residueTicks() * adjustment.durationMultiplier())),
					"committed residue disagreed with the cast");
			return residue;
		}

		private void verifyEffect(ServerPlayer owner, ServerPlayer challenger, ServerPlayer witness,
				String motif, int intensity) {
			check(witness.getHealth() == 10 && witness.getActiveEffects().isEmpty()
					&& witness.getDeltaMovement().lengthSqr() == 0, "effect reached distant witness");
			switch (motif) {
				case "steam" -> check(challenger.hasEffect(MobEffects.BLINDNESS), "steam failed");
				case "eclipse", "revealed_veil" -> check(challenger.hasEffect(MobEffects.GLOWING), "reveal failed");
				case "concordant_bloom" -> check(challenger.getHealth() == 11, "healing pulse failed");
				case "cleansing_rain" -> check(!challenger.hasEffect(MobEffects.SLOWNESS), "cleanse failed");
				case "violent_interference" -> check(challenger.getDeltaMovement().y > 0, "pressure pulse failed");
				case "purifying_severance" -> check(SoulLinkAbility.snapshots().stream().noneMatch(
						s -> s.owner().equals(owner.getUUID()) || s.owner().equals(challenger.getUUID())),
						"purification did not sever the link");
				case "ward_clash" -> {
					var shield = MagicShieldManager.global().snapshot(owner.getUUID(),
							helper.getLevel().getServer().getTickCount());
					if (shield.isPresent()) {
						check(shield.get().integrity() == 40 - (4 + intensity * 2), "wrong shield wear");
						fractures++;
					}
				}
			}
		}

		private void check(boolean passed, String reason) {
			if (!passed) helper.assertTrue(false, order + " — " + reason);
		}
	}

	private static void reset(ServerPlayer player, Vec3 position) {
		player.snapTo(position, 0, 0);
		player.setDeltaMovement(Vec3.ZERO);
		player.removeAllEffects();
		player.setHealth(10);
	}

	private static PreparedMagicCast prepare(ServerPlayer player, MagicActionDefinition action) {
		var source = switch (action.origin()) {
			case INNATE -> CastSource.INNATE;
			case CRYSTAL -> CastSource.CRYSTAL;
			case SPELL -> CastSource.SPELL;
			default -> CastSource.ARTIFACT;
		};
		return ServerMagicCasts.prepare(player, action.id().value(), source);
	}
}
