package com.powers.entity;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.animation.CastingPoseService;
import com.powers.boss.FirstVesselPhase;
import com.powers.boss.FirstVesselRules;
import com.powers.player.SkillSystem;
import com.powers.power.PowerDamage;
import com.powers.power.state.MagicShieldManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.realm.RealmHeraldCourtRules;
import com.powers.realm.RealmKind;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;

/** Two Survival connections exercise the production boss AI, hazard filters and saved encounter state. */
public final class BossPartyGameTests {
	private static final BlockPos CENTER = new BlockPos(5, 3, 5);

	@GameTest(maxTicks = 40, padding = 128)
	public void twoPlayersFaceBothCourts(GameTestHelper helper) {
		var level = helper.getLevel();
		try (var left = connect(level, "CourtLeft"); var right = connect(level, "CourtRight")) {
			for (RealmKind kind : new RealmKind[]{RealmKind.DARK, RealmKind.LIGHT}) {
				RealmHerald herald = helper.spawn(kind == RealmKind.DARK
						? PowersEntities.DARK_HERALD : PowersEntities.LIGHT_HERALD, CENTER);
				herald.beginCourtEncounter();
				var mark = kind == RealmKind.DARK ? MobEffects.DARKNESS : MobEffects.GLOWING;
				for (ServerPlayer player : new ServerPlayer[]{left.player(), right.player()}) {
					align(player, kind == RealmKind.LIGHT);
					player.setPos(herald.position().add(player == left.player() ? -3 : 3, 0, 0));
					helper.assertTrue(herald.canAttack(player), "Opposing Survival player was ignored");
				}
				for (var phase : RealmHeraldCourtRules.Phase.values()) {
					var profile = RealmHeraldCourtRules.profile(phase, 2);
					herald.setHealth(herald.getMaxHealth() * (0.9F - phase.ordinal() * 0.35F));
					herald.tickCount = profile.hazardPulseTicks() * (phase.ordinal() + 1);
					herald.customServerAiStep(level);
					helper.assertTrue(herald.courtPhase() == phase, "Herald phase failed " + kind + phase);
					helper.assertTrue(snapshot(level, herald).getIntOr("PowersHeraldCourtParticipants", -1) == 2,
							"Herald failed to lock the two-player pressure profile");
					for (ServerPlayer player : new ServerPlayer[]{left.player(), right.player()}) {
						var slow = player.getEffect(MobEffects.SLOWNESS);
						var effect = player.getEffect(mark);
						helper.assertTrue(slow != null && slow.getAmplifier() == phase.ordinal()
								&& effect != null && effect.getDuration() == profile.hazardDurationTicks(),
								"Wrong hazard for " + kind + " at " + phase);
						player.removeEffect(MobEffects.SLOWNESS);
						player.removeEffect(mark);
					}
				}
				// The next pulse lands before the five-tick field refresh after pickup.
				left.player().getInventory().setItem(10, new ItemStack(Items.AMETHYST_SHARD));
				herald.tickCount = 160;
				herald.customServerAiStep(level);
				helper.assertTrue(!left.player().hasEffect(mark) && !left.player().hasEffect(MobEffects.SLOWNESS)
						&& right.player().hasEffect(mark), "Fresh shard failed to isolate a Court pulse " + kind);
				left.player().getInventory().setItem(10, ItemStack.EMPTY);
				right.player().removeEffect(mark);
				right.player().removeEffect(MobEffects.SLOWNESS);
				align(right.player(), kind == RealmKind.DARK);
				herald.tickCount = 160;
				herald.customServerAiStep(level);
				helper.assertTrue(left.player().hasEffect(mark) && !right.player().hasEffect(mark)
						&& !herald.canAttack(right.player()), "Allegiance change did not protect the new ally");
				left.player().removeEffect(mark);
				left.player().removeEffect(MobEffects.SLOWNESS);
				// The Court's aligned field must spend shield health without slipping its
				// second effect through the blocked pulse.
				var shield = MagicShieldManager.global();
				var owner = left.player().getUUID();
				long now = level.getServer().getTickCount();
				shield.raise(owner, 100, now + 200);
				try {
					GuardianAlignmentField.pulse(level, herald,
							kind == RealmKind.DARK ? ArtifactAlignment.DARKNESS : ArtifactAlignment.LIGHT);
					helper.assertTrue(shield.snapshot(owner, now).orElseThrow().integrity() < 100
							&& !left.player().hasEffect(kind == RealmKind.DARK ? MobEffects.WITHER : MobEffects.WEAKNESS),
							"Guardian curse leaked through a ward or missed its target " + kind);
				} finally {
					shield.remove(owner);
				}
				herald.die(PowerDamage.source(left.player()));
				herald.discard();
			}
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 40, padding = 128)
	public void vesselScalesOnceAndCrossesEveryPhase(GameTestHelper helper) {
		var level = helper.getLevel();
		FirstVessel boss = helper.spawn(PowersEntities.FIRST_VESSEL, CENTER);
		try (var first = connect(level, "VesselOne"); var second = connect(level, "VesselTwo")) {
			first.player().setPos(boss.position().add(3, 0, 0));
			second.player().setPos(boss.position().add(-3, 0, 0));
			step(level, boss);
			float maximum = (float) (FirstVesselRules.BASE_HEALTH * FirstVesselRules.playerScale(2));
			helper.assertTrue(boss.effectiveMaximumHealth() == maximum
					&& boss.effectiveHealth() == maximum, "Vessel did not scale for two Survival players");
			checkPhase(helper, boss, FirstVesselPhase.AWAKENING);
			second.player().setGameMode(GameType.SPECTATOR);
			step(level, boss);
			helper.assertTrue(boss.effectiveMaximumHealth() == maximum, "Spectating recalculated locked health");
			second.player().setGameMode(GameType.SURVIVAL);
			strikeUntil(helper, boss, first.player(), 0.65F);
			checkPhase(helper, boss, FirstVesselPhase.UNBOUND);
			strikeUntil(helper, boss, second.player(), 0.48F);
			helper.assertTrue(CastingPoseService.current(boss.getUUID(), level.getGameTime()).isPresent(),
					"Half-health reconstitution did not start");
			strikeUntil(helper, boss, first.player(), 0.28F);
			helper.assertTrue(CastingPoseService.current(boss.getUUID(), level.getGameTime()).isEmpty(),
					"Combined pressure did not interrupt reconstitution");
			checkPhase(helper, boss, FirstVesselPhase.LAST_COVENANT);
			var data = snapshot(level, boss);
			float remaining = boss.effectiveHealth();
			boss.discard();
			var loaded = PowersEntities.FIRST_VESSEL.create(level, EntitySpawnReason.LOAD);
			helper.assertTrue(loaded != null, "Cannot recreate Vessel");
			loaded.load(data);
			helper.assertTrue(loaded.effectiveMaximumHealth() == maximum && loaded.effectiveHealth() == remaining,
					"Reload lost party health");
			var field = FirstVessel.class.getDeclaredField("bossEvent");
			field.setAccessible(true);
			var bar = (ServerBossEvent) field.get(loaded);
			helper.assertTrue(bar.getColor() == BossEvent.BossBarColor.RED
					&& Math.abs(bar.getProgress() - remaining / maximum) < 0.001F,
					"Reload reset the final phase bar");
		} catch (ReflectiveOperationException missing) {
			helper.fail("Cannot inspect Vessel boss bar " + missing.getMessage());
		} finally {
			boss.discard();
		}
		helper.succeed();
	}

	private static void checkPhase(GameTestHelper helper, FirstVessel boss, FirstVesselPhase expected) {
		int ordinal = snapshot(helper.getLevel(), boss).getIntOr("PowersFirstVesselPhase", -1);
		helper.assertTrue(ordinal == expected.ordinal(), "Vessel missed " + expected + " at " + boss.effectiveHealth());
	}

	private static void step(ServerLevel level, FirstVessel boss) {
		boss.tickCount++;
		boss.setTarget(null);
		boss.customServerAiStep(level);
	}

	private static void strikeUntil(GameTestHelper helper, FirstVessel boss, ServerPlayer player, float ratio) {
		float threshold = ratio * boss.effectiveMaximumHealth();
		for (int hit = 0; hit < 32 && boss.effectiveHealth() > threshold; hit++) {
			boss.setInvulnerableTime(0);
			boss.damageCooldownTime = 0;
			helper.assertTrue(boss.hurtServer(helper.getLevel(), PowerDamage.source(player), 300.0F),
					"The Vessel ignored a Survival cast");
			step(helper.getLevel(), boss);
		}
		helper.assertTrue(boss.isAlive() && boss.effectiveHealth() <= threshold, "Vessel damage missed threshold");
	}

	private static ValueInput snapshot(ServerLevel level, AbstractPlayerLikeMob mob) {
		var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		mob.saveWithoutId(output);
		return TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), output.buildResult());
	}

	private static void align(ServerPlayer player, boolean darkness) {
		if (darkness) player.addTag(SkillSystem.DARKNESS_TAG);
		else player.removeTag(SkillSystem.DARKNESS_TAG);
	}

	private record Guest(ServerLevel level, ServerPlayer player, EmbeddedChannel channel) implements AutoCloseable {
		@Override
		public void close() {
			level.getServer().getPlayerList().remove(player);
			channel.finishAndReleaseAll();
		}
	}

	private static Guest connect(ServerLevel level, String name) {
		var profile = new GameProfile(UUID.randomUUID(), name);
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var player = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		return new Guest(level, player, channel);
	}
}
