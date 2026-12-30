package com.powers.companion;

import com.powers.player.PlayerPowers;
import com.powers.power.abilities.AstralProjectionAbility;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.UUID;

/** Exercises private observer warnings using a second Survival connection on the test server. */
public final class ShadowObserverFixture {
	private ShadowObserverFixture() {}

	/** Exercise exactly one scheduled update even when earlier tests have allocated sessions. */
	public static void tickWindow(ServerPlayer owner, int firstTick) {
		for (int offset = 0; offset < CompanionSyncRules.UPDATE_INTERVAL_TICKS; offset++) {
			PrivateCompanionManager.tickPlayer(owner, firstTick + offset);
		}
	}

	public static void verify(GameTestHelper helper, ServerPlayer owner, ShadowCompanionEntity shadow) {
		var level = helper.getLevel();
		var server = level.getServer();
		var profile = new GameProfile(UUID.randomUUID(), "observer");
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var watcher = new ServerPlayer(server, level, profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		var players = server.getPlayerList();
		BlockPos wall = BlockPos.containing(owner.getEyePosition().add(0, 0, 1));
		var prior = level.getBlockState(wall);
		players.placeNewPlayer(connection, watcher, cookie);
		try {
			watcher.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			watcher.setGameMode(GameType.SURVIVAL);
			watcher.setPos(owner.position().add(0, 0, 2));
			watcher.setXRot(0);
			watcher.setYRot(0);
			watcher.setInvisible(true);
			var before = ShadowCalloutRuntime.diagnostics();
			ShadowCalloutRuntime.observe(owner, shadow, 16, true);
			watcher.setYRot(180);
			level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3);
			ShadowCalloutRuntime.observe(owner, shadow, 21, true);
			helper.assertTrue(ShadowCalloutRuntime.diagnostics().equals(before),
					"Looking away or an opaque wall should prevent watcher warnings");
			level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
			ShadowCalloutRuntime.observe(owner, shadow, 26, true);
			ShadowCalloutRuntime.observe(owner, shadow, 31, true);
			var unseen = ShadowCalloutRuntime.diagnostics();
			helper.assertTrue(unseen.privateCallouts() == before.privateCallouts() + 1
					&& unseen.globalCallouts() == before.globalCallouts() && watcher.isInvisible(),
					"Direct observation should warn privately once without breaking invisibility");
			watcher.setInvisible(false);
			watcher.setGameMode(GameType.SPECTATOR);
			ShadowCalloutRuntime.observe(owner, shadow, 131, true);
			helper.assertTrue(ShadowCalloutRuntime.diagnostics().equals(unseen),
					"An ordinary spectator must not trigger a projection warning");
			watcher.setGameMode(GameType.SURVIVAL);
			ambush(helper, owner, shadow, watcher, wall);
			var beforeProjection = ShadowCalloutRuntime.diagnostics();
			helper.assertTrue(new AstralProjectionAbility().activate(watcher, PlayerPowers.get(watcher)),
					"Observer did not enter Astral Projection");
			watcher.setPos(owner.position().add(0, 0, 2));
			watcher.setXRot(0);
			watcher.setYRot(180);
			ShadowCalloutRuntime.observe(owner, shadow, 241, true);
			var astral = ShadowCalloutRuntime.diagnostics();
			helper.assertTrue(astral.privateCallouts() == beforeProjection.privateCallouts() + 1
					&& astral.globalCallouts() == beforeProjection.globalCallouts(),
					"A projecting watcher should warn only the host");
		} finally {
			level.setBlock(wall, prior, 3);
			AstralProjectionAbility.clear(server, watcher.getUUID());
			players.remove(watcher);
			channel.finishAndReleaseAll();
		}
	}

	// Both clients are in Survival. Shadow has already announced his engagement.
	private static void ambush(GameTestHelper h, ServerPlayer owner, ShadowCompanionEntity shadow,
			ServerPlayer other, BlockPos wall) {
		var mode = owner.gameMode();
		var yaw = owner.getYRot();
		var initial = shadow.position();
		var target = shadow.getTarget();
		var held = other.getMainHandItem();
		var level = h.getLevel();
		var creeper = h.spawn(EntityTypes.CREEPER, new BlockPos(2, 1, 5));
		var archer = h.spawn(EntityTypes.SKELETON, new BlockPos(4, 1, 5));
		try {
			owner.setGameMode(GameType.SURVIVAL);
			owner.setYRot(180);
			shadow.setPos(owner.position().add(1, 0, 0));
			other.setItemInHand(InteractionHand.MAIN_HAND, Items.BOW.getDefaultInstance());
			other.startUsingItem(InteractionHand.MAIN_HAND);
			shadow.setTarget(other);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Leaked a player's bow draw");
			creeper.setPos(owner.position().add(0, 0, 3));
			creeper.setTarget(owner);
			shadow.setTarget(creeper);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Idle creeper triggered a warning");
			creeper.setSwellDir(1);
			creeper.setTarget(other);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Reported another player's pursuer");
			creeper.setTarget(owner);
			creeper.setInvisible(true);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Revealed an invisible threat");
			creeper.setInvisible(false);
			owner.setYRot(0);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Warned about a frontal attack");
			owner.setYRot(180);
			creeper.setPos(owner.position().add(0, 0, 6.1));
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Reported a distant fuse");
			creeper.setPos(owner.position().add(0, 0, 3));
			level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "Saw a fuse through stone");
			level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
			h.assertTrue("Creeper behind you!".equals(ShadowAmbush.warning(owner, shadow)), "Missed a live rear fuse");
			var before = ShadowCalloutRuntime.diagnostics();
			ShadowCalloutRuntime.observe(owner, shadow, 136, true);
			h.assertTrue(shadow.getTarget() == creeper && creeper.getTarget() == owner, "Warning changed combat targets");
			archer.setPos(owner.position().add(2, 0, 3));
			archer.setTarget(owner);
			archer.setItemInHand(InteractionHand.MAIN_HAND, Items.BOW.getDefaultInstance());
			shadow.setTarget(archer);
			h.assertTrue(ShadowAmbush.warning(owner, shadow) == null, "A carried bow counted as drawn");
			archer.startUsingItem(InteractionHand.MAIN_HAND);
			h.assertTrue("Archer behind you on the right!".equals(ShadowAmbush.warning(owner, shadow)), "Wrong bow bearing");
			ShadowCalloutRuntime.observe(owner, shadow, 141, true);
			var one = ShadowCalloutRuntime.diagnostics();
			h.assertTrue(one.privateCallouts() == before.privateCallouts() + 1 && one.globalCallouts() == before.globalCallouts(),
					"Revealed Shadow repeated or broadcast an ambush");
			ShadowCalloutRuntime.observe(owner, shadow, 236, true);
			var two = ShadowCalloutRuntime.diagnostics();
			h.assertTrue(two.privateCallouts() == one.privateCallouts() + 1 && two.globalCallouts() == one.globalCallouts()
					&& archer.getTarget() == owner && archer.isUsingItem(), "The next private warning interfered with the archer");
		} finally {
			other.stopUsingItem();
			other.setItemInHand(InteractionHand.MAIN_HAND, held);
			shadow.setTarget(target);
			shadow.setPos(initial);
			owner.setYRot(yaw);
			owner.setGameMode(mode);
			creeper.discard();
			archer.discard();
		}
	}
}
