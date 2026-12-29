package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.StillMirrorBlock;
import com.powers.player.PlayerEnergyHistory;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.StillSea;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Watch two independent apparitions through the real server lifecycle on the generated sea. */
public final class StillSeaTrialGameTests {
	@GameTest(maxTicks=455)
	public void theStillSeaTestsOnlyTheJumper(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(StillSea.RETURN_STONE).is(Blocks.LODESTONE)
				&& level.getBlockState(new BlockPos(8,64,928)).is(StillMirrorBlock.surface().getBlock()),
				"Missing sea or return beam");
		var a=visitor(h,"StillJumper");
		var b=visitor(h,"StillDiver");
		a.stand(server.overworld(),8);
		StillSeaTrial.begin(a.player);
		h.assertTrue(a.ghosts().isEmpty(),"Trial started outside the Still Sea");
		a.stand(level,8);
		b.stand(level,9);
		PlayerPowers.get(a.player).emptyEnergy();
		b.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		StillSeaTrial.begin(b.player);
		StillSeaTrial.begin(a.player);
		StillSeaTrial.begin(a.player);
		h.assertTrue(a.ghosts().size()==1 && b.ghosts().isEmpty() && a.heard() && !b.heard(),
				"Arrival leaked, repeated or bypassed amethyst");
		var arrival=a.ghosts().getFirst();
		int first=arrival.getId();
		h.assertTrue(Math.abs(arrival.getX()-8.5)<.01 && Math.abs(arrival.getZ()-916.5)<.01
				&& arrival.getY()==65 && level.getEntity(first)==null,"A real creature or the wrong bearing");
		b.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		b.player.setItemInHand(MAIN_HAND,new ItemStack(Items.WOODEN_SWORD));
		StillSeaTrial.begin(b.player);
		h.assertTrue(b.ghosts().size()==1 && a.ghosts().size()==1,"Mixed audiences");
		int second=b.ghosts().getFirst().getId();
		h.assertTrue(first!=second && level.getEntity(second)==null,"Shared or physical creature");

		h.startSequence().thenIdle(32).thenExecute(() -> {
			h.assertTrue(a.sent(ClientboundEntityPositionSyncPacket.class).stream().anyMatch(p -> p.id()==first
					&& p.position().endPosition().z>920),"Reflection never approached");
			a.stand(level,7);
		}).thenIdle(35).thenExecute(() -> {
			h.assertTrue(a.memories()==0 && b.memories()==0,"Motion or drawn weapon counted");
			a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		}).thenIdle(5).thenExecute(() -> {
			a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			PlayerPowers.get(a.player).emptyEnergy();
		}).thenIdle(50).thenExecute(() -> {
			h.assertTrue(a.memories()==0,"Interrupted holds stacked");
		}).thenIdle(15).thenExecute(() -> {
			h.assertTrue(a.memories()==1 && a.credits()==1 && a.removed(first)==1
					&& b.memories()==0 && b.removed(first)==0 && b.removed(second)==0,"Wrong reward or cleanup");
			h.assertTrue(a.player.getHealth()==a.player.getMaxHealth() && b.player.getHealth()==b.player.getMaxHealth(),
					"The apparition dealt damage");
			StillSeaTrial.begin(a.player);
			h.assertTrue(a.ghosts().size()==1 && a.credits()==1,"Completed diver restarted");
		}).thenIdle(270).thenExecute(() -> {
			h.assertTrue(b.ghosts().size()==3 && b.ghosts().stream().allMatch(p -> p.getId()==second)
					&& b.removed(second)==3 && a.removed(second)==0 && b.memories()==0,
					"The second figure did not flicker and disperse privately");
			// A retry is a fresh landing. Observe the new spawn after the server's
			// end-of-tick connection flush, before moving the diver off the sea.
			b.stand(level,9);
			StillSeaTrial.begin(b.player);
		}).thenIdle(1).thenExecute(() -> {
			h.assertTrue(b.ghosts().size()==4 && b.ghosts().getLast().getId()!=second,
					"A timed-out jumper cannot try again at "+b.player.position()+" (spawns "+b.ghosts().size()+")");
			b.stand(level,17);
		}).thenIdle(3).thenExecute(() -> {
			h.assertTrue(b.removed(b.ghosts().getLast().getId())==1 && b.memories()==0,"Departure left an apparition");
		}).thenSucceed();
	}

	private record Visitor(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,int x) {
			player.teleportTo(level,x+.5,65,928.5,Set.of(),180,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			player.setOnGround(true);
		}

		long memories() {
			return PlayerPowers.get(player).realmMemories().stream().filter(StillSeaTrial.COMPLETE::equals).count();
		}

		long credits() {
			return PlayerEnergyHistory.snapshot(player).history().stream().filter(e -> e.delta()==20).count();
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<ClientboundAddEntityPacket> ghosts() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(p -> p.getType()==PowersEntities.DARKNESS_CREATURE).toList();
		}

		boolean heard() {
			return sent(ClientboundSoundPacket.class).stream().anyMatch(p -> p.getSound().value()==SoundEvents.WARDEN_HEARTBEAT);
		}

		long removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().filter(p -> p.entityIds().contains(id)).count();
		}
	}

	private static Visitor visitor(GameTestHelper h,String name) {
		var server=h.getLevel().getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var player=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		return new Visitor(player,wire);
	}
}
