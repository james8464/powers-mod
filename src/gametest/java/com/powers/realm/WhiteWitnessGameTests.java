package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.StillSea;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static net.minecraft.world.InteractionHand.MAIN_HAND;

/** Two private recollections at one physical location, with a third pilot listening. */
public final class WhiteWitnessGameTests {
	@GameTest
	public void twoReadersKeepDifferentPromises(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var level = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(level != null && level.getBlockState(StillSea.WITNESS_RETURN).is(Blocks.LODESTONE),
				"No witness stone in the White Reach");
		var keeper = reader(h, level, "KeepsTheLight");
		var lender = reader(h, level, "LendsTheLight");
		var passer = reader(h, level, "PassesThrough");
		for (var pilot : List.of(keeper, lender))
			PlayerPowers.get(pilot.player).discoverRealmMemory(StillSeaTrial.COMPLETE);
		for (var pilot : List.of(keeper, lender, passer)) WhiteWitness.arrived(pilot.player, false);
		advance(server, 180);
		var ids = new HashSet<Integer>();
		int first = verifyCast(h, keeper, ids);
		int second = verifyCast(h, lender, ids);
		h.assertTrue(passer.cast().isEmpty() && ids.stream().noneMatch(passer::removed),
				"The bystander saw a private projection");
		advance(server, 60);
		h.assertTrue(keeper.unanswered() && lender.unanswered(), "Watching made a choice");

		keeper.player.setShiftKeyDown(true);
		advance(server, 19);
		h.assertTrue(keeper.unanswered() && !keeper.removed(first), "A short crouch made a promise");
		advance(server, 1);
		h.assertTrue(keeper.chose(WhiteWitness.KEEP) && keeper.removed(first)
				&& lender.unanswered() && !lender.removed(second), "Empty hand changed both stories");
		lender.player.setItemInHand(MAIN_HAND, PowersItems.RED_CRYSTAL.getDefaultInstance());
		lender.player.setShiftKeyDown(true);
		advance(server, 20);
		var stone = lender.player.getMainHandItem();
		h.assertTrue(lender.chose(WhiteWitness.LEND) && lender.removed(second)
				&& stone.is(PowersItems.RED_CRYSTAL) && stone.getCount() == 1, "Loan consumed a stone or lost the answer");
		for (var id : ids) {
			h.assertTrue(keeper.removed(id) != lender.removed(id) && !passer.removed(id),
					"Unsent or broadcast removal " + id);
		}

		// Switch gestures on a second arrival. Neither reader can collect both outcomes.
		keeper.player.setItemInHand(MAIN_HAND, PowersItems.RED_CRYSTAL.getDefaultInstance());
		lender.player.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
		for (var pilot : List.of(keeper, lender)) {
			WhiteWitness.arrived(pilot.player, true);
			WhiteWitness.arrived(pilot.player, false);
		}
		advance(server, 265);
		h.assertTrue(keeper.chose(WhiteWitness.KEEP) && lender.chose(WhiteWitness.LEND)
				&& passer.unanswered() && passer.cast().isEmpty(), "A promise changed or escaped to a bystander");
		h.succeed();
	}

	private static int verifyCast(GameTestHelper h, Reader reader, Set<Integer> ids) {
		var cast = reader.cast();
		h.assertTrue(cast.size() == 4 && cast.stream().filter(p -> p.getType() == PowersEntities.RADIANT_SENTINEL).count() == 1,
				"Expected one sentinel and three shadows, saw " + cast.size() + " projections");
		int sentinel = -1;
		for (var spawn : cast) {
			int id = spawn.getId();
			h.assertTrue(ids.add(id) && reader.player.level().getEntity(id) == null, "Shared or physical projection " + id);
			boolean shadow = spawn.getType() == PowersEntities.DARKNESS_CREATURE;
			h.assertTrue(reader.removed(id) == shadow, "Only the three shadows should have dispersed");
			if (!shadow) sentinel = id;
		}
		return sentinel;
	}

	private static void advance(MinecraftServer server, int ticks) {
		for (int i = 0; i < ticks; i++) WhiteWitness.tick(server);
	}

	private record Reader(ServerPlayer player, EmbeddedChannel wire) {
		List<String> answers() {
			return PlayerPowers.get(player).realmMemories().stream()
					.filter(s -> s.equals(WhiteWitness.KEEP) || s.equals(WhiteWitness.LEND)).toList();
		}
		boolean unanswered() { return answers().isEmpty(); }
		boolean chose(String key) { return answers().equals(List.of(key)); }
		List<ClientboundAddEntityPacket> cast() {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(ClientboundAddEntityPacket.class::isInstance)
					.map(ClientboundAddEntityPacket.class::cast).filter(p -> p.getType() == PowersEntities.RADIANT_SENTINEL
							|| p.getType() == PowersEntities.DARKNESS_CREATURE).toList();
		}
		boolean removed(int id) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().anyMatch(p -> p instanceof ClientboundRemoveEntitiesPacket packet
					&& packet.entityIds().contains(id));
		}
	}

	private static Reader reader(GameTestHelper h, ServerLevel level, String name) {
		var server = level.getServer();
		var profile = new GameProfile(UUID.randomUUID(), name);
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var p = new ServerPlayer(server, server.overworld(), profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var wire = new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, p, cookie);
		h.runBeforeTestEnd(() -> {
			WhiteWitness.arrived(p, true);
			server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		var feet = StillSea.WITNESS_RETURN.above();
		p.teleportTo(level, feet.getX()+.5, feet.getY(), feet.getZ()+.5, Set.of(), 0, 0, false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
		return new Reader(p, wire);
	}
}
