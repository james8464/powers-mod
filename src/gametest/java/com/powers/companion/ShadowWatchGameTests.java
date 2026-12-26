package com.powers.companion;

import com.mojang.authlib.GameProfile;
import com.powers.PowersWeapons;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.player.PlayerPowers;
import com.powers.protection.ConsentKind;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import com.powers.player.SkillSystem;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Explicitly run the staggered companion pulses in a loaded test arena. */
public final class ShadowWatchGameTests {
	@SuppressWarnings("removal")
	private static ServerPlayer setup(GameTestHelper helper) {
		for (int x = 0; x <= 13; x++) for (int z = 0; z <= 7; z++)
			helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		var owner = helper.makeMockServerPlayerInLevel();
		owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(10, 1, 4))));
		owner.setYRot(-90);
		owner.setYHeadRot(-90);
		owner.addTag(SkillSystem.DARKNESS_TAG);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
		PrivateCompanionManager.tickPlayer(owner, helper.getLevel().getServer().getTickCount());
		return owner;
	}

	@GameTest(maxTicks = 160)
	public void ordersWaitForArrivalAndStopOnFailure(GameTestHelper helper) {
		var owner = setup(helper);
		var session = PrivateCompanionManager.session(owner.getUUID());
		var start = owner.position();
		var camp = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 4)));
		owner.setPos(camp);
		PrivateCompanionManager.handleChat(owner, "shadow, mark here as camp");
		owner.setPos(start);
		helper.startSequence().thenWaitUntil(() -> helper.assertTrue(session.body.onGround(), "Shadow never landed"))
				.thenExecute(() -> {
					PrivateCompanionManager.handleChat(owner, "shadow, go to nowhere then mark here as wrong");
					helper.assertTrue(session.orders == null && session.watch == null, "Unknown mark kept the queue");
					PrivateCompanionManager.handleChat(owner, "shadow, go to camp then mark here as arrived");
					helper.assertTrue(session.watch != null && session.watch.walking(), "No monitored path");
					session.orders.tick(owner, session, owner.level().getServer().getTickCount() + 6);
					helper.assertTrue(ShadowCompanionStore.get(owner).places().find("arrived").isEmpty(),
							"Follow-up ran before actual arrival");
				}).thenWaitUntil(() -> {
					PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
					helper.assertTrue(ShadowCompanionStore.get(owner).places().find("arrived").isPresent(),
							"Never confirmed arrival");
				}).thenExecute(() -> {
					helper.assertTrue(session.body.distanceToSqr(camp) <= 4, "False arrival");
					PrivateCompanionManager.dismiss(owner);
				}).thenSucceed();
	}

	@GameTest
	public void watchGuardsThePostUntilCancelled(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var session = PrivateCompanionManager.session(owner.getUUID());
			session.body.setPos(owner.position());
			PrivateCompanionManager.handleChat(owner, "shadow, protect this village while I'm gone");
			helper.assertTrue(session.watch != null, "Watch did not start");
			for (int x = 5; x <= 11; x++) for (int y = 1; y <= 3; y++)
				helper.setBlock(new BlockPos(x, y, 4), Blocks.AIR);
			var threat = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 4));
			var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(5, 1, 3));
			float before = threat.getHealth();
			session.watch.tick(owner, session, owner.level().getServer().getTickCount());
			helper.assertTrue(threat.getHealth() < before, "Guard left the monster alone");
			helper.assertTrue(villager.getHealth() == villager.getMaxHealth(), "Guard hurt a bystander");
			PrivateCompanionManager.handleChat(owner, "shadow, report in");
			helper.assertTrue(session.watch != null, "Question ended the watch");
			PrivateCompanionManager.handleChat(owner, "shadow, end your watch");
			helper.assertTrue(session.watch == null && session.body.getNavigation().isDone(), "Watch continued after cancellation");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void twoPlayersCanRevokeTracking(GameTestHelper helper) {
		var level = helper.getLevel();
		try (var observer = connect(level, "Watcher"); var guest = connect(level, "Finch")) {
			var owner = observer.player();
			var seen = guest.player();
			var center = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(6, 1, 6)));
			owner.setPos(center);
			owner.addTag(SkillSystem.DARKNESS_TAG);
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			seen.setPos(center.add(-4, 0, 0));
			PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
			int tick = level.getServer().getTickCount();
			PrivateCompanionManager.tickPlayer(owner, tick);
			var session = PrivateCompanionManager.session(owner.getUUID());
			session.body.setPos(center);
			var replies = BossControlResponseGameTests.capture(owner);
			var other = BossControlResponseGameTests.capture(seen);
			helper.assertTrue(ShadowSenses.bearing(session.body, center.add(1, 0, 0)).equals("1 block east of me.")
					&& ShadowSenses.bearing(session.body, center.add(0, -3, 0)).equals("3 blocks below me."),
					"Misleading close or vertical bearing");
			owner.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
					net.minecraft.world.item.Items.SPYGLASS.getDefaultInstance());
			PrivateCompanionManager.handleChat(owner, "shadow, what am I holding?");
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("spyglass")),
					"Revealed Shadow ignored the actual equipment");
			helper.assertTrue(other.stream().noneMatch(packet -> packet.content().getString().contains("spyglass")),
					"Revealed Shadow exposed the owner’s equipment");
			replies.clear();
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, false);
			PrivateCompanionManager.handleChat(owner, "shadow, follow Finch");
			helper.assertTrue(session.watch == null, "Followed a player who withheld locator consent");
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, true);
			PrivateCompanionManager.handleChat(owner, "shadow, guard here");
			var post = session.watch;
			helper.assertTrue(post != null, "Location watch failed");
			PrivateCompanionManager.handleChat(owner, "shadow, track Finch and tell me when they move");
			helper.assertTrue(session.watch != null && session.watch != post, "Tracking did not replace guard duty");
			seen.setPos(center.add(5, 0, 0));
			session.watch.tick(owner, session, tick + 100);
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("Finch moved. 5 blocks east")),
					"Movement report did not match the actual player");
			helper.assertTrue(other.stream().noneMatch(packet -> packet.content().getString().contains("Finch")),
					"Revealed Shadow broadcast a private tracking order");
			replies.clear();
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, false);
			seen.setPos(center.add(-5, 0, 0));
			PrivateCompanionManager.handleChat(owner, "shadow, report in");
			session.watch.tick(owner, session, tick + 200);
			helper.assertTrue(session.watch == null && session.body.getNavigation().isDone(),
					"Lost consent did not clear the pursuit");
			helper.assertTrue(replies.stream().noneMatch(packet -> packet.content().getString().contains("west")),
					"Lost consent still leaked the new bearing");
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, true);
			PrivateCompanionManager.handleChat(owner, "shadow, track Finch");
			helper.assertTrue(session.watch != null, "A new order could not start after consent was restored");
			PrivateCompanionManager.handleChat(owner, "shadow, stop tracking");
			helper.assertTrue(session.watch == null, "Owner cancellation left the watch active");
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	private record Guest(ServerPlayer player, EmbeddedChannel channel) implements AutoCloseable {
		@Override public void close() {
			player.level().getServer().getPlayerList().remove(player);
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
		return new Guest(player, channel);
	}
}
